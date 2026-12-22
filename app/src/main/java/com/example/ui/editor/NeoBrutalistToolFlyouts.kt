package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioToolMode
import com.example.ui.components.drawVectorShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class EditorToolFlyout {
  SELECT,
  PEN,
  TYPE,
  SHAPE,
  ROTATE,
  WARP,
}

internal data class FlyoutToolSpec(
  val mode: StudioToolMode,
  val label: String,
  val shortcut: String = "",
)

internal data class FlyoutShapeSpec(
  val kind: ShapeKind,
  val label: String,
  val shortcut: String = "",
)

internal val SELECT_FLYOUT_TOOLS = listOf(
  FlyoutToolSpec(StudioToolMode.SELECT, "Selection Tool", "V"),
  FlyoutToolSpec(StudioToolMode.DIRECT_SELECT, "Direct Selection", "A"),
)

internal val PEN_FLYOUT_TOOLS = listOf(
  FlyoutToolSpec(StudioToolMode.PEN, "Pen Tool", "P"),
  FlyoutToolSpec(StudioToolMode.ADD_ANCHOR_POINT, "Add Anchor Point", "+"),
  FlyoutToolSpec(StudioToolMode.DELETE_ANCHOR_POINT, "Delete Anchor Point", "-"),
  FlyoutToolSpec(StudioToolMode.ANCHOR_POINT, "Anchor Point Tool", "C"),
)

internal val TYPE_FLYOUT_TOOLS = listOf(
  FlyoutToolSpec(StudioToolMode.TEXT_TOOL, "Type Tool", "T"),
  FlyoutToolSpec(StudioToolMode.AREA_TYPE_TOOL, "Area Type Tool"),
  FlyoutToolSpec(StudioToolMode.TYPE_ON_PATH_TOOL, "Type on a Path"),
)

internal val SHAPE_FLYOUT_SHAPES = listOf(
  FlyoutShapeSpec(ShapeKind.RECTANGLE, "Rectangle", "M"),
  FlyoutShapeSpec(ShapeKind.ROUNDED_RECT, "Rounded Rect"),
  FlyoutShapeSpec(ShapeKind.CIRCLE, "Ellipse", "L"),
  FlyoutShapeSpec(ShapeKind.POLYGON, "Polygon"),
  FlyoutShapeSpec(ShapeKind.STAR, "Star"),
)

internal val SHAPE_FLYOUT_LINES = listOf(
  FlyoutShapeSpec(ShapeKind.LINE, "Line Segment", "\\"),
  FlyoutShapeSpec(ShapeKind.ARC_LINE, "Arc"),
  FlyoutShapeSpec(ShapeKind.SPIRAL_LINE, "Spiral"),
  FlyoutShapeSpec(ShapeKind.RECT_GRID, "Rect. Grid"),
  FlyoutShapeSpec(ShapeKind.POLAR_GRID, "Polar Grid"),
)

internal val ROTATE_FLYOUT_TOOLS = listOf(
  FlyoutToolSpec(StudioToolMode.ROTATE_TOOL, "Rotate Tool", "R"),
  FlyoutToolSpec(StudioToolMode.REFLECT_TOOL, "Reflect Tool", "O"),
)

internal val WARP_FLYOUT_TOOLS = listOf(
  FlyoutToolSpec(StudioToolMode.WIDTH_TOOL, "Width Tool", "W"),
  FlyoutToolSpec(StudioToolMode.WARP_TOOL, "Warp Tool", "R"),
  FlyoutToolSpec(StudioToolMode.TWIRL_TOOL, "Twirl Tool"),
  FlyoutToolSpec(StudioToolMode.PUCKER_TOOL, "Pucker Tool"),
  FlyoutToolSpec(StudioToolMode.BLOAT_TOOL, "Bloat Tool"),
  FlyoutToolSpec(StudioToolMode.SCALLOP_TOOL, "Scallop Tool"),
  FlyoutToolSpec(StudioToolMode.CRYSTALLIZE_TOOL, "Crystallize Tool"),
  FlyoutToolSpec(StudioToolMode.WRINKLE_TOOL, "Wrinkle Tool"),
)

internal val ALLOWED_SHAPE_TOOL_KINDS: List<ShapeKind> =
  (SHAPE_FLYOUT_SHAPES + SHAPE_FLYOUT_LINES).map { it.kind }

@Composable
internal fun NeoToolFlyoutPopover(
  activeFlyout: EditorToolFlyout?,
  activeToolMode: StudioToolMode,
  prefersReducedMotion: Boolean,
  onSelectTool: (StudioToolMode) -> Unit,
  onAddShape: (ShapeKind) -> Unit,
  onOpenTextSheet: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = activeFlyout != null,
    enter =
      if (prefersReducedMotion) fadeIn(snap())
      else fadeIn(tween(130)) + scaleIn(
        initialScale = 0.94f,
        transformOrigin = TransformOrigin(0.5f, 1f),
        animationSpec = tween(140),
      ),
    exit =
      if (prefersReducedMotion) fadeOut(snap())
      else fadeOut(tween(100)) + scaleOut(
        targetScale = 0.95f,
        transformOrigin = TransformOrigin(0.5f, 1f),
        animationSpec = tween(110),
      ),
    modifier = modifier.fillMaxWidth(),
  ) {
    val flyout = activeFlyout ?: return@AnimatedVisibility
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(max = 420.dp)
          .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 10.dp)
          .padding(12.dp)
          .verticalScroll(rememberScrollState())
          .testTag("tool_flyout_${flyout.name.lowercase()}"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val headerTitle =
        when (flyout) {
          EditorToolFlyout.SELECT -> "Selection Tools"
          EditorToolFlyout.PEN -> "Pen Tools"
          EditorToolFlyout.TYPE -> "Type Tools"
          EditorToolFlyout.SHAPE -> "Shape & Line Tools"
          EditorToolFlyout.ROTATE -> "Rotate & Reflect"
          EditorToolFlyout.WARP -> "Warp & Width Tools"
        }

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = headerTitle.uppercase(),
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 10.sp,
          letterSpacing = 1.0.sp,
          color = RetroLabel,
        )
        NeoEdButton(
          onClick = onDismiss,
          backgroundColor = RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.size(30.dp),
        ) {
          Text(
            text = "✕",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = RetroBtnInk,
          )
        }
      }

      when (flyout) {
        EditorToolFlyout.SELECT -> {
          FlyoutToolsTwoColGrid(
            specs = SELECT_FLYOUT_TOOLS,
            activeToolMode = activeToolMode,
            activeBg = RetroActiveBottom,
            activeFg = RetroActiveInk,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { mode ->
              onDismiss()
              onSelectTool(mode)
            },
          )
        }

        EditorToolFlyout.PEN -> {
          FlyoutToolsTwoColGrid(
            specs = PEN_FLYOUT_TOOLS,
            activeToolMode = activeToolMode,
            activeBg = RetroActiveBottom,
            activeFg = RetroActiveInk,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { mode ->
              onDismiss()
              onSelectTool(mode)
            },
          )
        }

        EditorToolFlyout.TYPE -> {
          FlyoutToolsOneColList(
            specs = TYPE_FLYOUT_TOOLS,
            activeToolMode = activeToolMode,
            activeBg = RetroActiveBottom,
            activeFg = RetroActiveInk,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { mode ->
              onDismiss()
              onSelectTool(mode)
            },
          )
        }

        EditorToolFlyout.SHAPE -> {
          FlyoutSectionLabel("Shape Tool")
          FlyoutShapesGrid(
            specs = SHAPE_FLYOUT_SHAPES,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { kind ->
              onDismiss()
              onAddShape(kind)
            },
          )
          Spacer(Modifier.height(4.dp))
          FlyoutSectionLabel("Line Tool")
          FlyoutShapesGrid(
            specs = SHAPE_FLYOUT_LINES,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { kind ->
              onDismiss()
              onAddShape(kind)
            },
          )
        }

        EditorToolFlyout.ROTATE -> {
          FlyoutToolsTwoColGrid(
            specs = ROTATE_FLYOUT_TOOLS,
            activeToolMode = activeToolMode,
            activeBg = RetroActiveBottom,
            activeFg = RetroActiveInk,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { mode ->
              onDismiss()
              onSelectTool(mode)
            },
          )
        }

        EditorToolFlyout.WARP -> {
          FlyoutToolsTwoColGrid(
            specs = WARP_FLYOUT_TOOLS,
            activeToolMode = activeToolMode,
            activeBg = RetroActiveBottom,
            activeFg = RetroActiveInk,
            prefersReducedMotion = prefersReducedMotion,
            onPick = { mode ->
              onDismiss()
              onSelectTool(mode)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun FlyoutSectionLabel(text: String) {
  Text(
    text = text.uppercase(),
    fontFamily = NeoEdSpaceMono,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
    letterSpacing = 0.8.sp,
    color = RetroLabel,
    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
  )
}

@Composable
private fun FlyoutToolsOneColList(
  specs: List<FlyoutToolSpec>,
  activeToolMode: StudioToolMode,
  activeBg: Color,
  activeFg: Color,
  prefersReducedMotion: Boolean,
  onPick: (StudioToolMode) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    specs.forEach { spec ->
      val isOn = activeToolMode == spec.mode
      val bg = if (isOn) activeBg else RetroBtnTop
      val fg = if (isOn) activeFg else RetroBtnInk
      NeoEdButton(
        onClick = { onPick(spec.mode) },
        backgroundColor = bg,
        cornerRadius = 10.dp,
        shadowHeight = if (isOn) 0.dp else 2.dp,
        prefersReducedMotion = prefersReducedMotion,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("submenu_${spec.mode.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          NeoSubToolIcon(mode = spec.mode, color = Color.Black, filled = isOn)
          Text(
            text = spec.label.uppercase(),
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.3.sp,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (spec.shortcut.isNotEmpty()) {
            Text(
              text = spec.shortcut,
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = RetroLabel,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FlyoutToolsTwoColGrid(
  specs: List<FlyoutToolSpec>,
  activeToolMode: StudioToolMode,
  activeBg: Color,
  activeFg: Color,
  prefersReducedMotion: Boolean,
  onPick: (StudioToolMode) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    specs.chunked(2).forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { spec ->
          val isOn = activeToolMode == spec.mode
          val bg = if (isOn) activeBg else RetroBtnTop
          val fg = if (isOn) activeFg else RetroBtnInk
          NeoEdButton(
            onClick = { onPick(spec.mode) },
            backgroundColor = bg,
            cornerRadius = 10.dp,
            shadowHeight = if (isOn) 0.dp else 2.dp,
            prefersReducedMotion = prefersReducedMotion,
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .testTag("submenu_${spec.mode.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
              NeoSubToolIcon(mode = spec.mode, color = Color.Black, filled = isOn)
              Text(
                text = spec.label.uppercase(),
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.2.sp,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              if (spec.shortcut.isNotEmpty()) {
                Text(
                  text = spec.shortcut,
                  fontFamily = NeoEdSpaceMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = RetroLabel,
                  maxLines = 1,
                )
              }
            }
          }
        }
        if (row.size == 1) {
          Spacer(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun FlyoutShapesGrid(
  specs: List<FlyoutShapeSpec>,
  prefersReducedMotion: Boolean,
  onPick: (ShapeKind) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    specs.chunked(3).forEach { row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { spec ->
          val previewShape =
            remember(spec.kind) {
              ShapeElement(
                shapeKind = spec.kind,
                fillColorHex = if (spec.kind.isStrokeOnlyLineTool) "#00000000" else "#FFD21F",
                strokeColorHex = "#000000",
                strokeWidthDp = if (spec.kind.isStrokeOnlyLineTool) 5.5f else 4.8f,
                cornerRadiusDp = if (spec.kind == ShapeKind.ROUNDED_RECT) 16f else 0f,
                sides = if (spec.kind == ShapeKind.STAR) 5 else 6,
              )
            }
          NeoEdButton(
            onClick = { onPick(spec.kind) },
            backgroundColor = RetroBtnTop,
            cornerRadius = 10.dp,
            shadowHeight = 2.dp,
            prefersReducedMotion = prefersReducedMotion,
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 64.dp)
                .testTag("flyout_shape_${spec.kind.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Canvas(modifier = Modifier.size(26.dp)) {
                drawVectorShape(previewShape, 0.30f)
              }
              Text(
                text = spec.label.uppercase(),
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.2.sp,
                color = RetroBtnInk,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        repeat(3 - row.size) {
          Spacer(Modifier.weight(1f))
        }
      }
    }
  }
}

/**
 * Crisp custom Canvas vector icons matching Adobe Illustrator's tool silhouettes
 * for every Pen, Type, Rotate/Reflect, Width, and Warp/Liquify tool.
 */
@Composable
internal fun NeoSubToolIcon(
  mode: StudioToolMode,
  color: Color,
  filled: Boolean = false,
  modifier: Modifier = Modifier.size(18.dp),
) {
  Canvas(modifier = modifier) {
    val sx = size.width / 24f
    val sy = size.height / 24f
    val st = Stroke(width = 2.0f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thin = Stroke(width = 1.6f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)

    when (mode) {
      StudioToolMode.SELECT -> {
        val p = Path().apply {
          moveTo(4f * sx, 3f * sy)
          lineTo(20f * sx, 10f * sy)
          lineTo(13f * sx, 13f * sy)
          lineTo(10f * sx, 20f * sy)
          close()
        }
        drawPath(p, color, style = if (filled) Fill else st)
      }

      StudioToolMode.DIRECT_SELECT -> {
        val p = Path().apply {
          moveTo(5f * sx, 3f * sy)
          lineTo(19f * sx, 11f * sy)
          lineTo(12.2f * sx, 13f * sy)
          lineTo(9f * sx, 20f * sy)
          close()
        }
        drawPath(p, color, style = st)
        drawRect(color, Offset(17f * sx, 17f * sy), Size(4f * sx, 4f * sy))
      }

      StudioToolMode.PEN,
      StudioToolMode.ADD_ANCHOR_POINT,
      StudioToolMode.DELETE_ANCHOR_POINT -> {
        // Classic pen nib angled diagonally
        val nib = Path().apply {
          moveTo(4.5f * sx, 19.5f * sy)
          lineTo(7.5f * sx, 11f * sy)
          lineTo(15.5f * sx, 3.5f * sy)
          lineTo(20.5f * sx, 8.5f * sy)
          lineTo(13f * sx, 16.5f * sy)
          close()
        }
        drawPath(nib, color, style = if (filled && mode == StudioToolMode.PEN) Fill else st)
        val slotColor = if (filled && mode == StudioToolMode.PEN) NeoEdWhite else color
        drawLine(slotColor, Offset(4.8f * sx, 19.2f * sy), Offset(11.5f * sx, 12.5f * sy), 1.6f * sx, StrokeCap.Round)
        drawCircle(slotColor, 1.5f * sx, Offset(12.5f * sx, 11.5f * sy))
        if (mode == StudioToolMode.ADD_ANCHOR_POINT) {
          drawLine(color, Offset(3.5f * sx, 6f * sy), Offset(9.5f * sx, 6f * sy), 2.0f * sx, StrokeCap.Round)
          drawLine(color, Offset(6.5f * sx, 3f * sy), Offset(6.5f * sx, 9f * sy), 2.0f * sx, StrokeCap.Round)
        } else if (mode == StudioToolMode.DELETE_ANCHOR_POINT) {
          drawLine(color, Offset(3.5f * sx, 6f * sy), Offset(9.5f * sx, 6f * sy), 2.2f * sx, StrokeCap.Round)
        }
      }

      StudioToolMode.ANCHOR_POINT -> {
        // Inverted V anchor point convert tool
        val v = Path().apply {
          moveTo(5f * sx, 20f * sy)
          lineTo(12f * sx, 4.5f * sy)
          lineTo(19f * sx, 20f * sy)
        }
        drawPath(v, color, style = st)
        drawRect(color, Offset(10f * sx, 3f * sy), Size(4f * sx, 4f * sy))
      }

      StudioToolMode.TEXT_TOOL -> {
        drawLine(color, Offset(5f * sx, 5f * sy), Offset(19f * sx, 5f * sy), 2.4f * sx, StrokeCap.Round)
        drawLine(color, Offset(12f * sx, 5f * sy), Offset(12f * sx, 19.5f * sy), 2.4f * sx, StrokeCap.Round)
        drawLine(color, Offset(8.5f * sx, 19.5f * sy), Offset(15.5f * sx, 19.5f * sy), 2.0f * sx, StrokeCap.Round)
      }

      StudioToolMode.AREA_TYPE_TOOL -> {
        val box = Path().apply {
          moveTo(4f * sx, 5f * sy)
          lineTo(20f * sx, 5f * sy)
          lineTo(18f * sx, 19f * sy)
          lineTo(6f * sx, 19f * sy)
          close()
        }
        drawPath(box, color, style = thin)
        drawLine(color, Offset(8.5f * sx, 9f * sy), Offset(15.5f * sx, 9f * sy), 2.0f * sx, StrokeCap.Round)
        drawLine(color, Offset(12f * sx, 9f * sy), Offset(12f * sx, 15.5f * sy), 2.0f * sx, StrokeCap.Round)
      }

      StudioToolMode.TYPE_ON_PATH_TOOL -> {
        val wave = Path().apply {
          moveTo(3f * sx, 18f * sy)
          cubicTo(8f * sx, 11f * sy, 15f * sx, 21f * sy, 21f * sx, 13f * sy)
        }
        drawPath(wave, color, style = thin)
        drawLine(color, Offset(8f * sx, 5f * sy), Offset(16f * sx, 5f * sy), 2.0f * sx, StrokeCap.Round)
        drawLine(color, Offset(12f * sx, 5f * sy), Offset(12f * sx, 12.5f * sy), 2.0f * sx, StrokeCap.Round)
      }

      StudioToolMode.VERTICAL_TYPE_TOOL -> {
        drawLine(color, Offset(5.5f * sx, 4.5f * sy), Offset(5.5f * sx, 18.5f * sy), 1.8f * sx, StrokeCap.Round)
        val arr = Path().apply {
          moveTo(3f * sx, 15.5f * sy)
          lineTo(5.5f * sx, 19f * sy)
          lineTo(8f * sx, 15.5f * sy)
        }
        drawPath(arr, color, style = thin)
        drawLine(color, Offset(10f * sx, 5.5f * sy), Offset(20f * sx, 5.5f * sy), 2.2f * sx, StrokeCap.Round)
        drawLine(color, Offset(15f * sx, 5.5f * sy), Offset(15f * sx, 18.5f * sy), 2.2f * sx, StrokeCap.Round)
      }

      StudioToolMode.VERTICAL_AREA_TYPE_TOOL -> {
        drawLine(color, Offset(4f * sx, 5f * sy), Offset(4f * sx, 18f * sy), 1.6f * sx, StrokeCap.Round)
        val arr = Path().apply {
          moveTo(2f * sx, 15.5f * sy)
          lineTo(4f * sx, 18.5f * sy)
          lineTo(6f * sx, 15.5f * sy)
        }
        drawPath(arr, color, style = thin)
        drawRoundRect(color, Offset(8f * sx, 4.5f * sy), Size(13f * sx, 15f * sy), CornerRadius(3f * sx, 3f * sx), style = thin)
        drawLine(color, Offset(11.5f * sx, 9f * sy), Offset(17.5f * sx, 9f * sy), 1.9f * sx, StrokeCap.Round)
        drawLine(color, Offset(14.5f * sx, 9f * sy), Offset(14.5f * sx, 15.5f * sy), 1.9f * sx, StrokeCap.Round)
      }

      StudioToolMode.VERTICAL_TYPE_ON_PATH_TOOL -> {
        val wave = Path().apply {
          moveTo(3f * sx, 15f * sy)
          cubicTo(8f * sx, 21f * sy, 15f * sx, 11f * sy, 21f * sx, 17f * sy)
        }
        drawPath(wave, color, style = thin)
        drawLine(color, Offset(5f * sx, 4f * sy), Offset(5f * sx, 12.5f * sy), 1.6f * sx, StrokeCap.Round)
        drawLine(color, Offset(10f * sx, 4.5f * sy), Offset(19f * sx, 4.5f * sy), 2.0f * sx, StrokeCap.Round)
        drawLine(color, Offset(14.5f * sx, 4.5f * sy), Offset(14.5f * sx, 12f * sy), 2.0f * sx, StrokeCap.Round)
      }

      StudioToolMode.TOUCH_TYPE_TOOL -> {
        drawRect(color, Offset(4f * sx, 4f * sy), Size(16f * sx, 16f * sy), style = thin)
        drawRect(color, Offset(2.5f * sx, 2.5f * sy), Size(3f * sx, 3f * sy))
        drawRect(color, Offset(18.5f * sx, 2.5f * sy), Size(3f * sx, 3f * sy))
        drawRect(color, Offset(2.5f * sx, 18.5f * sy), Size(3f * sx, 3f * sy))
        drawRect(color, Offset(18.5f * sx, 18.5f * sy), Size(3f * sx, 3f * sy))
        drawLine(color, Offset(8.5f * sx, 8.5f * sy), Offset(15.5f * sx, 8.5f * sy), 2.0f * sx, StrokeCap.Round)
        drawLine(color, Offset(12f * sx, 8.5f * sy), Offset(12f * sx, 16f * sy), 2.0f * sx, StrokeCap.Round)
      }

      StudioToolMode.ROTATE_TOOL -> {
        val arcRect = Rect(4.5f * sx, 4.5f * sy, 19.5f * sx, 19.5f * sy)
        drawArc(color, startAngle = -150f, sweepAngle = 220f, useCenter = false, topLeft = arcRect.topLeft, size = arcRect.size, style = st)
        drawArc(
          color,
          startAngle = 70f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = arcRect.topLeft,
          size = arcRect.size,
          style = Stroke(width = 1.8f * sx, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f * sx, 3.2f * sx))),
        )
        val head = Path().apply {
          moveTo(3f * sx, 5.5f * sy)
          lineTo(5.8f * sx, 11.2f * sy)
          lineTo(10.2f * sx, 6.2f * sy)
          close()
        }
        drawPath(head, color, style = Fill)
      }

      StudioToolMode.REFLECT_TOOL -> {
        drawLine(
          color,
          Offset(12f * sx, 3f * sy),
          Offset(12f * sx, 21f * sy),
          1.7f * sx,
          StrokeCap.Round,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.4f * sx, 2.6f * sx)),
        )
        val left = Path().apply {
          moveTo(3f * sx, 6f * sy)
          lineTo(9.5f * sx, 12f * sy)
          lineTo(3f * sx, 18f * sy)
          close()
        }
        val right = Path().apply {
          moveTo(21f * sx, 6f * sy)
          lineTo(14.5f * sx, 12f * sy)
          lineTo(21f * sx, 18f * sy)
          close()
        }
        drawPath(left, color, style = thin)
        drawPath(right, color, style = Fill)
      }

      StudioToolMode.WIDTH_TOOL -> {
        val wave = Path().apply {
          moveTo(3f * sx, 18f * sy)
          cubicTo(7f * sx, 4f * sy, 15f * sx, 20f * sy, 21f * sx, 6f * sy)
        }
        drawPath(wave, color, style = Stroke(width = 3.0f * sx, cap = StrokeCap.Round))
        drawLine(color, Offset(5f * sx, 5f * sy), Offset(12f * sx, 12f * sy), 1.5f * sx, StrokeCap.Round)
        drawCircle(color, 1.8f * sx, Offset(12f * sx, 12f * sy))
      }

      StudioToolMode.WARP_TOOL -> {
        val p = Path().apply {
          moveTo(4f * sx, 5f * sy)
          lineTo(20f * sx, 5f * sy)
          cubicTo(13f * sx, 7.5f * sy, 13f * sx, 16.5f * sy, 20f * sx, 19f * sy)
          lineTo(4f * sx, 19f * sy)
          close()
        }
        drawPath(p, color, style = Fill)
      }

      StudioToolMode.TWIRL_TOOL -> {
        val p = Path().apply {
          val cx = 12.5f * sx
          val cy = 12.5f * sy
          for (i in 0..42) {
            val t = i / 42f
            val a = -PI / 2.0 + t * 2.5 * 2.0 * PI
            val r = (1f - t) * 8.5f * sx
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
          }
        }
        drawPath(p, color, style = Stroke(width = 2.0f * sx, cap = StrokeCap.Round))
      }

      StudioToolMode.PUCKER_TOOL -> {
        val star = Path().apply {
          val cx = 12f * sx
          val cy = 12f * sy
          for (i in 0 until 8) {
            val a = -PI / 4.0 + i * PI / 4.0
            val r = if (i % 2 == 0) 9.2f * sx else 3.8f * sx
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
          }
          close()
        }
        drawPath(star, color, style = Fill)
      }

      StudioToolMode.BLOAT_TOOL -> {
        drawOval(color, Offset(5.5f * sx, 6.5f * sy), Size(13f * sx, 11f * sy), style = Fill)
        // 4 outward puff triangles
        val top = Path().apply { moveTo(12f * sx, 1.5f * sy); lineTo(9.5f * sx, 5f * sy); lineTo(14.5f * sx, 5f * sy); close() }
        val bot = Path().apply { moveTo(12f * sx, 22.5f * sy); lineTo(9.5f * sx, 19f * sy); lineTo(14.5f * sx, 19f * sy); close() }
        val lft = Path().apply { moveTo(1f * sx, 12f * sy); lineTo(4.5f * sx, 9.5f * sy); lineTo(4.5f * sx, 14.5f * sy); close() }
        val rgt = Path().apply { moveTo(23f * sx, 12f * sy); lineTo(19.5f * sx, 9.5f * sy); lineTo(19.5f * sx, 14.5f * sy); close() }
        drawPath(top, color)
        drawPath(bot, color)
        drawPath(lft, color)
        drawPath(rgt, color)
      }

      StudioToolMode.SCALLOP_TOOL -> {
        val p = Path().apply {
          moveTo(4f * sx, 5f * sy)
          lineTo(20f * sx, 5f * sy)
          quadraticTo(14f * sx, 7.5f * sy, 20f * sx, 9.8f * sy)
          quadraticTo(14f * sx, 12f * sy, 20f * sx, 14.2f * sy)
          quadraticTo(14f * sx, 16.5f * sy, 20f * sx, 19f * sy)
          lineTo(4f * sx, 19f * sy)
          close()
        }
        drawPath(p, color, style = Fill)
      }

      StudioToolMode.CRYSTALLIZE_TOOL -> {
        val p = Path().apply {
          moveTo(20f * sx, 6f * sy)
          lineTo(20f * sx, 19f * sy)
          lineTo(7f * sx, 19f * sy)
          lineTo(8.5f * sx, 14.5f * sy)
          lineTo(2f * sx, 15.5f * sy)
          lineTo(6.5f * sx, 11.5f * sy)
          lineTo(2.5f * sx, 6.5f * sy)
          lineTo(8.5f * sx, 9f * sy)
          lineTo(7.5f * sx, 3f * sy)
          lineTo(12f * sx, 7.5f * sy)
          lineTo(14f * sx, 4.5f * sy)
          lineTo(15f * sx, 8f * sy)
          close()
        }
        drawPath(p, color, style = Fill)
      }

      StudioToolMode.WRINKLE_TOOL -> {
        val p = Path().apply {
          moveTo(3f * sx, 19.5f * sy)
          lineTo(3f * sx, 9f * sy)
          lineTo(6.5f * sx, 12.5f * sy)
          lineTo(9.5f * sx, 4.5f * sy)
          lineTo(12.5f * sx, 12f * sy)
          lineTo(16f * sx, 5.5f * sy)
          lineTo(18.5f * sx, 11.5f * sy)
          lineTo(21f * sx, 7.5f * sy)
          lineTo(21f * sx, 19.5f * sy)
          close()
        }
        drawPath(p, color, style = Fill)
      }

      StudioToolMode.GRADIENT_TOOL -> {
        val inset = 3f * sx
        val w = 24f * sx - inset * 2f
        val h = 24f * sy - inset * 2f
        drawRoundRect(
          brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = listOf(Color.White, color),
            startX = inset,
            endX = inset + w,
          ),
          topLeft = Offset(inset, inset),
          size = Size(w, h),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5f * sx, 2.5f * sy),
        )
        drawRoundRect(
          color = color,
          topLeft = Offset(inset, inset),
          size = Size(w, h),
          cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5f * sx, 2.5f * sy),
          style = thin,
        )
      }

      else -> {
        drawCircle(color, 6f * sx, Offset(12f * sx, 12f * sy), style = st)
      }
    }
  }
}
