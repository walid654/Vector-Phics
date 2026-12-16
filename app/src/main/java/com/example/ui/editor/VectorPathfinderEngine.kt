package com.example.ui.editor

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import com.example.ai.SvgPathParser
import com.example.model.CanvasElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorIconPrimitiveKind
import com.example.model.VectorPathElement
import com.example.ui.components.VectorIconPathCache
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PathfinderOp(val label: String) {
  UNITE("Unite"),
  SUBTRACT("Subtract"),
  INTERSECT("Intersect"),
  EXCLUDE("Exclude"),
}

object VectorPathfinderEngine {

  fun supportsElement(element: CanvasElement): Boolean =
    element is ShapeElement || element is VectorPathElement || element is VectorIconElement

  fun combine(elements: List<CanvasElement>, op: PathfinderOp): VectorPathElement? {
    val vectorElements = elements.filter(::supportsElement)
    if (vectorElements.size < 2) return null

    val transformedPaths = vectorElements.mapNotNull(::elementToArtboardPath)
    if (transformedPaths.size < 2) return null

    val pathOp =
      when (op) {
        PathfinderOp.UNITE -> Path.Op.UNION
        PathfinderOp.SUBTRACT -> Path.Op.DIFFERENCE
        PathfinderOp.INTERSECT -> Path.Op.INTERSECT
        PathfinderOp.EXCLUDE -> Path.Op.XOR
      }

    val combined = Path(transformedPaths.first())
    var nativeOpsOk = true
    for (i in 1 until transformedPaths.size) {
      if (!combined.op(transformedPaths[i], pathOp)) {
        nativeOpsOk = false
      }
    }

    var bounds = RectF()
    var contours: List<List<PointF>> = emptyList()
    if (nativeOpsOk) {
      combined.computeBounds(bounds, true)
      if (!bounds.isEmpty && bounds.width() >= 2f && bounds.height() >= 2f) {
        contours = extractSimplifiedContours(combined)
      }
    }

    if (contours.isEmpty()) {
      val polySets = vectorElements.map(PolygonBooleanOps::elementToArtboardPolygons)
      if (polySets.any { it.isEmpty() } || polySets.size < 2) return null
      val polyContours = PolygonBooleanOps.combinePolygons(polySets, op)
      if (polyContours.isEmpty()) return null
      val computedBounds = RectF(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY)
      polyContours.forEach { ring ->
        ring.forEach { pt ->
          if (pt.x < computedBounds.left) computedBounds.left = pt.x
          if (pt.y < computedBounds.top) computedBounds.top = pt.y
          if (pt.x > computedBounds.right) computedBounds.right = pt.x
          if (pt.y > computedBounds.bottom) computedBounds.bottom = pt.y
        }
      }
      if (computedBounds.width() < 2f || computedBounds.height() < 2f) return null
      bounds = computedBounds
      contours = polyContours
    }

    val bw = bounds.width().coerceAtLeast(1f)
    val bh = bounds.height().coerceAtLeast(1f)

    val primaryContour = contours.maxByOrNull { it.size } ?: contours.first()
    val primaryNodes =
      primaryContour.map { pt ->
        VectorAnchorNode(
          xFraction = ((pt.x - bounds.left) / bw).coerceIn(0f, 1f),
          yFraction = ((pt.y - bounds.top) / bh).coerceIn(0f, 1f),
          isSmooth = false,
        )
      }

    val compoundSvg =
      if (contours.size > 1) {
        buildString {
          contours.forEachIndexed { cIdx, pts ->
            if (pts.size >= 3) {
              if (cIdx > 0) append(' ')
              pts.forEachIndexed { pIdx, pt ->
                val nx = (((pt.x - bounds.left) / bw) * 1000f).roundToInt()
                val ny = (((pt.y - bounds.top) / bh) * 1000f).roundToInt()
                append(if (pIdx == 0) "M $nx $ny" else " L $nx $ny")
              }
              append(" Z")
            }
          }
        }.ifBlank { null }
      } else {
        null
      }

    val base = vectorElements.first()
    val baseFillHex: String?
    val gradientEnd: String?
    val gradientStops: List<String>
    val gradientAngle: Float
    val isRadial: Boolean
    val strokeColor: String
    val strokeWidth: Float
    val strokeStyle: StrokeStyle
    val effect =
      when (base) {
        is ShapeElement -> {
          baseFillHex = base.fillColorHex
          gradientEnd = base.gradientHexEnd
          gradientStops = base.gradientStopsHex
          gradientAngle = base.gradientAngleDeg
          isRadial = base.isRadialGradient
          strokeColor = base.strokeColorHex
          strokeWidth = base.strokeWidthDp
          strokeStyle = base.strokeStyle
          base.effect
        }
        is VectorPathElement -> {
          baseFillHex = base.fillColorHex ?: "#4F46E5"
          gradientEnd = base.gradientHexEnd
          gradientStops = base.gradientStopsHex
          gradientAngle = base.gradientAngleDeg
          isRadial = base.isRadialGradient
          strokeColor = base.strokeColorHex
          strokeWidth = base.strokeWidthDp
          strokeStyle = base.strokeStyle
          base.effect
        }
        is VectorIconElement -> {
          baseFillHex = base.fillColorHex
          gradientEnd = base.gradientHexEnd
          gradientStops = base.gradientStopsHex
          gradientAngle = base.gradientAngleDeg
          isRadial = base.isRadialGradient
          strokeColor = "#0F172A"
          strokeWidth = 0f
          strokeStyle = StrokeStyle.SOLID
          base.effect
        }
        else -> return null
      }

    return VectorPathElement(
      name = "${op.label} Shape",
      x = bounds.left,
      y = bounds.top,
      width = bw,
      height = bh,
      rotationDeg = 0f,
      opacity = base.opacity,
      blendMode = base.blendMode,
      nodes = primaryNodes,
      isClosed = true,
      fillColorHex = baseFillHex,
      gradientHexEnd = gradientEnd,
      gradientStopsHex = gradientStops,
      gradientAngleDeg = gradientAngle,
      isRadialGradient = isRadial,
      strokeColorHex = strokeColor,
      strokeWidthDp = strokeWidth,
      strokeStyle = strokeStyle,
      effect = effect,
      compoundSvgPath = compoundSvg,
    )
  }

  private fun elementToArtboardPath(element: CanvasElement): Path? {
    val localPath =
      when (element) {
        is ShapeElement -> buildShapePath(element)
        is VectorPathElement -> buildVectorElementPath(element)
        is VectorIconElement -> buildVectorIconPath(element)
        else -> null
      } ?: return null

    val matrix = Matrix().apply {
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
    return Path(localPath).apply { transform(matrix) }
  }

  private fun buildVectorElementPath(el: VectorPathElement): Path? {
    val w = el.width
    val h = el.height
    if (!el.compoundSvgPath.isNullOrBlank()) {
      val parsed = SvgPathParser.parse(el.compoundSvgPath)
      val m = Matrix().apply { setScale(w / 1000f, h / 1000f) }
      return Path(parsed).apply {
        transform(m)
        fillType = Path.FillType.EVEN_ODD
      }
    }
    if (el.nodes.size < 2) return null
    val path = Path()
    val first = el.nodes.first()
    path.moveTo(first.xFraction * w, first.yFraction * h)
    val segCount = if (el.isClosed && el.nodes.size >= 2) el.nodes.size else el.nodes.size - 1
    for (i in 0 until segCount) {
      val p0 = el.nodes[i]
      val p1 = el.nodes[(i + 1) % el.nodes.size]
      val x1 = p1.xFraction * w
      val y1 = p1.yFraction * h
      val hasHandles =
        p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (hasHandles) {
        path.cubicTo(
          (p0.xFraction + p0.handleOutDx) * w,
          (p0.yFraction + p0.handleOutDy) * h,
          (p1.xFraction + p1.handleInDx) * w,
          (p1.yFraction + p1.handleInDy) * h,
          x1,
          y1,
        )
      } else {
        path.lineTo(x1, y1)
      }
    }
    path.close()
    return path
  }

  private fun buildVectorIconPath(el: VectorIconElement): Path? {
    if (el.primitives.isEmpty()) return null
    val sx = el.width.coerceAtLeast(1f) / 24f
    val sy = el.height.coerceAtLeast(1f) / 24f
    val acc = Path()
    var hasAny = false
    el.primitives.forEach { prim ->
      val effX = prim.scale * sx
      val effY = prim.scale * sy
      val offX = prim.tx * sx
      val offY = prim.ty * sy
      val part =
        when (prim.kind) {
          VectorIconPrimitiveKind.PATH -> {
            val raw = VectorIconPathCache.androidPathFor(prim.d)
            val m =
              Matrix().apply {
                setScale(effX, effY)
                postTranslate(offX, offY)
              }
            Path(raw).apply { transform(m) }
          }
          VectorIconPrimitiveKind.CIRCLE -> {
            val cx = offX + prim.x * effX
            val cy = offY + prim.y * effY
            val rx = prim.rx * effX
            val ry = prim.rx * effY
            Path().apply { addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW) }
          }
          VectorIconPrimitiveKind.RECT -> {
            val left = offX + prim.x * effX
            val top = offY + prim.y * effY
            val rx = prim.rx * effX
            val ry = prim.rx * effY
            Path().apply {
              addRoundRect(
                RectF(left, top, left + prim.w * effX, top + prim.h * effY),
                rx,
                ry,
                Path.Direction.CW,
              )
            }
          }
        }
      if (!hasAny) {
        acc.set(part)
        hasAny = true
      } else {
        acc.op(part, Path.Op.UNION)
      }
    }
    return acc.takeIf { hasAny }
  }

  private fun buildShapePath(shape: ShapeElement): Path? {
    val w = shape.width
    val h = shape.height
    val rect = RectF(0f, 0f, w, h)
    return when (shape.shapeKind) {
      ShapeKind.LINE,
      ShapeKind.DASHED_LINE,
      ShapeKind.DOTTED_LINE -> {
        val thickness = (shape.strokeWidthDp.coerceAtLeast(4f) * 2f).coerceAtMost(h)
        val top = (h - thickness) / 2f
        Path().apply {
          addRoundRect(
            RectF(0f, top, w, top + thickness),
            thickness / 2f,
            thickness / 2f,
            Path.Direction.CW,
          )
        }
      }
      ShapeKind.RECTANGLE -> Path().apply {
        val r = (shape.cornerRadiusDp * 2f).coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }
      ShapeKind.ROUNDED_RECT -> Path().apply {
        val r = max(min(w, h) * 0.22f, shape.cornerRadiusDp * 2f).coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }
      ShapeKind.PILL -> Path().apply {
        val r = min(w, h) / 2f
        addRoundRect(rect, r, r, Path.Direction.CW)
      }
      ShapeKind.CIRCLE -> Path().apply {
        val d = min(w, h)
        val ox = (w - d) / 2f
        val oy = (h - d) / 2f
        addOval(RectF(ox, oy, ox + d, oy + d), Path.Direction.CW)
      }
      ShapeKind.OVAL -> Path().apply { addOval(rect, Path.Direction.CW) }
      ShapeKind.TRIANGLE -> Path().apply {
        moveTo(w / 2f, 0f); lineTo(w, h); lineTo(0f, h); close()
      }
      ShapeKind.DIAMOND -> Path().apply {
        moveTo(w / 2f, 0f); lineTo(w, h / 2f); lineTo(w / 2f, h); lineTo(0f, h / 2f); close()
      }
      ShapeKind.PARALLELOGRAM -> Path().apply {
        moveTo(w * 0.18f, 0f); lineTo(w, 0f); lineTo(w * 0.82f, h); lineTo(0f, h); close()
      }
      ShapeKind.TRAPEZOID -> Path().apply {
        moveTo(w * 0.2f, 0f); lineTo(w * 0.8f, 0f); lineTo(w, h); lineTo(0f, h); close()
      }
      ShapeKind.PENTAGON -> polygonPath(w, h, 5)
      ShapeKind.HEXAGON -> polygonPath(w, h, 6)
      ShapeKind.OCTAGON -> polygonPath(w, h, 8)
      ShapeKind.POLYGON -> polygonPath(w, h, shape.sides.coerceIn(3, 12))
      ShapeKind.STAR -> starPath(w, h, shape.sides.coerceIn(4, 12), 0.42f)
      ShapeKind.STAR_4 -> starPath(w, h, 4, 0.36f)
      ShapeKind.STAR_8 -> starPath(w, h, 8, 0.46f)
      ShapeKind.BURST -> starPath(w, h, 14, 0.68f)
      ShapeKind.HEART -> Path().apply {
        moveTo(w * 0.5f, h * 0.26f)
        cubicTo(w * 0.5f, h * 0.04f, w * 0.1f, h * 0.02f, w * 0.06f, h * 0.36f)
        cubicTo(w * 0.02f, h * 0.62f, w * 0.32f, h * 0.82f, w * 0.5f, h * 0.96f)
        cubicTo(w * 0.68f, h * 0.82f, w * 0.98f, h * 0.62f, w * 0.94f, h * 0.36f)
        cubicTo(w * 0.9f, h * 0.02f, w * 0.5f, h * 0.04f, w * 0.5f, h * 0.26f)
        close()
      }
      ShapeKind.CLOUD -> Path().apply {
        addOval(RectF(w * 0.05f, h * 0.42f, w * 0.46f, h * 0.86f), Path.Direction.CW)
        addOval(RectF(w * 0.22f, h * 0.16f, w * 0.68f, h * 0.68f), Path.Direction.CW)
        addOval(RectF(w * 0.52f, h * 0.32f, w * 0.95f, h * 0.84f), Path.Direction.CW)
        addRoundRect(RectF(w * 0.16f, h * 0.56f, w * 0.86f, h * 0.86f), h * 0.15f, h * 0.15f, Path.Direction.CW)
      }
      ShapeKind.CROSS -> Path().apply {
        moveTo(w * 0.34f, 0f); lineTo(w * 0.66f, 0f)
        lineTo(w * 0.66f, h * 0.34f); lineTo(w, h * 0.34f)
        lineTo(w, h * 0.66f); lineTo(w * 0.66f, h * 0.66f)
        lineTo(w * 0.66f, h); lineTo(w * 0.34f, h)
        lineTo(w * 0.34f, h * 0.66f); lineTo(0f, h * 0.66f)
        lineTo(0f, h * 0.34f); lineTo(w * 0.34f, h * 0.34f)
        close()
      }
      ShapeKind.SHIELD -> Path().apply {
        moveTo(w * 0.5f, 0f)
        lineTo(w * 0.94f, h * 0.16f)
        cubicTo(w * 0.94f, h * 0.58f, w * 0.74f, h * 0.84f, w * 0.5f, h)
        cubicTo(w * 0.26f, h * 0.84f, w * 0.06f, h * 0.58f, w * 0.06f, h * 0.16f)
        close()
      }
      ShapeKind.CRESCENT -> {
        val outer = Path().apply { addOval(rect, Path.Direction.CW) }
        val inner = Path().apply { addOval(RectF(w * 0.28f, -h * 0.06f, w * 1.12f, h * 0.94f), Path.Direction.CW) }
        Path().apply { op(outer, inner, Path.Op.DIFFERENCE) }
      }
      ShapeKind.RING -> {
        val outer = Path().apply { addOval(rect, Path.Direction.CW) }
        val inner = Path().apply { addOval(RectF(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f), Path.Direction.CW) }
        Path().apply { op(outer, inner, Path.Op.DIFFERENCE) }
      }
      ShapeKind.ARCH -> Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.45f)
        arcTo(RectF(0f, 0f, w, h * 0.9f), 180f, 180f, false)
        lineTo(w, h)
        close()
      }
      ShapeKind.SEMICIRCLE -> Path().apply {
        moveTo(0f, h)
        arcTo(RectF(0f, h * 0.08f, w, h * 1.92f), 180f, 180f, false)
        close()
      }
      ShapeKind.WAVE -> Path().apply {
        moveTo(0f, h * 0.45f)
        cubicTo(w * 0.28f, 0f, w * 0.65f, h * 0.85f, w, h * 0.35f)
        lineTo(w, h); lineTo(0f, h); close()
      }
      ShapeKind.ARROW -> Path().apply {
        val st = h * 0.34f; val sb = h * 0.66f; val hs = w * 0.62f
        moveTo(0f, st); lineTo(hs, st); lineTo(hs, 0f); lineTo(w, h / 2f)
        lineTo(hs, h); lineTo(hs, sb); lineTo(0f, sb); close()
      }
      ShapeKind.LEFT_ARROW -> Path().apply {
        val st = h * 0.34f; val sb = h * 0.66f; val hs = w * 0.38f
        moveTo(0f, h / 2f); lineTo(hs, 0f); lineTo(hs, st); lineTo(w, st)
        lineTo(w, sb); lineTo(hs, sb); lineTo(hs, h); close()
      }
      ShapeKind.UP_ARROW -> Path().apply {
        val sl = w * 0.34f; val sr = w * 0.66f; val hs = h * 0.38f
        moveTo(w / 2f, 0f); lineTo(w, hs); lineTo(sr, hs); lineTo(sr, h)
        lineTo(sl, h); lineTo(sl, hs); lineTo(0f, hs); close()
      }
      ShapeKind.DOWN_ARROW -> Path().apply {
        val sl = w * 0.34f; val sr = w * 0.66f; val hs = h * 0.62f
        moveTo(sl, 0f); lineTo(sr, 0f); lineTo(sr, hs); lineTo(w, hs)
        lineTo(w / 2f, h); lineTo(0f, hs); lineTo(sl, hs); close()
      }
      ShapeKind.DOUBLE_ARROW -> Path().apply {
        val st = h * 0.34f; val sb = h * 0.66f
        moveTo(0f, h / 2f); lineTo(w * 0.25f, h * 0.1f); lineTo(w * 0.25f, st)
        lineTo(w * 0.75f, st); lineTo(w * 0.75f, h * 0.1f); lineTo(w, h / 2f)
        lineTo(w * 0.75f, h * 0.9f); lineTo(w * 0.75f, sb); lineTo(w * 0.25f, sb)
        lineTo(w * 0.25f, h * 0.9f); close()
      }
      ShapeKind.CHEVRON -> Path().apply {
        moveTo(0f, h * 0.15f); lineTo(w * 0.62f, h * 0.15f); lineTo(w, h / 2f)
        lineTo(w * 0.62f, h * 0.85f); lineTo(0f, h * 0.85f); lineTo(w * 0.38f, h / 2f); close()
      }
      ShapeKind.SPEECH_BUBBLE -> Path().apply {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.16f, shape.cornerRadiusDp * 2f).coerceAtMost(min(w, bodyH) / 2f)
        addRoundRect(RectF(0f, 0f, w, bodyH), r, r, Path.Direction.CW)
        moveTo(w * 0.22f, bodyH - 2f); lineTo(w * 0.14f, h); lineTo(w * 0.38f, bodyH - 2f); close()
      }
    }
  }

  private fun polygonPath(w: Float, h: Float, sides: Int): Path {
    val cx = w / 2f
    val cy = h / 2f
    return Path().apply {
      for (i in 0 until sides) {
        val angle = -PI / 2.0 + i * 2.0 * PI / sides
        val px = cx + (cx * cos(angle)).toFloat()
        val py = cy + (cy * sin(angle)).toFloat()
        if (i == 0) moveTo(px, py) else lineTo(px, py)
      }
      close()
    }
  }

  private fun starPath(w: Float, h: Float, points: Int, innerRatio: Float): Path {
    val cx = w / 2f
    val cy = h / 2f
    return Path().apply {
      for (i in 0 until points * 2) {
        val angle = -PI / 2.0 + i * PI / points
        val rScale = if (i % 2 == 0) 1f else innerRatio
        val px = cx + (cx * rScale * cos(angle)).toFloat()
        val py = cy + (cy * rScale * sin(angle)).toFloat()
        if (i == 0) moveTo(px, py) else lineTo(px, py)
      }
      close()
    }
  }

  private fun extractSimplifiedContours(path: Path): List<List<PointF>> {
    val pm = PathMeasure(path, false)
    val contours = mutableListOf<List<PointF>>()
    val pos = FloatArray(2)
    do {
      val len = pm.length
      if (len > 1f) {
        val steps = (len / 4f).roundToInt().coerceIn(24, 160)
        val raw = ArrayList<PointF>(steps + 1)
        for (i in 0 until steps) {
          val dist = len * (i.toFloat() / steps.toFloat())
          if (pm.getPosTan(dist, pos, null)) {
            raw.add(PointF(pos[0], pos[1]))
          }
        }
        val simplified = simplifyClosedPolygon(raw, epsilon = 1.25f)
        if (simplified.size >= 3) {
          contours.add(simplified)
        }
      }
    } while (pm.nextContour())
    return contours
  }

  private fun simplifyClosedPolygon(pts: List<PointF>, epsilon: Float): List<PointF> {
    if (pts.size <= 4) return pts
    val rdp = rdpSimplify(pts, epsilon)
    // Remove closing duplicate if very close to start
    return if (rdp.size > 3 && hypot((rdp.last().x - rdp.first().x).toDouble(), (rdp.last().y - rdp.first().y).toDouble()) < epsilon * 1.5) {
      rdp.dropLast(1)
    } else {
      rdp
    }
  }

  private fun rdpSimplify(points: List<PointF>, epsilon: Float): List<PointF> {
    if (points.size < 3) return points
    val first = points.first()
    val last = points.last()
    var maxDist = 0f
    var index = 0
    for (i in 1 until points.lastIndex) {
      val d = perpendicularDistance(points[i], first, last)
      if (d > maxDist) {
        maxDist = d
        index = i
      }
    }
    return if (maxDist > epsilon) {
      val left = rdpSimplify(points.subList(0, index + 1), epsilon)
      val right = rdpSimplify(points.subList(index, points.size), epsilon)
      left.dropLast(1) + right
    } else {
      listOf(first, last)
    }
  }

  private fun perpendicularDistance(p: PointF, a: PointF, b: PointF): Float {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val lenSq = dx * dx + dy * dy
    if (lenSq < 1e-4f) {
      return hypot((p.x - a.x).toDouble(), (p.y - a.y).toDouble()).toFloat()
    }
    val area2 = abs(dx * (a.y - p.y) - (a.x - p.x) * dy)
    return (area2 / kotlin.math.sqrt(lenSq.toDouble())).toFloat()
  }
}
