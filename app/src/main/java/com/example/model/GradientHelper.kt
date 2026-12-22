package com.example.model

import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure math helpers for Illustrator-style multi-stop linear, radial, and freeform gradients.
 * Maps directly to the v2 reference implementation:
 *   - gst: List<GradientStop>  (o: 0..1, c: "#RRGGBB", a: 0..100 opacity, m: 0.1..0.9 midpoint)
 *   - gv:  [x1, y1, x2, y2]    (fractions of element bounding box)
 *   - gt:  "linear" | "radial" | "free"
 *   - gpt: List<GradientPoint> (x, y, c, a, r)
 */
object GradientHelper {

  data class GradientPresetV2(
    val type: String, // "linear" | "radial" | "free"
    val colors: List<String>?, // null for freeform default points
  )

  val DEFAULT_VECTOR: List<Float> = listOf(0f, 0.5f, 1f, 0.5f)
  val DEFAULT_RADIAL_VECTOR: List<Float> = listOf(0.5f, 0.5f, 1f, 0.5f)

  val DEFAULT_POINTS: List<GradientPoint> = listOf(
    GradientPoint(x = 0.2f, y = 0.22f, colorHex = "#FF5F6D", alpha = 100f, radius = 0.7f),
    GradientPoint(x = 0.8f, y = 0.3f, colorHex = "#7D2AE8", alpha = 100f, radius = 0.7f),
    GradientPoint(x = 0.5f, y = 0.85f, colorHex = "#00C4CC", alpha = 100f, radius = 0.7f),
  )

  /** Exact 6 presets from the v2 reference implementation. */
  val PRESETS_V2: List<GradientPresetV2> = listOf(
    GradientPresetV2("linear", listOf("#FF5F6D", "#FFC371")),
    GradientPresetV2("linear", listOf("#00C6FF", "#7D2AE8", "#FF5F6D")),
    GradientPresetV2("linear", listOf("#F12711", "#F5AF19", "#FFF7AD")),
    GradientPresetV2("radial", listOf("#FFF7AD", "#FF5F6D")),
    GradientPresetV2("radial", listOf("#7D2AE8", "#0F0C29")),
    GradientPresetV2("free", null),
  )

  val PRESETS: List<Pair<String, String>> = listOf(
    "#FF5F6D" to "#FFC371",
    "#F12711" to "#F5AF19",
    "#FDDB92" to "#D1FDFF",
    "#11998E" to "#38EF7D",
    "#00C6FF" to "#0072FF",
    "#7D2AE8" to "#00C4CC",
  )

  fun normalizeHex(raw: String?, fallback: String = "#888888"): String {
    val s = raw?.trim().orEmpty()
    val withHash = if (s.startsWith("#")) s else "#$s"
    return if (Regex("^#[0-9a-fA-F]{6}$").matches(withHash)) {
      withHash.uppercase(Locale.US)
    } else if (Regex("^#[0-9a-fA-F]{8}$").matches(withHash)) {
      "#" + withHash.substring(3).uppercase(Locale.US)
    } else {
      fallback
    }
  }

  fun lerpColorHex(hexA: String, hexB: String, t: Float): String {
    val clamped = t.coerceIn(0f, 1f)
    val a = normalizeHex(hexA)
    val b = normalizeHex(hexB)
    val rA = a.substring(1, 3).toInt(16)
    val gA = a.substring(3, 5).toInt(16)
    val bA = a.substring(5, 7).toInt(16)
    val rB = b.substring(1, 3).toInt(16)
    val gB = b.substring(3, 5).toInt(16)
    val bB = b.substring(5, 7).toInt(16)
    val r = (rA + (rB - rA) * clamped).roundToInt().coerceIn(0, 255)
    val g = (gA + (gB - gA) * clamped).roundToInt().coerceIn(0, 255)
    val bl = (bA + (bB - bA) * clamped).roundToInt().coerceIn(0, 255)
    return String.format(Locale.US, "#%02X%02X%02X", r, g, bl)
  }

  fun sortAndClampStops(stops: List<GradientStop>): List<GradientStop> =
    stops.map {
      GradientStop(
        offset = it.offset.coerceIn(0f, 1f),
        colorHex = normalizeHex(it.colorHex),
        alpha = it.alpha.coerceIn(0f, 100f),
        midpoint = it.midpoint.coerceIn(0.1f, 0.9f),
      )
    }.sortedBy { it.offset }

  /**
   * Expands midpoints (`m != 0.5`) into intermediate stops matching the v2 reference `expand(st)`.
   * Each expanded stop has exact `(offset, colorHex, alpha)`.
   */
  fun expandStops(stops: List<GradientStop>): List<GradientStop> {
    val sorted = sortAndClampStops(stops)
    if (sorted.size < 2) return sorted
    val out = ArrayList<GradientStop>(sorted.size * 2)
    for (i in sorted.indices) {
      val curr = sorted[i]
      out.add(curr)
      val next = sorted.getOrNull(i + 1)
      if (next != null && abs(curr.midpoint - 0.5f) > 0.01f) {
        val midOffset = (curr.offset + (next.offset - curr.offset) * curr.midpoint).coerceIn(0f, 1f)
        out.add(
          GradientStop(
            offset = midOffset,
            colorHex = lerpColorHex(curr.colorHex, next.colorHex, 0.5f),
            alpha = ((curr.alpha + next.alpha) * 0.5f).coerceIn(0f, 100f),
            midpoint = 0.5f,
          )
        )
      }
    }
    return out
  }

  /** Reverses stop offsets (`1 - o`) and mirrors midpoints (`1 - m`) matching `grev` in the reference. */
  fun reverseStops(stops: List<GradientStop>): List<GradientStop> {
    val sorted = sortAndClampStops(stops)
    if (sorted.size < 2) return sorted
    val oldMids = sorted.dropLast(1).map { it.midpoint }
    val reversed =
      sorted
        .map { it.copy(offset = (1f - it.offset).coerceIn(0f, 1f), midpoint = 0.5f) }
        .reversed()
    return reversed.mapIndexed { idx, st ->
      if (idx < reversed.lastIndex) {
        st.copy(midpoint = (1f - oldMids[oldMids.lastIndex - idx]).coerceIn(0.1f, 0.9f))
      } else st
    }
  }

  fun colorAtOffset(stops: List<GradientStop>, offset: Float): String {
    if (stops.isEmpty()) return "#888888"
    val sorted = sortAndClampStops(stops)
    val o = offset.coerceIn(0f, 1f)
    if (o <= sorted.first().offset) return sorted.first().colorHex
    for (i in 1 until sorted.size) {
      val prev = sorted[i - 1]
      val curr = sorted[i]
      if (o <= curr.offset) {
        val span = (curr.offset - prev.offset).takeIf { it > 0.0001f } ?: 1f
        return lerpColorHex(prev.colorHex, curr.colorHex, (o - prev.offset) / span)
      }
    }
    return sorted.last().colorHex
  }

  fun alphaAtOffset(stops: List<GradientStop>, offset: Float): Float {
    if (stops.isEmpty()) return 100f
    val sorted = sortAndClampStops(stops)
    val o = offset.coerceIn(0f, 1f)
    if (o <= sorted.first().offset) return sorted.first().alpha
    for (i in 1 until sorted.size) {
      val prev = sorted[i - 1]
      val curr = sorted[i]
      if (o <= curr.offset) {
        val span = (curr.offset - prev.offset).takeIf { it > 0.0001f } ?: 1f
        val t = (o - prev.offset) / span
        return (prev.alpha + (curr.alpha - prev.alpha) * t).coerceIn(0f, 100f)
      }
    }
    return sorted.last().alpha
  }

  fun resolvePoints(points: List<GradientPoint>): List<GradientPoint> =
    if (points.size >= 2) {
      points.map {
        it.copy(
          x = it.x.coerceIn(0f, 1f),
          y = it.y.coerceIn(0f, 1f),
          colorHex = normalizeHex(it.colorHex),
          alpha = it.alpha.coerceIn(0f, 100f),
          radius = it.radius.coerceIn(0.15f, 1.5f),
        )
      }
    } else DEFAULT_POINTS

  fun nearestPointColor(points: List<GradientPoint>, x: Float, y: Float): String {
    if (points.isEmpty()) return "#FF5F6D"
    var best = points.first()
    var bestDist = Float.POSITIVE_INFINITY
    points.forEach { p ->
      val d = hypot(p.x - x, p.y - y)
      if (d < bestDist) {
        bestDist = d
        best = p
      }
    }
    return normalizeHex(best.colorHex)
  }

  fun applyAlphaToColorInt(argb: Int, alphaPct: Float): Int {
    val factor = (alphaPct.coerceIn(0f, 100f) / 100f)
    val origA = (argb ushr 24) and 0xFF
    val nextA = (origA * factor).roundToInt().coerceIn(0, 255)
    return (nextA shl 24) or (argb and 0x00FFFFFF)
  }

  fun resolveStops(
    baseHex: String?,
    endHex: String?,
    legacyStopsHex: List<String>,
    stops: List<GradientStop>,
  ): List<GradientStop>? {
    if (stops.size >= 2) return sortAndClampStops(stops)
    if (legacyStopsHex.size >= 2) {
      return legacyStopsHex.mapIndexed { idx, hex ->
        GradientStop(
          offset = idx.toFloat() / (legacyStopsHex.size - 1).toFloat(),
          colorHex = normalizeHex(hex),
        )
      }
    }
    if (!endHex.isNullOrBlank()) {
      return listOf(
        GradientStop(0f, normalizeHex(baseHex, "#FFFFFF")),
        GradientStop(1f, normalizeHex(endHex, "#000000")),
      )
    }
    return null
  }

  fun isFreeType(gradientType: String): Boolean =
    gradientType.equals("free", ignoreCase = true)

  fun isRadialType(gradientType: String, isRadialFlag: Boolean): Boolean =
    !isFreeType(gradientType) && (gradientType.equals("radial", ignoreCase = true) || isRadialFlag)

  fun normalizeType(gradientType: String, isRadialFlag: Boolean): String =
    when {
      isFreeType(gradientType) -> "free"
      gradientType.equals("radial", ignoreCase = true) || isRadialFlag -> "radial"
      else -> "linear"
    }

  fun resolveVector(vector: List<Float>, angleDeg: Float): List<Float> {
    if (vector.size >= 4) return vector.take(4)
    val rad = angleDeg * (PI / 180.0)
    val dx = cos(rad).toFloat() * 0.5f
    val dy = sin(rad).toFloat() * 0.5f
    return listOf(0.5f - dx, 0.5f - dy, 0.5f + dx, 0.5f + dy)
  }

  fun angleFromVector(vector: List<Float>, width: Float, height: Float): Float {
    val w = width.coerceAtLeast(1f)
    val h = height.coerceAtLeast(1f)
    val v = if (vector.size >= 4) vector else DEFAULT_VECTOR
    val dx = (v[2] - v[0]) * w
    val dy = (v[3] - v[1]) * h
    return (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
  }

  fun rotateVectorToAngle(vector: List<Float>, angleDeg: Float, width: Float, height: Float): List<Float> {
    val w = width.coerceAtLeast(1f)
    val h = height.coerceAtLeast(1f)
    val v = if (vector.size >= 4) vector else DEFAULT_VECTOR
    val ax = v[0] * w
    val ay = v[1] * h
    val bx = v[2] * w
    val by = v[3] * h
    val cx = (ax + bx) * 0.5f
    val cy = (ay + by) * 0.5f
    val halfLen = (hypot(bx - ax, by - ay) * 0.5f).takeIf { it > 1f } ?: (w * 0.5f)
    val rad = angleDeg * (PI / 180.0)
    val dx = cos(rad).toFloat() * halfLen
    val dy = sin(rad).toFloat() * halfLen
    return listOf(
      (cx - dx) / w,
      (cy - dy) / h,
      (cx + dx) / w,
      (cy + dy) / h,
    )
  }

  fun projectOffsetOnVector(
    localX: Float,
    localY: Float,
    vector: List<Float>,
    width: Float,
    height: Float,
    minO: Float = 0f,
    maxO: Float = 1f,
  ): Float {
    val w = width.coerceAtLeast(1f)
    val h = height.coerceAtLeast(1f)
    val v = if (vector.size >= 4) vector else DEFAULT_VECTOR
    val ax = v[0] * w
    val ay = v[1] * h
    val dx = (v[2] - v[0]) * w
    val dy = (v[3] - v[1]) * h
    val denom = (dx * dx + dy * dy).takeIf { it > 0.0001f } ?: 1f
    val raw = ((localX - ax) * dx + (localY - ay) * dy) / denom
    return raw.coerceIn(minO, maxO)
  }
}
