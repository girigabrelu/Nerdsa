package com.nerpy.dsa.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Fully offline app-private storage for a user's custom profile picture.
 * Copies the selected Photo Picker image into filesDir/avatars/, validates and center-crops
 * it to a square 512x512 PNG, applies EXIF orientation when present, and cleans up on removal.
 */
object AvatarStorage {
    private const val AVATAR_DIR = "avatars"
    private const val AVATAR_FILENAME = "profile_avatar.png"
    private const val TARGET_SIZE_PX = 512
    private const val MAX_DECODE_DIM_PX = 2048

    private fun avatarFile(context: Context): File {
        val dir = File(context.applicationContext.filesDir, AVATAR_DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, AVATAR_FILENAME)
    }

    /**
     * Decodes a preview bitmap from a Photo Picker [uri] without writing it to permanent storage.
     */
    suspend fun decodePreviewBitmap(context: Context, uri: Uri): Result<Bitmap> =
        withContext(Dispatchers.IO) {
            runCatching {
                decodeNormalizedSquareBitmap(context, uri)
            }
        }

    /**
     * Saves a previously validated square bitmap into app-private storage and returns its path.
     */
    suspend fun saveBitmap(context: Context, bitmap: Bitmap): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val outFile = avatarFile(context)
                val scaled = if (bitmap.width == TARGET_SIZE_PX && bitmap.height == TARGET_SIZE_PX) {
                    bitmap
                } else {
                    Bitmap.createScaledBitmap(bitmap, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
                }
                FileOutputStream(outFile).use { fos ->
                    if (!scaled.compress(Bitmap.CompressFormat.PNG, 95, fos)) {
                        error("Failed to save profile image.")
                    }
                }
                outFile.absolutePath
            }
        }

    /**
     * Loads the saved custom avatar bitmap from [path], or returns null if missing or invalid.
     */
    fun loadSavedBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.isFile || file.length() <= 0L) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)
        }.getOrNull()
    }

    /**
     * Deletes any saved custom avatar image inside app-private storage.
     */
    suspend fun clearSavedAvatar(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val file = avatarFile(context)
            if (file.exists()) file.delete()
        }
    }

    private fun decodeNormalizedSquareBitmap(context: Context, uri: Uri): Bitmap {
        val resolver = context.applicationContext.contentResolver

        // 1. Read bounds only
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        } ?: error("Could not open selected image.")

        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) {
            error("Selected file is not a valid image.")
        }

        // 2. Compute safe sample size so large photos never cause OOM
        var sample = 1
        while (maxOf(rawW, rawH) / sample > MAX_DECODE_DIM_PX) {
            sample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: error("Could not decode selected image.")

        // 3. Apply EXIF rotation if available
        val rotation = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        val oriented = if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        // 4. Center-crop to square and scale to 512x512
        val side = minOf(oriented.width, oriented.height)
        val x = (oriented.width - side) / 2
        val y = (oriented.height - side) / 2
        val cropped = Bitmap.createBitmap(oriented, x, y, side, side)
        if (cropped != oriented) oriented.recycle()

        return if (side == TARGET_SIZE_PX) {
            cropped
        } else {
            Bitmap.createScaledBitmap(cropped, TARGET_SIZE_PX, TARGET_SIZE_PX, true).also {
                if (it != cropped) cropped.recycle()
            }
        }
    }
}
