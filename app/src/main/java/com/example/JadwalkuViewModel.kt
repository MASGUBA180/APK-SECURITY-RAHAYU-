package com.example

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

// ============================================================================
// NAMA FILE : JadwalkuViewModel.kt
// FUNGSI    : Pengelola state utama (MVVM) lokal tanpa Firebase/login Google
//             yang menggabungkan 5 stream Room SQLite (config, members,
//             overrides, fieldLogs, attendanceLogs) serta menyediakan aksi
//             Lembur, Back-up, Resign, STOR, Absensi Cepat, & Backup JSON.
// ============================================================================

/**
 * NAMA   : UiState
 * FUNGSI : Status antarmuka generik type-safe (Loading, Success, Error).
 */
sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

/**
 * NAMA   : JadwalkuBoardData
 * FUNGSI : Gabungan seluruh data operasional papan jadwal & lapangan.
 */
data class JadwalkuBoardData(
  val config: BoardConfig = BoardConfig(),
  val members: List<OrgMember> = emptyList(),
  val overrides: List<DateOverride> = emptyList(),
  val fieldLogs: List<FieldLog> = emptyList(),
  val attendanceLogs: List<AttendanceLog> = emptyList(),
) {
  val overridesByDateList: Map<String, List<DateOverride>>
    get() = overrides.groupBy { it.dateKey }

  val attendanceByKey: Map<String, AttendanceLog>
    get() = attendanceLogs.associateBy { it.id }
}

/**
 * NAMA   : MainTab
 * FUNGSI : Daftar 5 layar utama navigasi Jadwalku Security.
 */
enum class MainTab(val routeKey: String, val labelRes: Int) {
  BOARD("board", R.string.nav_board),
  CALENDAR("calendar", R.string.nav_calendar),
  STOR("stor", R.string.nav_stor),
  ORG("org", R.string.nav_org),
  CONTROL("control", R.string.nav_trusted),
}

/**
 * NAMA   : JadwalkuViewModel
 * FUNGSI : ViewModel tunggal berbasis Room SQLite lokal (offline-first).
 */
class JadwalkuViewModel(
  private val repository: JadwalkuRepository,
) : ViewModel() {

  private val _activeTab = MutableStateFlow(MainTab.BOARD)
  val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

  private val _selectedDateKey = MutableStateFlow("2027-01-01")
  val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

  private val _visibleYear = MutableStateFlow(2027)
  val visibleYear: StateFlow<Int> = _visibleYear.asStateFlow()

  private val _visibleMonth = MutableStateFlow(Calendar.JANUARY)
  val visibleMonth: StateFlow<Int> = _visibleMonth.asStateFlow()

  private val _trustedUnlocked = MutableStateFlow(true)
  val trustedUnlocked: StateFlow<Boolean> = _trustedUnlocked.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private var pinCheckedOnce = false

  // Gabungan 5 stream Room SQLite secara reaktif
  val boardState: StateFlow<UiState<JadwalkuBoardData>> = combine(
    repository.observeBoardConfig(),
    repository.observeMembers(),
    repository.observeOverrides(),
    repository.observeFieldLogs(),
    repository.observeAttendanceLogs(),
  ) { config, members, overrides, fieldLogs, attendances ->
    if (!pinCheckedOnce) {
      _trustedUnlocked.value = config.trustedPinHash.isBlank()
      pinCheckedOnce = true
    } else if (config.trustedPinHash.isBlank()) {
      _trustedUnlocked.value = true
    }
    UiState.Success(
      JadwalkuBoardData(
        config = config,
        members = members,
        overrides = overrides,
        fieldLogs = fieldLogs,
        attendanceLogs = attendances,
      ),
    ) as UiState<JadwalkuBoardData>
  }
    .catch { error ->
      if (error is CancellationException) throw error
      Log.w(TAG, "Gagal memuat data lokal Room", error)
      emit(UiState.Error(error.message ?: "Gagal membaca database lokal."))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = UiState.Loading,
    )

  init {
    viewModelScope.launch {
      repository.ensureInitialData().onFailure { err ->
        _toastMessage.value = "Gagal menyiapkan data awal: ${err.localizedMessage ?: "Coba lagi"}"
      }
    }
  }

  // --------------------------------------------------------------------------
  // AKSI NAVIGASI & KALENDER
  // --------------------------------------------------------------------------
  fun selectTab(tab: MainTab) {
    _activeTab.value = tab
  }

  fun selectDate(dateKey: String) {
    _selectedDateKey.value = dateKey
    val cal = ShiftDateUtils.parseDateKey(dateKey)
    _visibleYear.value = cal.get(Calendar.YEAR)
    _visibleMonth.value = cal.get(Calendar.MONTH)
  }

  fun jumpToToday() {
    selectDate(ShiftDateUtils.todayKey())
  }

  fun changeMonth(delta: Int) {
    val cal = ShiftDateUtils.todayCalendar().apply {
      set(Calendar.YEAR, _visibleYear.value)
      set(Calendar.MONTH, _visibleMonth.value)
      set(Calendar.DAY_OF_MONTH, 1)
      add(Calendar.MONTH, delta)
    }
    _visibleYear.value = cal.get(Calendar.YEAR)
    _visibleMonth.value = cal.get(Calendar.MONTH)
  }

  fun clearToast() {
    _toastMessage.value = null
  }

  fun showToast(message: String) {
    _toastMessage.value = message
  }

  // --------------------------------------------------------------------------
  // AKSI PIN PIHAK KEPERCAYAAN
  // --------------------------------------------------------------------------
  fun unlockTrustedMode(inputPin: String, storedHash: String): Boolean {
    val valid = SecurityPinHelper.verifyPin(inputPin, storedHash)
    if (valid) {
      _trustedUnlocked.value = true
      _toastMessage.value = "Mode Pihak Kepercayaan aktif."
    } else {
      _toastMessage.value = "PIN tidak cocok. Hubungi koordinator/danru."
    }
    return valid
  }

  fun lockTrustedMode() {
    _trustedUnlocked.value = false
    _toastMessage.value = "Mode Pihak Kepercayaan dikunci."
  }

  // --------------------------------------------------------------------------
  // AKSI CRUD KONFIGURASI BOARD
  // --------------------------------------------------------------------------
  fun selectReguQuick(currentConfig: BoardConfig, reguIndex: Int) {
    saveConfig(
      currentConfig.copy(selectedRegu = reguIndex.coerceIn(0, 4)),
      "Berpindah ke ${ShiftDateUtils.reguLabel(reguIndex)}.",
    )
  }

  fun saveConfig(updated: BoardConfig, successMsg: String = "Konfigurasi jadwal disimpan.") {
    viewModelScope.launch {
      _isSaving.value = true
      repository.saveBoardConfig(updated)
        .onSuccess { _toastMessage.value = successMsg }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan konfigurasi." }
      _isSaving.value = false
    }
  }

  // --------------------------------------------------------------------------
  // AKSI CRUD ANGGOTA ORGANISASI & ALUR RESIGN / AKTIFKAN KEMBALI
  // --------------------------------------------------------------------------
  fun saveMember(member: OrgMember) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.saveMember(member)
        .onSuccess { _toastMessage.value = "Data personel ${member.fullName} disimpan." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan personel." }
      _isSaving.value = false
    }
  }

  fun markMemberResigned(member: OrgMember, resignDate: String, reason: String, approvedBy: String) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.markMemberResigned(member, resignDate, reason, approvedBy)
        .onSuccess { _toastMessage.value = "${member.fullName} ditandai resign & tercatat di log." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal mencatat resign." }
      _isSaving.value = false
    }
  }

  fun reactivateMember(member: OrgMember) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.reactivateMember(member)
        .onSuccess { _toastMessage.value = "${member.fullName} diaktifkan kembali." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal mengaktifkan personel." }
      _isSaving.value = false
    }
  }

  fun deleteMember(member: OrgMember) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.deleteMember(member.id)
        .onSuccess { _toastMessage.value = "Personel ${member.fullName} dihapus." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menghapus personel." }
      _isSaving.value = false
    }
  }

  fun swapMemberPhases(first: OrgMember, second: OrgMember) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.swapMemberPhases(first, second)
        .onSuccess { _toastMessage.value = "Slot jadwal ${first.fullName} & ${second.fullName} berhasil ditukar." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menukar slot jadwal." }
      _isSaving.value = false
    }
  }

  // --------------------------------------------------------------------------
  // AKSI CRUD LAMPIRAN TANGGAL, TUKAR SHIFT & OVERRIDE MANUAL (MULTI PER HARI)
  // --------------------------------------------------------------------------
  fun saveOverride(override: DateOverride) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.saveDateOverride(override)
        .onSuccess { _toastMessage.value = "Catatan tanggal ${ShiftDateUtils.formatShortDate(override.dateKey)} tersimpan." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan lampiran tanggal." }
      _isSaving.value = false
    }
  }

  fun deleteOverride(overrideId: String, dateKey: String) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.deleteDateOverride(overrideId)
        .onSuccess { _toastMessage.value = "Tanggal ${ShiftDateUtils.formatShortDate(dateKey)} kembali ke rotasi otomatis." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal mereset tanggal." }
      _isSaving.value = false
    }
  }

  // --------------------------------------------------------------------------
  // AKSI CRUD LOG LAPANGAN (LEMBUR, BACK-UP, RESIGN, STOR)
  // --------------------------------------------------------------------------
  fun saveFieldLog(log: FieldLog) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.saveFieldLog(log)
        .onSuccess {
          val label = FieldEventType.fromCode(log.eventType).label
          _toastMessage.value = "$label ${log.memberName} tercatat."
        }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan log lapangan." }
      _isSaving.value = false
    }
  }

  fun toggleStorStatus(log: FieldLog) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.toggleStorStatus(log)
        .onSuccess {
          val msg = if (log.storStatus == StorStatus.SUDAH_STOR.code) "Dikembalikan ke Belum STOR." else "Ditandai Sudah STOR."
          _toastMessage.value = msg
        }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal mengubah status STOR." }
      _isSaving.value = false
    }
  }

  fun markMonthAllStorDone(year: Int, monthZeroBased: Int) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.markMonthAllStorDone(year, monthZeroBased)
        .onSuccess { _toastMessage.value = "Semua lembur bulan ini ditandai Sudah STOR." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal memperbarui STOR." }
      _isSaving.value = false
    }
  }

  fun deleteFieldLog(log: FieldLog) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.deleteFieldLog(log.id)
        .onSuccess { _toastMessage.value = "Log ${log.memberName} dihapus." }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menghapus log." }
      _isSaving.value = false
    }
  }

  // --------------------------------------------------------------------------
  // AKSI ABSENSI CEPAT & SERAH TERIMA HARIAN
  // --------------------------------------------------------------------------
  fun saveAttendance(log: AttendanceLog) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.saveAttendance(log)
        .onSuccess {
          val st = AttendanceStatus.fromCode(log.statusCode).label
          _toastMessage.value = "Absensi ${log.memberName}: $st (${log.checkInClock.ifBlank { ShiftDateUtils.clockNow() }})."
        }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal menyimpan absensi." }
      _isSaving.value = false
    }
  }

  // --------------------------------------------------------------------------
  // AKSI CADANGAN & PEMULIHAN JSON LOKAL (TANPA INTERNET / TANPA HTML)
  // --------------------------------------------------------------------------
  fun exportBackupJson(onReady: (String) -> Unit) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.exportBackupJson()
        .onSuccess { json -> onReady(json) }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal membuat cadangan JSON." }
      _isSaving.value = false
    }
  }

  fun importBackupJson(jsonText: String) {
    viewModelScope.launch {
      _isSaving.value = true
      repository.importBackupJson(jsonText)
        .onSuccess { summary -> _toastMessage.value = summary }
        .onFailure { err -> _toastMessage.value = "Gagal memulihkan: ${err.localizedMessage ?: "format tidak cocok"}" }
      _isSaving.value = false
    }
  }

  fun resetAllData() {
    viewModelScope.launch {
      _isSaving.value = true
      repository.resetToDefaults()
        .onSuccess {
          _trustedUnlocked.value = true
          _toastMessage.value = "Data jadwal berhasil direset ke awal."
        }
        .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Gagal mereset data." }
      _isSaving.value = false
    }
  }

  private companion object {
    const val TAG = "JadwalkuVM"
  }
}
