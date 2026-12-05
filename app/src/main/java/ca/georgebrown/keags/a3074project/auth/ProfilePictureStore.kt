package ca.georgebrown.keags.a3074project.auth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

/** Copies picked images into app storage as small square-ish JPEGs, one per user. */
class ProfilePictureStore(context: Context) {
    private val resolver = context.applicationContext.contentResolver
    private val dir = File(context.applicationContext.filesDir, "profile_pictures")

    /** Saves [image] for [userId] and returns the new file. The name changes on every save. */
    suspend fun save(userId: String, image: Uri): File = withContext(Dispatchers.IO) {
        // ImageDecoder applies EXIF rotation, so photos come out the right way up.
        val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, image)) { decoder, info, _ ->
            val scale = MAX_SIZE_PX.toFloat() / max(info.size.width, info.size.height)
            if (scale < 1f) {
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1),
                )
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }

        dir.mkdirs()
        val file = File(dir, "$userId-${System.currentTimeMillis()}.jpg")
        val temp = File(dir, "${file.name}.tmp")
        temp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        bitmap.recycle()
        check(temp.renameTo(file)) { "Could not save the profile picture" }
        file
    }

    suspend fun delete(path: String?) {
        if (path == null) return
        withContext(Dispatchers.IO) {
            File(path).takeIf { it.parentFile == dir }?.delete()
        }
    }

    private companion object {
        const val MAX_SIZE_PX = 512
        const val JPEG_QUALITY = 85
    }
}
