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
    "#0F172A",
    "#FFFFFF",
    "#EF4444",
    "#F97316",
    "#EAB308",
    "#22C55E",
    "#06B6D4",
    "#4F46E5",
    "#A855F7",
    "#EC4899",
  )

private val NeoInk = Color(0xFF0F172A)
private val NeoYellow = Color(0xFFFFD600)
private val NeoPaper = Color(0xFFFFFFFF)
private val NeoSubtle = Color(0xFFF3F4F6)

@Composable
fun NeoBrushStudioPanel(
  activeBrush: BrushKind?,
  isEraserActive: Boolean,
  brushColorHex: String,
  brushStrokeWidthPx: Float,
  brushNibAngleDeg: Float,
  brushNibRoundnessPct: Float,
  onSelectBrush: (BrushKind) -> Unit,
  onSelectEraser: (Boolean) -> Unit,
  onSetColor: (String) -> Unit,
  onSetWidth: (Float) -> Unit,
  onSetNibAngle: (Float) -> Unit,
  onSetNibRoundness: (Float) -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedCategory by remember(activeBrush) {
    mutableStateOf(activeBrush?.category ?: BrushCategory.CALLIGRAPHIC)
  }
  var showCustomizeOptions by remember { mutableStateOf(false) }
  val activeColor = parseHexColor(brushColorHex, NeoInk)
  val presets = remember(selectedCategory) {
    BrushKind.entries.filter { it.category == selectedCategory }
  }
  val displayBrush = activeBrush ?: presets.firstOrNull() ?: BrushKind.PEN

  Column(
    modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    AnimatedVisibility(visible = showCustomizeOptions && !isEraserActive) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = NeoPaper,
        border = BorderStroke(2.dp, NeoInk),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().testTag("brush_customize_panel"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${displayBrush.category.label} Brush Options",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = NeoInk,
            )
            Surface(
              onClick = { showCustomizeOptions = false },
              shape = CircleShape,
              color = NeoSubtle,
              border = BorderStroke(1.5.dp, NeoInk),
              modifier = Modifier.minimumInteractiveComponentSize().size(32.dp).testTag("brush_options_close"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, contentDescription = "Close brush options", tint = NeoInk, modifier = Modifier.size(16.dp))
              }
            }
          }

          // Top Illustrator-style preview row: live rotated nib diagram + horizontal stroke preview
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
              modifier = Modifier.size(84.dp).testTag("brush_nib_dial"),
            )

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFFFAFAFA),
              border = BorderStroke(1.5.dp, NeoInk),
              modifier = Modifier.weight(1f).height(84.dp),
            ) {
              Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
                val pts =
                  (0..24).map { idx ->
                    val t = idx / 24f
                    val x = size.width * (0.04f + 0.92f * t)
                    val y = size.height * (0.5f - 0.24f * sin(t * 2f * PI.toFloat()))
                    Offset(x, y)
                  }
                with(BrushStrokeRenderer) {
                  drawBrushStroke(
                    points = pts,
                    brushKind = displayBrush,
                    baseColor = activeColor,
                    strokeWidthPx = (brushStrokeWidthPx * 0.72f).coerceIn(3f, 26f),
                    nibAngleDeg = brushNibAngleDeg,
                    nibRoundnessPct = brushNibRoundnessPct,
                  )
                }
              }
            }
          }

          BrushOptionSliderRow(
            label = "Angle",
            valueText = "${brushNibAngleDeg.roundToInt()}°",
            value = brushNibAngleDeg,
            range = -180f..180f,
            onValueChange = onSetNibAngle,
            testTag = "brush_angle_slider",
          )
          BrushOptionSliderRow(
            label = "Roundness",
            valueText = "${brushNibRoundnessPct.roundToInt()}%",
            value = brushNibRoundnessPct,
            range = 5f..100f,
            onValueChange = onSetNibRoundness,
            testTag = "brush_roundness_slider",
          )
          BrushOptionSliderRow(
            label = "Size",
            valueText = "${brushStrokeWidthPx.roundToInt()} pt",
            value = brushStrokeWidthPx,
            range = 2f..72f,
            onValueChange = onSetWidth,
            testTag = "brush_size_slider",
          )
        }
      }
    }

    // Main floating Brush dock
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = NeoPaper,
      border = BorderStroke(2.dp, NeoInk),
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().testTag("neo_brush_studio_panel"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Row 1: Category tabs + Done button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            BrushCategory.entries.forEach { cat ->
              val isSelected = !isEraserActive && selectedCategory == cat
              Surface(
                onClick = {
                  selectedCategory = cat
                  val target = BrushKind.entries.firstOrNull { it.category == cat } ?: BrushKind.PEN
                  if (activeBrush?.category != cat || isEraserActive) {
                    onSelectBrush(target)
                  }
                },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) NeoYellow else NeoSubtle,
                border = BorderStroke(if (isSelected) 2.dp else 1.2.dp, NeoInk),
                modifier = Modifier.height(40.dp).minimumInteractiveComponentSize().testTag("brush_cat_${cat.name.lowercase()}"),
              ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                  Text(
                    text = cat.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    ),
                    color = NeoInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          Surface(
            onClick = onDone,
            shape = RoundedCornerShape(10.dp),
            color = NeoInk,
            modifier = Modifier.height(40.dp).minimumInteractiveComponentSize().testTag("brush_done_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
              Text("Done", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
          }
        }

        // Row 2: Live preview brush tiles for the active category + Customize + Eraser
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          presets.forEach { preset ->
            val selected = !isEraserActive && activeBrush == preset
            Surface(
              onClick = { onSelectBrush(preset) },
              shape = RoundedCornerShape(12.dp),
              color = if (selected) NeoYellow.copy(alpha = 0.35f) else Color(0xFFFAFAFA),
              border = BorderStroke(if (selected) 2.2.dp else 1.2.dp, if (selected) NeoInk else Color(0xFFCBD5E1)),
              modifier = Modifier.width(86.dp).height(52.dp).testTag("brush_preset_${preset.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(24.dp)) {
                  val previewPts =
                    (0..14).map { idx ->
                      val t = idx / 14f
                      Offset(size.width * (0.08f + 0.84f * t), size.height * (0.5f - 0.25f * sin(t * 2f * PI.toFloat())))
                    }
                  with(BrushStrokeRenderer) {
                    drawBrushStroke(
                      points = previewPts,
                      brushKind = preset,
                      baseColor = if (preset.category == BrushCategory.ARTISTIC && preset == BrushKind.HIGHLIGHTER) Color(0xFFEAB308) else NeoInk,
                      strokeWidthPx = 7f,
                      nibAngleDeg = if (selected) brushNibAngleDeg else preset.defaultNibAngleDeg,
                      nibRoundnessPct = if (selected) brushNibRoundnessPct else preset.defaultNibRoundnessPct,
                    )
                  }
                }
                Text(
                  text = preset.label,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                  color = NeoInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          Surface(
            onClick = {
              if (isEraserActive) onSelectBrush(displayBrush)
              showCustomizeOptions = !showCustomizeOptions
            },
            shape = RoundedCornerShape(12.dp),
            color = if (showCustomizeOptions && !isEraserActive) NeoYellow else NeoSubtle,
            border = BorderStroke(1.5.dp, NeoInk),
            modifier = Modifier.height(52.dp).minimumInteractiveComponentSize().testTag("brush_customize_button"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(Icons.Rounded.Tune, contentDescription = "Brush Options", tint = NeoInk, modifier = Modifier.size(18.dp))
              Text("Options", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = NeoInk)
            }
          }

          Surface(
            onClick = {
              onSelectEraser(!isEraserActive)
              if (!isEraserActive) showCustomizeOptions = false
            },
            shape = RoundedCornerShape(12.dp),
            color = if (isEraserActive) NeoYellow else NeoSubtle,
            border = BorderStroke(1.5.dp, NeoInk),
            modifier = Modifier.height(52.dp).minimumInteractiveComponentSize().testTag("brush_eraser_button"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Eraser", tint = NeoInk, modifier = Modifier.size(18.dp))
              Text("Eraser", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = NeoInk)
            }
          }
        }

        // Row 3: Quick color swatches
        if (!isEraserActive) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BRUSH_SWATCH_COLORS.forEach { hex ->
              val isSelected = brushColorHex.equals(hex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex, NeoInk))
                    .border(
                      width = if (isSelected) 2.5.dp else 1.2.dp,
                      color = if (isSelected) NeoYellow else NeoInk,
                      shape = CircleShape,
                    )
                    .clickable { onSetColor(hex) }
                    .testTag("brush_color_${hex.removePrefix("#")}"),
              )
            }
          }
        }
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
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = NeoInk,
      modifier = Modifier.width(68.dp),
    )
    Slider(
      value = value.coerceIn(range.start, range.endInclusive),
      onValueChange = onValueChange,
      valueRange = range,
      colors =
        SliderDefaults.colors(
          thumbColor = NeoYellow,
          activeTrackColor = NeoInk,
          inactiveTrackColor = Color(0xFFE2E8F0),
        ),
      modifier = Modifier.weight(1f).testTag(testTag),
    )
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = NeoSubtle,
      border = BorderStroke(1.2.dp, NeoInk),
      modifier = Modifier.width(56.dp),
    ) {
      Box(modifier = Modifier.padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
          color = NeoInk,
          maxLines = 1,
        )
      }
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
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFFFAFAFA),
    border = BorderStroke(1.5.dp, NeoInk),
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
            val newAngle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat().coerceIn(-180f, 180f)
            onAngleChange(newAngle)
          }
          val maxR = (size.width.coerceAtMost(size.height) / 2f).coerceAtLeast(1f)
          val pct = ((dist / maxR) * 100f).coerceIn(5f, 100f)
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
      val ovalH = (ovalW * (roundnessPct.coerceIn(5f, 100f) / 100f)).coerceAtLeast(3.5f)
      rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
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
        drawLine(Color(0xFF4F46E5), Offset(cx, cy), Offset(cx + ovalW / 2f, cy), strokeWidth = 2.5f)
      }
      val rad = angleDeg * (PI.toFloat() / 180f)
      val handleX = cx + cos(rad) * (ovalW / 2f)
      val handleY = cy + sin(rad) * (ovalW / 2f)
      drawCircle(NeoYellow, radius = 5f, center = Offset(handleX, handleY))
      drawCircle(NeoInk, radius = 5f, center = Offset(handleX, handleY), style = Stroke(1.5f))
    }
  }
}
