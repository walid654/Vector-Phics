package com.example.model

import android.content.Context
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class PointTextLineSpec(
  val text: String,
  val lineIndex: Int,
  val baselineY: Float,
  val lineShiftX: Float,
  val advanceWidth: Float,
)

data class PointTextInkBounds(
  val width: Float,
  val height: Float,
  val inkOffsetX: Float,
  val inkOffsetY: Float,
  val layoutWidth: Float,
  val layoutHeight: Float,
  val inkLeft: Float = 0f,
  val inkTop: Float = 0f,
  val inkRight: Float = 0f,
  val inkBottom: Float = 0f,
  val stepY: Float = 0f,
  val lines: List<PointTextLineSpec> = emptyList(),
)

data class CurvedTextArcSpec(
  val radius: Float,
  val arcLength: Float,
  val startAngleDeg: Float,
  val sweepAngleDeg: Float,
  val bboxMinX: Float,
  val bboxMinY: Float,
  val bboxMaxX: Float,
  val bboxMaxY: Float,
  val hOffset: Float,
  val baselineInward: Boolean,
) {
  val bboxWidth: Float get() = (bboxMaxX - bboxMinX).coerceAtLeast(1f)
  val bboxHeight: Float get() = (bboxMaxY - bboxMinY).coerceAtLeast(1f)

  fun centerXForBox(boxWidth: Float): Float = boxWidth / 2f - (bboxMinX + bboxMaxX) / 2f
  fun centerYForBox(boxHeight: Float): Float = boxHeight / 2f - (bboxMinY + bboxMaxY) / 2f
}

/**
 * Shared constants and exact measurement helper for auto-sized Point Text vs fixed-width Text Box.
 * Point text (isTextBox = false) never wraps automatically and tightly hugs its glyph ink bounds
 * (matching Illustrator's tight bounding box). Fixed-width Text Box (isTextBox = true) preserves
 * user-dragged box bounds and wraps text inside them.
 */
object TextMetricsHelper {
  const val MIN_FONT_SIZE_SP = 6f
  const val DEFAULT_MAX_FONT_SIZE_SP = 4000f

  fun maxFontSizeForArtboard(widthPx: Int, heightPx: Int): Float =
    max(DEFAULT_MAX_FONT_SIZE_SP, max(widthPx, heightPx).toFloat() * 4f)

  /**
   * Measures the tight pixel ink bounding box of unwrapped Point Text using Paint.getTextBounds.
   * For multi-line / vertical text, uses exact baseline step `effTextSize * lineHeightMultiplier`
   * so measurement, canvas rendering, and export agree to the pixel with zero bottom gap.
   */
  fun measurePointTextInkBounds(
    textPaint: TextPaint,
    displayStr: String,
    lineHeightMultiplier: Float,
    isUnderline: Boolean = false,
    textAlign: CanvasTextAlign = CanvasTextAlign.CENTER,
  ): PointTextInkBounds {
    val effTextSize = textPaint.textSize.coerceAtLeast(1f)
    if (displayStr.isBlank()) {
      return PointTextInkBounds(
        width = effTextSize * 1.4f,
        height = effTextSize,
        inkOffsetX = 0f,
        inkOffsetY = 0f,
        layoutWidth = effTextSize * 1.4f,
        layoutHeight = effTextSize,
      )
    }

    val rawLines = displayStr.split('\n')
    val lineCount = rawLines.size
    val maxAdvanceW =
      rawLines.maxOfOrNull { line ->
        if (line.isEmpty()) 0f else max(textPaint.measureText(line), StaticLayout.getDesiredWidth(line, textPaint))
      } ?: 0f
    val safeAdvanceW = max(maxAdvanceW, effTextSize * 0.4f)
    val stepY = (effTextSize * lineHeightMultiplier.coerceAtLeast(0.65f)).coerceAtLeast(effTextSize * 0.65f)

    // For single-line text, keep StaticLayout height parity with Compose single-line Text.
    val layoutW = ceil(safeAdvanceW).toInt().coerceAtLeast(16) + 8
    val singleStaticLayout =
      if (lineCount == 1) {
        StaticLayout.Builder.obtain(displayStr, 0, displayStr.length, textPaint, layoutW)
          .setAlignment(Layout.Alignment.ALIGN_NORMAL)
          .setLineSpacing(0f, lineHeightMultiplier)
          .setIncludePad(false)
          .build()
      } else null

    val bounds = Rect()
    var inkLeft = Float.POSITIVE_INFINITY
    var inkRight = Float.NEGATIVE_INFINITY
    var inkTop = Float.POSITIVE_INFINITY
    var inkBottom = Float.NEGATIVE_INFINITY
    var foundInk = false
    var lastBaseline = 0f
    val lineSpecs = ArrayList<PointTextLineSpec>(lineCount)

    for (i in 0 until lineCount) {
      val lineStr = rawLines[i].trimEnd('\r')
      val baseline = if (singleStaticLayout != null) singleStaticLayout.getLineBaseline(0).toFloat() else i * stepY
      lastBaseline = baseline
      val lineAdvance = if (lineStr.isEmpty()) 0f else textPaint.measureText(lineStr)
      val lineShiftX =
        when {
          lineCount <= 1 -> 0f
          textAlign == CanvasTextAlign.CENTER -> (safeAdvanceW - lineAdvance) / 2f
          textAlign == CanvasTextAlign.RIGHT -> safeAdvanceW - lineAdvance
          else -> 0f
        }
      lineSpecs.add(
        PointTextLineSpec(
          text = lineStr,
          lineIndex = i,
          baselineY = baseline,
          lineShiftX = lineShiftX,
          advanceWidth = lineAdvance,
        )
      )
      if (lineStr.isNotEmpty() && lineStr.any { !it.isWhitespace() }) {
        textPaint.getTextBounds(lineStr, 0, lineStr.length, bounds)
        if (bounds.width() > 0 || bounds.height() > 0) {
          inkLeft = min(inkLeft, lineShiftX + bounds.left.toFloat())
          inkRight = max(inkRight, lineShiftX + bounds.right.toFloat())
          inkTop = min(inkTop, baseline + bounds.top.toFloat())
          inkBottom = max(inkBottom, baseline + bounds.bottom.toFloat())
          foundInk = true
        }
      }
    }

    if (!foundInk) {
      val fm = textPaint.fontMetrics
      val h = (fm.descent - fm.ascent).coerceAtLeast(effTextSize)
      val lH = singleStaticLayout?.height?.toFloat()?.coerceAtLeast(h) ?: max(h, (lineCount - 1) * stepY + h)
      return PointTextInkBounds(
        width = safeAdvanceW,
        height = h,
        inkOffsetX = 0f,
        inkOffsetY = 0f,
        layoutWidth = layoutW.toFloat(),
        layoutHeight = lH,
        stepY = stepY,
        lines = lineSpecs,
      )
    }

    if (isUnderline) {
      val ulPos =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) textPaint.underlinePosition
        else effTextSize * 0.12f
      val ulThick =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) textPaint.underlineThickness
        else max(1f, effTextSize * 0.06f)
      inkBottom = max(inkBottom, lastBaseline + ulPos + ulThick)
    }

    val singleLineAdvance = if (lineCount == 1) max(textPaint.measureText(displayStr), 1f) else safeAdvanceW
    val tightW = (inkRight - inkLeft).coerceAtLeast(1f)
    val tightH = (inkBottom - inkTop).coerceAtLeast(1f)
    val layoutH = singleStaticLayout?.height?.toFloat()?.coerceAtLeast(1f) ?: tightH

    // Offset from StaticLayout/advance center to exact ink center.
    val inkOffsetX = (singleLineAdvance / 2f) - ((inkLeft + inkRight) / 2f)
    val inkOffsetY = (layoutH / 2f) - ((inkTop + inkBottom) / 2f)

    return PointTextInkBounds(
      width = tightW,
      height = tightH,
      inkOffsetX = inkOffsetX,
      inkOffsetY = inkOffsetY,
      layoutWidth = singleLineAdvance,
      layoutHeight = layoutH,
      inkLeft = inkLeft,
      inkTop = inkTop,
      inkRight = inkRight,
      inkBottom = inkBottom,
      stepY = stepY,
      lines = lineSpecs,
    )
  }

  /**
   * Computes a collision-free circular arc spec for Type on a Path / curved text.
   * Ensures arcLength always exceeds textWidth and enforces a safe minimum radius so
   * adjacent letters never fold over each other (especially on inward/negative curves).
   */
  fun computeCurvedTextArc(
    textWidth: Float,
    textPx: Float,
    ascentAbs: Float,
    descentAbs: Float,
    curveDegrees: Float,
    isVertical: Boolean = false,
    textAlign: CanvasTextAlign = CanvasTextAlign.CENTER,
  ): CurvedTextArcSpec {
    val isPositive = curveDegrees > 0f
    val mag = abs(curveDegrees).coerceIn(1f, 100f) / 100f
    val targetSweepDeg = (mag * 200f).coerceIn(4f, 220f)
    val targetSweepRad = Math.toRadians(targetSweepDeg.toDouble()).toFloat()

    // Positive horizontal arch fans letters outward; negative smile curves ascenders inward
    // toward the circle center so it needs a larger minimum radius to prevent crowding/overlap.
    val baselineInward = !isPositive
    val safeTextPx = textPx.coerceAtLeast(6f)
    val safeAscent = ascentAbs.coerceAtLeast(safeTextPx * 0.72f)
    val safeDescent = descentAbs.coerceAtLeast(safeTextPx * 0.18f)
    val minRadius = if (baselineInward) safeTextPx * 2.5f else safeTextPx * 1.15f
    val paddedTextW = max(textWidth * 1.08f, safeTextPx)
    val radius = max(paddedTextW / targetSweepRad, minRadius)
    val maxSweepRad = Math.toRadians(340.0).toFloat()
    val rawArcLen = max(radius * targetSweepRad, paddedTextW)
    val sweepRad = (rawArcLen / radius).coerceIn(Math.toRadians(2.0).toFloat(), maxSweepRad)
    val arcLen = radius * sweepRad
    val sweepDegMag = Math.toDegrees(sweepRad.toDouble()).toFloat()

    val startAngleDeg: Float
    val signedSweepDeg: Float
    if (isVertical) {
      if (isPositive) {
        // Right-curving vertical arc reading top-to-bottom (clockwise around 0°)
        startAngleDeg = -sweepDegMag / 2f
        signedSweepDeg = sweepDegMag
      } else {
        // Left-curving vertical arc reading top-to-bottom (CCW around 180°)
        startAngleDeg = 180f + sweepDegMag / 2f
        signedSweepDeg = -sweepDegMag
      }
    } else {
      if (isPositive) {
        // Upward arch reading left-to-right (clockwise around 270°)
        startAngleDeg = 270f - sweepDegMag / 2f
        signedSweepDeg = sweepDegMag
      } else {
        // Downward smile reading left-to-right (CCW around 90°)
        startAngleDeg = 90f + sweepDegMag / 2f
        signedSweepDeg = -sweepDegMag
      }
    }

    // In Android y-down coordinates, drawTextOnPath places ascenders to the LEFT of travel direction:
    // - CW sweep (positive signedSweepDeg): left of travel points OUTWARD (+ascent).
    // - CCW sweep (negative signedSweepDeg): left of travel points INWARD (-ascent).
    val rOuter = if (baselineInward) radius + safeDescent else radius + safeAscent
    val rInner = max(0f, if (baselineInward) radius - safeAscent else radius - safeDescent)

    var minX = Float.POSITIVE_INFINITY
    var minY = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY
    var maxY = Float.NEGATIVE_INFINITY
    val samples = 24
    for (i in 0..samples) {
      val frac = i.toFloat() / samples.toFloat()
      val rad = (startAngleDeg + signedSweepDeg * frac) * (PI.toFloat() / 180f)
      val c = cos(rad)
      val s = sin(rad)
      val xo = rOuter * c
      val yo = rOuter * s
      val xi = rInner * c
      val yi = rInner * s
      minX = min(minX, min(xo, xi))
      minY = min(minY, min(yo, yi))
      maxX = max(maxX, max(xo, xi))
      maxY = max(maxY, max(yo, yi))
    }

    val hOffset =
      when (textAlign) {
        CanvasTextAlign.LEFT -> 0f
        CanvasTextAlign.RIGHT -> (arcLen - textWidth).coerceAtLeast(0f)
        CanvasTextAlign.CENTER, CanvasTextAlign.JUSTIFY -> ((arcLen - textWidth) / 2f).coerceAtLeast(0f)
      }

    return CurvedTextArcSpec(
      radius = radius,
      arcLength = arcLen,
      startAngleDeg = startAngleDeg,
      sweepAngleDeg = signedSweepDeg,
      bboxMinX = minX,
      bboxMinY = minY,
      bboxMaxX = maxX,
      bboxMaxY = maxY,
      hOffset = hOffset,
      baselineInward = baselineInward,
    )
  }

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
      before.isUnderline != after.isUnderline ||
      before.backgroundColorHex != after.backgroundColorHex ||
      before.effect != after.effect ||
      before.strokeColorHex != after.strokeColorHex ||
      before.strokeWidthDp != after.strokeWidthDp ||
      before.curveDegrees != after.curveDegrees ||
      before.isVertical != after.isVertical ||
      before.isTextBox != after.isTextBox

  /**
   * Measures unwrapped dimensions for a Point Text element (isTextBox == false) and adjusts
   * (x, y, width, height) while anchoring horizontally by textAlign and preserving vertical center
   * (or bottom when anchored BOTTOM) so resizing/typing feels natural.
   */
  fun fitPointText(context: Context, element: TextElement): TextElement {
    if (element.isTextBox || element.hasCustomPath) return element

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
    val fm = textPaint.fontMetrics
    val isCurved = abs(element.curveDegrees) >= 1f
    val newW: Float
    val newH: Float
    if (isCurved) {
      val singleLine = displayStr.replace("\n", " ")
      val minContentW = if (displayStr.isBlank()) effTextSize * 1.4f else effTextSize * 0.5f
      val singleLineW = max(textPaint.measureText(singleLine), minContentW)
      val arcSpec =
        computeCurvedTextArc(
          textWidth = singleLineW,
          textPx = effTextSize,
          ascentAbs = -fm.ascent,
          descentAbs = fm.descent.coerceAtLeast(0f),
          curveDegrees = element.curveDegrees,
          isVertical = element.isVertical,
          textAlign = element.textAlign,
        )
      newW = (arcSpec.bboxWidth + padX + strokePad + 2f).coerceAtLeast(48f)
      newH = (arcSpec.bboxHeight + padY + strokePad + 2f).coerceAtLeast(48f)
    } else {
      val isSingleLine = !displayStr.contains('\n')
      val effectiveLineMult = if (isSingleLine && !hasBg) 1.0f else element.lineHeightMultiplier
      val inkBounds =
        measurePointTextInkBounds(
          textPaint = textPaint,
          displayStr = displayStr,
          lineHeightMultiplier = effectiveLineMult,
          isUnderline = element.isUnderline,
          textAlign = element.textAlign,
        )
      // Tiny 1px total anti-alias breathing room so the border hugs right onto the letter ink edges.
      val aaCushion = if (hasBg || hasStroke) 2f else 1f
      newW = (inkBounds.width + padX + strokePad + aaCushion).coerceAtLeast(16f)
      newH = (inkBounds.height + padY + strokePad + aaCushion).coerceAtLeast(12f)
    }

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

  /**
   * Illustrator-style Create Outlines: breaks a [TextElement] into separate individual filled
   * [VectorPathElement] objects (one per visible grapheme/letter), preserving inner glyph holes
   * (e.g., O, A, B, D, P, R, e, a) via normalized 0..1000 compoundSvgPath (EVEN_ODD fill rule).
   * Supports horizontal, vertical, multi-line, and curved text as well as rotated text boxes.
   */
  fun createOutlinesForText(context: Context, textEl: TextElement): List<VectorPathElement> {
    val displayStr = textEl.formattedDisplayText()
    if (displayStr.isBlank()) return emptyList()

    val baseTypeface = StudioFonts.resolveAndroidTypeface(context, textEl.fontFamilyKey)
    val style =
      when {
        textEl.isBold && textEl.isItalic -> Typeface.BOLD_ITALIC
        textEl.isBold -> Typeface.BOLD
        textEl.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }
    val posScale = if (textEl.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
    val effTextSize = (textEl.fontSizeSp * posScale).coerceAtLeast(MIN_FONT_SIZE_SP * 0.5f)
    val textPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = effTextSize
        typeface = Typeface.create(baseTypeface, style)
        letterSpacing = textEl.letterSpacingEm
        isLinearText = true
        isSubpixelText = true
      }

    val hasBg = !textEl.backgroundColorHex.isNullOrBlank() || textEl.effect == ElementEffect.BACKGROUND
    val padX = if (hasBg) 12f else 0f
    val padY = if (hasBg) 6f else 0f
    val out = mutableListOf<VectorPathElement>()

    val parentCx = textEl.x + textEl.width / 2f
    val parentCy = textEl.y + textEl.height / 2f
    val rotRad = Math.toRadians(textEl.rotationDeg.toDouble())
    val cosR = cos(rotRad).toFloat()
    val sinR = sin(rotRad).toFloat()

    fun emitGlyph(label: String, glyphPath: Path, localCenterShiftX: Float = 0f, localCenterShiftY: Float = 0f, extraRotDeg: Float = 0f) {
      val bounds = RectF()
      glyphPath.computeBounds(bounds, true)
      if (bounds.width() < 0.5f && bounds.height() < 0.5f) return

      val svgD = androidPathToNormalizedSvg(glyphPath, bounds) ?: return
      val gW = bounds.width().coerceAtLeast(2f)
      val gH = bounds.height().coerceAtLeast(2f)
      val localCx = bounds.centerX() + localCenterShiftX
      val localCy = bounds.centerY() + localCenterShiftY
      val relX = localCx - textEl.width / 2f
      val relY = localCy - textEl.height / 2f
      val worldCx = parentCx + relX * cosR - relY * sinR
      val worldCy = parentCy + relX * sinR + relY * cosR

      out.add(
        VectorPathElement(
          id = newId(),
          name = "Letter $label",
          x = worldCx - gW / 2f,
          y = worldCy - gH / 2f,
          width = gW,
          height = gH,
          rotationDeg = textEl.rotationDeg + extraRotDeg,
          opacity = textEl.opacity,
          blendMode = textEl.blendMode,
          isLocked = false,
          isVisible = textEl.isVisible,
          groupId = null,
          flipX = textEl.flipX,
          flipY = textEl.flipY,
          nodes = emptyList(),
          isClosed = true,
          fillColorHex = textEl.colorHex,
          gradientHexEnd = textEl.gradientHexEnd,
          gradientStopsHex = textEl.gradientStopsHex,
          gradientAngleDeg = textEl.gradientAngleDeg,
          isRadialGradient = textEl.isRadialGradient,
          strokeColorHex = textEl.strokeColorHex ?: "#0F172A",
          strokeWidthDp = textEl.strokeWidthDp.coerceAtLeast(0f),
          strokeStyle = StrokeStyle.SOLID,
          effect = textEl.effect,
          compoundSvgPath = svgD,
        )
      )
    }

    val isCurved = abs(textEl.curveDegrees) >= 1f
    if (isCurved) {
      val singleLine = displayStr.replace("\n", " ")
      val fm = textPaint.fontMetrics
      val totalW = textPaint.measureText(singleLine)
      val arcSpec =
        computeCurvedTextArc(
          textWidth = totalW,
          textPx = effTextSize,
          ascentAbs = -fm.ascent,
          descentAbs = fm.descent.coerceAtLeast(0f),
          curveDegrees = textEl.curveDegrees,
          isVertical = textEl.isVertical,
          textAlign = textEl.textAlign,
        )
      val cx = arcSpec.centerXForBox(textEl.width)
      val cy = arcSpec.centerYForBox(textEl.height)
      val r = arcSpec.radius
      val arcPath = Path().apply {
        addArc(RectF(cx - r, cy - r, cx + r, cy + r), arcSpec.startAngleDeg, arcSpec.sweepAngleDeg)
      }
      val pm = PathMeasure(arcPath, false)
      val pos = FloatArray(2)
      val tan = FloatArray(2)
      val bi = BreakIterator.getCharacterInstance(Locale.getDefault())
      bi.setText(singleLine)
      var start = bi.first()
      var end = bi.next()
      while (end != BreakIterator.DONE) {
        val glyph = singleLine.substring(start, end)
        if (glyph.isNotBlank()) {
          val prefixW = textPaint.measureText(singleLine, 0, start)
          val gAdv = textPaint.measureText(singleLine, start, end)
          val dist = (arcSpec.hOffset + prefixW + gAdv / 2f).coerceIn(0f, pm.length)
          if (pm.getPosTan(dist, pos, tan)) {
            val angleDeg = Math.toDegrees(kotlin.math.atan2(tan[1].toDouble(), tan[0].toDouble())).toFloat()
            val gp = Path()
            textPaint.getTextPath(singleLine, start, end, -gAdv / 2f, 0f, gp)
            if (!gp.isEmpty) {
              emitGlyph(
                label = glyph.trim(),
                glyphPath = gp,
                localCenterShiftX = pos[0],
                localCenterShiftY = pos[1],
                extraRotDeg = angleDeg,
              )
            }
          }
        }
        start = end
        end = bi.next()
      }
      return out
    }

    if (textEl.isTextBox) {
      val innerW = (textEl.width - padX * 2f).toInt().coerceAtLeast(24)
      val align =
        when (textEl.textAlign) {
          CanvasTextAlign.LEFT, CanvasTextAlign.JUSTIFY -> Layout.Alignment.ALIGN_NORMAL
          CanvasTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
          CanvasTextAlign.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
        }
      val sl =
        StaticLayout.Builder.obtain(displayStr, 0, displayStr.length, textPaint, innerW)
          .setAlignment(align)
          .setLineSpacing(0f, textEl.lineHeightMultiplier)
          .setIncludePad(false)
          .build()
      val availH = (textEl.height - padY * 2f).coerceAtLeast(0f)
      val anchorY =
        when (textEl.verticalAnchor) {
          TextVerticalAnchor.TOP -> 0f
          TextVerticalAnchor.MIDDLE -> (availH - sl.height) / 2f
          TextVerticalAnchor.BOTTOM -> availH - sl.height
        }
      for (lineIdx in 0 until sl.lineCount) {
        val sIdx = sl.getLineStart(lineIdx)
        val eIdx = sl.getLineEnd(lineIdx)
        val lineStr = displayStr.substring(sIdx, eIdx).trimEnd('\n', '\r')
        if (lineStr.isBlank()) continue
        val lineLeft = padX + sl.getLineLeft(lineIdx)
        val baselineY = padY + anchorY + sl.getLineBaseline(lineIdx).toFloat()
        extractLineGlyphOutlines(textPaint, lineStr, lineLeft, baselineY, ::emitGlyph)
      }
    } else {
      val isSingleLine = !displayStr.contains('\n')
      val effMult = if (isSingleLine && !hasBg) 1.0f else textEl.lineHeightMultiplier
      val inkBounds =
        measurePointTextInkBounds(
          textPaint = textPaint,
          displayStr = displayStr,
          lineHeightMultiplier = effMult,
          isUnderline = textEl.isUnderline,
          textAlign = textEl.textAlign,
        )
      val boxInnerW = (textEl.width - padX * 2f).coerceAtLeast(1f)
      val boxInnerH = (textEl.height - padY * 2f).coerceAtLeast(1f)
      val blockOriginX = padX + (boxInnerW - inkBounds.width) / 2f - inkBounds.inkLeft
      val blockOriginY = padY + (boxInnerH - inkBounds.height) / 2f - inkBounds.inkTop
      for (spec in inkBounds.lines) {
        if (spec.text.isBlank()) continue
        val lineX = blockOriginX + spec.lineShiftX
        val baselineY = blockOriginY + spec.baselineY
        extractLineGlyphOutlines(textPaint, spec.text, lineX, baselineY, ::emitGlyph)
      }
    }

    return out
  }

  private fun extractLineGlyphOutlines(
    textPaint: TextPaint,
    lineStr: String,
    lineStartX: Float,
    baselineY: Float,
    emit: (label: String, path: Path, shiftX: Float, shiftY: Float, extraRot: Float) -> Unit,
  ) {
    val bi = BreakIterator.getCharacterInstance(Locale.getDefault())
    bi.setText(lineStr)
    var start = bi.first()
    var end = bi.next()
    while (end != BreakIterator.DONE) {
      val glyph = lineStr.substring(start, end)
      if (glyph.isNotBlank()) {
        val prefixW = if (start > 0) textPaint.measureText(lineStr, 0, start) else 0f
        val gp = Path()
        textPaint.getTextPath(lineStr, start, end, lineStartX + prefixW, baselineY, gp)
        if (!gp.isEmpty) {
          emit(glyph.trim(), gp, 0f, 0f, 0f)
        }
      }
      start = end
      end = bi.next()
    }
  }

  private fun androidPathToNormalizedSvg(path: Path, bounds: RectF): String? {
    val w = bounds.width().coerceAtLeast(0.5f)
    val h = bounds.height().coerceAtLeast(0.5f)
    val sx = 1000f / w
    val sy = 1000f / h
    val pm = PathMeasure(path, false)
    val sb = StringBuilder()
    val pos = FloatArray(2)
    val tan = FloatArray(2)
    var contourCount = 0

    do {
      val len = pm.length
      if (len < 0.5f) continue
      val steps = (len / 2.2f).toInt().coerceIn(8, 120)
      for (i in 0..steps) {
        val d = len * (i.toFloat() / steps.toFloat())
        if (pm.getPosTan(d, pos, tan)) {
          val nx = ((pos[0] - bounds.left) * sx).coerceIn(-50f, 1050f)
          val ny = ((pos[1] - bounds.top) * sy).coerceIn(-50f, 1050f)
          if (i == 0) {
            sb.append(String.format(Locale.US, "M%.1f %.1f", nx, ny))
          } else {
            sb.append(String.format(Locale.US, "L%.1f %.1f", nx, ny))
          }
        }
      }
      sb.append("Z ")
      contourCount++
    } while (pm.nextContour() && contourCount < 32)

    return if (contourCount > 0) sb.toString().trim() else null
  }
}
