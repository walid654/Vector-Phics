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
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import com.example.image.AppBitmapCache
import androidx.compose.runtime.key
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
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
import com.example.model.GradientHelper
import com.example.model.GradientPoint
import com.example.model.GradientStop
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.StudioFonts
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.TextPositionMode
import com.example.model.TextVerticalAnchor
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import com.example.model.ShapeGeometry
import com.example.model.TightShapeGeometry
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.VariableWidthHelper
import com.example.model.parseHexColor
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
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
    ElementBlendMode.LINEAR_BURN -> BlendMode.ColorBurn
    ElementBlendMode.DARKER_COLOR -> BlendMode.Darken
    ElementBlendMode.LIGHTEN -> BlendMode.Lighten
    ElementBlendMode.SCREEN -> BlendMode.Screen
    ElementBlendMode.COLOR_DODGE -> BlendMode.ColorDodge
    ElementBlendMode.LINEAR_DODGE -> BlendMode.Plus
    ElementBlendMode.LIGHTER_COLOR -> BlendMode.Lighten
    ElementBlendMode.OVERLAY -> BlendMode.Overlay
    ElementBlendMode.SOFT_LIGHT -> BlendMode.Softlight
    ElementBlendMode.HARD_LIGHT -> BlendMode.Hardlight
    ElementBlendMode.VIVID_LIGHT -> BlendMode.Hardlight
    ElementBlendMode.LINEAR_LIGHT -> BlendMode.Hardlight
    ElementBlendMode.PIN_LIGHT -> BlendMode.Hardlight
    ElementBlendMode.HARD_MIX -> BlendMode.Hardlight
    ElementBlendMode.DIFFERENCE -> BlendMode.Difference
    ElementBlendMode.EXCLUSION -> BlendMode.Exclusion
    ElementBlendMode.SUBTRACT -> BlendMode.Difference
    ElementBlendMode.DIVIDE -> BlendMode.ColorDodge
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
  isInteracting: Boolean = false,
  hiddenElementId: String? = null,
) {
  val density = LocalDensity.current
  val visibleElements =
    remember(elements, hiddenElementId) {
      elements.filter { it.isVisible && it.id != hiddenElementId }
    }
  Box(modifier = modifier.testTag("artboard_elements_layer")) {
    visibleElements.forEach { element ->
      key(element.id) {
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
              alpha = element.opacity
            }
            .then(blendMod)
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
                      val builtAndroidPath =
                        ShapeGeometry.buildAndroidPath(
                          kind = element.shapeKind,
                          w = w,
                          h = h,
                          cornerRadiusDp = element.cornerRadiusDp,
                          sides = element.sides,
                          scale = scale,
                        )
                      val builtComposePath =
                        buildComposeShapePath(
                          kind = element.shapeKind,
                          w = w,
                          h = h,
                          cornerRadiusDp = element.cornerRadiusDp,
                          sides = element.sides,
                          scale = scale,
                        )
                      onDrawBehind {
                        drawVectorShapeWithPaths(
                          shape = element,
                          scale = scale,
                          builtAndroidPath = builtAndroidPath,
                          builtPath = builtComposePath,
                          draftMode = isInteracting,
                        )
                      }
                    }
                )
              }

              if (element.labelText.isNotBlank()) {
                val renderCtx = androidx.compose.ui.platform.LocalContext.current
                val labelFamily = remember(element.labelFontFamilyKey) {
                  StudioFonts.resolveComposeFontFamily(renderCtx, element.labelFontFamilyKey)
                }
                val textDec =
                  when {
                    element.labelIsUnderline && element.labelIsStrikethrough ->
                      TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    element.labelIsUnderline -> TextDecoration.Underline
                    element.labelIsStrikethrough -> TextDecoration.LineThrough
                    else -> TextDecoration.None
                  }
                Text(
                  text = element.labelText,
                  color = parseHexColor(element.labelColorHex, Color(0xFF0F172A)),
                  fontFamily = labelFamily,
                  fontSize = with(density) { (element.labelFontSizeSp * scale).toSp() },
                  fontWeight = if (element.labelIsBold) FontWeight.Bold else FontWeight.Normal,
                  fontStyle = if (element.labelIsItalic) FontStyle.Italic else FontStyle.Normal,
                  textDecoration = textDec,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding((10f * scale).coerceAtLeast(2f).dp),
                )
              }
            }
          }
          is ImageElement -> {
            val img = rememberDecodedImageBitmap(element.localFilePath, maxDim = imageMaxDim)
            val corner = with(density) { (element.cornerRadiusDp * scale).coerceAtLeast(0f).toDp() }
            val imgShape = remember(corner) { RoundedCornerShape(corner) }
            val borderMod =
              if (element.borderWidthDp > 0f) {
                Modifier.border(
                  width = with(density) { (element.borderWidthDp * scale).coerceAtLeast(1f).toDp() },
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
                  val pts = element.points.map { Offset(it.xFraction * w, it.yFraction * h) }
                  val scaledWidth = (element.strokeWidthPx * scale).coerceAtLeast(1.5f)
                  onDrawBehind {
                    if (pts.isEmpty()) return@onDrawBehind
                    with(BrushStrokeRenderer) {
                      drawBrushStroke(
                        points = pts,
                        brushKind = element.brushKind,
                        baseColor = baseColor,
                        strokeWidthPx = scaledWidth,
                        nibAngleDeg = element.nibAngleDeg,
                        nibRoundnessPct = element.nibRoundnessPct,
                      )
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
                  val gradStops =
                    if (fillColor != null && element.fillColorHex != null) {
                      GradientHelper.resolveStops(element.fillColorHex, element.gradientHexEnd, element.gradientStopsHex, element.gradientStops)
                    } else null
                  val fillBrush =
                    gradStops?.let {
                      buildElementGradientBrushFromStops(
                        stops = it,
                        vector = GradientHelper.resolveVector(element.gradientVector, element.gradientAngleDeg),
                        isRadial = GradientHelper.isRadialType(element.gradientType, element.isRadialGradient),
                        w = w,
                        h = h,
                        fallback = fillColor ?: Color(0xFF4F46E5),
                      )
                    }
                  val strokeColor = parseHexColor(element.strokeColorHex, Color(0xFF0F172A))
                  val strokePx = (element.strokeWidthDp * 2f * scale).coerceAtLeast(if (fillColor == null) 2f else 0f)
                  val pathEffect =
                    when (element.strokeStyle) {
                      StrokeStyle.SOLID -> null
                      StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(22f * scale.coerceAtLeast(0.4f), 12f * scale.coerceAtLeast(0.4f)))
                      StrokeStyle.SHORT_DASHED -> PathEffect.dashPathEffect(floatArrayOf(10f * scale.coerceAtLeast(0.4f), 9f * scale.coerceAtLeast(0.4f)))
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
                      if (GradientHelper.isFreeType(element.gradientType) && element.gradientPoints.isNotEmpty()) {
                        drawFreeformGradientPath(path, GradientHelper.resolvePoints(element.gradientPoints), w, h, fillColor)
                      } else if (fillBrush != null) {
                        drawPath(path = path, brush = fillBrush)
                      } else {
                        drawPath(path = path, color = fillColor)
                      }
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
            val renderContext = androidx.compose.ui.platform.LocalContext.current
            val boxAlignment =
              when (element.verticalAnchor) {
                TextVerticalAnchor.TOP ->
                  when (element.textAlign) {
                    CanvasTextAlign.CENTER -> Alignment.TopCenter
                    CanvasTextAlign.RIGHT -> Alignment.TopEnd
                    else -> Alignment.TopStart
                  }
                TextVerticalAnchor.MIDDLE ->
                  when (element.textAlign) {
                    CanvasTextAlign.CENTER -> Alignment.Center
                    CanvasTextAlign.RIGHT -> Alignment.CenterEnd
                    else -> Alignment.CenterStart
                  }
                TextVerticalAnchor.BOTTOM ->
                  when (element.textAlign) {
                    CanvasTextAlign.CENTER -> Alignment.BottomCenter
                    CanvasTextAlign.RIGHT -> Alignment.BottomEnd
                    else -> Alignment.BottomStart
                  }
              }
            val stretchXAbs = abs(element.stretchX).coerceIn(0.15f, 8f)
            val stretchYAbs = abs(element.stretchY).coerceIn(0.15f, 8f)
            val hasStretch = abs(stretchXAbs - 1f) > 0.001f || abs(stretchYAbs - 1f) > 0.001f
            val outerBoxW = (rightPx - offX).toFloat().coerceAtLeast(8f)
            val outerBoxH = (bottomPx - offY).toFloat().coerceAtLeast(8f)
            val boxW = (outerBoxW / stretchXAbs).coerceAtLeast(8f)
            val boxH = (outerBoxH / stretchYAbs).coerceAtLeast(8f)
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  if (hasStretch) {
                    Modifier
                      .wrapContentSize(align = Alignment.Center, unbounded = true)
                      .size(
                        width = with(density) { boxW.toDp() },
                        height = with(density) { boxH.toDp() },
                      )
                      .graphicsLayer {
                        scaleX = stretchXAbs
                        scaleY = stretchYAbs
                      }
                  } else {
                    Modifier.fillMaxSize()
                  },
              ) {
            val displayText =
              remember(element.text, element.isUppercase, element.isBulletList, element.isNumberedList, element.bulletGlyph) {
                element.formattedDisplayText()
              }

            val bgMetrics =
              remember(element.backgroundColorHex, element.backgroundCornerRadiusDp, element.effect, element.effectColorHex, element.effectRoundness, element.effectSpread, element.effectTransparency, element.fontSizeSp, scale) {
                com.example.model.TextEffectHelper.backgroundPillMetrics(element, scale)
              }
            val autoBgColor =
              remember(bgMetrics) {
                bgMetrics?.let { parseHexColor(it.colorHex, Color(0xFFEEF2FF)).copy(alpha = it.alpha) }
              }
            val bgModifier =
              if (bgMetrics != null && autoBgColor != null) {
                with(density) {
                  Modifier
                    .background(autoBgColor, RoundedCornerShape(bgMetrics.cornerRadiusPx.toDp()))
                    .padding(
                      horizontal = bgMetrics.padXPx.toDp(),
                      vertical = bgMetrics.padYPx.toDp(),
                    )
                }
              } else {
                Modifier
              }
            val safeLetterSpacingEm =
              remember(displayText, element.letterSpacingEm) {
                com.example.model.TextEffectHelper.safeLetterSpacingEm(displayText, element.letterSpacingEm)
              }
            val openTypeFeatures =
              remember(element.kerningEnabled, element.ligaturesEnabled) {
                com.example.model.TextEffectHelper.fontFeatureSettings(element.kerningEnabled, element.ligaturesEnabled)
              }

            if (element.hasCustomPath && !element.isTextBox) {
              // Exact Illustrator-style Type on a Path (horizontal or vertical) on ANY shape/Pen path
              Canvas(modifier = Modifier.fillMaxSize()) {
                val pathD = element.pathSvgD ?: return@Canvas
                val scaledPath =
                  com.example.model.TextPathAndTouchHelper.buildScaledAndroidPath(pathD, size.width, size.height)
                    ?: return@Canvas
                val baseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                val androidColor =
                  android.graphics.Color.argb(
                    (baseColor.alpha * 255).roundToInt(),
                    (baseColor.red * 255).roundToInt(),
                    (baseColor.green * 255).roundToInt(),
                    (baseColor.blue * 255).roundToInt(),
                  )
                val baseTypeface = StudioFonts.resolveAndroidTypeface(renderContext, element.fontFamilyKey)
                val tfStyle =
                  when {
                    element.isBold && element.isItalic -> android.graphics.Typeface.BOLD_ITALIC
                    element.isBold -> android.graphics.Typeface.BOLD
                    element.isItalic -> android.graphics.Typeface.ITALIC
                    else -> android.graphics.Typeface.NORMAL
                  }
                val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.72f
                val textPx = (element.fontSizeSp * scale * posScale).coerceAtLeast(6f)
                val paint =
                  android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = androidColor
                    textSize = textPx
                    textAlign = android.graphics.Paint.Align.LEFT
                    typeface = android.graphics.Typeface.create(baseTypeface, tfStyle)
                    letterSpacing = safeLetterSpacingEm
                    fontFeatureSettings = openTypeFeatures
                    isUnderlineText = element.isUnderline
                    isStrikeThruText = element.isStrikethrough
                    isLinearText = true
                    isSubpixelText = true
                    if (element.effect == ElementEffect.HOLLOW || element.effect == ElementEffect.SPLICE || element.effect == ElementEffect.NEON_LIGHTS) {
                      style = android.graphics.Paint.Style.STROKE
                      strokeWidth = com.example.model.TextEffectHelper.hollowStrokeWidthPx(element, scale)
                      if (element.effect == ElementEffect.NEON_LIGHTS) color = android.graphics.Color.WHITE
                    }
                  }
                val gradStops =
                  GradientHelper.resolveStops(element.colorHex, element.gradientHexEnd, element.gradientStopsHex, element.gradientStops)
                if (GradientHelper.isFreeType(element.gradientType) && element.gradientPoints.isNotEmpty() && element.effect != ElementEffect.HOLLOW) {
                  val pts = GradientHelper.resolvePoints(element.gradientPoints)
                  val intCols = pts.map { GradientHelper.applyAlphaToColorInt(parseHexColor(it.colorHex, baseColor).toArgb(), it.alpha) }.toIntArray()
                  val positions = pts.indices.map { idx -> idx.toFloat() / (pts.size - 1).coerceAtLeast(1).toFloat() }.toFloatArray()
                  paint.shader = android.graphics.LinearGradient(0f, 0f, size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f), intCols, positions, android.graphics.Shader.TileMode.CLAMP)
                } else if (gradStops != null && gradStops.size >= 2 && element.effect != ElementEffect.HOLLOW) {
                  val expanded = GradientHelper.expandStops(gradStops)
                  val intCols = expanded.map { GradientHelper.applyAlphaToColorInt(parseHexColor(it.colorHex, baseColor).toArgb(), it.alpha) }.toIntArray()
                  val positions = expanded.map { it.offset.coerceIn(0f, 1f) }.toFloatArray()
                  val v = GradientHelper.resolveVector(element.gradientVector, element.gradientAngleDeg)
                  val sw = size.width.coerceAtLeast(1f)
                  val sh = size.height.coerceAtLeast(1f)
                  val ax = v[0] * sw
                  val ay = v[1] * sh
                  val bx = v[2] * sw
                  val by = v[3] * sh
                  paint.shader =
                    if (GradientHelper.isRadialType(element.gradientType, element.isRadialGradient)) {
                      val r = kotlin.math.hypot(bx - ax, by - ay).coerceAtLeast(1f)
                      android.graphics.RadialGradient(ax, ay, r, intCols, positions, android.graphics.Shader.TileMode.CLAMP)
                    } else {
                      android.graphics.LinearGradient(ax, ay, bx, by, intCols, positions, android.graphics.Shader.TileMode.CLAMP)
                    }
                }
                val backPaint =
                  if (element.effect == ElementEffect.DROP_SHADOW || element.effect == ElementEffect.SPLICE) {
                    android.graphics.Paint(paint).apply {
                      shader = null
                      style = android.graphics.Paint.Style.FILL
                      color = android.graphics.Color.argb(95, 15, 23, 42)
                    }
                  } else null
                val autoOutlineHex =
                  when {
                    !element.strokeColorHex.isNullOrBlank() && element.strokeWidthDp > 0f -> element.strokeColorHex
                    element.effect == ElementEffect.OUTLINE -> "#0F172A"
                    else -> null
                  }
                val outlineW =
                  when {
                    !element.strokeColorHex.isNullOrBlank() && element.strokeWidthDp > 0f -> element.strokeWidthDp
                    element.effect == ElementEffect.OUTLINE -> 2.2f
                    else -> 0f
                  }
                val outlinePaint =
                  if (!autoOutlineHex.isNullOrBlank() && outlineW > 0f && element.effect != ElementEffect.HOLLOW) {
                    val oc = parseHexColor(autoOutlineHex, Color(0xFF0F172A))
                    android.graphics.Paint(paint).apply {
                      shader = null
                      style = android.graphics.Paint.Style.STROKE
                      strokeWidth = (outlineW * 2.4f * scale).coerceAtLeast(1.4f)
                      strokeJoin = android.graphics.Paint.Join.ROUND
                      color = android.graphics.Color.argb((oc.alpha * 255).roundToInt(), (oc.red * 255).roundToInt(), (oc.green * 255).roundToInt(), (oc.blue * 255).roundToInt())
                    }
                  } else null
                val rawPathText = if (element.isUppercase) element.text.uppercase() else element.text
                drawIntoCanvas { canvas ->
                  com.example.model.TextPathAndTouchHelper.drawTextAlongPath(
                    canvas = canvas.nativeCanvas,
                    displayStr = rawPathText,
                    scaledPath = scaledPath,
                    textEl = element,
                    fillPaint = paint,
                    outlinePaint = outlinePaint,
                    backPaint = backPaint,
                    scale = scale,
                  )
                }
              }
            } else if (element.charTransforms.isNotEmpty() && abs(element.curveDegrees) < 1f) {
              // Touch Type per-letter scale / offset / rotation rendering
              Canvas(modifier = Modifier.fillMaxSize().then(bgModifier)) {
                val baseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                val androidColor =
                  android.graphics.Color.argb(
                    (baseColor.alpha * 255).roundToInt(),
                    (baseColor.red * 255).roundToInt(),
                    (baseColor.green * 255).roundToInt(),
                    (baseColor.blue * 255).roundToInt(),
                  )
                val baseTf = StudioFonts.resolveAndroidTypeface(renderContext, element.fontFamilyKey)
                val tfStyle =
                  when {
                    element.isBold && element.isItalic -> android.graphics.Typeface.BOLD_ITALIC
                    element.isBold -> android.graphics.Typeface.BOLD
                    element.isItalic -> android.graphics.Typeface.ITALIC
                    else -> android.graphics.Typeface.NORMAL
                  }
                val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
                val textPx = (element.fontSizeSp * scale * posScale).coerceAtLeast(3f)
                val fillPaint =
                  android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = androidColor
                    textSize = textPx
                    typeface = android.graphics.Typeface.create(baseTf, tfStyle)
                    letterSpacing = safeLetterSpacingEm
                    fontFeatureSettings = openTypeFeatures
                    isUnderlineText = element.isUnderline
                    isStrikeThruText = element.isStrikethrough
                    isLinearText = true
                    isSubpixelText = true
                  }
                val layouts =
                  com.example.model.TextPathAndTouchHelper.computeTouchGlyphLayoutsWithPaint(
                    paint = fillPaint,
                    textEl = element,
                    displayStr = displayText,
                    boxW = size.width,
                    boxH = size.height,
                  )
                val backPaint =
                  if (element.effect == ElementEffect.DROP_SHADOW || element.effect == ElementEffect.SPLICE) {
                    android.graphics.Paint(fillPaint).apply {
                      color = android.graphics.Color.argb(95, 15, 23, 42)
                    }
                  } else null
                drawIntoCanvas { canvas ->
                  com.example.model.TextPathAndTouchHelper.drawTouchTypeText(
                    canvas = canvas.nativeCanvas,
                    layouts = layouts,
                    fillPaint = fillPaint,
                    backPaint = backPaint,
                    scale = scale,
                  )
                }
              }
            } else if (abs(element.curveDegrees) >= 1f) {
              // Curved vector text rendered cleanly on shared arc geometry matching export & selection bounds
              Box(modifier = Modifier.fillMaxSize().then(bgModifier)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  val baseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                  val androidColor =
                    android.graphics.Color.argb(
                      (baseColor.alpha * 255).roundToInt(),
                      (baseColor.red * 255).roundToInt(),
                      (baseColor.green * 255).roundToInt(),
                      (baseColor.blue * 255).roundToInt(),
                    )
                  val baseTypeface = StudioFonts.resolveAndroidTypeface(renderContext, element.fontFamilyKey)
                  val tfStyle =
                    when {
                      element.isBold && element.isItalic -> android.graphics.Typeface.BOLD_ITALIC
                      element.isBold -> android.graphics.Typeface.BOLD
                      element.isItalic -> android.graphics.Typeface.ITALIC
                      else -> android.graphics.Typeface.NORMAL
                    }
                  val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.72f
                  // `scale` already converts artboard pixels directly to canvas pixels (do NOT multiply by density).
                  val textPx = (element.fontSizeSp * scale * posScale).coerceAtLeast(6f)
                  val singleLine = displayText.replace("\n", " ")
                  val presetFgHex = com.example.model.TextEffectHelper.presetForegroundHex(element)
                  val effectiveBaseColor =
                    if (presetFgHex != null && element.gradientStops.isEmpty() && element.gradientHexEnd.isNullOrBlank()) {
                      parseHexColor(presetFgHex, baseColor)
                    } else baseColor
                  val effectiveAndroidColor =
                    android.graphics.Color.argb(
                      (effectiveBaseColor.alpha * 255).roundToInt(),
                      (effectiveBaseColor.red * 255).roundToInt(),
                      (effectiveBaseColor.green * 255).roundToInt(),
                      (effectiveBaseColor.blue * 255).roundToInt(),
                    )
                  val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = effectiveAndroidColor
                    textSize = textPx
                    textAlign = android.graphics.Paint.Align.LEFT
                    typeface = android.graphics.Typeface.create(baseTypeface, tfStyle)
                    letterSpacing = safeLetterSpacingEm
                    fontFeatureSettings = openTypeFeatures
                    isLinearText = true
                    isSubpixelText = true
                    if (element.effect == ElementEffect.HOLLOW || element.effect == ElementEffect.SPLICE || element.effect == ElementEffect.NEON_LIGHTS) {
                      style = android.graphics.Paint.Style.STROKE
                      strokeWidth = com.example.model.TextEffectHelper.hollowStrokeWidthPx(element, scale)
                      if (element.effect == ElementEffect.NEON_LIGHTS) color = android.graphics.Color.WHITE
                    }
                  }
                  val shSpec = com.example.model.TextEffectHelper.shadowSpec(element, textPx, scale)
                  if (shSpec != null) {
                    val sc = parseHexColor(shSpec.colorHex, Color.Black)
                    paint.setShadowLayer(
                      shSpec.blurRadiusPx.coerceAtLeast(0.5f),
                      shSpec.dx,
                      shSpec.dy,
                      android.graphics.Color.argb(
                        (shSpec.alpha * 255).roundToInt().coerceIn(0, 255),
                        (sc.red * 255).roundToInt(),
                        (sc.green * 255).roundToInt(),
                        (sc.blue * 255).roundToInt(),
                      ),
                    )
                  }
                  val fm = paint.fontMetrics
                  val textWidth = paint.measureText(singleLine)
                  val arcSpec =
                    com.example.model.TextMetricsHelper.computeCurvedTextArc(
                      textWidth = textWidth,
                      textPx = textPx,
                      ascentAbs = -fm.ascent,
                      descentAbs = fm.descent.coerceAtLeast(0f),
                      curveDegrees = element.curveDegrees,
                      isVertical = element.isVertical,
                      textAlign = element.textAlign,
                    )
                  val cx = arcSpec.centerXForBox(size.width)
                  val cy = arcSpec.centerYForBox(size.height)
                  val r = arcSpec.radius
                  val arcRect = android.graphics.RectF(cx - r, cy - r, cx + r, cy + r)
                  val arcPath = android.graphics.Path().apply {
                    addArc(arcRect, arcSpec.startAngleDeg, arcSpec.sweepAngleDeg)
                  }
                  val curvedBackLayers = com.example.model.TextEffectHelper.backLayers(element, textPx, scale)
                  val curvedOutlineSpec = com.example.model.TextEffectHelper.outlineSpec(element, scale)
                  drawIntoCanvas { canvas ->
                    for (layer in curvedBackLayers) {
                      val lc = parseHexColor(layer.colorHex, Color.Black)
                      val lp = android.graphics.Paint(paint).apply {
                        clearShadowLayer()
                        style = android.graphics.Paint.Style.FILL
                        color = android.graphics.Color.argb(
                          (layer.alpha * 255).roundToInt().coerceIn(0, 255),
                          (lc.red * 255).roundToInt(),
                          (lc.green * 255).roundToInt(),
                          (lc.blue * 255).roundToInt(),
                        )
                      }
                      canvas.nativeCanvas.save()
                      canvas.nativeCanvas.translate(layer.dx, layer.dy)
                      canvas.nativeCanvas.drawTextOnPath(singleLine, arcPath, arcSpec.hOffset, 0f, lp)
                      canvas.nativeCanvas.restore()
                    }
                    if (curvedOutlineSpec != null) {
                      val oc = parseHexColor(curvedOutlineSpec.colorHex, Color(0xFF0F172A))
                      val op = android.graphics.Paint(paint).apply {
                        clearShadowLayer()
                        style = android.graphics.Paint.Style.STROKE
                        strokeWidth = curvedOutlineSpec.widthPx
                        strokeJoin = android.graphics.Paint.Join.ROUND
                        color = android.graphics.Color.argb(
                          (oc.alpha * 255).roundToInt(),
                          (oc.red * 255).roundToInt(),
                          (oc.green * 255).roundToInt(),
                          (oc.blue * 255).roundToInt(),
                        )
                      }
                      canvas.nativeCanvas.drawTextOnPath(singleLine, arcPath, arcSpec.hOffset, 0f, op)
                    }
                    canvas.nativeCanvas.drawTextOnPath(singleLine, arcPath, arcSpec.hOffset, 0f, paint)
                  }
                }
              }
            } else {
              val (styled, outlineStyle, backLayers) =
                remember(element, scale, density, boxW, boxH, safeLetterSpacingEm, openTypeFeatures) {
                  val resolvedFamily = StudioFonts.resolveComposeFontFamily(renderContext, element.fontFamilyKey)
                  val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
                  val textPx = (element.fontSizeSp * scale * posScale).coerceAtLeast(3f)
                  val fontSizeSp = with(density) { textPx.toSp() }
                  val isSingleLinePoint = !element.isTextBox && autoBgColor == null && !displayText.contains('\n')
                  val lineHeightSp =
                    if (isSingleLinePoint) TextUnit.Unspecified
                    else with(density) { (element.fontSizeSp * element.lineHeightMultiplier * scale).toSp() }
                  val letterSpacingSp =
                    if (safeLetterSpacingEm == 0f) TextUnit.Unspecified
                    else with(density) { (element.fontSizeSp * safeLetterSpacingEm * scale).toSp() }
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
                      CanvasTextAlign.JUSTIFY -> TextAlign.Justify
                    }
                  val baselineShift =
                    when (element.textPosition) {
                      TextPositionMode.SUPERSCRIPT -> BaselineShift.Superscript
                      TextPositionMode.SUBSCRIPT -> BaselineShift.Subscript
                      TextPositionMode.NORMAL -> BaselineShift.None
                    }
                  val rawBaseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                  val presetFgHex = com.example.model.TextEffectHelper.presetForegroundHex(element)
                  val baseColor =
                    if (presetFgHex != null && element.gradientStops.isEmpty() && element.gradientHexEnd.isNullOrBlank()) {
                      parseHexColor(presetFgHex, rawBaseColor)
                    } else rawBaseColor
                  val gradStopsText =
                    GradientHelper.resolveStops(
                      baseHex = element.colorHex,
                      endHex = element.gradientHexEnd,
                      legacyStopsHex = element.gradientStopsHex,
                      stops = element.gradientStops,
                    )
                  val shadow =
                    com.example.model.TextEffectHelper.shadowSpec(element, textPx, scale)?.let { sp ->
                      Shadow(
                        color = parseHexColor(sp.colorHex, Color.Black).copy(alpha = sp.alpha),
                        offset = Offset(sp.dx, sp.dy),
                        blurRadius = sp.blurRadiusPx.coerceAtLeast(0f),
                      )
                    }
                  val baseStyle =
                    TextStyle(
                      fontFamily = resolvedFamily,
                      fontSize = fontSizeSp,
                      lineHeight = lineHeightSp,
                      letterSpacing = letterSpacingSp,
                      fontFeatureSettings = openTypeFeatures,
                      fontWeight = if (element.isBold) FontWeight.Bold else FontWeight.Normal,
                      fontStyle = if (element.isItalic) FontStyle.Italic else FontStyle.Normal,
                      textDecoration = textDecoration,
                      textAlign = align,
                      baselineShift = baselineShift,
                      shadow = shadow,
                      platformStyle = PlatformTextStyle(includeFontPadding = false),
                      lineHeightStyle =
                        LineHeightStyle(
                          alignment = LineHeightStyle.Alignment.Center,
                          trim = LineHeightStyle.Trim.Both,
                        ),
                    )
                  val fillStyle =
                    when {
                      element.effect == ElementEffect.HOLLOW ->
                        baseStyle.copy(
                          color = baseColor,
                          drawStyle = Stroke(width = com.example.model.TextEffectHelper.hollowStrokeWidthPx(element, scale), join = StrokeJoin.Round),
                        )
                      element.effect == ElementEffect.NEON_LIGHTS ->
                        baseStyle.copy(
                          color = Color.White,
                          drawStyle = Stroke(width = com.example.model.TextEffectHelper.hollowStrokeWidthPx(element, scale), join = StrokeJoin.Round),
                        )
                      element.effect == ElementEffect.SPLICE ->
                        baseStyle.copy(
                          color = baseColor,
                          drawStyle = Stroke(width = com.example.model.TextEffectHelper.hollowStrokeWidthPx(element, scale), join = StrokeJoin.Round),
                        )
                      GradientHelper.isFreeType(element.gradientType) && element.gradientPoints.isNotEmpty() -> {
                        val pts = GradientHelper.resolvePoints(element.gradientPoints)
                        val colorStops =
                          pts.mapIndexed { idx, q ->
                            (idx.toFloat() / (pts.size - 1).coerceAtLeast(1).toFloat()) to
                              parseHexColor(q.colorHex, baseColor).copy(alpha = (q.alpha / 100f).coerceIn(0f, 1f))
                          }.toTypedArray()
                        baseStyle.copy(
                          brush = Brush.linearGradient(
                            colorStops = colorStops,
                            start = Offset.Zero,
                            end = Offset(boxW.coerceAtLeast(1f), boxH.coerceAtLeast(1f)),
                          )
                        )
                      }
                      gradStopsText != null ->
                        baseStyle.copy(
                          brush =
                            buildElementGradientBrushFromStops(
                              stops = gradStopsText,
                              vector = GradientHelper.resolveVector(element.gradientVector, element.gradientAngleDeg),
                              isRadial = GradientHelper.isRadialType(element.gradientType, element.isRadialGradient),
                              w = boxW,
                              h = boxH,
                              fallback = baseColor,
                            )
                        )
                      else -> baseStyle.copy(color = baseColor)
                    }
                  val outlineSpec = com.example.model.TextEffectHelper.outlineSpec(element, scale)
                  val strokeStyle =
                    outlineSpec?.let { os ->
                      baseStyle.copy(
                        color = parseHexColor(os.colorHex, Color(0xFF0F172A)),
                        shadow = null,
                        drawStyle = Stroke(width = os.widthPx, join = StrokeJoin.Round),
                      )
                    }
                  val extraBackLayers =
                    com.example.model.TextEffectHelper.backLayers(element, textPx, scale).map { layer ->
                      Triple(
                        baseStyle.copy(
                          color = parseHexColor(layer.colorHex, Color.Black).copy(alpha = layer.alpha),
                          shadow = null,
                        ),
                        layer.dx,
                        layer.dy,
                      )
                    }
                  Triple(fillStyle, strokeStyle, extraBackLayers)
                }

              val isFixedTextBox = element.isTextBox
              val isMultilinePoint = !isFixedTextBox && autoBgColor == null && displayText.contains('\n')
              if (isMultilinePoint) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  val rawBaseColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
                  val presetFgHex = com.example.model.TextEffectHelper.presetForegroundHex(element)
                  val baseColor =
                    if (presetFgHex != null && element.gradientStops.isEmpty() && element.gradientHexEnd.isNullOrBlank()) {
                      parseHexColor(presetFgHex, rawBaseColor)
                    } else rawBaseColor
                  val androidColor =
                    android.graphics.Color.argb(
                      (baseColor.alpha * 255).roundToInt(),
                      (baseColor.red * 255).roundToInt(),
                      (baseColor.green * 255).roundToInt(),
                      (baseColor.blue * 255).roundToInt(),
                    )
                  val baseTf = StudioFonts.resolveAndroidTypeface(renderContext, element.fontFamilyKey)
                  val tfStyle =
                    when {
                      element.isBold && element.isItalic -> android.graphics.Typeface.BOLD_ITALIC
                      element.isBold -> android.graphics.Typeface.BOLD
                      element.isItalic -> android.graphics.Typeface.ITALIC
                      else -> android.graphics.Typeface.NORMAL
                    }
                  val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
                  val textPx = (element.fontSizeSp * scale * posScale).coerceAtLeast(3f)
                  val fillPaint =
                    android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                      color = androidColor
                      textSize = textPx
                      typeface = android.graphics.Typeface.create(baseTf, tfStyle)
                      isUnderlineText = element.isUnderline
                      isStrikeThruText = element.isStrikethrough
                      letterSpacing = safeLetterSpacingEm
                      fontFeatureSettings = openTypeFeatures
                      isLinearText = true
                      isSubpixelText = true
                      if (element.effect == ElementEffect.HOLLOW || element.effect == ElementEffect.SPLICE || element.effect == ElementEffect.NEON_LIGHTS) {
                        style = android.graphics.Paint.Style.STROKE
                        strokeWidth = com.example.model.TextEffectHelper.hollowStrokeWidthPx(element, scale)
                        if (element.effect == ElementEffect.NEON_LIGHTS) color = android.graphics.Color.WHITE
                      }
                    }
                  val gradStops =
                    GradientHelper.resolveStops(
                      baseHex = element.colorHex,
                      endHex = element.gradientHexEnd,
                      legacyStopsHex = element.gradientStopsHex,
                      stops = element.gradientStops,
                    )
                  if (GradientHelper.isFreeType(element.gradientType) && element.gradientPoints.isNotEmpty() && element.effect != ElementEffect.HOLLOW) {
                    val pts = GradientHelper.resolvePoints(element.gradientPoints)
                    val intCols = pts.map { GradientHelper.applyAlphaToColorInt(parseHexColor(it.colorHex, baseColor).toArgb(), it.alpha) }.toIntArray()
                    val positions = pts.indices.map { idx -> idx.toFloat() / (pts.size - 1).coerceAtLeast(1).toFloat() }.toFloatArray()
                    fillPaint.shader = android.graphics.LinearGradient(0f, 0f, size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f), intCols, positions, android.graphics.Shader.TileMode.CLAMP)
                  } else if (gradStops != null && gradStops.size >= 2 && element.effect != ElementEffect.HOLLOW) {
                    val expanded = GradientHelper.expandStops(gradStops)
                    val intColors = expanded.map { GradientHelper.applyAlphaToColorInt(parseHexColor(it.colorHex, baseColor).toArgb(), it.alpha) }.toIntArray()
                    val positions = expanded.map { it.offset.coerceIn(0f, 1f) }.toFloatArray()
                    val v = GradientHelper.resolveVector(element.gradientVector, element.gradientAngleDeg)
                    val sw = size.width.coerceAtLeast(1f)
                    val sh = size.height.coerceAtLeast(1f)
                    val ax = v[0] * sw
                    val ay = v[1] * sh
                    val bx = v[2] * sw
                    val by = v[3] * sh
                    fillPaint.shader =
                      if (GradientHelper.isRadialType(element.gradientType, element.isRadialGradient)) {
                        val r = kotlin.math.hypot(bx - ax, by - ay).coerceAtLeast(1f)
                        android.graphics.RadialGradient(ax, ay, r, intColors, positions, android.graphics.Shader.TileMode.CLAMP)
                      } else {
                        android.graphics.LinearGradient(ax, ay, bx, by, intColors, positions, android.graphics.Shader.TileMode.CLAMP)
                      }
                  }
                  com.example.model.TextEffectHelper.shadowSpec(element, textPx, scale)?.let { sp ->
                    val sc = parseHexColor(sp.colorHex, Color.Black)
                    fillPaint.setShadowLayer(
                      sp.blurRadiusPx.coerceAtLeast(0.5f),
                      sp.dx,
                      sp.dy,
                      android.graphics.Color.argb(
                        (sp.alpha * 255).roundToInt().coerceIn(0, 255),
                        (sc.red * 255).roundToInt(),
                        (sc.green * 255).roundToInt(),
                        (sc.blue * 255).roundToInt(),
                      ),
                    )
                  }
                  if (com.example.model.TextSizeSpanHelper.hasActiveSpans(element)) {
                    val align =
                      when (element.textAlign) {
                        CanvasTextAlign.LEFT, CanvasTextAlign.JUSTIFY -> android.text.Layout.Alignment.ALIGN_NORMAL
                        CanvasTextAlign.CENTER -> android.text.Layout.Alignment.ALIGN_CENTER
                        CanvasTextAlign.RIGHT -> android.text.Layout.Alignment.ALIGN_OPPOSITE
                      }
                    val spannable = com.example.model.TextSizeSpanHelper.toSpannable(displayText, element, scale, posScale)
                    val layoutW =
                      kotlin.math.max(
                        size.width,
                        android.text.StaticLayout.getDesiredWidth(spannable, fillPaint) + 8f,
                      ).toInt().coerceAtLeast(16)
                    val sl =
                      android.text.StaticLayout.Builder.obtain(spannable, 0, spannable.length, fillPaint, layoutW)
                        .setAlignment(align)
                        .setLineSpacing(0f, element.lineHeightMultiplier)
                        .setIncludePad(false)
                        .build()
                    val originX = (size.width - layoutW) / 2f
                    val originY = (size.height - sl.height) / 2f
                    val mBackLayers = com.example.model.TextEffectHelper.backLayers(element, textPx, scale)
                    val mOutlineSpec = com.example.model.TextEffectHelper.outlineSpec(element, scale)
                    drawIntoCanvas { canvas ->
                      for (layer in mBackLayers) {
                        val lc = parseHexColor(layer.colorHex, Color.Black)
                        val bp = android.text.TextPaint(fillPaint).apply {
                          shader = null
                          clearShadowLayer()
                          style = android.graphics.Paint.Style.FILL
                          color = android.graphics.Color.argb(
                            (layer.alpha * 255).roundToInt().coerceIn(0, 255),
                            (lc.red * 255).roundToInt(),
                            (lc.green * 255).roundToInt(),
                            (lc.blue * 255).roundToInt(),
                          )
                        }
                        val bsl = android.text.StaticLayout.Builder.obtain(spannable, 0, spannable.length, bp, layoutW)
                          .setAlignment(align)
                          .setLineSpacing(0f, element.lineHeightMultiplier)
                          .setIncludePad(false)
                          .build()
                        canvas.nativeCanvas.save()
                        canvas.nativeCanvas.translate(originX + layer.dx, originY + layer.dy)
                        bsl.draw(canvas.nativeCanvas)
                        canvas.nativeCanvas.restore()
                      }
                      if (mOutlineSpec != null) {
                        val oc = parseHexColor(mOutlineSpec.colorHex, Color(0xFF0F172A))
                        val op = android.text.TextPaint(fillPaint).apply {
                          shader = null
                          clearShadowLayer()
                          style = android.graphics.Paint.Style.STROKE
                          strokeWidth = mOutlineSpec.widthPx
                          strokeJoin = android.graphics.Paint.Join.ROUND
                          color = android.graphics.Color.argb(
                            (oc.alpha * 255).roundToInt(),
                            (oc.red * 255).roundToInt(),
                            (oc.green * 255).roundToInt(),
                            (oc.blue * 255).roundToInt(),
                          )
                        }
                        val osl = android.text.StaticLayout.Builder.obtain(spannable, 0, spannable.length, op, layoutW)
                          .setAlignment(align)
                          .setLineSpacing(0f, element.lineHeightMultiplier)
                          .setIncludePad(false)
                          .build()
                        canvas.nativeCanvas.save()
                        canvas.nativeCanvas.translate(originX, originY)
                        osl.draw(canvas.nativeCanvas)
                        canvas.nativeCanvas.restore()
                      }
                      canvas.nativeCanvas.save()
                      canvas.nativeCanvas.translate(originX, originY)
                      sl.draw(canvas.nativeCanvas)
                      canvas.nativeCanvas.restore()
                    }
                    return@Canvas
                  }
                  val ink =
                    com.example.model.TextMetricsHelper.measurePointTextInkBounds(
                      textPaint = fillPaint,
                      displayStr = displayText,
                      lineHeightMultiplier = element.lineHeightMultiplier,
                      isUnderline = element.isUnderline,
                      textAlign = element.textAlign,
                    )
                  val originX = (size.width - ink.width) / 2f - ink.inkLeft
                  val originY = (size.height - ink.height) / 2f - ink.inkTop

                  val mBackLayers = com.example.model.TextEffectHelper.backLayers(element, textPx, scale)
                  val mOutlineSpec = com.example.model.TextEffectHelper.outlineSpec(element, scale)
                  drawIntoCanvas { canvas ->
                    for (layer in mBackLayers) {
                      val lc = parseHexColor(layer.colorHex, Color.Black)
                      val backPaint = android.text.TextPaint(fillPaint).apply {
                        shader = null
                        clearShadowLayer()
                        style = android.graphics.Paint.Style.FILL
                        color = android.graphics.Color.argb(
                          (layer.alpha * 255).roundToInt().coerceIn(0, 255),
                          (lc.red * 255).roundToInt(),
                          (lc.green * 255).roundToInt(),
                          (lc.blue * 255).roundToInt(),
                        )
                      }
                      for (lineSpec in ink.lines) {
                        if (lineSpec.text.isNotEmpty()) {
                          canvas.nativeCanvas.drawText(lineSpec.text, originX + lineSpec.lineShiftX + layer.dx, originY + lineSpec.baselineY + layer.dy, backPaint)
                        }
                      }
                    }
                    if (mOutlineSpec != null) {
                      val oc = parseHexColor(mOutlineSpec.colorHex, Color(0xFF0F172A))
                      val outlinePaint = android.text.TextPaint(fillPaint).apply {
                        shader = null
                        clearShadowLayer()
                        style = android.graphics.Paint.Style.STROKE
                        strokeWidth = mOutlineSpec.widthPx
                        strokeJoin = android.graphics.Paint.Join.ROUND
                        color = android.graphics.Color.argb(
                          (oc.alpha * 255).roundToInt(),
                          (oc.red * 255).roundToInt(),
                          (oc.green * 255).roundToInt(),
                          (oc.blue * 255).roundToInt(),
                        )
                      }
                      for (lineSpec in ink.lines) {
                        if (lineSpec.text.isNotEmpty()) {
                          canvas.nativeCanvas.drawText(lineSpec.text, originX + lineSpec.lineShiftX, originY + lineSpec.baselineY, outlinePaint)
                        }
                      }
                    }
                    for (lineSpec in ink.lines) {
                      if (lineSpec.text.isNotEmpty()) {
                        canvas.nativeCanvas.drawText(lineSpec.text, originX + lineSpec.lineShiftX, originY + lineSpec.baselineY, fillPaint)
                      }
                    }
                  }
                }
              } else {
                val inkOffsetPx =
                  remember(element, scale, displayText, safeLetterSpacingEm, openTypeFeatures) {
                    if (isFixedTextBox || com.example.model.TextSizeSpanHelper.hasActiveSpans(element)) IntOffset.Zero
                    else {
                      val baseTf = StudioFonts.resolveAndroidTypeface(renderContext, element.fontFamilyKey)
                      val tfStyle =
                        when {
                          element.isBold && element.isItalic -> android.graphics.Typeface.BOLD_ITALIC
                          element.isBold -> android.graphics.Typeface.BOLD
                          element.isItalic -> android.graphics.Typeface.ITALIC
                          else -> android.graphics.Typeface.NORMAL
                        }
                      val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
                      val textPx = (element.fontSizeSp * scale * posScale).coerceAtLeast(3f)
                      val measurePaint =
                        android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                          textSize = textPx
                          typeface = android.graphics.Typeface.create(baseTf, tfStyle)
                          letterSpacing = safeLetterSpacingEm
                          fontFeatureSettings = openTypeFeatures
                        }
                      val effMult =
                        if (!displayText.contains('\n') && autoBgColor == null) 1.0f
                        else element.lineHeightMultiplier
                      val ink =
                        com.example.model.TextMetricsHelper.measurePointTextInkBounds(
                          textPaint = measurePaint,
                          displayStr = displayText,
                          lineHeightMultiplier = effMult,
                          isUnderline = element.isUnderline,
                          textAlign = element.textAlign,
                        )
                      IntOffset(ink.inkOffsetX.roundToInt(), ink.inkOffsetY.roundToInt())
                    }
                  }
                val textAlignMod =
                  if (isFixedTextBox) Modifier.fillMaxWidth()
                  else {
                    Modifier.wrapContentSize(align = Alignment.Center, unbounded = true)
                      .offset { inkOffsetPx }
                  }
                val hasActiveSpans =
                  remember(element.fontSizeSpans, element.text, element.fontSizeSp) {
                    com.example.model.TextSizeSpanHelper.hasActiveSpans(element)
                  }
                val posScaleText = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
                val annotatedDisplay =
                  remember(displayText, element.fontSizeSpans, element.fontSizeSp, element.isBulletList, element.isNumberedList, element.bulletGlyph, density, scale, posScaleText, hasActiveSpans) {
                    if (hasActiveSpans) {
                      com.example.model.TextSizeSpanHelper.toAnnotatedString(displayText, element, density, scale, posScaleText)
                    } else null
                  }
                Box(
                  modifier = Modifier.fillMaxSize().then(bgModifier),
                  contentAlignment = if (isFixedTextBox) boxAlignment else Alignment.Center,
                ) {
                  backLayers.forEach { (layerStyle, dxPx, dyPx) ->
                    if (annotatedDisplay != null) {
                      Text(
                        text = annotatedDisplay,
                        style = layerStyle,
                        softWrap = isFixedTextBox,
                        modifier = textAlignMod.offset { IntOffset(dxPx.roundToInt(), dyPx.roundToInt()) },
                      )
                    } else {
                      Text(
                        text = displayText,
                        style = layerStyle,
                        softWrap = isFixedTextBox,
                        modifier = textAlignMod.offset { IntOffset(dxPx.roundToInt(), dyPx.roundToInt()) },
                      )
                    }
                  }
                  if (outlineStyle != null) {
                    if (annotatedDisplay != null) {
                      Text(
                        text = annotatedDisplay,
                        style = outlineStyle,
                        softWrap = isFixedTextBox,
                        modifier = textAlignMod,
                      )
                    } else {
                      Text(
                        text = displayText,
                        style = outlineStyle,
                        softWrap = isFixedTextBox,
                        modifier = textAlignMod,
                      )
                    }
                  }
                  if (annotatedDisplay != null) {
                    Text(
                      text = annotatedDisplay,
                      style = styled,
                      softWrap = isFixedTextBox,
                      modifier = textAlignMod,
                    )
                  } else {
                    Text(
                      text = displayText,
                      style = styled,
                      softWrap = isFixedTextBox,
                      modifier = textAlignMod,
                    )
                  }
                }
              }
            }
              }
            }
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
  val pts = stroke.points.map { Offset(it.xFraction * w, it.yFraction * h) }
  with(BrushStrokeRenderer) {
    drawBrushStroke(
      points = pts,
      brushKind = stroke.brushKind,
      baseColor = baseColor,
      strokeWidthPx = (stroke.strokeWidthPx * scale).coerceAtLeast(1.5f),
      nibAngleDeg = stroke.nibAngleDeg,
      nibRoundnessPct = stroke.nibRoundnessPct,
    )
  }
}

fun buildComposeShapePath(
  kind: ShapeKind,
  w: Float,
  h: Float,
  cornerRadiusDp: Float,
  sides: Int,
  scale: Float,
): Path? =
  ShapeGeometry.buildComposePath(
    kind = kind,
    w = w,
    h = h,
    cornerRadiusDp = cornerRadiusDp,
    sides = sides,
    scale = scale,
  )

fun DrawScope.drawVectorShape(shape: ShapeElement, scale: Float) {
  val w = size.width
  val h = size.height
  val aPath =
    ShapeGeometry.buildAndroidPath(
      kind = shape.shapeKind,
      w = w,
      h = h,
      cornerRadiusDp = shape.cornerRadiusDp,
      sides = shape.sides,
      scale = scale,
    )
  val cPath =
    aPath?.let {
      ShapeGeometry.buildComposePath(
        kind = shape.shapeKind,
        w = w,
        h = h,
        cornerRadiusDp = shape.cornerRadiusDp,
        sides = shape.sides,
        scale = scale,
      )
    }
  drawVectorShapeWithPaths(shape = shape, scale = scale, builtAndroidPath = aPath, builtPath = cPath)
}

private fun DrawScope.drawVectorShapeWithPaths(
  shape: ShapeElement,
  scale: Float,
  builtAndroidPath: android.graphics.Path?,
  builtPath: Path?,
  draftMode: Boolean = false,
) {
  val w = size.width
  val h = size.height
  val minDim = min(w, h).coerceAtLeast(1f)
  val fillColor =
    if (shape.isFrame) Color(0xFFDBEAFE)
    else parseHexColor(shape.fillColorHex, Color(0xFFCBD5E1))
  val fillBrush =
    if (shape.isFrame) {
      buildElementGradientBrush(listOf(Color(0xFFDBEAFE), Color(0xFF93C5FD)), shape.gradientAngleDeg, shape.isRadialGradient, w, h)
    } else {
      val resolvedStops =
        GradientHelper.resolveStops(shape.fillColorHex, shape.gradientHexEnd, shape.gradientStopsHex, shape.gradientStops)
      resolvedStops?.let {
        buildElementGradientBrushFromStops(
          stops = it,
          vector = GradientHelper.resolveVector(shape.gradientVector, shape.gradientAngleDeg),
          isRadial = GradientHelper.isRadialType(shape.gradientType, shape.isRadialGradient),
          w = w,
          h = h,
          fallback = fillColor,
        )
      }
    }
  val strokeColor = parseHexColor(shape.strokeColorHex, Color(0xFF0F172A))
  val strokePx = shape.strokeWidthDp * 2f * scale
  val hasStroke = shape.strokeWidthDp > 0f
  val effectiveStrokeStyle =
    when (shape.shapeKind) {
      ShapeKind.DASHED_LINE -> StrokeStyle.DASHED
      ShapeKind.DOTTED_LINE -> StrokeStyle.DOTTED
      else -> shape.strokeStyle
    }
  val dashScale = scale.coerceAtLeast(0.4f)
  val pathEffect =
    when (effectiveStrokeStyle) {
      StrokeStyle.SOLID -> null
      StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(22f * dashScale, 12f * dashScale))
      StrokeStyle.SHORT_DASHED -> PathEffect.dashPathEffect(floatArrayOf(10f * dashScale, 8f * dashScale))
      StrokeStyle.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(4f * dashScale, 10f * dashScale))
    }
  val strokeStyle = Stroke(
    width = strokePx,
    cap = if (effectiveStrokeStyle == StrokeStyle.DOTTED) StrokeCap.Round else StrokeCap.Butt,
    join = StrokeJoin.Round,
    pathEffect = pathEffect,
  )

  if (builtPath == null || builtAndroidPath == null) {
    val lineStroke = (shape.strokeWidthDp.coerceAtLeast(4f)) * 2f * scale
    drawLine(
      color = if (!shape.fillColorHex.equals("#00000000", true)) fillColor else strokeColor,
      start = Offset(0f, h / 2f),
      end = Offset(w, h / 2f),
      strokeWidth = lineStroke,
      cap = StrokeCap.Round,
      pathEffect = pathEffect,
    )
    return
  }

  if (shape.shapeKind.isStrokeOnlyLineTool) {
    val lineStroke = (shape.strokeWidthDp.coerceAtLeast(4f)) * 2f * scale
    val lineColor = if (!shape.fillColorHex.equals("#00000000", true)) fillColor else strokeColor
    drawPath(
      path = builtPath,
      color = lineColor,
      style = Stroke(
        width = lineStroke,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
        pathEffect = pathEffect,
      ),
    )
    return
  }

  // Shadows & Advanced Effects behind shape (smart draft mode skips heavy BlurMaskFilter during active gestures)
  drawShapeEffectsBehind(
    shape = shape,
    aPath = builtAndroidPath,
    cPath = builtPath,
    fillColor = fillColor,
    w = w,
    h = h,
    minDim = minDim,
    draftMode = draftMode,
  )

  // Main Shape Fill
  if (!shape.isFrame && GradientHelper.isFreeType(shape.gradientType) && shape.gradientPoints.isNotEmpty()) {
    drawFreeformGradientPath(builtPath, GradientHelper.resolvePoints(shape.gradientPoints), w, h, fillColor)
  } else if (fillBrush != null) {
    drawPath(path = builtPath, brush = fillBrush)
  } else {
    drawPath(path = builtPath, color = fillColor)
  }

  // Front Effect Accents (e.g. Metallic sheen, VHS scan highlight, Laser crisp core)
  drawShapeEffectsOverlay(
    shape = shape,
    cPath = builtPath,
    w = w,
    h = h,
    minDim = minDim,
  )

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
      radius = minDim * 0.09f,
      center = Offset(w * 0.72f, h * 0.30f),
    )
  }
}

private object EffectPaintPool {
  val nativePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
  private val blurCache = android.util.LruCache<Int, android.graphics.BlurMaskFilter>(48)

  fun blurFilterFor(blurPx: Float): android.graphics.BlurMaskFilter {
    val qKey = blurPx.roundToInt().coerceIn(1, 200)
    blurCache.get(qKey)?.let { return it }
    val created = android.graphics.BlurMaskFilter(qKey.toFloat(), android.graphics.BlurMaskFilter.Blur.NORMAL)
    blurCache.put(qKey, created)
    return created
  }

  fun clear() {
    blurCache.evictAll()
  }
}

fun clearRendererEffectCaches() {
  EffectPaintPool.clear()
}

private fun DrawScope.drawShapeEffectsBehind(
  shape: ShapeElement,
  aPath: android.graphics.Path,
  cPath: Path,
  fillColor: Color,
  w: Float,
  h: Float,
  minDim: Float,
  draftMode: Boolean = false,
) {
  val rad = Math.toRadians((-shape.effectDirectionDeg).toDouble())
  fun drawBlurredNative(color: Color, blurPx: Float, dx: Float = 0f, dy: Float = 0f, expandStrokePx: Float = 0f) {
    if (draftMode) {
      // Smart draft mode during active gestures: fast flat offset/glow stand-in (no BlurMaskFilter stall)
      val draftColor = color.copy(alpha = (color.alpha * 0.45f).coerceIn(0.08f, 0.55f))
      translate(left = dx, top = dy) {
        if (expandStrokePx > 0.5f) {
          drawPath(path = cPath, color = draftColor, style = Stroke(width = expandStrokePx, join = StrokeJoin.Round))
        } else {
          drawPath(path = cPath, color = draftColor)
        }
      }
      return
    }
    drawIntoCanvas { canvas ->
      val p = EffectPaintPool.nativePaint
      p.color = color.toArgb()
      if (expandStrokePx > 0.5f) {
        p.style = android.graphics.Paint.Style.FILL_AND_STROKE
        p.strokeWidth = expandStrokePx
        p.strokeJoin = android.graphics.Paint.Join.ROUND
      } else {
        p.style = android.graphics.Paint.Style.FILL
      }
      p.maskFilter = if (blurPx >= 0.8f) EffectPaintPool.blurFilterFor(blurPx) else null
      val nc = canvas.nativeCanvas
      nc.save()
      nc.translate(dx, dy)
      nc.drawPath(aPath, p)
      nc.restore()
      p.maskFilter = null
    }
  }

  when (shape.effect) {
    ElementEffect.NONE -> Unit

    ElementEffect.DROP_SHADOW -> {
      val dist = (shape.effectOffset / 100f) * minDim * 0.28f
      val dx = (cos(rad) * dist).toFloat()
      val dy = (sin(rad) * dist).toFloat()
      val blurPx = (shape.effectBlur / 100f) * minDim * 0.20f
      val alpha = (shape.effectTransparency / 100f).coerceIn(0f, 1f)
      val c = parseHexColor(shape.effectColorHex, Color.Black).copy(alpha = alpha)
      drawBlurredNative(c, blurPx, dx, dy)
    }

    ElementEffect.GLOW -> {
      val intensity = (shape.effectIntensity / 100f).coerceIn(0.05f, 1f)
      val glowColor = parseHexColor(shape.effectColorHex, Color.Black)
      val blurR = (intensity * minDim * 0.24f).coerceAtLeast(2f)
      drawBlurredNative(glowColor.copy(alpha = (0.35f + intensity * 0.45f).coerceIn(0.15f, 0.9f)), blurR, expandStrokePx = intensity * minDim * 0.08f)
    }

    ElementEffect.ECHO -> {
      val dist = (shape.effectOffset / 100f) * minDim * 0.30f
      val dx = (cos(rad) * dist).toFloat()
      val dy = (sin(rad) * dist).toFloat()
      val echoColor = parseHexColor(shape.effectColorHex, fillColor)
      translate(left = dx * 2f, top = dy * 2f) {
        drawPath(path = cPath, color = echoColor.copy(alpha = 0.25f))
      }
      translate(left = dx, top = dy) {
        drawPath(path = cPath, color = echoColor.copy(alpha = 0.55f))
      }
    }

    ElementEffect.GLITCH -> {
      val dist = (shape.effectOffset / 100f) * minDim * 0.26f
      val dx = (cos(rad) * dist).toFloat()
      val dy = (sin(rad) * dist).toFloat()
      val colorA = parseHexColor(shape.effectColorHex, Color(0xFFFF00FF))
      val colorB = parseHexColor(shape.effectSecondaryColorHex, Color(0xFF00FFFF))
      translate(left = -dx, top = -dy) {
        drawPath(path = cPath, color = colorB.copy(alpha = 0.88f))
      }
      translate(left = dx, top = dy) {
        drawPath(path = cPath, color = colorA.copy(alpha = 0.88f))
      }
    }

    ElementEffect.NEON -> {
      val c = parseHexColor(shape.effectColorHex, Color(0xFFEC4899))
      drawBlurredNative(c.copy(alpha = 0.72f), minDim * 0.16f, expandStrokePx = minDim * 0.06f)
    }

    ElementEffect.RADIOACTIVE -> {
      val c = if (shape.effectColorHex != "#000000") parseHexColor(shape.effectColorHex, Color(0xFFA3E635)) else Color(0xFFA3E635)
      drawBlurredNative(c.copy(alpha = 0.85f), minDim * 0.18f, expandStrokePx = minDim * 0.08f)
      drawPath(path = cPath, color = Color(0xFFBEF264), style = Stroke(width = (minDim * 0.035f).coerceAtLeast(1.5f)))
    }

    ElementEffect.RETRO -> {
      val step1 = minDim * 0.065f
      val step2 = minDim * 0.13f
      translate(left = step2, top = step2) {
        drawPath(path = cPath, color = Color(0xFFEF4444).copy(alpha = 0.85f))
      }
      translate(left = step1, top = step1) {
        drawPath(path = cPath, color = Color(0xFFF59E0B).copy(alpha = 0.90f))
      }
    }

    ElementEffect.MIDNIGHT -> {
      val c = if (shape.effectColorHex != "#000000") parseHexColor(shape.effectColorHex, Color(0xFF312E81)) else Color(0xFF312E81)
      drawBlurredNative(c.copy(alpha = 0.82f), minDim * 0.16f, dx = minDim * 0.03f, dy = minDim * 0.05f, expandStrokePx = minDim * 0.04f)
      drawPath(path = cPath, color = Color(0xFF6366F1).copy(alpha = 0.65f), style = Stroke(width = (minDim * 0.03f).coerceAtLeast(1.5f)))
    }

    ElementEffect.MALIBU -> {
      val shift = minDim * 0.055f
      drawBlurredNative(Color(0xFF2DD4BF).copy(alpha = 0.72f), minDim * 0.08f, dx = -shift, dy = -shift)
      drawBlurredNative(Color(0xFFFB7185).copy(alpha = 0.72f), minDim * 0.08f, dx = shift, dy = shift)
    }

    ElementEffect.CHROMA -> {
      val s = minDim * 0.055f
      translate(left = -s, top = -s * 0.4f) { drawPath(path = cPath, color = Color(0xFF06B6D4).copy(alpha = 0.82f)) }
      translate(left = 0f, top = s * 0.7f) { drawPath(path = cPath, color = Color(0xFFFACC15).copy(alpha = 0.78f)) }
      translate(left = s, top = -s * 0.4f) { drawPath(path = cPath, color = Color(0xFFEC4899).copy(alpha = 0.82f)) }
    }

    ElementEffect.DIGITAL -> {
      val s = minDim * 0.06f
      translate(left = -s, top = 0f) { drawPath(path = cPath, color = Color(0xFF22D3EE).copy(alpha = 0.88f)) }
      translate(left = s, top = s * 0.6f) { drawPath(path = cPath, color = Color(0xFF8B5CF6).copy(alpha = 0.88f)) }
    }

    ElementEffect.AURA -> {
      drawBlurredNative(Color(0xFFA855F7).copy(alpha = 0.55f), minDim * 0.22f, dx = -minDim * 0.03f, dy = -minDim * 0.03f, expandStrokePx = minDim * 0.07f)
      drawBlurredNative(Color(0xFF38BDF8).copy(alpha = 0.52f), minDim * 0.18f, dx = minDim * 0.03f, dy = minDim * 0.03f, expandStrokePx = minDim * 0.05f)
    }

    ElementEffect.VHS -> {
      val sx = minDim * 0.075f
      val sy = minDim * 0.025f
      translate(left = -sx, top = sy) { drawPath(path = cPath, color = Color(0xFFF43F5E).copy(alpha = 0.86f)) }
      translate(left = sx, top = -sy) { drawPath(path = cPath, color = Color(0xFF22D3EE).copy(alpha = 0.86f)) }
    }

    ElementEffect.SUNSET -> {
      drawBlurredNative(Color(0xFF9333EA).copy(alpha = 0.55f), minDim * 0.18f, dx = minDim * 0.04f, dy = minDim * 0.07f)
      drawBlurredNative(Color(0xFFF43F5E).copy(alpha = 0.65f), minDim * 0.12f, dx = minDim * 0.02f, dy = minDim * 0.03f)
      drawBlurredNative(Color(0xFFF59E0B).copy(alpha = 0.72f), minDim * 0.08f, dx = -minDim * 0.02f, dy = -minDim * 0.02f)
    }

    ElementEffect.METALLIC -> {
      drawBlurredNative(Color.Black.copy(alpha = 0.32f), minDim * 0.10f, dx = minDim * 0.03f, dy = minDim * 0.05f)
    }

    ElementEffect.LASER -> {
      val c = if (shape.effectColorHex != "#000000") parseHexColor(shape.effectColorHex, Color(0xFFEC4899)) else Color(0xFFEC4899)
      drawBlurredNative(c.copy(alpha = 0.90f), minDim * 0.20f, expandStrokePx = minDim * 0.08f)
    }

    else -> {
      drawBlurredNative(Color.Black.copy(alpha = 0.22f), minDim * 0.08f, dx = minDim * 0.03f, dy = minDim * 0.04f)
    }
  }
}

private fun DrawScope.drawShapeEffectsOverlay(
  shape: ShapeElement,
  cPath: Path,
  w: Float,
  h: Float,
  minDim: Float,
) {
  when (shape.effect) {
    ElementEffect.METALLIC -> {
      val sheenBrush = Brush.linearGradient(
        colors = listOf(
          Color.White.copy(alpha = 0.52f),
          Color.Transparent,
          Color(0xFF94A3B8).copy(alpha = 0.30f),
          Color.White.copy(alpha = 0.38f),
        ),
        start = Offset(0f, 0f),
        end = Offset(w, h),
      )
      drawPath(path = cPath, brush = sheenBrush)
      drawPath(path = cPath, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = (minDim * 0.025f).coerceAtLeast(1.2f)))
    }
    ElementEffect.LASER -> {
      drawPath(path = cPath, color = Color.White.copy(alpha = 0.92f), style = Stroke(width = (minDim * 0.032f).coerceAtLeast(1.5f)))
    }
    ElementEffect.DIGITAL, ElementEffect.VHS -> {
      drawPath(path = cPath, color = Color.White.copy(alpha = 0.24f), style = Stroke(width = (minDim * 0.02f).coerceAtLeast(1f)))
    }
    else -> Unit
  }
}

private fun normalizeComposePathToBox(path: Path, w: Float, h: Float) {
  val aPath = path.asAndroidPath()
  val pm = android.graphics.PathMeasure(aPath, false)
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
    val matrix = android.graphics.Matrix().apply {
      setTranslate(-minX, -minY)
      postScale(w / bw, h / bh)
    }
    aPath.transform(matrix)
  }
}

private fun buildComposeStarPath(w: Float, h: Float, points: Int, innerRatio: Float = 0.42f): Path {
  val pts = TightShapeGeometry.starFractions(points, innerRatio)
  return Path().apply {
    pts.forEachIndexed { i, (fx, fy) ->
      val px = fx * w
      val py = fy * h
      if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
  }
}

private fun buildComposePolygonPath(w: Float, h: Float, sides: Int): Path {
  val pts = TightShapeGeometry.polygonFractions(sides)
  return Path().apply {
    pts.forEachIndexed { i, (fx, fy) ->
      val px = fx * w
      val py = fy * h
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

private fun buildElementGradientBrushFromStops(
  stops: List<GradientStop>,
  vector: List<Float>,
  isRadial: Boolean,
  w: Float,
  h: Float,
  fallback: Color,
): Brush {
  val expanded = GradientHelper.expandStops(stops)
  val colorStops: Array<Pair<Float, Color>> =
    if (expanded.size >= 2) {
      expanded.map {
        it.offset.coerceIn(0f, 1f) to
          parseHexColor(it.colorHex, fallback).copy(alpha = (it.alpha / 100f).coerceIn(0f, 1f))
      }.toTypedArray()
    } else {
      val single = expanded.firstOrNull()?.let {
        parseHexColor(it.colorHex, fallback).copy(alpha = (it.alpha / 100f).coerceIn(0f, 1f))
      } ?: fallback
      arrayOf(0f to single, 1f to single)
    }
  val safeW = w.coerceAtLeast(1f)
  val safeH = h.coerceAtLeast(1f)
  val v = if (vector.size >= 4) vector else GradientHelper.DEFAULT_VECTOR
  val ax = v[0] * safeW
  val ay = v[1] * safeH
  val bx = v[2] * safeW
  val by = v[3] * safeH
  if (isRadial) {
    val radius = kotlin.math.hypot(bx - ax, by - ay).coerceAtLeast(1f)
    return Brush.radialGradient(
      colorStops = colorStops,
      center = Offset(ax, ay),
      radius = radius,
    )
  }
  return Brush.linearGradient(
    colorStops = colorStops,
    start = Offset(ax, ay),
    end = Offset(bx, by),
  )
}

private fun DrawScope.drawFreeformGradientPath(
  path: Path,
  points: List<GradientPoint>,
  w: Float,
  h: Float,
  fallback: Color,
) {
  if (points.isEmpty()) {
    drawPath(path = path, color = fallback)
    return
  }
  val safeW = w.coerceAtLeast(1f)
  val safeH = h.coerceAtLeast(1f)
  val baseDim = max(safeW, safeH)
  drawIntoCanvas { canvas ->
    canvas.save()
    canvas.clipPath(path)
    val baseColor = parseHexColor(points.first().colorHex, fallback)
    drawRect(color = baseColor, topLeft = Offset.Zero, size = Size(safeW, safeH))
    points.forEach { q ->
      val col = parseHexColor(q.colorHex, fallback)
      val alphaF = (q.alpha / 100f).coerceIn(0f, 1f)
      val cx = q.x.coerceIn(0f, 1f) * safeW
      val cy = q.y.coerceIn(0f, 1f) * safeH
      val r = (q.radius.coerceIn(0.15f, 1.5f) * baseDim).coerceAtLeast(1f)
      drawRect(
        brush = Brush.radialGradient(
          colorStops = arrayOf(
            0f to col.copy(alpha = alphaF),
            1f to col.copy(alpha = 0f),
          ),
          center = Offset(cx, cy),
          radius = r,
        ),
        topLeft = Offset.Zero,
        size = Size(safeW, safeH),
      )
    }
    canvas.restore()
  }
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
  val gradStops =
    if (fillColor != null && pathEl.fillColorHex != null) {
      GradientHelper.resolveStops(pathEl.fillColorHex, pathEl.gradientHexEnd, pathEl.gradientStopsHex, pathEl.gradientStops)
    } else null
  val fillBrush =
    gradStops?.let {
      buildElementGradientBrushFromStops(
        stops = it,
        vector = GradientHelper.resolveVector(pathEl.gradientVector, pathEl.gradientAngleDeg),
        isRadial = GradientHelper.isRadialType(pathEl.gradientType, pathEl.isRadialGradient),
        w = w,
        h = h,
        fallback = fillColor ?: Color(0xFF4F46E5),
      )
    }

  val strokeColor = parseHexColor(pathEl.strokeColorHex, Color(0xFF0F172A))
  val strokePx = (pathEl.strokeWidthDp * 2f * scale).coerceAtLeast(if (fillColor == null) 2f else 0f)
  val pathEffect =
    when (pathEl.strokeStyle) {
      StrokeStyle.SOLID -> null
      StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(22f * scale.coerceAtLeast(0.4f), 12f * scale.coerceAtLeast(0.4f)))
      StrokeStyle.SHORT_DASHED -> PathEffect.dashPathEffect(floatArrayOf(10f * scale.coerceAtLeast(0.4f), 8f * scale.coerceAtLeast(0.4f)))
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
    if (GradientHelper.isFreeType(pathEl.gradientType) && pathEl.gradientPoints.isNotEmpty()) {
      drawFreeformGradientPath(path, GradientHelper.resolvePoints(pathEl.gradientPoints), w, h, fillColor)
    } else if (fillBrush != null) {
      drawPath(path = path, brush = fillBrush)
    } else {
      drawPath(path = path, color = fillColor)
    }
  }
  if (pathEl.strokeWidthDp > 0f || !pathEl.isClosed || fillColor == null) {
    val ribbonPath =
      if (compoundD.isNullOrBlank() && pathEl.widthProfile.isNotEmpty() && strokePx > 0.2f) {
        VariableWidthHelper.buildRibbonComposePath(
          nodes = pathEl.nodes,
          isClosed = pathEl.isClosed,
          width = w,
          height = h,
          baseStrokeWidthPx = strokePx,
          profile = pathEl.widthProfile,
        )
      } else null
    if (ribbonPath != null) {
      drawPath(path = ribbonPath, color = strokeColor)
    } else {
      drawPath(path = path, color = strokeColor, style = strokeStyle)
    }
  }
}
