package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import com.example.model.ElementBlendMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Exact Adobe Photoshop pixel-level blend mode compositor for modes not natively exposed
 * by Android Skia [android.graphics.BlendMode] (Linear Burn, Darker Color, Lighter Color,
 * Vivid Light, Linear Light, Pin Light, Hard Mix, Subtract, Divide).
 *
 * Uses premultiplied-safe W3C / Adobe PDF compositing math:
 *   Co = (1 - as) * Cb + (1 - ab) * Cs + ab * as * B(Cb, Cs)
 *   ao = as + ab - as * ab
 */
object PhotoshopBlendEngine {

  /** True if this blend mode requires the custom Adobe Photoshop pixel compositor. */
  fun isCustomPhotoshopMode(mode: ElementBlendMode): Boolean =
    when (mode) {
      ElementBlendMode.LINEAR_BURN,
      ElementBlendMode.DARKER_COLOR,
      ElementBlendMode.LIGHTER_COLOR,
      ElementBlendMode.VIVID_LIGHT,
      ElementBlendMode.LINEAR_LIGHT,
      ElementBlendMode.PIN_LIGHT,
      ElementBlendMode.HARD_MIX,
      ElementBlendMode.SUBTRACT,
      ElementBlendMode.DIVIDE -> true
      else -> false
    }

  /**
   * Composites [src] onto [dst] in place using exact Photoshop math for [mode] and [layerOpacity].
   * Both bitmaps MUST be mutable ARGB_8888 bitmaps of identical dimensions.
   */
  fun compositeInPlace(
    dst: Bitmap,
    src: Bitmap,
    mode: ElementBlendMode,
    layerOpacity: Float = 1f,
  ) {
    val w = min(dst.width, src.width)
    val h = min(dst.height, src.height)
    if (w <= 0 || h <= 0) return

    val rowDst = IntArray(w)
    val rowSrc = IntArray(w)
    val op = layerOpacity.coerceIn(0f, 1f)

    for (y in 0 until h) {
      dst.getPixels(rowDst, 0, w, 0, y, w, 1)
      src.getPixels(rowSrc, 0, w, 0, y, w, 1)
      for (x in 0 until w) {
        val sp = rowSrc[x]
        val saRaw = ((sp ushr 24) and 0xFF) / 255f
        val sa = saRaw * op
        if (sa <= 0.0001f) continue

        val dp = rowDst[x]
        val ba = ((dp ushr 24) and 0xFF) / 255f

        val sr = ((sp ushr 16) and 0xFF) / 255f
        val sg = ((sp ushr 8) and 0xFF) / 255f
        val sb = (sp and 0xFF) / 255f

        val br = ((dp ushr 16) and 0xFF) / 255f
        val bg = ((dp ushr 8) and 0xFF) / 255f
        val bb = (dp and 0xFF) / 255f

        val (rr, rg, rb) =
          when (mode) {
            ElementBlendMode.DARKER_COLOR -> {
              val lumB = 0.299f * br + 0.587f * bg + 0.114f * bb
              val lumS = 0.299f * sr + 0.587f * sg + 0.114f * sb
              if (lumS < lumB) Triple(sr, sg, sb) else Triple(br, bg, bb)
            }
            ElementBlendMode.LIGHTER_COLOR -> {
              val lumB = 0.299f * br + 0.587f * bg + 0.114f * bb
              val lumS = 0.299f * sr + 0.587f * sg + 0.114f * sb
              if (lumS > lumB) Triple(sr, sg, sb) else Triple(br, bg, bb)
            }
            else -> Triple(
              blendChannel(br, sr, mode),
              blendChannel(bg, sg, mode),
              blendChannel(bb, sb, mode),
            )
          }

        val outA = sa + ba * (1f - sa)
        val outR: Float
        val outG: Float
        val outB: Float
        if (outA <= 0.0001f) {
          outR = 0f
          outG = 0f
          outB = 0f
        } else {
          // Standard Adobe/W3C non-separable & separable alpha compositing
          val invOutA = 1f / outA
          outR = ((1f - sa) * ba * br + (1f - ba) * sa * sr + ba * sa * rr) * invOutA
          outG = ((1f - sa) * ba * bg + (1f - ba) * sa * sg + ba * sa * rg) * invOutA
          outB = ((1f - sa) * ba * bb + (1f - ba) * sa * sb + ba * sa * rb) * invOutA
        }

        rowDst[x] =
          AndroidColor.argb(
            (outA.coerceIn(0f, 1f) * 255f + 0.5f).toInt(),
            (outR.coerceIn(0f, 1f) * 255f + 0.5f).toInt(),
            (outG.coerceIn(0f, 1f) * 255f + 0.5f).toInt(),
            (outB.coerceIn(0f, 1f) * 255f + 0.5f).toInt(),
          )
      }
      dst.setPixels(rowDst, 0, w, 0, y, w, 1)
    }
  }

  /** Channel-level exact Adobe Photoshop blend formulas for both compositor and live UI swatch preview. */
  fun blendChannel(cb: Float, cs: Float, mode: ElementBlendMode): Float {
    val b = cb.coerceIn(0f, 1f)
    val s = cs.coerceIn(0f, 1f)
    return when (mode) {
      ElementBlendMode.NORMAL -> s
      ElementBlendMode.DARKEN, ElementBlendMode.DARKER_COLOR -> min(b, s)
      ElementBlendMode.MULTIPLY -> b * s
      ElementBlendMode.COLOR_BURN ->
        when {
          s <= 0f -> 0f
          else -> 1f - min(1f, (1f - b) / s)
        }
      ElementBlendMode.LINEAR_BURN -> (b + s - 1f).coerceIn(0f, 1f)
      ElementBlendMode.LIGHTEN, ElementBlendMode.LIGHTER_COLOR -> max(b, s)
      ElementBlendMode.SCREEN -> b + s - b * s
      ElementBlendMode.COLOR_DODGE ->
        when {
          s >= 1f -> 1f
          else -> min(1f, b / (1f - s))
        }
      ElementBlendMode.LINEAR_DODGE -> (b + s).coerceIn(0f, 1f)
      ElementBlendMode.OVERLAY ->
        if (b < 0.5f) 2f * b * s else 1f - 2f * (1f - b) * (1f - s)
      ElementBlendMode.SOFT_LIGHT ->
        if (s < 0.5f) b - (1f - 2f * s) * b * (1f - b)
        else b + (2f * s - 1f) * (softLightD(b) - b)
      ElementBlendMode.HARD_LIGHT ->
        if (s < 0.5f) 2f * b * s else 1f - 2f * (1f - b) * (1f - s)
      ElementBlendMode.VIVID_LIGHT ->
        if (s < 0.5f) {
          val s2 = 2f * s
          if (s2 <= 0f) 0f else (1f - min(1f, (1f - b) / s2))
        } else {
          val s2 = 2f * (s - 0.5f)
          if (s2 >= 1f) 1f else min(1f, b / (1f - s2))
        }
      ElementBlendMode.LINEAR_LIGHT ->
        (b + 2f * s - 1f).coerceIn(0f, 1f)
      ElementBlendMode.PIN_LIGHT ->
        if (s < 0.5f) min(b, 2f * s) else max(b, 2f * s - 1f)
      ElementBlendMode.HARD_MIX -> {
        val vivid = blendChannel(b, s, ElementBlendMode.VIVID_LIGHT)
        if (vivid < 0.5f) 0f else 1f
      }
      ElementBlendMode.DIFFERENCE -> abs(b - s)
      ElementBlendMode.EXCLUSION -> b + s - 2f * b * s
      ElementBlendMode.SUBTRACT -> (b - s).coerceIn(0f, 1f)
      ElementBlendMode.DIVIDE ->
        if (s <= 0.001f) 1f else (b / s).coerceIn(0f, 1f)
      else -> s
    }.coerceIn(0f, 1f)
  }

  private fun softLightD(x: Float): Float =
    if (x <= 0.25f) ((16f * x - 12f) * x + 4f) * x
    else kotlin.math.sqrt(x)
}
