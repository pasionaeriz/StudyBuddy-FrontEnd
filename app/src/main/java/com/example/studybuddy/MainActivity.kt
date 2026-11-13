
package com.example.studybuddy

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.core.app.NotificationCompat

class MainActivity : Activity() {

    private val channelId = "studybuddy_reminders"
    private val notificationRequestCode = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        createNotificationChannel()

        val btnGradeCalculator =
            findViewById<Button>(R.id.btnGradeCalculator)

        val btnStudyPlanner =
            findViewById<Button>(R.id.btnStudyPlanner)

        val btnStudyReminder =
            findViewById<Button>(R.id.btnStudyReminder)

        // INTENT 1: OPEN GRADE CALCULATOR
        btnGradeCalculator.setOnClickListener {
            val intent = Intent(
                this,
                GradeCalculatorActivity::class.java
            )

            startActivity(intent)

            Toast.makeText(
                this,
                "Opening Grade Calculator...",
                Toast.LENGTH_SHORT
            ).show()
        }

        // INTENT 2: OPEN STUDY PLANNER
        btnStudyPlanner.setOnClickListener {
            val intent = Intent(
                this,
                StudyPlannerActivity::class.java
            )

            startActivity(intent)

            Toast.makeText(
                this,
                "Opening Study Planner...",
                Toast.LENGTH_SHORT
            ).show()
        }

        // NOTIFICATION BUTTON
        btnStudyReminder.setOnClickListener {

            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    notificationRequestCode
                )

            } else {
                showStudyNotification()
            }
        }
    }

    // HANDLE NOTIFICATION PERMISSION RESULT
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == notificationRequestCode) {

            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                showStudyNotification()

            } else {
                Toast.makeText(
                    this,
                    "Notification permission denied.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // CREATE NOTIFICATION CHANNEL
    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Study Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            channel.description =
                "StudyBuddy reminder notifications"

            val manager = getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    // DISPLAY STUDY NOTIFICATION
    private fun showStudyNotification() {

        val notification = NotificationCompat.Builder(
            this,
            channelId
        )
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("StudyBuddy Reminder")
            .setContentText(
                "Time to study! Stay focused and achieve your goals."
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.notify(100, notification)

        Toast.makeText(
            this,
            "Study reminder sent!",
            Toast.LENGTH_SHORT
        ).show()
    }
}
