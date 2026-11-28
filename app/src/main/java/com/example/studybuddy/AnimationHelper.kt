package com.example.studybuddy

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ProgressBar
import android.widget.TextView

object AnimationHelper {

    fun enter(
        view: View,
        enabled: Boolean,
        delay: Long = 0
    ) {

        view.animate().cancel()

        if (!enabled) {

            view.alpha = 1f
            view.translationY = 0f

            return
        }

        view.alpha = 0f
        view.translationY =
            12f * view.resources.displayMetrics.density

        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(280)
            .setInterpolator(
                DecelerateInterpolator()
            )
            .start()
    }

    fun pop(
        view: View,
        enabled: Boolean
    ) {

        if (!enabled) {
            return
        }

        view.animate().cancel()

        view.scaleX = 0.94f
        view.scaleY = 0.94f

        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(160)
            .start()
    }

    fun fade(
        view: View,
        enabled: Boolean
    ) {

        view.animate().cancel()

        if (!enabled) {

            view.alpha = 1f

            return
        }

        view.alpha = 0f

        view.animate()
            .alpha(1f)
            .setDuration(250)
            .start()
    }

    fun progress(
        progressBar: ProgressBar,
        value: Int,
        enabled: Boolean
    ) {

        val target = value.coerceIn(
            0,
            progressBar.max
        )

        progressBar.setProgress(
            target,
            enabled
        )
    }

    fun count(
        textView: TextView,
        number: Int,
        enabled: Boolean,
        suffix: String = ""
    ) {

        if (!enabled) {

            textView.text = "$number$suffix"

            return
        }

        val animator = ValueAnimator.ofInt(
            0,
            number
        )

        animator.duration = 400

        animator.addUpdateListener {

            val current = it.animatedValue as Int

            textView.text = "$current$suffix"
        }

        animator.start()
    }
}