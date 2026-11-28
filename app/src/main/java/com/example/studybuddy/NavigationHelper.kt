package com.example.studybuddy

import android.app.Activity
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.*

object NavigationHelper {

    private const val navTag = "studybuddy_navigation"

    private val labels = arrayOf(
        "Home", "Planner", "Study", "Progress", "Profile"
    )

    private val icons = intArrayOf(
        R.drawable.ic_nav_home,
        R.drawable.ic_nav_planner,
        R.drawable.ic_nav_study,
        R.drawable.ic_nav_progress,
        R.drawable.ic_nav_profile
    )

    private val screens = arrayOf(
        MainActivity::class.java,
        StudyPlannerActivity::class.java,
        StudyActivity::class.java,
        ProgressActivity::class.java,
        SettingsActivity::class.java
    )

    fun currentTab(activity: Activity): Int {

        return when (activity) {

            is MainActivity -> 0

            is StudyPlannerActivity,
            is ReminderActivity -> 1

            is StudyActivity,
            is GradeCalculatorActivity,
            is FocusTimerActivity -> 2

            is ProgressActivity -> 3

            is SettingsActivity -> 4

            else -> -1
        }
    }

    fun attach(activity: Activity) {

        if (currentTab(activity) == -1) return

        val content = activity.findViewById<ViewGroup>(
            android.R.id.content
        )

        if (content.findViewWithTag<View>(navTag) != null) {
            refresh(activity)
            return
        }

        val oldLayout = content.getChildAt(0) ?: return

        content.removeView(oldLayout)

        val root = LinearLayout(activity)

        root.orientation = LinearLayout.VERTICAL

        root.setBackgroundColor(
            ThemeHelper(activity).background
        )

        root.addView(
            oldLayout,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        root.addView(
            create(activity),
            LinearLayout.LayoutParams(
                -1,
                dp(activity, 72)
            )
        )

        content.addView(
            root,
            ViewGroup.LayoutParams(-1, -1)
        )
    }

    fun refresh(activity: Activity) {

        val content = activity.findViewById<ViewGroup>(
            android.R.id.content
        )

        val oldNav = content.findViewWithTag<View>(
            navTag
        ) ?: return

        val parent = oldNav.parent as? ViewGroup ?: return

        val index = parent.indexOfChild(oldNav)
        val params = oldNav.layoutParams

        parent.removeView(oldNav)

        parent.addView(
            create(activity),
            index,
            params
        )
    }

    fun create(activity: Activity): FrameLayout {

        val theme = ThemeHelper(activity)

        val current = currentTab(activity).coerceAtLeast(0)

        val container = FrameLayout(activity)

        container.tag = navTag
        container.setBackgroundColor(theme.surface)

        val indicator = View(activity)

        indicator.background = theme.rounded(
            theme.soft,
            dp(activity, 18).toFloat()
        )

        container.addView(
            indicator,
            FrameLayout.LayoutParams(
                0,
                dp(activity, 58)
            ).apply {
                topMargin = dp(activity, 7)
            }
        )

        val row = LinearLayout(activity)

        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER

        container.addView(
            row,
            FrameLayout.LayoutParams(-1, -1)
        )

        val iconViews = mutableListOf<ImageView>()
        val textViews = mutableListOf<TextView>()

        for (i in labels.indices) {

            val item = LinearLayout(activity)

            item.orientation = LinearLayout.VERTICAL
            item.gravity = Gravity.CENTER

            item.contentDescription = labels[i]

            val color = if (i == current) {
                theme.readableAccent
            } else {
                theme.secondary
            }

            val icon = ImageView(activity)

            icon.setImageResource(icons[i])
            icon.setColorFilter(color)

            item.addView(
                icon,
                LinearLayout.LayoutParams(
                    dp(activity, 24),
                    dp(activity, 24)
                )
            )

            if (i == 4) {
                ProfileHelper.display(activity, icon)
            }

            val text = TextView(activity)

            text.text = labels[i]
            text.textSize = 11f
            text.gravity = Gravity.CENTER
            text.setTextColor(color)

            item.addView(
                text,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(activity, 5)
                }
            )

            row.addView(
                item,
                LinearLayout.LayoutParams(0, -1, 1f)
            )

            iconViews.add(icon)
            textViews.add(text)

            item.setOnClickListener {

                if (i == current) {
                    return@setOnClickListener
                }

                for (j in labels.indices) {

                    row.getChildAt(j).isClickable = false

                    val newColor = if (j == i) {
                        theme.readableAccent
                    } else {
                        theme.secondary
                    }

                    if (j != 4) {
                        iconViews[j].setColorFilter(newColor)
                    }

                    textViews[j].setTextColor(newColor)
                }

                val width = container.width / 5f

                val target = i * width + dp(activity, 4)

                if (theme.animations) {

                    indicator.animate()
                        .translationX(target)
                        .setDuration(220)
                        .setInterpolator(DecelerateInterpolator())
                        .withEndAction {
                            navigate(activity, current, i)
                        }
                        .start()

                } else {

                    indicator.translationX = target

                    navigate(activity, current, i)
                }
            }
        }

        container.addOnLayoutChangeListener {
                _, left, _, right, _, oldLeft, _, oldRight, _ ->

            val width = right - left

            if (width > 0 && width != oldRight - oldLeft) {

                val tabWidth = width / 5

                indicator.layoutParams =
                    FrameLayout.LayoutParams(
                        (tabWidth - dp(activity, 8))
                            .coerceAtLeast(0),

                        dp(activity, 58)
                    ).apply {
                        topMargin = dp(activity, 7)
                    }

                indicator.translationX =
                    current * tabWidth.toFloat() +
                            dp(activity, 4)
            }
        }

        return container
    }

    private fun navigate(
        activity: Activity,
        current: Int,
        next: Int
    ) {

        val theme = ThemeHelper(activity)

        val intent = Intent(
            activity,
            screens[next]
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        )

        activity.startActivity(intent)

        val enter = if (next > current) {
            R.anim.slide_in_right
        } else {
            R.anim.slide_in_left
        }

        val exit = if (next > current) {
            R.anim.slide_out_left
        } else {
            R.anim.slide_out_right
        }

        @Suppress("DEPRECATION")
        activity.overridePendingTransition(
            if (theme.animations) enter else 0,
            if (theme.animations) exit else 0
        )

        if (current != 0) {
            activity.finish()
        }
    }

    private fun dp(
        activity: Activity,
        value: Int
    ): Int {

        return (
                value * activity.resources.displayMetrics.density
                ).toInt()
    }
}