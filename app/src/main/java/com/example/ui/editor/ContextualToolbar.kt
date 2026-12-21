package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.FlipToFront
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.GroupWork
import android.graphics.BitmapFactory
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LineStyle
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignCenter
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.example.ai.AdCreativePreset
import com.example.image.EnhancePreset
import com.example.model.BrushKind
import com.example.model.CanvasElement
import com.example.model.CanvasTextAlign
import com.example.model.DrawStrokeElement
import com.example.model.ElementAnimation
import com.example.model.ElementBlendMode
import com.example.model.ElementEffect
import com.example.model.ImageElement
import com.example.model.ShapeCategory
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.StudioFonts
import com.example.model.StudioToolMode
import com.example.model.TableElement
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.text.input.KeyboardType
import com.example.model.TextElement
import com.example.model.TextMetricsHelper
import com.example.model.TextPositionMode
import com.example.model.TextVerticalAnchor
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.ui.components.PhotoshopBlendEngine
import com.example.ui.components.toComposeBlendMode
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import com.example.model.parseHexColor
import com.example.ui.components.drawVectorShape
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalStudioPalette
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainerLight
import com.example.ui.theme.TealOnContainerLight
import com.example.ui.theme.TealPrimary
import kotlin.math.abs
import kotlin.math.roundToInt

private data class GradientPreset(val startHex: String, val endHex: String)

private val StudioGradients =
  listOf(
    GradientPreset("#4F46E5", "#FB7185"),
    GradientPreset("#0EA5E9", "#4F46E5"),
    GradientPreset("#10B981", "#06B6D4"),
    GradientPreset("#F59E0B", "#FB7185"),
    GradientPreset("#0F172A", "#6366F1"),
    GradientPreset("#EC4899", "#8B5CF6"),
  )

@Composable
fun BottomContextualDock(
  uiState: EditorUiState,
  onOpenSheet: (ContextSheet?) -> Unit,
  onOpenMoreModal: () -> Unit,
  onEditText: (TextElement) -> Unit,
  onEditShape: (ShapeElement) -> Unit = {},
  onPickFrameImage: (String) -> Unit,
  onSelectShapeEditTool: (StudioToolMode) -> Unit,
  onUpdateGradient: (String?, String?, Float?, List<String>, Boolean) -> Unit,
  onConvertShapeToPath: () -> Unit,
  onToggleNodeSmooth: () -> Unit,
  onAddMidpoint: () -> Unit,
  onDeleteNode: () -> Unit,
  onTogglePathClosed: () -> Unit,
  onExitNodeEdit: () -> Unit,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onUpdateVectorPath: ((VectorPathElement) -> VectorPathElement) -> Unit,
  onUpdateVectorIcon: ((VectorIconElement) -> VectorIconElement) -> Unit,
  onUpdateImage: ((ImageElement) -> ImageElement) -> Unit,
  onUpdateDraw: ((DrawStrokeElement) -> DrawStrokeElement) -> Unit,
  onUpdateTable: ((TableElement) -> TableElement) -> Unit,
  onUpdateMetadata: (String?, String?, String?, ElementAnimation?, Int?) -> Unit,
  onUpdateOpacity: (Float) -> Unit,
  onUpdateBlendMode: (ElementBlendMode) -> Unit,
  onUpdateElementPosition: (String, Float, Float, Float, Float, Float, Float) -> Unit,
  onAlign: (AlignmentAction) -> Unit,
  onNudge: (Float, Float) -> Unit,
  onBeginTweakHold: () -> Unit = {},
  onTweakHoldStep: (Float, Float) -> Unit = { _, _ -> },
  onEndTweakHold: () -> Unit = {},
  onBringForward: () -> Unit,
  onSendBackward: () -> Unit,
  onBringToFront: () -> Unit,
  onSendToBack: () -> Unit,
  onSelectElement: (String) -> Unit,
  onMoveLayer: (String, Int) -> Unit,
  onToggleElementVisibility: (String) -> Unit,
  onToggleElementLock: (String) -> Unit,
  onCopy: () -> Unit,
  onPaste: () -> Unit,
  onCopyStyle: () -> Unit = {},
  onPasteStyle: () -> Unit = {},
  onDuplicate: () -> Unit,
  onDelete: () -> Unit,
  onChangeToFrame: () -> Unit,
  onCreateComponent: () -> Unit,
  onToggleMultiSelect: () -> Unit,
  onToggleGroup: () -> Unit,
  onToggleLock: () -> Unit,
  onApplyPathfinder: (PathfinderOp) -> Unit = {},
  onReflect: (ReflectDirection, Float) -> Unit = { _, _ -> },
  onFlipInPlace: (Boolean, Boolean) -> Unit = { _, _ -> },
  onSelectStudioTool: (StudioToolMode) -> Unit = {},
  onSetBrushColor: (String) -> Unit = {},
  onSetBrushWidth: (Float) -> Unit = {},
  onSetElementStrokeWidth: (Float) -> Unit = {},
  onApplyWidthProfilePreset: (String) -> Unit = {},
  onSetLiquifyBrushSize: (Float) -> Unit = {},
  onSetLiquifyBrushWidth: (Float) -> Unit = {},
  onSetLiquifyBrushHeight: (Float) -> Unit = {},
  onSetLiquifyBrushAngle: (Float) -> Unit = {},
  onSetLiquifyIntensity: (Float) -> Unit = {},
  onSetLiquifyDetail: (Float) -> Unit = {},
  onSetLiquifyComplexity: (Int) -> Unit = {},
  onSetLiquifyShowBrushSize: (Boolean) -> Unit = {},
  onSetLiquifyAffectAnchors: (Boolean) -> Unit = {},
  onSetLiquifyAffectInHandles: (Boolean) -> Unit = {},
  onSetLiquifyAffectOutHandles: (Boolean) -> Unit = {},
  onResetLiquifyOptions: () -> Unit = {},
  onClearSelection: () -> Unit,
) {
  val selected = uiState.selectedElements
  val primary = uiState.primarySelected
  val sheet = uiState.activeContextSheet
  val allLocked = selected.isNotEmpty() && selected.all { it.isLocked }

  // Instant switch with ZERO ModalBottomSheet/scrim/animation delay:
  // Because BottomContextualDock sits below DesignCanvasWorkspace(weight(1f)),
  // the artboard automatically rises upward so nothing covers the selected element!
  if (selected.isNotEmpty() && !allLocked && sheet == ContextSheet.MORE && primary != null) {
    ElementMorePanel(
      uiState = uiState,
      primary = primary,
      onDismiss = { onOpenSheet(null) },
      onCopy = onCopy,
      onPaste = onPaste,
      onCopyStyle = onCopyStyle,
      onPasteStyle = onPasteStyle,
      onDuplicate = onDuplicate,
      onDelete = onDelete,
      onChangeToFrame = onChangeToFrame,
      onPickFrameImage = onPickFrameImage,
      onCreateComponent = onCreateComponent,
      onToggleMultiSelect = onToggleMultiSelect,
      onToggleGroup = onToggleGroup,
      onAlign = onAlign,
      onUpdateMetadata = onUpdateMetadata,
      onToggleLock = onToggleLock,
      onOpenPathfinderSheet = { onOpenSheet(ContextSheet.PATHFINDER) },
      onOpenReflectSheet = { onOpenSheet(ContextSheet.REFLECT) },
    )
    return
  }

  val palette = LocalStudioPalette.current
  val isToolsStripOpen = selected.isNotEmpty() && !allLocked && sheet == ContextSheet.TOOLS
  val hasOpenSubPanel =
    selected.isNotEmpty() &&
      sheet != null &&
      sheet != ContextSheet.TOOLS &&
      primary != null &&
      (!allLocked || sheet == ContextSheet.LAYERS)

  val prefersReducedMotion = rememberEditorPrefersReducedMotion()

  // Neo-brutalist floating bottom toolbar + optional neo-brutalist SubPanel drawer below
  Column(
    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Warm Soft UI floating bottom context bar
    Row(
      modifier =
        Modifier
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .softRaisedCard(cornerRadius = 22.dp, surfaceColor = SoftSurface, shadowOffsetY = 5.dp)
          .horizontalScroll(rememberScrollState())
          .padding(start = 8.dp, end = 8.dp, top = 7.dp, bottom = 7.dp)
          .testTag("floating_bottom_context_pill"),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
        if (allLocked) {
          PillTextButton(
            label = "Layer",
            selected = sheet == ContextSheet.LAYERS,
            testTag = "ctx_layer_button",
            onClick = { onOpenSheet(ContextSheet.LAYERS) },
          )
        } else if (selected.size == 1 && primary is TextElement) {
          val textGradColors =
            when {
              primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
              !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.colorHex, primary.gradientHexEnd)
              else -> emptyList()
            }
          PillColorSwatchIconButton(
            hex = primary.colorHex,
            gradientStopsHex = textGradColors,
            contentDescription = "Color",
            selected = sheet == ContextSheet.COLOR,
            testTag = "ctx_color_button",
            onClick = { onOpenSheet(ContextSheet.COLOR) },
          )
          PillTextButton(
            label = "Font",
            selected = sheet == ContextSheet.FONT,
            testTag = "ctx_font_button",
            onClick = { onOpenSheet(ContextSheet.FONT) },
          )
          PillTextButton(
            label = "Size",
            selected = sheet == ContextSheet.FONT_SIZE,
            testTag = "ctx_size_button",
            onClick = { onOpenSheet(ContextSheet.FONT_SIZE) },
          )
          PillTextButton(
            label = "Layer",
            selected = sheet == ContextSheet.LAYERS,
            testTag = "ctx_layer_button",
            onClick = { onOpenSheet(ContextSheet.LAYERS) },
          )
          PillTextButton(
            label = "Format",
            selected = sheet == ContextSheet.FORMAT,
            testTag = "ctx_format_button",
            onClick = { onOpenSheet(ContextSheet.FORMAT) },
          )
          PillTextButton(
            label = if (primary.blendMode != ElementBlendMode.NORMAL) primary.blendMode.label else "Blend",
            selected = sheet == ContextSheet.BLEND || primary.blendMode != ElementBlendMode.NORMAL,
            testTag = "ctx_blend_button",
            onClick = { onOpenSheet(ContextSheet.BLEND) },
          )
          PillIconButton(
            contentDescription = "Transparency",
            selected = sheet == ContextSheet.TRANSPARENCY,
            testTag = "ctx_transparency_button",
            onClick = { onOpenSheet(ContextSheet.TRANSPARENCY) },
          ) { tint ->
            PillTransparencyCheckerIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          PillTextButton(
            label = "Nudge",
            selected = sheet == ContextSheet.NUDGE,
            testTag = "ctx_tweak_button",
            onClick = { onOpenSheet(ContextSheet.NUDGE) },
          )
          PillTextButton(
            label = "More",
            selected = sheet == ContextSheet.MORE,
            testTag = "ctx_more_button",
            onClick = onOpenMoreModal,
          )
        } else if (selected.size == 1 && primary is ShapeElement) {
          val shapeGradStops =
            when {
              primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
              !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex, primary.gradientHexEnd)
              else -> emptyList()
            }
          PillTextButton(
            label = "Shape",
            selected = sheet == ContextSheet.SHAPE_SWAP,
            testTag = "ctx_shape_swap_button",
            onClick = { onOpenSheet(ContextSheet.SHAPE_SWAP) },
          )
          if (sheet != ContextSheet.WARP && !uiState.activeToolMode.isWarpFamilyTool) {
            PillTextButton(
              label = "Edit",
              selected = false,
              testTag = "ctx_shape_edit_label_button",
              onClick = { onEditShape(primary) },
            )
          }
          PillColorSwatchIconButton(
            hex = primary.fillColorHex,
            gradientStopsHex = shapeGradStops,
            contentDescription = "Color",
            selected = sheet == ContextSheet.COLOR,
            testTag = "ctx_color_button",
            onClick = { onOpenSheet(ContextSheet.COLOR) },
          )
          if (primary.strokeWidthDp > 0.1f) {
            PillColorSwatchIconButton(
              hex = primary.strokeColorHex,
              contentDescription = "Stroke color",
              selected = sheet == ContextSheet.STROKE_COLOR,
              testTag = "ctx_stroke_color_button",
              onClick = { onOpenSheet(ContextSheet.STROKE_COLOR) },
            )
          }
          PillIconButton(
            contentDescription = "Style",
            selected = sheet == ContextSheet.STYLE,
            testTag = "ctx_style_button",
            onClick = { onOpenSheet(ContextSheet.STYLE) },
          ) { tint ->
            PillStyleLinesIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          PillIconButton(
            contentDescription = "Corners",
            selected = sheet == ContextSheet.CORNERS,
            testTag = "ctx_corner_button",
            onClick = { onOpenSheet(ContextSheet.CORNERS) },
          ) { tint ->
            PillCornerRadiusIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          if (primary.supportsEffectPrimaryColor()) {
            PillColorSwatchIconButton(
              hex = primary.effectColorHex,
              contentDescription = "Effect color",
              selected = sheet == ContextSheet.EFFECT_COLOR,
              testTag = "ctx_effect_color_button",
              onClick = { onOpenSheet(ContextSheet.EFFECT_COLOR) },
            )
          }
          if (primary.supportsEffectSecondaryColor()) {
            PillColorSwatchIconButton(
              hex = primary.effectSecondaryColorHex,
              contentDescription = "Effect color 2",
              selected = sheet == ContextSheet.EFFECT_SECONDARY_COLOR,
              testTag = "ctx_effect_secondary_color_button",
              onClick = { onOpenSheet(ContextSheet.EFFECT_SECONDARY_COLOR) },
            )
          }
          SelectionVectorToolButtons(
            uiState = uiState,
            primary = primary,
            sheet = sheet,
            onOpenSheet = onOpenSheet,
            onSelectShapeEditTool = onSelectShapeEditTool,
            onSelectStudioTool = onSelectStudioTool,
          )
          PillTextButton(
            label = "Layer",
            selected = sheet == ContextSheet.LAYERS,
            testTag = "ctx_layer_button",
            onClick = { onOpenSheet(ContextSheet.LAYERS) },
          )
          PillTextButton(
            label = if (primary.blendMode != ElementBlendMode.NORMAL) primary.blendMode.label else "Blend",
            selected = sheet == ContextSheet.BLEND || primary.blendMode != ElementBlendMode.NORMAL,
            testTag = "ctx_blend_button",
            onClick = { onOpenSheet(ContextSheet.BLEND) },
          )
          PillIconButton(
            contentDescription = "Transparency",
            selected = sheet == ContextSheet.TRANSPARENCY,
            testTag = "ctx_transparency_button",
            onClick = { onOpenSheet(ContextSheet.TRANSPARENCY) },
          ) { tint ->
            PillTransparencyCheckerIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          PillTextButton(
            label = "Position",
            selected = sheet == ContextSheet.POSITION,
            testTag = "ctx_position_button",
            onClick = { onOpenSheet(ContextSheet.POSITION) },
          )
          PillTextButton(
            label = "Nudge",
            selected = sheet == ContextSheet.NUDGE,
            testTag = "ctx_tweak_button",
            onClick = { onOpenSheet(ContextSheet.NUDGE) },
          )
          PillTextButton(
            label = "More",
            selected = sheet == ContextSheet.MORE,
            testTag = "ctx_more_button",
            onClick = onOpenMoreModal,
          )
        } else {
          // Non-shape non-text single or multi-select elements:
          val primaryHex =
            when {
              selected.size == 1 && primary is VectorPathElement -> primary.fillColorHex ?: primary.strokeColorHex
              selected.size == 1 && primary is ImageElement -> primary.borderColorHex
              selected.size == 1 && primary is TableElement -> primary.fillColorHex
              selected.size == 1 && primary is DrawStrokeElement -> primary.colorHex
              selected.size == 1 && primary is VectorIconElement -> primary.fillColorHex
              else -> "#B4B4B4"
            }
          val primaryGradStops =
            when {
              selected.size == 1 && primary is VectorPathElement ->
                when {
                  primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
                  !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex ?: "#B4B4B4", primary.gradientHexEnd)
                  else -> emptyList()
                }
              selected.size == 1 && primary is VectorIconElement ->
                when {
                  primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
                  !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex, primary.gradientHexEnd)
                  else -> emptyList()
                }
              else -> emptyList()
            }

          PillColorSwatchIconButton(
            hex = primaryHex,
            gradientStopsHex = primaryGradStops,
            contentDescription = "Color",
            selected = sheet == ContextSheet.COLOR,
            testTag = "ctx_color_button",
            onClick = { onOpenSheet(ContextSheet.COLOR) },
          )
          PillIconButton(
            contentDescription = "Style",
            selected = sheet == ContextSheet.STYLE,
            testTag = "ctx_style_button",
            onClick = { onOpenSheet(ContextSheet.STYLE) },
          ) { tint ->
            PillStyleLinesIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          PillIconButton(
            contentDescription = "Corner",
            selected = sheet == ContextSheet.CORNERS,
            testTag = "ctx_corner_button",
            onClick = { onOpenSheet(ContextSheet.CORNERS) },
          ) { tint ->
            PillCornerRadiusIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          SelectionVectorToolButtons(
            uiState = uiState,
            primary = primary,
            sheet = sheet,
            onOpenSheet = onOpenSheet,
            onSelectShapeEditTool = onSelectShapeEditTool,
            onSelectStudioTool = onSelectStudioTool,
          )
          PillTextButton(
            label = "Layer",
            selected = sheet == ContextSheet.LAYERS,
            testTag = "ctx_layer_button",
            onClick = { onOpenSheet(ContextSheet.LAYERS) },
          )
          PillTextButton(
            label = if (primary?.blendMode != null && primary.blendMode != ElementBlendMode.NORMAL) primary.blendMode.label else "Blend",
            selected = sheet == ContextSheet.BLEND || (primary?.blendMode != null && primary.blendMode != ElementBlendMode.NORMAL),
            testTag = "ctx_blend_button",
            onClick = { onOpenSheet(ContextSheet.BLEND) },
          )
          PillIconButton(
            contentDescription = "Transparency",
            selected = sheet == ContextSheet.TRANSPARENCY,
            testTag = "ctx_transparency_button",
            onClick = { onOpenSheet(ContextSheet.TRANSPARENCY) },
          ) { tint ->
            PillTransparencyCheckerIcon(tint = tint, modifier = Modifier.size(19.dp))
          }
          PillTextButton(
            label = "Nudge",
            selected = sheet == ContextSheet.NUDGE,
            testTag = "ctx_tweak_button",
            onClick = { onOpenSheet(ContextSheet.NUDGE) },
          )
          PillTextButton(
            label = "More",
            selected = sheet == ContextSheet.MORE,
            testTag = "ctx_more_button",
            onClick = onOpenMoreModal,
          )
        }
    }

    if (hasOpenSubPanel && primary != null) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .neoEdHardShadow(offsetY = (-2).dp, cornerRadius = 26.dp, color = SoftShadowDark)
            .background(SoftSurface, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .border(1.dp, SoftHighlight, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier.padding(top = 10.dp, bottom = 6.dp)
              .width(42.dp)
              .height(5.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(Color(0xFFD0CCC2))
              .clickable { onOpenSheet(null) },
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SoftHairline))
        ContextualSubPanel(
            sheet = sheet!!,
            uiState = uiState,
            primary = primary,
            onOpenSheet = onOpenSheet,
            onClose = { onOpenSheet(null) },
            onPickFrameImage = onPickFrameImage,
            onSelectShapeEditTool = onSelectShapeEditTool,
            onUpdateGradient = onUpdateGradient,
            onConvertShapeToPath = onConvertShapeToPath,
            onToggleNodeSmooth = onToggleNodeSmooth,
            onAddMidpoint = onAddMidpoint,
            onDeleteNode = onDeleteNode,
            onTogglePathClosed = onTogglePathClosed,
            onExitNodeEdit = onExitNodeEdit,
            onUpdateText = onUpdateText,
            onUpdateShape = onUpdateShape,
            onUpdateVectorPath = onUpdateVectorPath,
            onUpdateVectorIcon = onUpdateVectorIcon,
            onUpdateImage = onUpdateImage,
            onUpdateDraw = onUpdateDraw,
            onUpdateTable = onUpdateTable,
            onUpdateMetadata = onUpdateMetadata,
            onUpdateOpacity = onUpdateOpacity,
            onUpdateBlendMode = onUpdateBlendMode,
            onUpdateElementPosition = onUpdateElementPosition,
            onAlign = onAlign,
            onNudge = onNudge,
            onBeginTweakHold = onBeginTweakHold,
            onTweakHoldStep = onTweakHoldStep,
            onEndTweakHold = onEndTweakHold,
            onBringForward = onBringForward,
            onSendBackward = onSendBackward,
            onBringToFront = onBringToFront,
            onSendToBack = onSendToBack,
            onSelectElement = onSelectElement,
            onMoveLayer = onMoveLayer,
            onToggleElementVisibility = onToggleElementVisibility,
            onToggleElementLock = onToggleElementLock,
            onApplyPathfinder = onApplyPathfinder,
            onReflect = onReflect,
            onFlipInPlace = onFlipInPlace,
            onSelectStudioTool = onSelectStudioTool,
            onSetElementStrokeWidth = onSetElementStrokeWidth,
            onApplyWidthProfilePreset = onApplyWidthProfilePreset,
            onSetLiquifyBrushSize = onSetLiquifyBrushSize,
            onSetLiquifyBrushWidth = onSetLiquifyBrushWidth,
            onSetLiquifyBrushHeight = onSetLiquifyBrushHeight,
            onSetLiquifyBrushAngle = onSetLiquifyBrushAngle,
            onSetLiquifyIntensity = onSetLiquifyIntensity,
            onSetLiquifyDetail = onSetLiquifyDetail,
            onSetLiquifyComplexity = onSetLiquifyComplexity,
            onSetLiquifyShowBrushSize = onSetLiquifyShowBrushSize,
            onSetLiquifyAffectAnchors = onSetLiquifyAffectAnchors,
            onSetLiquifyAffectInHandles = onSetLiquifyAffectInHandles,
            onSetLiquifyAffectOutHandles = onSetLiquifyAffectOutHandles,
            onResetLiquifyOptions = onResetLiquifyOptions,
        )
      }
    }
  }
}

@Composable
private fun ElementMorePanel(
  uiState: EditorUiState,
  primary: CanvasElement,
  onDismiss: () -> Unit,
  onCopy: () -> Unit,
  onPaste: () -> Unit,
  onCopyStyle: () -> Unit = {},
  onPasteStyle: () -> Unit = {},
  onDuplicate: () -> Unit,
  onDelete: () -> Unit,
  onChangeToFrame: () -> Unit,
  onPickFrameImage: (String) -> Unit,
  onCreateComponent: () -> Unit,
  onToggleMultiSelect: () -> Unit,
  onToggleGroup: () -> Unit,
  onAlign: (AlignmentAction) -> Unit,
  onUpdateMetadata: (String?, String?, String?, ElementAnimation?, Int?) -> Unit,
  onToggleLock: () -> Unit,
  onOpenPathfinderSheet: () -> Unit = {},
  onOpenReflectSheet: () -> Unit = {},
) {
  var showAlignSubmenu by remember { mutableStateOf(false) }
  var editSection by remember { mutableStateOf<String?>(null) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    shadowElevation = 0.dp,
    tonalElevation = 0.dp,
    modifier = Modifier.fillMaxWidth().testTag("element_more_dock_panel"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
    ) {
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
      Box(
        modifier =
          Modifier.align(Alignment.CenterHorizontally)
            .padding(top = 8.dp, bottom = 2.dp)
            .width(34.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
      )

      // Header ("Shape" / "Path" / etc. + X)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Spacer(modifier = Modifier.size(36.dp))
        Text(
          text =
            when (primary) {
              is ShapeElement -> "Shape"
              is VectorPathElement -> "Path"
              is VectorIconElement -> "Vector Icon"
              is TextElement -> "Text"
              is ImageElement -> "Image"
              is TableElement -> "Table"
              is DrawStrokeElement -> "Drawing"
            },
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
        IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
          Icon(Icons.Rounded.Close, contentDescription = "Close")
        }
      }

      // Top Action Buttons: Copy, Copy style, Paste, Paste style, Duplicate, Delete
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MoreTopActionButton(Icons.Rounded.ContentCopy, "Copy") {
          onCopy()
          onDismiss()
        }
        MoreTopActionButton(Icons.Rounded.AutoFixHigh, "Copy style") {
          onCopyStyle()
          onDismiss()
        }
        MoreTopActionButton(Icons.Rounded.ContentPaste, "Paste", enabled = uiState.canPaste) {
          onPaste()
          onDismiss()
        }
        if (uiState.canPasteStyle) {
          MoreTopActionButton(Icons.Rounded.FormatColorText, "Paste style") {
            onPasteStyle()
            onDismiss()
          }
        }
        MoreTopActionButton(Icons.Rounded.ContentCopy, "Duplicate") {
          onDuplicate()
          onDismiss()
        }
        MoreTopActionButton(Icons.Rounded.DeleteOutline, "Delete", isError = true) {
          onDelete()
          onDismiss()
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Bounded scrollable menu so the artboard moves upward and stays clearly visible above!
      LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 285.dp)) {
        if (primary is ShapeElement) {
          item {
            MoreMenuRow(
              icon = Icons.Rounded.PhotoLibrary,
              title = if (primary.isFrame) "Change frame photo / Revert shape" else "Change to frame",
              subtitle = if (primary.isFrame) "Tap to choose photo for frame or revert" else null,
              onClick = {
                if (!primary.isFrame) {
                  onChangeToFrame()
                } else {
                  editSection = if (editSection == "frame") null else "frame"
                }
              },
            )
            if (primary.isFrame && editSection == "frame") {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    onDismiss()
                    onPickFrameImage(primary.id)
                  },
                  modifier = Modifier.weight(1f),
                ) { Text("Pick Photo") }
                OutlinedButton(
                  onClick = onChangeToFrame,
                  modifier = Modifier.weight(1f),
                ) { Text("Revert Shape") }
              }
            }
          }
        }

        item {
          MoreMenuRow(
            icon = Icons.Rounded.Widgets,
            title = "Create component",
            onClick = {
              onCreateComponent()
              onDismiss()
            },
          )
        }

        item {
          MoreMenuRow(
            icon = Icons.Rounded.SelectAll,
            title = if (uiState.multiSelectMode) "Select multiple (Active)" else "Select multiple",
            onClick = {
              onToggleMultiSelect()
              onDismiss()
            },
          )
        }

        if (uiState.selectedElements.size >= 2) {
          item {
            MoreMenuRow(
              icon = Icons.Rounded.GroupWork,
              title = if (uiState.isGroupedSelection) "Ungroup selection" else "Group selection",
              onClick = {
                onToggleGroup()
                onDismiss()
              },
            )
          }
          if (uiState.selectedElements.count { !it.isLocked && VectorPathfinderEngine.supportsElement(it) } >= 2) {
            item {
              MoreMenuRow(
                title = "Pathfinder (Unite, Subtract, Intersect, Exclude)",
                subtitle = "Combine selected vector shapes into one path",
                leadingIcon = {
                  PathfinderOpGlyph(
                    op = PathfinderOp.UNITE,
                    tint = TealPrimary,
                    modifier = Modifier.size(22.dp),
                  )
                },
                modifier = Modifier.testTag("more_pathfinder_row"),
                onClick = onOpenPathfinderSheet,
              )
            }
          }
        }

        item {
          MoreMenuRow(
            icon = Icons.Rounded.Flip,
            title = "Reflect & Mirror (Up / Down / Left / Right)",
            subtitle = "Create mirrored reflection or flip in-place",
            iconTint = TealPrimary,
            modifier = Modifier.testTag("more_reflect_row"),
            onClick = onOpenReflectSheet,
          )
        }

        item { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }

        item {
          MoreMenuRow(
            title = "Align to page",
            trailingChevron = true,
            leadingIcon = {
              AlignPageIcon(
                action = AlignmentAction.LEFT,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
              )
            },
            onClick = { showAlignSubmenu = !showAlignSubmenu },
          )
          AnimatedVisibility(visible = showAlignSubmenu) {
            AlignToPageButtonsGrid(
              onAlign = onAlign,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
          }
        }

        item { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }

        item {
          MoreMenuRow(
            icon = Icons.Rounded.AddComment,
            title = "Comment",
            subtitle = primary.comment.takeIf { it.isNotBlank() },
            onClick = { editSection = if (editSection == "comment") null else "comment" },
          )
          if (editSection == "comment") {
            MetadataInlineEditor(
              label = "Element comment",
              initial = primary.comment,
              onSave = {
                onUpdateMetadata(it, null, null, null, null)
                editSection = null
              },
            )
          }
        }

        item {
          val allLocked = uiState.selectedElements.all { it.isLocked }
          MoreMenuRow(
            icon = if (allLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
            title = if (allLocked) "Unlock" else "Lock",
            onClick = {
              onToggleLock()
              onDismiss()
            },
          )
        }

        item {
          MoreMenuRow(
            icon = Icons.Rounded.Link,
            title = "Link",
            subtitle = primary.linkUrl.takeIf { it.isNotBlank() },
            onClick = { editSection = if (editSection == "link") null else "link" },
          )
          if (editSection == "link") {
            MetadataInlineEditor(
              label = "Target URL",
              initial = primary.linkUrl,
              onSave = {
                onUpdateMetadata(null, it, null, null, null)
                editSection = null
              },
            )
          }
        }

        item {
          MoreMenuRow(
            icon = Icons.Rounded.AccessibilityNew,
            title = "Alternative text",
            subtitle = primary.altText.takeIf { it.isNotBlank() },
            onClick = { editSection = if (editSection == "alt") null else "alt" },
          )
          if (editSection == "alt") {
            MetadataInlineEditor(
              label = "Describe element for screen readers",
              initial = primary.altText,
              onSave = {
                onUpdateMetadata(null, null, it, null, null)
                editSection = null
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun PenCurvatureDraftBar(
  uiState: EditorUiState,
  onUndoNode: () -> Unit,
  onFinishPath: (Boolean) -> Unit,
  onCancelPath: () -> Unit,
  onSetStrokeColor: (String) -> Unit,
  onSetFillColor: (String?) -> Unit,
  onSetStrokeWidth: (Float) -> Unit,
) {
  val isCurvature = uiState.activeToolMode == StudioToolMode.CURVATURE
  val count = uiState.draftPathNodes.size

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .softRaisedCard(cornerRadius = 24.dp, surfaceColor = SoftSurface, shadowOffsetY = 6.dp)
        .testTag("pen_curvature_draft_bar"),
  ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = studioToolIcon(uiState.activeToolMode),
            contentDescription = null,
            tint = NeoEdPurple,
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              text = "${uiState.activeToolMode.label} • $count pts",
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = NeoEdBlack,
            )
            Text(
              text =
                if (isCurvature) "Tap: smooth pt • Drag pt: curve • 2xTap: corner"
                else "Tap: corner • Drag: Bezier curve • Tap 1st pt: close",
              fontFamily = NeoEdSpaceGrotesk,
              fontSize = 11.sp,
              color = NeoEdMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          NeoEdButton(
            onClick = onUndoNode,
            enabled = count > 0,
            cornerRadius = 10.dp,
            shadowHeight = 2.dp,
            modifier = Modifier.size(34.dp).graphicsLayer { alpha = if (count > 0) 1f else 0.35f },
          ) {
            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo anchor point", tint = NeoEdBlack, modifier = Modifier.size(18.dp))
          }
          NeoEdButton(
            onClick = { onFinishPath(true) },
            enabled = count >= 3,
            backgroundColor = NeoEdWhite,
            cornerRadius = 10.dp,
            shadowHeight = 2.dp,
            modifier = Modifier.graphicsLayer { alpha = if (count >= 3) 1f else 0.35f },
          ) {
            Text(
              "Close",
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = NeoEdBlack,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
          NeoEdButton(
            onClick = { onFinishPath(false) },
            enabled = count >= 2,
            backgroundColor = NeoEdYellow,
            cornerRadius = 10.dp,
            shadowHeight = 2.dp,
            modifier = Modifier.graphicsLayer { alpha = if (count >= 2) 1f else 0.35f },
          ) {
            Text(
              "Done",
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = NeoEdBlack,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
          NeoEdButton(
            onClick = onCancelPath,
            backgroundColor = NeoEdWhite,
            cornerRadius = 10.dp,
            shadowHeight = 2.dp,
            modifier = Modifier.size(34.dp),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Cancel path", tint = NeoEdBlack, modifier = Modifier.size(18.dp))
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          "Stroke:",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = NeoEdBlack,
        )
        LazyRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          items(StudioSwatchHexes.take(8)) { hex ->
            val sel = hex.equals(uiState.brushColorHex, ignoreCase = true)
            Box(
              modifier =
                Modifier.size(24.dp)
                  .clip(CircleShape)
                  .background(parseHexColor(hex))
                  .border(
                    width = if (sel) 3.dp else 2.dp,
                    color = if (sel) NeoEdPurple else NeoEdBlack,
                    shape = CircleShape,
                  )
                  .clickable { onSetStrokeColor(hex) }
            )
          }
        }
        NeoEdButton(
          onClick = {
            onSetFillColor(if (uiState.draftPathFillHex == null) "#CBD5E1" else null)
          },
          backgroundColor = if (uiState.draftPathFillHex != null) NeoEdYellow else NeoEdWhite,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
        ) {
          Text(
            text = if (uiState.draftPathFillHex != null) "Fill: On" else "Fill: Off",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = NeoEdBlack,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.width(96.dp),
        ) {
          Slider(
            value = uiState.brushStrokeWidthPx,
            onValueChange = onSetStrokeWidth,
            valueRange = 2f..32f,
            colors = SliderDefaults.colors(
              thumbColor = NeoEdYellow,
              activeTrackColor = NeoEdPurple,
              inactiveTrackColor = Color(0xFFE5E5E5),
            ),
            modifier = Modifier.height(24.dp),
          )
        }
      }
  }
}

@Composable
private fun MetadataInlineEditor(
  label: String,
  initial: String,
  onSave: (String) -> Unit,
) {
  var text by remember(initial) { mutableStateOf(initial) }
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    OutlinedTextField(
      value = text,
      onValueChange = { text = it },
      label = { Text(label) },
      singleLine = true,
      modifier = Modifier.weight(1f),
    )
    Button(onClick = { onSave(text) }) { Text("Save") }
  }
}

@Composable
private fun MoreTopActionButton(
  icon: ImageVector,
  label: String,
  enabled: Boolean = true,
  isError: Boolean = false,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.clip(RoundedCornerShape(12.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    val tint =
      when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
        isError -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
      }
    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
    Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
  }
}

@Composable
private fun MoreMenuRow(
  icon: ImageVector? = null,
  title: String,
  subtitle: String? = null,
  trailingChevron: Boolean = false,
  iconTint: Color = MaterialTheme.colorScheme.onSurface,
  modifier: Modifier = Modifier,
  leadingIcon: (@Composable () -> Unit)? = null,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (leadingIcon != null) {
      leadingIcon()
    } else if (icon != null) {
      Icon(
        icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyLarge)
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (trailingChevron) {
      Icon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun DrawingModeBottomStrip(
  activeBrush: BrushKind?,
  isEraserActive: Boolean,
  brushColorHex: String,
  brushStrokeWidthPx: Float,
  onSelectBrush: (BrushKind?) -> Unit,
  onSelectEraser: (Boolean) -> Unit,
  onSetColor: (String) -> Unit,
  onSetWidth: (Float) -> Unit,
  onDone: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  var showBrushSettings by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth()) {
    AnimatedVisibility(visible = showBrushSettings && !isEraserActive) {
      Surface(color = palette.drawerBg, tonalElevation = 0.dp) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${activeBrush?.label ?: "Brush"} Size: ${brushStrokeWidthPx.roundToInt()} px",
              style = MaterialTheme.typography.titleSmall,
              color = palette.textPrimary,
            )
            IconButton(
              onClick = { showBrushSettings = false },
              modifier = Modifier.minimumInteractiveComponentSize().size(32.dp),
            ) {
              Icon(Icons.Rounded.Check, contentDescription = "Close brush settings")
            }
          }
          Slider(value = brushStrokeWidthPx, onValueChange = onSetWidth, valueRange = 3f..42f)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(StudioSwatchHexes) { hex ->
              val selected = hex.equals(brushColorHex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.size(32.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                      width = if (selected) 3.dp else 1.dp,
                      color = if (selected) TealPrimary else palette.drawerCardBorder,
                      shape = CircleShape,
                    )
                    .clickable { onSetColor(hex) }
              )
            }
          }
        }
      }
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp)
          .softRaisedCard(cornerRadius = 24.dp, surfaceColor = SoftSurface, shadowOffsetY = 6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StripActionItem(Icons.Rounded.Brush, "Pen", activeBrush == BrushKind.PEN) {
            onSelectBrush(BrushKind.PEN)
          }
          StripActionItem(Icons.Rounded.BorderColor, "Marker", activeBrush == BrushKind.MARKER) {
            onSelectBrush(BrushKind.MARKER)
          }
          StripActionItem(
            Icons.Rounded.AutoFixHigh,
            "Highlight",
            activeBrush == BrushKind.HIGHLIGHTER,
          ) { onSelectBrush(BrushKind.HIGHLIGHTER) }
          StripActionItem(Icons.Rounded.DeleteOutline, "Eraser", isEraserActive) {
            onSelectEraser(true)
          }
          StripColorChip(brushColorHex, "Ink", showBrushSettings) {
            showBrushSettings = !showBrushSettings
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        NeoEdButton(
          onClick = onDone,
          backgroundColor = NeoEdYellow,
          cornerRadius = 12.dp,
          shadowHeight = 3.dp,
          modifier = Modifier.size(40.dp).testTag("draw_done_button"),
        ) {
          Icon(Icons.Rounded.Check, contentDescription = "Exit drawing mode", tint = NeoEdBlack)
        }
      }
    }
  }
}

@Composable
private fun ContextualSubPanel(
  sheet: ContextSheet,
  uiState: EditorUiState,
  primary: CanvasElement,
  onOpenSheet: (ContextSheet?) -> Unit,
  onClose: () -> Unit,
  onPickFrameImage: (String) -> Unit,
  onSelectShapeEditTool: (StudioToolMode) -> Unit,
  onUpdateGradient: (String?, String?, Float?, List<String>, Boolean) -> Unit,
  onConvertShapeToPath: () -> Unit,
  onToggleNodeSmooth: () -> Unit,
  onAddMidpoint: () -> Unit,
  onDeleteNode: () -> Unit,
  onTogglePathClosed: () -> Unit,
  onExitNodeEdit: () -> Unit,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onUpdateVectorPath: ((VectorPathElement) -> VectorPathElement) -> Unit,
  onUpdateVectorIcon: ((VectorIconElement) -> VectorIconElement) -> Unit,
  onUpdateImage: ((ImageElement) -> ImageElement) -> Unit,
  onUpdateDraw: ((DrawStrokeElement) -> DrawStrokeElement) -> Unit,
  onUpdateTable: ((TableElement) -> TableElement) -> Unit,
  onUpdateMetadata: (String?, String?, String?, ElementAnimation?, Int?) -> Unit,
  onUpdateOpacity: (Float) -> Unit,
  onUpdateBlendMode: (ElementBlendMode) -> Unit,
  onUpdateElementPosition: (String, Float, Float, Float, Float, Float, Float) -> Unit,
  onAlign: (AlignmentAction) -> Unit,
  onNudge: (Float, Float) -> Unit,
  onBeginTweakHold: () -> Unit,
  onTweakHoldStep: (Float, Float) -> Unit,
  onEndTweakHold: () -> Unit,
  onBringForward: () -> Unit,
  onSendBackward: () -> Unit,
  onBringToFront: () -> Unit,
  onSendToBack: () -> Unit,
  onSelectElement: (String) -> Unit,
  onMoveLayer: (String, Int) -> Unit,
  onToggleElementVisibility: (String) -> Unit,
  onToggleElementLock: (String) -> Unit,
  onApplyPathfinder: (PathfinderOp) -> Unit = {},
  onReflect: (ReflectDirection, Float) -> Unit = { _, _ -> },
  onFlipInPlace: (Boolean, Boolean) -> Unit = { _, _ -> },
  onSelectStudioTool: (StudioToolMode) -> Unit = {},
  onSetElementStrokeWidth: (Float) -> Unit = {},
  onApplyWidthProfilePreset: (String) -> Unit = {},
  onSetLiquifyBrushSize: (Float) -> Unit = {},
  onSetLiquifyBrushWidth: (Float) -> Unit = {},
  onSetLiquifyBrushHeight: (Float) -> Unit = {},
  onSetLiquifyBrushAngle: (Float) -> Unit = {},
  onSetLiquifyIntensity: (Float) -> Unit = {},
  onSetLiquifyDetail: (Float) -> Unit = {},
  onSetLiquifyComplexity: (Int) -> Unit = {},
  onSetLiquifyShowBrushSize: (Boolean) -> Unit = {},
  onSetLiquifyAffectAnchors: (Boolean) -> Unit = {},
  onSetLiquifyAffectInHandles: (Boolean) -> Unit = {},
  onSetLiquifyAffectOutHandles: (Boolean) -> Unit = {},
  onResetLiquifyOptions: () -> Unit = {},
) {
  val palette = LocalStudioPalette.current
  var isFontListExpanded by remember(sheet, primary.id) { mutableStateOf(false) }
  var showFormatListPicker by remember(sheet, primary.id) { mutableStateOf(false) }
  var shapeDrilldownCategory by remember(sheet, primary.id) { mutableStateOf<ShapeCategory?>(null) }
  var editingShadowEffect by remember(sheet, primary.id) { mutableStateOf<ElementEffect?>(null) }

  Surface(
    color = palette.drawerBg,
    shadowElevation = 0.dp,
    tonalElevation = 0.dp,
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(
          max =
            when (sheet) {
              ContextSheet.SHAPE_SWAP -> 360.dp
              ContextSheet.COLOR,
              ContextSheet.STROKE_COLOR,
              ContextSheet.EFFECT_COLOR,
              ContextSheet.EFFECT_SECONDARY_COLOR -> 368.dp
              ContextSheet.STYLE -> if (primary is ShapeElement) 310.dp else 244.dp
              ContextSheet.CORNERS -> if (primary is ShapeElement) 264.dp else 244.dp
              ContextSheet.SHAPE_EDIT -> 380.dp
              ContextSheet.FONT -> if (isFontListExpanded) 380.dp else 104.dp
              ContextSheet.EFFECTS ->
                if (primary is TextElement || primary is ShapeElement) 340.dp else 244.dp
              ContextSheet.ADVANCED -> if (primary is TextElement) 360.dp else 244.dp
              ContextSheet.FORMAT -> 340.dp
              ContextSheet.POSITION -> 320.dp
              ContextSheet.LAYERS -> 280.dp
              ContextSheet.BLEND,
              ContextSheet.TRANSPARENCY,
              ContextSheet.TEXT_STYLES,
              ContextSheet.REFLECT -> 310.dp
              ContextSheet.PATHFINDER -> 260.dp
              ContextSheet.WARP -> 250.dp
              else -> 244.dp
            }
        ),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      val showGenericHeader =
        !(sheet == ContextSheet.FONT && !isFontListExpanded)
      if (showGenericHeader) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val hasBackArrow =
              (sheet == ContextSheet.FORMAT && showFormatListPicker) ||
                (sheet == ContextSheet.SHAPE_SWAP && shapeDrilldownCategory != null) ||
                (sheet == ContextSheet.EFFECTS && editingShadowEffect != null)
            if (hasBackArrow) {
              IconButton(
                onClick = {
                  when {
                    sheet == ContextSheet.FORMAT && showFormatListPicker -> showFormatListPicker = false
                    sheet == ContextSheet.SHAPE_SWAP && shapeDrilldownCategory != null -> shapeDrilldownCategory = null
                    sheet == ContextSheet.EFFECTS && editingShadowEffect != null -> editingShadowEffect = null
                  }
                },
                modifier = Modifier.minimumInteractiveComponentSize().size(34.dp),
              ) {
                Icon(
                  Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                  contentDescription = "Back",
                  tint = palette.textPrimary,
                )
              }
            }
            Text(
              text =
                when (sheet) {
                  ContextSheet.SHAPE_SWAP -> shapeDrilldownCategory?.title ?: "Shapes"
                  ContextSheet.SHAPE_EDIT -> "Custom Gradient"
                  ContextSheet.COLOR -> "Color"
                  ContextSheet.STROKE_COLOR -> "Stroke color"
                  ContextSheet.STYLE -> if (primary is ShapeElement) "Style" else "Style & Stroke"
                  ContextSheet.CORNERS -> "Corners"
                  ContextSheet.FONT -> "Font"
                  ContextSheet.FONT_SIZE -> "Font size"
                  ContextSheet.TEXT_STYLES -> "Text styles"
                  ContextSheet.TOOLS -> "Tools"
                  ContextSheet.FORMAT -> if (showFormatListPicker) "List" else "Format"
                  ContextSheet.ADVANCED ->
                    if (primary is TextElement) "Advanced settings" else "Advanced"
                  ContextSheet.EFFECTS -> editingShadowEffect?.label ?: "Effects"
                  ContextSheet.EFFECT_COLOR -> "Effect color"
                  ContextSheet.EFFECT_SECONDARY_COLOR -> "Effect color 2"
                  ContextSheet.PATHFINDER -> "Pathfinder"
                  ContextSheet.WARP -> "Warp & Width"
                  ContextSheet.REFLECT -> "Reflect & Mirror"
                  ContextSheet.TRANSPARENCY -> "Transparency"
                  ContextSheet.BLEND -> "Blending Options"
                  ContextSheet.LAYERS -> "Layers"
                  ContextSheet.POSITION -> "Position"
                  ContextSheet.NUDGE -> "Nudge"
                  ContextSheet.TABLE_EDIT -> "Table"
                  ContextSheet.ENHANCE,
                  ContextSheet.AI_EDIT,
                  ContextSheet.MORE -> "More"
                },
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = NeoEdBlack,
            )
          }
          NeoEdButton(
            onClick = {
              when {
                sheet == ContextSheet.FONT && isFontListExpanded -> isFontListExpanded = false
                sheet == ContextSheet.EFFECTS && editingShadowEffect != null -> editingShadowEffect = null
                else -> onClose()
              }
            },
            backgroundColor = SoftAmber,
            cornerRadius = 12.dp,
            shadowHeight = 2.dp,
            modifier = Modifier.minimumInteractiveComponentSize().size(34.dp),
          ) {
            Icon(Icons.Rounded.Check, contentDescription = "Apply and close", tint = SoftInk, modifier = Modifier.size(18.dp))
          }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SoftHairline))
      }

      when (sheet) {
        ContextSheet.SHAPE_SWAP -> {
          val shapeEl = primary as? ShapeElement
          CategorizedShapePickerContent(
            selectedKind = shapeEl?.shapeKind,
            previewColorHex = shapeEl?.fillColorHex ?: "#9CA3AF",
            drilldownCategory = shapeDrilldownCategory,
            onDrilldownCategory = { shapeDrilldownCategory = it },
            onSelectShape = { kind ->
              onUpdateShape { cur ->
                cur.copy(
                  shapeKind = kind,
                  sides =
                    when (kind) {
                      ShapeKind.STAR -> 5
                      ShapeKind.STAR_4 -> 4
                      ShapeKind.STAR_6 -> 6
                      ShapeKind.STAR_7 -> 7
                      ShapeKind.STAR_8 -> 8
                      ShapeKind.STAR_10 -> 10
                      ShapeKind.BURST -> 14
                      else -> cur.sides
                    },
                )
              }
            },
          )
        }

        ContextSheet.SHAPE_EDIT -> {
          CustomGradientPickerSheet(
            primary = primary,
            onSelectGradient = onUpdateGradient,
          )
        }

        ContextSheet.COLOR -> {
          ColorAndGradientSheet(
            primary = primary,
            onSelectSolidHex = { hex ->
              if (uiState.selectedIds.size > 1) {
                onUpdateShape {
                  it.copy(
                    fillColorHex = hex,
                    gradientHexEnd = null,
                    gradientStopsHex = emptyList(),
                    isRadialGradient = false,
                  )
                }
                onUpdateVectorPath {
                  if (it.isClosed) {
                    it.copy(
                      fillColorHex = hex,
                      gradientHexEnd = null,
                      gradientStopsHex = emptyList(),
                      isRadialGradient = false,
                    )
                  } else {
                    it.copy(strokeColorHex = hex)
                  }
                }
                onUpdateText {
                  it.copy(
                    colorHex = hex,
                    gradientHexEnd = null,
                    gradientStopsHex = emptyList(),
                    isRadialGradient = false,
                  )
                }
                onUpdateVectorIcon {
                  it.copy(
                    fillColorHex = hex,
                    gradientHexEnd = null,
                    gradientStopsHex = emptyList(),
                    isRadialGradient = false,
                  )
                }
                onUpdateDraw { it.copy(colorHex = hex) }
                onUpdateTable { it.copy(fillColorHex = hex) }
              } else {
                applySolidColor(
                  primary,
                  hex,
                  onUpdateText,
                  onUpdateShape,
                  onUpdateVectorPath,
                  onUpdateVectorIcon,
                  onUpdateImage,
                  onUpdateDraw,
                  onUpdateTable,
                )
              }
            },
            onSelectGradient = { start, end, angle, stops, isRadial ->
              onUpdateGradient(start, end, angle, stops, isRadial)
            },
            onPickEyedropper = { onSelectStudioTool(StudioToolMode.EYEDROPPER) },
            isEyedropperActive = uiState.activeToolMode == StudioToolMode.EYEDROPPER,
          )
        }

        ContextSheet.STROKE_COLOR -> {
          val curHex =
            when (primary) {
              is ShapeElement -> primary.strokeColorHex
              is VectorPathElement -> primary.strokeColorHex
              else -> "#0F172A"
            }
          SolidColorPickerSheet(
            key = "stroke_${primary.id}",
            currentHex = curHex,
            onSelectSolidHex = { hex ->
              onUpdateShape {
                it.copy(
                  strokeColorHex = hex,
                  strokeWidthDp = if (it.strokeWidthDp <= 0.1f) 4f else it.strokeWidthDp,
                )
              }
              onUpdateVectorPath {
                it.copy(
                  strokeColorHex = hex,
                  strokeWidthDp = if (it.strokeWidthDp <= 0.1f) 4f else it.strokeWidthDp,
                )
              }
            },
            onPickEyedropper = { onSelectStudioTool(StudioToolMode.EYEDROPPER) },
            isEyedropperActive = uiState.activeToolMode == StudioToolMode.EYEDROPPER,
          )
        }

        ContextSheet.EFFECT_COLOR -> {
          val curHex = (primary as? ShapeElement)?.effectColorHex ?: "#000000"
          SolidColorPickerSheet(
            key = "eff_primary_${primary.id}",
            currentHex = curHex,
            onSelectSolidHex = { hex -> onUpdateShape { it.copy(effectColorHex = hex) } },
          )
        }

        ContextSheet.EFFECT_SECONDARY_COLOR -> {
          val curHex = (primary as? ShapeElement)?.effectSecondaryColorHex ?: "#00FFFF"
          SolidColorPickerSheet(
            key = "eff_secondary_${primary.id}",
            currentHex = curHex,
            onSelectSolidHex = { hex -> onUpdateShape { it.copy(effectSecondaryColorHex = hex) } },
          )
        }

        ContextSheet.STYLE -> {
          if (primary is ShapeElement) {
            ShapeStyleSheetContent(
              shape = primary,
              onUpdateShape = onUpdateShape,
              onOpenStrokeColor = { onOpenSheet(ContextSheet.STROKE_COLOR) },
            )
          } else {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            when (primary) {
              is VectorPathElement -> {
                Text("Stroke Weight: ${primary.strokeWidthDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.strokeWidthDp,
                  onValueChange = { w -> onUpdateVectorPath { it.copy(strokeWidthDp = w) } },
                  valueRange = 0f..24f,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  StrokeStyle.entries.forEach { st ->
                    val sel = primary.strokeStyle == st
                    Surface(
                      onClick = {
                        onUpdateVectorPath {
                          it.copy(
                            strokeStyle = st,
                            strokeWidthDp = if (it.strokeWidthDp == 0f) 4f else it.strokeWidthDp,
                          )
                        }
                      },
                      shape = RoundedCornerShape(10.dp),
                      color =
                        if (sel) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                      modifier = Modifier.weight(1f),
                    ) {
                      Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(st.label, style = MaterialTheme.typography.labelLarge)
                      }
                    }
                  }
                }
              }
              is ImageElement -> {
                Text("Border Weight: ${primary.borderWidthDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.borderWidthDp,
                  onValueChange = { w -> onUpdateImage { it.copy(borderWidthDp = w) } },
                  valueRange = 0f..20f,
                )
              }
              is DrawStrokeElement -> {
                Text("Stroke Thickness: ${primary.strokeWidthPx.roundToInt()} px", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.strokeWidthPx,
                  onValueChange = { w -> onUpdateDraw { it.copy(strokeWidthPx = w) } },
                  valueRange = 3f..48f,
                )
              }
              is TableElement -> {
                Text("Grid Border Width: ${primary.borderWidthDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.borderWidthDp,
                  onValueChange = { w -> onUpdateTable { it.copy(borderWidthDp = w) } },
                  valueRange = 1f..10f,
                )
              }
              is VectorIconElement -> {
                Text(
                  "Stroke Weight: ${(primary.strokeWidthScale * 100).roundToInt()}%",
                  style = MaterialTheme.typography.labelLarge,
                )
                Slider(
                  value = primary.strokeWidthScale,
                  onValueChange = { sc -> onUpdateVectorIcon { it.copy(strokeWidthScale = sc) } },
                  valueRange = 0.4f..2.5f,
                )
              }
              else -> Unit
            }
          }
          }
        }

        ContextSheet.CORNERS -> {
          when (primary) {
            is ShapeElement -> {
              ShapeCornersSheetContent(shape = primary, onUpdateShape = onUpdateShape)
            }
            is ImageElement -> {
              Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Text("Corner rounding: ${primary.cornerRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.cornerRadiusDp,
                  onValueChange = { r -> onUpdateImage { it.copy(cornerRadiusDp = r) } },
                  valueRange = 0f..100f,
                )
              }
            }
            else -> {
              Text(
                text = "Corner rounding applies to shapes and images.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }

        ContextSheet.FONT -> {
          val context = LocalContext.current
          val curKey = (primary as? TextElement)?.fontFamilyKey ?: "plus_jakarta_sans"
          if (!isFontListExpanded) {
            // Compact Canva quick horizontal font strip with pinned Up/Expand chevron
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                items(uiState.customFonts, key = { "strip_cf_${it.key}" }) { custom ->
                  val isSel = custom.key == curKey
                  val customFamily = remember(custom.key) { StudioFonts.resolveComposeFontFamily(context, custom.key) }
                  Surface(
                    onClick = { onUpdateText { it.copy(fontFamilyKey = custom.key) } },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSel) IndigoTint else palette.drawerCard,
                    modifier =
                      Modifier.height(42.dp)
                        .border(
                          width = if (isSel) 1.5.dp else 1.dp,
                          color = if (isSel) ElectricIndigo else palette.homeCardBorder,
                          shape = RoundedCornerShape(10.dp),
                        )
                        .testTag("font_strip_custom_${custom.displayName}"),
                  ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                      Text(
                        text = custom.displayName,
                        fontFamily = customFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSel) IndigoDeep else palette.textPrimary,
                        maxLines = 1,
                      )
                    }
                  }
                }
                items(StudioFonts.all, key = { "strip_${it.key}" }) { opt ->
                  val isSel = opt.key == curKey
                  Surface(
                    onClick = { onUpdateText { it.copy(fontFamilyKey = opt.key) } },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSel) IndigoTint else palette.drawerCard,
                    modifier =
                      Modifier.height(42.dp)
                        .border(
                          width = if (isSel) 1.5.dp else 1.dp,
                          color = if (isSel) ElectricIndigo else palette.homeCardBorder,
                          shape = RoundedCornerShape(10.dp),
                        )
                        .testTag("font_strip_${opt.key}"),
                  ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                      Text(
                        text = opt.displayName.replace(" (বাংলা)", ""),
                        fontFamily = opt.fontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSel) IndigoDeep else palette.textPrimary,
                        maxLines = 1,
                      )
                    }
                  }
                }
              }
              Surface(
                onClick = { isFontListExpanded = true },
                shape = CircleShape,
                color = IndigoTint,
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(40.dp)
                    .border(1.dp, IndigoBorder, CircleShape)
                    .testTag("font_expand_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Expand fonts list",
                    tint = IndigoDeep,
                  )
                }
              }
            }
          } else {
            // Expanded Font picker with "Search fonts", All / English / বাংলা pills, and active checkmark
            var fontFilter by remember {
              mutableStateOf(if (StudioFonts.find(curKey).isBangla) "বাংলা" else "All")
            }
            var fontSearch by remember { mutableStateOf("") }
            val trimmed = fontSearch.trim().lowercase()
            val fonts =
              remember(fontFilter, trimmed) {
                StudioFonts.all.filter { opt ->
                  val matchesLang =
                    when (fontFilter) {
                      "বাংলা" -> opt.isBangla
                      "English" -> !opt.isBangla
                      else -> true
                    }
                  val matchesQuery =
                    trimmed.isEmpty() ||
                      opt.displayName.lowercase().contains(trimmed) ||
                      opt.key.lowercase().contains(trimmed)
                  matchesLang && matchesQuery
                }
              }
            val filteredCustomFonts =
              remember(uiState.customFonts, fontFilter, trimmed) {
                uiState.customFonts.filter { custom ->
                  val matchesLang =
                    when (fontFilter) {
                      "বাংলা" -> custom.isBangla
                      "English" -> !custom.isBangla
                      else -> true
                    }
                  val matchesQuery =
                    trimmed.isEmpty() || custom.displayName.lowercase().contains(trimmed)
                  matchesLang && matchesQuery
                }
              }
            Column(modifier = Modifier.fillMaxWidth()) {
              OutlinedTextField(
                value = fontSearch,
                onValueChange = { fontSearch = it },
                placeholder = { Text("Search fonts", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                  if (fontSearch.isNotEmpty()) {
                    IconButton(onClick = { fontSearch = "" }) {
                      Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
                    }
                  }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).testTag("font_search_input"),
              )
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("All", "English", "বাংলা").forEach { tab ->
                  val sel = fontFilter == tab
                  Surface(
                    onClick = { fontFilter = tab },
                    shape = RoundedCornerShape(99.dp),
                    color = if (sel) IndigoDeep else palette.drawerCard,
                    modifier = Modifier.testTag("font_filter_${if (tab == "বাংলা") "bangla" else tab.lowercase()}"),
                  ) {
                    Text(
                      text = tab,
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = if (sel) Color.White else palette.textSecondary,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                  }
                }
              }
              LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                if (filteredCustomFonts.isNotEmpty()) {
                  items(filteredCustomFonts, key = { "cf_${it.key}" }) { custom ->
                    val isSel = custom.key == curKey
                    val customFamily = remember(custom.key) { StudioFonts.resolveComposeFontFamily(context, custom.key) }
                    Row(
                      modifier =
                        Modifier.fillMaxWidth()
                          .background(if (isSel) IndigoTint else Color.Transparent)
                          .clickable { onUpdateText { it.copy(fontFamilyKey = custom.key) } }
                          .padding(horizontal = 16.dp, vertical = 10.dp)
                          .testTag("font_option_custom_${custom.displayName}"),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(custom.displayName, fontFamily = customFamily, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(
                          text = if (custom.isBangla) "বাংলা ফন্ট • সোনার বাংলা" else "Uploaded Font • Abc Xyz",
                          fontFamily = customFamily,
                          style = MaterialTheme.typography.bodySmall,
                          color = IndigoDeep,
                        )
                      }
                      if (isSel) {
                        Icon(Icons.Rounded.Check, contentDescription = "Selected font", tint = IndigoDeep, modifier = Modifier.size(20.dp))
                      } else {
                        Text(
                          text = if (custom.isBangla) "ক খ গ" else "Aa Bb",
                          fontFamily = customFamily,
                          color = palette.textSecondary,
                        )
                      }
                    }
                  }
                }
                items(fonts, key = { it.key }) { opt ->
                  val isSel = opt.key == curKey
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .background(if (isSel) IndigoTint else Color.Transparent)
                        .clickable { onUpdateText { it.copy(fontFamilyKey = opt.key) } }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("font_option_${opt.key}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(opt.displayName, fontFamily = opt.fontFamily, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                      if (opt.isBangla) {
                        Text(
                          "অ আ ক খ • সোনার বাংলা",
                          fontFamily = opt.fontFamily,
                          style = MaterialTheme.typography.bodySmall,
                          color = IndigoDeep,
                        )
                      }
                    }
                    if (isSel) {
                      Icon(Icons.Rounded.Check, contentDescription = "Selected font", tint = IndigoDeep, modifier = Modifier.size(20.dp))
                    } else {
                      Text(
                        text = if (opt.isBangla) "ক খ গ" else "Aa Bb",
                        fontFamily = opt.fontFamily,
                        color = palette.textSecondary,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        ContextSheet.FONT_SIZE -> {
          val curSize = (primary as? TextElement)?.fontSizeSp ?: 48f
          val artboardMax =
            uiState.design?.let { kotlin.math.max(it.widthPx, it.heightPx).toFloat() } ?: 1080f
          val sliderMax = kotlin.math.max(1200f, artboardMax * 2f)
          val hardMax =
            uiState.design?.let { TextMetricsHelper.maxFontSizeForArtboard(it.widthPx, it.heightPx) }
              ?: TextMetricsHelper.DEFAULT_MAX_FONT_SIZE_SP
          var showExactSizeDialog by remember { mutableStateOf(false) }
          val step =
            when {
              curSize >= 1000f -> 25f
              curSize >= 300f -> 10f
              curSize >= 100f -> 5f
              else -> 2f
            }

          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Slider(
              value = curSize.coerceIn(TextMetricsHelper.MIN_FONT_SIZE_SP, sliderMax),
              onValueChange = { sz -> onUpdateText { it.copy(fontSizeSp = sz) } },
              valueRange = TextMetricsHelper.MIN_FONT_SIZE_SP..sliderMax,
              modifier = Modifier.weight(1f).testTag("font_size_slider"),
            )
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = palette.drawerCard,
              modifier = Modifier.border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp)),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp),
              ) {
                IconButton(
                  onClick = {
                    onUpdateText {
                      it.copy(fontSizeSp = (it.fontSizeSp - step).coerceAtLeast(TextMetricsHelper.MIN_FONT_SIZE_SP))
                    }
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().size(48.dp),
                ) {
                  Icon(Icons.Rounded.Remove, contentDescription = "Decrease font size", modifier = Modifier.size(18.dp))
                }
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .heightIn(min = 48.dp)
                      .clickable { showExactSizeDialog = true }
                      .padding(horizontal = 8.dp)
                      .testTag("font_size_value_button"),
                ) {
                  Text(
                    text = "${curSize.roundToInt()}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                  )
                }
                IconButton(
                  onClick = {
                    onUpdateText {
                      it.copy(fontSizeSp = (it.fontSizeSp + step).coerceAtMost(hardMax))
                    }
                  },
                  modifier = Modifier.minimumInteractiveComponentSize().size(48.dp),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Increase font size", modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          if (showExactSizeDialog) {
            var draftSize by remember(curSize) { mutableStateOf(curSize.roundToInt().toString()) }
            AlertDialog(
              onDismissRequest = { showExactSizeDialog = false },
              title = { Text("Font size") },
              text = {
                OutlinedTextField(
                  value = draftSize,
                  onValueChange = { s -> draftSize = s.filter { ch -> ch.isDigit() || ch == '.' } },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  placeholder = { Text("${TextMetricsHelper.MIN_FONT_SIZE_SP.roundToInt()} - ${hardMax.roundToInt()}") },
                  modifier = Modifier.fillMaxWidth().testTag("font_size_exact_input"),
                )
              },
              confirmButton = {
                TextButton(
                  onClick = {
                    val parsed = draftSize.toFloatOrNull()
                    if (parsed != null) {
                      onUpdateText {
                        it.copy(fontSizeSp = parsed.coerceIn(TextMetricsHelper.MIN_FONT_SIZE_SP, hardMax))
                      }
                    }
                    showExactSizeDialog = false
                  },
                ) {
                  Text("Apply")
                }
              },
              dismissButton = {
                TextButton(onClick = { showExactSizeDialog = false }) { Text("Cancel") }
              },
            )
          }
        }

        ContextSheet.TEXT_STYLES -> {
          val curSize = (primary as? TextElement)?.fontSizeSp ?: 48f
          val presets = remember {
            listOf(
              Triple("Title", 84f, true),
              Triple("Subtitle", 54f, true),
              Triple("Heading", 64f, true),
              Triple("Subheading", 42f, true),
              Triple("Section header", 34f, true),
              Triple("Body text", 26f, false),
              Triple("বাংলা বড় শিরোনাম (Bangla Display)", 74f, true),
              Triple("বাংলা উপশিরোনাম (Bangla Subhead)", 48f, true),
              Triple("বাংলা অনুচ্ছেদ (Bangla Body)", 32f, false),
            )
          }
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(presets) { (label, sz, bold) ->
              val isBanglaPreset = label.contains("বাংলা")
              val isSelected = abs(curSize - sz) < 3f
              Surface(
                onClick = {
                  onUpdateText {
                    it.copy(
                      fontSizeSp = sz,
                      isBold = bold,
                      fontFamilyKey =
                        if (isBanglaPreset && !StudioFonts.find(it.fontFamilyKey).isBangla) "hind_siliguri"
                        else it.fontFamilyKey,
                    )
                  }
                },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) IndigoTint else palette.drawerCard,
                modifier =
                  Modifier.fillMaxWidth()
                    .border(
                      width = if (isSelected) 1.dp else 0.dp,
                      color = if (isSelected) ElectricIndigo else Color.Transparent,
                      shape = RoundedCornerShape(10.dp),
                    ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    label,
                    fontFamily = if (isBanglaPreset) StudioFonts.find("hind_siliguri").fontFamily else null,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal),
                    color = if (isSelected) IndigoDeep else palette.textPrimary,
                  )
                  Text(
                    "${sz.roundToInt()} pt",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) IndigoDeep else palette.textSecondary,
                  )
                }
              }
            }
          }
        }

        ContextSheet.FORMAT -> {
          if (primary is TextElement) {
            if (showFormatListPicker) {
              // Canva List Style Picker grid: Turn off, Numbered, & 21 bullet markers
              val listMarkers = remember {
                listOf(
                  "⊘", "1.", "•", "*", "+", "-",
                  "=", ">", "♥", "✦", "★", "✡",
                  "☀", "■", "◆", "➜", "➤", "✔",
                  "✕", "✓", "✎", "⚡", "☁",
                )
              }
              Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                listMarkers.chunked(6).forEach { rowMarkers ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    rowMarkers.forEach { marker ->
                      val isSel =
                        when (marker) {
                          "⊘" -> !primary.isBulletList && !primary.isNumberedList
                          "1." -> primary.isNumberedList
                          else -> primary.isBulletList && primary.bulletGlyph == marker
                        }
                      Surface(
                        onClick = {
                          when (marker) {
                            "⊘" -> onUpdateText { it.copy(isBulletList = false, isNumberedList = false) }
                            "1." -> onUpdateText { it.copy(isNumberedList = true, isBulletList = false) }
                            else -> onUpdateText { it.copy(isBulletList = true, isNumberedList = false, bulletGlyph = marker) }
                          }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) IndigoTint else palette.drawerCard,
                        modifier =
                          Modifier.weight(1f)
                            .height(48.dp)
                            .border(
                              width = if (isSel) 1.5.dp else 1.dp,
                              color = if (isSel) ElectricIndigo else palette.homeCardBorder,
                              shape = RoundedCornerShape(10.dp),
                            ),
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          Text(
                            text = marker,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSel) IndigoDeep else palette.textPrimary,
                          )
                        }
                      }
                    }
                    repeat(6 - rowMarkers.size) {
                      Spacer(modifier = Modifier.weight(1f))
                    }
                  }
                }
              }
            } else {
              Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                // Row 1: B, I, U, S, aA (equal full-width grid)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  val fmtItems =
                    listOf(
                      Triple(Icons.Rounded.FormatBold, "Bold", primary.isBold to { onUpdateText { it.copy(isBold = !it.isBold) } }),
                      Triple(Icons.Rounded.FormatItalic, "Italic", primary.isItalic to { onUpdateText { it.copy(isItalic = !it.isItalic) } }),
                      Triple(Icons.Rounded.FormatUnderlined, "Underline", primary.isUnderline to { onUpdateText { it.copy(isUnderline = !it.isUnderline) } }),
                      Triple(Icons.Rounded.FormatStrikethrough, "Strike", primary.isStrikethrough to { onUpdateText { it.copy(isStrikethrough = !it.isStrikethrough) } }),
                      Triple(Icons.Rounded.FormatColorText, "aA", primary.isUppercase to { onUpdateText { it.copy(isUppercase = !it.isUppercase) } }),
                    )
                  fmtItems.forEach { (icon, label, pair) ->
                    val (isSel, action) = pair
                    Surface(
                      onClick = action,
                      shape = RoundedCornerShape(10.dp),
                      color = if (isSel) IndigoTint else palette.drawerCard,
                      modifier =
                        Modifier.weight(1f)
                          .height(44.dp)
                          .border(
                            width = if (isSel) 1.5.dp else 1.dp,
                            color = if (isSel) ElectricIndigo else palette.homeCardBorder,
                            shape = RoundedCornerShape(10.dp),
                          ),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        if (label == "aA") {
                          Text(
                            text = "aA",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSel) IndigoDeep else palette.textPrimary,
                          )
                        } else {
                          Icon(
                            icon,
                            contentDescription = label,
                            tint = if (isSel) IndigoDeep else palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                      }
                    }
                  }
                }

                // Row 2: Left, Center, Right, Justify
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf(
                    Triple(CanvasTextAlign.LEFT, Icons.AutoMirrored.Rounded.FormatAlignLeft, "Left"),
                    Triple(CanvasTextAlign.CENTER, Icons.Rounded.FormatAlignCenter, "Center"),
                    Triple(CanvasTextAlign.RIGHT, Icons.AutoMirrored.Rounded.FormatAlignRight, "Right"),
                    Triple(CanvasTextAlign.JUSTIFY, Icons.Rounded.FormatAlignJustify, "Justify"),
                  ).forEach { (alignVal, icon, label) ->
                    val sel = primary.textAlign == alignVal
                    Surface(
                      onClick = { onUpdateText { it.copy(textAlign = alignVal) } },
                      shape = RoundedCornerShape(10.dp),
                      color = if (sel) IndigoTint else palette.drawerCard,
                      modifier =
                        Modifier.weight(1f)
                          .height(44.dp)
                          .border(
                            width = if (sel) 1.5.dp else 1.dp,
                            color = if (sel) ElectricIndigo else palette.homeCardBorder,
                            shape = RoundedCornerShape(10.dp),
                          ),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          icon,
                          contentDescription = label,
                          tint = if (sel) IndigoDeep else palette.textPrimary,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                  }
                }

                // Row 3: Bullet list, Numbered list, List style picker (•••)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Surface(
                    onClick = { onUpdateText { it.copy(isBulletList = !it.isBulletList, isNumberedList = false) } },
                    shape = RoundedCornerShape(10.dp),
                    color = if (primary.isBulletList) IndigoTint else palette.drawerCard,
                    modifier =
                      Modifier.weight(1f)
                        .height(44.dp)
                        .border(
                          width = if (primary.isBulletList) 1.5.dp else 1.dp,
                          color = if (primary.isBulletList) ElectricIndigo else palette.homeCardBorder,
                          shape = RoundedCornerShape(10.dp),
                        ),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = "Bullet list",
                        tint = if (primary.isBulletList) IndigoDeep else palette.textPrimary,
                      )
                    }
                  }
                  Surface(
                    onClick = { onUpdateText { it.copy(isNumberedList = !it.isNumberedList, isBulletList = false) } },
                    shape = RoundedCornerShape(10.dp),
                    color = if (primary.isNumberedList) IndigoTint else palette.drawerCard,
                    modifier =
                      Modifier.weight(1f)
                        .height(44.dp)
                        .border(
                          width = if (primary.isNumberedList) 1.5.dp else 1.dp,
                          color = if (primary.isNumberedList) ElectricIndigo else palette.homeCardBorder,
                          shape = RoundedCornerShape(10.dp),
                        ),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.Rounded.FormatListNumbered,
                        contentDescription = "Numbered list",
                        tint = if (primary.isNumberedList) IndigoDeep else palette.textPrimary,
                      )
                    }
                  }
                  Surface(
                    onClick = { showFormatListPicker = true },
                    shape = RoundedCornerShape(10.dp),
                    color = palette.drawerCard,
                    modifier =
                      Modifier.weight(1f)
                        .height(44.dp)
                        .border(1.dp, palette.homeCardBorder, RoundedCornerShape(10.dp))
                        .testTag("format_list_style_button"),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.Rounded.MoreHoriz,
                        contentDescription = "List styles",
                        tint = palette.textPrimary,
                      )
                    }
                  }
                }

                // Background Highlight Pill Swatches
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("Text Background Pill", style = MaterialTheme.typography.labelMedium)
                    if (primary.backgroundColorHex != null) {
                      Text(
                        text = "Clear Pill",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndigoDeep,
                        modifier =
                          Modifier.clip(RoundedCornerShape(8.dp))
                            .clickable { onUpdateText { it.copy(backgroundColorHex = null) } }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("text_pill_clear"),
                      )
                    }
                  }
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudioSwatchHexes.take(10)) { hex ->
                      val sel = primary.backgroundColorHex.equals(hex, ignoreCase = true)
                      Box(
                        modifier =
                          Modifier.size(26.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .border(
                              width = if (sel) 2.5.dp else 1.dp,
                              color = if (sel) ElectricIndigo else MaterialTheme.colorScheme.outline,
                              shape = CircleShape,
                            )
                            .clickable { onUpdateText { it.copy(backgroundColorHex = hex) } }
                      )
                    }
                  }
                }

                // Text Outline Color & Width
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      "Outline: ${if (primary.strokeWidthDp > 0f) "${primary.strokeWidthDp.roundToInt()} dp" else "Off"}",
                      style = MaterialTheme.typography.labelMedium,
                    )
                    if (primary.strokeWidthDp > 0f) {
                      Text(
                        text = "Off",
                        style = MaterialTheme.typography.labelSmall,
                        color = IndigoDeep,
                        modifier =
                          Modifier.clip(RoundedCornerShape(8.dp))
                            .clickable { onUpdateText { it.copy(strokeWidthDp = 0f, strokeColorHex = null) } }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StudioSwatchHexes.take(10)) { hex ->
                      val sel = primary.strokeColorHex.equals(hex, ignoreCase = true) && primary.strokeWidthDp > 0f
                      Box(
                        modifier =
                          Modifier.size(24.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .border(
                              width = if (sel) 2.5.dp else 1.dp,
                              color = if (sel) ElectricIndigo else MaterialTheme.colorScheme.outline,
                              shape = CircleShape,
                            )
                            .clickable {
                              onUpdateText {
                                it.copy(
                                  strokeColorHex = hex,
                                  strokeWidthDp = if (it.strokeWidthDp <= 0f) 4f else it.strokeWidthDp,
                                )
                              }
                            }
                      )
                    }
                  }
                  if (primary.strokeWidthDp > 0f) {
                    Slider(
                      value = primary.strokeWidthDp,
                      onValueChange = { sw -> onUpdateText { it.copy(strokeWidthDp = sw) } },
                      valueRange = 1f..12f,
                      modifier = Modifier.height(26.dp),
                    )
                  }
                }
              }
            }
          } else if (primary is ShapeElement) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  onClick = { onUpdateShape { it.copy(labelIsBold = !it.labelIsBold) } },
                  shape = RoundedCornerShape(10.dp),
                  color = if (primary.labelIsBold) IndigoTint else palette.drawerCard,
                  modifier =
                    Modifier.weight(1f).height(42.dp).border(
                      width = if (primary.labelIsBold) 1.5.dp else 1.dp,
                      color = if (primary.labelIsBold) ElectricIndigo else palette.homeCardBorder,
                      shape = RoundedCornerShape(10.dp),
                    ),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FormatBold, contentDescription = "Bold", tint = if (primary.labelIsBold) IndigoDeep else palette.textPrimary)
                  }
                }
                Surface(
                  onClick = { onUpdateShape { it.copy(labelIsItalic = !it.labelIsItalic) } },
                  shape = RoundedCornerShape(10.dp),
                  color = if (primary.labelIsItalic) IndigoTint else palette.drawerCard,
                  modifier =
                    Modifier.weight(1f).height(42.dp).border(
                      width = if (primary.labelIsItalic) 1.5.dp else 1.dp,
                      color = if (primary.labelIsItalic) ElectricIndigo else palette.homeCardBorder,
                      shape = RoundedCornerShape(10.dp),
                    ),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FormatItalic, contentDescription = "Italic", tint = if (primary.labelIsItalic) IndigoDeep else palette.textPrimary)
                  }
                }
                Surface(
                  onClick = { onUpdateShape { it.copy(labelIsUnderline = !it.labelIsUnderline) } },
                  shape = RoundedCornerShape(10.dp),
                  color = if (primary.labelIsUnderline) IndigoTint else palette.drawerCard,
                  modifier =
                    Modifier.weight(1f).height(42.dp).border(
                      width = if (primary.labelIsUnderline) 1.5.dp else 1.dp,
                      color = if (primary.labelIsUnderline) ElectricIndigo else palette.homeCardBorder,
                      shape = RoundedCornerShape(10.dp),
                    ),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FormatUnderlined, contentDescription = "Underline", tint = if (primary.labelIsUnderline) IndigoDeep else palette.textPrimary)
                  }
                }
                Surface(
                  onClick = { onUpdateShape { it.copy(labelIsStrikethrough = !it.labelIsStrikethrough) } },
                  shape = RoundedCornerShape(10.dp),
                  color = if (primary.labelIsStrikethrough) IndigoTint else palette.drawerCard,
                  modifier =
                    Modifier.weight(1f).height(42.dp).border(
                      width = if (primary.labelIsStrikethrough) 1.5.dp else 1.dp,
                      color = if (primary.labelIsStrikethrough) ElectricIndigo else palette.homeCardBorder,
                      shape = RoundedCornerShape(10.dp),
                    ),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.FormatStrikethrough, contentDescription = "Strikethrough", tint = if (primary.labelIsStrikethrough) IndigoDeep else palette.textPrimary)
                  }
                }
              }
              Text("Shape Label Size: ${primary.labelFontSizeSp.roundToInt()} pt", style = MaterialTheme.typography.labelLarge)
              Slider(
                value = primary.labelFontSizeSp,
                onValueChange = { sz -> onUpdateShape { it.copy(labelFontSizeSp = sz) } },
                valueRange = 12f..96f,
              )
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { onFlipInPlace(true, false) },
                  modifier = Modifier.weight(1f),
                ) { Text("Flip Horizontal") }
                OutlinedButton(
                  onClick = { onFlipInPlace(false, true) },
                  modifier = Modifier.weight(1f),
                ) { Text("Flip Vertical") }
              }
            }
          } else {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Element Orientation", style = MaterialTheme.typography.labelLarge)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { onFlipInPlace(true, false) },
                  modifier = Modifier.weight(1f),
                ) { Text("Flip Horizontal") }
                OutlinedButton(
                  onClick = { onFlipInPlace(false, true) },
                  modifier = Modifier.weight(1f),
                ) { Text("Flip Vertical") }
              }
            }
          }
        }

        ContextSheet.ADVANCED -> {
          if (primary is TextElement) {
            val letterVal = (primary.letterSpacingEm * 1000f).coerceIn(-50f, 500f)
            val lineVal = primary.lineHeightMultiplier.coerceIn(0.50f, 2.50f)
            Column(
              modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              // Letter spacing
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Letter spacing", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Slider(
                    value = letterVal,
                    onValueChange = { v -> onUpdateText { it.copy(letterSpacingEm = v / 1000f) } },
                    valueRange = -50f..500f,
                    modifier = Modifier.weight(1f).height(28.dp),
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.drawerCard,
                    modifier = Modifier.width(56.dp).border(1.dp, palette.homeCardBorder, RoundedCornerShape(8.dp)),
                  ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                      Text("${letterVal.roundToInt()}", style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }
              }

              // Line spacing
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Line spacing", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Slider(
                    value = lineVal,
                    onValueChange = { lh -> onUpdateText { it.copy(lineHeightMultiplier = lh) } },
                    valueRange = 0.50f..2.50f,
                    modifier = Modifier.weight(1f).height(28.dp),
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.drawerCard,
                    modifier = Modifier.width(56.dp).border(1.dp, palette.homeCardBorder, RoundedCornerShape(8.dp)),
                  ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                      Text(String.format("%.2f", lineVal), style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }
              }

              // Anchor text box (Top / Middle / Bottom)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Anchor text box", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOf(
                    TextVerticalAnchor.TOP to Icons.Rounded.VerticalAlignTop,
                    TextVerticalAnchor.MIDDLE to Icons.Rounded.VerticalAlignCenter,
                    TextVerticalAnchor.BOTTOM to Icons.Rounded.VerticalAlignBottom,
                  ).forEach { (anchor, icon) ->
                    val sel = primary.verticalAnchor == anchor
                    Surface(
                      onClick = { onUpdateText { it.copy(verticalAnchor = anchor) } },
                      shape = RoundedCornerShape(10.dp),
                      color = if (sel) IndigoTint else palette.drawerCard,
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .size(44.dp)
                          .border(
                            width = if (sel) 1.5.dp else 1.dp,
                            color = if (sel) ElectricIndigo else palette.homeCardBorder,
                            shape = RoundedCornerShape(10.dp),
                          )
                          .testTag("anchor_${anchor.name.lowercase()}"),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = anchor.label, tint = if (sel) IndigoDeep else palette.textPrimary, modifier = Modifier.size(18.dp))
                      }
                    }
                  }
                }
              }

              // Text position (A2 Normal, A² Superscript, A₂ Subscript)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Text position", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  TextPositionMode.entries.forEach { posMode ->
                    val sel = primary.textPosition == posMode
                    Surface(
                      onClick = { onUpdateText { it.copy(textPosition = posMode) } },
                      shape = RoundedCornerShape(10.dp),
                      color = if (sel) IndigoTint else palette.drawerCard,
                      modifier =
                        Modifier.minimumInteractiveComponentSize()
                          .size(width = 48.dp, height = 44.dp)
                          .border(
                            width = if (sel) 1.5.dp else 1.dp,
                            color = if (sel) ElectricIndigo else palette.homeCardBorder,
                            shape = RoundedCornerShape(10.dp),
                          )
                          .testTag("text_position_${posMode.name.lowercase()}"),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(
                          text = posMode.label,
                          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                          color = if (sel) IndigoDeep else palette.textPrimary,
                        )
                      }
                    }
                  }
                }
              }
            }
          } else {
            PositionDimensionsForm(
              primary = primary,
              onUpdateElementPosition = onUpdateElementPosition,
            )
          }
        }

        ContextSheet.EFFECTS -> {
          if (primary is TextElement) {
            var effectTab by remember(primary.id) {
              mutableIntStateOf(
                when {
                  abs(primary.curveDegrees) >= 1f -> 1
                  primary.effect in listOf(
                    ElementEffect.NEON_LIGHTS,
                    ElementEffect.TV_STATIC,
                    ElementEffect.RETRO_70S,
                    ElementEffect.SCI_FI,
                    ElementEffect.SCREENPRINT,
                    ElementEffect.WESTERN,
                    ElementEffect.GRAFFITI,
                    ElementEffect.BUBBLE,
                    ElementEffect.PIXEL,
                  ) -> 2
                  else -> 0
                }
              )
            }
            val shadowEffects = remember {
              listOf(
                ElementEffect.NONE,
                ElementEffect.DROP_SHADOW,
                ElementEffect.GLOW,
                ElementEffect.ECHO,
                ElementEffect.OUTLINE,
                ElementEffect.BACKGROUND,
                ElementEffect.SPLICE,
                ElementEffect.HOLLOW,
                ElementEffect.NEON,
                ElementEffect.GLITCH,
              )
            }
            val advancedEffects = remember {
              listOf(
                ElementEffect.NONE,
                ElementEffect.NEON_LIGHTS,
                ElementEffect.TV_STATIC,
                ElementEffect.RETRO_70S,
                ElementEffect.SCI_FI,
                ElementEffect.SCREENPRINT,
                ElementEffect.WESTERN,
                ElementEffect.GRAFFITI,
                ElementEffect.BUBBLE,
                ElementEffect.PIXEL,
              )
            }
            Column(modifier = Modifier.fillMaxWidth()) {
              when (effectTab) {
                0 -> {
                  LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    items(shadowEffects, key = { it.name }) { effect ->
                      val sel = primary.effect == effect
                      TextEffectPreviewTile(
                        effect = effect,
                        selected = sel,
                        onClick = { onUpdateText { it.copy(effect = effect) } },
                      )
                    }
                  }
                }
                1 -> {
                  val isCurved = abs(primary.curveDegrees) >= 1f
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                      Surface(
                        onClick = { onUpdateText { it.copy(curveDegrees = 0f) } },
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isCurved) IndigoTint else palette.drawerCard,
                        modifier =
                          Modifier.width(88.dp)
                            .border(
                              width = if (!isCurved) 2.dp else 1.dp,
                              color = if (!isCurved) ElectricIndigo else palette.homeCardBorder,
                              shape = RoundedCornerShape(12.dp),
                            ),
                      ) {
                        Column(
                          modifier = Modifier.padding(10.dp),
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Text("ABCD", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                          Text("None", style = MaterialTheme.typography.labelSmall)
                        }
                      }
                      Surface(
                        onClick = {
                          onUpdateText { it.copy(curveDegrees = if (abs(it.curveDegrees) < 1f) 55f else it.curveDegrees) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCurved) IndigoTint else palette.drawerCard,
                        modifier =
                          Modifier.width(88.dp)
                            .border(
                              width = if (isCurved) 2.dp else 1.dp,
                              color = if (isCurved) ElectricIndigo else palette.homeCardBorder,
                              shape = RoundedCornerShape(12.dp),
                            ),
                      ) {
                        Column(
                          modifier = Modifier.padding(10.dp),
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                          Text("⌒", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = if (isCurved) IndigoDeep else palette.textPrimary)
                          Text("Curve", style = MaterialTheme.typography.labelSmall)
                        }
                      }
                    }
                    if (isCurved) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                      ) {
                        Text("Curve", style = MaterialTheme.typography.labelLarge)
                        Slider(
                          value = primary.curveDegrees,
                          onValueChange = { deg -> onUpdateText { it.copy(curveDegrees = deg) } },
                          valueRange = -100f..100f,
                          modifier = Modifier.weight(1f).height(28.dp),
                        )
                        Surface(
                          shape = RoundedCornerShape(8.dp),
                          color = palette.drawerCard,
                          modifier = Modifier.width(52.dp).border(1.dp, palette.homeCardBorder, RoundedCornerShape(8.dp)),
                        ) {
                          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 5.dp)) {
                            Text("${primary.curveDegrees.roundToInt()}", style = MaterialTheme.typography.labelMedium)
                          }
                        }
                      }
                    }
                  }
                }
                else -> {
                  LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    items(advancedEffects, key = { it.name }) { effect ->
                      val sel = primary.effect == effect
                      TextEffectPreviewTile(
                        effect = effect,
                        selected = sel,
                        onClick = { onUpdateText { it.copy(effect = effect) } },
                      )
                    }
                  }
                }
              }

              TabRow(selectedTabIndex = effectTab) {
                Tab(selected = effectTab == 0, onClick = { effectTab = 0 }, text = { Text("Shadows") })
                Tab(selected = effectTab == 1, onClick = { effectTab = 1 }, text = { Text("Shape") })
                Tab(selected = effectTab == 2, onClick = { effectTab = 2 }, text = { Text("Advanced") })
              }
            }
          } else if (primary is ShapeElement) {
            ShapeEffectsSheetContent(
              shape = primary,
              editingShadowEffect = editingShadowEffect,
              onEditingShadowEffectChange = { editingShadowEffect = it },
              onUpdateShape = onUpdateShape,
              onOpenEffectPrimaryColor = { onOpenSheet(ContextSheet.EFFECT_COLOR) },
              onOpenEffectSecondaryColor = { onOpenSheet(ContextSheet.EFFECT_SECONDARY_COLOR) },
            )
          } else {
            val curEffect =
              when (primary) {
                is VectorPathElement -> primary.effect
                is VectorIconElement -> primary.effect
                else -> ElementEffect.NONE
              }
            val options = remember {
              listOf(
                ElementEffect.NONE,
                ElementEffect.DROP_SHADOW,
                ElementEffect.GLOW,
                ElementEffect.ECHO,
                ElementEffect.NEON,
                ElementEffect.GLITCH,
              )
            }
            LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              items(options) { effect ->
                val sel = curEffect == effect
                Surface(
                  onClick = {
                    when (primary) {
                      is VectorPathElement -> onUpdateVectorPath { it.copy(effect = effect) }
                      is VectorIconElement -> onUpdateVectorIcon { it.copy(effect = effect) }
                      else -> Unit
                    }
                  },
                  shape = RoundedCornerShape(12.dp),
                  color = if (sel) IndigoTint else palette.drawerCard,
                  modifier = Modifier.width(76.dp).border(1.5.dp, if (sel) ElectricIndigo else Color.Transparent, RoundedCornerShape(12.dp)),
                ) {
                  Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(effect.label, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
            if (primary !is VectorPathElement && primary !is VectorIconElement) {
              Text(
                text = "Vector effects apply to shapes, paths, and icons. Open More for image enhancements.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
              )
            }
          }
        }

        ContextSheet.PATHFINDER -> {
          PathfinderPanel(
            selectedCount = uiState.selectedElements.count { !it.isLocked && VectorPathfinderEngine.supportsElement(it) },
            onApplyPathfinder = onApplyPathfinder,
          )
        }

        ContextSheet.WARP -> {
          WarpToolsPanel(
            uiState = uiState,
            primary = primary,
            onSelectTool = onSelectStudioTool,
            onSetElementStrokeWidth = onSetElementStrokeWidth,
            onApplyWidthProfilePreset = onApplyWidthProfilePreset,
            onSetLiquifyBrushSize = onSetLiquifyBrushSize,
          )
        }

        ContextSheet.REFLECT -> {
          ReflectPanel(
            onReflect = onReflect,
            onFlipInPlace = onFlipInPlace,
          )
        }

        ContextSheet.TRANSPARENCY,
        ContextSheet.BLEND -> {
          OpacityAndBlendPanel(
            opacity = primary.opacity,
            currentBlendMode = primary.blendMode,
            highlightBlendSection = sheet == ContextSheet.BLEND,
            onUpdateOpacity = onUpdateOpacity,
            onSelectBlendMode = onUpdateBlendMode,
          )
        }

        ContextSheet.LAYERS -> {
          var layerTab by remember { mutableIntStateOf(0) }
          val allElements = uiState.design?.activePage?.elements.orEmpty().asReversed()
          val displayedElements =
            remember(allElements, layerTab, primary) {
              if (layerTab == 0) {
                allElements
              } else {
                allElements.filter { el ->
                  el.id == primary.id ||
                    (el.x < primary.x + primary.width &&
                      el.x + el.width > primary.x &&
                      el.y < primary.y + primary.height &&
                      el.y + el.height > primary.y)
                }
              }
            }
          Column(modifier = Modifier.fillMaxWidth()) {
            TabRow(selectedTabIndex = layerTab) {
              Tab(selected = layerTab == 0, onClick = { layerTab = 0 }, text = { Text("All") })
              Tab(selected = layerTab == 1, onClick = { layerTab = 1 }, text = { Text("Overlapping") })
            }
            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp),
              contentPadding = PaddingValues(10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(displayedElements, key = { it.id }) { el ->
                val isSel = el.id in uiState.selectedIds
                Surface(
                  onClick = { onSelectElement(el.id) },
                  shape = RoundedCornerShape(10.dp),
                  color = if (isSel) IndigoTint else palette.drawerCard,
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      modifier = Modifier.weight(1f),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.editorSurface,
                        modifier = Modifier.size(32.dp).border(1.dp, palette.homeCardBorder, RoundedCornerShape(8.dp)),
                      ) {
                        Box(contentAlignment = Alignment.Center) {
                          when (el) {
                            is ShapeElement -> Canvas(modifier = Modifier.size(20.dp)) { drawVectorShape(el, 0.16f) }
                            is TextElement -> Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                            is VectorPathElement -> Icon(Icons.Rounded.Timeline, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                            is VectorIconElement -> Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                            is ImageElement -> Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                            is TableElement -> Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                            is DrawStrokeElement -> Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.textPrimary)
                          }
                        }
                      }
                      Text(
                        text = if (el is TextElement) el.text.ifBlank { el.name } else el.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSel) IndigoDeep else palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Row {
                      IconButton(onClick = { onMoveLayer(el.id, +1) }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up", modifier = Modifier.size(16.dp))
                      }
                      IconButton(onClick = { onMoveLayer(el.id, -1) }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Down", modifier = Modifier.size(16.dp))
                      }
                      IconButton(onClick = { onToggleElementVisibility(el.id) }, modifier = Modifier.size(30.dp)) {
                        Icon(if (el.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = "Visibility", modifier = Modifier.size(16.dp))
                      }
                      IconButton(onClick = { onToggleElementLock(el.id) }, modifier = Modifier.size(30.dp)) {
                        Icon(if (el.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen, contentDescription = "Lock", modifier = Modifier.size(16.dp))
                      }
                    }
                  }
                }
              }
            }
          }
        }

        ContextSheet.POSITION -> {
          var posTab by remember { mutableIntStateOf(0) }
          Column(modifier = Modifier.fillMaxWidth()) {
            TabRow(selectedTabIndex = posTab) {
              Tab(selected = posTab == 0, onClick = { posTab = 0 }, text = { Text("Arrange") })
              Tab(selected = posTab == 1, onClick = { posTab = 1 }, text = { Text("Align") })
              Tab(selected = posTab == 2, onClick = { posTab = 2 }, text = { Text("Advanced") })
            }
            when (posTab) {
              0 -> {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onBringForward, modifier = Modifier.weight(1f)) {
                      Icon(Icons.Rounded.ArrowUpward, null, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Forward")
                    }
                    OutlinedButton(onClick = onSendBackward, modifier = Modifier.weight(1f)) {
                      Icon(Icons.Rounded.ArrowDownward, null, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Backward")
                    }
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onBringToFront, modifier = Modifier.weight(1f)) {
                      Icon(Icons.Rounded.FlipToFront, null, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("To front")
                    }
                    OutlinedButton(onClick = onSendToBack, modifier = Modifier.weight(1f)) {
                      Icon(Icons.Rounded.FlipToBack, null, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("To back")
                    }
                  }
                }
              }
              1 -> {
                AlignToPageButtonsGrid(
                  onAlign = onAlign,
                  modifier = Modifier.fillMaxWidth().padding(10.dp),
                )
              }
              else -> {
                PositionDimensionsForm(
                  primary = primary,
                  onUpdateElementPosition = onUpdateElementPosition,
                )
              }
            }
          }
        }

        ContextSheet.NUDGE -> {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              TweakArrowButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Move left",
                stepX = -6f,
                stepY = 0f,
                onSingleTap = onNudge,
                onBeginHold = onBeginTweakHold,
                onHoldStep = onTweakHoldStep,
                onEndHold = onEndTweakHold,
                modifier = Modifier.weight(1f).testTag("tweak_arrow_left"),
              )
              TweakArrowButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Move up",
                stepX = 0f,
                stepY = -6f,
                onSingleTap = onNudge,
                onBeginHold = onBeginTweakHold,
                onHoldStep = onTweakHoldStep,
                onEndHold = onEndTweakHold,
                modifier = Modifier.weight(1f).testTag("tweak_arrow_up"),
              )
              TweakArrowButton(
                icon = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Move down",
                stepX = 0f,
                stepY = 6f,
                onSingleTap = onNudge,
                onBeginHold = onBeginTweakHold,
                onHoldStep = onTweakHoldStep,
                onEndHold = onEndTweakHold,
                modifier = Modifier.weight(1f).testTag("tweak_arrow_down"),
              )
              TweakArrowButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Move right",
                stepX = 6f,
                stepY = 0f,
                onSingleTap = onNudge,
                onBeginHold = onBeginTweakHold,
                onHoldStep = onTweakHoldStep,
                onEndHold = onEndTweakHold,
                modifier = Modifier.weight(1f).testTag("tweak_arrow_right"),
              )
            }
            Text(
              text = "Tap to nudge 6px • Hold any arrow to glide continuously",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        ContextSheet.TABLE_EDIT -> {
          val table = primary as? TableElement
          if (table != null) {
            var selectedRow by remember(table.id) { mutableIntStateOf(0) }
            var selectedCol by remember(table.id) { mutableIntStateOf(0) }
            val safeR = selectedRow.coerceIn(0, table.rows - 1)
            val safeC = selectedCol.coerceIn(0, table.columns - 1)
            var cellInput by remember(table.id, safeR, safeC) { mutableStateOf(table.cellAt(safeR, safeC)) }
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onUpdateTable { it.withResizedGrid(it.rows + 1, it.columns) } }, modifier = Modifier.weight(1f)) { Text("+Row") }
                OutlinedButton(onClick = { onUpdateTable { it.withResizedGrid(it.rows - 1, it.columns) } }, modifier = Modifier.weight(1f)) { Text("-Row") }
                OutlinedButton(onClick = { onUpdateTable { it.withResizedGrid(it.rows, it.columns + 1) } }, modifier = Modifier.weight(1f)) { Text("+Col") }
                OutlinedButton(onClick = { onUpdateTable { it.withResizedGrid(it.rows, it.columns - 1) } }, modifier = Modifier.weight(1f)) { Text("-Col") }
              }
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(table.rows * table.columns) { idx ->
                  val r = idx / table.columns
                  val c = idx % table.columns
                  val isSel = r == safeR && c == safeC
                  Surface(
                    onClick = {
                      selectedRow = r
                      selectedCol = c
                      cellInput = table.cellAt(r, c)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                  ) {
                    Text("R${r + 1}C${c + 1}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                  }
                }
              }
              OutlinedTextField(
                value = cellInput,
                onValueChange = {
                  cellInput = it
                  onUpdateTable { tbl -> tbl.withUpdatedCell(safeR, safeC, it) }
                },
                label = { Text("Cell R${safeR + 1}C${safeC + 1}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }

        ContextSheet.ENHANCE -> Unit
        ContextSheet.AI_EDIT -> Unit
        ContextSheet.TOOLS -> Unit
        ContextSheet.MORE -> Unit
      }
    }
  }
}

@Composable
private fun HorizontalToolsFlipRibbon(
  uiState: EditorUiState,
  onSelectTool: (StudioToolMode) -> Unit,
  onSetBrushColor: (String) -> Unit,
  onSetBrushWidth: (Float) -> Unit,
  onClose: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val flipAngle = remember { Animatable(62f) }
  LaunchedEffect(Unit) {
    flipAngle.animateTo(
      targetValue = 0f,
      animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
    )
  }

  val isDrawingOrColorActive =
    uiState.isDrawingMode || uiState.activeToolMode == StudioToolMode.FILL_TOOL

  val orderedTools = remember {
    listOf(
      StudioToolMode.SELECT,
      StudioToolMode.DIRECT_SELECT,
      StudioToolMode.MAGIC_WAND,
      StudioToolMode.PEN,
      StudioToolMode.CURVATURE,
      StudioToolMode.TEXT_TOOL,
      StudioToolMode.LINE_TOOL,
      StudioToolMode.SHAPE_TOOL,
      StudioToolMode.PAINT_BRUSH,
      StudioToolMode.SHAPE_BUILDER,
      StudioToolMode.GRADIENT_TOOL,
      StudioToolMode.EYEDROPPER,
      StudioToolMode.FILL_TOOL,
      StudioToolMode.PENCIL,
      StudioToolMode.ERASER,
      StudioToolMode.ROTATE_TOOL,
      StudioToolMode.RULER_TOOL,
      StudioToolMode.HAND_PAN,
    )
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 2.dp)
        .graphicsLayer {
          rotationX = flipAngle.value
          transformOrigin = TransformOrigin(0.5f, 1f)
          cameraDistance = 14f * density
        },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (isDrawingOrColorActive) {
      Surface(
        color = Color.White,
        shape = RoundedCornerShape(999.dp),
        shadowElevation = 8.dp,
        tonalElevation = 0.dp,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 520.dp)
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(999.dp)),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (!uiState.isEraserActive && uiState.activeToolMode != StudioToolMode.FILL_TOOL) {
            Text(
              text = "${uiState.brushStrokeWidthPx.roundToInt()} px",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textPrimary,
            )
            Slider(
              value = uiState.brushStrokeWidthPx,
              onValueChange = onSetBrushWidth,
              valueRange = 3f..42f,
              colors = SliderDefaults.colors(thumbColor = IndigoDeep, activeTrackColor = IndigoDeep),
              modifier = Modifier.width(116.dp).height(24.dp),
            )
          }
          if (!uiState.isEraserActive) {
            StudioSwatchHexes.take(10).forEach { hex ->
              val sel = hex.equals(uiState.brushColorHex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                      width = if (sel) 2.dp else 1.dp,
                      color = if (sel) ElectricIndigo else Color(0xFFD1D5DB),
                      shape = CircleShape,
                    )
                    .clickable { onSetBrushColor(hex) }
              )
            }
          }
        }
      }
    }

    Surface(
      color = Color.White,
      shape = RoundedCornerShape(999.dp),
      shadowElevation = 10.dp,
      tonalElevation = 0.dp,
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 640.dp)
          .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(999.dp))
          .testTag("horizontal_tools_flip_ribbon"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LazyRow(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          items(orderedTools, key = { it.name }) { tool ->
            val isSelected =
              uiState.activeToolMode == tool ||
                (tool == StudioToolMode.RULER_TOOL && uiState.showGrid)
            val labelText =
              when (tool) {
                StudioToolMode.DIRECT_SELECT -> "Direct"
                StudioToolMode.MAGIC_WAND -> "Wand"
                StudioToolMode.CURVATURE -> "Curve"
                StudioToolMode.PAINT_BRUSH -> "Brush"
                StudioToolMode.WIDTH_TOOL -> "Width"
                StudioToolMode.SHAPE_BUILDER -> "Builder"
                StudioToolMode.EYEDROPPER -> "Dropper"
                StudioToolMode.FILL_TOOL -> "Fill"
                StudioToolMode.HAND_PAN -> "Hand"
                StudioToolMode.RULER_TOOL -> "Rulers"
                else -> tool.label
              }
            Row(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(999.dp))
                  .background(if (isSelected) IndigoDeep else Color.Transparent)
                  .clickable { onSelectTool(tool) }
                  .padding(horizontal = 12.dp, vertical = 10.dp)
                  .testTag("studio_tool_${tool.name.lowercase()}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = studioToolIcon(tool),
                contentDescription = tool.label,
                tint = if (isSelected) Color.White else palette.textPrimary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = labelText,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (isSelected) Color.White else palette.textPrimary,
                maxLines = 1,
                softWrap = false,
              )
            }
          }
        }
        VerticalDivider(
          modifier = Modifier.height(22.dp),
          color = Color(0xFFE5E7EB),
        )
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("close_tools_ribbon_button"),
        ) {
          Icon(
            Icons.Rounded.Close,
            contentDescription = "Close Tools",
            tint = palette.textSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ImageEnhancerPanel(
  uiState: EditorUiState,
  primary: CanvasElement,
  onEnhanceImage: (Int, EnhancePreset) -> Unit,
  onRestorePreEnhanceImage: () -> Unit,
) {
  val activePath =
    when (primary) {
      is ImageElement -> primary.localFilePath
      is ShapeElement -> if (primary.isFrame) primary.frameImagePath else null
      else -> null
    }
  val hasEnhanced =
    (primary is ImageElement && primary.hasEnhancedImage) ||
      (primary is ShapeElement && primary.hasEnhancedFrameImage)
  val appliedScale =
    when (primary) {
      is ImageElement -> if (primary.hasEnhancedImage) primary.enhancedScale else 1
      is ShapeElement -> if (primary.hasEnhancedFrameImage) primary.frameEnhancedScale else 1
      else -> 1
    }

  val sourceDims by
    androidx.compose.runtime.produceState<Pair<Int, Int>?>(initialValue = null, activePath) {
      value =
        if (activePath.isNullOrBlank()) null
        else {
          kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
              val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
              BitmapFactory.decodeFile(activePath, opts)
              if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
            } catch (_: Exception) {
              null
            }
          }
        }
    }
  val dimensionsLabel = sourceDims?.let { "${it.first}×${it.second} px" } ?: "Ready"

  var selectedScale by remember(primary.id) {
    mutableIntStateOf(if (appliedScale > 1) appliedScale else 4)
  }
  var selectedPreset by remember(primary.id) { mutableStateOf(EnhancePreset.BALANCED) }

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text =
            if (hasEnhanced) "Current: $dimensionsLabel (${appliedScale}× Enhanced)"
            else "Original: $dimensionsLabel",
          style = MaterialTheme.typography.labelLarge,
          color = if (hasEnhanced) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "Crisp Lanczos-3 clarity · Preserves exact face & natural texture",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (hasEnhanced) {
        TextButton(
          onClick = onRestorePreEnhanceImage,
          enabled = !uiState.isEnhancingImage,
          modifier = Modifier.testTag("enhance_restore_button"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Restore")
        }
      }
    }

    // Upscale factor chips: 1x HD, 2x, 3x, 4x Ultra
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      listOf(1 to "1× HD", 2 to "2×", 3 to "3×", 4 to "4× Ultra").forEach { (factor, label) ->
        val isSel = selectedScale == factor
        Surface(
          onClick = { if (!uiState.isEnhancingImage) selectedScale = factor },
          shape = RoundedCornerShape(12.dp),
          color =
            if (isSel) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .border(
                width = if (isSel) 1.5.dp else 0.dp,
                color = if (isSel) TealPrimary else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
              )
              .testTag("enhance_scale_${factor}x"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    // Style / Sharpening preset row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EnhancePreset.entries.forEach { preset ->
        val isSel = selectedPreset == preset
        Surface(
          onClick = { if (!uiState.isEnhancingImage) selectedPreset = preset },
          shape = RoundedCornerShape(10.dp),
          color =
            if (isSel) TealPrimary.copy(alpha = 0.14f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          modifier =
            Modifier.weight(1f)
              .height(38.dp)
              .border(
                width = if (isSel) 1.dp else 0.dp,
                color = if (isSel) TealPrimary else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
              )
              .testTag("enhance_preset_${preset.name.lowercase()}"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
              text = preset.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
              ),
              color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    Button(
      onClick = { onEnhanceImage(selectedScale, selectedPreset) },
      enabled = !uiState.isEnhancingImage && !activePath.isNullOrBlank(),
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("enhance_apply_button"),
    ) {
      if (uiState.isEnhancingImage) {
        CircularProgressIndicator(
          modifier = Modifier.size(18.dp),
          strokeWidth = 2.dp,
          color = Color.White,
        )
        Spacer(Modifier.width(8.dp))
        Text("Enhancing ${selectedScale}×…")
      } else {
        Icon(Icons.Rounded.HighQuality, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Enhance Image (${selectedScale}×)")
      }
    }
  }
}

@Composable
private fun AiImageEditPanel(
  uiState: EditorUiState,
  primary: CanvasElement,
  onAiEditImage: (String, AdCreativePreset?) -> Unit,
  onRestorePreAiEditImage: () -> Unit,
  onClearError: () -> Unit,
) {
  var promptText by remember(primary.id) { mutableStateOf("") }
  var selectedPreset by remember(primary.id) { mutableStateOf(AdCreativePreset.PRODUCT_HERO) }
  val hasAiEdited =
    (primary is ImageElement && primary.hasAiEditedImage) ||
      (primary is ShapeElement && primary.hasAiEditedFrameImage)

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "Transform image with Free Fast AI (Low Traffic)",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (hasAiEdited) {
        TextButton(
          onClick = onRestorePreAiEditImage,
          enabled = !uiState.isAiImageBusy,
          modifier = Modifier.testTag("ai_edit_restore_btn"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Restore")
        }
      }
    }

    OutlinedTextField(
      value = promptText,
      onValueChange = {
        promptText = it
        if (uiState.aiImageError != null) onClearError()
      },
      label = { Text("Describe AI edit") },
      placeholder = { Text("e.g. Place on sunlit marble podium for skincare ad") },
      singleLine = true,
      enabled = !uiState.isAiImageBusy,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().testTag("ctx_ai_edit_prompt_input"),
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(AdCreativePreset.entries) { preset ->
        val sel = selectedPreset == preset
        Surface(
          onClick = { if (!uiState.isAiImageBusy) selectedPreset = preset },
          shape = RoundedCornerShape(99.dp),
          color =
            if (sel) TealPrimary.copy(alpha = 0.14f)
            else MaterialTheme.colorScheme.surfaceVariant,
          modifier =
            Modifier.border(
              width = if (sel) 1.dp else 0.dp,
              color = if (sel) TealPrimary else Color.Transparent,
              shape = RoundedCornerShape(99.dp),
            ),
        ) {
          Text(
            text = preset.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (sel) TealPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }

    if (!uiState.aiImageError.isNullOrBlank()) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth().testTag("ctx_ai_edit_error_banner"),
      ) {
        Row(
          modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = uiState.aiImageError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onClearError, modifier = Modifier.size(28.dp)) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Dismiss error",
              tint = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }

    Button(
      onClick = { onAiEditImage(promptText, selectedPreset) },
      enabled = !uiState.isAiImageBusy && promptText.isNotBlank(),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ctx_ai_edit_apply_btn"),
    ) {
      if (uiState.isAiImageBusy) {
        CircularProgressIndicator(
          modifier = Modifier.size(18.dp),
          strokeWidth = 2.dp,
          color = Color.White,
        )
        Spacer(Modifier.width(8.dp))
        Text(uiState.aiImageStatusMessage ?: "Editing (30–60s)…")
      } else {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Apply AI Image Edit")
      }
    }
  }
}

@Composable
private fun ShapeEditPanel(
  uiState: EditorUiState,
  primary: CanvasElement,
  onPickFrameImage: (String) -> Unit,
  onSelectShapeEditTool: (StudioToolMode) -> Unit,
  onUpdateGradient: (String?, String?, Float?, List<String>, Boolean) -> Unit,
  onConvertShapeToPath: () -> Unit,
  onToggleNodeSmooth: () -> Unit,
  onAddMidpoint: () -> Unit,
  onDeleteNode: () -> Unit,
  onTogglePathClosed: () -> Unit,
  onExitNodeEdit: () -> Unit,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onUpdateVectorPath: ((VectorPathElement) -> VectorPathElement) -> Unit,
  onUpdateElementPosition: (String, Float, Float, Float, Float, Float, Float) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // ALL 17 Studio Tools directly accessible inside Shape/Path Edit panel!
    LazyRow(
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.testTag("shape_edit_all_tools_row"),
    ) {
      items(StudioToolMode.entries) { tool ->
        val isSel =
          uiState.shapeEditSubTool == tool ||
            (uiState.isDirectNodeEditing && tool == StudioToolMode.DIRECT_SELECT)
        val tint = studioToolTint(tool)

        Column(
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .clickable { onSelectShapeEditTool(tool) }
              .padding(horizontal = 3.dp, vertical = 2.dp)
              .testTag("shape_edit_tool_${tool.name.lowercase()}"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (isSel) TealPrimary.copy(alpha = 0.16f)
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
                .border(
                  width = if (isSel) 1.5.dp else 0.dp,
                  color = if (isSel) TealPrimary else Color.Transparent,
                  shape = RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = studioToolIcon(tool),
              contentDescription = tool.label,
              tint = if (isSel) TealPrimary else tint,
              modifier = Modifier.size(19.dp),
            )
          }
          Text(
            text = tool.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    // Tool-specific live editor below the tool row so every tool works directly on the shape/path
    when (uiState.shapeEditSubTool) {
      StudioToolMode.GRADIENT_TOOL -> {
        val startHex =
          when (primary) {
            is ShapeElement -> primary.fillColorHex
            is VectorPathElement -> primary.fillColorHex ?: "#4F46E5"
            else -> "#4F46E5"
          }
        val endHex =
          when (primary) {
            is ShapeElement -> primary.gradientHexEnd
            is VectorPathElement -> primary.gradientHexEnd
            else -> null
          }
        val angleDeg =
          when (primary) {
            is ShapeElement -> primary.gradientAngleDeg
            is VectorPathElement -> primary.gradientAngleDeg
            else -> 45f
          }

        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Gradient (${angleDeg.roundToInt()}°)",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            if (endHex != null) {
              TextButton(
                onClick = { onUpdateGradient(startHex, null, angleDeg, emptyList(), false) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(28.dp),
              ) { Text("Clear Gradient", style = MaterialTheme.typography.labelMedium) }
            }
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StudioGradients) { grad ->
              val isSel =
                startHex.equals(grad.startHex, true) && endHex.equals(grad.endHex, true)
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.linearGradient(
                        listOf(parseHexColor(grad.startHex), parseHexColor(grad.endHex))
                      )
                    )
                    .border(
                      width = if (isSel) 2.5.dp else 1.dp,
                      color = if (isSel) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
                      shape = CircleShape,
                    )
                    .clickable {
                      onUpdateGradient(
                        grad.startHex,
                        grad.endHex,
                        angleDeg,
                        listOf(grad.startHex, grad.endHex),
                        false,
                      )
                    }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("Start", style = MaterialTheme.typography.labelSmall)
            LazyRow(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(StudioSwatchHexes.take(8)) { hex ->
                val isSel = startHex.equals(hex, true)
                Box(
                  modifier =
                    Modifier.size(22.dp)
                      .clip(CircleShape)
                      .background(parseHexColor(hex))
                      .border(if (isSel) 2.dp else 1.dp, if (isSel) TealPrimary else MaterialTheme.colorScheme.outline, CircleShape)
                      .clickable {
                        val nextEnd = endHex ?: "#FB7185"
                        onUpdateGradient(hex, nextEnd, angleDeg, listOf(hex, nextEnd), false)
                      }
                )
              }
            }
            Text("End", style = MaterialTheme.typography.labelSmall)
            LazyRow(
              modifier = Modifier.weight(1f),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(StudioSwatchHexes.drop(2).take(8)) { hex ->
                val isSel = endHex.equals(hex, true)
                Box(
                  modifier =
                    Modifier.size(22.dp)
                      .clip(CircleShape)
                      .background(parseHexColor(hex))
                      .border(if (isSel) 2.dp else 1.dp, if (isSel) TealPrimary else MaterialTheme.colorScheme.outline, CircleShape)
                      .clickable {
                        onUpdateGradient(startHex, hex, angleDeg, listOf(startHex, hex), false)
                      }
                )
              }
            }
          }

          Slider(
            value = angleDeg,
            onValueChange = { deg ->
              val nextEnd = endHex ?: "#FB7185"
              onUpdateGradient(startHex, nextEnd, deg, listOf(startHex, nextEnd), false)
            },
            valueRange = 0f..360f,
            modifier = Modifier.height(26.dp),
          )
        }
      }

      StudioToolMode.DIRECT_SELECT,
      StudioToolMode.PEN,
      StudioToolMode.CURVATURE -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (primary is ShapeElement) {
            Text(
              text = "Drag anchor points & Bezier curves directly on the artboard",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onConvertShapeToPath, modifier = Modifier.fillMaxWidth()) {
              Icon(Icons.Rounded.Timeline, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text("Edit Shape Anchor Points")
            }
          } else if (primary is VectorPathElement) {
            val selIdx = uiState.selectedVectorNodeIndex ?: 0
            val selNode = primary.nodes.getOrNull(selIdx)
            Text(
              text = "Node ${selIdx + 1}/${primary.nodes.size} (${if (selNode?.isSmooth == true) "Smooth Curve" else "Corner"}) • Drag points/handles on canvas",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(onClick = onToggleNodeSmooth) {
                Text(if (selNode?.isSmooth == true) "Corner" else "Smooth")
              }
              OutlinedButton(onClick = onAddMidpoint) { Text("+ Point") }
              OutlinedButton(onClick = onDeleteNode, enabled = primary.nodes.size > 2) { Text("- Point") }
              OutlinedButton(onClick = onTogglePathClosed, enabled = primary.nodes.size >= 3) {
                Text(if (primary.isClosed) "Open Path" else "Close Path")
              }
              Button(onClick = onExitNodeEdit) { Text("Done Pts") }
            }
          }
        }
      }

      StudioToolMode.ROTATE_TOOL -> {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Rotation: ${primary.rotationDeg.roundToInt()}°", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = {
                  onUpdateElementPosition(
                    primary.id,
                    primary.x,
                    primary.y,
                    primary.width,
                    primary.height,
                    (primary.rotationDeg + 15f) % 360f,
                    primary.opacity,
                  )
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
              ) { Text("+15°") }
              OutlinedButton(
                onClick = {
                  onUpdateElementPosition(
                    primary.id,
                    primary.x,
                    primary.y,
                    primary.width,
                    primary.height,
                    0f,
                    primary.opacity,
                  )
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
              ) { Text("0°") }
            }
          }
          Slider(
            value = primary.rotationDeg,
            onValueChange = { deg ->
              onUpdateElementPosition(
                primary.id,
                primary.x,
                primary.y,
                primary.width,
                primary.height,
                deg % 360f,
                primary.opacity,
              )
            },
            valueRange = 0f..360f,
            modifier = Modifier.height(26.dp),
          )
        }
      }

      StudioToolMode.FILL_TOOL -> {
        val currentHex =
          when (primary) {
            is ShapeElement -> primary.fillColorHex
            is VectorPathElement -> primary.fillColorHex ?: "#4F46E5"
            else -> "#4F46E5"
          }
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("Quick Fill Color", style = MaterialTheme.typography.labelLarge)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StudioSwatchHexes) { hex ->
              val sel = hex.equals(currentHex, true)
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(if (sel) 2.5.dp else 1.dp, if (sel) TealPrimary else MaterialTheme.colorScheme.outline, CircleShape)
                    .clickable {
                      when (primary) {
                        is ShapeElement -> onUpdateShape { it.copy(fillColorHex = hex, gradientHexEnd = null) }
                        is VectorPathElement -> onUpdateVectorPath { it.copy(isClosed = true, fillColorHex = hex, gradientHexEnd = null) }
                        else -> Unit
                      }
                    }
              )
            }
          }
        }
      }

      else -> {
        if (primary is ShapeElement) {
          var labelInput by remember(primary.id) { mutableStateOf(primary.labelText) }
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = labelInput,
              onValueChange = {
                labelInput = it
                onUpdateShape { s -> s.copy(labelText = it) }
              },
              label = { Text("Text inside shape") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (!primary.isFrame) {
                OutlinedButton(
                  onClick = onConvertShapeToPath,
                  modifier = Modifier.weight(1f),
                ) { Text("Edit Anchor Points") }
              } else {
                OutlinedButton(
                  onClick = { onPickFrameImage(primary.id) },
                  modifier = Modifier.weight(1f),
                ) { Text("Choose Photo for Frame") }
              }
            }
          }
        } else if (primary is VectorPathElement) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = { onSelectShapeEditTool(StudioToolMode.DIRECT_SELECT) },
              modifier = Modifier.weight(1f),
            ) { Text("Edit Points") }
            OutlinedButton(
              onClick = { onSelectShapeEditTool(StudioToolMode.GRADIENT_TOOL) },
              modifier = Modifier.weight(1f),
            ) { Text("Gradient") }
          }
        }
      }
    }
  }
}

private fun applySolidColor(
  primary: CanvasElement,
  hex: String,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onUpdateVectorPath: ((VectorPathElement) -> VectorPathElement) -> Unit,
  onUpdateVectorIcon: ((VectorIconElement) -> VectorIconElement) -> Unit,
  onUpdateImage: ((ImageElement) -> ImageElement) -> Unit,
  onUpdateDraw: ((DrawStrokeElement) -> DrawStrokeElement) -> Unit,
  onUpdateTable: ((TableElement) -> TableElement) -> Unit,
) {
  when (primary) {
    is TextElement ->
      onUpdateText {
        it.copy(
          colorHex = hex,
          gradientHexEnd = null,
          gradientStopsHex = emptyList(),
          isRadialGradient = false,
        )
      }
    is ShapeElement ->
      onUpdateShape {
        it.copy(
          fillColorHex = hex,
          gradientHexEnd = null,
          gradientStopsHex = emptyList(),
          isRadialGradient = false,
        )
      }
    is VectorPathElement ->
      onUpdateVectorPath {
        if (it.isClosed) {
          it.copy(
            fillColorHex = hex,
            gradientHexEnd = null,
            gradientStopsHex = emptyList(),
            isRadialGradient = false,
          )
        } else {
          it.copy(strokeColorHex = hex)
        }
      }
    is VectorIconElement ->
      onUpdateVectorIcon {
        it.copy(
          fillColorHex = hex,
          gradientHexEnd = null,
          gradientStopsHex = emptyList(),
          isRadialGradient = false,
        )
      }
    is ImageElement ->
      onUpdateImage {
        it.copy(
          borderColorHex = hex,
          borderWidthDp = if (it.borderWidthDp == 0f) 4f else it.borderWidthDp,
        )
      }
    is DrawStrokeElement -> onUpdateDraw { it.copy(colorHex = hex) }
    is TableElement -> onUpdateTable { it.copy(fillColorHex = hex) }
  }
}

@Composable
private fun TweakArrowButton(
  icon: ImageVector,
  contentDescription: String,
  stepX: Float,
  stepY: Float,
  onSingleTap: (Float, Float) -> Unit,
  onBeginHold: () -> Unit,
  onHoldStep: (Float, Float) -> Unit,
  onEndHold: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isPressed by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  Surface(
    shape = RoundedCornerShape(14.dp),
    color =
      if (isPressed) TealPrimary.copy(alpha = 0.16f)
      else MaterialTheme.colorScheme.surface,
    modifier =
      modifier
        .height(48.dp)
        .border(
          width = if (isPressed) 1.5.dp else 1.dp,
          color = if (isPressed) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
          shape = RoundedCornerShape(14.dp),
        )
        .clip(RoundedCornerShape(14.dp))
        .pointerInput(stepX, stepY) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            isPressed = true
            var didHold = false
            val holdJob =
              scope.launch {
                delay(200L)
                didHold = true
                onBeginHold()
                while (isActive) {
                  onHoldStep(stepX * 0.45f, stepY * 0.45f)
                  delay(24L)
                }
              }
            waitForUpOrCancellation()
            holdJob.cancel()
            isPressed = false
            if (didHold) {
              onEndHold()
            } else {
              onSingleTap(stepX, stepY)
            }
          }
        },
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (isPressed) TealPrimary else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun PillTextButton(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  NeoEdButton(
    onClick = onClick,
    backgroundColor = if (selected) SoftAmber else SoftSurfaceBright,
    borderColor = if (selected) Color(0x40FFFFFF) else SoftHairline,
    cornerRadius = 13.dp,
    shadowHeight = if (selected) 3.dp else 2.dp,
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .height(38.dp)
        .testTag(testTag),
  ) {
    Text(
      text = label,
      fontFamily = NeoEdSpaceGrotesk,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = SoftInk,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 11.dp),
    )
  }
}

@Composable
private fun SelectionVectorToolButtons(
  uiState: EditorUiState,
  primary: CanvasElement?,
  sheet: ContextSheet?,
  onOpenSheet: (ContextSheet?) -> Unit,
  onSelectShapeEditTool: (StudioToolMode) -> Unit,
  onSelectStudioTool: (StudioToolMode) -> Unit,
) {
  val canWarp = primary is VectorPathElement || (primary is ShapeElement && !primary.isFrame)
  if (canWarp) {
    val warpLabel =
      if (uiState.activeToolMode.isWarpFamilyTool) {
        when (uiState.activeToolMode) {
          StudioToolMode.WIDTH_TOOL -> "Width"
          StudioToolMode.TWIRL_TOOL -> "Twirl"
          StudioToolMode.PUCKER_TOOL -> "Pucker"
          StudioToolMode.BLOAT_TOOL -> "Bloat"
          StudioToolMode.SCALLOP_TOOL -> "Scallop"
          StudioToolMode.CRYSTALLIZE_TOOL -> "Crystal"
          StudioToolMode.WRINKLE_TOOL -> "Wrinkle"
          else -> "Warp"
        }
      } else {
        "Warp"
      }
    PillToolIconTextButton(
      mode = if (uiState.activeToolMode.isWarpFamilyTool) uiState.activeToolMode else StudioToolMode.WARP_TOOL,
      label = warpLabel,
      selected = sheet == ContextSheet.WARP || uiState.activeToolMode.isWarpFamilyTool,
      testTag = "ctx_tool_warp",
      onClick = { onOpenSheet(ContextSheet.WARP) },
    )
  }
  PillToolIconTextButton(
    mode = StudioToolMode.DIRECT_SELECT,
    label = "Direct",
    selected = uiState.isDirectNodeEditing || uiState.activeToolMode == StudioToolMode.DIRECT_SELECT,
    testTag = "ctx_tool_direct",
    onClick = { onSelectShapeEditTool(StudioToolMode.DIRECT_SELECT) },
  )
  PillToolIconTextButton(
    mode = StudioToolMode.MAGIC_WAND,
    label = "Wand",
    selected = uiState.activeToolMode == StudioToolMode.MAGIC_WAND,
    testTag = "ctx_tool_wand",
    onClick = { onSelectStudioTool(StudioToolMode.MAGIC_WAND) },
  )
  PillToolIconTextButton(
    mode = StudioToolMode.CURVATURE,
    label = "Curve",
    selected = uiState.activeToolMode == StudioToolMode.CURVATURE || uiState.shapeEditSubTool == StudioToolMode.CURVATURE,
    testTag = "ctx_tool_curve",
    onClick = { onSelectShapeEditTool(StudioToolMode.CURVATURE) },
  )
  PillToolIconTextButton(
    mode = StudioToolMode.SHAPE_BUILDER,
    label = "Builder",
    selected = uiState.activeToolMode == StudioToolMode.SHAPE_BUILDER || sheet == ContextSheet.PATHFINDER,
    testTag = "ctx_tool_builder",
    onClick = { onSelectStudioTool(StudioToolMode.SHAPE_BUILDER) },
  )
  PillToolIconTextButton(
    mode = StudioToolMode.GRADIENT_TOOL,
    label = "Gradient",
    selected = uiState.activeToolMode == StudioToolMode.GRADIENT_TOOL || uiState.shapeEditSubTool == StudioToolMode.GRADIENT_TOOL,
    testTag = "ctx_tool_gradient",
    onClick = { onSelectStudioTool(StudioToolMode.GRADIENT_TOOL) },
  )
  PillToolIconTextButton(
    mode = StudioToolMode.EYEDROPPER,
    label = "Dropper",
    selected = uiState.activeToolMode == StudioToolMode.EYEDROPPER,
    testTag = "ctx_tool_dropper",
    onClick = { onSelectStudioTool(StudioToolMode.EYEDROPPER) },
  )
  PillToolIconTextButton(
    mode = StudioToolMode.ROTATE_TOOL,
    label = "Rotate",
    selected = false,
    testTag = "ctx_tool_rotate",
    onClick = { onSelectShapeEditTool(StudioToolMode.ROTATE_TOOL) },
  )
}

@Composable
private fun PillToolIconTextButton(
  mode: StudioToolMode,
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val fg = SoftInk
  NeoEdButton(
    onClick = onClick,
    backgroundColor = if (selected) SoftAmber else SoftSurfaceBright,
    borderColor = if (selected) Color(0x40FFFFFF) else SoftHairline,
    cornerRadius = 13.dp,
    shadowHeight = if (selected) 3.dp else 2.dp,
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .height(38.dp)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      TrayToolSvgIcon(mode = mode, color = fg, filled = selected)
      Text(
        text = label,
        fontFamily = NeoEdSpaceGrotesk,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = fg,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun PillIconButton(
  contentDescription: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  iconContent: @Composable (Color) -> Unit,
) {
  NeoEdButton(
    onClick = onClick,
    backgroundColor = if (selected) SoftAmber else SoftSurfaceBright,
    borderColor = if (selected) Color(0x40FFFFFF) else SoftHairline,
    cornerRadius = 13.dp,
    shadowHeight = if (selected) 3.dp else 2.dp,
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .size(width = 40.dp, height = 38.dp)
        .semantics { this.contentDescription = contentDescription }
        .testTag(testTag),
  ) {
    iconContent(SoftInk)
  }
}

@Composable
private fun PillColorSwatchIconButton(
  hex: String,
  gradientStopsHex: List<String> = emptyList(),
  contentDescription: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  NeoEdButton(
    onClick = onClick,
    backgroundColor = if (selected) SoftAmber else SoftSurfaceBright,
    borderColor = if (selected) Color(0x40FFFFFF) else SoftHairline,
    cornerRadius = 13.dp,
    shadowHeight = if (selected) 3.dp else 2.dp,
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .size(width = 40.dp, height = 38.dp)
        .semantics { this.contentDescription = contentDescription }
        .testTag(testTag),
  ) {
    val swatchMod =
      if (gradientStopsHex.size >= 2) {
        Modifier.size(20.dp)
          .clip(CircleShape)
          .background(Brush.linearGradient(gradientStopsHex.map { parseHexColor(it) }))
          .border(1.5.dp, SoftInk.copy(alpha = 0.65f), CircleShape)
      } else {
        Modifier.size(20.dp)
          .clip(CircleShape)
          .background(parseHexColor(hex))
          .border(1.5.dp, SoftInk.copy(alpha = 0.65f), CircleShape)
      }
    Box(modifier = swatchMod)
  }
}

@Composable
private fun PillStyleLinesIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawLine(
      color = tint,
      start = Offset(w * 0.14f, h * 0.24f),
      end = Offset(w * 0.86f, h * 0.24f),
      strokeWidth = 1.3.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(w * 0.14f, h * 0.50f),
      end = Offset(w * 0.86f, h * 0.50f),
      strokeWidth = 2.4.dp.toPx(),
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(w * 0.14f, h * 0.77f),
      end = Offset(w * 0.86f, h * 0.77f),
      strokeWidth = 3.8.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun PillCornerRadiusIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val path =
      Path().apply {
        moveTo(w * 0.24f, h * 0.76f)
        lineTo(w * 0.24f, h * 0.48f)
        quadraticTo(w * 0.24f, h * 0.24f, w * 0.48f, h * 0.24f)
        lineTo(w * 0.76f, h * 0.24f)
      }
    drawPath(
      path = path,
      color = tint,
      style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round),
    )
    val dotR = 2.2.dp.toPx()
    drawCircle(tint, radius = dotR, center = Offset(w * 0.24f, h * 0.76f))
    drawCircle(tint, radius = dotR, center = Offset(w * 0.76f, h * 0.24f))
  }
}

@Composable
private fun PillTransparencyCheckerIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cols = 4
    val rows = 4
    val pad = size.minDimension * 0.10f
    val cell = (size.minDimension - pad * 2f) / cols
    val colAlphas = floatArrayOf(0.92f, 0.66f, 0.40f, 0.18f)
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        if ((r + c) % 2 == 0) {
          drawRect(
            color = tint.copy(alpha = colAlphas[c]),
            topLeft = Offset(pad + c * cell, pad + r * cell),
            size = Size(cell, cell),
          )
        }
      }
    }
  }
}

@Composable
private fun StripActionItem(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  StripCustomIconActionItem(
    label = label,
    selected = selected,
    onClick = onClick,
  ) { tint ->
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
private fun StripCustomIconActionItem(
  label: String,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
  iconContent: @Composable (Color) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val accentColor = if (palette.isDark) ElectricIndigo else IndigoDeep
  val textTint = if (selected) accentColor else palette.textPrimary
  Row(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .height(36.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(if (selected) IndigoTint else palette.editorSurface)
        .border(
          width = 1.dp,
          color = if (selected) ElectricIndigo else palette.homeCardBorder,
          shape = RoundedCornerShape(999.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    iconContent(if (selected) accentColor else palette.textSecondary)
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      ),
      color = textTint,
      maxLines = 1,
    )
  }
}

@Composable
internal fun BlendModeDockIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val r = size.minDimension * 0.30f
    val cy = size.height * 0.5f
    val stroke = Stroke(width = size.minDimension * 0.10f)
    drawCircle(
      color = tint,
      radius = r,
      center = Offset(size.width * 0.38f, cy),
      style = stroke,
    )
    drawCircle(
      color = tint.copy(alpha = 0.35f),
      radius = r,
      center = Offset(size.width * 0.62f, cy),
    )
    drawCircle(
      color = tint,
      radius = r,
      center = Offset(size.width * 0.62f, cy),
      style = stroke,
    )
  }
}

@Composable
private fun OpacityAndBlendPanel(
  opacity: Float,
  currentBlendMode: ElementBlendMode,
  highlightBlendSection: Boolean,
  onUpdateOpacity: (Float) -> Unit,
  onSelectBlendMode: (ElementBlendMode) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val groups =
    remember {
      listOf("All", "Darken", "Lighten", "Contrast", "Inversion", "Color")
    }
  var selectedGroup by remember(highlightBlendSection) { mutableStateOf("All") }
  val filteredModes =
    remember(selectedGroup) {
      if (selectedGroup == "All") ElementBlendMode.entries
      else ElementBlendMode.entries.filter { it.group == selectedGroup || it == ElementBlendMode.NORMAL }
    }

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "Transparency",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      )
      if (currentBlendMode != ElementBlendMode.NORMAL) {
        Surface(
          onClick = { onSelectBlendMode(ElementBlendMode.NORMAL) },
          shape = RoundedCornerShape(99.dp),
          color = IndigoTint,
          modifier = Modifier.testTag("blend_reset_button"),
        ) {
          Text(
            text = "${currentBlendMode.label} ×",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = IndigoDeep,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Slider(
        value = opacity,
        onValueChange = onUpdateOpacity,
        valueRange = 0.05f..1f,
        modifier = Modifier.weight(1f).height(26.dp),
      )
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.drawerCard,
        modifier = Modifier.border(1.dp, palette.homeCardBorder, RoundedCornerShape(10.dp)),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { onUpdateOpacity((opacity - 0.05f).coerceAtLeast(0.05f)) },
            modifier = Modifier.minimumInteractiveComponentSize().size(48.dp),
          ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease transparency", modifier = Modifier.size(16.dp))
          }
          Text(
            text = "${(opacity * 100).roundToInt()}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          IconButton(
            onClick = { onUpdateOpacity((opacity + 0.05f).coerceAtMost(1f)) },
            modifier = Modifier.minimumInteractiveComponentSize().size(48.dp),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase transparency", modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    Text(
      text = "Photoshop Blend Modes",
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      items(groups) { group ->
        val sel = selectedGroup == group
        Surface(
          onClick = { selectedGroup = group },
          shape = RoundedCornerShape(99.dp),
          color = if (sel) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = group,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.testTag("blend_modes_row"),
    ) {
      items(filteredModes, key = { it.name }) { mode ->
        val sel = currentBlendMode == mode
        val baseC = Color(0xFF3B82F6)
        val topC = Color(0xFFF59E0B)
        val isCustom = PhotoshopBlendEngine.isCustomPhotoshopMode(mode)
        val overlapC =
          remember(mode) {
            if (isCustom) {
              Color(
                red = PhotoshopBlendEngine.blendChannel(baseC.red, topC.red, mode),
                green = PhotoshopBlendEngine.blendChannel(baseC.green, topC.green, mode),
                blue = PhotoshopBlendEngine.blendChannel(baseC.blue, topC.blue, mode),
              )
            } else {
              topC
            }
          }
        Surface(
          onClick = { onSelectBlendMode(mode) },
          shape = RoundedCornerShape(12.dp),
          color =
            if (sel) TealPrimary.copy(alpha = 0.16f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          modifier =
            Modifier.height(48.dp)
              .border(
                width = if (sel) 1.5.dp else 1.dp,
                color = if (sel) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp),
              )
              .testTag("blend_mode_${mode.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Canvas(
              modifier =
                Modifier.size(22.dp)
                  .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            ) {
              val r = size.minDimension * 0.34f
              drawCircle(color = baseC, radius = r, center = Offset(size.width * 0.34f, size.height * 0.5f))
              drawCircle(
                color = if (isCustom) topC else overlapC,
                radius = r,
                center = Offset(size.width * 0.66f, size.height * 0.5f),
                blendMode = if (isCustom) ComposeBlendMode.SrcOver else mode.toComposeBlendMode(),
              )
              if (isCustom) {
                drawCircle(
                  color = overlapC,
                  radius = r * 0.52f,
                  center = Offset(size.width * 0.50f, size.height * 0.5f),
                )
              }
            }
            Text(
              text = mode.label,
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                ),
              color = if (sel) TealPrimary else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TweakArrowKeysIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val capW = w * 0.29f
    val capH = h * 0.36f
    val gapX = w * 0.045f
    val gapY = h * 0.08f
    val startX = (w - (capW * 3f + gapX * 2f)) * 0.5f
    val topY = h * 0.10f
    val bottomY = topY + capH + gapY
    val radius = CornerRadius(w * 0.08f, w * 0.08f)
    val stroke = Stroke(width = w * 0.065f, cap = StrokeCap.Round)

    val topRect = Offset(startX + capW + gapX, topY)
    val leftRect = Offset(startX, bottomY)
    val midRect = Offset(startX + capW + gapX, bottomY)
    val rightRect = Offset(startX + (capW + gapX) * 2f, bottomY)

    fun drawKeycap(origin: Offset, dir: Int) {
      drawRoundRect(
        color = tint.copy(alpha = 0.08f),
        topLeft = origin,
        size = Size(capW, capH),
        cornerRadius = radius,
      )
      drawRoundRect(
        color = tint,
        topLeft = origin,
        size = Size(capW, capH),
        cornerRadius = radius,
        style = stroke,
      )
      val cx = origin.x + capW * 0.5f
      val cy = origin.y + capH * 0.5f
      val aw = capW * 0.24f
      val ah = capH * 0.21f
      val path =
        Path().apply {
          when (dir) {
            0 -> { // Up
              moveTo(cx, cy - ah)
              lineTo(cx + aw, cy + ah * 0.75f)
              lineTo(cx - aw, cy + ah * 0.75f)
            }
            1 -> { // Left
              moveTo(cx - aw, cy)
              lineTo(cx + aw * 0.75f, cy - ah)
              lineTo(cx + aw * 0.75f, cy + ah)
            }
            2 -> { // Down
              moveTo(cx, cy + ah)
              lineTo(cx + aw, cy - ah * 0.75f)
              lineTo(cx - aw, cy - ah * 0.75f)
            }
            else -> { // Right
              moveTo(cx + aw, cy)
              lineTo(cx - aw * 0.75f, cy - ah)
              lineTo(cx - aw * 0.75f, cy + ah)
            }
          }
          close()
        }
      drawPath(path = path, color = tint)
    }

    drawKeycap(topRect, 0)
    drawKeycap(leftRect, 1)
    drawKeycap(midRect, 2)
    drawKeycap(rightRect, 3)
  }
}

@Composable
private fun AlignPageIcon(
  action: AlignmentAction,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeW = (w * 0.085f).coerceAtLeast(1.4f)
    val stroke = Stroke(width = strokeW)
    val barRadius = CornerRadius(w * 0.09f, w * 0.09f)

    when (action) {
      AlignmentAction.LEFT -> {
        drawLine(tint, Offset(w * 0.14f, h * 0.12f), Offset(w * 0.14f, h * 0.88f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.28f, h * 0.22f), Size(w * 0.58f, h * 0.22f), barRadius, style = stroke)
        drawRoundRect(tint, Offset(w * 0.28f, h * 0.56f), Size(w * 0.38f, h * 0.22f), barRadius, style = stroke)
      }
      AlignmentAction.CENTER_H -> {
        drawLine(tint, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.22f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, h * 0.56f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.92f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.22f), barRadius, style = stroke)
        drawRoundRect(tint, Offset(w * 0.27f, h * 0.56f), Size(w * 0.46f, h * 0.22f), barRadius, style = stroke)
      }
      AlignmentAction.RIGHT -> {
        drawLine(tint, Offset(w * 0.86f, h * 0.12f), Offset(w * 0.86f, h * 0.88f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.58f, h * 0.22f), barRadius, style = stroke)
        drawRoundRect(tint, Offset(w * 0.34f, h * 0.56f), Size(w * 0.38f, h * 0.22f), barRadius, style = stroke)
      }
      AlignmentAction.TOP -> {
        drawLine(tint, Offset(w * 0.12f, h * 0.14f), Offset(w * 0.88f, h * 0.14f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.28f), Size(w * 0.22f, h * 0.58f), barRadius, style = stroke)
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.28f), Size(w * 0.22f, h * 0.38f), barRadius, style = stroke)
      }
      AlignmentAction.MIDDLE_V -> {
        drawLine(tint, Offset(w * 0.08f, h * 0.50f), Offset(w * 0.22f, h * 0.50f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.44f, h * 0.50f), Offset(w * 0.56f, h * 0.50f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.92f, h * 0.50f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.14f), Size(w * 0.22f, h * 0.72f), barRadius, style = stroke)
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.27f), Size(w * 0.22f, h * 0.46f), barRadius, style = stroke)
      }
      AlignmentAction.BOTTOM -> {
        drawLine(tint, Offset(w * 0.12f, h * 0.86f), Offset(w * 0.88f, h * 0.86f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.14f), Size(w * 0.22f, h * 0.58f), barRadius, style = stroke)
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.34f), Size(w * 0.22f, h * 0.38f), barRadius, style = stroke)
      }
    }
  }
}

@Composable
private fun AlignToPageButtonsGrid(
  onAlign: (AlignmentAction) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AlignPageActionChip(
        action = AlignmentAction.LEFT,
        label = "Left",
        testTag = "align_page_left",
        onClick = { onAlign(AlignmentAction.LEFT) },
        modifier = Modifier.weight(1f),
      )
      AlignPageActionChip(
        action = AlignmentAction.CENTER_H,
        label = "Center",
        testTag = "align_page_center",
        onClick = { onAlign(AlignmentAction.CENTER_H) },
        modifier = Modifier.weight(1f),
      )
      AlignPageActionChip(
        action = AlignmentAction.RIGHT,
        label = "Right",
        testTag = "align_page_right",
        onClick = { onAlign(AlignmentAction.RIGHT) },
        modifier = Modifier.weight(1f),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      AlignPageActionChip(
        action = AlignmentAction.TOP,
        label = "Top",
        testTag = "align_page_top",
        onClick = { onAlign(AlignmentAction.TOP) },
        modifier = Modifier.weight(1f),
      )
      AlignPageActionChip(
        action = AlignmentAction.MIDDLE_V,
        label = "Middle",
        testTag = "align_page_middle",
        onClick = { onAlign(AlignmentAction.MIDDLE_V) },
        modifier = Modifier.weight(1f),
      )
      AlignPageActionChip(
        action = AlignmentAction.BOTTOM,
        label = "Bottom",
        testTag = "align_page_bottom",
        onClick = { onAlign(AlignmentAction.BOTTOM) },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun AlignPageActionChip(
  action: AlignmentAction,
  label: String,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
    modifier = modifier.heightIn(min = 48.dp).testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      AlignPageIcon(
        action = action,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun StripColorChip(
  hex: String,
  label: String,
  selected: Boolean,
  gradientStopsHex: List<String> = emptyList(),
  onClick: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val accentColor = if (palette.isDark) ElectricIndigo else IndigoDeep
  Row(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .height(36.dp)
        .clip(RoundedCornerShape(999.dp))
        .background(if (selected) IndigoTint else palette.editorSurface)
        .border(
          width = 1.dp,
          color = if (selected) ElectricIndigo else palette.homeCardBorder,
          shape = RoundedCornerShape(999.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    val dotModifier =
      if (gradientStopsHex.size >= 2) {
        Modifier.size(14.dp)
          .clip(CircleShape)
          .background(Brush.linearGradient(gradientStopsHex.map { parseHexColor(it) }))
          .border(1.dp, palette.homeCardBorder, CircleShape)
      } else {
        Modifier.size(14.dp)
          .clip(CircleShape)
          .background(parseHexColor(hex))
          .border(1.dp, palette.homeCardBorder, CircleShape)
      }
    Box(modifier = dotModifier)
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      ),
      color = if (selected) accentColor else palette.textPrimary,
      maxLines = 1,
    )
  }
}

@Composable
private fun FormatToggleChip(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (selected) TealContainerLight else MaterialTheme.colorScheme.surfaceVariant,
    modifier = Modifier.height(38.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = label, tint = if (selected) TealPrimary else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
      Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) TealPrimary else MaterialTheme.colorScheme.onSurface)
    }
  }
}

@Composable
private fun PathfinderPanel(
  selectedCount: Int,
  onApplyPathfinder: (PathfinderOp) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        if (selectedCount >= 2) "$selectedCount vector shapes ready to combine"
        else "Select 2 or more shapes/paths (use Multi-Select) to combine",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PathfinderOp.entries.forEach { op ->
        Surface(
          onClick = { onApplyPathfinder(op) },
          enabled = selectedCount >= 2,
          shape = RoundedCornerShape(14.dp),
          color =
            if (selectedCount >= 2) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier =
            Modifier.weight(1f)
              .height(74.dp)
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
              .testTag("pathfinder_${op.name.lowercase()}"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            PathfinderOpGlyph(
              op = op,
              tint = if (selectedCount >= 2) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = op.label,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PathfinderOpGlyph(
  op: PathfinderOp,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val s = size.minDimension
    val box = s * 0.56f
    val r = CornerRadius(s * 0.10f, s * 0.10f)
    val aTopLeft = Offset(s * 0.10f, s * 0.10f)
    val bTopLeft = Offset(s * 0.34f, s * 0.34f)
    val stroke = Stroke(width = (s * 0.08f).coerceAtLeast(1.4f))

    when (op) {
      PathfinderOp.UNITE -> {
        drawRoundRect(tint.copy(alpha = 0.35f), aTopLeft, Size(box, box), r)
        drawRoundRect(tint.copy(alpha = 0.35f), bTopLeft, Size(box, box), r)
        drawRoundRect(tint, aTopLeft, Size(box, box), r, style = stroke)
        drawRoundRect(tint, bTopLeft, Size(box, box), r, style = stroke)
      }
      PathfinderOp.SUBTRACT -> {
        drawRoundRect(tint, aTopLeft, Size(box, box), r)
        drawRoundRect(Color.White, bTopLeft, Size(box, box), r)
        drawRoundRect(tint, bTopLeft, Size(box, box), r, style = stroke)
      }
      PathfinderOp.INTERSECT -> {
        drawRoundRect(tint.copy(alpha = 0.14f), aTopLeft, Size(box, box), r, style = stroke)
        drawRoundRect(tint.copy(alpha = 0.14f), bTopLeft, Size(box, box), r, style = stroke)
        drawRoundRect(
          tint,
          Offset(s * 0.34f, s * 0.34f),
          Size(s * 0.32f, s * 0.32f),
          CornerRadius(s * 0.06f),
        )
      }
      PathfinderOp.EXCLUDE -> {
        drawRoundRect(tint.copy(alpha = 0.35f), aTopLeft, Size(box, box), r)
        drawRoundRect(tint.copy(alpha = 0.35f), bTopLeft, Size(box, box), r)
        drawRoundRect(Color.White, Offset(s * 0.34f, s * 0.34f), Size(s * 0.32f, s * 0.32f))
        drawRoundRect(tint, aTopLeft, Size(box, box), r, style = stroke)
        drawRoundRect(tint, bTopLeft, Size(box, box), r, style = stroke)
      }
    }
  }
}

@Composable
private fun ReflectPanel(
  onReflect: (ReflectDirection, Float) -> Unit,
  onFlipInPlace: (Boolean, Boolean) -> Unit,
) {
  var reflectOpacity by remember { mutableFloatStateOf(0.65f) }

  Column(
    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        "Mirror Reflection Copy",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(0.55f to "Fade 55%", 1.0f to "Solid 100%").forEach { (opVal, label) ->
          val sel = kotlin.math.abs(reflectOpacity - opVal) < 0.06f
          Surface(
            onClick = { reflectOpacity = opVal },
            shape = RoundedCornerShape(99.dp),
            color = if (sel) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }
    }

    Slider(
      value = reflectOpacity,
      onValueChange = { reflectOpacity = it },
      valueRange = 0.2f..1.0f,
      modifier = Modifier.height(24.dp),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      val dirs =
        listOf(
          Triple(ReflectDirection.UP, Icons.Rounded.KeyboardArrowUp, "উপরে"),
          Triple(ReflectDirection.DOWN, Icons.Rounded.KeyboardArrowDown, "নিচে"),
          Triple(ReflectDirection.LEFT, Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "বামে"),
          Triple(ReflectDirection.RIGHT, Icons.AutoMirrored.Rounded.KeyboardArrowRight, "ডানে"),
        )
      dirs.forEach { (dir, icon, bnLabel) ->
        Surface(
          onClick = { onReflect(dir, reflectOpacity) },
          shape = RoundedCornerShape(14.dp),
          color = TealContainerLight.copy(alpha = 0.4f),
          modifier =
            Modifier.weight(1f)
              .height(64.dp)
              .border(1.dp, TealPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
              .testTag("reflect_${dir.name.lowercase()}_button"),
        ) {
          Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(icon, contentDescription = dir.label, tint = TealPrimary, modifier = Modifier.size(20.dp))
            Text(dir.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            Text(bnLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = { onFlipInPlace(true, false) },
        modifier = Modifier.weight(1f).height(44.dp).testTag("flip_horizontal_button"),
      ) {
        Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Flip Horizontal", maxLines = 1)
      }
      OutlinedButton(
        onClick = { onFlipInPlace(false, true) },
        modifier = Modifier.weight(1f).height(44.dp).testTag("flip_vertical_button"),
      ) {
        Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Flip Vertical", maxLines = 1)
      }
    }
  }
}

@Composable
private fun PositionDimensionsForm(
  primary: CanvasElement,
  onUpdateElementPosition: (String, Float, Float, Float, Float, Float, Float) -> Unit,
) {
  val palette = LocalStudioPalette.current
  var wText by remember(primary.id, primary.width) { mutableStateOf(primary.width.roundToInt().toString()) }
  var hText by remember(primary.id, primary.height) { mutableStateOf(primary.height.roundToInt().toString()) }
  var xText by remember(primary.id, primary.x) { mutableStateOf(primary.x.roundToInt().toString()) }
  var yText by remember(primary.id, primary.y) { mutableStateOf(primary.y.roundToInt().toString()) }
  var rText by remember(primary.id, primary.rotationDeg) { mutableStateOf(primary.rotationDeg.roundToInt().toString()) }
  var lockRatio by remember(primary.id) { mutableStateOf(false) }
  val aspectRatio = remember(primary.id) {
    (primary.width / primary.height.coerceAtLeast(1f)).coerceAtLeast(0.05f)
  }

  Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
      OutlinedTextField(
        value = wText,
        onValueChange = { raw ->
          val clean = raw.filter { c -> c.isDigit() }
          wText = clean
          if (lockRatio) {
            clean.toFloatOrNull()?.let { wVal ->
              hText = (wVal / aspectRatio).roundToInt().coerceAtLeast(1).toString()
            }
          }
        },
        label = { Text("Width") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = hText,
        onValueChange = { raw ->
          val clean = raw.filter { c -> c.isDigit() }
          hText = clean
          if (lockRatio) {
            clean.toFloatOrNull()?.let { hVal ->
              wText = (hVal * aspectRatio).roundToInt().coerceAtLeast(1).toString()
            }
          }
        },
        label = { Text("Height") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      Surface(
        onClick = { lockRatio = !lockRatio },
        shape = RoundedCornerShape(10.dp),
        color = if (lockRatio) IndigoTint else palette.drawerCard,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(48.dp)
            .border(1.dp, if (lockRatio) ElectricIndigo else palette.homeCardBorder, RoundedCornerShape(10.dp)),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (lockRatio) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
            contentDescription = "Lock Ratio",
            tint = if (lockRatio) IndigoDeep else palette.textSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(value = xText, onValueChange = { xText = it }, label = { Text("X") }, singleLine = true, modifier = Modifier.weight(1f))
      OutlinedTextField(value = yText, onValueChange = { yText = it }, label = { Text("Y") }, singleLine = true, modifier = Modifier.weight(1f))
      OutlinedTextField(value = rText, onValueChange = { rText = it }, label = { Text("Rotate °") }, singleLine = true, modifier = Modifier.weight(1f))
    }
    Button(
      onClick = {
        onUpdateElementPosition(
          primary.id,
          xText.toFloatOrNull() ?: primary.x,
          yText.toFloatOrNull() ?: primary.y,
          wText.toFloatOrNull() ?: primary.width,
          hText.toFloatOrNull() ?: primary.height,
          (rText.toFloatOrNull() ?: primary.rotationDeg) % 360f,
          primary.opacity,
        )
      },
      modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
    ) { Text("Apply Dimensions") }
  }
}

@Composable
private fun TextEffectPreviewTile(
  effect: ElementEffect,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val previewBg =
    when (effect) {
      ElementEffect.BACKGROUND -> IndigoTint
      ElementEffect.NEON,
      ElementEffect.NEON_LIGHTS,
      ElementEffect.SCI_FI -> Color(0xFF111827)
      ElementEffect.RETRO_70S -> Color(0xFFFEF3C7)
      else -> palette.drawerCard
    }
  val previewColor =
    when (effect) {
      ElementEffect.NEON,
      ElementEffect.NEON_LIGHTS -> Color(0xFFEC4899)
      ElementEffect.GLITCH,
      ElementEffect.TV_STATIC -> Color(0xFF06B6D4)
      ElementEffect.SCI_FI -> Color(0xFF38BDF8)
      ElementEffect.RETRO_70S -> Color(0xFFF59E0B)
      ElementEffect.WESTERN -> Color(0xFF92400E)
      ElementEffect.GRAFFITI -> Color(0xFF8B5CF6)
      ElementEffect.BUBBLE -> Color(0xFF6366F1)
      ElementEffect.SCREENPRINT -> Color(0xFFE11D48)
      ElementEffect.PIXEL -> Color(0xFF10B981)
      else -> palette.textPrimary
    }
  val previewStyle =
    when (effect) {
      ElementEffect.DROP_SHADOW ->
        TextStyle(shadow = Shadow(color = Color.Black.copy(alpha = 0.45f), offset = Offset(3f, 3f), blurRadius = 4f))
      ElementEffect.GLOW,
      ElementEffect.NEON,
      ElementEffect.NEON_LIGHTS ->
        TextStyle(shadow = Shadow(color = previewColor.copy(alpha = 0.85f), offset = Offset.Zero, blurRadius = 10f))
      ElementEffect.ECHO,
      ElementEffect.SPLICE,
      ElementEffect.SCREENPRINT,
      ElementEffect.GLITCH ->
        TextStyle(shadow = Shadow(color = Color(0xFF6366F1).copy(alpha = 0.65f), offset = Offset(4f, 3f), blurRadius = 0f))
      else -> TextStyle.Default
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) IndigoTint else palette.drawerCard,
    modifier =
      Modifier.width(80.dp)
        .border(
          width = if (selected) 2.dp else 1.dp,
          color = if (selected) ElectricIndigo else palette.homeCardBorder,
          shape = RoundedCornerShape(12.dp),
        ),
  ) {
    Column(
      modifier = Modifier.padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier =
          Modifier.size(width = 56.dp, height = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(previewBg),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Ag",
          style =
            previewStyle.copy(
              fontSize = 20.sp,
              fontWeight = if (effect == ElementEffect.RETRO_70S || effect == ElementEffect.BUBBLE) FontWeight.ExtraBold else FontWeight.Bold,
              fontStyle = if (effect == ElementEffect.GRAFFITI) FontStyle.Italic else FontStyle.Normal,
              color = if (effect == ElementEffect.HOLLOW) Color.Transparent else previewColor,
            ),
        )
        if (effect == ElementEffect.HOLLOW || effect == ElementEffect.OUTLINE || effect == ElementEffect.SPLICE) {
          Text(
            text = "Ag",
            style =
              TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (effect == ElementEffect.HOLLOW) IndigoDeep else Color.White.copy(alpha = 0.45f),
              ),
          )
        }
      }
      Text(
        text = effect.label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
        color = if (selected) IndigoDeep else palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
