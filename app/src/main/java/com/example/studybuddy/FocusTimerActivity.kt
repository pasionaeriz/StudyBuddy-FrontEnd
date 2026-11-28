package com.example.studybuddy

import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.widget.*
import java.util.Locale

class FocusTimerActivity : BaseActivity() {

    private var timer: CountDownTimer? = null

    private var mode = "Focus"
    private var duration = 25

    private var remaining = 25 * 60_000L
    private var endTime = 0L

    private lateinit var ring: ProgressRingView
    private lateinit var modeText: TextView
    private lateinit var stats: TextView
    private lateinit var startButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        storage.finishExpiredTimer()

        loadTimer()

        heading(
            "Focus Timer",
            "One task at a time."
        )

        val modes = card("Choose session")

        button(
            modes,
            "Focus · 25 minutes",
            true
        ) {
            selectMode("Focus", 25)
        }

        button(
            modes,
            "Short break · 5 minutes",
            true
        ) {
            selectMode("Short break", 5)
        }

        button(
            modes,
            "Long break · 15 minutes",
            true
        ) {
            selectMode("Long break", 15)
        }

        add(content, modes)

        val timerCard = card()

        modeText = label(
            mode,
            21f,
            true,
            theme.readableAccent
        )

        modeText.gravity = Gravity.CENTER

        add(timerCard, modeText)

        ring = ProgressRingView(this)

        val params = LinearLayout.LayoutParams(
            dp(230),
            dp(230)
        )

        params.gravity = Gravity.CENTER_HORIZONTAL

        params.bottomMargin = dp(20)

        timerCard.addView(ring, params)

        startButton = button(
            timerCard,
            "Start focusing"
        ) {

            if (endTime != 0L) {

                pauseTimer()

            } else {

                startTimer()
            }
        }

        button(
            timerCard,
            "Reset timer",
            true
        ) {
            selectMode(mode, duration)
        }

        add(content, timerCard)

        val summary = card("Today's focus")

        stats = label("", 19f, true)

        add(summary, stats)

        add(content, summary)

        showTimer()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    override fun onResume() {

        super.onResume()

        storage.finishExpiredTimer()

        loadTimer()

        if (endTime != 0L) {
            runTimer()
        }

        showTimer()
    }

    override fun onPause() {

        if (endTime != 0L) {

            remaining = (
                    endTime - System.currentTimeMillis()
                    ).coerceAtLeast(0L)
        }

        timer?.cancel()

        saveTimer()

        super.onPause()
    }

    private fun loadTimer() {

        mode = storage.prefs.getString(
            "timerMode",
            "Focus"
        ) ?: "Focus"

        duration = storage.prefs.getInt(
            "timerDuration",
            25
        ).coerceIn(1, 180)

        remaining = storage.prefs.getLong(
            "timerRemaining",
            duration * 60_000L
        )

        endTime = storage.prefs.getLong(
            "timerEnd",
            0L
        )
    }

    private fun selectMode(
        name: String,
        minutes: Int
    ) {

        timer?.cancel()

        mode = name
        duration = minutes
        remaining = minutes * 60_000L
        endTime = 0L

        saveTimer()

        showTimer()
    }

    private fun startTimer() {

        if (remaining <= 0L) {

            remaining = duration * 60_000L
        }

        endTime =
            System.currentTimeMillis() + remaining

        saveTimer()

        runTimer()
    }

    private fun pauseTimer() {

        if (endTime == 0L) return

        remaining = (
                endTime - System.currentTimeMillis()
                ).coerceAtLeast(0L)

        timer?.cancel()

        if (remaining == 0L) {

            finishSession()

            return
        }

        endTime = 0L

        saveTimer()

        showTimer()
    }

    private fun runTimer() {

        timer?.cancel()

        remaining = (
                endTime - System.currentTimeMillis()
                ).coerceAtLeast(0L)

        if (remaining <= 0L) {

            finishSession()

            return
        }

        timer = object : CountDownTimer(
            remaining,
            250
        ) {

            override fun onTick(ms: Long) {

                remaining = ms

                showTimer()
            }

            override fun onFinish() {

                finishSession()
            }

        }.start()

        showTimer()
    }

    private fun finishSession() {

        timer?.cancel()

        if (endTime == 0L) return

        storage.finishExpiredTimer()

        loadTimer()

        if (endTime > System.currentTimeMillis()) {

            runTimer()

            return
        }

        showTimer()

        AnimationHelper.pop(
            ring,
            theme.animations
        )

        toast(
            if (mode == "Focus") {
                "Focus session completed! +25 XP"
            } else {
                "Break finished. Ready to study?"
            }
        )
    }

    private fun showTimer() {

        val seconds = (
                remaining + 999
                ) / 1000

        val display = String.format(
            Locale.US,
            "%02d:%02d",
            seconds / 60,
            seconds % 60
        )

        val percentage =
            remaining * 100f / (duration * 60_000L)

        ring.setValue(
            percentage,
            display,
            false
        )

        modeText.text = mode

        startButton.text = when {

            endTime != 0L -> "Pause"

            remaining in 1 until duration * 60_000L ->
                "Resume"

            else -> "Start session"
        }

        val minutes = storage.minutes()

        stats.text =
            "${minutes / 60}h ${minutes % 60}m studied today"
    }

    private fun saveTimer() {

        storage.prefs.edit()

            .putString("timerMode", mode)

            .putInt("timerDuration", duration)

            .putLong("timerRemaining", remaining)

            .putLong("timerEnd", endTime)

            .apply()
    }
}