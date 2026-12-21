package com.example.ui.components

import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.BrushKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

object BrushStrokeRenderer {

  private fun hash01(seed: Int): Float {
    var x = seed * 374761393 + 668265263
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return ((x ushr 1) and 0x7FFFFFFF).toFloat() / Int.MAX_VALUE.toFloat()
  }

  /**
   * Renders a freehand brush stroke on a Compose [DrawScope] with exact support for
   * calligraphic elliptical nib angle/roundness, tapered ink, dry charcoal/chalk grain,
   * and multi-strand bristle strokes.
   */
  fun DrawScope.drawBrushStroke(
    points: List<Offset>,
    brushKind: BrushKind,
    baseColor: Color,
    strokeWidthPx: Float,
    nibAngleDeg: Float = brushKind.defaultNibAngleDeg,
    nibRoundnessPct: Float = brushKind.defaultNibRoundnessPct,
  ) {
    if (points.isEmpty()) return
    val width = (strokeWidthPx * brushKind.widthMultiplier).coerceAtLeast(1.5f)
    val roundness = nibRoundnessPct.coerceIn(5f, 100f) / 100f
    val color = baseColor.copy(alpha = (baseColor.alpha * brushKind.defaultAlpha).coerceIn(0f, 1f))
    val angleRad = nibAngleDeg * (PI.toFloat() / 180f)

    if (points.size == 1) {
      val p = points.first()
      drawNibStamp(p, width, roundness, nibAngleDeg, color)
      return
    }

    when (brushKind) {
      BrushKind.CHARCOAL_DRY, BrushKind.CHALK_ROUGH -> {
        drawCharcoalCompose(points, width, roundness, angleRad, nibAngleDeg, color, isChalk = brushKind == BrushKind.CHALK_ROUGH)
      }
      BrushKind.BRISTLE_FLAT, BrushKind.BRISTLE_FAN -> {
        drawBristleCompose(points, width, angleRad, color, isFan = brushKind == BrushKind.BRISTLE_FAN)
      }
      BrushKind.INK_TAPER -> {
        drawTaperedInkCompose(points, width, color)
      }
      else -> {
        if (roundness >= 0.92f) {
          val path = buildSmoothPath(points)
          val cap = if (brushKind == BrushKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round
          drawPath(path = path, color = color, style = Stroke(width = width, cap = cap, join = StrokeJoin.Round))
        } else {
          // Stamp rotated elliptical calligraphic nib densely along the stroke curve.
          val samples = samplePolyline(points, stepPx = max(1.1f, width * 0.14f))
          // For translucent highlighter avoid over-darkening overlaps by drawing a slightly thinner ribbon + nib caps
          if (brushKind == BrushKind.HIGHLIGHTER) {
            val path = buildSmoothPath(points)
            drawPath(
              path = path,
              color = color,
              style = Stroke(width = width * (0.45f + roundness * 0.55f), cap = StrokeCap.Square, join = StrokeJoin.Round),
            )
          } else {
            for (pt in samples) {
              drawNibStamp(pt, width, roundness, nibAngleDeg, color)
            }
          }
        }
      }
    }
  }

  private fun DrawScope.drawNibStamp(
    center: Offset,
    width: Float,
    roundness: Float,
    angleDeg: Float,
    color: Color,
  ) {
    val h = (width * roundness).coerceAtLeast(1.2f)
    if (roundness >= 0.96f || kotlin.math.abs(angleDeg) < 0.5f && h >= width * 0.96f) {
      drawCircle(color = color, radius = width / 2f, center = center)
    } else {
      rotate(degrees = angleDeg, pivot = center) {
        drawOval(
          color = color,
          topLeft = Offset(center.x - width / 2f, center.y - h / 2f),
          size = Size(width, h),
        )
      }
    }
  }

  private fun DrawScope.drawTaperedInkCompose(
    points: List<Offset>,
    maxWidth: Float,
    color: Color,
  ) {
    val samples = samplePolyline(points, stepPx = max(1.5f, maxWidth * 0.16f))
    val count = samples.size.coerceAtLeast(1)
    for (i in samples.indices) {
      val t = if (count <= 1) 0.5f else i.toFloat() / (count - 1).toFloat()
      val taper = (sin(t * PI.toFloat())).coerceAtLeast(0.18f)
      val r = (maxWidth * (0.24f + 0.86f * taper)) / 2f
      drawCircle(color = color, radius = r.coerceAtLeast(0.9f), center = samples[i])
    }
  }

  private fun DrawScope.drawCharcoalCompose(
    points: List<Offset>,
    width: Float,
    roundness: Float,
    angleRad: Float,
    angleDeg: Float,
    color: Color,
    isChalk: Boolean,
  ) {
    val step = max(2.2f, width * 0.18f)
    val samples = samplePolyline(points, stepPx = step)
    val cosA = cos(angleRad)
    val sinA = sin(angleRad)
    val halfW = width * 0.52f
    val grains = if (isChalk) 14 else 11

    // Soft textured base ribbon so stroke reads continuously
    val basePath = buildSmoothPath(points)
    drawPath(
      path = basePath,
      color = color.copy(alpha = color.alpha * (if (isChalk) 0.42f else 0.55f)),
      style = Stroke(width = (width * (0.55f + roundness * 0.2f)).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    for (i in samples.indices) {
      val p = samples[i]
      // Core nib smudge
      val coreAlpha = (0.22f + 0.30f * hash01(i * 19 + 3)) * color.alpha
      val coreR = width * (0.28f + 0.14f * hash01(i * 13 + 7))
      drawNibStamp(p, coreR * 2f, (roundness * 0.72f).coerceIn(0.2f, 0.9f), angleDeg, color.copy(alpha = coreAlpha))

      // Dry-brush edge grain & stippled tooth
      for (g in 0 until grains) {
        val r1 = hash01(i * 97 + g * 31 + 11) * 2f - 1f
        val r2 = hash01(i * 73 + g * 43 + 29) * 2f - 1f
        val densityMask = 1f - kotlin.math.abs(r1) * 0.65f
        if (hash01(i * 53 + g * 17 + 5) > densityMask) continue
        val alongNib = r1 * halfW
        val perpNib = r2 * (width * if (isChalk) 0.30f else 0.16f)
        val ox = p.x + alongNib * cosA - perpNib * sinA
        val oy = p.y + alongNib * sinA + perpNib * cosA
        val grainR = (width * (0.04f + 0.08f * hash01(i * 61 + g * 19 + 2))).coerceAtLeast(0.8f)
        val gAlpha = color.alpha * (0.25f + 0.60f * hash01(i * 41 + g * 23 + 7))
        drawCircle(color = color.copy(alpha = gAlpha), radius = grainR, center = Offset(ox, oy))
      }
    }
  }

  private fun DrawScope.drawBristleCompose(
    points: List<Offset>,
    width: Float,
    angleRad: Float,
    color: Color,
    isFan: Boolean,
  ) {
    val strands = if (isFan) 13 else 9
    val cosA = cos(angleRad)
    val sinA = sin(angleRad)
    val halfSpan = width * (if (isFan) 0.58f else 0.45f)
    val strandWidth = (width / strands * (if (isFan) 0.72f else 1.05f)).coerceAtLeast(1.1f)

    for (s in 0 until strands) {
      val frac = if (strands == 1) 0f else (s.toFloat() / (strands - 1).toFloat()) * 2f - 1f
      val jitter = (hash01(s * 37 + 13) - 0.5f) * (width * 0.08f)
      val offsetDist = frac * halfSpan + jitter
      val dx = offsetDist * cosA
      val dy = offsetDist * sinA
      val path = Path()
      val first = points.first()
      path.moveTo(first.x + dx, first.y + dy)
      for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        path.quadraticTo(
          prev.x + dx,
          prev.y + dy,
          (prev.x + curr.x) / 2f + dx,
          (prev.y + curr.y) / 2f + dy,
        )
      }
      val last = points.last()
      path.lineTo(last.x + dx, last.y + dy)
      val sAlpha = color.alpha * (0.45f + 0.50f * hash01(s * 29 + 5))
      drawPath(
        path = path,
        color = color.copy(alpha = sAlpha),
        style = Stroke(width = strandWidth * (0.78f + 0.35f * hash01(s * 17 + 9)), cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }

  /**
   * Matching Android [android.graphics.Canvas] renderer used by PNG/PDF export engine.
   */
  fun drawBrushStrokeAndroid(
    canvas: android.graphics.Canvas,
    points: List<Offset>,
    brushKind: BrushKind,
    colorInt: Int,
    baseAlphaInt: Int,
    strokeWidthPx: Float,
    nibAngleDeg: Float = brushKind.defaultNibAngleDeg,
    nibRoundnessPct: Float = brushKind.defaultNibRoundnessPct,
  ) {
    if (points.isEmpty()) return
    val width = (strokeWidthPx * brushKind.widthMultiplier).coerceAtLeast(1.5f)
    val roundness = nibRoundnessPct.coerceIn(5f, 100f) / 100f
    val alphaInt = (baseAlphaInt * brushKind.defaultAlpha).toInt().coerceIn(0, 255)
    val angleRad = nibAngleDeg * (PI.toFloat() / 180f)
    val paint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        alpha = alphaInt
        style = Paint.Style.FILL
      }

    if (points.size == 1) {
      drawNibStampAndroid(canvas, points.first(), width, roundness, nibAngleDeg, paint)
      return
    }

    when (brushKind) {
      BrushKind.CHARCOAL_DRY, BrushKind.CHALK_ROUGH -> {
        val isChalk = brushKind == BrushKind.CHALK_ROUGH
        val step = max(2.2f, width * 0.18f)
        val samples = samplePolyline(points, stepPx = step)
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val halfW = width * 0.52f
        val grains = if (isChalk) 14 else 11
        val linePaint = Paint(paint).apply {
          style = Paint.Style.STROKE
          strokeWidth = (width * (0.55f + roundness * 0.2f)).coerceAtLeast(1.5f)
          strokeCap = Paint.Cap.ROUND
          strokeJoin = Paint.Join.ROUND
          alpha = (alphaInt * (if (isChalk) 0.42f else 0.55f)).toInt().coerceIn(0, 255)
        }
        canvas.drawPath(buildSmoothAndroidPath(points), linePaint)
        for (i in samples.indices) {
          val p = samples[i]
          paint.alpha = (alphaInt * (0.22f + 0.30f * hash01(i * 19 + 3))).toInt().coerceIn(0, 255)
          val coreR = width * (0.28f + 0.14f * hash01(i * 13 + 7))
          drawNibStampAndroid(canvas, p, coreR * 2f, (roundness * 0.72f).coerceIn(0.2f, 0.9f), nibAngleDeg, paint)
          for (g in 0 until grains) {
            val r1 = hash01(i * 97 + g * 31 + 11) * 2f - 1f
            val r2 = hash01(i * 73 + g * 43 + 29) * 2f - 1f
            val densityMask = 1f - kotlin.math.abs(r1) * 0.65f
            if (hash01(i * 53 + g * 17 + 5) > densityMask) continue
            val alongNib = r1 * halfW
            val perpNib = r2 * (width * if (isChalk) 0.30f else 0.16f)
            val ox = p.x + alongNib * cosA - perpNib * sinA
            val oy = p.y + alongNib * sinA + perpNib * cosA
            val grainR = (width * (0.04f + 0.08f * hash01(i * 61 + g * 19 + 2))).coerceAtLeast(0.8f)
            paint.alpha = (alphaInt * (0.25f + 0.60f * hash01(i * 41 + g * 23 + 7))).toInt().coerceIn(0, 255)
            canvas.drawCircle(ox, oy, grainR, paint)
          }
        }
      }
      BrushKind.BRISTLE_FLAT, BrushKind.BRISTLE_FAN -> {
        val isFan = brushKind == BrushKind.BRISTLE_FAN
        val strands = if (isFan) 13 else 9
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val halfSpan = width * (if (isFan) 0.58f else 0.45f)
        val strandWidth = (width / strands * (if (isFan) 0.72f else 1.05f)).coerceAtLeast(1.1f)
        val sPaint = Paint(paint).apply {
          style = Paint.Style.STROKE
          strokeCap = Paint.Cap.ROUND
          strokeJoin = Paint.Join.ROUND
        }
        for (s in 0 until strands) {
          val frac = if (strands == 1) 0f else (s.toFloat() / (strands - 1).toFloat()) * 2f - 1f
          val jitter = (hash01(s * 37 + 13) - 0.5f) * (width * 0.08f)
          val offsetDist = frac * halfSpan + jitter
          val dx = offsetDist * cosA
          val dy = offsetDist * sinA
          val path = android.graphics.Path()
          val first = points.first()
          path.moveTo(first.x + dx, first.y + dy)
          for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            path.quadTo(prev.x + dx, prev.y + dy, (prev.x + curr.x) / 2f + dx, (prev.y + curr.y) / 2f + dy)
          }
          path.lineTo(points.last().x + dx, points.last().y + dy)
          sPaint.strokeWidth = strandWidth * (0.78f + 0.35f * hash01(s * 17 + 9))
          sPaint.alpha = (alphaInt * (0.45f + 0.50f * hash01(s * 29 + 5))).toInt().coerceIn(0, 255)
          canvas.drawPath(path, sPaint)
        }
      }
      BrushKind.INK_TAPER -> {
        val samples = samplePolyline(points, stepPx = max(1.5f, width * 0.16f))
        val count = samples.size.coerceAtLeast(1)
        for (i in samples.indices) {
          val t = if (count <= 1) 0.5f else i.toFloat() / (count - 1).toFloat()
          val taper = (sin(t * PI.toFloat())).coerceAtLeast(0.18f)
          val r = (width * (0.24f + 0.86f * taper)) / 2f
          canvas.drawCircle(samples[i].x, samples[i].y, r.coerceAtLeast(0.9f), paint)
        }
      }
      else -> {
        if (roundness >= 0.92f || brushKind == BrushKind.HIGHLIGHTER) {
          val sPaint = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (brushKind == BrushKind.HIGHLIGHTER) width * (0.45f + roundness * 0.55f) else width
            strokeCap = if (brushKind == BrushKind.HIGHLIGHTER) Paint.Cap.SQUARE else Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
          }
          canvas.drawPath(buildSmoothAndroidPath(points), sPaint)
        } else {
          val samples = samplePolyline(points, stepPx = max(1.1f, width * 0.14f))
          for (pt in samples) {
            drawNibStampAndroid(canvas, pt, width, roundness, nibAngleDeg, paint)
          }
        }
      }
    }
  }

  private fun drawNibStampAndroid(
    canvas: android.graphics.Canvas,
    center: Offset,
    width: Float,
    roundness: Float,
    angleDeg: Float,
    paint: Paint,
  ) {
    val h = (width * roundness).coerceAtLeast(1.2f)
    if (roundness >= 0.96f) {
      canvas.drawCircle(center.x, center.y, width / 2f, paint)
    } else {
      canvas.save()
      canvas.rotate(angleDeg, center.x, center.y)
      canvas.drawOval(RectF(center.x - width / 2f, center.y - h / 2f, center.x + width / 2f, center.y + h / 2f), paint)
      canvas.restore()
    }
  }

  private fun buildSmoothPath(points: List<Offset>): Path =
    Path().apply {
      val first = points.first()
      moveTo(first.x, first.y)
      for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
      }
      val last = points.last()
      lineTo(last.x, last.y)
    }

  private fun buildSmoothAndroidPath(points: List<Offset>): android.graphics.Path =
    android.graphics.Path().apply {
      val first = points.first()
      moveTo(first.x, first.y)
      for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        quadTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
      }
      val last = points.last()
      lineTo(last.x, last.y)
    }

  private fun samplePolyline(points: List<Offset>, stepPx: Float): List<Offset> {
    if (points.size <= 1) return points
    val step = stepPx.coerceAtLeast(0.8f)
    val result = ArrayList<Offset>(points.size * 3)
    result.add(points.first())
    for (i in 1 until points.size) {
      val a = points[i - 1]
      val b = points[i]
      val dist = hypot(b.x - a.x, b.y - a.y)
      val segs = (dist / step).toInt().coerceIn(1, 80)
      for (s in 1..segs) {
        val t = s.toFloat() / segs.toFloat()
        result.add(Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t))
      }
    }
    return result
  }
}
