package com.example.studybuddy

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object StudyLogic {

    fun rankedTasks(
        tasks: List<JSONObject>
    ): List<JSONObject> {

        return tasks
            .filter {
                !it.optBoolean("done")
            }
            .sortedWith(

                compareBy<JSONObject> {

                    val deadline =
                        it.optString("deadline")

                    if (deadline.isBlank()) {
                        "9999-12-31"
                    } else {
                        deadline
                    }

                }.thenByDescending {

                    when (
                        it.optString("priority")
                    ) {

                        "High" -> 3
                        "Medium" -> 2

                        else -> 1
                    }

                }.thenBy {

                    it.optInt(
                        "estimatedMinutes",
                        30
                    )
                }
            )
    }

    fun heavyWorkload(
        tasks: List<JSONObject>,
        today: String
    ): Map<String, Int> {

        return tasks.filter {

            !it.optBoolean("done") &&
                    it.optString("deadline") >= today

        }.groupingBy {

            it.optString("deadline")

        }.eachCount()
            .filterValues {

                it >= 4
            }
    }

    fun schedule(
        availableMinutes: Int,
        difficulties: List<Int>
    ): List<Int> {

        if (availableMinutes <= 0 ||
            difficulties.isEmpty()
        ) {

            return emptyList()
        }

        val weights = difficulties.map {
            it.coerceIn(1, 5)
        }

        val totalWeight = weights.sum()

        val result = mutableListOf<Int>()

        for (weight in weights) {

            val minutes = (
                    availableMinutes.toLong() *
                            weight / totalWeight
                    ).toInt()

            result.add(minutes)
        }

        var remaining =
            availableMinutes - result.sum()

        val order = weights.indices.sortedByDescending {
            (availableMinutes.toLong() * weights[it]) %
                    totalWeight
        }

        var index = 0

        while (remaining > 0) {

            val subject = order[index % order.size]

            result[subject]++

            remaining--
            index++
        }

        return result
    }

    fun nextDeadline(
        deadline: String,
        repeat: String
    ): String? {

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        formatter.isLenient = false

        return try {

            val date = formatter.parse(deadline)
                ?: return null

            val calendar = Calendar.getInstance()

            calendar.time = date

            when (repeat) {

                "Daily" -> {

                    calendar.add(
                        Calendar.DAY_OF_YEAR,
                        1
                    )
                }

                "Weekly" -> {

                    calendar.add(
                        Calendar.WEEK_OF_YEAR,
                        1
                    )
                }

                "Monthly" -> {

                    calendar.add(
                        Calendar.MONTH,
                        1
                    )
                }

                "Weekdays" -> {

                    do {

                        calendar.add(
                            Calendar.DAY_OF_YEAR,
                            1
                        )

                    } while (
                        calendar.get(
                            Calendar.DAY_OF_WEEK
                        ) == Calendar.SATURDAY ||

                        calendar.get(
                            Calendar.DAY_OF_WEEK
                        ) == Calendar.SUNDAY
                    )
                }

                else -> return null
            }

            formatter.format(calendar.time)

        } catch (e: Exception) {

            null
        }
    }
}