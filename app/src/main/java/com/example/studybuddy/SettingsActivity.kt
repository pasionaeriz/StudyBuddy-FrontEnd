package com.example.studybuddy

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.core.graphics.ColorUtils
import org.json.JSONObject

class SettingsActivity : BaseActivity() {

    private lateinit var profileImage: ImageView

    private lateinit var editPhotoButton: Button

    private lateinit var removePhotoButton: Button

    private val photoRequestCode = 501

    private val editorRequestCode = 502

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        heading(
            "Your profile",
            "Your study space, your style."
        )

        showProfile()

        showColors()

        showAppearance()

        showDashboardSettings()

        showQuoteSettings()

        showReset()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    private fun showProfile() {

        val card = card()

        profileImage = ImageView(this)

        val params = LinearLayout.LayoutParams(
            dp(120),
            dp(120)
        )

        params.gravity = Gravity.CENTER_HORIZONTAL

        params.bottomMargin = dp(12)

        card.addView(
            profileImage,
            params
        )

        ProfileHelper.display(
            this,
            profileImage
        )

        profileImage.setOnClickListener {

            showPhotoOptions()
        }

        val profileName = label(
            storage.profileName(),
            24f,
            true
        )

        profileName.gravity = Gravity.CENTER

        add(card, profileName, 5)

        val profileDescription = label(
            "Tap your picture to customize it.",
            13f,
            false,
            theme.secondary
        )

        profileDescription.gravity = Gravity.CENTER

        add(card, profileDescription)

        button(
            card,
            "Choose new picture"
        ) {

            choosePhoto()
        }

        editPhotoButton = button(
            card,
            "Edit current picture",
            true
        ) {

            editCurrentPhoto()
        }

        removePhotoButton = button(
            card,
            "Remove picture",
            true
        ) {

            removePhoto()
        }

        updatePhotoButtons()

        val name = input(
            card,
            "Your name",
            storage.profileName()
        )

        val course = input(
            card,
            "Course or program",
            storage.prefs.getString(
                "course",
                ""
            ) ?: ""
        )

        val year = input(
            card,
            "Year level",
            storage.prefs.getString(
                "yearLevel",
                ""
            ) ?: ""
        )

        val buddy = input(
            card,
            "Companion name",
            storage.prefs.getString(
                "buddyName",
                "Buddy"
            ) ?: "Buddy"
        )

        button(card, "Save profile") {

            val studentName = name.text.toString()
                .trim()
                .ifEmpty {
                    "Student"
                }

            storage.prefs.edit()

                .putString(
                    "profileName",
                    studentName
                )

                .putString(
                    "course",
                    course.text.toString().trim()
                )

                .putString(
                    "yearLevel",
                    year.text.toString().trim()
                )

                .putString(
                    "buddyName",
                    buddy.text.toString()
                        .trim()
                        .ifEmpty {
                            "Buddy"
                        }
                )

                .apply()

            profileName.text = studentName

            toast("Profile saved")
        }

        add(content, card)
    }

    private fun showPhotoOptions() {

        val options = if (
            ProfileHelper.hasPhoto(this)
        ) {

            arrayOf(
                "Choose new picture",
                "Edit current picture",
                "Remove picture"
            )

        } else {

            arrayOf(
                "Choose new picture"
            )
        }

        AlertDialog.Builder(this)

            .setTitle("Profile picture")

            .setItems(options) { _, position ->

                when (options[position]) {

                    "Choose new picture" -> {
                        choosePhoto()
                    }

                    "Edit current picture" -> {
                        editCurrentPhoto()
                    }

                    "Remove picture" -> {
                        removePhoto()
                    }
                }
            }

            .setNegativeButton("Cancel", null)

            .show()
    }

    private fun choosePhoto() {

        val intent = Intent(
            Intent.ACTION_OPEN_DOCUMENT
        )

        intent.addCategory(
            Intent.CATEGORY_OPENABLE
        )

        intent.type = "image/*"

        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        startActivityForResult(
            intent,
            photoRequestCode
        )
    }

    private fun editCurrentPhoto() {

        if (!ProfileHelper.hasPhoto(this)) {

            toast("Choose a profile picture first")

            return
        }

        val intent = Intent(
            this,
            PhotoEditorActivity::class.java
        )

        startActivityForResult(
            intent,
            editorRequestCode
        )
    }

    private fun removePhoto() {

        if (!ProfileHelper.hasPhoto(this)) {

            return
        }

        AlertDialog.Builder(this)

            .setTitle("Remove profile picture?")

            .setMessage(
                "Your profile will use the default icon."
            )

            .setNegativeButton(
                "Cancel",
                null
            )

            .setPositiveButton(
                "Remove"
            ) { _, _ ->

                ProfileHelper.remove(this)

                refreshProfilePicture()

                toast("Profile picture removed")
            }

            .show()
    }

    private fun updatePhotoButtons() {

        val hasPhoto =
            ProfileHelper.hasPhoto(this)

        editPhotoButton.visibility =

            if (hasPhoto) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }

        removePhotoButton.visibility =

            if (hasPhoto) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
    }

    private fun refreshProfilePicture() {

        ProfileHelper.display(
            this,
            profileImage
        )

        updatePhotoButtons()

        NavigationHelper.refresh(this)

        AnimationHelper.pop(
            profileImage,
            theme.animations
        )
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (resultCode != Activity.RESULT_OK) {
            return
        }

        when (requestCode) {

            photoRequestCode -> {

                val uri = data?.data ?: return

                val intent = Intent(
                    this,
                    PhotoEditorActivity::class.java
                )

                intent.data = uri

                intent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                startActivityForResult(
                    intent,
                    editorRequestCode
                )
            }

            editorRequestCode -> {

                refreshProfilePicture()

                toast("Profile picture updated")
            }
        }
    }

    private fun showColors() {

        val card = card("Accent color")

        add(
            card,
            label(
                "Choose a color that matches your style.",
                14f,
                false,
                theme.secondary
            )
        )

        val colors = listOf(

            "Lavender" to "#7446CE",

            "Ocean" to "#3478D4",

            "Sage" to "#39876B",

            "Pink" to "#D15D89",

            "Peach" to "#D77C49",

            "Cherry" to "#C94455",

            "Midnight" to "#475569",

            "Teal" to "#0D9488"
        )

        for (group in colors.chunked(2)) {

            val row = LinearLayout(this)

            row.orientation =
                LinearLayout.HORIZONTAL

            for ((name, hex) in group) {

                val color = Color.parseColor(hex)

                val item = Button(this)

                item.text = if (
                    theme.accent == color
                ) {
                    "$name ✓"
                } else {
                    name
                }

                item.isAllCaps = false

                item.backgroundTintList = null

                item.stateListAnimator = null

                item.background = theme.rounded(
                    color,
                    dp(14).toFloat()
                )

                val contrast = ColorUtils.calculateContrast(
                    Color.WHITE,
                    color
                )

                item.setTextColor(

                    if (contrast >= 4.5) {
                        Color.WHITE
                    } else {
                        Color.BLACK
                    }
                )

                item.setOnClickListener {

                    applyColor(color)
                }

                val params = LinearLayout.LayoutParams(
                    0,
                    dp(52),
                    1f
                )

                params.setMargins(
                    dp(4),
                    dp(4),
                    dp(4),
                    dp(4)
                )

                row.addView(
                    item,
                    params
                )
            }

            add(card, row, 4)
        }

        val custom = input(
            card,
            "Custom HEX color",
            String.format(
                "#%06X",
                theme.accent and 0xFFFFFF
            )
        )

        button(card, "Apply custom color") {

            val value = custom.text.toString().trim()

            if (!value.matches(
                    Regex("^#[0-9a-fA-F]{6}$")
                )
            ) {

                custom.error =
                    "Enter a valid HEX color"

                return@button
            }

            applyColor(
                Color.parseColor(value)
            )
        }

        add(content, card)
    }

    private fun applyColor(color: Int) {

        storage.prefs.edit()

            .putInt(
                "accent",
                color
            )

            .apply()

        recreate()
    }

    private fun showAppearance() {

        val card = card("Appearance")

        choice(
            card,
            "Appearance",
            "appearance",
            arrayOf(
                "Light",
                "Dark",
                "System"
            ),
            "Light"
        )

        choice(
            card,
            "Theme style",
            "themeStyle",
            arrayOf(
                "Gradient",
                "Solid"
            ),
            "Gradient"
        )

        choice(
            card,
            "Font size",
            "fontSize",
            arrayOf(
                "Small",
                "Normal",
                "Large"
            ),
            "Normal"
        )

        toggle(
            card,
            "Enable animations",
            "animations",
            true
        )

        toggle(
            card,
            "Compact layout",
            "compactLayout",
            false
        )

        button(card, "Apply appearance") {

            recreate()
        }

        add(content, card)
    }

    private fun choice(
        parent: LinearLayout,
        title: String,
        key: String,
        values: Array<String>,
        default: String
    ) {

        val selected =
            storage.prefs.getString(
                key,
                default
            ) ?: default

        button(
            parent,
            "$title: $selected",
            true
        ) {

            AlertDialog.Builder(this)

                .setTitle(title)

                .setSingleChoiceItems(

                    values,

                    values.indexOf(selected)

                ) { dialog, which ->

                    storage.prefs.edit()

                        .putString(
                            key,
                            values[which]
                        )

                        .apply()

                    dialog.dismiss()

                    recreate()
                }

                .setNegativeButton(
                    "Cancel",
                    null
                )

                .show()
        }
    }

    private fun toggle(
        parent: LinearLayout,
        title: String,
        key: String,
        default: Boolean
    ) {

        val check = CheckBox(this)

        check.text = title

        check.setTextColor(
            theme.text
        )

        check.buttonTintList =
            ColorStateList.valueOf(
                theme.readableAccent
            )

        check.isChecked =
            storage.prefs.getBoolean(
                key,
                default
            )

        check.setOnCheckedChangeListener {
                _, checked ->

            storage.prefs.edit()

                .putBoolean(
                    key,
                    checked
                )

                .apply()
        }

        add(parent, check, 4)
    }

    private fun showDashboardSettings() {

        val card = card(
            "Customize dashboard"
        )

        val names = linkedMapOf(

            "quote" to
                    "Daily motivational quote",

            "buddy" to
                    "Study companion",

            "recommended" to
                    "Recommended tasks",

            "workload" to
                    "Workload warnings"
        )

        val order = (

                storage.prefs.getString(
                    "dashboardOrder",
                    "quote,buddy,recommended,workload"
                ) ?: "quote,buddy,recommended,workload"

                ).split(",")

            .filter {
                it in names.keys
            }

            .distinct()

            .toMutableList()

        for (key in names.keys) {

            if (key !in order) {

                order.add(key)
            }
        }

        for ((index, key) in order.withIndex()) {

            toggle(
                card,
                names[key] ?: key,
                "show_$key",
                true
            )

            if (index > 0) {

                button(
                    card,
                    "Move ${names[key]} up",
                    true
                ) {

                    val previous = order[index - 1]

                    order[index - 1] = key

                    order[index] = previous

                    storage.prefs.edit()

                        .putString(
                            "dashboardOrder",
                            order.joinToString(",")
                        )

                        .apply()

                    recreate()
                }
            }
        }

        add(content, card)
    }

    private fun showQuoteSettings() {

        val card = card(
            "Custom motivational quotes"
        )

        val quoteInput = input(
            card,
            "Write your own quote"
        )

        button(card, "Add quote") {

            val quote = quoteInput.text
                .toString()
                .trim()

            if (
                quote.isEmpty() ||
                quote.length > 300
            ) {

                quoteInput.error =
                    "Enter a quote from 1 to 300 characters"

                return@button
            }

            storage.add(
                "quotes",
                JSONObject().put(
                    "text",
                    quote
                )
            )

            toast("Quote saved")

            recreate()
        }

        val quotes = storage.load("quotes")

        for (quote in quotes.toList()) {

            add(
                card,
                label(
                    quote.optString("text"),
                    15f
                )
            )

            button(
                card,
                "Delete quote",
                true
            ) {

                quotes.remove(quote)

                storage.save(
                    "quotes",
                    quotes
                )

                recreate()
            }
        }

        add(content, card)
    }

    private fun showReset() {

        val card = card(
            "Reset appearance"
        )

        button(
            card,
            "Restore default lavender",
            true
        ) {

            AlertDialog.Builder(this)

                .setTitle(
                    "Reset appearance?"
                )

                .setMessage(
                    "Your profile picture and study records will remain saved."
                )

                .setNegativeButton(
                    "Cancel",
                    null
                )

                .setPositiveButton(
                    "Reset"
                ) { _, _ ->

                    storage.prefs.edit()

                        .remove("accent")

                        .remove("appearance")

                        .remove("themeStyle")

                        .remove("fontSize")

                        .remove("animations")

                        .remove("compactLayout")

                        .apply()

                    recreate()
                }

                .show()
        }

        add(content, card)
    }
}