package com.example.studybuddy

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.drawable.GradientDrawable
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.util.AtomicFile
import android.widget.ImageView
import org.json.JSONObject
import java.io.File

object ProfileHelper {

    private const val fileName =
        "profile_picture.jpg"

    private const val originalName =
        "profile_original.jpg"

    fun hasPhoto(context: Context): Boolean {

        return File(
            context.filesDir,
            fileName
        ).exists()
    }

    fun loadPhoto(
        context: Context,
        uri: Uri
    ): Bitmap? {

        return try {

            val options = BitmapFactory.Options()

            options.inJustDecodeBounds = true

            context.contentResolver
                .openInputStream(uri)?.use {

                    BitmapFactory.decodeStream(
                        it,
                        null,
                        options
                    )
                }

            if (
                options.outWidth <= 0 ||
                options.outHeight <= 0
            ) {
                return null
            }

            var sample = 1

            while (
                options.outWidth / sample > 2048 ||
                options.outHeight / sample > 2048
            ) {

                sample *= 2
            }

            options.inJustDecodeBounds = false

            options.inSampleSize = sample

            val bitmap = context.contentResolver
                .openInputStream(uri)?.use {

                    BitmapFactory.decodeStream(
                        it,
                        null,
                        options
                    )
                } ?: return null

            val orientation = try {

                context.contentResolver
                    .openInputStream(uri)?.use {

                        ExifInterface(it).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )

                    } ?: ExifInterface.ORIENTATION_NORMAL

            } catch (e: Exception) {

                ExifInterface.ORIENTATION_NORMAL
            }

            val matrix = Matrix()

            when (orientation) {

                ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                    matrix.setScale(-1f, 1f)

                ExifInterface.ORIENTATION_ROTATE_180 ->
                    matrix.setRotate(180f)

                ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                    matrix.setScale(1f, -1f)

                ExifInterface.ORIENTATION_TRANSPOSE -> {

                    matrix.setRotate(90f)

                    matrix.postScale(-1f, 1f)
                }

                ExifInterface.ORIENTATION_ROTATE_90 ->
                    matrix.setRotate(90f)

                ExifInterface.ORIENTATION_TRANSVERSE -> {

                    matrix.setRotate(-90f)

                    matrix.postScale(-1f, 1f)
                }

                ExifInterface.ORIENTATION_ROTATE_270 ->
                    matrix.setRotate(270f)
            }

            if (matrix.isIdentity) {

                bitmap

            } else {

                val rotated = Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true
                )

                if (rotated != bitmap) {
                    bitmap.recycle()
                }

                rotated
            }

        } catch (e: Exception) {

            null
        }
    }

    fun loadOriginal(context: Context): Bitmap? {

        val original = File(
            context.filesDir,
            originalName
        )

        val edited = File(
            context.filesDir,
            fileName
        )

        val source = if (original.exists()) {
            original
        } else {
            edited
        }

        if (!source.exists()) return null

        return BitmapFactory.decodeFile(
            source.absolutePath
        )
    }

    private fun writePhoto(
        file: File,
        bitmap: Bitmap
    ): Boolean {

        val atomic = AtomicFile(file)

        return try {

            val stream = atomic.startWrite()

            try {

                val success = bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    95,
                    stream
                )

                if (success) {

                    atomic.finishWrite(stream)

                    true

                } else {

                    atomic.failWrite(stream)

                    false
                }

            } catch (e: Exception) {

                atomic.failWrite(stream)

                false
            }

        } catch (e: Exception) {

            false
        }
    }

    fun saveEdited(
        context: Context,
        original: Bitmap,
        edited: Bitmap,
        settings: Bundle,
        newPhoto: Boolean
    ): Boolean {

        val originalFile = File(
            context.filesDir,
            originalName
        )

        if (newPhoto || !originalFile.exists()) {

            if (!writePhoto(originalFile, original)) {

                return false
            }
        }

        val editedFile = File(
            context.filesDir,
            fileName
        )

        if (!writePhoto(editedFile, edited)) {

            return false
        }

        val data = JSONObject()

        data.put(
            "zoom",
            settings.getFloat("zoom", 1f).toDouble()
        )

        data.put(
            "x",
            settings.getFloat("x").toDouble()
        )

        data.put(
            "y",
            settings.getFloat("y").toDouble()
        )

        data.put(
            "rotation",
            settings.getInt("rotation")
        )

        data.put(
            "flipped",
            settings.getBoolean("flipped")
        )

        data.put(
            "brightness",
            settings.getFloat("brightness").toDouble()
        )

        data.put(
            "contrast",
            settings.getFloat("contrast", 1f).toDouble()
        )

        data.put(
            "filter",
            settings.getString("filter", "Original")
        )

        StorageHelper(context).prefs.edit()

            .putString(
                "profileEditorSettings",
                data.toString()
            )

            .apply()

        return true
    }

    fun loadSettings(context: Context): Bundle? {

        val originalFile = File(
            context.filesDir,
            originalName
        )

        if (!originalFile.exists()) return null

        val text = StorageHelper(context).prefs
            .getString(
                "profileEditorSettings",
                null
            ) ?: return null

        return try {

            val data = JSONObject(text)

            Bundle().apply {

                putFloat(
                    "zoom",
                    data.optDouble("zoom", 1.0).toFloat()
                )

                putFloat(
                    "x",
                    data.optDouble("x", 0.0).toFloat()
                )

                putFloat(
                    "y",
                    data.optDouble("y", 0.0).toFloat()
                )

                putInt(
                    "rotation",
                    data.optInt("rotation")
                )

                putBoolean(
                    "flipped",
                    data.optBoolean("flipped")
                )

                putFloat(
                    "brightness",
                    data.optDouble("brightness", 0.0).toFloat()
                )

                putFloat(
                    "contrast",
                    data.optDouble("contrast", 1.0).toFloat()
                )

                putString(
                    "filter",
                    data.optString("filter", "Original")
                )
            }

        } catch (e: Exception) {

            null
        }
    }

    fun display(
        context: Context,
        image: ImageView
    ) {

        val theme = ThemeHelper(context)

        val background = GradientDrawable()

        background.shape = GradientDrawable.OVAL

        background.setColor(theme.soft)

        image.background = background

        image.clipToOutline = true

        val file = File(
            context.filesDir,
            fileName
        )

        val bitmap = if (file.exists()) {

            BitmapFactory.decodeFile(
                file.absolutePath
            )

        } else {

            null
        }

        if (bitmap != null) {

            image.clearColorFilter()

            image.setPadding(0, 0, 0, 0)

            image.scaleType =
                ImageView.ScaleType.CENTER_CROP

            image.setImageBitmap(bitmap)

        } else {

            image.setImageResource(
                R.drawable.ic_nav_profile
            )

            image.setColorFilter(
                theme.readableAccent
            )

            image.scaleType =
                ImageView.ScaleType.FIT_CENTER

            val padding = (
                    4 * context.resources.displayMetrics.density
                    ).toInt()

            image.setPadding(
                padding,
                padding,
                padding,
                padding
            )
        }

        image.contentDescription = "Profile picture"
    }

    fun remove(context: Context) {

        File(
            context.filesDir,
            fileName
        ).delete()

        File(
            context.filesDir,
            originalName
        ).delete()

        StorageHelper(context).prefs.edit()

            .remove("profileEditorSettings")

            .apply()
    }
}