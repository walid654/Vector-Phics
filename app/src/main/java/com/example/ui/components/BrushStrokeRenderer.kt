package com.example.ui.components

import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.BrushKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object BrushStrokeRenderer {

  data class CubicSegment(
    val p0: Offset,
    val c1: Offset,
    val c2: Offset,
    val p3: Offset,
  )

  private data class SpineSample(
    val pos: Offset,
    val tangent: Offset,
  )

  private fun hash01(seed: Int): Float {
    var x = seed * 374761393 + 668265263
    x = (x xor (x ushr 13)) * 1274126177
    x = x xor (x ushr 16)
    return ((x ushr 1) and 0x7FFFFFFF).toFloat() / Int.MAX_VALUE.toFloat()
  }

  /**
   * Adobe Illustrator-style automatic post-stroke smoothing applied the moment a freehand stroke
   * finishes. During active dragging the live stroke tracks the finger directly; on release this
   * removes hand tremor/jitter via corner-preserving Taubin curve fairing and Ramer-Douglas-Peucker
   * anchor reduction so committed strokes become silky smooth true cubic Bezier curves at any zoom.
   */
  fun smoothDrawnStroke(
    rawPoints: List<Offset>,
    effectiveStrokeWidth: Float,
  ): List<Offset> {
    if (rawPoints.size <= 2) return rawPoints

    val dedup = ArrayList<Offset>(rawPoints.size)
    dedup.add(rawPoints.first())
    for (i in 1 until rawPoints.lastIndex) {
      val prev = dedup.last()
      val curr = rawPoints[i]
      if (hypot(curr.x - prev.x, curr.y - prev.y) >= 0.4f) {
        dedup.add(curr)
      }
    }
    val lastRaw = rawPoints.last()
    if (hypot(lastRaw.x - dedup.last().x, lastRaw.y - dedup.last().y) >= 0.4f || dedup.size == 1) {
      dedup.add(lastRaw)
    } else {
      dedup[dedup.lastIndex] = lastRaw
    }
    if (dedup.size <= 2) return dedup

    var totalLen = 0f
    for (i in 1 until dedup.size) {
      totalLen += hypot(dedup[i].x - dedup[i - 1].x, dedup[i].y - dedup[i - 1].y)
    }
    if (totalLen < 2.0f) {
      return listOf(dedup.first(), dedup.last())
    }

    // Uniform arc-length resampling so fast/slow drawing segments receive balanced smoothing
    val resampleStep = (totalLen / 280f).coerceIn(1.5f, 4.0f)
    val resampled = samplePolyline(dedup, resampleStep)
    if (resampled.size <= 2) return resampled

    // Compute cumulative arc lengths on resampled curve
    val cumDist = FloatArray(resampled.size)
    for (i in 1 until resampled.size) {
      cumDist[i] = cumDist[i - 1] + hypot(
        resampled[i].x - resampled[i - 1].x,
        resampled[i].y - resampled[i - 1].y,
      )
    }

    // Detect intentional sharp corners over an 18px chord window (ignores hand tremor zig-zags)
    val cornerFlag = BooleanArray(resampled.size)
    val cornerCos = FloatArray(resampled.size) { 1f }
    val chordWindow = min(18f, totalLen * 0.18f).coerceAtLeast(6f)
    val endGuard = min(16f, totalLen * 0.12f)
    for (i in 1 until resampled.lastIndex) {
      val s = cumDist[i]
      if (s < endGuard || totalLen - s < endGuard) continue
      var bIdx = i
      while (bIdx > 0 && s - cumDist[bIdx] < chordWindow) bIdx--
      var fIdx = i
      while (fIdx < resampled.lastIndex && cumDist[fIdx] - s < chordWindow) fIdx++
      val v1x = resampled[i].x - resampled[bIdx].x
      val v1y = resampled[i].y - resampled[bIdx].y
      val v2x = resampled[fIdx].x - resampled[i].x
      val v2y = resampled[fIdx].y - resampled[i].y
      val l1 = hypot(v1x, v1y)
      val l2 = hypot(v2x, v2y)
      if (l1 > 1e-3f && l2 > 1e-3f) {
        val dot = (v1x * v2x + v1y * v2y) / (l1 * l2)
        cornerCos[i] = dot
      }
    }
    // Keep only local sharpest vertices with true directional reversal (turn > ~100 deg)
    for (i in 2 until resampled.lastIndex - 1) {
      val d = cornerCos[i]
      if (d < -0.17f && d <= cornerCos[i - 1] && d <= cornerCos[i + 1]) {
        cornerFlag[i] = true
      }
    }

    // Corner-preserving Taubin curve fairing (eliminates wobble without shrinking arcs)
    val pts = resampled.toMutableList()
    val tmp = MutableList(pts.size) { pts[it] }
    fun taubinPass(factor: Float) {
      tmp[0] = pts[0]
      tmp[pts.lastIndex] = pts.last()
      for (i in 1 until pts.lastIndex) {
        if (cornerFlag[i]) {
          tmp[i] = pts[i]
        } else {
          val avgX = (pts[i - 1].x + pts[i + 1].x) * 0.5f
          val avgY = (pts[i - 1].y + pts[i + 1].y) * 0.5f
          tmp[i] = Offset(
            pts[i].x + factor * (avgX - pts[i].x),
            pts[i].y + factor * (avgY - pts[i].y),
          )
        }
      }
      for (i in pts.indices) pts[i] = tmp[i]
    }

    repeat(14) {
      taubinPass(0.50f)
      taubinPass(-0.48f)
    }
    // 2 gentle Laplacian passes for guaranteed sub-pixel continuity
    repeat(2) {
      taubinPass(0.50f)
    }

    // Corner-preserving Ramer-Douglas-Peucker simplification into clean curve anchors
    val baseEps = (effectiveStrokeWidth * 0.22f).coerceIn(3.5f, 8.5f)
    val eps = min(baseEps, (totalLen * 0.04f).coerceAtLeast(1.2f))

    val pinnedIndices = ArrayList<Int>()
    pinnedIndices.add(0)
    for (i in 1 until pts.lastIndex) {
      if (cornerFlag[i]) pinnedIndices.add(i)
    }
    pinnedIndices.add(pts.lastIndex)

    val simplified = ArrayList<Offset>()
    val simplifiedCorner = ArrayList<Boolean>()
    simplified.add(pts[0])
    simplifiedCorner.add(false)

    for (seg in 0 until pinnedIndices.lastIndex) {
      val sIdx = pinnedIndices[seg]
      val eIdx = pinnedIndices[seg + 1]
      val keep = BooleanArray(pts.size)
      rdpMark(pts, sIdx, eIdx, eps, keep)
      for (i in (sIdx + 1)..eIdx) {
        if (keep[i] || i == eIdx) {
          simplified.add(pts[i])
          simplifiedCorner.add(cornerFlag[i] && i != pts.lastIndex)
        }
      }
    }

    if (simplified.size <= 2) return simplified

    // Remove tight adjacent non-corner clusters so Catmull-Rom tangents stay evenly conditioned
    val minSpacing = max(2.0f, eps * 0.6f)
    val cleaned = ArrayList<Offset>(simplified.size)
    cleaned.add(simplified.first())
    for (i in 1 until simplified.lastIndex) {
      val pt = simplified[i]
      val prev = cleaned.last()
      val nextDist = hypot(simplified.last().x - pt.x, simplified.last().y - pt.y)
      if (simplifiedCorner[i] || (hypot(pt.x - prev.x, pt.y - prev.y) >= minSpacing && nextDist >= minSpacing * 0.5f)) {
        cleaned.add(pt)
      }
    }
    cleaned.add(simplified.last())
    return cleaned
  }

  private fun rdpMark(
    pts: List<Offset>,
    start: Int,
    end: Int,
    eps: Float,
    keep: BooleanArray,
  ) {
    if (end - start <= 1) return
    val a = pts[start]
    val b = pts[end]
    val dx = b.x - a.x
    val dy = b.y - a.y
    val lenSq = dx * dx + dy * dy
    var maxDist = -1f
    var maxIdx = -1
    for (i in (start + 1) until end) {
      val p = pts[i]
      val dist =
        if (lenSq < 1e-6f) {
          hypot(p.x - a.x, p.y - a.y)
        } else {
          abs(dx * (a.y - p.y) - (a.x - p.x) * dy) / sqrt(lenSq)
        }
      if (dist > maxDist) {
        maxDist = dist
        maxIdx = i
      }
    }
    if (maxDist > eps && maxIdx != -1) {
      keep[maxIdx] = true
      rdpMark(pts, start, maxIdx, eps, keep)
      rdpMark(pts, maxIdx, end, eps, keep)
    }
  }

  /**
   * Converts curve anchor points into true Centripetal Catmull-Rom (alpha = 0.5) Cubic Bezier
   * segments, splitting cleanly only at deliberate sharp corners (> 100 deg reversals).
   */
  fun buildCatmullRomCubics(points: List<Offset>): List<CubicSegment> {
    if (points.size < 2) return emptyList()
    if (points.size == 2) {
      val a = points[0]
      val b = points[1]
      val c1 = Offset(a.x + (b.x - a.x) / 3f, a.y + (b.y - a.y) / 3f)
      val c2 = Offset(a.x + (b.x - a.x) * (2f / 3f), a.y + (b.y - a.y) * (2f / 3f))
      return listOf(CubicSegment(a, c1, c2, b))
    }

    // Identify deliberate sharp corners so smooth loops stay G1 while sharp 'V' vertices stay crisp
    val splitCorners = ArrayList<Int>()
    for (i in 1 until points.lastIndex) {
      val a = points[i - 1]
      val b = points[i]
      val c = points[i + 1]
      val dx1 = b.x - a.x
      val dy1 = b.y - a.y
      val dx2 = c.x - b.x
      val dy2 = c.y - b.y
      val l1 = hypot(dx1, dy1)
      val l2 = hypot(dx2, dy2)
      if (l1 >= 1.5f && l2 >= 1.5f) {
        val dot = (dx1 * dx2 + dy1 * dy2) / (l1 * l2)
        if (dot < -0.22f) {
          splitCorners.add(i)
        }
      }
    }

    val chains = ArrayList<List<Offset>>()
    var startIdx = 0
    for (cIdx in splitCorners) {
      if (cIdx > startIdx) {
        chains.add(points.subList(startIdx, cIdx + 1))
      }
      startIdx = cIdx
    }
    if (startIdx < points.lastIndex) {
      chains.add(points.subList(startIdx, points.size))
    }

    val segments = ArrayList<CubicSegment>(points.size)
    for (chain in chains) {
      if (chain.size < 2) continue
      if (chain.size == 2) {
        val a = chain[0]
        val b = chain[1]
        segments.add(
          CubicSegment(
            p0 = a,
            c1 = Offset(a.x + (b.x - a.x) / 3f, a.y + (b.y - a.y) / 3f),
            c2 = Offset(a.x + (b.x - a.x) * (2f / 3f), a.y + (b.y - a.y) * (2f / 3f)),
            p3 = b,
          )
        )
        continue
      }
      val phantomStart = Offset(chain[0].x * 2f - chain[1].x, chain[0].y * 2f - chain[1].y)
      val phantomEnd = Offset(
        chain.last().x * 2f - chain[chain.lastIndex - 1].x,
        chain.last().y * 2f - chain[chain.lastIndex - 1].y,
      )
      for (i in 0 until chain.lastIndex) {
        val p0 = if (i == 0) phantomStart else chain[i - 1]
        val p1 = chain[i]
        val p2 = chain[i + 1]
        val p3 = if (i + 1 == chain.lastIndex) phantomEnd else chain[i + 2]

        val d1 = hypot(p1.x - p0.x, p1.y - p0.y).coerceAtLeast(1e-3f)
        val d2 = hypot(p2.x - p1.x, p2.y - p1.y).coerceAtLeast(1e-3f)
        val d3 = hypot(p3.x - p2.x, p3.y - p2.y).coerceAtLeast(1e-3f)

        val u1 = sqrt(d1)
        val u2 = sqrt(d2)
        val u3 = sqrt(d3)

        var m1x = u2 * ((p1.x - p0.x) / u1 - (p2.x - p0.x) / (u1 + u2) + (p2.x - p1.x) / u2)
        var m1y = u2 * ((p1.y - p0.y) / u1 - (p2.y - p0.y) / (u1 + u2) + (p2.y - p1.y) / u2)
        var m2x = u2 * ((p2.x - p1.x) / u2 - (p3.x - p1.x) / (u2 + u3) + (p3.x - p2.x) / u3)
        var m2y = u2 * ((p2.y - p1.y) / u2 - (p3.y - p1.y) / (u2 + u3) + (p3.y - p2.y) / u3)

        val maxHandle = d2 * 0.65f * 3f
        val m1Len = hypot(m1x, m1y)
        if (m1Len > maxHandle && m1Len > 1e-4f) {
          val s = maxHandle / m1Len
          m1x *= s
          m1y *= s
        }
        val m2Len = hypot(m2x, m2y)
        if (m2Len > maxHandle && m2Len > 1e-4f) {
          val s = maxHandle / m2Len
          m2x *= s
          m2y *= s
        }

        val c1 = Offset(p1.x + m1x / 3f, p1.y + m1y / 3f)
        val c2 = Offset(p2.x - m2x / 3f, p2.y - m2y / 3f)
        segments.add(CubicSegment(p1, c1, c2, p2))
      }
    }
    return segments
  }

  private fun sampleCubicSpineWithTangents(points: List<Offset>, stepPx: Float): List<SpineSample> {
    val cubics = buildCatmullRomCubics(points)
    if (cubics.isEmpty()) return emptyList()

    val samples = ArrayList<SpineSample>(cubics.size * 16)
    val safeStep = stepPx.coerceIn(0.8f, 3.0f)
    val perSegCap = (2200 / cubics.size.coerceAtLeast(1)).coerceIn(6, 48)

    for (segIdx in cubics.indices) {
      val seg = cubics[segIdx]
      val chord = hypot(seg.p3.x - seg.p0.x, seg.p3.y - seg.p0.y)
      val ctrlLen =
        hypot(seg.c1.x - seg.p0.x, seg.c1.y - seg.p0.y) +
          hypot(seg.c2.x - seg.c1.x, seg.c2.y - seg.c1.y) +
          hypot(seg.p3.x - seg.c2.x, seg.p3.y - seg.c2.y)
      val approxLen = max(chord, ctrlLen * 0.85f)
      val steps = (approxLen / safeStep).toInt().coerceIn(6, perSegCap)
      val startStep = if (segIdx == 0) 0 else 1

      for (s in startStep..steps) {
        val t = s.toFloat() / steps.toFloat()
        val mt = 1f - t
        val mt2 = mt * mt
        val t2 = t * t

        val b0 = mt2 * mt
        val b1 = 3f * mt2 * t
        val b2 = 3f * mt * t2
        val b3 = t2 * t
        val pos = Offset(
          b0 * seg.p0.x + b1 * seg.c1.x + b2 * seg.c2.x + b3 * seg.p3.x,
          b0 * seg.p0.y + b1 * seg.c1.y + b2 * seg.c2.y + b3 * seg.p3.y,
        )

        val d1x = seg.c1.x - seg.p0.x
        val d1y = seg.c1.y - seg.p0.y
        val d2x = seg.c2.x - seg.c1.x
        val d2y = seg.c2.y - seg.c1.y
        val d3x = seg.p3.x - seg.c2.x
        val d3y = seg.p3.y - seg.c2.y

        var tx = 3f * mt2 * d1x + 6f * mt * t * d2x + 3f * t2 * d3x
        var ty = 3f * mt2 * d1y + 6f * mt * t * d2y + 3f * t2 * d3y
        var tLen = hypot(tx, ty)
        if (tLen < 1e-4f) {
          tx = seg.p3.x - seg.p0.x
          ty = seg.p3.y - seg.p0.y
          tLen = hypot(tx, ty).coerceAtLeast(1e-4f)
        }
        val tangent = Offset(tx / tLen, ty / tLen)
        if (samples.isEmpty() || hypot(pos.x - samples.last().pos.x, pos.y - samples.last().pos.y) >= 0.15f) {
          samples.add(SpineSample(pos, tangent))
        }
      }
    }
    return samples
  }

  /**
   * Renders a freehand brush stroke on a Compose [DrawScope].
   * When [isLivePreview] is true (while dragging), tracks raw touch points directly;
   * committed strokes render with true Centripetal Catmull-Rom cubic Bezier splines and
   * smooth Minkowski calligraphic elliptical nib envelopes so zoomed edges remain razor-sharp.
   */
  fun DrawScope.drawBrushStroke(
    points: List<Offset>,
    brushKind: BrushKind,
    baseColor: Color,
    strokeWidthPx: Float,
    nibAngleDeg: Float = brushKind.defaultNibAngleDeg,
    nibRoundnessPct: Float = brushKind.defaultNibRoundnessPct,
    isLivePreview: Boolean = false,
  ) {
    if (points.isEmpty()) return
    val width = (strokeWidthPx * brushKind.widthMultiplier).coerceAtLeast(1.5f)
    val roundness = nibRoundnessPct.coerceIn(1f, 100f) / 100f
    val color = baseColor.copy(alpha = (baseColor.alpha * brushKind.defaultAlpha).coerceIn(0f, 1f))
    val angleRad = -nibAngleDeg * (PI.toFloat() / 180f)

    if (points.size == 1) {
      drawNibStamp(points.first(), width, roundness, nibAngleDeg, color)
      return
    }

    if (isLivePreview) {
      drawLivePreviewCompose(points, brushKind, color, width, roundness, angleRad, nibAngleDeg)
      return
    }

    when (brushKind) {
      BrushKind.CHARCOAL_DRY, BrushKind.CHALK_ROUGH -> {
        drawCharcoalCompose(
          points = points,
          width = width,
          roundness = roundness,
          angleRad = angleRad,
          angleDeg = nibAngleDeg,
          color = color,
          isChalk = brushKind == BrushKind.CHALK_ROUGH,
        )
      }
      BrushKind.BRISTLE_FLAT, BrushKind.BRISTLE_FAN -> {
        drawBristleCompose(points, width, angleRad, color, isFan = brushKind == BrushKind.BRISTLE_FAN)
      }
      BrushKind.INK_TAPER -> {
        val outline = buildTaperedInkEnvelope(points, width)
        if (outline != null) {
          drawPath(path = outline.toComposePath(), color = color)
        } else {
          drawCircle(color = color, radius = width * 0.2f, center = points.first())
        }
      }
      else -> {
        if (roundness >= 0.96f) {
          val path = buildCubicComposePath(points)
          val cap = if (brushKind == BrushKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round
          drawPath(path = path, color = color, style = Stroke(width = width, cap = cap, join = StrokeJoin.Round))
        } else {
          val outline = buildCalligraphicEnvelope(points, width, roundness, nibAngleDeg)
          if (outline != null) {
            drawPath(path = outline.toComposePath(), color = color)
          } else {
            drawNibStamp(points.first(), width, roundness, nibAngleDeg, color)
          }
        }
      }
    }
  }

  private fun DrawScope.drawLivePreviewCompose(
    points: List<Offset>,
    brushKind: BrushKind,
    color: Color,
    width: Float,
    roundness: Float,
    angleRad: Float,
    angleDeg: Float,
  ) {
    when (brushKind) {
      BrushKind.BRISTLE_FLAT, BrushKind.BRISTLE_FAN -> {
        val isFan = brushKind == BrushKind.BRISTLE_FAN
        val strands = if (isFan) 9 else 7
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        val halfSpan = width * (if (isFan) 0.58f else 0.45f)
        val strandWidth = (width / strands * (if (isFan) 0.72f else 1.05f)).coerceAtLeast(1.1f)
        for (s in 0 until strands) {
          val frac = if (strands == 1) 0f else (s.toFloat() / (strands - 1).toFloat()) * 2f - 1f
          val offDist = frac * halfSpan
          val dx = offDist * cosA
          val dy = offDist * sinA
          val path = Path().apply {
            moveTo(points.first().x + dx, points.first().y + dy)
            for (i in 1 until points.size) {
              lineTo(points[i].x + dx, points[i].y + dy)
            }
          }
          drawPath(
            path = path,
            color = color.copy(alpha = color.alpha * 0.65f),
            style = Stroke(width = strandWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }
      }
      BrushKind.INK_TAPER -> {
        val outline = buildTaperedInkEnvelope(points, width, useCubic = false)
        if (outline != null) {
          drawPath(path = outline.toComposePath(), color = color)
        } else {
          drawCircle(color = color, radius = width * 0.2f, center = points.first())
        }
      }
      else -> {
        if (roundness < 0.96f) {
          val outline = buildCalligraphicEnvelope(points, width, roundness, angleDeg, useCubic = false)
          if (outline != null) {
            drawPath(path = outline.toComposePath(), color = color)
          } else {
            drawNibStamp(points.last(), width, roundness, angleDeg, color)
          }
        } else {
          // Direct raw polyline preview while dragging (shows authentic hand wobble before auto-smoothing on release)
          val rawPath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
              lineTo(points[i].x, points[i].y)
            }
          }
          val cap = if (brushKind == BrushKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round
          drawPath(
            path = rawPath,
            color = color,
            style = Stroke(width = width, cap = cap, join = StrokeJoin.Round),
          )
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
    if (roundness >= 0.96f || (abs(angleDeg) < 0.5f && h >= width * 0.96f)) {
      drawCircle(color = color, radius = width / 2f, center = center)
    } else {
      rotate(degrees = -angleDeg, pivot = center) {
        drawOval(
          color = color,
          topLeft = Offset(center.x - width / 2f, center.y - h / 2f),
          size = Size(width, h),
        )
      }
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
    val step = max(1.8f, width * 0.16f)
    val samples = sampleCubicSpineWithTangents(points, stepPx = step)
    val cosA = cos(angleRad)
    val sinA = sin(angleRad)
    val halfW = width * 0.52f
    val grains = if (isChalk) 14 else 11

    val basePath = buildCubicComposePath(points)
    drawPath(
      path = basePath,
      color = color.copy(alpha = color.alpha * (if (isChalk) 0.42f else 0.55f)),
      style = Stroke(width = (width * (0.55f + roundness * 0.2f)).coerceAtLeast(1.5f), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    for (i in samples.indices) {
      val p = samples[i].pos
      val coreAlpha = (0.22f + 0.30f * hash01(i * 19 + 3)) * color.alpha
      val coreR = width * (0.28f + 0.14f * hash01(i * 13 + 7))
      drawNibStamp(p, coreR * 2f, (roundness * 0.72f).coerceIn(0.2f, 0.9f), angleDeg, color.copy(alpha = coreAlpha))

      for (g in 0 until grains) {
        val r1 = hash01(i * 97 + g * 31 + 11) * 2f - 1f
        val r2 = hash01(i * 73 + g * 43 + 29) * 2f - 1f
        val densityMask = 1f - abs(r1) * 0.65f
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
    val cubics = buildCatmullRomCubics(points)
    if (cubics.isEmpty()) return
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
      val path = Path().apply {
        moveTo(cubics.first().p0.x + dx, cubics.first().p0.y + dy)
        for (seg in cubics) {
          cubicTo(
            seg.c1.x + dx,
            seg.c1.y + dy,
            seg.c2.x + dx,
            seg.c2.y + dy,
            seg.p3.x + dx,
            seg.p3.y + dy,
          )
        }
      }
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
    val roundness = nibRoundnessPct.coerceIn(1f, 100f) / 100f
    val alphaInt = (baseAlphaInt * brushKind.defaultAlpha).toInt().coerceIn(0, 255)
    val angleRad = -nibAngleDeg * (PI.toFloat() / 180f)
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
        val step = max(1.8f, width * 0.16f)
        val samples = sampleCubicSpineWithTangents(points, stepPx = step)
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
        canvas.drawPath(buildCubicAndroidPath(points), linePaint)
        for (i in samples.indices) {
          val p = samples[i].pos
          paint.alpha = (alphaInt * (0.22f + 0.30f * hash01(i * 19 + 3))).toInt().coerceIn(0, 255)
          val coreR = width * (0.28f + 0.14f * hash01(i * 13 + 7))
          drawNibStampAndroid(canvas, p, coreR * 2f, (roundness * 0.72f).coerceIn(0.2f, 0.9f), nibAngleDeg, paint)
          for (g in 0 until grains) {
            val r1 = hash01(i * 97 + g * 31 + 11) * 2f - 1f
            val r2 = hash01(i * 73 + g * 43 + 29) * 2f - 1f
            val densityMask = 1f - abs(r1) * 0.65f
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
        val cubics = buildCatmullRomCubics(points)
        if (cubics.isEmpty()) return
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
          val path = android.graphics.Path().apply {
            moveTo(cubics.first().p0.x + dx, cubics.first().p0.y + dy)
            for (seg in cubics) {
              cubicTo(
                seg.c1.x + dx,
                seg.c1.y + dy,
                seg.c2.x + dx,
                seg.c2.y + dy,
                seg.p3.x + dx,
                seg.p3.y + dy,
              )
            }
          }
          sPaint.strokeWidth = strandWidth * (0.78f + 0.35f * hash01(s * 17 + 9))
          sPaint.alpha = (alphaInt * (0.45f + 0.50f * hash01(s * 29 + 5))).toInt().coerceIn(0, 255)
          canvas.drawPath(path, sPaint)
        }
      }
      BrushKind.INK_TAPER -> {
        val outline = buildTaperedInkEnvelope(points, width)
        if (outline != null) {
          canvas.drawPath(outline.toAndroidPath(), paint)
        } else {
          canvas.drawCircle(points.first().x, points.first().y, width * 0.2f, paint)
        }
      }
      else -> {
        if (roundness >= 0.96f) {
          val sPaint = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
            strokeCap = if (brushKind == BrushKind.HIGHLIGHTER) Paint.Cap.SQUARE else Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
          }
          canvas.drawPath(buildCubicAndroidPath(points), sPaint)
        } else {
          val outline = buildCalligraphicEnvelope(points, width, roundness, nibAngleDeg)
          if (outline != null) {
            canvas.drawPath(outline.toAndroidPath(), paint)
          } else {
            drawNibStampAndroid(canvas, points.first(), width, roundness, nibAngleDeg, paint)
          }
        }
      }
    }
  }

  /**
   * Returns closed contour points when [brushKind] renders as a filled vector outline
   * (calligraphic nib or tapered ink), or `null` when it renders as a round cubic centerline.
   */
  fun buildOutlineContourPoints(
    points: List<Offset>,
    brushKind: BrushKind,
    strokeWidthPx: Float,
    nibAngleDeg: Float = brushKind.defaultNibAngleDeg,
    nibRoundnessPct: Float = brushKind.defaultNibRoundnessPct,
  ): List<Offset>? {
    if (points.size < 2) return null
    val width = (strokeWidthPx * brushKind.widthMultiplier).coerceAtLeast(1.5f)
    val roundness = nibRoundnessPct.coerceIn(1f, 100f) / 100f
    return when {
      brushKind == BrushKind.INK_TAPER -> buildTaperedInkEnvelope(points, width)?.points
      brushKind != BrushKind.CHARCOAL_DRY &&
        brushKind != BrushKind.CHALK_ROUGH &&
        brushKind != BrushKind.BRISTLE_FLAT &&
        brushKind != BrushKind.BRISTLE_FAN &&
        roundness < 0.96f -> buildCalligraphicEnvelope(points, width, roundness, nibAngleDeg)?.points
      else -> null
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
      canvas.rotate(-angleDeg, center.x, center.y)
      canvas.drawOval(RectF(center.x - width / 2f, center.y - h / 2f, center.x + width / 2f, center.y + h / 2f), paint)
      canvas.restore()
    }
  }

  private class EnvelopeContour(val points: List<Offset>) {
    fun toComposePath(): Path =
      Path().apply {
        fillType = PathFillType.NonZero
        if (points.size < 3) return@apply
        val mid0 = Offset((points.last().x + points.first().x) * 0.5f, (points.last().y + points.first().y) * 0.5f)
        moveTo(mid0.x, mid0.y)
        for (i in points.indices) {
          val curr = points[i]
          val next = points[(i + 1) % points.size]
          quadraticTo(curr.x, curr.y, (curr.x + next.x) * 0.5f, (curr.y + next.y) * 0.5f)
        }
        close()
      }

    fun toAndroidPath(): android.graphics.Path =
      android.graphics.Path().apply {
        fillType = android.graphics.Path.FillType.WINDING
        if (points.size < 3) return@apply
        val mid0x = (points.last().x + points.first().x) * 0.5f
        val mid0y = (points.last().y + points.first().y) * 0.5f
        moveTo(mid0x, mid0y)
        for (i in points.indices) {
          val curr = points[i]
          val next = points[(i + 1) % points.size]
          quadTo(curr.x, curr.y, (curr.x + next.x) * 0.5f, (curr.y + next.y) * 0.5f)
        }
        close()
      }
  }

  private fun appendNonFoldedSidePoint(
    sidePts: MutableList<Offset>,
    candidate: Offset,
    tangent: Offset,
  ) {
    val prev = sidePts.lastOrNull()
    if (prev != null) {
      val dx = candidate.x - prev.x
      val dy = candidate.y - prev.y
      // Avoid tiny inner-corner cusps when stroke curvature is tighter than half-width
      if (dx * tangent.x + dy * tangent.y < -0.5f && hypot(dx, dy) < 18f) {
        return
      }
    }
    sidePts.add(candidate)
  }

  private fun samplePolylineWithTangents(points: List<Offset>, stepPx: Float): List<SpineSample> {
    val sampled = samplePolyline(points, stepPx)
    if (sampled.size < 2) return emptyList()
    val clean = ArrayList<Offset>(sampled.size)
    clean.add(sampled.first())
    for (i in 1 until sampled.lastIndex) {
      val prev = clean.last()
      val pt = sampled[i]
      if (hypot(pt.x - prev.x, pt.y - prev.y) >= 0.25f) {
        clean.add(pt)
      }
    }
    if (hypot(sampled.last().x - clean.last().x, sampled.last().y - clean.last().y) >= 0.25f) {
      clean.add(sampled.last())
    } else if (clean.size >= 2) {
      clean[clean.lastIndex] = sampled.last()
    }
    val n = clean.size
    if (n < 2) return emptyList()
    val result = ArrayList<SpineSample>(n)
    for (i in 0 until n) {
      val prev = clean[(i - 1).coerceAtLeast(0)]
      val next = clean[(i + 1).coerceAtMost(n - 1)]
      val dx = next.x - prev.x
      val dy = next.y - prev.y
      val len = hypot(dx, dy).coerceAtLeast(1e-4f)
      result.add(SpineSample(clean[i], Offset(dx / len, dy / len)))
    }
    return result
  }

  /**
   * Builds a single seamless vector polygon via exact Minkowski ellipse support points along
   * analytical cubic Bezier spine tangents (or fast polyline tangents during live dragging),
   * preventing sawtooth scalloping and inner-bend cusps.
   */
  private fun buildCalligraphicEnvelope(
    points: List<Offset>,
    width: Float,
    roundness: Float,
    angleDeg: Float,
    useCubic: Boolean = true,
  ): EnvelopeContour? {
    val step = max(0.9f, (width * 0.06f).coerceAtMost(1.8f))
    val spine =
      if (useCubic) sampleCubicSpineWithTangents(points, stepPx = step)
      else samplePolylineWithTangents(points, stepPx = max(1.6f, step * 1.4f))
    if (spine.size < 2) return null

    val a = (width * 0.5f).coerceAtLeast(0.75f)
    val b = (width * roundness * 0.5f).coerceAtLeast(0.6f)
    val angleRad = -angleDeg * (PI.toFloat() / 180f)
    val e1x = cos(angleRad)
    val e1y = sin(angleRad)
    val e2x = -e1y
    val e2y = e1x

    fun support(nx: Float, ny: Float): Offset {
      val d1 = nx * e1x + ny * e1y
      val d2 = nx * e2x + ny * e2y
      val denom = sqrt(a * a * d1 * d1 + b * b * d2 * d2).coerceAtLeast(1e-4f)
      val sx = (a * a * d1 * e1x + b * b * d2 * e2x) / denom
      val sy = (a * a * d1 * e1y + b * b * d2 * e2y) / denom
      return Offset(sx, sy)
    }

    val leftPts = ArrayList<Offset>(spine.size + 16)
    val rightPts = ArrayList<Offset>(spine.size + 16)

    for (i in spine.indices) {
      val p = spine[i].pos
      val t = spine[i].tangent
      val nx = -t.y
      val ny = t.x

      if (i > 0) {
        val pt = spine[i - 1].tangent
        val pnx = -pt.y
        val pny = pt.x
        val dot = pnx * nx + pny * ny
        if (dot < 0.97f) {
          val cross = pt.x * t.y - pt.y * t.x
          val arcSteps = 6
          for (k in 1 until arcSteps) {
            val f = k.toFloat() / arcSteps.toFloat()
            val lnx = pnx + (nx - pnx) * f
            val lny = pny + (ny - pny) * f
            val lLen = hypot(lnx, lny).coerceAtLeast(1e-4f)
            val ux = lnx / lLen
            val uy = lny / lLen
            val off = support(ux, uy)
            if (cross < 0f) {
              appendNonFoldedSidePoint(leftPts, Offset(p.x + off.x, p.y + off.y), t)
            } else {
              appendNonFoldedSidePoint(rightPts, Offset(p.x - off.x, p.y - off.y), t)
            }
          }
        }
      }

      val sOff = support(nx, ny)
      appendNonFoldedSidePoint(leftPts, Offset(p.x + sOff.x, p.y + sOff.y), t)
      appendNonFoldedSidePoint(rightPts, Offset(p.x - sOff.x, p.y - sOff.y), t)
    }

    val capSteps = 16
    val contour = ArrayList<Offset>(leftPts.size + rightPts.size + capSteps * 2 + 2)
    contour.addAll(leftPts)

    val pEnd = spine.last().pos
    val tEnd = spine.last().tangent
    val nEnd = Offset(-tEnd.y, tEnd.x)
    for (k in 1 until capSteps) {
      val phi = (k.toFloat() / capSteps.toFloat()) * PI.toFloat()
      val c = cos(phi)
      val s = sin(phi)
      val ux = nEnd.x * c + tEnd.x * s
      val uy = nEnd.y * c + tEnd.y * s
      val off = support(ux, uy)
      contour.add(Offset(pEnd.x + off.x, pEnd.y + off.y))
    }

    for (i in rightPts.indices.reversed()) {
      contour.add(rightPts[i])
    }

    val pStart = spine.first().pos
    val tStart = spine.first().tangent
    val nStart = Offset(-tStart.y, tStart.x)
    for (k in 1 until capSteps) {
      val phi = (k.toFloat() / capSteps.toFloat()) * PI.toFloat()
      val c = cos(phi)
      val s = sin(phi)
      val ux = -nStart.x * c - tStart.x * s
      val uy = -nStart.y * c - tStart.y * s
      val off = support(ux, uy)
      contour.add(Offset(pStart.x + off.x, pStart.y + off.y))
    }

    return EnvelopeContour(contour)
  }

  private fun buildTaperedInkEnvelope(
    points: List<Offset>,
    maxWidth: Float,
    useCubic: Boolean = true,
  ): EnvelopeContour? {
    val step = max(0.9f, (maxWidth * 0.06f).coerceAtMost(1.8f))
    val spine =
      if (useCubic) sampleCubicSpineWithTangents(points, stepPx = step)
      else samplePolylineWithTangents(points, stepPx = max(1.6f, step * 1.4f))
    if (spine.size < 2) return null
    val count = spine.size

    val leftPts = ArrayList<Offset>(count)
    val rightPts = ArrayList<Offset>(count)
    var rStart = 1f
    var rEnd = 1f

    for (i in spine.indices) {
      val tFrac = i.toFloat() / (count - 1).toFloat()
      val taper = sin(tFrac * PI.toFloat()).coerceAtLeast(0.18f)
      val r = ((maxWidth * (0.24f + 0.86f * taper)) * 0.5f).coerceAtLeast(0.9f)
      if (i == 0) rStart = r
      if (i == count - 1) rEnd = r
      val t = spine[i].tangent
      val nx = -t.y
      val ny = t.x
      val p = spine[i].pos
      appendNonFoldedSidePoint(leftPts, Offset(p.x + nx * r, p.y + ny * r), t)
      appendNonFoldedSidePoint(rightPts, Offset(p.x - nx * r, p.y - ny * r), t)
    }

    val capSteps = 14
    val contour = ArrayList<Offset>(leftPts.size + rightPts.size + capSteps * 2 + 2)
    contour.addAll(leftPts)

    val pEnd = spine.last().pos
    val tEnd = spine.last().tangent
    val nEnd = Offset(-tEnd.y, tEnd.x)
    for (k in 1 until capSteps) {
      val phi = (k.toFloat() / capSteps.toFloat()) * PI.toFloat()
      val ux = nEnd.x * cos(phi) + tEnd.x * sin(phi)
      val uy = nEnd.y * cos(phi) + tEnd.y * sin(phi)
      contour.add(Offset(pEnd.x + ux * rEnd, pEnd.y + uy * rEnd))
    }

    for (i in rightPts.indices.reversed()) {
      contour.add(rightPts[i])
    }

    val pStart = spine.first().pos
    val tStart = spine.first().tangent
    val nStart = Offset(-tStart.y, tStart.x)
    for (k in 1 until capSteps) {
      val phi = (k.toFloat() / capSteps.toFloat()) * PI.toFloat()
      val ux = -nStart.x * cos(phi) - tStart.x * sin(phi)
      val uy = -nStart.y * cos(phi) - tStart.y * sin(phi)
      contour.add(Offset(pStart.x + ux * rStart, pStart.y + uy * rStart))
    }

    return EnvelopeContour(contour)
  }

  private fun buildCubicComposePath(points: List<Offset>): Path =
    Path().apply {
      val cubics = buildCatmullRomCubics(points)
      if (cubics.isEmpty()) {
        if (points.isNotEmpty()) moveTo(points.first().x, points.first().y)
        return@apply
      }
      moveTo(cubics.first().p0.x, cubics.first().p0.y)
      for (seg in cubics) {
        cubicTo(seg.c1.x, seg.c1.y, seg.c2.x, seg.c2.y, seg.p3.x, seg.p3.y)
      }
    }

  private fun buildCubicAndroidPath(points: List<Offset>): android.graphics.Path =
    android.graphics.Path().apply {
      val cubics = buildCatmullRomCubics(points)
      if (cubics.isEmpty()) {
        if (points.isNotEmpty()) moveTo(points.first().x, points.first().y)
        return@apply
      }
      moveTo(cubics.first().p0.x, cubics.first().p0.y)
      for (seg in cubics) {
        cubicTo(seg.c1.x, seg.c1.y, seg.c2.x, seg.c2.y, seg.p3.x, seg.p3.y)
      }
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
