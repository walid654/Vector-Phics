package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import com.example.image.AppBitmapCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrushKind
import com.example.model.CanvasElement
import com.example.model.CanvasTextAlign
import com.example.model.DesignPage
import com.example.model.DrawStrokeElement
import com.example.model.ElementBlendMode
import com.example.model.ElementEffect
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.StudioFonts
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

fun ElementBlendMode.toComposeBlendMode(): BlendMode =
  when (this) {
    ElementBlendMode.NORMAL -> BlendMode.SrcOver
    ElementBlendMode.DARKEN -> BlendMode.Darken
    ElementBlendMode.MULTIPLY -> BlendMode.Multiply
    ElementBlendMode.COLOR_BURN -> BlendMode.ColorBurn
    ElementBlendMode.LIGHTEN -> BlendMode.Lighten
    ElementBlendMode.SCREEN -> BlendMode.Screen
    ElementBlendMode.COLOR_DODGE -> BlendMode.ColorDodge
    ElementBlendMode.OVERLAY -> BlendMode.Overlay
    ElementBlendMode.SOFT_LIGHT -> BlendMode.Softlight
    ElementBlendMode.HARD_LIGHT -> BlendMode.Hardlight
    ElementBlendMode.DIFFERENCE -> BlendMode.Difference
    ElementBlendMode.EXCLUSION -> BlendMode.Exclusion
    ElementBlendMode.HUE -> BlendMode.Hue
    ElementBlendMode.SATURATION -> BlendMode.Saturation
    ElementBlendMode.COLOR -> BlendMode.Color
    ElementBlendMode.LUMINOSITY -> BlendMode.Luminosity
  }

@Composable
fun ArtboardPreview(
  page: DesignPage,
  artboardWidthPx: Int,
  artboardHeightPx: Int,
  modifier: Modifier = Modifier,
  imageMaxDim: Int = 384,
) {
  val needsOffscreenCompositing =
    remember(page.elements) {
      page.elements.any { it.isVisible && it.blendMode != ElementBlendMode.NORMAL }
    }
  val layerModifier =
    if (needsOffscreenCompositing) {
      modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    } else {
      modifier
    }

  BoxWithConstraints(
    modifier =
      layerModifier
        .background(parseHexColor(page.backgroundColorHex, Color.White))
        .clipToBounds()
  ) {
    val density = LocalDensity.current
    val availW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
    val availH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
    val scale = min(availW / artboardWidthPx.toFloat(), availH / artboardHeightPx.toFloat())

    ArtboardElementsLayer(
      elements = page.elements,
      scale = scale,
      imageMaxDim = imageMaxDim,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
fun rememberDecodedImageBitmap(path: String?, maxDim: Int = 1800): ImageBitmap? {
  val cachedHint = remember(path, maxDim) { AppBitmapCache.peekCached(path, maxDim) }
  val decoded by
    produceState(initialValue = cachedHint, path, maxDim) {
      value =
        if (path.isNullOrBlank()) null
        else withContext(Dispatchers.IO) { AppBitmapCache.decodeOrGet(path, maxDim) }
    }
  return decoded
}

@Composable
fun ArtboardElementsLayer(
  elements: List<CanvasElement>,
  scale: Float,
  modifier: Modifier = Modifier,
  imageMaxDim: Int = 1800,
) {
  val density = LocalDensity.current
  val visibleElements = remember(elements) { elements.filter { it.isVisible } }
  Box(modifier = modifier.testTag("artboard_elements_layer")) {
    visibleElements.forEach { element ->
      val offX = (element.x * scale).roundToInt()
      val offY = (element.y * scale).roundToInt()
      val rightPx = ((element.x + element.width) * scale).roundToInt()
      val bottomPx = ((element.y + element.height) * scale).roundToInt()
      val elW = with(density) { (rightPx - offX).coerceAtLeast(1).toDp() }
      val elH = with(density) { (bottomPx - offY).coerceAtLeast(1).toDp() }

      val blendMod =
        if (element.blendMode == ElementBlendMode.NORMAL) {
          Modifier
        } else {
          val composeBlend = element.blendMode.toComposeBlendMode()
          Modifier.drawWithContent {
            val layerPaint = Paint().apply { blendMode = composeBlend }
            drawIntoCanvas { canvas ->
              canvas.saveLayer(Rect(Offset.Zero, size), layerPaint)
              drawContent()
              canvas.restore()
            }
          }
        }

      Box(
        modifier =
          Modifier.offset { IntOffset(offX, offY) }
            .wrapContentSize(align = Alignment.TopStart, unbounded = true)
            .size(width = elW, height = elH)
            .graphicsLayer {
              rotationZ = element.rotationDeg
              scaleX = if (element.flipX) -1f else 1f
              scaleY = if (element.flipY) -1f else 1f
            }
            .then(blendMod)
            .alpha(element.opacity)
            .testTag("artboard_element_${element.id}")
      ) {
        when (element) {
          is ShapeElement -> {
            val frameImg =
              if (element.isFrame) rememberDecodedImageBitmap(element.frameImagePath, maxDim = imageMaxDim)
              else null
            Box(
              modifier = Modifier.fillMaxSize().testTag("artboard_shape_${element.id}"),
              contentAlignment = Alignment.Center,
            ) {
              if (element.isFrame && frameImg != null) {
                val clipShape = remember(element.shapeKind, element.cornerRadiusDp, element.sides, scale) {
                  VectorClipShape(element, scale)
                }
                Image(
                  bitmap = frameImg,
                  contentDescription = element.altText.ifBlank { element.name },
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize().clip(clipShape),
                )
              } else {
                Spacer(
                  modifier =
                    Modifier.fillMaxSize().drawWithCache {
                      val w = size.width
                      val h = size.height
                      val fillColor =
                        if (element.isFrame) Color(0xFFDBEAFE)
                        else parseHexColor(element.fillColorHex, Color(0xFFCBD5E1))
                      val gradColors =
                        if (element.isFrame) listOf(Color(0xFFDBEAFE), Color(0xFF93C5FD))
                        else resolveGradientColors(element.fillColorHex, element.gradientHexEnd, element.gradientStopsHex, fillColor)
                      val fillBrush =
                        gradColors?.let { buildElementGradientBrush(it, element.gradientAngleDeg, element.isRadialGradient, w, h) }
                      val strokeColor = parseHexColor(element.strokeColorHex, Color(0xFF0F172A))
                      val strokePx = element.strokeWidthDp * 2f * scale
                      val hasStroke = element.strokeWidthDp > 0f
                      val effectiveStrokeStyle =
                        when (element.shapeKind) {
                          ShapeKind.DASHED_LINE -> StrokeStyle.DASHED
                          ShapeKind.DOTTED_LINE -> StrokeStyle.DOTTED
                          else -> element.strokeStyle
                        }
                      val pathEffect =
                        when (effectiveStrokeStyle) {
                          StrokeStyle.SOLID -> null
                          StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(18f * scale.coerceAtLeast(0.4f), 12f * scale.coerceAtLeast(0.4f)))
                          StrokeStyle.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(4f * scale.coerceAtLeast(0.4f), 10f * scale.coerceAtLeast(0.4f)))
                        }
                      val strokeStyle = Stroke(width = strokePx, pathEffect = pathEffect)
                      val builtPath =
                        buildComposeShapePath(
                          kind = element.shapeKind,
                          w = w,
                          h = h,
                          cornerRadiusDp = element.cornerRadiusDp,
                          sides = element.sides,
                          scale = scale,
                        )
                      val glowStroke =
                        if (element.effect == ElementEffect.GLOW) Stroke(width = (14f * scale).coerceAtLeast(4f))
                        else null
                      val lineStroke =
                        if (builtPath == null) (element.strokeWidthDp.coerceAtLeast(4f)) * 2f * scale
                        else 0f
                      val hillPath =
                        if (element.isFrame && element.frameImagePath.isNullOrBlank()) {
                          Path().apply {
                            moveTo(w * 0.12f, h * 0.78f)
                            lineTo(w * 0.38f, h * 0.48f)
                            lineTo(w * 0.56f, h * 0.68f)
                            lineTo(w * 0.72f, h * 0.52f)
                            lineTo(w * 0.88f, h * 0.78f)
                            close()
                          }
                        } else null

                      onDrawBehind {
                        if (builtPath == null) {
                          drawLine(
                            color = fillColor,
                            start = Offset(0f, h / 2f),
                            end = Offset(w, h / 2f),
                            strokeWidth = lineStroke,
                            cap = StrokeCap.Round,
                            pathEffect = pathEffect,
                          )
                          return@onDrawBehind
                        }

                        when (element.effect) {
                          ElementEffect.DROP_SHADOW ->
                            translate(left = 8f * scale, top = 10f * scale) {
                              drawPath(path = builtPath, color = Color.Black.copy(alpha = 0.22f))
                            }
                          ElementEffect.GLOW ->
                            glowStroke?.let {
                              drawPath(
                                path = builtPath,
                                color = fillColor.copy(alpha = 0.28f),
                                style = it,
                              )
                            }
                          ElementEffect.ECHO ->
                            translate(left = 14f * scale, top = 14f * scale) {
                              drawPath(path = builtPath, color = fillColor.copy(alpha = 0.35f))
                            }
                          else -> Unit
                        }

                        if (fillBrush != null) {
                          drawPath(path = builtPath, brush = fillBrush)
                        } else {
                          drawPath(path = builtPath, color = fillColor)
                        }
                        if (hasStroke) {
                          drawPath(path = builtPath, color = strokeColor, style = strokeStyle)
                        }
                        if (hillPath != null) {
                          drawPath(path = hillPath, color = Color(0xFF4ADE80).copy(alpha = 0.85f))
                          drawCircle(
                            color = Color(0xFFFBBF24),
                            radius = min(w, h) * 0.09f,
                            center = Offset(w * 0.72f, h * 0.30f),
                          )
                        }
                      }
                    }
                )
              }

              if (element.labelText.isNotBlank()) {
                val fontOpt = remember { StudioFonts.find("plus_jakarta_sans") }
                Text(
                  text = element.labelText,
                  color = parseHexColor(element.labelColorHex, Color(0xFF0F172A)),
                  fontFamily = fontOpt.fontFamily,
                  fontSize = with(density) { (element.labelFontSizeSp * scale).toSp() },
                  fontWeight = FontWeight.SemiBold,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding((10f * scale).coerceAtLeast(2f).dp),
                )
              }
            }
          }
          is ImageElement -> {
            val img = rememberDecodedImageBitmap(element.localFilePath, maxDim = imageMaxDim)
            val corner = (element.cornerRadiusDp * scale).dp
            val imgShape = remember(corner) { RoundedCornerShape(corner) }
            val borderMod =
              if (element.borderWidthDp > 0f) {
                Modifier.border(
                  width = (element.borderWidthDp * scale).coerceAtLeast(1f).dp,
                  color = parseHexColor(element.borderColorHex, Color(0xFF0F172A)),
                  shape = imgShape,
                )
              } else Modifier

            if (img != null) {
              Image(
                bitmap = img,
                contentDescription = element.altText.ifBlank { element.name },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(imgShape).then(borderMod),
              )
            } else {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .clip(imgShape)
                    .background(Color(0xFFE2E8F0))
                    .then(borderMod),
                contentAlignment = Alignment.Center,
              ) {
                Text("Image", color = Color(0xFF64748B), fontSize = 12.sp)
              }
            }
          }
          is DrawStrokeElement -> {
            Spacer(
              modifier =
                Modifier.fillMaxSize().drawWithCache {
                  val w = size.width
                  val h = size.height
                  val baseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                  val color =
                    if (element.brushKind == BrushKind.HIGHLIGHTER) baseColor.copy(alpha = 0.42f) else baseColor
                  val widthMultiplier =
                    when (element.brushKind) {
                      BrushKind.PEN -> 1f
                      BrushKind.MARKER -> 1.8f
                      BrushKind.HIGHLIGHTER -> 3.0f
                    }
                  val strokeWidth = (element.strokeWidthPx * widthMultiplier * scale).coerceAtLeast(1.5f)
                  val cap = if (element.brushKind == BrushKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round
                  val strokeStyle = Stroke(width = strokeWidth, cap = cap, join = StrokeJoin.Round)
                  val cachedPath =
                    if (element.points.size > 1) {
                      Path().apply {
                        val first = element.points.first()
                        moveTo(first.xFraction * w, first.yFraction * h)
                        for (i in 1 until element.points.size) {
                          val prev = element.points[i - 1]
                          val curr = element.points[i]
                          val px = prev.xFraction * w
                          val py = prev.yFraction * h
                          val cx = curr.xFraction * w
                          val cy = curr.yFraction * h
                          quadraticTo(px, py, (px + cx) / 2f, (py + cy) / 2f)
                        }
                        val last = element.points.last()
                        lineTo(last.xFraction * w, last.yFraction * h)
                      }
                    } else null

                  onDrawBehind {
                    if (element.points.isEmpty()) return@onDrawBehind
                    if (element.points.size == 1) {
                      val p = element.points.first()
                      drawCircle(color = color, radius = strokeWidth / 2f, center = Offset(p.xFraction * w, p.yFraction * h))
                    } else if (cachedPath != null) {
                      drawPath(path = cachedPath, color = color, style = strokeStyle)
                    }
                  }
                }
            )
          }
          is TableElement -> {
            RenderTableElement(table = element, scale = scale)
          }
          is VectorPathElement -> {
            Spacer(
              modifier =
                Modifier.fillMaxSize().drawWithCache {
                  val w = size.width
                  val h = size.height
                  val compoundD = element.compoundSvgPath
                  val path =
                    if (!compoundD.isNullOrBlank()) {
                      VectorIconPathCache.transformedComposePathFor(
                        d = compoundD,
                        effScaleX = w / 1000f,
                        effScaleY = h / 1000f,
                        offX = 0f,
                        offY = 0f,
                        evenOdd = true,
                      )
                    } else {
                      buildComposeVectorPath(element.nodes, element.isClosed, w, h)
                    }
                  val fillColor = element.fillColorHex?.let { parseHexColor(it, Color(0xFF4F46E5)) }
                  val gradColors =
                    if (fillColor != null && element.fillColorHex != null) {
                      resolveGradientColors(element.fillColorHex, element.gradientHexEnd, element.gradientStopsHex, fillColor)
                    } else null
                  val fillBrush =
                    gradColors?.let { buildElementGradientBrush(it, element.gradientAngleDeg, element.isRadialGradient, w, h) }
                  val strokeColor = parseHexColor(element.strokeColorHex, Color(0xFF0F172A))
                  val strokePx = (element.strokeWidthDp * 2f * scale).coerceAtLeast(if (fillColor == null) 2f else 0f)
                  val pathEffect =
                    when (element.strokeStyle) {
                      StrokeStyle.SOLID -> null
                      StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(18f * scale.coerceAtLeast(0.4f), 12f * scale.coerceAtLeast(0.4f)))
                      StrokeStyle.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(4f * scale.coerceAtLeast(0.4f), 10f * scale.coerceAtLeast(0.4f)))
                    }
                  val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = pathEffect)
                  val glowStroke =
                    if (element.effect == ElementEffect.GLOW) {
                      Stroke(width = (strokePx + 12f * scale).coerceAtLeast(4f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    } else null

                  onDrawBehind {
                    if (element.nodes.isEmpty() && compoundD.isNullOrBlank()) return@onDrawBehind
                    when (element.effect) {
                      ElementEffect.DROP_SHADOW ->
                        translate(left = 8f * scale, top = 10f * scale) {
                          if (fillColor != null && element.isClosed) drawPath(path = path, color = Color.Black.copy(alpha = 0.22f))
                          else drawPath(path = path, color = Color.Black.copy(alpha = 0.22f), style = strokeStyle)
                        }
                      ElementEffect.GLOW ->
                        glowStroke?.let {
                          drawPath(
                            path = path,
                            color = (fillColor ?: strokeColor).copy(alpha = 0.30f),
                            style = it,
                          )
                        }
                      ElementEffect.ECHO ->
                        translate(left = 14f * scale, top = 14f * scale) {
                          if (fillColor != null && element.isClosed) drawPath(path = path, color = fillColor.copy(alpha = 0.35f))
                          else drawPath(path = path, color = strokeColor.copy(alpha = 0.35f), style = strokeStyle)
                        }
                      else -> Unit
                    }
                    if (fillColor != null && element.isClosed) {
                      if (fillBrush != null) drawPath(path = path, brush = fillBrush)
                      else drawPath(path = path, color = fillColor)
                    }
                    if (element.strokeWidthDp > 0f || !element.isClosed || fillColor == null) {
                      drawPath(path = path, color = strokeColor, style = strokeStyle)
                    }
                  }
                }
            )
          }
          is VectorIconElement -> {
            Canvas(modifier = Modifier.fillMaxSize().testTag("artboard_vector_icon_${element.id}")) {
              drawVectorIconElement(element = element, scale = scale)
            }
          }
          is TextElement -> {
            val boxAlignment =
              when (element.textAlign) {
                CanvasTextAlign.LEFT -> Alignment.TopStart
                CanvasTextAlign.CENTER -> Alignment.TopCenter
                CanvasTextAlign.RIGHT -> Alignment.TopEnd
              }
            val boxW = (rightPx - offX).toFloat().coerceAtLeast(16f)
            val boxH = (bottomPx - offY).toFloat().coerceAtLeast(16f)
            val (styled, outlineStyle) =
              remember(element, scale, density, boxW, boxH) {
                val fontOpt = StudioFonts.find(element.fontFamilyKey)
                val fontSizeSp = with(density) { (element.fontSizeSp * scale).toSp() }
                val lineHeightSp =
                  with(density) { (element.fontSizeSp * element.lineHeightMultiplier * scale).toSp() }
                val letterSpacingSp =
                  with(density) { (element.fontSizeSp * element.letterSpacingEm * scale).toSp() }
                val textDecoration =
                  when {
                    element.isUnderline && element.isStrikethrough ->
                      TextDecoration.combine(
                        listOf(TextDecoration.Underline, TextDecoration.LineThrough)
                      )
                    element.isUnderline -> TextDecoration.Underline
                    element.isStrikethrough -> TextDecoration.LineThrough
                    else -> TextDecoration.None
                  }
                val align =
                  when (element.textAlign) {
                    CanvasTextAlign.LEFT -> TextAlign.Start
                    CanvasTextAlign.CENTER -> TextAlign.Center
                    CanvasTextAlign.RIGHT -> TextAlign.End
                  }
                val baseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                val gradColors =
                  resolveGradientColors(
                    baseHex = element.colorHex,
                    endHex = element.gradientHexEnd,
                    stopsHex = element.gradientStopsHex,
                    fallback = baseColor,
                  )
                val shadow =
                  when (element.effect) {
                    ElementEffect.DROP_SHADOW ->
                      Shadow(
                        color = Color.Black.copy(alpha = 0.34f),
                        offset = Offset(4f * scale, 6f * scale),
                        blurRadius = 10f * scale,
                      )
                    ElementEffect.GLOW ->
                      Shadow(
                        color = baseColor.copy(alpha = 0.65f),
                        offset = Offset.Zero,
                        blurRadius = 18f * scale,
                      )
                    ElementEffect.ECHO ->
                      Shadow(
                        color = baseColor.copy(alpha = 0.38f),
                        offset = Offset(7f * scale, 7f * scale),
                        blurRadius = 0f,
                      )
                    else -> null
                  }
                val baseStyle =
                  TextStyle(
                    fontFamily = fontOpt.fontFamily,
                    fontSize = fontSizeSp,
                    lineHeight = lineHeightSp,
                    letterSpacing = letterSpacingSp,
                    fontWeight = if (element.isBold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (element.isItalic) FontStyle.Italic else FontStyle.Normal,
                    textDecoration = textDecoration,
                    textAlign = align,
                    shadow = shadow,
                  )
                val fillStyle =
                  when {
                    element.effect == ElementEffect.HOLLOW ->
                      baseStyle.copy(
                        color = baseColor,
                        drawStyle = Stroke(width = (2.2f * scale).coerceAtLeast(1f)),
                      )
                    gradColors != null ->
                      baseStyle.copy(
                        brush =
                          buildElementGradientBrush(
                            colors = gradColors,
                            angleDeg = element.gradientAngleDeg,
                            isRadial = element.isRadialGradient,
                            w = boxW,
                            h = boxH,
                          )
                      )
                    else -> baseStyle.copy(color = baseColor)
                  }
                val strokeStyle =
                  if (!element.strokeColorHex.isNullOrBlank() && element.strokeWidthDp > 0f && element.effect != ElementEffect.HOLLOW) {
                    baseStyle.copy(
                      color = parseHexColor(element.strokeColorHex, Color(0xFF0F172A)),
                      shadow = null,
                      drawStyle =
                        Stroke(
                          width = (element.strokeWidthDp * 2.4f * scale).coerceAtLeast(1.5f),
                          join = StrokeJoin.Round,
                        ),
                    )
                  } else null
                fillStyle to strokeStyle
              }
            val displayText = remember(element.text, element.isUppercase, element.isBulletList, element.isNumberedList) {
              element.formattedDisplayText()
            }
            val bgColor =
              remember(element.backgroundColorHex) {
                element.backgroundColorHex?.let { parseHexColor(it, Color.Transparent) }
              }
            val bgCorner = (element.backgroundCornerRadiusDp * scale).coerceAtLeast(0f).dp
            val bgModifier =
              if (bgColor != null) {
                Modifier
                  .background(bgColor, RoundedCornerShape(bgCorner))
                  .padding(horizontal = (12f * scale).coerceAtLeast(2f).dp, vertical = (6f * scale).coerceAtLeast(1f).dp)
              } else {
                Modifier
              }

            Box(modifier = Modifier.fillMaxSize().then(bgModifier), contentAlignment = boxAlignment) {
              if (outlineStyle != null) {
                Text(
                  text = displayText,
                  style = outlineStyle,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Text(
                text = displayText,
                style = styled,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }
    }
  }
}

private class VectorClipShape(
  private val shape: ShapeElement,
  private val scale: Float,
) : Shape {
  override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
    val path =
      buildComposeShapePath(
        kind = shape.shapeKind,
        w = size.width,
        h = size.height,
        cornerRadiusDp = shape.cornerRadiusDp,
        sides = shape.sides,
        scale = scale,
      ) ?: Path().apply { addRect(Rect(0f, 0f, size.width, size.height)) }
    return Outline.Generic(path)
  }
}

@Composable
private fun RenderTableElement(table: TableElement, scale: Float) {
  val fillColor = parseHexColor(table.fillColorHex, Color.White)
  val borderColor = parseHexColor(table.borderColorHex, Color(0xFF0F172A))
  val textColor = parseHexColor(table.textColorHex, Color(0xFF0F172A))
  val strokePx = (table.borderWidthDp * 2f * scale).coerceAtLeast(1f)

  Box(modifier = Modifier.fillMaxSize().background(fillColor)) {
    Column(modifier = Modifier.fillMaxSize()) {
      for (r in 0 until table.rows) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
          for (c in 0 until table.columns) {
            Box(
              modifier = Modifier.weight(1f).fillMaxHeight().padding(2.dp),
              contentAlignment = Alignment.Center,
            ) {
              val value = table.cellAt(r, c)
              if (value.isNotEmpty()) {
                Text(
                  text = value,
                  color = textColor,
                  fontSize = (24f * scale).coerceIn(6f, 36f).sp,
                  textAlign = TextAlign.Center,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    Spacer(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          val w = size.width
          val h = size.height
          val borderStroke = Stroke(width = strokePx)
          onDrawBehind {
            drawRect(
              color = borderColor,
              topLeft = Offset.Zero,
              size = Size(w, h),
              style = borderStroke,
            )
            for (r in 1 until table.rows) {
              val y = h * r / table.rows.toFloat()
              drawLine(borderColor, Offset(0f, y), Offset(w, y), strokeWidth = strokePx)
            }
            for (c in 1 until table.columns) {
              val x = w * c / table.columns.toFloat()
              drawLine(borderColor, Offset(x, 0f), Offset(x, h), strokeWidth = strokePx)
            }
          }
        }
    )
  }
}

fun DrawScope.drawFreehandStroke(stroke: DrawStrokeElement, scale: Float) {
  if (stroke.points.isEmpty()) return
  val w = size.width
  val h = size.height
  val baseColor = parseHexColor(stroke.colorHex, Color(0xFF0F172A))
  val color =
    if (stroke.brushKind == BrushKind.HIGHLIGHTER) baseColor.copy(alpha = 0.42f) else baseColor
  val widthMultiplier =
    when (stroke.brushKind) {
      BrushKind.PEN -> 1f
      BrushKind.MARKER -> 1.8f
      BrushKind.HIGHLIGHTER -> 3.0f
    }
  val strokeWidth = (stroke.strokeWidthPx * widthMultiplier * scale).coerceAtLeast(1.5f)
  val cap = if (stroke.brushKind == BrushKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round

  if (stroke.points.size == 1) {
    val p = stroke.points.first()
    drawCircle(color = color, radius = strokeWidth / 2f, center = Offset(p.xFraction * w, p.yFraction * h))
    return
  }

  val path = Path()
  val first = stroke.points.first()
  path.moveTo(first.xFraction * w, first.yFraction * h)
  for (i in 1 until stroke.points.size) {
    val prev = stroke.points[i - 1]
    val curr = stroke.points[i]
    val px = prev.xFraction * w
    val py = prev.yFraction * h
    val cx = curr.xFraction * w
    val cy = curr.yFraction * h
    path.quadraticTo(px, py, (px + cx) / 2f, (py + cy) / 2f)
  }
  val last = stroke.points.last()
  path.lineTo(last.xFraction * w, last.yFraction * h)

  drawPath(
    path = path,
    color = color,
    style = Stroke(width = strokeWidth, cap = cap, join = StrokeJoin.Round),
  )
}

fun buildComposeShapePath(
  kind: ShapeKind,
  w: Float,
  h: Float,
  cornerRadiusDp: Float,
  sides: Int,
  scale: Float,
): Path? {
  return when (kind) {
    ShapeKind.LINE,
    ShapeKind.DASHED_LINE,
    ShapeKind.DOTTED_LINE -> null

    ShapeKind.RECTANGLE -> Path().apply {
      val r = (cornerRadiusDp * 2f * scale).coerceAtMost(min(w, h) / 2f)
      addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(r, r)))
    }
    ShapeKind.ROUNDED_RECT -> Path().apply {
      val r = max(min(w, h) * 0.22f, cornerRadiusDp * 2f * scale).coerceAtMost(min(w, h) / 2f)
      addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(r, r)))
    }
    ShapeKind.PILL -> Path().apply {
      val r = min(w, h) / 2f
      addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(r, r)))
    }
    ShapeKind.CIRCLE -> Path().apply {
      val d = min(w, h)
      val ox = (w - d) / 2f
      val oy = (h - d) / 2f
      addOval(Rect(ox, oy, ox + d, oy + d))
    }
    ShapeKind.OVAL -> Path().apply { addOval(Rect(0f, 0f, w, h)) }
    ShapeKind.TRIANGLE -> Path().apply {
      moveTo(w / 2f, 0f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
    ShapeKind.DIAMOND -> Path().apply {
      moveTo(w / 2f, 0f)
      lineTo(w, h / 2f)
      lineTo(w / 2f, h)
      lineTo(0f, h / 2f)
      close()
    }
    ShapeKind.PARALLELOGRAM -> Path().apply {
      moveTo(w * 0.18f, 0f)
      lineTo(w, 0f)
      lineTo(w * 0.82f, h)
      lineTo(0f, h)
      close()
    }
    ShapeKind.TRAPEZOID -> Path().apply {
      moveTo(w * 0.2f, 0f)
      lineTo(w * 0.8f, 0f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
    }
    ShapeKind.PENTAGON -> buildComposePolygonPath(w, h, 5)
    ShapeKind.HEXAGON -> buildComposePolygonPath(w, h, 6)
    ShapeKind.OCTAGON -> buildComposePolygonPath(w, h, 8)
    ShapeKind.POLYGON -> buildComposePolygonPath(w, h, sides.coerceIn(3, 12))
    ShapeKind.STAR -> buildComposeStarPath(w, h, sides.coerceIn(4, 12), 0.42f)
    ShapeKind.STAR_4 -> buildComposeStarPath(w, h, 4, 0.36f)
    ShapeKind.STAR_8 -> buildComposeStarPath(w, h, 8, 0.46f)
    ShapeKind.BURST -> buildComposeStarPath(w, h, 14, 0.68f)
    ShapeKind.HEART -> Path().apply {
      moveTo(w * 0.5f, h * 0.26f)
      cubicTo(w * 0.5f, h * 0.04f, w * 0.1f, h * 0.02f, w * 0.06f, h * 0.36f)
      cubicTo(w * 0.02f, h * 0.62f, w * 0.32f, h * 0.82f, w * 0.5f, h * 0.96f)
      cubicTo(w * 0.68f, h * 0.82f, w * 0.98f, h * 0.62f, w * 0.94f, h * 0.36f)
      cubicTo(w * 0.9f, h * 0.02f, w * 0.5f, h * 0.04f, w * 0.5f, h * 0.26f)
      close()
    }
    ShapeKind.CLOUD -> Path().apply {
      addOval(Rect(w * 0.05f, h * 0.42f, w * 0.46f, h * 0.86f))
      addOval(Rect(w * 0.22f, h * 0.16f, w * 0.68f, h * 0.68f))
      addOval(Rect(w * 0.52f, h * 0.32f, w * 0.95f, h * 0.84f))
      addRoundRect(RoundRect(w * 0.16f, h * 0.56f, w * 0.86f, h * 0.86f, CornerRadius(h * 0.15f, h * 0.15f)))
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
      val outer = Path().apply { addOval(Rect(0f, 0f, w, h)) }
      val inner = Path().apply { addOval(Rect(w * 0.28f, -h * 0.06f, w * 1.12f, h * 0.94f)) }
      Path().apply { op(outer, inner, PathOperation.Difference) }
    }
    ShapeKind.RING -> Path().apply {
      fillType = PathFillType.EvenOdd
      addOval(Rect(0f, 0f, w, h))
      addOval(Rect(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f))
    }
    ShapeKind.ARCH -> Path().apply {
      moveTo(0f, h)
      lineTo(0f, h * 0.45f)
      arcTo(Rect(0f, 0f, w, h * 0.9f), 180f, 180f, forceMoveTo = false)
      lineTo(w, h)
      close()
    }
    ShapeKind.SEMICIRCLE -> Path().apply {
      moveTo(0f, h)
      arcTo(Rect(0f, h * 0.08f, w, h * 1.92f), 180f, 180f, forceMoveTo = false)
      close()
    }
    ShapeKind.WAVE -> Path().apply {
      moveTo(0f, h * 0.45f)
      cubicTo(w * 0.28f, 0f, w * 0.65f, h * 0.85f, w, h * 0.35f)
      lineTo(w, h)
      lineTo(0f, h)
      close()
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
      val r = max(min(w, bodyH) * 0.16f, cornerRadiusDp * 2f * scale).coerceAtMost(min(w, bodyH) / 2f)
      addRoundRect(RoundRect(0f, 0f, w, bodyH, CornerRadius(r, r)))
      moveTo(w * 0.22f, bodyH - 1f)
      lineTo(w * 0.14f, h)
      lineTo(w * 0.38f, bodyH - 1f)
      close()
    }
  }
}

fun DrawScope.drawVectorShape(shape: ShapeElement, scale: Float) {
  val w = size.width
  val h = size.height
  val fillColor =
    if (shape.isFrame) Color(0xFFDBEAFE)
    else parseHexColor(shape.fillColorHex, Color(0xFFCBD5E1))
  val gradColors =
    if (shape.isFrame) listOf(Color(0xFFDBEAFE), Color(0xFF93C5FD))
    else resolveGradientColors(shape.fillColorHex, shape.gradientHexEnd, shape.gradientStopsHex, fillColor)
  val fillBrush =
    gradColors?.let { buildElementGradientBrush(it, shape.gradientAngleDeg, shape.isRadialGradient, w, h) }
  val strokeColor = parseHexColor(shape.strokeColorHex, Color(0xFF0F172A))
  val strokePx = shape.strokeWidthDp * 2f * scale
  val hasStroke = shape.strokeWidthDp > 0f
  val effectiveStrokeStyle =
    when (shape.shapeKind) {
      ShapeKind.DASHED_LINE -> StrokeStyle.DASHED
      ShapeKind.DOTTED_LINE -> StrokeStyle.DOTTED
      else -> shape.strokeStyle
    }
  val pathEffect =
    when (effectiveStrokeStyle) {
      StrokeStyle.SOLID -> null
      StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(18f * scale.coerceAtLeast(0.4f), 12f * scale.coerceAtLeast(0.4f)))
      StrokeStyle.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(4f * scale.coerceAtLeast(0.4f), 10f * scale.coerceAtLeast(0.4f)))
    }
  val strokeStyle = Stroke(width = strokePx, pathEffect = pathEffect)

  val builtPath =
    buildComposeShapePath(
      kind = shape.shapeKind,
      w = w,
      h = h,
      cornerRadiusDp = shape.cornerRadiusDp,
      sides = shape.sides,
      scale = scale,
    )

  if (builtPath == null) {
    val lineStroke = (shape.strokeWidthDp.coerceAtLeast(4f)) * 2f * scale
    drawLine(
      color = fillColor,
      start = Offset(0f, h / 2f),
      end = Offset(w, h / 2f),
      strokeWidth = lineStroke,
      cap = StrokeCap.Round,
      pathEffect = pathEffect,
    )
    return
  }

  when (shape.effect) {
    ElementEffect.DROP_SHADOW ->
      translate(left = 8f * scale, top = 10f * scale) {
        drawPath(path = builtPath, color = Color.Black.copy(alpha = 0.22f))
      }
    ElementEffect.GLOW ->
      drawPath(
        path = builtPath,
        color = fillColor.copy(alpha = 0.28f),
        style = Stroke(width = (14f * scale).coerceAtLeast(4f)),
      )
    ElementEffect.ECHO ->
      translate(left = 14f * scale, top = 14f * scale) {
        drawPath(path = builtPath, color = fillColor.copy(alpha = 0.35f))
      }
    else -> Unit
  }

  if (fillBrush != null) {
    drawPath(path = builtPath, brush = fillBrush)
  } else {
    drawPath(path = builtPath, color = fillColor)
  }
  if (hasStroke) {
    drawPath(path = builtPath, color = strokeColor, style = strokeStyle)
  }

  // Subtle Canva-style frame indicator hills + sun when Shape is converted to an empty Frame
  if (shape.isFrame && shape.frameImagePath.isNullOrBlank()) {
    val hillPath =
      Path().apply {
        moveTo(w * 0.12f, h * 0.78f)
        lineTo(w * 0.38f, h * 0.48f)
        lineTo(w * 0.56f, h * 0.68f)
        lineTo(w * 0.72f, h * 0.52f)
        lineTo(w * 0.88f, h * 0.78f)
        close()
      }
    drawPath(path = hillPath, color = Color(0xFF4ADE80).copy(alpha = 0.85f))
    drawCircle(
      color = Color(0xFFFBBF24),
      radius = min(w, h) * 0.09f,
      center = Offset(w * 0.72f, h * 0.30f),
    )
  }
}

private fun buildComposeStarPath(w: Float, h: Float, points: Int, innerRatio: Float = 0.42f): Path {
  val cx = w / 2f
  val cy = h / 2f
  val outerRx = w / 2f
  val outerRy = h / 2f
  val innerRx = outerRx * innerRatio
  val innerRy = outerRy * innerRatio
  return Path().apply {
    for (i in 0 until points * 2) {
      val angle = -PI / 2.0 + i * PI / points
      val rx = if (i % 2 == 0) outerRx else innerRx
      val ry = if (i % 2 == 0) outerRy else innerRy
      val px = cx + (rx * cos(angle)).toFloat()
      val py = cy + (ry * sin(angle)).toFloat()
      if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
  }
}

private fun buildComposePolygonPath(w: Float, h: Float, sides: Int): Path {
  val cx = w / 2f
  val cy = h / 2f
  val rx = w / 2f
  val ry = h / 2f
  return Path().apply {
    for (i in 0 until sides) {
      val angle = -PI / 2.0 + i * 2.0 * PI / sides
      val px = cx + (rx * cos(angle)).toFloat()
      val py = cy + (ry * sin(angle)).toFloat()
      if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
  }
}

private fun resolveGradientColors(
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

private fun buildElementGradientBrush(
  colors: List<Color>,
  angleDeg: Float,
  isRadial: Boolean,
  w: Float,
  h: Float,
): Brush {
  val safeColors = if (colors.size >= 2) colors else listOf(colors.firstOrNull() ?: Color.Black, colors.firstOrNull() ?: Color.Black)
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
  val halfSpanX = w / 2f
  val halfSpanY = h / 2f
  return Brush.linearGradient(
    colors = safeColors,
    start = Offset(cx - dx * halfSpanX, cy - dy * halfSpanY),
    end = Offset(cx + dx * halfSpanX, cy + dy * halfSpanY),
  )
}

fun buildComposeVectorPath(
  nodes: List<VectorAnchorNode>,
  isClosed: Boolean,
  w: Float,
  h: Float,
): Path {
  val path = Path()
  if (nodes.isEmpty()) return path
  val first = nodes.first()
  path.moveTo(first.xFraction * w, first.yFraction * h)
  val segCount = if (isClosed && nodes.size >= 2) nodes.size else nodes.size - 1
  for (i in 0 until segCount) {
    val p0 = nodes[i]
    val p1 = nodes[(i + 1) % nodes.size]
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
  if (isClosed && nodes.size >= 3) {
    path.close()
  }
  return path
}

fun DrawScope.drawVectorPath(pathEl: VectorPathElement, scale: Float) {
  val compoundD = pathEl.compoundSvgPath
  if (pathEl.nodes.isEmpty() && compoundD.isNullOrBlank()) return
  val w = size.width
  val h = size.height
  val path =
    if (!compoundD.isNullOrBlank()) {
      VectorIconPathCache.transformedComposePathFor(
        d = compoundD,
        effScaleX = w / 1000f,
        effScaleY = h / 1000f,
        offX = 0f,
        offY = 0f,
        evenOdd = true,
      )
    } else {
      buildComposeVectorPath(pathEl.nodes, pathEl.isClosed, w, h)
    }

  val fillColor = pathEl.fillColorHex?.let { parseHexColor(it, Color(0xFF4F46E5)) }
  val gradColors =
    if (fillColor != null && pathEl.fillColorHex != null) {
      resolveGradientColors(pathEl.fillColorHex, pathEl.gradientHexEnd, pathEl.gradientStopsHex, fillColor)
    } else null
  val fillBrush =
    if (gradColors != null) {
      buildElementGradientBrush(gradColors, pathEl.gradientAngleDeg, pathEl.isRadialGradient, w, h)
    } else null

  val strokeColor = parseHexColor(pathEl.strokeColorHex, Color(0xFF0F172A))
  val strokePx = (pathEl.strokeWidthDp * 2f * scale).coerceAtLeast(if (fillColor == null) 2f else 0f)
  val pathEffect =
    when (pathEl.strokeStyle) {
      StrokeStyle.SOLID -> null
      StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(18f * scale.coerceAtLeast(0.4f), 12f * scale.coerceAtLeast(0.4f)))
      StrokeStyle.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(4f * scale.coerceAtLeast(0.4f), 10f * scale.coerceAtLeast(0.4f)))
    }
  val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = pathEffect)

  when (pathEl.effect) {
    ElementEffect.DROP_SHADOW ->
      translate(left = 8f * scale, top = 10f * scale) {
        if (fillColor != null && pathEl.isClosed) drawPath(path = path, color = Color.Black.copy(alpha = 0.22f))
        else drawPath(path = path, color = Color.Black.copy(alpha = 0.22f), style = strokeStyle)
      }
    ElementEffect.GLOW ->
      drawPath(
        path = path,
        color = (fillColor ?: strokeColor).copy(alpha = 0.30f),
        style = Stroke(width = (strokePx + 12f * scale).coerceAtLeast(4f), cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    ElementEffect.ECHO ->
      translate(left = 14f * scale, top = 14f * scale) {
        if (fillColor != null && pathEl.isClosed) drawPath(path = path, color = fillColor.copy(alpha = 0.35f))
        else drawPath(path = path, color = strokeColor.copy(alpha = 0.35f), style = strokeStyle)
      }
    else -> Unit
  }

  if (fillColor != null && pathEl.isClosed) {
    if (fillBrush != null) drawPath(path = path, brush = fillBrush)
    else drawPath(path = path, color = fillColor)
  }
  if (pathEl.strokeWidthDp > 0f || !pathEl.isClosed || fillColor == null) {
    drawPath(path = path, color = strokeColor, style = strokeStyle)
  }
}
