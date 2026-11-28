package com.example.studybuddy

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : BaseActivity() {

    private val handler = Handler(
        Looper.getMainLooper()
    )

    private var lastDate = ""

    private val dateChecker = object : Runnable {

        override fun run() {

            if (storage.today() != lastDate) {

                showDashboard()
            }

            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        showDashboard()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    override fun onResume() {

        super.onResume()

        storage.finishExpiredTimer()

        storage.checkRewards()

        showDashboard()

        handler.removeCallbacks(dateChecker)

        handler.postDelayed(
            dateChecker,
            1000L
        )
    }

    override fun onPause() {

        handler.removeCallbacks(dateChecker)

        super.onPause()
    }

    private fun showDashboard() {

        lastDate = storage.today()

        content.removeAllViews()

        findViewById<ScrollView>(
            R.id.simpleRoot
        ).setBackgroundColor(theme.background)

        showHeader()

        showWeek()

        showGoal()

        showStats()

        showCustomCards()

        showTools()

        val footer = label(
            "Study smarter. Stay organized. Keep growing.",
            12f,
            false,
            theme.secondary
        )

        footer.gravity = Gravity.CENTER

        add(content, footer)
    }

    private fun showHeader() {

        val header = LinearLayout(this)

        header.orientation = LinearLayout.HORIZONTAL

        header.gravity = Gravity.CENTER_VERTICAL

        val brand = label(
            "studybuddy.",
            25f,
            true,
            theme.readableAccent
        )

        header.addView(
            brand,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        val search = ImageView(this)

        search.setImageResource(
            android.R.drawable.ic_menu_search
        )

        search.setColorFilter(
            theme.readableAccent
        )

        search.contentDescription = "Search"

        search.setPadding(
            dp(10), dp(10), dp(10), dp(10)
        )

        search.background = theme.ripple(
            theme.soft,
            dp(14).toFloat()
        )

        header.addView(
            search,
            LinearLayout.LayoutParams(
                dp(44),
                dp(44)
            )
        )

        search.setOnClickListener {

            openScreen("SearchActivity")
        }

        val photo = ImageView(this)

        ProfileHelper.display(
            this,
            photo
        )

        header.addView(
            photo,
            LinearLayout.LayoutParams(
                dp(44),
                dp(44)
            ).apply {
                marginStart = dp(10)
            }
        )

        photo.setOnClickListener {

            openScreen("SettingsActivity")
        }

        add(content, header, 20)

        val hour = Calendar.getInstance()
            .get(Calendar.HOUR_OF_DAY)

        val greeting = when (hour) {

            in 5..11 -> "Good morning"

            in 12..17 -> "Good afternoon"

            else -> "Good evening"
        }

        add(
            content,
            label(
                "$greeting, ${storage.profileName()}!",
                28f,
                true
            ),
            5
        )

        val date = SimpleDateFormat(
            "EEEE, MMMM d",
            Locale.getDefault()
        ).format(Date())

        add(
            content,
            label(
                date,
                14f,
                false,
                theme.secondary
            ),
            20
        )
    }

    private fun showWeek() {

        val row = LinearLayout(this)

        row.orientation = LinearLayout.HORIZONTAL

        val calendar = Calendar.getInstance()

        val difference = (
                calendar.get(Calendar.DAY_OF_WEEK) + 5
                ) % 7

        calendar.add(
            Calendar.DAY_OF_YEAR,
            -difference
        )

        val active = storage.activeDays()

        for (i in 0..6) {

            val date = storage.date(
                calendar.timeInMillis
            )

            val today = date == storage.today()

            val item = LinearLayout(this)

            item.orientation = LinearLayout.VERTICAL
            item.gravity = Gravity.CENTER

            item.setPadding(
                dp(2),
                dp(10),
                dp(2),
                dp(10)
            )

            item.background = theme.rounded(
                if (today) {
                    theme.accent
                } else {
                    theme.surface
                },
                dp(13).toFloat()
            )

            val color = if (today) {
                theme.onAccent
            } else {
                theme.text
            }

            val day = SimpleDateFormat(
                "EE",
                Locale.getDefault()
            ).format(calendar.time)

            item.addView(
                label(day, 10f, false, color)
            )

            item.addView(
                label(
                    calendar.get(
                        Calendar.DAY_OF_MONTH
                    ).toString(),
                    16f,
                    true,
                    color
                )
            )

            item.addView(
                label(
                    if (date in active) "●" else "·",
                    12f,
                    false,
                    color
                )
            )

            val params = LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )

            if (i < 6) {
                params.marginEnd = dp(5)
            }

            row.addView(item, params)

            item.setOnClickListener {

                toast(
                    "$date • ${storage.minutes(date)} study minutes"
                )
            }

            calendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )
        }

        add(content, row, 16)
    }

    private fun showGoal() {

        val card = card()

        val minutes = storage.minutes()

        val goal = storage.goal()

        add(
            card,
            label(
                "Daily study goal",
                14f,
                false,
                theme.secondary
            )
        )

        val row = LinearLayout(this)

        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL

        val details = LinearLayout(this)

        details.orientation = LinearLayout.VERTICAL

        add(
            details,
            label(
                "$minutes / $goal min",
                26f,
                true
            )
        )

        add(
            details,
            label(
                if (minutes >= goal) {
                    "Daily goal achieved!"
                } else {
                    "Keep making progress."
                },
                13f,
                false,
                theme.secondary
            )
        )

        button(
            details,
            "Start focusing"
        ) {

            openScreen("FocusTimerActivity")
        }

        row.addView(
            details,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        val ring = ProgressRingView(this)

        row.addView(
            ring,
            LinearLayout.LayoutParams(
                dp(108),
                dp(108)
            ).apply {
                marginStart = dp(10)
            }
        )

        ring.setValue(
            minutes * 100f / goal
        )

        add(card, row, 0)

        add(content, card)
    }

    private fun showStats() {

        val row = LinearLayout(this)

        row.orientation = LinearLayout.HORIZONTAL

        val average = storage.averageGrade()

        val values = listOf(

            "Streak" to
                    "${storage.streak()} days",

            "Tasks done" to
                    storage.completed().toString(),

            "Avg. grade" to
                    if (average == null) {
                        "—"
                    } else {
                        "%.1f%%".format(average)
                    }
        )

        for ((index, item) in values.withIndex()) {

            val card = card()

            add(
                card,
                label(
                    item.first,
                    11f,
                    false,
                    theme.secondary
                ),
                5
            )

            add(
                card,
                label(
                    item.second,
                    19f,
                    true
                ),
                0
            )

            val params = LinearLayout.LayoutParams(
                0,
                -1,
                1f
            )

            if (index < 2) {
                params.marginEnd = dp(7)
            }

            row.addView(card, params)
        }

        add(content, row)
    }

    private fun showCustomCards() {

        val order = storage.prefs.getString(
            "dashboardOrder",
            "quote,buddy,recommended,workload"
        ) ?: "quote,buddy,recommended,workload"

        for (name in order.split(",").distinct()) {

            if (!storage.prefs.getBoolean(
                    "show_$name",
                    true
                )
            ) {
                continue
            }

            when (name) {

                "quote" -> showQuote()

                "buddy" -> showBuddy()

                "recommended" -> showRecommended()

                "workload" -> showWorkload()
            }
        }
    }

    private fun showQuote() {

        val card = card()

        card.background = theme.gradient(
            dp(20).toFloat()
        )

        val quote = QuoteHelper.dailyQuote(this)

        add(
            card,
            label(
                "✦ DAILY INSPIRATION",
                12f,
                true,
                theme.onAccent
            )
        )

        val quoteText = label(
            "“$quote”",
            21f,
            false,
            theme.onAccent
        )

        quoteText.setTypeface(
            null,
            Typeface.ITALIC
        )

        add(card, quoteText)

        button(card, "Share quote", true) {

            val intent = Intent(
                Intent.ACTION_SEND
            )

            intent.type = "text/plain"

            intent.putExtra(
                Intent.EXTRA_TEXT,
                "$quote\n\n— StudyBuddy"
            )

            startActivity(
                Intent.createChooser(
                    intent,
                    "Share quote"
                )
            )
        }

        add(content, card)

        AnimationHelper.fade(
            quoteText,
            theme.animations
        )
    }

    private fun showBuddy() {

        val card = card("Your study companion")

        val name = storage.prefs.getString(
            "buddyName",
            "Buddy"
        ) ?: "Buddy"

        val row = LinearLayout(this)

        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL

        val buddy = label("🐰", 55f)

        buddy.gravity = Gravity.CENTER

        row.addView(
            buddy,
            LinearLayout.LayoutParams(
                dp(85),
                dp(90)
            )
        )

        val details = LinearLayout(this)

        details.orientation = LinearLayout.VERTICAL

        add(
            details,
            label(
                name,
                23f,
                true
            )
        )

        add(
            details,
            label(
                "Level ${storage.level()} · ${storage.levelTitle()}",
                13f,
                false,
                theme.secondary
            )
        )

        add(
            details,
            label(
                if (storage.minutes() >= storage.goal()) {
                    "Great job reaching your goal!"
                } else {
                    "You've got this!"
                },
                14f
            )
        )

        row.addView(
            details,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        add(card, row)

        add(
            card,
            label(
                "${storage.levelProgress()} / 500 XP",
                14f,
                true,
                theme.readableAccent
            )
        )

        progressBar(
            card,
            500,
            storage.levelProgress()
        )

        buddy.setOnClickListener {

            AnimationHelper.pop(
                buddy,
                theme.animations
            )

            toast("Keep going! Every step counts.")
        }

        add(content, card)
    }

    private fun showRecommended() {

        val card = card("Recommended for you")

        val tasks = StudyLogic.rankedTasks(
            storage.load("tasks")
        ).take(3)

        if (tasks.isEmpty()) {

            add(
                card,
                label(
                    "You're all caught up!",
                    15f,
                    false,
                    theme.secondary
                )
            )
        }

        for ((index, task) in tasks.withIndex()) {

            val item = card()

            item.background = theme.rounded(
                theme.soft,
                dp(14).toFloat()
            )

            add(
                item,
                label(
                    "${index + 1}. ${task.optString("name")}",
                    16f,
                    true
                ),
                5
            )

            add(
                item,
                label(
                    "${task.optString("subject")} • " +
                            "${task.optString("priority")} priority",
                    13f,
                    false,
                    theme.secondary
                ),
                5
            )

            add(
                item,
                label(
                    "Due: ${task.optString("deadline")}",
                    13f,
                    false,
                    theme.secondary
                ),
                0
            )

            item.setOnClickListener {

                openScreen("StudyPlannerActivity")
            }

            add(card, item)
        }

        button(card, "View all tasks", true) {

            openScreen("StudyPlannerActivity")
        }

        add(content, card)
    }

    private fun showWorkload() {

        val warnings = StudyLogic.heavyWorkload(
            storage.load("tasks"),
            storage.today()
        )

        if (warnings.isEmpty()) return

        val card = card("Heavy workload ahead")

        for ((date, count) in warnings) {

            add(
                card,
                label(
                    "$count tasks are due on $date.",
                    15f
                )
            )
        }

        button(card, "Review tasks", true) {

            openScreen("StudyPlannerActivity")
        }

        add(content, card)
    }

    private fun showTools() {

        add(
            content,
            label("Study tools", 22f, true)
        )

        val tools = listOf(

            Triple(
                "Grades",
                "Track your scores",
                "GradeCalculatorActivity"
            ),

            Triple(
                "Focus",
                "Start a session",
                "FocusTimerActivity"
            ),

            Triple(
                "Progress",
                "View statistics",
                "ProgressActivity"
            ),

            Triple(
                "Reminders",
                "Plan ahead",
                "ReminderActivity"
            )
        )

        for (group in tools.chunked(2)) {

            val row = LinearLayout(this)

            row.orientation = LinearLayout.HORIZONTAL

            for ((index, tool) in group.withIndex()) {

                val card = card()

                card.background = theme.ripple(
                    theme.soft,
                    dp(20).toFloat()
                )

                val icon = ImageView(this)

                val resource = when (tool.first) {

                    "Grades" -> R.drawable.ic_calculator

                    "Focus" -> R.drawable.ic_clock

                    "Progress" -> R.drawable.ic_nav_progress

                    else -> android.R.drawable.ic_popup_reminder
                }

                icon.setImageResource(resource)

                icon.setColorFilter(
                    theme.readableAccent
                )

                card.addView(
                    icon,
                    LinearLayout.LayoutParams(
                        dp(28),
                        dp(28)
                    )
                )

                add(
                    card,
                    label(
                        tool.first,
                        18f,
                        true
                    )
                )

                add(
                    card,
                    label(
                        tool.second,
                        12f,
                        false,
                        theme.secondary
                    ),
                    0
                )

                val params = LinearLayout.LayoutParams(
                    0,
                    -1,
                    1f
                )

                if (index == 0) {
                    params.marginEnd = dp(10)
                }

                row.addView(card, params)

                card.setOnClickListener {

                    AnimationHelper.pop(
                        card,
                        theme.animations
                    )

                    openScreen(tool.third)
                }
            }

            add(content, row)
        }
    }
}