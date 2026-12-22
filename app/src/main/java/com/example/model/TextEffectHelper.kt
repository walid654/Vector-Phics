package com.example.model

import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared text-effect & typography math used by both live canvas rendering
 * ([com.example.ui.components.ArtboardElementsLayer]) and export rendering
 * ([com.example.export.ArtboardExportEngine]) so preview and export match.
 */
object TextEffectHelper {

  fun hasBangla(text: String): Boolean = text.any { it in '\u0980'..'\u09FF' }

  /** Preserves Bangla conjuncts (যুক্তাক্ষর) by disabling letter-spacing on Bangla runs. */
  fun safeLetterSpacingEm(text: String, letterSpacingEm: Float): Float =
    if (hasBangla(text)) 0f else letterSpacingEm

  /** OpenType feature string for Compose TextStyle and Android TextPaint. */
  fun fontFeatureSettings(kerningEnabled: Boolean, ligaturesEnabled: Boolean): String {
    val kern = if (kerningEnabled) 1 else 0
    val liga = if (ligaturesEnabled) 1 else 0
    return "\"kern\" $kern, \"liga\" $liga, \"clig\" $liga"
  }

  /** Converts direction angle (degrees) + 0..100 offset to pixel delta using the shape-effect sign convention. */
  fun offsetDelta(
    directionDeg: Float,
    offsetVal: Float,
    fontSizePx: Float,
    scaleFactor: Float,
  ): Pair<Float, Float> {
    val rad = Math.toRadians((-directionDeg).toDouble())
    val dist = (offsetVal / 100f) * fontSizePx * scaleFactor
    return (cos(rad) * dist).toFloat() to (sin(rad) * dist).toFloat()
  }

  data class BackgroundPillMetrics(
    val colorHex: String,
    val alpha: Float,
    val cornerRadiusPx: Float,
    val padXPx: Float,
    val padYPx: Float,
  )

  fun backgroundPillMetrics(el: TextElement, scale: Float): BackgroundPillMetrics? {
    val isEffectBg = el.effect == ElementEffect.BACKGROUND
    val hex =
      when {
        isEffectBg -> el.backgroundColorHex ?: el.effectColorHex
        !el.backgroundColorHex.isNullOrBlank() -> el.backgroundColorHex
        else -> null
      } ?: return null

    return if (isEffectBg) {
      val spreadNorm = (el.effectSpread / 100f).coerceIn(0f, 1f)
      val roundNorm = (el.effectRoundness / 100f).coerceIn(0f, 1f)
      val alpha = (el.effectTransparency / 100f).coerceIn(0f, 1f)
      val fs = el.fontSizeSp * scale
      BackgroundPillMetrics(
        colorHex = hex,
        alpha = alpha,
        cornerRadiusPx = (roundNorm * fs * 0.72f).coerceAtLeast(0f),
        padXPx = (fs * (0.12f + spreadNorm * 0.45f)).coerceAtLeast(2f),
        padYPx = (fs * (0.06f + spreadNorm * 0.25f)).coerceAtLeast(1f),
      )
    } else {
      BackgroundPillMetrics(
        colorHex = hex,
        alpha = 1f,
        cornerRadiusPx = (el.backgroundCornerRadiusDp * scale).coerceAtLeast(0f),
        padXPx = (12f * scale).coerceAtLeast(2f),
        padYPx = (6f * scale).coerceAtLeast(1f),
      )
    }
  }

  data class LayerOffset(
    val colorHex: String,
    val alpha: Float,
    val dx: Float,
    val dy: Float,
  )

  /** Back-layer copies drawn behind main text (Echo, Glitch, Splice, and multi-layer Advanced presets). */
  fun backLayers(el: TextElement, fontSizePx: Float, scale: Float): List<LayerOffset> {
    val dir = el.effectDirectionDeg
    return when (el.effect) {
      ElementEffect.ECHO -> {
        val (dx, dy) = offsetDelta(dir, el.effectOffset, fontSizePx, 0.48f)
        listOf(
          LayerOffset(el.effectColorHex, 0.26f, dx * 2f, dy * 2f),
          LayerOffset(el.effectColorHex, 0.56f, dx, dy),
        )
      }
      ElementEffect.SPLICE -> {
        val (dx, dy) = offsetDelta(dir, el.effectOffset, fontSizePx, 0.24f)
        listOf(
          LayerOffset(el.effectColorHex, 0.85f, dx, dy),
        )
      }
      ElementEffect.GLITCH -> {
        val (dx, dy) = offsetDelta(dir, el.effectOffset, fontSizePx, 0.36f)
        listOf(
          LayerOffset(el.effectSecondaryColorHex, 0.90f, -dx, -dy),
          LayerOffset(el.effectColorHex, 0.90f, dx, dy),
        )
      }
      ElementEffect.TV_STATIC -> {
        val d = (3.5f * scale).coerceAtLeast(1.5f)
        listOf(
          LayerOffset("#06B6D4", 0.88f, -d, 0f),
          LayerOffset("#EC4899", 0.88f, d, 0f),
        )
      }
      ElementEffect.RETRO_70S -> {
        val d1 = (3.2f * scale).coerceAtLeast(1.5f)
        val d2 = (6.4f * scale).coerceAtLeast(3f)
        listOf(
          LayerOffset("#B45309", 0.92f, d2, d2),
          LayerOffset("#EA580C", 0.95f, d1, d1),
        )
      }
      ElementEffect.SCREENPRINT -> {
        val d = (4.2f * scale).coerceAtLeast(2f)
        listOf(
          LayerOffset("#06B6D4", 0.78f, -d * 0.7f, d * 0.7f),
          LayerOffset("#0F172A", 0.85f, d, d),
        )
      }
      ElementEffect.WESTERN -> {
        val d = (4f * scale).coerceAtLeast(1.8f)
        listOf(
          LayerOffset("#F59E0B", 0.92f, d, d),
        )
      }
      ElementEffect.GRAFFITI -> {
        val d = (4.5f * scale).coerceAtLeast(2f)
        listOf(
          LayerOffset("#7C3AED", 0.88f, d, d),
        )
      }
      ElementEffect.AEROBICS -> {
        val d1 = (3.6f * scale).coerceAtLeast(1.5f)
        val d2 = (7f * scale).coerceAtLeast(3f)
        listOf(
          LayerOffset("#7C3AED", 0.78f, d2, d2),
          LayerOffset("#38BDF8", 0.88f, d1, d1),
        )
      }
      ElementEffect.PIXEL -> {
        val d1 = (3f * scale).coerceAtLeast(1.5f)
        val d2 = (5.8f * scale).coerceAtLeast(3f)
        listOf(
          LayerOffset("#22D3EE", 0.88f, d2, d2),
          LayerOffset("#0F172A", 0.92f, d1, d1),
        )
      }
      else -> emptyList()
    }
  }

  /** Optional stroke/outline behind the fill layer. */
  data class OutlineSpec(
    val colorHex: String,
    val widthPx: Float,
  )

  fun outlineSpec(el: TextElement, scale: Float): OutlineSpec? {
    if (el.effect == ElementEffect.HOLLOW || el.effect == ElementEffect.SPLICE || el.effect == ElementEffect.NEON_LIGHTS) {
      return null
    }
    if (!el.strokeColorHex.isNullOrBlank() && el.strokeWidthDp > 0f) {
      return OutlineSpec(el.strokeColorHex, (el.strokeWidthDp * 2.4f * scale).coerceAtLeast(1.5f))
    }
    return when (el.effect) {
      ElementEffect.OUTLINE -> {
        val w = ((el.effectThickness / 50f) * 3.2f * scale).coerceAtLeast(0.8f)
        if (el.effectThickness <= 0.5f) null else OutlineSpec(el.effectColorHex, w)
      }
      ElementEffect.GRAFFITI -> OutlineSpec("#0F172A", (8.4f * scale).coerceAtLeast(2.2f))
      ElementEffect.BUBBLE -> OutlineSpec("#2563EB", (7.6f * scale).coerceAtLeast(2.0f))
      ElementEffect.WESTERN -> OutlineSpec("#78350F", (5.8f * scale).coerceAtLeast(1.8f))
      ElementEffect.RETRO_70S -> OutlineSpec("#78350F", (4.5f * scale).coerceAtLeast(1.5f))
      ElementEffect.SCI_FI -> OutlineSpec("#0F172A", (3.6f * scale).coerceAtLeast(1.2f))
      ElementEffect.ARCADE -> OutlineSpec("#15803D", (4.4f * scale).coerceAtLeast(1.5f))
      ElementEffect.COSMIC -> OutlineSpec("#312E81", (4.6f * scale).coerceAtLeast(1.5f))
      else -> null
    }
  }

  fun hollowStrokeWidthPx(el: TextElement, scale: Float): Float {
    val norm = (el.effectThickness / 100f).coerceIn(0.05f, 1f)
    return when (el.effect) {
      ElementEffect.HOLLOW, ElementEffect.SPLICE -> (1.0f + norm * 4.5f) * scale
      ElementEffect.NEON_LIGHTS -> (2.4f * scale).coerceAtLeast(1.2f)
      else -> 0f
    }.coerceAtLeast(1.0f)
  }

  data class ShadowSpec(
    val colorHex: String,
    val alpha: Float,
    val dx: Float,
    val dy: Float,
    val blurRadiusPx: Float,
  )

  fun shadowSpec(el: TextElement, fontSizePx: Float, scale: Float): ShadowSpec? =
    when (el.effect) {
      ElementEffect.DROP_SHADOW -> {
        val (dx, dy) = offsetDelta(el.effectDirectionDeg, el.effectOffset, fontSizePx, 0.55f)
        val blur = (el.effectBlur / 100f) * fontSizePx * 0.42f
        val alpha = (el.effectTransparency / 100f).coerceIn(0f, 1f)
        ShadowSpec(el.effectColorHex, alpha, dx, dy, blur)
      }
      ElementEffect.GLOW -> {
        val intensity = (el.effectIntensity / 100f).coerceIn(0.05f, 1f)
        val blur = (intensity * fontSizePx * 0.65f).coerceAtLeast(2f * scale)
        val alpha = (0.35f + intensity * 0.60f).coerceIn(0.20f, 0.95f)
        ShadowSpec(el.colorHex, alpha, 0f, 0f, blur)
      }
      ElementEffect.NEON -> {
        val intensity = (el.effectIntensity / 100f).coerceIn(0.05f, 1f)
        val blur = (intensity * fontSizePx * 0.85f).coerceAtLeast(3f * scale)
        ShadowSpec(el.colorHex, 0.92f, 0f, 0f, blur)
      }
      ElementEffect.NEON_LIGHTS -> ShadowSpec("#EC4899", 0.95f, 0f, 0f, (22f * scale).coerceAtLeast(4f))
      ElementEffect.SCI_FI -> ShadowSpec("#06B6D4", 0.85f, 0f, 0f, (16f * scale).coerceAtLeast(3f))
      ElementEffect.ARCADE -> ShadowSpec("#4ADE80", 0.82f, 0f, 0f, (14f * scale).coerceAtLeast(3f))
      ElementEffect.COSMIC -> ShadowSpec("#818CF8", 0.90f, 0f, 0f, (18f * scale).coerceAtLeast(3f))
      else -> null
    }

  /** For Advanced presets that carry an iconic foreground color when applied on text. */
  fun presetForegroundHex(el: TextElement): String? =
    when (el.effect) {
      ElementEffect.NEON_LIGHTS -> "#FFFFFF"
      ElementEffect.TV_STATIC -> "#1E3A8A"
      ElementEffect.RETRO_70S -> "#FACC15"
      ElementEffect.SCI_FI -> "#4ADE80"
      ElementEffect.SCREENPRINT -> "#DB2777"
      ElementEffect.WESTERN -> "#DC2626"
      ElementEffect.GRAFFITI -> "#FACC15"
      ElementEffect.BUBBLE -> "#38BDF8"
      ElementEffect.AEROBICS -> "#F472B6"
      ElementEffect.ARCADE -> "#22C55E"
      ElementEffect.COSMIC -> "#C084FC"
      ElementEffect.PIXEL -> "#4F46E5"
      else -> null
    }
}
