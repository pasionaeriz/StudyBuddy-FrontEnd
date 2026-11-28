package com.example.studybuddy

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.*
import kotlin.math.roundToInt

class PhotoEditorActivity : Activity() {

    private lateinit var theme: ThemeHelper

    private lateinit var editor: PhotoEditorView

    private lateinit var original: Bitmap

    private lateinit var brightness: SeekBar

    private lateinit var contrast: SeekBar

    private lateinit var brightnessText: TextView

    private lateinit var contrastText: TextView

    private var newPhoto = false

    private var selectedFilter = "Original"

    private val filters = linkedMapOf(
        R.id.btnOriginal to "Original",
        R.id.btnGrayscale to "Grayscale",
        R.id.btnWarm to "Warm",
        R.id.btnCool to "Cool"
    )

    override fun onCreate(savedInstanceState: Bundle?) {

        theme = ThemeHelper(this)

        theme.applyTheme(this)

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_photo_editor
        )

        applyScreenInsets()

        refreshStudyTheme()

        editor = findViewById(R.id.photoEditor)

        brightness = findViewById(
            R.id.seekBrightness
        )

        contrast = findViewById(
            R.id.seekContrast
        )

        brightnessText = findViewById(
            R.id.tvBrightness
        )

        contrastText = findViewById(
            R.id.tvContrast
        )

        val uri = intent.data

        newPhoto = uri != null

        val bitmap = if (uri != null) {

            ProfileHelper.loadPhoto(
                this,
                uri
            )

        } else {

            ProfileHelper.loadOriginal(this)
        }

        if (bitmap == null) {

            Toast.makeText(
                this,
                "Unable to open photo",
                Toast.LENGTH_SHORT
            ).show()

            finish()

            return
        }

        original = bitmap

        editor.setPhoto(original)

        setupButtons()

        setupSliders()

        val settings = savedInstanceState
            ?.getBundle("editorSettings")
            ?: if (!newPhoto) {
                ProfileHelper.loadSettings(this)
            } else {
                null
            }

        if (settings != null) {

            editor.post {

                brightness.progress = (
                        settings.getFloat("brightness") + 100
                        ).roundToInt().coerceIn(0, 200)

                contrast.progress = (
                        (settings.getFloat("contrast", 1f) - 0.5f)
                                * 200
                        ).roundToInt().coerceIn(0, 200)

                selectedFilter = settings.getString(
                    "filter",
                    "Original"
                )

                editor.restoreSettings(settings)

                updateFilterButtons()
            }
        }

        updateFilterButtons()

        AnimationHelper.fade(
            editor,
            theme.animations
        )
    }

    private fun setupButtons() {

        action(R.id.btnZoomIn) {

            editor.zoomIn()
        }

        action(R.id.btnZoomOut) {

            editor.zoomOut()
        }

        action(R.id.btnRotateLeft) {

            editor.rotateLeft()
        }

        action(R.id.btnRotateRight) {

            editor.rotateRight()
        }

        action(R.id.btnFlip) {

            editor.flip()
        }

        for ((id, filter) in filters) {

            action(id) {

                selectedFilter = filter

                editor.changeFilter(filter)

                updateFilterButtons()
            }
        }

        action(R.id.btnResetPhoto) {

            editor.reset()

            brightness.progress = 100

            contrast.progress = 100

            selectedFilter = "Original"

            updateFilterButtons()

            Toast.makeText(
                this,
                "Adjustments reset",
                Toast.LENGTH_SHORT
            ).show()
        }

        action(R.id.btnSavePhoto) {

            savePhoto()
        }

        action(R.id.btnCancelPhoto) {

            cancelEditing()
        }

        val secondaryButtons = listOf(

            R.id.btnZoomIn,

            R.id.btnZoomOut,

            R.id.btnRotateLeft,

            R.id.btnRotateRight,

            R.id.btnFlip,

            R.id.btnResetPhoto,

            R.id.btnCancelPhoto
        )

        for (id in secondaryButtons) {

            val button = findViewById<Button>(id)

            button.backgroundTintList = null

            button.background = theme.ripple(
                theme.soft,
                dp(14)
            )

            button.setTextColor(
                theme.text
            )
        }
    }

    private fun setupSliders() {

        val tint = ColorStateList.valueOf(
            theme.accent
        )

        brightness.thumbTintList = tint

        brightness.progressTintList = tint

        brightness.progressBackgroundTintList =
            ColorStateList.valueOf(theme.soft)

        contrast.thumbTintList = tint

        contrast.progressTintList = tint

        contrast.progressBackgroundTintList =
            ColorStateList.valueOf(theme.soft)

        brightness.setOnSeekBarChangeListener(

            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {

                    val value = progress - 100

                    brightnessText.text =
                        "Brightness: $value"

                    editor.changeBrightness(
                        value.toFloat()
                    )
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {}

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {}
            }
        )

        contrast.setOnSeekBarChangeListener(

            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {

                    val value = progress - 100

                    contrastText.text =
                        "Contrast: $value"

                    editor.changeContrast(
                        0.5f + progress / 200f
                    )
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {}

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {}
            }
        )
    }

    private fun updateFilterButtons() {

        for ((id, name) in filters) {

            val button = findViewById<Button>(id)

            val selected =
                selectedFilter == name

            button.text = if (selected) {
                "$name ✓"
            } else {
                name
            }

            button.backgroundTintList = null

            button.background = theme.ripple(

                if (selected) {
                    theme.accent
                } else {
                    theme.soft
                },

                dp(14)
            )

            button.setTextColor(

                if (selected) {
                    theme.onAccent
                } else {
                    theme.text
                }
            )
        }
    }

    private fun action(
        id: Int,
        click: () -> Unit
    ) {

        val button = findViewById<Button>(id)

        button.setOnClickListener {

            AnimationHelper.pop(
                button,
                theme.animations
            )

            click()
        }
    }

    private fun savePhoto() {

        val edited = editor.cropPhoto()

        if (edited == null) {

            Toast.makeText(
                this,
                "Unable to crop photo",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val success = ProfileHelper.saveEdited(
            this,
            original,
            edited,
            editor.saveSettings(),
            newPhoto
        )

        edited.recycle()

        if (success) {

            setResult(Activity.RESULT_OK)

            finish()

        } else {

            Toast.makeText(
                this,
                "Unable to save picture",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun cancelEditing() {

        AlertDialog.Builder(this)

            .setTitle("Discard changes?")

            .setMessage(
                "Your current profile picture will remain unchanged."
            )

            .setNegativeButton(
                "Keep editing",
                null
            )

            .setPositiveButton("Discard") { _, _ ->

                setResult(Activity.RESULT_CANCELED)

                finish()
            }

            .show()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {

        cancelEditing()
    }

    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        if (::editor.isInitialized) {

            outState.putBundle(
                "editorSettings",
                editor.saveSettings()
            )
        }

        super.onSaveInstanceState(outState)
    }

    private fun dp(value: Int): Float {

        return value *
                resources.displayMetrics.density
    }
}