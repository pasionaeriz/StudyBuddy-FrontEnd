package com.example.studybuddy

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

class ProgressRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val theme = ThemeHelper(context)

    private val paint = Paint(
        Paint.ANTI_ALIAS_FLAG
    )

    private var progress = 0f

    private var animator: ValueAnimator? = null

    private var centerLabel = ""

    fun setValue(
        value: Float,
        label: String = "",
        animate: Boolean = true
    ) {

        centerLabel = label

        val target = value.coerceIn(
            0f,
            100f
        )

        animator?.cancel()

        if (!animate || !theme.animations) {

            progress = target

            invalidate()

            return
        }

        animator = ValueAnimator.ofFloat(
            progress,
            target
        )

        animator?.duration = 500

        animator?.addUpdateListener {

            progress = it.animatedValue as Float

            invalidate()
        }

        animator?.start()
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        val size = minOf(
            width,
            height
        ).toFloat()

        val x = width / 2f
        val y = height / 2f

        val stroke = size * 0.075f

        val radius = size / 2f -
                stroke / 2f - 4f

        if (radius <= 0) {
            return
        }

        val bounds = RectF(
            x - radius,
            y - radius,
            x + radius,
            y + radius
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.ROUND

        paint.color = theme.soft

        canvas.drawArc(
            bounds,
            0f,
            360f,
            false,
            paint
        )

        paint.color = theme.accent

        canvas.drawArc(
            bounds,
            -90f,
            progress * 3.6f,
            false,
            paint
        )

        paint.style = Paint.Style.FILL

        paint.color = theme.text

        paint.textAlign = Paint.Align.CENTER

        paint.typeface = Typeface.create(
            "sans-serif-medium",
            Typeface.NORMAL
        )

        paint.textSize = size * 0.22f

        val display = if (centerLabel.isEmpty()) {
            "${progress.toInt()}%"
        } else {
            centerLabel
        }

        if (display.length > 4) {
            paint.textSize = size * 0.17f
        }

        val textY = y -
                (paint.ascent() + paint.descent()) / 2

        canvas.drawText(
            display,
            x,
            textY,
            paint
        )
    }

    override fun onDetachedFromWindow() {

        animator?.cancel()

        super.onDetachedFromWindow()
    }
}