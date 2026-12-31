package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

// ============================================================================
// NAMA FILE : JadwalkuNotifications.kt
// FUNGSI    : Pengelola notifikasi pengingat otomatis shift kerja security
//             menggunakan AlarmManager (ramah baterai & patuh kebijakan Play),
//             NotificationChannel, serta pemulihan otomatis saat boot ulang.
// ============================================================================

private const val CHANNEL_ID = "jadwalku_shift_reminders"
private const val PREFS_NAME = "jadwalku_reminder_prefs"
private const val REQUEST_CODE_BASE = 4100

/**
 * NAMA   : ShiftNotificationHelper
 * FUNGSI : Membuat channel notifikasi, menjadwalkan pengingat shift 7 hari
 *          ke depan, dan mengirim notifikasi uji coba langsung.
 */
object ShiftNotificationHelper {
  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      val channel = NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.notif_channel_name),
        NotificationManager.IMPORTANCE_HIGH,
      ).apply {
        description = context.getString(R.string.notif_channel_desc)
      }
      manager.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  // Simpan snapshot konfigurasi terakhir agar bisa dijadwalkan ulang setelah restart HP
  fun cacheConfig(context: Context, config: BoardConfig) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
      .putBoolean("active", config.reminderActive)
      .putInt("minutes", config.reminderMinutes)
      .putInt("regu", config.selectedRegu)
      .putString("startDate", config.cycleStartDate)
      .putString("morningStart", config.morningStart)
      .putString("morningEnd", config.morningEnd)
      .putString("nightStart", config.nightStart)
      .putString("nightEnd", config.nightEnd)
      .putString("orgName", config.organizationName)
      .apply()
  }

  fun loadCachedConfig(context: Context): BoardConfig? {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val startDate = prefs.getString("startDate", null) ?: return null
    return BoardConfig(
      organizationName = prefs.getString("orgName", "Klinik Utama Rawat Inap Rahayu") ?: "Klinik Utama Rawat Inap Rahayu",
      cycleStartDate = startDate,
      morningStart = prefs.getString("morningStart", "07:00") ?: "07:00",
      morningEnd = prefs.getString("morningEnd", "19:00") ?: "19:00",
      nightStart = prefs.getString("nightStart", "19:00") ?: "19:00",
      nightEnd = prefs.getString("nightEnd", "07:00") ?: "07:00",
      reminderMinutes = prefs.getInt("minutes", 30),
      reminderActive = prefs.getBoolean("active", true),
      selectedRegu = prefs.getInt("regu", 3),
    )
  }

  // Jadwalkan pengingat shift otomatis untuk 7 hari ke depan
  fun scheduleUpcomingReminders(
    context: Context,
    config: BoardConfig,
    overridesByDateList: Map<String, List<DateOverride>>,
    members: List<OrgMember> = emptyList(),
  ) {
    ensureChannel(context)
    cacheConfig(context, config)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    cancelAllReminders(context, alarmManager)
    if (!config.reminderActive) return

    val nowMs = System.currentTimeMillis()
    val today = ShiftDateUtils.todayKey()
    val activeMemberId = ShiftDateUtils.activePhaseMemberId(config.selectedRegu, members)
    val activeLabel = if (members.isNotEmpty()) {
      ShiftDateUtils.activePhaseLabel(config.selectedRegu, members)
    } else {
      ShiftDateUtils.reguLabel(config.selectedRegu)
    }

    for (dayOffset in 0 until 7) {
      val dateKey = ShiftDateUtils.addDays(today, dayOffset)
      val matched = ShiftEngine.pickOverrideForMember(overridesByDateList[dateKey].orEmpty(), activeMemberId)
      val info = ShiftEngine.resolveDaySchedule(
        dateKey,
        config,
        config.selectedRegu,
        matched,
        activeMemberId,
      )
      if (!info.effectiveShift.isWorking) continue

      val clockText = if (info.effectiveShift.isNight) config.nightStart else config.morningStart
      val triggerMs = buildTriggerMillis(dateKey, clockText, config.reminderMinutes) ?: continue
      if (triggerMs <= nowMs + 10_000L) continue

      val intent = Intent(context, ShiftReminderReceiver::class.java).apply {
        putExtra("title", "Pengingat ${info.effectiveShift.label}")
        putExtra(
          "message",
          "$activeLabel mulai tugas jam $clockText (${info.effectiveShift.postLabel}) • ${config.organizationName}",
        )
        putExtra("notifId", REQUEST_CODE_BASE + dayOffset)
      }
      val pending = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE_BASE + dayOffset,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pending)
    }
  }

  private fun cancelAllReminders(context: Context, alarmManager: AlarmManager) {
    for (dayOffset in 0 until 7) {
      val intent = Intent(context, ShiftReminderReceiver::class.java)
      val pending = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE_BASE + dayOffset,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
      if (pending != null) {
        alarmManager.cancel(pending)
        pending.cancel()
      }
    }
  }

  private fun buildTriggerMillis(dateKey: String, clockText: String, leadMinutes: Int): Long? {
    if (!ShiftDateUtils.isValidClock(clockText)) return null
    val parts = clockText.split(":")
    val hour = parts[0].toIntOrNull() ?: return null
    val minute = parts[1].toIntOrNull() ?: return null
    val cal = ShiftDateUtils.parseDateKey(dateKey).apply {
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.MINUTE, -leadMinutes)
    }
    return cal.timeInMillis
  }

  // Kirim notifikasi langsung untuk menguji fungsi pengingat
  fun showNotificationNow(context: Context, title: String, message: String, notifId: Int = 9001) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val contentPending = PendingIntent.getActivity(
      context,
      notifId,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(contentPending)
      .build()

    NotificationManagerCompat.from(context).notify(notifId, notification)
  }
}

/**
 * NAMA   : ShiftReminderReceiver
 * FUNGSI : Menerima sinyal AlarmManager lalu menampilkan notifikasi pengingat shift.
 */
class ShiftReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val title = intent.getStringExtra("title") ?: "Pengingat Shift Security"
    val message = intent.getStringExtra("message") ?: "Saatnya persiapan serah terima shift."
    val notifId = intent.getIntExtra("notifId", 9000)
    ShiftNotificationHelper.showNotificationNow(context, title, message, notifId)
  }
}

/**
 * NAMA   : ShiftBootReceiver
 * FUNGSI : Menjadwalkan ulang alarm pengingat shift setelah perangkat reboot.
 */
class ShiftBootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
      val cached = ShiftNotificationHelper.loadCachedConfig(context) ?: return
      ShiftNotificationHelper.scheduleUpcomingReminders(context, cached, emptyMap())
    }
  }
}
