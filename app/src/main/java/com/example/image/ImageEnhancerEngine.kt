package com.example.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class EnhancePreset(
  val label: String,
  val denoiseStrength: Float,
  val sharpenAmount: Float,
  val clarityAmount: Float,
  val contrastBoost: Float,
  val vibranceBoost: Float,
) {
  PORTRAIT("Natural Face", 0.28f, 0.95f, 0.34f, 0.16f, 0.10f),
  BALANCED("Pro Clarity", 0.18f, 1.28f, 0.50f, 0.24f, 0.14f),
  CRISP("Ultra Sharp", 0.08f, 1.68f, 0.64f, 0.30f, 0.17f),
}

data class ImageEnhanceResult(
  val enhancedFilePath: String,
  val inputWidth: Int,
  val inputHeight: Int,
  val outputWidth: Int,
  val outputHeight: Int,
  val appliedScale: Int,
  val preset: EnhancePreset,
)

object ImageEnhancerEngine {

  private const val MAX_OUTPUT_DIMENSION = 4096
  private const val MAX_INPUT_DECODE_DIMENSION = 2048

  suspend fun enhanceImage(
    context: Context,
    sourceImagePath: String,
    scaleFactor: Int,
    preset: EnhancePreset = EnhancePreset.BALANCED,
  ): Result<ImageEnhanceResult> =
    withContext(Dispatchers.Default) {
      val clampedScale = scaleFactor.coerceIn(1, 4)
      var workingBmp: Bitmap? = null
      var enhancedBmp: Bitmap? = null
      try {
        val srcFile = File(sourceImagePath)
        if (!srcFile.exists()) {
          return@withContext Result.failure(IllegalArgumentException("Image file not found"))
        }

        workingBmp =
          decodeOrientedBitmap(srcFile, MAX_INPUT_DECODE_DIMENSION)
            ?: return@withContext Result.failure(IllegalStateException("Could not decode image"))

        val inW = workingBmp.width.coerceAtLeast(1)
        val inH = workingBmp.height.coerceAtLeast(1)
        val srcPixels = IntArray(inW * inH)
        workingBmp.getPixels(srcPixels, 0, inW, 0, 0, inW, inH)
        // Free native source bitmap immediately before upscaling to maximize free heap
        workingBmp.recycle()
        workingBmp = null

        enhancedBmp = enhancePixelsToBitmap(srcPixels, inW, inH, clampedScale, preset)

        val outPath = saveEnhancedPng(context, enhancedBmp, clampedScale)
        Result.success(
          ImageEnhanceResult(
            enhancedFilePath = outPath,
            inputWidth = inW,
            inputHeight = inH,
            outputWidth = enhancedBmp.width,
            outputHeight = enhancedBmp.height,
            appliedScale = clampedScale,
            preset = preset,
          )
        )
      } catch (oom: OutOfMemoryError) {
        System.gc()
        Result.failure(
          RuntimeException("Image is too large for device memory at ${clampedScale}×. Try 2× scale or resize first.", oom)
        )
      } catch (e: Exception) {
        Result.failure(e)
      } finally {
        enhancedBmp?.recycle()
        workingBmp?.recycle()
      }
    }

  /**
   * 5-Stage Identity-Preserving Super-Resolution & Studio Clarity Engine (up to 4x),
   * engineered with streaming rolling-row buffers to keep peak heap RAM minimal on mobile devices:
   * 1. Chroma-only color blotch cleanup (100% of luminance facial/texture detail untouched)
   * 2. Streaming 6-tap Lanczos-3 upscaling with anti-ringing clamping (zero full-frame temp float arrays)
   * 3. Iterative Back-Projection (IBP) residual edge recovery directly against source pixels
   * 4. In-place dual-band luminance deconvolution (fine micro-detail + medium local clarity)
   * 5. In-place YCbCr dynamic-range shadow/highlight recovery + skin-safe vibrance
   */
  fun enhanceBitmapAlgorithmic(
    source: Bitmap,
    scaleFactor: Int,
    preset: EnhancePreset = EnhancePreset.BALANCED,
  ): Bitmap {
    val scale = scaleFactor.coerceIn(1, 4)
    val inW = source.width.coerceAtLeast(1)
    val inH = source.height.coerceAtLeast(1)

    val srcPixels = IntArray(inW * inH)
    source.getPixels(srcPixels, 0, inW, 0, 0, inW, inH)

    return enhancePixelsToBitmap(srcPixels, inW, inH, scale, preset)
  }

  private fun enhancePixelsToBitmap(
    srcPixels: IntArray,
    inW: Int,
    inH: Int,
    scale: Int,
    preset: EnhancePreset,
  ): Bitmap {
    // Stage 1: Chroma-only artifact cleanup (in-place when source is large, minimal overhead)
    val preparedSrc =
      if (preset.denoiseStrength > 0.04f && inW >= 4 && inH >= 4) {
        cleanChromaArtifacts(srcPixels, inW, inH, preset.denoiseStrength)
      } else {
        srcPixels
      }

    // Target dimensions capped safely both by MAX_OUTPUT_DIMENSION and available JVM heap budget
    val rawOutW = inW * scale
    val rawOutH = inH * scale
    val maxOutSide = max(rawOutW, rawOutH)
    var capRatio =
      if (maxOutSide > MAX_OUTPUT_DIMENSION) MAX_OUTPUT_DIMENSION.toFloat() / maxOutSide.toFloat()
      else 1f

    val runtime = Runtime.getRuntime()
    val usedHeap = runtime.totalMemory() - runtime.freeMemory()
    val freeHeap = (runtime.maxMemory() - usedHeap).coerceAtLeast(32L * 1024L * 1024L)
    // Peak memory needed after upscale is ~2.2x output pixel array (hi IntArray + final Bitmap)
    val maxBudgetPixels = (freeHeap / 11L).coerceIn(1_200_000L, 12_600_000L)
    val desiredPixels = (rawOutW.toDouble() * capRatio) * (rawOutH.toDouble() * capRatio)
    if (desiredPixels > maxBudgetPixels) {
      val memRatio = sqrt(maxBudgetPixels.toDouble() / desiredPixels).toFloat()
      capRatio *= memRatio
    }

    val targetW = (rawOutW * capRatio).roundToInt().coerceAtLeast(inW)
    val targetH = (rawOutH * capRatio).roundToInt().coerceAtLeast(inH)

    // Stage 2 & 3: Streaming Lanczos-3 Super-Resolution + Iterative Back-Projection
    var curW = inW
    var curH = inH
    var curPixels = preparedSrc

    if (scale == 4 && targetW > inW * 2 && targetH > inH * 2) {
      val midW = (targetW / 2f).roundToInt().coerceAtLeast(inW + 1)
      val midH = (targetH / 2f).roundToInt().coerceAtLeast(inH + 1)
      val stage1 = upscaleLanczos3Streaming(curPixels, curW, curH, midW, midH)
      applyIterativeBackProjection(
        src = preparedSrc,
        srcW = inW,
        srcH = inH,
        hi = stage1,
        hiW = midW,
        hiH = midH,
        iterations = 1,
        gain = 0.45f,
      )
      val stage2 = upscaleLanczos3Streaming(stage1, midW, midH, targetW, targetH)
      curW = targetW
      curH = targetH
      curPixels = stage2
    } else if (targetW != inW || targetH != inH) {
      curPixels = upscaleLanczos3Streaming(curPixels, curW, curH, targetW, targetH)
      curW = targetW
      curH = targetH
    }

    if (curW > inW && curH > inH) {
      val ibpPasses = if (curW.toLong() * curH.toLong() <= 6_500_000L) 2 else 1
      applyIterativeBackProjection(
        src = preparedSrc,
        srcW = inW,
        srcH = inH,
        hi = curPixels,
        hiW = curW,
        hiH = curH,
        iterations = ibpPasses,
        gain = 0.42f,
      )
    }

    // Stage 4: In-place Dual-Band Luminance Clarity (0.5 MB ring buffer regardless of resolution)
    val scaleBoost = 1f + (scale - 1) * 0.12f
    if (curW >= 4 && curH >= 4) {
      applyDualBandLuminanceClarityInPlace(
        pixels = curPixels,
        w = curW,
        h = curH,
        fineAmount = preset.sharpenAmount * scaleBoost,
        clarityAmount = preset.clarityAmount,
      )
    }

    // Stage 5: In-place Luminance Dynamic Range + Skin-Safe Vibrance
    applyLuminanceToneAndSkinSafeVibrance(
      pixels = curPixels,
      contrastBoost = preset.contrastBoost,
      vibranceBoost = preset.vibranceBoost,
    )

    return Bitmap.createBitmap(curW, curH, Bitmap.Config.ARGB_8888).apply {
      setPixels(curPixels, 0, curW, 0, 0, curW, curH)
    }
  }

  /**
   * Cleans chrominance (Cb/Cr) block noise using a tiny 3-row sliding buffer while keeping
   * 100% of luminance (Y) facial & micro-texture sharpness untouched.
   */
  private fun cleanChromaArtifacts(
    pixels: IntArray,
    w: Int,
    h: Int,
    strength: Float,
  ): IntArray {
    val lumaRing = Array(3) { FloatArray(w) }
    val cbRing = Array(3) { FloatArray(w) }
    val crRing = Array(3) { FloatArray(w) }
    val cachedRow = IntArray(3) { -1 }

    fun loadRow(ry: Int): Int {
      val clampedY = ry.coerceIn(0, h - 1)
      val slot = clampedY % 3
      if (cachedRow[slot] != clampedY) {
        val base = clampedY * w
        val yArr = lumaRing[slot]
        val cbArr = cbRing[slot]
        val crArr = crRing[slot]
        for (x in 0 until w) {
          val c = pixels[base + x]
          val r = ((c ushr 16) and 0xFF).toFloat()
          val g = ((c ushr 8) and 0xFF).toFloat()
          val b = (c and 0xFF).toFloat()
          val y = 0.299f * r + 0.587f * g + 0.114f * b
          yArr[x] = y
          cbArr[x] = (b - y) * 0.564f
          crArr[x] = (r - y) * 0.713f
        }
        cachedRow[slot] = clampedY
      }
      return slot
    }

    val out = IntArray(pixels.size)
    val blend = strength.coerceIn(0f, 0.45f)
    val lumaGuardSigma2 = 2f * 16f * 16f

    for (py in 0 until h) {
      val sUp = loadRow(py - 1)
      val sCur = loadRow(py)
      val sDn = loadRow(py + 1)
      val slots = intArrayOf(sUp, sCur, sDn)

      val row = py * w
      val cyArr = lumaRing[sCur]
      val ccbArr = cbRing[sCur]
      val ccrArr = crRing[sCur]

      for (px in 0 until w) {
        val idx = row + px
        val center = pixels[idx]
        val ca = (center ushr 24) and 0xFF
        if (ca < 16) {
          out[idx] = center
          continue
        }
        val cy = cyArr[px]
        var sumW = 0f
        var sumCb = 0f
        var sumCr = 0f

        for (dyIdx in 0..2) {
          val slot = slots[dyIdx]
          val ny = (py + dyIdx - 1).coerceIn(0, h - 1)
          val nRow = ny * w
          val lyArr = lumaRing[slot]
          val lcbArr = cbRing[slot]
          val lcrArr = crRing[slot]
          val dyZero = dyIdx == 1
          for (dx in -1..1) {
            val nx = (px + dx).coerceIn(0, w - 1)
            val na = (pixels[nRow + nx] ushr 24) and 0xFF
            if (na < 16) continue
            val dl = lyArr[nx] - cy
            val wEdge = kotlin.math.exp(-(dl * dl) / lumaGuardSigma2)
            val spatial =
              if (dx == 0 && dyZero) 1.0f else if (dx == 0 || dyZero) 0.65f else 0.40f
            val weight = wEdge * spatial
            sumW += weight
            sumCb += lcbArr[nx] * weight
            sumCr += lcrArr[nx] * weight
          }
        }

        if (sumW > 0.001f) {
          val newCb = ccbArr[px] + (sumCb / sumW - ccbArr[px]) * blend
          val newCr = ccrArr[px] + (sumCr / sumW - ccrArr[px]) * blend
          val r = (cy + 1.402f * newCr).roundToInt().coerceIn(0, 255)
          val g = (cy - 0.344136f * newCb - 0.714136f * newCr).roundToInt().coerceIn(0, 255)
          val b = (cy + 1.772f * newCb).roundToInt().coerceIn(0, 255)
          out[idx] = (ca shl 24) or (r shl 16) or (g shl 8) or b
        } else {
          out[idx] = center
        }
      }
    }
    return out
  }

  private fun lanczos3Weight(x: Float): Float {
    val ax = abs(x)
    if (ax < 1e-5f) return 1f
    if (ax >= 3f) return 0f
    val px = PI.toFloat() * ax
    return ((sin(px) / px) * (sin(px / 3f) / (px / 3f)))
  }

  /**
   * Memory-efficient 6-tap Lanczos-3 super-resolution using a rolling 6-row horizontal ring buffer
   * (< 0.5 MB scratch vs 128 MB full-frame float planes) with anti-ringing clamping.
   */
  private fun upscaleLanczos3Streaming(
    src: IntArray,
    srcW: Int,
    srcH: Int,
    dstW: Int,
    dstH: Int,
  ): IntArray {
    val hx = IntArray(dstW * 6)
    val hw = FloatArray(dstW * 6)
    val hxMin = IntArray(dstW)
    val hxMax = IntArray(dstW)
    val scaleX = srcW.toFloat() / dstW.toFloat()

    for (x in 0 until dstW) {
      val fx = (x + 0.5f) * scaleX - 0.5f
      val ix = kotlin.math.floor(fx.toDouble()).toInt()
      hxMin[x] = ix.coerceIn(0, srcW - 1)
      hxMax[x] = (ix + 1).coerceIn(0, srcW - 1)
      var wSum = 0f
      val base = x * 6
      for (k in -2..3) {
        val sx = (ix + k).coerceIn(0, srcW - 1)
        val weight = lanczos3Weight(fx - (ix + k))
        hx[base + k + 2] = sx
        hw[base + k + 2] = weight
        wSum += weight
      }
      if (abs(wSum) > 1e-5f) {
        for (k in 0..5) hw[base + k] /= wSum
      }
    }

    // 6-row rolling ring buffer for horizontal Lanczos pass
    val ringA = Array(6) { FloatArray(dstW) }
    val ringR = Array(6) { FloatArray(dstW) }
    val ringG = Array(6) { FloatArray(dstW) }
    val ringB = Array(6) { FloatArray(dstW) }
    val ringSlotRow = IntArray(6) { -1 }

    fun ensureHorizontalRow(sy: Int): Int {
      val slot = sy % 6
      if (ringSlotRow[slot] == sy) return slot
      val srcRow = sy * srcW
      val rA = ringA[slot]
      val rR = ringR[slot]
      val rG = ringG[slot]
      val rB = ringB[slot]

      for (x in 0 until dstW) {
        val base = x * 6
        var accA = 0f
        var accR = 0f
        var accG = 0f
        var accB = 0f
        for (k in 0..5) {
          val p = src[srcRow + hx[base + k]]
          val w = hw[base + k]
          accA += ((p ushr 24) and 0xFF) * w
          accR += ((p ushr 16) and 0xFF) * w
          accG += ((p ushr 8) and 0xFF) * w
          accB += (p and 0xFF) * w
        }
        val pL = src[srcRow + hxMin[x]]
        val pR = src[srcRow + hxMax[x]]
        rA[x] = clampRing(accA, (pL ushr 24) and 0xFF, (pR ushr 24) and 0xFF, 4f)
        rR[x] = clampRing(accR, (pL ushr 16) and 0xFF, (pR ushr 16) and 0xFF, 14f)
        rG[x] = clampRing(accG, (pL ushr 8) and 0xFF, (pR ushr 8) and 0xFF, 14f)
        rB[x] = clampRing(accB, pL and 0xFF, pR and 0xFF, 14f)
      }
      ringSlotRow[slot] = sy
      return slot
    }

    val out = IntArray(dstW * dstH)
    val vyWeights = FloatArray(6)
    val vySlots = IntArray(6)
    val scaleY = srcH.toFloat() / dstH.toFloat()

    for (y in 0 until dstH) {
      val fy = (y + 0.5f) * scaleY - 0.5f
      val iy = kotlin.math.floor(fy.toDouble()).toInt()
      var wSum = 0f
      for (k in -2..3) {
        val sy = (iy + k).coerceIn(0, srcH - 1)
        vySlots[k + 2] = ensureHorizontalRow(sy)
        val w = lanczos3Weight(fy - (iy + k))
        vyWeights[k + 2] = w
        wSum += w
      }
      if (abs(wSum) > 1e-5f) {
        for (k in 0..5) vyWeights[k] /= wSum
      }

      val s0 = vySlots[0]
      val s1 = vySlots[1]
      val s2 = vySlots[2]
      val s3 = vySlots[3]
      val s4 = vySlots[4]
      val s5 = vySlots[5]
      val sLo = vySlots[2] // iy
      val sHi = vySlots[3] // iy + 1

      val w0 = vyWeights[0]
      val w1 = vyWeights[1]
      val w2 = vyWeights[2]
      val w3 = vyWeights[3]
      val w4 = vyWeights[4]
      val w5 = vyWeights[5]

      val a0 = ringA[s0]; val a1 = ringA[s1]; val a2 = ringA[s2]
      val a3 = ringA[s3]; val a4 = ringA[s4]; val a5 = ringA[s5]
      val r0 = ringR[s0]; val r1 = ringR[s1]; val r2 = ringR[s2]
      val r3 = ringR[s3]; val r4 = ringR[s4]; val r5 = ringR[s5]
      val g0 = ringG[s0]; val g1 = ringG[s1]; val g2 = ringG[s2]
      val g3 = ringG[s3]; val g4 = ringG[s4]; val g5 = ringG[s5]
      val b0 = ringB[s0]; val b1 = ringB[s1]; val b2 = ringB[s2]
      val b3 = ringB[s3]; val b4 = ringB[s4]; val b5 = ringB[s5]

      val aMinArr = ringA[sLo]; val aMaxArr = ringA[sHi]
      val rMinArr = ringR[sLo]; val rMaxArr = ringR[sHi]
      val gMinArr = ringG[sLo]; val gMaxArr = ringG[sHi]
      val bMinArr = ringB[sLo]; val bMaxArr = ringB[sHi]

      val outRow = y * dstW
      for (x in 0 until dstW) {
        val accA = a0[x] * w0 + a1[x] * w1 + a2[x] * w2 + a3[x] * w3 + a4[x] * w4 + a5[x] * w5
        val accR = r0[x] * w0 + r1[x] * w1 + r2[x] * w2 + r3[x] * w3 + r4[x] * w4 + r5[x] * w5
        val accG = g0[x] * w0 + g1[x] * w1 + g2[x] * w2 + g3[x] * w3 + g4[x] * w4 + g5[x] * w5
        val accB = b0[x] * w0 + b1[x] * w1 + b2[x] * w2 + b3[x] * w3 + b4[x] * w4 + b5[x] * w5

        var ia =
          accA.coerceIn(min(aMinArr[x], aMaxArr[x]) - 4f, max(aMinArr[x], aMaxArr[x]) + 4f)
            .roundToInt()
            .coerceIn(0, 255)
        if (ia <= 2) ia = 0 else if (ia >= 253) ia = 255

        val ir =
          accR.coerceIn(min(rMinArr[x], rMaxArr[x]) - 12f, max(rMinArr[x], rMaxArr[x]) + 12f)
            .roundToInt()
            .coerceIn(0, 255)
        val ig =
          accG.coerceIn(min(gMinArr[x], gMaxArr[x]) - 12f, max(gMinArr[x], gMaxArr[x]) + 12f)
            .roundToInt()
            .coerceIn(0, 255)
        val ib =
          accB.coerceIn(min(bMinArr[x], bMaxArr[x]) - 12f, max(bMinArr[x], bMaxArr[x]) + 12f)
            .roundToInt()
            .coerceIn(0, 255)
        out[outRow + x] = (ia shl 24) or (ir shl 16) or (ig shl 8) or ib
      }
    }
    return out
  }

  private fun clampRing(v: Float, a: Int, b: Int, margin: Float): Float {
    val lo = min(a, b).toFloat() - margin
    val hi = max(a, b).toFloat() + margin
    return v.coerceIn(lo, hi)
  }

  /**
   * Iterative Back-Projection (IBP) operating in-place on [hi] against [src].
   */
  private fun applyIterativeBackProjection(
    src: IntArray,
    srcW: Int,
    srcH: Int,
    hi: IntArray,
    hiW: Int,
    hiH: Int,
    iterations: Int,
    gain: Float,
  ) {
    if (iterations <= 0 || srcW <= 0 || srcH <= 0) return
    val scaleX = hiW.toFloat() / srcW.toFloat()
    val scaleY = hiH.toFloat() / srcH.toFloat()
    val errY = FloatArray(srcW * srcH)

    for (iter in 0 until iterations) {
      for (sy in 0 until srcH) {
        val yStart = (sy * scaleY).toInt().coerceIn(0, hiH - 1)
        val yEnd = max(yStart + 1, ((sy + 1) * scaleY).roundToInt()).coerceIn(yStart + 1, hiH)
        val srcRow = sy * srcW
        for (sx in 0 until srcW) {
          val cSrc = src[srcRow + sx]
          val aSrc = (cSrc ushr 24) and 0xFF
          if (aSrc < 24) {
            errY[srcRow + sx] = 0f
            continue
          }
          val xStart = (sx * scaleX).toInt().coerceIn(0, hiW - 1)
          val xEnd = max(xStart + 1, ((sx + 1) * scaleX).roundToInt()).coerceIn(xStart + 1, hiW)
          var sumHiLuma = 0f
          var count = 0
          for (hy in yStart until yEnd) {
            val hRow = hy * hiW
            for (hx in xStart until xEnd) {
              val cp = hi[hRow + hx]
              val hr = (cp ushr 16) and 0xFF
              val hg = (cp ushr 8) and 0xFF
              val hb = cp and 0xFF
              sumHiLuma += 0.299f * hr + 0.587f * hg + 0.114f * hb
              count++
            }
          }
          val srcLuma =
            0.299f * ((cSrc ushr 16) and 0xFF) +
              0.587f * ((cSrc ushr 8) and 0xFF) +
              0.114f * (cSrc and 0xFF)
          val meanHiLuma = if (count > 0) sumHiLuma / count else srcLuma
          errY[srcRow + sx] = (srcLuma - meanHiLuma).coerceIn(-28f, 28f)
        }
      }

      for (hy in 0 until hiH) {
        val fsy = ((hy + 0.5f) / scaleY - 0.5f).coerceIn(0f, (srcH - 1).toFloat())
        val sy0 = fsy.toInt().coerceIn(0, srcH - 1)
        val sy1 = (sy0 + 1).coerceIn(0, srcH - 1)
        val ty = fsy - sy0
        val row0 = sy0 * srcW
        val row1 = sy1 * srcW
        val hRow = hy * hiW
        for (hx in 0 until hiW) {
          val cp = hi[hRow + hx]
          val ca = (cp ushr 24) and 0xFF
          if (ca < 16) continue
          val fsx = ((hx + 0.5f) / scaleX - 0.5f).coerceIn(0f, (srcW - 1).toFloat())
          val sx0 = fsx.toInt().coerceIn(0, srcW - 1)
          val sx1 = (sx0 + 1).coerceIn(0, srcW - 1)
          val tx = fsx - sx0

          val eTop = errY[row0 + sx0] + (errY[row0 + sx1] - errY[row0 + sx0]) * tx
          val eBot = errY[row1 + sx0] + (errY[row1 + sx1] - errY[row1 + sx0]) * tx
          val delta = (eTop + (eBot - eTop) * ty) * gain
          if (abs(delta) < 0.4f) continue

          val r = (((cp ushr 16) and 0xFF) + delta).roundToInt().coerceIn(0, 255)
          val g = (((cp ushr 8) and 0xFF) + delta).roundToInt().coerceIn(0, 255)
          val b = ((cp and 0xFF) + delta).roundToInt().coerceIn(0, 255)
          hi[hRow + hx] = (ca shl 24) or (r shl 16) or (g shl 8) or b
        }
      }
    }
  }

  /**
   * In-place Dual-Band Luminance Clarity using 8-row sliding ring buffers (~0.5 MB peak scratch
   * instead of 7 full-resolution FloatArrays = ~350 MB!).
   */
  private fun applyDualBandLuminanceClarityInPlace(
    pixels: IntArray,
    w: Int,
    h: Int,
    fineAmount: Float,
    clarityAmount: Float,
  ) {
    val ringSize = 8
    val rawYRing = Array(ringSize) { FloatArray(w) }
    val fineHRing = Array(ringSize) { FloatArray(w) }
    val fineVRing = Array(ringSize) { FloatArray(w) }
    val medHRing = Array(ringSize) { FloatArray(w) }
    val lumaRowScratch = FloatArray(w)

    var computedFineH = -1
    var computedFineV = -1
    var computedMedH = -1

    fun advanceFineHTo(targetRow: Int) {
      val clampedTarget = targetRow.coerceAtMost(h - 1)
      while (computedFineH < clampedTarget) {
        val r = ++computedFineH
        val base = r * w
        val rawSlot = rawYRing[r % ringSize]
        val fHSlot = fineHRing[r % ringSize]
        for (x in 0 until w) {
          val c = pixels[base + x]
          val yVal = 0.299f * ((c ushr 16) and 0xFF) + 0.587f * ((c ushr 8) and 0xFF) + 0.114f * (c and 0xFF)
          rawSlot[x] = yVal
          lumaRowScratch[x] = yVal
        }
        for (x in 0 until w) {
          val xl = max(0, x - 1)
          val xr = min(w - 1, x + 1)
          fHSlot[x] = (lumaRowScratch[xl] + 2f * lumaRowScratch[x] + lumaRowScratch[xr]) * 0.25f
        }
      }
    }

    fun advanceFineVTo(targetRow: Int) {
      val clampedTarget = targetRow.coerceAtMost(h - 1)
      while (computedFineV < clampedTarget) {
        val r = ++computedFineV
        advanceFineHTo(r + 1)
        val rUp = max(0, r - 1) % ringSize
        val rCur = r % ringSize
        val rDn = min(h - 1, r + 1) % ringSize
        val hUp = fineHRing[rUp]
        val hCur = fineHRing[rCur]
        val hDn = fineHRing[rDn]
        val vSlot = fineVRing[rCur]
        for (x in 0 until w) {
          vSlot[x] = (hUp[x] + 2f * hCur[x] + hDn[x]) * 0.25f
        }
      }
    }

    fun advanceMedHTo(targetRow: Int) {
      val clampedTarget = targetRow.coerceAtMost(h - 1)
      while (computedMedH < clampedTarget) {
        val r = ++computedMedH
        advanceFineVTo(r)
        val fv = fineVRing[r % ringSize]
        val mh = medHRing[r % ringSize]
        for (x in 0 until w) {
          val x0 = max(0, x - 2)
          val x1 = max(0, x - 1)
          val x3 = min(w - 1, x + 1)
          val x4 = min(w - 1, x + 2)
          mh[x] = (fv[x0] + 4f * fv[x1] + 6f * fv[x] + 4f * fv[x3] + fv[x4]) * 0.0625f
        }
      }
    }

    val deadZoneFine = 1.2f
    val maxTotalDelta = 42f

    for (outY in 0 until h) {
      advanceMedHTo(outY + 2)

      val mh0 = medHRing[max(0, outY - 2) % ringSize]
      val mh1 = medHRing[max(0, outY - 1) % ringSize]
      val mh2 = medHRing[outY % ringSize]
      val mh3 = medHRing[min(h - 1, outY + 1) % ringSize]
      val mh4 = medHRing[min(h - 1, outY + 2) % ringSize]

      val yOrigRow = rawYRing[outY % ringSize]
      val fBlurRow = fineVRing[outY % ringSize]
      val rowOffset = outY * w

      for (x in 0 until w) {
        val idx = rowOffset + x
        val c = pixels[idx]
        val a = (c ushr 24) and 0xFF
        if (a < 8) continue

        val yVal = yOrigRow[x]
        val fBlur = fBlurRow[x]
        val mBlur = (mh0[x] + 4f * mh1[x] + 6f * mh2[x] + 4f * mh3[x] + mh4[x]) * 0.0625f

        val fineDetail = yVal - fBlur
        val gatedFine =
          when {
            fineDetail > deadZoneFine -> (fineDetail - deadZoneFine) * fineAmount
            fineDetail < -deadZoneFine -> (fineDetail + deadZoneFine) * fineAmount
            else -> 0f
          }.coerceIn(-26f, 26f)

        val clarityDetail = fBlur - mBlur
        val rawClarity = clarityDetail * clarityAmount
        val softClarity =
          if (abs(rawClarity) > 18f) {
            val sign = if (rawClarity >= 0f) 1f else -1f
            sign * (18f + (abs(rawClarity) - 18f) * 0.35f)
          } else {
            rawClarity
          }

        val tonalHeadroom =
          when {
            yVal > 240f -> ((255f - yVal) / 15f).coerceIn(0.25f, 1f)
            yVal < 14f -> (yVal / 14f).coerceIn(0.25f, 1f)
            else -> 1f
          }
        val totalDelta = ((gatedFine + softClarity) * tonalHeadroom).coerceIn(-maxTotalDelta, maxTotalDelta)
        if (abs(totalDelta) < 0.25f) continue

        val r = (((c ushr 16) and 0xFF) + totalDelta).roundToInt().coerceIn(0, 255)
        val g = (((c ushr 8) and 0xFF) + totalDelta).roundToInt().coerceIn(0, 255)
        val b = ((c and 0xFF) + totalDelta).roundToInt().coerceIn(0, 255)
        pixels[idx] = (a shl 24) or (r shl 16) or (g shl 8) or b
      }
    }
  }

  /**
   * Studio YCbCr Tone Recovery & Skin-Safe Vibrance in-place.
   */
  private fun applyLuminanceToneAndSkinSafeVibrance(
    pixels: IntArray,
    contrastBoost: Float,
    vibranceBoost: Float,
  ) {
    val hist = IntArray(256)
    var opaqueCount = 0
    for (c in pixels) {
      val a = (c ushr 24) and 0xFF
      if (a < 32) continue
      val r = (c ushr 16) and 0xFF
      val g = (c ushr 8) and 0xFF
      val b = c and 0xFF
      val y = (0.299f * r + 0.587f * g + 0.114f * b).roundToInt().coerceIn(0, 255)
      hist[y]++
      opaqueCount++
    }

    var lowP = 0
    var highP = 255
    if (opaqueCount > 32) {
      val lowTarget = (opaqueCount * 0.008f).roundToInt()
      val highTarget = (opaqueCount * 0.992f).roundToInt()
      var acc = 0
      for (i in 0..255) {
        acc += hist[i]
        if (acc >= lowTarget) {
          lowP = i
          break
        }
      }
      acc = 0
      for (i in 0..255) {
        acc += hist[i]
        if (acc >= highTarget) {
          highP = i
          break
        }
      }
    }

    val safeLow = lowP.coerceIn(0, 36).toFloat()
    val safeHigh = highP.coerceIn(216, 255).toFloat()
    val span = (safeHigh - safeLow).coerceAtLeast(155f)
    val stretchMix = contrastBoost.coerceIn(0f, 0.45f)

    val yLut = FloatArray(256)
    for (i in 0..255) {
      val yOrig = i.toFloat()
      val stretched = ((yOrig - safeLow) / span * 255f).coerceIn(0f, 255f)
      val yMapped = yOrig + (stretched - yOrig) * stretchMix

      val norm = (yMapped / 255f).coerceIn(0f, 1f)
      val shadowLift = if (norm < 0.35f) (1f - norm / 0.35f).pow(1.6f) * 0.045f * stretchMix * 3f else 0f
      val sDelta = -0.045f * stretchMix * 3.2f * sin(2.0 * PI * norm).toFloat()
      val finalNorm = (norm + shadowLift + sDelta).coerceIn(0f, 1f)
      yLut[i] = finalNorm * 255f
    }

    for (i in pixels.indices) {
      val c = pixels[i]
      val a = (c ushr 24) and 0xFF
      if (a < 8) continue

      val rIn = ((c ushr 16) and 0xFF).toFloat()
      val gIn = ((c ushr 8) and 0xFF).toFloat()
      val bIn = (c and 0xFF).toFloat()

      val yOld = 0.299f * rIn + 0.587f * gIn + 0.114f * bIn
      val yIdx = yOld.roundToInt().coerceIn(0, 255)
      val yNew = yLut[yIdx]
      val cb = (bIn - yOld) * 0.564f
      val cr = (rIn - yOld) * 0.713f

      var newCb = cb
      var newCr = cr
      if (vibranceBoost > 0.001f) {
        val chromaMag = sqrt(cb * cb + cr * cr)
        val satNorm = (chromaMag / 110f).coerceIn(0f, 1f)
        val isSkinZone = cr > 8f && cb > -38f && cb < 6f
        val skinWeight = if (isSkinZone) 0.42f else 1.0f
        val scaleChroma = 1f + vibranceBoost * (1f - satNorm) * skinWeight
        newCb *= scaleChroma
        newCr *= scaleChroma
      }

      val rOut = (yNew + 1.402f * newCr).roundToInt().coerceIn(0, 255)
      val gOut = (yNew - 0.344136f * newCb - 0.714136f * newCr).roundToInt().coerceIn(0, 255)
      val bOut = (yNew + 1.772f * newCb).roundToInt().coerceIn(0, 255)
      pixels[i] = (a shl 24) or (rOut shl 16) or (gOut shl 8) or bOut
    }
  }

  private fun saveEnhancedPng(context: Context, bitmap: Bitmap, scale: Int): String {
    val dir = File(context.filesDir, "enhanced").apply { mkdirs() }
    val outFile = File(dir, "enhanced_${scale}x_${System.currentTimeMillis()}.png")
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
      } catch (_: Throwable) {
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
