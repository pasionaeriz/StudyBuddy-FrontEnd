package com.example.studybuddy

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

open class BaseActivity : Activity() {

    protected lateinit var storage: StorageHelper
    protected lateinit var theme: ThemeHelper
    protected lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        theme = ThemeHelper(this)
        theme.applyTheme(this)

        super.onCreate(savedInstanceState)

        storage = StorageHelper(this)

        setContentView(R.layout.activity_simple_screen)

        applyScreenInsets()

        content = findViewById(R.id.simpleContent)

        val root = findViewById<ScrollView>(R.id.simpleRoot)

        root.setBackgroundColor(theme.background)

        val padding = dp(
            if (theme.compact) 12 else 20
        )

        content.setPadding(
            padding,
            padding,
            padding,
            padding
        )

        NavigationHelper.attach(this)
    }

    override fun onResume() {

        super.onResume()

        if (!AuthHelper.hasSession(this)) {

            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)

            finish()

            return
        }

        applyScreenInsets()

        NavigationHelper.refresh(this)
    }

    protected fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    protected fun label(
        value: String,
        size: Float = 16f,
        bold: Boolean = false,
        color: Int = theme.text
    ): TextView {

        return TextView(this).apply {

            text = value

            textSize = size * theme.fontScale

            setTextColor(color)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }
    }

    // SCREEN HEADER WITH BACK BUTTON

    protected fun heading(
        title: String,
        description: String
    ) {

        val header = LinearLayout(this)

        header.orientation =
            LinearLayout.HORIZONTAL

        header.gravity =
            Gravity.CENTER_VERTICAL

        if (this !is MainActivity) {

            val back = ImageButton(this)

            back.setImageResource(
                R.drawable.ic_arrow_back
            )

            back.setColorFilter(
                theme.readableAccent
            )

            back.background = theme.ripple(
                theme.soft,
                dp(14).toFloat()
            )

            back.contentDescription = "Go back"

            back.setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
            )

            back.scaleType =
                ImageView.ScaleType.FIT_CENTER

            header.addView(
                back,
                LinearLayout.LayoutParams(
                    dp(48),
                    dp(48)
                ).apply {
                    marginEnd = dp(12)
                }
            )

            back.setOnClickListener {

                AnimationHelper.pop(
                    back,
                    theme.animations
                )

                goBack()
            }
        }

        val titleText = label(
            title,
            26f,
            true
        )

        header.addView(
            titleText,
            LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        )

        add(content, header, 10)

        add(
            content,
            label(
                description,
                14f,
                false,
                theme.secondary
            ),
            20
        )
    }

    // BACK NAVIGATION

    protected fun goBack() {

        if (!AuthHelper.hasSession(this)) {

            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)

            finish()

            return
        }

        if (isTaskRoot && this !is MainActivity) {

            AuthHelper.openHome(this)

            finish()

            return
        }

        finish()

        @Suppress("DEPRECATION")
        overridePendingTransition(
            if (theme.animations) {
                R.anim.slide_in_left
            } else {
                0
            },
            if (theme.animations) {
                R.anim.slide_out_right
            } else {
                0
            }
        )
    }

    // ANDROID SYSTEM BACK BUTTON

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {

        if (this is MainActivity) {

            super.onBackPressed()

        } else {

            goBack()
        }
    }

    // ADD VIEW

    protected fun add(
        parent: LinearLayout,
        view: View,
        spacing: Int = 12
    ) {

        val params = LinearLayout.LayoutParams(
            -1,
            -2
        )

        params.bottomMargin = dp(spacing)

        parent.addView(view, params)
    }

    // CARD DESIGN

    protected fun card(
        title: String = ""
    ): LinearLayout {

        val card = LinearLayout(this)

        card.orientation =
            LinearLayout.VERTICAL

        card.background = theme.rounded(
            theme.surface,
            dp(20).toFloat()
        )

        val padding = dp(
            if (theme.compact) 12 else 18
        )

        card.setPadding(
            padding,
            padding,
            padding,
            padding
        )

        if (title.isNotBlank()) {

            add(
                card,
                label(title, 19f, true)
            )
        }

        return card
    }

    // INPUT FIELD

    protected fun input(
        parent: LinearLayout,
        hint: String,
        value: String = ""
    ): EditText {

        val field = EditText(this)

        field.hint = hint

        field.setText(value)

        field.setTextColor(theme.text)

        field.setHintTextColor(theme.secondary)

        field.textSize =
            15f * theme.fontScale

        field.background = theme.rounded(
            theme.soft,
            dp(12).toFloat()
        )

        field.setPadding(
            dp(14),
            dp(12),
            dp(14),
            dp(12)
        )

        add(parent, field)

        return field
    }

    // CUSTOM BUTTON

    protected fun button(
        parent: LinearLayout,
        name: String,
        secondary: Boolean = false,
        click: () -> Unit
    ): Button {

        val button = Button(this)

        button.text = name

        button.isAllCaps = false

        button.minHeight = dp(48)

        button.textSize =
            14f * theme.fontScale

        button.backgroundTintList = null

        button.stateListAnimator = null

        button.background = theme.ripple(
            if (secondary) {
                theme.soft
            } else {
                theme.accent
            },
            dp(14).toFloat()
        )

        button.setTextColor(
            if (secondary) {
                theme.text
            } else {
                theme.onAccent
            }
        )

        button.setOnClickListener {

            AnimationHelper.pop(
                button,
                theme.animations
            )

            click()
        }

        add(parent, button, 8)

        return button
    }

    // PROGRESS BAR

    protected fun progressBar(
        parent: LinearLayout,
        maximum: Int,
        value: Int
    ): ProgressBar {

        val progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        )

        progress.max =
            maximum.coerceAtLeast(1)

        progress.progressTintList =
            ColorStateList.valueOf(
                theme.accent
            )

        progress.progressBackgroundTintList =
            ColorStateList.valueOf(
                theme.soft
            )

        add(parent, progress)

        AnimationHelper.progress(
            progress,
            value.coerceIn(0, progress.max),
            theme.animations
        )

        return progress
    }

    // TOAST MESSAGE

    protected fun toast(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    // OPEN ANOTHER SCREEN

    protected fun openScreen(name: String) {

        try {

            val intent = Intent()

            intent.setClassName(
                this,
                "$packageName.$name"
            )

            startActivity(intent)

            @Suppress("DEPRECATION")
            overridePendingTransition(
                if (theme.animations) {
                    R.anim.slide_in_right
                } else {
                    0
                },
                if (theme.animations) {
                    R.anim.slide_out_left
                } else {
                    0
                }
            )

        } catch (e: Exception) {

            toast("Unable to open screen")
        }
    }
}