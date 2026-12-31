package com.example

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Locale

// ============================================================================
// NAMA FILE : JadwalkuPdfPrinter.kt
// FUNGSI    : Mesin cetak jadwal resmi & simpan PDF asli (A4 Landscape)
//             tanpa HTML & tanpa internet menggunakan PdfDocument + PrintManager.
//             Tampilan tabel matriks NAMA | 1..31 persis format PDF Klinik
//             Utama Rawat Inap Rahayu (header biru muda, L merah teks putih),
//             dilengkapi legenda, ringkasan Lembur/STOR bulan itu, & tanda tangan.
// ============================================================================

object JadwalkuPdfPrinter {
  // Ukuran kertas A4 Landscape dalam satuan PostScript point (1/72 inci)
  private const val PAGE_WIDTH = 842
  private const val PAGE_HEIGHT = 595
  private const val MARGIN_X = 28f
  private const val MARGIN_TOP = 34f

  /**
   * NAMA   : writeMonthlySchedulePdf
   * FUNGSI : Menggambar tabel jadwal bulanan + rekap STOR ke OutputStream PDF.
   */
  fun writeMonthlySchedulePdf(
    output: OutputStream,
    data: JadwalkuBoardData,
    year: Int,
    monthZeroBased: Int,
  ) {
    val pdf = PdfDocument()
    try {
      val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
      val page = pdf.startPage(pageInfo)
      drawSchedulePage(page.canvas, data, year, monthZeroBased)
      pdf.finishPage(page)
      pdf.writeTo(output)
    } finally {
      pdf.close()
    }
  }

  /**
   * NAMA   : printMonthlySchedule
   * FUNGSI : Membuka dialog Cetak / Simpan PDF bawaan Android (PrintManager).
   */
  fun printMonthlySchedule(
    context: Context,
    data: JadwalkuBoardData,
    year: Int,
    monthZeroBased: Int,
  ) {
    val monthTitle = ShiftDateUtils.formatMonthYear(year, monthZeroBased)
      .uppercase(Locale.forLanguageTag("id-ID"))
    val jobName = "Jadwal Security - $monthTitle"
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return

    val adapter = object : PrintDocumentAdapter() {
      override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?,
      ) {
        if (cancellationSignal?.isCanceled == true) {
          callback?.onLayoutCancelled()
          return
        }
        val info = PrintDocumentInfo.Builder("$jobName.pdf")
          .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
          .setPageCount(1)
          .build()
        callback?.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?,
      ) {
        if (destination == null) {
          callback?.onWriteFailed("Tujuan cetak tidak tersedia.")
          return
        }
        try {
          if (cancellationSignal?.isCanceled == true) {
            callback?.onWriteCancelled()
            return
          }
          FileOutputStream(destination.fileDescriptor).use { out ->
            writeMonthlySchedulePdf(out, data, year, monthZeroBased)
          }
          callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback?.onWriteFailed(e.localizedMessage ?: "Gagal mencetak PDF.")
        }
      }
    }

    val attributes = PrintAttributes.Builder()
      .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
      .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
      .build()
    printManager.print(jobName, adapter, attributes)
  }

  private fun drawSchedulePage(
    canvas: Canvas,
    data: JadwalkuBoardData,
    year: Int,
    monthZeroBased: Int,
  ) {
    val idLocale = Locale.forLanguageTag("id-ID")
    val monthTitle = ShiftDateUtils.formatMonthYear(year, monthZeroBased).uppercase(idLocale)
    val totalDays = ShiftDateUtils.daysInMonth(year, monthZeroBased)
    val activeMembers = data.members.filter { it.activeMember }

    // Warna sesuai format PDF resmi Klinik Utama Rawat Inap Rahayu
    val headerBlue = Color.rgb(187, 210, 234) // #BBD2EA
    val liburRed = Color.rgb(214, 31, 31)     // #D61F1F
    val borderDark = Color.rgb(55, 65, 81)
    val overrideAmber = Color.rgb(255, 242, 214)

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 15f
      typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 13f
      typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 9.5f
      typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 9f
      typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val dayNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 8f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
      textAlign = Paint.Align.CENTER
    }
    val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 8.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
      textAlign = Paint.Align.CENTER
    }
    val cellLiburPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 8.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      color = borderDark
      strokeWidth = 0.8f
    }

    // Latar putih penuh
    canvas.drawColor(Color.WHITE)

    // 1. Judul Utama
    val centerX = PAGE_WIDTH / 2f
    var cursorY = MARGIN_TOP + 12f
    canvas.drawText("JADWAL KERJA SECURITY", centerX, cursorY, titlePaint)
    cursorY += 18f
    canvas.drawText(data.config.organizationName.uppercase(idLocale), centerX, cursorY, subTitlePaint)
    cursorY += 16f

    // 2. Dimensi Tabel Matriks
    val tableWidth = PAGE_WIDTH - (MARGIN_X * 2f)
    val nameColWidth = 92f
    val dayColWidth = (tableWidth - nameColWidth) / totalDays.toFloat()
    val headerRowH = 19f
    val dataRowH = 21f
    val startX = MARGIN_X
    val tableTop = cursorY

    // Header Kiri: NAMA (tinggi 2 baris)
    val namaRect = RectF(startX, tableTop, startX + nameColWidth, tableTop + headerRowH * 2f)
    fillPaint.color = headerBlue
    canvas.drawRect(namaRect, fillPaint)
    canvas.drawRect(namaRect, strokePaint)
    canvas.drawText("NAMA", namaRect.centerX(), centeredBaseline(namaRect, headerTextPaint), headerTextPaint)

    // Header Kanan Baris 1: Nama Bulan Tahun
    val monthRect = RectF(startX + nameColWidth, tableTop, startX + tableWidth, tableTop + headerRowH)
    fillPaint.color = headerBlue
    canvas.drawRect(monthRect, fillPaint)
    canvas.drawRect(monthRect, strokePaint)
    canvas.drawText(monthTitle, monthRect.centerX(), centeredBaseline(monthRect, headerTextPaint), headerTextPaint)

    // Header Kanan Baris 2: Tanggal 1..totalDays
    for (day in 1..totalDays) {
      val left = startX + nameColWidth + (day - 1) * dayColWidth
      val rect = RectF(left, tableTop + headerRowH, left + dayColWidth, tableTop + headerRowH * 2f)
      fillPaint.color = headerBlue
      canvas.drawRect(rect, fillPaint)
      canvas.drawRect(rect, strokePaint)
      canvas.drawText("$day", rect.centerX(), centeredBaseline(rect, dayNumPaint), dayNumPaint)
    }

    // 3. Baris Personel
    var rowTop = tableTop + headerRowH * 2f
    val maxRows = 10 // muat nyaman di 1 halaman A4 landscape
    val shownMembers = activeMembers.take(maxRows)
    val overridesMap = data.overridesByDateList

    shownMembers.forEach { member ->
      val nameRect = RectF(startX, rowTop, startX + nameColWidth, rowTop + dataRowH)
      fillPaint.color = Color.WHITE
      canvas.drawRect(nameRect, fillPaint)
      canvas.drawRect(nameRect, strokePaint)
      val displayName = member.fullName.uppercase(idLocale).take(14)
      canvas.drawText(displayName, nameRect.centerX(), centeredBaseline(nameRect, namePaint), namePaint)

      for (day in 1..totalDays) {
        val dateKey = ShiftDateUtils.toDateKey(year, monthZeroBased, day)
        val matchedOv = ShiftEngine.pickOverrideForMember(overridesMap[dateKey].orEmpty(), member.id)
        val info = ShiftEngine.resolveDaySchedule(dateKey, data.config, member.reguIndex, matchedOv, member.id)
        val isLibur = info.effectiveShift == ShiftType.LIBUR
        val isOverride = info.isOverridden && !isLibur

        val left = startX + nameColWidth + (day - 1) * dayColWidth
        val cellRect = RectF(left, rowTop, left + dayColWidth, rowTop + dataRowH)
        fillPaint.color = when {
          isLibur -> liburRed
          isOverride -> overrideAmber
          else -> Color.WHITE
        }
        canvas.drawRect(cellRect, fillPaint)
        canvas.drawRect(cellRect, strokePaint)
        val tp = if (isLibur) cellLiburPaint else cellTextPaint
        canvas.drawText(info.effectiveShift.shortLabel, cellRect.centerX(), centeredBaseline(cellRect, tp), tp)
      }
      rowTop += dataRowH
    }

    // 4. Legenda (Persis PDF)
    val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.DKGRAY
      textSize = 9.5f
      textAlign = Paint.Align.CENTER
    }
    rowTop += 18f
    canvas.drawText("D = Pagi Depan, B = Pagi Belakang, M = Malam, L = Libur   |   Pagi: ${data.config.morningStart}–${data.config.morningEnd}   •   Malam: ${data.config.nightStart}–${data.config.nightEnd}", centerX, rowTop, legendPaint)

    // 5. Rekap Lembur / STOR & Catatan Resign (jika ada di bulan ini)
    val recaps = FieldOpsReportBuilder.buildStorRecap(year, monthZeroBased, data.fieldLogs)
    val monthPrefix = ShiftDateUtils.monthPrefix(year, monthZeroBased)
    val resignLogs = data.fieldLogs.filter { it.dateKey.startsWith(monthPrefix) && it.eventType == FieldEventType.RESIGN.code }
    val leftTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 9f
      textAlign = Paint.Align.LEFT
    }
    val leftBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.LEFT
    }

    // 6. Blok Tanda Tangan di Bagian Bawah Halaman
    val sigY = PAGE_HEIGHT - 88f
    val maxFooterTextY = sigY - 16f

    rowTop += 24f
    if (recaps.isNotEmpty() && rowTop < maxFooterTextY) {
      canvas.drawText("REKAP LEMBUR & BACK-UP (STOR) — $monthTitle", startX, rowTop, leftBoldPaint)
      rowTop += 14f
      recaps.take(8).forEachIndexed { idx, r ->
        if (rowTop < maxFooterTextY) {
          val tgl = r.dates.joinToString(", ") { it.takeLast(2).trimStart('0').ifBlank { "0" } }
          val replaceInfo = if (r.replacedNames.isNotEmpty()) " | Ganti: ${r.replacedNames.joinToString(", ")}" else ""
          val line = "${idx + 1}. ${r.memberName}: ${FieldOpsReportBuilder.formatHours(r.totalHours)} (${r.lemburCount}x Lembur, ${r.backupCount}x Back-up) | Tgl: $tgl | Belum STOR: ${r.belumStorCount}$replaceInfo"
          canvas.drawText(line.take(120), startX, rowTop, leftTextPaint)
          rowTop += 13f
        }
      }
      rowTop += 6f
    }

    if (resignLogs.isNotEmpty() && rowTop < maxFooterTextY) {
      canvas.drawText("CATATAN PERSONEL RESIGN / NONAKTIF:", startX, rowTop, leftBoldPaint)
      rowTop += 14f
      resignLogs.take(4).forEach { log ->
        if (rowTop < maxFooterTextY) {
          canvas.drawText("- ${log.memberName} (${ShiftDateUtils.formatShortDate(log.dateKey)}): ${log.reasonNote.ifBlank { "Resign" }}".take(120), startX, rowTop, leftTextPaint)
          rowTop += 13f
        }
      }
    }

    val leftSigX = startX + 120f
    val rightSigX = PAGE_WIDTH - MARGIN_X - 120f
    val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 9.5f
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("Mengetahui,", leftSigX, sigY, sigPaint)
    canvas.drawText("Pimpinan / Manajemen", leftSigX, sigY + 13f, sigPaint)
    canvas.drawText("( ________________________ )", leftSigX, sigY + 56f, sigPaint)

    canvas.drawText("Dibuat oleh,", rightSigX, sigY, sigPaint)
    canvas.drawText("Koordinator / Danru", rightSigX, sigY + 13f, sigPaint)
    val officer = data.config.trustedOfficerName.ifBlank { "ALDO" }
    canvas.drawText("( $officer )", rightSigX, sigY + 56f, sigPaint)
  }

  private fun centeredBaseline(rect: RectF, paint: Paint): Float {
    val fm = paint.fontMetrics
    return rect.centerY() - (fm.ascent + fm.descent) / 2f
  }
}
