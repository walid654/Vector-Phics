package com.example.image

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.media.ExifInterface
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class PhotoFilterPreset(
  val id: String,
  val label: String,
  val tempDelta: Float = 0f,
  val contrastDelta: Float = 0f,
  val saturationDelta: Float = 0f,
  val brightnessDelta: Float = 0f,
  val tintDelta: Float = 0f,
  val isMono: Boolean = false,
) {
  NONE("none", "Original"),
  VIVID("vivid", "Vivid", contrastDelta = 18f, saturationDelta = 34f, brightnessDelta = 6f),
  WARM_GOLD("warm_gold", "Warm", tempDelta = 28f, saturationDelta = 12f, brightnessDelta = 6f),
  COOL_CRISP("cool_crisp", "Cool", tempDelta = -26f, contrastDelta = 12f, saturationDelta = 8f),
  CINEMATIC("cinematic", "Cinema", tempDelta = -10f, contrastDelta = 24f, saturationDelta = -16f, brightnessDelta = -6f),
  SOFT_PASTEL("pastel", "Pastel", contrastDelta = -14f, saturationDelta = -10f, brightnessDelta = 16f),
  MONOCHROME("mono", "B&W", contrastDelta = 22f, isMono = true),
  FILM("film", "Film", tempDelta = 14f, tintDelta = 10f, contrastDelta = -8f, saturationDelta = -18f),
}

enum class CropAspectPreset(val label: String, val ratio: Float?) {
  ORIGINAL("Original", null),
  SQUARE("1:1", 1f),
  PORTRAIT_4_5("4:5", 4f / 5f),
  PORTRAIT_3_4("3:4", 3f / 4f),
  WIDE_16_9("16:9", 16f / 9f),
  STORY_9_16("9:16", 9f / 16f),
}

data class PhotoAdjustState(
  val temperature: Float = 0f, // -100..100
  val tint: Float = 0f,        // -100..100
  val brightness: Float = 0f,  // -100..100
  val contrast: Float = 0f,    // -100..100
  val highlights: Float = 0f,  // -100..100
  val shadows: Float = 0f,     // -100..100
  val saturation: Float = 0f,  // -100..100
  val sharpness: Float = 0f,   // 0..100
  val vignette: Float = 0f,    // 0..100
  val rotationQuarter: Int = 0, // 0, 1, 2, 3
  val flipHorizontal: Boolean = false,
  val flipVertical: Boolean = false,
  val cropPreset: CropAspectPreset = CropAspectPreset.ORIGINAL,
  val filterPreset: PhotoFilterPreset = PhotoFilterPreset.NONE,
) {
  val hasAnyEdit: Boolean
    get() =
      temperature != 0f ||
        tint != 0f ||
        brightness != 0f ||
        contrast != 0f ||
        highlights != 0f ||
        shadows != 0f ||
        saturation != 0f ||
        sharpness > 0f ||
        vignette > 0f ||
        rotationQuarter % 4 != 0 ||
        flipHorizontal ||
        flipVertical ||
        cropPreset != CropAspectPreset.ORIGINAL ||
        filterPreset != PhotoFilterPreset.NONE
}

object PhotoEditEngine {
  private const val MAX_IMPORT_DIM = 2048

  fun importUriToAppFile(context: Context, uri: Uri, subDir: String = "imports"): String? {
    return try {
      val dir = File(context.filesDir, subDir).apply { mkdirs() }
      val rawTemp = File(dir, "tmp_${UUID.randomUUID()}.bin")
      context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(rawTemp).use { out -> input.copyTo(out) }
      } ?: return null

      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(rawTemp.absolutePath, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        rawTemp.delete()
        return null
      }

      var sample = 1
      while (max(bounds.outWidth / sample, bounds.outHeight / sample) > MAX_IMPORT_DIM) {
        sample *= 2
      }
      val decoded =
        BitmapFactory.decodeFile(
          rawTemp.absolutePath,
          BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
          },
        )
      if (decoded == null) {
        rawTemp.delete()
        return null
      }

      val oriented = applyExifOrientation(decoded, rawTemp)
      rawTemp.delete()

      val hasAlpha = oriented.hasAlpha()
      val ext = if (hasAlpha) "png" else "jpg"
      val outFile = File(dir, "photo_${UUID.randomUUID()}.$ext")
      FileOutputStream(outFile).use { out ->
        if (hasAlpha) {
          oriented.compress(Bitmap.CompressFormat.PNG, 96, out)
        } else {
          oriented.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }
      }
      if (oriented !== decoded) decoded.recycle()
      oriented.recycle()
      outFile.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  fun readImageDimensions(filePath: String): Pair<Int, Int>? {
    return try {
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(filePath, opts)
      if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
    } catch (_: Exception) {
      null
    }
  }

  fun listRecentPhotos(context: Context, limit: Int = 24): List<String> {
    val folders = listOf("ai_studio", "imports", "photo_edits", "cutouts", "enhanced")
    return folders
      .flatMap { name -> File(context.filesDir, name).listFiles()?.toList().orEmpty() }
      .filter { it.isFile && (it.extension.equals("png", true) || it.extension.equals("jpg", true) || it.extension.equals("jpeg", true) || it.extension.equals("webp", true)) }
      .sortedByDescending { it.lastModified() }
      .take(limit)
      .map { it.absolutePath }
  }

  fun buildAndroidColorMatrix(adjust: PhotoAdjustState): ColorMatrix {
    val cm = ColorMatrix()

    // Base Monochrome or Saturation
    val totalSat =
      if (adjust.filterPreset.isMono) 0f
      else (1f + (adjust.saturation + adjust.filterPreset.saturationDelta) / 100f).coerceIn(0f, 2.2f)
    val satMatrix = ColorMatrix().apply { setSaturation(totalSat) }
    cm.postConcat(satMatrix)

    // Brightness + Highlights + Shadows + Contrast
    val combinedBright =
      (adjust.brightness + adjust.filterPreset.brightnessDelta) * 1.15f +
        adjust.highlights * 0.45f +
        adjust.shadows * 0.55f
    val combinedContrast =
      (1f + (adjust.contrast + adjust.filterPreset.contrastDelta) / 100f + (adjust.highlights - adjust.shadows) * 0.002f)
        .coerceIn(0.35f, 2.2f)
    val cTranslate = (1f - combinedContrast) * 128f + combinedBright

    // Warm/Cool temperature & Green/Magenta tint
    val temp = (adjust.temperature + adjust.filterPreset.tempDelta).coerceIn(-120f, 120f)
    val tint = (adjust.tint + adjust.filterPreset.tintDelta).coerceIn(-120f, 120f)
    val rScale = combinedContrast * (1f + temp * 0.0022f + tint * 0.0010f)
    val gScale = combinedContrast * (1f - tint * 0.0018f)
    val bScale = combinedContrast * (1f - temp * 0.0022f + tint * 0.0010f)

    val toneArray =
      floatArrayOf(
        rScale, 0f, 0f, 0f, cTranslate + temp * 0.25f,
        0f, gScale, 0f, 0f, cTranslate - tint * 0.18f,
        0f, 0f, bScale, 0f, cTranslate - temp * 0.25f,
        0f, 0f, 0f, 1f, 0f,
      )
    cm.postConcat(ColorMatrix(toneArray))
    return cm
  }

  suspend fun renderEditedPhoto(
    context: Context,
    sourcePath: String,
    adjust: PhotoAdjustState,
  ): Result<String> =
    withContext(Dispatchers.Default) {
      var decoded: Bitmap? = null
      var transformed: Bitmap? = null
      var cropped: Bitmap? = null
      var finalBmp: Bitmap? = null
      try {
        val srcFile = File(sourcePath)
        if (!srcFile.exists()) {
          return@withContext Result.failure(IllegalArgumentException("Source image missing"))
        }

        decoded =
          BitmapFactory.decodeFile(srcFile.absolutePath)
            ?: return@withContext Result.failure(IllegalStateException("Could not decode photo"))

        val m = Matrix()
        val rotDeg = (adjust.rotationQuarter % 4) * 90f
        if (rotDeg != 0f) m.postRotate(rotDeg)
        if (adjust.flipHorizontal || adjust.flipVertical) {
          m.postScale(if (adjust.flipHorizontal) -1f else 1f, if (adjust.flipVertical) -1f else 1f)
        }
        transformed =
          if (!m.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true)
          } else {
            decoded
          }

        val targetRatio = adjust.cropPreset.ratio
        cropped =
          if (targetRatio != null) {
            val w = transformed.width
            val h = transformed.height
            val curRatio = w.toFloat() / h.toFloat()
            if (curRatio > targetRatio) {
              val newW = (h * targetRatio).roundToInt().coerceIn(2, w)
              val left = ((w - newW) / 2).coerceAtLeast(0)
              Bitmap.createBitmap(transformed, left, 0, newW, h)
            } else {
              val newH = (w / targetRatio).roundToInt().coerceIn(2, h)
              val top = ((h - newH) / 2).coerceAtLeast(0)
              Bitmap.createBitmap(transformed, 0, top, w, newH)
            }
          } else {
            transformed
          }

        val outW = cropped.width
        val outH = cropped.height
        val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint =
          Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(buildAndroidColorMatrix(adjust))
          }
        canvas.drawBitmap(cropped, 0f, 0f, paint)

        if (adjust.sharpness > 2f) {
          applySharpenInPlace(output, (adjust.sharpness / 100f) * 0.85f)
        }

        if (adjust.vignette > 1f) {
          val vigAlpha = ((adjust.vignette / 100f) * 190).roundToInt().coerceIn(0, 210)
          val radius = max(outW, outH) * 0.72f
          val vigPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
              shader =
                RadialGradient(
                  outW / 2f,
                  outH / 2f,
                  radius,
                  intArrayOf(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.argb((vigAlpha * 0.35f).toInt(), 0, 0, 0),
                    android.graphics.Color.argb(vigAlpha, 0, 0, 0),
                  ),
                  floatArrayOf(0.45f, 0.76f, 1.0f),
                  Shader.TileMode.CLAMP,
                )
            }
          canvas.drawRect(RectF(0f, 0f, outW.toFloat(), outH.toFloat()), vigPaint)
        }

        finalBmp = output
        val dir = File(context.filesDir, "photo_edits").apply { mkdirs() }
        val preserveAlpha = cropped.hasAlpha()
        val ext = if (preserveAlpha) "png" else "jpg"
        val outFile = File(dir, "edit_${UUID.randomUUID()}.$ext")
        FileOutputStream(outFile).use { fos ->
          if (preserveAlpha) {
            output.compress(Bitmap.CompressFormat.PNG, 96, fos)
          } else {
            output.compress(Bitmap.CompressFormat.JPEG, 94, fos)
          }
        }
        Result.success(outFile.absolutePath)
      } catch (e: Exception) {
        Result.failure(e)
      } finally {
        finalBmp?.recycle()
        if (cropped != null && cropped !== transformed && cropped !== decoded) cropped.recycle()
        if (transformed != null && transformed !== decoded) transformed.recycle()
        decoded?.recycle()
      }
    }

  suspend fun savePhotoToDeviceGallery(
    context: Context,
    filePath: String,
    displayName: String = "VectorPhics_${System.currentTimeMillis()}",
  ): Result<Uri> =
    withContext(Dispatchers.IO) {
      try {
        val isJpg = filePath.endsWith(".jpg", true) || filePath.endsWith(".jpeg", true)
        val ext = if (isJpg) "jpg" else "png"
        val mime = if (isJpg) "image/jpeg" else "image/png"
        val finalName =
          if (displayName.endsWith(".png", true) || displayName.endsWith(".jpg", true) || displayName.endsWith(".jpeg", true)) {
            displayName
          } else {
            "$displayName.$ext"
          }
        val resolver = context.contentResolver
        val values =
          ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, finalName)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/VectorPhics")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
          }
        val uri =
          resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext Result.failure(IllegalStateException("Could not create MediaStore record"))
        resolver.openOutputStream(uri)?.use { out ->
          FileInputStream(File(filePath)).use { input -> input.copyTo(out) }
        }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        Result.success(uri)
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  private fun applySharpenInPlace(bmp: Bitmap, strength: Float) {
    if (strength <= 0.01f) return
    val w = bmp.width
    val h = bmp.height
    if (w < 3 || h < 3) return
    val src = IntArray(w * h)
    val dst = IntArray(w * h)
    bmp.getPixels(src, 0, w, 0, 0, w, h)
    System.arraycopy(src, 0, dst, 0, src.size)
    for (y in 1 until h - 1) {
      val rowOff = y * w
      for (x in 1 until w - 1) {
        val c = src[rowOff + x]
        val a = c ushr 24
        if (a < 8) continue
        val l = src[rowOff + x - 1]
        val r = src[rowOff + x + 1]
        val u = src[rowOff - w + x]
        val d = src[rowOff + w + x]

        val cr = (c shr 16) and 0xFF
        val cg = (c shr 8) and 0xFF
        val cb = c and 0xFF

        val avgR = (((l shr 16) and 0xFF) + ((r shr 16) and 0xFF) + ((u shr 16) and 0xFF) + ((d shr 16) and 0xFF)) * 0.25f
        val avgG = (((l shr 8) and 0xFF) + ((r shr 8) and 0xFF) + ((u shr 8) and 0xFF) + ((d shr 8) and 0xFF)) * 0.25f
        val avgB = ((l and 0xFF) + (r and 0xFF) + (u and 0xFF) + (d and 0xFF)) * 0.25f

        val nr = (cr + (cr - avgR) * strength).roundToInt().coerceIn(0, 255)
        val ng = (cg + (cg - avgG) * strength).roundToInt().coerceIn(0, 255)
        val nb = (cb + (cb - avgB) * strength).roundToInt().coerceIn(0, 255)
        dst[rowOff + x] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
      }
    }
    bmp.setPixels(dst, 0, w, 0, 0, w, h)
  }

  private fun applyExifOrientation(bitmap: Bitmap, file: File): Bitmap {
    return try {
      val exif = ExifInterface(file.absolutePath)
      val orient = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
      val m = Matrix()
      when (orient) {
        ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
        else -> return bitmap
      }
      Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
    } catch (_: Exception) {
      bitmap
    }
  }
}
