package com.example.studybuddy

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
import org.json.JSONObject

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {

            val storage = StorageHelper(context)
            val items = storage.load("reminders")

            for (item in items) {

                if (item.optLong("time") >
                    System.currentTimeMillis()
                ) {
                    schedule(context, item)
                } else {
                    notify(
                        context,
                        item.optInt("id"),
                        item.optString("message")
                    )
                }
            }

            storage.save(
                "reminders",
                items.filter {
                    it.optLong("time") >
                            System.currentTimeMillis()
                }
            )

            return
        }

        val id = intent.getIntExtra("id", 100)

        val message = intent.getStringExtra("message")
            ?: "Time to study!"

        notify(context, id, message)

        val storage = StorageHelper(context)

        val items = storage.load("reminders")

        items.removeAll {
            it.optInt("id") == id
        }

        storage.save("reminders", items)
    }

    companion object {

        private const val channelId = "studybuddy_reminders"

        fun schedule(context: Context, item: JSONObject) {

            val intent = Intent(
                context,
                ReminderReceiver::class.java
            )

            intent.putExtra("id", item.optInt("id"))

            intent.putExtra(
                "message",
                item.optString("message")
            )

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                item.optInt("id"),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

            val alarm = context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

            alarm.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                item.optLong("time"),
                pendingIntent
            )
        }

        fun cancel(context: Context, id: Int) {

            val intent = Intent(
                context,
                ReminderReceiver::class.java
            )

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_NO_CREATE or
                        PendingIntent.FLAG_IMMUTABLE
            )

            if (pendingIntent != null) {

                val alarm = context.getSystemService(
                    Context.ALARM_SERVICE
                ) as AlarmManager

                alarm.cancel(pendingIntent)

                pendingIntent.cancel()
            }
        }

        fun notify(
            context: Context,
            id: Int,
            message: String
        ) {

            if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            if (Build.VERSION.SDK_INT >= 26) {

                val channel = NotificationChannel(
                    channelId,
                    "Study Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                )

                manager.createNotificationChannel(channel)
            }

            val intent = Intent(
                context,
                MainActivity::class.java
            )

            val pendingIntent = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(
                context,
                channelId
            )
                .setSmallIcon(
                    android.R.drawable.ic_popup_reminder
                )
                .setContentTitle("StudyBuddy Reminder")
                .setContentText(message)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(message)
                )
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            manager.notify(id, notification)
        }
    }
}