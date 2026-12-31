package com.example

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.BrassAccent
import com.example.ui.theme.BrassOnAccent
import com.example.ui.theme.BrassSoft
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MatrixGridBorder
import com.example.ui.theme.MatrixHeaderBlue
import com.example.ui.theme.MatrixHeaderText
import com.example.ui.theme.MatrixLiburBg
import com.example.ui.theme.MatrixLiburFg
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ShiftMalamBg
import com.example.ui.theme.ShiftMalamFg
import com.example.ui.theme.ShiftOverrideBg
import com.example.ui.theme.ShiftOverrideFg
import com.example.ui.theme.ShiftPagiBelakangBg
import com.example.ui.theme.ShiftPagiBelakangFg
import com.example.ui.theme.ShiftPagiDepanBg
import com.example.ui.theme.ShiftPagiDepanFg
import java.util.Calendar
import java.util.Locale

// ============================================================================
// NAMA FILE : JadwalkuMainBoard.kt
// FUNGSI    : STRUKTUR UTAMA UI Jadwalku Security (100% lokal / tanpa Firebase
//             & tanpa ekspor HTML) dengan Tabel Matriks Bulanan D / B / M / L
//             sesuai PDF Klinik Utama Rawat Inap Rahayu:
//             1. Helper Warna Shift
//             2. JadwalkuMainShell (Adaptive NavigationBar / NavigationRail)
//             3. MonthlyMatrixBoardCard (Tabel Matriks NAMA | 1..31 persis PDF)
//             4. DashboardBoardScreen (Board Profesional + Matriks Bulanan)
//             5. MonthlyCalendarScreen (Kalender Bulanan Interaktif + Lampiran)
//             6. OrgStructureScreen (Struktur Organisasi Hierarkis)
//             7. TrustedControlScreen (Panel Pihak Kepercayaan, Notifikasi, Lokal)
//             8. ModalBottomSheet Editor Lampiran/Tukar Shift & Anggota
// ============================================================================

data class ShiftPalette(
  val bg: Color,
  val fg: Color,
)

/** NAMA: shiftPalette — FUNGSI: Menentukan skema warna per jenis shift. */
private fun shiftPalette(shift: ShiftType): ShiftPalette = when (shift) {
  ShiftType.PAGI_DEPAN -> ShiftPalette(ShiftPagiDepanBg, ShiftPagiDepanFg)
  ShiftType.PAGI_BELAKANG -> ShiftPalette(ShiftPagiBelakangBg, ShiftPagiBelakangFg)
  ShiftType.MALAM_1, ShiftType.MALAM_2 -> ShiftPalette(ShiftMalamBg, ShiftMalamFg)
  ShiftType.LIBUR -> ShiftPalette(MatrixLiburBg, MatrixLiburFg)
  ShiftType.IZIN, ShiftType.SAKIT -> ShiftPalette(ShiftOverrideBg, ShiftOverrideFg)
  ShiftType.TUKAR -> ShiftPalette(BrassSoft, BrassOnAccent)
}

// ----------------------------------------------------------------------------
// BAGIAN 2: SHELL NAVIGASI ADAPTIF
// ----------------------------------------------------------------------------
/** NAMA: JadwalkuMainShell — FUNGSI: Rangka utama 4 tab dengan sinkronisasi alarm otomatis. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalkuMainShell(
  viewModel: JadwalkuViewModel,
) {
  val context = LocalContext.current
  val boardState by viewModel.boardState.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
  val visibleYear by viewModel.visibleYear.collectAsStateWithLifecycle()
  val visibleMonth by viewModel.visibleMonth.collectAsStateWithLifecycle()
  val trustedUnlocked by viewModel.trustedUnlocked.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  var editingOverrideTarget by remember { mutableStateOf<Pair<String, String?>?>(null) }
  var editingMember by remember { mutableStateOf<OrgMember?>(null) }
  var showAddMemberSheet by remember { mutableStateOf(false) }
  var editingFieldLogTarget by remember { mutableStateOf<Pair<FieldLog?, FieldEventType>?>(null) }
  var attendanceTarget by remember { mutableStateOf<Triple<String, OrgMember, String>?>(null) }
  var memberPendingResign by remember { mutableStateOf<OrgMember?>(null) }
  var showSwapRotationDialog by remember { mutableStateOf(false) }

  // Peluncur Simpan PDF langsung ke penyimpanan perangkat (tanpa izin penyimpanan luas)
  val savePdfLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val data = (boardState as? UiState.Success)?.data ?: return@rememberLauncherForActivityResult
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          JadwalkuPdfPrinter.writeMonthlySchedulePdf(out, data, visibleYear, visibleMonth)
        } ?: error("Tidak dapat membuka lokasi file PDF.")
      }.onSuccess {
        viewModel.showToast("PDF jadwal berhasil disimpan!")
      }.onFailure { err ->
        viewModel.showToast("Gagal menyimpan PDF: ${err.localizedMessage ?: "Coba lagi"}")
      }
    }
  }

  BackHandler(enabled = activeTab != MainTab.BOARD) {
    viewModel.selectTab(MainTab.BOARD)
  }

  LaunchedEffect(toastMessage) {
    val msg = toastMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearToast()
  }

  LaunchedEffect(boardState) {
    val data = (boardState as? UiState.Success)?.data ?: return@LaunchedEffect
    if (ShiftNotificationHelper.hasNotificationPermission(context)) {
      ShiftNotificationHelper.scheduleUpcomingReminders(context, data.config, data.overridesByDateList, data.members)
    } else {
      ShiftNotificationHelper.cacheConfig(context, data.config)
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Shield,
                  contentDescription = stringResource(R.string.content_desc_shield),
                  tint = BrassAccent,
                  modifier = Modifier.padding(6.dp),
                )
              }
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  text = "Jadwalku Security",
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                val sub = (boardState as? UiState.Success)?.data?.config?.organizationName
                  ?: "Klinik Utama Rawat Inap Rahayu"
                Text(
                  text = sub,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 11.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          },
          actions = {
            if (isSaving) {
              CircularProgressIndicator(
                modifier = Modifier.padding(end = 8.dp).size(20.dp),
                strokeWidth = 2.dp,
              )
            }
            IconButton(
              onClick = { viewModel.selectTab(MainTab.CONTROL) },
              modifier = Modifier.testTag("trusted_mode_indicator_button"),
            ) {
              Icon(
                imageVector = if (trustedUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                contentDescription = if (trustedUnlocked) "Mode Pihak Kepercayaan Aktif" else "Mode Pihak Kepercayaan Terkunci",
                tint = if (trustedUnlocked) BrassAccent else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
        )
      },
      floatingActionButton = {
        if (activeTab == MainTab.ORG && trustedUnlocked) {
          FloatingActionButton(
            onClick = {
              editingMember = null
              showAddMemberSheet = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("add_member_fab"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah Personel")
          }
        } else if (activeTab == MainTab.CALENDAR) {
          FloatingActionButton(
            onClick = { editingOverrideTarget = selectedDateKey to null },
            containerColor = BrassAccent,
            contentColor = BrassOnAccent,
            modifier = Modifier.testTag("add_attachment_fab"),
          ) {
            Icon(Icons.Filled.Attachment, contentDescription = "Lampiran Tanggal")
          }
        } else if (activeTab == MainTab.STOR) {
          FloatingActionButton(
            onClick = { editingFieldLogTarget = null to FieldEventType.LEMBUR },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("add_field_log_fab"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Catat Lembur / Kejadian")
          }
        }
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            MainTab.entries.forEach { tab ->
              val selected = activeTab == tab
              val tabLabel = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tabLabel,
                  )
                },
                label = { Text(tabLabel, maxLines = 1) },
                modifier = Modifier.testTag("nav_tab_${tab.routeKey}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Spacer(Modifier.height(12.dp))
            MainTab.entries.forEach { tab ->
              val selected = activeTab == tab
              val tabLabel = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = { Icon(tabIcon(tab, selected), contentDescription = tabLabel) },
                label = { Text(tabLabel) },
                modifier = Modifier.testTag("rail_tab_${tab.routeKey}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.background),
        ) {
          when (val state = boardState) {
            is UiState.Loading -> {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  CircularProgressIndicator()
                  Spacer(Modifier.height(12.dp))
                  Text("Memuat jadwal security...", style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
            is UiState.Error -> {
              Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
              ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                  Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text("Gagal Memuat Database Lokal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer, textAlign = TextAlign.Center)
                  }
                }
              }
            }
            is UiState.Success -> {
              val data = state.data
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .widthIn(max = 920.dp)
                  .align(Alignment.TopCenter),
              ) {
                when (activeTab) {
                  MainTab.BOARD -> DashboardBoardScreen(
                    data = data,
                    visibleYear = visibleYear,
                    visibleMonth = visibleMonth,
                    selectedDateKey = selectedDateKey,
                    onChangeMonth = { delta -> viewModel.changeMonth(delta) },
                    onSelectRegu = { idx -> viewModel.selectReguQuick(data.config, idx) },
                    onOpenCalendar = { dateKey ->
                      viewModel.selectDate(dateKey)
                      viewModel.selectTab(MainTab.CALENDAR)
                    },
                    onOpenStorTab = { viewModel.selectTab(MainTab.STOR) },
                    onOpenOverrideEditor = { dateKey, memberId ->
                      viewModel.selectDate(dateKey)
                      editingOverrideTarget = dateKey to memberId
                    },
                    onOpenAddLembur = { editingFieldLogTarget = null to FieldEventType.LEMBUR },
                    onOpenAttendance = { dateKey, member, shiftCode ->
                      attendanceTarget = Triple(dateKey, member, shiftCode)
                    },
                    onPrintPdf = {
                      JadwalkuPdfPrinter.printMonthlySchedule(context, data, visibleYear, visibleMonth)
                    },
                    onSavePdf = {
                      val monthName = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth).replace(" ", "_")
                      savePdfLauncher.launch("Jadwal_Security_$monthName.pdf")
                    },
                    onShareMatrixText = {
                      val text = FieldOpsReportBuilder.formatMonthlyMatrixText(
                        data.config, visibleYear, visibleMonth, data.members, data.overridesByDateList,
                      )
                      val monthName = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth)
                      sharePlainText(context, "Jadwal Security $monthName", text)
                    },
                    onOpenSwapRotation = { showSwapRotationDialog = true },
                  )
                  MainTab.CALENDAR -> MonthlyCalendarScreen(
                    data = data,
                    visibleYear = visibleYear,
                    visibleMonth = visibleMonth,
                    selectedDateKey = selectedDateKey,
                    onChangeMonth = { delta -> viewModel.changeMonth(delta) },
                    onJumpToday = { viewModel.jumpToToday() },
                    onSelectDate = { key -> viewModel.selectDate(key) },
                    onSelectRegu = { idx -> viewModel.selectReguQuick(data.config, idx) },
                    onEditOverride = { key -> editingOverrideTarget = key to ShiftDateUtils.activePhaseMemberId(data.config.selectedRegu, data.members).ifBlank { null } },
                  )
                  MainTab.STOR -> FieldOpsStorScreen(
                    data = data,
                    visibleYear = visibleYear,
                    visibleMonth = visibleMonth,
                    trustedUnlocked = trustedUnlocked,
                    onChangeMonth = { delta -> viewModel.changeMonth(delta) },
                    onOpenAddLog = { type -> editingFieldLogTarget = null to type },
                    onEditLog = { log -> editingFieldLogTarget = log to FieldEventType.fromCode(log.eventType) },
                    onToggleStor = { log -> viewModel.toggleStorStatus(log) },
                    onMarkAllStorDone = { viewModel.markMonthAllStorDone(visibleYear, visibleMonth) },
                    onDeleteLog = { log -> viewModel.deleteFieldLog(log) },
                    onShowToast = { msg -> viewModel.showToast(msg) },
                  )
                  MainTab.ORG -> OrgStructureScreen(
                    data = data,
                    trustedUnlocked = trustedUnlocked,
                    onEditMember = { member ->
                      editingMember = member
                      showAddMemberSheet = true
                    },
                    onResignMember = { member -> memberPendingResign = member },
                    onReactivateMember = { member -> viewModel.reactivateMember(member) },
                    onDeleteMember = { member -> viewModel.deleteMember(member) },
                    onOpenSwapRotation = { showSwapRotationDialog = true },
                    onRequestUnlock = { viewModel.selectTab(MainTab.CONTROL) },
                  )
                  MainTab.CONTROL -> TrustedControlScreen(
                    data = data,
                    visibleYear = visibleYear,
                    visibleMonth = visibleMonth,
                    trustedUnlocked = trustedUnlocked,
                    onUnlock = { pin -> viewModel.unlockTrustedMode(pin, data.config.trustedPinHash) },
                    onLock = { viewModel.lockTrustedMode() },
                    onSaveConfig = { updated, msg -> viewModel.saveConfig(updated, msg) },
                    onExportBackupJson = { onReady -> viewModel.exportBackupJson(onReady) },
                    onImportBackupJson = { jsonText -> viewModel.importBackupJson(jsonText) },
                    onPrintPdf = {
                      JadwalkuPdfPrinter.printMonthlySchedule(context, data, visibleYear, visibleMonth)
                    },
                    onSavePdf = {
                      val monthName = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth).replace(" ", "_")
                      savePdfLauncher.launch("Jadwal_Security_$monthName.pdf")
                    },
                    onResetAllData = { viewModel.resetAllData() },
                    onShowToast = { msg -> viewModel.showToast(msg) },
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  val successData = (boardState as? UiState.Success)?.data
  val targetOverride = editingOverrideTarget
  if (targetOverride != null && successData != null) {
    val (dateKey, preselectedMemberId) = targetOverride
    val matchedExisting = ShiftEngine.pickOverrideForMember(
      successData.overridesByDateList[dateKey].orEmpty(),
      preselectedMemberId.orEmpty(),
    )
    DateOverrideEditorSheet(
      dateKey = dateKey,
      preselectedMemberId = preselectedMemberId,
      members = successData.members.filter { it.activeMember },
      existing = matchedExisting,
      config = successData.config,
      trustedUnlocked = trustedUnlocked,
      onDismiss = { editingOverrideTarget = null },
      onSave = { ov ->
        viewModel.saveOverride(ov)
        editingOverrideTarget = null
      },
      onReset = {
        val idToDelete = matchedExisting?.id ?: DateOverride.makeId(dateKey, preselectedMemberId.orEmpty())
        viewModel.deleteOverride(idToDelete, dateKey)
        editingOverrideTarget = null
      },
    )
  }

  if (showAddMemberSheet && successData != null) {
    MemberEditorSheet(
      existing = editingMember,
      cycleStartDate = successData.config.cycleStartDate,
      onDismiss = {
        showAddMemberSheet = false
        editingMember = null
      },
      onSave = { member ->
        viewModel.saveMember(member)
        showAddMemberSheet = false
        editingMember = null
      },
    )
  }

  val logTarget = editingFieldLogTarget
  if (logTarget != null && successData != null) {
    FieldLogEditorSheet(
      existing = logTarget.first,
      initialEventType = logTarget.second,
      initialDateKey = selectedDateKey,
      members = successData.members,
      defaultApprover = successData.config.trustedOfficerName,
      onDismiss = { editingFieldLogTarget = null },
      onSave = { log ->
        viewModel.saveFieldLog(log)
        editingFieldLogTarget = null
      },
    )
  }

  val attTarget = attendanceTarget
  if (attTarget != null && successData != null) {
    val (dateKey, member, shiftCode) = attTarget
    val existingAtt = successData.attendanceByKey[AttendanceLog.makeId(dateKey, member.id)]
    QuickAttendanceSheet(
      dateKey = dateKey,
      member = member,
      shiftCode = shiftCode,
      existing = existingAtt,
      onDismiss = { attendanceTarget = null },
      onSave = { att ->
        viewModel.saveAttendance(att)
        attendanceTarget = null
      },
    )
  }

  val resignMember = memberPendingResign
  if (resignMember != null && successData != null) {
    ResignMemberDialog(
      member = resignMember,
      defaultDateKey = ShiftDateUtils.todayKey(),
      onDismiss = { memberPendingResign = null },
      onConfirm = { rDate, reason ->
        viewModel.markMemberResigned(resignMember, rDate, reason, successData.config.trustedOfficerName)
        memberPendingResign = null
      },
    )
  }

  if (showSwapRotationDialog && successData != null) {
    SwapRotationDialog(
      members = successData.members,
      onDismiss = { showSwapRotationDialog = false },
      onSwap = { first, second ->
        viewModel.swapMemberPhases(first, second)
        showSwapRotationDialog = false
      },
    )
  }
}

private fun tabIcon(tab: MainTab, selected: Boolean): ImageVector = when (tab) {
  MainTab.BOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
  MainTab.CALENDAR -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
  MainTab.STOR -> if (selected) Icons.Filled.AssignmentTurnedIn else Icons.Outlined.AssignmentTurnedIn
  MainTab.ORG -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
  MainTab.CONTROL -> if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
}

// ----------------------------------------------------------------------------
// BAGIAN 3: TABEL MATRIKS BULANAN (PERSIS FORMAT PDF KLINIK RAHAYU)
// ----------------------------------------------------------------------------
/**
 * NAMA   : MonthlyMatrixBoardCard
 * FUNGSI : Menampilkan jadwal kerja security format tabel matriks NAMA | 1..31
 *          dengan kolom NAMA menempel di kiri, sel L berwarna merah tegas
 *          berhuruf putih, dan legenda D / B / M / L persis seperti PDF.
 */
@Composable
private fun MonthlyMatrixBoardCard(
  data: JadwalkuBoardData,
  visibleYear: Int,
  visibleMonth: Int,
  selectedDateKey: String,
  onChangeMonth: (Int) -> Unit,
  onSelectMemberRegu: (Int) -> Unit,
  onClickDateCell: (String, String?) -> Unit,
  onPrintPdf: () -> Unit,
  onSavePdf: () -> Unit,
  onShareMatrixText: () -> Unit,
  onOpenSwapRotation: () -> Unit,
) {
  val totalDays = ShiftDateUtils.daysInMonth(visibleYear, visibleMonth)
  val monthTitle = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth).uppercase(Locale.forLanguageTag("id-ID"))
  val horizontalScroll = rememberScrollState()
  val nameColWidth = 84.dp
  val dayColWidth = 30.dp
  val rowHeight = 36.dp
  val headerHalfHeight = 28.dp
  val activeMembers = data.members.filter { it.activeMember }

  Card(
    modifier = Modifier.fillMaxWidth().testTag("monthly_matrix_board"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Pintasan Bulan Cepat: Bulan Ini & Bulan Depan (setiap bulan otomatis berkelanjutan)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val todayCal = ShiftDateUtils.todayCalendar()
        val isJan2027 = visibleYear == 2027 && visibleMonth == Calendar.JANUARY
        val isThisCal = visibleYear == todayCal.get(Calendar.YEAR) && visibleMonth == todayCal.get(Calendar.MONTH)
        FilterChip(
          selected = isThisCal,
          onClick = {
            val delta = (todayCal.get(Calendar.YEAR) - visibleYear) * 12 + (todayCal.get(Calendar.MONTH) - visibleMonth)
            if (delta != 0) onChangeMonth(delta)
          },
          label = { Text("Bulan Ini") },
        )
        FilterChip(
          selected = false,
          onClick = { onChangeMonth(1) },
          label = { Text("Bulan Depan +1") },
        )
        if (!isJan2027) {
          FilterChip(
            selected = false,
            onClick = {
              val delta = (2027 - visibleYear) * 12 + (Calendar.JANUARY - visibleMonth)
              if (delta != 0) onChangeMonth(delta)
            },
            label = { Text("Jan 2027") },
          )
        }
      }

      // Judul persis PDF + tombol geser bulan
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = { onChangeMonth(-1) },
          modifier = Modifier.testTag("matrix_prev_month"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Bulan sebelumnya")
        }
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "JADWAL KERJA SECURITY",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = data.config.organizationName.uppercase(Locale.forLanguageTag("id-ID")),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = { onChangeMonth(1) },
          modifier = Modifier.testTag("matrix_next_month"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Bulan berikutnya")
        }
      }

      // Tabel Matriks (Kolom NAMA sticky di kiri + Kolom tanggal 1..31 dapat digeser)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MatrixGridBorder, RoundedCornerShape(6.dp))
          .clip(RoundedCornerShape(6.dp)),
      ) {
        Row(modifier = Modifier.fillMaxWidth()) {
          // Kolom Kiri (NAMA) — tetap terlihat saat digeser ke kanan
          Column(modifier = Modifier.width(nameColWidth)) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(headerHalfHeight * 2)
                .background(MatrixHeaderBlue)
                .border(0.5.dp, MatrixGridBorder),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "NAMA",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MatrixHeaderText,
              )
            }
            activeMembers.forEach { member ->
              val isSelectedPerson = member.reguIndex == data.config.selectedRegu
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(rowHeight)
                  .background(
                    if (isSelectedPerson) MatrixHeaderBlue.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surface,
                  )
                  .border(0.5.dp, MatrixGridBorder)
                  .clickable { onSelectMemberRegu(member.reguIndex) }
                  .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                Text(
                  text = member.fullName.uppercase(Locale.forLanguageTag("id-ID")),
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  color = if (isSelectedPerson) NavyPrimary else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          // Kolom Kanan (Tanggal 1..31) — geser horizontal mulus
          Column(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(horizontalScroll),
          ) {
            // Header Bulan Tahun (JANUARI 2027)
            Box(
              modifier = Modifier
                .width(dayColWidth * totalDays)
                .height(headerHalfHeight)
                .background(MatrixHeaderBlue)
                .border(0.5.dp, MatrixGridBorder),
              contentAlignment = Alignment.CenterStart,
            ) {
              Text(
                text = monthTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = MatrixHeaderText,
                modifier = Modifier.padding(start = 10.dp),
              )
            }

            // Header angka tanggal 1..31
            Row {
              for (day in 1..totalDays) {
                val dateKey = ShiftDateUtils.toDateKey(visibleYear, visibleMonth, day)
                val isSelectedCol = dateKey == selectedDateKey
                Box(
                  modifier = Modifier
                    .width(dayColWidth)
                    .height(headerHalfHeight)
                    .background(if (isSelectedCol) BrassSoft else MatrixHeaderBlue)
                    .border(0.5.dp, MatrixGridBorder)
                    .clickable { onClickDateCell(dateKey, null) },
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "$day",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = if (isSelectedCol) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp,
                    color = MatrixHeaderText,
                  )
                }
              }
            }

            // Baris shift tiap personel (D / B / M / L merah)
            activeMembers.forEach { member ->
              Row {
                for (day in 1..totalDays) {
                  val dateKey = ShiftDateUtils.toDateKey(visibleYear, visibleMonth, day)
                  val matchedOv = ShiftEngine.pickOverrideForMember(
                    data.overridesByDateList[dateKey].orEmpty(),
                    member.id,
                  )
                  val info = ShiftEngine.resolveDaySchedule(dateKey, data.config, member.reguIndex, matchedOv, member.id)
                  val isLibur = info.effectiveShift == ShiftType.LIBUR
                  val isOverride = info.isOverridden && !isLibur
                  val cellBg = when {
                    isLibur -> MatrixLiburBg
                    isOverride -> BrassSoft
                    dateKey == selectedDateKey -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.surface
                  }
                  val cellFg = when {
                    isLibur -> MatrixLiburFg
                    isOverride -> BrassOnAccent
                    else -> MaterialTheme.colorScheme.onSurface
                  }
                  Box(
                    modifier = Modifier
                      .width(dayColWidth)
                      .height(rowHeight)
                      .background(cellBg)
                      .border(0.5.dp, MatrixGridBorder)
                      .clickable { onClickDateCell(dateKey, member.id) },
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = info.effectiveShift.shortLabel,
                      fontFamily = JetBrainsMonoFamily,
                      fontWeight = if (isLibur) FontWeight.Bold else FontWeight.SemiBold,
                      fontSize = 11.sp,
                      color = cellFg,
                    )
                    if (info.hasAttachment) {
                      Box(
                        modifier = Modifier
                          .align(Alignment.TopEnd)
                          .padding(2.dp)
                          .size(4.dp)
                          .clip(CircleShape)
                          .background(if (isLibur) Color.White else BrassAccent),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Legenda persis seperti di bawah tabel PDF
      Text(
        text = "D = Pagi Depan, B = Pagi Belakang, M = Malam, L = Libur",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
      Text(
        text = "Geser tabel ke kanan untuk tanggal 1–$totalDays • Ketuk sel untuk ubah shift / lampiran.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )

      // Tombol Operasional Matriks: Cetak PDF, Simpan PDF, Bagikan Teks, Tukar Slot Bulan Depan
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onPrintPdf,
          modifier = Modifier.height(48.dp).testTag("print_schedule_pdf_button"),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Cetak PDF", maxLines = 1)
        }
        OutlinedButton(
          onClick = onSavePdf,
          modifier = Modifier.height(48.dp).testTag("save_schedule_pdf_button"),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Simpan PDF", maxLines = 1)
        }
        OutlinedButton(
          onClick = onShareMatrixText,
          modifier = Modifier.height(48.dp).testTag("share_schedule_text_button"),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Bagikan Teks", maxLines = 1)
        }
        OutlinedButton(
          onClick = onOpenSwapRotation,
          modifier = Modifier.height(48.dp).testTag("swap_rotation_button"),
          contentPadding = PaddingValues(horizontal = 12.dp),
        ) {
          Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Tukar Slot", maxLines = 1)
        }
      }
    }
  }
}

// ----------------------------------------------------------------------------
// BAGIAN 4: DASHBOARD PROFESSIONAL BOARD
// ----------------------------------------------------------------------------
/** NAMA: DashboardBoardScreen — FUNGSI: Ringkasan shift aktif + Tabel Matriks PDF + Status Harian. */
@Composable
private fun DashboardBoardScreen(
  data: JadwalkuBoardData,
  visibleYear: Int,
  visibleMonth: Int,
  selectedDateKey: String,
  onChangeMonth: (Int) -> Unit,
  onSelectRegu: (Int) -> Unit,
  onOpenCalendar: (String) -> Unit,
  onOpenStorTab: () -> Unit,
  onOpenOverrideEditor: (String, String?) -> Unit,
  onOpenAddLembur: () -> Unit,
  onOpenAttendance: (String, OrgMember, String) -> Unit,
  onPrintPdf: () -> Unit,
  onSavePdf: () -> Unit,
  onShareMatrixText: () -> Unit,
  onOpenSwapRotation: () -> Unit,
) {
  val activeMemberId = ShiftDateUtils.activePhaseMemberId(data.config.selectedRegu, data.members)
  val activeMemberObj = data.members.firstOrNull { it.id == activeMemberId }
  val selectedOverride = ShiftEngine.pickOverrideForMember(
    data.overridesByDateList[selectedDateKey].orEmpty(),
    activeMemberId,
  )
  val selectedInfo = ShiftEngine.resolveDaySchedule(
    dateKey = selectedDateKey,
    config = data.config,
    reguIndex = data.config.selectedRegu,
    override = selectedOverride,
    memberId = activeMemberId,
  )
  val activePersonName = ShiftDateUtils.activePhaseLabel(data.config.selectedRegu, data.members)
  val selectedPalette = shiftPalette(selectedInfo.effectiveShift)
  val monthSummary = ShiftEngine.summarizeMonth(
    year = visibleYear,
    monthZeroBased = visibleMonth,
    config = data.config,
    reguIndex = data.config.selectedRegu,
    overridesByDateList = data.overridesByDateList,
    memberId = activeMemberId,
  )
  val monthPrefix = ShiftDateUtils.monthPrefix(visibleYear, visibleMonth)
  val belumStorCount = data.fieldLogs.count {
    it.dateKey.startsWith(monthPrefix) &&
      FieldEventType.fromCode(it.eventType).countsForStor &&
      it.storStatus == StorStatus.BELUM_STOR.code
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. TABEL MATRIKS BULANAN (Persis PDF Klinik Utama Rawat Inap Rahayu)
    item {
      MonthlyMatrixBoardCard(
        data = data,
        visibleYear = visibleYear,
        visibleMonth = visibleMonth,
        selectedDateKey = selectedDateKey,
        onChangeMonth = onChangeMonth,
        onSelectMemberRegu = onSelectRegu,
        onClickDateCell = onOpenOverrideEditor,
        onPrintPdf = onPrintPdf,
        onSavePdf = onSavePdf,
        onShareMatrixText = onShareMatrixText,
        onOpenSwapRotation = onOpenSwapRotation,
      )
    }

    // Banner cepat jika ada catatan lembur yang belum STOR bulan ini
    if (belumStorCount > 0) {
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = BrassSoft,
          border = BorderStroke(1.dp, BrassAccent),
          modifier = Modifier.fillMaxWidth().clickable { onOpenStorTab() }.testTag("belum_stor_banner"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Filled.AssignmentTurnedIn, contentDescription = null, tint = BrassOnAccent)
              Spacer(Modifier.width(10.dp))
              Text(
                text = "$belumStorCount catatan lembur/back-up belum STOR bulan ini.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = BrassOnAccent,
              )
            }
            Text("Cek STOR", style = MaterialTheme.typography.labelLarge, color = BrassOnAccent)
          }
        }
      }
    }

    // 2. Hero Card Status Personel & Tanggal Terpilih
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavyPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(R.drawable.img_hero_security_board_1798693959854),
            contentDescription = stringResource(R.string.content_desc_hero),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.horizontalGradient(
                  listOf(NavyDark.copy(alpha = 0.94f), NavyPrimary.copy(alpha = 0.8f)),
                ),
              ),
          )
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = ShiftDateUtils.formatFullDate(selectedDateKey),
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = "$activePersonName • ${selectedInfo.effectiveShift.label}",
                  style = MaterialTheme.typography.headlineSmall,
                  color = Color.White,
                )
                Text(
                  text = "${selectedInfo.effectiveShift.postLabel} • ${selectedInfo.timeRange}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = BrassAccent,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = selectedPalette.bg,
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = selectedInfo.effectiveShift.shortLabel,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = selectedPalette.fg,
                  )
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = { onOpenOverrideEditor(selectedDateKey, activeMemberId.ifBlank { null }) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = BrassAccent,
                  contentColor = BrassOnAccent,
                ),
                modifier = Modifier.weight(1f).height(48.dp).testTag("today_attachment_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.Attachment, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Lampiran / Tukar", maxLines = 1)
              }
              OutlinedButton(
                onClick = { onOpenCalendar(selectedDateKey) },
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier.weight(1f).height(48.dp).testTag("see_full_calendar_button"),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Kalender", maxLines = 1)
              }
            }
          }
        }
      }
    }

    // 3. Tombol Cepat Operasional Lapangan (Lembur & Absensi / Serah Terima)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onOpenAddLembur,
          modifier = Modifier.weight(1f).height(48.dp).testTag("board_add_lembur_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Catat Lembur", maxLines = 1)
        }
        OutlinedButton(
          onClick = {
            val m = activeMemberObj ?: data.members.firstOrNull { it.activeMember }
            if (m != null) {
              onOpenAttendance(selectedDateKey, m, selectedInfo.effectiveShift.shortLabel)
            }
          },
          modifier = Modifier.weight(1f).height(48.dp).testTag("board_quick_checkin_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.HowToReg, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Absensi Pos", maxLines = 1)
        }
      }
    }

    // 4. Pemilih Cepat Personel
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        data.members.filter { it.activeMember }.forEach { member ->
          FilterChip(
            selected = data.config.selectedRegu == member.reguIndex,
            onClick = { onSelectRegu(member.reguIndex) },
            label = { Text(member.fullName) },
            modifier = Modifier.testTag("member_chip_${member.reguIndex}"),
          )
        }
      }
    }

    // 5. Ringkasan Status Bulanan Personel Aktif
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StatMetricCard("Pagi D", "${monthSummary.pagiDepanCount}", ShiftPagiDepanBg, ShiftPagiDepanFg, Modifier.weight(1f))
          StatMetricCard("Pagi B", "${monthSummary.pagiBelakangCount}", ShiftPagiBelakangBg, ShiftPagiBelakangFg, Modifier.weight(1f))
          StatMetricCard("Malam M", "${monthSummary.malamCount}", ShiftMalamBg, ShiftMalamFg, Modifier.weight(1f))
          StatMetricCard("Libur L", "${monthSummary.liburCount}", MatrixLiburBg, MatrixLiburFg, Modifier.weight(1f))
        }
        if (monthSummary.izinSakitCount > 0 || monthSummary.attachmentCount > 0) {
          Text(
            text = "Izin/Sakit: ${monthSummary.izinSakitCount} hari • Lampiran bulan ini: ${monthSummary.attachmentCount}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // 5b. Rekap Bulanan Semua Personel (D/B/M/L + Lembur untuk Pemerataan & STOR)
    item {
      val monthTitleShort = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth)
      val storRecapMap = remember(data.fieldLogs, visibleYear, visibleMonth) {
        FieldOpsReportBuilder.buildStorRecap(visibleYear, visibleMonth, data.fieldLogs)
          .associateBy { it.memberName.uppercase(Locale.forLanguageTag("id-ID")) }
      }
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Rekap Bulanan Tim — $monthTitleShort", style = MaterialTheme.typography.titleMedium)
          Row(modifier = Modifier.fillMaxWidth()) {
            Text("NAMA", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f))
            Text("D", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
            Text("B", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
            Text("M", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
            Text("L", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
            Text("LB", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
          }
          HorizontalDivider()
          data.members.filter { it.activeMember }.forEach { member ->
            val sum = ShiftEngine.summarizeMonth(
              visibleYear, visibleMonth, data.config, member.reguIndex, data.overridesByDateList, member.id,
            )
            val lbHours = storRecapMap[member.fullName.uppercase(Locale.forLanguageTag("id-ID"))]?.totalHours ?: 0.0
            val lbText = if (lbHours > 0.0) FieldOpsReportBuilder.formatHours(lbHours).replace(" jam", "j") else "-"
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
              Text(member.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.8f))
              Text("${sum.pagiDepanCount}", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
              Text("${sum.pagiBelakangCount}", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
              Text("${sum.malamCount}", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
              Text("${sum.liburCount}", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = MatrixLiburBg, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.6f))
              Text(lbText, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = if (lbHours > 0.0) BrassOnAccent else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (lbHours > 0.0) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    // 6. Status Seluruh Personel Pada Tanggal Terpilih + Badge Absensi
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Status Jaga & Absensi — ${ShiftDateUtils.formatShortDate(selectedDateKey)}",
            style = MaterialTheme.typography.titleMedium,
          )
          data.members.filter { it.activeMember }.forEach { member ->
            val matchedOv = ShiftEngine.pickOverrideForMember(
              data.overridesByDateList[selectedDateKey].orEmpty(),
              member.id,
            )
            val info = ShiftEngine.resolveDaySchedule(
              selectedDateKey, data.config, member.reguIndex, matchedOv, member.id,
            )
            val pal = shiftPalette(info.effectiveShift)
            val att = data.attendanceByKey[AttendanceLog.makeId(selectedDateKey, member.id)]
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.fillMaxWidth().clickable {
                onOpenAttendance(selectedDateKey, member, info.effectiveShift.shortLabel)
              },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(member.fullName, style = MaterialTheme.typography.titleMedium)
                  val attText = if (att != null) {
                    "${AttendanceStatus.fromCode(att.statusCode).label} • ${att.checkInClock}"
                  } else {
                    "${member.roleTitle} • Ketuk untuk absensi"
                  }
                  Text(
                    text = attText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (att != null) ShiftPagiDepanFg else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = pal.bg) {
                  Text(
                    text = "${info.effectiveShift.shortLabel} • ${info.effectiveShift.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = pal.fg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 6. Lampiran Tanggal Terbaru
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Lampiran Tanggal & Catatan", style = MaterialTheme.typography.titleMedium)
        Text(
          text = "${data.overrides.size} tercatat",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (data.overrides.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Attachment, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Text(
              text = "Belum ada lampiran tanggal atau tukar shift. Ketuk sel di tabel jadwal untuk menambah catatan.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(data.overrides.take(5), key = { it.id }) { ov ->
        val targetLabel = if (ov.targetMemberId.isBlank()) {
          "Semua Personel"
        } else {
          data.members.firstOrNull { it.id == ov.targetMemberId }?.fullName ?: "Personel"
        }
        Card(
          modifier = Modifier.fillMaxWidth().clickable { onOpenOverrideEditor(ov.dateKey, ov.targetMemberId.ifBlank { null }) },
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = BrassSoft,
              modifier = Modifier.size(44.dp),
            ) {
              Icon(Icons.Filled.Attachment, contentDescription = null, tint = BrassOnAccent, modifier = Modifier.padding(10.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = ov.attachmentLabel.ifBlank { ShiftDateUtils.formatShortDate(ov.dateKey) },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = buildString {
                  append(ShiftDateUtils.formatShortDate(ov.dateKey))
                  append(" • ")
                  append(targetLabel)
                  if (ov.shiftCodeOverride.isNotBlank()) {
                    append(" • ")
                    append(ShiftType.fromCode(ov.shiftCodeOverride)?.label ?: ov.shiftCodeOverride)
                  }
                  if (ov.swapWithName.isNotBlank()) {
                    append(" • Tukar: ${ov.swapWithName}")
                  }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
    item { Spacer(Modifier.height(16.dp)) }
  }
}

@Composable
private fun StatMetricCard(
  title: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = bg) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = fg,
      )
      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

// ----------------------------------------------------------------------------
// BAGIAN 5: KALENDER BULANAN INTERAKTIF
// ----------------------------------------------------------------------------
/** NAMA: MonthlyCalendarScreen — FUNGSI: Kalender grid bulanan interaktif + detail lampiran tanggal. */
@Composable
private fun MonthlyCalendarScreen(
  data: JadwalkuBoardData,
  visibleYear: Int,
  visibleMonth: Int,
  selectedDateKey: String,
  onChangeMonth: (Int) -> Unit,
  onJumpToday: () -> Unit,
  onSelectDate: (String) -> Unit,
  onSelectRegu: (Int) -> Unit,
  onEditOverride: (String) -> Unit,
) {
  val todayKey = ShiftDateUtils.todayKey()
  val gridCells = remember(visibleYear, visibleMonth) {
    ShiftDateUtils.buildMonthGrid(visibleYear, visibleMonth)
  }
  val activeMemberId = ShiftDateUtils.activePhaseMemberId(data.config.selectedRegu, data.members)
  val selectedOv = ShiftEngine.pickOverrideForMember(
    data.overridesByDateList[selectedDateKey].orEmpty(),
    activeMemberId,
  )
  val selectedInfo = ShiftEngine.resolveDaySchedule(
    dateKey = selectedDateKey,
    config = data.config,
    reguIndex = data.config.selectedRegu,
    override = selectedOv,
    memberId = activeMemberId,
  )
  val activeName = ShiftDateUtils.activePhaseLabel(data.config.selectedRegu, data.members)
  val selectedPalette = shiftPalette(selectedInfo.effectiveShift)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = { onChangeMonth(-1) },
              modifier = Modifier.testTag("calendar_prev_month"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Bulan sebelumnya")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth),
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "$activeName • Klik tanggal untuk detail",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onChangeMonth(1) },
              modifier = Modifier.testTag("calendar_next_month"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Bulan berikutnya")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = onJumpToday,
              modifier = Modifier.height(48.dp).testTag("calendar_today_button"),
              contentPadding = PaddingValues(horizontal = 12.dp),
            ) {
              Text("Hari Ini")
            }
            data.members.filter { it.activeMember }.forEach { member ->
              FilterChip(
                selected = data.config.selectedRegu == member.reguIndex,
                onClick = { onSelectRegu(member.reguIndex) },
                label = { Text(member.fullName) },
              )
            }
          }

          Row(modifier = Modifier.fillMaxWidth()) {
            ShiftDateUtils.weekdayHeaders().forEach { dayName ->
              Text(
                text = dayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
              )
            }
          }

          gridCells.chunked(7).forEach { week ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              week.forEach { dateKey ->
                if (dateKey == null) {
                  Spacer(modifier = Modifier.weight(1f).height(52.dp))
                } else {
                  val matchedOv = ShiftEngine.pickOverrideForMember(
                    data.overridesByDateList[dateKey].orEmpty(),
                    activeMemberId,
                  )
                  val info = ShiftEngine.resolveDaySchedule(
                    dateKey, data.config, data.config.selectedRegu, matchedOv, activeMemberId,
                  )
                  val pal = shiftPalette(info.effectiveShift)
                  val dayNum = ShiftDateUtils.parseDateKey(dateKey).get(Calendar.DAY_OF_MONTH)
                  val isSelected = dateKey == selectedDateKey
                  val isToday = dateKey == todayKey
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = pal.bg,
                    border = when {
                      isSelected -> BorderStroke(2.5.dp, NavyPrimary)
                      isToday -> BorderStroke(1.5.dp, BrassAccent)
                      else -> null
                    },
                    modifier = Modifier
                      .weight(1f)
                      .height(52.dp)
                      .clickable { onSelectDate(dateKey) }
                      .testTag("calendar_cell_$dateKey"),
                  ) {
                    Box(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                      Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                      ) {
                        Text(
                          text = "$dayNum",
                          fontFamily = JetBrainsMonoFamily,
                          fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                          fontSize = 12.sp,
                          color = pal.fg,
                        )
                        Text(
                          text = info.effectiveShift.shortLabel,
                          fontFamily = JetBrainsMonoFamily,
                          fontWeight = FontWeight.Bold,
                          fontSize = 11.sp,
                          color = pal.fg,
                        )
                      }
                      if (info.hasAttachment || info.isOverridden) {
                        Box(
                          modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (info.effectiveShift == ShiftType.LIBUR) Color.White else BrassAccent),
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              ShiftType.PAGI_DEPAN to "D Pagi Depan",
              ShiftType.PAGI_BELAKANG to "B Pagi Belakang",
              ShiftType.MALAM_1 to "M Malam",
              ShiftType.LIBUR to "L Libur",
              ShiftType.TUKAR to "TK Tukar",
              ShiftType.IZIN to "IZ/SK Izin/Sakit",
            ).forEach { (type, text) ->
              val pal = shiftPalette(type)
              Surface(shape = RoundedCornerShape(8.dp), color = pal.bg) {
                Text(
                  text = text,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = pal.fg,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
      }
    }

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
              Text(ShiftDateUtils.formatFullDate(selectedDateKey), style = MaterialTheme.typography.titleMedium)
              Text(
                text = "Rotasi otomatis: ${selectedInfo.baseShift.label} (Hari ke-${selectedInfo.cycleDayNumber})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(shape = RoundedCornerShape(10.dp), color = selectedPalette.bg) {
              Text(
                text = selectedInfo.effectiveShift.shortLabel,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = selectedPalette.fg,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
          }

          HorizontalDivider()

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Status Aktif", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              "${selectedInfo.effectiveShift.label} • ${selectedInfo.timeRange}",
              style = MaterialTheme.typography.labelLarge,
            )
          }

          selectedInfo.override?.let { ov ->
            if (ov.attachmentLabel.isNotBlank()) {
              Surface(shape = RoundedCornerShape(10.dp), color = BrassSoft, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Filled.Attachment, contentDescription = null, tint = BrassOnAccent, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(ov.attachmentLabel, color = BrassOnAccent, fontWeight = FontWeight.SemiBold)
                }
              }
            }
            if (ov.swapWithName.isNotBlank()) {
              Text("Pengganti / Tukar Shift: ${ov.swapWithName}", style = MaterialTheme.typography.bodyMedium)
            }
            if (ov.attachmentNote.isNotBlank()) {
              Text("Catatan: ${ov.attachmentNote}", style = MaterialTheme.typography.bodyMedium)
            }
            if (ov.approvedBy.isNotBlank()) {
              Text("Disetujui oleh: ${ov.approvedBy}", style = MaterialTheme.typography.labelMedium, color = ShiftPagiDepanFg)
            }
          }

          Button(
            onClick = { onEditOverride(selectedDateKey) },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_selected_date_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (selectedInfo.override != null) "Ubah Lampiran / Tukar Shift" else "Tambah Lampiran / Tukar Shift")
          }
        }
      }
    }
    item { Spacer(Modifier.height(72.dp)) }
  }
}

// ----------------------------------------------------------------------------
// BAGIAN 6: STRUKTUR ORGANISASI HIERARKIS
// ----------------------------------------------------------------------------
/** NAMA: OrgStructureScreen — FUNGSI: Menampilkan struktur personel Klinik Rahayu. */
@Composable
private fun OrgStructureScreen(
  data: JadwalkuBoardData,
  trustedUnlocked: Boolean,
  onEditMember: (OrgMember) -> Unit,
  onResignMember: (OrgMember) -> Unit,
  onReactivateMember: (OrgMember) -> Unit,
  onDeleteMember: (OrgMember) -> Unit,
  onOpenSwapRotation: () -> Unit,
  onRequestUnlock: () -> Unit,
) {
  val activeMembers = remember(data.members) { data.members.filter { it.activeMember } }
  val inactiveMembers = remember(data.members) { data.members.filter { !it.activeMember } }
  val grouped = remember(activeMembers) {
    activeMembers.groupBy { it.rankLevel }.toSortedMap()
  }
  var memberPendingDelete by remember { mutableStateOf<OrgMember?>(null) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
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
              Text("Struktur Organisasi", style = MaterialTheme.typography.titleLarge)
              Text(
                text = "${activeMembers.size} aktif • ${inactiveMembers.size} resign/nonaktif • ${activeMembers.count { it.trustedOfficer }} pihak kepercayaan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (!trustedUnlocked) {
              OutlinedButton(onClick = onRequestUnlock, modifier = Modifier.height(48.dp)) {
                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Buka Kunci")
              }
            }
          }
          if (trustedUnlocked && activeMembers.size >= 2) {
            OutlinedButton(
              onClick = onOpenSwapRotation,
              modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Tukar Slot / Atur Fase Bulan Depan")
            }
          }
        }
      }
    }

    grouped.forEach { (rank, list) ->
      val tierTitle = when (rank) {
        1 -> "Tingkat 1 • Koordinator Utama"
        2 -> "Tingkat 2 • Koordinator / Danru"
        3 -> "Tingkat 3 • Wakaru / Pihak Kepercayaan"
        else -> "Tingkat 4 • Petugas Security (D / B / M)"
      }
      item(key = "tier_$rank") {
        Text(
          text = tierTitle,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = 4.dp),
        )
      }
      items(list, key = { it.id }) { member ->
        val startShift = ShiftEngine.computeShiftForRegu(data.config.cycleStartDate, member.reguIndex, data.config.cycleStartDate).first
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = CircleShape,
              color = if (member.trustedOfficer) BrassSoft else MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.size(46.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = member.fullName.take(2).uppercase(Locale.forLanguageTag("id-ID")),
                  fontWeight = FontWeight.Bold,
                  color = if (member.trustedOfficer) BrassOnAccent else MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = member.fullName,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                if (member.trustedOfficer) {
                  Spacer(Modifier.width(6.dp))
                  Icon(Icons.Filled.VerifiedUser, contentDescription = "Pihak Kepercayaan", tint = BrassAccent, modifier = Modifier.size(16.dp))
                }
              }
              Text(member.roleTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(
                text = "Awal Siklus: ${startShift.shortLabel} • ${member.badgeNumber.ifBlank { "ID-" }} • ${member.phoneLabel.ifBlank { "Radio -" }}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (trustedUnlocked) {
              IconButton(onClick = { onEditMember(member) }, modifier = Modifier.testTag("edit_member_${member.id}")) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit ${member.fullName}")
              }
              IconButton(onClick = { onResignMember(member) }, modifier = Modifier.testTag("resign_member_${member.id}")) {
                Icon(Icons.Filled.PersonOff, contentDescription = "Tandai ${member.fullName} resign", tint = BrassAccent)
              }
              IconButton(onClick = { memberPendingDelete = member }, modifier = Modifier.testTag("delete_member_${member.id}")) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus ${member.fullName}", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }
    }

    if (inactiveMembers.isNotEmpty()) {
      item(key = "tier_resign") {
        Text(
          text = "Riwayat Personel Nonaktif / Resign",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.error,
          modifier = Modifier.padding(top = 8.dp),
        )
      }
      items(inactiveMembers, key = { "res_${it.id}" }) { member ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(member.fullName, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "Resign: ${member.resignDate.ifBlank { "-" }} • ${member.resignReason.ifBlank { "Nonaktif" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (trustedUnlocked) {
              OutlinedButton(
                onClick = { onReactivateMember(member) },
                modifier = Modifier.height(48.dp),
              ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Aktifkan")
              }
            }
          }
        }
      }
    }

    item { Spacer(Modifier.height(72.dp)) }
  }

  val toDelete = memberPendingDelete
  if (toDelete != null) {
    AlertDialog(
      onDismissRequest = { memberPendingDelete = null },
      title = { Text("Hapus Permanen Personel?") },
      text = { Text("Jika ${toDelete.fullName} resign, disarankan pakai ikon Resign agar riwayat tetap tersimpan. Yakin hapus permanen?") },
      confirmButton = {
        Button(
          onClick = {
            memberPendingDelete = null
            onDeleteMember(toDelete)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text("Hapus")
        }
      },
      dismissButton = {
        TextButton(onClick = { memberPendingDelete = null }) { Text("Batal") }
      },
    )
  }
}

// ----------------------------------------------------------------------------
// BAGIAN 7: PANEL PIHAK KEPERCAYAAN, NOTIFIKASI & PENYIMPANAN LOKAL
// ----------------------------------------------------------------------------
/** NAMA: TrustedControlScreen — FUNGSI: Pengaturan PIN, Notifikasi, Siklus, & Reset Data (Tanpa HTML). */
@Composable
private fun TrustedControlScreen(
  data: JadwalkuBoardData,
  visibleYear: Int,
  visibleMonth: Int,
  trustedUnlocked: Boolean,
  onUnlock: (String) -> Boolean,
  onLock: () -> Unit,
  onSaveConfig: (BoardConfig, String) -> Unit,
  onExportBackupJson: ((String) -> Unit) -> Unit,
  onImportBackupJson: (String) -> Unit,
  onPrintPdf: () -> Unit,
  onSavePdf: () -> Unit,
  onResetAllData: () -> Unit,
  onShowToast: (String) -> Unit,
) {
  val context = LocalContext.current

  var orgName by remember(data.config.organizationName) { mutableStateOf(data.config.organizationName) }
  var officerName by remember(data.config.trustedOfficerName) { mutableStateOf(data.config.trustedOfficerName) }
  var cycleStartDate by remember(data.config.cycleStartDate) { mutableStateOf(data.config.cycleStartDate) }
  var morningStart by remember(data.config.morningStart) { mutableStateOf(data.config.morningStart) }
  var morningEnd by remember(data.config.morningEnd) { mutableStateOf(data.config.morningEnd) }
  var nightStart by remember(data.config.nightStart) { mutableStateOf(data.config.nightStart) }
  var nightEnd by remember(data.config.nightEnd) { mutableStateOf(data.config.nightEnd) }
  var pinInput by remember { mutableStateOf("") }
  var newPinInput by remember { mutableStateOf("") }
  var showResetConfirm by remember { mutableStateOf(false) }
  var pendingBackupJson by remember { mutableStateOf<String?>(null) }

  val saveBackupLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    val json = pendingBackupJson
    pendingBackupJson = null
    if (uri != null && json != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(json.toByteArray(Charsets.UTF_8))
        } ?: error("Lokasi penyimpanan tidak dapat dibuka.")
      }.onSuccess {
        onShowToast("Cadangan JSON berhasil disimpan di perangkat!")
      }.onFailure { err ->
        onShowToast("Gagal menyimpan cadangan: ${err.localizedMessage ?: "Coba lagi"}")
      }
    }
  }

  val openBackupLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.use { inp ->
          inp.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("File tidak dapat dibaca.")
      }.onSuccess { jsonText ->
        onImportBackupJson(jsonText)
      }.onFailure { err ->
        onShowToast("Gagal membaca file cadangan: ${err.localizedMessage ?: "Coba lagi"}")
      }
    }
  }

  var notifGranted by remember {
    mutableStateOf(ShiftNotificationHelper.hasNotificationPermission(context))
  }
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner, context) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        notifGranted = ShiftNotificationHelper.hasNotificationPermission(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }
  val permissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission(),
  ) { granted ->
    notifGranted = granted
    if (granted) {
      ShiftNotificationHelper.scheduleUpcomingReminders(context, data.config, data.overridesByDateList, data.members)
      onShowToast("Izin notifikasi diberikan. Pengingat shift aktif!")
    } else {
      onShowToast("Izin notifikasi ditolak. Aktifkan di Pengaturan sistem untuk pengingat otomatis.")
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Akses Pihak Kepercayaan
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (trustedUnlocked) BrassSoft else MaterialTheme.colorScheme.surface,
        ),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (trustedUnlocked) Icons.Filled.VerifiedUser else Icons.Filled.Lock,
              contentDescription = null,
              tint = if (trustedUnlocked) BrassOnAccent else MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Akses Pihak Kepercayaan",
                style = MaterialTheme.typography.titleMedium,
                color = if (trustedUnlocked) BrassOnAccent else MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = if (trustedUnlocked) "Aktif — dapat mengubah jadwal, personel & lampiran." else "Terkunci — masukkan PIN untuk membuka kontrol.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (trustedUnlocked) BrassOnAccent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (!trustedUnlocked && data.config.trustedPinHash.isNotBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              OutlinedTextField(
                value = pinInput,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput = it },
                label = { Text("PIN Pihak Kepercayaan") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("trusted_pin_input"),
              )
              Button(
                onClick = { if (onUnlock(pinInput)) pinInput = "" },
                modifier = Modifier.height(52.dp).testTag("unlock_pin_button"),
              ) {
                Text("Buka")
              }
            }
          } else if (trustedUnlocked) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              OutlinedTextField(
                value = newPinInput,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPinInput = it },
                label = { Text("Atur PIN Baru (4-6 digit)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
              Button(
                onClick = {
                  if (newPinInput.length in 4..6) {
                    onSaveConfig(
                      data.config.copy(trustedPinHash = SecurityPinHelper.hashPin(newPinInput)),
                      "PIN Pihak Kepercayaan disimpan.",
                    )
                    newPinInput = ""
                  } else {
                    onShowToast("Masukkan 4 hingga 6 angka PIN.")
                  }
                },
                modifier = Modifier.height(52.dp),
              ) {
                Text("Simpan")
              }
            }
            if (data.config.trustedPinHash.isNotBlank()) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onLock, modifier = Modifier.weight(1f).height(48.dp)) {
                  Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Kunci Sekarang")
                }
                TextButton(
                  onClick = { onSaveConfig(data.config.copy(trustedPinHash = ""), "Kunci PIN dinonaktifkan.") },
                  modifier = Modifier.height(48.dp),
                ) {
                  Text("Hapus PIN")
                }
              }
            }
          }
        }
      }
    }

    // 2. Pengingat Shift Otomatis
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(
                imageVector = if (data.config.reminderActive) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.width(10.dp))
              Column {
                Text("Pengingat Shift Otomatis", style = MaterialTheme.typography.titleMedium)
                Text(
                  text = if (data.config.reminderActive) "Aktif ${data.config.reminderMinutes} menit sebelum shift" else "Pengingat dimatikan",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Switch(
              checked = data.config.reminderActive,
              onCheckedChange = { active ->
                onSaveConfig(
                  data.config.copy(reminderActive = active),
                  if (active) "Pengingat otomatis diaktifkan." else "Pengingat otomatis dimatikan.",
                )
                if (active && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                  permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
              },
              modifier = Modifier.testTag("reminder_toggle_switch"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(15, 30, 45, 60, 90).forEach { mins ->
              FilterChip(
                selected = data.config.reminderMinutes == mins,
                onClick = { onSaveConfig(data.config.copy(reminderMinutes = mins), "Pengingat diatur $mins menit sebelumnya.") },
                label = { Text("${mins} mnt") },
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
              Button(
                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("request_notif_permission_button"),
              ) {
                Text("Izinkan Notifikasi")
              }
            }
            OutlinedButton(
              onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                  permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                  val name = ShiftDateUtils.activePhaseLabel(data.config.selectedRegu, data.members)
                  ShiftNotificationHelper.showNotificationNow(
                    context = context,
                    title = "Uji Pengingat Jadwalku Security",
                    message = "Pengingat aktif ${data.config.reminderMinutes} menit sebelum tugas $name (${data.config.organizationName}).",
                  )
                  onShowToast("Notifikasi uji dikirim ke bilah status.")
                }
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("test_notification_button"),
            ) {
              Text("Uji Notifikasi")
            }
          }
        }
      }
    }

    // 3. Pengaturan Siklus & Jam Tugas
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Pengaturan Siklus & Jam Tugas", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = orgName,
            onValueChange = { orgName = it },
            label = { Text("Nama Lokasi / Klinik / Pos") },
            enabled = trustedUnlocked,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = officerName,
            onValueChange = { officerName = it },
            label = { Text("Nama Pihak Kepercayaan / Danru") },
            enabled = trustedUnlocked,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = cycleStartDate,
            onValueChange = { cycleStartDate = it },
            label = { Text("Tanggal Mulai Siklus (YYYY-MM-DD)") },
            enabled = trustedUnlocked,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = morningStart,
              onValueChange = { morningStart = it },
              label = { Text("Pagi Mulai") },
              enabled = trustedUnlocked,
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = morningEnd,
              onValueChange = { morningEnd = it },
              label = { Text("Pagi Selesai") },
              enabled = trustedUnlocked,
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = nightStart,
              onValueChange = { nightStart = it },
              label = { Text("Malam Mulai") },
              enabled = trustedUnlocked,
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = nightEnd,
              onValueChange = { nightEnd = it },
              label = { Text("Malam Selesai") },
              enabled = trustedUnlocked,
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          Button(
            onClick = {
              onSaveConfig(
                data.config.copy(
                  organizationName = orgName.trim(),
                  trustedOfficerName = officerName.trim(),
                  cycleStartDate = cycleStartDate.trim(),
                  morningStart = morningStart.trim(),
                  morningEnd = morningEnd.trim(),
                  nightStart = nightStart.trim(),
                  nightEnd = nightEnd.trim(),
                ),
                "Pengaturan siklus shift diperbarui.",
              )
            },
            enabled = trustedUnlocked,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_cycle_config_button"),
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Simpan Pengaturan Siklus")
          }
        }
      }
    }

    // 4. Cetak PDF & Cadangan Data Lokal (JSON)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          val monthTitle = ShiftDateUtils.formatMonthYear(visibleYear, visibleMonth)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Cetak PDF & Cadangan Offline", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "SQLite • ${data.members.size} tim • ${data.fieldLogs.size} log STOR • ${data.attendanceLogs.size} absensi • ${data.overrides.size} lampiran.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = onPrintPdf,
              modifier = Modifier.weight(1f).height(48.dp),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Cetak PDF", maxLines = 1)
            }
            OutlinedButton(
              onClick = onSavePdf,
              modifier = Modifier.weight(1f).height(48.dp),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Simpan PDF", maxLines = 1)
            }
          }
          Text(
            text = "Periode cetak aktif: $monthTitle (ganti bulan dari Board / Kalender).",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          HorizontalDivider()
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                onExportBackupJson { json ->
                  pendingBackupJson = json
                  saveBackupLauncher.launch("Backup_Jadwalku_${ShiftDateUtils.todayKey()}.json")
                }
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("export_backup_json_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Cadangkan", maxLines = 1)
            }
            OutlinedButton(
              onClick = { openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
              enabled = trustedUnlocked,
              modifier = Modifier.weight(1f).height(48.dp).testTag("import_backup_json_button"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Pulihkan", maxLines = 1)
            }
          }
          OutlinedButton(
            onClick = { showResetConfirm = true },
            enabled = trustedUnlocked,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_local_data_button"),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Reset ke Jadwal Klinik Rahayu")
          }
        }
      }
    }
    item { Spacer(Modifier.height(24.dp)) }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("Reset Data Lokal?") },
      text = { Text("Semua lampiran tanggal dan perubahan personel akan dikembalikan ke jadwal awal Klinik Utama Rawat Inap Rahayu (Januari 2027).") },
      confirmButton = {
        Button(
          onClick = {
            showResetConfirm = false
            onResetAllData()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) { Text("Batal") }
      },
    )
  }
}

// ----------------------------------------------------------------------------
// BAGIAN 8: MODAL BOTTOM SHEET EDITOR
// ----------------------------------------------------------------------------
/** NAMA: DateOverrideEditorSheet — FUNGSI: Tambah/ubah lampiran tanggal, tukar shift, izin/sakit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateOverrideEditorSheet(
  dateKey: String,
  preselectedMemberId: String?,
  members: List<OrgMember>,
  existing: DateOverride?,
  config: BoardConfig,
  trustedUnlocked: Boolean,
  onDismiss: () -> Unit,
  onSave: (DateOverride) -> Unit,
  onReset: () -> Unit,
) {
  var targetMemberId by remember(dateKey, preselectedMemberId) {
    mutableStateOf(existing?.targetMemberId ?: preselectedMemberId.orEmpty())
  }
  var selectedShiftCode by remember(dateKey) { mutableStateOf(existing?.shiftCodeOverride ?: "") }
  var attachmentLabel by remember(dateKey) { mutableStateOf(existing?.attachmentLabel ?: "") }
  var attachmentNote by remember(dateKey) { mutableStateOf(existing?.attachmentNote ?: "") }
  var swapWithName by remember(dateKey) { mutableStateOf(existing?.swapWithName ?: "") }
  var approvedBy by remember(dateKey) {
    mutableStateOf(existing?.approvedBy?.ifBlank { config.trustedOfficerName } ?: config.trustedOfficerName)
  }
  val hasContent = selectedShiftCode.isNotBlank() ||
    attachmentLabel.isNotBlank() ||
    attachmentNote.isNotBlank() ||
    swapWithName.isNotBlank()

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
          Text("Lampiran & Status Tanggal", style = MaterialTheme.typography.titleLarge)
          Text(ShiftDateUtils.formatFullDate(dateKey), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Filled.Close, contentDescription = "Tutup")
        }
      }

      Text("Berlaku Untuk", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = targetMemberId.isBlank(),
          onClick = { targetMemberId = "" },
          label = { Text("Semua") },
        )
        members.forEach { member ->
          FilterChip(
            selected = targetMemberId == member.id,
            onClick = { targetMemberId = member.id },
            label = { Text(member.fullName) },
          )
        }
      }

      Text("Ganti Status Shift (opsional)", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = selectedShiftCode.isEmpty(),
          onClick = { selectedShiftCode = "" },
          label = { Text("Otomatis") },
        )
        ShiftType.entries.forEach { shift ->
          FilterChip(
            selected = selectedShiftCode == shift.code,
            onClick = { selectedShiftCode = shift.code },
            label = { Text("${shift.shortLabel} • ${shift.label}") },
          )
        }
      }

      OutlinedTextField(
        value = attachmentLabel,
        onValueChange = { if (it.length <= 100) attachmentLabel = it },
        label = { Text("Judul Lampiran / Surat Tugas") },
        placeholder = { Text("Misal: Surat Tukar Shift #04") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("override_label_input"),
      )
      OutlinedTextField(
        value = swapWithName,
        onValueChange = { if (it.length <= 80) swapWithName = it },
        label = { Text("Tukar Shift / Pengganti (opsional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = attachmentNote,
        onValueChange = { if (it.length <= 500) attachmentNote = it },
        label = { Text("Catatan Briefing / Keterangan Pos") },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier.fillMaxWidth().testTag("override_note_input"),
      )
      if (trustedUnlocked) {
        OutlinedTextField(
          value = approvedBy,
          onValueChange = { if (it.length <= 80) approvedBy = it },
          label = { Text("Disetujui Oleh (Pihak Kepercayaan)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (existing != null) {
          OutlinedButton(
            onClick = onReset,
            modifier = Modifier.weight(1f).height(48.dp).testTag("reset_override_button"),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Reset")
          }
        }
        Button(
          onClick = {
            val status = when {
              trustedUnlocked && selectedShiftCode.isNotBlank() -> OverrideStatus.DISETUJUI.code
              selectedShiftCode.isNotBlank() -> OverrideStatus.DIUBAH.code
              else -> OverrideStatus.LAMPIRAN.code
            }
            onSave(
              DateOverride(
                id = DateOverride.makeId(dateKey, targetMemberId),
                dateKey = dateKey,
                shiftCodeOverride = selectedShiftCode,
                targetMemberId = targetMemberId,
                attachmentLabel = attachmentLabel,
                attachmentNote = attachmentNote,
                swapWithName = swapWithName,
                approvedBy = if (trustedUnlocked) approvedBy else (existing?.approvedBy ?: ""),
                statusLabel = status,
              ),
            )
          },
          enabled = hasContent,
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_override_button"),
        ) {
          Text("Simpan")
        }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

/** NAMA: MemberEditorSheet — FUNGSI: Tambah / ubah personel dalam struktur organisasi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberEditorSheet(
  existing: OrgMember?,
  cycleStartDate: String,
  onDismiss: () -> Unit,
  onSave: (OrgMember) -> Unit,
) {
  var fullName by remember(existing?.id) { mutableStateOf(existing?.fullName ?: "") }
  var roleTitle by remember(existing?.id) { mutableStateOf(existing?.roleTitle ?: "") }
  var badgeNumber by remember(existing?.id) { mutableStateOf(existing?.badgeNumber ?: "") }
  var phoneLabel by remember(existing?.id) { mutableStateOf(existing?.phoneLabel ?: "") }
  var reguIndex by remember(existing?.id) { mutableIntStateOf(existing?.reguIndex ?: 0) }
  var rankLevel by remember(existing?.id) { mutableIntStateOf(existing?.rankLevel ?: 4) }
  var trustedOfficer by remember(existing?.id) { mutableStateOf(existing?.trustedOfficer ?: false) }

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
      Text(
        text = if (existing == null) "Tambah Personel Baru" else "Edit Data Personel",
        style = MaterialTheme.typography.titleLarge,
      )
      OutlinedTextField(
        value = fullName,
        onValueChange = { if (it.length <= 60) fullName = it },
        label = { Text("Nama Lengkap") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("member_name_input"),
      )
      OutlinedTextField(
        value = roleTitle,
        onValueChange = { if (it.length <= 50) roleTitle = it },
        label = { Text("Jabatan (Danru, Wakaru, Petugas Security, dll)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("member_role_input"),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = badgeNumber,
          onValueChange = { if (it.length <= 30) badgeNumber = it },
          label = { Text("No. ID (urutan tabel)") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = phoneLabel,
          onValueChange = { if (it.length <= 30) phoneLabel = it },
          label = { Text("Radio / HP") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      Text("Fase Awal Siklus (per ${ShiftDateUtils.formatShortDate(cycleStartDate)})", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        listOf(0 to "Mulai D", 1 to "Mulai B", 2 to "Mulai M1", 3 to "Mulai M2", 4 to "Mulai L").forEach { (idx, name) ->
          FilterChip(selected = reguIndex == idx, onClick = { reguIndex = idx }, label = { Text(name) })
        }
      }
      Text("Tingkat Jabatan", style = MaterialTheme.typography.labelLarge)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        listOf(1 to "Koordinator", 2 to "Danru", 3 to "Wakaru", 4 to "Anggota").forEach { (lv, lbl) ->
          FilterChip(selected = rankLevel == lv, onClick = { rankLevel = lv }, label = { Text(lbl) })
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Tandai sebagai Pihak Kepercayaan", style = MaterialTheme.typography.bodyLarge)
        Switch(checked = trustedOfficer, onCheckedChange = { trustedOfficer = it })
      }
      Button(
        onClick = {
          if (fullName.isNotBlank() && roleTitle.isNotBlank()) {
            onSave(
              OrgMember(
                id = existing?.id ?: "",
                fullName = fullName.trim().uppercase(Locale.forLanguageTag("id-ID")),
                roleTitle = roleTitle.trim(),
                reguIndex = reguIndex,
                badgeNumber = badgeNumber.trim(),
                phoneLabel = phoneLabel.trim(),
                rankLevel = rankLevel,
                trustedOfficer = trustedOfficer,
                activeMember = true,
              ),
            )
          }
        },
        enabled = fullName.isNotBlank() && roleTitle.isNotBlank(),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_member_button"),
      ) {
        Text("Simpan Personel")
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
