package com.example

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

// ============================================================================
// NAMA FILE : JadwalkuRepository.kt
// FUNGSI    : Database lokal SQLite (Room v4) + DAO + Repository + Backup JSON
//             untuk Jadwalku Security — Klinik Utama Rawat Inap Rahayu.
//             100% offline tanpa Firebase/login Google, mendukung:
//             - Konfigurasi jadwal otomatis 5 hari (D / B / M / M / L)
//             - Struktur personel aktif & riwayat resign/nonaktif
//             - Multi override & lampiran per personel di tanggal yang sama
//             - Catatan kejadian lapangan (Lembur, Back-up, Resign, Tukar) + STOR
//             - Absensi cepat & catatan serah terima harian
//             - Ekspor/Impor cadangan JSON lokal agar data aman saat ganti HP
// ============================================================================

@Dao
interface BoardConfigDao {
  @Query("SELECT * FROM board_config WHERE id = 'board' LIMIT 1")
  fun observeBoardConfig(): Flow<BoardConfig?>

  @Query("SELECT * FROM board_config WHERE id = 'board' LIMIT 1")
  suspend fun getBoardConfigOnce(): BoardConfig?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(config: BoardConfig)
}

@Dao
interface OrgMemberDao {
  @Query("SELECT * FROM org_members ORDER BY activeMember DESC, badgeNumber ASC, fullName ASC")
  fun observeMembers(): Flow<List<OrgMember>>

  @Query("SELECT * FROM org_members ORDER BY activeMember DESC, badgeNumber ASC, fullName ASC")
  suspend fun getAllOnce(): List<OrgMember>

  @Query("SELECT COUNT(*) FROM org_members")
  suspend fun countMembers(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(member: OrgMember)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(members: List<OrgMember>)

  @Query("DELETE FROM org_members WHERE id = :memberId")
  suspend fun deleteById(memberId: String)

  @Query("DELETE FROM org_members")
  suspend fun deleteAll()
}

@Dao
interface DateOverrideDao {
  @Query("SELECT * FROM date_overrides ORDER BY dateKey DESC, id ASC")
  fun observeOverrides(): Flow<List<DateOverride>>

  @Query("SELECT * FROM date_overrides ORDER BY dateKey DESC, id ASC")
  suspend fun getAllOnce(): List<DateOverride>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(override: DateOverride)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(overrides: List<DateOverride>)

  @Query("DELETE FROM date_overrides WHERE id = :overrideId")
  suspend fun deleteById(overrideId: String)

  @Query("DELETE FROM date_overrides")
  suspend fun deleteAll()
}

@Dao
interface FieldLogDao {
  @Query("SELECT * FROM field_logs ORDER BY dateKey DESC, createdAtMillis DESC")
  fun observeFieldLogs(): Flow<List<FieldLog>>

  @Query("SELECT * FROM field_logs ORDER BY dateKey DESC, createdAtMillis DESC")
  suspend fun getAllOnce(): List<FieldLog>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(log: FieldLog)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(logs: List<FieldLog>)

  @Query("UPDATE field_logs SET storStatus = :newStatus WHERE id = :logId")
  suspend fun updateStorStatus(logId: String, newStatus: String)

  @Query("UPDATE field_logs SET storStatus = :newStatus WHERE dateKey LIKE :monthPrefix AND eventType IN ('LEMBUR', 'BACKUP')")
  suspend fun updateMonthStorStatus(monthPrefix: String, newStatus: String)

  @Query("DELETE FROM field_logs WHERE id = :logId")
  suspend fun deleteById(logId: String)

  @Query("DELETE FROM field_logs")
  suspend fun deleteAll()
}

@Dao
interface AttendanceLogDao {
  @Query("SELECT * FROM attendance_logs ORDER BY dateKey DESC, updatedAtMillis DESC")
  fun observeAttendanceLogs(): Flow<List<AttendanceLog>>

  @Query("SELECT * FROM attendance_logs ORDER BY dateKey DESC, updatedAtMillis DESC")
  suspend fun getAllOnce(): List<AttendanceLog>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(log: AttendanceLog)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(logs: List<AttendanceLog>)

  @Query("DELETE FROM attendance_logs WHERE id = :logId")
  suspend fun deleteById(logId: String)

  @Query("DELETE FROM attendance_logs")
  suspend fun deleteAll()
}

@Database(
  entities = [
    BoardConfig::class,
    OrgMember::class,
    DateOverride::class,
    FieldLog::class,
    AttendanceLog::class,
  ],
  version = 4,
  exportSchema = false,
)
abstract class JadwalkuDatabase : RoomDatabase() {
  abstract fun boardConfigDao(): BoardConfigDao
  abstract fun orgMemberDao(): OrgMemberDao
  abstract fun dateOverrideDao(): DateOverrideDao
  abstract fun fieldLogDao(): FieldLogDao
  abstract fun attendanceLogDao(): AttendanceLogDao

  companion object {
    @Volatile
    private var INSTANCE: JadwalkuDatabase? = null

    fun getInstance(context: Context): JadwalkuDatabase =
      INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          JadwalkuDatabase::class.java,
          "jadwalku_security.db",
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
  }
}

class JadwalkuRepository(
  private val database: JadwalkuDatabase,
) {
  private val configDao = database.boardConfigDao()
  private val memberDao = database.orgMemberDao()
  private val overrideDao = database.dateOverrideDao()
  private val fieldLogDao = database.fieldLogDao()
  private val attendanceDao = database.attendanceLogDao()

  fun observeBoardConfig(): Flow<BoardConfig> =
    configDao.observeBoardConfig().map { it ?: BoardConfig() }

  fun observeMembers(): Flow<List<OrgMember>> = memberDao.observeMembers()
  fun observeOverrides(): Flow<List<DateOverride>> = overrideDao.observeOverrides()
  fun observeFieldLogs(): Flow<List<FieldLog>> = fieldLogDao.observeFieldLogs()
  fun observeAttendanceLogs(): Flow<List<AttendanceLog>> = attendanceDao.observeAttendanceLogs()

  suspend fun ensureInitialData(): Result<Unit> = try {
    if (configDao.getBoardConfigOnce() == null) {
      configDao.upsert(BoardConfig())
    }
    if (memberDao.countMembers() == 0) {
      memberDao.upsertAll(defaultMembers())
    }
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun resetToDefaults(): Result<Unit> = try {
    database.withTransaction {
      overrideDao.deleteAll()
      fieldLogDao.deleteAll()
      attendanceDao.deleteAll()
      memberDao.deleteAll()
      configDao.upsert(BoardConfig(updatedAtMillis = System.currentTimeMillis()))
      memberDao.upsertAll(defaultMembers())
    }
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun saveBoardConfig(config: BoardConfig): Result<Unit> = try {
    val cleanOrg = config.organizationName.trim().ifBlank { "Klinik Utama Rawat Inap Rahayu" }.take(80)
    val cleanDate = config.cycleStartDate.trim()
    require(ShiftDateUtils.isValidDateKey(cleanDate)) { "Format tanggal siklus harus YYYY-MM-DD yang valid." }
    require(ShiftDateUtils.isValidClock(config.morningStart)) { "Format jam mulai pagi harus JJ:MM." }
    require(ShiftDateUtils.isValidClock(config.morningEnd)) { "Format jam selesai pagi harus JJ:MM." }
    require(ShiftDateUtils.isValidClock(config.nightStart)) { "Format jam mulai malam harus JJ:MM." }
    require(ShiftDateUtils.isValidClock(config.nightEnd)) { "Format jam selesai malam harus JJ:MM." }

    configDao.upsert(
      config.copy(
        id = "board",
        organizationName = cleanOrg,
        cycleStartDate = cleanDate,
        reminderMinutes = config.reminderMinutes.coerceIn(5, 240),
        selectedRegu = config.selectedRegu.coerceIn(0, 4),
        trustedOfficerName = config.trustedOfficerName.trim().take(80),
        trustedPinHash = config.trustedPinHash.trim().take(128),
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun saveMember(member: OrgMember): Result<Unit> = try {
    val cleanName = member.fullName.trim().take(60)
    val cleanRole = member.roleTitle.trim().take(50)
    require(cleanName.isNotEmpty()) { "Nama personel tidak boleh kosong." }
    require(cleanRole.isNotEmpty()) { "Jabatan personel tidak boleh kosong." }

    val memberId = member.id.ifBlank { "mbr_${UUID.randomUUID().toString().take(8)}" }
    memberDao.upsert(
      member.copy(
        id = memberId,
        fullName = cleanName,
        roleTitle = cleanRole,
        reguIndex = member.reguIndex.coerceIn(0, 4),
        badgeNumber = member.badgeNumber.trim().take(30),
        phoneLabel = member.phoneLabel.trim().take(30),
        rankLevel = member.rankLevel.coerceIn(1, 4),
        resignDate = member.resignDate.trim().take(20),
        resignReason = member.resignReason.trim().take(200),
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  // Tandai personel resign/nonaktif sekaligus mencatat log RESIGN agar mudah diaudit saat STOR
  suspend fun markMemberResigned(
    member: OrgMember,
    resignDate: String,
    reason: String,
    approvedBy: String,
  ): Result<Unit> = try {
    val cleanDate = resignDate.trim().ifBlank { ShiftDateUtils.todayKey() }
    require(ShiftDateUtils.isValidDateKey(cleanDate)) { "Format tanggal resign harus YYYY-MM-DD yang valid." }
    val cleanReason = reason.trim().ifBlank { "Resign / berhenti bertugas" }.take(200)
    memberDao.upsert(
      member.copy(
        activeMember = false,
        resignDate = cleanDate,
        resignReason = cleanReason,
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
    fieldLogDao.upsert(
      FieldLog(
        id = "log_${UUID.randomUUID().toString().take(8)}",
        dateKey = cleanDate,
        eventType = FieldEventType.RESIGN.code,
        memberId = member.id,
        memberName = member.fullName,
        replacedMemberName = "",
        shiftSlotCode = "",
        durationHours = 0.0,
        reasonNote = cleanReason,
        storStatus = StorStatus.TIDAK_PERLU.code,
        approvedBy = approvedBy.trim().take(80),
        createdAtMillis = System.currentTimeMillis(),
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun reactivateMember(member: OrgMember): Result<Unit> = try {
    memberDao.upsert(
      member.copy(
        activeMember = true,
        resignDate = "",
        resignReason = "",
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun deleteMember(memberId: String): Result<Unit> = try {
    require(memberId.isNotBlank()) { "ID anggota tidak valid." }
    memberDao.deleteById(memberId)
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  // Tukar fase rotasi dua personel secara atomik dalam satu transaksi database
  suspend fun swapMemberPhases(first: OrgMember, second: OrgMember): Result<Unit> = try {
    require(first.id != second.id) { "Pilih dua personel yang berbeda." }
    val now = System.currentTimeMillis()
    database.withTransaction {
      memberDao.upsert(first.copy(reguIndex = second.reguIndex, updatedAtMillis = now))
      memberDao.upsert(second.copy(reguIndex = first.reguIndex, updatedAtMillis = now))
    }
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun saveDateOverride(override: DateOverride): Result<Unit> = try {
    val key = override.dateKey.trim()
    require(ShiftDateUtils.isValidDateKey(key)) { "Format tanggal lampiran harus YYYY-MM-DD yang valid." }

    val validShiftCodes = setOf(
      "", "PAGI_DEPAN", "PAGI_BELAKANG", "MALAM_1", "MALAM_2", "LIBUR", "IZIN", "SAKIT", "TUKAR",
    )
    val shiftCode = override.shiftCodeOverride.trim().uppercase().takeIf { it in validShiftCodes } ?: ""
    val statusCode = OverrideStatus.fromCode(override.statusLabel).code
    val targetId = override.targetMemberId.trim().take(40)
    val recordId = override.id.ifBlank { DateOverride.makeId(key, targetId) }

    overrideDao.upsert(
      override.copy(
        id = recordId,
        dateKey = key,
        shiftCodeOverride = shiftCode,
        targetMemberId = targetId,
        attachmentLabel = override.attachmentLabel.trim().take(100),
        attachmentNote = override.attachmentNote.trim().take(500),
        swapWithName = override.swapWithName.trim().take(80),
        approvedBy = override.approvedBy.trim().take(80),
        statusLabel = statusCode,
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun deleteDateOverride(overrideId: String): Result<Unit> = try {
    require(overrideId.isNotBlank()) { "ID lampiran tidak valid." }
    overrideDao.deleteById(overrideId)
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun saveFieldLog(log: FieldLog): Result<Unit> = try {
    val cleanDate = log.dateKey.trim()
    require(ShiftDateUtils.isValidDateKey(cleanDate)) { "Format tanggal kejadian harus YYYY-MM-DD yang valid." }
    val cleanName = log.memberName.trim().take(60)
    require(cleanName.isNotEmpty()) { "Nama personel tidak boleh kosong." }
    val event = FieldEventType.fromCode(log.eventType)
    val hours = if (event.countsForStor) log.durationHours.coerceIn(0.5, 48.0) else 0.0
    val storCode = if (event.countsForStor) {
      StorStatus.fromCode(log.storStatus).takeIf { it != StorStatus.TIDAK_PERLU }?.code
        ?: StorStatus.BELUM_STOR.code
    } else {
      StorStatus.TIDAK_PERLU.code
    }
    val logId = log.id.ifBlank { "log_${UUID.randomUUID().toString().take(8)}" }

    fieldLogDao.upsert(
      log.copy(
        id = logId,
        dateKey = cleanDate,
        eventType = event.code,
        memberId = log.memberId.trim().take(40),
        memberName = cleanName,
        replacedMemberName = log.replacedMemberName.trim().take(60),
        shiftSlotCode = log.shiftSlotCode.trim().take(10),
        durationHours = hours,
        reasonNote = log.reasonNote.trim().take(500),
        storStatus = storCode,
        approvedBy = log.approvedBy.trim().take(80),
        createdAtMillis = if (log.id.isBlank()) System.currentTimeMillis() else log.createdAtMillis,
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun toggleStorStatus(log: FieldLog): Result<Unit> = try {
    val event = FieldEventType.fromCode(log.eventType)
    require(event.countsForStor) { "Catatan ini tidak termasuk item STOR." }
    val next = if (log.storStatus == StorStatus.SUDAH_STOR.code) {
      StorStatus.BELUM_STOR.code
    } else {
      StorStatus.SUDAH_STOR.code
    }
    fieldLogDao.updateStorStatus(log.id, next)
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun markMonthAllStorDone(year: Int, monthZeroBased: Int): Result<Unit> = try {
    val prefix = "${ShiftDateUtils.monthPrefix(year, monthZeroBased)}%"
    fieldLogDao.updateMonthStorStatus(prefix, StorStatus.SUDAH_STOR.code)
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun deleteFieldLog(logId: String): Result<Unit> = try {
    require(logId.isNotBlank()) { "ID log tidak valid." }
    fieldLogDao.deleteById(logId)
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun saveAttendance(log: AttendanceLog): Result<Unit> = try {
    val cleanDate = log.dateKey.trim()
    require(ShiftDateUtils.isValidDateKey(cleanDate)) { "Format tanggal absensi harus YYYY-MM-DD." }
    require(log.memberId.isNotBlank()) { "Personel absensi tidak valid." }
    val status = AttendanceStatus.fromCode(log.statusCode)
    val id = AttendanceLog.makeId(cleanDate, log.memberId)

    attendanceDao.upsert(
      log.copy(
        id = id,
        dateKey = cleanDate,
        memberId = log.memberId.trim().take(40),
        memberName = log.memberName.trim().take(60),
        shiftCode = log.shiftCode.trim().take(12),
        statusCode = status.code,
        checkInClock = log.checkInClock.trim().ifBlank { ShiftDateUtils.clockNow() }.take(10),
        handoverNote = log.handoverNote.trim().take(300),
        updatedAtMillis = System.currentTimeMillis(),
      ),
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  // --------------------------------------------------------------------------
  // CADANGAN & PEMULIHAN JSON LOKAL (TANPA INTERNET / TANPA HTML)
  // --------------------------------------------------------------------------
  suspend fun exportBackupJson(): Result<String> = try {
    val config = configDao.getBoardConfigOnce() ?: BoardConfig()
    val members = memberDao.getAllOnce()
    val overrides = overrideDao.getAllOnce()
    val fieldLogs = fieldLogDao.getAllOnce()
    val attendances = attendanceDao.getAllOnce()

    val root = JSONObject().apply {
      put("formatVersion", 1)
      put("exportedAtMillis", System.currentTimeMillis())
      put("config", JSONObject().apply {
        put("organizationName", config.organizationName)
        put("cycleStartDate", config.cycleStartDate)
        put("morningStart", config.morningStart)
        put("morningEnd", config.morningEnd)
        put("nightStart", config.nightStart)
        put("nightEnd", config.nightEnd)
        put("reminderMinutes", config.reminderMinutes)
        put("reminderActive", config.reminderActive)
        put("trustedOfficerName", config.trustedOfficerName)
        put("trustedPinHash", config.trustedPinHash)
        put("selectedRegu", config.selectedRegu)
      })
      put("members", JSONArray().apply {
        members.forEach { m ->
          put(JSONObject().apply {
            put("id", m.id)
            put("fullName", m.fullName)
            put("roleTitle", m.roleTitle)
            put("reguIndex", m.reguIndex)
            put("badgeNumber", m.badgeNumber)
            put("phoneLabel", m.phoneLabel)
            put("rankLevel", m.rankLevel)
            put("trustedOfficer", m.trustedOfficer)
            put("activeMember", m.activeMember)
            put("resignDate", m.resignDate)
            put("resignReason", m.resignReason)
            put("updatedAtMillis", m.updatedAtMillis)
          })
        }
      })
      put("overrides", JSONArray().apply {
        overrides.forEach { o ->
          put(JSONObject().apply {
            put("id", o.id)
            put("dateKey", o.dateKey)
            put("shiftCodeOverride", o.shiftCodeOverride)
            put("targetMemberId", o.targetMemberId)
            put("attachmentLabel", o.attachmentLabel)
            put("attachmentNote", o.attachmentNote)
            put("swapWithName", o.swapWithName)
            put("approvedBy", o.approvedBy)
            put("statusLabel", o.statusLabel)
            put("updatedAtMillis", o.updatedAtMillis)
          })
        }
      })
      put("fieldLogs", JSONArray().apply {
        fieldLogs.forEach { l ->
          put(JSONObject().apply {
            put("id", l.id)
            put("dateKey", l.dateKey)
            put("eventType", l.eventType)
            put("memberId", l.memberId)
            put("memberName", l.memberName)
            put("replacedMemberName", l.replacedMemberName)
            put("shiftSlotCode", l.shiftSlotCode)
            put("durationHours", l.durationHours)
            put("reasonNote", l.reasonNote)
            put("storStatus", l.storStatus)
            put("approvedBy", l.approvedBy)
            put("createdAtMillis", l.createdAtMillis)
          })
        }
      })
      put("attendanceLogs", JSONArray().apply {
        attendances.forEach { a ->
          put(JSONObject().apply {
            put("id", a.id)
            put("dateKey", a.dateKey)
            put("memberId", a.memberId)
            put("memberName", a.memberName)
            put("shiftCode", a.shiftCode)
            put("statusCode", a.statusCode)
            put("checkInClock", a.checkInClock)
            put("handoverNote", a.handoverNote)
            put("updatedAtMillis", a.updatedAtMillis)
          })
        }
      })
    }
    Result.success(root.toString(2))
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  suspend fun importBackupJson(jsonText: String): Result<String> = try {
    val root = JSONObject(jsonText)
    require(root.has("config") && root.has("members")) { "File cadangan tidak valid." }

    val cfgObj = root.getJSONObject("config")
    val parsedConfig = BoardConfig(
      id = "board",
      organizationName = cfgObj.optString("organizationName", "Klinik Utama Rawat Inap Rahayu").take(80),
      cycleStartDate = cfgObj.optString("cycleStartDate", "2027-01-01").takeIf { ShiftDateUtils.isValidDateKey(it) } ?: "2027-01-01",
      morningStart = cfgObj.optString("morningStart", "07:00").takeIf { ShiftDateUtils.isValidClock(it) } ?: "07:00",
      morningEnd = cfgObj.optString("morningEnd", "19:00").takeIf { ShiftDateUtils.isValidClock(it) } ?: "19:00",
      nightStart = cfgObj.optString("nightStart", "19:00").takeIf { ShiftDateUtils.isValidClock(it) } ?: "19:00",
      nightEnd = cfgObj.optString("nightEnd", "07:00").takeIf { ShiftDateUtils.isValidClock(it) } ?: "07:00",
      reminderMinutes = cfgObj.optInt("reminderMinutes", 30).coerceIn(5, 240),
      reminderActive = cfgObj.optBoolean("reminderActive", true),
      trustedOfficerName = cfgObj.optString("trustedOfficerName", "ALDO").take(80),
      trustedPinHash = cfgObj.optString("trustedPinHash", "").take(128),
      selectedRegu = cfgObj.optInt("selectedRegu", 3).coerceIn(0, 4),
      updatedAtMillis = System.currentTimeMillis(),
    )

    val membersArr = root.getJSONArray("members")
    val members = buildList {
      for (i in 0 until membersArr.length()) {
        val o = membersArr.getJSONObject(i)
        val name = o.optString("fullName").trim()
        if (name.isEmpty()) continue
        add(
          OrgMember(
            id = o.optString("id").ifBlank { "mbr_${UUID.randomUUID().toString().take(8)}" },
            fullName = name.take(60),
            roleTitle = o.optString("roleTitle", "Petugas Security").take(50),
            reguIndex = o.optInt("reguIndex", 0).coerceIn(0, 4),
            badgeNumber = o.optString("badgeNumber").take(30),
            phoneLabel = o.optString("phoneLabel").take(30),
            rankLevel = o.optInt("rankLevel", 4).coerceIn(1, 4),
            trustedOfficer = o.optBoolean("trustedOfficer", false),
            activeMember = o.optBoolean("activeMember", true),
            resignDate = o.optString("resignDate").take(20),
            resignReason = o.optString("resignReason").take(200),
            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis()),
          ),
        )
      }
    }
    require(members.isNotEmpty()) { "File cadangan tidak memiliki data personel." }

    val overridesArr = root.optJSONArray("overrides") ?: JSONArray()
    val overrides = buildList {
      for (i in 0 until overridesArr.length()) {
        val o = overridesArr.getJSONObject(i)
        val key = o.optString("dateKey").trim()
        if (!ShiftDateUtils.isValidDateKey(key)) continue
        val target = o.optString("targetMemberId").take(40)
        add(
          DateOverride(
            id = o.optString("id").ifBlank { DateOverride.makeId(key, target) },
            dateKey = key,
            shiftCodeOverride = o.optString("shiftCodeOverride").take(20),
            targetMemberId = target,
            attachmentLabel = o.optString("attachmentLabel").take(100),
            attachmentNote = o.optString("attachmentNote").take(500),
            swapWithName = o.optString("swapWithName").take(80),
            approvedBy = o.optString("approvedBy").take(80),
            statusLabel = OverrideStatus.fromCode(o.optString("statusLabel")).code,
            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis()),
          ),
        )
      }
    }

    val logsArr = root.optJSONArray("fieldLogs") ?: JSONArray()
    val logs = buildList {
      for (i in 0 until logsArr.length()) {
        val o = logsArr.getJSONObject(i)
        val key = o.optString("dateKey").trim()
        if (!ShiftDateUtils.isValidDateKey(key)) continue
        add(
          FieldLog(
            id = o.optString("id").ifBlank { "log_${UUID.randomUUID().toString().take(8)}" },
            dateKey = key,
            eventType = FieldEventType.fromCode(o.optString("eventType")).code,
            memberId = o.optString("memberId").take(40),
            memberName = o.optString("memberName").take(60),
            replacedMemberName = o.optString("replacedMemberName").take(60),
            shiftSlotCode = o.optString("shiftSlotCode").take(10),
            durationHours = o.optDouble("durationHours", 0.0).coerceIn(0.0, 48.0),
            reasonNote = o.optString("reasonNote").take(500),
            storStatus = StorStatus.fromCode(o.optString("storStatus")).code,
            approvedBy = o.optString("approvedBy").take(80),
            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
          ),
        )
      }
    }

    val attArr = root.optJSONArray("attendanceLogs") ?: JSONArray()
    val attendances = buildList {
      for (i in 0 until attArr.length()) {
        val o = attArr.getJSONObject(i)
        val key = o.optString("dateKey").trim()
        val mid = o.optString("memberId").trim()
        if (!ShiftDateUtils.isValidDateKey(key) || mid.isEmpty()) continue
        add(
          AttendanceLog(
            id = o.optString("id").ifBlank { AttendanceLog.makeId(key, mid) },
            dateKey = key,
            memberId = mid.take(40),
            memberName = o.optString("memberName").take(60),
            shiftCode = o.optString("shiftCode").take(12),
            statusCode = AttendanceStatus.fromCode(o.optString("statusCode")).code,
            checkInClock = o.optString("checkInClock").take(10),
            handoverNote = o.optString("handoverNote").take(300),
            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis()),
          ),
        )
      }
    }

    database.withTransaction {
      overrideDao.deleteAll()
      fieldLogDao.deleteAll()
      attendanceDao.deleteAll()
      memberDao.deleteAll()
      configDao.upsert(parsedConfig)
      memberDao.upsertAll(members)
      if (overrides.isNotEmpty()) overrideDao.upsertAll(overrides)
      if (logs.isNotEmpty()) fieldLogDao.upsertAll(logs)
      if (attendances.isNotEmpty()) attendanceDao.upsertAll(attendances)
    }

    Result.success("Pulih: ${members.size} personel, ${logs.size} log lapangan, ${overrides.size} lampiran.")
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  // Data awal persis sesuai PDF Jadwal Kerja Security - Klinik Utama Rawat Inap Rahayu (Januari 2027)
  private fun defaultMembers(): List<OrgMember> {
    val now = System.currentTimeMillis()
    return listOf(
      OrgMember("seed_1", "ALDO", "Koordinator / Danru", 3, "SEC-01", "HT CH-1", 2, trustedOfficer = true, activeMember = true, updatedAtMillis = now),
      OrgMember("seed_2", "GIFARI", "Petugas Security", 0, "SEC-02", "HT CH-1", 4, trustedOfficer = false, activeMember = true, updatedAtMillis = now),
      OrgMember("seed_3", "BIMA", "Petugas Security", 1, "SEC-03", "HT CH-1", 4, trustedOfficer = false, activeMember = true, updatedAtMillis = now),
      OrgMember("seed_4", "RAMA", "Petugas Security", 4, "SEC-04", "HT CH-1", 4, trustedOfficer = false, activeMember = true, updatedAtMillis = now),
      OrgMember("seed_5", "THOMAS", "Wakaru / Pihak Kepercayaan", 2, "SEC-05", "HT CH-1", 3, trustedOfficer = true, activeMember = true, updatedAtMillis = now),
    )
  }
}
