package com.example.studybuddy

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class StorageHelper(context: Context) {

    val prefs = context.getSharedPreferences(
        "studybuddy",
        Context.MODE_PRIVATE
    )

    private val dataKeys = listOf(
        "tasks",
        "grades",
        "subjects",
        "sessions",
        "reminders",
        "rewards",
        "notes",
        "quotes",
        "recurringTasks"
    )

    fun load(key: String): MutableList<JSONObject> {

        val items = mutableListOf<JSONObject>()

        try {

            val array = JSONArray(
                prefs.getString(key, "[]") ?: "[]"
            )

            for (i in 0 until array.length()) {

                val item = array.optJSONObject(i)

                if (item != null) {
                    items.add(item)
                }
            }

        } catch (e: Exception) {
            android.util.Log.e("StudyBuddy", "Cannot read $key", e)
        }

        return items
    }

    fun save(key: String, items: List<JSONObject>) {

        val array = JSONArray()

        for (item in items) {
            array.put(item)
        }

        prefs.edit()
            .putString(key, array.toString())
            .apply()
    }

    fun add(key: String, item: JSONObject) {

        val items = load(key)

        if (!item.has("id")) {
            item.put("id", newId())
        }

        items.add(item)

        save(key, items)
    }

    fun newId(): String {
        return UUID.randomUUID().toString()
    }

    fun today(): String {
        return date(System.currentTimeMillis())
    }

    fun date(time: Long): String {

        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date(time))
    }

    fun dateBefore(days: Int): String {

        val calendar = Calendar.getInstance()

        calendar.add(Calendar.DAY_OF_YEAR, -days)

        return date(calendar.timeInMillis)
    }

    fun profileName(): String {
        return prefs.getString("profileName", "Student")
            ?: "Student"
    }

    fun goal(): Int {

        return prefs.getInt("goal", 60)
            .coerceIn(1, 1440)
    }

    fun minutes(day: String = today()): Int {

        return load("sessions")
            .filter {
                it.optString("date") == day
            }
            .sumOf {
                it.optInt("minutes")
            }
    }

    fun completed(day: String = today()): Int {

        return load("tasks").count {
            it.optBoolean("done") &&
                    it.optString("completedDate") == day
        }
    }

    fun pendingTasks(): Int {

        return load("tasks").count {
            !it.optBoolean("done")
        }
    }

    fun totalCompleted(): Int {

        return load("tasks").count {
            it.optBoolean("done")
        }
    }

    fun averageGrade(): Double? {

        val grades = load("grades")
            .asReversed()
            .distinctBy {
                it.optString("subject")
                    .trim()
                    .lowercase(Locale.ROOT)
            }
            .map {
                it.optDouble("grade")
            }
            .filter {
                it.isFinite() && it in 0.0..100.0
            }

        return if (grades.isEmpty()) {
            null
        } else {
            grades.average()
        }
    }

    fun xp(): Int {

        return load("rewards").sumOf {
            it.optInt("xp").coerceAtLeast(0)
        }
    }

    fun level(): Int {
        return xp() / 500 + 1
    }

    fun levelProgress(): Int {
        return xp() % 500
    }

    fun levelTitle(): String {

        return when {

            level() >= 20 -> "Study Master"
            level() >= 15 -> "Academic Champion"
            level() >= 10 -> "Dedicated Student"
            level() >= 5 -> "Bookworm"
            level() >= 3 -> "Focused Learner"

            else -> "New Learner"
        }
    }

    fun awardXp(id: String, points: Int): Boolean {

        val rewards = load("rewards")

        if (points <= 0) {
            return false
        }

        if (rewards.any {
                it.optString("id") == id
            }) {
            return false
        }

        val reward = JSONObject()

        reward.put("id", id)
        reward.put("xp", points)
        reward.put("date", today())

        rewards.add(reward)

        save("rewards", rewards)

        return true
    }

    fun activeDays(): Set<String> {

        val days = mutableSetOf<String>()

        for (session in load("sessions")) {

            if (session.optInt("minutes") > 0) {

                val day = session.optString("date")

                if (day.isNotBlank()) {
                    days.add(day)
                }
            }
        }

        for (task in load("tasks")) {

            if (task.optBoolean("done")) {

                val day = task.optString("completedDate")

                if (day.isNotBlank()) {
                    days.add(day)
                }
            }
        }

        for (reward in load("rewards")) {

            if (reward.optString("id").startsWith("task_")) {

                val day = reward.optString("date")

                if (day.isNotBlank()) {
                    days.add(day)
                }
            }
        }

        return days
    }

    fun streak(): Int {

        val days = activeDays()

        var offset = 0
        var count = 0

        if (today() !in days) {
            offset = 1
        }

        while (dateBefore(offset) in days) {

            count++
            offset++
        }

        return count
    }

    fun checkRewards() {

        if (minutes() >= goal()) {

            awardXp(
                "goal_${today()}",
                50
            )
        }

        if (streak() >= 7) {

            awardXp(
                "streak_7",
                100
            )
        }

        if (streak() >= 30) {

            awardXp(
                "streak_30",
                300
            )
        }
    }

    fun finishExpiredTimer(): Boolean {

        val endTime = prefs.getLong(
            "timerEnd",
            0L
        )

        if (endTime == 0L ||
            endTime > System.currentTimeMillis()
        ) {
            return false
        }

        val mode = prefs.getString(
            "timerMode",
            "Focus"
        )

        val duration = prefs.getInt(
            "timerDuration",
            25
        )

        if (mode == "Focus") {

            val sessions = load("sessions")

            if (sessions.none {
                    it.optLong("finishedAt") == endTime
                }) {

                val session = JSONObject()

                session.put("id", newId())
                session.put("date", date(endTime))
                session.put("minutes", duration)
                session.put("finishedAt", endTime)

                sessions.add(session)

                save("sessions", sessions)
            }

            awardXp("focus_$endTime", 25)
        }

        prefs.edit()
            .putLong("timerEnd", 0L)
            .putLong("timerRemaining", 0L)
            .apply()

        checkRewards()

        return true
    }

    fun weeklyMinutes(): Int {

        var total = 0

        for (i in 0..6) {
            total += minutes(dateBefore(i))
        }

        return total
    }

    fun backup(): String {

        val backup = JSONObject()

        backup.put("version", 3)

        val settings = JSONObject()

        for ((key, value) in prefs.all) {

            if (key in dataKeys) {
                continue
            }

            if (value is String ||
                value is Int ||
                value is Long ||
                value is Float ||
                value is Boolean
            ) {

                if (key != "appLock" &&
                    key != "profileImage" &&
                    key != "wallpaper"
                ) {
                    settings.put(key, value)
                }
            }
        }

        backup.put("settings", settings)

        for (key in dataKeys) {

            val array = JSONArray()

            for (item in load(key)) {
                array.put(item)
            }

            backup.put(key, array)
        }

        return backup.toString(2)
    }
}