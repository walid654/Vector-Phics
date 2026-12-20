package com.example.model

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

/**
 * Shared constants and exact measurement helper for auto-sized Point Text vs fixed-width Text Box.
 * Point text (isTextBox = false) never wraps automatically and tightly hugs its glyphs as font
 * size or text content changes. Fixed-width Text Box (isTextBox = true) preserves user-dragged box
 * bounds and wraps text inside them.
 */
object TextMetricsHelper {
  const val MIN_FONT_SIZE_SP = 6f
  const val DEFAULT_MAX_FONT_SIZE_SP = 4000f

  fun maxFontSizeForArtboard(widthPx: Int, heightPx: Int): Float =
    max(DEFAULT_MAX_FONT_SIZE_SP, max(widthPx, heightPx).toFloat() * 4f)

  fun metricsAffectingChanged(before: TextElement, after: TextElement): Boolean =
    before.text != after.text ||
      before.fontFamilyKey != after.fontFamilyKey ||
      before.fontSizeSp != after.fontSizeSp ||
      before.isBold != after.isBold ||
      before.isItalic != after.isItalic ||
      before.isUppercase != after.isUppercase ||
      before.isBulletList != after.isBulletList ||
      before.isNumberedList != after.isNumberedList ||
      before.bulletGlyph != after.bulletGlyph ||
      before.lineHeightMultiplier != after.lineHeightMultiplier ||
      before.letterSpacingEm != after.letterSpacingEm ||
      before.textPosition != after.textPosition ||
      before.backgroundColorHex != after.backgroundColorHex ||
      before.effect != after.effect ||
      before.strokeColorHex != after.strokeColorHex ||
      before.strokeWidthDp != after.strokeWidthDp ||
      before.curveDegrees != after.curveDegrees ||
      before.isTextBox != after.isTextBox

  /**
   * Measures unwrapped dimensions for a Point Text element (isTextBox == false) and adjusts
   * (x, y, width, height) while anchoring horizontally by textAlign and preserving vertical center
   * (or bottom when anchored BOTTOM) so resizing/typing feels natural.
   */
  fun fitPointText(context: Context, element: TextElement): TextElement {
    if (element.isTextBox) return element

    val baseTypeface = StudioFonts.resolveAndroidTypeface(context, element.fontFamilyKey)
    val style =
      when {
        element.isBold && element.isItalic -> Typeface.BOLD_ITALIC
        element.isBold -> Typeface.BOLD
        element.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }
    val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
    val effTextSize = (element.fontSizeSp * posScale).coerceAtLeast(MIN_FONT_SIZE_SP * 0.5f)
    val textPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = effTextSize
        typeface = Typeface.create(baseTypeface, style)
        letterSpacing = element.letterSpacingEm
      }

    val hasBg = !element.backgroundColorHex.isNullOrBlank() || element.effect == ElementEffect.BACKGROUND
    val hasStroke =
      (!element.strokeColorHex.isNullOrBlank() && element.strokeWidthDp > 0f) ||
        element.effect in setOf(
          ElementEffect.GRAFFITI,
          ElementEffect.BUBBLE,
          ElementEffect.WESTERN,
          ElementEffect.OUTLINE,
        )
    val padX = if (hasBg) 24f else 0f
    val padY = if (hasBg) 12f else 0f
    val strokeW =
      when {
        !element.strokeColorHex.isNullOrBlank() && element.strokeWidthDp > 0f -> element.strokeWidthDp
        element.effect == ElementEffect.GRAFFITI -> 3.6f
        element.effect == ElementEffect.BUBBLE -> 3.2f
        element.effect == ElementEffect.WESTERN -> 2.4f
        element.effect == ElementEffect.OUTLINE -> 2.2f
        else -> 0f
      }
    val strokePad = if (hasStroke) strokeW * 4.8f else 0f

    val displayStr = element.formattedDisplayText()
    val rawLines = if (displayStr.isEmpty()) listOf("") else displayStr.split('\n')
    val maxLineW =
      rawLines.maxOfOrNull { line ->
        if (line.isEmpty()) 0f else max(textPaint.measureText(line), StaticLayout.getDesiredWidth(line, textPaint))
      } ?: 0f

    val minContentW = if (displayStr.isBlank()) effTextSize * 1.4f else effTextSize * 0.5f
    val effectiveLineW = max(maxLineW, minContentW)
    val layoutW = ceil(effectiveLineW).toInt().coerceAtLeast(16) + 16
    val safeDisplay = displayStr.ifEmpty { " " }
    val staticLayout =
      StaticLayout.Builder.obtain(safeDisplay, 0, safeDisplay.length, textPaint, layoutW)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(0f, element.lineHeightMultiplier)
        .setIncludePad(true)
        .build()

    val fm = textPaint.fontMetrics
    val singleLineFontH = (fm.bottom - fm.top).coerceAtLeast(effTextSize * 1.15f)
    val expectedMultiH =
      if (rawLines.size <= 1) singleLineFontH
      else singleLineFontH + (rawLines.size - 1) * (effTextSize * element.lineHeightMultiplier)
    val measuredH = max(staticLayout.height.toFloat(), expectedMultiH)

    // For curved text, keep a generous square-ish arc box so the curve remains readable.
    val isCurved = abs(element.curveDegrees) >= 1f
    val horizCushion = max(10f, effTextSize * 0.14f)
    val vertCushion = max(6f, effTextSize * 0.08f)

    val newW =
      (effectiveLineW + padX + strokePad + horizCushion)
        .let { if (isCurved) max(it, effTextSize * 3.5f) else it }
        .coerceAtLeast(32f)
    val newH =
      (measuredH + padY + strokePad + vertCushion)
        .let { if (isCurved) max(it, newW * 0.45f) else it }
        .coerceAtLeast(24f)

    val newX =
      when (element.textAlign) {
        CanvasTextAlign.CENTER -> (element.x + element.width / 2f) - newW / 2f
        CanvasTextAlign.RIGHT -> (element.x + element.width) - newW
        CanvasTextAlign.LEFT, CanvasTextAlign.JUSTIFY -> element.x
      }
    val newY =
      when {
        element.verticalAnchor == TextVerticalAnchor.BOTTOM -> (element.y + element.height) - newH
        element.textAlign == CanvasTextAlign.CENTER || element.verticalAnchor == TextVerticalAnchor.MIDDLE ->
          (element.y + element.height / 2f) - newH / 2f
        else -> element.y
      }

    return element.copy(x = newX, y = newY, width = newW, height = newH)
  }
}
