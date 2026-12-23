package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrushCategory
import com.example.model.BrushKind
import com.example.model.parseHexColor
import com.example.ui.components.BrushStrokeRenderer
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private val BRUSH_SWATCH_COLORS =
  listOf(
    "#0B1220",
    "#FFFFFF",
    "#EF4444",
    "#F97316",
    "#F5B400",
    "#22C55E",
    "#06B6D4",
  )

private val BRUSH_EXTRA_COLORS =
  listOf(
    "#4F46E5",
    "#A855F7",
    "#EC4899",
    "#14B8A6",
    "#64748B",
    "#78350F",
    "#000000",
  )

private val NeoInk = RetroBtnInk
private val NeoYellow = RetroActiveBottom
private val NeoPaper = RetroPanelTop
private val NeoSubtle = RetroWell

@Composable
fun NeoBrushStudioPanel(
  activeBrush: BrushKind?,
  isEraserActive: Boolean,
  showCustomizeOptions: Boolean,
  brushColorHex: String,
  brushStrokeWidthPx: Float,
  brushNibAngleDeg: Float,
  brushNibRoundnessPct: Float,
  onSelectBrush: (BrushKind) -> Unit,
  onSelectEraser: (Boolean) -> Unit,
  onToggleCustomizeOptions: () -> Unit,
  onCloseCustomizeOptions: () -> Unit,
  onResetBrush: () -> Unit,
  onSetColor: (String) -> Unit,
  onSetWidth: (Float) -> Unit,
  onSetNibAngle: (Float) -> Unit,
  onSetNibRoundness: (Float) -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember(activeBrush) {
    mutableStateOf(activeBrush?.category ?: BrushCategory.ARTISTIC)
  }
  var showCustomColorRow by remember { mutableStateOf(false) }
  val activeColor = parseHexColor(brushColorHex, NeoInk)
  val presets = remember(selectedCategory) {
    BrushKind.entries.filter { it.category == selectedCategory }
  }
  val displayBrush = activeBrush ?: presets.firstOrNull() ?: BrushKind.PEN

  Column(
    modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Optional floating brush options card (dial + nib angle/roundness)
    AnimatedVisibility(visible = showCustomizeOptions && !isEraserActive) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 8.dp)
            .padding(12.dp)
            .testTag("brush_customize_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${displayBrush.category.label} BRUSH OPTIONS".uppercase(),
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = RetroLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            NeoEdButton(
              onClick = onResetBrush,
              cornerRadius = 10.dp,
              shadowHeight = 2.dp,
              modifier = Modifier.height(30.dp).testTag("brush_options_reset"),
            ) {
              Text(
                text = "RESET",
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.4.sp,
                color = RetroBtnInk,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
            }
            NeoEdButton(
              onClick = onCloseCustomizeOptions,
              backgroundColor = RetroPuBottom,
              cornerRadius = 10.dp,
              shadowHeight = 2.dp,
              modifier = Modifier.height(30.dp).testTag("brush_options_close"),
            ) {
              Text(
                text = "OK",
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                color = RetroPuInk,
                modifier = Modifier.padding(horizontal = 10.dp),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          NibAngleRoundnessDial(
            angleDeg = brushNibAngleDeg,
            roundnessPct = brushNibRoundnessPct,
            color = activeColor,
            onAngleChange = onSetNibAngle,
            onRoundnessChange = onSetNibRoundness,
            modifier = Modifier.size(76.dp).testTag("brush_nib_dial"),
          )

          ThreeNibOptionsPreview(
            angleDeg = brushNibAngleDeg,
            roundnessPct = brushNibRoundnessPct,
            sizePt = brushStrokeWidthPx,
            widthMultiplier = displayBrush.widthMultiplier,
            color = activeColor,
            modifier =
              Modifier.weight(1f)
                .height(76.dp)
                .softWellSurface(cornerRadius = 10.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("brush_three_nib_preview"),
          )
        }

        BrushOptionSliderRow(
          label = "ANGLE",
          valueText = "${brushNibAngleDeg.roundToInt()}°",
          value = brushNibAngleDeg,
          range = -180f..180f,
          onValueChange = onSetNibAngle,
          testTag = "brush_angle_slider",
        )
        BrushOptionSliderRow(
          label = "ROUNDNESS",
          valueText = "${brushNibRoundnessPct.roundToInt()}%",
          value = brushNibRoundnessPct,
          range = 1f..100f,
          onValueChange = onSetNibRoundness,
          testTag = "brush_roundness_slider",
        )
        BrushOptionSliderRow(
          label = "SIZE",
          valueText = "${brushStrokeWidthPx.roundToInt()} pt",
          value = brushStrokeWidthPx,
          range = 1f..100f,
          onValueChange = onSetWidth,
          testTag = "brush_size_slider",
        )
      }
    }

    // Main Retro Brush Panel (.bp)
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 10.dp)
          .padding(10.dp)
          .testTag("neo_brush_studio_panel"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Row 1: 4 category tabs + orange Done button (.dn)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        BrushCategory.entries.forEach { cat ->
          val isSelected = !isEraserActive && selectedCategory == cat
          NeoEdButton(
            onClick = {
              selectedCategory = cat
              val target = BrushKind.entries.firstOrNull { it.category == cat } ?: BrushKind.PEN
              if (activeBrush?.category != cat || isEraserActive) {
                onSelectBrush(target)
              }
            },
            backgroundColor = if (isSelected) RetroActiveBottom else RetroBtnTop,
            cornerRadius = 10.dp,
            shadowHeight = if (isSelected) 0.dp else 2.dp,
            modifier =
              Modifier.weight(1f)
                .height(38.dp)
                .testTag("brush_cat_${cat.name.lowercase()}"),
          ) {
            Text(
              text = cat.label.uppercase(),
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 8.5.sp,
              letterSpacing = (-0.2).sp,
              color = if (isSelected) RetroActiveInk else RetroBtnInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 2.dp),
            )
          }
        }

        NeoEdButton(
          onClick = onDone,
          backgroundColor = RetroPuBottom,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
          modifier = Modifier.width(74.dp).height(38.dp).testTag("brush_done_button"),
        ) {
          Text(
            text = "✓ DONE",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            letterSpacing = 0.2.sp,
            color = RetroPuInk,
            maxLines = 1,
          )
        }
      }

      // Row 2: 3 wave preview presets + Options + Eraser
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        presets.take(3).forEach { preset ->
          val selected = !isEraserActive && activeBrush == preset
          NeoEdButton(
            onClick = { onSelectBrush(preset) },
            backgroundColor = if (selected) RetroActiveBottom else RetroBtnTop,
            cornerRadius = 10.dp,
            shadowHeight = if (selected) 0.dp else 2.dp,
            modifier = Modifier.weight(1f).height(50.dp).testTag("brush_preset_${preset.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.SpaceBetween,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                val previewPts =
                  (0..28).map { idx ->
                    val t = idx / 28f
                    Offset(size.width * (0.06f + 0.88f * t), size.height * (0.55f - 0.30f * sin(t * 2f * PI.toFloat())))
                  }
                with(BrushStrokeRenderer) {
                  drawBrushStroke(
                    points = previewPts,
                    brushKind = preset,
                    baseColor = if (preset == BrushKind.HIGHLIGHTER) Color(0xFFEAB308) else Color.Black,
                    strokeWidthPx = 6f,
                    nibAngleDeg = if (selected) brushNibAngleDeg else preset.defaultNibAngleDeg,
                    nibRoundnessPct = if (selected) brushNibRoundnessPct else preset.defaultNibRoundnessPct,
                  )
                }
              }
              Text(
                text = preset.label.uppercase(),
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = (-0.1).sp,
                color = if (selected) RetroActiveInk else RetroBtnInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        NeoEdButton(
          onClick = onToggleCustomizeOptions,
          backgroundColor = if (showCustomizeOptions && !isEraserActive) RetroActiveBottom else RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = if (showCustomizeOptions && !isEraserActive) 0.dp else 2.dp,
          modifier = Modifier.weight(0.85f).height(50.dp).testTag("brush_customize_button"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "⚙",
              fontSize = 13.sp,
              color = if (showCustomizeOptions && !isEraserActive) RetroActiveInk else RetroBtnInk,
            )
            Text(
              text = "OPTIONS",
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 8.sp,
              letterSpacing = (-0.2).sp,
              color = if (showCustomizeOptions && !isEraserActive) RetroActiveInk else RetroBtnInk,
              maxLines = 1,
            )
          }
        }

        NeoEdButton(
          onClick = { onSelectEraser(!isEraserActive) },
          backgroundColor = if (isEraserActive) RetroActiveBottom else RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = if (isEraserActive) 0.dp else 2.dp,
          modifier = Modifier.weight(0.85f).height(50.dp).testTag("brush_eraser_button"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "⌫",
              fontSize = 13.sp,
              color = if (isEraserActive) RetroActiveInk else RetroBtnInk,
            )
            Text(
              text = "ERASER",
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 8.sp,
              letterSpacing = (-0.2).sp,
              color = if (isEraserActive) RetroActiveInk else RetroBtnInk,
              maxLines = 1,
            )
          }
        }
      }

      // Inline Size option now lives directly in the Calligraphic Brush Options card above.

      // Row 3: 7 circular 30dp color dots + conic-gradient custom dot (.dots)
      if (!isEraserActive) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BRUSH_SWATCH_COLORS.forEach { hex ->
            val isSelected = brushColorHex.equals(hex, ignoreCase = true)
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(40.dp)
                  .clickable { onSetColor(hex) }
                  .testTag("brush_color_${hex.removePrefix("#")}"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .then(
                      if (isSelected) {
                        Modifier.border(3.dp, RetroFocusAmber, CircleShape).padding(3.dp)
                      } else {
                        Modifier
                      }
                    )
                    .clip(CircleShape)
                    .background(parseHexColor(hex, NeoInk))
                    .border(2.dp, RetroSwatchBorder, CircleShape),
              )
            }
          }

          val isCustomColor = BRUSH_SWATCH_COLORS.none { it.equals(brushColorHex, ignoreCase = true) }
          Box(
            modifier =
              Modifier.weight(1f)
                .height(40.dp)
                .clickable { showCustomColorRow = !showCustomColorRow }
                .testTag("brush_color_custom_toggle"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(30.dp)
                  .then(
                    if (isCustomColor) {
                      Modifier.border(3.dp, RetroFocusAmber, CircleShape).padding(3.dp)
                    } else {
                      Modifier
                    }
                  )
                  .clip(CircleShape)
                  .background(
                    androidx.compose.ui.graphics.Brush.sweepGradient(
                      listOf(
                        Color(0xFFFF0000),
                        Color(0xFFFFFF00),
                        Color(0xFF00FF00),
                        Color(0xFF00FFFF),
                        Color(0xFF0000FF),
                        Color(0xFFFF00FF),
                        Color(0xFFFF0000),
                      )
                    )
                  )
                  .border(2.dp, RetroSwatchBorder, CircleShape),
            )
          }
        }

        AnimatedVisibility(visible = showCustomColorRow) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BRUSH_EXTRA_COLORS.forEach { hex ->
              val isSelected = brushColorHex.equals(hex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.weight(1f)
                    .height(36.dp)
                    .clickable {
                      onSetColor(hex)
                      showCustomColorRow = false
                    },
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.size(26.dp)
                      .then(
                        if (isSelected) Modifier.border(2.5.dp, RetroFocusAmber, CircleShape).padding(2.dp)
                        else Modifier
                      )
                      .clip(CircleShape)
                      .background(parseHexColor(hex, NeoInk))
                      .border(2.dp, RetroSwatchBorder, CircleShape),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ThreeNibOptionsPreview(
  angleDeg: Float,
  roundnessPct: Float,
  sizePt: Float,
  widthMultiplier: Float,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val roundFrac = (roundnessPct.coerceIn(1f, 100f) / 100f)
    val baseScaled =
      ((sizePt * widthMultiplier).coerceIn(1f, 100f) / 100f * size.minDimension * 0.96f)
        .coerceIn(6f, size.minDimension * 0.96f)
    val scales = floatArrayOf(0.55f, 1.0f, 0.55f)
    val alphas = floatArrayOf(0.42f, 1.0f, 0.42f)
    val centers = floatArrayOf(size.width * 0.20f, size.width * 0.50f, size.width * 0.80f)
    val cy = size.height * 0.5f

    for (i in 0..2) {
      val cx = centers[i]
      val w = (baseScaled * scales[i]).coerceAtLeast(4f)
      val h = (w * roundFrac).coerceAtLeast(1.8f)
      rotate(degrees = -angleDeg, pivot = Offset(cx, cy)) {
        drawOval(
          color = color.copy(alpha = alphas[i]),
          topLeft = Offset(cx - w / 2f, cy - h / 2f),
          size = Size(w, h),
        )
      }
    }
  }
}

@Composable
private fun BrushOptionSliderRow(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(36.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = label,
      fontFamily = NeoEdSpaceMono,
      fontWeight = FontWeight.Bold,
      fontSize = 9.5.sp,
      letterSpacing = 0.4.sp,
      color = RetroLabel,
      maxLines = 1,
      modifier = Modifier.width(66.dp),
    )
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      colors =
        SliderDefaults.colors(
          thumbColor = RetroPuBottom,
          activeTrackColor = RetroPuBottom,
          inactiveTrackColor = RetroWell,
        ),
      modifier = Modifier.weight(1f).testTag(testTag),
    )
    Box(
      modifier = Modifier.width(56.dp).softWellSurface(cornerRadius = 8.dp).padding(vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = valueText,
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        color = RetroBtnInk,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun NibAngleRoundnessDial(
  angleDeg: Float,
  roundnessPct: Float,
  color: Color,
  onAngleChange: (Float) -> Unit,
  onRoundnessChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = SoftWell,
    border = BorderStroke(1.dp, SoftHairline),
    modifier =
      modifier.pointerInput(Unit) {
        detectDragGestures { change, _ ->
          change.consume()
          val cx = size.width / 2f
          val cy = size.height / 2f
          val dx = change.position.x - cx
          val dy = change.position.y - cy
          val dist = hypot(dx, dy)
          if (dist > 4f) {
            // Illustrator CCW angle convention: upper-right is +45 deg, lower-right is -45 deg
            val newAngle = Math.toDegrees(atan2(-dy.toDouble(), dx.toDouble())).toFloat().coerceIn(-180f, 180f)
            onAngleChange(newAngle)
          }
          val maxR = (size.width.coerceAtMost(size.height) / 2f).coerceAtLeast(1f)
          val pct = ((dist / maxR) * 100f).coerceIn(1f, 100f)
          onRoundnessChange(pct)
        }
      },
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val r = size.minDimension / 2f
      val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
      drawLine(Color(0xFFCBD5E1), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1f, pathEffect = dash)
      drawLine(Color(0xFFCBD5E1), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 1f, pathEffect = dash)
      drawCircle(Color(0xFFE2E8F0), radius = r * 0.92f, center = Offset(cx, cy), style = Stroke(1.2f))

      val ovalW = r * 1.65f
      val ovalH = (ovalW * (roundnessPct.coerceIn(1f, 100f) / 100f)).coerceAtLeast(2.5f)
      rotate(degrees = -angleDeg, pivot = Offset(cx, cy)) {
        drawOval(
          color = color.copy(alpha = 0.22f),
          topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
          size = Size(ovalW, ovalH),
        )
        drawOval(
          color = NeoInk,
          topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
          size = Size(ovalW, ovalH),
          style = Stroke(width = 2f),
        )
        // Angle axis arrow
        drawLine(Color(0xFF4F46E5), Offset(cx - ovalW / 2f, cy), Offset(cx + ovalW / 2f, cy), strokeWidth = 2f)
      }
      val rad = -angleDeg * (PI.toFloat() / 180f)
      val handleX = cx + cos(rad) * (ovalW / 2f)
      val handleY = cy + sin(rad) * (ovalW / 2f)
      drawCircle(NeoYellow, radius = 5f, center = Offset(handleX, handleY))
      drawCircle(NeoInk, radius = 5f, center = Offset(handleX, handleY), style = Stroke(1.5f))
    }
  }
}
