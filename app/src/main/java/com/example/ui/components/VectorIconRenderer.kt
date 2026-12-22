package com.example.ui.components

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toArgb
import com.example.ai.SvgPathParser
import com.example.model.ElementEffect
import com.example.model.VectorIconElement
import com.example.model.VectorIconFillMode
import com.example.model.VectorIconPrimitive
import com.example.model.VectorIconPrimitiveKind
import com.example.model.parseHexColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

object VectorIconPathCache {
  private data class TransformedPathKey(
    val d: String,
    val sxQ: Int,
    val syQ: Int,
    val oxQ: Int,
    val oyQ: Int,
    val evenOdd: Boolean = false,
  )

  private val cache = LruCache<String, Path>(1200)
  private val transformedComposeCache = LruCache<TransformedPathKey, androidx.compose.ui.graphics.Path>(1800)
  private val strokeCache = LruCache<Int, Stroke>(160)

  fun trimCaches(fullClear: Boolean = false) {
    if (fullClear) {
      cache.evictAll()
      transformedComposeCache.evictAll()
      strokeCache.evictAll()
    } else {
      transformedComposeCache.trimToSize(450)
      strokeCache.trimToSize(64)
    }
  }

  fun androidPathFor(d: String): Path {
    cache.get(d)?.let { return it }
    val parsed = SvgPathParser.parse(d)
    cache.put(d, parsed)
    return parsed
  }

  fun transformedComposePathFor(
    d: String,
    effScaleX: Float,
    effScaleY: Float,
    offX: Float,
    offY: Float,
    evenOdd: Boolean = false,
  ): androidx.compose.ui.graphics.Path {
    val key =
      TransformedPathKey(
        d = d,
        sxQ = (effScaleX * 1000f).roundToInt(),
        syQ = (effScaleY * 1000f).roundToInt(),
        oxQ = (offX * 100f).roundToInt(),
        oyQ = (offY * 100f).roundToInt(),
        evenOdd = evenOdd,
      )
    transformedComposeCache.get(key)?.let { return it }
    val raw = androidPathFor(d)
    val matrix =
      Matrix().apply {
        setScale(effScaleX, effScaleY)
        postTranslate(offX, offY)
      }
    val composePath =
      Path(raw)
        .apply {
          transform(matrix)
          if (evenOdd) fillType = Path.FillType.EVEN_ODD
        }
        .asComposePath()
    transformedComposeCache.put(key, composePath)
    return composePath
  }

  fun roundStrokeFor(widthPx: Float): Stroke {
    val key = (widthPx * 20f).roundToInt().coerceAtLeast(1)
    strokeCache.get(key)?.let { return it }
    val stroke = Stroke(width = key / 20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    strokeCache.put(key, stroke)
    return stroke
  }
}

internal const val ICON_VIEWBOX = 24f

fun DrawScope.drawVectorIconElement(
  element: VectorIconElement,
  scale: Float,
) {
  val primitives = element.primitives
  if (primitives.isEmpty()) return

  val primaryColor = parseHexColor(element.fillColorHex, Color(0xFF0F172A))
  val gradColors =
    resolveIconGradientColors(
      baseHex = element.fillColorHex,
      endHex = element.gradientHexEnd,
      stopsHex = element.gradientStopsHex,
      fallback = primaryColor,
    )
  val w = size.width
  val h = size.height
  val tintBrush = gradColors?.let { buildIconGradientBrush(it, element.gradientAngleDeg, element.isRadialGradient, w, h) }

  when (element.effect) {
    ElementEffect.DROP_SHADOW ->
      translate(left = 8f * scale, top = 10f * scale) {
        drawVectorIconPrimitives(
          primitives = primitives,
          tintColor = Color.Black.copy(alpha = 0.24f),
          tintBrush = null,
          strokeWidthScale = element.strokeWidthScale,
          skipKnockoutWhite = true,
        )
      }
    ElementEffect.GLOW ->
      drawVectorIconPrimitives(
        primitives = primitives,
        tintColor = primaryColor.copy(alpha = 0.28f),
        tintBrush = null,
        strokeWidthScale = (element.strokeWidthScale * 2.4f),
        skipKnockoutWhite = true,
      )
    ElementEffect.ECHO ->
      translate(left = 14f * scale, top = 14f * scale) {
        drawVectorIconPrimitives(
          primitives = primitives,
          tintColor = primaryColor.copy(alpha = 0.34f),
          tintBrush = null,
          strokeWidthScale = element.strokeWidthScale,
          skipKnockoutWhite = true,
        )
      }
    else -> Unit
  }

  drawVectorIconPrimitives(
    primitives = primitives,
    tintColor = primaryColor,
    tintBrush = tintBrush,
    strokeWidthScale = element.strokeWidthScale,
  )
}

fun DrawScope.drawVectorIconPrimitives(
  primitives: List<VectorIconPrimitive>,
  tintColor: Color,
  tintBrush: Brush? = null,
  strokeWidthScale: Float = 1f,
  skipKnockoutWhite: Boolean = false,
) {
  if (primitives.isEmpty()) return
  val w = size.width.coerceAtLeast(1f)
  val h = size.height.coerceAtLeast(1f)
  val sx = w / ICON_VIEWBOX
  val sy = h / ICON_VIEWBOX
  val uniform = min(sx, sy)

  primitives.forEach { prim ->
    val effScaleX = prim.scale * sx
    val effScaleY = prim.scale * sy
    val offX = prim.tx * sx
    val offY = prim.ty * sy
    val strokeW = (prim.strokeWidth * prim.scale * uniform * strokeWidthScale).coerceAtLeast(0.9f)
    val strokeStyle = VectorIconPathCache.roundStrokeFor(strokeW)

    when (prim.kind) {
      VectorIconPrimitiveKind.PATH -> {
        val transformed = VectorIconPathCache.transformedComposePathFor(prim.d, effScaleX, effScaleY, offX, offY)

        when (prim.fillMode) {
          VectorIconFillMode.NONE -> Unit
          VectorIconFillMode.KNOCKOUT_WHITE -> if (!skipKnockoutWhite) drawPath(transformed, Color.White)
          VectorIconFillMode.TINT_SOLID -> {
            if (tintBrush != null) drawPath(transformed, brush = tintBrush)
            else drawPath(transformed, color = tintColor)
          }
          VectorIconFillMode.TINT_TRANSLUCENT -> {
            if (tintBrush != null) drawPath(transformed, brush = tintBrush, alpha = prim.fillAlpha)
            else drawPath(transformed, color = tintColor.copy(alpha = tintColor.alpha * prim.fillAlpha))
          }
        }
        if (prim.hasStroke) {
          if (tintBrush != null) drawPath(transformed, brush = tintBrush, style = strokeStyle)
          else drawPath(transformed, color = tintColor, style = strokeStyle)
        }
      }
      VectorIconPrimitiveKind.CIRCLE -> {
        val cx = offX + prim.x * effScaleX
        val cy = offY + prim.y * effScaleY
        val rx = prim.rx * effScaleX
        val ry = prim.rx * effScaleY
        val circleCenter = Offset(cx, cy)

        if (kotlin.math.abs(rx - ry) < 0.25f) {
          when (prim.fillMode) {
            VectorIconFillMode.NONE -> Unit
            VectorIconFillMode.KNOCKOUT_WHITE ->
              if (!skipKnockoutWhite) drawCircle(Color.White, radius = rx, center = circleCenter)
            VectorIconFillMode.TINT_SOLID -> {
              if (tintBrush != null) drawCircle(tintBrush, radius = rx, center = circleCenter)
              else drawCircle(tintColor, radius = rx, center = circleCenter)
            }
            VectorIconFillMode.TINT_TRANSLUCENT -> {
              if (tintBrush != null) drawCircle(tintBrush, radius = rx, center = circleCenter, alpha = prim.fillAlpha)
              else drawCircle(tintColor.copy(alpha = tintColor.alpha * prim.fillAlpha), radius = rx, center = circleCenter)
            }
          }
          if (prim.hasStroke) {
            if (tintBrush != null) drawCircle(tintBrush, radius = rx, center = circleCenter, style = strokeStyle)
            else drawCircle(tintColor, radius = rx, center = circleCenter, style = strokeStyle)
          }
        } else {
          val tl = Offset(cx - rx, cy - ry)
          val sz = Size(rx * 2f, ry * 2f)
          when (prim.fillMode) {
            VectorIconFillMode.NONE -> Unit
            VectorIconFillMode.KNOCKOUT_WHITE ->
              if (!skipKnockoutWhite) drawOval(Color.White, topLeft = tl, size = sz)
            VectorIconFillMode.TINT_SOLID -> {
              if (tintBrush != null) drawOval(tintBrush, topLeft = tl, size = sz)
              else drawOval(tintColor, topLeft = tl, size = sz)
            }
            VectorIconFillMode.TINT_TRANSLUCENT -> {
              if (tintBrush != null) drawOval(tintBrush, topLeft = tl, size = sz, alpha = prim.fillAlpha)
              else drawOval(tintColor.copy(alpha = tintColor.alpha * prim.fillAlpha), topLeft = tl, size = sz)
            }
          }
          if (prim.hasStroke) {
            if (tintBrush != null) drawOval(tintBrush, topLeft = tl, size = sz, style = strokeStyle)
            else drawOval(tintColor, topLeft = tl, size = sz, style = strokeStyle)
          }
        }
      }
      VectorIconPrimitiveKind.RECT -> {
        val left = offX + prim.x * effScaleX
        val top = offY + prim.y * effScaleY
        val rw = prim.w * effScaleX
        val rh = prim.h * effScaleY
        val corner = CornerRadius(prim.rx * effScaleX, prim.rx * effScaleY)
        val tl = Offset(left, top)
        val sz = Size(rw, rh)

        when (prim.fillMode) {
          VectorIconFillMode.NONE -> Unit
          VectorIconFillMode.KNOCKOUT_WHITE ->
            if (!skipKnockoutWhite) drawRoundRect(Color.White, topLeft = tl, size = sz, cornerRadius = corner)
          VectorIconFillMode.TINT_SOLID -> {
            if (tintBrush != null) drawRoundRect(tintBrush, topLeft = tl, size = sz, cornerRadius = corner)
            else drawRoundRect(tintColor, topLeft = tl, size = sz, cornerRadius = corner)
          }
          VectorIconFillMode.TINT_TRANSLUCENT -> {
            if (tintBrush != null) drawRoundRect(tintBrush, topLeft = tl, size = sz, cornerRadius = corner, alpha = prim.fillAlpha)
            else drawRoundRect(tintColor.copy(alpha = tintColor.alpha * prim.fillAlpha), topLeft = tl, size = sz, cornerRadius = corner)
          }
        }
        if (prim.hasStroke) {
          if (tintBrush != null) drawRoundRect(tintBrush, topLeft = tl, size = sz, cornerRadius = corner, style = strokeStyle)
          else drawRoundRect(tintColor, topLeft = tl, size = sz, cornerRadius = corner, style = strokeStyle)
        }
      }
    }
  }
}

fun drawVectorIconToAndroidCanvas(
  canvas: Canvas,
  element: VectorIconElement,
) {
  val primitives = element.primitives
  if (primitives.isEmpty()) return

  val w = element.width.coerceAtLeast(1f)
  val h = element.height.coerceAtLeast(1f)
  val sx = w / ICON_VIEWBOX
  val sy = h / ICON_VIEWBOX
  val uniform = min(sx, sy)
  val alphaInt = (element.opacity * 255).toInt().coerceIn(0, 255)
  val baseColor = parseHexColor(element.fillColorHex, Color(0xFF0F172A)).toArgb()

  val shader =
    buildAndroidGradientShader(
      baseHex = element.fillColorHex,
      endHex = element.gradientHexEnd,
      stopsHex = element.gradientStopsHex,
      angleDeg = element.gradientAngleDeg,
      isRadial = element.isRadialGradient,
      w = w,
      h = h,
      fallback = baseColor,
    )

  primitives.forEach { prim ->
    val effScaleX = prim.scale * sx
    val effScaleY = prim.scale * sy
    val offX = prim.tx * sx
    val offY = prim.ty * sy
    val strokeW = (prim.strokeWidth * prim.scale * uniform * element.strokeWidthScale).coerceAtLeast(0.9f)

    val fillPaint =
      when (prim.fillMode) {
        VectorIconFillMode.NONE -> null
        VectorIconFillMode.KNOCKOUT_WHITE ->
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.WHITE
            alpha = alphaInt
          }
        VectorIconFillMode.TINT_SOLID ->
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = baseColor
            alpha = alphaInt
            this.shader = shader
          }
        VectorIconFillMode.TINT_TRANSLUCENT ->
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = baseColor
            alpha = (alphaInt * prim.fillAlpha).toInt().coerceIn(0, 255)
            this.shader = shader
          }
      }

    val strokePaint =
      if (prim.hasStroke) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = strokeW
          strokeCap = Paint.Cap.ROUND
          strokeJoin = Paint.Join.ROUND
          color = baseColor
          alpha = alphaInt
          this.shader = shader
        }
      } else null

    when (prim.kind) {
      VectorIconPrimitiveKind.PATH -> {
        val raw = VectorIconPathCache.androidPathFor(prim.d)
        val matrix =
          Matrix().apply {
            setScale(effScaleX, effScaleY)
            postTranslate(offX, offY)
          }
        val transformed = Path(raw).apply { transform(matrix) }
        fillPaint?.let { canvas.drawPath(transformed, it) }
        strokePaint?.let { canvas.drawPath(transformed, it) }
      }
      VectorIconPrimitiveKind.CIRCLE -> {
        val cx = offX + prim.x * effScaleX
        val cy = offY + prim.y * effScaleY
        val rx = prim.rx * effScaleX
        val ry = prim.rx * effScaleY
        val rect = RectF(cx - rx, cy - ry, cx + rx, cy + ry)
        fillPaint?.let { canvas.drawOval(rect, it) }
        strokePaint?.let { canvas.drawOval(rect, it) }
      }
      VectorIconPrimitiveKind.RECT -> {
        val left = offX + prim.x * effScaleX
        val top = offY + prim.y * effScaleY
        val rect = RectF(left, top, left + prim.w * effScaleX, top + prim.h * effScaleY)
        val rx = prim.rx * effScaleX
        val ry = prim.rx * effScaleY
        fillPaint?.let { canvas.drawRoundRect(rect, rx, ry, it) }
        strokePaint?.let { canvas.drawRoundRect(rect, rx, ry, it) }
      }
    }
  }
}

fun buildVectorIconSvgInner(
  element: VectorIconElement,
  escapeXml: (String) -> String,
): String {
  if (element.primitives.isEmpty()) return ""
  val sx = element.width / ICON_VIEWBOX
  val sy = element.height / ICON_VIEWBOX
  val color = escapeXml(element.fillColorHex)
  val sb = StringBuilder()
  sb.append("""<g transform="scale($sx $sy)" color="$color" stroke-linecap="round" stroke-linejoin="round">""")
  element.primitives.forEach { prim ->
    val needsTransform = prim.tx != 0f || prim.ty != 0f || prim.scale != 1f
    if (needsTransform) {
      sb.append("""<g transform="translate(${prim.tx} ${prim.ty}) scale(${prim.scale})">""")
    }
    val fillAttr =
      when (prim.fillMode) {
        VectorIconFillMode.NONE -> "none"
        VectorIconFillMode.TINT_SOLID,
        VectorIconFillMode.TINT_TRANSLUCENT -> color
        VectorIconFillMode.KNOCKOUT_WHITE -> "#FFFFFF"
      }
    val fillOpacityAttr =
      if (prim.fillMode == VectorIconFillMode.TINT_TRANSLUCENT) """ fill-opacity="${prim.fillAlpha}""""
      else ""
    val strokeAttr = if (prim.hasStroke) color else "none"
    val strokeWidthAttr =
      if (prim.hasStroke) """ stroke-width="${prim.strokeWidth * element.strokeWidthScale}""""
      else ""

    when (prim.kind) {
      VectorIconPrimitiveKind.PATH ->
        sb.append("""<path d="${escapeXml(prim.d)}" fill="$fillAttr"$fillOpacityAttr stroke="$strokeAttr"$strokeWidthAttr/>""")
      VectorIconPrimitiveKind.CIRCLE ->
        sb.append("""<circle cx="${prim.x}" cy="${prim.y}" r="${prim.rx}" fill="$fillAttr"$fillOpacityAttr stroke="$strokeAttr"$strokeWidthAttr/>""")
      VectorIconPrimitiveKind.RECT -> {
        val rxPart = if (prim.rx > 0f) """ rx="${prim.rx}"""" else ""
        sb.append("""<rect x="${prim.x}" y="${prim.y}" width="${prim.w}" height="${prim.h}"$rxPart fill="$fillAttr"$fillOpacityAttr stroke="$strokeAttr"$strokeWidthAttr/>""")
      }
    }

    if (needsTransform) {
      sb.append("</g>")
    }
  }
  sb.append("</g>")
  return sb.toString()
}

private fun resolveIconGradientColors(
  baseHex: String,
  endHex: String?,
  stopsHex: List<String>,
  fallback: Color,
): List<Color>? {
  if (stopsHex.size >= 2) {
    return stopsHex.map { parseHexColor(it, fallback) }
  }
  val end = endHex?.let { parseHexColor(it, fallback) } ?: return null
  return listOf(parseHexColor(baseHex, fallback), end)
}

private fun buildIconGradientBrush(
  colors: List<Color>,
  angleDeg: Float,
  isRadial: Boolean,
  w: Float,
  h: Float,
): Brush {
  val safeColors =
    if (colors.size >= 2) colors
    else listOf(colors.firstOrNull() ?: Color.Black, colors.firstOrNull() ?: Color.Black)
  if (isRadial) {
    return Brush.radialGradient(
      colors = safeColors,
      center = Offset(w / 2f, h / 2f),
      radius = max(w, h).coerceAtLeast(1f) * 0.65f,
    )
  }
  val rad = angleDeg * (PI / 180.0)
  val dx = cos(rad).toFloat()
  val dy = sin(rad).toFloat()
  val cx = w / 2f
  val cy = h / 2f
  return Brush.linearGradient(
    colors = safeColors,
    start = Offset(cx - dx * cx, cy - dy * cy),
    end = Offset(cx + dx * cx, cy + dy * cy),
  )
}

private fun buildAndroidGradientShader(
  baseHex: String,
  endHex: String?,
  stopsHex: List<String>,
  angleDeg: Float,
  isRadial: Boolean,
  w: Float,
  h: Float,
  fallback: Int,
): Shader? {
  val colorInts =
    when {
      stopsHex.size >= 2 -> stopsHex.map { parseHexColor(it, Color(fallback)).toArgb() }.toIntArray()
      !endHex.isNullOrBlank() ->
        intArrayOf(
          parseHexColor(baseHex, Color(fallback)).toArgb(),
          parseHexColor(endHex, Color(fallback)).toArgb(),
        )
      else -> return null
    }
  if (isRadial) {
    return RadialGradient(
      w / 2f,
      h / 2f,
      max(w, h).coerceAtLeast(1f) * 0.65f,
      colorInts,
      null,
      Shader.TileMode.CLAMP,
    )
  }
  val rad = angleDeg * (PI / 180.0)
  val dx = cos(rad).toFloat()
  val dy = sin(rad).toFloat()
  val cx = w / 2f
  val cy = h / 2f
  return LinearGradient(
    cx - dx * cx,
    cy - dy * cy,
    cx + dx * cx,
    cy + dy * cy,
    colorInts,
    null,
    Shader.TileMode.CLAMP,
  )
}
