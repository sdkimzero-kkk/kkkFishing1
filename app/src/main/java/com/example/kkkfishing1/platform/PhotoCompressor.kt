package com.example.kkkfishing1.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

class PhotoCompressor(
    private val context: Context
) {
    private val appContext = context.applicationContext

    /**
     * Resizes image to <= 1,600px on its longest edge, fixes orientation,
     * and re-encodes as JPEG (<= 2MB). Re-encoding strips all EXIF GPS metadata
     * so exact private fishing spot coordinates are never uploaded.
     */
    suspend fun compressToJpegBytes(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        val resolver = appContext.contentResolver
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: return@withContext null

        val rawWidth = boundsOptions.outWidth
        val rawHeight = boundsOptions.outHeight
        if (rawWidth <= 0 || rawHeight <= 0) return@withContext null

        var sampleSize = 1
        while (max(rawWidth / sampleSize, rawHeight / sampleSize) > MAX_EDGE_PX * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return@withContext null

        val orientation = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val oriented = applyOrientationAndScale(decoded, orientation)
        if (oriented !== decoded) {
            decoded.recycle()
        }

        try {
            var quality = INITIAL_QUALITY
            val output = ByteArrayOutputStream()
            while (quality >= MIN_QUALITY) {
                output.reset()
                oriented.compress(Bitmap.CompressFormat.JPEG, quality, output)
                if (output.size() <= MAX_BYTES) {
                    return@withContext output.toByteArray()
                }
                quality -= 10
            }
            output.toByteArray().takeIf { it.isNotEmpty() && it.size <= MAX_BYTES }
        } finally {
            oriented.recycle()
        }
    }

    private fun applyOrientationAndScale(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        val longest = max(bitmap.width, bitmap.height)
        if (longest > MAX_EDGE_PX) {
            val scale = MAX_EDGE_PX.toFloat() / longest.toFloat()
            matrix.postScale(scale, scale)
        }
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        }
        return if (matrix.isIdentity) {
            bitmap
        } else {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
    }

    companion object {
        private const val MAX_EDGE_PX = 1600
        private const val MAX_BYTES = 2 * 1024 * 1024
        private const val INITIAL_QUALITY = 82
        private const val MIN_QUALITY = 42
    }
}
