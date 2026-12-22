package com.example.ui.editor

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CanvasElement
import com.example.model.DrawStrokeElement
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import androidx.compose.runtime.LaunchedEffect
import com.example.model.GradientHelper
import com.example.model.parseHexColor
import com.example.ui.theme.GradientCategory
import com.example.ui.theme.StudioGradientLibrary
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainerLight
import com.example.ui.theme.TealOnContainerLight
import com.example.ui.theme.TealPrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ColorPickerViewMode {
  QUICK_STRIP,
  FULL_PALETTE,
  CUSTOM_PICKER,
}

private data class GradientStyleOption(
  val id: String,
  val label: String,
  val angleDeg: Float,
  val isRadial: Boolean,
)

private val GradientStyleOptions =
  listOf(
    GradientStyleOption("horiz", "Linear 0°", 0f, false),
    GradientStyleOption("vert", "Linear 90°", 90f, false),
    GradientStyleOption("diag1", "Diag 135°", 135f, false),
    GradientStyleOption("diag2", "Diag 225°", 225f, false),
    GradientStyleOption("radial", "Radial", 0f, true),
  )

@Composable
fun ColorAndGradientSheet(
  primary: CanvasElement,
  onSelectSolidHex: (String) -> Unit,
  onSelectGradient: (startHex: String?, endHex: String?, angleDeg: Float?, stopsHex: List<String>, isRadial: Boolean) -> Unit,
  onPickEyedropper: (() -> Unit)? = null,
  isEyedropperActive: Boolean = false,
) {
  val supportsGradient =
    primary is TextElement ||
      primary is ShapeElement ||
      primary is VectorPathElement ||
      primary is VectorIconElement

  val currentHex =
    when (primary) {
      is TextElement -> primary.colorHex
      is ShapeElement -> primary.fillColorHex
      is VectorPathElement -> primary.fillColorHex ?: primary.strokeColorHex
      is VectorIconElement -> primary.fillColorHex
      is ImageElement -> primary.borderColorHex
      is DrawStrokeElement -> primary.colorHex
      is TableElement -> primary.fillColorHex
    }

  val currentStops: List<String> =
    when (primary) {
      is ShapeElement ->
        GradientHelper.resolveStops(primary.fillColorHex, primary.gradientHexEnd, primary.gradientStopsHex, primary.gradientStops)
          ?.map { it.colorHex }
          ?: if (GradientHelper.isFreeType(primary.gradientType) && primary.gradientPoints.isNotEmpty()) {
            primary.gradientPoints.map { it.colorHex }
          } else emptyList()
      is VectorPathElement ->
        GradientHelper.resolveStops(primary.fillColorHex, primary.gradientHexEnd, primary.gradientStopsHex, primary.gradientStops)
          ?.map { it.colorHex }
          ?: if (GradientHelper.isFreeType(primary.gradientType) && primary.gradientPoints.isNotEmpty()) {
            primary.gradientPoints.map { it.colorHex }
          } else emptyList()
      is VectorIconElement ->
        GradientHelper.resolveStops(primary.fillColorHex, primary.gradientHexEnd, primary.gradientStopsHex, primary.gradientStops)
          ?.map { it.colorHex }
          ?: if (GradientHelper.isFreeType(primary.gradientType) && primary.gradientPoints.isNotEmpty()) {
            primary.gradientPoints.map { it.colorHex }
          } else emptyList()
      is TextElement ->
        GradientHelper.resolveStops(primary.colorHex, primary.gradientHexEnd, primary.gradientStopsHex, primary.gradientStops)
          ?.map { it.colorHex }
          ?: if (GradientHelper.isFreeType(primary.gradientType) && primary.gradientPoints.isNotEmpty()) {
            primary.gradientPoints.map { it.colorHex }
          } else emptyList()
      else -> emptyList()
    }

  val currentAngle =
    when (primary) {
      is ShapeElement -> primary.gradientAngleDeg
      is VectorPathElement -> primary.gradientAngleDeg
      is VectorIconElement -> primary.gradientAngleDeg
      is TextElement -> primary.gradientAngleDeg
      else -> 135f
    }

  val currentRadial =
    when (primary) {
      is ShapeElement -> primary.isRadialGradient
      is VectorPathElement -> primary.isRadialGradient
      is VectorIconElement -> primary.isRadialGradient
      is TextElement -> primary.isRadialGradient
      else -> false
    }

  var viewMode by remember(primary.id) { mutableStateOf(ColorPickerViewMode.QUICK_STRIP) }
  var customTab by remember(primary.id) {
    mutableIntStateOf(if (supportsGradient && currentStops.size >= 2) 1 else 0)
  }
  var selectedCategory by remember { mutableStateOf(GradientCategory.ALL) }

  when (viewMode) {
    ColorPickerViewMode.QUICK_STRIP -> {
      QuickColorStripView(
        currentHex = currentHex,
        currentStops = currentStops,
        supportsGradient = supportsGradient,
        onSelectSolidHex = onSelectSolidHex,
        onSelectGradient = onSelectGradient,
        onOpenCustomColor = {
          customTab = 0
          viewMode = ColorPickerViewMode.CUSTOM_PICKER
        },
        onOpenCustomGradient = {
          customTab = 1
          viewMode = ColorPickerViewMode.CUSTOM_PICKER
        },
        onExpandPalette = { viewMode = ColorPickerViewMode.FULL_PALETTE },
        onPickEyedropper = onPickEyedropper,
        isEyedropperActive = isEyedropperActive,
      )
    }

    ColorPickerViewMode.FULL_PALETTE -> {
      FullColorAndGradientPaletteView(
        currentHex = currentHex,
        currentStops = currentStops,
        supportsGradient = supportsGradient,
        selectedCategory = selectedCategory,
        onCategoryChange = { selectedCategory = it },
        onSelectSolidHex = onSelectSolidHex,
        onSelectGradient = onSelectGradient,
        onOpenCustomPicker = { tab ->
          customTab = tab
          viewMode = ColorPickerViewMode.CUSTOM_PICKER
        },
        onBack = { viewMode = ColorPickerViewMode.QUICK_STRIP },
      )
    }

    ColorPickerViewMode.CUSTOM_PICKER -> {
      CustomColorAndGradientPickerView(
        initialSolidHex = if (currentHex == "#00000000") "#4F46E5" else currentHex,
        initialStopsHex =
          if (currentStops.size >= 2) currentStops
          else listOf(if (currentHex == "#00000000") "#4F46E5" else currentHex, "#FB7185"),
        initialAngleDeg = currentAngle,
        initialIsRadial = currentRadial,
        supportsGradient = supportsGradient,
        activeTab = customTab,
        onTabChange = { customTab = it },
        onApplySolid = onSelectSolidHex,
        onApplyGradient = { stops, angle, isRadial ->
          onSelectGradient(
            stops.firstOrNull(),
            stops.lastOrNull(),
            angle,
            stops,
            isRadial,
          )
        },
        onBack = { viewMode = ColorPickerViewMode.QUICK_STRIP },
        onPickEyedropper = onPickEyedropper,
        isEyedropperActive = isEyedropperActive,
      )
    }
  }
}

@Composable
fun SolidColorPickerSheet(
  key: String,
  currentHex: String,
  onSelectSolidHex: (String) -> Unit,
  onPickEyedropper: (() -> Unit)? = null,
  isEyedropperActive: Boolean = false,
) {
  var viewMode by remember(key) { mutableStateOf(ColorPickerViewMode.QUICK_STRIP) }
  var selectedCategory by remember { mutableStateOf(GradientCategory.ALL) }

  when (viewMode) {
    ColorPickerViewMode.QUICK_STRIP -> {
      QuickColorStripView(
        currentHex = currentHex,
        currentStops = emptyList(),
        supportsGradient = false,
        onSelectSolidHex = onSelectSolidHex,
        onSelectGradient = { _, _, _, _, _ -> },
        onOpenCustomColor = { viewMode = ColorPickerViewMode.CUSTOM_PICKER },
        onOpenCustomGradient = { viewMode = ColorPickerViewMode.CUSTOM_PICKER },
        onExpandPalette = { viewMode = ColorPickerViewMode.FULL_PALETTE },
        onPickEyedropper = onPickEyedropper,
        isEyedropperActive = isEyedropperActive,
      )
    }

    ColorPickerViewMode.FULL_PALETTE -> {
      FullColorAndGradientPaletteView(
        currentHex = currentHex,
        currentStops = emptyList(),
        supportsGradient = false,
        selectedCategory = selectedCategory,
        onCategoryChange = { selectedCategory = it },
        onSelectSolidHex = onSelectSolidHex,
        onSelectGradient = { _, _, _, _, _ -> },
        onOpenCustomPicker = { viewMode = ColorPickerViewMode.CUSTOM_PICKER },
        onBack = { viewMode = ColorPickerViewMode.QUICK_STRIP },
      )
    }

    ColorPickerViewMode.CUSTOM_PICKER -> {
      CustomColorAndGradientPickerView(
        initialSolidHex = if (currentHex == "#00000000") "#000000" else currentHex,
        initialStopsHex = listOf("#000000", "#4F46E5"),
        initialAngleDeg = 0f,
        initialIsRadial = false,
        supportsGradient = false,
        activeTab = 0,
        onTabChange = {},
        onApplySolid = onSelectSolidHex,
        onApplyGradient = { _, _, _ -> },
        onBack = { viewMode = ColorPickerViewMode.QUICK_STRIP },
        onPickEyedropper = onPickEyedropper,
        isEyedropperActive = isEyedropperActive,
      )
    }
  }
}

@Composable
private fun QuickColorStripView(
  currentHex: String,
  currentStops: List<String>,
  supportsGradient: Boolean,
  onSelectSolidHex: (String) -> Unit,
  onSelectGradient: (String?, String?, Float?, List<String>, Boolean) -> Unit,
  onOpenCustomColor: () -> Unit,
  onOpenCustomGradient: () -> Unit,
  onExpandPalette: () -> Unit,
  onPickEyedropper: (() -> Unit)? = null,
  isEyedropperActive: Boolean = false,
) {
  val initialHsv = remember {
    val safeHex = if (currentHex.equals("#00000000", ignoreCase = true)) "#14B8A6" else currentHex
    hexToHsvAlpha(safeHex)
  }
  var hue by remember { mutableFloatStateOf(initialHsv.hue) }
  var sat by remember { mutableFloatStateOf(initialHsv.sat) }
  var value by remember { mutableFloatStateOf(initialHsv.value) }
  var lastEmittedHex by remember { mutableStateOf("") }

  LaunchedEffect(currentHex) {
    if (!currentHex.equals("#00000000", ignoreCase = true) && !currentHex.equals(lastEmittedHex, ignoreCase = true)) {
      val parsed = hexToHsvAlpha(currentHex)
      if (parsed.sat > 0.02f && parsed.value > 0.02f) {
        hue = parsed.hue
      }
      sat = parsed.sat
      value = parsed.value
    }
  }

  val swatchRow1 =
    remember {
      listOf("#000000", "#475569", "#94A3B8", "#FFFFFF", "#EF4444", "#F97316", "#F59E0B", "#EAB308")
    }
  val swatchRow2 =
    remember {
      listOf("#22C55E", "#14B8A6", "#06B6D4", "#3B82F6", "#4F46E5", "#8B5CF6", "#EC4899")
    }
  val isTransparent = currentHex.equals("#00000000", ignoreCase = true) && currentStops.isEmpty()

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(9.dp),
  ) {
    // Live 2D Saturation-Value gradient slide box
    SatValGradientBox(
      hue = hue,
      saturation = sat,
      value = value,
      onChange = { s, v ->
        sat = s
        value = v
        val hex = hsvAlphaToHex(hue, s, v, 1f)
        lastEmittedHex = hex
        onSelectSolidHex(hex)
      },
      modifier = Modifier.fillMaxWidth().height(106.dp),
    )

    // Hue Rainbow slider + live color preview chip
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      HueRainbowBar(
        hue = hue,
        onChange = { h ->
          hue = h
          val hex = hsvAlphaToHex(h, sat, value, 1f)
          lastEmittedHex = hex
          onSelectSolidHex(hex)
        },
        modifier = Modifier.weight(1f).height(22.dp),
      )
      Box(
        modifier =
          Modifier.size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isTransparent) Color.White else parseHexColor(currentHex))
            .border(1.5.dp, Color(0xFF7D776B), RoundedCornerShape(8.dp))
      )
    }

    // Swatches header + live hex
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        "Swatches",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = Color(0xFF6F6A60),
      )
      Text(
        if (isTransparent) "None" else currentHex.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = Color(0xFF857F73),
      )
    }

    // 2-row Swatches grid ending with the Eyedropper (color drop) button
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        swatchRow1.forEach { hex ->
          val isSel = currentStops.isEmpty() && hex.equals(currentHex, ignoreCase = true)
          Box(
            modifier =
              Modifier.weight(1f)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(parseHexColor(hex))
                .border(
                  width = if (isSel) 2.5.dp else 1.dp,
                  color = if (isSel) RetroFocusAmber else Color(0xFFCBD5E1),
                  shape = RoundedCornerShape(8.dp),
                )
                .clickable {
                  val parsed = hexToHsvAlpha(hex)
                  if (parsed.sat > 0.02f) hue = parsed.hue
                  sat = parsed.sat
                  value = parsed.value
                  lastEmittedHex = hex
                  onSelectSolidHex(hex)
                }
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        swatchRow2.forEach { hex ->
          val isSel = currentStops.isEmpty() && hex.equals(currentHex, ignoreCase = true)
          Box(
            modifier =
              Modifier.weight(1f)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(parseHexColor(hex))
                .border(
                  width = if (isSel) 2.5.dp else 1.dp,
                  color = if (isSel) RetroFocusAmber else Color(0xFFCBD5E1),
                  shape = RoundedCornerShape(8.dp),
                )
                .clickable {
                  val parsed = hexToHsvAlpha(hex)
                  if (parsed.sat > 0.02f) hue = parsed.hue
                  sat = parsed.sat
                  value = parsed.value
                  lastEmittedHex = hex
                  onSelectSolidHex(hex)
                }
          )
        }
        // Color Drop / Eyedropper button at the end of the Swatches grid
        Box(
          modifier =
            Modifier.weight(1f)
              .height(30.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(
                when {
                  isEyedropperActive -> RetroFocusAmber
                  onPickEyedropper != null -> Color(0xFFFFF4D6)
                  else -> Color(0xFFF3F2EE)
                }
              )
              .border(
                width = if (isEyedropperActive) 2.dp else 1.5.dp,
                color =
                  when {
                    isEyedropperActive -> RetroBtnInk
                    onPickEyedropper != null -> RetroFocusAmber
                    else -> Color(0xFFCBD5E1)
                  },
                shape = RoundedCornerShape(8.dp),
              )
              .clickable(enabled = onPickEyedropper != null) { onPickEyedropper?.invoke() }
              .testTag("color_panel_eyedropper_swatch_btn"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Colorize,
            contentDescription = "Pick color with eyedropper",
            tint = if (isEyedropperActive) Color.White else RetroBtnInk,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    // Compact action pills keeping All Swatches, Multi-Stop Gradients, No Fill, and HEX 1-tap away
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      item(key = "all_swatches") {
        Surface(
          onClick = onExpandPalette,
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          modifier = Modifier.height(32.dp).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)).testTag("color_expand_palette_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
            Text("All Swatches", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
          }
        }
      }

      if (supportsGradient) {
        item(key = "gradient_builder") {
          val isGrad = currentStops.size >= 2
          Surface(
            onClick = onOpenCustomGradient,
            shape = RoundedCornerShape(10.dp),
            color = if (isGrad) TealContainerLight.copy(alpha = 0.55f) else Color(0xFFF8FAFC),
            modifier =
              Modifier.height(32.dp)
                .border(1.dp, if (isGrad) TealAccent else Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                .testTag("gradient_custom_open_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Add, null, tint = TealPrimary, modifier = Modifier.size(15.dp))
              Text(
                "Gradient",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isGrad) TealOnContainerLight else TealPrimary,
              )
            }
          }
        }

        item(key = "no_fill") {
          val isTransparent = currentHex.equals("#00000000", ignoreCase = true) && currentStops.isEmpty()
          Surface(
            onClick = { onSelectSolidHex("#00000000") },
            shape = RoundedCornerShape(10.dp),
            color = if (isTransparent) TealContainerLight.copy(alpha = 0.55f) else Color(0xFFF8FAFC),
            modifier =
              Modifier.height(32.dp)
                .border(1.dp, if (isTransparent) TealAccent else Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                .testTag("color_no_fill_btn"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
              Text("No Fill", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }
      }

      item(key = "hex_custom") {
        Surface(
          onClick = onOpenCustomColor,
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          modifier = Modifier.height(32.dp).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp)).testTag("color_custom_plus_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(14.dp))
            Text("HEX / Alpha", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
          }
        }
      }

      if (onPickEyedropper != null) {
        item(key = "eyedropper_pill") {
          Surface(
            onClick = onPickEyedropper,
            shape = RoundedCornerShape(10.dp),
            color = if (isEyedropperActive) RetroFocusAmber else Color(0xFFFFF4D6),
            modifier =
              Modifier.height(32.dp)
                .border(
                  width = if (isEyedropperActive) 1.5.dp else 1.dp,
                  color = if (isEyedropperActive) RetroBtnInk else RetroFocusAmber,
                  shape = RoundedCornerShape(10.dp),
                )
                .testTag("color_panel_eyedropper_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                Icons.Rounded.Colorize,
                contentDescription = "Pick color",
                tint = if (isEyedropperActive) Color.White else RetroActiveInk,
                modifier = Modifier.size(14.dp),
              )
              Text(
                if (isEyedropperActive) "Tap shape…" else "Eyedropper",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isEyedropperActive) Color.White else RetroActiveInk,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FullColorAndGradientPaletteView(
  currentHex: String,
  currentStops: List<String>,
  supportsGradient: Boolean,
  selectedCategory: GradientCategory,
  onCategoryChange: (GradientCategory) -> Unit,
  onSelectSolidHex: (String) -> Unit,
  onSelectGradient: (String?, String?, Float?, List<String>, Boolean) -> Unit,
  onOpenCustomPicker: (Int) -> Unit,
  onBack: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(18.dp))
        }
        Text(
          "Default solid colors",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )
      }
      TextButton(
        onClick = { onOpenCustomPicker(0) },
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        modifier = Modifier.height(32.dp),
      ) {
        Icon(Icons.Rounded.Palette, null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Custom", style = MaterialTheme.typography.labelMedium)
      }
    }

    // Solid color grid (8 per row)
    val solidChunks = StudioSwatchHexes.chunked(8)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      solidChunks.forEachIndexed { rowIndex, rowHexes ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (rowIndex == 0) {
            RainbowPlusButton(
              contentDescription = "Add custom color",
              onClick = { onOpenCustomPicker(0) },
              modifier = Modifier.size(36.dp),
            )
            if (supportsGradient) {
              NoFillCircleButton(
                selected = currentHex.equals("#00000000", ignoreCase = true) && currentStops.isEmpty(),
                onClick = { onSelectSolidHex("#00000000") },
                modifier = Modifier.size(36.dp),
              )
            }
          }
          rowHexes.forEach { hex ->
            val isSel = currentStops.isEmpty() && hex.equals(currentHex, ignoreCase = true)
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(parseHexColor(hex))
                  .border(
                    width = if (isSel) 2.5.dp else 1.dp,
                    color = if (isSel) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(10.dp),
                  )
                  .clickable { onSelectSolidHex(hex) }
            )
          }
        }
      }
    }

    if (supportsGradient) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          "Default gradient colors",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )
        TextButton(
          onClick = { onOpenCustomPicker(1) },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
          modifier = Modifier.height(30.dp),
        ) {
          Text("+ Custom gradient", style = MaterialTheme.typography.labelMedium)
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(GradientCategory.entries) { cat ->
          FilterChip(
            selected = selectedCategory == cat,
            onClick = { onCategoryChange(cat) },
            label = { Text(cat.label, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      val gradients =
        remember(selectedCategory) {
          if (selectedCategory == GradientCategory.ALL) StudioGradientLibrary
          else StudioGradientLibrary.filter { it.category == selectedCategory }
        }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        gradients.chunked(6).forEach { rowGrads ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowGrads.forEach { grad ->
              val isSel = currentStops == grad.stopsHex
              GradientRoundedTile(
                stopsHex = grad.stopsHex,
                angleDeg = grad.defaultAngleDeg,
                isRadial = grad.isRadial,
                selected = isSel,
                onClick = {
                  onSelectGradient(
                    grad.stopsHex.first(),
                    grad.stopsHex.last(),
                    grad.defaultAngleDeg,
                    grad.stopsHex,
                    grad.isRadial,
                  )
                },
                modifier = Modifier.weight(1f).height(44.dp),
              )
            }
            repeat((6 - rowGrads.size).coerceAtLeast(0)) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CustomColorAndGradientPickerView(
  initialSolidHex: String,
  initialStopsHex: List<String>,
  initialAngleDeg: Float,
  initialIsRadial: Boolean,
  supportsGradient: Boolean,
  activeTab: Int,
  onTabChange: (Int) -> Unit,
  onApplySolid: (String) -> Unit,
  onApplyGradient: (List<String>, Float, Boolean) -> Unit,
  onBack: () -> Unit,
  onPickEyedropper: (() -> Unit)? = null,
  isEyedropperActive: Boolean = false,
) {
  val gradStops = remember(initialStopsHex) {
    mutableStateListOf<String>().apply {
      if (initialStopsHex.size >= 2) addAll(initialStopsHex.take(4))
      else addAll(listOf("#4F46E5", "#FB7185"))
    }
  }
  var activeStopIdx by remember { mutableIntStateOf(0) }
  var angleDeg by remember { mutableFloatStateOf(initialAngleDeg) }
  var isRadial by remember { mutableStateOf(initialIsRadial) }

  val targetHex =
    if (activeTab == 1 && supportsGradient) {
      gradStops.getOrElse(activeStopIdx.coerceIn(0, gradStops.lastIndex)) { "#4F46E5" }
    } else {
      initialSolidHex
    }

  val initialHsv = remember(activeTab, activeStopIdx) { hexToHsvAlpha(targetHex) }
  var hue by remember(activeTab, activeStopIdx) { mutableFloatStateOf(initialHsv.hue) }
  var sat by remember(activeTab, activeStopIdx) { mutableFloatStateOf(initialHsv.sat) }
  var value by remember(activeTab, activeStopIdx) { mutableFloatStateOf(initialHsv.value) }
  var alpha by remember(activeTab, activeStopIdx) { mutableFloatStateOf(initialHsv.alpha) }
  var hexField by remember(activeTab, activeStopIdx) { mutableStateOf(hsvAlphaToHex(hue, sat, value, alpha)) }

  fun pushLiveUpdate(newH: Float, newS: Float, newV: Float, newA: Float) {
    hue = newH.coerceIn(0f, 360f)
    sat = newS.coerceIn(0f, 1f)
    value = newV.coerceIn(0f, 1f)
    alpha = newA.coerceIn(0f, 1f)
    val hex = hsvAlphaToHex(hue, sat, value, alpha)
    hexField = hex
    if (activeTab == 1 && supportsGradient) {
      val safeIdx = activeStopIdx.coerceIn(0, gradStops.lastIndex)
      gradStops[safeIdx] = hex
      onApplyGradient(gradStops.toList(), angleDeg, isRadial)
    } else {
      onApplySolid(hex)
    }
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to swatches", modifier = Modifier.size(18.dp))
      }
      if (supportsGradient) {
        TabRow(
          selectedTabIndex = activeTab,
          modifier = Modifier.weight(1f),
        ) {
          Tab(
            selected = activeTab == 0,
            onClick = { onTabChange(0) },
            text = { Text("Solid color") },
          )
          Tab(
            selected = activeTab == 1,
            onClick = {
              onTabChange(1)
              onApplyGradient(gradStops.toList(), angleDeg, isRadial)
            },
            text = { Text("Gradient") },
          )
        }
      } else {
        Text(
          "Custom color",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          modifier = Modifier.padding(start = 4.dp),
        )
      }
    }

    if (activeTab == 1 && supportsGradient) {
      // Gradient Stops Editor (2 to 4 stops, tap to select, + to add, x to remove)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          "Gradient colors",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          gradStops.forEachIndexed { idx, stopHex ->
            val isSel = idx == activeStopIdx
            Box(contentAlignment = Alignment.TopEnd) {
              Box(
                modifier =
                  Modifier.size(38.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(stopHex))
                    .border(
                      width = if (isSel) 3.dp else 1.dp,
                      color = if (isSel) TealPrimary else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    )
                    .clickable { activeStopIdx = idx }
              )
              if (gradStops.size > 2) {
                Box(
                  modifier =
                    Modifier.size(16.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.surface)
                      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                      .clickable {
                        gradStops.removeAt(idx)
                        activeStopIdx = activeStopIdx.coerceIn(0, gradStops.lastIndex)
                        onApplyGradient(gradStops.toList(), angleDeg, isRadial)
                      },
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Rounded.Close, contentDescription = "Remove stop", modifier = Modifier.size(10.dp))
                }
              }
            }
          }

          if (gradStops.size < 4) {
            Surface(
              onClick = {
                val nextStop = listOf("#06B6D4", "#F59E0B", "#EC4899", "#10B981")[gradStops.size % 4]
                gradStops.add(nextStop)
                activeStopIdx = gradStops.lastIndex
                onApplyGradient(gradStops.toList(), angleDeg, isRadial)
              },
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.size(38.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Add, contentDescription = "Add gradient color stop", modifier = Modifier.size(20.dp))
              }
            }
          }
        }
      }

      // 5 Gradient Style thumbnails matching Canva (0°, 90°, 135°, 225°, Radial)
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          "Style",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GradientStyleOptions.forEach { opt ->
            val isSel =
              if (opt.isRadial) isRadial
              else !isRadial && kotlin.math.abs(angleDeg - opt.angleDeg) < 12f
            GradientRoundedTile(
              stopsHex = gradStops.toList(),
              angleDeg = opt.angleDeg,
              isRadial = opt.isRadial,
              selected = isSel,
              onClick = {
                angleDeg = opt.angleDeg
                isRadial = opt.isRadial
                onApplyGradient(gradStops.toList(), opt.angleDeg, opt.isRadial)
              },
              modifier = Modifier.weight(1f).height(44.dp),
            )
          }
        }
      }
    }

    // 2D Saturation-Value Color Box
    SatValGradientBox(
      hue = hue,
      saturation = sat,
      value = value,
      onChange = { s, v -> pushLiveUpdate(hue, s, v, alpha) },
      modifier = Modifier.fillMaxWidth().height(126.dp),
    )

    // Hue Rainbow Slider
    HueRainbowBar(
      hue = hue,
      onChange = { h -> pushLiveUpdate(h, sat, value, alpha) },
      modifier = Modifier.fillMaxWidth().height(26.dp),
    )

    // Alpha Opacity Slider
    AlphaSliderBar(
      hue = hue,
      sat = sat,
      value = value,
      alpha = alpha,
      onChange = { a -> pushLiveUpdate(hue, sat, value, a) },
      modifier = Modifier.fillMaxWidth().height(24.dp),
    )

    // HEX Editor Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.hsv(hue, sat, value, alpha))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
      )
      OutlinedTextField(
        value = hexField,
        onValueChange = { raw ->
          val cleaned = raw.uppercase().take(9)
          hexField = cleaned
        },
        label = { Text("HEX") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      Button(
        onClick = {
          val normalized = if (hexField.startsWith("#")) hexField else "#$hexField"
          val parsed = hexToHsvAlpha(normalized)
          pushLiveUpdate(parsed.hue, parsed.sat, parsed.value, parsed.alpha)
        },
        modifier = Modifier.height(48.dp),
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Apply")
      }
      if (onPickEyedropper != null) {
        Surface(
          onClick = onPickEyedropper,
          shape = RoundedCornerShape(10.dp),
          color = if (isEyedropperActive) RetroFocusAmber else Color(0xFFFFF4D6),
          modifier =
            Modifier.size(48.dp)
              .border(
                width = if (isEyedropperActive) 2.dp else 1.5.dp,
                color = if (isEyedropperActive) RetroBtnInk else RetroFocusAmber,
                shape = RoundedCornerShape(10.dp),
              )
              .testTag("custom_color_eyedropper_btn"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.Rounded.Colorize,
              contentDescription = "Pick color with eyedropper",
              tint = if (isEyedropperActive) Color.White else RetroBtnInk,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SatValGradientBox(
  hue: Float,
  saturation: Float,
  value: Float,
  onChange: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val pureHue = Color.hsv(hue.coerceIn(0f, 360f), 1f, 1f)
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        .pointerInput(hue) {
          detectTapGestures { pos ->
            val s = (pos.x / size.width.toFloat()).coerceIn(0f, 1f)
            val v = (1f - pos.y / size.height.toFloat()).coerceIn(0f, 1f)
            onChange(s, v)
          }
        }
        .pointerInput(hue) {
          detectDragGestures { change, _ ->
            change.consume()
            val s = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
            val v = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
            onChange(s, v)
          }
        }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush = Brush.horizontalGradient(listOf(Color.White, pureHue))
      )
      drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
      )
      val thumbX = saturation.coerceIn(0f, 1f) * size.width
      val thumbY = (1f - value.coerceIn(0f, 1f)) * size.height
      drawCircle(
        color = Color.White,
        radius = 10.dp.toPx(),
        center = Offset(thumbX, thumbY),
        style = Stroke(width = 3.dp.toPx()),
      )
      drawCircle(
        color = Color.Black.copy(alpha = 0.45f),
        radius = 11.5.dp.toPx(),
        center = Offset(thumbX, thumbY),
        style = Stroke(width = 1.dp.toPx()),
      )
    }
  }
}

@Composable
private fun HueRainbowBar(
  hue: Float,
  onChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rainbow =
    remember {
      listOf(
        Color(0xFFFF0000),
        Color(0xFFFFFF00),
        Color(0xFF00FF00),
        Color(0xFF00FFFF),
        Color(0xFF0000FF),
        Color(0xFFFF00FF),
        Color(0xFFFF0000),
      )
    }
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(99.dp))
        .pointerInput(Unit) {
          detectTapGestures { pos ->
            onChange((pos.x / size.width.toFloat()).coerceIn(0f, 1f) * 360f)
          }
        }
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            onChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f) * 360f)
          }
        }
  ) {
    Spacer(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          val brush = Brush.horizontalGradient(rainbow)
          val radius = size.height * 0.46f
          val halfH = size.height / 2f
          val corner = CornerRadius(halfH, halfH)
          val indicatorStroke = Stroke(width = 3.dp.toPx())
          onDrawBehind {
            drawRoundRect(
              brush = brush,
              cornerRadius = corner,
            )
            val x = (hue.coerceIn(0f, 360f) / 360f) * size.width
            drawCircle(
              color = Color.White,
              radius = radius,
              center = Offset(x.coerceIn(halfH, (size.width - halfH).coerceAtLeast(halfH)), halfH),
              style = indicatorStroke,
            )
          }
        }
    )
  }
}

@Composable
private fun AlphaSliderBar(
  hue: Float,
  sat: Float,
  value: Float,
  alpha: Float,
  onChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val opaque =
    remember(hue, sat, value) {
      Color.hsv(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
    }
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(99.dp))
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(99.dp))
        .pointerInput(Unit) {
          detectTapGestures { pos ->
            onChange((pos.x / size.width.toFloat()).coerceIn(0f, 1f))
          }
        }
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            onChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
          }
        }
  ) {
    Spacer(
      modifier =
        Modifier.fillMaxSize().drawWithCache {
          val cell = (size.height / 2f).coerceAtLeast(2f)
          val halfH = size.height / 2f
          val corner = CornerRadius(halfH, halfH)
          val alphaBrush = Brush.horizontalGradient(listOf(opaque.copy(alpha = 0f), opaque))
          val indicatorStroke = Stroke(width = 3.dp.toPx())
          val indicatorRadius = size.height * 0.44f
          onDrawBehind {
            var colIdx = 0
            var xPos = 0f
            while (xPos < size.width) {
              val c1 = if (colIdx % 2 == 0) Color(0xFFE2E8F0) else Color.White
              val c2 = if (colIdx % 2 == 0) Color.White else Color(0xFFE2E8F0)
              drawRect(c1, Offset(xPos, 0f), Size(cell, cell))
              drawRect(c2, Offset(xPos, cell), Size(cell, cell))
              xPos += cell
              colIdx++
            }
            drawRoundRect(
              brush = alphaBrush,
              cornerRadius = corner,
            )
            val x = alpha.coerceIn(0f, 1f) * size.width
            drawCircle(
              color = Color.White,
              radius = indicatorRadius,
              center = Offset(x.coerceIn(halfH, (size.width - halfH).coerceAtLeast(halfH)), halfH),
              style = indicatorStroke,
            )
          }
        }
    )
  }
}

@Composable
private fun RainbowPlusButton(
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(34.dp)
        .clip(CircleShape)
        .background(
          Brush.sweepGradient(
            listOf(
              Color(0xFFEF4444),
              Color(0xFFF59E0B),
              Color(0xFF10B981),
              Color(0xFF06B6D4),
              Color(0xFF4F46E5),
              Color(0xFFEC4899),
              Color(0xFFEF4444),
            )
          )
        )
        .clickable(onClick = onClick)
        .padding(3.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier.fillMaxSize().clip(CircleShape).background(MaterialTheme.colorScheme.surface),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        Icons.Rounded.Add,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun NoFillCircleButton(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(34.dp)
        .clip(CircleShape)
        .background(Color.White)
        .border(
          width = if (selected) 3.dp else 1.5.dp,
          color = if (selected) TealPrimary else Color(0xFFCBD5E1),
          shape = CircleShape,
        )
        .clickable(onClick = onClick)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawLine(
        color = Color(0xFFEF4444),
        start = Offset(size.width * 0.2f, size.height * 0.8f),
        end = Offset(size.width * 0.8f, size.height * 0.2f),
        strokeWidth = 2.5.dp.toPx(),
      )
    }
  }
}

@Composable
private fun GradientCircleTile(
  stopsHex: List<String>,
  angleDeg: Float,
  isRadial: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors =
    remember(stopsHex) {
      stopsHex.map { parseHexColor(it) }.ifEmpty { listOf(TealPrimary, Color(0xFFFB7185)) }
    }
  Spacer(
    modifier =
      modifier
        .clip(CircleShape)
        .border(
          width = if (selected) 3.dp else 1.dp,
          color = if (selected) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
          shape = CircleShape,
        )
        .clickable(onClick = onClick)
        .drawWithCache {
          val brush = previewGradientBrush(colors, angleDeg, isRadial, size.width, size.height)
          onDrawBehind { drawCircle(brush = brush) }
        }
  )
}

@Composable
private fun GradientRoundedTile(
  stopsHex: List<String>,
  angleDeg: Float,
  isRadial: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors =
    remember(stopsHex) {
      stopsHex.map { parseHexColor(it) }.ifEmpty { listOf(TealPrimary, Color(0xFFFB7185)) }
    }
  Spacer(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .border(
          width = if (selected) 2.5.dp else 1.dp,
          color = if (selected) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
          shape = RoundedCornerShape(10.dp),
        )
        .clickable(onClick = onClick)
        .drawWithCache {
          val brush = previewGradientBrush(colors, angleDeg, isRadial, size.width, size.height)
          onDrawBehind { drawRect(brush = brush) }
        }
  )
}

private fun previewGradientBrush(
  colors: List<Color>,
  angleDeg: Float,
  isRadial: Boolean,
  w: Float,
  h: Float,
): Brush {
  val safe = if (colors.size >= 2) colors else listOf(colors.first(), colors.first())
  if (isRadial) {
    return Brush.radialGradient(
      colors = safe,
      center = Offset(w / 2f, h / 2f),
      radius = max(w, h).coerceAtLeast(1f) * 0.6f,
    )
  }
  val rad = angleDeg * (PI / 180.0)
  val dx = cos(rad).toFloat()
  val dy = sin(rad).toFloat()
  val cx = w / 2f
  val cy = h / 2f
  return Brush.linearGradient(
    colors = safe,
    start = Offset(cx - dx * cx, cy - dy * cy),
    end = Offset(cx + dx * cx, cy + dy * cy),
  )
}

private data class HsvAlpha(
  val hue: Float,
  val sat: Float,
  val value: Float,
  val alpha: Float,
)

private fun hexToHsvAlpha(hex: String): HsvAlpha {
  val c = parseHexColor(hex, TealPrimary)
  val hsv = FloatArray(3)
  AndroidColor.colorToHSV(c.toArgb(), hsv)
  return HsvAlpha(hsv[0], hsv[1], hsv[2], c.alpha)
}

private fun hsvAlphaToHex(hue: Float, sat: Float, value: Float, alpha: Float): String {
  val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
  val rgb = AndroidColor.HSVToColor(floatArrayOf(hue.coerceIn(0f, 360f), sat.coerceIn(0f, 1f), value.coerceIn(0f, 1f)))
  return if (a >= 254) {
    String.format("#%06X", rgb and 0xFFFFFF)
  } else {
    String.format("#%02X%06X", a, rgb and 0xFFFFFF)
  }
}

/**
 * Dedicated neo-brutalist Custom Gradient editor opened directly from the Gradient tool.
 * Supports 2–5 editable color stops, reverse/clear actions, Linear/Radial presets,
 * custom angle slider, quick gradient presets, and live 2D HSV + HEX editing per stop.
 */
@Composable
fun CustomGradientPickerSheet(
  primary: CanvasElement,
  onSelectGradient: (startHex: String?, endHex: String?, angleDeg: Float?, stopsHex: List<String>, isRadial: Boolean) -> Unit,
) {
  val baseFillHex =
    when (primary) {
      is ShapeElement -> primary.fillColorHex
      is VectorPathElement -> primary.fillColorHex ?: "#4F46E5"
      is VectorIconElement -> primary.fillColorHex
      is TextElement -> primary.colorHex
      else -> "#4F46E5"
    }.let { if (it.equals("#00000000", ignoreCase = true)) "#4F46E5" else it }

  val initialStops: List<String> =
    when (primary) {
      is ShapeElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(baseFillHex, primary.gradientHexEnd)
          else -> listOf(baseFillHex, "#FB7185")
        }
      is VectorPathElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(baseFillHex, primary.gradientHexEnd)
          else -> listOf(baseFillHex, "#FB7185")
        }
      is VectorIconElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(baseFillHex, primary.gradientHexEnd)
          else -> listOf(baseFillHex, "#FB7185")
        }
      is TextElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(baseFillHex, primary.gradientHexEnd)
          else -> listOf(baseFillHex, "#FB7185")
        }
      else -> listOf("#4F46E5", "#FB7185")
    }

  val initialAngle =
    when (primary) {
      is ShapeElement -> primary.gradientAngleDeg
      is VectorPathElement -> primary.gradientAngleDeg
      is VectorIconElement -> primary.gradientAngleDeg
      is TextElement -> primary.gradientAngleDeg
      else -> 45f
    }

  val initialRadial =
    when (primary) {
      is ShapeElement -> primary.isRadialGradient
      is VectorPathElement -> primary.isRadialGradient
      is VectorIconElement -> primary.isRadialGradient
      is TextElement -> primary.isRadialGradient
      else -> false
    }

  val gradStops =
    remember(primary.id) {
      mutableStateListOf<String>().apply {
        addAll(initialStops.take(5))
      }
    }
  var activeStopIdx by remember(primary.id) { mutableIntStateOf(0) }
  var angleDeg by remember(primary.id) { mutableFloatStateOf(initialAngle) }
  var isRadial by remember(primary.id) { mutableStateOf(initialRadial) }

  val targetHex = gradStops.getOrElse(activeStopIdx.coerceIn(0, gradStops.lastIndex)) { "#4F46E5" }
  val initialHsv = remember(primary.id, activeStopIdx) { hexToHsvAlpha(targetHex) }
  var hue by remember(primary.id, activeStopIdx) { mutableFloatStateOf(initialHsv.hue) }
  var sat by remember(primary.id, activeStopIdx) { mutableFloatStateOf(initialHsv.sat) }
  var value by remember(primary.id, activeStopIdx) { mutableFloatStateOf(initialHsv.value) }
  var alpha by remember(primary.id, activeStopIdx) { mutableFloatStateOf(initialHsv.alpha) }
  var hexField by remember(primary.id, activeStopIdx) { mutableStateOf(hsvAlphaToHex(hue, sat, value, alpha)) }

  fun syncPickerToStop(hex: String) {
    val parsed = hexToHsvAlpha(hex)
    hue = parsed.hue
    sat = parsed.sat
    value = parsed.value
    alpha = parsed.alpha
    hexField = hex
  }

  fun pushLiveUpdate(newH: Float, newS: Float, newV: Float, newA: Float) {
    hue = newH.coerceIn(0f, 360f)
    sat = newS.coerceIn(0f, 1f)
    value = newV.coerceIn(0f, 1f)
    alpha = newA.coerceIn(0f, 1f)
    val hex = hsvAlphaToHex(hue, sat, value, alpha)
    hexField = hex
    val safeIdx = activeStopIdx.coerceIn(0, gradStops.lastIndex)
    gradStops[safeIdx] = hex
    val stopsList = gradStops.toList()
    onSelectGradient(stopsList.firstOrNull(), stopsList.lastOrNull(), angleDeg, stopsList, isRadial)
  }

  fun applyAll(stops: List<String>, angle: Float, radial: Boolean) {
    onSelectGradient(stops.firstOrNull(), stops.lastOrNull(), angle, stops, radial)
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag("custom_gradient_sheet"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Live gradient preview bar + Reverse & Clear actions
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val previewStops = gradStops.map { parseHexColor(it) }
      Box(
        modifier =
          Modifier.weight(1f)
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .drawWithCache {
              val brush = previewGradientBrush(previewStops, angleDeg, isRadial, size.width, size.height)
              onDrawBehind {
                drawRect(brush = brush)
              }
            }
            .border(2.dp, NeoEdBlack, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = if (isRadial) "Radial" else "Linear ${angleDeg.roundToInt()}°",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = Color.White,
          modifier =
            Modifier.background(Color.Black.copy(alpha = 0.48f), RoundedCornerShape(99.dp))
              .padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }

      NeoEdButton(
        onClick = {
          val reversed = gradStops.reversed()
          gradStops.clear()
          gradStops.addAll(reversed)
          val selectedHex = gradStops.getOrElse(activeStopIdx.coerceIn(0, gradStops.lastIndex)) { "#4F46E5" }
          syncPickerToStop(selectedHex)
          applyAll(gradStops.toList(), angleDeg, isRadial)
        },
        backgroundColor = NeoEdWhite,
        cornerRadius = 10.dp,
        shadowHeight = 2.dp,
        modifier = Modifier.height(38.dp).testTag("custom_gradient_reverse_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Rounded.SwapHoriz, contentDescription = "Reverse gradient", tint = NeoEdBlack, modifier = Modifier.size(16.dp))
          Text(
            text = "Flip",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = NeoEdBlack,
          )
        }
      }

      NeoEdButton(
        onClick = {
          val keepSolid = gradStops.firstOrNull() ?: "#4F46E5"
          onSelectGradient(keepSolid, null, angleDeg, emptyList(), false)
        },
        backgroundColor = NeoEdWhite,
        cornerRadius = 10.dp,
        shadowHeight = 2.dp,
        modifier = Modifier.height(38.dp).testTag("custom_gradient_clear_btn"),
      ) {
        Text(
          text = "Solid",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = NeoEdBlack,
          modifier = Modifier.padding(horizontal = 10.dp),
        )
      }
    }

    // Color Stops Editor (2 to 5 stops)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Color Stops (tap a stop to customize)",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = NeoEdBlack,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        gradStops.forEachIndexed { idx, stopHex ->
          val isSel = idx == activeStopIdx
          Box(contentAlignment = Alignment.TopEnd) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(parseHexColor(stopHex))
                  .border(
                    width = if (isSel) 3.dp else 2.dp,
                    color = if (isSel) NeoEdPurple else NeoEdBlack,
                    shape = CircleShape,
                  )
                  .clickable {
                    activeStopIdx = idx
                    syncPickerToStop(stopHex)
                  }
                  .testTag("custom_gradient_stop_$idx"),
            )
            if (gradStops.size > 2) {
              Box(
                modifier =
                  Modifier.size(18.dp)
                    .clip(CircleShape)
                    .background(NeoEdWhite)
                    .border(1.5.dp, NeoEdBlack, CircleShape)
                    .clickable {
                      gradStops.removeAt(idx)
                      activeStopIdx = activeStopIdx.coerceIn(0, gradStops.lastIndex)
                      syncPickerToStop(gradStops[activeStopIdx])
                      applyAll(gradStops.toList(), angleDeg, isRadial)
                    },
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Close, contentDescription = "Remove stop", tint = NeoEdBlack, modifier = Modifier.size(11.dp))
              }
            }
          }
        }

        if (gradStops.size < 5) {
          Surface(
            onClick = {
              val nextStop = listOf("#06B6D4", "#F59E0B", "#EC4899", "#10B981", "#8B5CF6")[gradStops.size % 5]
              gradStops.add(nextStop)
              activeStopIdx = gradStops.lastIndex
              syncPickerToStop(nextStop)
              applyAll(gradStops.toList(), angleDeg, isRadial)
            },
            shape = CircleShape,
            color = NeoEdYellow,
            border = androidx.compose.foundation.BorderStroke(2.dp, NeoEdBlack),
            modifier = Modifier.minimumInteractiveComponentSize().size(38.dp).testTag("custom_gradient_add_stop"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Add, contentDescription = "Add gradient color stop", tint = NeoEdBlack, modifier = Modifier.size(20.dp))
            }
          }
        }
      }
    }

    // Style & Angle controls
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Direction & Style",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = NeoEdBlack,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GradientStyleOptions.forEach { opt ->
          val isSel =
            if (opt.isRadial) isRadial
            else !isRadial && kotlin.math.abs(angleDeg - opt.angleDeg) < 12f
          GradientRoundedTile(
            stopsHex = gradStops.toList(),
            angleDeg = opt.angleDeg,
            isRadial = opt.isRadial,
            selected = isSel,
            onClick = {
              angleDeg = opt.angleDeg
              isRadial = opt.isRadial
              applyAll(gradStops.toList(), opt.angleDeg, opt.isRadial)
            },
            modifier = Modifier.weight(1f).height(42.dp),
          )
        }
      }

      if (!isRadial) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Angle ${angleDeg.roundToInt()}°",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = NeoEdBlack,
            modifier = Modifier.width(74.dp),
          )
          Slider(
            value = angleDeg.coerceIn(0f, 360f),
            onValueChange = { deg ->
              angleDeg = deg
              applyAll(gradStops.toList(), deg, false)
            },
            valueRange = 0f..360f,
            colors = SliderDefaults.colors(
              thumbColor = NeoEdYellow,
              activeTrackColor = NeoEdPurple,
              inactiveTrackColor = Color(0xFFE5E5E5),
            ),
            modifier = Modifier.weight(1f).height(28.dp),
          )
        }
      }
    }

    // 2D Saturation-Value Box + Hue + Alpha for the selected stop
    SatValGradientBox(
      hue = hue,
      saturation = sat,
      value = value,
      onChange = { s, v -> pushLiveUpdate(hue, s, v, alpha) },
      modifier = Modifier.fillMaxWidth().height(120.dp),
    )

    HueRainbowBar(
      hue = hue,
      onChange = { h -> pushLiveUpdate(h, sat, value, alpha) },
      modifier = Modifier.fillMaxWidth().height(26.dp),
    )

    AlphaSliderBar(
      hue = hue,
      sat = sat,
      value = value,
      alpha = alpha,
      onChange = { a -> pushLiveUpdate(hue, sat, value, a) },
      modifier = Modifier.fillMaxWidth().height(24.dp),
    )

    // HEX Editor Row for active stop
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.hsv(hue, sat, value, alpha))
            .border(2.dp, NeoEdBlack, RoundedCornerShape(10.dp))
      )
      OutlinedTextField(
        value = hexField,
        onValueChange = { raw -> hexField = raw.uppercase().take(9) },
        label = { Text("Stop ${activeStopIdx + 1} HEX") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      Button(
        onClick = {
          val normalized = if (hexField.startsWith("#")) hexField else "#$hexField"
          val parsed = hexToHsvAlpha(normalized)
          pushLiveUpdate(parsed.hue, parsed.sat, parsed.value, parsed.alpha)
        },
        modifier = Modifier.height(48.dp),
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Apply")
      }
    }

    // Quick gradient presets row
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Quick Presets",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = NeoEdBlack,
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(StudioGradientLibrary) { grad ->
          val stops = grad.stopsHex
          val isSel = gradStops.toList() == stops
          GradientRoundedTile(
            stopsHex = stops,
            angleDeg = grad.defaultAngleDeg,
            isRadial = grad.isRadial,
            selected = isSel,
            onClick = {
              gradStops.clear()
              gradStops.addAll(stops.take(5))
              activeStopIdx = 0
              angleDeg = grad.defaultAngleDeg
              isRadial = grad.isRadial
              syncPickerToStop(stops.first())
              applyAll(stops.take(5), grad.defaultAngleDeg, grad.isRadial)
            },
            modifier = Modifier.minimumInteractiveComponentSize().size(36.dp),
          )
        }
      }
    }
  }
}
