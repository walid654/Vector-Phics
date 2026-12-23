package com.example.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Base64
import androidx.core.graphics.toColorInt
import com.example.data.local.DesignJsonCodec
import com.example.model.BrushKind
import com.example.model.CanvasTextAlign
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.DrawStrokeElement
import com.example.model.ElementBlendMode
import com.example.model.ElementEffect
import com.example.model.GradientHelper
import com.example.model.GradientPoint
import com.example.model.GradientStop
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeGeometry
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.StudioFonts
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.TextPositionMode
import com.example.model.TextVerticalAnchor
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorIconFillMode
import com.example.model.VectorIconPrimitiveKind
import com.example.model.VectorPathElement
import com.example.model.VariableWidthHelper
import com.example.ui.components.ICON_VIEWBOX
import com.example.ui.components.VectorIconPathCache
import com.example.ui.components.buildVectorIconSvgInner
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.util.Locale
import java.util.zip.CRC32
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Generates Adobe Illustrator-ready SVG 1.1 and EPSF-3.0 documents with:
 * - True cubic Bezier vector contours (API 34+ PathIterator; adaptive simplified contours on API < 34)
 * - 8x unhinted glyph outline extraction so text (especially Bangla conjuncts) has zero font binding
 *   and zero crooked edges on PC Illustrator
 * - Native PostScript Level 3 shfill gradients (Linear Type 2 / Radial Type 3, multi-stop Type 3)
 * - Exact userSpaceOnUse SVG gradients matching the on-phone preview
 * - No unwanted background rectangle by default for SVG / EPS
 * - Lossless embedded scene JSON so reopening inside Vectorphics restores live editable layers
 * - 300 DPI metadata injection for PNG and JPG exports
 */
object EpsAndSvgExporter {

  const val EPS_SCENE_START = "%VECTORPHICS_SCENE_START"
  const val EPS_SCENE_END = "%VECTORPHICS_SCENE_END"
  const val SVG_METADATA_ID = "vectorphics-scene"

  // Extract font outlines at 8x size with hinting off to eliminate Skia integer rounding wobble
  private const val TEXT_PATH_EXTRACT_SCALE = 8f

  private fun fmt(v: Float): String {
    val clean = if (abs(v) < 0.0005f) 0f else v
    return String.format(Locale.US, "%.3f", clean).trimEnd('0').trimEnd('.').ifEmpty { "0" }
  }

  private fun rgb01(hex: String, fallback: Int = 0xFF0F172A.toInt()): Triple<Float, Float, Float> {
    val c = safeColor(hex, fallback)
    return Triple(
      ((c shr 16) and 0xFF) / 255f,
      ((c shr 8) and 0xFF) / 255f,
      (c and 0xFF) / 255f,
    )
  }

  private fun safeColor(hex: String, fallback: Int = 0xFF0F172A.toInt()): Int =
    try {
      val norm = if (hex.startsWith("#")) hex else "#$hex"
      norm.toColorInt()
    } catch (_: Exception) {
      fallback
    }

  private fun resolveStops(
    baseHex: String,
    endHex: String?,
    stopsHex: List<String>,
  ): List<String>? =
    when {
      stopsHex.size >= 2 -> stopsHex
      !endHex.isNullOrBlank() -> listOf(baseHex, endHex)
      else -> null
    }

  private fun escapeXml(s: String): String =
    s.replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
      .replace("'", "&apos;")

  private fun escapePsString(s: String): String =
    s.replace("\\", "\\\\")
      .replace("(", "\\(")
      .replace(")", "\\)")
      .replace("\r", " ")
      .replace("\n", " ")

  private fun detectImageMime(bytes: ByteArray): String =
    when {
      bytes.size >= 8 &&
        bytes[0] == 0x89.toByte() &&
        bytes[1] == 0x50.toByte() &&
        bytes[2] == 0x4E.toByte() &&
        bytes[3] == 0x47.toByte() -> "image/png"
      bytes.size >= 3 &&
        bytes[0] == 0xFF.toByte() &&
        bytes[1] == 0xD8.toByte() &&
        bytes[2] == 0xFF.toByte() -> "image/jpeg"
      bytes.size >= 12 &&
        String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" &&
        String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP" -> "image/webp"
      else -> "image/png"
    }

  private fun loadLosslessImageBytes(filePath: String): Pair<String, ByteArray>? {
    val f = File(filePath)
    if (!f.exists() || !f.isFile) return null
    val raw = try { f.readBytes() } catch (_: Exception) { return null }
    if (raw.isEmpty()) return null
    val mime = detectImageMime(raw)
    if (mime == "image/png" || mime == "image/jpeg") return mime to raw
    return try {
      val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return mime to raw
      val bos = ByteArrayOutputStream()
      bmp.compress(Bitmap.CompressFormat.PNG, 100, bos)
      bmp.recycle()
      "image/png" to bos.toByteArray()
    } catch (_: Exception) {
      mime to raw
    }
  }

  // ==================== 300 DPI Binary Metadata Injection ====================

  fun injectPngDpiChunk(pngBytes: ByteArray, dpi: Int = 300): ByteArray {
    if (pngBytes.size < 33) return pngBytes
    val isPng =
      pngBytes[0] == 0x89.toByte() &&
        pngBytes[1] == 0x50.toByte() &&
        pngBytes[2] == 0x4E.toByte() &&
        pngBytes[3] == 0x47.toByte()
    if (!isPng) return pngBytes

    val ppm = (dpi / 0.0254).roundToInt() // 300 DPI = 11811 px/m
    val chunkData = ByteBuffer.allocate(9).putInt(ppm).putInt(ppm).put(1.toByte()).array()
    val typeBytes = "pHYs".toByteArray(Charsets.US_ASCII)
    val crc = CRC32().apply {
      update(typeBytes)
      update(chunkData)
    }.value.toInt()

    val ihdrEnd = 8 + 25
    val out = ByteArrayOutputStream(pngBytes.size + 21)
    out.write(pngBytes, 0, ihdrEnd)
    out.write(ByteBuffer.allocate(4).putInt(9).array())
    out.write(typeBytes)
    out.write(chunkData)
    out.write(ByteBuffer.allocate(4).putInt(crc).array())
    out.write(pngBytes, ihdrEnd, pngBytes.size - ihdrEnd)
    return out.toByteArray()
  }

  fun injectJpegDpiHeader(jpgBytes: ByteArray, dpi: Int = 300): ByteArray {
    if (jpgBytes.size < 20) return jpgBytes
    if (jpgBytes[0] != 0xFF.toByte() || jpgBytes[1] != 0xD8.toByte()) return jpgBytes
    if (
      jpgBytes[2] == 0xFF.toByte() &&
      jpgBytes[3] == 0xE0.toByte() &&
      jpgBytes[6] == 'J'.code.toByte() &&
      jpgBytes[7] == 'F'.code.toByte() &&
      jpgBytes[8] == 'I'.code.toByte() &&
      jpgBytes[9] == 'F'.code.toByte() &&
      jpgBytes[10] == 0.toByte()
    ) {
      val copy = jpgBytes.copyOf()
      copy[13] = 1
      copy[14] = ((dpi ushr 8) and 0xFF).toByte()
      copy[15] = (dpi and 0xFF).toByte()
      copy[16] = ((dpi ushr 8) and 0xFF).toByte()
      copy[17] = (dpi and 0xFF).toByte()
      return copy
    }
    return jpgBytes
  }

  // ==================== High-Precision Text Outline Extraction ====================

  /**
   * Builds exact, unhinted vector glyph outlines for [text] matching the on-phone
   * ArtboardRenderer layout (alignment, line height, vertical anchor, point-text expansion,
   * superscript/subscript, letter spacing, curve arc).
   */
  private fun buildHighPrecisionTextPath(
    context: Context,
    el: TextElement,
  ): Path {
    val baseTf = StudioFonts.resolveAndroidTypeface(context, el.fontFamilyKey)
    val tfStyle =
      when {
        el.isBold && el.isItalic -> Typeface.BOLD_ITALIC
        el.isBold -> Typeface.BOLD
        el.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
      }
    val hasBg = !el.backgroundColorHex.isNullOrBlank() || el.effect == ElementEffect.BACKGROUND
    val padX = if (hasBg) 12f else 0f
    val padY = if (hasBg) 6f else 0f
    val posScale = if (el.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
    val effSize = el.fontSizeSp * posScale
    val displayStr = el.formattedDisplayText()

    val s = TEXT_PATH_EXTRACT_SCALE
    val tpScaled =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = effSize * s
        typeface = Typeface.create(baseTf, tfStyle)
        letterSpacing = el.letterSpacingEm
        isLinearText = true
        isSubpixelText = true
        hinting = Paint.HINTING_OFF
      }

    // Handle curved text accurately using shared arc geometry
    if (abs(el.curveDegrees) >= 1f) {
      val singleLine = displayStr.replace("\n", " ")
      val textW = tpScaled.measureText(singleLine)
      val fm = tpScaled.fontMetrics
      val arcSpec =
        com.example.model.TextMetricsHelper.computeCurvedTextArc(
          textWidth = textW,
          textPx = effSize * s,
          ascentAbs = -fm.ascent,
          descentAbs = fm.descent.coerceAtLeast(0f),
          curveDegrees = el.curveDegrees,
          isVertical = el.isVertical,
          textAlign = el.textAlign,
        )
      val r = arcSpec.radius
      val cx = arcSpec.centerXForBox(el.width * s)
      val cy = arcSpec.centerYForBox(el.height * s)
      val arcPath =
        Path().apply {
          addArc(cx - r, cy - r, cx + r, cy + r, arcSpec.startAngleDeg, arcSpec.sweepAngleDeg)
        }
      val pm = PathMeasure(arcPath, false)
      val arcLen = pm.length
      val startDist = arcSpec.hOffset.coerceAtLeast(0f)
      val outScaled = Path()
      val pos = FloatArray(2)
      val tan = FloatArray(2)
      val glyphMatrix = Matrix()
      val breaker = java.text.BreakIterator.getCharacterInstance()
      breaker.setText(singleLine)
      var dist = startDist
      var segStart = breaker.first()
      var segEnd = breaker.next()
      while (segEnd != java.text.BreakIterator.DONE) {
        val cluster = singleLine.substring(segStart, segEnd)
        val adv = tpScaled.measureText(cluster)
        val sampleDist = (dist + adv / 2f).coerceIn(0f, arcLen)
        if (pm.getPosTan(sampleDist, pos, tan)) {
          val glyphPath = Path()
          tpScaled.getTextPath(cluster, 0, cluster.length, -adv / 2f, 0f, glyphPath)
          val angleDeg = Math.toDegrees(kotlin.math.atan2(tan[1].toDouble(), tan[0].toDouble())).toFloat()
          glyphMatrix.reset()
          glyphMatrix.postRotate(angleDeg)
          glyphMatrix.postTranslate(pos[0], pos[1])
          glyphPath.transform(glyphMatrix)
          outScaled.addPath(glyphPath)
        }
        dist += adv
        segStart = segEnd
        segEnd = breaker.next()
      }
      val down = Matrix().apply { setScale(1f / s, 1f / s) }
      outScaled.transform(down)
      outScaled.fillType = Path.FillType.EVEN_ODD
      return outScaled
    }

    val boxInnerW = (el.width - padX * 2f).coerceAtLeast(24f)
    val scaledLayoutW =
      if (el.isTextBox) {
        (boxInnerW * s).roundToInt().coerceAtLeast(64)
      } else {
        val rawLines = if (displayStr.isEmpty()) listOf("") else displayStr.split('\n')
        val maxLineW =
          rawLines.maxOfOrNull { line ->
            if (line.isEmpty()) 0f
            else max(tpScaled.measureText(line), StaticLayout.getDesiredWidth(line, tpScaled))
          } ?: 0f
        max(boxInnerW * s, maxLineW + 16f * s).roundToInt().coerceAtLeast(64)
      }
    val extraW = (scaledLayoutW / s - boxInnerW).coerceAtLeast(0f)
    val pointTextShiftX =
      if (el.isTextBox || extraW <= 0f) 0f
      else
        when (el.textAlign) {
          CanvasTextAlign.CENTER -> -extraW / 2f
          CanvasTextAlign.RIGHT -> -extraW
          else -> 0f
        }

    val alignment =
      when (el.textAlign) {
        CanvasTextAlign.LEFT, CanvasTextAlign.JUSTIFY -> Layout.Alignment.ALIGN_NORMAL
        CanvasTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
        CanvasTextAlign.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
      }

    val layout =
      StaticLayout.Builder.obtain(displayStr, 0, displayStr.length, tpScaled, scaledLayoutW)
        .setAlignment(alignment)
        .setLineSpacing(0f, el.lineHeightMultiplier)
        .setIncludePad(false)
        .build()

    val availH = (el.height - padY * 2f).coerceAtLeast(0f)
    val layoutH = layout.height / s
    val anchorOffsetY =
      when (el.verticalAnchor) {
        TextVerticalAnchor.TOP -> 0f
        TextVerticalAnchor.MIDDLE -> ((availH - layoutH) / 2f).coerceAtLeast(0f)
        TextVerticalAnchor.BOTTOM -> (availH - layoutH).coerceAtLeast(0f)
      }
    val posShiftY =
      when (el.textPosition) {
        TextPositionMode.SUPERSCRIPT -> -effSize * 0.22f
        TextPositionMode.SUBSCRIPT -> effSize * 0.22f
        TextPositionMode.NORMAL -> 0f
      }

    val combinedScaled = Path()
    val baseOffsetX = (padX + pointTextShiftX) * s
    val baseOffsetY = (padY + anchorOffsetY + posShiftY) * s

    for (i in 0 until layout.lineCount) {
      val start = layout.getLineStart(i)
      val end = layout.getLineEnd(i)
      val lineStr = displayStr.substring(start, end).trimEnd('\n', '\r')
      if (lineStr.isNotEmpty()) {
        val lineX = baseOffsetX + layout.getLineLeft(i)
        val lineY = baseOffsetY + layout.getLineBaseline(i).toFloat()
        val linePath = Path()
        tpScaled.getTextPath(lineStr, 0, lineStr.length, lineX, lineY, linePath)
        combinedScaled.addPath(linePath)
      }
    }

    val downMatrix = Matrix().apply { setScale(1f / s, 1f / s) }
    combinedScaled.transform(downMatrix)
    combinedScaled.fillType = Path.FillType.EVEN_ODD
    return combinedScaled
  }

  private fun autoTextStroke(el: TextElement): Pair<String, Float>? {
    if (el.effect == ElementEffect.HOLLOW) return null
    val hex =
      when {
        !el.strokeColorHex.isNullOrBlank() && el.strokeWidthDp > 0f -> el.strokeColorHex
        el.effect == ElementEffect.GRAFFITI -> "#0F172A"
        el.effect == ElementEffect.BUBBLE -> "#4F46E5"
        el.effect == ElementEffect.WESTERN -> "#78350F"
        el.effect == ElementEffect.OUTLINE -> "#0F172A"
        else -> return null
      }
    val w =
      when {
        !el.strokeColorHex.isNullOrBlank() && el.strokeWidthDp > 0f -> el.strokeWidthDp
        el.effect == ElementEffect.GRAFFITI -> 3.6f
        el.effect == ElementEffect.BUBBLE -> 3.2f
        el.effect == ElementEffect.WESTERN -> 2.4f
        el.effect == ElementEffect.OUTLINE -> 2.2f
        else -> return null
      }
    return hex to (w * 2.4f).coerceAtLeast(1.5f)
  }

  private fun computeGradientEndpoints(
    angleDeg: Float,
    w: Float,
    h: Float,
  ): FloatArray {
    val rad = angleDeg * (PI / 180.0)
    val dx = cos(rad).toFloat()
    val dy = sin(rad).toFloat()
    val cx = w / 2f
    val cy = h / 2f
    return floatArrayOf(cx - dx * cx, cy - dy * cy, cx + dx * cx, cy + dy * cy)
  }

  // ==================== Adobe Illustrator Editable SVG 1.1 ====================

  fun buildIllustratorSvg(
    context: Context,
    design: DesignDocument,
    page: DesignPage,
    width: Int,
    height: Int,
    transparentBackground: Boolean = true,
  ): String {
    val scaleX = width.toFloat() / design.widthPx.coerceAtLeast(1).toFloat()
    val scaleY = height.toFloat() / design.heightPx.coerceAtLeast(1).toFloat()
    val defsSb = StringBuilder()
    val bodySb = StringBuilder()
    var gradCounter = 0

    fun registerGradient(
      baseHex: String,
      endHex: String?,
      stopsHex: List<String>,
      angleDeg: Float,
      isRadial: Boolean,
      w: Float,
      h: Float,
      stops: List<GradientStop> = emptyList(),
      vector: List<Float> = emptyList(),
      gradientType: String = "linear",
      points: List<GradientPoint> = emptyList(),
    ): String? {
      if (GradientHelper.isFreeType(gradientType) && points.isNotEmpty()) {
        val id = "grad_${++gradCounter}"
        val pts = GradientHelper.resolvePoints(points)
        defsSb.append("""<pattern id="$id" width="1" height="1" patternUnits="objectBoundingBox" patternContentUnits="objectBoundingBox">""")
        defsSb.append("""<rect x="0" y="0" width="1" height="1" fill="${escapeXml(pts.first().colorHex)}"/>""")
        pts.forEachIndexed { idx, q ->
          val pid = "${id}_p$idx"
          defsSb.append("""<radialGradient id="$pid" cx="${fmt(q.x)}" cy="${fmt(q.y)}" r="${fmt(q.radius)}">""")
          defsSb.append("""<stop offset="0%" stop-color="${escapeXml(q.colorHex)}" stop-opacity="${fmt(q.alpha / 100f)}"/>""")
          defsSb.append("""<stop offset="100%" stop-color="${escapeXml(q.colorHex)}" stop-opacity="0"/>""")
          defsSb.append("</radialGradient>")
          defsSb.append("""<rect x="0" y="0" width="1" height="1" fill="url(#$pid)"/>""")
        }
        defsSb.append("</pattern>")
        return "url(#$id)"
      }
      val resolvedStops = GradientHelper.resolveStops(baseHex, endHex, stopsHex, stops) ?: return null
      val expandedStops = GradientHelper.expandStops(resolvedStops)
      val id = "grad_${++gradCounter}"
      val v = GradientHelper.resolveVector(vector, angleDeg)
      val ax = v[0] * w
      val ay = v[1] * h
      val bx = v[2] * w
      val by = v[3] * h
      if (isRadial) {
        val r = kotlin.math.hypot(bx - ax, by - ay).coerceAtLeast(1f)
        defsSb.append(
          """<radialGradient id="$id" gradientUnits="userSpaceOnUse" cx="${fmt(ax)}" cy="${fmt(ay)}" fx="${fmt(ax)}" fy="${fmt(ay)}" r="${fmt(r)}">"""
        )
      } else {
        defsSb.append(
          """<linearGradient id="$id" gradientUnits="userSpaceOnUse" x1="${fmt(ax)}" y1="${fmt(ay)}" x2="${fmt(bx)}" y2="${fmt(by)}">"""
        )
      }
      expandedStops.forEach { stop ->
        val opAttr = if (stop.alpha < 99.9f) """ stop-opacity="${fmt(stop.alpha / 100f)}"""" else ""
        defsSb.append("""<stop offset="${fmt(stop.offset * 100f)}%" stop-color="${escapeXml(stop.colorHex)}"$opAttr/>""")
      }
      defsSb.append(if (isRadial) "</radialGradient>" else "</linearGradient>")
      return "url(#$id)"
    }

    if (!transparentBackground) {
      bodySb.append(
        """<rect id="background" x="0" y="0" width="${design.widthPx}" height="${design.heightPx}" fill="${escapeXml(page.backgroundColorHex)}"/>"""
      )
    }

    page.elements.filter { it.isVisible }.forEachIndexed { idx, el ->
      val safeId = el.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "layer" } + "_${idx + 1}"
      val cx = el.x + el.width / 2f
      val cy = el.y + el.height / 2f
      val blendStyle =
        if (el.blendMode != ElementBlendMode.NORMAL) {
          """ style="mix-blend-mode:${el.blendMode.toCssMixBlendMode()}""""
        } else ""
      val transforms = mutableListOf<String>()
      if (abs(el.rotationDeg) > 0.01f) {
        transforms.add("rotate(${fmt(el.rotationDeg)} ${fmt(cx)} ${fmt(cy)})")
      }
      if (el.flipX || el.flipY) {
        val sx = if (el.flipX) -1 else 1
        val sy = if (el.flipY) -1 else 1
        transforms.add("translate(${fmt(cx)} ${fmt(cy)}) scale($sx $sy) translate(${fmt(-cx)} ${fmt(-cy)})")
      }
      transforms.add("translate(${fmt(el.x)} ${fmt(el.y)})")
      val opacityAttr = if (el.opacity < 0.999f) """ opacity="${fmt(el.opacity)}"""" else ""
      bodySb.append("""<g id="$safeId"$opacityAttr$blendStyle transform="${transforms.joinToString(" ")}">""")

      when (el) {
        is ShapeElement -> {
          val fillPaint =
            registerGradient(
              el.fillColorHex,
              el.gradientHexEnd,
              el.gradientStopsHex,
              el.gradientAngleDeg,
              GradientHelper.isRadialType(el.gradientType, el.isRadialGradient),
              el.width,
              el.height,
              el.gradientStops,
              el.gradientVector,
              el.gradientType,
              el.gradientPoints,
            ) ?: escapeXml(el.fillColorHex)
          val strokeAttr =
            if (el.strokeWidthDp > 0f) {
              val dash =
                when (el.strokeStyle) {
                  StrokeStyle.SOLID -> ""
                  StrokeStyle.DASHED -> """ stroke-dasharray="22 14""""
                  StrokeStyle.SHORT_DASHED -> """ stroke-dasharray="10 8""""
                  StrokeStyle.DOTTED -> """ stroke-dasharray="4 10" stroke-linecap="round""""
                }
              """ stroke="${escapeXml(el.strokeColorHex)}" stroke-width="${fmt(el.strokeWidthDp * 2f)}"$dash"""
            } else ""

          when (el.shapeKind) {
            ShapeKind.LINE, ShapeKind.DASHED_LINE, ShapeKind.DOTTED_LINE -> {
              val dash =
                when (el.shapeKind) {
                  ShapeKind.DASHED_LINE -> """ stroke-dasharray="18 12""""
                  ShapeKind.DOTTED_LINE -> """ stroke-dasharray="4 10" stroke-linecap="round""""
                  else -> """ stroke-linecap="round""""
                }
              bodySb.append(
                """<line x1="0" y1="${fmt(el.height / 2f)}" x2="${fmt(el.width)}" y2="${fmt(el.height / 2f)}" stroke="${escapeXml(el.fillColorHex)}" stroke-width="${fmt(el.strokeWidthDp.coerceAtLeast(4f) * 2f)}"$dash/>"""
              )
            }
            ShapeKind.RECTANGLE, ShapeKind.ROUNDED_RECT -> {
              val r = el.cornerRadiusDp.coerceAtMost(min(el.width, el.height) / 2f)
              val rxAttr = if (r > 0.1f) """ rx="${fmt(r)}" ry="${fmt(r)}"""" else ""
              appendSvgShadowIfNeeded(bodySb, el.effect, el.effectColorHex, el.effectOffset, el.effectTransparency, el.width, el.height) {
                """<rect x="0" y="0" width="${fmt(el.width)}" height="${fmt(el.height)}"$rxAttr"""
              }
              bodySb.append("""<rect x="0" y="0" width="${fmt(el.width)}" height="${fmt(el.height)}"$rxAttr fill="$fillPaint"$strokeAttr/>""")
            }
            ShapeKind.CIRCLE -> {
              val rx = el.width / 2f
              val ry = el.height / 2f
              appendSvgShadowIfNeeded(bodySb, el.effect, el.effectColorHex, el.effectOffset, el.effectTransparency, el.width, el.height) {
                """<ellipse cx="${fmt(rx)}" cy="${fmt(ry)}" rx="${fmt(rx)}" ry="${fmt(ry)}""""
              }
              bodySb.append("""<ellipse cx="${fmt(rx)}" cy="${fmt(ry)}" rx="${fmt(rx)}" ry="${fmt(ry)}" fill="$fillPaint"$strokeAttr/>""")
            }
            else -> {
              val aPath = ShapeGeometry.buildAndroidPath(el.shapeKind, el.width, el.height, el.cornerRadiusDp, el.sides, 1f)
              val d = if (aPath != null) androidPathToSvgPath(aPath) else ""
              if (el.shapeKind.isStrokeOnlyLineTool && d.isNotEmpty()) {
                val lineHex = if (!el.fillColorHex.equals("#00000000", true)) el.fillColorHex else el.strokeColorHex
                bodySb.append(
                  """<path d="$d" fill="none" stroke="${escapeXml(lineHex)}" stroke-width="${fmt(el.strokeWidthDp.coerceAtLeast(4f) * 2f)}" stroke-linecap="round" stroke-linejoin="round"/>"""
                )
              } else if (d.isNotEmpty()) {
                appendSvgShadowIfNeeded(bodySb, el.effect, el.effectColorHex, el.effectOffset, el.effectTransparency, el.width, el.height) {
                  """<path d="$d" fill-rule="evenodd""""
                }
                bodySb.append("""<path d="$d" fill="$fillPaint" fill-rule="evenodd"$strokeAttr/>""")
              } else {
                val r = el.cornerRadiusDp.coerceAtMost(min(el.width, el.height) / 2f)
                val rxAttr = if (r > 0.1f) """ rx="${fmt(r)}" ry="${fmt(r)}"""" else ""
                bodySb.append("""<rect x="0" y="0" width="${fmt(el.width)}" height="${fmt(el.height)}"$rxAttr fill="$fillPaint"$strokeAttr/>""")
              }
            }
          }
          if (el.labelText.isNotBlank()) {
            val labelEl =
              TextElement(
                x = 0f,
                y = 0f,
                width = el.width,
                height = el.height,
                text = el.labelText,
                fontFamilyKey = el.labelFontFamilyKey,
                fontSizeSp = el.labelFontSizeSp,
                colorHex = el.labelColorHex,
                isBold = el.labelIsBold,
                isItalic = el.labelIsItalic,
                isUnderline = el.labelIsUnderline,
                isStrikethrough = el.labelIsStrikethrough,
                textAlign = CanvasTextAlign.CENTER,
                verticalAnchor = TextVerticalAnchor.MIDDLE,
                isTextBox = true,
              )
            val lPath = buildHighPrecisionTextPath(context, labelEl)
            val ld = androidPathToSvgPath(lPath)
            if (ld.isNotEmpty()) {
              bodySb.append("""<path d="$ld" fill="${escapeXml(el.labelColorHex)}" fill-rule="evenodd"/>""")
            }
          }
        }
        is TextElement -> {
          val sx = abs(el.stretchX).coerceIn(0.15f, 8f)
          val sy = abs(el.stretchY).coerceIn(0.15f, 8f)
          val hasStretch = abs(sx - 1f) > 0.001f || abs(sy - 1f) > 0.001f
          val renderEl = if (hasStretch) el.copy(width = el.width / sx, height = el.height / sy, stretchX = 1f, stretchY = 1f) else el
          if (hasStretch) {
            bodySb.append("""<g transform="translate(${fmt(el.width / 2f)} ${fmt(el.height / 2f)}) scale(${fmt(sx)} ${fmt(sy)}) translate(${fmt(-renderEl.width / 2f)} ${fmt(-renderEl.height / 2f)})">""")
          }
          val effectiveBgHex =
            renderEl.backgroundColorHex ?: if (renderEl.effect == ElementEffect.BACKGROUND) "#EEF2FF" else null
          if (!effectiveBgHex.isNullOrBlank()) {
            val r = renderEl.backgroundCornerRadiusDp.coerceAtMost(min(renderEl.width, renderEl.height) / 2f)
            bodySb.append("""<rect x="0" y="0" width="${fmt(renderEl.width)}" height="${fmt(renderEl.height)}" rx="${fmt(r)}" ry="${fmt(r)}" fill="${escapeXml(effectiveBgHex)}"/>""")
          }
          val textPath = buildHighPrecisionTextPath(context, renderEl)
          val d = androidPathToSvgPath(textPath)
          if (d.isNotEmpty()) {
            val fillPaint =
              registerGradient(
                renderEl.colorHex,
                renderEl.gradientHexEnd,
                renderEl.gradientStopsHex,
                renderEl.gradientAngleDeg,
                GradientHelper.isRadialType(renderEl.gradientType, renderEl.isRadialGradient),
                renderEl.width,
                renderEl.height,
                renderEl.gradientStops,
                renderEl.gradientVector,
                renderEl.gradientType,
                renderEl.gradientPoints,
              ) ?: escapeXml(renderEl.colorHex)

            // Crisp vector shadow/echo/glitch layers matching phone preview (zero rasterization)
            when (renderEl.effect) {
              ElementEffect.DROP_SHADOW -> {
                val sd = """<path d="$d" fill="#000000" fill-rule="evenodd" opacity="0.28"/>"""
                bodySb.append("""<g transform="translate(4 6)">$sd</g>""")
              }
              ElementEffect.RETRO_70S -> {
                bodySb.append("""<g transform="translate(4 6)"><path d="$d" fill="#F59E0B" fill-rule="evenodd" opacity="0.80"/></g>""")
              }
              ElementEffect.ECHO, ElementEffect.PIXEL, ElementEffect.SCREENPRINT -> {
                bodySb.append("""<g transform="translate(7 7)"><path d="$d" fill="${escapeXml(renderEl.colorHex)}" fill-rule="evenodd" opacity="0.42"/></g>""")
              }
              ElementEffect.GLITCH, ElementEffect.TV_STATIC -> {
                bodySb.append("""<g transform="translate(-4 0)"><path d="$d" fill="#06B6D4" fill-rule="evenodd" opacity="0.85"/></g>""")
              }
              ElementEffect.WESTERN, ElementEffect.GRAFFITI -> {
                bodySb.append("""<g transform="translate(5 5)"><path d="$d" fill="#1E1B4B" fill-rule="evenodd" opacity="0.72"/></g>""")
              }
              ElementEffect.SPLICE -> {
                bodySb.append("""<g transform="translate(4 5)"><path d="$d" fill="#0F172A" fill-rule="evenodd" opacity="0.38"/></g>""")
              }
              ElementEffect.GLOW, ElementEffect.SCI_FI -> {
                val glowCol = if (renderEl.effect == ElementEffect.SCI_FI) "#06B6D4" else renderEl.colorHex
                bodySb.append("""<path d="$d" fill="none" stroke="${escapeXml(glowCol)}" stroke-width="10" stroke-linejoin="round" opacity="0.35"/>""")
              }
              ElementEffect.NEON, ElementEffect.NEON_LIGHTS -> {
                val glowCol = if (renderEl.effect == ElementEffect.NEON_LIGHTS) "#EC4899" else renderEl.colorHex
                bodySb.append("""<path d="$d" fill="none" stroke="${escapeXml(glowCol)}" stroke-width="14" stroke-linejoin="round" opacity="0.42"/>""")
              }
              else -> Unit
            }

            // Stroke/outline behind fill
            autoTextStroke(renderEl)?.let { (stHex, stW) ->
              bodySb.append("""<path d="$d" fill="none" stroke="${escapeXml(stHex)}" stroke-width="${fmt(stW)}" stroke-linejoin="round"/>""")
            }

            // Main glyph vector fill / stroke (zero font binding!)
            when (renderEl.effect) {
              ElementEffect.HOLLOW, ElementEffect.SPLICE -> {
                bodySb.append("""<path d="$d" fill="none" stroke="${escapeXml(renderEl.colorHex)}" stroke-width="2.2" stroke-linejoin="round"/>""")
              }
              ElementEffect.NEON_LIGHTS -> {
                bodySb.append("""<path d="$d" fill="none" stroke="#FFFFFF" stroke-width="2.4" stroke-linejoin="round"/>""")
              }
              else -> {
                bodySb.append("""<path d="$d" fill="$fillPaint" fill-rule="evenodd"/>""")
              }
            }
          }
          if (hasStretch) {
            bodySb.append("</g>")
          }
        }
        is ImageElement -> {
          val img = loadLosslessImageBytes(el.localFilePath)
          if (img != null) {
            val (mime, bytes) = img
            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            bodySb.append(
              """<image x="0" y="0" width="${fmt(el.width)}" height="${fmt(el.height)}" xlink:href="data:$mime;base64,$b64" href="data:$mime;base64,$b64" preserveAspectRatio="xMidYMid slice"/>"""
            )
          }
        }
        is DrawStrokeElement -> {
          if (el.points.isNotEmpty()) {
            val pts = el.points.map {
              androidx.compose.ui.geometry.Offset(it.xFraction * el.width, it.yFraction * el.height)
            }
            val contour = com.example.ui.components.BrushStrokeRenderer.buildOutlineContourPoints(
              points = pts,
              brushKind = el.brushKind,
              strokeWidthPx = el.strokeWidthPx,
              nibAngleDeg = el.nibAngleDeg,
              nibRoundnessPct = el.nibRoundnessPct,
            )
            if (contour != null && contour.size >= 3) {
              val sbPath = StringBuilder()
              val mid0x = (contour.last().x + contour.first().x) * 0.5f
              val mid0y = (contour.last().y + contour.first().y) * 0.5f
              sbPath.append("M${fmt(mid0x)} ${fmt(mid0y)}")
              for (i in contour.indices) {
                val curr = contour[i]
                val next = contour[(i + 1) % contour.size]
                sbPath.append(" Q${fmt(curr.x)} ${fmt(curr.y)} ${fmt((curr.x + next.x) * 0.5f)} ${fmt((curr.y + next.y) * 0.5f)}")
              }
              sbPath.append(" Z")
              val alpha = el.brushKind.defaultAlpha.coerceIn(0f, 1f)
              val fillOp = if (alpha < 0.99f) """ fill-opacity="${fmt(alpha)}"""" else ""
              bodySb.append("""<path d="$sbPath" fill="${escapeXml(el.colorHex)}"$fillOp/>""")
            } else {
              val cubics = com.example.ui.components.BrushStrokeRenderer.buildCatmullRomCubics(pts)
              val d =
                if (cubics.isNotEmpty()) {
                  buildString {
                    append("M${fmt(cubics.first().p0.x)} ${fmt(cubics.first().p0.y)}")
                    for (seg in cubics) {
                      append(" C${fmt(seg.c1.x)} ${fmt(seg.c1.y)} ${fmt(seg.c2.x)} ${fmt(seg.c2.y)} ${fmt(seg.p3.x)} ${fmt(seg.p3.y)}")
                    }
                  }
                } else {
                  "M${fmt(pts.first().x)} ${fmt(pts.first().y)} L${fmt(pts.first().x + 0.01f)} ${fmt(pts.first().y)}"
                }
              val effW = (el.strokeWidthPx * el.brushKind.widthMultiplier).coerceAtLeast(1.5f)
              val cap = if (el.brushKind == BrushKind.HIGHLIGHTER) "square" else "round"
              val alpha = el.brushKind.defaultAlpha.coerceIn(0f, 1f)
              val strokeOp = if (alpha < 0.99f) """ stroke-opacity="${fmt(alpha)}"""" else ""
              bodySb.append(
                """<path d="$d" fill="none" stroke="${escapeXml(el.colorHex)}" stroke-width="${fmt(effW)}" stroke-linecap="$cap" stroke-linejoin="round"$strokeOp/>"""
              )
            }
          }
        }
        is TableElement -> {
          val cw = el.width / el.columns.coerceAtLeast(1)
          val rh = el.height / el.rows.coerceAtLeast(1)
          bodySb.append("""<rect x="0" y="0" width="${fmt(el.width)}" height="${fmt(el.height)}" fill="${escapeXml(el.fillColorHex)}" stroke="${escapeXml(el.borderColorHex)}" stroke-width="${fmt(el.borderWidthDp * 2f)}"/>""")
          for (r in 1 until el.rows) {
            bodySb.append("""<line x1="0" y1="${fmt(r * rh)}" x2="${fmt(el.width)}" y2="${fmt(r * rh)}" stroke="${escapeXml(el.borderColorHex)}" stroke-width="${fmt(el.borderWidthDp * 2f)}"/>""")
          }
          for (c in 1 until el.columns) {
            bodySb.append("""<line x1="${fmt(c * cw)}" y1="0" x2="${fmt(c * cw)}" y2="${fmt(el.height)}" stroke="${escapeXml(el.borderColorHex)}" stroke-width="${fmt(el.borderWidthDp * 2f)}"/>""")
          }
          for (r in 0 until el.rows) {
            for (c in 0 until el.columns) {
              val cell = el.cells.getOrNull(r * el.columns + c).orEmpty()
              if (cell.isNotBlank()) {
                val cellEl =
                  TextElement(
                    x = c * cw,
                    y = r * rh,
                    width = cw,
                    height = rh,
                    text = cell,
                    fontSizeSp = (rh * 0.34f).coerceIn(12f, 28f),
                    colorHex = el.textColorHex,
                    textAlign = CanvasTextAlign.CENTER,
                    verticalAnchor = TextVerticalAnchor.MIDDLE,
                    isTextBox = true,
                  )
                val cp = buildHighPrecisionTextPath(context, cellEl)
                val cd = androidPathToSvgPath(cp)
                if (cd.isNotEmpty()) {
                  bodySb.append("""<g transform="translate(${fmt(c * cw)} ${fmt(r * rh)})"><path d="$cd" fill="${escapeXml(el.textColorHex)}" fill-rule="evenodd"/></g>""")
                }
              }
            }
          }
        }
        is VectorPathElement -> {
          val compoundD = el.compoundSvgPath
          val fillPaint =
            if (el.isClosed && !el.fillColorHex.isNullOrBlank()) {
              registerGradient(
                el.fillColorHex,
                el.gradientHexEnd,
                el.gradientStopsHex,
                el.gradientAngleDeg,
                GradientHelper.isRadialType(el.gradientType, el.isRadialGradient),
                el.width,
                el.height,
                el.gradientStops,
                el.gradientVector,
                el.gradientType,
                el.gradientPoints,
              ) ?: escapeXml(el.fillColorHex)
            } else "none"
          val dash =
            when (el.strokeStyle) {
              StrokeStyle.SOLID -> ""
              StrokeStyle.DASHED -> """ stroke-dasharray="22 14""""
              StrokeStyle.SHORT_DASHED -> """ stroke-dasharray="10 8""""
              StrokeStyle.DOTTED -> """ stroke-dasharray="4 10""""
            }
          val strokeAttr =
            if (el.strokeWidthDp > 0f || !el.isClosed || fillPaint == "none") {
              """ stroke="${escapeXml(el.strokeColorHex)}" stroke-width="${fmt(el.strokeWidthDp * 2f)}" stroke-linecap="round" stroke-linejoin="round"$dash"""
            } else ""
          if (!compoundD.isNullOrBlank()) {
            val sx = el.width / 1000f
            val sy = el.height / 1000f
            bodySb.append("""<g transform="scale(${fmt(sx)} ${fmt(sy)})"><path d="${escapeXml(compoundD)}" fill="$fillPaint" fill-rule="evenodd"$strokeAttr/></g>""")
          } else if (el.nodes.isNotEmpty()) {
            val d = buildSvgBezierPath(el.nodes, el.isClosed, el.width, el.height)
            bodySb.append("""<path d="$d" fill="$fillPaint" fill-rule="evenodd"$strokeAttr/>""")
          }
        }
        is VectorIconElement -> {
          bodySb.append(buildVectorIconSvgInner(el, ::escapeXml))
        }
      }
      bodySb.append("</g>\n")
    }

    val scenePayload =
      try {
        val rawJson = DesignJsonCodec.encodeDocumentPayload(design)
        Base64.encodeToString(rawJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
      } catch (_: Exception) {
        ""
      }

    val sb = StringBuilder()
    sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="no"?>""").append('\n')
    sb.append(
      """<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" id="vectorphics_artboard" width="${width}px" height="${height}px" viewBox="0 0 $width $height">"""
    ).append('\n')
    sb.append("<title>").append(escapeXml(design.title)).append("</title>\n")
    if (scenePayload.isNotEmpty()) {
      sb.append("""<metadata id="$SVG_METADATA_ID" data-width="${design.widthPx}" data-height="${design.heightPx}" data-title="${escapeXml(design.title)}"><![CDATA[$scenePayload]]></metadata>""").append('\n')
    }
    if (defsSb.isNotEmpty()) {
      sb.append("<defs>").append(defsSb).append("</defs>\n")
    }
    if (abs(scaleX - 1f) > 0.001f || abs(scaleY - 1f) > 0.001f) {
      sb.append("""<g transform="scale(${fmt(scaleX)} ${fmt(scaleY)})">""").append('\n')
      sb.append(bodySb)
      sb.append("</g>\n")
    } else {
      sb.append(bodySb)
    }
    sb.append("</svg>\n")
    return sb.toString()
  }

  private inline fun appendSvgShadowIfNeeded(
    sb: StringBuilder,
    effect: ElementEffect,
    effectColorHex: String,
    effectOffset: Float,
    effectTransparency: Float,
    w: Float,
    h: Float,
    geomPrefix: () -> String,
  ) {
    if (effect != ElementEffect.DROP_SHADOW && effect != ElementEffect.RETRO) return
    val minDim = min(w, h).coerceAtLeast(1f)
    if (effect == ElementEffect.DROP_SHADOW) {
      val d = (effectOffset / 100f) * minDim * 0.18f
      val alpha = (effectTransparency / 100f).coerceIn(0.05f, 0.9f)
      sb.append("""<g transform="translate(${fmt(d)} ${fmt(d)})">${geomPrefix()} fill="${escapeXml(effectColorHex)}" opacity="${fmt(alpha)}"/></g>""")
    } else {
      sb.append("""<g transform="translate(${fmt(minDim * 0.10f)} ${fmt(minDim * 0.10f)})">${geomPrefix()} fill="#EF4444" opacity="0.85"/></g>""")
      sb.append("""<g transform="translate(${fmt(minDim * 0.05f)} ${fmt(minDim * 0.05f)})">${geomPrefix()} fill="#F59E0B" opacity="0.90"/></g>""")
    }
  }

  // ==================== Adobe Illustrator Editable EPSF-3.0 ====================

  fun buildIllustratorEps(
    context: Context,
    design: DesignDocument,
    page: DesignPage,
    width: Int,
    height: Int,
    transparentBackground: Boolean = true,
  ): String {
    val artW = design.widthPx.coerceAtLeast(1).toFloat()
    val artH = design.heightPx.coerceAtLeast(1).toFloat()
    val sxAll = width.toFloat() / artW
    val syAll = height.toFloat() / artH

    val sb = StringBuilder()
    sb.append("%!PS-Adobe-3.0 EPSF-3.0\n")
    sb.append("%%Creator: Vectorphics Studio\n")
    sb.append("%%Title: ${design.title.replace("\n", " ")}\n")
    sb.append("%%BoundingBox: 0 0 $width $height\n")
    sb.append("%%HiResBoundingBox: 0.00 0.00 ${fmt(width.toFloat())} ${fmt(height.toFloat())}\n")
    sb.append("%%LanguageLevel: 3\n")
    sb.append("%%Pages: 1\n")
    sb.append("%%DocumentData: Clean7Bit\n")
    sb.append("%%EndComments\n")

    try {
      val rawJson = DesignJsonCodec.encodeDocumentPayload(design)
      val b64 = Base64.encodeToString(rawJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
      sb.append("$EPS_SCENE_START ${design.widthPx} ${design.heightPx}\n")
      var off = 0
      while (off < b64.length) {
        val end = min(b64.length, off + 180)
        sb.append("%VP:").append(b64.substring(off, end)).append('\n')
        off = end
      }
      sb.append("$EPS_SCENE_END\n")
    } catch (_: Exception) {
    }

    sb.append("%%BeginProlog\n")
    sb.append("/vpDict 16 dict def\n")
    sb.append("vpDict begin\n")
    sb.append("/m { moveto } bind def\n")
    sb.append("/l { lineto } bind def\n")
    sb.append("/c { curveto } bind def\n")
    sb.append("/cp { closepath } bind def\n")
    sb.append("/np { newpath } bind def\n")
    sb.append("/rgb { setrgbcolor } bind def\n")
    sb.append("/lw { setlinewidth } bind def\n")
    sb.append("/f { fill } bind def\n")
    sb.append("/ef { eofill } bind def\n")
    sb.append("/s { stroke } bind def\n")
    sb.append("/gs { gsave } bind def\n")
    sb.append("/gr { grestore } bind def\n")
    sb.append("end\n")
    sb.append("%%EndProlog\n")
    sb.append("%%Page: 1 1\n")
    sb.append("vpDict begin\n")
    sb.append("gs\n")
    sb.append("0 ${fmt(height.toFloat())} translate\n")
    sb.append("${fmt(sxAll)} ${fmt(-syAll)} scale\n")

    if (!transparentBackground) {
      val (br, bg, bb) = rgb01(page.backgroundColorHex, 0xFFFFFFFF.toInt())
      sb.append("${fmt(br)} ${fmt(bg)} ${fmt(bb)} rgb\n")
      sb.append("np 0 0 m ${fmt(artW)} 0 l ${fmt(artW)} ${fmt(artH)} l 0 ${fmt(artH)} l cp f\n")
    }

    page.elements.filter { it.isVisible }.forEach { el ->
      sb.append("% Layer: ${el.name.replace("\n", " ")}\n")
      sb.append("gs\n")
      val cx = el.x + el.width / 2f
      val cy = el.y + el.height / 2f
      if (abs(el.rotationDeg) > 0.01f) {
        sb.append("${fmt(cx)} ${fmt(cy)} translate ${fmt(el.rotationDeg)} rotate ${fmt(-cx)} ${fmt(-cy)} translate\n")
      }
      if (el.flipX || el.flipY) {
        val fx = if (el.flipX) -1f else 1f
        val fy = if (el.flipY) -1f else 1f
        sb.append("${fmt(cx)} ${fmt(cy)} translate ${fmt(fx)} ${fmt(fy)} scale ${fmt(-cx)} ${fmt(-cy)} translate\n")
      }
      sb.append("${fmt(el.x)} ${fmt(el.y)} translate\n")

      when (el) {
        is ShapeElement -> writeShapeToEps(context, sb, el)
        is VectorPathElement -> writeVectorPathToEps(sb, el)
        is VectorIconElement -> writeVectorIconToEps(sb, el)
        is DrawStrokeElement -> writeDrawStrokeToEps(sb, el)
        is TableElement -> writeTableToEps(context, sb, el)
        is TextElement -> writeTextToEps(context, sb, el)
        is ImageElement -> writeImageToEps(sb, el)
      }
      sb.append("gr\n")
    }

    sb.append("gr\n")
    sb.append("end\n")
    sb.append("showpage\n")
    sb.append("%%EOF\n")
    return sb.toString()
  }

  /**
   * Emits either a solid even-odd fill or a true PostScript Level 3 smooth Shading fill
   * (ShadingType 2 linear / ShadingType 3 radial with multi-stop FunctionType 3 stitching)
   * clipped cleanly with eoclip so Adobe Illustrator opens native editable gradients.
   */
  private fun writeEpsFillOrShading(
    sb: StringBuilder,
    baseHex: String,
    endHex: String?,
    stopsHex: List<String>,
    angleDeg: Float,
    isRadial: Boolean,
    w: Float,
    h: Float,
    fallback: Int = 0xFF0F172A.toInt(),
  ) {
    val stops = resolveStops(baseHex, endHex, stopsHex)
    if (stops == null || stops.size < 2) {
      val (fr, fg, fb) = rgb01(baseHex, fallback)
      sb.append("gs ${fmt(fr)} ${fmt(fg)} ${fmt(fb)} rgb ef gr\n")
      return
    }
    sb.append("gs\n")
    sb.append("eoclip np\n")
    sb.append("<<\n")
    if (isRadial) {
      val r = max(w, h).coerceAtLeast(1f) * 0.65f
      sb.append("  /ShadingType 3\n")
      sb.append("  /ColorSpace /DeviceRGB\n")
      sb.append("  /Coords [${fmt(w / 2f)} ${fmt(h / 2f)} 0 ${fmt(w / 2f)} ${fmt(h / 2f)} ${fmt(r)}]\n")
    } else {
      val pts = computeGradientEndpoints(angleDeg, w, h)
      sb.append("  /ShadingType 2\n")
      sb.append("  /ColorSpace /DeviceRGB\n")
      sb.append("  /Coords [${fmt(pts[0])} ${fmt(pts[1])} ${fmt(pts[2])} ${fmt(pts[3])}]\n")
    }
    sb.append("  /Extend [true true]\n")
    sb.append("  /Function ")
    if (stops.size == 2) {
      val (r0, g0, b0) = rgb01(stops[0], fallback)
      val (r1, g1, b1) = rgb01(stops[1], fallback)
      sb.append(
        "<< /FunctionType 2 /Domain [0 1] /C0 [${fmt(r0)} ${fmt(g0)} ${fmt(b0)}] /C1 [${fmt(r1)} ${fmt(g1)} ${fmt(b1)}] /N 1 >>\n"
      )
    } else {
      val segCount = stops.size - 1
      sb.append("<<\n")
      sb.append("    /FunctionType 3\n")
      sb.append("    /Domain [0 1]\n")
      sb.append("    /Functions [\n")
      for (i in 0 until segCount) {
        val (r0, g0, b0) = rgb01(stops[i], fallback)
        val (r1, g1, b1) = rgb01(stops[i + 1], fallback)
        sb.append(
          "      << /FunctionType 2 /Domain [0 1] /C0 [${fmt(r0)} ${fmt(g0)} ${fmt(b0)}] /C1 [${fmt(r1)} ${fmt(g1)} ${fmt(b1)}] /N 1 >>\n"
        )
      }
      sb.append("    ]\n")
      val bounds = (1 until segCount).joinToString(" ") { fmt(it.toFloat() / segCount) }
      val encode = (0 until segCount).joinToString(" ") { "0 1" }
      sb.append("    /Bounds [$bounds]\n")
      sb.append("    /Encode [$encode]\n")
      sb.append("  >>\n")
    }
    sb.append(">> shfill\n")
    sb.append("gr\n")
  }

  private fun writeShapeToEps(context: Context, sb: StringBuilder, el: ShapeElement) {
    val (fr, fg, fb) = rgb01(el.fillColorHex, 0xFFB4B4B4.toInt())
    if (el.shapeKind == ShapeKind.LINE || el.shapeKind == ShapeKind.DASHED_LINE || el.shapeKind == ShapeKind.DOTTED_LINE) {
      sb.append("${fmt(fr)} ${fmt(fg)} ${fmt(fb)} rgb\n")
      sb.append("${fmt(el.strokeWidthDp.coerceAtLeast(4f) * 2f)} lw 1 setlinecap\n")
      when (el.shapeKind) {
        ShapeKind.DASHED_LINE -> sb.append("[18 12] 0 setdash\n")
        ShapeKind.DOTTED_LINE -> sb.append("[4 10] 0 setdash\n")
        else -> sb.append("[] 0 setdash\n")
      }
      sb.append("np 0 ${fmt(el.height / 2f)} m ${fmt(el.width)} ${fmt(el.height / 2f)} l s\n")
      sb.append("[] 0 setdash\n")
      return
    }
    val aPath = ShapeGeometry.buildAndroidPath(el.shapeKind, el.width, el.height, el.cornerRadiusDp, el.sides, 1f)
    if (el.shapeKind.isStrokeOnlyLineTool && aPath != null) {
      val lineHex = if (!el.fillColorHex.equals("#00000000", true)) el.fillColorHex else el.strokeColorHex
      val (lr, lg, lb) = rgb01(lineHex, 0xFF0F172A.toInt())
      sb.append("np\n")
      writeAndroidPathToEps(sb, aPath)
      sb.append("${fmt(lr)} ${fmt(lg)} ${fmt(lb)} rgb ${fmt(el.strokeWidthDp.coerceAtLeast(4f) * 2f)} lw 1 setlinejoin 1 setlinecap s\n")
      return
    }
    sb.append("np\n")
    if (aPath != null) {
      writeAndroidPathToEps(sb, aPath)
    } else {
      sb.append("0 0 m ${fmt(el.width)} 0 l ${fmt(el.width)} ${fmt(el.height)} l 0 ${fmt(el.height)} l cp\n")
    }
    writeEpsFillOrShading(
      sb = sb,
      baseHex = el.fillColorHex,
      endHex = el.gradientHexEnd,
      stopsHex = el.gradientStopsHex,
      angleDeg = el.gradientAngleDeg,
      isRadial = el.isRadialGradient,
      w = el.width,
      h = el.height,
      fallback = 0xFFB4B4B4.toInt(),
    )
    if (el.strokeWidthDp > 0f) {
      val (sr, sg, sbCol) = rgb01(el.strokeColorHex, 0xFF0F172A.toInt())
      sb.append("${fmt(sr)} ${fmt(sg)} ${fmt(sbCol)} rgb ${fmt(el.strokeWidthDp * 2f)} lw 1 setlinejoin 1 setlinecap\n")
      when (el.strokeStyle) {
        StrokeStyle.SOLID -> sb.append("[] 0 setdash\n")
        StrokeStyle.DASHED -> sb.append("[22 14] 0 setdash\n")
        StrokeStyle.SHORT_DASHED -> sb.append("[10 8] 0 setdash\n")
        StrokeStyle.DOTTED -> sb.append("[4 10] 0 setdash\n")
      }
      sb.append("s [] 0 setdash\n")
    } else {
      sb.append("np\n")
    }
    if (el.labelText.isNotBlank()) {
      val labelEl =
        TextElement(
          x = 0f,
          y = 0f,
          width = el.width,
          height = el.height,
          text = el.labelText,
          fontFamilyKey = el.labelFontFamilyKey,
          fontSizeSp = el.labelFontSizeSp,
          colorHex = el.labelColorHex,
          isBold = el.labelIsBold,
          isItalic = el.labelIsItalic,
          isUnderline = el.labelIsUnderline,
          isStrikethrough = el.labelIsStrikethrough,
          textAlign = CanvasTextAlign.CENTER,
          verticalAnchor = TextVerticalAnchor.MIDDLE,
          isTextBox = true,
        )
      writeTextToEps(context, sb, labelEl)
    }
  }

  private fun writeVectorPathToEps(sb: StringBuilder, el: VectorPathElement) {
    val compoundD = el.compoundSvgPath
    sb.append("gs\n")
    sb.append("np\n")
    if (!compoundD.isNullOrBlank()) {
      val raw = VectorIconPathCache.androidPathFor(compoundD)
      if (raw != null) {
        val m = Matrix().apply { setScale(el.width / 1000f, el.height / 1000f) }
        val scaled = Path(raw).apply { transform(m) }
        writeAndroidPathToEps(sb, scaled)
      }
    } else if (el.nodes.isNotEmpty()) {
      writeBezierNodesToEps(sb, el.nodes, el.isClosed, el.width, el.height)
    }
    if (el.isClosed && !el.fillColorHex.isNullOrBlank()) {
      writeEpsFillOrShading(
        sb = sb,
        baseHex = el.fillColorHex,
        endHex = el.gradientHexEnd,
        stopsHex = el.gradientStopsHex,
        angleDeg = el.gradientAngleDeg,
        isRadial = el.isRadialGradient,
        w = el.width,
        h = el.height,
        fallback = 0xFF4F46E5.toInt(),
      )
    }
    if (el.strokeWidthDp > 0f || !el.isClosed || el.fillColorHex.isNullOrBlank()) {
      val (sr, sg, sbCol) = rgb01(el.strokeColorHex, 0xFF0F172A.toInt())
      val ribbon =
        if (compoundD.isNullOrBlank() && el.widthProfile.isNotEmpty()) {
          VariableWidthHelper.buildRibbonAndroidPath(
            nodes = el.nodes,
            isClosed = el.isClosed,
            width = el.width,
            height = el.height,
            baseStrokeWidthPx = el.strokeWidthDp.coerceAtLeast(1f) * 2f,
            profile = el.widthProfile,
          )
        } else null
      if (ribbon != null) {
        sb.append("np\n")
        writeAndroidPathToEps(sb, ribbon)
        sb.append("${fmt(sr)} ${fmt(sg)} ${fmt(sbCol)} rgb eofill\n")
      } else {
        sb.append("${fmt(sr)} ${fmt(sg)} ${fmt(sbCol)} rgb ${fmt(el.strokeWidthDp.coerceAtLeast(1f) * 2f)} lw 1 setlinecap 1 setlinejoin s\n")
      }
    }
    sb.append("gr\n")
  }

  private fun writeVectorIconToEps(sb: StringBuilder, el: VectorIconElement) {
    if (el.primitives.isEmpty()) return
    val sx = el.width / ICON_VIEWBOX
    val sy = el.height / ICON_VIEWBOX
    val (cr, cg, cb) = rgb01(el.fillColorHex, 0xFF0F172A.toInt())
    sb.append("gs ${fmt(sx)} ${fmt(sy)} scale 1 setlinecap 1 setlinejoin\n")
    el.primitives.forEach { prim ->
      sb.append("gs\n")
      if (prim.tx != 0f || prim.ty != 0f || prim.scale != 1f) {
        sb.append("${fmt(prim.tx)} ${fmt(prim.ty)} translate ${fmt(prim.scale)} ${fmt(prim.scale)} scale\n")
      }
      sb.append("np\n")
      when (prim.kind) {
        VectorIconPrimitiveKind.PATH -> {
          val raw = VectorIconPathCache.androidPathFor(prim.d)
          if (raw != null) writeAndroidPathToEps(sb, raw)
        }
        VectorIconPrimitiveKind.CIRCLE -> {
          sb.append("${fmt(prim.x)} ${fmt(prim.y)} ${fmt(prim.rx)} 0 360 arc cp\n")
        }
        VectorIconPrimitiveKind.RECT -> {
          sb.append("${fmt(prim.x)} ${fmt(prim.y)} m ${fmt(prim.x + prim.w)} ${fmt(prim.y)} l ${fmt(prim.x + prim.w)} ${fmt(prim.y + prim.h)} l ${fmt(prim.x)} ${fmt(prim.y + prim.h)} l cp\n")
        }
      }
      if (prim.fillMode != VectorIconFillMode.NONE) {
        if (prim.fillMode == VectorIconFillMode.KNOCKOUT_WHITE) {
          sb.append("gs 1 1 1 rgb ef gr\n")
        } else {
          sb.append("gs ${fmt(cr)} ${fmt(cg)} ${fmt(cb)} rgb ef gr\n")
        }
      }
      if (prim.hasStroke) {
        sb.append("${fmt(cr)} ${fmt(cg)} ${fmt(cb)} rgb ${fmt(prim.strokeWidth * el.strokeWidthScale)} lw s\n")
      }
      sb.append("gr\n")
    }
    sb.append("gr\n")
  }

  private fun writeDrawStrokeToEps(sb: StringBuilder, el: DrawStrokeElement) {
    if (el.points.isEmpty()) return
    val pts = el.points.map {
      androidx.compose.ui.geometry.Offset(it.xFraction * el.width, it.yFraction * el.height)
    }
    val (r, g, b) = rgb01(el.colorHex, 0xFF0F172A.toInt())
    val contour = com.example.ui.components.BrushStrokeRenderer.buildOutlineContourPoints(
      points = pts,
      brushKind = el.brushKind,
      strokeWidthPx = el.strokeWidthPx,
      nibAngleDeg = el.nibAngleDeg,
      nibRoundnessPct = el.nibRoundnessPct,
    )
    if (contour != null && contour.size >= 3) {
      sb.append("${fmt(r)} ${fmt(g)} ${fmt(b)} rgb np\n")
      var prevX = (contour.last().x + contour.first().x) * 0.5f
      var prevY = (contour.last().y + contour.first().y) * 0.5f
      sb.append("${fmt(prevX)} ${fmt(prevY)} m\n")
      for (i in contour.indices) {
        val curr = contour[i]
        val next = contour[(i + 1) % contour.size]
        val endX = (curr.x + next.x) * 0.5f
        val endY = (curr.y + next.y) * 0.5f
        val c1x = prevX + (2f / 3f) * (curr.x - prevX)
        val c1y = prevY + (2f / 3f) * (curr.y - prevY)
        val c2x = endX + (2f / 3f) * (curr.x - endX)
        val c2y = endY + (2f / 3f) * (curr.y - endY)
        sb.append("${fmt(c1x)} ${fmt(c1y)} ${fmt(c2x)} ${fmt(c2y)} ${fmt(endX)} ${fmt(endY)} c\n")
        prevX = endX
        prevY = endY
      }
      sb.append("cp f\n")
    } else {
      val effW = (el.strokeWidthPx * el.brushKind.widthMultiplier).coerceAtLeast(1.5f)
      val cap = if (el.brushKind == BrushKind.HIGHLIGHTER) 2 else 1
      sb.append("${fmt(r)} ${fmt(g)} ${fmt(b)} rgb ${fmt(effW)} lw $cap setlinecap 1 setlinejoin\n")
      sb.append("np\n")
      val cubics = com.example.ui.components.BrushStrokeRenderer.buildCatmullRomCubics(pts)
      if (cubics.isNotEmpty()) {
        sb.append("${fmt(cubics.first().p0.x)} ${fmt(cubics.first().p0.y)} m\n")
        for (seg in cubics) {
          sb.append("${fmt(seg.c1.x)} ${fmt(seg.c1.y)} ${fmt(seg.c2.x)} ${fmt(seg.c2.y)} ${fmt(seg.p3.x)} ${fmt(seg.p3.y)} c\n")
        }
      } else {
        sb.append("${fmt(pts.first().x)} ${fmt(pts.first().y)} m\n")
        sb.append("${fmt(pts.first().x + 0.01f)} ${fmt(pts.first().y)} l\n")
      }
      sb.append("s\n")
    }
  }

  private fun writeTableToEps(context: Context, sb: StringBuilder, el: TableElement) {
    val (fr, fg, fb) = rgb01(el.fillColorHex, 0xFFFFFFFF.toInt())
    val (br, bg, bb) = rgb01(el.borderColorHex, 0xFF0F172A.toInt())
    sb.append("${fmt(fr)} ${fmt(fg)} ${fmt(fb)} rgb np 0 0 m ${fmt(el.width)} 0 l ${fmt(el.width)} ${fmt(el.height)} l 0 ${fmt(el.height)} l cp f\n")
    sb.append("${fmt(br)} ${fmt(bg)} ${fmt(bb)} rgb ${fmt(el.borderWidthDp * 2f)} lw\n")
    sb.append("np 0 0 m ${fmt(el.width)} 0 l ${fmt(el.width)} ${fmt(el.height)} l 0 ${fmt(el.height)} l cp s\n")
    val cw = el.width / el.columns.coerceAtLeast(1)
    val rh = el.height / el.rows.coerceAtLeast(1)
    for (r in 1 until el.rows) sb.append("np 0 ${fmt(r * rh)} m ${fmt(el.width)} ${fmt(r * rh)} l s\n")
    for (c in 1 until el.columns) sb.append("np ${fmt(c * cw)} 0 m ${fmt(c * cw)} ${fmt(el.height)} l s\n")
    for (r in 0 until el.rows) {
      for (c in 0 until el.columns) {
        val cell = el.cells.getOrNull(r * el.columns + c).orEmpty()
        if (cell.isNotBlank()) {
          val cellEl =
            TextElement(
              x = c * cw,
              y = r * rh,
              width = cw,
              height = rh,
              text = cell,
              fontSizeSp = (rh * 0.34f).coerceIn(12f, 28f),
              colorHex = el.textColorHex,
              textAlign = CanvasTextAlign.CENTER,
              verticalAnchor = TextVerticalAnchor.MIDDLE,
              isTextBox = true,
            )
          sb.append("gs ${fmt(c * cw)} ${fmt(r * rh)} translate\n")
          writeTextToEps(context, sb, cellEl)
          sb.append("gr\n")
        }
      }
    }
  }

  /**
   * Always converts text (both ASCII and Bangla/Unicode) to high-precision vector glyph outlines
   * with zero font binding, full PostScript Level 3 smooth gradients, and crisp vector strokes.
   */
  private fun writeTextToEps(context: Context, sb: StringBuilder, el: TextElement) {
    val sx = abs(el.stretchX).coerceIn(0.15f, 8f)
    val sy = abs(el.stretchY).coerceIn(0.15f, 8f)
    if (abs(sx - 1f) > 0.001f || abs(sy - 1f) > 0.001f) {
      val natEl = el.copy(width = el.width / sx, height = el.height / sy, stretchX = 1f, stretchY = 1f)
      sb.append("gs ${fmt(el.width / 2f)} ${fmt(el.height / 2f)} translate ${fmt(sx)} ${fmt(sy)} scale ${fmt(-natEl.width / 2f)} ${fmt(-natEl.height / 2f)} translate\n")
      writeTextToEps(context, sb, natEl)
      sb.append("gr\n")
      return
    }
    val effectiveBgHex =
      el.backgroundColorHex ?: if (el.effect == ElementEffect.BACKGROUND) "#EEF2FF" else null
    if (!effectiveBgHex.isNullOrBlank()) {
      val (br, bg, bb) = rgb01(effectiveBgHex, 0xFFFFFFFF.toInt())
      sb.append("${fmt(br)} ${fmt(bg)} ${fmt(bb)} rgb np 0 0 m ${fmt(el.width)} 0 l ${fmt(el.width)} ${fmt(el.height)} l 0 ${fmt(el.height)} l cp f\n")
    }

    val textPath = buildHighPrecisionTextPath(context, el)

    // Solid-offset decorative effects (non-alpha vector shadows safe on transparent artboards)
    when (el.effect) {
      ElementEffect.RETRO_70S -> {
        sb.append("gs 4 6 translate np\n")
        writeAndroidPathToEps(sb, textPath)
        sb.append("0.961 0.620 0.043 rgb ef gr\n")
      }
      ElementEffect.GLITCH, ElementEffect.TV_STATIC -> {
        sb.append("gs -4 0 translate np\n")
        writeAndroidPathToEps(sb, textPath)
        sb.append("0.024 0.714 0.831 rgb ef gr\n")
      }
      ElementEffect.WESTERN, ElementEffect.GRAFFITI -> {
        sb.append("gs 5 5 translate np\n")
        writeAndroidPathToEps(sb, textPath)
        sb.append("0.118 0.106 0.294 rgb ef gr\n")
      }
      else -> Unit
    }

    // Stroke/outline behind fill
    autoTextStroke(el)?.let { (stHex, stW) ->
      val (sr, sg, sbl) = rgb01(stHex, 0xFF0F172A.toInt())
      sb.append("gs ${fmt(sr)} ${fmt(sg)} ${fmt(sbl)} rgb ${fmt(stW)} lw 1 setlinejoin np\n")
      writeAndroidPathToEps(sb, textPath)
      sb.append("s gr\n")
    }

    sb.append("np\n")
    writeAndroidPathToEps(sb, textPath)

    when (el.effect) {
      ElementEffect.HOLLOW, ElementEffect.SPLICE -> {
        val (sr, sg, sbl) = rgb01(el.colorHex, 0xFF0F172A.toInt())
        sb.append("gs ${fmt(sr)} ${fmt(sg)} ${fmt(sbl)} rgb 2.2 lw 1 setlinejoin s gr\n")
      }
      ElementEffect.NEON_LIGHTS -> {
        sb.append("gs 1 1 1 rgb 2.4 lw 1 setlinejoin s gr\n")
      }
      else -> {
        writeEpsFillOrShading(
          sb = sb,
          baseHex = el.colorHex,
          endHex = el.gradientHexEnd,
          stopsHex = el.gradientStopsHex,
          angleDeg = el.gradientAngleDeg,
          isRadial = el.isRadialGradient,
          w = el.width,
          h = el.height,
          fallback = 0xFF0F172A.toInt(),
        )
      }
    }
  }

  private fun writeImageToEps(sb: StringBuilder, el: ImageElement) {
    val file = File(el.localFilePath)
    if (!file.exists()) return
    val bmp = try { BitmapFactory.decodeFile(file.absolutePath) } catch (_: Exception) { null } ?: return
    try {
      val maxSide = max(bmp.width, bmp.height)
      val scaledBmp =
        if (maxSide > 1600) {
          val s = 1600f / maxSide
          Bitmap.createScaledBitmap(bmp, (bmp.width * s).toInt().coerceAtLeast(1), (bmp.height * s).toInt().coerceAtLeast(1), true)
        } else {
          bmp
        }
      val iw = scaledBmp.width
      val ih = scaledBmp.height
      val pixels = IntArray(iw * ih)
      scaledBmp.getPixels(pixels, 0, iw, 0, 0, iw, ih)
      sb.append("gs\n")
      sb.append("0 ${fmt(el.height)} translate ${fmt(el.width)} ${fmt(-el.height)} scale\n")
      sb.append("/picstr ${iw * 3} string def\n")
      sb.append("$iw $ih 8 [$iw 0 0 -$ih 0 $ih]\n")
      sb.append("{ currentfile picstr readhexstring pop } false 3 colorimage\n")
      val hexChars = "0123456789ABCDEF"
      var col = 0
      for (p in pixels) {
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        sb.append(hexChars[r ushr 4]).append(hexChars[r and 0xF])
        sb.append(hexChars[g ushr 4]).append(hexChars[g and 0xF])
        sb.append(hexChars[b ushr 4]).append(hexChars[b and 0xF])
        col += 6
        if (col >= 180) {
          sb.append('\n')
          col = 0
        }
      }
      if (col > 0) sb.append('\n')
      sb.append("gr\n")
      if (scaledBmp !== bmp) scaledBmp.recycle()
    } finally {
      bmp.recycle()
    }
  }

  private fun writeBezierNodesToEps(
    sb: StringBuilder,
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    w: Float,
    h: Float,
  ) {
    val first = nodes.first()
    sb.append("${fmt(first.xFraction * w)} ${fmt(first.yFraction * h)} m\n")
    val segCount = if (isClosed && nodes.size >= 2) nodes.size else nodes.size - 1
    for (i in 0 until segCount) {
      val p0 = nodes[i]
      val p1 = nodes[(i + 1) % nodes.size]
      val x1 = p1.xFraction * w
      val y1 = p1.yFraction * h
      val hasHandles =
        p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (hasHandles) {
        sb.append(
          "${fmt((p0.xFraction + p0.handleOutDx) * w)} ${fmt((p0.yFraction + p0.handleOutDy) * h)} " +
            "${fmt((p1.xFraction + p1.handleInDx) * w)} ${fmt((p1.yFraction + p1.handleInDy) * h)} " +
            "${fmt(x1)} ${fmt(y1)} c\n"
        )
      } else {
        sb.append("${fmt(x1)} ${fmt(y1)} l\n")
      }
    }
    if (isClosed && nodes.size >= 3) sb.append("cp\n")
  }

  // ==================== True Bezier Path Serialization ====================

  /**
   * Emits exact native PostScript cubic Bezier commands using PathIterator (API 34+)
   * or high-precision contour-by-contour collinear-simplified polylines on API < 34.
   */
  private fun writeAndroidPathToEps(sb: StringBuilder, path: Path) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      val it = path.pathIterator
      val pts = FloatArray(8)
      var cx = 0f
      var cy = 0f
      while (it.hasNext()) {
        when (it.next(pts, 0)) {
          android.graphics.PathIterator.VERB_MOVE -> {
            sb.append("${fmt(pts[0])} ${fmt(pts[1])} m\n")
            cx = pts[0]; cy = pts[1]
          }
          android.graphics.PathIterator.VERB_LINE -> {
            sb.append("${fmt(pts[2])} ${fmt(pts[3])} l\n")
            cx = pts[2]; cy = pts[3]
          }
          android.graphics.PathIterator.VERB_QUAD -> {
            // Exact degree elevation: quadratic (p0, q, p1) -> cubic (p0, p0 + 2/3(q-p0), p1 + 2/3(q-p1), p1)
            val c1x = cx + (2f / 3f) * (pts[2] - cx)
            val c1y = cy + (2f / 3f) * (pts[3] - cy)
            val c2x = pts[4] + (2f / 3f) * (pts[2] - pts[4])
            val c2y = pts[5] + (2f / 3f) * (pts[3] - pts[5])
            sb.append("${fmt(c1x)} ${fmt(c1y)} ${fmt(c2x)} ${fmt(c2y)} ${fmt(pts[4])} ${fmt(pts[5])} c\n")
            cx = pts[4]; cy = pts[5]
          }
          android.graphics.PathIterator.VERB_CONIC -> {
            // Smooth rational conic fallback -> quadratic -> cubic
            val w = pts[6]
            val c1x = cx + (2f / 3f) * w * (pts[2] - cx) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            val c1y = cy + (2f / 3f) * w * (pts[3] - cy) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            val c2x = pts[4] + (2f / 3f) * w * (pts[2] - pts[4]) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            val c2y = pts[5] + (2f / 3f) * w * (pts[3] - pts[5]) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            sb.append("${fmt(c1x)} ${fmt(c1y)} ${fmt(c2x)} ${fmt(c2y)} ${fmt(pts[4])} ${fmt(pts[5])} c\n")
            cx = pts[4]; cy = pts[5]
          }
          android.graphics.PathIterator.VERB_CUBIC -> {
            sb.append("${fmt(pts[2])} ${fmt(pts[3])} ${fmt(pts[4])} ${fmt(pts[5])} ${fmt(pts[6])} ${fmt(pts[7])} c\n")
            cx = pts[6]; cy = pts[7]
          }
          android.graphics.PathIterator.VERB_CLOSE -> {
            sb.append("cp\n")
          }
        }
      }
      return
    }

    // API < 34 fallback: fine contour sampling + RDP collinearity simplification (razor-straight lines!)
    val pm = PathMeasure(path, false)
    val pos = FloatArray(2)
    do {
      val len = pm.length
      if (len > 0.1f) {
        val steps = (len / 0.8f).toInt().coerceIn(32, 800)
        val raw = ArrayList<FloatArray>(steps + 1)
        for (i in 0..steps) {
          val d = len * i / steps
          if (pm.getPosTan(d, pos, null)) {
            raw.add(floatArrayOf(pos[0], pos[1]))
          }
        }
        val simplified = simplifyRdp(raw, epsilon = 0.08f)
        if (simplified.size >= 2) {
          simplified.forEachIndexed { idx, p ->
            sb.append("${fmt(p[0])} ${fmt(p[1])} ${if (idx == 0) "m" else "l"}\n")
          }
          if (pm.isClosed) sb.append("cp\n")
        }
      }
    } while (pm.nextContour())
  }

  private fun androidPathToSvgPath(path: Path): String {
    val sb = StringBuilder()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      val it = path.pathIterator
      val pts = FloatArray(8)
      var cx = 0f
      var cy = 0f
      while (it.hasNext()) {
        when (it.next(pts, 0)) {
          android.graphics.PathIterator.VERB_MOVE -> {
            sb.append("M${fmt(pts[0])} ${fmt(pts[1])} ")
            cx = pts[0]; cy = pts[1]
          }
          android.graphics.PathIterator.VERB_LINE -> {
            sb.append("L${fmt(pts[2])} ${fmt(pts[3])} ")
            cx = pts[2]; cy = pts[3]
          }
          android.graphics.PathIterator.VERB_QUAD -> {
            sb.append("Q${fmt(pts[2])} ${fmt(pts[3])} ${fmt(pts[4])} ${fmt(pts[5])} ")
            cx = pts[4]; cy = pts[5]
          }
          android.graphics.PathIterator.VERB_CONIC -> {
            val w = pts[6]
            val c1x = cx + (2f / 3f) * w * (pts[2] - cx) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            val c1y = cy + (2f / 3f) * w * (pts[3] - cy) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            val c2x = pts[4] + (2f / 3f) * w * (pts[2] - pts[4]) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            val c2y = pts[5] + (2f / 3f) * w * (pts[3] - pts[5]) / (1f + w).coerceAtLeast(0.5f) * 1.5f
            sb.append("C${fmt(c1x)} ${fmt(c1y)} ${fmt(c2x)} ${fmt(c2y)} ${fmt(pts[4])} ${fmt(pts[5])} ")
            cx = pts[4]; cy = pts[5]
          }
          android.graphics.PathIterator.VERB_CUBIC -> {
            sb.append("C${fmt(pts[2])} ${fmt(pts[3])} ${fmt(pts[4])} ${fmt(pts[5])} ${fmt(pts[6])} ${fmt(pts[7])} ")
            cx = pts[6]; cy = pts[7]
          }
          android.graphics.PathIterator.VERB_CLOSE -> {
            sb.append("Z ")
          }
        }
      }
      return sb.toString().trim()
    }

    val pm = PathMeasure(path, false)
    val pos = FloatArray(2)
    do {
      val len = pm.length
      if (len > 0.1f) {
        val steps = (len / 0.8f).toInt().coerceIn(32, 800)
        val raw = ArrayList<FloatArray>(steps + 1)
        for (i in 0..steps) {
          val d = len * i / steps
          if (pm.getPosTan(d, pos, null)) {
            raw.add(floatArrayOf(pos[0], pos[1]))
          }
        }
        val simplified = simplifyRdp(raw, epsilon = 0.08f)
        if (simplified.size >= 2) {
          simplified.forEachIndexed { idx, p ->
            sb.append(if (idx == 0) "M${fmt(p[0])} ${fmt(p[1])}" else " L${fmt(p[0])} ${fmt(p[1])}")
          }
          if (pm.isClosed) sb.append(" Z ")
        }
      }
    } while (pm.nextContour())
    return sb.toString().trim()
  }

  /**
   * Iterative Ramer-Douglas-Peucker simplification so straight segments collapse cleanly
   * to exact corner points while keeping curves silky smooth (avoids crooked/wobbly edges).
   */
  private fun simplifyRdp(points: List<FloatArray>, epsilon: Float): List<FloatArray> {
    if (points.size <= 3) return points
    val keep = BooleanArray(points.size)
    keep[0] = true
    keep[points.lastIndex] = true
    val stack = ArrayDeque<Pair<Int, Int>>()
    stack.addLast(0 to points.lastIndex)
    val epsSq = epsilon * epsilon
    while (stack.isNotEmpty()) {
      val (start, end) = stack.removeLast()
      if (end - start <= 1) continue
      val a = points[start]
      val b = points[end]
      val dx = b[0] - a[0]
      val dy = b[1] - a[1]
      val lenSq = dx * dx + dy * dy
      var maxDistSq = 0f
      var splitIdx = start
      for (i in (start + 1) until end) {
        val p = points[i]
        val dSq =
          if (lenSq < 1e-6f) {
            val ex = p[0] - a[0]
            val ey = p[1] - a[1]
            ex * ex + ey * ey
          } else {
            val t = (((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / lenSq).coerceIn(0f, 1f)
            val px = a[0] + t * dx
            val py = a[1] + t * dy
            val ex = p[0] - px
            val ey = p[1] - py
            ex * ex + ey * ey
          }
        if (dSq > maxDistSq) {
          maxDistSq = dSq
          splitIdx = i
        }
      }
      if (maxDistSq > epsSq) {
        keep[splitIdx] = true
        stack.addLast(start to splitIdx)
        stack.addLast(splitIdx to end)
      }
    }
    val out = ArrayList<FloatArray>(points.size / 2 + 2)
    for (i in points.indices) {
      if (keep[i]) out.add(points[i])
    }
    return out
  }

  private fun buildSvgBezierPath(
    nodes: List<VectorAnchorNode>,
    isClosed: Boolean,
    w: Float,
    h: Float,
  ): String {
    if (nodes.isEmpty()) return ""
    val sb = StringBuilder()
    val first = nodes.first()
    sb.append("M${fmt(first.xFraction * w)} ${fmt(first.yFraction * h)}")
    val segCount = if (isClosed && nodes.size >= 2) nodes.size else nodes.size - 1
    for (i in 0 until segCount) {
      val p0 = nodes[i]
      val p1 = nodes[(i + 1) % nodes.size]
      val x1 = p1.xFraction * w
      val y1 = p1.yFraction * h
      val hasHandles =
        p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (hasHandles) {
        sb.append(
          " C${fmt((p0.xFraction + p0.handleOutDx) * w)} ${fmt((p0.yFraction + p0.handleOutDy) * h)}, " +
            "${fmt((p1.xFraction + p1.handleInDx) * w)} ${fmt((p1.yFraction + p1.handleInDy) * h)}, ${fmt(x1)} ${fmt(y1)}"
        )
      } else {
        sb.append(" L${fmt(x1)} ${fmt(y1)}")
      }
    }
    if (isClosed && nodes.size >= 3) sb.append(" Z")
    return sb.toString()
  }
}

internal fun ElementBlendMode.toCssMixBlendMode(): String =
  when (this) {
    ElementBlendMode.NORMAL -> "normal"
    ElementBlendMode.DARKEN -> "darken"
    ElementBlendMode.MULTIPLY -> "multiply"
    ElementBlendMode.COLOR_BURN -> "color-burn"
    ElementBlendMode.LINEAR_BURN -> "color-burn"
    ElementBlendMode.DARKER_COLOR -> "darken"
    ElementBlendMode.LIGHTEN -> "lighten"
    ElementBlendMode.SCREEN -> "screen"
    ElementBlendMode.COLOR_DODGE -> "color-dodge"
    ElementBlendMode.LINEAR_DODGE -> "plus-lighter"
    ElementBlendMode.LIGHTER_COLOR -> "lighten"
    ElementBlendMode.OVERLAY -> "overlay"
    ElementBlendMode.SOFT_LIGHT -> "soft-light"
    ElementBlendMode.HARD_LIGHT -> "hard-light"
    ElementBlendMode.VIVID_LIGHT -> "hard-light"
    ElementBlendMode.LINEAR_LIGHT -> "hard-light"
    ElementBlendMode.PIN_LIGHT -> "hard-light"
    ElementBlendMode.HARD_MIX -> "hard-light"
    ElementBlendMode.DIFFERENCE -> "difference"
    ElementBlendMode.EXCLUSION -> "exclusion"
    ElementBlendMode.SUBTRACT -> "difference"
    ElementBlendMode.DIVIDE -> "color-dodge"
    ElementBlendMode.HUE -> "hue"
    ElementBlendMode.SATURATION -> "saturation"
    ElementBlendMode.COLOR -> "color"
    ElementBlendMode.LUMINOSITY -> "luminosity"
  }
