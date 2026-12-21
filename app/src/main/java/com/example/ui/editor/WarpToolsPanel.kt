package com.example.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CanvasElement
import com.example.model.DrawStrokeElement
import com.example.model.ShapeElement
import com.example.model.StudioToolMode
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import kotlin.math.roundToInt

/**
 * Compact Warp & Width panel shown when a Shape or Path is selected.
 * Contains all 8 tools (Width, Warp, Twirl, Pucker, Bloat, Scallop, Crystallize, Wrinkle)
 * with only a direct Size slider (or Stroke Width + presets for Width Tool) — no extra edit clutter
 * so the shape remains wide open and easy to tap/hold on the canvas.
 */
@Composable
internal fun WarpToolsPanel(
  uiState: EditorUiState,
  primary: CanvasElement,
  onSelectTool: (StudioToolMode) -> Unit,
  onSetElementStrokeWidth: (Float) -> Unit,
  onApplyWidthProfilePreset: (String) -> Unit,
  onSetLiquifyBrushSize: (Float) -> Unit,
) {
  val activeMode = uiState.activeToolMode
  val isWidthMode = activeMode == StudioToolMode.WIDTH_TOOL
  val activeStrokeWidthDp =
    when (primary) {
      is ShapeElement -> primary.strokeWidthDp
      is VectorPathElement -> primary.strokeWidthDp
      is DrawStrokeElement -> (primary.strokeWidthPx / 2f).coerceIn(0f, 48f)
      is VectorIconElement -> (primary.strokeWidthScale * 4f).coerceIn(0f, 48f)
      else -> 4f
    }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // 4×2 compact Soft UI grid of all 8 Warp & Width tools
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
      WARP_FLYOUT_TOOLS.chunked(4).forEach { rowTools ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          rowTools.forEach { spec ->
            val selected = activeMode == spec.mode
            val fg = SoftInk
            val shortLabel =
              when (spec.mode) {
                StudioToolMode.WIDTH_TOOL -> "Width"
                StudioToolMode.WARP_TOOL -> "Warp"
                StudioToolMode.TWIRL_TOOL -> "Twirl"
                StudioToolMode.PUCKER_TOOL -> "Pucker"
                StudioToolMode.BLOAT_TOOL -> "Bloat"
                StudioToolMode.SCALLOP_TOOL -> "Scallop"
                StudioToolMode.CRYSTALLIZE_TOOL -> "Crystal"
                StudioToolMode.WRINKLE_TOOL -> "Wrinkle"
                else -> spec.label
              }
            NeoEdButton(
              onClick = { onSelectTool(spec.mode) },
              backgroundColor = if (selected) SoftAmber else SoftSurfaceBright,
              cornerRadius = 14.dp,
              shadowHeight = if (selected) 3.dp else 2.dp,
              modifier =
                Modifier.weight(1f)
                  .heightIn(min = 50.dp)
                  .testTag("warp_panel_tool_${spec.mode.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                NeoSubToolIcon(
                  mode = spec.mode,
                  color = fg,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = shortLabel,
                  fontFamily = NeoEdSpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  color = fg,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    if (isWidthMode) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .softWellSurface(cornerRadius = 14.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "${activeStrokeWidthDp.roundToInt()} pt",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = SoftInk,
          modifier = Modifier.width(38.dp),
        )
        Slider(
          value = activeStrokeWidthDp.coerceIn(0f, 48f),
          onValueChange = onSetElementStrokeWidth,
          valueRange = 0f..48f,
          colors = SliderDefaults.colors(
            thumbColor = SoftAmberBottom,
            activeTrackColor = SoftAmber,
            inactiveTrackColor = Color(0xFFD9D5CB),
          ),
          modifier = Modifier.weight(1f).testTag("warp_width_stroke_slider"),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        listOf("Reset", "Taper", "Wedge", "Wave").forEach { preset ->
          NeoEdButton(
            onClick = { onApplyWidthProfilePreset(preset) },
            backgroundColor = if (preset == "Reset") SoftSurfaceBright else SoftAmber.copy(alpha = 0.85f),
            cornerRadius = 12.dp,
            shadowHeight = 2.dp,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .heightIn(min = 44.dp)
                .testTag("warp_width_preset_${preset.lowercase()}"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 14.dp),
            ) {
              Text(
                text = preset,
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = SoftInk,
              )
            }
          }
        }
      }
    } else {
      // Single clean brush size control inside a recessed Soft UI well
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .softWellSurface(cornerRadius = 14.dp)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "Size",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = SoftInk,
          modifier = Modifier.width(34.dp),
        )
        IconButton(
          onClick = { onSetLiquifyBrushSize((uiState.liquifyBrushSizeDp - 8f).coerceAtLeast(16f)) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("warp_size_minus"),
        ) {
          Icon(Icons.Rounded.Remove, contentDescription = "Decrease brush size", tint = SoftInk, modifier = Modifier.size(18.dp))
        }
        Slider(
          value = uiState.liquifyBrushSizeDp.coerceIn(16f, 140f),
          onValueChange = onSetLiquifyBrushSize,
          valueRange = 16f..140f,
          colors = SliderDefaults.colors(
            thumbColor = SoftAmberBottom,
            activeTrackColor = SoftAmber,
            inactiveTrackColor = Color(0xFFD9D5CB),
          ),
          modifier = Modifier.weight(1f).testTag("warp_size_slider"),
        )
        IconButton(
          onClick = { onSetLiquifyBrushSize((uiState.liquifyBrushSizeDp + 8f).coerceAtMost(140f)) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("warp_size_plus"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "Increase brush size", tint = SoftInk, modifier = Modifier.size(18.dp))
        }
        Text(
          text = "${uiState.liquifyBrushSizeDp.roundToInt()}",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = SoftInk,
          modifier = Modifier.width(28.dp),
        )
      }
    }
  }
}
