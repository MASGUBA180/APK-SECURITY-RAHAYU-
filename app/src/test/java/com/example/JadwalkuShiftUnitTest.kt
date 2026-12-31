package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

// ============================================================================
// NAMA FILE : JadwalkuShiftUnitTest.kt
// FUNGSI    : Pengujian unit lokal lengkap untuk:
//             1. Kecocokan 100% jadwal Januari 2027 dengan PDF Klinik Rahayu
//             2. Rotasi berkelanjutan lintas bulan (Jan -> Feb -> Mar & kabisat)
//             3. Multi-override per personel pada tanggal yang sama
//             4. Validasi tanggal kalender ketat & hashing PIN
//             5. Rekap Lembur / Back-up / Resign untuk laporan STOR
// ============================================================================
class JadwalkuShiftUnitTest {

  private fun rowCodesForJan2027(reguIndex: Int): String =
    (1..31).joinToString("") { day ->
      val key = ShiftDateUtils.toDateKey(2027, Calendar.JANUARY, day)
      ShiftEngine.computeShiftForRegu("2027-01-01", reguIndex, key).first.shortLabel
    }

  @Test
  fun january2027MatchesPdfExactlyForAllFiveGuards() {
    assertEquals("MLDBMM" + "LDBMM" + "LDBMM" + "LDBMM" + "LDBMM" + "LDBMM", rowCodesForJan2027(3)) // ALDO
    assertEquals("DBMML" + "DBMML" + "DBMML" + "DBMML" + "DBMML" + "DBMML" + "D", rowCodesForJan2027(0)) // GIFARI
    assertEquals("BMML" + "DBMML" + "DBMML" + "DBMML" + "DBMML" + "DBMML" + "DB", rowCodesForJan2027(1)) // BIMA
    assertEquals("LDBMM" + "LDBMM" + "LDBMM" + "LDBMM" + "LDBMM" + "LDBMM" + "L", rowCodesForJan2027(4)) // RAMA
    assertEquals("MML" + "DBMML" + "DBMML" + "DBMML" + "DBMML" + "DBMML" + "DBM", rowCodesForJan2027(2)) // THOMAS
  }

  @Test
  fun rotationContinuesSeamlesslyAcrossNextMonthsAndLeapYear() {
    // 31 Jan 2027 untuk GIFARI (regu 0) = D -> maka 1 Feb 2027 wajib B -> 2 Feb = M
    assertEquals(ShiftType.PAGI_DEPAN, ShiftEngine.computeShiftForRegu("2027-01-01", 0, "2027-01-31").first)
    assertEquals(ShiftType.PAGI_BELAKANG, ShiftEngine.computeShiftForRegu("2027-01-01", 0, "2027-02-01").first)
    assertEquals(ShiftType.MALAM_1, ShiftEngine.computeShiftForRegu("2027-01-01", 0, "2027-02-02").first)

    // Setiap hari sepanjang 2027-2028 seluruh 5 slot tetap terisi tepat 1 orang
    for (month in listOf(Calendar.JANUARY, Calendar.FEBRUARY, Calendar.MARCH)) {
      val days = ShiftDateUtils.daysInMonth(2028, month) // termasuk 29 Feb 2028
      for (day in 1..days) {
        val key = ShiftDateUtils.toDateKey(2028, month, day)
        val shifts = (0 until 5).map { regu ->
          ShiftEngine.computeShiftForRegu("2027-01-01", regu, key).first
        }.toSet()
        assertEquals(ShiftType.ROTATION_CYCLE.toSet(), shifts)
      }
    }
  }

  @Test
  fun multipleOverridesOnSameDateDoNotCollide() {
    val config = BoardConfig()
    val aldoOverride = DateOverride(
      id = DateOverride.makeId("2027-01-03", "seed_1"),
      dateKey = "2027-01-03",
      shiftCodeOverride = ShiftType.SAKIT.code,
      targetMemberId = "seed_1",
      attachmentLabel = "Surat Sakit ALDO",
    )
    val gifariOverride = DateOverride(
      id = DateOverride.makeId("2027-01-03", "seed_2"),
      dateKey = "2027-01-03",
      shiftCodeOverride = ShiftType.IZIN.code,
      targetMemberId = "seed_2",
      attachmentLabel = "Izin GIFARI",
    )
    val dayList = listOf(aldoOverride, gifariOverride)

    val aldo = ShiftEngine.resolveDaySchedule("2027-01-03", config, 3, ShiftEngine.pickOverrideForMember(dayList, "seed_1"), "seed_1")
    val gifari = ShiftEngine.resolveDaySchedule("2027-01-03", config, 0, ShiftEngine.pickOverrideForMember(dayList, "seed_2"), "seed_2")
    val bima = ShiftEngine.resolveDaySchedule("2027-01-03", config, 1, ShiftEngine.pickOverrideForMember(dayList, "seed_3"), "seed_3")

    assertEquals(ShiftType.SAKIT, aldo.effectiveShift)
    assertEquals(ShiftType.IZIN, gifari.effectiveShift)
    assertEquals(ShiftType.MALAM_2, bima.effectiveShift)
    assertFalse(bima.hasAttachment)
  }

  @Test
  fun storRecapCalculatesOvertimeHoursAndResignNotesProperly() {
    val logs = listOf(
      FieldLog(
        id = "l1",
        dateKey = "2027-02-04",
        eventType = FieldEventType.LEMBUR.code,
        memberId = "seed_2",
        memberName = "GIFARI",
        replacedMemberName = "RAMA",
        shiftSlotCode = "M",
        durationHours = 12.0,
        reasonNote = "Gantikan RAMA resign",
        storStatus = StorStatus.BELUM_STOR.code,
      ),
      FieldLog(
        id = "l2",
        dateKey = "2027-02-09",
        eventType = FieldEventType.BACKUP.code,
        memberId = "seed_2",
        memberName = "GIFARI",
        replacedMemberName = "RAMA",
        shiftSlotCode = "D",
        durationHours = 8.0,
        storStatus = StorStatus.SUDAH_STOR.code,
      ),
      FieldLog(
        id = "l3",
        dateKey = "2027-02-01",
        eventType = FieldEventType.RESIGN.code,
        memberId = "seed_4",
        memberName = "RAMA",
        reasonNote = "Pindah kota",
        storStatus = StorStatus.TIDAK_PERLU.code,
      ),
    )
    val members = listOf(
      OrgMember("seed_4", "RAMA", "Petugas Security", 4, activeMember = false, resignDate = "2027-02-01", resignReason = "Pindah kota"),
    )

    val recaps = FieldOpsReportBuilder.buildStorRecap(2027, Calendar.FEBRUARY, logs)
    assertEquals(1, recaps.size)
    assertEquals("GIFARI", recaps[0].memberName)
    assertEquals(20.0, recaps[0].totalHours, 0.01)
    assertEquals(1, recaps[0].lemburCount)
    assertEquals(1, recaps[0].backupCount)
    assertEquals(1, recaps[0].belumStorCount)
    assertEquals(1, recaps[0].sudahStorCount)

    val reportText = FieldOpsReportBuilder.formatStorReportText("Klinik Rahayu", 2027, Calendar.FEBRUARY, logs, members)
    assertTrue(reportText.contains("GIFARI"))
    assertTrue(reportText.contains("20 jam"))
    assertTrue(reportText.contains("RAMA"))
    assertTrue(reportText.contains("Belum STOR: 1"))
  }

  @Test
  fun pinHashVerificationWorksSafely() {
    val hash = SecurityPinHelper.hashPin("4826")
    assertTrue(hash.length == 64)
    assertTrue(SecurityPinHelper.verifyPin("4826", hash))
    assertFalse(SecurityPinHelper.verifyPin("1234", hash))
  }

  @Test
  fun strictDateValidationRejectsImpossibleDates() {
    assertTrue(ShiftDateUtils.isValidDateKey("2027-01-01"))
    assertTrue(ShiftDateUtils.isValidDateKey("2028-02-29"))
    assertFalse(ShiftDateUtils.isValidDateKey("2027-02-30"))
    assertFalse(ShiftDateUtils.isValidDateKey("2027-13-01"))
    assertFalse(ShiftDateUtils.isValidDateKey("2027-00-10"))
    assertFalse(ShiftDateUtils.isValidDateKey("01-01-2027"))
  }
}
