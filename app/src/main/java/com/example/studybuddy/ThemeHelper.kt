package com.example.studybuddy

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import androidx.core.graphics.ColorUtils

class ThemeHelper(private val context: Context) {

    private val prefs = context.getSharedPreferences(
        "studybuddy",
        Context.MODE_PRIVATE
    )

    val dark: Boolean
        get() = when (prefs.getString("appearance", "Light")) {

            "Dark" -> true

            "System" -> {
                val mode = context.resources.configuration.uiMode and
                        Configuration.UI_MODE_NIGHT_MASK

                mode == Configuration.UI_MODE_NIGHT_YES
            }

            else -> false
        }

    val accent: Int
        get() = prefs.getInt(
            "accent",
            Color.parseColor("#7446CE")
        )

    val background: Int
        get() = Color.parseColor(
            if (dark) "#15151D" else "#F8F7FC"
        )

    val surface: Int
        get() = Color.parseColor(
            if (dark) "#23232F" else "#FFFFFF"
        )

    val text: Int
        get() = Color.parseColor(
            if (dark) "#F4F1FA" else "#292438"
        )

    val secondary: Int
        get() = Color.parseColor(
            if (dark) "#B7B2C5" else "#756D83"
        )

    val border: Int
        get() = Color.parseColor(
            if (dark) "#383844" else "#E9E4F0"
        )

    val soft: Int
        get() = ColorUtils.blendARGB(
            surface,
            accent,
            if (dark) 0.25f else 0.12f
        )

    val onAccent: Int
        get() {
            val white = ColorUtils.calculateContrast(
                Color.WHITE, accent
            )

            val black = ColorUtils.calculateContrast(
                Color.BLACK, accent
            )

            return if (white >= black) {
                Color.WHITE
            } else {
                Color.BLACK
            }
        }

    val readableAccent: Int
        get() {
            var color = accent

            repeat(20) {
                if (ColorUtils.calculateContrast(color, surface) >= 4.5) {
                    return color
                }

                color = ColorUtils.blendARGB(
                    color, text, 0.15f
                )
            }

            return text
        }

    val animations: Boolean
        get() = prefs.getBoolean("animations", true)

    val compact: Boolean
        get() = prefs.getBoolean("compactLayout", false)

    val fontScale: Float
        get() = when (prefs.getString("fontSize", "Normal")) {
            "Small" -> 0.90f
            "Large" -> 1.15f
            else -> 1f
        }

    fun applyTheme(activity: Activity) {

        activity.setTheme(
            if (dark) {
                R.style.Theme_StudyBuddy_Dark
            } else {
                R.style.Theme_StudyBuddy_Light
            }
        )
    }

    fun rounded(
        color: Int,
        radius: Float
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    fun gradient(radius: Float): GradientDrawable {

        if (prefs.getString("themeStyle", "Gradient") == "Solid") {
            return rounded(accent, radius)
        }

        val second = ColorUtils.blendARGB(
            accent,
            if (onAccent == Color.WHITE) Color.BLACK else Color.WHITE,
            0.15f
        )

        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(accent, second)
        ).apply {
            cornerRadius = radius
        }
    }

    fun ripple(
        color: Int,
        radius: Float
    ): RippleDrawable {

        return RippleDrawable(
            ColorStateList.valueOf(
                ColorUtils.setAlphaComponent(text, 25)
            ),
            rounded(color, radius),
            rounded(Color.WHITE, radius)
        )
    }
}