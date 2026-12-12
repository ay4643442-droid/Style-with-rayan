package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ImageStorageHelper {
  const val DRAWABLE_PREFIX = "drawable://"

  const val DRAWABLE_HERO = "${DRAWABLE_PREFIX}img_hero_atelier"
  const val DRAWABLE_TRENCH = "${DRAWABLE_PREFIX}img_product_trench"
  const val DRAWABLE_BLAZER = "${DRAWABLE_PREFIX}img_product_blazer"
  const val DRAWABLE_SILK_DRESS = "${DRAWABLE_PREFIX}img_product_silk_dress"

  fun resolveDrawableRes(source: String): Int? {
    return when (source) {
      DRAWABLE_HERO -> R.drawable.img_hero_atelier_1797085509645
      DRAWABLE_TRENCH -> R.drawable.img_product_trench_1797085510246
      DRAWABLE_BLAZER -> R.drawable.img_product_blazer_1797085509302
      DRAWABLE_SILK_DRESS -> R.drawable.img_product_silk_dress_1797085509822
      else -> null
    }
  }

  suspend fun persistPickedImages(context: Context, uris: List<Uri>): List<String> =
    withContext(Dispatchers.IO) {
      val imageDir = File(context.filesDir, "product_images").apply { mkdirs() }
      uris.mapNotNull { uri -> copyAndOptimizeImage(context, uri, imageDir) }
    }

  private fun copyAndOptimizeImage(context: Context, uri: Uri, targetDir: File): String? {
    return try {
      val resolver = context.contentResolver
      val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      resolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOptions)
      }

      val maxDimension = 1400
      var sampleSize = 1
      val rawWidth = boundsOptions.outWidth
      val rawHeight = boundsOptions.outHeight
      if (rawWidth > maxDimension || rawHeight > maxDimension) {
        while ((rawWidth / sampleSize) > maxDimension || (rawHeight / sampleSize) > maxDimension) {
          sampleSize *= 2
        }
      }

      val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decodedBitmap =
        resolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

      val rotatedBitmap = applyExifOrientationIfNeeded(context, uri, decodedBitmap)
      val outFile = File(targetDir, "swr_${UUID.randomUUID()}.jpg")
      FileOutputStream(outFile).use { fos ->
        rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
      }
      if (rotatedBitmap !== decodedBitmap) {
        decodedBitmap.recycle()
      }
      rotatedBitmap.recycle()
      outFile.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  private fun applyExifOrientationIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
    return try {
      val orientation =
        context.contentResolver.openInputStream(uri)?.use { stream ->
          ExifInterface(stream)
            .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL

      val degrees =
        when (orientation) {
          ExifInterface.ORIENTATION_ROTATE_90 -> 90f
          ExifInterface.ORIENTATION_ROTATE_180 -> 180f
          ExifInterface.ORIENTATION_ROTATE_270 -> 270f
          else -> 0f
        }
      if (degrees == 0f) {
        bitmap
      } else {
        val matrix = Matrix().apply { postRotate(degrees) }
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
      }
    } catch (_: Exception) {
      bitmap
    }
  }

  fun deleteLocalFileIfUnused(path: String, stillReferencedPaths: Set<String>) {
    if (path.startsWith(DRAWABLE_PREFIX)) return
    if (path in stillReferencedPaths) return
    try {
      val file = File(path)
      if (file.exists() && file.parentFile?.name == "product_images") {
        file.delete()
      }
    } catch (_: Exception) {
      // Ignore file cleanup errors
    }
  }
}
