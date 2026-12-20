package com.example.model

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asComposePath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Single canonical geometry builder for all [ShapeKind]s.
 * Every shape is tightly normalized to [0..w, 0..h] so the selection box,
 * corner handles, canvas fill, effects, bitmap export, SVG export, and pathfinder
 * align edge-to-edge on every shape.
 */
object ShapeGeometry {

  fun buildAndroidPath(
    kind: ShapeKind,
    w: Float,
    h: Float,
    cornerRadiusDp: Float = 0f,
    sides: Int = 6,
    scale: Float = 1f,
  ): Path? {
    if (w <= 0.5f || h <= 0.5f) return null
    val cornerFrac = (cornerRadiusDp / 100f).coerceIn(0f, 1f)
    val rect = RectF(0f, 0f, w, h)

    return when (kind) {
      ShapeKind.LINE,
      ShapeKind.DASHED_LINE,
      ShapeKind.DOTTED_LINE -> null

      ShapeKind.RECTANGLE -> Path().apply {
        val r = max(cornerRadiusDp * 2f * scale, cornerFrac * min(w, h) / 2f).coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }

      ShapeKind.ROUNDED_RECT -> Path().apply {
        val r = max(min(w, h) * 0.16f, max(cornerRadiusDp * 2f * scale, cornerFrac * min(w, h) / 2f))
          .coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }

      ShapeKind.TALL_ROUNDED_RECT -> Path().apply {
        val r = max(min(w, h) * 0.28f, cornerFrac * min(w, h) / 2f).coerceAtMost(min(w, h) / 2f)
        addRoundRect(rect, r, r, Path.Direction.CW)
      }

      ShapeKind.PILL,
      ShapeKind.RECT_TERMINATOR -> Path().apply {
        val r = min(w, h) / 2f
        addRoundRect(rect, r, r, Path.Direction.CW)
      }

      ShapeKind.CIRCLE,
      ShapeKind.OVAL -> Path().apply { addOval(rect, Path.Direction.CW) }

      ShapeKind.RING -> Path().apply {
        fillType = Path.FillType.EVEN_ODD
        addOval(rect, Path.Direction.CW)
        addOval(RectF(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f), Path.Direction.CW)
      }

      ShapeKind.TRIANGLE -> roundedFractionsPath(
        listOf(0.5f to 0f, 1f to 1f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.INVERTED_TRIANGLE -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0f, 0.5f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.RIGHT_TRIANGLE -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 1f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.DIAMOND,
      ShapeKind.DECISION_DIAMOND -> roundedFractionsPath(
        listOf(0.5f to 0f, 1f to 0.5f, 0.5f to 1f, 0f to 0.5f),
        w, h, cornerFrac,
      )

      ShapeKind.PARALLELOGRAM,
      ShapeKind.FLOW_PARALLELOGRAM -> roundedFractionsPath(
        listOf(0.18f to 0f, 1f to 0f, 0.82f to 1f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.TRAPEZOID -> roundedFractionsPath(
        listOf(0.2f to 0f, 0.8f to 0f, 1f to 1f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.INVERTED_TRAPEZOID -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0f, 0.8f to 1f, 0.2f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.HOME_PLATE -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0f, 1f to 0.66f, 0.5f to 1f, 0f to 0.66f),
        w, h, cornerFrac,
      )

      ShapeKind.TICKET -> Path().apply {
        val rx = w * 0.16f
        val ry = h * 0.24f
        moveTo(rx, 0f)
        lineTo(w - rx, 0f)
        quadTo(w - rx, ry, w, ry)
        lineTo(w, h - ry)
        quadTo(w - rx, h - ry, w - rx, h)
        lineTo(rx, h)
        quadTo(rx, h - ry, 0f, h - ry)
        lineTo(0f, ry)
        quadTo(rx, ry, rx, 0f)
        close()
      }

      ShapeKind.PREP_HEXAGON -> roundedFractionsPath(
        listOf(0.2f to 0f, 0.8f to 0f, 1f to 0.5f, 0.8f to 1f, 0.2f to 1f, 0f to 0.5f),
        w, h, cornerFrac,
      )

      ShapeKind.PENTAGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(5), w, h, cornerFrac)
      ShapeKind.HEXAGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(6), w, h, cornerFrac)
      ShapeKind.HEPTAGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(7), w, h, cornerFrac)
      ShapeKind.OCTAGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(8), w, h, cornerFrac)
      ShapeKind.DECAGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(10), w, h, cornerFrac)
      ShapeKind.DODECAGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(12), w, h, cornerFrac)
      ShapeKind.POLYGON -> roundedFractionsPath(TightShapeGeometry.polygonFractions(sides.coerceIn(3, 20)), w, h, cornerFrac)

      ShapeKind.STAR_4 -> roundedFractionsPath(TightShapeGeometry.starFractions(4, 0.36f), w, h, cornerFrac)
      ShapeKind.STAR -> roundedFractionsPath(TightShapeGeometry.starFractions(sides.coerceIn(4, 20), 0.42f), w, h, cornerFrac)
      ShapeKind.STAR_6 -> roundedFractionsPath(TightShapeGeometry.starFractions(6, 0.48f), w, h, cornerFrac)
      ShapeKind.STAR_7 -> roundedFractionsPath(TightShapeGeometry.starFractions(7, 0.46f), w, h, cornerFrac)
      ShapeKind.STAR_8 -> roundedFractionsPath(TightShapeGeometry.starFractions(8, 0.46f), w, h, cornerFrac)
      ShapeKind.STAR_10 -> roundedFractionsPath(TightShapeGeometry.starFractions(10, 0.54f), w, h, cornerFrac)
      ShapeKind.BURST -> roundedFractionsPath(TightShapeGeometry.starFractions(14, 0.68f), w, h, cornerFrac)

      ShapeKind.CROSS -> roundedFractionsPath(
        listOf(
          0.34f to 0f, 0.66f to 0f, 0.66f to 0.34f, 1f to 0.34f,
          1f to 0.66f, 0.66f to 0.66f, 0.66f to 1f, 0.34f to 1f,
          0.34f to 0.66f, 0f to 0.66f, 0f to 0.34f, 0.34f to 0.34f,
        ),
        w, h, cornerFrac,
      )

      ShapeKind.ARCH -> Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.45f)
        arcTo(RectF(0f, 0f, w, h * 0.9f), 180f, 180f, false)
        lineTo(w, h)
        close()
      }

      ShapeKind.U_ARCH -> Path().apply {
        moveTo(0f, 0f)
        lineTo(0f, h * 0.55f)
        arcTo(RectF(0f, h * 0.1f, w, h), 180f, -180f, false)
        lineTo(w, 0f)
        close()
      }

      ShapeKind.SEMICIRCLE -> Path().apply {
        moveTo(0f, h)
        arcTo(RectF(0f, 0f, w, h * 2f), 180f, 180f, false)
        close()
      }

      ShapeKind.QUARTER_CIRCLE -> Path().apply {
        moveTo(0f, 0f)
        arcTo(RectF(-w, 0f, w, h * 2f), -90f, 90f, false)
        lineTo(0f, h)
        close()
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.RAINBOW_ARC -> Path().apply {
        moveTo(0f, h)
        arcTo(RectF(0f, 0f, w, h * 2f), 180f, 180f, false)
        lineTo(w * 0.68f, h)
        arcTo(RectF(w * 0.32f, h * 0.36f, w * 0.68f, h * 1.64f), 0f, -180f, false)
        close()
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.SHIELD -> Path().apply {
        moveTo(w * 0.5f, 0f)
        lineTo(w, h * 0.16f)
        cubicTo(w, h * 0.58f, w * 0.76f, h * 0.84f, w * 0.5f, h)
        cubicTo(w * 0.24f, h * 0.84f, 0f, h * 0.58f, 0f, h * 0.16f)
        close()
      }

      ShapeKind.CRESCENT -> {
        val outer = Path().apply { addOval(rect, Path.Direction.CW) }
        val inner = Path().apply { addOval(RectF(w * 0.28f, -h * 0.06f, w * 1.12f, h * 0.94f), Path.Direction.CW) }
        Path().apply {
          op(outer, inner, Path.Op.DIFFERENCE)
          normalizeAndroidPathToBox(this, w, h)
        }
      }

      ShapeKind.WAVE -> buildNodesAndroidPath(TightShapeGeometry.waveNodes, w, h)

      ShapeKind.ARROW -> roundedFractionsPath(
        listOf(0f to 0.34f, 0.62f to 0.34f, 0.62f to 0f, 1f to 0.5f, 0.62f to 1f, 0.62f to 0.66f, 0f to 0.66f),
        w, h, cornerFrac,
      )

      ShapeKind.LEFT_ARROW -> roundedFractionsPath(
        listOf(0f to 0.5f, 0.38f to 0f, 0.38f to 0.34f, 1f to 0.34f, 1f to 0.66f, 0.38f to 0.66f, 0.38f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.UP_ARROW -> roundedFractionsPath(
        listOf(0.5f to 0f, 1f to 0.38f, 0.66f to 0.38f, 0.66f to 1f, 0.34f to 1f, 0.34f to 0.38f, 0f to 0.38f),
        w, h, cornerFrac,
      )

      ShapeKind.DOWN_ARROW -> roundedFractionsPath(
        listOf(0.34f to 0f, 0.66f to 0f, 0.66f to 0.62f, 1f to 0.62f, 0.5f to 1f, 0f to 0.62f, 0.34f to 0.62f),
        w, h, cornerFrac,
      )

      ShapeKind.DOUBLE_ARROW -> roundedFractionsPath(
        listOf(
          0f to 0.5f, 0.25f to 0f, 0.25f to 0.32f, 0.75f to 0.32f, 0.75f to 0f,
          1f to 0.5f, 0.75f to 1f, 0.75f to 0.68f, 0.25f to 0.68f, 0.25f to 1f,
        ),
        w, h, cornerFrac,
      )

      ShapeKind.DOUBLE_VERTICAL_ARROW -> roundedFractionsPath(
        listOf(
          0.5f to 0f, 1f to 0.25f, 0.68f to 0.25f, 0.68f to 0.75f, 1f to 0.75f,
          0.5f to 1f, 0f to 0.75f, 0.32f to 0.75f, 0.32f to 0.25f, 0f to 0.25f,
        ),
        w, h, cornerFrac,
      )

      ShapeKind.PENTAGON_ARROW -> roundedFractionsPath(
        listOf(0f to 0f, 0.72f to 0f, 1f to 0.5f, 0.72f to 1f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.NOTCHED_ARROW -> roundedFractionsPath(
        listOf(0f to 0.16f, 0.65f to 0.16f, 0.56f to 0f, 1f to 0.5f, 0.56f to 1f, 0.65f to 0.84f, 0f to 0.84f, 0.16f to 0.5f),
        w, h, cornerFrac,
      )

      ShapeKind.CHEVRON -> roundedFractionsPath(
        listOf(0f to 0f, 0.62f to 0f, 1f to 0.5f, 0.62f to 1f, 0f to 1f, 0.38f to 0.5f),
        w, h, cornerFrac,
      )

      ShapeKind.CONCAVE_CHEVRON -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0.5f, 0f to 1f, 0.28f to 0.5f),
        w, h, cornerFrac,
      )

      ShapeKind.DOCUMENT -> Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w, h * 0.82f)
        cubicTo(w * 0.68f, h * 0.62f, w * 0.32f, h * 1.12f, 0f, h * 0.86f)
        close()
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.SPEECH_BUBBLE_SQUARE -> Path().apply {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.08f, cornerFrac * min(w, bodyH) / 2f).coerceAtMost(min(w, bodyH) / 2f)
        val body = Path().apply { addRoundRect(RectF(0f, 0f, w, bodyH), r, r, Path.Direction.CW) }
        val tail = Path().apply {
          moveTo(w * 0.38f, bodyH * 0.88f)
          lineTo(w * 0.5f, h)
          lineTo(w * 0.62f, bodyH * 0.88f)
          close()
        }
        op(body, tail, Path.Op.UNION)
      }

      ShapeKind.SPEECH_BUBBLE -> Path().apply {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.24f, cornerFrac * min(w, bodyH) / 2f).coerceAtMost(min(w, bodyH) / 2f)
        val body = Path().apply { addRoundRect(RectF(0f, 0f, w, bodyH), r, r, Path.Direction.CW) }
        val tail = Path().apply {
          moveTo(w * 0.22f, bodyH * 0.86f)
          lineTo(w * 0.14f, h)
          lineTo(w * 0.40f, bodyH * 0.86f)
          close()
        }
        op(body, tail, Path.Op.UNION)
      }

      ShapeKind.SPEECH_BUBBLE_RIGHT -> Path().apply {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.34f, cornerFrac * min(w, bodyH) / 2f).coerceAtMost(min(w, bodyH) / 2f)
        val body = Path().apply { addRoundRect(RectF(0f, 0f, w, bodyH), r, r, Path.Direction.CW) }
        val tail = Path().apply {
          moveTo(w * 0.60f, bodyH * 0.85f)
          lineTo(w * 0.86f, h)
          lineTo(w * 0.78f, bodyH * 0.82f)
          close()
        }
        op(body, tail, Path.Op.UNION)
      }

      ShapeKind.SPEECH_BUBBLE_LEFT -> Path().apply {
        val bodyH = h * 0.78f
        val r = max(min(w, bodyH) * 0.34f, cornerFrac * min(w, bodyH) / 2f).coerceAtMost(min(w, bodyH) / 2f)
        val body = Path().apply { addRoundRect(RectF(0f, 0f, w, bodyH), r, r, Path.Direction.CW) }
        val tail = Path().apply {
          moveTo(w * 0.22f, bodyH * 0.82f)
          lineTo(w * 0.14f, h)
          lineTo(w * 0.40f, bodyH * 0.85f)
          close()
        }
        op(body, tail, Path.Op.UNION)
      }

      ShapeKind.THOUGHT_CLOUD -> Path().apply {
        val body = buildCloudAndroidPath(w, h * 0.78f, lobes = 7)
        addPath(body)
        addOval(RectF(w * 0.26f, h * 0.78f, w * 0.40f, h * 0.90f), Path.Direction.CW)
        addOval(RectF(w * 0.14f, h * 0.90f, w * 0.24f, h), Path.Direction.CW)
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.CLOUD -> buildCloudAndroidPath(w, h, lobes = 6)
      ShapeKind.CLOUD_PUFFY -> buildCloudAndroidPath(w, h, lobes = 4)
      ShapeKind.CLOUD_SCALLOP -> buildCloudAndroidPath(w, h, lobes = 10)
      ShapeKind.CLOUD_SOFT -> buildCloudAndroidPath(w, h, lobes = 5)
      ShapeKind.CLOUD_CLASSIC -> Path().apply {
        addOval(RectF(0f, h * 0.32f, w * 0.44f, h), Path.Direction.CW)
        addOval(RectF(w * 0.20f, 0f, w * 0.72f, h * 0.64f), Path.Direction.CW)
        addOval(RectF(w * 0.54f, h * 0.24f, w, h), Path.Direction.CW)
        addRoundRect(RectF(w * 0.18f, h * 0.52f, w * 0.82f, h), h * 0.24f, h * 0.24f, Path.Direction.CW)
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.HEART -> buildNodesAndroidPath(TightShapeGeometry.heartNodes, w, h)

      ShapeKind.HEART_PLUMP -> buildHeartVariant(w, h, notchY = 0.22f, lobeLift = -0.10f, sideSpread = 1.06f)
      ShapeKind.HEART_TALL -> buildHeartVariant(w, h, notchY = 0.28f, lobeLift = -0.02f, sideSpread = 0.86f)
      ShapeKind.HEART_TILTED -> Path().apply {
        addPath(buildNodesAndroidPath(TightShapeGeometry.heartNodes, w, h))
        val m = Matrix().apply { postRotate(-14f, w / 2f, h / 2f) }
        transform(m)
        normalizeAndroidPathToBox(this, w, h)
      }
      ShapeKind.HEART_SOFT -> buildHeartVariant(w, h, notchY = 0.16f, lobeLift = -0.04f, sideSpread = 0.98f)

      ShapeKind.BANNER_SWALLOWTAIL -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0f, 0.84f to 0.5f, 1f to 1f, 0f to 1f, 0.16f to 0.5f),
        w, h, cornerFrac,
      )

      ShapeKind.BANNER_BOOKMARK -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0f, 1f to 1f, 0.5f to 0.72f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.BANNER_POINTED -> roundedFractionsPath(
        listOf(0f to 0f, 1f to 0f, 1f to 0.72f, 0.5f to 1f, 0f to 0.72f),
        w, h, cornerFrac,
      )

      ShapeKind.BANNER_RIBBON -> roundedFractionsPath(
        listOf(0.08f to 0f, 1f to 0f, 0.92f to 1f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.BANNER_NOTCHED -> roundedFractionsPath(
        listOf(0f to 0f, 0.5f to 0.22f, 1f to 0f, 1f to 1f, 0.5f to 0.78f, 0f to 1f),
        w, h, cornerFrac,
      )

      ShapeKind.TEARDROP -> buildTeardropPath(w, h, rotateDeg = -45f)
      ShapeKind.TEARDROP_LEFT -> buildTeardropPath(w, h, rotateDeg = 45f)
      ShapeKind.TEARDROP_INVERTED -> buildTeardropPath(w, h, rotateDeg = 180f)
      ShapeKind.LEAF_DROP -> Path().apply {
        moveTo(w * 0.5f, 0f)
        cubicTo(w * 1.05f, h * 0.28f, w * 1.05f, h * 0.72f, w * 0.5f, h)
        cubicTo(-w * 0.05f, h * 0.72f, -w * 0.05f, h * 0.28f, w * 0.5f, 0f)
        close()
        normalizeAndroidPathToBox(this, w, h)
      }
      ShapeKind.TEARDROP_TILTED -> buildTeardropPath(w, h, rotateDeg = 0f)

      ShapeKind.COG_8 -> buildCogPath(w, h, teeth = 8, hollowRatio = 0.26f)
      ShapeKind.COG_10_SOLID -> buildCogPath(w, h, teeth = 10, hollowRatio = 0f)
      ShapeKind.COG_10 -> buildCogPath(w, h, teeth = 10, hollowRatio = 0.30f)
      ShapeKind.COG_12 -> buildCogPath(w, h, teeth = 12, hollowRatio = 0.32f)
      ShapeKind.COG_14 -> buildCogPath(w, h, teeth = 14, hollowRatio = 0.34f)
      ShapeKind.COG_POINTED -> buildCogPath(w, h, teeth = 12, hollowRatio = 0f, pointed = true)

      ShapeKind.SQUARE_STAR_8 -> roundedFractionsPath(squareStarFractions(8, 0.58f), w, h, cornerFrac)
      ShapeKind.SQUARE_STAR_6 -> roundedFractionsPath(squareStarFractions(6, 0.52f), w, h, cornerFrac)
      ShapeKind.SQUARE_CROSS -> roundedFractionsPath(
        listOf(
          0.32f to 0f, 0.68f to 0f, 0.68f to 0.32f, 1f to 0.32f,
          1f to 0.68f, 0.68f to 0.68f, 0.68f to 1f, 0.32f to 1f,
          0.32f to 0.68f, 0f to 0.68f, 0f to 0.32f, 0.32f to 0.32f,
        ),
        w, h, 0.22f.coerceAtLeast(cornerFrac),
      )
      ShapeKind.SQUARE_STAR_5 -> roundedFractionsPath(TightShapeGeometry.starFractions(5, 0.56f), w, h, 0.14f.coerceAtLeast(cornerFrac))
      ShapeKind.SQUARE_ASTERISK -> roundedFractionsPath(TightShapeGeometry.starFractions(6, 0.38f), w, h, 0.16f.coerceAtLeast(cornerFrac))

      ShapeKind.FLOWER_6 -> buildScallopFlowerPath(w, h, petals = 6, depth = 0.24f)
      ShapeKind.FLOWER_5 -> buildScallopFlowerPath(w, h, petals = 5, depth = 0.26f)
      ShapeKind.FLOWER_8 -> buildScallopFlowerPath(w, h, petals = 8, depth = 0.20f)
      ShapeKind.CLOVER_4 -> buildScallopFlowerPath(w, h, petals = 4, depth = 0.32f)
      ShapeKind.COMPASS_FLOWER -> buildScallopFlowerPath(w, h, petals = 10, depth = 0.18f)

      ShapeKind.PINWHEEL_4 -> Path().apply {
        val pts = listOf(
          0.5f to 0f, 0.72f to 0.32f, 1f to 0.5f, 0.68f to 0.72f,
          0.5f to 1f, 0.28f to 0.68f, 0f to 0.5f, 0.32f to 0.28f,
        )
        pts.forEachIndexed { i, (fx, fy) ->
          val next = pts[(i + 1) % pts.size]
          if (i == 0) moveTo(fx * w, fy * h)
          quadTo(((fx + next.first) * 0.5f + (if (i % 2 == 0) 0.08f else -0.08f)) * w, ((fy + next.second) * 0.5f) * h, next.first * w, next.second * h)
        }
        close()
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.ASTROID_4 -> Path().apply {
        moveTo(w * 0.5f, 0f)
        cubicTo(w * 0.54f, h * 0.46f, w * 0.54f, h * 0.46f, w, h * 0.5f)
        cubicTo(w * 0.54f, h * 0.54f, w * 0.54f, h * 0.54f, w * 0.5f, h)
        cubicTo(w * 0.46f, h * 0.54f, w * 0.46f, h * 0.54f, 0f, h * 0.5f)
        cubicTo(w * 0.46f, h * 0.46f, w * 0.46f, h * 0.46f, w * 0.5f, 0f)
        close()
      }

      ShapeKind.SPLIT_CAPSULE -> Path().apply {
        fillType = Path.FillType.EVEN_ODD
        addRoundRect(RectF(0f, 0f, w, h * 0.44f), h * 0.22f, h * 0.22f, Path.Direction.CW)
        addRoundRect(RectF(0f, h * 0.56f, w, h), h * 0.22f, h * 0.22f, Path.Direction.CW)
      }

      ShapeKind.ANGLE_CAPSULE -> Path().apply {
        moveTo(w * 0.2f, 0f)
        lineTo(w, 0f)
        lineTo(w, h * 0.72f)
        lineTo(w * 0.8f, h)
        lineTo(0f, h)
        lineTo(0f, h * 0.28f)
        close()
      }

      ShapeKind.PARALLELOGRAM_PILL -> Path().apply {
        moveTo(w * 0.25f, 0f)
        arcTo(RectF(w * 0.05f, 0f, w * 0.45f, h * 0.5f), 180f, 90f, false)
        lineTo(w, 0f)
        lineTo(w * 0.75f, h)
        lineTo(0f, h)
        close()
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.PINCHED_STAR_8 -> Path().apply {
        val pts = TightShapeGeometry.starFractions(8, 0.52f)
        pts.forEachIndexed { i, (fx, fy) ->
          val next = pts[(i + 1) % pts.size]
          if (i == 0) moveTo(fx * w, fy * h)
          quadTo(w * 0.5f, h * 0.5f, next.first * w, next.second * h)
        }
        close()
        normalizeAndroidPathToBox(this, w, h)
      }

      ShapeKind.ARC_LINE -> Path().apply {
        moveTo(0f, h)
        cubicTo(0f, h * 0.28f, w * 0.28f, 0f, w, 0f)
      }

      ShapeKind.SPIRAL_LINE -> Path().apply {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val maxR = min(w, h) * 0.48f
        val turns = 3.0
        val steps = 96
        for (i in 0..steps) {
          val t = i.toDouble() / steps
          val angle = -PI / 2.0 + t * turns * 2.0 * PI
          val r = maxR * t
          val x = cx + (r * cos(angle)).toFloat()
          val y = cy + (r * sin(angle)).toFloat()
          if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
      }

      ShapeKind.RECT_GRID -> Path().apply {
        val cols = 4
        val rows = 4
        addRect(0f, 0f, w, h, Path.Direction.CW)
        for (c in 1 until cols) {
          val x = w * c / cols.toFloat()
          moveTo(x, 0f)
          lineTo(x, h)
        }
        for (r in 1 until rows) {
          val y = h * r / rows.toFloat()
          moveTo(0f, y)
          lineTo(w, y)
        }
      }

      ShapeKind.POLAR_GRID -> Path().apply {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val rings = 3
        for (ring in 1..rings) {
          val frac = ring / rings.toFloat()
          val rx = (w * 0.5f) * frac
          val ry = (h * 0.5f) * frac
          addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW)
        }
        val spokes = 8
        for (s in 0 until spokes) {
          val a = s * 2.0 * PI / spokes
          moveTo(cx, cy)
          lineTo(cx + (w * 0.5f * cos(a)).toFloat(), cy + (h * 0.5f * sin(a)).toFloat())
        }
      }
    }
  }

  fun buildComposePath(
    kind: ShapeKind,
    w: Float,
    h: Float,
    cornerRadiusDp: Float = 0f,
    sides: Int = 6,
    scale: Float = 1f,
  ): androidx.compose.ui.graphics.Path? {
    val aPath = buildAndroidPath(kind, w, h, cornerRadiusDp, sides, scale) ?: return null
    return aPath.asComposePath().apply {
      fillType =
        if (aPath.fillType == Path.FillType.EVEN_ODD) PathFillType.EvenOdd
        else PathFillType.NonZero
    }
  }

  fun vectorNodesFor(kind: ShapeKind, sides: Int): List<VectorAnchorNode> {
    return when (kind) {
      ShapeKind.INVERTED_TRIANGLE -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(0.5f, 1f))
      ShapeKind.RIGHT_TRIANGLE -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 1f), VectorAnchorNode(0f, 1f))
      ShapeKind.INVERTED_TRAPEZOID -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(0.8f, 1f), VectorAnchorNode(0.2f, 1f))
      ShapeKind.HOME_PLATE -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(1f, 0.66f), VectorAnchorNode(0.5f, 1f), VectorAnchorNode(0f, 0.66f))
      ShapeKind.PREP_HEXAGON -> listOf(VectorAnchorNode(0.2f, 0f), VectorAnchorNode(0.8f, 0f), VectorAnchorNode(1f, 0.5f), VectorAnchorNode(0.8f, 1f), VectorAnchorNode(0.2f, 1f), VectorAnchorNode(0f, 0.5f))
      ShapeKind.HEPTAGON -> TightShapeGeometry.polygonNodes(7)
      ShapeKind.DECAGON -> TightShapeGeometry.polygonNodes(10)
      ShapeKind.DODECAGON -> TightShapeGeometry.polygonNodes(12)
      ShapeKind.STAR_6 -> TightShapeGeometry.starNodes(6, 0.48f)
      ShapeKind.STAR_7 -> TightShapeGeometry.starNodes(7, 0.46f)
      ShapeKind.STAR_10 -> TightShapeGeometry.starNodes(10, 0.54f)
      ShapeKind.CONCAVE_CHEVRON -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0.5f), VectorAnchorNode(0f, 1f), VectorAnchorNode(0.28f, 0.5f))
      ShapeKind.PENTAGON_ARROW -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(0.72f, 0f), VectorAnchorNode(1f, 0.5f), VectorAnchorNode(0.72f, 1f), VectorAnchorNode(0f, 1f))
      ShapeKind.BANNER_SWALLOWTAIL -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(0.84f, 0.5f), VectorAnchorNode(1f, 1f), VectorAnchorNode(0f, 1f), VectorAnchorNode(0.16f, 0.5f))
      ShapeKind.BANNER_BOOKMARK -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(1f, 1f), VectorAnchorNode(0.5f, 0.72f), VectorAnchorNode(0f, 1f))
      ShapeKind.BANNER_POINTED -> listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(1f, 0.72f), VectorAnchorNode(0.5f, 1f), VectorAnchorNode(0f, 0.72f))
      ShapeKind.SQUARE_STAR_8 -> squareStarFractions(8, 0.58f).map { (x, y) -> VectorAnchorNode(x, y) }
      ShapeKind.SQUARE_STAR_6 -> squareStarFractions(6, 0.52f).map { (x, y) -> VectorAnchorNode(x, y) }
      ShapeKind.ANGLE_CAPSULE -> listOf(VectorAnchorNode(0.2f, 0f), VectorAnchorNode(1f, 0f), VectorAnchorNode(1f, 0.72f), VectorAnchorNode(0.8f, 1f), VectorAnchorNode(0f, 1f), VectorAnchorNode(0f, 0.28f))
      ShapeKind.ASTROID_4 -> listOf(VectorAnchorNode(0.5f, 0f), VectorAnchorNode(1f, 0.5f), VectorAnchorNode(0.5f, 1f), VectorAnchorNode(0f, 0.5f))
      else -> TightShapeGeometry.polygonNodes(sides.coerceIn(3, 20))
    }
  }

  private fun roundedFractionsPath(
    pts: List<Pair<Float, Float>>,
    w: Float,
    h: Float,
    cornerFrac: Float,
  ): Path {
    val path = Path()
    if (pts.isEmpty()) return path
    val n = pts.size
    if (cornerFrac <= 0.005f || n < 3) {
      pts.forEachIndexed { i, (fx, fy) ->
        val px = fx * w
        val py = fy * h
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      path.close()
      return path
    }
    val xs = FloatArray(n) { pts[it].first * w }
    val ys = FloatArray(n) { pts[it].second * h }
    for (i in 0 until n) {
      val prev = (i - 1 + n) % n
      val next = (i + 1) % n
      val cx = xs[i]
      val cy = ys[i]
      val dPrev = hypot((cx - xs[prev]).toDouble(), (cy - ys[prev]).toDouble()).toFloat()
      val dNext = hypot((xs[next] - cx).toDouble(), (ys[next] - cy).toDouble()).toFloat()
      val trim = min(dPrev, dNext) * 0.45f * cornerFrac.coerceIn(0f, 1f)
      if (trim < 0.5f || dPrev < 1e-3f || dNext < 1e-3f) {
        if (i == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
      } else {
        val inX = cx - (cx - xs[prev]) * (trim / dPrev)
        val inY = cy - (cy - ys[prev]) * (trim / dPrev)
        val outX = cx + (xs[next] - cx) * (trim / dNext)
        val outY = cy + (ys[next] - cy) * (trim / dNext)
        if (i == 0) path.moveTo(inX, inY) else path.lineTo(inX, inY)
        path.quadTo(cx, cy, outX, outY)
      }
    }
    path.close()
    return path
  }

  private fun buildNodesAndroidPath(nodes: List<VectorAnchorNode>, w: Float, h: Float): Path =
    Path().apply {
      val first = nodes.first()
      moveTo(first.xFraction * w, first.yFraction * h)
      for (i in nodes.indices) {
        val p0 = nodes[i]
        val p1 = nodes[(i + 1) % nodes.size]
        val hasHandles = p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
        if (hasHandles) {
          cubicTo(
            (p0.xFraction + p0.handleOutDx) * w, (p0.yFraction + p0.handleOutDy) * h,
            (p1.xFraction + p1.handleInDx) * w, (p1.yFraction + p1.handleInDy) * h,
            p1.xFraction * w, p1.yFraction * h,
          )
        } else {
          lineTo(p1.xFraction * w, p1.yFraction * h)
        }
      }
      close()
    }

  private fun buildCloudAndroidPath(w: Float, h: Float, lobes: Int): Path {
    val path = Path()
    val count = lobes.coerceIn(4, 12)
    val rx = w * 0.36f
    val ry = h * 0.34f
    for (i in 0 until count) {
      val angle = i * 2.0 * PI / count
      val cx = w * 0.5f + (cos(angle) * w * 0.27f).toFloat()
      val cy = h * 0.52f + (sin(angle) * h * 0.24f).toFloat()
      val lobeR = if (i % 2 == 0) 1.0f else 0.78f
      path.addOval(
        RectF(cx - rx * lobeR * 0.72f, cy - ry * lobeR * 0.72f, cx + rx * lobeR * 0.72f, cy + ry * lobeR * 0.72f),
        Path.Direction.CW,
      )
    }
    path.addOval(RectF(w * 0.16f, h * 0.22f, w * 0.84f, h * 0.82f), Path.Direction.CW)
    normalizeAndroidPathToBox(path, w, h)
    return path
  }

  private fun buildHeartVariant(
    w: Float,
    h: Float,
    notchY: Float,
    lobeLift: Float,
    sideSpread: Float,
  ): Path {
    val path = Path()
    path.moveTo(w * 0.5f, h * notchY)
    path.cubicTo(w * (0.5f - 0.18f * sideSpread), h * lobeLift, 0f, h * 0.05f, 0f, h * 0.36f)
    path.cubicTo(0f, h * 0.64f, w * 0.32f, h * 0.82f, w * 0.5f, h)
    path.cubicTo(w * 0.68f, h * 0.82f, w, h * 0.64f, w, h * 0.36f)
    path.cubicTo(w, h * 0.05f, w * (0.5f + 0.18f * sideSpread), h * lobeLift, w * 0.5f, h * notchY)
    path.close()
    normalizeAndroidPathToBox(path, w, h)
    return path
  }

  private fun buildTeardropPath(w: Float, h: Float, rotateDeg: Float): Path {
    val path = Path()
    path.moveTo(w * 0.5f, 0f)
    path.cubicTo(w * 0.5f, 0f, w, h * 0.48f, w, h * 0.68f)
    path.arcTo(RectF(0f, h * 0.36f, w, h), 0f, 180f, false)
    path.cubicTo(0f, h * 0.48f, w * 0.5f, 0f, w * 0.5f, 0f)
    path.close()
    if (rotateDeg != 0f) {
      val m = Matrix().apply { postRotate(rotateDeg, w / 2f, h / 2f) }
      path.transform(m)
    }
    normalizeAndroidPathToBox(path, w, h)
    return path
  }

  private fun buildCogPath(
    w: Float,
    h: Float,
    teeth: Int,
    hollowRatio: Float,
    pointed: Boolean = false,
  ): Path {
    val outer = Path()
    val steps = teeth * (if (pointed) 2 else 4)
    val outerR = 1f
    val innerR = 0.78f
    for (i in 0 until steps) {
      val a = -PI / 2.0 + i * 2.0 * PI / steps
      val r =
        if (pointed) {
          if (i % 2 == 0) outerR else innerR
        } else {
          if (i % 4 == 0 || i % 4 == 1) outerR else innerR
        }
      val x = (r * cos(a)).toFloat()
      val y = (r * sin(a)).toFloat()
      if (i == 0) outer.moveTo(x, y) else outer.lineTo(x, y)
    }
    outer.close()
    normalizeAndroidPathToBox(outer, w, h)
    if (hollowRatio > 0.02f) {
      outer.fillType = Path.FillType.EVEN_ODD
      val rx = w * hollowRatio * 0.5f
      val ry = h * hollowRatio * 0.5f
      outer.addOval(RectF(w * 0.5f - rx, h * 0.5f - ry, w * 0.5f + rx, h * 0.5f + ry), Path.Direction.CW)
    }
    return outer
  }

  private fun buildScallopFlowerPath(w: Float, h: Float, petals: Int, depth: Float): Path {
    val path = Path()
    val cx = w * 0.5f
    val cy = h * 0.5f
    val steps = petals * 12
    for (i in 0 until steps) {
      val theta = i * 2.0 * PI / steps
      val lobe = 1.0 - depth + depth * kotlin.math.abs(sin(theta * petals * 0.5))
      val x = cx + (lobe * cos(theta) * w * 0.5f).toFloat()
      val y = cy + (lobe * sin(theta) * h * 0.5f).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    normalizeAndroidPathToBox(path, w, h)
    return path
  }

  private fun squareStarFractions(points: Int, innerRatio: Float): List<Pair<Float, Float>> {
    val p = points.coerceAtLeast(4)
    val raw = ArrayList<Pair<Float, Float>>(p * 4)
    for (i in 0 until p) {
      val a0 = -PI / 2.0 + i * 2.0 * PI / p
      val da = 2.0 * PI / (p * 4)
      raw.add((cos(a0 - da)).toFloat() to (sin(a0 - da)).toFloat())
      raw.add((cos(a0 + da)).toFloat() to (sin(a0 + da)).toFloat())
      val aIn = a0 + PI / p
      raw.add((innerRatio * cos(aIn)).toFloat() to (innerRatio * sin(aIn)).toFloat())
    }
    val minX = raw.minOf { it.first }
    val maxX = raw.maxOf { it.first }
    val minY = raw.minOf { it.second }
    val maxY = raw.maxOf { it.second }
    val sx = (maxX - minX).takeIf { it > 1e-5f } ?: 1f
    val sy = (maxY - minY).takeIf { it > 1e-5f } ?: 1f
    return raw.map { (x, y) -> ((x - minX) / sx) to ((y - minY) / sy) }
  }

  fun normalizeAndroidPathToBox(path: Path, w: Float, h: Float) {
    val pm = PathMeasure(path, false)
    var minX = Float.POSITIVE_INFINITY
    var minY = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY
    var maxY = Float.NEGATIVE_INFINITY
    val pos = FloatArray(2)
    do {
      val len = pm.length
      if (len > 0.5f) {
        for (i in 0..48) {
          if (pm.getPosTan(len * i / 48f, pos, null)) {
            if (pos[0] < minX) minX = pos[0]
            if (pos[0] > maxX) maxX = pos[0]
            if (pos[1] < minY) minY = pos[1]
            if (pos[1] > maxY) maxY = pos[1]
          }
        }
      }
    } while (pm.nextContour())
    val bw = maxX - minX
    val bh = maxY - minY
    if (bw > 0.5f && bh > 0.5f) {
      val matrix = Matrix().apply {
        setTranslate(-minX, -minY)
        postScale(w / bw, h / bh)
      }
      path.transform(matrix)
    }
  }
}
