package com.example.studybuddy

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

class GradeCalculatorActivity : BaseActivity() {

    private lateinit var activities: LinearLayout
    private lateinit var quizzes: LinearLayout
    private lateinit var history: LinearLayout

    private lateinit var subject: EditText
    private lateinit var weightActivity: EditText
    private lateinit var weightQuiz: EditText
    private lateinit var weightExam: EditText

    private lateinit var examScore: EditText
    private lateinit var examTotal: EditText

    private lateinit var result: TextView

    private var editing: JSONObject? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        heading(
            "Grade Calculator",
            "Track your academic performance."
        )

        val overview = card("Overall average")

        val average = storage.averageGrade()

        add(
            overview,
            label(
                if (average == null) {
                    "No grades yet"
                } else {
                    "%.2f%%".format(average)
                },
                28f,
                true,
                theme.readableAccent
            )
        )

        add(content, overview)

        val details = card("Subject information")

        subject = input(
            details,
            "Subject name"
        )

        add(
            details,
            label(
                "Category weights (%)",
                16f,
                true
            )
        )

        weightActivity = number(
            details,
            "Activity weight",
            "33.33"
        )

        weightQuiz = number(
            details,
            "Quiz weight",
            "33.33"
        )

        weightExam = number(
            details,
            "Exam weight",
            "33.34"
        )

        add(content, details)

        val activityCard = card("Activities")

        activities = LinearLayout(this)
        activities.orientation = LinearLayout.VERTICAL

        add(activityCard, activities)

        addScore(activities)

        button(
            activityCard,
            "+ Add activity",
            true
        ) {
            addScore(activities)
        }

        add(content, activityCard)

        val quizCard = card("Quizzes")

        quizzes = LinearLayout(this)
        quizzes.orientation = LinearLayout.VERTICAL

        add(quizCard, quizzes)

        addScore(quizzes)

        button(
            quizCard,
            "+ Add quiz",
            true
        ) {
            addScore(quizzes)
        }

        add(content, quizCard)

        val examCard = card("Exam")

        examScore = number(examCard, "Exam score")

        examTotal = number(examCard, "Total score")

        add(content, examCard)

        val resultCard = card("Grade result")

        result = label(
            "Enter your scores to calculate your grade.",
            16f
        )

        button(resultCard, "Calculate grade") {
            calculate(false)
        }

        add(resultCard, result)

        button(resultCard, "Save grade") {
            calculate(true)
        }

        button(resultCard, "New calculation", true) {

            editing = null

            subject.text.clear()
            examScore.text.clear()
            examTotal.text.clear()

            weightActivity.setText("33.33")
            weightQuiz.setText("33.33")
            weightExam.setText("33.34")

            activities.removeAllViews()
            quizzes.removeAllViews()

            addScore(activities)
            addScore(quizzes)

            result.text = "Ready for a new calculation."
        }

        add(content, resultCard)

        add(
            content,
            label("Saved grades", 22f, true)
        )

        history = LinearLayout(this)

        history.orientation = LinearLayout.VERTICAL

        add(content, history)

        showGrades()

        AnimationHelper.enter(
            content,
            theme.animations
        )
    }

    private fun number(
        parent: LinearLayout,
        hint: String,
        value: String = ""
    ): EditText {

        val field = input(
            parent,
            hint,
            value
        )

        field.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        return field
    }

    private fun addScore(
        parent: LinearLayout,
        score: String = "",
        total: String = ""
    ) {

        val group = LinearLayout(this)

        group.orientation = LinearLayout.VERTICAL

        val scoreInput = number(
            group,
            "Score",
            score
        )

        val totalInput = number(
            group,
            "Total score",
            total
        )

        group.tag = arrayOf(
            scoreInput,
            totalInput
        )

        button(group, "Remove score", true) {

            if (parent.childCount > 1) {
                parent.removeView(group)
            } else {
                toast("Keep at least one score field")
            }
        }

        add(parent, group)
    }

    private fun value(field: EditText): Double? {

        return field.text.toString()
            .toDoubleOrNull()
            ?.takeIf { it.isFinite() }
    }

    private fun percentage(
        score: Double?,
        total: Double?
    ): Double? {

        if (
            score == null ||
            total == null ||
            total <= 0 ||
            score < 0 ||
            score > total
        ) {
            return null
        }

        return score / total * 100
    }

    private fun scores(
        container: LinearLayout
    ): JSONArray? {

        val array = JSONArray()

        for (i in 0 until container.childCount) {

            val group = container.getChildAt(i)

            val fields = group.tag as Array<*>

            val score = value(fields[0] as EditText)

            val total = value(fields[1] as EditText)

            if (percentage(score, total) == null) {
                return null
            }

            array.put(
                JSONObject()
                    .put("score", score)
                    .put("total", total)
            )
        }

        return array
    }

    private fun average(array: JSONArray): Double {

        var total = 0.0

        for (i in 0 until array.length()) {

            val score = array.getJSONObject(i)

            total += score.getDouble("score") /
                    score.getDouble("total") * 100
        }

        return total / array.length()
    }

    private fun calculate(save: Boolean) {

        val aw = value(weightActivity)
        val qw = value(weightQuiz)
        val ew = value(weightExam)

        if (
            aw == null ||
            qw == null ||
            ew == null ||
            aw !in 0.0..100.0 ||
            qw !in 0.0..100.0 ||
            ew !in 0.0..100.0 ||
            abs(aw + qw + ew - 100) > 0.001
        ) {

            result.text = "Grade weights must total 100%."

            return
        }

        val activityScores = scores(activities)

        val quizScores = scores(quizzes)

        val exam = percentage(
            value(examScore),
            value(examTotal)
        )

        if (
            activityScores == null ||
            quizScores == null ||
            exam == null
        ) {

            result.text =
                "Enter valid scores and totals for every category."

            return
        }

        val activityAverage = average(activityScores)

        val quizAverage = average(quizScores)

        val grade = (
                activityAverage * aw +
                        quizAverage * qw +
                        exam * ew
                ) / 100

        val equivalent = equivalentGrade(grade)

        val remarks = if (grade >= 75) {
            "PASSED"
        } else {
            "FAILED"
        }

        result.text = """
            Activity: %.2f%%
            Quiz: %.2f%%
            Exam: %.2f%%

            Final Grade: %.2f%%
            Equivalent: %s
            Remarks: %s
        """.trimIndent().format(
            activityAverage,
            quizAverage,
            exam,
            grade,
            equivalent,
            remarks
        )

        AnimationHelper.fade(
            result,
            theme.animations
        )

        if (!save) return

        val name = subject.text.toString().trim()

        if (name.isEmpty()) {

            subject.error = "Enter subject name"

            return
        }

        val records = storage.load("grades")

        val old = editing

        val record = JSONObject()

        record.put(
            "id",
            old?.optString("id")
                ?.ifEmpty { storage.newId() }
                ?: storage.newId()
        )

        record.put("subject", name)
        record.put("grade", grade)
        record.put("equivalent", equivalent)

        record.put("activity", activityAverage)
        record.put("quiz", quizAverage)
        record.put("exam", exam)

        record.put("activityWeight", aw)
        record.put("quizWeight", qw)
        record.put("examWeight", ew)

        record.put("activityScores", activityScores)
        record.put("quizScores", quizScores)

        record.put("examScore", value(examScore))
        record.put("examTotal", value(examTotal))

        record.put("date", storage.today())

        if (old != null) {

            val index = records.indexOfFirst {
                it.optString("id") == old.optString("id") &&
                        it.toString() == old.toString()
            }

            if (index >= 0) {
                records.removeAt(index)
            }
        }

        records.add(record)

        storage.save("grades", records)

        editing = record

        showGrades()

        toast("Grade saved")
    }

    private fun equivalentGrade(grade: Double): String {

        return when {

            grade >= 97 -> "1.00"
            grade >= 94 -> "1.25"
            grade >= 91 -> "1.50"
            grade >= 88 -> "1.75"
            grade >= 85 -> "2.00"
            grade >= 82 -> "2.25"
            grade >= 79 -> "2.50"
            grade >= 76 -> "2.75"
            grade >= 75 -> "3.00"

            else -> "5.00"
        }
    }

    private fun showGrades() {

        history.removeAllViews()

        val records = storage.load("grades")

        if (records.isEmpty()) {

            add(
                history,
                label(
                    "No saved grades yet.",
                    14f,
                    false,
                    theme.secondary
                )
            )
        }

        for (record in records.asReversed()) {

            val card = card(
                record.optString("subject")
            )

            val grade = record.optDouble("grade", 0.0)

            add(
                card,
                label(
                    "%.2f%%".format(grade),
                    26f,
                    true,
                    theme.readableAccent
                )
            )

            progressBar(
                card,
                100,
                grade.toInt()
            )

            add(
                card,
                label(
                    "Equivalent grade: " +
                            record.optString("equivalent"),
                    14f
                )
            )

            add(
                card,
                label(
                    record.optString("date"),
                    12f,
                    false,
                    theme.secondary
                )
            )

            button(card, "Edit grade", true) {

                editing = record

                subject.setText(
                    record.optString("subject")
                )

                weightActivity.setText(
                    record.optString("activityWeight", "33.33")
                )

                weightQuiz.setText(
                    record.optString("quizWeight", "33.33")
                )

                weightExam.setText(
                    record.optString("examWeight", "33.34")
                )

                restoreScores(
                    activities,
                    record.optJSONArray("activityScores")
                )

                restoreScores(
                    quizzes,
                    record.optJSONArray("quizScores")
                )

                examScore.setText(
                    record.optString("examScore", "")
                )

                examTotal.setText(
                    record.optString("examTotal", "")
                )

                result.text = "Editing saved grade"

                findViewById<ScrollView>(
                    R.id.simpleRoot
                ).smoothScrollTo(0, 0)

                toast("Edit scores and save again")
            }

            button(card, "Delete record", true) {

                AlertDialog.Builder(this)

                    .setTitle("Delete grade?")

                    .setNegativeButton("Cancel", null)

                    .setPositiveButton("Delete") { _, _ ->

                        records.remove(record)

                        storage.save("grades", records)

                        editing = null

                        showGrades()
                    }

                    .show()
            }

            add(history, card)
        }
    }

    private fun restoreScores(
        parent: LinearLayout,
        array: JSONArray?
    ) {

        parent.removeAllViews()

        if (array == null || array.length() == 0) {

            addScore(parent)

            return
        }

        for (i in 0 until array.length()) {

            val item = array.getJSONObject(i)

            addScore(
                parent,
                item.optString("score"),
                item.optString("total")
            )
        }
    }
}