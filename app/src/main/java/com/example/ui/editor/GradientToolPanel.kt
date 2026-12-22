package com.example.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CanvasElement
import com.example.model.GradientHelper
import com.example.model.GradientStop
import com.example.model.ShapeElement
import com.example.model.TextElement
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt

// Exact palette tokens from the pasted Gradient panel CSS
private val GpBgTop = Color(0xFFF2F1ED)
private val GpBgBottom = Color(0xFFE8E6E1)
private val GpBorder = Color(0xFFD3D0C8)
private val GpTitleColor = Color(0xFF6F6A60)
private val GpHintColor = Color(0xFF857F73)
private val GpTextColor = Color(0xFF3A342A)
private val GpClearRed = Color(0xFFC0392B)
private val GpSegTrack = Color(0xFFE0DED8)
private val GpSegActiveTop = Color(0xFFFFE08A)
private val GpSegActiveBottom = Color(0xFFF5B83A)
private val GpSegActiveText = Color(0xFF4A3000)
private val GpActiveAmber = Color(0xFFF5A623)
private val GpOpacityAccent = Color(0xFFF08A1C)

private data class GradientPanelPreset(
  val name: String,
  val colors: List<String>,
)

// Exact 8 presets (PRE) from the pasted JavaScript
private val GradientPanelPresets = listOf(
  GradientPanelPreset("Coral", listOf("#FF8A7A", "#FF5E8A")),
  GradientPanelPreset("Blue Violet", listOf("#3B82F6", "#A855F7", "#EC4899")),
  GradientPanelPreset("Fire", listOf("#EF4444", "#F97316", "#FDE047")),
  GradientPanelPreset("Peach Glow", listOf("#FFE0C0", "#FF8AA0")),
  GradientPanelPreset("Indigo Night", listOf("#1E1B4B", "#4F46E5", "#7C3AED")),
  GradientPanelPreset("Aqua", listOf("#34D399", "#06B6D4", "#6366F1")),
  GradientPanelPreset("Gold", listOf("#FCD34D", "#F59E0B", "#B45309")),
  GradientPanelPreset("Mono", listOf("#FFFFFF", "#9CA3AF", "#111827")),
)

// Exact 14 swatches (SW) from the pasted JavaScript
private val StopColorSwatches = listOf(
  "#FFFFFF", "#000000", "#0B1220", "#1F2937", "#64748B", "#94A3B8", "#E2E8F0",
  "#EF4444", "#F97316", "#FACC15", "#22C55E", "#06B6D4", "#3B82F6", "#A855F7",
)

@Composable
internal fun GradientToolPanel(
  element: CanvasElement?,
  selectedStopIndex: Int,
  onSelectStop: (Int) -> Unit,
  onAddStopAt: (Float) -> Unit,
  onDeleteStopAt: (Int) -> Unit,
  onUpdateStopColor: (Int, String, Boolean) -> Unit,
  onUpdateStopOffset: (Int, Float, Boolean) -> Unit,
  onUpdateStopAlpha: (Int, Float, Boolean) -> Unit,
  onUpdateAllStopsAlpha: (Float, Boolean) -> Unit = { _, _ -> },
  onUpdateStopMidpoint: (Int, Float, Boolean) -> Unit,
  onPickColor: () -> Unit,
  isEyedropperActive: Boolean = false,
  onSetGradientTypeV2: (String) -> Unit,
  onBeginGesture: () -> Unit,
  onCommitGesture: () -> Unit,
  onApplyPresetStops: (List<String>) -> Unit,
  onShowMessage: (String) -> Unit,
  onClearGradient: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val isSupported =
    element is ShapeElement ||
      element is VectorPathElement ||
      element is TextElement ||
      element is VectorIconElement

  var showPresetsList by remember(element?.id) { mutableStateOf(false) }
  var stopColorSheetIndex by remember(element?.id) { mutableStateOf<Int?>(null) }

  // UI segmented state mirrors g.ui ('linear' | 'radial' | 'free')
  val actualType =
    when (element) {
      is ShapeElement -> GradientHelper.normalizeType(element.gradientType, element.isRadialGradient)
      is VectorPathElement -> GradientHelper.normalizeType(element.gradientType, element.isRadialGradient)
      is TextElement -> GradientHelper.normalizeType(element.gradientType, element.isRadialGradient)
      is VectorIconElement -> GradientHelper.normalizeType(element.gradientType, element.isRadialGradient)
      else -> "linear"
    }
  var uiMode by remember(element?.id) { mutableStateOf(actualType) }
  LaunchedEffect(actualType) {
    if (actualType == "linear" && uiMode != "linear") uiMode = "linear"
    else if (actualType == "radial" && uiMode == "linear") uiMode = "radial"
    else if (actualType == "free") uiMode = "free"
  }

  val stops: List<GradientStop> =
    when (element) {
      is ShapeElement ->
        GradientHelper.resolveStops(element.fillColorHex, element.gradientHexEnd, element.gradientStopsHex, element.gradientStops)
      is VectorPathElement ->
        GradientHelper.resolveStops(element.fillColorHex, element.gradientHexEnd, element.gradientStopsHex, element.gradientStops)
      is TextElement ->
        GradientHelper.resolveStops(element.colorHex, element.gradientHexEnd, element.gradientStopsHex, element.gradientStops)
      is VectorIconElement ->
        GradientHelper.resolveStops(element.fillColorHex, element.gradientHexEnd, element.gradientStopsHex, element.gradientStops)
      else -> null
    } ?: listOf(GradientStop(0f, "#4F46E5"), GradientStop(1f, "#FB7185"))

  val isRadialPreview = uiMode != "linear"

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 6.dp)
        .navigationBarsPadding(),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .shadow(
            elevation = 12.dp,
            shape = RoundedCornerShape(20.dp),
            ambientColor = Color(0x403C372D),
            spotColor = Color(0x403C372D),
          )
          .clip(RoundedCornerShape(20.dp))
          .background(Brush.verticalGradient(listOf(GpBgTop, GpBgBottom)))
          .border(1.dp, GpBorder, RoundedCornerShape(20.dp))
          .pointerInput(Unit) { detectTapGestures { /* Consume taps inside the panel */ } }
          .padding(12.dp)
          .testTag("gradient_tool_panel"),
    ) {
      // Header (.gh): GRADIENT | Clear | ✕
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "GRADIENT",
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          letterSpacing = 1.54.sp,
          color = GpTitleColor,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (isSupported && element != null) {
            Box(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .background(Brush.verticalGradient(listOf(Color(0xFFFBFAF7), Color(0xFFE7E5DF))))
                  .border(1.dp, GpBorder, RoundedCornerShape(10.dp))
                  .clickable {
                    showPresetsList = false
                    stopColorSheetIndex = null
                    onClearGradient()
                  }
                  .padding(horizontal = 11.dp, vertical = 8.dp)
                  .testTag("gradient_clear_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Clear",
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = GpClearRed,
              )
            }
          }
        }
      }

      if (!isSupported || element == null) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Select an object first",
            fontFamily = NeoEdSpaceMono,
            fontSize = 11.sp,
            color = GpHintColor,
            textAlign = TextAlign.Center,
          )
        }
        return@Column
      }

      // Top row (.gr1): Preview box (46dp) + Presets ▾ + Pick color (NO Reverse button)
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GradientCssPreviewBox(
          stops = stops,
          isRadial = isRadialPreview,
          modifier =
            Modifier
              .size(46.dp)
              .clip(RoundedCornerShape(10.dp))
              .border(2.dp, Color(0x40000000), RoundedCornerShape(10.dp))
              .testTag("gradient_preview_box"),
        )

        // Presets button (#gpre)
        Row(
          modifier =
            Modifier
              .weight(1f)
              .height(46.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.verticalGradient(listOf(Color(0xFFFBFAF7), Color(0xFFE7E5DF))))
              .border(1.dp, GpBorder, RoundedCornerShape(12.dp))
              .clickable { showPresetsList = !showPresetsList }
              .padding(horizontal = 8.dp)
              .testTag("gradient_presets_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Canvas(modifier = Modifier.size(16.dp)) {
            val stroke = 2.dp.toPx()
            val y1 = size.height * 0.25f
            val y2 = size.height * 0.5f
            val y3 = size.height * 0.75f
            val x1 = size.width * 0.16f
            val x2 = size.width * 0.84f
            drawLine(Color.Black, Offset(x1, y1), Offset(x2, y1), stroke, StrokeCap.Round)
            drawLine(Color.Black, Offset(x1, y2), Offset(x2, y2), stroke, StrokeCap.Round)
            drawLine(Color.Black, Offset(x1, y3), Offset(x2, y3), stroke, StrokeCap.Round)
          }
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Presets ▾",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            color = GpTextColor,
            maxLines = 1,
          )
        }

        // Pick color button (#gpick)
        Row(
          modifier =
            Modifier
              .weight(1f)
              .height(46.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (isEyedropperActive) Brush.verticalGradient(listOf(GpSegActiveTop, GpSegActiveBottom))
                else Brush.verticalGradient(listOf(Color(0xFFFBFAF7), Color(0xFFE7E5DF)))
              )
              .border(
                width = if (isEyedropperActive) 2.dp else 1.dp,
                color = if (isEyedropperActive) GpActiveAmber else GpBorder,
                shape = RoundedCornerShape(12.dp),
              )
              .clickable {
                showPresetsList = false
                onPickColor()
              }
              .padding(horizontal = 8.dp)
              .testTag("gradient_pick_color_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Canvas(modifier = Modifier.size(16.dp)) {
            val sx = size.width / 24f
            val sy = size.height / 24f
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val iconColor = if (isEyedropperActive) GpSegActiveText else Color.Black
            val nib = Path().apply {
              moveTo(17f * sx, 3f * sy)
              lineTo(21f * sx, 7f * sy)
              lineTo(18f * sx, 10f * sy)
              lineTo(14f * sx, 6f * sy)
              close()
            }
            val body = Path().apply {
              moveTo(14f * sx, 7f * sy)
              lineTo(4f * sx, 17f * sy)
              lineTo(4f * sx, 20f * sy)
              lineTo(7f * sx, 20f * sy)
              lineTo(17f * sx, 10f * sy)
            }
            drawPath(nib, iconColor, style = stroke)
            drawPath(body, iconColor, style = stroke)
          }
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (isEyedropperActive) "Tap canvas…" else "Pick color",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            color = if (isEyedropperActive) GpSegActiveText else GpTextColor,
            maxLines = 1,
          )
        }
      }

      // Compact Linear / Radial / Freeform switch (.gseg)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(GpSegTrack)
            .border(1.dp, Color(0x28000000), RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf("linear" to "LINEAR", "radial" to "RADIAL", "free" to "FREEFORM").forEach { (key, label) ->
          val active = uiMode == key
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(
                  if (active) Brush.verticalGradient(listOf(GpSegActiveTop, GpSegActiveBottom))
                  else SolidColor(Color.Transparent)
                )
                .clickable {
                  uiMode = key
                  showPresetsList = false
                  if (key == "free") {
                    onSetGradientTypeV2("radial")
                    onShowMessage("Freeform: radial for now")
                  } else {
                    onSetGradientTypeV2(key)
                  }
                }
                .padding(vertical = 8.dp)
                .testTag("gradient_type_$key"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              letterSpacing = 0.4.sp,
              color = if (active) GpSegActiveText else GpTextColor,
              maxLines = 1,
            )
          }
        }
      }

      // Hint (.ghint)
      Text(
        text = "Tap bar to add stop · Drag diamonds for midpoint · Drag dots to slide, drag down to delete · Double-tap a dot for color",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.6.sp,
        color = GpHintColor,
        modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 10.dp, bottom = 8.dp),
      )

      // Gradient bar (.gbw): midpoint diamonds above + 34dp bar + draggable stop dots underneath
      GradientBarEditor(
        stops = stops,
        selectedStopIndex = selectedStopIndex.coerceIn(0, stops.lastIndex),
        onSelectStop = onSelectStop,
        onAddStopAt = onAddStopAt,
        onDeleteStopAt = onDeleteStopAt,
        onBeginGesture = onBeginGesture,
        onUpdateStopOffsetLive = { idx, off -> onUpdateStopOffset(idx, off, false) },
        onUpdateStopMidpointLive = { idx, m -> onUpdateStopMidpoint(idx, m, false) },
        onCommitGesture = onCommitGesture,
        onDoubleTapStop = { idx ->
          onSelectStop(idx)
          stopColorSheetIndex = idx
        },
        density = density,
      )

      // Bottom Gradient Opacity slider
      val avgOpacity =
        remember(stops) {
          if (stops.isEmpty()) 100f
          else stops.map { it.alpha.coerceIn(0f, 100f) }.average().toFloat()
        }
      var sliderOpacity by remember(element.id) { mutableFloatStateOf(avgOpacity) }
      var draggingOpacity by remember(element.id) { mutableStateOf(false) }
      LaunchedEffect(avgOpacity, draggingOpacity) {
        if (!draggingOpacity) {
          sliderOpacity = avgOpacity
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "OPACITY",
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 10.sp,
          letterSpacing = 0.8.sp,
          color = GpHintColor,
        )
        Text(
          text = "${sliderOpacity.roundToInt()}%",
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = GpTextColor,
        )
      }
      Slider(
        value = sliderOpacity,
        onValueChange = { next ->
          if (!draggingOpacity) {
            draggingOpacity = true
            onBeginGesture()
          }
          sliderOpacity = next
          onUpdateAllStopsAlpha(next, false)
        },
        onValueChangeFinished = {
          draggingOpacity = false
          onUpdateAllStopsAlpha(sliderOpacity, true)
          onCommitGesture()
        },
        valueRange = 0f..100f,
        colors = SliderDefaults.colors(
          thumbColor = GpOpacityAccent,
          activeTrackColor = GpOpacityAccent,
          inactiveTrackColor = GpSegTrack,
        ),
        modifier = Modifier.fillMaxWidth().testTag("gradient_panel_opacity_slider"),
      )
    }

    // Presets vertical list dropdown (.gpl) — one preset per line, top to bottom
    if (showPresetsList && isSupported && element != null) {
      Column(
        modifier =
          Modifier
            .align(Alignment.TopCenter)
            .padding(start = 12.dp, end = 12.dp, top = 96.dp)
            .fillMaxWidth()
            .heightIn(max = 240.dp)
            .shadow(16.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(GpBgTop)
            .border(1.dp, GpBorder, RoundedCornerShape(14.dp))
            .verticalScroll(rememberScrollState())
            .padding(6.dp)
            .testTag("gradient_presets_list"),
      ) {
        GradientPanelPresets.forEachIndexed { idx, preset ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  onApplyPresetStops(preset.colors)
                  showPresetsList = false
                }
                .padding(6.dp)
                .testTag("gradient_preset_$idx"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .height(22.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(
                    Brush.horizontalGradient(
                      preset.colors.map { parseHexColor(it) }
                    )
                  )
                  .border(2.dp, Color(0x33000000), RoundedCornerShape(6.dp)),
            )
            Text(
              text = preset.name.uppercase(Locale.US),
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = GpTextColor,
              maxLines = 1,
              modifier = Modifier.width(96.dp),
            )
          }
        }
      }
    }
  }

  // Stop color modal bottom sheet (#cps) — opened by double-tapping a color dot
  val activeSheetIdx = stopColorSheetIndex?.takeIf { it in stops.indices }
  if (activeSheetIdx != null && isSupported && element != null) {
    val activeStop = stops[activeSheetIdx]
    StopColorBottomSheet(
      stop = activeStop,
      onColorChanged = { hex -> onUpdateStopColor(activeSheetIdx, hex, false) },
      onOpacityChanged = { opa -> onUpdateStopAlpha(activeSheetIdx, opa, false) },
      onBeginGesture = onBeginGesture,
      onCommitGesture = onCommitGesture,
      onDismiss = { stopColorSheetIndex = null },
    )
  }
}

@Composable
private fun GradientCssPreviewBox(
  stops: List<GradientStop>,
  isRadial: Boolean,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    // Checkerboard backing so stop opacity is visible
    val cell = 6.dp.toPx()
    val cols = (size.width / cell).toInt() + 1
    val rows = (size.height / cell).toInt() + 1
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        drawRect(
          color = if ((r + c) % 2 == 0) Color.White else Color(0xFFE5E7EB),
          topLeft = Offset(c * cell, r * cell),
          size = Size(cell, cell),
        )
      }
    }
    val expanded = GradientHelper.expandStops(stops)
    val colorStops =
      expanded.map {
        it.offset.coerceIn(0f, 1f) to parseHexColor(it.colorHex).copy(alpha = (it.alpha / 100f).coerceIn(0f, 1f))
      }.toTypedArray()
    if (isRadial) {
      drawRect(
        brush = Brush.radialGradient(
          colorStops = colorStops,
          center = Offset(size.width * 0.5f, size.height * 0.5f),
          radius = (minOf(size.width, size.height) * 0.55f).coerceAtLeast(1f),
        )
      )
    } else {
      drawRect(
        brush = Brush.horizontalGradient(colorStops = colorStops)
      )
    }
  }
}

@Composable
private fun GradientBarEditor(
  stops: List<GradientStop>,
  selectedStopIndex: Int,
  onSelectStop: (Int) -> Unit,
  onAddStopAt: (Float) -> Unit,
  onDeleteStopAt: (Int) -> Unit,
  onBeginGesture: () -> Unit,
  onUpdateStopOffsetLive: (Int, Float) -> Unit,
  onUpdateStopMidpointLive: (Int, Float) -> Unit,
  onCommitGesture: () -> Unit,
  onDoubleTapStop: (Int) -> Unit,
  density: androidx.compose.ui.unit.Density,
) {
  val latestStops by rememberUpdatedState(stops)
  val latestSelect by rememberUpdatedState(onSelectStop)
  val latestDelete by rememberUpdatedState(onDeleteStopAt)
  val latestBegin by rememberUpdatedState(onBeginGesture)
  val latestCommit by rememberUpdatedState(onCommitGesture)
  val latestOffsetLive by rememberUpdatedState(onUpdateStopOffsetLive)
  val latestMidLive by rememberUpdatedState(onUpdateStopMidpointLive)
  val latestDoubleTap by rememberUpdatedState(onDoubleTapStop)

  var lastTapStopIdx by remember { mutableIntStateOf(-1) }
  var lastTapStopTime by remember { mutableLongStateOf(0L) }

  BoxWithConstraints(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
        .testTag("gradient_preview_bar"),
  ) {
    val barWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
    val diamondSizeDp = 11.dp
    val diamondHalfPx = with(density) { (diamondSizeDp / 2).toPx() }
    val dotSizeDp = 24.dp
    val dotHalfPx = with(density) { (dotSizeDp / 2).toPx() }
    val deleteThresholdPx = with(density) { 40.dp.toPx() }
    val touchSlopPx = with(density) { 4.dp.toPx() }

    Column(modifier = Modifier.fillMaxWidth()) {
      // Midpoint diamonds row above the bar (.dms)
      Box(
        modifier = Modifier.fillMaxWidth().height(16.dp),
      ) {
        for (i in 0 until stops.lastIndex) {
          val a = stops[i]
          val b = stops[i + 1]
          val mo = (a.offset + (b.offset - a.offset) * a.midpoint).coerceIn(0f, 1f)
          val xPx = (mo * barWidthPx - diamondHalfPx).coerceIn(0f, (barWidthPx - diamondHalfPx * 2f).coerceAtLeast(0f))
          var dragFrac by remember(i, stops.size) { mutableFloatStateOf(mo) }
          Box(
            modifier =
              Modifier
                .offset { IntOffset(xPx.roundToInt(), with(density) { 2.dp.toPx() }.roundToInt()) }
                .size(diamondSizeDp)
                .pointerInput(i, stops.size, barWidthPx) {
                  detectHorizontalDragGestures(
                    onDragStart = {
                      val cur = latestStops
                      if (i in 0 until cur.lastIndex) {
                        val ca = cur[i]
                        val cb = cur[i + 1]
                        dragFrac = ca.offset + (cb.offset - ca.offset) * ca.midpoint
                        latestBegin()
                      }
                    },
                    onDragEnd = { latestCommit() },
                    onDragCancel = { latestCommit() },
                    onHorizontalDrag = { change, dragAmount ->
                      change.consume()
                      val cur = latestStops
                      if (i in 0 until cur.lastIndex) {
                        dragFrac = (dragFrac + dragAmount / barWidthPx).coerceIn(0f, 1f)
                        val ca = cur[i]
                        val cb = cur[i + 1]
                        val span = (cb.offset - ca.offset).takeIf { it > 0.0001f } ?: 1f
                        val nextM = ((dragFrac - ca.offset) / span).coerceIn(0.1f, 0.9f)
                        latestMidLive(i, nextM)
                      }
                    },
                  )
                }
                .testTag("gradient_midpoint_$i"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .size(diamondSizeDp)
                  .rotate(45f)
                  .background(Color.White)
                  .border(2.dp, GpTitleColor),
            )
          }
        }
      }

      // 34dp gradient bar (.gbar) — tap anywhere to add a stop
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, Color(0x40000000), RoundedCornerShape(10.dp))
            .pointerInput(stops) {
              detectTapGestures { tapOffset ->
                val frac = (tapOffset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                onAddStopAt(frac)
              }
            },
      ) {
        GradientCssPreviewBox(
          stops = stops,
          isRadial = false,
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Stop dots row underneath the bar (.gdots)
      Box(
        modifier = Modifier.fillMaxWidth().height(34.dp),
      ) {
        stops.forEachIndexed { idx, stop ->
          val isSel = idx == selectedStopIndex
          val xPx = (stop.offset.coerceIn(0f, 1f) * barWidthPx - dotHalfPx)
            .coerceIn(0f, (barWidthPx - dotHalfPx * 2f).coerceAtLeast(0f))
          var dragVisualOffsetY by remember(idx, stops.size) { mutableFloatStateOf(0f) }
          Box(
            modifier =
              Modifier
                .offset {
                  IntOffset(
                    xPx.roundToInt(),
                    (with(density) { 4.dp.toPx() } + dragVisualOffsetY).roundToInt(),
                  )
                }
                .size(dotSizeDp)
                .shadow(4.dp, CircleShape, ambientColor = Color(0x55000000), spotColor = Color(0x55000000))
                .clip(CircleShape)
                .background(parseHexColor(stop.colorHex))
                .border(3.dp, Color.White, CircleShape)
                .border(
                  width = if (isSel) 2.5.dp else 1.5.dp,
                  color = if (isSel) GpActiveAmber else GpTitleColor,
                  shape = CircleShape,
                )
                .pointerInput(idx, stops.size, barWidthPx) {
                  awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val startX = down.position.x
                    val startY = down.position.y
                    var totalDx = 0f
                    var totalDy = 0f
                    var moved = false
                    var began = false
                    var curOff = latestStops.getOrNull(idx)?.offset ?: stop.offset
                    latestSelect(idx)

                    while (true) {
                      val event = awaitPointerEvent()
                      val change = event.changes.firstOrNull { it.id == down.id } ?: break
                      if (!change.pressed) {
                        dragVisualOffsetY = 0f
                        if (moved) {
                          if (totalDy > deleteThresholdPx && latestStops.size > 2) {
                            latestCommit()
                            latestDelete(idx)
                          } else {
                            latestCommit()
                          }
                        } else {
                          val now = System.currentTimeMillis()
                          if (lastTapStopIdx == idx && (now - lastTapStopTime) < 380L) {
                            lastTapStopIdx = -1
                            lastTapStopTime = 0L
                            latestDoubleTap(idx)
                          } else {
                            lastTapStopIdx = idx
                            lastTapStopTime = now
                          }
                        }
                        break
                      }
                      val dx = change.position.x - change.previousPosition.x
                      val dy = change.position.y - change.previousPosition.y
                      totalDx += dx
                      totalDy += dy
                      if (!moved && (abs(totalDx) > touchSlopPx || abs(totalDy) > touchSlopPx)) {
                        moved = true
                        began = true
                        latestBegin()
                      }
                      if (moved) {
                        change.consume()
                        curOff = (curOff + dx / barWidthPx).coerceIn(0f, 1f)
                        latestOffsetLive(idx, curOff)
                        dragVisualOffsetY = totalDy.coerceIn(0f, deleteThresholdPx * 1.4f)
                      }
                    }
                    // keep compiler happy about unused locals
                    if (began && startX + startY == Float.NaN) Unit
                  }
                }
                .testTag("gradient_bar_handle_$idx"),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun StopColorBottomSheet(
  stop: GradientStop,
  onColorChanged: (String) -> Unit,
  onOpacityChanged: (Float) -> Unit,
  onBeginGesture: () -> Unit,
  onCommitGesture: () -> Unit,
  onDismiss: () -> Unit,
) {
  val initialHsv = remember(stop.colorHex) { hexToHsv(stop.colorHex) }
  var hue by remember { mutableFloatStateOf(initialHsv[0]) }
  var sat by remember { mutableFloatStateOf(initialHsv[1]) }
  var value by remember { mutableFloatStateOf(initialHsv[2]) }
  var currentHex by remember { mutableStateOf(GradientHelper.normalizeHex(stop.colorHex)) }
  var hexDraft by remember { mutableStateOf(currentHex) }
  var opacity by remember { mutableFloatStateOf(stop.alpha.coerceIn(0f, 100f)) }
  var draggingOpa by remember { mutableStateOf(false) }

  fun emitHsv(h: Float, s: Float, v: Float) {
    val hex = hsvToHex(h, s, v)
    currentHex = hex
    hexDraft = hex
    onColorChanged(hex)
  }

  Dialog(
    onDismissRequest = {
      onCommitGesture()
      onDismiss()
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Color(0x66000000))
          .clickable {
            onCommitGesture()
            onDismiss()
          },
      contentAlignment = Alignment.BottomCenter,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(Brush.verticalGradient(listOf(GpBgTop, GpBgBottom)))
            .border(1.dp, GpBorder, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .clickable(enabled = false) {}
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("stop_color_sheet"),
      ) {
        // Grabber (.grab)
        Box(
          modifier =
            Modifier
              .align(Alignment.CenterHorizontally)
              .padding(bottom = 10.dp)
              .width(40.dp)
              .height(4.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(Color(0xFFBEB9AD)),
        )

        // Header (.hd): Stop color | ✕
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Stop color",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = GpTextColor,
          )
          Box(
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFBFAF7), Color(0xFFE7E5DF))))
                .border(1.dp, GpBorder, RoundedCornerShape(10.dp))
                .clickable {
                  onCommitGesture()
                  onDismiss()
                }
                .testTag("stop_color_close"),
            contentAlignment = Alignment.Center,
          ) {
            Text("✕", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GpTextColor)
          }
        }

        // HSV Saturation / Value square (.sv) — 150dp tall, 12dp radius
        BoxWithConstraints(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(150.dp)
              .padding(bottom = 12.dp)
              .clip(RoundedCornerShape(12.dp))
              .border(2.dp, Color(0x33000000), RoundedCornerShape(12.dp))
              .pointerInput(Unit) {
                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  down.consume()
                  onBeginGesture()
                  fun applyPos(pos: Offset) {
                    sat = (pos.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    value = 1f - (pos.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    emitHsv(hue, sat, value)
                  }
                  applyPos(down.position)
                  while (true) {
                    val event = awaitPointerEvent()
                    val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) {
                      onCommitGesture()
                      break
                    }
                    ch.consume()
                    applyPos(ch.position)
                  }
                }
              }
              .testTag("stop_color_sv_box"),
        ) {
          val pureHueColor = remember(hue) { parseHexColor(hsvToHex(hue, 1f, 1f)) }
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHueColor)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val kx = sat * size.width
            val ky = (1f - value) * size.height
            drawCircle(Color.Black.copy(alpha = 0.4f), radius = 12.dp.toPx(), center = Offset(kx, ky))
            drawCircle(Color.White, radius = 11.dp.toPx(), center = Offset(kx, ky), style = Stroke(3.dp.toPx()))
            drawCircle(Color.Black, radius = 12.dp.toPx(), center = Offset(kx, ky), style = Stroke(1.dp.toPx()))
          }
        }

        // Preview swatch + Hue slider (.cprow)
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(parseHexColor(currentHex))
                .border(2.dp, Color(0x40000000), RoundedCornerShape(8.dp)),
          )
          Box(
            modifier = Modifier.weight(1f).height(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(16.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(
                    Brush.horizontalGradient(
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
                  ),
            )
            Slider(
              value = hue,
              onValueChange = { next ->
                hue = next
                emitHsv(hue, sat, value)
              },
              onValueChangeFinished = { onCommitGesture() },
              valueRange = 0f..359f,
              thumb = {
                Box(
                  modifier =
                    Modifier
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(Color.White)
                      .border(3.dp, GpTitleColor, CircleShape),
                )
              },
              colors = SliderDefaults.colors(
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
              ),
              modifier = Modifier.fillMaxWidth().testTag("stop_color_hue_slider"),
            )
          }
        }

        // Exact 14 swatches (.cpw)
        FlowRow(
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StopColorSwatches.forEach { swHex ->
            val sel = swHex.equals(currentHex, ignoreCase = true)
            Box(
              modifier =
                Modifier
                  .size(30.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(parseHexColor(swHex))
                  .border(
                    width = if (sel) 3.dp else 2.dp,
                    color = if (sel) GpActiveAmber else Color(0x40000000),
                    shape = RoundedCornerShape(8.dp),
                  )
                  .clickable {
                    val h = hexToHsv(swHex)
                    hue = h[0]
                    sat = h[1]
                    value = h[2]
                    currentHex = swHex
                    hexDraft = swHex
                    onBeginGesture()
                    onColorChanged(swHex)
                    onCommitGesture()
                  }
                  .testTag("stop_color_swatch_${swHex.removePrefix("#")}"),
            )
          }
        }

        // HEX field (.cprow)
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "HEX",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = GpHintColor,
          )
          BasicTextField(
            value = hexDraft,
            onValueChange = { raw ->
              val cleaned = raw.take(7).uppercase(Locale.US)
              hexDraft = cleaned
              val withHash = if (cleaned.startsWith("#")) cleaned else "#$cleaned"
              if (Regex("^#[0-9A-F]{6}$").matches(withHash)) {
                val h = hexToHsv(withHash)
                hue = h[0]
                sat = h[1]
                value = h[2]
                currentHex = withHash
                onBeginGesture()
                onColorChanged(withHash)
                onCommitGesture()
              }
            },
            singleLine = true,
            textStyle = TextStyle(
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = GpTextColor,
            ),
            cursorBrush = SolidColor(GpOpacityAccent),
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, GpBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("stop_color_hex_input"),
          )
        }

        // ONLY Opacity slider (.oprow + #opa) — NO R/G/B sliders
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "OPACITY",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = GpHintColor,
          )
          Text(
            text = "${opacity.roundToInt()}%",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = GpTextColor,
          )
        }
        Slider(
          value = opacity,
          onValueChange = { next ->
            if (!draggingOpa) {
              draggingOpa = true
              onBeginGesture()
            }
            opacity = next
            onOpacityChanged(next)
          },
          onValueChangeFinished = {
            draggingOpa = false
            onCommitGesture()
          },
          valueRange = 0f..100f,
          colors = SliderDefaults.colors(
            thumbColor = GpOpacityAccent,
            activeTrackColor = GpOpacityAccent,
            inactiveTrackColor = GpSegTrack,
          ),
          modifier = Modifier.fillMaxWidth().testTag("stop_color_opacity_slider"),
        )

        Spacer(Modifier.height(10.dp))

        // Done button (.b.go)
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.verticalGradient(listOf(GpSegActiveTop, GpSegActiveBottom)))
              .border(1.dp, Color(0xFFD99A1F), RoundedCornerShape(14.dp))
              .clickable {
                onCommitGesture()
                onDismiss()
              }
              .testTag("stop_color_done_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Done",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = GpSegActiveText,
          )
        }
      }
    }
  }
}

private fun hexToHsv(rawHex: String): FloatArray {
  val norm = GradientHelper.normalizeHex(rawHex, "#000000")
  val r = norm.substring(1, 3).toInt(16) / 255f
  val g = norm.substring(3, 5).toInt(16) / 255f
  val b = norm.substring(5, 7).toInt(16) / 255f
  val mx = maxOf(r, g, b)
  val mn = minOf(r, g, b)
  val d = mx - mn
  var h = 0f
  if (d > 0f) {
    h = when (mx) {
      r -> ((g - b) / d) % 6f
      g -> (b - r) / d + 2f
      else -> (r - g) / d + 4f
    } * 60f
    if (h < 0f) h += 360f
  }
  val s = if (mx > 0f) d / mx else 0f
  return floatArrayOf(h, s, mx)
}

private fun hsvToHex(h: Float, s: Float, v: Float): String {
  val hh = ((h % 360f) + 360f) % 360f
  val c = v * s
  val x = c * (1f - abs((hh / 60f) % 2f - 1f))
  val m = v - c
  val (r1, g1, b1) = when (floor(hh / 60f).toInt() % 6) {
    0 -> Triple(c, x, 0f)
    1 -> Triple(x, c, 0f)
    2 -> Triple(0f, c, x)
    3 -> Triple(0f, x, c)
    4 -> Triple(x, 0f, c)
    else -> Triple(c, 0f, x)
  }
  val r = ((r1 + m) * 255f).roundToInt().coerceIn(0, 255)
  val g = ((g1 + m) * 255f).roundToInt().coerceIn(0, 255)
  val b = ((b1 + m) * 255f).roundToInt().coerceIn(0, 255)
  return String.format(Locale.US, "#%02X%02X%02X", r, g, b)
}

/** Crisp left-to-right fading square Gradient Tool icon. */
@Composable
internal fun GradientSquareGlyph(
  modifier: Modifier = Modifier.size(18.dp),
  borderColor: Color = SoftInk,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val inset = 1.dp.toPx()
    val w = (size.width - inset * 2f).coerceAtLeast(1f)
    val h = (size.height - inset * 2f).coerceAtLeast(1f)
    val cr = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
    drawRoundRect(
      brush = Brush.horizontalGradient(listOf(Color.White, Color(0xFF111827))),
      topLeft = Offset(inset, inset),
      size = Size(w, h),
      cornerRadius = cr,
    )
    drawRoundRect(
      color = borderColor,
      topLeft = Offset(inset, inset),
      size = Size(w, h),
      cornerRadius = cr,
      style = Stroke(width = 1.4.dp.toPx()),
    )
  }
}
