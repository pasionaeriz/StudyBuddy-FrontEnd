package com.example.studybuddy

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReminderActivity : BaseActivity() {

    private var selectedTime = 0L
    private var pendingSchedule = false

    private lateinit var message: EditText
    private lateinit var selectedDate: TextView
    private lateinit var reminderList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        selectedTime = savedInstanceState
            ?.getLong("selectedTime") ?: 0L

        pendingSchedule = savedInstanceState
            ?.getBoolean("pendingSchedule") ?: false

        heading(
            "Study Reminders",
            "Stay prepared for your next study session."
        )

        val card = card("New reminder")

        message = input(
            card,
            "Reminder message",
            savedInstanceState?.getString("message") ?: ""
        )

        button(
            card,
            "Choose date and time",
            true
        ) {
            chooseDate()
        }

        selectedDate = label(
            if (selectedTime > 0L) {
                format(selectedTime)
            } else {
                "No date and time selected"
            },
            16f
        )

        add(card, selectedDate)

        button(card, "Schedule reminder") {
            checkPermission(true)
        }

        button(
            card,
            "Send reminder now",
            true
        ) {
            checkPermission(false)
        }

        add(content, card)

        add(
            content,
            label("Scheduled reminders", 22f, true)
        )

        reminderList = LinearLayout(this)

        reminderList.orientation = LinearLayout.VERTICAL

        add(content, reminderList)

        showReminders()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    override fun onResume() {

        super.onResume()

        if (::reminderList.isInitialized) {
            showReminders()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {

        outState.putLong("selectedTime", selectedTime)

        outState.putBoolean(
            "pendingSchedule",
            pendingSchedule
        )

        outState.putString(
            "message",
            message.text.toString()
        )

        super.onSaveInstanceState(outState)
    }

    private fun chooseDate() {

        val calendar = Calendar.getInstance()

        if (selectedTime > 0L) {
            calendar.timeInMillis = selectedTime
        }

        DatePickerDialog(

            this,

            { _, year, month, day ->

                TimePickerDialog(

                    this,

                    { _, hour, minute ->

                        calendar.set(
                            year,
                            month,
                            day,
                            hour,
                            minute,
                            0
                        )

                        calendar.set(
                            Calendar.MILLISECOND,
                            0
                        )

                        selectedTime =
                            calendar.timeInMillis

                        selectedDate.text =
                            format(selectedTime)
                    },

                    calendar.get(Calendar.HOUR_OF_DAY),

                    calendar.get(Calendar.MINUTE),

                    false

                ).show()
            },

            calendar.get(Calendar.YEAR),

            calendar.get(Calendar.MONTH),

            calendar.get(Calendar.DAY_OF_MONTH)

        ).show()
    }

    private fun format(time: Long): String {

        return SimpleDateFormat(
            "MMM d, yyyy • h:mm a",
            Locale.getDefault()
        ).format(Date(time))
    }

    private fun checkPermission(schedule: Boolean) {

        pendingSchedule = schedule

        if (
            Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            requestPermissions(
                arrayOf(
                    Manifest.permission.POST_NOTIFICATIONS
                ),
                101
            )

        } else {

            performAction(schedule)
        }
    }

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

        if (requestCode != 101) return

        if (
            grantResults.firstOrNull() ==
            PackageManager.PERMISSION_GRANTED
        ) {

            performAction(pendingSchedule)

        } else {

            toast("Notification permission denied")
        }
    }

    private fun performAction(schedule: Boolean) {

        val text = message.text.toString()
            .trim()
            .ifEmpty {
                "Time to study! Keep moving forward."
            }

        if (!schedule) {

            ReminderReceiver.notify(
                this,
                100,
                text
            )

            return
        }

        if (selectedTime <= System.currentTimeMillis()) {

            toast("Choose a future date and time")

            return
        }

        val id = storage.prefs.getInt(
            "nextReminderId",
            101
        )

        storage.prefs.edit()
            .putInt("nextReminderId", id + 1)
            .apply()

        val item = JSONObject()

        item.put("id", id)
        item.put("time", selectedTime)
        item.put("message", text)

        val items = storage.load("reminders")

        items.add(item)

        storage.save("reminders", items)

        ReminderReceiver.schedule(this, item)

        showReminders()

        toast("Reminder scheduled")
    }

    private fun showReminders() {

        reminderList.removeAllViews()

        val items = storage.load("reminders")
            .sortedBy {
                it.optLong("time")
            }

        if (items.isEmpty()) {

            val empty = card()

            add(
                empty,
                label(
                    "No scheduled reminders",
                    17f,
                    true
                )
            )

            add(
                empty,
                label(
                    "Add a reminder so you don't miss a study session.",
                    14f,
                    false,
                    theme.secondary
                )
            )

            add(reminderList, empty)
        }

        for (item in items) {

            val card = card()

            add(
                card,
                label(
                    item.optString("message"),
                    18f,
                    true
                )
            )

            add(
                card,
                label(
                    format(item.optLong("time")),
                    14f,
                    false,
                    theme.secondary
                )
            )

            button(
                card,
                "Cancel reminder",
                true
            ) {

                val id = item.optInt("id")

                ReminderReceiver.cancel(
                    this,
                    id
                )

                val saved = storage.load("reminders")

                saved.removeAll {
                    it.optInt("id") == id
                }

                storage.save("reminders", saved)

                showReminders()

                toast("Reminder cancelled")
            }

            add(reminderList, card)
        }
    }
}