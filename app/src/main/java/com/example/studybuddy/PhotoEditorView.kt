package com.example.studybuddy

import android.content.Context
import android.graphics.*
import android.os.Bundle
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View

class PhotoEditorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val theme = ThemeHelper(context)

    private var photo: Bitmap? = null

    private val paint = Paint(
        Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
    )

    private val overlay = Paint(Paint.ANTI_ALIAS_FLAG)

    private val crop = RectF()

    private var zoom = 1f

    private var offsetX = 0f
    private var offsetY = 0f

    private var lastX = 0f
    private var lastY = 0f

    private var rotation = 0
    private var flipped = false

    private var brightness = 0f
    private var contrast = 1f

    private var filter = "Original"

    private var activePointer = -1

    private val scaleDetector = ScaleGestureDetector(
        context,

        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {

            override fun onScale(
                detector: ScaleGestureDetector
            ): Boolean {

                val oldZoom = zoom

                zoom = (
                        zoom * detector.scaleFactor
                        ).coerceIn(1f, 5f)

                val ratio = zoom / oldZoom

                val focusX =
                    detector.focusX - crop.centerX()

                val focusY =
                    detector.focusY - crop.centerY()

                offsetX =
                    focusX + (offsetX - focusX) * ratio

                offsetY =
                    focusY + (offsetY - focusY) * ratio

                limitPosition()

                invalidate()

                return true
            }
        }
    )

    fun setPhoto(bitmap: Bitmap) {

        photo = bitmap

        reset()
    }

    private fun imageWidth(): Float {

        val bitmap = photo ?: return 0f

        return if (rotation % 180 == 0) {
            bitmap.width.toFloat()
        } else {
            bitmap.height.toFloat()
        }
    }

    private fun imageHeight(): Float {

        val bitmap = photo ?: return 0f

        return if (rotation % 180 == 0) {
            bitmap.height.toFloat()
        } else {
            bitmap.width.toFloat()
        }
    }

    private fun baseScale(): Float {

        if (photo == null || crop.width() <= 0f) {
            return 1f
        }

        return maxOf(
            crop.width() / imageWidth(),
            crop.height() / imageHeight()
        )
    }

    private fun limitPosition() {

        if (photo == null) return

        val scale = baseScale() * zoom

        val maxX = (
                imageWidth() * scale - crop.width()
                ).coerceAtLeast(0f) / 2f

        val maxY = (
                imageHeight() * scale - crop.height()
                ).coerceAtLeast(0f) / 2f

        offsetX = offsetX.coerceIn(-maxX, maxX)

        offsetY = offsetY.coerceIn(-maxY, maxY)
    }

    override fun onSizeChanged(
        w: Int,
        h: Int,
        oldw: Int,
        oldh: Int
    ) {

        super.onSizeChanged(w, h, oldw, oldh)

        val previousSize = crop.width()

        val size = minOf(w, h) * 0.86f

        crop.set(
            (w - size) / 2f,
            (h - size) / 2f,
            (w + size) / 2f,
            (h + size) / 2f
        )

        if (previousSize > 0f) {

            offsetX *= size / previousSize

            offsetY *= size / previousSize
        }

        limitPosition()
    }

    private fun photoMatrix(): Matrix {

        val bitmap = photo ?: return Matrix()

        val scale = baseScale() * zoom

        val matrix = Matrix()

        matrix.postTranslate(
            -bitmap.width / 2f,
            -bitmap.height / 2f
        )

        matrix.postRotate(
            rotation.toFloat()
        )

        matrix.postScale(
            if (flipped) -scale else scale,
            scale
        )

        matrix.postTranslate(
            crop.centerX() + offsetX,
            crop.centerY() + offsetY
        )

        return matrix
    }

    private fun updateFilter() {

        val matrix = ColorMatrix()

        when (filter) {

            "Grayscale" -> {

                matrix.setSaturation(0f)
            }

            "Warm" -> {

                matrix.set(
                    floatArrayOf(
                        1.08f, 0f, 0f, 0f, 8f,
                        0f, 1.02f, 0f, 0f, 3f,
                        0f, 0f, 0.92f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }

            "Cool" -> {

                matrix.set(
                    floatArrayOf(
                        0.94f, 0f, 0f, 0f, 0f,
                        0f, 1.02f, 0f, 0f, 2f,
                        0f, 0f, 1.08f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            }
        }

        val adjustment =
            brightness + (1f - contrast) * 128f

        val colorAdjustment = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, adjustment,
                0f, contrast, 0f, 0f, adjustment,
                0f, 0f, contrast, 0f, adjustment,
                0f, 0f, 0f, 1f, 0f
            )
        )

        matrix.postConcat(colorAdjustment)

        paint.colorFilter =
            ColorMatrixColorFilter(matrix)
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        canvas.drawColor(Color.BLACK)

        val bitmap = photo ?: return

        updateFilter()

        canvas.drawBitmap(
            bitmap,
            photoMatrix(),
            paint
        )

        // Darken everything outside the circular crop.

        val mask = Path()

        mask.addRect(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            Path.Direction.CW
        )

        mask.addCircle(
            crop.centerX(),
            crop.centerY(),
            crop.width() / 2f,
            Path.Direction.CW
        )

        mask.fillType = Path.FillType.EVEN_ODD

        overlay.style = Paint.Style.FILL

        overlay.color =
            Color.argb(165, 0, 0, 0)

        canvas.drawPath(mask, overlay)

        // Draw the crop border.

        overlay.style = Paint.Style.STROKE

        overlay.strokeWidth =
            2f * resources.displayMetrics.density

        overlay.color = theme.accent

        canvas.drawCircle(
            crop.centerX(),
            crop.centerY(),
            crop.width() / 2f,
            overlay
        )

        // Draw crop guide lines.

        val circle = Path()

        circle.addCircle(
            crop.centerX(),
            crop.centerY(),
            crop.width() / 2f,
            Path.Direction.CW
        )

        canvas.save()

        canvas.clipPath(circle)

        overlay.strokeWidth = 1f

        overlay.color =
            Color.argb(100, 255, 255, 255)

        for (i in 1..2) {

            val x =
                crop.left + crop.width() * i / 3f

            val y =
                crop.top + crop.height() * i / 3f

            canvas.drawLine(
                x,
                crop.top,
                x,
                crop.bottom,
                overlay
            )

            canvas.drawLine(
                crop.left,
                y,
                crop.right,
                y,
                overlay
            )
        }

        canvas.restore()
    }

    override fun onTouchEvent(
        event: MotionEvent
    ): Boolean {

        scaleDetector.onTouchEvent(event)

        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {

                parent.requestDisallowInterceptTouchEvent(
                    true
                )

                activePointer =
                    event.getPointerId(0)

                lastX = event.x
                lastY = event.y
            }

            MotionEvent.ACTION_MOVE -> {

                val index =
                    event.findPointerIndex(activePointer)

                if (
                    index >= 0 &&
                    !scaleDetector.isInProgress &&
                    event.pointerCount == 1
                ) {

                    val x = event.getX(index)
                    val y = event.getY(index)

                    offsetX += x - lastX
                    offsetY += y - lastY

                    limitPosition()

                    invalidate()
                }

                if (index >= 0) {

                    lastX = event.getX(index)

                    lastY = event.getY(index)
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {

                val index = event.actionIndex

                if (
                    event.getPointerId(index) ==
                    activePointer
                ) {

                    val next = if (index == 0) 1 else 0

                    activePointer =
                        event.getPointerId(next)

                    lastX = event.getX(next)

                    lastY = event.getY(next)
                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {

                activePointer = -1

                parent.requestDisallowInterceptTouchEvent(
                    false
                )

                if (
                    event.actionMasked ==
                    MotionEvent.ACTION_UP
                ) {
                    performClick()
                }
            }
        }

        return true
    }

    override fun performClick(): Boolean {

        super.performClick()

        return true
    }

    fun zoomIn() {

        zoom = (zoom * 1.2f)
            .coerceAtMost(5f)

        limitPosition()

        invalidate()
    }

    fun zoomOut() {

        zoom = (zoom / 1.2f)
            .coerceAtLeast(1f)

        limitPosition()

        invalidate()
    }

    fun rotateLeft() {

        rotation = (rotation + 270) % 360

        offsetX = 0f
        offsetY = 0f

        limitPosition()

        invalidate()
    }

    fun rotateRight() {

        rotation = (rotation + 90) % 360

        offsetX = 0f
        offsetY = 0f

        limitPosition()

        invalidate()
    }

    fun flip() {

        flipped = !flipped

        invalidate()
    }

    fun changeBrightness(value: Float) {

        brightness = value

        invalidate()
    }

    fun changeContrast(value: Float) {

        contrast = value

        invalidate()
    }

    fun changeFilter(value: String) {

        filter = value

        invalidate()
    }

    fun reset() {

        zoom = 1f

        offsetX = 0f
        offsetY = 0f

        rotation = 0

        flipped = false

        brightness = 0f

        contrast = 1f

        filter = "Original"

        invalidate()
    }

    fun saveSettings(): Bundle {

        val size = crop.width().coerceAtLeast(1f)

        return Bundle().apply {

            putFloat("zoom", zoom)

            putFloat("x", offsetX / size)

            putFloat("y", offsetY / size)

            putInt("rotation", rotation)

            putBoolean("flipped", flipped)

            putFloat("brightness", brightness)

            putFloat("contrast", contrast)

            putString("filter", filter)
        }
    }

    fun restoreSettings(settings: Bundle) {

        zoom = settings.getFloat("zoom", 1f)

        offsetX =
            settings.getFloat("x") * crop.width()

        offsetY =
            settings.getFloat("y") * crop.width()

        rotation = settings.getInt("rotation")

        flipped = settings.getBoolean("flipped")

        brightness = settings.getFloat("brightness")

        contrast = settings.getFloat("contrast", 1f)

        filter = settings.getString(
            "filter",
            "Original"
        )

        limitPosition()

        invalidate()
    }

    fun cropPhoto(): Bitmap? {

        val bitmap = photo ?: return null

        if (crop.width() <= 0f) return null

        val size = 512

        val result = Bitmap.createBitmap(
            size,
            size,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(result)

        canvas.drawColor(Color.WHITE)

        val scale =
            size.toFloat() / crop.width()

        canvas.scale(scale, scale)

        canvas.translate(
            -crop.left,
            -crop.top
        )

        updateFilter()

        canvas.drawBitmap(
            bitmap,
            photoMatrix(),
            paint
        )

        return result
    }
}