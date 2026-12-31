package com.example

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// ============================================================================
// NAMA FILE : JadwalkuModels.kt
// FUNGSI    : Pusat model data Room SQLite lokal (100% offline tanpa Firebase
//             dan tanpa HTML), mesin rotasi otomatis 5 hari sesuai format PDF
//             (D = Pagi Depan, B = Pagi Belakang, M = Malam, L = Libur),
//             utilitas tanggal API 24+, serta hashing PIN pihak kepercayaan.
// ============================================================================

/**
 * NAMA   : ShiftType
 * FUNGSI : Enumerasi jenis shift kerja security sesuai legenda PDF:
 *          D = Pagi Depan, B = Pagi Belakang, M = Malam, L = Libur.
 */
enum class ShiftType(
  val code: String,
  val label: String,
  val shortLabel: String,
  val postLabel: String,
  val isWorking: Boolean,
  val isNight: Boolean,
) {
  PAGI_DEPAN("PAGI_DEPAN", "Pagi Depan", "D", "Pos Depan", true, false),
  PAGI_BELAKANG("PAGI_BELAKANG", "Pagi Belakang", "B", "Pos Belakang", true, false),
  MALAM_1("MALAM_1", "Malam 1", "M", "Jaga Malam", true, true),
  MALAM_2("MALAM_2", "Malam 2", "M", "Jaga Malam", true, true),
  LIBUR("LIBUR", "Libur", "L", "Hari Libur", false, false),
  IZIN("IZIN", "Izin", "IZ", "Tidak Dinas", false, false),
  SAKIT("SAKIT", "Sakit", "SK", "Istirahat Sakit", false, false),
  TUKAR("TUKAR", "Tukar Shift", "TK", "Pengganti", true, false);

  companion object {
    // Siklus baku 5 hari: D -> B -> M -> M -> L
    val ROTATION_CYCLE: List<ShiftType> = listOf(
      PAGI_DEPAN,
      PAGI_BELAKANG,
      MALAM_1,
      MALAM_2,
      LIBUR,
    )

    fun fromCode(raw: String?): ShiftType? =
      entries.firstOrNull { it.code == raw?.trim()?.uppercase(Locale.US) }
  }
}

/**
 * NAMA   : OverrideStatus
 * FUNGSI : Status verifikasi catatan atau lampiran pada tanggal tertentu.
 */
enum class OverrideStatus(val code: String, val label: String) {
  TERJADWAL("TERJADWAL", "Terjadwal"),
  LAMPIRAN("LAMPIRAN", "Ada Lampiran"),
  DIUBAH("DIUBAH", "Diubah Manual"),
  DISETUJUI("DISETUJUI", "Disetujui Danru");

  companion object {
    fun fromCode(raw: String?): OverrideStatus =
      entries.firstOrNull { it.code == raw?.trim()?.uppercase(Locale.US) } ?: TERJADWAL
  }
}

/**
 * NAMA   : BoardConfig
 * FUNGSI : Tabel Room singleton ('board') untuk konfigurasi jadwal otomatis
 *          Klinik Utama Rawat Inap Rahayu (mulai 2027-01-01).
 */
@Entity(tableName = "board_config")
data class BoardConfig(
  @PrimaryKey val id: String = "board",
  val organizationName: String = "Klinik Utama Rawat Inap Rahayu",
  val cycleStartDate: String = "2027-01-01",
  val morningStart: String = "07:00",
  val morningEnd: String = "19:00",
  val nightStart: String = "19:00",
  val nightEnd: String = "07:00",
  val reminderMinutes: Int = 30,
  val reminderActive: Boolean = true,
  val trustedOfficerName: String = "ALDO",
  val trustedPinHash: String = "",
  val selectedRegu: Int = 3, // Fase awal 3 = ALDO (sesuai baris 1 PDF)
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

/**
 * NAMA   : OrgMember
 * FUNGSI : Tabel Room personel dalam struktur organisasi pengamanan.
 *          rankLevel: 1 = Koordinator, 2 = Danru, 3 = Wakaru/Ka.Pos, 4 = Anggota.
 *          reguIndex (fase rotasi per 2027-01-01):
 *            0 = Mulai D (GIFARI)
 *            1 = Mulai B (BIMA)
 *            2 = Mulai M1 (THOMAS)
 *            3 = Mulai M2 (ALDO)
 *            4 = Mulai L (RAMA)
 */
@Entity(tableName = "org_members")
data class OrgMember(
  @PrimaryKey val id: String = "",
  val fullName: String = "",
  val roleTitle: String = "",
  val reguIndex: Int = 0,
  val badgeNumber: String = "",
  val phoneLabel: String = "",
  val rankLevel: Int = 4,
  val trustedOfficer: Boolean = false,
  val activeMember: Boolean = true,
  val resignDate: String = "",
  val resignReason: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

/**
 * NAMA   : DateOverride
 * FUNGSI : Tabel Room perubahan shift manual, tukar shift, dan lampiran tanggal.
 *          Menggunakan id gabungan (dateKey_memberId/ALL) agar beberapa personel
 *          bisa memiliki override berbeda di tanggal yang sama.
 */
@Entity(tableName = "date_overrides")
data class DateOverride(
  @PrimaryKey val id: String = "",
  val dateKey: String = "",
  val shiftCodeOverride: String = "",
  val targetMemberId: String = "", // "" = berlaku umum/semua, selain itu hanya untuk personel tersebut
  val attachmentLabel: String = "",
  val attachmentNote: String = "",
  val swapWithName: String = "",
  val approvedBy: String = "",
  val statusLabel: String = "LAMPIRAN",
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  companion object {
    fun makeId(dateKey: String, targetMemberId: String): String =
      "${dateKey.trim()}_${targetMemberId.trim().ifBlank { "ALL" }}"
  }
}

/**
 * NAMA   : FieldEventType
 * FUNGSI : Jenis catatan operasional lapangan untuk antisipasi kejadian nyata
 *          seperti Lembur, Back-up, Personel Resign, Tukar Shift, Izin/Sakit,
 *          dan Catatan Serah Terima Pos.
 */
enum class FieldEventType(
  val code: String,
  val label: String,
  val shortCode: String,
  val countsForStor: Boolean,
) {
  LEMBUR("LEMBUR", "Lembur", "LB", true),
  BACKUP("BACKUP", "Back-up Pos", "BU", true),
  RESIGN("RESIGN", "Resign / Keluar", "RS", false),
  TUKAR_SHIFT("TUKAR_SHIFT", "Tukar Shift", "TK", false),
  IZIN_SAKIT("IZIN_SAKIT", "Izin / Sakit", "IZ", false),
  CATATAN("CATATAN", "Catatan Pos", "CT", false);

  companion object {
    fun fromCode(raw: String?): FieldEventType =
      entries.firstOrNull { it.code == raw?.trim()?.uppercase(Locale.US) } ?: CATATAN
  }
}

/**
 * NAMA   : StorStatus
 * FUNGSI : Penanda apakah catatan Lembur/Back-up sudah disetor (STOR) ke
 *          manajemen/HRD atau masih menunggu rekap.
 */
enum class StorStatus(val code: String, val label: String) {
  BELUM_STOR("BELUM_STOR", "Belum STOR"),
  SUDAH_STOR("SUDAH_STOR", "Sudah STOR"),
  TIDAK_PERLU("TIDAK_PERLU", "Non-STOR");

  companion object {
    fun fromCode(raw: String?): StorStatus =
      entries.firstOrNull { it.code == raw?.trim()?.uppercase(Locale.US) } ?: BELUM_STOR
  }
}

/**
 * NAMA   : FieldLog
 * FUNGSI : Tabel Room catatan kejadian lapangan (Lembur, Back-up, Resign,
 *          Tukar Shift, Izin/Sakit, Catatan Pos) beserta status STOR.
 */
@Entity(tableName = "field_logs")
data class FieldLog(
  @PrimaryKey val id: String = "",
  val dateKey: String = "",
  val eventType: String = FieldEventType.LEMBUR.code,
  val memberId: String = "",
  val memberName: String = "",
  val replacedMemberName: String = "", // Nama personel yang digantikan (mis. resign/sakit)
  val shiftSlotCode: String = "",      // D, B, M, atau ""
  val durationHours: Double = 12.0,    // Jam lembur / back-up
  val reasonNote: String = "",
  val storStatus: String = StorStatus.BELUM_STOR.code,
  val approvedBy: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
)

/**
 * NAMA   : AttendanceStatus
 * FUNGSI : Status absensi cepat / serah terima shift di pos jaga.
 */
enum class AttendanceStatus(val code: String, val label: String, val shortCode: String) {
  HADIR("HADIR", "Hadir", "HD"),
  TERLAMBAT("TERLAMBAT", "Terlambat", "TL"),
  LEMBUR_MASUK("LEMBUR_MASUK", "Masuk Lembur", "LM"),
  ALPHA("ALPHA", "Tidak Hadir", "AL");

  companion object {
    fun fromCode(raw: String?): AttendanceStatus =
      entries.firstOrNull { it.code == raw?.trim()?.uppercase(Locale.US) } ?: HADIR
  }
}

/**
 * NAMA   : AttendanceLog
 * FUNGSI : Tabel Room absensi cepat dan catatan serah terima harian per personel.
 */
@Entity(tableName = "attendance_logs")
data class AttendanceLog(
  @PrimaryKey val id: String = "",
  val dateKey: String = "",
  val memberId: String = "",
  val memberName: String = "",
  val shiftCode: String = "",
  val statusCode: String = AttendanceStatus.HADIR.code,
  val checkInClock: String = "",
  val handoverNote: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  companion object {
    fun makeId(dateKey: String, memberId: String): String = "${dateKey.trim()}_${memberId.trim()}"
  }
}

/**
 * NAMA   : DayScheduleInfo
 * FUNGSI : Hasil kalkulasi lengkap 1 tanggal (shift otomatis + override + lampiran).
 */
data class DayScheduleInfo(
  val dateKey: String,
  val baseShift: ShiftType,
  val effectiveShift: ShiftType,
  val timeRange: String,
  val override: DateOverride?,
  val cycleDayNumber: Int, // 1..5
) {
  val hasAttachment: Boolean
    get() = override != null && (
      override.attachmentLabel.isNotBlank() ||
        override.attachmentNote.isNotBlank() ||
        override.swapWithName.isNotBlank()
      )

  val isOverridden: Boolean
    get() = override != null && override.shiftCodeOverride.isNotBlank()
}

/**
 * NAMA   : ShiftDateUtils
 * FUNGSI : Utilitas tanggal berbasis Calendar/SimpleDateFormat (aman API 24+).
 */
object ShiftDateUtils {
  private val localeId: Locale = Locale.forLanguageTag("id-ID")
  val REGU_NAMES: List<String> = listOf("Fase D (Gifari)", "Fase B (Bima)", "Fase M1 (Thomas)", "Fase M2 (Aldo)", "Fase L (Rama)")
  private val DAY_LABELS_SHORT: List<String> = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

  private fun keyFormatter(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
      isLenient = false
      timeZone = TimeZone.getDefault()
    }

  private fun fullDateFormatter(): SimpleDateFormat =
    SimpleDateFormat("EEEE, d MMMM yyyy", localeId)

  private fun shortDateFormatter(): SimpleDateFormat =
    SimpleDateFormat("d MMM yyyy", localeId)

  private fun monthYearFormatter(): SimpleDateFormat =
    SimpleDateFormat("MMMM yyyy", localeId)

  fun todayCalendar(): Calendar = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }

  fun todayKey(): String = keyFormatter().format(todayCalendar().time)

  fun parseDateKey(dateKey: String): Calendar {
    val cal = todayCalendar()
    runCatching {
      val parsed = keyFormatter().parse(dateKey)
      if (parsed != null) {
        cal.time = parsed
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
      }
    }
    return cal
  }

  fun toDateKey(year: Int, monthZeroBased: Int, dayOfMonth: Int): String {
    val cal = todayCalendar().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, dayOfMonth)
    }
    return keyFormatter().format(cal.time)
  }

  fun daysInMonth(year: Int, monthZeroBased: Int): Int {
    val cal = todayCalendar().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  }

  fun formatFullDate(dateKey: String): String =
    fullDateFormatter().format(parseDateKey(dateKey).time)

  fun formatShortDate(dateKey: String): String =
    shortDateFormatter().format(parseDateKey(dateKey).time)

  fun formatMonthYear(year: Int, monthZeroBased: Int): String {
    val cal = todayCalendar().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    return monthYearFormatter().format(cal.time)
  }

  fun weekdayHeaders(): List<String> = DAY_LABELS_SHORT

  fun daysBetween(startDateKey: String, targetDateKey: String): Long {
    val s = parseDateKey(startDateKey)
    val t = parseDateKey(targetDateKey)
    val startUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(s.get(Calendar.YEAR), s.get(Calendar.MONTH), s.get(Calendar.DAY_OF_MONTH))
    }
    val targetUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(t.get(Calendar.YEAR), t.get(Calendar.MONTH), t.get(Calendar.DAY_OF_MONTH))
    }
    val diffMs = targetUtc.timeInMillis - startUtc.timeInMillis
    return diffMs / 86_400_000L
  }

  fun addDays(dateKey: String, deltaDays: Int): String {
    val cal = parseDateKey(dateKey)
    cal.add(Calendar.DAY_OF_YEAR, deltaDays)
    return keyFormatter().format(cal.time)
  }

  fun buildMonthGrid(year: Int, monthZeroBased: Int): List<String?> {
    val cal = todayCalendar().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroBased)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    val totalDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val leadingBlanks = (firstDayOfWeek + 5) % 7
    val cells = mutableListOf<String?>()
    repeat(leadingBlanks) { cells.add(null) }
    for (day in 1..totalDays) {
      cells.add(toDateKey(year, monthZeroBased, day))
    }
    while (cells.size % 7 != 0) {
      cells.add(null)
    }
    return cells
  }

  fun reguLabel(index: Int): String = REGU_NAMES.getOrElse(index.coerceIn(0, 4)) { "Fase 1" }

  // Label singkat nama anggota yang sedang aktif untuk fase terpilih
  fun activePhaseLabel(index: Int, members: List<OrgMember>): String {
    val matched = members.firstOrNull { it.reguIndex == index && it.activeMember }
    return matched?.fullName ?: "Fase ${index + 1}"
  }

  // ID personel aktif untuk fase/regu terpilih (dipakai agar override per orang akurat)
  fun activePhaseMemberId(index: Int, members: List<OrgMember>): String =
    members.firstOrNull { it.reguIndex == index && it.activeMember }?.id.orEmpty()

  fun isValidClock(clockText: String): Boolean {
    if (!Regex("^\\d{2}:\\d{2}$").matches(clockText)) return false
    val parts = clockText.split(":")
    val hour = parts[0].toIntOrNull() ?: return false
    val min = parts[1].toIntOrNull() ?: return false
    return hour in 0..23 && min in 0..59
  }

  // Validasi tanggal kalender nyata (menolak tanggal mustahil seperti 2027-02-30)
  fun isValidDateKey(dateKey: String): Boolean {
    if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(dateKey)) return false
    return runCatching { keyFormatter().parse(dateKey) != null }.getOrDefault(false)
  }

  fun clockNow(): String = SimpleDateFormat("HH:mm", Locale.US).format(Calendar.getInstance().time)

  fun monthPrefix(year: Int, monthZeroBased: Int): String =
    String.format(Locale.US, "%04d-%02d-", year, monthZeroBased + 1)
}

/**
 * NAMA   : ShiftEngine
 * FUNGSI : Mesin penjadwalan otomatis siklus 5 hari:
 *          D (Pagi Depan) -> B (Pagi Belakang) -> M (Malam 1) -> M (Malam 2) -> L (Libur).
 */
object ShiftEngine {
  private const val CYCLE_LENGTH = 5

  fun computeShiftForRegu(
    cycleStartDate: String,
    reguIndex: Int,
    targetDateKey: String,
  ): Pair<ShiftType, Int> {
    val diff = ShiftDateUtils.daysBetween(cycleStartDate, targetDateKey)
    val safeRegu = reguIndex.coerceIn(0, CYCLE_LENGTH - 1)
    val rawIndex = ((diff + safeRegu) % CYCLE_LENGTH).toInt()
    val cycleIndex = if (rawIndex < 0) rawIndex + CYCLE_LENGTH else rawIndex
    return ShiftType.ROTATION_CYCLE[cycleIndex] to (cycleIndex + 1)
  }

  fun timeRangeFor(shift: ShiftType, config: BoardConfig): String = when (shift) {
    ShiftType.PAGI_DEPAN, ShiftType.PAGI_BELAKANG, ShiftType.TUKAR ->
      "${config.morningStart} – ${config.morningEnd}"
    ShiftType.MALAM_1, ShiftType.MALAM_2 ->
      "${config.nightStart} – ${config.nightEnd}"
    ShiftType.LIBUR -> "Libur Penuh"
    ShiftType.IZIN -> "Izin Tercatat"
    ShiftType.SAKIT -> "Sakit Tercatat"
  }

  // Cari override yang paling spesifik untuk personel tertentu (spesifik mengalahkan umum/"")
  fun pickOverrideForMember(
    overridesForDate: List<DateOverride>,
    memberId: String,
  ): DateOverride? {
    if (overridesForDate.isEmpty()) return null
    val specific = if (memberId.isNotBlank()) {
      overridesForDate.firstOrNull { it.targetMemberId == memberId }
    } else {
      null
    }
    return specific ?: overridesForDate.firstOrNull { it.targetMemberId.isBlank() }
  }

  fun resolveDaySchedule(
    dateKey: String,
    config: BoardConfig,
    reguIndex: Int,
    override: DateOverride?,
    memberId: String = "",
  ): DayScheduleInfo {
    val (baseShift, cycleDayNum) = computeShiftForRegu(config.cycleStartDate, reguIndex, dateKey)
    // Terapkan override hanya jika berlaku umum ("") atau cocok dengan personel target
    val appliesToMember = override != null && (
      override.targetMemberId.isBlank() ||
        (memberId.isNotBlank() && override.targetMemberId == memberId)
      )
    val applicableOverride = if (appliesToMember) override else null
    val overrideShift = applicableOverride?.let { ShiftType.fromCode(it.shiftCodeOverride) }
    val effectiveShift = overrideShift ?: baseShift
    return DayScheduleInfo(
      dateKey = dateKey,
      baseShift = baseShift,
      effectiveShift = effectiveShift,
      timeRange = timeRangeFor(effectiveShift, config),
      override = applicableOverride,
      cycleDayNumber = cycleDayNum,
    )
  }

  fun summarizeMonth(
    year: Int,
    monthZeroBased: Int,
    config: BoardConfig,
    reguIndex: Int,
    overridesByDateList: Map<String, List<DateOverride>>,
    memberId: String = "",
  ): MonthSummary {
    val totalDays = ShiftDateUtils.daysInMonth(year, monthZeroBased)
    var pagiDepan = 0
    var pagiBelakang = 0
    var malam = 0
    var libur = 0
    var izinSakit = 0
    var attachments = 0
    for (day in 1..totalDays) {
      val key = ShiftDateUtils.toDateKey(year, monthZeroBased, day)
      val matched = pickOverrideForMember(overridesByDateList[key].orEmpty(), memberId)
      val info = resolveDaySchedule(key, config, reguIndex, matched, memberId)
      when (info.effectiveShift) {
        ShiftType.PAGI_DEPAN -> pagiDepan++
        ShiftType.PAGI_BELAKANG -> pagiBelakang++
        ShiftType.MALAM_1, ShiftType.MALAM_2 -> malam++
        ShiftType.LIBUR -> libur++
        ShiftType.IZIN, ShiftType.SAKIT -> izinSakit++
        ShiftType.TUKAR -> pagiDepan++
      }
      if (info.hasAttachment) attachments++
    }
    return MonthSummary(pagiDepan, pagiBelakang, malam, libur, izinSakit, attachments)
  }
}

/**
 * NAMA   : MonthSummary
 * FUNGSI : Statistik ringkas status shift dalam 1 bulan.
 */
data class MonthSummary(
  val pagiDepanCount: Int,
  val pagiBelakangCount: Int,
  val malamCount: Int,
  val liburCount: Int,
  val izinSakitCount: Int,
  val attachmentCount: Int,
)

/**
 * NAMA   : StorMemberRecap
 * FUNGSI : Rekap lembur / back-up per personel dalam 1 bulan untuk pengecekan STOR.
 */
data class StorMemberRecap(
  val memberName: String,
  val lemburCount: Int,
  val backupCount: Int,
  val totalHours: Double,
  val belumStorCount: Int,
  val sudahStorCount: Int,
  val replacedNames: List<String>,
  val dates: List<String>,
)

/**
 * NAMA   : FieldOpsReportBuilder
 * FUNGSI : Menyusun rekap STOR & laporan teks polos (bukan HTML) agar mudah
 *          disalin atau dibagikan ke WhatsApp / manajemen langsung dari HP.
 */
object FieldOpsReportBuilder {
  fun buildStorRecap(
    year: Int,
    monthZeroBased: Int,
    logs: List<FieldLog>,
  ): List<StorMemberRecap> {
    val prefix = ShiftDateUtils.monthPrefix(year, monthZeroBased)
    val storLogs = logs.filter { log ->
      log.dateKey.startsWith(prefix) && FieldEventType.fromCode(log.eventType).countsForStor
    }
    return storLogs
      .groupBy { it.memberName.trim().uppercase(Locale.forLanguageTag("id-ID")).ifBlank { "TANPA NAMA" } }
      .map { (name, items) ->
        StorMemberRecap(
          memberName = name,
          lemburCount = items.count { it.eventType == FieldEventType.LEMBUR.code },
          backupCount = items.count { it.eventType == FieldEventType.BACKUP.code },
          totalHours = items.sumOf { it.durationHours.coerceAtLeast(0.0) },
          belumStorCount = items.count { it.storStatus == StorStatus.BELUM_STOR.code },
          sudahStorCount = items.count { it.storStatus == StorStatus.SUDAH_STOR.code },
          replacedNames = items.mapNotNull { it.replacedMemberName.trim().ifBlank { null } }.distinct(),
          dates = items.map { it.dateKey }.distinct().sorted(),
        )
      }
      .sortedWith(compareByDescending<StorMemberRecap> { it.belumStorCount }.thenByDescending { it.totalHours }.thenBy { it.memberName })
  }

  fun formatHours(hours: Double): String {
    return if (hours % 1.0 == 0.0) "${hours.toInt()} jam"
    else String.format(Locale.forLanguageTag("id-ID"), "%.1f jam", hours)
  }

  fun formatStorReportText(
    orgName: String,
    year: Int,
    monthZeroBased: Int,
    logs: List<FieldLog>,
    members: List<OrgMember>,
  ): String {
    val prefix = ShiftDateUtils.monthPrefix(year, monthZeroBased)
    val monthTitle = ShiftDateUtils.formatMonthYear(year, monthZeroBased).uppercase(Locale.forLanguageTag("id-ID"))
    val recaps = buildStorRecap(year, monthZeroBased, logs)
    val resignLogs = logs.filter { it.dateKey.startsWith(prefix) && it.eventType == FieldEventType.RESIGN.code }
    val resignedMembers = members.filter { !it.activeMember }

    return buildString {
      appendLine("REKAP LEMBUR & STOR SECURITY")
      appendLine(orgName.uppercase(Locale.forLanguageTag("id-ID")))
      appendLine("Periode: $monthTitle")
      appendLine("--------------------------------")
      if (recaps.isEmpty()) {
        appendLine("Belum ada catatan lembur/back-up pada bulan ini.")
      } else {
        var grandTotalHours = 0.0
        var grandBelumStor = 0
        recaps.forEachIndexed { idx, r ->
          grandTotalHours += r.totalHours
          grandBelumStor += r.belumStorCount
          val datesShort = r.dates.joinToString(", ") { it.takeLast(2).trimStart('0').ifBlank { "0" } }
          appendLine("${idx + 1}. ${r.memberName} — ${formatHours(r.totalHours)} (${r.lemburCount}x Lembur, ${r.backupCount}x Back-up)")
          appendLine("   Tgl: $datesShort | Belum STOR: ${r.belumStorCount} | Sudah STOR: ${r.sudahStorCount}")
          if (r.replacedNames.isNotEmpty()) {
            appendLine("   Menggantikan: ${r.replacedNames.joinToString(", ")}")
          }
        }
        appendLine("--------------------------------")
        appendLine("Total Jam Lembur/Back-up: ${formatHours(grandTotalHours)}")
        appendLine("Total Item Belum STOR: $grandBelumStor")
      }
      if (resignLogs.isNotEmpty() || resignedMembers.isNotEmpty()) {
        appendLine()
        appendLine("Personel Resign / Nonaktif:")
        resignedMembers.forEach { m ->
          val tgl = m.resignDate.ifBlank { "-" }
          val ket = m.resignReason.ifBlank { "Nonaktif" }
          appendLine("- ${m.fullName} (Tgl: $tgl) — $ket")
        }
      }
    }.trimEnd()
  }

  fun formatMonthlyMatrixText(
    config: BoardConfig,
    year: Int,
    monthZeroBased: Int,
    members: List<OrgMember>,
    overridesByDateList: Map<String, List<DateOverride>>,
  ): String {
    val totalDays = ShiftDateUtils.daysInMonth(year, monthZeroBased)
    val monthTitle = ShiftDateUtils.formatMonthYear(year, monthZeroBased).uppercase(Locale.forLanguageTag("id-ID"))
    val active = members.filter { it.activeMember }
    return buildString {
      appendLine("JADWAL KERJA SECURITY")
      appendLine(config.organizationName.uppercase(Locale.forLanguageTag("id-ID")))
      appendLine("Periode: $monthTitle")
      appendLine("--------------------------------")
      active.forEach { m ->
        val codes = (1..totalDays).joinToString(" ") { day ->
          val key = ShiftDateUtils.toDateKey(year, monthZeroBased, day)
          val ov = ShiftEngine.pickOverrideForMember(overridesByDateList[key].orEmpty(), m.id)
          ShiftEngine.resolveDaySchedule(key, config, m.reguIndex, ov, m.id).effectiveShift.shortLabel
        }
        appendLine("${m.fullName.padEnd(7)}: $codes")
      }
      appendLine("--------------------------------")
      appendLine("D = Pagi Depan, B = Pagi Belakang, M = Malam, L = Libur")
    }.trimEnd()
  }
}

/**
 * NAMA   : SecurityPinHelper
 * FUNGSI : Menghasilkan hash SHA-256 tersalted untuk PIN Pihak Kepercayaan.
 */
object SecurityPinHelper {
  private const val SALT = "jadwalku_security_v1_salt_"

  fun hashPin(pin: String): String {
    val clean = pin.trim()
    if (clean.isEmpty()) return ""
    val digest = MessageDigest.getInstance("SHA-256")
      .digest((SALT + clean).toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
  }

  fun verifyPin(inputPin: String, storedHash: String): Boolean {
    if (storedHash.isBlank()) return true
    return hashPin(inputPin) == storedHash
  }
}
