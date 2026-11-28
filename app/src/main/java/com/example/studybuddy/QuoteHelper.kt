package com.example.studybuddy

import android.content.Context
import java.util.Calendar

object QuoteHelper {

    private val quotes = listOf(

        "Small progress is still progress.",
        "Your future starts with what you do today.",
        "You do not need to be perfect to improve.",
        "Keep going, even when progress feels slow.",
        "One page today is better than none.",
        "Believe in your ability to learn.",
        "Every mistake teaches you something.",
        "Stay patient with your own progress.",
        "Your effort matters more than perfection.",
        "Make today a little better than yesterday.",

        "Rest is part of being productive.",
        "Great things begin with small steps.",
        "Give yourself another chance to succeed.",
        "Learning takes time, and that is okay.",
        "You are capable of improving.",
        "Focus on what you can do today.",
        "Start now, even if you start small.",
        "Do something your future self will appreciate.",
        "Be consistent, not perfect.",
        "A difficult lesson is still worth learning.",

        "Your grades do not define your entire worth.",
        "Every study session is an opportunity to grow.",
        "Make room for learning and resting.",
        "Do your best with the time you have.",
        "Hard days do not erase your progress.",
        "You can always begin again.",
        "Take one task at a time.",
        "Your goals deserve your attention.",
        "Keep learning at your own pace.",
        "The first step is often the most important.",

        "Be proud of the effort you put in.",
        "A little preparation goes a long way.",
        "Today's practice builds tomorrow's confidence.",
        "Choose progress over comparison.",
        "You are learning, not falling behind.",
        "Stay curious and keep asking questions.",
        "Your future is worth working toward.",
        "Show up for yourself today.",
        "Break big goals into smaller steps.",
        "Do not let one setback stop you.",

        "Make studying a habit, not a punishment.",
        "You can improve one lesson at a time.",
        "Take breaks without feeling guilty.",
        "Learning is a journey, not a race.",
        "Your hard work has meaning.",
        "Start with what you understand.",
        "Focus on effort, not just results.",
        "Every new day brings another opportunity.",
        "Keep moving forward at a healthy pace.",
        "Give your dreams a little time today.",

        "A few focused minutes can make a difference.",
        "You do not have to finish everything today.",
        "Plan your work and trust your progress.",
        "It is okay to ask for help.",
        "Confidence grows through practice.",
        "Stay organized and take things slowly.",
        "Make time for what matters.",
        "A challenging subject can become a strength.",
        "You are more than your unfinished tasks.",
        "Learning something new is already a win.",

        "Be kind to yourself while you improve.",
        "Success begins with showing up.",
        "Keep building better habits.",
        "Take your time and understand the lesson.",
        "Do not underestimate small achievements.",
        "Your effort today can open new doors.",
        "Progress happens one decision at a time.",
        "Finish one thing before starting another.",
        "Your dreams are worth a steady effort.",
        "Prepare today so tomorrow feels easier.",

        "Make mistakes, learn, and try again.",
        "You can turn confusion into understanding.",
        "Stay focused on your own goals.",
        "Every completed task is a step forward.",
        "You deserve time to recharge.",
        "Make learning something to look forward to.",
        "Try again with a fresh perspective.",
        "Small habits create meaningful changes.",
        "Your pace does not make your goal less important.",
        "Start with five minutes if an hour feels difficult.",

        "Celebrate what you have accomplished.",
        "Keep your goals clear and your plans simple.",
        "Learning is never wasted effort.",
        "You can overcome difficult lessons with practice.",
        "A fresh start is always possible.",
        "Take pride in how far you have come.",
        "Your abilities grow when you give them practice.",
        "Find a reason to keep learning.",
        "Give yourself credit for trying.",
        "Stay hopeful, even on challenging days.",

        "Today is another chance to improve.",
        "Focus on the next step, not the entire journey.",
        "Every question is a chance to understand more.",
        "You are allowed to learn slowly.",
        "Build a future that makes you proud.",
        "Make a little time for your goals every day.",
        "Studying is an investment in yourself.",
        "Your progress belongs to you.",
        "Keep learning, keep resting, and keep growing.",
        "Tomorrow begins with the choices you make today."
    )

    fun dailyQuote(context: Context): String {

        val storage = StorageHelper(context)

        val customQuotes = storage.load("quotes")
            .map { it.optString("text").trim() }
            .filter { it.isNotEmpty() }

        val allQuotes = quotes + customQuotes

        val calendar = Calendar.getInstance()

        val dayNumber = daysFromDate(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        val index = Math.floorMod(
            dayNumber,
            allQuotes.size
        )

        return allQuotes[index]
    }

    private fun daysFromDate(
        year: Int,
        month: Int,
        day: Int
    ): Int {

        val calendar = Calendar.getInstance(
            java.util.TimeZone.getTimeZone("UTC")
        )

        calendar.clear()

        calendar.set(
            year,
            month - 1,
            day
        )

        return (
                calendar.timeInMillis / 86_400_000L
                ).toInt()
    }
}