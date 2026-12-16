package com.example.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import com.google.android.gms.common.Feature
import com.google.android.gms.common.api.OptionalModuleApi
import com.google.android.gms.common.moduleinstall.InstallStatusListener
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.android.gms.common.moduleinstall.ModuleInstallStatusUpdate.InstallState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class BackgroundRemovalResult(
  val cutoutFilePath: String,
  val methodUsed: String,
)

object BackgroundRemovalEngine {

  private const val MAX_WORKING_DIMENSION = 1600
  private const val MODULE_CHECK_TIMEOUT_MS = 4_500L
  private const val MLKIT_TIMEOUT_MS = 8_000L

  private val subjectModuleApi =
    OptionalModuleApi { arrayOf(Feature("mlkit.segmentation.subject", 1L)) }

  /**
   * Proactively checks and requests Play Services download of the optional subject-segmentation
   * module without instantiating SubjectSegmentation (which avoids MobileVisionBase preload errors).
   */
  suspend fun prefetchSubjectModel(context: Context) {
    withContext(Dispatchers.IO) {
      try {
        val client = ModuleInstall.getClient(context.applicationContext)
        val available =
          withTimeoutOrNull(2_000L) {
            suspendCancellableCoroutine<Boolean> { cont ->
              client
                .areModulesAvailable(subjectModuleApi)
                .addOnSuccessListener { res ->
                  if (cont.isActive) cont.resume(res.areModulesAvailable())
                }
                .addOnFailureListener {
                  if (cont.isActive) cont.resume(false)
                }
            }
          } ?: false
        if (!available) {
          val req = ModuleInstallRequest.newBuilder().addApi(subjectModuleApi).build()
          client.installModules(req)
        }
      } catch (_: Throwable) {
        // Ignore safely on devices/tests without Play Services
      }
    }
  }

  private suspend fun ensureSubjectModuleReady(context: Context): Boolean {
    return withTimeoutOrNull(MODULE_CHECK_TIMEOUT_MS) {
      try {
        val client = ModuleInstall.getClient(context.applicationContext)
        val alreadyAvailable =
          suspendCancellableCoroutine<Boolean> { cont ->
            client
              .areModulesAvailable(subjectModuleApi)
              .addOnSuccessListener { res ->
                if (cont.isActive) cont.resume(res.areModulesAvailable())
              }
              .addOnFailureListener {
                if (cont.isActive) cont.resume(false)
              }
          }
        if (alreadyAvailable) return@withTimeoutOrNull true

        suspendCancellableCoroutine<Boolean> { cont ->
          lateinit var listener: InstallStatusListener
          listener = InstallStatusListener { update ->
            when (update.installState) {
              InstallState.STATE_COMPLETED -> {
                client.unregisterListener(listener)
                if (cont.isActive) cont.resume(true)
              }
              InstallState.STATE_FAILED,
              InstallState.STATE_CANCELED -> {
                client.unregisterListener(listener)
                if (cont.isActive) cont.resume(false)
              }
            }
          }
          cont.invokeOnCancellation {
            try {
              client.unregisterListener(listener)
            } catch (_: Throwable) {}
          }
          val req =
            ModuleInstallRequest.newBuilder()
              .addApi(subjectModuleApi)
              .setListener(listener)
              .build()
          client
            .installModules(req)
            .addOnSuccessListener { resp ->
              if (resp.areModulesAlreadyInstalled()) {
                try {
                  client.unregisterListener(listener)
                } catch (_: Throwable) {}
                if (cont.isActive) cont.resume(true)
              }
            }
            .addOnFailureListener {
              try {
                client.unregisterListener(listener)
              } catch (_: Throwable) {}
              if (cont.isActive) cont.resume(false)
            }
        }
      } catch (_: Throwable) {
        false
      }
    } ?: false
  }

  suspend fun removeBackground(
    context: Context,
    sourceImagePath: String,
  ): Result<BackgroundRemovalResult> =
    withContext(Dispatchers.Default) {
      var workingBmp: Bitmap? = null
      var resultBmp: Bitmap? = null
      try {
        val srcFile = File(sourceImagePath)
        if (!srcFile.exists()) {
          return@withContext Result.failure(IllegalArgumentException("Image file not found"))
        }

        workingBmp = decodeOrientedBitmap(srcFile, MAX_WORKING_DIMENSION)
          ?: return@withContext Result.failure(IllegalStateException("Could not decode image"))

        // Tier 1: Google ML Kit Subject Segmentation (only after ModuleInstall confirms readiness)
        val subjectCutout = trySubjectSegmentation(context, workingBmp)
        if (subjectCutout != null) {
          resultBmp = subjectCutout
          val outPath = saveCutoutPng(context, subjectCutout)
          return@withContext Result.success(BackgroundRemovalResult(outPath, "AI Subject Cutout"))
        }

        // Tier 2: Smart Edge-Flood & Gradient-Barrier Isolator (100% offline fallback for products/logos/graphics)
        val algoCutout = isolateForegroundAlgorithmic(workingBmp)
        resultBmp = algoCutout
        val outPath = saveCutoutPng(context, algoCutout)
        Result.success(BackgroundRemovalResult(outPath, "Smart Edge Cutout"))
      } catch (e: Exception) {
        Result.failure(e)
      } finally {
        if (resultBmp != null && resultBmp !== workingBmp) {
          resultBmp.recycle()
        }
        workingBmp?.recycle()
      }
    }

  private suspend fun trySubjectSegmentation(context: Context, source: Bitmap): Bitmap? {
    if (!ensureSubjectModuleReady(context)) {
      return null
    }
    return withTimeoutOrNull(MLKIT_TIMEOUT_MS) {
      val segmenter =
        try {
          val options =
            SubjectSegmenterOptions.Builder()
              .enableForegroundConfidenceMask()
              .build()
          SubjectSegmentation.getClient(options)
        } catch (_: Throwable) {
          return@withTimeoutOrNull null
        }

      try {
        val maskFloats =
          suspendCancellableCoroutine<FloatArray?> { cont ->
            val input = InputImage.fromBitmap(source, 0)
            segmenter
              .process(input)
              .addOnSuccessListener { result ->
                val buf = result.foregroundConfidenceMask
                if (buf == null) {
                  if (cont.isActive) cont.resume(null)
                  return@addOnSuccessListener
                }
                buf.rewind()
                val arr = FloatArray(buf.remaining())
                buf.get(arr)
                if (cont.isActive) cont.resume(arr)
              }
              .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
              }
          } ?: return@withTimeoutOrNull null

        if (maskFloats.size < source.width * source.height) return@withTimeoutOrNull null
        applyConfidenceMaskIfValid(source, maskFloats, source.width, source.height)
      } catch (_: Throwable) {
        null
      } finally {
        try {
          segmenter.close()
        } catch (_: Throwable) {}
      }
    }
  }

  private fun applyConfidenceMaskIfValid(
    source: Bitmap,
    mask: FloatArray,
    maskW: Int,
    maskH: Int,
  ): Bitmap? {
    val w = source.width
    val h = source.height
    var fgCount = 0
    val total = w * h
    val pixels = IntArray(total)
    source.getPixels(pixels, 0, w, 0, 0, w, h)

    for (y in 0 until h) {
      val my = if (maskH == h) y else (y * (maskH - 1f) / max(1, h - 1)).roundToInt().coerceIn(0, maskH - 1)
      val rowOffset = y * w
      val maskRowOffset = my * maskW
      for (x in 0 until w) {
        val mx = if (maskW == w) x else (x * (maskW - 1f) / max(1, w - 1)).roundToInt().coerceIn(0, maskW - 1)
        val conf = mask[maskRowOffset + mx]
        val t = ((conf - 0.30f) / 0.42f).coerceIn(0f, 1f)
        val smooth = t * t * (3f - 2f * t)
        if (smooth > 0.5f) fgCount++

        val argb = pixels[rowOffset + x]
        val origA = (argb ushr 24) and 0xFF
        val finalA = (origA * smooth).roundToInt().coerceIn(0, 255)
        pixels[rowOffset + x] = (finalA shl 24) or (argb and 0x00FFFFFF)
      }
    }

    val fgRatio = fgCount.toFloat() / total.toFloat()
    if (fgRatio < 0.025f || fgRatio > 0.975f) {
      return null
    }

    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
      setPixels(pixels, 0, w, 0, 0, w, h)
    }
  }

  /**
   * Smart offline border-connected flood-fill + edge-gradient barrier + soft alpha feathering.
   * Works cleanly for objects, products, logos, solid/gradient studio backdrops, and Robolectric unit tests.
   */
  fun isolateForegroundAlgorithmic(source: Bitmap): Bitmap {
    val w = source.width
    val h = source.height
    if (w < 4 || h < 4) return source.copy(Bitmap.Config.ARGB_8888, false)

    val maxGrid = 320f
    val scale = min(1f, maxGrid / max(w, h).toFloat())
    val gw = (w * scale).roundToInt().coerceAtLeast(16)
    val gh = (h * scale).roundToInt().coerceAtLeast(16)

    val gridBmp =
      if (gw == w && gh == h) source
      else Bitmap.createScaledBitmap(source, gw, gh, true)
    val gridSize = gw * gh
    val gridPixels = IntArray(gridSize)
    gridBmp.getPixels(gridPixels, 0, gw, 0, 0, gw, gh)
    if (gridBmp !== source) gridBmp.recycle()

    // 1. Precompute symmetric 4-neighbor edge gradient magnitudes across gridPixels
    val grad = FloatArray(gridSize)
    for (y in 0 until gh) {
      val row = y * gw
      val rowUp = max(0, y - 1) * gw
      val rowDown = min(gh - 1, y + 1) * gw
      for (x in 0 until gw) {
        val idx = row + x
        val c = gridPixels[idx]
        val gRight = colorDistance(c, gridPixels[row + min(gw - 1, x + 1)])
        val gLeft = colorDistance(c, gridPixels[row + max(0, x - 1)])
        val gDown = colorDistance(c, gridPixels[rowDown + x])
        val gUp = colorDistance(c, gridPixels[rowUp + x])
        grad[idx] = max(max(gRight, gLeft), max(gDown, gUp))
      }
    }

    // 2. Sample border color clusters (top, bottom, left, right 2px rim)
    val bucketCounts = HashMap<Int, Int>()
    val bucketSumR = HashMap<Int, Long>()
    val bucketSumG = HashMap<Int, Long>()
    val bucketSumB = HashMap<Int, Long>()

    fun recordBorderPixel(argb: Int) {
      val a = (argb ushr 24) and 0xFF
      if (a < 32) return
      val r = (argb ushr 16) and 0xFF
      val g = (argb ushr 8) and 0xFF
      val b = argb and 0xFF
      val key = ((r shr 4) shl 8) or ((g shr 4) shl 4) or (b shr 4)
      bucketCounts[key] = (bucketCounts[key] ?: 0) + 1
      bucketSumR[key] = (bucketSumR[key] ?: 0L) + r
      bucketSumG[key] = (bucketSumG[key] ?: 0L) + g
      bucketSumB[key] = (bucketSumB[key] ?: 0L) + b
    }

    for (x in 0 until gw) {
      recordBorderPixel(gridPixels[x])
      recordBorderPixel(gridPixels[gw + x])
      recordBorderPixel(gridPixels[(gh - 1) * gw + x])
      recordBorderPixel(gridPixels[(gh - 2) * gw + x])
    }
    for (y in 0 until gh) {
      recordBorderPixel(gridPixels[y * gw])
      recordBorderPixel(gridPixels[y * gw + 1])
      recordBorderPixel(gridPixels[y * gw + (gw - 1)])
      recordBorderPixel(gridPixels[y * gw + (gw - 2)])
    }

    val topClusters =
      bucketCounts.entries
        .sortedByDescending { it.value }
        .take(6)
        .map { (key, count) ->
          val r = (bucketSumR[key]!! / count).toInt()
          val g = (bucketSumG[key]!! / count).toInt()
          val b = (bucketSumB[key]!! / count).toInt()
          (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }

    // 3. Multi-source BFS flood-fill from image boundaries
    val isBg = BooleanArray(gridSize)
    val queue = IntArray(gridSize)
    var head = 0
    var tail = 0

    fun enqueueIfBgSeed(idx: Int) {
      if (isBg[idx]) return
      val argb = gridPixels[idx]
      val a = (argb ushr 24) and 0xFF
      val minDist = if (topClusters.isEmpty()) 0f else topClusters.minOf { colorDistance(argb, it) }
      if (a < 32 || minDist <= 46f) {
        isBg[idx] = true
        queue[tail++] = idx
      }
    }

    for (x in 0 until gw) {
      enqueueIfBgSeed(x)
      enqueueIfBgSeed((gh - 1) * gw + x)
    }
    for (y in 0 until gh) {
      enqueueIfBgSeed(y * gw)
      enqueueIfBgSeed(y * gw + (gw - 1))
    }

    val dx = intArrayOf(-1, 1, 0, 0)
    val dy = intArrayOf(0, 0, -1, 1)

    while (head < tail) {
      val cur = queue[head++]
      val cx = cur % gw
      val cy = cur / gw
      val curColor = gridPixels[cur]

      for (dir in 0 until 4) {
        val nx = cx + dx[dir]
        val ny = cy + dy[dir]
        if (nx !in 0 until gw || ny !in 0 until gh) continue
        val nIdx = ny * gw + nx
        if (isBg[nIdx]) continue

        val nColor = gridPixels[nIdx]
        val nAlpha = (nColor ushr 24) and 0xFF
        if (nAlpha < 32) {
          isBg[nIdx] = true
          queue[tail++] = nIdx
          continue
        }

        val stepDist = colorDistance(curColor, nColor)
        val clusterDist =
          if (topClusters.isEmpty()) 999f else topClusters.minOf { colorDistance(nColor, it) }
        val localGrad = grad[nIdx]

        // Allow smooth backdrop gradients while stopping cleanly at foreground subject edges
        val matchesBackground =
          (clusterDist <= 34f && localGrad < 56f) ||
            (stepDist <= 18f && clusterDist <= 58f && localGrad < 38f)

        if (matchesBackground) {
          isBg[nIdx] = true
          queue[tail++] = nIdx
        }
      }
    }

    // 4. Build initial grid alpha and soften ONLY boundary edges for crisp anti-aliasing
    val alphaGrid = FloatArray(gridSize) { i -> if (isBg[i]) 0f else 1f }
    val bgCount = isBg.count { it }
    // Safety fallback if the image had almost no border match (e.g. edge-to-edge texture): keep center oval
    if (bgCount < gridSize * 0.02f || bgCount > gridSize * 0.96f) {
      val cx = gw / 2f
      val cy = gh / 2f
      for (y in 0 until gh) {
        for (x in 0 until gw) {
          val nx = (x - cx) / (gw * 0.44f)
          val ny = (y - cy) / (gh * 0.44f)
          val d = sqrt(nx * nx + ny * ny)
          val t = ((1.06f - d) / 0.18f).coerceIn(0f, 1f)
          alphaGrid[y * gw + x] = t * t * (3f - 2f * t)
        }
      }
    } else {
      val smoothed = alphaGrid.copyOf()
      for (y in 1 until gh - 1) {
        for (x in 1 until gw - 1) {
          val idx = y * gw + x
          val cur = alphaGrid[idx]
          var hasDiff = false
          var sum = 0f
          for (oy in -1..1) {
            for (ox in -1..1) {
              val v = alphaGrid[(y + oy) * gw + (x + ox)]
              if (v != cur) hasDiff = true
              sum += v
            }
          }
          if (hasDiff) {
            smoothed[idx] = (sum / 9f).coerceIn(0f, 1f)
          }
        }
      }
      System.arraycopy(smoothed, 0, alphaGrid, 0, gridSize)
    }

    // 5. Bilinearly apply alphaGrid back onto full-resolution source bitmap
    val fullPixels = IntArray(w * h)
    source.getPixels(fullPixels, 0, w, 0, 0, w, h)

    for (y in 0 until h) {
      val gy = (y.toFloat() / max(1, h - 1)) * (gh - 1)
      val y0 = gy.toInt().coerceIn(0, gh - 1)
      val y1 = min(gh - 1, y0 + 1)
      val fy = gy - y0
      val rowOff = y * w
      for (x in 0 until w) {
        val gx = (x.toFloat() / max(1, w - 1)) * (gw - 1)
        val x0 = gx.toInt().coerceIn(0, gw - 1)
        val x1 = min(gw - 1, x0 + 1)
        val fx = gx - x0

        val a00 = alphaGrid[y0 * gw + x0]
        val a10 = alphaGrid[y0 * gw + x1]
        val a01 = alphaGrid[y1 * gw + x0]
        val a11 = alphaGrid[y1 * gw + x1]
        val top = a00 + (a10 - a00) * fx
        val bot = a01 + (a11 - a01) * fx
        val maskA = (top + (bot - top) * fy).coerceIn(0f, 1f)

        val argb = fullPixels[rowOff + x]
        val origA = (argb ushr 24) and 0xFF
        val outA = (origA * maskA).roundToInt().coerceIn(0, 255)
        fullPixels[rowOff + x] = (outA shl 24) or (argb and 0x00FFFFFF)
      }
    }

    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
      setPixels(fullPixels, 0, w, 0, 0, w, h)
    }
  }

  private fun colorDistance(c1: Int, c2: Int): Float {
    val dr = abs(((c1 ushr 16) and 0xFF) - ((c2 ushr 16) and 0xFF)).toFloat()
    val dg = abs(((c1 ushr 8) and 0xFF) - ((c2 ushr 8) and 0xFF)).toFloat()
    val db = abs((c1 and 0xFF) - (c2 and 0xFF)).toFloat()
    return sqrt(0.30f * dr * dr + 0.59f * dg * dg + 0.11f * db * db)
  }

  private fun saveCutoutPng(context: Context, bitmap: Bitmap): String {
    val dir = File(context.filesDir, "cutouts").apply { mkdirs() }
    val outFile = File(dir, "cutout_${System.currentTimeMillis()}.png")
    FileOutputStream(outFile).use { out ->
      bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    return outFile.absolutePath
  }

  private fun decodeOrientedBitmap(file: File, maxDim: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
      sample *= 2
    }

    val opts =
      BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
    val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null

    val rotationDeg =
      try {
        val exif = ExifInterface(file.absolutePath)
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
          ExifInterface.ORIENTATION_ROTATE_90 -> 90f
          ExifInterface.ORIENTATION_ROTATE_180 -> 180f
          ExifInterface.ORIENTATION_ROTATE_270 -> 270f
          else -> 0f
        }
      } catch (_: Exception) {
        0f
      }

    val oriented =
      if (rotationDeg != 0f) {
        val matrix = Matrix().apply { postRotate(rotationDeg) }
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
          if (it !== decoded) decoded.recycle()
        }
      } else {
        decoded
      }

    return if (oriented.config == Bitmap.Config.ARGB_8888) {
      oriented
    } else {
      oriented.copy(Bitmap.Config.ARGB_8888, false).also { oriented.recycle() }
    }
  }
}
