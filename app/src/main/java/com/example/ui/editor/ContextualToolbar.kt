package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.StudioFonts
import com.example.model.StudioToolMode
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import com.example.ui.components.drawVectorShape
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainerLight
import com.example.ui.theme.TealOnContainerLight
import com.example.ui.theme.TealPrimary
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
  onDuplicate: () -> Unit,
  onDelete: () -> Unit,
  onChangeToFrame: () -> Unit,
  onCreateComponent: () -> Unit,
  onToggleMultiSelect: () -> Unit,
  onToggleGroup: () -> Unit,
  onToggleLock: () -> Unit,
  onRemoveBackground: () -> Unit,
  onRestoreOriginalBackground: () -> Unit,
  onEnhanceImage: (Int, EnhancePreset) -> Unit,
  onRestorePreEnhanceImage: () -> Unit,
  onAiEditImage: (String, AdCreativePreset?) -> Unit = { _, _ -> },
  onRestorePreAiEditImage: () -> Unit = {},
  onClearAiImageError: () -> Unit = {},
  onApplyPathfinder: (PathfinderOp) -> Unit = {},
  onReflect: (ReflectDirection, Float) -> Unit = { _, _ -> },
  onFlipInPlace: (Boolean, Boolean) -> Unit = { _, _ -> },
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
      onRemoveBackground = onRemoveBackground,
      onRestoreOriginalBackground = onRestoreOriginalBackground,
      onOpenEnhanceSheet = { onOpenSheet(ContextSheet.ENHANCE) },
      onRestorePreEnhanceImage = onRestorePreEnhanceImage,
      onOpenAiEditSheet = { onOpenSheet(ContextSheet.AI_EDIT) },
      onRestorePreAiEditImage = onRestorePreAiEditImage,
      onOpenPathfinderSheet = { onOpenSheet(ContextSheet.PATHFINDER) },
      onOpenReflectSheet = { onOpenSheet(ContextSheet.REFLECT) },
    )
    return
  }

  // Light Studio Inspector Dock matching reference mockup (image_4589d91f):
  // Drag handle + outlined pill tabs at top, active inspector sub-panel directly below inside the same rounded-top white sheet.
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
    shadowElevation = 12.dp,
    tonalElevation = 0.dp,
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top drag handle
      Box(
        modifier =
          Modifier.padding(top = 10.dp, bottom = 6.dp)
            .width(38.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(Color(0xFFCBD5E1))
            .clickable { if (sheet != null) onOpenSheet(null) else onClearSelection() }
      )

      // Pill Tabs Row matching [ Color ] [ Stroke ] [ Layers ] [ Effects ] ...
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (allLocked) {
            StripActionItem(
              Icons.Rounded.Layers,
              "Layers",
              sheet == ContextSheet.LAYERS,
            ) { onOpenSheet(ContextSheet.LAYERS) }
          } else {
            val isImageOrFrame =
              selected.size == 1 &&
                (primary is ImageElement || (primary is ShapeElement && primary.isFrame && !primary.frameImagePath.isNullOrBlank()))

            // Primary Color / Border pill first (matching mockup!)
            when {
              selected.size == 1 && primary is ShapeElement -> {
                val shapeGradColors =
                  when {
                    primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
                    !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex, primary.gradientHexEnd)
                    else -> emptyList()
                  }
                StripColorChip(
                  hex = primary.fillColorHex,
                  gradientStopsHex = shapeGradColors,
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              selected.size == 1 && primary is VectorPathElement -> {
                val vecGradColors =
                  when {
                    primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
                    !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex ?: "#0D9488", primary.gradientHexEnd)
                    else -> emptyList()
                  }
                StripColorChip(
                  hex = primary.fillColorHex ?: primary.strokeColorHex,
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                  gradientStopsHex = vecGradColors,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              selected.size == 1 && primary is TextElement -> {
                val textGradColors =
                  when {
                    primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
                    !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.colorHex, primary.gradientHexEnd)
                    else -> emptyList()
                  }
                StripColorChip(
                  hex = primary.colorHex,
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                  gradientStopsHex = textGradColors,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              selected.size == 1 && primary is ImageElement -> {
                StripActionItem(
                  Icons.Rounded.AutoFixHigh,
                  if (uiState.isRemovingBackground) "Removing…" else "BG Remover",
                  false,
                  onRemoveBackground,
                )
                StripActionItem(
                  Icons.Rounded.HighQuality,
                  when {
                    uiState.isEnhancingImage -> "Enhancing…"
                    primary.hasEnhancedImage -> "Enhance ${primary.enhancedScale}×"
                    else -> "Enhance"
                  },
                  sheet == ContextSheet.ENHANCE,
                ) { onOpenSheet(ContextSheet.ENHANCE) }
                StripActionItem(
                  Icons.Rounded.AutoAwesome,
                  if (uiState.isAiImageBusy) "Editing…" else "AI Edit",
                  sheet == ContextSheet.AI_EDIT,
                ) { onOpenSheet(ContextSheet.AI_EDIT) }
                if (primary.hasRemovedBackground) {
                  StripActionItem(Icons.Rounded.Refresh, "Restore", false, onRestoreOriginalBackground)
                }
                StripColorChip(
                  hex = primary.borderColorHex,
                  label = "Border",
                  selected = sheet == ContextSheet.COLOR,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              selected.size == 1 && primary is TableElement -> {
                StripColorChip(
                  hex = primary.fillColorHex,
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              selected.size == 1 && primary is DrawStrokeElement -> {
                StripColorChip(
                  hex = primary.colorHex,
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              selected.size == 1 && primary is VectorIconElement -> {
                val iconGradColors =
                  when {
                    primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
                    !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex, primary.gradientHexEnd)
                    else -> emptyList()
                  }
                StripColorChip(
                  hex = primary.fillColorHex,
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                  gradientStopsHex = iconGradColors,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
              else -> {
                StripColorChip(
                  hex = "#0D9488",
                  label = "Color",
                  selected = sheet == ContextSheet.COLOR,
                ) { onOpenSheet(ContextSheet.COLOR) }
              }
            }

            // Second core tab: Stroke / Style (matches mockup)
            if (selected.size == 1 && (primary is ShapeElement || primary is VectorPathElement || primary is ImageElement || primary is TableElement || primary is DrawStrokeElement || primary is VectorIconElement)) {
              StripActionItem(
                Icons.Rounded.LineStyle,
                if (primary is DrawStrokeElement || primary is VectorPathElement || primary is VectorIconElement) "Stroke" else "Style",
                sheet == ContextSheet.STYLE,
              ) { onOpenSheet(ContextSheet.STYLE) }
            }

            // Third core tab: Layers (matches mockup)
            StripActionItem(
              Icons.Rounded.Layers,
              "Layers",
              sheet == ContextSheet.LAYERS,
            ) { onOpenSheet(ContextSheet.LAYERS) }

            // Fourth core tab: Effects (matches mockup)
            if (selected.size == 1 && (primary is ShapeElement || primary is VectorPathElement || primary is TextElement || primary is VectorIconElement)) {
              StripActionItem(
                Icons.Rounded.AutoFixHigh,
                "Effects",
                sheet == ContextSheet.EFFECTS,
              ) { onOpenSheet(ContextSheet.EFFECTS) }
            }

            // Frame photo tools if shape frame with image
            if (selected.size == 1 && primary is ShapeElement && primary.isFrame && !primary.frameImagePath.isNullOrBlank()) {
              StripActionItem(Icons.Rounded.AutoFixHigh, "BG Remover", false, onRemoveBackground)
              StripActionItem(
                Icons.Rounded.HighQuality,
                when {
                  uiState.isEnhancingImage -> "Enhancing…"
                  primary.hasEnhancedFrameImage -> "Enhance ${primary.frameEnhancedScale}×"
                  else -> "Enhance"
                },
                sheet == ContextSheet.ENHANCE,
              ) { onOpenSheet(ContextSheet.ENHANCE) }
              StripActionItem(
                Icons.Rounded.AutoAwesome,
                if (uiState.isAiImageBusy) "Editing…" else "AI Edit",
                sheet == ContextSheet.AI_EDIT,
              ) { onOpenSheet(ContextSheet.AI_EDIT) }
              if (primary.hasRemovedFrameBackground) {
                StripActionItem(Icons.Rounded.Refresh, "Restore", false, onRestoreOriginalBackground)
              }
            }

            // Text-specific quick pills
            if (selected.size == 1 && primary is TextElement) {
              StripActionItem(Icons.Rounded.Edit, "Edit", false) { onEditText(primary) }
              StripActionItem(Icons.Rounded.Title, "Font", sheet == ContextSheet.FONT) {
                onOpenSheet(ContextSheet.FONT)
              }
              StripActionItem(Icons.Rounded.TextFields, "Text styles", sheet == ContextSheet.TEXT_STYLES) {
                onOpenSheet(ContextSheet.TEXT_STYLES)
              }
              StripActionItem(Icons.Rounded.FormatSize, "Font size", sheet == ContextSheet.FONT_SIZE) {
                onOpenSheet(ContextSheet.FONT_SIZE)
              }
              StripActionItem(Icons.Rounded.FormatBold, "Format", sheet == ContextSheet.FORMAT) {
                onOpenSheet(ContextSheet.FORMAT)
              }
              StripActionItem(Icons.Rounded.Tune, "Advanced", sheet == ContextSheet.ADVANCED) {
                onOpenSheet(ContextSheet.ADVANCED)
              }
            }

            // Shape & Path & Multi & Table specific tabs
            if (selected.size == 1 && primary is ShapeElement) {
              StripActionItem(Icons.Rounded.Category, "Shape", sheet == ContextSheet.SHAPE_SWAP) {
                onOpenSheet(ContextSheet.SHAPE_SWAP)
              }
              StripActionItem(Icons.Rounded.Edit, "Edit", sheet == ContextSheet.SHAPE_EDIT) {
                onOpenSheet(ContextSheet.SHAPE_EDIT)
              }
              StripActionItem(Icons.Rounded.RoundedCorner, "Corners", sheet == ContextSheet.CORNERS) {
                onOpenSheet(ContextSheet.CORNERS)
              }
              StripActionItem(Icons.Rounded.FormatBold, "Format", sheet == ContextSheet.FORMAT) {
                onOpenSheet(ContextSheet.FORMAT)
              }
              StripActionItem(Icons.Rounded.Tune, "Advanced", sheet == ContextSheet.ADVANCED) {
                onOpenSheet(ContextSheet.ADVANCED)
              }
            } else if (selected.size == 1 && primary is VectorPathElement) {
              StripActionItem(Icons.Rounded.Edit, "Edit", sheet == ContextSheet.SHAPE_EDIT) {
                onOpenSheet(ContextSheet.SHAPE_EDIT)
              }
              StripActionItem(
                Icons.Rounded.PanToolAlt,
                if (uiState.isDirectNodeEditing) "Editing Pts" else "Points",
                uiState.isDirectNodeEditing,
              ) {
                if (uiState.isDirectNodeEditing) onExitNodeEdit()
                else onSelectShapeEditTool(StudioToolMode.DIRECT_SELECT)
              }
              StripActionItem(Icons.Rounded.Tune, "Advanced", sheet == ContextSheet.ADVANCED) {
                onOpenSheet(ContextSheet.ADVANCED)
              }
            } else if (selected.size == 1 && primary is ImageElement) {
              StripActionItem(Icons.Rounded.RoundedCorner, "Corners", sheet == ContextSheet.CORNERS) {
                onOpenSheet(ContextSheet.CORNERS)
              }
            } else if (selected.size == 1 && primary is TableElement) {
              StripActionItem(Icons.Rounded.TableChart, "Edit cells", sheet == ContextSheet.TABLE_EDIT) {
                onOpenSheet(ContextSheet.TABLE_EDIT)
              }
            } else if (selected.size > 1) {
              StripActionItem(
                Icons.Rounded.GroupWork,
                if (uiState.isGroupedSelection) "Ungroup" else "Group",
                false,
                onToggleGroup,
              )
              if (selected.count { !it.isLocked && VectorPathfinderEngine.supportsElement(it) } >= 2) {
                StripCustomIconActionItem(
                  label = "Pathfinder",
                  selected = sheet == ContextSheet.PATHFINDER,
                  modifier = Modifier.testTag("ctx_pathfinder_button"),
                  onClick = { onOpenSheet(ContextSheet.PATHFINDER) },
                ) { tint ->
                  PathfinderOpGlyph(op = PathfinderOp.UNITE, tint = tint, modifier = Modifier.size(16.dp))
                }
              }
            }

            // Blend, Opacity, Reflect, Position, TWEAK, More (Animation removed as requested)
            StripCustomIconActionItem(
              label = if (primary?.blendMode != null && primary.blendMode != ElementBlendMode.NORMAL) primary.blendMode.label else "Blend",
              selected = sheet == ContextSheet.BLEND || (primary?.blendMode != null && primary.blendMode != ElementBlendMode.NORMAL),
              onClick = { onOpenSheet(ContextSheet.BLEND) },
              modifier = Modifier.testTag("ctx_blend_button"),
            ) { tint ->
              BlendModeDockIcon(tint = tint, modifier = Modifier.size(16.dp))
            }
            StripActionItem(
              Icons.Rounded.Opacity,
              "Opacity",
              sheet == ContextSheet.TRANSPARENCY,
            ) { onOpenSheet(ContextSheet.TRANSPARENCY) }
            StripCustomIconActionItem(
              label = "Reflect",
              selected = sheet == ContextSheet.REFLECT,
              modifier = Modifier.testTag("ctx_reflect_button"),
              onClick = { onOpenSheet(ContextSheet.REFLECT) },
            ) { tint ->
              Icon(
                imageVector = Icons.Rounded.Flip,
                contentDescription = "Reflect",
                tint = tint,
                modifier = Modifier.size(20.dp),
              )
            }
            StripActionItem(
              Icons.Rounded.OpenWith,
              "Position",
              sheet == ContextSheet.POSITION,
            ) { onOpenSheet(ContextSheet.POSITION) }
            StripCustomIconActionItem(
              label = "TWEAK",
              selected = sheet == ContextSheet.NUDGE,
              onClick = { onOpenSheet(ContextSheet.NUDGE) },
              modifier = Modifier.testTag("ctx_tweak_button"),
            ) { tint ->
              TweakArrowKeysIcon(tint = tint, modifier = Modifier.size(16.dp))
            }
            StripActionItem(
              Icons.Rounded.MoreHoriz,
              "More",
              sheet == ContextSheet.MORE,
              onClick = onOpenMoreModal,
            )
            if (isImageOrFrame && uiState.isEnhancingImage) {
              Spacer(modifier = Modifier.width(4.dp))
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
          onClick = { if (sheet != null) onOpenSheet(null) else onClearSelection() },
          shape = CircleShape,
          color = Color(0xFFF1F5F9),
          modifier = Modifier.size(38.dp).testTag("ctx_done_check"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = "Done",
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      if (selected.isNotEmpty() && sheet != null && primary != null && (!allLocked || sheet == ContextSheet.LAYERS)) {
        HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE2E8F0))
        ContextualSubPanel(
          sheet = sheet,
          uiState = uiState,
          primary = primary,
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
          onEnhanceImage = onEnhanceImage,
          onRestorePreEnhanceImage = onRestorePreEnhanceImage,
          onAiEditImage = onAiEditImage,
          onRestorePreAiEditImage = onRestorePreAiEditImage,
          onClearAiImageError = onClearAiImageError,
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
  onRemoveBackground: () -> Unit,
  onRestoreOriginalBackground: () -> Unit,
  onOpenEnhanceSheet: () -> Unit,
  onRestorePreEnhanceImage: () -> Unit,
  onOpenAiEditSheet: () -> Unit = {},
  onRestorePreAiEditImage: () -> Unit = {},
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

      // Top 4 Action Buttons: Copy, Paste, Duplicate, Delete
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        MoreTopActionButton(Icons.Rounded.ContentCopy, "Copy") {
          onCopy()
          onDismiss()
        }
        MoreTopActionButton(Icons.Rounded.ContentPaste, "Paste", enabled = uiState.canPaste) {
          onPaste()
          onDismiss()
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
        val canRemoveBg =
          primary is ImageElement || (primary is ShapeElement && primary.isFrame && !primary.frameImagePath.isNullOrBlank())
        val hasRemovedBg =
          (primary is ImageElement && primary.hasRemovedBackground) ||
            (primary is ShapeElement && primary.hasRemovedFrameBackground)
        val currentEnhancedScale =
          when (primary) {
            is ImageElement -> if (primary.hasEnhancedImage) primary.enhancedScale else 1
            is ShapeElement -> if (primary.hasEnhancedFrameImage) primary.frameEnhancedScale else 1
            else -> 1
          }
        val hasEnhanced =
          (primary is ImageElement && primary.hasEnhancedImage) ||
            (primary is ShapeElement && primary.hasEnhancedFrameImage)

        val hasAiEdited =
          (primary is ImageElement && primary.hasAiEditedImage) ||
            (primary is ShapeElement && primary.hasAiEditedFrameImage)

        if (canRemoveBg) {
          item {
            MoreMenuRow(
              icon = Icons.Rounded.AutoAwesome,
              title = if (uiState.isAiImageBusy) "Applying AI Edit…" else "AI Image Edit & Ad Transform",
              subtitle = "Edit image or transform scene with text prompt",
              iconTint = TealPrimary,
              modifier = Modifier.testTag("more_ai_edit_row"),
              onClick = {
                if (!uiState.isAiImageBusy) {
                  onOpenAiEditSheet()
                }
              },
            )
            MoreMenuRow(
              icon = Icons.Rounded.AutoFixHigh,
              title = if (uiState.isRemovingBackground) "Removing background…" else "BG Remover",
              subtitle = "Separate subject from background",
              iconTint = TealPrimary,
              modifier = Modifier.testTag("more_bg_remover_row"),
              onClick = {
                if (!uiState.isRemovingBackground) {
                  onRemoveBackground()
                  onDismiss()
                }
              },
            )
            MoreMenuRow(
              icon = Icons.Rounded.HighQuality,
              title = if (uiState.isEnhancingImage) "Enhancing image…" else "Image Enhancer (up to 4×)",
              subtitle =
                if (currentEnhancedScale > 1) "Enhanced ${currentEnhancedScale}× · Tap to adjust"
                else "Upscale 1×–4× & sharpen details",
              iconTint = TealPrimary,
              modifier = Modifier.testTag("more_image_enhancer_row"),
              onClick = {
                if (!uiState.isEnhancingImage) {
                  onOpenEnhanceSheet()
                }
              },
            )
            if (hasAiEdited) {
              MoreMenuRow(
                icon = Icons.Rounded.Refresh,
                title = "Restore before AI edit",
                subtitle = "Revert AI image transformation",
                modifier = Modifier.testTag("more_restore_ai_edit_row"),
                onClick = {
                  onRestorePreAiEditImage()
                  onDismiss()
                },
              )
            }
            if (hasRemovedBg) {
              MoreMenuRow(
                icon = Icons.Rounded.Refresh,
                title = "Restore original image",
                subtitle = "Revert background removal",
                modifier = Modifier.testTag("more_restore_bg_row"),
                onClick = {
                  onRestoreOriginalBackground()
                  onDismiss()
                },
              )
            }
            if (hasEnhanced) {
              MoreMenuRow(
                icon = Icons.Rounded.Refresh,
                title = "Restore before enhance",
                subtitle = "Revert ${currentEnhancedScale}× upscaling",
                modifier = Modifier.testTag("more_restore_enhance_row"),
                onClick = {
                  onRestorePreEnhanceImage()
                  onDismiss()
                },
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          }
        }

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

  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    modifier = Modifier.fillMaxWidth().testTag("pen_curvature_draft_bar"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
    ) {
      HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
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
            tint = TealPrimary,
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              text = "${uiState.activeToolMode.label} • $count pts",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
              text =
                if (isCurvature) "Tap: smooth pt • Drag pt: curve • 2xTap: corner"
                else "Tap: corner • Drag: Bezier curve • Tap 1st pt: close",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(onClick = onUndoNode, enabled = count > 0, modifier = Modifier.size(36.dp)) {
            Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo anchor point")
          }
          OutlinedButton(
            onClick = { onFinishPath(true) },
            enabled = count >= 3,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier.height(34.dp),
          ) {
            Text("Close", style = MaterialTheme.typography.labelMedium)
          }
          Button(
            onClick = { onFinishPath(false) },
            enabled = count >= 2,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier.height(34.dp),
          ) {
            Text("Done", style = MaterialTheme.typography.labelMedium)
          }
          IconButton(onClick = onCancelPath, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Cancel path")
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Stroke:", style = MaterialTheme.typography.labelSmall)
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
                    width = if (sel) 2.5.dp else 1.dp,
                    color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
                    shape = CircleShape,
                  )
                  .clickable { onSetStrokeColor(hex) }
            )
          }
        }
        TextButton(
          onClick = {
            onSetFillColor(if (uiState.draftPathFillHex == null) "#CBD5E1" else null)
          },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
          modifier = Modifier.height(30.dp),
        ) {
          Text(
            text = if (uiState.draftPathFillHex != null) "Fill: On" else "Fill: Off",
            style = MaterialTheme.typography.labelMedium,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.width(100.dp),
        ) {
          Slider(
            value = uiState.brushStrokeWidthPx,
            onValueChange = onSetStrokeWidth,
            valueRange = 2f..32f,
            modifier = Modifier.height(24.dp),
          )
        }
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
  var showBrushSettings by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth()) {
    AnimatedVisibility(visible = showBrushSettings && !isEraserActive) {
      Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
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
            )
            IconButton(onClick = { showBrushSettings = false }, modifier = Modifier.size(32.dp)) {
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
                      color = if (selected) TealPrimary else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    )
                    .clickable { onSetColor(hex) }
              )
            }
          }
        }
      }
    }

    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp, shadowElevation = 0.dp) {
      Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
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
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            onClick = onDone,
            shape = CircleShape,
            color = TealPrimary,
            modifier = Modifier.size(40.dp).testTag("draw_done_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Check, contentDescription = "Exit drawing mode", tint = Color.White)
            }
          }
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
  onEnhanceImage: (Int, EnhancePreset) -> Unit,
  onRestorePreEnhanceImage: () -> Unit,
  onAiEditImage: (String, AdCreativePreset?) -> Unit,
  onRestorePreAiEditImage: () -> Unit,
  onClearAiImageError: () -> Unit,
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
) {
  Surface(
    color = Color.White,
    shadowElevation = 0.dp,
    tonalElevation = 0.dp,
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(
          max =
            when (sheet) {
              ContextSheet.COLOR -> 312.dp
              ContextSheet.ENHANCE -> 336.dp
              ContextSheet.AI_EDIT -> 368.dp
              ContextSheet.SHAPE_EDIT -> 292.dp
              ContextSheet.BLEND,
              ContextSheet.TRANSPARENCY,
              ContextSheet.FONT,
              ContextSheet.FORMAT,
              ContextSheet.TEXT_STYLES,
              ContextSheet.REFLECT -> 310.dp
              ContextSheet.PATHFINDER -> 260.dp
              else -> 244.dp
            }
        ),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      if (sheet != ContextSheet.COLOR) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text =
              when (sheet) {
                ContextSheet.SHAPE_SWAP -> "Shape"
                ContextSheet.SHAPE_EDIT ->
                  if (primary is VectorPathElement) "Edit Path & Tools" else "Edit Shape & Tools"
                ContextSheet.COLOR -> "Color"
                ContextSheet.STYLE -> "Style & Stroke"
                ContextSheet.CORNERS -> "Corners"
                ContextSheet.FONT -> "Fonts (বাংলা & English)"
                ContextSheet.FONT_SIZE -> "Font size"
                ContextSheet.TEXT_STYLES -> "Text styles"
                ContextSheet.FORMAT -> "Text Formatting"
                ContextSheet.ADVANCED -> "Advanced"
                ContextSheet.EFFECTS -> "Effects"
                ContextSheet.PATHFINDER -> "Pathfinder"
                ContextSheet.REFLECT -> "Reflect & Mirror"
                ContextSheet.TRANSPARENCY -> "Opacity & Blend"
                ContextSheet.BLEND -> "Blending Options"
                ContextSheet.LAYERS -> "Layers"
                ContextSheet.POSITION -> "Position"
                ContextSheet.NUDGE -> "TWEAK"
                ContextSheet.TABLE_EDIT -> "Table"
                ContextSheet.ENHANCE -> "Image Enhancer (up to 4×)"
                ContextSheet.AI_EDIT -> "AI Image Edit (Free Fast AI)"
                ContextSheet.MORE -> "More"
              },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          )
          IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.Check, contentDescription = "Apply and close", tint = TealPrimary)
          }
        }
        HorizontalDivider(color = Color(0xFFE2E8F0))
      }

      when (sheet) {
        ContextSheet.SHAPE_SWAP -> {
          val curKind = (primary as? ShapeElement)?.shapeKind
          LazyRow(
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(ShapeKind.entries) { kind ->
              val isSel = kind == curKind
              Surface(
                onClick = {
                  onUpdateShape {
                    it.copy(
                      shapeKind = kind,
                      sides = if (kind == ShapeKind.STAR && it.sides < 5) 5 else it.sides,
                    )
                  }
                },
                shape = RoundedCornerShape(14.dp),
                color =
                  if (isSel) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.width(80.dp),
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  val preview = remember(kind) { ShapeElement(shapeKind = kind, fillColorHex = "#4F46E5", cornerRadiusDp = 4f) }
                  Canvas(modifier = Modifier.size(32.dp)) { drawVectorShape(preview, 0.3f) }
                  Text(kind.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
              }
            }
          }
        }

        ContextSheet.SHAPE_EDIT -> {
          ShapeEditPanel(
            uiState = uiState,
            primary = primary,
            onPickFrameImage = onPickFrameImage,
            onSelectShapeEditTool = onSelectShapeEditTool,
            onUpdateGradient = onUpdateGradient,
            onConvertShapeToPath = onConvertShapeToPath,
            onToggleNodeSmooth = onToggleNodeSmooth,
            onAddMidpoint = onAddMidpoint,
            onDeleteNode = onDeleteNode,
            onTogglePathClosed = onTogglePathClosed,
            onExitNodeEdit = onExitNodeEdit,
            onUpdateShape = onUpdateShape,
            onUpdateVectorPath = onUpdateVectorPath,
            onUpdateElementPosition = onUpdateElementPosition,
          )
        }

        ContextSheet.COLOR -> {
          ColorAndGradientSheet(
            primary = primary,
            onSelectSolidHex = { hex ->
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
            },
            onSelectGradient = { start, end, angle, stops, isRadial ->
              onUpdateGradient(start, end, angle, stops, isRadial)
            },
          )
        }

        ContextSheet.STYLE -> {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            when (primary) {
              is ShapeElement -> {
                Text("Border Weight: ${primary.strokeWidthDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.strokeWidthDp,
                  onValueChange = { w -> onUpdateShape { it.copy(strokeWidthDp = w) } },
                  valueRange = 0f..24f,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  StrokeStyle.entries.forEach { st ->
                    val sel = primary.strokeStyle == st
                    Surface(
                      onClick = {
                        onUpdateShape {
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

        ContextSheet.CORNERS -> {
          when (primary) {
            is ShapeElement -> {
              Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Corner rounding: ${primary.cornerRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.cornerRadiusDp,
                  onValueChange = { r -> onUpdateShape { it.copy(cornerRadiusDp = r) } },
                  valueRange = 0f..100f,
                )
                Text("Polygon / Star sides: ${primary.sides}", style = MaterialTheme.typography.labelLarge)
                Slider(
                  value = primary.sides.toFloat(),
                  onValueChange = { s ->
                    val count = s.roundToInt().coerceIn(3, 12)
                    onUpdateShape {
                      val nextKind = if (it.shapeKind == ShapeKind.STAR) ShapeKind.STAR else ShapeKind.POLYGON
                      it.copy(shapeKind = nextKind, sides = count)
                    }
                  },
                  valueRange = 3f..12f,
                  steps = 8,
                )
              }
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
            else -> Unit
          }
        }

        ContextSheet.FONT -> {
          val curKey = (primary as? TextElement)?.fontFamilyKey ?: "space_grotesk"
          var fontFilter by remember { mutableStateOf("All") }
          val fonts =
            remember(fontFilter) {
              when (fontFilter) {
                "বাংলা" -> StudioFonts.all.filter { it.isBangla }
                "English" -> StudioFonts.all.filter { !it.isBangla }
                else -> StudioFonts.all
              }
            }
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("All", "বাংলা", "English").forEach { tab ->
                val sel = fontFilter == tab
                Surface(
                  onClick = { fontFilter = tab },
                  shape = RoundedCornerShape(99.dp),
                  color = if (sel) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.testTag("font_filter_${if (tab == "বাংলা") "bangla" else tab.lowercase()}"),
                ) {
                  Text(
                    text = tab,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                  )
                }
              }
            }
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp)) {
              items(fonts, key = { it.key }) { opt ->
                val isSel = opt.key == curKey
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .background(if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                      .clickable { onUpdateText { it.copy(fontFamilyKey = opt.key) } }
                      .padding(horizontal = 16.dp, vertical = 10.dp)
                      .testTag("font_option_${opt.key}"),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(opt.displayName, fontFamily = opt.fontFamily, style = MaterialTheme.typography.titleMedium)
                    if (opt.isBangla) {
                      Text(
                        "অ আ ক খ • সোনার বাংলা",
                        fontFamily = opt.fontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = TealPrimary,
                      )
                    }
                  }
                  Text(
                    text = if (opt.isBangla) "ক খ গ" else "Aa Bb",
                    fontFamily = opt.fontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        ContextSheet.FONT_SIZE -> {
          val curSize = (primary as? TextElement)?.fontSizeSp ?: 48f
          Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Font size", style = MaterialTheme.typography.labelLarge)
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onUpdateText { it.copy(fontSizeSp = (it.fontSizeSp - 2f).coerceAtLeast(10f)) } }) {
                  Icon(Icons.Rounded.Remove, contentDescription = "Decrease size")
                }
                Text("${curSize.roundToInt()} pt", style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = { onUpdateText { it.copy(fontSizeSp = (it.fontSizeSp + 2f).coerceAtMost(240f)) } }) {
                  Icon(Icons.Rounded.Add, contentDescription = "Increase size")
                }
              }
            }
            Slider(value = curSize, onValueChange = { sz -> onUpdateText { it.copy(fontSizeSp = sz) } }, valueRange = 12f..180f)
          }
        }

        ContextSheet.TEXT_STYLES -> {
          val presets = remember {
            listOf(
              Triple("Title", 84f, true),
              Triple("Subtitle", 54f, true),
              Triple("Heading", 64f, true),
              Triple("Subheading", 42f, true),
              Triple("Body text", 28f, false),
              Triple("বাংলা বড় শিরোনাম (Bangla Display)", 74f, true),
              Triple("বাংলা উপশিরোনাম (Bangla Subhead)", 48f, true),
              Triple("বাংলা অনুচ্ছেদ (Bangla Body)", 32f, false),
            )
          }
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 225.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(presets) { (label, sz, bold) ->
              val isBanglaPreset = label.contains("বাংলা")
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
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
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
                  )
                  Text("${sz.roundToInt()} pt", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }

        ContextSheet.FORMAT -> {
          if (primary is TextElement) {
            Column(
              modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FormatToggleChip(Icons.Rounded.FormatBold, "Bold", primary.isBold) { onUpdateText { it.copy(isBold = !it.isBold) } }
                FormatToggleChip(Icons.Rounded.FormatItalic, "Italic", primary.isItalic) { onUpdateText { it.copy(isItalic = !it.isItalic) } }
                FormatToggleChip(Icons.Rounded.FormatUnderlined, "Underline", primary.isUnderline) { onUpdateText { it.copy(isUnderline = !it.isUnderline) } }
                FormatToggleChip(Icons.Rounded.FormatStrikethrough, "Strike", primary.isStrikethrough) { onUpdateText { it.copy(isStrikethrough = !it.isStrikethrough) } }
                FormatToggleChip(Icons.Rounded.FormatColorText, "CAPS", primary.isUppercase) { onUpdateText { it.copy(isUppercase = !it.isUppercase) } }
                FormatToggleChip(Icons.AutoMirrored.Rounded.FormatListBulleted, "Bullets", primary.isBulletList) {
                  onUpdateText { it.copy(isBulletList = !it.isBulletList, isNumberedList = false) }
                }
                FormatToggleChip(Icons.Rounded.FormatListNumbered, "1. 2.", primary.isNumberedList) {
                  onUpdateText { it.copy(isNumberedList = !it.isNumberedList, isBulletList = false) }
                }
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                  Triple(CanvasTextAlign.LEFT, Icons.AutoMirrored.Rounded.FormatAlignLeft, "Left"),
                  Triple(CanvasTextAlign.CENTER, Icons.Rounded.FormatAlignCenter, "Center"),
                  Triple(CanvasTextAlign.RIGHT, Icons.AutoMirrored.Rounded.FormatAlignRight, "Right"),
                ).forEach { (alignVal, icon, label) ->
                  val sel = primary.textAlign == alignVal
                  Surface(
                    onClick = { onUpdateText { it.copy(textAlign = alignVal) } },
                    shape = RoundedCornerShape(10.dp),
                    color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f),
                  ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                      Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }

              // Line & Letter Spacing Sliders
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    "Line height: ${String.format("%.2f×", primary.lineHeightMultiplier)}",
                    style = MaterialTheme.typography.labelMedium,
                  )
                  Slider(
                    value = primary.lineHeightMultiplier,
                    onValueChange = { lh -> onUpdateText { it.copy(lineHeightMultiplier = lh) } },
                    valueRange = 0.85f..2.2f,
                    modifier = Modifier.height(26.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    "Spacing: ${String.format("%.2f", primary.letterSpacingEm)}",
                    style = MaterialTheme.typography.labelMedium,
                  )
                  Slider(
                    value = primary.letterSpacingEm,
                    onValueChange = { ls -> onUpdateText { it.copy(letterSpacingEm = ls) } },
                    valueRange = -0.05f..0.35f,
                    modifier = Modifier.height(26.dp),
                  )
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
                      color = TealPrimary,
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
                            color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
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
                      color = TealPrimary,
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
                            color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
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
          } else if (primary is ShapeElement) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("Shape Label Size: ${primary.labelFontSizeSp.roundToInt()} pt", style = MaterialTheme.typography.labelLarge)
              Slider(
                value = primary.labelFontSizeSp,
                onValueChange = { sz -> onUpdateShape { it.copy(labelFontSizeSp = sz) } },
                valueRange = 14f..96f,
              )
            }
          }
        }

        ContextSheet.ADVANCED -> {
          var wText by remember(primary.id, primary.width) { mutableStateOf(primary.width.roundToInt().toString()) }
          var hText by remember(primary.id, primary.height) { mutableStateOf(primary.height.roundToInt().toString()) }
          var xText by remember(primary.id, primary.x) { mutableStateOf(primary.x.roundToInt().toString()) }
          var yText by remember(primary.id, primary.y) { mutableStateOf(primary.y.roundToInt().toString()) }
          var rText by remember(primary.id, primary.rotationDeg) { mutableStateOf(primary.rotationDeg.roundToInt().toString()) }
          Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(value = wText, onValueChange = { wText = it.filter { c -> c.isDigit() } }, label = { Text("W") }, singleLine = true, modifier = Modifier.weight(1f))
              OutlinedTextField(value = hText, onValueChange = { hText = it.filter { c -> c.isDigit() } }, label = { Text("H") }, singleLine = true, modifier = Modifier.weight(1f))
              OutlinedTextField(value = xText, onValueChange = { xText = it }, label = { Text("X") }, singleLine = true, modifier = Modifier.weight(1f))
              OutlinedTextField(value = yText, onValueChange = { yText = it }, label = { Text("Y") }, singleLine = true, modifier = Modifier.weight(1f))
              OutlinedTextField(value = rText, onValueChange = { rText = it }, label = { Text("Rot°") }, singleLine = true, modifier = Modifier.weight(1f))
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
              modifier = Modifier.fillMaxWidth(),
            ) { Text("Apply Dimensions") }
          }
        }

        ContextSheet.EFFECTS -> {
          val curEffect =
            when (primary) {
              is TextElement -> primary.effect
              is ShapeElement -> primary.effect
              is VectorPathElement -> primary.effect
              is VectorIconElement -> primary.effect
              else -> ElementEffect.NONE
            }
          val options =
            if (primary is TextElement) ElementEffect.entries
            else ElementEffect.entries.filter { it != ElementEffect.HOLLOW }
          LazyRow(contentPadding = PaddingValues(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(options) { effect ->
              val sel = curEffect == effect
              Surface(
                onClick = {
                  when (primary) {
                    is TextElement -> onUpdateText { it.copy(effect = effect) }
                    is ShapeElement -> onUpdateShape { it.copy(effect = effect) }
                    is VectorPathElement -> onUpdateVectorPath { it.copy(effect = effect) }
                    is VectorIconElement -> onUpdateVectorIcon { it.copy(effect = effect) }
                    else -> Unit
                  }
                },
                shape = RoundedCornerShape(12.dp),
                color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.width(76.dp).border(1.5.dp, if (sel) TealPrimary else Color.Transparent, RoundedCornerShape(12.dp)),
              ) {
                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(20.dp))
                  Text(effect.label, style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }
        }

        ContextSheet.PATHFINDER -> {
          PathfinderPanel(
            selectedCount = uiState.selectedElements.count { !it.isLocked && VectorPathfinderEngine.supportsElement(it) },
            onApplyPathfinder = onApplyPathfinder,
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
          val elements = uiState.design?.activePage?.elements.orEmpty().asReversed()
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 175.dp),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(elements, key = { it.id }) { el ->
              val isSel = el.id in uiState.selectedIds
              Surface(
                onClick = { onSelectElement(el.id) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = if (el is TextElement) el.text.ifBlank { el.name } else el.name,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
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

        ContextSheet.POSITION -> {
          var posTab by remember { mutableIntStateOf(0) }
          Column(modifier = Modifier.fillMaxWidth()) {
            TabRow(selectedTabIndex = posTab) {
              Tab(selected = posTab == 0, onClick = { posTab = 0 }, text = { Text("Arrange") })
              Tab(selected = posTab == 1, onClick = { posTab = 1 }, text = { Text("Align") })
            }
            if (posTab == 0) {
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
            } else {
              AlignToPageButtonsGrid(
                onAlign = onAlign,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
              )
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

        ContextSheet.ENHANCE -> {
          ImageEnhancerPanel(
            uiState = uiState,
            primary = primary,
            onEnhanceImage = onEnhanceImage,
            onRestorePreEnhanceImage = onRestorePreEnhanceImage,
          )
        }

        ContextSheet.AI_EDIT -> {
          AiImageEditPanel(
            uiState = uiState,
            primary = primary,
            onAiEditImage = onAiEditImage,
            onRestorePreAiEditImage = onRestorePreAiEditImage,
            onClearError = onClearAiImageError,
          )
        }

        ContextSheet.MORE -> Unit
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
  val textTint = if (selected) TealOnContainerLight else MaterialTheme.colorScheme.onSurface
  Row(
    modifier =
      modifier
        .height(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (selected) TealContainerLight.copy(alpha = 0.42f) else Color(0xFFF8FAFC))
        .border(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) TealAccent else Color(0xFFE2E8F0),
          shape = RoundedCornerShape(12.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    iconContent(if (selected) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
        text = "Opacity: ${(opacity * 100).roundToInt()}%",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      )
      if (currentBlendMode != ElementBlendMode.NORMAL) {
        Surface(
          onClick = { onSelectBlendMode(ElementBlendMode.NORMAL) },
          shape = RoundedCornerShape(99.dp),
          color = TealPrimary.copy(alpha = 0.14f),
          modifier = Modifier.testTag("blend_reset_button"),
        ) {
          Text(
            text = "${currentBlendMode.label} ×",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TealPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
    Slider(
      value = opacity,
      onValueChange = onUpdateOpacity,
      valueRange = 0.05f..1f,
      modifier = Modifier.height(26.dp),
    )

    Text(
      text = "Blend Mode",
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
          Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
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
  Row(
    modifier =
      Modifier
        .height(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (selected) TealContainerLight.copy(alpha = 0.42f) else Color(0xFFF8FAFC))
        .border(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) TealAccent else Color(0xFFE2E8F0),
          shape = RoundedCornerShape(12.dp),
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
          .border(1.dp, Color(0xFFCBD5E1), CircleShape)
      } else {
        Modifier.size(14.dp)
          .clip(CircleShape)
          .background(parseHexColor(hex))
          .border(1.dp, Color(0xFFCBD5E1), CircleShape)
      }
    Box(modifier = dotModifier)
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      ),
      color = if (selected) TealOnContainerLight else MaterialTheme.colorScheme.onSurface,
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
