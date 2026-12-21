package com.example.model

import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import com.example.ai.SvgPathParser
import com.example.ui.components.VectorIconPathCache
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class TouchGlyphLayout(
  val charIndex: Int,
  val glyph: String,
  val centerX: Float,
  val centerY: Float,
  val baselineX: Float,
  val baselineY: Float,
  val boxLeft: Float,
  val boxTop: Float,
  val boxRight: Float,
  val boxBottom: Float,
  val advanceWidth: Float,
  val transform: CharTransform,
) {
  val width: Float get() = (boxRight - boxLeft).coerceAtLeast(8f)
  val height: Float get() = (boxBottom - boxTop).coerceAtLeast(8f)
}

object TextPathAndTouchHelper {

  /**
   * Extracts a normalized 0..1000 x 0..1000 SVG path string + isClosed flag from any
   * [ShapeElement] (including lines, rectangles, rounded rects, ellipses, polygons, stars)
   * or any [VectorPathElement] (including Pen Bezier curves and compound paths).
   */
  fun extractNormalizedPath(element: CanvasElement): Pair<String, Boolean>? {
    return when (element) {
      is ShapeElement -> {
        when (element.shapeKind) {
          ShapeKind.LINE,
          ShapeKind.DASHED_LINE,
          ShapeKind.DOTTED_LINE -> "M0 500 L1000 500" to false
          else -> {
            val raw =
              ShapeGeometry.buildAndroidPath(
                kind = element.shapeKind,
                w = 1000f,
                h = 1000f,
                cornerRadiusDp = element.cornerRadiusDp,
                sides = element.sides,
                scale = 1f,
              ) ?: return null
            val svg = androidPathToSmoothSvg(raw, closed = true) ?: return null
            svg to true
          }
        }
      }
      is VectorPathElement -> {
        if (!element.compoundSvgPath.isNullOrBlank()) {
          element.compoundSvgPath to element.isClosed
        } else if (element.nodes.size >= 2) {
          val p = Path()
          val n0 = element.nodes.first()
          p.moveTo(n0.xFraction * 1000f, n0.yFraction * 1000f)
          for (i in 0 until element.nodes.lastIndex) {
            val a = element.nodes[i]
            val b = element.nodes[i + 1]
            p.cubicTo(
              (a.xFraction + a.handleOutDx) * 1000f,
              (a.yFraction + a.handleOutDy) * 1000f,
              (b.xFraction + b.handleInDx) * 1000f,
              (b.yFraction + b.handleInDy) * 1000f,
              b.xFraction * 1000f,
              b.yFraction * 1000f,
            )
          }
          if (element.isClosed && element.nodes.size >= 3) {
            val last = element.nodes.last()
            p.cubicTo(
              (last.xFraction + last.handleOutDx) * 1000f,
              (last.yFraction + last.handleOutDy) * 1000f,
              (n0.xFraction + n0.handleInDx) * 1000f,
              (n0.yFraction + n0.handleInDy) * 1000f,
              n0.xFraction * 1000f,
              n0.yFraction * 1000f,
            )
            p.close()
          }
          val svg = androidPathToSmoothSvg(p, closed = element.isClosed) ?: return null
          svg to element.isClosed
        } else null
      }
      else -> null
    }
  }

  /**
   * Parses a normalized 0..1000 SVG path string and scales it into [0..width, 0..height].
   */
  fun buildScaledAndroidPath(pathSvgD: String, width: Float, height: Float): Path? {
    if (pathSvgD.isBlank() || width <= 0.5f || height <= 0.5f) return null
    val raw =
      try {
        VectorIconPathCache.androidPathFor(pathSvgD)
      } catch (_: Exception) {
        try {
          SvgPathParser.parse(pathSvgD)
        } catch (_: Exception) {
          null
        }
      } ?: return null
    if (raw.isEmpty) return null
    val out = Path(raw)
    val matrix = Matrix().apply { setScale(width / 1000f, height / 1000f) }
    out.transform(matrix)
    return out
  }

  /**
   * Renders horizontal or vertical text flowing directly along a shape/Pen path contour,
   * matching Adobe Illustrator's Type on a Path / Vertical Type on a Path behavior.
   */
  fun drawTextAlongPath(
    canvas: Canvas,
    displayStr: String,
    scaledPath: Path,
    textEl: TextElement,
    fillPaint: TextPaint,
    outlinePaint: Paint? = null,
    backPaint: Paint? = null,
    scale: Float = 1f,
  ) {
    val singleLine = displayStr.replace("\n", " ").trimEnd()
    if (singleLine.isEmpty()) return
    val pm = PathMeasure(scaledPath, false)
    val totalLen = pm.length
    if (totalLen < 2f) return

    val fm = fillPaint.fontMetrics
    val textW = fillPaint.measureText(singleLine)
    val startOffset =
      if (textEl.pathStartOffsetFraction > 0.001f) {
        (textEl.pathStartOffsetFraction.coerceIn(0f, 0.99f) * totalLen)
      } else {
        when (textEl.textAlign) {
          CanvasTextAlign.LEFT, CanvasTextAlign.JUSTIFY -> 0f
          CanvasTextAlign.RIGHT -> (totalLen - textW).coerceAtLeast(0f)
          CanvasTextAlign.CENTER -> ((totalLen - textW) / 2f).coerceAtLeast(0f)
        }
      }

    if (textEl.isVertical) {
      val clusters = splitGraphemes(singleLine)
      val stepDist = (fillPaint.textSize * 0.95f * textEl.lineHeightMultiplier.coerceIn(0.8f, 1.5f)).coerceAtLeast(6f)
      val totalVertSpan = (clusters.size - 1).coerceAtLeast(0) * stepDist
      val baseOffset =
        if (textEl.pathStartOffsetFraction > 0.001f) {
          textEl.pathStartOffsetFraction * totalLen
        } else if (textEl.textAlign == CanvasTextAlign.CENTER) {
          ((totalLen - totalVertSpan) / 2f).coerceAtLeast(0f)
        } else {
          fillPaint.textSize * 0.5f
        }
      val pos = FloatArray(2)
      val tan = FloatArray(2)
      val centerBaselineShift = -(fm.ascent + fm.descent) / 2f

      clusters.forEachIndexed { idx, glyph ->
        val dist =
          if (textEl.isPathClosed) {
            ((baseOffset + idx * stepDist) % totalLen + totalLen) % totalLen
          } else {
            baseOffset + idx * stepDist
          }
        if (!textEl.isPathClosed && dist > totalLen) return@forEachIndexed
        if (pm.getPosTan(dist.coerceIn(0f, totalLen), pos, tan)) {
          val angleDeg = Math.toDegrees(atan2(tan[1].toDouble(), tan[0].toDouble())).toFloat()
          val gw = fillPaint.measureText(glyph)
          canvas.save()
          canvas.translate(pos[0], pos[1])
          canvas.rotate(angleDeg)
          if (backPaint != null) {
            canvas.drawText(glyph, -gw / 2f + 4f * scale, centerBaselineShift + 4f * scale, backPaint)
          }
          if (outlinePaint != null) {
            canvas.drawText(glyph, -gw / 2f, centerBaselineShift, outlinePaint)
          }
          canvas.drawText(glyph, -gw / 2f, centerBaselineShift, fillPaint)
          canvas.restore()
        }
      }
      return
    }

    // Horizontal Type on a Path: sit letters slightly above the path contour so they wrap outside closed shapes cleanly.
    val vOffset = -fm.descent * 0.35f
    if (backPaint != null) {
      canvas.save()
      canvas.translate(4f * scale, 5f * scale)
      canvas.drawTextOnPath(singleLine, scaledPath, startOffset, vOffset, backPaint)
      canvas.restore()
    }
    if (outlinePaint != null) {
      canvas.drawTextOnPath(singleLine, scaledPath, startOffset, vOffset, outlinePaint)
    }
    canvas.drawTextOnPath(singleLine, scaledPath, startOffset, vOffset, fillPaint)
  }

  /**
   * Computes exact per-grapheme bounding boxes and baseline positions for Touch Type rendering
   * and hit-testing on the canvas. Scales later letters' advance spacing cleanly when an earlier
   * letter is enlarged or shrunk (just like Illustrator's Touch Type Tool).
   */
  fun computeTouchGlyphLayouts(
    context: Context,
    textEl: TextElement,
    boxW: Float,
    boxH: Float,
    scale: Float,
  ): List<TouchGlyphLayout> {
    val displayStr = textEl.formattedDisplayText()
    if (displayStr.isEmpty()) return emptyList()
    val baseTf = StudioFonts.resolveAndroidTypeface(context, textEl.fontFamilyKey)
    val tfStyle =
      when {
        textEl.isBold && textEl.isItalic -> Typeface.BOLD_ITALIC
        textEl.isBold -> Typeface.BOLD
        textEl.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }
    val posScale = if (textEl.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
    val effTextSize = (textEl.fontSizeSp * scale * posScale).coerceAtLeast(3f)
    val paint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = effTextSize
        typeface = Typeface.create(baseTf, tfStyle)
        letterSpacing = textEl.letterSpacingEm
      }
    return computeTouchGlyphLayoutsWithPaint(paint, textEl, displayStr, boxW, boxH)
  }

  fun computeTouchGlyphLayoutsWithPaint(
    paint: TextPaint,
    textEl: TextElement,
    displayStr: String,
    boxW: Float,
    boxH: Float,
  ): List<TouchGlyphLayout> {
    if (displayStr.isEmpty()) return emptyList()
    val effTextSize = paint.textSize.coerceAtLeast(1f)
    val stepY = (effTextSize * textEl.lineHeightMultiplier.coerceAtLeast(0.65f)).coerceAtLeast(effTextSize * 0.65f)
    val fm = paint.fontMetrics
    val lines = displayStr.split('\n')

    // First pass: measure scaled widths per line so alignment & centering match tightly.
    val rawLinesData = mutableListOf<List<Pair<Int, String>>>()
    val lineWidths = mutableListOf<Float>()
    var globalCharIdx = 0
    for (line in lines) {
      val graphemes = splitGraphemes(line)
      val items = mutableListOf<Pair<Int, String>>()
      var lw = 0f
      for (g in graphemes) {
        val tr = textEl.charTransforms[globalCharIdx] ?: CharTransform()
        val adv = paint.measureText(g) * tr.scaleX.coerceIn(0.25f, 4f)
        items.add(globalCharIdx to g)
        lw += adv
        globalCharIdx++
      }
      rawLinesData.add(items)
      lineWidths.add(lw)
      globalCharIdx++ // account for '\n'
    }

    val maxLineW = lineWidths.maxOrNull()?.coerceAtLeast(1f) ?: 1f
    val totalBlockH = ((lines.size - 1).coerceAtLeast(0) * stepY) + (-fm.ascent + fm.descent)
    val startY = (boxH - totalBlockH) / 2f - fm.ascent

    val result = mutableListOf<TouchGlyphLayout>()
    val bounds = Rect()
    for (lineIdx in rawLinesData.indices) {
      val lw = lineWidths[lineIdx]
      val startX =
        when (textEl.textAlign) {
          CanvasTextAlign.LEFT, CanvasTextAlign.JUSTIFY -> (boxW - maxLineW) / 2f
          CanvasTextAlign.RIGHT -> (boxW + maxLineW) / 2f - lw
          CanvasTextAlign.CENTER -> (boxW - lw) / 2f
        }
      val baseY = startY + lineIdx * stepY
      var cursorX = startX
      for ((cIdx, glyph) in rawLinesData[lineIdx]) {
        val tr = textEl.charTransforms[cIdx] ?: CharTransform()
        val rawAdv = paint.measureText(glyph).coerceAtLeast(1f)
        val scaledAdv = rawAdv * tr.scaleX.coerceIn(0.25f, 4f)
        paint.getTextBounds(glyph, 0, glyph.length, bounds)
        val gTop = if (bounds.height() > 0) bounds.top.toFloat() else fm.ascent * 0.85f
        val gBottom = if (bounds.height() > 0) bounds.bottom.toFloat() else fm.descent * 0.3f
        val scaledH = ((gBottom - gTop).coerceAtLeast(effTextSize * 0.45f)) * tr.scaleY.coerceIn(0.25f, 4f)

        val ox = tr.offsetXEm * effTextSize
        val oy = tr.offsetYEm * effTextSize
        val cx = cursorX + scaledAdv / 2f + ox
        val cy = baseY + (gTop + gBottom) / 2f * tr.scaleY.coerceIn(0.25f, 4f) + oy
        val pad = max(2f, effTextSize * 0.06f)

        result.add(
          TouchGlyphLayout(
            charIndex = cIdx,
            glyph = glyph,
            centerX = cx,
            centerY = cy,
            baselineX = cursorX + ox,
            baselineY = baseY + oy,
            boxLeft = cx - scaledAdv / 2f - pad,
            boxTop = cy - scaledH / 2f - pad,
            boxRight = cx + scaledAdv / 2f + pad,
            boxBottom = cy + scaledH / 2f + pad,
            advanceWidth = rawAdv,
            transform = tr,
          )
        )
        cursorX += scaledAdv
      }
    }
    return result
  }

  /**
   * Renders every grapheme with its individual Touch Type transform (scaleX/scaleY, offset, rotation).
   */
  fun drawTouchTypeText(
    canvas: Canvas,
    layouts: List<TouchGlyphLayout>,
    fillPaint: TextPaint,
    outlinePaint: Paint? = null,
    backPaint: Paint? = null,
    scale: Float = 1f,
  ) {
    val fm = fillPaint.fontMetrics
    val glyphCenterOffsetY = (fm.ascent + fm.descent) / 2f
    for (g in layouts) {
      if (g.glyph.isBlank()) continue
      val tr = g.transform
      val sx = tr.scaleX.coerceIn(0.25f, 4f)
      val sy = tr.scaleY.coerceIn(0.25f, 4f)
      val pivotX = g.centerX
      val pivotY = g.centerY

      canvas.save()
      canvas.translate(pivotX, pivotY)
      if (abs(tr.rotationDeg) > 0.05f) {
        canvas.rotate(tr.rotationDeg)
      }
      canvas.scale(sx, sy)
      val drawX = -g.advanceWidth / 2f
      val drawY = -glyphCenterOffsetY
      if (backPaint != null) {
        canvas.drawText(g.glyph, drawX + 5f * scale, drawY + 5f * scale, backPaint)
      }
      if (outlinePaint != null) {
        canvas.drawText(g.glyph, drawX, drawY, outlinePaint)
      }
      canvas.drawText(g.glyph, drawX, drawY, fillPaint)
      canvas.restore()
    }
  }

  fun splitGraphemes(text: String): List<String> {
    if (text.isEmpty()) return emptyList()
    val out = mutableListOf<String>()
    val bi = BreakIterator.getCharacterInstance(Locale.getDefault())
    bi.setText(text)
    var start = bi.first()
    var end = bi.next()
    while (end != BreakIterator.DONE) {
      out.add(text.substring(start, end))
      start = end
      end = bi.next()
    }
    return out
  }

  private fun androidPathToSmoothSvg(path: Path, closed: Boolean): String? {
    val pm = PathMeasure(path, false)
    val len = pm.length
    if (len < 1f) return null
    val steps = (len / 14f).toInt().coerceIn(32, 240)
    val pos = FloatArray(2)
    val tan = FloatArray(2)
    val sb = StringBuilder()
    for (i in 0..steps) {
      val d = len * (i.toFloat() / steps.toFloat())
      if (pm.getPosTan(d, pos, tan)) {
        val x = pos[0].coerceIn(-100f, 1100f)
        val y = pos[1].coerceIn(-100f, 1100f)
        if (i == 0) {
          sb.append(String.format(Locale.US, "M%.1f %.1f", x, y))
        } else {
          sb.append(String.format(Locale.US, " L%.1f %.1f", x, y))
        }
      }
    }
    if (closed) sb.append(" Z")
    return sb.toString()
  }
}
