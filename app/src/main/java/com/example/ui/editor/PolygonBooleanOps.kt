package com.example.ui.editor

import android.graphics.Matrix
import android.graphics.PointF
import com.example.model.CanvasElement
import com.example.model.ShapeElement
import com.example.model.ShapeGeometry
import com.example.model.ShapeKind
import com.example.model.TightShapeGeometry
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorIconPrimitiveKind
import com.example.model.VectorPathElement
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Kotlin 2D planar polygon boolean engine (Even-Odd fill rule) and element-to-polygon
 * flattener. Serves as a deterministic fallback when Skia native Path.op / PathMeasure
 * contours are unavailable (e.g., Robolectric legacy graphics mode or complex self-touches).
 */
internal object PolygonBooleanOps {

  private data class Pt(val x: Double, val y: Double)
  private data class Seg(val a: Pt, val b: Pt)

  fun elementToArtboardPolygons(element: CanvasElement): List<List<PointF>> {
    val local =
      when (element) {
        is ShapeElement -> shapeToPolygons(element)
        is VectorPathElement -> vectorPathToPolygons(element)
        is VectorIconElement -> vectorIconToPolygons(element)
        else -> emptyList()
      }
    if (local.isEmpty()) return emptyList()
    return transformRings(local, element)
  }

  fun combinePolygons(
    polygonSets: List<List<List<PointF>>>,
    op: PathfinderOp,
  ): List<List<PointF>> {
    if (polygonSets.size < 2) return emptyList()
    var acc = toDoubleRings(polygonSets.first())
    for (i in 1 until polygonSets.size) {
      val next = toDoubleRings(polygonSets[i])
      acc = booleanOp(acc, next, op)
      if (acc.isEmpty()) return emptyList()
    }
    return acc.map { ring -> ring.map { pt -> PointF(pt.x.toFloat(), pt.y.toFloat()) } }
  }

  private fun toDoubleRings(rings: List<List<PointF>>): List<List<Pt>> =
    rings.mapNotNull { ring ->
      val cleaned = ArrayList<Pt>(ring.size)
      for (p in ring) {
        val pt = Pt(p.x.toDouble(), p.y.toDouble())
        if (cleaned.isEmpty() || dist(cleaned.last(), pt) > 1e-3) {
          cleaned.add(pt)
        }
      }
      if (cleaned.size >= 3 && dist(cleaned.first(), cleaned.last()) <= 1e-3) {
        cleaned.removeAt(cleaned.lastIndex)
      }
      if (cleaned.size >= 3) cleaned else null
    }

  private fun transformRings(
    rings: List<List<PointF>>,
    element: CanvasElement,
  ): List<List<PointF>> {
    val matrix =
      Matrix().apply {
        if (element.flipX || element.flipY) {
          postScale(
            if (element.flipX) -1f else 1f,
            if (element.flipY) -1f else 1f,
            element.width / 2f,
            element.height / 2f,
          )
        }
        if (element.rotationDeg != 0f) {
          postRotate(element.rotationDeg, element.width / 2f, element.height / 2f)
        }
        postTranslate(element.x, element.y)
      }
    val buf = FloatArray(2)
    return rings.map { ring ->
      ring.map { p ->
        buf[0] = p.x
        buf[1] = p.y
        matrix.mapPoints(buf)
        PointF(buf[0], buf[1])
      }
    }
  }

  private fun booleanOp(
    polyA: List<List<Pt>>,
    polyB: List<List<Pt>>,
    op: PathfinderOp,
  ): List<List<Pt>> {
    val segsA = ringsToSegs(polyA)
    val segsB = ringsToSegs(polyB)
    val allSegs = ArrayList<Seg>(segsA.size + segsB.size).apply {
      addAll(segsA)
      addAll(segsB)
    }
    if (allSegs.isEmpty()) return emptyList()

    val splits = Array(allSegs.size) { mutableListOf(0.0, 1.0) }
    val boxes =
      allSegs.map { s ->
        doubleArrayOf(
          min(s.a.x, s.b.x),
          min(s.a.y, s.b.y),
          max(s.a.x, s.b.x),
          max(s.a.y, s.b.y),
        )
      }

    for (i in 0 until allSegs.size) {
      val s1 = allSegs[i]
      val b1 = boxes[i]
      val d1x = s1.b.x - s1.a.x
      val d1y = s1.b.y - s1.a.y
      val len1 = hypot(d1x, d1y)
      if (len1 < 1e-6) continue

      for (j in i + 1 until allSegs.size) {
        val b2 = boxes[j]
        if (b1[2] + 1e-3 < b2[0] || b2[2] + 1e-3 < b1[0] ||
          b1[3] + 1e-3 < b2[1] || b2[3] + 1e-3 < b1[1]
        ) {
          continue
        }
        val s2 = allSegs[j]
        val d2x = s2.b.x - s2.a.x
        val d2y = s2.b.y - s2.a.y
        val len2 = hypot(d2x, d2y)
        if (len2 < 1e-6) continue

        val rx = s2.a.x - s1.a.x
        val ry = s2.a.y - s1.a.y
        val denom = d1x * d2y - d1y * d2x

        if (abs(denom) > 1e-9 * len1 * len2) {
          val t = (rx * d2y - ry * d2x) / denom
          val u = (rx * d1y - ry * d1x) / denom
          if (t in -1e-6..1.0 + 1e-6 && u in -1e-6..1.0 + 1e-6) {
            splits[i].add(t.coerceIn(0.0, 1.0))
            splits[j].add(u.coerceIn(0.0, 1.0))
          }
        } else {
          val perpDist = abs(rx * d1y - ry * d1x) / len1
          if (perpDist <= 1e-3) {
            val len1Sq = d1x * d1x + d1y * d1y
            val len2Sq = d2x * d2x + d2y * d2y
            val ta = ((s2.a.x - s1.a.x) * d1x + (s2.a.y - s1.a.y) * d1y) / len1Sq
            val tb = ((s2.b.x - s1.a.x) * d1x + (s2.b.y - s1.a.y) * d1y) / len1Sq
            val ua = ((s1.a.x - s2.a.x) * d2x + (s1.a.y - s2.a.y) * d2y) / len2Sq
            val ub = ((s1.b.x - s2.a.x) * d2x + (s1.b.y - s2.a.y) * d2y) / len2Sq
            if (ta in 1e-5..1.0 - 1e-5) splits[i].add(ta)
            if (tb in 1e-5..1.0 - 1e-5) splits[i].add(tb)
            if (ua in 1e-5..1.0 - 1e-5) splits[j].add(ua)
            if (ub in 1e-5..1.0 - 1e-5) splits[j].add(ub)
          }
        }
      }
    }

    val canon = CanonicalPointTable(tolerance = 1e-3)
    data class UndirectedEdge(val u: Int, val v: Int) {
      val a: Int get() = min(u, v)
      val b: Int get() = max(u, v)
      override fun equals(other: Any?): Boolean =
        other is UndirectedEdge && a == other.a && b == other.b
      override fun hashCode(): Int = 31 * a + b
    }

    val uniqueEdges = LinkedHashSet<UndirectedEdge>()
    for (i in allSegs.indices) {
      val s = allSegs[i]
      val ts = splits[i].sorted()
      var prevIdx = canon.intern(s.a)
      for (k in 1 until ts.size) {
        val t = ts[k]
        val pt =
          if (k == ts.lastIndex) {
            s.b
          } else {
            Pt(s.a.x + (s.b.x - s.a.x) * t, s.a.y + (s.b.y - s.a.y) * t)
          }
        val currIdx = canon.intern(pt)
        if (currIdx != prevIdx) {
          uniqueEdges.add(UndirectedEdge(prevIdx, currIdx))
          prevIdx = currIdx
        }
      }
    }

    data class DirEdge(val from: Int, val to: Int, var used: Boolean = false)

    val directedEdges = ArrayList<DirEdge>(uniqueEdges.size)
    for (ue in uniqueEdges) {
      val p = canon.point(ue.a)
      val q = canon.point(ue.b)
      val dx = q.x - p.x
      val dy = q.y - p.y
      val len = hypot(dx, dy)
      if (len < 1e-3) continue

      val mx = (p.x + q.x) * 0.5
      val my = (p.y + q.y) * 0.5
      val nx = -dy / len
      val ny = dx / len
      val eps = min(5e-3, len * 0.05)

      val inAL = pointInRings(mx + nx * eps, my + ny * eps, polyA)
      val inBL = pointInRings(mx + nx * eps, my + ny * eps, polyB)
      val inAR = pointInRings(mx - nx * eps, my - ny * eps, polyA)
      val inBR = pointInRings(mx - nx * eps, my - ny * eps, polyB)

      val keepL = evalOp(op, inAL, inBL)
      val keepR = evalOp(op, inAR, inBR)
      if (keepL == keepR) continue

      if (keepL) {
        directedEdges.add(DirEdge(ue.a, ue.b))
      } else {
        directedEdges.add(DirEdge(ue.b, ue.a))
      }
    }

    if (directedEdges.isEmpty()) return emptyList()

    val outgoing = HashMap<Int, MutableList<DirEdge>>()
    for (edge in directedEdges) {
      outgoing.getOrPut(edge.from) { mutableListOf() }.add(edge)
    }

    val loops = mutableListOf<List<Pt>>()
    for (startEdge in directedEdges) {
      if (startEdge.used) continue
      startEdge.used = true
      val ringIndices = mutableListOf(startEdge.from, startEdge.to)
      var prevV = startEdge.from
      var currV = startEdge.to
      var safety = directedEdges.size + 4

      while (currV != startEdge.from && safety-- > 0) {
        val candidates = outgoing[currV]?.filter { !it.used }.orEmpty()
        if (candidates.isEmpty()) break

        val chosen =
          if (candidates.size == 1) {
            candidates.first()
          } else {
            val pPrev = canon.point(prevV)
            val pCurr = canon.point(currV)
            val thetaBack = atan2(pPrev.y - pCurr.y, pPrev.x - pCurr.x)
            candidates.minByOrNull { cand ->
              val pNext = canon.point(cand.to)
              val thetaOut = atan2(pNext.y - pCurr.y, pNext.x - pCurr.x)
              var delta = (thetaBack - thetaOut) % (2.0 * PI)
              if (delta <= 1e-6) delta += 2.0 * PI
              delta
            } ?: candidates.first()
          }
        chosen.used = true
        prevV = currV
        currV = chosen.to
        if (currV != startEdge.from) {
          ringIndices.add(currV)
        }
      }

      if (currV == startEdge.from && ringIndices.size >= 3) {
        val pts = ringIndices.map { canon.point(it) }
        val cleaned = removeCollinear(pts)
        if (cleaned.size >= 3 && abs(signedArea(cleaned)) > 1.0) {
          loops.add(cleaned)
        }
      }
    }

    // Order outer boundary (largest |area|) first
    return loops.sortedByDescending { abs(signedArea(it)) }
  }

  private class CanonicalPointTable(private val tolerance: Double) {
    private val points = mutableListOf<Pt>()
    private val cellSize = tolerance * 4.0
    private val grid = HashMap<Long, MutableList<Int>>()

    fun intern(pt: Pt): Int {
      val gx = floor(pt.x / cellSize).toInt()
      val gy = floor(pt.y / cellSize).toInt()
      for (dx in -1..1) {
        for (dy in -1..1) {
          val key = pack(gx + dx, gy + dy)
          val bucket = grid[key] ?: continue
          for (idx in bucket) {
            val existing = points[idx]
            if (hypot(existing.x - pt.x, existing.y - pt.y) <= tolerance) {
              return idx
            }
          }
        }
      }
      val newIdx = points.size
      points.add(pt)
      grid.getOrPut(pack(gx, gy)) { mutableListOf() }.add(newIdx)
      return newIdx
    }

    fun point(index: Int): Pt = points[index]

    private fun pack(x: Int, y: Int): Long = (x.toLong() shl 32) xor (y.toLong() and 0xffffffffL)
  }

  private fun ringsToSegs(rings: List<List<Pt>>): List<Seg> {
    val segs = mutableListOf<Seg>()
    for (ring in rings) {
      if (ring.size < 3) continue
      for (i in ring.indices) {
        val a = ring[i]
        val b = ring[(i + 1) % ring.size]
        if (dist(a, b) > 1e-4) segs.add(Seg(a, b))
      }
    }
    return segs
  }

  private fun evalOp(op: PathfinderOp, inA: Boolean, inB: Boolean): Boolean =
    when (op) {
      PathfinderOp.UNITE -> inA || inB
      PathfinderOp.SUBTRACT -> inA && !inB
      PathfinderOp.INTERSECT -> inA && inB
      PathfinderOp.EXCLUDE -> inA != inB
    }

  private fun pointInRings(x: Double, y: Double, rings: List<List<Pt>>): Boolean {
    var inside = false
    for (ring in rings) {
      val n = ring.size
      if (n < 3) continue
      var j = n - 1
      for (i in 0 until n) {
        val xi = ring[i].x
        val yi = ring[i].y
        val xj = ring[j].x
        val yj = ring[j].y
        val intersects = ((yi > y) != (yj > y)) &&
          (x < (xj - xi) * (y - yi) / (yj - yi) + xi)
        if (intersects) inside = !inside
        j = i
      }
    }
    return inside
  }

  private fun removeCollinear(pts: List<Pt>): List<Pt> {
    if (pts.size <= 3) return pts
    val result = mutableListOf<Pt>()
    val n = pts.size
    for (i in 0 until n) {
      val prev = pts[(i - 1 + n) % n]
      val curr = pts[i]
      val next = pts[(i + 1) % n]
      val cross = (curr.x - prev.x) * (next.y - curr.y) - (curr.y - prev.y) * (next.x - curr.x)
      val len = hypot(next.x - prev.x, next.y - prev.y)
      if (len < 1e-6 || abs(cross) / len > 0.02) {
        result.add(curr)
      }
    }
    return if (result.size >= 3) result else pts
  }

  private fun signedArea(pts: List<Pt>): Double {
    var sum = 0.0
    for (i in pts.indices) {
      val a = pts[i]
      val b = pts[(i + 1) % pts.size]
      sum += a.x * b.y - b.x * a.y
    }
    return sum * 0.5
  }

  private fun dist(a: Pt, b: Pt): Double = hypot(a.x - b.x, a.y - b.y)

  // ---- Element-to-polygon converters ----

  private fun shapeToPolygons(shape: ShapeElement): List<List<PointF>> {
    val w = shape.width
    val h = shape.height
    return when (shape.shapeKind) {
      ShapeKind.LINE,
      ShapeKind.DASHED_LINE,
      ShapeKind.DOTTED_LINE -> {
        val thickness = (shape.strokeWidthDp.coerceAtLeast(4f) * 2f).coerceAtMost(h)
        val top = (h - thickness) / 2f
        listOf(roundRectPoly(0f, top, w, top + thickness, thickness / 2f))
      }
      ShapeKind.RECTANGLE -> {
        val r = (shape.cornerRadiusDp * 2f).coerceAtMost(min(w, h) / 2f)
        listOf(roundRectPoly(0f, 0f, w, h, r))
      }
      ShapeKind.ROUNDED_RECT -> {
        val r = max(min(w, h) * 0.22f, shape.cornerRadiusDp * 2f).coerceAtMost(min(w, h) / 2f)
        listOf(roundRectPoly(0f, 0f, w, h, r))
      }
      ShapeKind.PILL -> listOf(roundRectPoly(0f, 0f, w, h, min(w, h) / 2f))
      ShapeKind.CIRCLE -> listOf(ovalPoly(0f, 0f, w, h, 48))
      ShapeKind.OVAL -> listOf(ovalPoly(0f, 0f, w, h, 48))
      ShapeKind.TRIANGLE -> listOf(listOf(PointF(w / 2f, 0f), PointF(w, h), PointF(0f, h)))
      ShapeKind.DIAMOND ->
        listOf(listOf(PointF(w / 2f, 0f), PointF(w, h / 2f), PointF(w / 2f, h), PointF(0f, h / 2f)))
      ShapeKind.PARALLELOGRAM ->
        listOf(listOf(PointF(w * 0.18f, 0f), PointF(w, 0f), PointF(w * 0.82f, h), PointF(0f, h)))
      ShapeKind.TRAPEZOID ->
        listOf(listOf(PointF(w * 0.2f, 0f), PointF(w * 0.8f, 0f), PointF(w, h), PointF(0f, h)))
      ShapeKind.PENTAGON -> listOf(regularPolygonPoly(w, h, 5))
      ShapeKind.HEXAGON -> listOf(regularPolygonPoly(w, h, 6))
      ShapeKind.OCTAGON -> listOf(regularPolygonPoly(w, h, 8))
      ShapeKind.POLYGON -> listOf(regularPolygonPoly(w, h, shape.sides.coerceIn(3, 12)))
      ShapeKind.STAR -> listOf(starPoly(w, h, shape.sides.coerceIn(4, 12), 0.42f))
      ShapeKind.STAR_4 -> listOf(starPoly(w, h, 4, 0.36f))
      ShapeKind.STAR_8 -> listOf(starPoly(w, h, 8, 0.46f))
      ShapeKind.BURST -> listOf(starPoly(w, h, 14, 0.68f))
      ShapeKind.HEART -> sampleNodesToPolygons(TightShapeGeometry.heartNodes, w, h)
      ShapeKind.CLOUD -> {
        val parts = listOf(
          listOf(ovalPoly(0f, h * 0.32f, w * 0.44f, h, 24)),
          listOf(ovalPoly(w * 0.20f, 0f, w * 0.72f, h * 0.64f, 24)),
          listOf(ovalPoly(w * 0.54f, h * 0.24f, w, h, 24)),
          listOf(roundRectPoly(w * 0.18f, h * 0.52f, w * 0.82f, h, h * 0.24f)),
        )
        combinePolygons(parts, PathfinderOp.UNITE)
      }
      ShapeKind.CROSS -> listOf(
        listOf(
          PointF(w * 0.34f, 0f), PointF(w * 0.66f, 0f),
          PointF(w * 0.66f, h * 0.34f), PointF(w, h * 0.34f),
          PointF(w, h * 0.66f), PointF(w * 0.66f, h * 0.66f),
          PointF(w * 0.66f, h), PointF(w * 0.34f, h),
          PointF(w * 0.34f, h * 0.66f), PointF(0f, h * 0.66f),
          PointF(0f, h * 0.34f), PointF(w * 0.34f, h * 0.34f),
        )
      )
      ShapeKind.SHIELD -> {
        val pts = mutableListOf(PointF(w * 0.5f, 0f), PointF(w, h * 0.16f))
        sampleCubic(w, h * 0.16f, w, h * 0.58f, w * 0.76f, h * 0.84f, w * 0.5f, h, 14, pts)
        sampleCubic(w * 0.5f, h, w * 0.24f, h * 0.84f, 0f, h * 0.58f, 0f, h * 0.16f, 14, pts)
        listOf(pts)
      }
      ShapeKind.CRESCENT -> {
        val outer = listOf(ovalPoly(0f, 0f, w, h, 40))
        val inner = listOf(ovalPoly(w * 0.28f, -h * 0.06f, w * 1.12f, h * 0.94f, 40))
        normalizeRingsToBox(combinePolygons(listOf(outer, inner), PathfinderOp.SUBTRACT), w, h)
      }
      ShapeKind.RING -> {
        val outer = ovalPoly(0f, 0f, w, h, 40)
        val inner = ovalPoly(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f, 40)
        listOf(outer, inner)
      }
      ShapeKind.ARCH -> {
        val pts = mutableListOf(PointF(0f, h), PointF(0f, h * 0.45f))
        sampleArc(w / 2f, h * 0.45f, w / 2f, h * 0.45f, 180f, 180f, 24, pts)
        pts.add(PointF(w, h))
        listOf(pts)
      }
      ShapeKind.SEMICIRCLE -> {
        val pts = mutableListOf(PointF(0f, h))
        sampleArc(w / 2f, h, w / 2f, h, 180f, 180f, 24, pts)
        listOf(pts)
      }
      ShapeKind.WAVE -> sampleNodesToPolygons(TightShapeGeometry.waveNodes, w, h)
      ShapeKind.ARROW -> {
        val st = h * 0.34f; val sb = h * 0.66f; val hs = w * 0.62f
        listOf(listOf(PointF(0f, st), PointF(hs, st), PointF(hs, 0f), PointF(w, h / 2f), PointF(hs, h), PointF(hs, sb), PointF(0f, sb)))
      }
      ShapeKind.LEFT_ARROW -> {
        val st = h * 0.34f; val sb = h * 0.66f; val hs = w * 0.38f
        listOf(listOf(PointF(0f, h / 2f), PointF(hs, 0f), PointF(hs, st), PointF(w, st), PointF(w, sb), PointF(hs, sb), PointF(hs, h)))
      }
      ShapeKind.UP_ARROW -> {
        val sl = w * 0.34f; val sr = w * 0.66f; val hs = h * 0.38f
        listOf(listOf(PointF(w / 2f, 0f), PointF(w, hs), PointF(sr, hs), PointF(sr, h), PointF(sl, h), PointF(sl, hs), PointF(0f, hs)))
      }
      ShapeKind.DOWN_ARROW -> {
        val sl = w * 0.34f; val sr = w * 0.66f; val hs = h * 0.62f
        listOf(listOf(PointF(sl, 0f), PointF(sr, 0f), PointF(sr, hs), PointF(w, hs), PointF(w / 2f, h), PointF(0f, hs), PointF(sl, hs)))
      }
      ShapeKind.DOUBLE_ARROW -> {
        val st = h * 0.32f; val sb = h * 0.68f
        listOf(
          listOf(
            PointF(0f, h / 2f), PointF(w * 0.25f, 0f), PointF(w * 0.25f, st),
            PointF(w * 0.75f, st), PointF(w * 0.75f, 0f), PointF(w, h / 2f),
            PointF(w * 0.75f, h), PointF(w * 0.75f, sb), PointF(w * 0.25f, sb),
            PointF(w * 0.25f, h),
          )
        )
      }
      ShapeKind.CHEVRON ->
        listOf(listOf(PointF(0f, 0f), PointF(w * 0.62f, 0f), PointF(w, h / 2f), PointF(w * 0.62f, h), PointF(0f, h), PointF(w * 0.38f, h / 2f)))
      ShapeKind.SPEECH_BUBBLE -> {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.16f, shape.cornerRadiusDp * 2f).coerceAtMost(min(w, bodyH) / 2f)
        val body = listOf(roundRectPoly(0f, 0f, w, bodyH, r))
        val tail = listOf(listOf(PointF(w * 0.22f, bodyH - 2f), PointF(w * 0.14f, h), PointF(w * 0.38f, bodyH - 2f)))
        combinePolygons(listOf(body, tail), PathfinderOp.UNITE)
      }
      else -> {
        val aPath =
          ShapeGeometry.buildAndroidPath(
            kind = shape.shapeKind,
            w = w,
            h = h,
            cornerRadiusDp = shape.cornerRadiusDp,
            sides = shape.sides,
            scale = 1f,
          ) ?: return emptyList()
        val pm = android.graphics.PathMeasure(aPath, false)
        val rings = mutableListOf<List<PointF>>()
        val pos = FloatArray(2)
        do {
          val len = pm.length
          if (len > 2f) {
            val pts = (0..48).mapNotNull { i ->
              if (pm.getPosTan(len * i / 48f, pos, null)) PointF(pos[0], pos[1]) else null
            }
            if (pts.size >= 3) rings.add(pts)
          }
        } while (pm.nextContour())
        rings
      }
    }
  }

  private fun vectorPathToPolygons(el: VectorPathElement): List<List<PointF>> {
    val w = el.width
    val h = el.height
    if (!el.compoundSvgPath.isNullOrBlank()) {
      return svgPathToPolygons(el.compoundSvgPath, scaleX = w / 1000f, scaleY = h / 1000f, offsetX = 0f, offsetY = 0f)
    }
    if (el.nodes.size < 3) return emptyList()
    val pts = mutableListOf<PointF>()
    val first = el.nodes.first()
    pts.add(PointF(first.xFraction * w, first.yFraction * h))
    val segCount = if (el.isClosed) el.nodes.size else el.nodes.size - 1
    for (i in 0 until segCount) {
      val p0 = el.nodes[i]
      val p1 = el.nodes[(i + 1) % el.nodes.size]
      val x0 = p0.xFraction * w
      val y0 = p0.yFraction * h
      val x1 = p1.xFraction * w
      val y1 = p1.yFraction * h
      val hasHandles = p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (hasHandles) {
        sampleCubic(
          x0, y0,
          (p0.xFraction + p0.handleOutDx) * w, (p0.yFraction + p0.handleOutDy) * h,
          (p1.xFraction + p1.handleInDx) * w, (p1.yFraction + p1.handleInDy) * h,
          x1, y1,
          12,
          pts,
        )
      } else if (i < segCount - 1) {
        pts.add(PointF(x1, y1))
      }
    }
    return if (pts.size >= 3) listOf(pts) else emptyList()
  }

  private fun vectorIconToPolygons(el: VectorIconElement): List<List<PointF>> {
    if (el.primitives.isEmpty()) return emptyList()
    val sx = el.width.coerceAtLeast(1f) / 24f
    val sy = el.height.coerceAtLeast(1f) / 24f
    val parts =
      el.primitives.mapNotNull { prim ->
        val effX = prim.scale * sx
        val effY = prim.scale * sy
        val offX = prim.tx * sx
        val offY = prim.ty * sy
        when (prim.kind) {
          VectorIconPrimitiveKind.PATH -> svgPathToPolygons(prim.d, effX, effY, offX, offY).takeIf { it.isNotEmpty() }
          VectorIconPrimitiveKind.CIRCLE -> {
            val cx = offX + prim.x * effX
            val cy = offY + prim.y * effY
            val rx = prim.rx * effX
            val ry = prim.rx * effY
            listOf(ovalPoly(cx - rx, cy - ry, cx + rx, cy + ry, 32))
          }
          VectorIconPrimitiveKind.RECT -> {
            val left = offX + prim.x * effX
            val top = offY + prim.y * effY
            listOf(roundRectPoly(left, top, left + prim.w * effX, top + prim.h * effY, min(prim.rx * effX, prim.rx * effY)))
          }
        }
      }
    if (parts.isEmpty()) return emptyList()
    if (parts.size == 1) return parts.first()
    return combinePolygons(parts, PathfinderOp.UNITE)
  }

  private fun roundRectPoly(l: Float, t: Float, r: Float, b: Float, radius: Float): List<PointF> {
    val rad = radius.coerceIn(0f, min(r - l, b - t) / 2f)
    if (rad <= 0.5f) {
      return listOf(PointF(l, t), PointF(r, t), PointF(r, b), PointF(l, b))
    }
    val pts = mutableListOf<PointF>()
    sampleArc(r - rad, t + rad, rad, rad, -90f, 90f, 6, pts)
    sampleArc(r - rad, b - rad, rad, rad, 0f, 90f, 6, pts)
    sampleArc(l + rad, b - rad, rad, rad, 90f, 90f, 6, pts)
    sampleArc(l + rad, t + rad, rad, rad, 180f, 90f, 6, pts)
    return pts
  }

  private fun ovalPoly(l: Float, t: Float, r: Float, b: Float, steps: Int): List<PointF> {
    val cx = (l + r) / 2f
    val cy = (t + b) / 2f
    val rx = (r - l) / 2f
    val ry = (b - t) / 2f
    return (0 until steps).map { i ->
      val a = 2.0 * PI * i / steps
      PointF(cx + (rx * cos(a)).toFloat(), cy + (ry * sin(a)).toFloat())
    }
  }

  private fun sampleNodesToPolygons(nodes: List<VectorAnchorNode>, w: Float, h: Float): List<List<PointF>> {
    if (nodes.isEmpty()) return emptyList()
    val pts = mutableListOf(PointF(nodes.first().xFraction * w, nodes.first().yFraction * h))
    for (i in nodes.indices) {
      val p0 = nodes[i]
      val p1 = nodes[(i + 1) % nodes.size]
      val x1 = p1.xFraction * w
      val y1 = p1.yFraction * h
      val hasHandles = p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (hasHandles) {
        sampleCubic(
          p0.xFraction * w, p0.yFraction * h,
          (p0.xFraction + p0.handleOutDx) * w, (p0.yFraction + p0.handleOutDy) * h,
          (p1.xFraction + p1.handleInDx) * w, (p1.yFraction + p1.handleInDy) * h,
          x1, y1,
          14,
          pts,
        )
      } else if (i < nodes.size - 1) {
        pts.add(PointF(x1, y1))
      }
    }
    return listOf(pts)
  }

  private fun normalizeRingsToBox(rings: List<List<PointF>>, w: Float, h: Float): List<List<PointF>> {
    val all = rings.flatten()
    if (all.isEmpty()) return rings
    val minX = all.minOf { it.x }
    val maxX = all.maxOf { it.x }
    val minY = all.minOf { it.y }
    val maxY = all.maxOf { it.y }
    val bw = (maxX - minX).takeIf { it > 0.5f } ?: return rings
    val bh = (maxY - minY).takeIf { it > 0.5f } ?: return rings
    return rings.map { ring ->
      ring.map { pt -> PointF((pt.x - minX) / bw * w, (pt.y - minY) / bh * h) }
    }
  }

  private fun regularPolygonPoly(w: Float, h: Float, sides: Int): List<PointF> =
    TightShapeGeometry.polygonFractions(sides).map { (fx, fy) -> PointF(fx * w, fy * h) }

  private fun starPoly(w: Float, h: Float, points: Int, innerRatio: Float): List<PointF> =
    TightShapeGeometry.starFractions(points, innerRatio).map { (fx, fy) -> PointF(fx * w, fy * h) }

  private fun sampleArc(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    startDeg: Float,
    sweepDeg: Float,
    steps: Int,
    out: MutableList<PointF>,
  ) {
    for (i in 0..steps) {
      val deg = startDeg + sweepDeg * (i.toFloat() / steps)
      val rad = deg * (PI / 180.0)
      out.add(PointF(cx + (rx * cos(rad)).toFloat(), cy + (ry * sin(rad)).toFloat()))
    }
  }

  private fun sampleCubic(
    x0: Float, y0: Float,
    x1: Float, y1: Float,
    x2: Float, y2: Float,
    x3: Float, y3: Float,
    steps: Int,
    out: MutableList<PointF>,
  ) {
    for (i in 1..steps) {
      val t = i.toFloat() / steps
      val u = 1f - t
      val px = u * u * u * x0 + 3f * u * u * t * x1 + 3f * u * t * t * x2 + t * t * t * x3
      val py = u * u * u * y0 + 3f * u * u * t * y1 + 3f * u * t * t * y2 + t * t * t * y3
      out.add(PointF(px, py))
    }
  }

  private fun sampleQuad(
    x0: Float, y0: Float,
    x1: Float, y1: Float,
    x2: Float, y2: Float,
    steps: Int,
    out: MutableList<PointF>,
  ) {
    for (i in 1..steps) {
      val t = i.toFloat() / steps
      val u = 1f - t
      out.add(PointF(u * u * x0 + 2f * u * t * x1 + t * t * x2, u * u * y0 + 2f * u * t * y1 + t * t * y2))
    }
  }

  private fun svgPathToPolygons(
    d: String,
    scaleX: Float,
    scaleY: Float,
    offsetX: Float,
    offsetY: Float,
  ): List<List<PointF>> {
    val rings = mutableListOf<List<PointF>>()
    var current = mutableListOf<PointF>()
    val tokens = tokenizeSvg(d)
    var idx = 0
    var curX = 0f
    var curY = 0f
    var startX = 0f
    var startY = 0f
    var lastCtrlX = 0f
    var lastCtrlY = 0f
    var lastCmd = ' '

    fun addPt(x: Float, y: Float) {
      current.add(PointF(offsetX + x * scaleX, offsetY + y * scaleY))
    }

    fun finishRing() {
      if (current.size >= 3) rings.add(current)
      current = mutableListOf()
    }

    fun isNum(pos: Int): Boolean =
      pos < tokens.size && (tokens[pos].firstOrNull()?.let { it.isDigit() || it == '-' || it == '+' || it == '.' } == true)

    while (idx < tokens.size) {
      val tok = tokens[idx]
      val cmd =
        if (tok.length == 1 && tok[0].isLetter()) {
          idx++
          tok[0]
        } else if (lastCmd != ' ') {
          when (lastCmd) {
            'M' -> 'L'
            'm' -> 'l'
            else -> lastCmd
          }
        } else {
          idx++
          continue
        }

      when (cmd) {
        'M', 'm' -> {
          var first = true
          while (isNum(idx) && idx + 1 < tokens.size) {
            val x = tokens[idx++].toFloat() + if (cmd == 'm') curX else 0f
            val y = tokens[idx++].toFloat() + if (cmd == 'm') curY else 0f
            if (first) {
              finishRing()
              startX = x
              startY = y
              first = false
            }
            curX = x
            curY = y
            addPt(x, y)
          }
          lastCmd = cmd
        }
        'L', 'l' -> {
          while (isNum(idx) && idx + 1 < tokens.size) {
            curX = tokens[idx++].toFloat() + if (cmd == 'l') curX else 0f
            curY = tokens[idx++].toFloat() + if (cmd == 'l') curY else 0f
            addPt(curX, curY)
          }
          lastCmd = cmd
        }
        'H', 'h' -> {
          while (isNum(idx)) {
            curX = tokens[idx++].toFloat() + if (cmd == 'h') curX else 0f
            addPt(curX, curY)
          }
          lastCmd = cmd
        }
        'V', 'v' -> {
          while (isNum(idx)) {
            curY = tokens[idx++].toFloat() + if (cmd == 'v') curY else 0f
            addPt(curX, curY)
          }
          lastCmd = cmd
        }
        'C', 'c' -> {
          while (isNum(idx) && idx + 5 < tokens.size) {
            val rel = cmd == 'c'
            val x1 = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y1 = tokens[idx++].toFloat() + if (rel) curY else 0f
            val x2 = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y2 = tokens[idx++].toFloat() + if (rel) curY else 0f
            val x = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y = tokens[idx++].toFloat() + if (rel) curY else 0f
            val temp = mutableListOf<PointF>()
            sampleCubic(curX, curY, x1, y1, x2, y2, x, y, 10, temp)
            temp.forEach { addPt(it.x, it.y) }
            lastCtrlX = x2
            lastCtrlY = y2
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'S', 's' -> {
          while (isNum(idx) && idx + 3 < tokens.size) {
            val rel = cmd == 's'
            val x1 = if (lastCmd in listOf('C', 'c', 'S', 's')) 2f * curX - lastCtrlX else curX
            val y1 = if (lastCmd in listOf('C', 'c', 'S', 's')) 2f * curY - lastCtrlY else curY
            val x2 = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y2 = tokens[idx++].toFloat() + if (rel) curY else 0f
            val x = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y = tokens[idx++].toFloat() + if (rel) curY else 0f
            val temp = mutableListOf<PointF>()
            sampleCubic(curX, curY, x1, y1, x2, y2, x, y, 10, temp)
            temp.forEach { addPt(it.x, it.y) }
            lastCtrlX = x2
            lastCtrlY = y2
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'Q', 'q' -> {
          while (isNum(idx) && idx + 3 < tokens.size) {
            val rel = cmd == 'q'
            val x1 = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y1 = tokens[idx++].toFloat() + if (rel) curY else 0f
            val x = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y = tokens[idx++].toFloat() + if (rel) curY else 0f
            val temp = mutableListOf<PointF>()
            sampleQuad(curX, curY, x1, y1, x, y, 10, temp)
            temp.forEach { addPt(it.x, it.y) }
            lastCtrlX = x1
            lastCtrlY = y1
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'T', 't' -> {
          while (isNum(idx) && idx + 1 < tokens.size) {
            val rel = cmd == 't'
            val x1 = if (lastCmd in listOf('Q', 'q', 'T', 't')) 2f * curX - lastCtrlX else curX
            val y1 = if (lastCmd in listOf('Q', 'q', 'T', 't')) 2f * curY - lastCtrlY else curY
            val x = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y = tokens[idx++].toFloat() + if (rel) curY else 0f
            val temp = mutableListOf<PointF>()
            sampleQuad(curX, curY, x1, y1, x, y, 10, temp)
            temp.forEach { addPt(it.x, it.y) }
            lastCtrlX = x1
            lastCtrlY = y1
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'A', 'a' -> {
          while (isNum(idx) && idx + 6 < tokens.size) {
            val rel = cmd == 'a'
            val rx = abs(tokens[idx++].toFloat())
            val ry = abs(tokens[idx++].toFloat())
            val rotDeg = tokens[idx++].toFloat()
            val largeArc = tokens[idx++].toFloat() != 0f
            val sweep = tokens[idx++].toFloat() != 0f
            val x = tokens[idx++].toFloat() + if (rel) curX else 0f
            val y = tokens[idx++].toFloat() + if (rel) curY else 0f
            sampleSvgArc(curX, curY, rx, ry, rotDeg, largeArc, sweep, x, y).forEach { addPt(it.x, it.y) }
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'Z', 'z' -> {
          finishRing()
          curX = startX
          curY = startY
          lastCmd = cmd
        }
        else -> lastCmd = cmd
      }
    }
    finishRing()
    return rings
  }

  private fun sampleSvgArc(
    x0: Float, y0: Float,
    rxIn: Float, ryIn: Float,
    angleDeg: Float,
    largeArc: Boolean,
    sweep: Boolean,
    x: Float, y: Float,
  ): List<PointF> {
    if ((x0 == x && y0 == y) || rxIn == 0f || ryIn == 0f) return listOf(PointF(x, y))
    val rad = angleDeg * (PI / 180.0)
    val cosA = cos(rad)
    val sinA = sin(rad)
    val dx2 = (x0 - x) / 2.0
    val dy2 = (y0 - y) / 2.0
    val x1p = cosA * dx2 + sinA * dy2
    val y1p = -sinA * dx2 + cosA * dy2
    var rx = rxIn.toDouble()
    var ry = ryIn.toDouble()
    val lam = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry)
    if (lam > 1.0) {
      val s = sqrt(lam)
      rx *= s
      ry *= s
    }
    val rxSq = rx * rx
    val rySq = ry * ry
    val x1pSq = x1p * x1p
    val y1pSq = y1p * y1p
    val num = max(0.0, rxSq * rySq - rxSq * y1pSq - rySq * x1pSq)
    val den = rxSq * y1pSq + rySq * x1pSq
    val factor = if (den < 1e-12) 0.0 else sqrt(num / den) * if (largeArc == sweep) -1.0 else 1.0
    val cxp = factor * (rx * y1p) / ry
    val cyp = factor * -(ry * x1p) / rx
    val cx = cosA * cxp - sinA * cyp + (x0 + x) / 2.0
    val cy = sinA * cxp + cosA * cyp + (y0 + y) / 2.0

    fun vecAngle(ux: Double, uy: Double, vx: Double, vy: Double): Double {
      val dot = ux * vx + uy * vy
      val len = hypot(ux, uy) * hypot(vx, vy)
      val c = (dot / len.coerceAtLeast(1e-12)).coerceIn(-1.0, 1.0)
      val ang = acos(c)
      return if (ux * vy - uy * vx < 0) -ang else ang
    }

    val theta1 = vecAngle(1.0, 0.0, (x1p - cxp) / rx, (y1p - cyp) / ry)
    var dTheta = vecAngle((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry)
    if (!sweep && dTheta > 0) dTheta -= 2.0 * PI
    if (sweep && dTheta < 0) dTheta += 2.0 * PI

    val segs = max(6, ceil(abs(dTheta) / (PI / 8.0)).roundToInt())
    return (1..segs).map { i ->
      val t = theta1 + dTheta * i / segs
      val px = rx * cos(t)
      val py = ry * sin(t)
      PointF((cosA * px - sinA * py + cx).toFloat(), (sinA * px + cosA * py + cy).toFloat())
    }
  }

  private fun tokenizeSvg(d: String): List<String> {
    val out = mutableListOf<String>()
    var i = 0
    while (i < d.length) {
      val ch = d[i]
      when {
        ch.isWhitespace() || ch == ',' -> i++
        ch.isLetter() -> {
          out.add(ch.toString())
          i++
        }
        ch == '-' || ch == '+' || ch == '.' || ch.isDigit() -> {
          val start = i
          if (ch == '-' || ch == '+') i++
          var seenDot = ch == '.'
          while (i < d.length) {
            val c = d[i]
            if (c.isDigit()) {
              i++
            } else if (c == '.' && !seenDot) {
              seenDot = true
              i++
            } else if ((c == 'e' || c == 'E') && i + 1 < d.length) {
              i++
              if (i < d.length && (d[i] == '+' || d[i] == '-')) i++
            } else {
              break
            }
          }
          out.add(d.substring(start, i))
        }
        else -> i++
      }
    }
    return out
  }
}
