package com.example.studybuddy

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.LinearLayout
import java.util.Locale

class SearchActivity : BaseActivity() {

    private lateinit var results: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        heading(
            "Search",
            "Find your saved study records."
        )

        val search = input(
            content,
            "Search tasks, grades, subjects..."
        )

        results = LinearLayout(this)

        results.orientation =
            LinearLayout.VERTICAL

        add(content, results)

        search.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    searchRecords(
                        s?.toString() ?: ""
                    )
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )

        searchRecords("")
    }

    private fun searchRecords(query: String) {

        results.removeAllViews()

        val term = query.trim()
            .lowercase(Locale.ROOT)

        if (term.isEmpty()) {

            add(
                results,
                label(
                    "Type a keyword to start searching.",
                    14f,
                    false,
                    theme.secondary
                )
            )

            return
        }

        val categories = listOf(

            Triple(
                "tasks",
                "Task",
                "StudyPlannerActivity"
            ),

            Triple(
                "grades",
                "Grade",
                "GradeCalculatorActivity"
            ),

            Triple(
                "subjects",
                "Subject",
                "StudyPlannerActivity"
            ),

            Triple(
                "reminders",
                "Reminder",
                "ReminderActivity"
            ),

            Triple(
                "notes",
                "Note",
                "StudyActivity"
            )
        )

        var matches = 0

        for ((key, category, screen) in categories) {

            for (item in storage.load(key)) {

                val words = mutableListOf<String>()

                for (field in listOf(
                    "name",
                    "subject",
                    "title",
                    "description",
                    "message",
                    "text",
                    "deadline"
                )) {

                    val value = item.optString(field)

                    if (value.isNotBlank()) {
                        words.add(value)
                    }
                }

                val searchable =
                    words.joinToString(" ")
                        .lowercase(Locale.ROOT)

                if (!searchable.contains(term)) {
                    continue
                }

                matches++

                val card = card(category)

                add(
                    card,
                    label(
                        words.firstOrNull()
                            ?: category,
                        17f,
                        true
                    )
                )

                add(
                    card,
                    label(
                        words.drop(1)
                            .distinct()
                            .joinToString(" · "),
                        13f,
                        false,
                        theme.secondary
                    )
                )

                button(
                    card,
                    "Open $category",
                    true
                ) {

                    openScreen(screen)
                }

                add(results, card)
            }
        }

        if (matches == 0) {

            add(
                results,
                label(
                    "No matching records found.",
                    15f,
                    false,
                    theme.secondary
                )
            )
        }
    }
}