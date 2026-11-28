package com.example.studybuddy

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.widget.*
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

class StudyPlannerActivity : BaseActivity() {

    private lateinit var taskList: LinearLayout
    private lateinit var summary: TextView
    private lateinit var search: EditText

    private lateinit var tasks: MutableList<JSONObject>

    private var filter = "All tasks"

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        tasks = storage.load("tasks")

        for (task in tasks) {

            if (!task.has("id")) {
                task.put("id", storage.newId())
            }
        }

        storage.save("tasks", tasks)

        heading(
            "Study Planner",
            "Plan your day and stay on track."
        )

        val overview = card("Your tasks")

        summary = label("", 21f, true)

        add(overview, summary)

        button(overview, "+ Create new task") {
            taskDialog(null)
        }

        add(content, overview)

        search = input(
            content,
            "Search your tasks"
        )

        search.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    showTasks()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )

        val filters = arrayOf(
            "All tasks",
            "Today",
            "Upcoming",
            "Overdue",
            "Completed"
        )

        val spinner = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            filters
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter

        spinner.backgroundTintList =
            ColorStateList.valueOf(theme.readableAccent)

        spinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {

                    filter = filters[position]

                    if (::taskList.isInitialized) {
                        showTasks()
                    }
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {}
            }

        add(content, spinner)

        taskList = LinearLayout(this)

        taskList.orientation = LinearLayout.VERTICAL

        add(content, taskList)

        showTasks()

        showCalculator()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    private fun taskDialog(task: JSONObject?) {

        val form = LinearLayout(this)

        form.orientation = LinearLayout.VERTICAL

        form.setPadding(
            dp(20),
            dp(12),
            dp(20),
            dp(12)
        )

        val subject = input(
            form,
            "Subject",
            task?.optString("subject") ?: ""
        )

        val name = input(
            form,
            "Task description",
            task?.optString("name") ?: ""
        )

        val minutes = input(
            form,
            "Estimated minutes",
            (task?.optInt("estimatedMinutes", 30) ?: 30)
                .toString()
        )

        minutes.inputType = InputType.TYPE_CLASS_NUMBER

        var deadline = task?.optString("deadline")
            ?.ifBlank { storage.today() }
            ?: storage.today()

        val dateButton = button(
            form,
            "Deadline: $deadline",
            true
        ) {}

        dateButton.setOnClickListener {

            val calendar = Calendar.getInstance()

            val parts = deadline.split("-")

            if (parts.size == 3) {

                val year = parts[0].toIntOrNull()
                val month = parts[1].toIntOrNull()
                val day = parts[2].toIntOrNull()

                if (year != null && month != null && day != null) {
                    calendar.set(year, month - 1, day)
                }
            }

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    deadline = String.format(
                        Locale.US,
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )

                    dateButton.text = "Deadline: $deadline"
                },

                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)

            ).show()
        }

        val priorities = arrayOf(
            "Low",
            "Medium",
            "High"
        )

        val priority = Spinner(this)

        priority.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            priorities
        )

        priority.setSelection(
            priorities.indexOf(
                task?.optString("priority") ?: "Medium"
            ).coerceAtLeast(0)
        )

        add(form, label("Priority", 14f, true))

        add(form, priority)

        val repeats = arrayOf(
            "Never",
            "Daily",
            "Weekdays",
            "Weekly",
            "Monthly"
        )

        val repeat = Spinner(this)

        repeat.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            repeats
        )

        repeat.setSelection(
            repeats.indexOf(
                task?.optString("repeat") ?: "Never"
            ).coerceAtLeast(0)
        )

        add(form, label("Repeat task", 14f, true))

        add(form, repeat)

        val scroll = ScrollView(this)

        scroll.addView(form)

        val dialog = AlertDialog.Builder(this)

            .setTitle(
                if (task == null) "New task" else "Edit task"
            )

            .setView(scroll)

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Save", null)

            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                if (subject.text.isBlank()) {

                    subject.error = "Enter subject"

                    return@setOnClickListener
                }

                if (name.text.isBlank()) {

                    name.error = "Enter task description"

                    return@setOnClickListener
                }

                val duration =
                    minutes.text.toString().toIntOrNull()

                if (duration == null || duration !in 1..1440) {

                    minutes.error = "Enter 1 to 1440 minutes"

                    return@setOnClickListener
                }

                val item = task ?: JSONObject()
                    .put("id", storage.newId())
                    .put("done", false)

                item.put(
                    "subject",
                    subject.text.toString().trim()
                )

                item.put(
                    "name",
                    name.text.toString().trim()
                )

                item.put("deadline", deadline)

                item.put("estimatedMinutes", duration)

                item.put(
                    "priority",
                    priority.selectedItem.toString()
                )

                item.put(
                    "repeat",
                    repeat.selectedItem.toString()
                )

                if (task == null) {
                    tasks.add(item)
                }

                saveTasks()

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun saveTasks() {

        storage.save("tasks", tasks)

        showTasks()
    }

    private fun showTasks() {

        if (!::taskList.isInitialized) return

        taskList.removeAllViews()

        val completed = tasks.count {
            it.optBoolean("done")
        }

        summary.text =
            "$completed of ${tasks.size} tasks completed"

        val today = storage.today()

        val keyword = search.text.toString()
            .trim()
            .lowercase(Locale.ROOT)

        val sorted = StudyLogic.rankedTasks(tasks) +
                tasks.filter { it.optBoolean("done") }

        val filtered = sorted.filter { task ->

            val done = task.optBoolean("done")
            val deadline = task.optString("deadline")

            val match = when (filter) {

                "Today" -> !done && deadline == today

                "Upcoming" -> !done && deadline > today

                "Overdue" -> !done &&
                        deadline.isNotEmpty() &&
                        deadline < today

                "Completed" -> done

                else -> true
            }

            val searchable =
                task.optString("name") + " " +
                        task.optString("subject")

            match && searchable.lowercase(Locale.ROOT)
                .contains(keyword)
        }

        if (filtered.isEmpty()) {

            val empty = card()

            add(
                empty,
                label(
                    "No tasks to display.",
                    16f,
                    true
                )
            )

            add(
                empty,
                label(
                    "Create a new task or change your filter.",
                    14f,
                    false,
                    theme.secondary
                )
            )

            add(taskList, empty)
        }

        for (task in filtered) {

            val card = card()

            val check = CheckBox(this)

            check.text = task.optString("name")

            check.textSize = 17f * theme.fontScale

            check.setTextColor(theme.text)

            check.buttonTintList =
                ColorStateList.valueOf(theme.readableAccent)

            check.isChecked = task.optBoolean("done")

            if (check.isChecked) {

                check.paintFlags =
                    check.paintFlags or
                            android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            }

            add(card, check)

            add(
                card,
                label(
                    task.optString("subject"),
                    14f,
                    false,
                    theme.secondary
                )
            )

            val deadline = task.optString("deadline")

            val priority = task.optString("priority")

            val duration =
                task.optInt("estimatedMinutes", 30)

            add(
                card,
                label(
                    "Due: $deadline  •  $duration min",
                    14f,
                    false,
                    theme.secondary
                )
            )

            add(
                card,
                label(
                    "$priority priority",
                    14f,
                    true,
                    theme.readableAccent
                )
            )

            if (task.optString("repeat", "Never") != "Never") {

                add(
                    card,
                    label(
                        "Repeats ${task.optString("repeat")}",
                        13f,
                        false,
                        theme.secondary
                    )
                )
            }

            check.setOnCheckedChangeListener { _, checked ->

                task.put("done", checked)

                task.put(
                    "completedDate",
                    if (checked) storage.today() else ""
                )

                if (checked) {

                    val awarded = storage.awardXp(
                        "task_${task.optString("id")}",
                        10
                    )

                    if (awarded) {
                        toast("Task completed! +10 XP")
                    }

                    createNextTask(task)
                }

                saveTasks()

                storage.checkRewards()
            }

            button(card, "Edit task", true) {
                taskDialog(task)
            }

            button(card, "Delete task", true) {

                AlertDialog.Builder(this)

                    .setTitle("Delete task?")

                    .setMessage(
                        "This task will be removed."
                    )

                    .setNegativeButton("Cancel", null)

                    .setPositiveButton("Delete") { _, _ ->

                        tasks.remove(task)

                        saveTasks()
                    }

                    .show()
            }

            add(taskList, card)
        }
    }

    private fun createNextTask(task: JSONObject) {

        if (task.optBoolean("nextCreated")) {
            return
        }

        val nextDate = StudyLogic.nextDeadline(
            task.optString("deadline"),
            task.optString("repeat", "Never")
        ) ?: return

        val next = JSONObject(task.toString())

        next.put("id", storage.newId())
        next.put("deadline", nextDate)
        next.put("done", false)
        next.put("completedDate", "")
        next.put("nextCreated", false)

        task.put("nextCreated", true)

        tasks.add(next)
    }

    private fun showCalculator() {

        val card = card("Study Time Calculator")

        add(
            card,
            label(
                "Divide your available study time among your subjects.",
                14f,
                false,
                theme.secondary
            )
        )

        val subjects = input(
            card,
            "Number of subjects"
        )

        subjects.inputType = InputType.TYPE_CLASS_NUMBER

        val hours = input(
            card,
            "Available study hours"
        )

        hours.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        val result = label(
            "Your study plan will appear here.",
            15f
        )

        button(card, "Create study plan") {

            val count =
                subjects.text.toString().toIntOrNull()

            val time =
                hours.text.toString().toDoubleOrNull()

            if (
                count == null ||
                time == null ||
                count <= 0 ||
                !time.isFinite() ||
                time <= 0 ||
                time > 24
            ) {

                result.text =
                    "Enter valid subjects and study hours."

            } else {

                val minutes = time * 60 / count

                result.text =
                    "Study approximately %.0f minutes per subject."
                        .format(minutes)
            }

            AnimationHelper.fade(
                result,
                theme.animations
            )
        }

        add(card, result)

        add(content, card)
    }
}