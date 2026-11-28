package com.example.studybuddy

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

fun Activity.applyScreenInsets() {

    WindowCompat.setDecorFitsSystemWindows(window, false)

    val content = findViewById<ViewGroup>(
        android.R.id.content
    )

    val theme = ThemeHelper(this)

    val controller = WindowCompat.getInsetsController(
        window,
        window.decorView
    )

    controller.isAppearanceLightStatusBars = !theme.dark
    controller.isAppearanceLightNavigationBars = !theme.dark

    window.statusBarColor = Color.TRANSPARENT
    window.navigationBarColor = Color.TRANSPARENT

    content.setBackgroundColor(theme.background)

    ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->

        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
        )

        view.setPadding(
            bars.left,
            bars.top,
            bars.right,
            bars.bottom
        )

        insets
    }

    ViewCompat.requestApplyInsets(content)
}

fun Activity.applyStudyTheme(view: View) {

    val theme = ThemeHelper(this)
    val density = resources.displayMetrics.density

    if (view.tag == "studybuddy_navigation") {
        return
    }

    when (view) {

        is CompoundButton -> {
            view.setTextColor(theme.text)
            view.buttonTintList =
                ColorStateList.valueOf(theme.readableAccent)
        }

        is EditText -> {
            view.setTextColor(theme.text)
            view.setHintTextColor(theme.secondary)
            view.backgroundTintList =
                ColorStateList.valueOf(theme.readableAccent)
        }

        is Button -> {

            view.isAllCaps = false
            view.backgroundTintList = null

            view.background = theme.ripple(
                theme.accent,
                14 * density
            )

            view.setTextColor(theme.onAccent)
            view.stateListAnimator = null
            view.minHeight = (48 * density).toInt()
        }

        is TextView -> {
            view.setTextColor(theme.text)
        }

        is ProgressBar -> {

            view.progressTintList =
                ColorStateList.valueOf(theme.accent)

            view.progressBackgroundTintList =
                ColorStateList.valueOf(theme.soft)

            view.indeterminateTintList =
                ColorStateList.valueOf(theme.accent)
        }

        is ScrollView -> {
            view.setBackgroundColor(theme.background)
        }

        is LinearLayout -> {

            if (view.background != null) {

                view.background = theme.rounded(
                    theme.surface,
                    20 * density
                )
            }
        }
    }

    if (view is ViewGroup) {

        for (i in 0 until view.childCount) {
            applyStudyTheme(view.getChildAt(i))
        }
    }
}

fun Activity.refreshStudyTheme() {

    val content = findViewById<ViewGroup>(
        android.R.id.content
    )

    content.setBackgroundColor(
        ThemeHelper(this).background
    )

    for (i in 0 until content.childCount) {
        applyStudyTheme(content.getChildAt(i))
    }
}