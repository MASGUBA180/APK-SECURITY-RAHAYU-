package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrassAccent
import com.example.ui.theme.BrassOnAccent
import com.example.ui.theme.BrassSoft
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MatrixLiburBg
import com.example.ui.theme.MatrixLiburFg
import com.example.ui.theme.ShiftMalamBg
import com.example.ui.theme.ShiftMalamFg
import com.example.ui.theme.ShiftOverrideBg
import com.example.ui.theme.ShiftOverrideFg
import com.example.ui.theme.ShiftPagiBelakangBg
import com.example.ui.theme.ShiftPagiBelakangFg
import com.example.ui.theme.ShiftPagiDepanBg
import com.example.ui.theme.ShiftPagiDepanFg
import java.util.Locale

// ============================================================================
// NAMA FILE : JadwalkuFieldOps.kt
// FUNGSI    : Fitur operasional lapangan lengkap untuk Jadwalku Security:
//             1. Helper Bagikan & Salin Teks Polos (WhatsApp / Manajemen)
//             2. FieldOpsStorScreen (Rekap Lembur, Back-up, Resign & Checklist STOR)
//             3. FieldLogEditorSheet (Form Catat Lembur/Back-up/Resign/Tukar/Izin)
//             4. ResignMemberDialog (Tandai Personel Resign + Riwayat Otomatis)
//             5. QuickAttendanceSheet (Absensi Cepat & Catatan Serah Terima Shift)
// ============================================================================

/** NAMA: sharePlainText — FUNGSI: Membagikan teks polos (bukan HTML) lewat Share Sheet Android. */
fun sharePlainText(context: Context, subject: String, body: String) {
  runCatching {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, subject)
      putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, subject))
  }
}

/** NAMA: copyPlainText — FUNGSI: Menyalin laporan teks polos ke clipboard HP. */
fun copyPlainText(context: Context, label: String, body: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  clipboard.setPrimaryClip(ClipData.newPlainText(label, body))
}

private enum class StorFilter(val label: String) {
  ALL("Semua"),
  BELUM_STOR("Belum STOR"),
  SUDAH_STOR("Sudah STOR"),
  LEMBUR("Lembur"),
  BACKUP("Back-up"),
  RESIGN("Resign"),
}

private fun eventBadgeColors(type: FieldEventType): Pair<Color, Color> = when (type) {
  FieldEventType.LEMBUR -> BrassSoft to BrassOnAccent
  FieldEventType.BACKUP -> ShiftPagiBelakangBg to ShiftPagiBelakangFg
  FieldEventType.RESIGN -> MatrixLiburBg to MatrixLiburFg
  FieldEventType.TUKAR_SHIFT -> ShiftMalamBg to ShiftMalamFg
  FieldEventType.IZIN_SAKIT -> ShiftOverrideBg to ShiftOverrideFg
  FieldEventType.CATATAN -> ShiftPagiDepanBg to ShiftPagiDepanFg
}

// ----------------------------------------------------------------------------
// 1. LAYAR UTAMA REKAP LEMBUR, RESIGN & STOR
// ----------------------------------------------------------------------------
/** NAMA: FieldOpsStorScreen — FUNGSI: Rekap lembur per personel untuk STOR & log kejadian lapangan. */
@Composable
fun FieldOpsStorScreen(
  data: JadwalkuBoardData,
  visibleYear: Int,
  visibleMonth: Int,
  trustedUnlocked: Boolean,
  onChangeMonth: (Int) -> Unit,
  onOpenAddLog: (FieldEventType) -> Unit,
  onEditLog: (FieldLog) -> Unit,
  onToggleStor: (FieldLog) -> Unit,
  onMarkAllStorDone: () -> Unit,
  onDeleteLog: (FieldLog) -> Unit,
  onShowToast: (String) -> Unit,
) {
  val context = LocalContext.current
  val monthPrefix = ShiftDateUtils.monthPrefix(visibleYear, visibleMonth)
  val monthTitle = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth)
    .uppercase(Locale.forLanguageTag("id-ID"))

  var selectedFilter by remember { mutableStateOf(StorFilter.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var showMarkAllConfirm by remember { mutableStateOf(false) }
  var logPendingDelete by remember { mutableStateOf<FieldLog?>(null) }

  val monthLogs = remember(data.fieldLogs, monthPrefix) {
    data.fieldLogs.filter { it.dateKey.startsWith(monthPrefix) }
  }
  val recaps = remember(data.fieldLogs, visibleYear, visibleMonth) {
    FieldOpsReportBuilder.buildStorRecap(visibleYear, visibleMonth, data.fieldLogs)
  }
  val totalHours = remember(recaps) { recaps.sumOf { it.totalHours } }
  val totalBelumStor = remember(recaps) { recaps.sumOf { it.belumStorCount } }
  val totalSudahStor = remember(recaps) { recaps.sumOf { it.sudahStorCount } }
  val resignCount = remember(monthLogs) {
    monthLogs.count { it.eventType == FieldEventType.RESIGN.code }
  }

  val filteredLogs = remember(monthLogs, selectedFilter, searchQuery) {
    val q = searchQuery.trim().lowercase(Locale.forLanguageTag("id-ID"))
    monthLogs.filter { log ->
      val matchFilter = when (selectedFilter) {
        StorFilter.ALL -> true
        StorFilter.BELUM_STOR -> log.storStatus == StorStatus.BELUM_STOR.code
        StorFilter.SUDAH_STOR -> log.storStatus == StorStatus.SUDAH_STOR.code
        StorFilter.LEMBUR -> log.eventType == FieldEventType.LEMBUR.code
        StorFilter.BACKUP -> log.eventType == FieldEventType.BACKUP.code
        StorFilter.RESIGN -> log.eventType == FieldEventType.RESIGN.code
      }
      val matchQuery = q.isEmpty() ||
        log.memberName.lowercase(Locale.forLanguageTag("id-ID")).contains(q) ||
        log.replacedMemberName.lowercase(Locale.forLanguageTag("id-ID")).contains(q) ||
        log.reasonNote.lowercase(Locale.forLanguageTag("id-ID")).contains(q)
      matchFilter && matchQuery
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header Bulan + Tombol Bagikan / Salin Rekap STOR
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(onClick = { onChangeMonth(-1) }, modifier = Modifier.testTag("stor_prev_month")) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Bulan sebelumnya")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
              Text("Lembur, Resign & STOR", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(monthTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { onChangeMonth(1) }, modifier = Modifier.testTag("stor_next_month")) {
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Bulan berikutnya")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            val todayCal = ShiftDateUtils.todayCalendar()
            val isThisMonth = visibleYear == todayCal.get(java.util.Calendar.YEAR) &&
              visibleMonth == todayCal.get(java.util.Calendar.MONTH)
            FilterChip(
              selected = isThisMonth,
              onClick = {
                val delta = (todayCal.get(java.util.Calendar.YEAR) - visibleYear) * 12 +
                  (todayCal.get(java.util.Calendar.MONTH) - visibleMonth)
                if (delta != 0) onChangeMonth(delta)
              },
              label = { Text("Bulan Ini") },
            )
            FilterChip(
              selected = false,
              onClick = { onChangeMonth(1) },
              label = { Text("Bulan Depan +1") },
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                val text = FieldOpsReportBuilder.formatStorReportText(
                  data.config.organizationName, visibleYear, visibleMonth, data.fieldLogs, data.members,
                )
                sharePlainText(context, "Rekap Lembur & STOR $monthTitle", text)
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("share_stor_report_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Bagikan STOR", maxLines = 1)
            }
            OutlinedButton(
              onClick = {
                val text = FieldOpsReportBuilder.formatStorReportText(
                  data.config.organizationName, visibleYear, visibleMonth, data.fieldLogs, data.members,
                )
                copyPlainText(context, "Rekap STOR $monthTitle", text)
                onShowToast("Rekap STOR $monthTitle disalin ke clipboard.")
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("copy_stor_report_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Salin Teks", maxLines = 1)
            }
          }
        }
      }
    }

    // Ringkasan KPI Bulanan STOR
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StorMiniStat("Total Jam", FieldOpsReportBuilder.formatHours(totalHours).replace(" jam", "j"), ShiftPagiBelakangBg, ShiftPagiBelakangFg, Modifier.weight(1f))
        StorMiniStat("Belum STOR", "$totalBelumStor", BrassSoft, BrassOnAccent, Modifier.weight(1f))
        StorMiniStat("Sudah STOR", "$totalSudahStor", ShiftPagiDepanBg, ShiftPagiDepanFg, Modifier.weight(1f))
        StorMiniStat("Resign", "$resignCount", MatrixLiburBg, MatrixLiburFg, Modifier.weight(1f))
      }
    }

    // Ringkasan Siapa Yang Lembur (Rekap Per Personel untuk Cek STOR)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Rekap Lembur Per Personel", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "Cek cepat saat STOR siapa yang lembur & back-up",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (totalBelumStor > 0 && trustedUnlocked) {
              TextButton(
                onClick = { showMarkAllConfirm = true },
                modifier = Modifier.height(48.dp).testTag("mark_all_stor_button"),
              ) {
                Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("STOR Semua")
              }
            }
          }

          if (recaps.isEmpty()) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Belum ada lembur / back-up di bulan $monthTitle. Ketuk tombol + untuk mencatat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp),
              )
            }
          } else {
            recaps.forEachIndexed { index, r ->
              if (index > 0) HorizontalDivider()
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(r.memberName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  val datesText = r.dates.joinToString(", ") { it.takeLast(2).trimStart('0').ifBlank { "0" } }
                  Text(
                    text = "${r.lemburCount}x Lembur • ${r.backupCount}x Back-up • Tgl: $datesText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (r.replacedNames.isNotEmpty()) {
                    Text(
                      text = "Menggantikan: ${r.replacedNames.joinToString(", ")}",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Surface(shape = RoundedCornerShape(8.dp), color = ShiftPagiBelakangBg) {
                    Text(
                      text = FieldOpsReportBuilder.formatHours(r.totalHours),
                      fontFamily = JetBrainsMonoFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                      color = ShiftPagiBelakangFg,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                  Text(
                    text = if (r.belumStorCount > 0) "${r.belumStorCount} belum STOR" else "Semua STOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (r.belumStorCount > 0) ShiftOverrideFg else ShiftPagiDepanFg,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Filter + Pencarian Log Lapangan
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Cari nama personel, pengganti, atau alasan") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
              }
            }
          },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("stor_search_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          StorFilter.entries.forEach { filter ->
            FilterChip(
              selected = selectedFilter == filter,
              onClick = { selectedFilter = filter },
              label = { Text(filter.label) },
            )
          }
        }
      }
    }

    // Daftar Cepat Tombol Tambah
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { onOpenAddLog(FieldEventType.LEMBUR) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("quick_add_lembur_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Catat Lembur", maxLines = 1)
        }
        OutlinedButton(
          onClick = { onOpenAddLog(FieldEventType.BACKUP) },
          modifier = Modifier.weight(1f).height(48.dp).testTag("quick_add_backup_button"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Back-up / Izin", maxLines = 1)
        }
      }
    }

    if (filteredLogs.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Text(
            text = "Tidak ada catatan lapangan yang cocok pada filter ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(20.dp),
          )
        }
      }
    } else {
      items(filteredLogs, key = { it.id }) { log ->
        val eventType = FieldEventType.fromCode(log.eventType)
        val (badgeBg, badgeFg) = eventBadgeColors(eventType)
        val isDoneStor = log.storStatus == StorStatus.SUDAH_STOR.code

        Card(
          modifier = Modifier.fillMaxWidth().clickable {
            if (trustedUnlocked) onEditLog(log)
            else onShowToast("Buka kunci PIN di tab Kontrol untuk mengubah catatan.")
          },
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                  Text(
                    text = eventType.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
                Text(
                  text = ShiftDateUtils.formatShortDate(log.dateKey),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (eventType.countsForStor) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (isDoneStor) ShiftPagiDepanBg else BrassSoft,
                  border = BorderStroke(1.dp, if (isDoneStor) ShiftPagiDepanFg.copy(alpha = 0.3f) else BrassAccent),
                  modifier = Modifier.clickable {
                    if (trustedUnlocked) onToggleStor(log)
                    else onShowToast("Buka kunci PIN di tab Kontrol untuk mengubah status STOR.")
                  },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = if (isDoneStor) Icons.Filled.CheckCircle else Icons.Filled.PendingActions,
                      contentDescription = null,
                      tint = if (isDoneStor) ShiftPagiDepanFg else BrassOnAccent,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = if (isDoneStor) "Sudah STOR" else "Belum STOR",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isDoneStor) ShiftPagiDepanFg else BrassOnAccent,
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(log.memberName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val detail = buildString {
                  if (log.shiftSlotCode.isNotBlank()) append("Shift ${log.shiftSlotCode}")
                  if (eventType.countsForStor) {
                    if (isNotEmpty()) append(" • ")
                    append(FieldOpsReportBuilder.formatHours(log.durationHours))
                  }
                  if (log.replacedMemberName.isNotBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append("Ganti: ${log.replacedMemberName}")
                  }
                }
                if (detail.isNotBlank()) {
                  Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (log.reasonNote.isNotBlank()) {
                  Text(
                    log.reasonNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              if (trustedUnlocked) {
                Row {
                  IconButton(onClick = { onEditLog(log) }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit log ${log.memberName}")
                  }
                  IconButton(onClick = { logPendingDelete = log }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus log ${log.memberName}", tint = MaterialTheme.colorScheme.error)
                  }
                }
              }
            }
          }
        }
      }
    }
    item { Spacer(Modifier.height(72.dp)) }
  }

  if (showMarkAllConfirm) {
    AlertDialog(
      onDismissRequest = { showMarkAllConfirm = false },
      title = { Text("Tandai Semua Sudah STOR?") },
      text = { Text("Semua catatan Lembur & Back-up bulan $monthTitle akan ditandai Sudah STOR.") },
      confirmButton = {
        Button(
          onClick = {
            showMarkAllConfirm = false
            onMarkAllStorDone()
          },
        ) { Text("Ya, Tandai") }
      },
      dismissButton = {
        TextButton(onClick = { showMarkAllConfirm = false }) { Text("Batal") }
      },
    )
  }

  val pendingDel = logPendingDelete
  if (pendingDel != null) {
    AlertDialog(
      onDismissRequest = { logPendingDelete = null },
      title = { Text("Hapus Catatan?") },
      text = { Text("Catatan ${FieldEventType.fromCode(pendingDel.eventType).label} milik ${pendingDel.memberName} tanggal ${ShiftDateUtils.formatShortDate(pendingDel.dateKey)} akan dihapus.") },
      confirmButton = {
        Button(
          onClick = {
            logPendingDelete = null
            onDeleteLog(pendingDel)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) { Text("Hapus") }
      },
      dismissButton = {
        TextButton(onClick = { logPendingDelete = null }) { Text("Batal") }
      },
    )
  }
}

@Composable
private fun StorMiniStat(
  title: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = bg) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(value, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = fg, maxLines = 1)
      Text(title, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

// ----------------------------------------------------------------------------
// 2. SHEET EDITOR CATATAN LAPANGAN (LEMBUR / BACK-UP / RESIGN / TUKAR / IZIN)
// ----------------------------------------------------------------------------
/** NAMA: FieldLogEditorSheet — FUNGSI: Form tambah/ubah log lembur, back-up, resign & STOR. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldLogEditorSheet(
  existing: FieldLog?,
  initialEventType: FieldEventType,
  initialDateKey: String,
  members: List<OrgMember>,
  defaultApprover: String,
  onDismiss: () -> Unit,
  onSave: (FieldLog) -> Unit,
) {
  val activeMembers = remember(members) { members.filter { it.activeMember } }
  val allMemberNames = remember(members) { members.map { it.fullName }.distinct() }

  var eventType by remember(existing?.id, initialEventType) {
    mutableStateOf(existing?.let { FieldEventType.fromCode(it.eventType) } ?: initialEventType)
  }
  var dateKey by remember(existing?.id, initialDateKey) {
    mutableStateOf(existing?.dateKey?.ifBlank { initialDateKey } ?: initialDateKey)
  }
  var memberId by remember(existing?.id) {
    mutableStateOf(existing?.memberId ?: activeMembers.firstOrNull()?.id.orEmpty())
  }
  var memberName by remember(existing?.id) {
    mutableStateOf(existing?.memberName ?: activeMembers.firstOrNull()?.fullName.orEmpty())
  }
  var replacedName by remember(existing?.id) { mutableStateOf(existing?.replacedMemberName ?: "") }
  var shiftSlot by remember(existing?.id) { mutableStateOf(existing?.shiftSlotCode ?: "M") }
  var durationText by remember(existing?.id) {
    val initHours = existing?.durationHours?.takeIf { it > 0.0 } ?: 12.0
    mutableStateOf(if (initHours % 1.0 == 0.0) initHours.toInt().toString() else initHours.toString())
  }
  var reasonNote by remember(existing?.id) { mutableStateOf(existing?.reasonNote ?: "") }
  var storStatus by remember(existing?.id) {
    mutableStateOf(existing?.storStatus ?: StorStatus.BELUM_STOR.code)
  }
  var approvedBy by remember(existing?.id) {
    mutableStateOf(existing?.approvedBy?.ifBlank { defaultApprover } ?: defaultApprover)
  }

  val parsedHours = durationText.replace(",", ".").toDoubleOrNull() ?: 12.0
  val isValid = ShiftDateUtils.isValidDateKey(dateKey.trim()) && memberName.isNotBlank()

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (existing == null) "Catat Kejadian Lapangan" else "Edit Catatan Lapangan",
          style = MaterialTheme.typography.titleLarge,
        )
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
      }

      Text("Jenis Kejadian", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FieldEventType.entries.forEach { t ->
          FilterChip(
            selected = eventType == t,
            onClick = { eventType = t },
            label = { Text(t.label) },
          )
        }
      }

      OutlinedTextField(
        value = dateKey,
        onValueChange = { dateKey = it },
        label = { Text("Tanggal Kejadian (YYYY-MM-DD)") },
        isError = !ShiftDateUtils.isValidDateKey(dateKey.trim()),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("field_log_date_input"),
      )

      Text("Personel Yang Bertugas / Terkait", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        members.forEach { m ->
          FilterChip(
            selected = memberName.equals(m.fullName, ignoreCase = true),
            onClick = {
              memberId = m.id
              memberName = m.fullName
            },
            label = { Text(if (m.activeMember) m.fullName else "${m.fullName} (Nonaktif)") },
          )
        }
      }
      OutlinedTextField(
        value = memberName,
        onValueChange = {
          if (it.length <= 60) {
            memberName = it
            memberId = members.firstOrNull { m -> m.fullName.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
          }
        },
        label = { Text("Nama Personel") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("field_log_member_input"),
      )

      if (eventType != FieldEventType.RESIGN) {
        Text("Menggantikan Siapa? (mis. yg resign / sakit)", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = replacedName.isBlank(),
            onClick = { replacedName = "" },
            label = { Text("Tidak Ada") },
          )
          allMemberNames.forEach { nm ->
            if (!nm.equals(memberName, ignoreCase = true)) {
              FilterChip(
                selected = replacedName.equals(nm, ignoreCase = true),
                onClick = { replacedName = nm },
                label = { Text(nm) },
              )
            }
          }
        }
        OutlinedTextField(
          value = replacedName,
          onValueChange = { if (it.length <= 60) replacedName = it },
          label = { Text("Nama yang Digantikan (opsional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      if (eventType.countsForStor) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Slot Shift", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("D", "B", "M").forEach { code ->
                FilterChip(selected = shiftSlot == code, onClick = { shiftSlot = code }, label = { Text(code) })
              }
            }
          }
          OutlinedTextField(
            value = durationText,
            onValueChange = { if (it.length <= 5) durationText = it },
            label = { Text("Jam") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.width(96.dp),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("4", "6", "8", "12", "24").forEach { h ->
            FilterChip(selected = durationText == h, onClick = { durationText = h }, label = { Text("$h jam") })
          }
        }

        Text("Status Rekap STOR", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = storStatus == StorStatus.BELUM_STOR.code,
            onClick = { storStatus = StorStatus.BELUM_STOR.code },
            label = { Text("Belum STOR") },
          )
          FilterChip(
            selected = storStatus == StorStatus.SUDAH_STOR.code,
            onClick = { storStatus = StorStatus.SUDAH_STOR.code },
            label = { Text("Sudah STOR") },
          )
        }
      }

      OutlinedTextField(
        value = reasonNote,
        onValueChange = { if (it.length <= 500) reasonNote = it },
        label = { Text("Alasan / Keterangan (contoh: Gantikan Risen resign)") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("field_log_reason_input"),
      )

      OutlinedTextField(
        value = approvedBy,
        onValueChange = { if (it.length <= 80) approvedBy = it },
        label = { Text("Mengetahui / Disetujui Oleh") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Button(
        onClick = {
          onSave(
            FieldLog(
              id = existing?.id ?: "",
              dateKey = dateKey.trim(),
              eventType = eventType.code,
              memberId = memberId,
              memberName = memberName.trim().uppercase(Locale.forLanguageTag("id-ID")),
              replacedMemberName = replacedName.trim().uppercase(Locale.forLanguageTag("id-ID")),
              shiftSlotCode = if (eventType == FieldEventType.RESIGN) "" else shiftSlot,
              durationHours = if (eventType.countsForStor) parsedHours else 0.0,
              reasonNote = reasonNote.trim(),
              storStatus = if (eventType.countsForStor) storStatus else StorStatus.TIDAK_PERLU.code,
              approvedBy = approvedBy.trim(),
              createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis(),
            ),
          )
        },
        enabled = isValid,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_field_log_button"),
      ) {
        Text("Simpan Catatan")
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

// ----------------------------------------------------------------------------
// 3. DIALOG TANDAI PERSONEL RESIGN / NONAKTIF
// ----------------------------------------------------------------------------
/** NAMA: ResignMemberDialog — FUNGSI: Menandai personel resign tanpa menghapus riwayat STOR. */
@Composable
fun ResignMemberDialog(
  member: OrgMember,
  defaultDateKey: String,
  onDismiss: () -> Unit,
  onConfirm: (resignDate: String, reason: String) -> Unit,
) {
  var resignDate by remember(member.id) { mutableStateOf(defaultDateKey) }
  var reason by remember(member.id) { mutableStateOf("") }
  val validDate = ShiftDateUtils.isValidDateKey(resignDate.trim())

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Filled.PersonOff, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
    title = { Text("Tandai ${member.fullName} Resign?") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Personel akan dipindahkan ke daftar Nonaktif/Resign dan otomatis tercatat di log agar riwayat lembur & STOR tetap aman.",
          style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
          value = resignDate,
          onValueChange = { resignDate = it },
          label = { Text("Tanggal Efektif (YYYY-MM-DD)") },
          isError = !validDate,
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = reason,
          onValueChange = { if (it.length <= 200) reason = it },
          label = { Text("Alasan Resign / Keterangan") },
          placeholder = { Text("Misal: Pindah domisili / mengundurkan diri") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(resignDate.trim(), reason.trim()) },
        enabled = validDate,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
      ) { Text("Tandai Resign") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}

// ----------------------------------------------------------------------------
// 4. SHEET ABSENSI CEPAT & SERAH TERIMA HARIAN
// ----------------------------------------------------------------------------
/** NAMA: QuickAttendanceSheet — FUNGSI: Check-in kehadiran & catatan serah terima shift harian. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAttendanceSheet(
  dateKey: String,
  member: OrgMember,
  shiftCode: String,
  existing: AttendanceLog?,
  onDismiss: () -> Unit,
  onSave: (AttendanceLog) -> Unit,
) {
  var status by remember(existing?.id, dateKey, member.id) {
    mutableStateOf(existing?.let { AttendanceStatus.fromCode(it.statusCode) } ?: AttendanceStatus.HADIR)
  }
  var clock by remember(existing?.id, dateKey, member.id) {
    mutableStateOf(existing?.checkInClock?.ifBlank { ShiftDateUtils.clockNow() } ?: ShiftDateUtils.clockNow())
  }
  var note by remember(existing?.id, dateKey, member.id) {
    mutableStateOf(existing?.handoverNote ?: "")
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("Absensi & Serah Terima", style = MaterialTheme.typography.titleLarge)
          Text(
            text = "${member.fullName} • Shift $shiftCode • ${ShiftDateUtils.formatShortDate(dateKey)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Tutup") }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AttendanceStatus.entries.forEach { st ->
          FilterChip(
            selected = status == st,
            onClick = { status = st },
            label = { Text(st.label) },
          )
        }
      }

      OutlinedTextField(
        value = clock,
        onValueChange = { if (it.length <= 5) clock = it },
        label = { Text("Jam Check-in (JJ:MM)") },
        isError = !ShiftDateUtils.isValidClock(clock.trim()),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = note,
        onValueChange = { if (it.length <= 300) note = it },
        label = { Text("Catatan Serah Terima (Kunci, HT, Buku Mutasi)") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )

      Button(
        onClick = {
          onSave(
            AttendanceLog(
              id = AttendanceLog.makeId(dateKey, member.id),
              dateKey = dateKey,
              memberId = member.id,
              memberName = member.fullName,
              shiftCode = shiftCode,
              statusCode = status.code,
              checkInClock = clock.trim(),
              handoverNote = note.trim(),
            ),
          )
        },
        enabled = ShiftDateUtils.isValidClock(clock.trim()),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_attendance_button"),
      ) {
        Text("Simpan Absensi")
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

// ----------------------------------------------------------------------------
// 5. DIALOG TUKAR FASE ROTASI (ATUR JADWAL BULAN DEPAN)
// ----------------------------------------------------------------------------
/** NAMA: SwapRotationDialog — FUNGSI: Tukar slot/fase rotasi D-B-M-M-L antar 2 personel dengan 1 klik. */
@Composable
fun SwapRotationDialog(
  members: List<OrgMember>,
  onDismiss: () -> Unit,
  onSwap: (OrgMember, OrgMember) -> Unit,
) {
  val active = remember(members) { members.filter { it.activeMember } }
  var firstId by remember { mutableStateOf(active.getOrNull(0)?.id.orEmpty()) }
  var secondId by remember { mutableStateOf(active.getOrNull(1)?.id.orEmpty()) }
  val firstMember = active.firstOrNull { it.id == firstId }
  val secondMember = active.firstOrNull { it.id == secondId }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Tukar Slot Jadwal Otomatis") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Pilih 2 personel untuk bertukar urutan/fase rotasi D-B-M-M-L secara otomatis (mis. untuk penyusunan bulan depan).",
          style = MaterialTheme.typography.bodyMedium,
        )
        Text("Personel Pertama", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          active.forEach { m ->
            FilterChip(
              selected = firstId == m.id,
              onClick = { firstId = m.id },
              label = { Text(m.fullName) },
            )
          }
        }
        Text("Personel Kedua", style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          active.forEach { m ->
            FilterChip(
              selected = secondId == m.id,
              onClick = { secondId = m.id },
              label = { Text(m.fullName) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (firstMember != null && secondMember != null && firstMember.id != secondMember.id) {
            onSwap(firstMember, secondMember)
          }
        },
        enabled = firstMember != null && secondMember != null && firstMember.id != secondMember.id,
      ) { Text("Tukar Fase") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
