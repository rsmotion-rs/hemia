package com.example.notifications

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
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.MedicineItem
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

private const val CHANNEL_ID = "hemia_medicine_reminders"
private const val PREFS_NAME = "hemia_reminder_cache"
private const val KEY_REMINDERS_JSON = "reminders_json"

private const val EXTRA_MED_ID = "extra_med_id"
private const val EXTRA_MED_NAME = "extra_med_name"
private const val EXTRA_MED_DOSAGE = "extra_med_dosage"
private const val EXTRA_MED_MEAL = "extra_med_meal"
private const val EXTRA_MED_HOUR = "extra_med_hour"
private const val EXTRA_MED_MINUTE = "extra_med_minute"

object MedicineReminderScheduler {

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Gentle daily reminders for your scheduled medicines"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun syncAllReminders(context: Context, medicines: List<MedicineItem>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val oldArray = try {
            JSONArray(prefs.getString(KEY_REMINDERS_JSON, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }

        val currentIds = medicines.filter { it.reminderEnabled && it.id.isNotBlank() }
            .map { it.id }
            .toSet()

        // Cancel reminders removed or disabled
        for (i in 0 until oldArray.length()) {
            val obj = oldArray.optJSONObject(i) ?: continue
            val oldId = obj.optString("id")
            if (oldId.isNotBlank() && oldId !in currentIds) {
                cancelReminder(context, oldId)
            }
        }

        // Persist enabled reminders and schedule next window
        val newArray = JSONArray()
        medicines.filter { it.reminderEnabled && it.id.isNotBlank() }.forEach { med ->
            scheduleReminder(
                context = context,
                medId = med.id,
                name = med.name,
                dosage = med.dosage,
                mealLabel = med.resolvedMeal.label,
                hour = med.hour,
                minute = med.minute
            )
            newArray.put(
                JSONObject().apply {
                    put("id", med.id)
                    put("name", med.name)
                    put("dosage", med.dosage)
                    put("mealLabel", med.resolvedMeal.label)
                    put("hour", med.hour)
                    put("minute", med.minute)
                }
            )
        }
        prefs.edit().putString(KEY_REMINDERS_JSON, newArray.toString()).apply()
    }

    fun scheduleReminder(
        context: Context,
        medId: String,
        name: String,
        dosage: String,
        mealLabel: String,
        hour: Int,
        minute: Int,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
            putExtra(EXTRA_MED_ID, medId)
            putExtra(EXTRA_MED_NAME, name)
            putExtra(EXTRA_MED_DOSAGE, dosage)
            putExtra(EXTRA_MED_MEAL, mealLabel)
            putExtra(EXTRA_MED_HOUR, hour)
            putExtra(EXTRA_MED_MINUTE, minute)
        }
        val requestCode = medId.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        // Inexact/allow-while-idle avoids privileged exact-alarm restrictions.
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, medId: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, MedicineReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun cancelAllCachedReminders(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = try {
            JSONArray(prefs.getString(KEY_REMINDERS_JSON, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        for (i in 0 until arr.length()) {
            val id = arr.optJSONObject(i)?.optString("id").orEmpty()
            if (id.isNotBlank()) cancelReminder(context, id)
        }
        prefs.edit().remove(KEY_REMINDERS_JSON).apply()
    }

    internal fun rescheduleFromCache(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val arr = try {
            JSONArray(prefs.getString(KEY_REMINDERS_JSON, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            if (id.isNotBlank()) {
                scheduleReminder(
                    context = context,
                    medId = id,
                    name = obj.optString("name", "Medicine"),
                    dosage = obj.optString("dosage", ""),
                    mealLabel = obj.optString("mealLabel", "Any time"),
                    hour = obj.optInt("hour", 8),
                    minute = obj.optInt("minute", 0)
                )
            }
        }
    }
}

class MedicineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medId = intent.getStringExtra(EXTRA_MED_ID).orEmpty()
        val name = intent.getStringExtra(EXTRA_MED_NAME) ?: "Your medicine"
        val dosage = intent.getStringExtra(EXTRA_MED_DOSAGE).orEmpty()
        val mealLabel = intent.getStringExtra(EXTRA_MED_MEAL) ?: "Any time"
        val hour = intent.getIntExtra(EXTRA_MED_HOUR, 8)
        val minute = intent.getIntExtra(EXTRA_MED_MINUTE, 0)

        if (medId.isNotBlank()) {
            // Re-schedule for the next day
            MedicineReminderScheduler.scheduleReminder(
                context, medId, name, dosage, mealLabel, hour, minute
            )
        }

        if (!MedicineReminderScheduler.hasNotificationPermission(context)) return
        MedicineReminderScheduler.ensureNotificationChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            medId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = buildString {
            if (dosage.isNotBlank()) append(dosage).append(" · ")
            append(mealLabel)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Time for $name")
            .setContentText(subtitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(medId.hashCode(), notification)
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MedicineReminderScheduler.rescheduleFromCache(context)
        }
    }
}
