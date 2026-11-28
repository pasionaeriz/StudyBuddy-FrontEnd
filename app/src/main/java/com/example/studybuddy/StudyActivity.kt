package com.example.studybuddy

import android.app.AlertDialog
import android.os.Bundle
import android.widget.LinearLayout
import org.json.JSONObject

class StudyActivity : BaseActivity() {

    private lateinit var noteList: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        heading(
            "Study space",
            "Your tools for a productive study session."
        )

        val tools = card("Study tools")

        button(tools, "Grade Calculator") {

            openScreen(
                "GradeCalculatorActivity"
            )
        }

        button(tools, "Focus Timer") {

            openScreen(
                "FocusTimerActivity"
            )
        }

        add(content, tools)

        val notes = card("Quick capture")

        val title = input(
            notes,
            "Note title"
        )

        val message = input(
            notes,
            "Write a note or idea"
        )

        message.minLines = 3

        button(notes, "Save note") {

            val noteTitle =
                title.text.toString().trim()

            val noteText =
                message.text.toString().trim()

            if (noteText.isEmpty()) {

                message.error =
                    "Write something first"

                return@button
            }

            val note = JSONObject()

            note.put(
                "title",
                noteTitle.ifEmpty {
                    "Untitled note"
                }
            )

            note.put("text", noteText)

            note.put("date", storage.today())

            storage.add("notes", note)

            title.text.clear()

            message.text.clear()

            showNotes()

            toast("Note saved")
        }

        add(content, notes)

        add(
            content,
            label(
                "Saved notes",
                21f,
                true
            )
        )

        noteList = LinearLayout(this)

        noteList.orientation =
            LinearLayout.VERTICAL

        add(content, noteList)

        showNotes()
    }

    private fun showNotes() {

        noteList.removeAllViews()

        val notes = storage.load("notes")

        if (notes.isEmpty()) {

            add(
                noteList,
                label(
                    "No saved notes yet.",
                    14f,
                    false,
                    theme.secondary
                )
            )
        }

        for (note in notes.asReversed()) {

            val card = card(
                note.optString("title")
            )

            add(
                card,
                label(
                    note.optString("text")
                )
            )

            add(
                card,
                label(
                    note.optString("date"),
                    12f,
                    false,
                    theme.secondary
                )
            )

            button(card, "Edit note", true) {

                val form = LinearLayout(this)

                form.orientation =
                    LinearLayout.VERTICAL

                form.setPadding(
                    dp(20),
                    dp(12),
                    dp(20),
                    dp(12)
                )

                val title = input(
                    form,
                    "Title",
                    note.optString("title")
                )

                val message = input(
                    form,
                    "Note",
                    note.optString("text")
                )

                message.minLines = 3

                val dialog = AlertDialog.Builder(this)

                    .setTitle("Edit note")

                    .setView(form)

                    .setNegativeButton(
                        "Cancel",
                        null
                    )

                    .setPositiveButton(
                        "Save",
                        null
                    )

                    .create()

                dialog.setOnShowListener {

                    dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                    ).setOnClickListener {

                        if (message.text.isBlank()) {

                            message.error =
                                "Note cannot be empty"

                            return@setOnClickListener
                        }

                        note.put(
                            "title",
                            title.text.toString()
                                .trim()
                                .ifEmpty {
                                    "Untitled note"
                                }
                        )

                        note.put(
                            "text",
                            message.text.toString().trim()
                        )

                        storage.save(
                            "notes",
                            notes
                        )

                        dialog.dismiss()

                        showNotes()
                    }
                }

                dialog.show()
            }

            button(
                card,
                "Delete note",
                true
            ) {

                AlertDialog.Builder(this)

                    .setMessage(
                        "Delete this note?"
                    )

                    .setNegativeButton(
                        "Cancel",
                        null
                    )

                    .setPositiveButton(
                        "Delete"
                    ) { _, _ ->

                        notes.remove(note)

                        storage.save(
                            "notes",
                            notes
                        )

                        showNotes()
                    }

                    .show()
            }

            add(noteList, card)
        }
    }
}