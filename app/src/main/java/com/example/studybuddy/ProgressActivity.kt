package com.example.studybuddy

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.*
import androidx.core.graphics.ColorUtils

class ProgressActivity : BaseActivity() {

    private lateinit var statistics: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        heading(
            "Your Progress",
            "Every small step counts."
        )

        val settings = card("Daily study goal")

        val goal = input(
            settings,
            "Goal in minutes",
            storage.goal().toString()
        )

        goal.inputType = InputType.TYPE_CLASS_NUMBER

        button(settings, "Save daily goal") {

            val minutes =
                goal.text.toString().toIntOrNull()

            if (minutes == null || minutes !in 1..1440) {

                goal.error = "Enter 1 to 1440 minutes"

                return@button
            }

            storage.prefs.edit()
                .putInt("goal", minutes)
                .apply()

            storage.checkRewards()

            showProgress()

            toast("Study goal updated")
        }

        add(content, settings)

        statistics = LinearLayout(this)

        statistics.orientation = LinearLayout.VERTICAL

        add(content, statistics)

        showProgress()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    override fun onResume() {

        super.onResume()

        storage.finishExpiredTimer()

        if (::statistics.isInitialized) {
            showProgress()
        }
    }

    private fun showProgress() {

        statistics.removeAllViews()

        val todayMinutes = storage.minutes()

        val goal = storage.goal()

        val dailyCard = card("Today's activity")

        val ring = ProgressRingView(this)

        val params = LinearLayout.LayoutParams(
            dp(160),
            dp(160)
        )

        params.gravity = Gravity.CENTER_HORIZONTAL

        dailyCard.addView(ring, params)

        ring.setValue(
            todayMinutes * 100f / goal
        )

        val minutesText = label(
            "$todayMinutes / $goal minutes",
            22f,
            true
        )

        minutesText.gravity = Gravity.CENTER

        add(dailyCard, minutesText)

        val tasksText = label(
            "${storage.completed()} tasks completed today",
            14f,
            false,
            theme.secondary
        )

        tasksText.gravity = Gravity.CENTER

        add(dailyCard, tasksText)

        add(statistics, dailyCard)

        showWeeklyChart()

        showLevel()

        showAchievements()

        showHistory()
    }

    private fun showWeeklyChart() {

        val card = card("Weekly study activity")

        val total = storage.weeklyMinutes()

        add(
            card,
            label(
                "${total / 60}h ${total % 60}m",
                30f,
                true
            )
        )

        add(
            card,
            label(
                "Total focus time in the last 7 days",
                13f,
                false,
                theme.secondary
            )
        )

        val values = (6 downTo 0).map {

            val date = storage.dateBefore(it)

            date to storage.minutes(date)
        }

        val maximum = maxOf(
            values.maxOfOrNull { it.second } ?: 0,
            storage.goal(),
            1
        )

        val row = LinearLayout(this)

        row.orientation = LinearLayout.HORIZONTAL

        for ((date, minutes) in values) {

            val column = LinearLayout(this)

            column.orientation = LinearLayout.VERTICAL
            column.gravity = Gravity.CENTER_HORIZONTAL

            val height = dp(110)

            val track = FrameLayout(this)

            track.background = theme.rounded(
                theme.soft,
                dp(8).toFloat()
            )

            val bar = android.view.View(this)

            bar.background = theme.rounded(
                theme.accent,
                dp(8).toFloat()
            )

            val barHeight =
                (height * minutes.toFloat() / maximum)
                    .toInt()
                    .coerceIn(0, height)

            val barParams = FrameLayout.LayoutParams(
                -1,
                barHeight,
                Gravity.BOTTOM
            )

            track.addView(bar, barParams)

            val value = label(
                minutes.toString(),
                11f,
                true
            )

            value.gravity = Gravity.CENTER

            column.addView(value)

            column.addView(
                track,
                LinearLayout.LayoutParams(
                    dp(23),
                    height
                )
            )

            val day = label(
                date.takeLast(2),
                12f,
                false,
                theme.secondary
            )

            column.addView(day)

            row.addView(
                column,
                LinearLayout.LayoutParams(
                    0,
                    -2,
                    1f
                )
            )

            column.setOnClickListener {

                toast(
                    "$date: $minutes study minutes"
                )
            }

            if (theme.animations && barHeight > 0) {

                bar.pivotY = barHeight.toFloat()

                bar.scaleY = 0f

                bar.animate()
                    .scaleY(1f)
                    .setDuration(450)
                    .start()
            }
        }

        add(card, row)

        val best = values.maxByOrNull {
            it.second
        }

        if (best != null && best.second > 0) {

            add(
                card,
                label(
                    "Most productive day: ${best.first} · ${best.second} min",
                    14f,
                    false,
                    theme.secondary
                )
            )
        }

        add(statistics, card)
    }

    private fun showLevel() {

        val card = card("Your achievements")

        add(
            card,
            label(
                "Level ${storage.level()}",
                27f,
                true,
                theme.readableAccent
            )
        )

        add(
            card,
            label(
                storage.levelTitle(),
                16f,
                true
            )
        )

        add(
            card,
            label(
                "${storage.levelProgress()} / 500 XP",
                14f,
                false,
                theme.secondary
            )
        )

        progressBar(
            card,
            500,
            storage.levelProgress()
        )

        add(
            card,
            label(
                "Total XP: ${storage.xp()}",
                16f,
                true
            )
        )

        add(
            card,
            label(
                "Study streak: ${storage.streak()} days",
                16f,
                true
            )
        )

        add(statistics, card)
    }

    private fun showAchievements() {

        val card = card("Achievement badges")

        val sessions = storage.load("sessions")

        val rewards = storage.load("rewards")

        val earnedTasks = rewards.count {
            it.optString("id").startsWith("task_")
        }

        val badges = listOf(
            Triple(
                "First Step",
                "Complete your first task",
                storage.totalCompleted() > 0 || earnedTasks > 0
            ),
            Triple(
                "Deep Focus",
                "Complete 10 focus sessions",
                sessions.size >= 10
            ),
            Triple(
                "Bookworm",
                "Reach level 5",
                storage.level() >= 5
            ),
            Triple(
                "On Fire",
                "Reach a 7-day streak",
                storage.streak() >= 7 ||
                        rewards.any {
                            it.optString("id") == "streak_7"
                        }
            ),
            Triple(
                "Top Student",
                "Save a grade of at least 95%",
                storage.load("grades").any {
                    it.optDouble("grade") >= 95
                }
            ),
            Triple(
                "Unstoppable",
                "Reach a 30-day streak",
                storage.streak() >= 30 ||
                        rewards.any {
                            it.optString("id") == "streak_30"
                        }
            )
        )

        for ((name, description, unlocked) in badges) {

            val item = LinearLayout(this)

            item.orientation = LinearLayout.VERTICAL

            item.background = theme.rounded(
                if (unlocked) theme.soft else theme.background,
                dp(14).toFloat()
            )

            item.setPadding(
                dp(14),
                dp(12),
                dp(14),
                dp(12)
            )

            add(
                item,
                label(
                    if (unlocked) "★ $name" else "○ $name",
                    17f,
                    true,
                    if (unlocked) {
                        theme.readableAccent
                    } else {
                        theme.secondary
                    }
                ),
                4
            )

            add(
                item,
                label(
                    description,
                    13f,
                    false,
                    theme.secondary
                ),
                4
            )

            add(
                item,
                label(
                    if (unlocked) "Unlocked" else "Locked",
                    12f,
                    true
                ),
                0
            )

            add(card, item, 8)
        }

        add(statistics, card)
    }

    private fun showHistory() {

        val card = card("Last 7 days")

        for (i in 0..6) {

            val date = storage.dateBefore(i)

            add(
                card,
                label(
                    if (i == 0) "Today" else date,
                    15f,
                    true
                ),
                4
            )

            add(
                card,
                label(
                    "${storage.minutes(date)} minutes • " +
                            "${storage.completed(date)} tasks completed",
                    14f,
                    false,
                    theme.secondary
                )
            )
        }

        add(statistics, card)
    }
}