package com.example.model

import android.graphics.Path as AndroidPath
import androidx.compose.ui.graphics.Path as ComposePath
import androidx.compose.ui.graphics.asComposePath
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Computes variable-width tapered stroke ribbon geometry for [VectorPathElement]
 * when [VectorPathElement.widthProfile] is non-empty, matching Adobe Illustrator's Width Tool.
 */
object VariableWidthHelper {

  data class PolylineSample(
    val x: Float,
    val y: Float,
    val t: Float,
    val nx: Float,
    val ny: Float,
  )

  data class ClosestPointResult(
    val t: Float,
    val x: Float,
    val y: Float,
    val nx: Float,
    val ny: Float,
    val distance: Float,
  )

  /** Smoothly evaluates the width scale multiplier at normalized arc-length [t] ∈ [0, 1]. */
  fun evaluateWidthScale(profile: List<WidthProfilePoint>, t: Float): Float {
    if (profile.isEmpty()) return 1f
    val clampedT = t.coerceIn(0f, 1f)
    val sorted = profile.sortedBy { it.t }
    if (sorted.size == 1) return sorted.first().widthScale.coerceIn(0.05f, 12f)
    if (clampedT <= sorted.first().t) return sorted.first().widthScale.coerceIn(0.05f, 12f)
    if (clampedT >= sorted.last().t) return sorted.last().widthScale.coerceIn(0.05f, 12f)
    for (i in 0 until sorted.lastIndex) {
      val a = sorted[i]
      val b = sorted[i + 1]
      if (clampedT >= a.t && clampedT <= b.t) {
        val span = (b.t - a.t).coerceAtLeast(0.0001f)
        val u = ((clampedT - a.t) / span).coerceIn(0f, 1f)
        // Smooth cosine ease matching Illustrator's organic variable-width interpolation
        val smooth = (1f - cos(u * PI.toFloat())) * 0.5f
        return (a.widthScale + (b.widthScale - a.widthScale) * smooth).coerceIn(0.05f, 12f)
      }
    }
    return 1f
  }

  /** Updates or inserts a local width profile point at [t] with smooth neighborhood blending. */
  fun upsertProfilePoint(
    existing: List<WidthProfilePoint>,
    t: Float,
    newScale: Float,
    isClosed: Boolean = false,
    mergeThreshold: Float = 0.045f,
  ): List<WidthProfilePoint> {
    val clampedT = t.coerceIn(0f, 1f)
    val clampedScale = newScale.coerceIn(0.05f, 12f)
    val list =
      if (existing.isEmpty()) {
        if (isClosed) {
          mutableListOf(
            WidthProfilePoint(0f, 1f),
            WidthProfilePoint(0.25f, 1f),
            WidthProfilePoint(0.5f, 1f),
            WidthProfilePoint(0.75f, 1f),
            WidthProfilePoint(1f, 1f),
          )
        } else {
          mutableListOf(
            WidthProfilePoint(0f, 1f),
            WidthProfilePoint(1f, 1f),
          )
        }
      } else {
        existing.toMutableList()
      }

    // Remove points too close to clampedT (except keep exact boundary seam in sync for closed paths)
    var updatedExisting = false
    for (i in list.indices) {
      val dist = abs(list[i].t - clampedT)
      if (dist <= mergeThreshold) {
        list[i] = list[i].copy(t = clampedT, widthScale = clampedScale)
        updatedExisting = true
        break
      }
    }
    if (!updatedExisting) {
      list.add(WidthProfilePoint(clampedT, clampedScale))
    }

    // Keep closed path endpoints seamless at t=0 and t=1
    if (isClosed && (clampedT <= mergeThreshold || clampedT >= 1f - mergeThreshold)) {
      list.removeAll { it.t <= mergeThreshold || it.t >= 1f - mergeThreshold }
      list.add(WidthProfilePoint(0f, clampedScale))
      list.add(WidthProfilePoint(1f, clampedScale))
    }

    return list.sortedBy { it.t }.take(24)
  }

  /** Samples the cubic Bézier centerline of [nodes] into densely spaced arc-length parameterized points. */
  fun sampleCenterline(
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    width: Float,
    height: Float,
    stepsPerSegment: Int = 20,
  ): List<PolylineSample> {
    if (nodes.size < 2) return emptyList()
    val segCount = if (isClosed) nodes.size else nodes.lastIndex
    val rawPts = ArrayList<Pair<Float, Float>>(segCount * stepsPerSegment + 1)
    for (i in 0 until segCount) {
      val a = nodes[i]
      val b = nodes[(i + 1) % nodes.size]
      val x0 = a.xFraction * width
      val y0 = a.yFraction * height
      val x1 = (a.xFraction + a.handleOutDx) * width
      val y1 = (a.yFraction + a.handleOutDy) * height
      val x3 = b.xFraction * width
      val y3 = b.yFraction * height
      val x2 = (b.xFraction + b.handleInDx) * width
      val y2 = (b.yFraction + b.handleInDy) * height
      val hasCurve =
        abs(a.handleOutDx) > 0.0005f || abs(a.handleOutDy) > 0.0005f ||
          abs(b.handleInDx) > 0.0005f || abs(b.handleInDy) > 0.0005f
      val steps = if (hasCurve) stepsPerSegment else max(4, stepsPerSegment / 2)
      val limit = if (i == segCount - 1 && !isClosed) steps else steps - 1
      for (s in 0..limit) {
        val u = s / steps.toFloat()
        val px: Float
        val py: Float
        if (hasCurve) {
          val mu = 1f - u
          px = mu * mu * mu * x0 + 3f * mu * mu * u * x1 + 3f * mu * u * u * x2 + u * u * u * x3
          py = mu * mu * mu * y0 + 3f * mu * mu * u * y1 + 3f * mu * u * u * y2 + u * u * u * y3
        } else {
          px = x0 + (x3 - x0) * u
          py = y0 + (y3 - y0) * u
        }
        if (rawPts.isEmpty() || hypot(px - rawPts.last().first, py - rawPts.last().second) > 0.25f) {
          rawPts.add(px to py)
        }
      }
    }
    if (rawPts.size < 2) return emptyList()

    val cumLen = FloatArray(rawPts.size)
    for (i in 1 until rawPts.size) {
      cumLen[i] = cumLen[i - 1] + hypot(rawPts[i].first - rawPts[i - 1].first, rawPts[i].second - rawPts[i - 1].second)
    }
    val totalLen = cumLen.last().coerceAtLeast(0.001f)

    val out = ArrayList<PolylineSample>(rawPts.size)
    for (i in rawPts.indices) {
      val prev =
        when {
          i > 0 -> rawPts[i - 1]
          isClosed -> rawPts.last()
          else -> rawPts[i]
        }
      val next =
        when {
          i < rawPts.lastIndex -> rawPts[i + 1]
          isClosed -> rawPts.first()
          else -> rawPts[i]
        }
      var tx = next.first - prev.first
      var ty = next.second - prev.second
      val tLen = hypot(tx, ty)
      if (tLen < 0.0001f) {
        tx = 1f
        ty = 0f
      } else {
        tx /= tLen
        ty /= tLen
      }
      out.add(
        PolylineSample(
          x = rawPts[i].first,
          y = rawPts[i].second,
          t = cumLen[i] / totalLen,
          nx = -ty,
          ny = tx,
        )
      )
    }
    return out
  }

  /** Finds the closest point on the path centerline in local element coordinates. */
  fun findClosestPoint(
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    width: Float,
    height: Float,
    localX: Float,
    localY: Float,
  ): ClosestPointResult? {
    val samples = sampleCenterline(nodes, isClosed, width, height, stepsPerSegment = 18)
    if (samples.isEmpty()) return null
    var best: PolylineSample = samples.first()
    var bestDist = Float.MAX_VALUE
    for (s in samples) {
      val d = hypot(s.x - localX, s.y - localY)
      if (d < bestDist) {
        bestDist = d
        best = s
      }
    }
    return ClosestPointResult(
      t = best.t,
      x = best.x,
      y = best.y,
      nx = best.nx,
      ny = best.ny,
      distance = bestDist,
    )
  }

  /** Builds a filled variable-width stroke outline as an Android [AndroidPath] (supports closed loops & rounded open ends). */
  fun buildRibbonAndroidPath(
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    width: Float,
    height: Float,
    baseStrokeWidthPx: Float,
    profile: List<WidthProfilePoint>,
  ): AndroidPath? {
    if (profile.isEmpty() || baseStrokeWidthPx <= 0.1f) return null
    val samples = sampleCenterline(nodes, isClosed, width, height, stepsPerSegment = 24)
    if (samples.size < 2) return null

    val leftPts = ArrayList<Pair<Float, Float>>(samples.size)
    val rightPts = ArrayList<Pair<Float, Float>>(samples.size)

    for (s in samples) {
      val halfW = (baseStrokeWidthPx * 0.5f * evaluateWidthScale(profile, s.t)).coerceAtLeast(0.4f)
      leftPts.add((s.x + s.nx * halfW) to (s.y + s.ny * halfW))
      rightPts.add((s.x - s.nx * halfW) to (s.y - s.ny * halfW))
    }

    val path = AndroidPath()
    if (isClosed) {
      path.fillType = AndroidPath.FillType.EVEN_ODD
      // Outer contour
      path.moveTo(leftPts.first().first, leftPts.first().second)
      for (i in 1 until leftPts.size) {
        val prev = leftPts[i - 1]
        val cur = leftPts[i]
        val midX = (prev.first + cur.first) * 0.5f
        val midY = (prev.second + cur.second) * 0.5f
        path.quadTo(prev.first, prev.second, midX, midY)
      }
      path.close()

      // Inner contour reversed
      path.moveTo(rightPts.last().first, rightPts.last().second)
      for (i in rightPts.lastIndex - 1 downTo 0) {
        val prev = rightPts[i + 1]
        val cur = rightPts[i]
        val midX = (prev.first + cur.first) * 0.5f
        val midY = (prev.second + cur.second) * 0.5f
        path.quadTo(prev.first, prev.second, midX, midY)
      }
      path.close()
    } else {
      path.moveTo(leftPts.first().first, leftPts.first().second)
      for (i in 1 until leftPts.size) {
        val prev = leftPts[i - 1]
        val cur = leftPts[i]
        val midX = (prev.first + cur.first) * 0.5f
        val midY = (prev.second + cur.second) * 0.5f
        path.quadTo(prev.first, prev.second, midX, midY)
      }
      path.lineTo(leftPts.last().first, leftPts.last().second)

      // Smooth rounded end cap at the tail
      val endS = samples.last()
      val endR = (baseStrokeWidthPx * 0.5f * evaluateWidthScale(profile, endS.t)).coerceAtLeast(0.4f)
      val endTx = endS.ny
      val endTy = -endS.nx
      path.quadTo(
        endS.x + endTx * endR * 1.25f + endS.nx * endR * 0.65f,
        endS.y + endTy * endR * 1.25f + endS.ny * endR * 0.65f,
        rightPts.last().first,
        rightPts.last().second,
      )

      for (i in rightPts.lastIndex - 1 downTo 0) {
        val prev = rightPts[i + 1]
        val cur = rightPts[i]
        val midX = (prev.first + cur.first) * 0.5f
        val midY = (prev.second + cur.second) * 0.5f
        path.quadTo(prev.first, prev.second, midX, midY)
      }
      path.lineTo(rightPts.first().first, rightPts.first().second)

      // Smooth rounded end cap at the start
      val startS = samples.first()
      val startR = (baseStrokeWidthPx * 0.5f * evaluateWidthScale(profile, startS.t)).coerceAtLeast(0.4f)
      val startTx = -startS.ny
      val startTy = startS.nx
      path.quadTo(
        startS.x + startTx * startR * 1.25f - startS.nx * startR * 0.65f,
        startS.y + startTy * startR * 1.25f - startS.ny * startR * 0.65f,
        leftPts.first().first,
        leftPts.first().second,
      )
      path.close()
    }
    return path
  }

  /** Builds a Compose [ComposePath] variable-width ribbon outline. */
  fun buildRibbonComposePath(
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    width: Float,
    height: Float,
    baseStrokeWidthPx: Float,
    profile: List<WidthProfilePoint>,
  ): ComposePath? =
    buildRibbonAndroidPath(nodes, isClosed, width, height, baseStrokeWidthPx, profile)?.asComposePath()

  /** Smooth preset profiles inspired by Adobe Illustrator's Variable Width Profile dropdown. */
  fun presetProfile(name: String, isClosed: Boolean): List<WidthProfilePoint> =
    when (name) {
      "Reset" -> emptyList()
      "Taper" ->
        if (isClosed) {
          listOf(
            WidthProfilePoint(0f, 0.35f),
            WidthProfilePoint(0.25f, 1.4f),
            WidthProfilePoint(0.5f, 0.35f),
            WidthProfilePoint(0.75f, 1.4f),
            WidthProfilePoint(1f, 0.35f),
          )
        } else {
          listOf(
            WidthProfilePoint(0f, 0.12f),
            WidthProfilePoint(0.5f, 1.9f),
            WidthProfilePoint(1f, 0.12f),
          )
        }
      "Wedge" ->
        listOf(
          WidthProfilePoint(0f, 2.2f),
          WidthProfilePoint(0.55f, 1.1f),
          WidthProfilePoint(1f, 0.12f),
        )
      "Wave" ->
        listOf(
          WidthProfilePoint(0f, 0.45f),
          WidthProfilePoint(0.2f, 1.9f),
          WidthProfilePoint(0.45f, 0.45f),
          WidthProfilePoint(0.72f, 2.0f),
          WidthProfilePoint(1f, 0.45f),
        )
      else -> emptyList()
    }
}
