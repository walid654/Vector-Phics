package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GroupWork
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupWork
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import android.graphics.Bitmap
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.Image
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.export.ArtboardExportEngine
import com.example.ui.components.PhotoshopBlendEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrushKind
import com.example.model.CanvasElement
import com.example.model.CharTransform
import com.example.model.DesignDocument
import com.example.model.ElementBlendMode
import com.example.model.GradientHelper
import com.example.model.GradientPoint
import com.example.model.GradientStop
import com.example.model.ShapeElement
import com.example.model.StudioToolMode
import com.example.model.TableElement
import com.example.model.VariableWidthHelper
import com.example.model.TextElement
import com.example.model.TextMetricsHelper
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.StudioFonts
import com.example.model.CanvasTextAlign
import com.example.model.ElementEffect
import com.example.model.TextPositionMode
import com.example.model.TextVerticalAnchor
import com.example.model.parseHexColor
import com.example.ui.components.ArtboardElementsLayer
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalStudioPalette
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ResizeHandle {
  TOP_LEFT,
  TOP_CENTER,
  TOP_RIGHT,
  MIDDLE_LEFT,
  MIDDLE_RIGHT,
  BOTTOM_LEFT,
  BOTTOM_CENTER,
  BOTTOM_RIGHT,
}

private enum class WorkspaceGestureKind {
  NONE,
  DRAW_BRUSH,
  ERASER,
  PEN_NEW_NODE,
  PEN_MOVE_EXISTING_NODE,
  ANCHOR_TAP_HANDLED,
  ANCHOR_POINT_EDIT,
  LIQUIFY_BRUSH,
  WIDTH_PROFILE_DRAG,
  DIRECT_DRAG_NODE,
  DIRECT_DRAG_HANDLE,
  RESIZE_HANDLE,
  ROTATE_KNOB,
  MOVE_KNOB,
  DRAG_ELEMENT,
  EYEDROPPER_PICK,
  GRADIENT_NEW_LINE,
  GRADIENT_DRAG_STOP,
  GRADIENT_DRAG_MIDPOINT,
  GRADIENT_LINE_TAP,
  GRADIENT_DRAG_FREE_POINT,
  GRADIENT_FREE_TAP,
  MARQUEE_SELECT,
  PAN_CANVAS,
}

@Composable
fun DesignCanvasWorkspace(
  design: DesignDocument,
  selectedIds: Set<String>,
  multiSelectMode: Boolean,
  isGroupedSelection: Boolean,
  zoomScale: Float,
  panOffset: Offset,
  showGrid: Boolean,
  snapToGuides: Boolean,
  highContrastGuides: Boolean,
  activeGuides: List<SnapGuide>,
  activeToolMode: StudioToolMode,
  activeBrush: BrushKind?,
  isEraserActive: Boolean,
  brushColorHex: String,
  brushStrokeWidthPx: Float,
  brushNibAngleDeg: Float = 0f,
  brushNibRoundnessPct: Float = 100f,
  draftPathNodes: List<DraftVectorNode>,
  selectedDraftNodeIndex: Int?,
  isDirectNodeEditing: Boolean,
  selectedVectorNodeIndex: Int?,
  onUpdateZoomAndPan: (Float, Offset) -> Unit,
  onSnapGuidesChanged: (List<SnapGuide>) -> Unit,
  onSelectElement: (String, Boolean) -> Unit,
  onSelectMultipleElements: (Set<String>) -> Unit = {},
  onSampleEyedropperColor: (String) -> Unit = {},
  onClearSelection: () -> Unit,
  onBeginGesture: () -> Unit,
  onDragSelected: (Float, Float) -> Unit,
  onUpdateElementLive: (String, (CanvasElement) -> CanvasElement) -> Unit,
  onUpdateElementsLive: (Map<String, (CanvasElement) -> CanvasElement>) -> Unit = {},
  onCommitGesture: () -> Unit,
  onCancelGesture: () -> Unit,
  onDoubleTapText: (TextElement) -> Unit,
  onDoubleTapShape: (ShapeElement) -> Unit,
  onDoubleTapTable: (TableElement) -> Unit,
  onCommitDrawStroke: (List<Offset>) -> Unit,
  onEraseAt: (Offset) -> Unit,
  onAddPenNode: (Float, Float, Boolean) -> Unit,
  onUpdatePenHandles: (Float, Float) -> Unit,
  onMoveDraftNode: (Int, Float, Float) -> Unit,
  onToggleDraftNodeSmooth: (Int) -> Unit,
  onFinishDraftPath: (Boolean) -> Unit,
  onSelectVectorNode: (Int?) -> Unit,
  onDragVectorNode: (String, Int, Float, Float) -> Unit,
  onDragVectorHandle: (String, Int, Boolean, Float, Float) -> Unit,
  onCommitVectorNodeGesture: (String) -> Unit,
  onConvertShapeToPath: (String, StudioToolMode) -> String? = { _, _ -> null },
  onInsertVectorNode: (String, Float, Float) -> Unit = { _, _, _ -> },
  onDeleteVectorNode: (String, Int) -> Unit = { _, _ -> },
  onToggleVectorNodeSmooth: (String, Int) -> Unit = { _, _ -> },
  liquifyBrushSizeDp: Float = 44f,
  liquifyBrushWidthDp: Float = 44f,
  liquifyBrushHeightDp: Float = 44f,
  liquifyBrushAngleDeg: Float = 0f,
  liquifyShowBrushSize: Boolean = true,
  onPrepareLiquifyPath: (String) -> String? = { null },
  onApplyLiquifyBrush: (String, StudioToolMode, Float, Float, Float, Float, Float) -> Unit = { _, _, _, _, _, _, _ -> },
  onPrepareWidthTool: (String) -> VectorPathElement? = { null },
  onApplyWidthToolAtPoint: (String, Float, Float) -> Float? = { _, _, _ -> null },
  selectedTouchCharIndex: Int? = null,
  onAttachTypeOnPath: (String, Boolean) -> Unit = { _, _ -> },
  onAttachAreaType: (String, Boolean) -> Unit = { _, _ -> },
  onSelectTouchChar: (Int?) -> Unit = {},
  onUpdateTouchCharLive: (String, Int, CharTransform) -> Unit = { _, _, _ -> },
  onCommitTouchCharGesture: () -> Unit = {},
  selectedGradientStopIndex: Int = 0,
  onSelectGradientStop: (Int) -> Unit = {},
  onUpdateGradientLive: (String, List<GradientStop>, List<Float>, String, List<GradientPoint>?) -> Unit = { _, _, _, _, _ -> },
  onAddGradientStopOnLine: (Float) -> Unit = {},
  onAddFreeformPointOnShape: (Float, Float) -> Unit = { _, _ -> },
  onExitGradientTool: () -> Unit = {},
  onOpenComment: () -> Unit,
  onDuplicateSelected: () -> Unit,
  onDeleteSelected: () -> Unit,
  onToggleGroup: () -> Unit,
  onToggleLock: () -> Unit,
  onToggleMultiSelect: () -> Unit = {},
  onOpenMoreSheet: () -> Unit,
  canPaste: Boolean = false,
  isQuickFlowEnabled: Boolean = true,
  onCopySelected: () -> Unit = {},
  onPasteClipboard: () -> Unit = {},
  onAlignSelected: (AlignmentAction) -> Unit = {},
  onChangeToFrame: () -> Unit = {},
  onCreateComponent: () -> Unit = {},
  onOpenLinkDialog: () -> Unit = {},
  onOpenTimingDialog: () -> Unit = {},
  onOpenAltTextDialog: () -> Unit = {},
  onToggleQuickFlow: () -> Unit = {},
  onEditSelected: () -> Unit = {},
  onAddArtboardPage: () -> Unit = {},
  onDuplicateCurrentPage: () -> Unit = {},
  onSwitchPage: (String) -> Unit = {},
  onDeletePage: (String) -> Unit = {},
  onOpenResizeArtboard: () -> Unit = {},
  editingTextElementId: String? = null,
  onInlineTextChange: (String, String) -> Unit = { _, _ -> },
  onInlineTextSelectionChange: (String?, Int, Int) -> Unit = { _, _, _ -> },
  onInlineTextDone: () -> Unit = {},
  topReserveDp: Float = 62f,
  bottomReserveDp: Float = 152f,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val studioPalette = LocalStudioPalette.current
  val gridColor =
    MaterialTheme.colorScheme.outline.copy(alpha = if (highContrastGuides) 0.45f else 0.18f)
  val rulerBg = studioPalette.editorSurface.copy(alpha = 0.92f)
  val rulerTickColor = studioPalette.textSecondary.copy(alpha = 0.55f)

  var rotatingAngleBadge by remember { mutableStateOf<Int?>(null) }
  var liveResizeBadge by remember { mutableStateOf<String?>(null) }
  var isCanvasInteracting by remember { mutableStateOf(false) }
  var marqueeStartScreen by remember { mutableStateOf<Offset?>(null) }
  var marqueeEndScreen by remember { mutableStateOf<Offset?>(null) }
  var liquifyBrushScreenPos by remember { mutableStateOf<Offset?>(null) }
  var liquifyActiveElId by remember { mutableStateOf<String?>(null) }
  var liquifyActiveArtPos by remember { mutableStateOf<Offset?>(null) }
  var widthToolGuide by remember { mutableStateOf<Triple<Offset, Offset, Offset>?>(null) } // center, leftArm, rightArm (screen px)
  val liquifyRadiusPx = with(density) { liquifyBrushSizeDp.coerceIn(16f, 140f).dp.toPx() }
  val liquifyRxPx = with(density) { liquifyBrushWidthDp.coerceIn(16f, 140f).dp.toPx() }
  val liquifyRyPx = with(density) { liquifyBrushHeightDp.coerceIn(16f, 140f).dp.toPx() }
  val latestLiquifyRadiusPx by rememberUpdatedState(liquifyRadiusPx)
  val liveStrokePoints = remember { mutableStateListOf<Offset>() }
  val canvasContext = LocalContext.current
  var eyedropperSnapshot by remember { mutableStateOf<Bitmap?>(null) }
  var eyedropperLoupePos by remember { mutableStateOf<Offset?>(null) }
  var eyedropperLoupeHex by remember { mutableStateOf<String?>(null) }
  val latestEyedropperSnapshot by rememberUpdatedState(eyedropperSnapshot)
  val latestOnSampleEyedropper by rememberUpdatedState(onSampleEyedropperColor)

  LaunchedEffect(activeToolMode, design.activePage, design.widthPx, design.heightPx) {
    if (activeToolMode == StudioToolMode.EYEDROPPER) {
      val artW = design.widthPx.coerceAtLeast(1)
      val artH = design.heightPx.coerceAtLeast(1)
      val maxDim = max(artW, artH).toFloat()
      val scaleFactor = if (maxDim > 1024f) 1024f / maxDim else 1f
      val outW = (artW * scaleFactor).roundToInt().coerceAtLeast(1)
      val outH = (artH * scaleFactor).roundToInt().coerceAtLeast(1)
      val rendered =
        withContext(Dispatchers.Default) {
          runCatching {
            ArtboardExportEngine.renderPageToBitmap(
              context = canvasContext,
              page = design.activePage,
              artboardWidth = artW,
              artboardHeight = artH,
              outputWidth = outW,
              outputHeight = outH,
              transparentBackground = false,
            )
          }.getOrNull()
        }
      val previous = eyedropperSnapshot
      eyedropperSnapshot = rendered
      if (previous != null && previous !== rendered && !previous.isRecycled) {
        previous.recycle()
      }
    } else {
      val previous = eyedropperSnapshot
      eyedropperSnapshot = null
      eyedropperLoupePos = null
      eyedropperLoupeHex = null
      if (previous != null && !previous.isRecycled) {
        previous.recycle()
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      val previous = eyedropperSnapshot
      eyedropperSnapshot = null
      if (previous != null && !previous.isRecycled) {
        previous.recycle()
      }
    }
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().background(SoftCanvasBg)
  ) {
    val viewportW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
    val viewportH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()

    val horizPadPx = with(density) { 24.dp.toPx() }
    val topSafePx = statusBarTopPx + with(density) { topReserveDp.dp.toPx() }
    val bottomSafePx = with(density) { bottomReserveDp.dp.toPx() }
    val fitW = (viewportW - horizPadPx * 2f).coerceAtLeast(48f)
    val fitH = (viewportH - topSafePx - bottomSafePx).coerceAtLeast(64f)

    val pageCount = design.pages.size.coerceAtLeast(1)
    val gridCols = if (pageCount <= 1) 1 else 2
    val gridRows = (pageCount + gridCols - 1) / gridCols
    val artboardGapXDoc =
      if (pageCount <= 1) 0f
      else (min(design.widthPx, design.heightPx) * 0.08f).coerceIn(48f, 220f)
    val artboardGapYDoc =
      if (pageCount <= 1) 0f
      else max(design.heightPx * 0.14f, min(design.widthPx, design.heightPx) * 0.10f).coerceIn(80f, 300f)
    val totalLayoutW = gridCols * design.widthPx.toFloat() + (gridCols - 1) * artboardGapXDoc
    val totalLayoutH = gridRows * design.heightPx.toFloat() + (gridRows - 1) * artboardGapYDoc
    val labelTopAllowancePx = if (pageCount > 1) with(density) { 22.dp.toPx() } else 0f

    val baseScale =
      min(
        fitW / totalLayoutW.coerceAtLeast(1f),
        (fitH - labelTopAllowancePx).coerceAtLeast(64f) / totalLayoutH.coerceAtLeast(1f),
      )
    val effectiveScale = (baseScale * zoomScale).coerceAtLeast(0.02f)
    val artboardW = design.widthPx * effectiveScale
    val artboardH = design.heightPx * effectiveScale
    val workCenterY = topSafePx + labelTopAllowancePx * 0.5f + fitH / 2f
    val gridLeft = (viewportW - totalLayoutW * effectiveScale) / 2f + panOffset.x
    val gridTop = workCenterY - (totalLayoutH * effectiveScale) / 2f + panOffset.y
    val activePageIndex =
      design.pages.indexOfFirst { it.id == design.activePage.id }.coerceAtLeast(0)
    val activeCol = activePageIndex % gridCols
    val activeRow = activePageIndex / gridCols
    val artboardLeft = gridLeft + activeCol * (design.widthPx + artboardGapXDoc) * effectiveScale
    val artboardTop = gridTop + activeRow * (design.heightPx + artboardGapYDoc) * effectiveScale
    val artboardLeftPx = artboardLeft.roundToInt()
    val artboardTopPx = artboardTop.roundToInt()

    val handleHitRadiusPx = with(density) { 24.dp.toPx() }
    val nodeHitRadiusPx = with(density) { 22.dp.toPx() }
    val knobHitRadiusPx = with(density) { 24.dp.toPx() }

    val latestDesign by rememberUpdatedState(design)
    val latestZoom by rememberUpdatedState(zoomScale)
    val latestPan by rememberUpdatedState(panOffset)
    val latestEffectiveScale by rememberUpdatedState(effectiveScale)
    val latestArtLeft by rememberUpdatedState(artboardLeft)
    val latestArtTop by rememberUpdatedState(artboardTop)
    val latestGridLeft by rememberUpdatedState(gridLeft)
    val latestGridTop by rememberUpdatedState(gridTop)
    val latestGridCols by rememberUpdatedState(gridCols)
    val latestArtGapXDoc by rememberUpdatedState(artboardGapXDoc)
    val latestArtGapYDoc by rememberUpdatedState(artboardGapYDoc)
    val latestOnSwitchPage by rememberUpdatedState(onSwitchPage)
    val latestElements by rememberUpdatedState(design.activePage.elements)
    val latestSelectedIds by rememberUpdatedState(selectedIds)
    val latestToolMode by rememberUpdatedState(activeToolMode)
    val latestBrush by rememberUpdatedState(activeBrush)
    val latestEraser by rememberUpdatedState(isEraserActive)
    val latestSnapToGuides by rememberUpdatedState(snapToGuides && isQuickFlowEnabled)
    val latestDraftNodes by rememberUpdatedState(draftPathNodes)
    val latestIsDirectNodeEditing by rememberUpdatedState(isDirectNodeEditing)
    val latestSelectedVectorNodeIdx by rememberUpdatedState(selectedVectorNodeIndex)
    val latestViewportW by rememberUpdatedState(viewportW)
    val latestViewportH by rememberUpdatedState(viewportH)
    val latestWorkCenterY by rememberUpdatedState(workCenterY)
    val latestBaseScale by rememberUpdatedState(baseScale)
    val latestSelectedGradStopIdx by rememberUpdatedState(selectedGradientStopIndex)
    val latestOnSelectGradStop by rememberUpdatedState(onSelectGradientStop)
    val latestOnUpdateGradLive by rememberUpdatedState(onUpdateGradientLive)
    val latestOnAddGradStopOnLine by rememberUpdatedState(onAddGradientStopOnLine)
    val latestOnAddFreeformPoint by rememberUpdatedState(onAddFreeformPointOnShape)
    val latestOnExitGradientTool by rememberUpdatedState(onExitGradientTool)
    val latestOnInlineTextDone by rememberUpdatedState(onInlineTextDone)

    // Press-and-hold progressive ticking matching Adobe Illustrator's Twirl / Pucker / Bloat / Scallop / Crystallize / Wrinkle
    val isHoldLiquifyTool =
      activeToolMode == StudioToolMode.TWIRL_TOOL ||
        activeToolMode == StudioToolMode.PUCKER_TOOL ||
        activeToolMode == StudioToolMode.BLOAT_TOOL ||
        activeToolMode == StudioToolMode.SCALLOP_TOOL ||
        activeToolMode == StudioToolMode.CRYSTALLIZE_TOOL ||
        activeToolMode == StudioToolMode.WRINKLE_TOOL
    LaunchedEffect(liquifyActiveElId, liquifyActiveArtPos != null, activeToolMode) {
      if (isHoldLiquifyTool && liquifyActiveElId != null) {
        delay(45L)
        while (true) {
          val elId = liquifyActiveElId ?: break
          val pos = liquifyActiveArtPos ?: break
          val curScale = latestEffectiveScale.coerceAtLeast(0.02f)
          onApplyLiquifyBrush(
            elId,
            latestToolMode,
            pos.x,
            pos.y,
            0f,
            0f,
            (latestLiquifyRadiusPx / curScale).coerceAtLeast(20f),
          )
          delay(28L)
        }
      }
    }

    fun clampPanOffset(targetScale: Float, rawPan: Offset, doc: DesignDocument): Offset {
      val eff = (latestBaseScale * targetScale).coerceAtLeast(0.02f)
      val count = doc.pages.size.coerceAtLeast(1)
      val cols = if (count <= 1) 1 else 2
      val rows = (count + cols - 1) / cols
      val gapX =
        if (count <= 1) 0f
        else (min(doc.widthPx, doc.heightPx) * 0.08f).coerceIn(48f, 220f)
      val gapY =
        if (count <= 1) 0f
        else max(doc.heightPx * 0.14f, min(doc.widthPx, doc.heightPx) * 0.10f).coerceIn(80f, 300f)
      val totalW = (cols * doc.widthPx.toFloat() + (cols - 1) * gapX) * eff
      val totalH = (rows * doc.heightPx.toFloat() + (rows - 1) * gapY) * eff
      val clampFitW = (latestViewportW - horizPadPx * 2f).coerceAtLeast(48f)
      val clampFitH = (latestViewportH - topSafePx - bottomSafePx).coerceAtLeast(64f)
      val maxPanX = totalW * 0.5f + clampFitW * 0.45f
      val maxPanY = totalH * 0.5f + clampFitH * 0.45f
      return Offset(
        x = rawPan.x.coerceIn(-maxPanX, maxPanX),
        y = rawPan.y.coerceIn(-maxPanY, maxPanY),
      )
    }

    val selectedList =
      remember(design.activePage.elements, selectedIds) {
        design.activePage.elements.filter { it.id in selectedIds }
      }
    val hasBlendModes =
      remember(design.activePage.elements) {
        design.activePage.elements.any { it.isVisible && it.blendMode != ElementBlendMode.NORMAL }
      }
    val guideDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) }
    val selectionDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 7f)) }

    // Unified Stationary Workspace Gesture Handler:
    // Every canvas interaction (pinch-zoom, 2-finger pan, Pen/Curvature points & Bezier handles,
    // Direct Select nodes & handles, all 8 resize handles, rotate knob, move knob, element drag,
    // and 1-finger artboard pan) runs in stationary workspace coordinates so moving bounds
    // NEVER cause frame-by-frame coordinate drift!
    Box(
      modifier =
        Modifier.fillMaxSize()
          .clipToBounds()
          .pointerInput(Unit) {
            var activeWidthT = 0.5f
            var activeWidthCenterLocal = Offset.Zero
            var activeWidthNormalLocal = Offset(0f, 1f)
            var activeWidthStartWidthPx = 16f
            var activeWidthStartDistLocal = 0f
            var lastTapTime = 0L
            var lastTapTargetId: String? = null
            var lastDraftTapTime = 0L
            var lastDraftTapIdx = -1
            val touchSlopPx = viewConfiguration.touchSlop
            val resizeNumberFormat = NumberFormat.getIntegerInstance(Locale.US)

            awaitEachGesture {
              val firstDown = awaitFirstDown(requireUnconsumed = true)
              val downPos = firstDown.position
              val downTime = System.currentTimeMillis()
              var isMultiTouch = false
              var gestureBegan = false
              var totalMoved = 0f
              var activeZoom = latestZoom
              var activePan = latestPan

              val scale = latestEffectiveScale
              val artLeft = latestArtLeft
              val artTop = latestArtTop
              val artDownX = (downPos.x - artLeft) / scale
              val artDownY = (downPos.y - artTop) / scale

              var gestureKind = WorkspaceGestureKind.NONE
              var activeResizeHandle: ResizeHandle? = null
              var resizeStartElement: CanvasElement? = null
              var resizeStartGroup: List<CanvasElement> = emptyList()
              var resizeStartUnionMinX = 0f
              var resizeStartUnionMinY = 0f
              var resizeStartUnionMaxX = 0f
              var resizeStartUnionMaxY = 0f
              var rotateStartElement: CanvasElement? = null
              var rotateStartAngleRad = 0f
              var activeDraftNodeIdx = -1
              var activeVectorElementId: String? = null
              var activeVectorNodeIdx = -1
              var activeVectorHandleOut = false
              var activeGradElementId: String? = null
              var activeGradStopIdx = -1
              var activeGradMidIdx = -1
              var activeGradFreePointIdx = -1
              var activeGradIsStart = false
              var activeGradIsEnd = false
              var activeGradLineTapOffset = 0.5f
              var activeGradStartFrac = Offset.Zero
              var activeGradFreeTapFrac = Offset(0.5f, 0.5f)
              var activeGradStopsSnapshot: List<GradientStop> = emptyList()
              var activeGradPointsSnapshot: List<GradientPoint> = emptyList()
              var activeGradVectorSnapshot: List<Float> = GradientHelper.DEFAULT_VECTOR
              var activeGradTypeSnapshot = "linear"
              var hitOnDown: CanvasElement? = null

              val selectedListDown = latestElements.filter { it.id in latestSelectedIds }
              val primaryDown = selectedListDown.lastOrNull()
              val isPenOrCurvature =
                latestToolMode == StudioToolMode.PEN || latestToolMode == StudioToolMode.CURVATURE

              when {
                latestToolMode == StudioToolMode.GRADIENT_TOOL -> {
                  val stopHitRadiusPx = with(density) { 24.dp.toPx() }
                  val midHitRadiusPx = with(density) { 18.dp.toPx() }
                  val lineHitDistPx = with(density) { 18.dp.toPx() }
                  val gradSel = primaryDown?.takeIf { !it.isLocked && isGradientCapableElement(it) }
                  val gradData = gradSel?.let { extractElementGradientData(it) }
                  if (gradSel != null && gradData != null) {
                    val stops = gradData.stops
                    val vec = gradData.vector
                    val gradType = gradData.gradientType
                    val points = gradData.points
                    val unrotDown = screenToElementArtboard(gradSel, downPos, artLeft, artTop, scale)
                    val elW = gradSel.width.coerceAtLeast(1f)
                    val elH = gradSel.height.coerceAtLeast(1f)
                    if (gradType == "free") {
                      val hitPxRadius = stopHitRadiusPx / scale
                      var hitPt = -1
                      var bestDist = Float.POSITIVE_INFINITY
                      points.forEachIndexed { idx, pt ->
                        val px = gradSel.x + pt.x * elW
                        val py = gradSel.y + pt.y * elH
                        val d = kotlin.math.hypot(unrotDown.x - px, unrotDown.y - py)
                        if (d <= hitPxRadius && d < bestDist) {
                          bestDist = d
                          hitPt = idx
                        }
                      }
                      if (hitPt >= 0) {
                        activeGradElementId = gradSel.id
                        activeGradFreePointIdx = hitPt
                        activeGradStopsSnapshot = stops
                        activeGradPointsSnapshot = points
                        activeGradVectorSnapshot = vec
                        activeGradTypeSnapshot = "free"
                        latestOnSelectGradStop(hitPt)
                        gestureKind = WorkspaceGestureKind.GRADIENT_DRAG_FREE_POINT
                      }
                    } else {
                      val ax = gradSel.x + vec[0] * elW
                      val ay = gradSel.y + vec[1] * elH
                      val bx = gradSel.x + vec[2] * elW
                      val by = gradSel.y + vec[3] * elH
                      val hitPxRadius = stopHitRadiusPx / scale
                      var hitStop = -1
                      var bestDist = Float.POSITIVE_INFINITY
                      stops.forEachIndexed { idx, st ->
                        val sx = ax + (bx - ax) * st.offset
                        val sy = ay + (by - ay) * st.offset
                        val d = kotlin.math.hypot(unrotDown.x - sx, unrotDown.y - sy)
                        if (d <= hitPxRadius && d < bestDist) {
                          bestDist = d
                          hitStop = idx
                        }
                      }
                      if (hitStop >= 0) {
                        activeGradElementId = gradSel.id
                        activeGradStopIdx = hitStop
                        activeGradIsStart = hitStop == 0
                        activeGradIsEnd = hitStop == stops.lastIndex
                        activeGradStopsSnapshot = stops
                        activeGradVectorSnapshot = vec
                        activeGradTypeSnapshot = gradType
                        latestOnSelectGradStop(hitStop)
                        gestureKind = WorkspaceGestureKind.GRADIENT_DRAG_STOP
                      } else {
                        // Hit-test midpoint diamonds between adjacent stops
                        val midHitPx = midHitRadiusPx / scale
                        var hitMid = -1
                        var bestMidDist = Float.POSITIVE_INFINITY
                        for (i in 0 until stops.lastIndex) {
                          val aStop = stops[i]
                          val bStop = stops[i + 1]
                          val mo = aStop.offset + (bStop.offset - aStop.offset) * aStop.midpoint
                          val mx = ax + (bx - ax) * mo
                          val my = ay + (by - ay) * mo
                          val d = kotlin.math.hypot(unrotDown.x - mx, unrotDown.y - my)
                          if (d <= midHitPx && d < bestMidDist) {
                            bestMidDist = d
                            hitMid = i
                          }
                        }
                        if (hitMid >= 0) {
                          activeGradElementId = gradSel.id
                          activeGradMidIdx = hitMid
                          activeGradStopsSnapshot = stops
                          activeGradVectorSnapshot = vec
                          activeGradTypeSnapshot = gradType
                          latestOnSelectGradStop(hitMid)
                          gestureKind = WorkspaceGestureKind.GRADIENT_DRAG_MIDPOINT
                        } else {
                          val segDist = pointToSegmentDistance(unrotDown.x, unrotDown.y, ax, ay, bx, by)
                          if (segDist <= lineHitDistPx / scale) {
                            activeGradElementId = gradSel.id
                            activeGradLineTapOffset =
                              GradientHelper.projectOffsetOnVector(
                                localX = unrotDown.x - gradSel.x,
                                localY = unrotDown.y - gradSel.y,
                                vector = vec,
                                width = elW,
                                height = elH,
                                minO = 0.02f,
                                maxO = 0.98f,
                              )
                            gestureKind = WorkspaceGestureKind.GRADIENT_LINE_TAP
                          }
                        }
                      }
                    }
                  }
                  if (gestureKind == WorkspaceGestureKind.NONE) {
                    val hitEl =
                      hitTestElement(
                        elements = latestElements,
                        tapViewport = downPos,
                        artboardLeft = artLeft,
                        artboardTop = artTop,
                        scale = scale,
                      )
                    val targetEl =
                      hitEl?.takeIf { !it.isLocked && isGradientCapableElement(it) }
                    if (targetEl != null) {
                      if (targetEl.id !in latestSelectedIds) {
                        onSelectElement(targetEl.id, false)
                      }
                      val unrotStart = screenToElementArtboard(targetEl, downPos, artLeft, artTop, scale)
                      val elW = targetEl.width.coerceAtLeast(1f)
                      val elH = targetEl.height.coerceAtLeast(1f)
                      val existing = extractElementGradientData(targetEl)
                      if (existing?.gradientType == "free") {
                        activeGradElementId = targetEl.id
                        activeGradFreeTapFrac = Offset(
                          ((unrotStart.x - targetEl.x) / elW).coerceIn(0f, 1f),
                          ((unrotStart.y - targetEl.y) / elH).coerceIn(0f, 1f),
                        )
                        gestureKind = WorkspaceGestureKind.GRADIENT_FREE_TAP
                      } else {
                        activeGradElementId = targetEl.id
                        activeGradStartFrac = Offset(
                          (unrotStart.x - targetEl.x) / elW,
                          (unrotStart.y - targetEl.y) / elH,
                        )
                        activeGradStopsSnapshot =
                          existing?.stops
                            ?: listOf(
                              GradientStop(0f, defaultGradientStartHex(targetEl)),
                              GradientStop(1f, "#FB7185"),
                            )
                        activeGradVectorSnapshot = existing?.vector ?: GradientHelper.DEFAULT_VECTOR
                        activeGradTypeSnapshot = existing?.gradientType ?: "linear"
                        gestureKind = WorkspaceGestureKind.GRADIENT_NEW_LINE
                      }
                    }
                  }
                }
                latestToolMode == StudioToolMode.EYEDROPPER -> {
                  gestureKind = WorkspaceGestureKind.EYEDROPPER_PICK
                  isCanvasInteracting = true
                  eyedropperLoupePos = downPos
                  eyedropperLoupeHex =
                    sampleArtboardPixelHex(
                      bitmap = latestEyedropperSnapshot,
                      artX = artDownX,
                      artY = artDownY,
                      artboardWidth = latestDesign.widthPx.toFloat(),
                      artboardHeight = latestDesign.heightPx.toFloat(),
                    )
                }
                latestBrush != null -> {
                  gestureKind = WorkspaceGestureKind.DRAW_BRUSH
                  liveStrokePoints.clear()
                  liveStrokePoints.add(Offset(artDownX, artDownY))
                }
                latestEraser -> {
                  gestureKind = WorkspaceGestureKind.ERASER
                  onEraseAt(Offset(artDownX, artDownY))
                }
                isPenOrCurvature -> {
                  val hitNodeIdx =
                    hitTestDraftNode(
                      nodes = latestDraftNodes,
                      tapViewport = downPos,
                      artboardLeft = artLeft,
                      artboardTop = artTop,
                      scale = scale,
                      radiusPx = nodeHitRadiusPx,
                    )
                  if (hitNodeIdx >= 0) {
                    activeDraftNodeIdx = hitNodeIdx
                    gestureKind = WorkspaceGestureKind.PEN_MOVE_EXISTING_NODE
                  } else {
                    val isCurvature = latestToolMode == StudioToolMode.CURVATURE
                    onAddPenNode(artDownX, artDownY, isCurvature)
                    activeDraftNodeIdx = latestDraftNodes.size // index of newly appended node
                    gestureKind = WorkspaceGestureKind.PEN_NEW_NODE
                  }
                }
                latestToolMode == StudioToolMode.WIDTH_TOOL -> {
                  val hitEl =
                    hitTestElement(
                      elements = latestElements,
                      tapViewport = downPos,
                      artboardLeft = artLeft,
                      artboardTop = artTop,
                      scale = scale,
                    )
                  val targetEl =
                    when {
                      hitEl != null && !hitEl.isLocked && (hitEl is VectorPathElement || (hitEl is ShapeElement && !hitEl.isFrame)) -> hitEl
                      primaryDown != null && !primaryDown.isLocked && (primaryDown is VectorPathElement || (primaryDown is ShapeElement && !primaryDown.isFrame)) -> primaryDown
                      else -> null
                    }
                  if (targetEl != null) {
                    if (targetEl.id !in latestSelectedIds) {
                      onSelectElement(targetEl.id, false)
                    }
                    onBeginGesture()
                    gestureBegan = true
                    isCanvasInteracting = true
                    val preparedPath = onPrepareWidthTool(targetEl.id)
                    val widthElId = preparedPath?.id ?: targetEl.id
                    activeVectorElementId = widthElId
                    val pathEl =
                      preparedPath
                        ?: (latestElements.firstOrNull { it.id == widthElId } as? VectorPathElement)
                        ?: (targetEl as? VectorPathElement)
                    val cx = targetEl.x + targetEl.width * 0.5f
                    val cy = targetEl.y + targetEl.height * 0.5f
                    val radNeg = Math.toRadians((-targetEl.rotationDeg).toDouble())
                    val cosR = cos(radNeg).toFloat()
                    val sinR = sin(radNeg).toFloat()
                    val localX = cx + ((artDownX - cx) * cosR - (artDownY - cy) * sinR) - targetEl.x
                    val localY = cy + ((artDownX - cx) * sinR + (artDownY - cy) * cosR) - targetEl.y
                    val closest =
                      if (pathEl != null && pathEl.nodes.size >= 2) {
                        VariableWidthHelper.findClosestPoint(
                          nodes = pathEl.nodes,
                          isClosed = pathEl.isClosed,
                          width = pathEl.width,
                          height = pathEl.height,
                          localX = localX,
                          localY = localY,
                        )
                      } else null
                    if (closest != null) {
                      activeWidthT = closest.t
                      activeWidthCenterLocal = Offset(closest.x, closest.y)
                      activeWidthNormalLocal = Offset(closest.nx, closest.ny)
                      activeWidthStartDistLocal = kotlin.math.hypot(localX - closest.x, localY - closest.y)
                      gestureKind = WorkspaceGestureKind.WIDTH_PROFILE_DRAG
                      val centerArtX = cx + (((targetEl.x + closest.x) - cx) * cosR + ((targetEl.y + closest.y) - cy) * sinR)
                      val centerArtY = cy + (-((targetEl.x + closest.x) - cx) * sinR + ((targetEl.y + closest.y) - cy) * cosR)
                      val cScreen = Offset(artLeft + centerArtX * scale, artTop + centerArtY * scale)
                      val curW =
                        if (pathEl != null) {
                          val basePx = pathEl.strokeWidthDp.coerceAtLeast(2f) * 2f
                          basePx * VariableWidthHelper.evaluateWidthScale(pathEl.widthProfile, activeWidthT)
                        } else 16f
                      activeWidthStartWidthPx = curW
                      val halfArm = (curW * 0.5f * scale).coerceAtLeast(10f)
                      val armDx = (closest.nx * cosR + closest.ny * sinR) * halfArm
                      val armDy = (-closest.nx * sinR + closest.ny * cosR) * halfArm
                      widthToolGuide = Triple(cScreen, cScreen + Offset(armDx, armDy), cScreen - Offset(armDx, armDy))
                      liveResizeBadge = "${(curW * 0.5f).roundToInt()} pt"
                    } else {
                      gestureKind = WorkspaceGestureKind.PAN_CANVAS
                    }
                  } else {
                    gestureKind = WorkspaceGestureKind.PAN_CANVAS
                    isCanvasInteracting = true
                  }
                }
                latestToolMode.isLiquifyTool -> {
                  val hitEl =
                    hitTestElement(
                      elements = latestElements,
                      tapViewport = downPos,
                      artboardLeft = artLeft,
                      artboardTop = artTop,
                      scale = scale,
                    )
                  val targetEl =
                    when {
                      hitEl != null && !hitEl.isLocked && (hitEl is VectorPathElement || (hitEl is ShapeElement && !hitEl.isFrame)) -> hitEl
                      primaryDown != null && !primaryDown.isLocked && (primaryDown is VectorPathElement || (primaryDown is ShapeElement && !primaryDown.isFrame)) -> primaryDown
                      else -> null
                    }
                  if (targetEl != null) {
                    if (targetEl.id !in latestSelectedIds) {
                      onSelectElement(targetEl.id, false)
                    }
                    onBeginGesture()
                    gestureBegan = true
                    isCanvasInteracting = true
                    val liquifyId = onPrepareLiquifyPath(targetEl.id) ?: targetEl.id
                    activeVectorElementId = liquifyId
                    liquifyActiveElId = liquifyId
                    liquifyActiveArtPos = Offset(artDownX, artDownY)
                    gestureKind = WorkspaceGestureKind.LIQUIFY_BRUSH
                    liquifyBrushScreenPos = downPos
                    onApplyLiquifyBrush(
                      liquifyId,
                      latestToolMode,
                      artDownX,
                      artDownY,
                      0f,
                      0f,
                      (latestLiquifyRadiusPx / scale).coerceAtLeast(20f),
                    )
                  } else {
                    gestureKind = WorkspaceGestureKind.PAN_CANVAS
                    isCanvasInteracting = true
                  }
                }
                latestToolMode == StudioToolMode.TYPE_ON_PATH_TOOL ||
                  latestToolMode == StudioToolMode.VERTICAL_TYPE_ON_PATH_TOOL -> {
                  val tapped =
                    hitTestElement(
                      elements = latestElements,
                      tapViewport = downPos,
                      artboardLeft = artLeft,
                      artboardTop = artTop,
                      scale = scale,
                    )
                  if (tapped != null && !tapped.isLocked && (tapped is ShapeElement || tapped is VectorPathElement)) {
                    val isVert = latestToolMode == StudioToolMode.VERTICAL_TYPE_ON_PATH_TOOL
                    onAttachTypeOnPath(tapped.id, isVert)
                    gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                  } else if (tapped != null) {
                    hitOnDown = tapped
                  }
                }
                latestToolMode == StudioToolMode.AREA_TYPE_TOOL ||
                  latestToolMode == StudioToolMode.VERTICAL_AREA_TYPE_TOOL -> {
                  val tapped =
                    hitTestElement(
                      elements = latestElements,
                      tapViewport = downPos,
                      artboardLeft = artLeft,
                      artboardTop = artTop,
                      scale = scale,
                    )
                  if (tapped != null && !tapped.isLocked && (tapped is ShapeElement || tapped is VectorPathElement)) {
                    val isVert = latestToolMode == StudioToolMode.VERTICAL_AREA_TYPE_TOOL
                    onAttachAreaType(tapped.id, isVert)
                    gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                  } else if (tapped != null) {
                    hitOnDown = tapped
                  }
                }
                latestToolMode.isAnchorEditTool -> {
                  var matchedAnchorAction = false
                  val activePathEl =
                    if (primaryDown is VectorPathElement && !primaryDown.isLocked) primaryDown else null
                  if (activePathEl != null) {
                    if (latestToolMode == StudioToolMode.ANCHOR_POINT) {
                      val selIdx = latestSelectedVectorNodeIdx
                      if (selIdx != null && selIdx in activePathEl.nodes.indices) {
                        val selNode = activePathEl.nodes[selIdx]
                        if (abs(selNode.handleOutDx) > 0.002f || abs(selNode.handleOutDy) > 0.002f) {
                          val hOutScreen = pathPointToScreen(activePathEl, selNode.xFraction + selNode.handleOutDx, selNode.yFraction + selNode.handleOutDy, artLeft, artTop, scale)
                          if ((downPos - hOutScreen).getDistance() <= handleHitRadiusPx) {
                            gestureKind = WorkspaceGestureKind.DIRECT_DRAG_HANDLE
                            activeVectorElementId = activePathEl.id
                            activeVectorNodeIdx = selIdx
                            activeVectorHandleOut = true
                            matchedAnchorAction = true
                          }
                        }
                        if (!matchedAnchorAction && (abs(selNode.handleInDx) > 0.002f || abs(selNode.handleInDy) > 0.002f)) {
                          val hInScreen = pathPointToScreen(activePathEl, selNode.xFraction + selNode.handleInDx, selNode.yFraction + selNode.handleInDy, artLeft, artTop, scale)
                          if ((downPos - hInScreen).getDistance() <= handleHitRadiusPx) {
                            gestureKind = WorkspaceGestureKind.DIRECT_DRAG_HANDLE
                            activeVectorElementId = activePathEl.id
                            activeVectorNodeIdx = selIdx
                            activeVectorHandleOut = false
                            matchedAnchorAction = true
                          }
                        }
                      }
                    }

                    if (!matchedAnchorAction) {
                      for (i in activePathEl.nodes.indices) {
                        val n = activePathEl.nodes[i]
                        val nScreen = pathPointToScreen(activePathEl, n.xFraction, n.yFraction, artLeft, artTop, scale)
                        if ((downPos - nScreen).getDistance() <= nodeHitRadiusPx) {
                          matchedAnchorAction = true
                          when (latestToolMode) {
                            StudioToolMode.DELETE_ANCHOR_POINT -> {
                              onDeleteVectorNode(activePathEl.id, i)
                              gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                            }
                            StudioToolMode.ANCHOR_POINT -> {
                              activeVectorElementId = activePathEl.id
                              activeVectorNodeIdx = i
                              onSelectVectorNode(i)
                              gestureKind = WorkspaceGestureKind.ANCHOR_POINT_EDIT
                            }
                            StudioToolMode.ADD_ANCHOR_POINT -> {
                              onInsertVectorNode(activePathEl.id, artDownX, artDownY)
                              gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                            }
                            else -> Unit
                          }
                          break
                        }
                      }
                    }

                    if (!matchedAnchorAction && latestToolMode == StudioToolMode.ADD_ANCHOR_POINT) {
                      val onEl =
                        hitTestElement(
                          elements = latestElements,
                          tapViewport = downPos,
                          artboardLeft = artLeft,
                          artboardTop = artTop,
                          scale = scale,
                        )
                      if (onEl != null && onEl.id == activePathEl.id) {
                        onInsertVectorNode(activePathEl.id, artDownX, artDownY)
                        gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                        matchedAnchorAction = true
                      }
                    }
                  }

                  if (!matchedAnchorAction) {
                    val tapped =
                      hitTestElement(
                        elements = latestElements,
                        tapViewport = downPos,
                        artboardLeft = artLeft,
                        artboardTop = artTop,
                        scale = scale,
                      )
                    if (tapped != null && !tapped.isLocked) {
                      if (tapped is VectorPathElement) {
                        onSelectElement(tapped.id, false)
                        if (latestToolMode == StudioToolMode.ADD_ANCHOR_POINT) {
                          onInsertVectorNode(tapped.id, artDownX, artDownY)
                        }
                        gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                      } else if (tapped is ShapeElement && !tapped.isFrame) {
                        if (latestToolMode == StudioToolMode.ADD_ANCHOR_POINT) {
                          onInsertVectorNode(tapped.id, artDownX, artDownY)
                        } else {
                          onConvertShapeToPath(tapped.id, latestToolMode)
                        }
                        gestureKind = WorkspaceGestureKind.ANCHOR_TAP_HANDLED
                      } else {
                        hitOnDown = tapped
                      }
                    }
                  }
                }
                else -> {
                  // Check Direct Node / Bezier Handle hits first when active on an unlocked VectorPathElement
                  val pathEl =
                    if (latestIsDirectNodeEditing && primaryDown is VectorPathElement && !primaryDown.isLocked) {
                      primaryDown
                    } else null

                  var matchedDirect = false
                  if (pathEl != null) {
                    val selIdx = latestSelectedVectorNodeIdx
                    if (selIdx != null && selIdx in pathEl.nodes.indices) {
                      val selNode = pathEl.nodes[selIdx]
                      if (abs(selNode.handleOutDx) > 0.002f || abs(selNode.handleOutDy) > 0.002f) {
                        val hOutScreen =
                          pathPointToScreen(
                            pathEl,
                            selNode.xFraction + selNode.handleOutDx,
                            selNode.yFraction + selNode.handleOutDy,
                            artLeft,
                            artTop,
                            scale,
                          )
                        if ((downPos - hOutScreen).getDistance() <= handleHitRadiusPx) {
                          gestureKind = WorkspaceGestureKind.DIRECT_DRAG_HANDLE
                          activeVectorElementId = pathEl.id
                          activeVectorNodeIdx = selIdx
                          activeVectorHandleOut = true
                          matchedDirect = true
                        }
                      }
                      if (!matchedDirect && (abs(selNode.handleInDx) > 0.002f || abs(selNode.handleInDy) > 0.002f)) {
                        val hInScreen =
                          pathPointToScreen(
                            pathEl,
                            selNode.xFraction + selNode.handleInDx,
                            selNode.yFraction + selNode.handleInDy,
                            artLeft,
                            artTop,
                            scale,
                          )
                        if ((downPos - hInScreen).getDistance() <= handleHitRadiusPx) {
                          gestureKind = WorkspaceGestureKind.DIRECT_DRAG_HANDLE
                          activeVectorElementId = pathEl.id
                          activeVectorNodeIdx = selIdx
                          activeVectorHandleOut = false
                          matchedDirect = true
                        }
                      }
                    }

                    if (!matchedDirect) {
                      for (i in pathEl.nodes.indices) {
                        val n = pathEl.nodes[i]
                        val nScreen =
                          pathPointToScreen(pathEl, n.xFraction, n.yFraction, artLeft, artTop, scale)
                        if ((downPos - nScreen).getDistance() <= nodeHitRadiusPx) {
                          gestureKind = WorkspaceGestureKind.DIRECT_DRAG_NODE
                          activeVectorElementId = pathEl.id
                          activeVectorNodeIdx = i
                          onSelectVectorNode(i)
                          matchedDirect = true
                          break
                        }
                      }
                    }
                  }

                  // Check 8 Resize Handles (single unlocked element OR multi-select/group union box)
                  if (!matchedDirect && selectedListDown.isNotEmpty() && !selectedListDown.all { it.isLocked }) {
                    if (selectedListDown.size == 1) {
                      val sel = selectedListDown.first()
                      val matchedHandle =
                        hitTestResizeHandle(
                          element = sel,
                          tapViewport = downPos,
                          artboardLeft = artLeft,
                          artboardTop = artTop,
                          scale = scale,
                          radiusPx = handleHitRadiusPx,
                        )
                      if (matchedHandle != null) {
                        gestureKind = WorkspaceGestureKind.RESIZE_HANDLE
                        activeResizeHandle = matchedHandle
                        resizeStartElement = sel
                        resizeStartGroup = emptyList()
                        matchedDirect = true
                      }
                    } else {
                      val uMinX = selectedListDown.minOf { it.x }
                      val uMinY = selectedListDown.minOf { it.y }
                      val uMaxX = selectedListDown.maxOf { it.x + it.width }
                      val uMaxY = selectedListDown.maxOf { it.y + it.height }
                      val matchedHandle =
                        hitTestBoxResizeHandle(
                          cx = (uMinX + uMaxX) / 2f,
                          cy = (uMinY + uMaxY) / 2f,
                          width = (uMaxX - uMinX).coerceAtLeast(1f),
                          height = (uMaxY - uMinY).coerceAtLeast(1f),
                          rotationDeg = 0f,
                          tapViewport = downPos,
                          artboardLeft = artLeft,
                          artboardTop = artTop,
                          scale = scale,
                          radiusPx = handleHitRadiusPx,
                        )
                      if (matchedHandle != null) {
                        gestureKind = WorkspaceGestureKind.RESIZE_HANDLE
                        activeResizeHandle = matchedHandle
                        resizeStartElement = null
                        resizeStartGroup = selectedListDown.filter { !it.isLocked }
                        resizeStartUnionMinX = uMinX
                        resizeStartUnionMinY = uMinY
                        resizeStartUnionMaxX = uMaxX
                        resizeStartUnionMaxY = uMaxY
                        matchedDirect = true
                      }
                    }
                  }

                  // Check Bottom Rotate + Move Knobs
                  if (!matchedDirect && selectedListDown.isNotEmpty() && !selectedListDown.all { it.isLocked }) {
                    val uMinX = selectedListDown.minOf { artLeft + it.x * scale }
                    val uMaxX = selectedListDown.maxOf { artLeft + (it.x + it.width) * scale }
                    val uMaxY = selectedListDown.maxOf { artTop + (it.y + it.height) * scale }
                    val knobCenterY =
                      (uMaxY + with(density) { 29.dp.toPx() }).coerceAtMost(
                        latestViewportH - with(density) { 28.dp.toPx() }
                      )
                    val groupCenterX = ((uMinX + uMaxX) / 2f).coerceIn(
                      with(density) { 54.dp.toPx() },
                      (latestViewportW - with(density) { 54.dp.toPx() }).coerceAtLeast(60f),
                    )
                    val offsetHalf = with(density) { 23.dp.toPx() }
                    val rotateCenter =
                      if (selectedListDown.size == 1) Offset(groupCenterX - offsetHalf, knobCenterY)
                      else null
                    val moveCenter =
                      if (selectedListDown.size == 1) Offset(groupCenterX + offsetHalf, knobCenterY)
                      else Offset(groupCenterX, knobCenterY)

                    if (rotateCenter != null && (downPos - rotateCenter).getDistance() <= knobHitRadiusPx) {
                      val sel = selectedListDown.first()
                      val elCenterScreen =
                        Offset(
                          artLeft + (sel.x + sel.width / 2f) * scale,
                          artTop + (sel.y + sel.height / 2f) * scale,
                        )
                      gestureKind = WorkspaceGestureKind.ROTATE_KNOB
                      rotateStartElement = sel
                      rotateStartAngleRad = atan2(downPos.y - elCenterScreen.y, downPos.x - elCenterScreen.x)
                      matchedDirect = true
                    } else if ((downPos - moveCenter).getDistance() <= knobHitRadiusPx) {
                      gestureKind = WorkspaceGestureKind.MOVE_KNOB
                      matchedDirect = true
                    }
                  }

                  // Regular element / background hit test (prioritizes unlocked elements)
                  if (!matchedDirect && latestToolMode != StudioToolMode.HAND_PAN) {
                    hitOnDown =
                      hitTestElement(
                        elements = latestElements,
                        tapViewport = downPos,
                        artboardLeft = artLeft,
                        artboardTop = artTop,
                        scale = scale,
                      )
                  }
                }
              }

              var lastBrushEndArtPos: Offset? = null
              try {
                do {
                  val event = awaitPointerEvent(PointerEventPass.Main)
                val pressedCount = event.changes.count { it.pressed }

                if (pressedCount >= 2) {
                  if (gestureKind == WorkspaceGestureKind.DRAW_BRUSH) {
                    liveStrokePoints.clear()
                  }
                  // Roll back any micro-resize/move started milliseconds before the 2nd finger touched
                  // so pinch-to-zoom ONLY zooms the artboard and NEVER distorts shapes!
                  if (gestureBegan) {
                    liveResizeBadge = null
                    rotatingAngleBadge = null
                    onCancelGesture()
                    gestureBegan = false
                  }
                  if (!isMultiTouch) {
                    activeZoom = latestZoom
                    activePan = latestPan
                  }
                  isMultiTouch = true
                  isCanvasInteracting = true
                  gestureKind = WorkspaceGestureKind.NONE
                  marqueeStartScreen = null
                  marqueeEndScreen = null
                  resizeStartElement = null
                  resizeStartGroup = emptyList()
                  rotateStartElement = null

                  val zoomChange = event.calculateZoom()
                  val panChange = event.calculatePan()
                  val centroid = event.calculateCentroid(useCurrent = false)
                  if (zoomChange != 1f || panChange != Offset.Zero) {
                    val oldScale = activeZoom
                    val boostedZoom =
                      if (zoomChange != 1f) zoomChange.toDouble().pow(1.18).toFloat() else 1f
                    val newScale = (oldScale * boostedZoom).coerceIn(0.15f, 40.0f)
                    val factor = newScale / oldScale
                    val viewCenter = Offset(latestViewportW / 2f, latestWorkCenterY)
                    val anchoredPan =
                      activePan * factor + (centroid - viewCenter) * (1f - factor) + panChange
                    val clampedPan = clampPanOffset(newScale, anchoredPan, latestDesign)
                    activeZoom = newScale
                    activePan = clampedPan
                    onUpdateZoomAndPan(newScale, clampedPan)
                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                  }
                } else if (!isMultiTouch && pressedCount == 1) {
                  val primary = event.changes.firstOrNull { it.pressed } ?: continue
                  val delta = primary.positionChange()
                  totalMoved += delta.getDistance()

                  val curScale = latestEffectiveScale
                  val curArtLeft = latestArtLeft
                  val curArtTop = latestArtTop
                  val artCurX = (primary.position.x - curArtLeft) / curScale
                  val artCurY = (primary.position.y - curArtTop) / curScale

                  when (gestureKind) {
                    WorkspaceGestureKind.DRAW_BRUSH -> {
                      if (delta != Offset.Zero) {
                        val curArtPt = Offset(artCurX, artCurY)
                        lastBrushEndArtPos = curArtPt
                        val lastPt = liveStrokePoints.lastOrNull()
                        if (lastPt == null || hypot((artCurX - lastPt.x) * curScale, (artCurY - lastPt.y) * curScale) >= 1.8f) {
                          liveStrokePoints.add(curArtPt)
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.GRADIENT_NEW_LINE -> {
                      val elId = activeGradElementId
                      val el = latestElements.firstOrNull { it.id == elId }
                      if (elId != null && el != null && totalMoved > touchSlopPx) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val unrotCur = screenToElementArtboard(el, primary.position, curArtLeft, curArtTop, curScale)
                        val elW = el.width.coerceAtLeast(1f)
                        val elH = el.height.coerceAtLeast(1f)
                        val curFx = (unrotCur.x - el.x) / elW
                        val curFy = (unrotCur.y - el.y) / elH
                        val newVec = listOf(activeGradStartFrac.x, activeGradStartFrac.y, curFx, curFy)
                        latestOnUpdateGradLive(elId, activeGradStopsSnapshot, newVec, activeGradTypeSnapshot, null)
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.GRADIENT_DRAG_STOP -> {
                      val elId = activeGradElementId
                      val el = latestElements.firstOrNull { it.id == elId }
                      if (elId != null && el != null && activeGradStopIdx in activeGradStopsSnapshot.indices && totalMoved > touchSlopPx * 0.5f) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val unrotCur = screenToElementArtboard(el, primary.position, curArtLeft, curArtTop, curScale)
                        val elW = el.width.coerceAtLeast(1f)
                        val elH = el.height.coerceAtLeast(1f)
                        val localX = unrotCur.x - el.x
                        val localY = unrotCur.y - el.y
                        if (activeGradIsStart) {
                          val newVec = listOf(localX / elW, localY / elH, activeGradVectorSnapshot[2], activeGradVectorSnapshot[3])
                          activeGradVectorSnapshot = newVec
                          latestOnUpdateGradLive(elId, activeGradStopsSnapshot, newVec, activeGradTypeSnapshot, null)
                        } else if (activeGradIsEnd) {
                          val newVec = listOf(activeGradVectorSnapshot[0], activeGradVectorSnapshot[1], localX / elW, localY / elH)
                          activeGradVectorSnapshot = newVec
                          latestOnUpdateGradLive(elId, activeGradStopsSnapshot, newVec, activeGradTypeSnapshot, null)
                        } else {
                          val newOff =
                            GradientHelper.projectOffsetOnVector(
                              localX = localX,
                              localY = localY,
                              vector = activeGradVectorSnapshot,
                              width = elW,
                              height = elH,
                              minO = 0.01f,
                              maxO = 0.99f,
                            )
                          val tagged =
                            activeGradStopsSnapshot.mapIndexed { idx, st ->
                              if (idx == activeGradStopIdx) st.copy(offset = newOff) to true else st to false
                            }.sortedBy { it.first.offset }
                          activeGradStopsSnapshot = tagged.map { it.first }
                          val nextIdx = tagged.indexOfFirst { it.second }.coerceIn(0, activeGradStopsSnapshot.lastIndex)
                          if (nextIdx != activeGradStopIdx) {
                            activeGradStopIdx = nextIdx
                            activeGradIsStart = nextIdx == 0
                            activeGradIsEnd = nextIdx == activeGradStopsSnapshot.lastIndex
                            latestOnSelectGradStop(nextIdx)
                          }
                          latestOnUpdateGradLive(elId, activeGradStopsSnapshot, activeGradVectorSnapshot, activeGradTypeSnapshot, null)
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.GRADIENT_DRAG_MIDPOINT -> {
                      val elId = activeGradElementId
                      val el = latestElements.firstOrNull { it.id == elId }
                      if (elId != null && el != null && activeGradMidIdx in 0 until activeGradStopsSnapshot.lastIndex && totalMoved > touchSlopPx * 0.4f) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val unrotCur = screenToElementArtboard(el, primary.position, curArtLeft, curArtTop, curScale)
                        val elW = el.width.coerceAtLeast(1f)
                        val elH = el.height.coerceAtLeast(1f)
                        val fl =
                          GradientHelper.projectOffsetOnVector(
                            localX = unrotCur.x - el.x,
                            localY = unrotCur.y - el.y,
                            vector = activeGradVectorSnapshot,
                            width = elW,
                            height = elH,
                            minO = 0f,
                            maxO = 1f,
                          )
                        val aStop = activeGradStopsSnapshot[activeGradMidIdx]
                        val bStop = activeGradStopsSnapshot[activeGradMidIdx + 1]
                        val span = (bStop.offset - aStop.offset).takeIf { it > 0.0001f } ?: 1f
                        val nextM = ((fl - aStop.offset) / span).coerceIn(0.1f, 0.9f)
                        val updated =
                          activeGradStopsSnapshot.toMutableList().apply {
                            this[activeGradMidIdx] = this[activeGradMidIdx].copy(midpoint = nextM)
                          }
                        activeGradStopsSnapshot = updated
                        latestOnUpdateGradLive(elId, updated, activeGradVectorSnapshot, activeGradTypeSnapshot, null)
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.GRADIENT_DRAG_FREE_POINT -> {
                      val elId = activeGradElementId
                      val el = latestElements.firstOrNull { it.id == elId }
                      if (elId != null && el != null && activeGradFreePointIdx in activeGradPointsSnapshot.indices && totalMoved > touchSlopPx * 0.4f) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val unrotCur = screenToElementArtboard(el, primary.position, curArtLeft, curArtTop, curScale)
                        val elW = el.width.coerceAtLeast(1f)
                        val elH = el.height.coerceAtLeast(1f)
                        val fx = ((unrotCur.x - el.x) / elW).coerceIn(0f, 1f)
                        val fy = ((unrotCur.y - el.y) / elH).coerceIn(0f, 1f)
                        val updatedPts =
                          activeGradPointsSnapshot.toMutableList().apply {
                            this[activeGradFreePointIdx] = this[activeGradFreePointIdx].copy(x = fx, y = fy)
                          }
                        activeGradPointsSnapshot = updatedPts
                        latestOnUpdateGradLive(elId, activeGradStopsSnapshot, activeGradVectorSnapshot, "free", updatedPts)
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.GRADIENT_LINE_TAP,
                    WorkspaceGestureKind.GRADIENT_FREE_TAP -> {
                      primary.consume()
                    }
                    WorkspaceGestureKind.EYEDROPPER_PICK -> {
                      eyedropperLoupePos = primary.position
                      eyedropperLoupeHex =
                        sampleArtboardPixelHex(
                          bitmap = latestEyedropperSnapshot,
                          artX = artCurX,
                          artY = artCurY,
                          artboardWidth = latestDesign.widthPx.toFloat(),
                          artboardHeight = latestDesign.heightPx.toFloat(),
                        )
                      primary.consume()
                    }
                    WorkspaceGestureKind.ERASER -> {
                      if (delta != Offset.Zero) {
                        onEraseAt(Offset(artCurX, artCurY))
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.PEN_NEW_NODE -> {
                      if (totalMoved > touchSlopPx) {
                        if (latestToolMode == StudioToolMode.PEN) {
                          val handleDx = (primary.position.x - downPos.x) / curScale
                          val handleDy = (primary.position.y - downPos.y) / curScale
                          onUpdatePenHandles(handleDx, handleDy)
                        } else {
                          onMoveDraftNode(activeDraftNodeIdx, artCurX, artCurY)
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.PEN_MOVE_EXISTING_NODE -> {
                      if (totalMoved > touchSlopPx && activeDraftNodeIdx >= 0) {
                        onMoveDraftNode(activeDraftNodeIdx, artCurX, artCurY)
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.ANCHOR_TAP_HANDLED -> {
                      primary.consume()
                    }
                    WorkspaceGestureKind.ANCHOR_POINT_EDIT -> {
                      val elId = activeVectorElementId
                      if (elId != null && activeVectorNodeIdx >= 0 && totalMoved > touchSlopPx && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val pathEl = latestElements.firstOrNull { it.id == elId } as? VectorPathElement
                        if (pathEl != null) {
                          val unrot = screenToElementArtboard(pathEl, primary.position, curArtLeft, curArtTop, curScale)
                          onDragVectorHandle(elId, activeVectorNodeIdx, true, unrot.x, unrot.y)
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.WIDTH_PROFILE_DRAG -> {
                      val elId = activeVectorElementId
                      val el = latestElements.firstOrNull { it.id == elId } as? VectorPathElement
                      if (elId != null && el != null) {
                        val cx = el.x + el.width * 0.5f
                        val cy = el.y + el.height * 0.5f
                        val radNeg = Math.toRadians((-el.rotationDeg).toDouble())
                        val cosR = cos(radNeg).toFloat()
                        val sinR = sin(radNeg).toFloat()
                        val localCurX = cx + ((artCurX - cx) * cosR - (artCurY - cy) * sinR) - el.x
                        val localCurY = cy + ((artCurX - cx) * sinR + (artCurY - cy) * cosR) - el.y
                        val distFromCenter =
                          kotlin.math.hypot(localCurX - activeWidthCenterLocal.x, localCurY - activeWidthCenterLocal.y)
                        val deltaDist = distFromCenter - activeWidthStartDistLocal
                        val targetWidthPx = (activeWidthStartWidthPx + deltaDist * 2f).coerceIn(2f, 480f)
                        val newPt = onApplyWidthToolAtPoint(elId, activeWidthT, targetWidthPx)
                        if (newPt != null) liveResizeBadge = "${newPt.roundToInt()} pt"
                        val centerArtX = cx + (((el.x + activeWidthCenterLocal.x) - cx) * cosR + ((el.y + activeWidthCenterLocal.y) - cy) * sinR)
                        val centerArtY = cy + (-((el.x + activeWidthCenterLocal.x) - cx) * sinR + ((el.y + activeWidthCenterLocal.y) - cy) * cosR)
                        val cScreen = Offset(curArtLeft + centerArtX * curScale, curArtTop + centerArtY * curScale)
                        val halfArm = (targetWidthPx * 0.5f * curScale).coerceAtLeast(10f)
                        val armDx = (activeWidthNormalLocal.x * cosR + activeWidthNormalLocal.y * sinR) * halfArm
                        val armDy = (-activeWidthNormalLocal.x * sinR + activeWidthNormalLocal.y * cosR) * halfArm
                        widthToolGuide = Triple(cScreen, cScreen + Offset(armDx, armDy), cScreen - Offset(armDx, armDy))
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.LIQUIFY_BRUSH -> {
                      val elId = activeVectorElementId
                      liquifyBrushScreenPos = primary.position
                      liquifyActiveArtPos = Offset(artCurX, artCurY)
                      if (elId != null && delta != Offset.Zero) {
                        val dragDistPx = kotlin.math.hypot(delta.x, delta.y)
                        val stepPx = (latestLiquifyRadiusPx * 0.35f).coerceAtLeast(6f)
                        val steps = kotlin.math.ceil(dragDistPx / stepPx).toInt().coerceIn(1, 12)
                        val totalDxArt = delta.x / curScale
                        val totalDyArt = delta.y / curScale
                        val stepDxArt = totalDxArt / steps
                        val stepDyArt = totalDyArt / steps
                        val brushRadArt = (latestLiquifyRadiusPx / curScale).coerceAtLeast(20f)
                        for (s in 1..steps) {
                          val frac = s.toFloat() / steps
                          onApplyLiquifyBrush(
                            elId,
                            latestToolMode,
                            artCurX - totalDxArt * (1f - frac),
                            artCurY - totalDyArt * (1f - frac),
                            stepDxArt,
                            stepDyArt,
                            brushRadArt,
                          )
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.DIRECT_DRAG_NODE -> {
                      val elId = activeVectorElementId
                      if (elId != null && activeVectorNodeIdx >= 0 && totalMoved > touchSlopPx) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val pathEl = latestElements.firstOrNull { it.id == elId } as? VectorPathElement
                        if (pathEl != null) {
                          val unrot = screenToElementArtboard(pathEl, primary.position, curArtLeft, curArtTop, curScale)
                          onDragVectorNode(elId, activeVectorNodeIdx, unrot.x, unrot.y)
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.DIRECT_DRAG_HANDLE -> {
                      val elId = activeVectorElementId
                      if (elId != null && activeVectorNodeIdx >= 0 && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val pathEl = latestElements.firstOrNull { it.id == elId } as? VectorPathElement
                        if (pathEl != null) {
                          val unrot = screenToElementArtboard(pathEl, primary.position, curArtLeft, curArtTop, curScale)
                          onDragVectorHandle(elId, activeVectorNodeIdx, activeVectorHandleOut, unrot.x, unrot.y)
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.RESIZE_HANDLE -> {
                      val startEl = resizeStartElement
                      val startGroup = resizeStartGroup
                      val handle = activeResizeHandle
                      if (startGroup.size > 1 && handle != null && totalMoved > touchSlopPx * 0.45f && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val localDx = (primary.position.x - downPos.x) / curScale
                        val localDy = (primary.position.y - downPos.y) / curScale
                        val uW = (resizeStartUnionMaxX - resizeStartUnionMinX).coerceAtLeast(8f)
                        val uH = (resizeStartUnionMaxY - resizeStartUnionMinY).coerceAtLeast(8f)
                        val uCx = (resizeStartUnionMinX + resizeStartUnionMaxX) / 2f
                        val uCy = (resizeStartUnionMinY + resizeStartUnionMaxY) / 2f
                        val minUnionSize = 8f
                        val isCornerHandle =
                          handle == ResizeHandle.TOP_LEFT ||
                            handle == ResizeHandle.TOP_RIGHT ||
                            handle == ResizeHandle.BOTTOM_LEFT ||
                            handle == ResizeHandle.BOTTOM_RIGHT

                        val sxFactor: Float
                        val syFactor: Float
                        var uniformScale = 1f
                        if (isCornerHandle) {
                          val signX =
                            if (handle == ResizeHandle.TOP_RIGHT || handle == ResizeHandle.BOTTOM_RIGHT) 1f else -1f
                          val signY =
                            if (handle == ResizeHandle.BOTTOM_LEFT || handle == ResizeHandle.BOTTOM_RIGHT) 1f else -1f
                          val hw = uW / 2f
                          val hh = uH / 2f
                          val diagSq = (hw * hw + hh * hh).coerceAtLeast(1f)
                          val rawScale = ((hw + signX * localDx) * hw + (hh + signY * localDy) * hh) / diagSq
                          val minScale = max(minUnionSize / uW, minUnionSize / uH)
                          uniformScale = rawScale.coerceIn(minScale, 20f)
                          sxFactor = uniformScale
                          syFactor = uniformScale
                        } else {
                          sxFactor =
                            when (handle) {
                              ResizeHandle.MIDDLE_LEFT -> ((uW - 2f * localDx) / uW).coerceIn(minUnionSize / uW, 20f)
                              ResizeHandle.MIDDLE_RIGHT -> ((uW + 2f * localDx) / uW).coerceIn(minUnionSize / uW, 20f)
                              else -> 1f
                            }
                          syFactor =
                            when (handle) {
                              ResizeHandle.TOP_CENTER -> ((uH - 2f * localDy) / uH).coerceIn(minUnionSize / uH, 20f)
                              ResizeHandle.BOTTOM_CENTER -> ((uH + 2f * localDy) / uH).coerceIn(minUnionSize / uH, 20f)
                              else -> 1f
                            }
                        }

                        val newUW = (uW * sxFactor).coerceAtLeast(minUnionSize)
                        val newUH = (uH * syFactor).coerceAtLeast(minUnionSize)
                        liveResizeBadge =
                          "w: ${resizeNumberFormat.format(newUW.roundToInt())}  h: ${resizeNumberFormat.format(newUH.roundToInt())}"

                        val docNow = latestDesign
                        val maxFontSp = TextMetricsHelper.maxFontSizeForArtboard(docNow.widthPx, docNow.heightPx)
                        val updates =
                          startGroup.associate { orig ->
                            orig.id to { current: CanvasElement ->
                              val origCx = orig.x + orig.width / 2f
                              val origCy = orig.y + orig.height / 2f
                              val nextW = (orig.width * sxFactor).coerceAtLeast(2f)
                              val nextH = (orig.height * syFactor).coerceAtLeast(2f)
                              val nextCx = uCx + (origCx - uCx) * sxFactor
                              val nextCy = uCy + (origCy - uCy) * syFactor
                              val resized =
                                current.withBounds(
                                  x = nextCx - nextW / 2f,
                                  y = nextCy - nextH / 2f,
                                  width = nextW,
                                  height = nextH,
                                )
                              if (resized is TextElement && orig is TextElement) {
                                if (isCornerHandle) {
                                  resized.copy(
                                    fontSizeSp = (orig.fontSizeSp * uniformScale).coerceIn(TextMetricsHelper.MIN_FONT_SIZE_SP, maxFontSp),
                                    stretchX = orig.stretchX,
                                    stretchY = orig.stretchY,
                                  )
                                } else {
                                  resized.copy(
                                    stretchX = (orig.stretchX * sxFactor).coerceIn(0.15f, 8f),
                                    stretchY = (orig.stretchY * syFactor).coerceIn(0.15f, 8f),
                                  )
                                }
                              } else {
                                resized
                              }
                            }
                          }
                        onUpdateElementsLive(updates)
                        primary.consume()
                      } else if (startEl != null && handle != null && totalMoved > touchSlopPx * 0.45f && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val worldDx = (primary.position.x - downPos.x) / curScale
                        val worldDy = (primary.position.y - downPos.y) / curScale
                        val radNeg = Math.toRadians((-startEl.rotationDeg).toDouble())
                        val localDx = (worldDx * cos(radNeg) - worldDy * sin(radNeg)).toFloat()
                        val localDy = (worldDx * sin(radNeg) + worldDy * cos(radNeg)).toFloat()

                        val isTextEl = startEl is TextElement
                        val minSize = if (isTextEl) 8f else 36f
                        val isCornerHandle =
                          handle == ResizeHandle.TOP_LEFT ||
                            handle == ResizeHandle.TOP_RIGHT ||
                            handle == ResizeHandle.BOTTOM_LEFT ||
                            handle == ResizeHandle.BOTTOM_RIGHT

                        var dl = 0f
                        var dt = 0f
                        var dr = 0f
                        var db = 0f
                        var appliedScaleFactor = 1f

                        // Build snap targets once if unrotated
                        val guides = mutableListOf<SnapGuide>()
                        val canSnap = !isTextEl && latestSnapToGuides && abs(startEl.rotationDeg) < 0.05f
                        val docNow = latestDesign
                        val thresh = (8f / curScale.coerceAtLeast(0.4f)).coerceIn(1.5f, 12f)
                        val xTargets = mutableListOf<Float>()
                        val yTargets = mutableListOf<Float>()
                        if (canSnap) {
                          xTargets.add(0f)
                          xTargets.add(docNow.widthPx / 2f)
                          xTargets.add(docNow.widthPx.toFloat())
                          yTargets.add(0f)
                          yTargets.add(docNow.heightPx / 2f)
                          yTargets.add(docNow.heightPx.toFloat())
                          docNow.activePage.elements
                            .filter { it.id != startEl.id && it.isVisible }
                            .forEach { sib ->
                              xTargets.add(sib.x)
                              xTargets.add(sib.x + sib.width / 2f)
                              xTargets.add(sib.x + sib.width)
                              yTargets.add(sib.y)
                              yTargets.add(sib.y + sib.height / 2f)
                              yTargets.add(sib.y + sib.height)
                            }
                        }

                        if (isCornerHandle) {
                          val signX =
                            if (handle == ResizeHandle.TOP_RIGHT || handle == ResizeHandle.BOTTOM_RIGHT) 1f else -1f
                          val signY =
                            if (handle == ResizeHandle.BOTTOM_LEFT || handle == ResizeHandle.BOTTOM_RIGHT) 1f else -1f
                          val sw = startEl.width.coerceAtLeast(minSize)
                          val sh = startEl.height.coerceAtLeast(minSize)
                          val minScale = max(minSize / sw, minSize / sh)
                          var s =
                            if (isTextEl) {
                              // Center-anchored uniform scaling for text elements
                              val hw = sw / 2f
                              val hh = sh / 2f
                              val diagSq = (hw * hw + hh * hh).coerceAtLeast(1f)
                              val rawScale = ((hw + signX * localDx) * hw + (hh + signY * localDy) * hh) / diagSq
                              rawScale.coerceAtLeast(minScale)
                            } else {
                              val diagSq = sw * sw + sh * sh
                              val rawScale =
                                ((sw + signX * localDx) * sw + (sh + signY * localDy) * sh) / diagSq
                              rawScale.coerceAtLeast(minScale)
                            }

                          if (canSnap) {
                            val rawW = sw * s
                            val rawH = sh * s
                            val movingXEdge =
                              if (signX > 0f) startEl.x + rawW else startEl.x + sw - rawW
                            var bestDistX = thresh
                            var bestX: Float? = null
                            for (t in xTargets) {
                              val d = abs(t - movingXEdge)
                              val candidateW =
                                if (signX > 0f) t - startEl.x else (startEl.x + sw) - t
                              if (d < bestDistX && candidateW >= minSize) {
                                bestDistX = d
                                bestX = t
                              }
                            }
                            if (bestX != null) {
                              val snappedW =
                                if (signX > 0f) bestX - startEl.x else (startEl.x + sw) - bestX
                              s = (snappedW / sw).coerceAtLeast(minScale)
                              guides.add(SnapGuide(true, bestX))
                            } else {
                              val movingYEdge =
                                if (signY > 0f) startEl.y + rawH else startEl.y + sh - rawH
                              var bestDistY = thresh
                              var bestY: Float? = null
                              for (t in yTargets) {
                                val d = abs(t - movingYEdge)
                                val candidateH =
                                  if (signY > 0f) t - startEl.y else (startEl.y + sh) - t
                                if (d < bestDistY && candidateH >= minSize) {
                                  bestDistY = d
                                  bestY = t
                                }
                              }
                              if (bestY != null) {
                                val snappedH =
                                  if (signY > 0f) bestY - startEl.y else (startEl.y + sh) - bestY
                                s = (snappedH / sh).coerceAtLeast(minScale)
                                guides.add(SnapGuide(false, bestY))
                              }
                            }
                          }

                          appliedScaleFactor = s
                          val targetW = sw * s
                          val targetH = sh * s
                          if (isTextEl) {
                            val halfDeltaW = (targetW - sw) / 2f
                            val halfDeltaH = (targetH - sh) / 2f
                            dl = -halfDeltaW
                            dr = halfDeltaW
                            dt = -halfDeltaH
                            db = halfDeltaH
                          } else {
                            if (signX > 0f) dr = targetW - sw else dl = sw - targetW
                            if (signY > 0f) db = targetH - sh else dt = sh - targetH
                          }
                        } else if (isTextEl) {
                          // Center-anchored single-axis squash/stretch on normal TextElement edge handles
                          val maxHalfShrinkW = (startEl.width - minSize) / 2f
                          val maxHalfShrinkH = (startEl.height - minSize) / 2f
                          when (handle) {
                            ResizeHandle.TOP_CENTER -> {
                              val halfDelta = (-localDy).coerceAtLeast(-maxHalfShrinkH)
                              dt = -halfDelta
                              db = halfDelta
                            }
                            ResizeHandle.BOTTOM_CENTER -> {
                              val halfDelta = localDy.coerceAtLeast(-maxHalfShrinkH)
                              dt = -halfDelta
                              db = halfDelta
                            }
                            ResizeHandle.MIDDLE_LEFT -> {
                              val halfDelta = (-localDx).coerceAtLeast(-maxHalfShrinkW)
                              dl = -halfDelta
                              dr = halfDelta
                            }
                            ResizeHandle.MIDDLE_RIGHT -> {
                              val halfDelta = localDx.coerceAtLeast(-maxHalfShrinkW)
                              dl = -halfDelta
                              dr = halfDelta
                            }
                            else -> Unit
                          }
                        } else {
                          // Edge pill handles expand/shrink ONLY along that single side axis
                          val maxShrinkW = startEl.width - minSize
                          val maxShrinkH = startEl.height - minSize
                          when (handle) {
                            ResizeHandle.TOP_CENTER -> dt = localDy.coerceAtMost(maxShrinkH)
                            ResizeHandle.BOTTOM_CENTER -> db = localDy.coerceAtLeast(-maxShrinkH)
                            ResizeHandle.MIDDLE_LEFT -> dl = localDx.coerceAtMost(maxShrinkW)
                            ResizeHandle.MIDDLE_RIGHT -> dr = localDx.coerceAtLeast(-maxShrinkW)
                            else -> Unit
                          }

                          if (canSnap) {
                            when (handle) {
                              ResizeHandle.MIDDLE_LEFT -> {
                                val rawLeft = startEl.x + dl
                                val rightEdge = startEl.x + startEl.width
                                var best = thresh
                                var bestTarget: Float? = null
                                for (t in xTargets) {
                                  val d = abs(t - rawLeft)
                                  if (d < best && (rightEdge - t) >= minSize) {
                                    best = d
                                    bestTarget = t
                                  }
                                }
                                if (bestTarget != null) {
                                  dl = bestTarget - startEl.x
                                  guides.add(SnapGuide(true, bestTarget))
                                }
                              }
                              ResizeHandle.MIDDLE_RIGHT -> {
                                val rawRight = startEl.x + startEl.width + dr
                                var best = thresh
                                var bestTarget: Float? = null
                                for (t in xTargets) {
                                  val d = abs(t - rawRight)
                                  if (d < best && (t - startEl.x) >= minSize) {
                                    best = d
                                    bestTarget = t
                                  }
                                }
                                if (bestTarget != null) {
                                  dr = bestTarget - (startEl.x + startEl.width)
                                  guides.add(SnapGuide(true, bestTarget))
                                }
                              }
                              ResizeHandle.TOP_CENTER -> {
                                val rawTop = startEl.y + dt
                                val bottomEdge = startEl.y + startEl.height
                                var best = thresh
                                var bestTarget: Float? = null
                                for (t in yTargets) {
                                  val d = abs(t - rawTop)
                                  if (d < best && (bottomEdge - t) >= minSize) {
                                    best = d
                                    bestTarget = t
                                  }
                                }
                                if (bestTarget != null) {
                                  dt = bestTarget - startEl.y
                                  guides.add(SnapGuide(false, bestTarget))
                                }
                              }
                              ResizeHandle.BOTTOM_CENTER -> {
                                val rawBottom = startEl.y + startEl.height + db
                                var best = thresh
                                var bestTarget: Float? = null
                                for (t in yTargets) {
                                  val d = abs(t - rawBottom)
                                  if (d < best && (t - startEl.y) >= minSize) {
                                    best = d
                                    bestTarget = t
                                  }
                                }
                                if (bestTarget != null) {
                                  db = bestTarget - (startEl.y + startEl.height)
                                  guides.add(SnapGuide(false, bestTarget))
                                }
                              }
                              else -> Unit
                            }
                          }
                        }

                        onSnapGuidesChanged(guides)

                        val nw = (startEl.width + dr - dl).coerceAtLeast(minSize)
                        val nh = (startEl.height + db - dt).coerceAtLeast(minSize)
                        val lcx = (dl + dr) / 2f
                        val lcy = (dt + db) / 2f
                        val radPos = Math.toRadians(startEl.rotationDeg.toDouble())
                        val wcx = (lcx * cos(radPos) - lcy * sin(radPos)).toFloat()
                        val wcy = (lcx * sin(radPos) + lcy * cos(radPos)).toFloat()
                        val nx = (startEl.x + startEl.width / 2f + wcx) - nw / 2f
                        val ny = (startEl.y + startEl.height / 2f + wcy) - nh / 2f

                        liveResizeBadge =
                          "w: ${resizeNumberFormat.format(nw.roundToInt())}  h: ${resizeNumberFormat.format(nh.roundToInt())}"
                        onUpdateElementLive(startEl.id) { current ->
                          val resized = current.withBounds(x = nx, y = ny, width = nw, height = nh)
                          if (resized is TextElement && startEl is TextElement) {
                            if (isCornerHandle) {
                              val maxFontSp = TextMetricsHelper.maxFontSizeForArtboard(docNow.widthPx, docNow.heightPx)
                              resized.copy(
                                fontSizeSp =
                                  (startEl.fontSizeSp * appliedScaleFactor)
                                    .coerceIn(TextMetricsHelper.MIN_FONT_SIZE_SP, maxFontSp),
                                stretchX = startEl.stretchX,
                                stretchY = startEl.stretchY,
                              )
                            } else {
                              val nextStretchX =
                                if (handle == ResizeHandle.MIDDLE_LEFT || handle == ResizeHandle.MIDDLE_RIGHT) {
                                  (startEl.stretchX * (nw / startEl.width.coerceAtLeast(1f))).coerceIn(0.15f, 8f)
                                } else {
                                  startEl.stretchX
                                }
                              val nextStretchY =
                                if (handle == ResizeHandle.TOP_CENTER || handle == ResizeHandle.BOTTOM_CENTER) {
                                  (startEl.stretchY * (nh / startEl.height.coerceAtLeast(1f))).coerceIn(0.15f, 8f)
                                } else {
                                  startEl.stretchY
                                }
                              resized.copy(
                                stretchX = nextStretchX,
                                stretchY = nextStretchY,
                              )
                            }
                          } else {
                            resized
                          }
                        }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.ROTATE_KNOB -> {
                      val startEl = rotateStartElement
                      if (startEl != null && totalMoved > touchSlopPx * 0.45f && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        val elCenterScreen =
                          Offset(
                            curArtLeft + (startEl.x + startEl.width / 2f) * curScale,
                            curArtTop + (startEl.y + startEl.height / 2f) * curScale,
                          )
                        val curAngleRad = atan2(primary.position.y - elCenterScreen.y, primary.position.x - elCenterScreen.x)
                        val deltaDeg = Math.toDegrees((curAngleRad - rotateStartAngleRad).toDouble()).toFloat()
                        val raw = ((startEl.rotationDeg + deltaDeg) % 360f + 360f) % 360f
                        val snapped =
                          listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f, 360f)
                            .firstOrNull { abs(raw - it) < 4f }
                            ?.let { if (it == 360f) 0f else it } ?: raw
                        rotatingAngleBadge = snapped.roundToInt()
                        onUpdateElementLive(startEl.id) { it.withBounds(rotationDeg = snapped) }
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.MOVE_KNOB -> {
                      if (totalMoved > touchSlopPx * 0.45f && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                          isCanvasInteracting = true
                        }
                        onDragSelected(delta.x / curScale, delta.y / curScale)
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.NONE,
                    WorkspaceGestureKind.DRAG_ELEMENT,
                    WorkspaceGestureKind.MARQUEE_SELECT,
                    WorkspaceGestureKind.PAN_CANVAS -> {
                      if (totalMoved > touchSlopPx) {
                        if (gestureKind == WorkspaceGestureKind.NONE) {
                          if (hitOnDown != null && !hitOnDown.isLocked && latestToolMode != StudioToolMode.HAND_PAN) {
                            gestureKind = WorkspaceGestureKind.DRAG_ELEMENT
                            if (hitOnDown.id !in latestSelectedIds) {
                              onSelectElement(hitOnDown.id, false)
                            }
                            onBeginGesture()
                            gestureBegan = true
                            isCanvasInteracting = true
                          } else if (
                            latestToolMode == StudioToolMode.SELECT &&
                            !latestIsDirectNodeEditing
                          ) {
                            gestureKind = WorkspaceGestureKind.MARQUEE_SELECT
                            isCanvasInteracting = true
                            marqueeStartScreen = downPos
                            marqueeEndScreen = primary.position
                          } else {
                            gestureKind = WorkspaceGestureKind.PAN_CANVAS
                            isCanvasInteracting = true
                          }
                        }

                        if (gestureKind == WorkspaceGestureKind.DRAG_ELEMENT && delta != Offset.Zero) {
                          onDragSelected(delta.x / curScale, delta.y / curScale)
                          primary.consume()
                        } else if (gestureKind == WorkspaceGestureKind.MARQUEE_SELECT) {
                          marqueeEndScreen = primary.position
                          primary.consume()
                        } else if (gestureKind == WorkspaceGestureKind.PAN_CANVAS && delta != Offset.Zero) {
                          val nextPan = clampPanOffset(activeZoom, activePan + delta, latestDesign)
                          activePan = nextPan
                          onUpdateZoomAndPan(activeZoom, nextPan)
                          primary.consume()
                        }
                      }
                    }
                  }
                }
              } while (event.changes.any { it.pressed })
              } finally {
                isCanvasInteracting = false
                liquifyBrushScreenPos = null
                liquifyActiveElId = null
                liquifyActiveArtPos = null
                widthToolGuide = null
                liveResizeBadge = null
                eyedropperLoupePos = null
              }
              // Gesture finished cleanly
              when (gestureKind) {
                WorkspaceGestureKind.GRADIENT_NEW_LINE -> {
                  if (gestureBegan) {
                    onCommitGesture()
                  } else if (!isMultiTouch && totalMoved <= touchSlopPx) {
                    // Tapping outside the gradient bar/handles without dragging closes the bar and activates Selection tool
                    latestOnExitGradientTool()
                  }
                }
                WorkspaceGestureKind.GRADIENT_DRAG_STOP,
                WorkspaceGestureKind.GRADIENT_DRAG_MIDPOINT,
                WorkspaceGestureKind.GRADIENT_DRAG_FREE_POINT -> {
                  if (gestureBegan) {
                    onCommitGesture()
                  }
                }
                WorkspaceGestureKind.GRADIENT_LINE_TAP -> {
                  if (!isMultiTouch && totalMoved <= touchSlopPx) {
                    latestOnAddGradStopOnLine(activeGradLineTapOffset)
                  }
                }
                WorkspaceGestureKind.GRADIENT_FREE_TAP -> {
                  if (!isMultiTouch && totalMoved <= touchSlopPx) {
                    latestOnAddFreeformPoint(activeGradFreeTapFrac.x, activeGradFreeTapFrac.y)
                  }
                }
                WorkspaceGestureKind.EYEDROPPER_PICK -> {
                  val pickedHex = eyedropperLoupeHex
                  eyedropperLoupeHex = null
                  if (!isMultiTouch) {
                    if (!pickedHex.isNullOrBlank()) {
                      latestOnSampleEyedropper(pickedHex)
                    } else {
                      val fallbackHit =
                        hitTestElement(
                          elements = latestElements,
                          tapViewport = downPos,
                          artboardLeft = artLeft,
                          artboardTop = artTop,
                          scale = scale,
                        )
                      if (fallbackHit != null) {
                        onSelectElement(fallbackHit.id, false)
                      }
                    }
                  }
                }
                WorkspaceGestureKind.DRAW_BRUSH -> {
                  if (liveStrokePoints.isNotEmpty() && !isMultiTouch) {
                    val endArtPt = lastBrushEndArtPos
                    if (endArtPt != null) {
                      val prev = liveStrokePoints.last()
                      if (hypot(endArtPt.x - prev.x, endArtPt.y - prev.y) >= 0.5f) {
                        liveStrokePoints.add(endArtPt)
                      }
                    }
                    onCommitDrawStroke(liveStrokePoints.toList())
                    liveStrokePoints.clear()
                  }
                }
                WorkspaceGestureKind.ANCHOR_POINT_EDIT -> {
                  val elId = activeVectorElementId
                  if (gestureBegan && elId != null) {
                    onCommitVectorNodeGesture(elId)
                  } else if (!isMultiTouch && totalMoved <= touchSlopPx && elId != null && activeVectorNodeIdx >= 0) {
                    onToggleVectorNodeSmooth(elId, activeVectorNodeIdx)
                  }
                }
                WorkspaceGestureKind.WIDTH_PROFILE_DRAG,
                WorkspaceGestureKind.LIQUIFY_BRUSH,
                WorkspaceGestureKind.DIRECT_DRAG_NODE,
                WorkspaceGestureKind.DIRECT_DRAG_HANDLE -> {
                  val elId = activeVectorElementId
                  if (gestureBegan && elId != null) {
                    onCommitVectorNodeGesture(elId)
                  }
                }
                WorkspaceGestureKind.RESIZE_HANDLE,
                WorkspaceGestureKind.ROTATE_KNOB,
                WorkspaceGestureKind.MOVE_KNOB,
                WorkspaceGestureKind.DRAG_ELEMENT -> {
                  liveResizeBadge = null
                  rotatingAngleBadge = null
                  if (gestureBegan) {
                    onCommitGesture()
                  }
                }
                WorkspaceGestureKind.MARQUEE_SELECT -> {
                  val mStart = marqueeStartScreen
                  val mEnd = marqueeEndScreen
                  marqueeStartScreen = null
                  marqueeEndScreen = null
                  if (!isMultiTouch && mStart != null && mEnd != null) {
                    val curScale = latestEffectiveScale
                    val curLeft = latestArtLeft
                    val curTop = latestArtTop
                    val artMinX = (min(mStart.x, mEnd.x) - curLeft) / curScale
                    val artMaxX = (max(mStart.x, mEnd.x) - curLeft) / curScale
                    val artMinY = (min(mStart.y, mEnd.y) - curTop) / curScale
                    val artMaxY = (max(mStart.y, mEnd.y) - curTop) / curScale
                    val matchedIds =
                      latestElements
                        .filter { el ->
                          el.isVisible &&
                            !el.isLocked &&
                            el.x + el.width >= artMinX &&
                            el.x <= artMaxX &&
                            el.y + el.height >= artMinY &&
                            el.y <= artMaxY
                        }
                        .map { it.id }
                        .toSet()
                    if (matchedIds.isNotEmpty()) {
                      onSelectMultipleElements(matchedIds)
                    } else {
                      onClearSelection()
                    }
                  }
                }
                WorkspaceGestureKind.PEN_MOVE_EXISTING_NODE -> {
                  if (!isMultiTouch && totalMoved <= touchSlopPx && activeDraftNodeIdx >= 0) {
                    val upTime = System.currentTimeMillis()
                    if (activeDraftNodeIdx == 0 && latestDraftNodes.size >= 3) {
                      onFinishDraftPath(true)
                      lastDraftTapTime = 0L
                      lastDraftTapIdx = -1
                    } else if ((upTime - lastDraftTapTime) < 340L && activeDraftNodeIdx == lastDraftTapIdx) {
                      onToggleDraftNodeSmooth(activeDraftNodeIdx)
                      lastDraftTapTime = 0L
                      lastDraftTapIdx = -1
                    } else {
                      lastDraftTapTime = upTime
                      lastDraftTapIdx = activeDraftNodeIdx
                    }
                  }
                }
                else -> Unit
              }

              // Handle quick tap / double tap when finger didn't drag
              if (!isMultiTouch &&
                gestureKind == WorkspaceGestureKind.NONE &&
                totalMoved <= touchSlopPx
              ) {
                val upTime = System.currentTimeMillis()
                if ((upTime - downTime) < 400L) {
                  val isDoubleTap =
                    (upTime - lastTapTime) < 320L &&
                      hitOnDown != null &&
                      hitOnDown.id == lastTapTargetId

                  if (isDoubleTap && hitOnDown != null) {
                    when (hitOnDown) {
                      is TextElement -> onDoubleTapText(hitOnDown)
                      is ShapeElement -> onDoubleTapShape(hitOnDown)
                      is TableElement -> onDoubleTapTable(hitOnDown)
                      else -> Unit
                    }
                    lastTapTime = 0L
                    lastTapTargetId = null
                  } else if (hitOnDown != null) {
                    if (latestToolMode == StudioToolMode.GRADIENT_TOOL) {
                      latestOnExitGradientTool()
                    }
                    onSelectElement(hitOnDown.id, false)
                    lastTapTime = upTime
                    lastTapTargetId = hitOnDown.id
                  } else if (latestToolMode != StudioToolMode.HAND_PAN) {
                    val tappedOtherPage =
                      if (latestDesign.pages.size > 1) {
                        val curScale = latestEffectiveScale
                        val gLeft = latestGridLeft
                        val gTop = latestGridTop
                        val gCols = latestGridCols
                        val gapX = latestArtGapXDoc
                        val gapY = latestArtGapYDoc
                        val pageW = latestDesign.widthPx * curScale
                        val pageH = latestDesign.heightPx * curScale
                        latestDesign.pages.withIndex().firstOrNull { (idx, page) ->
                          if (page.id == latestDesign.activePage.id) return@firstOrNull false
                          val col = idx % gCols
                          val row = idx / gCols
                          val pLeft = gLeft + col * (latestDesign.widthPx + gapX) * curScale
                          val pTop = gTop + row * (latestDesign.heightPx + gapY) * curScale
                          downPos.x in pLeft..(pLeft + pageW) && downPos.y in pTop..(pTop + pageH)
                        }?.value
                      } else {
                        null
                      }
                    if (tappedOtherPage != null) {
                      latestOnSwitchPage(tappedOtherPage.id)
                    } else {
                      onClearSelection()
                    }
                    lastTapTime = 0L
                    lastTapTargetId = null
                  }
                }
              }
            }
          }
    ) {
      // 1. Optional Workspace Grid
      if (showGrid) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val step = 28.dp.toPx()
          var x = (artboardLeft % step + step) % step
          while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
          }
          var y = (artboardTop % step + step) % step
          while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
          }
        }
      }

      // 2. Artboard Page Surfaces (fixed baseScale layout + GPU pan/zoom transform)
      val baseArtWdp =
        with(density) { (design.widthPx * baseScale).roundToInt().coerceAtLeast(1).toDp() }
      val baseArtHdp =
        with(density) { (design.heightPx * baseScale).roundToInt().coerceAtLeast(1).toDp() }

      // Render inactive artboards in the 2-column grid behind the active artboard
      if (design.pages.size > 1) {
        design.pages.forEachIndexed { idx, page ->
          if (page.id != design.activePage.id) {
            val col = idx % gridCols
            val row = idx / gridCols
            val pLeft = gridLeft + col * (design.widthPx + artboardGapXDoc) * effectiveScale
            val pTop = gridTop + row * (design.heightPx + artboardGapYDoc) * effectiveScale
            Box(
              modifier =
                Modifier.wrapContentSize(align = Alignment.TopStart, unbounded = true)
                  .size(width = baseArtWdp, height = baseArtHdp)
                  .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = pLeft
                    translationY = pTop
                    scaleX = zoomScale
                    scaleY = zoomScale
                  }
                  .softDiffusedShadow(
                    offsetY = 6.dp,
                    blurRadius = 16.dp,
                    cornerRadius = 0.dp,
                    color = Color(0xFF3C3426),
                    peakAlpha = 0.16f,
                    layers = 12,
                  )
                  .background(parseHexColor(page.backgroundColorHex, Color.White))
                  .border(1.dp, Color(0xFFC8C4BA))
                  .testTag("artboard_page_surface_$idx")
            ) {
              ArtboardElementsLayer(
                elements = page.elements,
                scale = baseScale,
                isInteracting = isCanvasInteracting,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }

      val artboardLayerMod =
        if (hasBlendModes) {
          Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        } else {
          Modifier
        }

      Box(
        modifier =
          Modifier.wrapContentSize(align = Alignment.TopStart, unbounded = true)
            .size(width = baseArtWdp, height = baseArtHdp)
            .graphicsLayer {
              transformOrigin = TransformOrigin(0f, 0f)
              translationX = artboardLeft
              translationY = artboardTop
              scaleX = zoomScale
              scaleY = zoomScale
            }
            .softDiffusedShadow(
              offsetY = 7.dp,
              blurRadius = 20.dp,
              cornerRadius = 0.dp,
              color = Color(0xFF3C3426),
              peakAlpha = 0.24f,
              layers = 18,
            )
            .then(artboardLayerMod)
            .background(parseHexColor(design.activePage.backgroundColorHex, Color.White))
            .border(
              width = if (design.pages.size > 1) 2.dp else 1.dp,
              color = if (design.pages.size > 1) SoftAmberBottom else Color(0xFFC8C4BA),
            )
            .testTag("artboard_page_surface")
      ) {
        val hasCustomBlendModes =
          remember(design.activePage.elements) {
            design.activePage.elements.any {
              it.isVisible && PhotoshopBlendEngine.isCustomPhotoshopMode(it.blendMode)
            }
          }
        if (hasCustomBlendModes && !isCanvasInteracting && editingTextElementId == null) {
          val context = LocalContext.current
          val psPreviewBitmap by
            produceState<androidx.compose.ui.graphics.ImageBitmap?>(
              initialValue = null,
              key1 = design.activePage,
              key2 = design.widthPx,
              key3 = design.heightPx,
            ) {
              value =
                withContext(Dispatchers.Default) {
                  val maxDim = 768f
                  val fit = min(maxDim / design.widthPx.coerceAtLeast(1), maxDim / design.heightPx.coerceAtLeast(1)).coerceAtMost(1f)
                  val outW = (design.widthPx * fit).roundToInt().coerceAtLeast(1)
                  val outH = (design.heightPx * fit).roundToInt().coerceAtLeast(1)
                  ArtboardExportEngine.renderPageToBitmap(
                    context = context,
                    page = design.activePage,
                    artboardWidth = design.widthPx,
                    artboardHeight = design.heightPx,
                    outputWidth = outW,
                    outputHeight = outH,
                  ).asImageBitmap()
                }
            }
          val readyBmp = psPreviewBitmap
          if (readyBmp != null) {
            Image(
              bitmap = readyBmp,
              contentDescription = null,
              contentScale = ContentScale.FillBounds,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            ArtboardElementsLayer(
              elements = design.activePage.elements,
              scale = baseScale,
              isInteracting = isCanvasInteracting,
              hiddenElementId = editingTextElementId,
              modifier = Modifier.fillMaxSize(),
            )
          }
        } else {
          ArtboardElementsLayer(
            elements = design.activePage.elements,
            scale = baseScale,
            isInteracting = isCanvasInteracting,
            hiddenElementId = editingTextElementId,
            modifier = Modifier.fillMaxSize(),
          )
        }

        // Live Ink Stroke while actively drawing (coordinates in baseScale inside GPU layer)
        if (liveStrokePoints.isNotEmpty() && activeBrush != null) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val baseColor = parseHexColor(brushColorHex, Color(0xFF111827))
            val pts = liveStrokePoints.map { Offset(it.x * baseScale, it.y * baseScale) }
            with(com.example.ui.components.BrushStrokeRenderer) {
              drawBrushStroke(
                points = pts,
                brushKind = activeBrush,
                baseColor = baseColor,
                strokeWidthPx = (brushStrokeWidthPx * baseScale).coerceAtLeast(2f),
                nibAngleDeg = brushNibAngleDeg,
                nibRoundnessPct = brushNibRoundnessPct,
                isLivePreview = true,
              )
            }
            val tip = pts.lastOrNull()
            if (tip != null) {
              val cursorW = (brushStrokeWidthPx * activeBrush.widthMultiplier * baseScale).coerceAtLeast(3f)
              val cursorH = (cursorW * (brushNibRoundnessPct.coerceIn(1f, 100f) / 100f)).coerceAtLeast(1.5f)
              val ringStroke = (1.1.dp.toPx() / zoomScale.coerceAtLeast(0.5f)).coerceIn(0.6f, 2.5f)
              rotate(degrees = -brushNibAngleDeg, pivot = tip) {
                drawOval(
                  color = Color.White.copy(alpha = 0.65f),
                  topLeft = Offset(tip.x - cursorW / 2f, tip.y - cursorH / 2f),
                  size = Size(cursorW, cursorH),
                  style = Stroke(width = ringStroke * 1.8f),
                )
                drawOval(
                  color = Color(0xFF0F172A).copy(alpha = 0.85f),
                  topLeft = Offset(tip.x - cursorW / 2f, tip.y - cursorH / 2f),
                  size = Size(cursorW, cursorH),
                  style = Stroke(width = ringStroke),
                )
              }
            }
          }
        }

        // Optional Precision 4×4 Rulers & Grid Overlay on Artboard
        if (showGrid) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val lineCol = ElectricIndigo.copy(alpha = 0.18f)
            val borderCol = ElectricIndigo.copy(alpha = 0.24f)
            val strokeW = (1.dp.toPx() / zoomScale.coerceAtLeast(0.5f))
            drawRect(color = borderCol, topLeft = Offset.Zero, size = Size(size.width, 12.dp.toPx()))
            drawRect(color = borderCol, topLeft = Offset.Zero, size = Size(12.dp.toPx(), size.height))
            for (i in 1..3) {
              val x = size.width * (i / 4f)
              val y = size.height * (i / 4f)
              drawLine(lineCol, Offset(x, 0f), Offset(x, size.height), strokeWidth = strokeW)
              drawLine(lineCol, Offset(0f, y), Offset(size.width, y), strokeWidth = strokeW)
            }
          }
        }

        // Smart Snap Alignment Guides inside artboard (Indigo Deep)
        if (activeGuides.isNotEmpty()) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val guideStroke = (1.8.dp.toPx() / zoomScale.coerceAtLeast(0.5f))
            activeGuides.forEach { guide ->
              val posPx = guide.artboardPos * baseScale
              if (guide.isVertical) {
                drawLine(
                  color = ElectricIndigo,
                  start = Offset(posPx, 0f),
                  end = Offset(posPx, size.height),
                  strokeWidth = guideStroke,
                  pathEffect = guideDashEffect,
                )
              } else {
                drawLine(
                  color = ElectricIndigo,
                  start = Offset(0f, posPx),
                  end = Offset(size.width, posPx),
                  strokeWidth = guideStroke,
                  pathEffect = guideDashEffect,
                )
              }
            }
          }
        }
      }

      // 3. Pen / Curvature Live Drafting Overlay (smooth Bezier curve + anchor nodes + handles)
      if ((activeToolMode == StudioToolMode.PEN || activeToolMode == StudioToolMode.CURVATURE) &&
        draftPathNodes.isNotEmpty()
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val pathColor = parseHexColor(brushColorHex, Color(0xFF0F172A))
          val previewStroke = (brushStrokeWidthPx * effectiveScale).coerceAtLeast(2.5f)
          if (draftPathNodes.size >= 2) {
            val path = Path()
            val n0 = draftPathNodes.first()
            path.moveTo(
              artboardLeft + n0.x * effectiveScale,
              artboardTop + n0.y * effectiveScale,
            )
            for (i in 0 until draftPathNodes.lastIndex) {
              val a = draftPathNodes[i]
              val b = draftPathNodes[i + 1]
              path.cubicTo(
                artboardLeft + (a.x + a.handleOutDx) * effectiveScale,
                artboardTop + (a.y + a.handleOutDy) * effectiveScale,
                artboardLeft + (b.x + b.handleInDx) * effectiveScale,
                artboardTop + (b.y + b.handleInDy) * effectiveScale,
                artboardLeft + b.x * effectiveScale,
                artboardTop + b.y * effectiveScale,
              )
            }
            drawPath(
              path = path,
              color = pathColor,
              style = Stroke(width = previewStroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }

          val handleRadius = 5.dp.toPx()
          val anchorRadius = 5.5.dp.toPx()
          draftPathNodes.forEachIndexed { idx, node ->
            val ax = artboardLeft + node.x * effectiveScale
            val ay = artboardTop + node.y * effectiveScale

            if (abs(node.handleInDx) > 0.5f || abs(node.handleInDy) > 0.5f) {
              val hx = artboardLeft + (node.x + node.handleInDx) * effectiveScale
              val hy = artboardTop + (node.y + node.handleInDy) * effectiveScale
              drawLine(ElectricIndigo.copy(alpha = 0.7f), Offset(ax, ay), Offset(hx, hy), 1.5.dp.toPx())
              drawCircle(ElectricIndigo, handleRadius, Offset(hx, hy))
            }
            if (abs(node.handleOutDx) > 0.5f || abs(node.handleOutDy) > 0.5f) {
              val hx = artboardLeft + (node.x + node.handleOutDx) * effectiveScale
              val hy = artboardTop + (node.y + node.handleOutDy) * effectiveScale
              drawLine(ElectricIndigo.copy(alpha = 0.7f), Offset(ax, ay), Offset(hx, hy), 1.5.dp.toPx())
              drawCircle(ElectricIndigo, handleRadius, Offset(hx, hy))
            }

            val isSelectedNode = idx == selectedDraftNodeIndex
            val isCloseTarget = idx == 0 && draftPathNodes.size >= 3
            val strokeColor = if (isCloseTarget) IndigoDeep else ElectricIndigo
            val fillColor = if (isSelectedNode) ElectricIndigo else Color.White

            if (node.isSmooth) {
              drawCircle(fillColor, anchorRadius, Offset(ax, ay))
              drawCircle(strokeColor, anchorRadius, Offset(ax, ay), style = Stroke(2.dp.toPx()))
            } else {
              val half = anchorRadius
              drawRect(fillColor, Offset(ax - half, ay - half), Size(half * 2f, half * 2f))
              drawRect(strokeColor, Offset(ax - half, ay - half), Size(half * 2f, half * 2f), style = Stroke(2.dp.toPx()))
            }
          }
        }
      }

      // 4. Selection Outlines, Visual 8 Handles, Rotate + Move Knobs, and Direct Vector Node Overlay
      if (selectedList.isNotEmpty() &&
        editingTextElementId == null &&
        activeBrush == null &&
        !isEraserActive &&
        activeToolMode != StudioToolMode.PEN &&
        activeToolMode != StudioToolMode.CURVATURE
      ) {
        selectedList.forEachIndexed { idx, sel ->
          val offX = (sel.x * effectiveScale).roundToInt()
          val rightPx = ((sel.x + sel.width) * effectiveScale).roundToInt()
          val offY = (sel.y * effectiveScale).roundToInt()
          val bottomPx = ((sel.y + sel.height) * effectiveScale).roundToInt()
          val elW = (rightPx - offX).coerceAtLeast(1)
          val elH = (bottomPx - offY).coerceAtLeast(1)

          Box(
            modifier =
              Modifier.offset { IntOffset(artboardLeftPx + offX, artboardTopPx + offY) }
                .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                .size(
                  width = with(density) { elW.toDp() },
                  height = with(density) { elH.toDp() },
                )
                .graphicsLayer { rotationZ = sel.rotationDeg }
          ) {
            // Solid Electric Indigo (#6366F1) bounding box matching 1st reference image
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawRect(
                color = ElectricIndigo,
                style =
                  Stroke(
                    width = if (sel.isLocked) 1.2.dp.toPx() else 1.4.dp.toPx(),
                  ),
              )
            }
          }
        }

        val unionMinX = selectedList.minOf { artboardLeftPx + (it.x * effectiveScale).roundToInt() }.toFloat()
        val unionMinY = selectedList.minOf { artboardTopPx + (it.y * effectiveScale).roundToInt() }.toFloat()
        val unionMaxX = selectedList.maxOf { artboardLeftPx + ((it.x + it.width) * effectiveScale).roundToInt() }.toFloat()
        val unionMaxY = selectedList.maxOf { artboardTopPx + ((it.y + it.height) * effectiveScale).roundToInt() }.toFloat()
        val unionW = (unionMaxX - unionMinX).coerceAtLeast(1f)
        val unionH = (unionMaxY - unionMinY).coerceAtLeast(1f)

        if (selectedList.size > 1) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
              color = ElectricIndigo,
              topLeft = Offset(unionMinX, unionMinY),
              size = Size(unionW, unionH),
              style = Stroke(width = 1.8.dp.toPx()),
            )
          }
        }

        // Visual 8 Resize Handles (single element or multi-select/group union box; hidden in Touch Type mode)
        if (selectedList.isNotEmpty() && !selectedList.all { it.isLocked } && activeToolMode != StudioToolMode.TOUCH_TYPE_TOOL) {
          val rotDeg = if (selectedList.size == 1) selectedList.first().rotationDeg else 0f
          SelectionHandlesVisualOverlay(
            rotationDeg = rotDeg,
            screenLeft = unionMinX,
            screenTop = unionMinY,
            screenW = unionW,
            screenH = unionH,
          )
        }

        // Subtle dashed path guide when a Type-on-a-Path TextElement is selected
        val selectedPathText = selectedList.lastOrNull() as? TextElement
        if (selectedPathText != null && selectedPathText.hasCustomPath && !selectedPathText.isTextBox) {
          val pOffX = (selectedPathText.x * effectiveScale).roundToInt()
          val pOffY = (selectedPathText.y * effectiveScale).roundToInt()
          val pW = (((selectedPathText.x + selectedPathText.width) * effectiveScale).roundToInt() - pOffX).coerceAtLeast(1)
          val pH = (((selectedPathText.y + selectedPathText.height) * effectiveScale).roundToInt() - pOffY).coerceAtLeast(1)
          Box(
            modifier =
              Modifier.offset { IntOffset(artboardLeftPx + pOffX, artboardTopPx + pOffY) }
                .size(width = with(density) { pW.toDp() }, height = with(density) { pH.toDp() })
                .graphicsLayer { rotationZ = selectedPathText.rotationDeg }
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val pathD = selectedPathText.pathSvgD ?: return@Canvas
              val guidePath =
                com.example.model.TextPathAndTouchHelper.buildScaledAndroidPath(pathD, size.width, size.height)
                  ?: return@Canvas
              drawPath(
                path = guidePath.asComposePath(),
                color = ElectricIndigo.copy(alpha = 0.72f),
                style = Stroke(width = 1.4.dp.toPx(), pathEffect = selectionDashEffect),
              )
            }
          }
        }

        // Interactive Illustrator-style Touch Type per-letter overlay
        if (activeToolMode == StudioToolMode.TOUCH_TYPE_TOOL &&
          selectedPathText != null &&
          !selectedPathText.isLocked &&
          !selectedPathText.hasCustomPath
        ) {
          TouchTypeCanvasOverlay(
            element = selectedPathText,
            selectedCharIndex = selectedTouchCharIndex,
            artboardLeftPx = artboardLeftPx,
            artboardTopPx = artboardTopPx,
            effectiveScale = effectiveScale,
            onSelectChar = onSelectTouchChar,
            onBeginGesture = onBeginGesture,
            onUpdateCharLive = onUpdateTouchCharLive,
            onCommitGesture = onCommitTouchCharGesture,
            onTapOutside = { screenPos ->
              val other =
                hitTestElement(
                  elements = design.activePage.elements,
                  tapViewport = screenPos,
                  artboardLeft = artboardLeft,
                  artboardTop = artboardTop,
                  scale = effectiveScale,
                )
              if (other is TextElement) {
                onSelectTouchChar(null)
                onSelectElement(other.id, false)
              } else {
                onSelectTouchChar(null)
              }
            },
          )
        }

        // Direct Selection Vector Nodes + Bezier Handles Overlay
        val primarySel = selectedList.lastOrNull()
        if ((isDirectNodeEditing || activeToolMode.isAnchorEditTool) && primarySel is VectorPathElement && !primarySel.isLocked) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val hRad = 5.dp.toPx()
            val aRad = 6.dp.toPx()
            primarySel.nodes.forEachIndexed { idx, node ->
              val isNodeSel = idx == selectedVectorNodeIndex
              val aPos = pathPointToScreen(primarySel, node.xFraction, node.yFraction, artboardLeft, artboardTop, effectiveScale)
              if (isNodeSel || abs(node.handleInDx) > 0.002f || abs(node.handleInDy) > 0.002f) {
                if (abs(node.handleInDx) > 0.002f || abs(node.handleInDy) > 0.002f) {
                  val inPos = pathPointToScreen(
                    primarySel,
                    node.xFraction + node.handleInDx,
                    node.yFraction + node.handleInDy,
                    artboardLeft,
                    artboardTop,
                    effectiveScale,
                  )
                  drawLine(ElectricIndigo, aPos, inPos, 1.5.dp.toPx())
                  drawCircle(Color.White, hRad, inPos)
                  drawCircle(ElectricIndigo, hRad, inPos, style = Stroke(2.dp.toPx()))
                }
              }
              if (isNodeSel || abs(node.handleOutDx) > 0.002f || abs(node.handleOutDy) > 0.002f) {
                if (abs(node.handleOutDx) > 0.002f || abs(node.handleOutDy) > 0.002f) {
                  val outPos = pathPointToScreen(
                    primarySel,
                    node.xFraction + node.handleOutDx,
                    node.yFraction + node.handleOutDy,
                    artboardLeft,
                    artboardTop,
                    effectiveScale,
                  )
                  drawLine(ElectricIndigo, aPos, outPos, 1.5.dp.toPx())
                  drawCircle(Color.White, hRad, outPos)
                  drawCircle(ElectricIndigo, hRad, outPos, style = Stroke(2.dp.toPx()))
                }
              }

              val fillColor = if (isNodeSel) ElectricIndigo else Color.White
              if (node.isSmooth) {
                drawCircle(fillColor, aRad, aPos)
                drawCircle(ElectricIndigo, aRad, aPos, style = Stroke(2.dp.toPx()))
              } else {
                drawRect(fillColor, Offset(aPos.x - aRad, aPos.y - aRad), Size(aRad * 2f, aRad * 2f))
                drawRect(ElectricIndigo, Offset(aPos.x - aRad, aPos.y - aRad), Size(aRad * 2f, aRad * 2f), style = Stroke(2.dp.toPx()))
              }
            }
          }
        }

        // Visual Bottom Rotate + Move Cross Handles below selection box (driven by stationary loop)
        if (!selectedList.all { it.isLocked }) {
          val knobCenterY =
            (unionMaxY + with(density) { 29.dp.toPx() }).coerceAtMost(
              viewportH - with(density) { 28.dp.toPx() }
            )
          val groupCenterX =
            ((unionMinX + unionMaxX) / 2f).coerceIn(
              with(density) { 54.dp.toPx() },
              (viewportW - with(density) { 54.dp.toPx() }).coerceAtLeast(60f),
            )
          val offsetHalf = with(density) { 22.dp.toPx() }
          val knobSizePx = with(density) { 32.dp.toPx() }

          if (selectedList.size == 1) {
            val rx = groupCenterX - offsetHalf - knobSizePx / 2f
            val ry = knobCenterY - knobSizePx / 2f
            Surface(
              modifier = Modifier.offset { IntOffset(rx.roundToInt(), ry.roundToInt()) }.size(32.dp),
              shape = CircleShape,
              color = Color.White,
              shadowElevation = 3.dp,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .border(1.dp, studioPalette.homeCardBorder, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.RotateRight,
                  contentDescription = "Rotate element",
                  tint = studioPalette.textPrimary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }

          val mx = (if (selectedList.size == 1) groupCenterX + offsetHalf else groupCenterX) - knobSizePx / 2f
          val my = knobCenterY - knobSizePx / 2f
          Surface(
            modifier = Modifier.offset { IntOffset(mx.roundToInt(), my.roundToInt()) }.size(32.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 3.dp,
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .border(1.dp, studioPalette.homeCardBorder, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.OpenWith,
                contentDescription = "Move selected",
                tint = studioPalette.textPrimary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }

      // 5. Rulers when grid is enabled
      if (showGrid) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val rulerThickness = 16.dp.toPx()
          drawRect(color = rulerBg, topLeft = Offset.Zero, size = Size(size.width, rulerThickness))
          drawRect(color = rulerBg, topLeft = Offset.Zero, size = Size(rulerThickness, size.height))
          val stepPx = 100f * effectiveScale
          if (stepPx >= 12f) {
            var tickX = artboardLeft
            while (tickX < size.width) {
              if (tickX >= rulerThickness) {
                drawLine(
                  color = rulerTickColor,
                  start = Offset(tickX, rulerThickness * 0.45f),
                  end = Offset(tickX, rulerThickness),
                  strokeWidth = 1.dp.toPx(),
                )
              }
              tickX += stepPx
            }
            var tickY = artboardTop
            while (tickY < size.height) {
              if (tickY >= rulerThickness) {
                drawLine(
                  color = rulerTickColor,
                  start = Offset(rulerThickness * 0.45f, tickY),
                  end = Offset(rulerThickness, tickY),
                  strokeWidth = 1.dp.toPx(),
                )
              }
              tickY += stepPx
            }
          }
        }
      }
    }

    // Non-scaled crisp Artboard labels for multi-artboard projects (tap to switch active artboard)
    if (design.pages.size > 1 && editingTextElementId == null) {
      val labelOffsetY = with(density) { 22.dp.toPx() }
      design.pages.forEachIndexed { idx, page ->
        val col = idx % gridCols
        val row = idx / gridCols
        val pLeft = gridLeft + col * (design.widthPx + artboardGapXDoc) * effectiveScale
        val pTop = gridTop + row * (design.heightPx + artboardGapYDoc) * effectiveScale
        val isActivePage = page.id == design.activePage.id
        val labelText = page.name.ifBlank { "Artboard ${idx + 1}" }
        Box(
          modifier =
            Modifier.offset {
              IntOffset(pLeft.roundToInt(), (pTop - labelOffsetY).roundToInt())
            }
              .clip(RoundedCornerShape(6.dp))
              .background(if (isActivePage) SoftAmberTop.copy(alpha = 0.92f) else Color.Transparent)
              .clickable { onSwitchPage(page.id) }
              .padding(horizontal = 6.dp, vertical = 2.dp)
              .testTag("artboard_label_$idx"),
        ) {
          Text(
            text = labelText,
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isActivePage) FontWeight.SemiBold else FontWeight.Medium,
              ),
            color = if (isActivePage) SoftActiveDark else Color(0xFF6B655B),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    val selectedListOverlay = selectedList

    // Sibling Overlay for Floating Action Pill + Live HUD Badge
    // Kept OUTSIDE the canvas pointerInput so tapping Edit/Duplicate/Delete/More is instant & race-free!
    if (selectedListOverlay.isNotEmpty() &&
      editingTextElementId == null &&
      activeBrush == null &&
      !isEraserActive &&
      activeToolMode != StudioToolMode.PEN &&
      activeToolMode != StudioToolMode.CURVATURE
    ) {
      val unionMinX = selectedListOverlay.minOf { artboardLeftPx + (it.x * effectiveScale).roundToInt() }.toFloat()
      val unionMinY = selectedListOverlay.minOf { artboardTopPx + (it.y * effectiveScale).roundToInt() }.toFloat()
      val unionMaxX = selectedListOverlay.maxOf { artboardLeftPx + ((it.x + it.width) * effectiveScale).roundToInt() }.toFloat()

      val minPillY = statusBarTopPx + with(density) { 68.dp.toPx() }
      val maxPillY = (viewportH - with(density) { 128.dp.toPx() }).coerceAtLeast(minPillY + 4f)
      val pillY = (unionMinY - with(density) { 54.dp.toPx() }).coerceIn(minPillY, maxPillY)
      val allLockedOverlay = selectedListOverlay.all { it.isLocked }
      val pillWidthEst =
        with(density) {
          if (allLockedOverlay) 82.dp.toPx() else 184.dp.toPx()
        }
      val pillX =
        ((unionMinX + unionMaxX) / 2f - pillWidthEst / 2f).coerceIn(
          with(density) { 10.dp.toPx() },
          (viewportW - pillWidthEst - with(density) { 10.dp.toPx() }).coerceAtLeast(12f),
        )

      var showFloatingMoreMenu by remember(selectedIds) { mutableStateOf(false) }
      var frozenPillPos by remember(selectedIds) { mutableStateOf<Offset?>(null) }
      val effectivePillPos =
        if (showFloatingMoreMenu && frozenPillPos != null) frozenPillPos!!
        else Offset(pillX, pillY)

      Box(
        modifier =
          Modifier.offset {
            IntOffset(effectivePillPos.x.roundToInt(), effectivePillPos.y.roundToInt())
          },
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.White,
          shadowElevation = 6.dp,
          tonalElevation = 0.dp,
          modifier =
            Modifier.matchParentSize()
              .padding(horizontal = 4.dp, vertical = 6.dp)
              .border(1.dp, studioPalette.homeCardBorder, RoundedCornerShape(999.dp)),
        ) {}

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy((-14).dp),
        ) {
          if (allLockedOverlay) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onOpenComment)
                  .testTag("floating_pill_comment"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Outlined.AddComment,
                contentDescription = "Add comment",
                tint = studioPalette.textPrimary,
                modifier = Modifier.size(19.dp),
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onToggleLock)
                  .testTag("floating_pill_unlock"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Outlined.Lock,
                contentDescription = "Unlock element",
                tint = IndigoDeep,
                modifier = Modifier.size(19.dp),
              )
            }
          } else {
            if (selectedListOverlay.size >= 2) {
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleGroup)
                    .testTag("floating_pill_group"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Outlined.GroupWork,
                  contentDescription = if (isGroupedSelection) "Ungroup" else "Group",
                  tint = IndigoDeep,
                  modifier = Modifier.size(19.dp),
                )
              }
            } else {
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenComment)
                    .testTag("floating_pill_comment"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.Outlined.AddComment,
                  contentDescription = "Add comment",
                  tint = studioPalette.textPrimary,
                  modifier = Modifier.size(19.dp),
                )
              }
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onToggleLock)
                  .testTag("floating_pill_lock"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Outlined.Lock,
                contentDescription = "Lock element",
                tint = studioPalette.textPrimary,
                modifier = Modifier.size(19.dp),
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onDuplicateSelected)
                  .testTag("floating_pill_duplicate"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Outlined.LibraryAdd,
                contentDescription = "Duplicate",
                tint = studioPalette.textPrimary,
                modifier = Modifier.size(19.dp),
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onDeleteSelected)
                  .testTag("floating_pill_delete"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Outlined.Delete,
                contentDescription = "Delete",
                tint = studioPalette.textPrimary,
                modifier = Modifier.size(19.dp),
              )
            }
            var showAlignSubmenu by remember(showFloatingMoreMenu) { mutableStateOf(false) }
            var lastTappedHAlign by remember(showFloatingMoreMenu, showAlignSubmenu) { mutableStateOf<AlignmentAction?>(null) }
            var lastTappedVAlign by remember(showFloatingMoreMenu, showAlignSubmenu) { mutableStateOf<AlignmentAction?>(null) }
            val selectedShapesOverlay = selectedListOverlay.filterIsInstance<ShapeElement>()
            val isShapeSelected = selectedShapesOverlay.isNotEmpty()
            val isFrameSelected = isShapeSelected && selectedShapesOverlay.all { it.isFrame }

            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(if (showFloatingMoreMenu) Color(0xFFE5E7EB) else Color.Transparent)
                  .clickable {
                    if (showFloatingMoreMenu) {
                      showFloatingMoreMenu = false
                      frozenPillPos = null
                    } else {
                      frozenPillPos = Offset(pillX, pillY)
                      showFloatingMoreMenu = true
                    }
                  }
                  .testTag("floating_pill_more"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Rounded.MoreHoriz,
                contentDescription = "More actions",
                tint = studioPalette.textPrimary,
                modifier = Modifier.size(19.dp),
              )

              DropdownMenu(
                expanded = showFloatingMoreMenu,
                onDismissRequest = {
                  showFloatingMoreMenu = false
                  frozenPillPos = null
                },
                offset = DpOffset(x = 0.dp, y = 8.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White,
                shadowElevation = 10.dp,
                tonalElevation = 0.dp,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.width(288.dp).testTag("floating_more_dropdown"),
              ) {
                FloatingMoreMenuRow(
                  icon = Icons.Outlined.ContentCopy,
                  label = "Copy",
                  shortcut = "Ctrl+C",
                  textColor = studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onCopySelected()
                  },
                )
                FloatingMoreMenuRow(
                  icon = Icons.Outlined.ContentPaste,
                  label = "Paste",
                  shortcut = "Ctrl+V",
                  enabled = canPaste,
                  textColor = studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onPasteClipboard()
                  },
                )
                FloatingMoreMenuRow(
                  icon = Icons.Outlined.LibraryAdd,
                  label = "Duplicate",
                  shortcut = "Ctrl+D",
                  textColor = studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onDuplicateSelected()
                  },
                )
                FloatingMoreMenuRow(
                  icon = Icons.Outlined.Delete,
                  label = "Delete",
                  shortcut = "DELETE",
                  textColor = studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onDeleteSelected()
                  },
                )
                FloatingMoreMenuRow(
                  icon = Icons.Rounded.SelectAll,
                  label = if (multiSelectMode) "Select multiple (Active)" else "Select multiple",
                  textColor = if (multiSelectMode) IndigoDeep else studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onToggleMultiSelect()
                  },
                )

                HorizontalDivider(
                  color = Color(0xFFF1F5F9),
                  modifier = Modifier.padding(vertical = 4.dp),
                )

                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 48.dp)
                      .clickable { showAlignSubmenu = !showAlignSubmenu }
                      .padding(horizontal = 14.dp, vertical = 9.dp)
                      .testTag("floating_more_align_to_page"),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  FloatingAlignPageIcon(
                    tint = studioPalette.textPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(12.dp))
                  Text(
                    text = "Align to page",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = studioPalette.textPrimary,
                    modifier = Modifier.weight(1f),
                  )
                  Icon(
                    imageVector =
                      if (showAlignSubmenu) Icons.Rounded.KeyboardArrowDown
                      else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Align options",
                    tint = studioPalette.textPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }

                AnimatedVisibility(visible = showAlignSubmenu) {
                  val alignRows =
                    listOf(
                      listOf(
                        AlignmentAction.LEFT to "Left",
                        AlignmentAction.CENTER_H to "Center",
                        AlignmentAction.RIGHT to "Right",
                      ),
                      listOf(
                        AlignmentAction.TOP to "Top",
                        AlignmentAction.MIDDLE_V to "Middle",
                        AlignmentAction.BOTTOM to "Bottom",
                      ),
                    )
                  Column(
                    modifier =
                      Modifier.fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    alignRows.forEach { rowItems ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        rowItems.forEach { (action, label) ->
                          val active =
                            when (action) {
                              AlignmentAction.LEFT,
                              AlignmentAction.CENTER_H,
                              AlignmentAction.RIGHT -> lastTappedHAlign == action
                              AlignmentAction.TOP,
                              AlignmentAction.MIDDLE_V,
                              AlignmentAction.BOTTOM -> lastTappedVAlign == action
                            }
                          Surface(
                            onClick = {
                              when (action) {
                                AlignmentAction.LEFT,
                                AlignmentAction.CENTER_H,
                                AlignmentAction.RIGHT -> lastTappedHAlign = action
                                AlignmentAction.TOP,
                                AlignmentAction.MIDDLE_V,
                                AlignmentAction.BOTTOM -> lastTappedVAlign = action
                              }
                              onAlignSelected(action)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) SoftAmberTop else Color.Transparent,
                            border = null,
                            modifier =
                              Modifier.weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("floating_more_align_${label.lowercase()}"),
                          ) {
                            Row(
                              modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                              verticalAlignment = Alignment.CenterVertically,
                              horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                            ) {
                              FloatingAlignPageIcon(
                                action = action,
                                tint = if (active) SoftActiveDark else studioPalette.textPrimary,
                                modifier = Modifier.size(15.dp),
                              )
                              Text(
                                text = label,
                                style =
                                  MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                  ),
                                color = if (active) SoftActiveDark else studioPalette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                              )
                            }
                          }
                        }
                      }
                    }
                  }
                }

                HorizontalDivider(
                  color = Color(0xFFF1F5F9),
                  modifier = Modifier.padding(vertical = 4.dp),
                )

                if (isShapeSelected) {
                  FloatingMoreMenuRow(
                    icon = Icons.Outlined.AddPhotoAlternate,
                    label = if (isFrameSelected) "Revert from frame" else "Change to frame",
                    textColor = studioPalette.textPrimary,
                    onClick = {
                      showFloatingMoreMenu = false
                      frozenPillPos = null
                      onChangeToFrame()
                    },
                  )
                }

                val isGroupedSel =
                  isGroupedSelection ||
                    (selectedListOverlay.any { it.groupId != null } &&
                      selectedListOverlay.map { it.groupId }.distinct().size == 1)
                FloatingMoreMenuRow(
                  icon = Icons.Outlined.GroupWork,
                  label = if (isGroupedSel) "Ungroup" else "Group",
                  shortcut = "Ctrl+G",
                  enabled = isGroupedSel || selectedListOverlay.size >= 2,
                  textColor = studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onToggleGroup()
                  },
                )
                FloatingMoreMenuRow(
                  icon = if (allLockedOverlay) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                  label = if (allLockedOverlay) "Unlock" else "Lock",
                  shortcut = "Alt+Shift+L",
                  textColor = studioPalette.textPrimary,
                  onClick = {
                    showFloatingMoreMenu = false
                    frozenPillPos = null
                    onToggleLock()
                  },
                )
              }
            }
          }
        }
      }
    }

    val mStartOverlay = marqueeStartScreen
    val mEndOverlay = marqueeEndScreen
    if (mStartOverlay != null && mEndOverlay != null) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val left = min(mStartOverlay.x, mEndOverlay.x)
        val top = min(mStartOverlay.y, mEndOverlay.y)
        val w = abs(mEndOverlay.x - mStartOverlay.x)
        val h = abs(mEndOverlay.y - mStartOverlay.y)
        drawRect(
          color = Color(0xFF7B61FF).copy(alpha = 0.14f),
          topLeft = Offset(left, top),
          size = Size(w, h),
        )
        drawRect(
          color = Color(0xFF7B61FF),
          topLeft = Offset(left, top),
          size = Size(w, h),
          style = Stroke(width = 2.dp.toPx(), pathEffect = selectionDashEffect),
        )
      }
    }

    if (activeToolMode == StudioToolMode.WIDTH_TOOL) {
      val widthPath = selectedList.lastOrNull() as? VectorPathElement
      if (widthPath != null && widthPath.nodes.size >= 2 && widthPath.widthProfile.isNotEmpty()) {
        val samples =
          remember(widthPath.id, widthPath.nodes, widthPath.isClosed, widthPath.width, widthPath.height) {
            VariableWidthHelper.sampleCenterline(
              widthPath.nodes,
              widthPath.isClosed,
              widthPath.width,
              widthPath.height,
              stepsPerSegment = 18,
            )
          }
        if (samples.isNotEmpty()) {
          val cxW = widthPath.x + widthPath.width * 0.5f
          val cyW = widthPath.y + widthPath.height * 0.5f
          val radNegW = Math.toRadians((-widthPath.rotationDeg).toDouble())
          val cosRW = cos(radNegW).toFloat()
          val sinRW = sin(radNegW).toFloat()
          Canvas(modifier = Modifier.fillMaxSize()) {
            widthPath.widthProfile.forEach { pt ->
              val s = samples.minByOrNull { kotlin.math.abs(it.t - pt.t) } ?: return@forEach
              val ax = cxW + (((widthPath.x + s.x) - cxW) * cosRW + ((widthPath.y + s.y) - cyW) * sinRW)
              val ay = cyW + (-((widthPath.x + s.x) - cxW) * sinRW + ((widthPath.y + s.y) - cyW) * cosRW)
              val sc = Offset(artboardLeft + ax * effectiveScale, artboardTop + ay * effectiveScale)
              drawCircle(color = Color.White, radius = 5.dp.toPx(), center = sc)
              drawCircle(color = Color(0xFF4F46E5), radius = 3.5.dp.toPx(), center = sc)
            }
          }
        }
      }
    }

    val widthGuide = widthToolGuide
    if (widthGuide != null && activeToolMode == StudioToolMode.WIDTH_TOOL) {
      val (cPos, leftPos, rightPos) = widthGuide
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawLine(
          color = Color.White,
          start = leftPos,
          end = rightPos,
          strokeWidth = 4.dp.toPx(),
        )
        drawLine(
          color = Color(0xFF4F46E5),
          start = leftPos,
          end = rightPos,
          strokeWidth = 2.2.dp.toPx(),
        )
        drawCircle(color = Color.White, radius = 7.dp.toPx(), center = leftPos)
        drawCircle(color = Color(0xFF4F46E5), radius = 7.dp.toPx(), center = leftPos, style = Stroke(width = 2.2.dp.toPx()))
        drawCircle(color = Color.White, radius = 7.dp.toPx(), center = rightPos)
        drawCircle(color = Color(0xFF4F46E5), radius = 7.dp.toPx(), center = rightPos, style = Stroke(width = 2.2.dp.toPx()))
        drawCircle(color = Color(0xFF4F46E5), radius = 5.dp.toPx(), center = cPos)
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = cPos, style = Stroke(width = 1.6.dp.toPx()))
      }
    }

    // Illustrator-style interactive Gradient Tool overlay (linear/radial line + stops + midpoint diamonds, or freeform points)
    if (activeToolMode == StudioToolMode.GRADIENT_TOOL) {
      val gradEl = selectedList.lastOrNull()?.takeIf { !it.isLocked && isGradientCapableElement(it) }
      val gradData = gradEl?.let { extractElementGradientData(it) }
      if (gradEl != null && gradData != null) {
        val stops = gradData.stops
        val vec = gradData.vector
        val gradType = gradData.gradientType
        val isRadial = gradData.isRadial
        val points = gradData.points
        Canvas(modifier = Modifier.fillMaxSize()) {
          val elW = gradEl.width.coerceAtLeast(1f)
          val elH = gradEl.height.coerceAtLeast(1f)
          val pivot = Offset(
            artboardLeft + (gradEl.x + elW * 0.5f) * effectiveScale,
            artboardTop + (gradEl.y + elH * 0.5f) * effectiveScale,
          )
          rotate(degrees = gradEl.rotationDeg, pivot = pivot) {
            if (gradType == "free") {
              val selPtIdx = selectedGradientStopIndex.coerceIn(0, (points.size - 1).coerceAtLeast(0))
              points.forEachIndexed { idx, pt ->
                val isSel = idx == selPtIdx
                val center = Offset(
                  artboardLeft + (gradEl.x + pt.x * elW) * effectiveScale,
                  artboardTop + (gradEl.y + pt.y * elH) * effectiveScale,
                )
                val r = 10.dp.toPx()
                drawCircle(
                  color = Color.Black.copy(alpha = 0.24f),
                  radius = r + 3.dp.toPx(),
                  center = center + Offset(0f, 1.5.dp.toPx()),
                )
                drawCircle(
                  color = Color.White,
                  radius = r + 2.5.dp.toPx(),
                  center = center,
                )
                drawCircle(
                  color = parseHexColor(pt.colorHex).copy(alpha = (pt.alpha / 100f).coerceIn(0.18f, 1f)),
                  radius = r,
                  center = center,
                )
                drawCircle(
                  color = if (isSel) Color(0xFF7D2AE8) else Color(0xFF111827).copy(alpha = 0.7f),
                  radius = r + if (isSel) 2.5.dp.toPx() else 0.5.dp.toPx(),
                  center = center,
                  style = Stroke(width = if (isSel) 3.dp.toPx() else 1.2.dp.toPx()),
                )
              }
            } else {
              val selStopIdx = selectedGradientStopIndex.coerceIn(0, stops.lastIndex)
              val a = Offset(
                artboardLeft + (gradEl.x + vec[0] * elW) * effectiveScale,
                artboardTop + (gradEl.y + vec[1] * elH) * effectiveScale,
              )
              val b = Offset(
                artboardLeft + (gradEl.x + vec[2] * elW) * effectiveScale,
                artboardTop + (gradEl.y + vec[3] * elH) * effectiveScale,
              )
              if (isRadial) {
                val radiusPx = kotlin.math.hypot(b.x - a.x, b.y - a.y)
                if (radiusPx > 4f) {
                  drawCircle(
                    color = Color.White.copy(alpha = 0.7f),
                    radius = radiusPx,
                    center = a,
                    style = Stroke(width = 2.6.dp.toPx(), pathEffect = selectionDashEffect),
                  )
                  drawCircle(
                    color = Color(0xFF1F2937).copy(alpha = 0.55f),
                    radius = radiusPx,
                    center = a,
                    style = Stroke(width = 1.2.dp.toPx(), pathEffect = selectionDashEffect),
                  )
                }
              }
              // High-contrast dual-stroke gradient axis line
              drawLine(
                color = Color.White,
                start = a,
                end = b,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
              )
              drawLine(
                color = Color(0xFF1F2937),
                start = a,
                end = b,
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round,
              )
              // Midpoint white diamonds (rotated 45°) between adjacent stops
              val diamondHalf = 5.dp.toPx()
              val diamondSize = Size(diamondHalf * 2f, diamondHalf * 2f)
              for (i in 0 until stops.lastIndex) {
                val aStop = stops[i]
                val bStop = stops[i + 1]
                val mo = aStop.offset + (bStop.offset - aStop.offset) * aStop.midpoint
                val mc = Offset(
                  a.x + (b.x - a.x) * mo,
                  a.y + (b.y - a.y) * mo,
                )
                rotate(degrees = 45f, pivot = mc) {
                  drawRect(
                    color = Color.Black.copy(alpha = 0.18f),
                    topLeft = Offset(mc.x - diamondHalf, mc.y - diamondHalf + 1.dp.toPx()),
                    size = diamondSize,
                  )
                  drawRect(
                    color = Color.White,
                    topLeft = Offset(mc.x - diamondHalf, mc.y - diamondHalf),
                    size = diamondSize,
                  )
                  drawRect(
                    color = Color(0xFF1F2937),
                    topLeft = Offset(mc.x - diamondHalf, mc.y - diamondHalf),
                    size = diamondSize,
                    style = Stroke(width = 1.4.dp.toPx()),
                  )
                }
              }
              // Colored draggable stop handles
              stops.forEachIndexed { idx, st ->
                val isEnd = idx == 0 || idx == stops.lastIndex
                val isSel = idx == selStopIdx
                val center = Offset(
                  a.x + (b.x - a.x) * st.offset,
                  a.y + (b.y - a.y) * st.offset,
                )
                val r = (if (isEnd) 11.dp else 8.5.dp).toPx()
                drawCircle(
                  color = Color.Black.copy(alpha = 0.22f),
                  radius = r + 3.dp.toPx(),
                  center = center + Offset(0f, 1.5.dp.toPx()),
                )
                drawCircle(
                  color = Color.White,
                  radius = r + 2.5.dp.toPx(),
                  center = center,
                )
                drawCircle(
                  color = parseHexColor(st.colorHex).copy(alpha = (st.alpha / 100f).coerceIn(0.18f, 1f)),
                  radius = r,
                  center = center,
                )
                drawCircle(
                  color = if (isSel) Color(0xFF7D2AE8) else Color(0xFF111827).copy(alpha = 0.65f),
                  radius = r + if (isSel) 2.5.dp.toPx() else 0.5.dp.toPx(),
                  center = center,
                  style = Stroke(width = if (isSel) 3.dp.toPx() else 1.2.dp.toPx()),
                )
              }
            }
          }
        }
      }
    }

    val liquifyPosOverlay = liquifyBrushScreenPos
    if (liquifyPosOverlay != null && activeToolMode.isLiquifyTool && liquifyShowBrushSize) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val topLeft = Offset(liquifyPosOverlay.x - liquifyRxPx, liquifyPosOverlay.y - liquifyRyPx)
        val ovalSize = Size(liquifyRxPx * 2f, liquifyRyPx * 2f)
        rotate(degrees = liquifyBrushAngleDeg, pivot = liquifyPosOverlay) {
          drawOval(
            color = Color(0xFF7B61FF).copy(alpha = 0.08f),
            topLeft = topLeft,
            size = ovalSize,
          )
          // High-contrast white outer halo so brush ring stays visible around a finger on any background
          drawOval(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = topLeft,
            size = ovalSize,
            style = Stroke(width = 3.2.dp.toPx()),
          )
          drawOval(
            color = Color(0xFF1F2937).copy(alpha = 0.9f),
            topLeft = topLeft,
            size = ovalSize,
            style = Stroke(width = 1.8.dp.toPx(), pathEffect = selectionDashEffect),
          )
          drawOval(
            color = Color(0xFF7B61FF).copy(alpha = 0.95f),
            topLeft = topLeft,
            size = ovalSize,
            style = Stroke(width = 1.2.dp.toPx()),
          )
        }
        val crossArm = 7.dp.toPx()
        drawLine(
          color = Color.White,
          start = Offset(liquifyPosOverlay.x - crossArm, liquifyPosOverlay.y),
          end = Offset(liquifyPosOverlay.x + crossArm, liquifyPosOverlay.y),
          strokeWidth = 3.2.dp.toPx(),
        )
        drawLine(
          color = Color.White,
          start = Offset(liquifyPosOverlay.x, liquifyPosOverlay.y - crossArm),
          end = Offset(liquifyPosOverlay.x, liquifyPosOverlay.y + crossArm),
          strokeWidth = 3.2.dp.toPx(),
        )
        drawLine(
          color = Color(0xFF111827),
          start = Offset(liquifyPosOverlay.x - crossArm, liquifyPosOverlay.y),
          end = Offset(liquifyPosOverlay.x + crossArm, liquifyPosOverlay.y),
          strokeWidth = 1.6.dp.toPx(),
        )
        drawLine(
          color = Color(0xFF111827),
          start = Offset(liquifyPosOverlay.x, liquifyPosOverlay.y - crossArm),
          end = Offset(liquifyPosOverlay.x, liquifyPosOverlay.y + crossArm),
          strokeWidth = 1.6.dp.toPx(),
        )
      }
    }

    val dropperPos = eyedropperLoupePos
    val dropperHex = eyedropperLoupeHex
    if (dropperPos != null && activeToolMode == StudioToolMode.EYEDROPPER) {
      val sampledColor = if (!dropperHex.isNullOrBlank()) parseHexColor(dropperHex) else Color.White
      val loupeSizeDp = 56.dp
      val loupeOffsetY = with(density) { 82.dp.toPx() }
      val halfLoupePx = with(density) { (loupeSizeDp / 2).toPx() }
      val loupeCenterX = dropperPos.x.coerceIn(halfLoupePx + 8f, (viewportW - halfLoupePx - 8f).coerceAtLeast(halfLoupePx + 8f))
      val loupeCenterY = (dropperPos.y - loupeOffsetY).coerceIn(statusBarTopPx + halfLoupePx + 12f, (viewportH - halfLoupePx - 12f).coerceAtLeast(halfLoupePx + 12f))

      Canvas(modifier = Modifier.fillMaxSize()) {
        // Crosshair ring at exact pixel sampling point under finger
        val ringR = 11.dp.toPx()
        drawCircle(color = Color.White, radius = ringR + 1.5.dp.toPx(), center = dropperPos, style = Stroke(width = 3.dp.toPx()))
        drawCircle(color = Color(0xFF111827), radius = ringR, center = dropperPos, style = Stroke(width = 1.5.dp.toPx()))
        drawCircle(color = sampledColor, radius = 3.5.dp.toPx(), center = dropperPos)
        // Elevated floating color loupe ring
        val loupeCenter = Offset(loupeCenterX, loupeCenterY)
        val loupeR = halfLoupePx
        drawCircle(color = Color.Black.copy(alpha = 0.22f), radius = loupeR + 2.dp.toPx(), center = loupeCenter + Offset(0f, 3.dp.toPx()))
        drawCircle(color = Color.White, radius = loupeR, center = loupeCenter)
        drawCircle(color = sampledColor, radius = loupeR - 5.dp.toPx(), center = loupeCenter)
        drawCircle(color = Color(0xFF1F2937).copy(alpha = 0.65f), radius = loupeR, center = loupeCenter, style = Stroke(width = 1.5.dp.toPx()))
      }

      if (!dropperHex.isNullOrBlank()) {
        val badgeWidthPx = with(density) { 78.dp.toPx() }
        val badgeLeftPx = (loupeCenterX - badgeWidthPx / 2f).coerceIn(8f, (viewportW - badgeWidthPx - 8f).coerceAtLeast(8f))
        val badgeTopPx = (loupeCenterY + halfLoupePx + with(density) { 6.dp.toPx() }).coerceAtMost(viewportH - with(density) { 36.dp.toPx() })
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFF111827).copy(alpha = 0.90f),
          modifier =
            Modifier.offset {
              IntOffset(badgeLeftPx.roundToInt(), badgeTopPx.roundToInt())
            },
        ) {
          Text(
            text = dropperHex,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    }

    val editingTextEl =
      editingTextElementId?.let { editId ->
        design.activePage.elements.firstOrNull { it.id == editId } as? TextElement
      }
    if (editingTextEl != null) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .pointerInput(editingTextEl.id) {
              detectTapGestures { latestOnInlineTextDone() }
            }
            .testTag("inline_canvas_text_backdrop")
      )
      InlineCanvasTextOverlay(
        element = editingTextEl,
        artboardLeft = artboardLeft,
        artboardTop = artboardTop,
        effectiveScale = effectiveScale,
        viewportWidthPx = viewportW,
        onTextChange = { updated -> onInlineTextChange(editingTextEl.id, updated) },
        onSelectionChange = { s, e -> onInlineTextSelectionChange(editingTextEl.id, s, e) },
      )
    }

    val hudText = liveResizeBadge ?: rotatingAngleBadge?.let { "$it°" }
    hudText?.let { text ->
      Surface(
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp),
        shape = RoundedCornerShape(999.dp),
        color = Color(0xFF111827),
        shadowElevation = 4.dp,
      ) {
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun InlineCanvasTextOverlay(
  element: TextElement,
  artboardLeft: Float,
  artboardTop: Float,
  effectiveScale: Float,
  viewportWidthPx: Float,
  onTextChange: (String) -> Unit,
  onSelectionChange: (Int, Int) -> Unit = { _, _ -> },
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val focusRequester = remember(element.id) { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  var textFieldValue by remember(element.id) {
    mutableStateOf(
      TextFieldValue(
        text = element.text,
        selection = TextRange(element.text.length),
      )
    )
  }

  // Sync external updates (such as Undo/Redo) without disturbing active IME composing spans (critical for Bangla).
  LaunchedEffect(element.text) {
    if (element.text != textFieldValue.text) {
      textFieldValue =
        TextFieldValue(
          text = element.text,
          selection = TextRange(element.text.length),
        )
    }
  }

  LaunchedEffect(element.id) {
    delay(40L)
    runCatching { focusRequester.requestFocus() }
    keyboardController?.show()
  }

  val spanSizeVisualTransformation =
    remember(element.fontSizeSpans, element.fontSizeSp, effectiveScale, density, element.textPosition) {
      val posScaleLocal = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
      val spans = element.fontSizeSpans
      if (spans.isEmpty()) {
        androidx.compose.ui.text.input.VisualTransformation.None
      } else {
        androidx.compose.ui.text.input.VisualTransformation { text ->
          val annotated =
            androidx.compose.ui.text.buildAnnotatedString {
              append(text.text)
              for (sp in spans) {
                val s = sp.start.coerceIn(0, text.text.length)
                val e = sp.end.coerceIn(0, text.text.length)
                if (e > s) {
                  val px = (sp.fontSizeSp * effectiveScale * posScaleLocal).coerceAtLeast(10f)
                  val spUnit = with(density) { px.toSp() }
                  addStyle(androidx.compose.ui.text.SpanStyle(fontSize = spUnit), s, e)
                }
              }
            }
          androidx.compose.ui.text.input.TransformedText(
            annotated,
            androidx.compose.ui.text.input.OffsetMapping.Identity,
          )
        }
      }
    }

  val resolvedFamily = remember(context, element.fontFamilyKey) {
    StudioFonts.resolveComposeFontFamily(context, element.fontFamilyKey)
  }
  val hasBangla = remember(element.text) {
    element.text.any { ch -> ch in '\u0980'..'\u09FF' }
  }
  val posScale = if (element.textPosition == TextPositionMode.NORMAL) 1f else 0.70f
  val fontSizeSp = with(density) { (element.fontSizeSp * effectiveScale * posScale).coerceAtLeast(10f).toSp() }
  val isSingleLinePoint = !element.isTextBox && element.backgroundColorHex.isNullOrBlank() && !element.text.contains('\n')
  val lineHeightSp =
    if (isSingleLinePoint) TextUnit.Unspecified
    else with(density) { (element.fontSizeSp * element.lineHeightMultiplier * effectiveScale).coerceAtLeast(12f).toSp() }
  val letterSpacingSp =
    if (hasBangla || abs(element.letterSpacingEm) < 0.001f) TextUnit.Unspecified
    else with(density) { (element.fontSizeSp * element.letterSpacingEm * effectiveScale).toSp() }

  val textDecoration =
    when {
      element.isUnderline && element.isStrikethrough ->
        TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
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
  val textColor = parseHexColor(element.colorHex, Color(0xFF0F172A))
  val cursorColor = Color(0xFF4F46E5)

  val textStyle =
    TextStyle(
      fontFamily = resolvedFamily,
      fontSize = fontSizeSp,
      fontWeight = if (element.isBold) FontWeight.Bold else FontWeight.Normal,
      fontStyle = if (element.isItalic) FontStyle.Italic else FontStyle.Normal,
      textDecoration = textDecoration,
      textAlign = align,
      lineHeight = lineHeightSp,
      letterSpacing = letterSpacingSp,
      baselineShift = baselineShift,
      color = textColor,
      platformStyle = PlatformTextStyle(includeFontPadding = false),
    )

  val autoBgColor =
    when {
      !element.backgroundColorHex.isNullOrBlank() -> parseHexColor(element.backgroundColorHex, Color.Transparent)
      element.effect == ElementEffect.BACKGROUND -> Color(0xFFEEF2FF)
      else -> null
    }
  val bgCorner = (element.backgroundCornerRadiusDp * effectiveScale).coerceAtLeast(0f).dp
  val padH = if (autoBgColor != null) (12f * effectiveScale).coerceAtLeast(4f).dp else 0.dp
  val padV = if (autoBgColor != null) (6f * effectiveScale).coerceAtLeast(2f).dp else 0.dp
  val stretchXAbs = abs(element.stretchX).coerceIn(0.15f, 8f)
  val stretchYAbs = abs(element.stretchY).coerceIn(0.15f, 8f)

  val boxLeftPx = artboardLeft + element.x * effectiveScale
  val boxTopPx = artboardTop + element.y * effectiveScale
  val boxWPx = (element.width * effectiveScale).coerceAtLeast(8f)
  val boxHPx = (element.height * effectiveScale).coerceAtLeast(8f)
  val minPointWidthDp = 4.dp
  val maxViewportWidthDp = with(density) { ((viewportWidthPx - 24f) / stretchXAbs).coerceAtLeast(80f).toDp() }
  val boxWDp = with(density) { boxWPx.toDp() }
  val boxHDp = with(density) { boxHPx.toDp() }
  val natBoxWDp = with(density) { (boxWPx / stretchXAbs).coerceAtLeast(4f).toDp() }
  val natBoxHDp = with(density) { (boxHPx / stretchYAbs).coerceAtLeast(4f).toDp() }

  val centerAlign =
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

  val borderColor = Color(0xFF64748B).copy(alpha = 0.72f)
  val borderModifier =
    if (autoBgColor != null) {
      Modifier
        .background(autoBgColor, RoundedCornerShape(bgCorner))
        .border(1.dp, borderColor, RoundedCornerShape(bgCorner))
    } else {
      Modifier
        .background(Color.White.copy(alpha = 0.04f))
        .border(1.dp, borderColor)
    }

  Box(
    modifier =
      Modifier.offset { IntOffset(boxLeftPx.roundToInt(), boxTopPx.roundToInt()) }
        .size(width = boxWDp, height = boxHDp)
        .graphicsLayer {
          rotationZ = element.rotationDeg
          scaleX = (if (element.flipX) -1f else 1f) * stretchXAbs
          scaleY = (if (element.flipY) -1f else 1f) * stretchYAbs
          alpha = element.opacity
        },
    contentAlignment = if (element.isTextBox) centerAlign else Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .wrapContentSize(align = if (element.isTextBox) centerAlign else Alignment.Center, unbounded = true)
          .then(
            if (element.isTextBox) {
              Modifier.size(width = natBoxWDp, height = natBoxHDp)
            } else {
              Modifier
                .widthIn(min = minPointWidthDp, max = maxViewportWidthDp)
                .wrapContentHeight(unbounded = true)
            }
          )
          .then(borderModifier)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
              runCatching { focusRequester.requestFocus() }
              keyboardController?.show()
            },
          )
          .padding(horizontal = padH, vertical = padV)
          .testTag("inline_canvas_text_box"),
      contentAlignment = if (element.isTextBox) centerAlign else Alignment.Center,
    ) {
      BasicTextField(
        value = textFieldValue,
        onValueChange = { next ->
          val selChanged = next.selection != textFieldValue.selection
          textFieldValue = next
          if (selChanged) {
            onSelectionChange(next.selection.start, next.selection.end)
          }
          if (next.text != element.text) {
            onTextChange(next.text)
          }
        },
        textStyle = textStyle,
        visualTransformation = spanSizeVisualTransformation,
        cursorBrush = SolidColor(cursorColor),
        singleLine = false,
        modifier =
          Modifier
            .then(
              if (element.isTextBox) Modifier.fillMaxWidth()
              else Modifier.widthIn(min = minPointWidthDp)
            )
            .focusRequester(focusRequester)
            .testTag("inline_text_input"),
      )
    }
  }
}

@Composable
private fun SelectionHandlesVisualOverlay(
  rotationDeg: Float,
  screenLeft: Float,
  screenTop: Float,
  screenW: Float,
  screenH: Float,
) {
  val density = LocalDensity.current
  val cornerHalfPx = with(density) { 4.dp.toPx() }
  val pillLongHalfPx = with(density) { 8.5.dp.toPx() }
  val pillShortHalfPx = with(density) { 2.75.dp.toPx() }

  Box(
    modifier =
      Modifier.offset { IntOffset(screenLeft.roundToInt(), screenTop.roundToInt()) }
        .size(
          width = with(density) { screenW.toDp() },
          height = with(density) { screenH.toDp() },
        )
        .graphicsLayer { rotationZ = rotationDeg }
  ) {
    val handles =
      listOf(
        ResizeHandle.TOP_LEFT to Offset(0f, 0f),
        ResizeHandle.TOP_CENTER to Offset(screenW / 2f, 0f),
        ResizeHandle.TOP_RIGHT to Offset(screenW, 0f),
        ResizeHandle.MIDDLE_LEFT to Offset(0f, screenH / 2f),
        ResizeHandle.MIDDLE_RIGHT to Offset(screenW, screenH / 2f),
        ResizeHandle.BOTTOM_LEFT to Offset(0f, screenH),
        ResizeHandle.BOTTOM_CENTER to Offset(screenW / 2f, screenH),
        ResizeHandle.BOTTOM_RIGHT to Offset(screenW, screenH),
      )

    handles.forEach { (handle, pos) ->
      val isCorner =
        handle == ResizeHandle.TOP_LEFT ||
          handle == ResizeHandle.TOP_RIGHT ||
          handle == ResizeHandle.BOTTOM_LEFT ||
          handle == ResizeHandle.BOTTOM_RIGHT
      val isHorizontalPill =
        handle == ResizeHandle.TOP_CENTER || handle == ResizeHandle.BOTTOM_CENTER

      val wDp =
        when {
          isCorner -> 8.dp
          isHorizontalPill -> 17.dp
          else -> 5.5.dp
        }
      val hDp =
        when {
          isCorner -> 8.dp
          isHorizontalPill -> 5.5.dp
          else -> 17.dp
        }
      val halfW =
        when {
          isCorner -> cornerHalfPx
          isHorizontalPill -> pillLongHalfPx
          else -> pillShortHalfPx
        }
      val halfH =
        when {
          isCorner -> cornerHalfPx
          isHorizontalPill -> pillShortHalfPx
          else -> pillLongHalfPx
        }
      Box(
        modifier =
          Modifier.offset {
              IntOffset((pos.x - halfW).roundToInt(), (pos.y - halfH).roundToInt())
            }
            .size(width = wDp, height = hDp)
            .shadow(1.5.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.1.dp, Color(0xFF94A3B8), CircleShape)
      )
    }
  }
}

private fun pathPointToScreen(
  pathEl: VectorPathElement,
  xFraction: Float,
  yFraction: Float,
  artboardLeft: Float,
  artboardTop: Float,
  scale: Float,
): Offset {
  val artX = pathEl.x + xFraction * pathEl.width
  val artY = pathEl.y + yFraction * pathEl.height
  val cx = pathEl.x + pathEl.width / 2f
  val cy = pathEl.y + pathEl.height / 2f
  val rad = Math.toRadians(pathEl.rotationDeg.toDouble())
  val rx = cx + ((artX - cx) * cos(rad) - (artY - cy) * sin(rad)).toFloat()
  val ry = cy + ((artX - cx) * sin(rad) + (artY - cy) * cos(rad)).toFloat()
  return Offset(artboardLeft + rx * scale, artboardTop + ry * scale)
}

private fun screenToElementArtboard(
  element: CanvasElement,
  screenPos: Offset,
  artboardLeft: Float,
  artboardTop: Float,
  scale: Float,
): Offset {
  val artX = (screenPos.x - artboardLeft) / scale
  val artY = (screenPos.y - artboardTop) / scale
  if (abs(element.rotationDeg) < 0.05f) return Offset(artX, artY)
  val cx = element.x + element.width / 2f
  val cy = element.y + element.height / 2f
  val dx = artX - cx
  val dy = artY - cy
  val rad = Math.toRadians((-element.rotationDeg).toDouble())
  return Offset(
    cx + (dx * cos(rad) - dy * sin(rad)).toFloat(),
    cy + (dx * sin(rad) + dy * cos(rad)).toFloat(),
  )
}

private fun hitTestDraftNode(
  nodes: List<DraftVectorNode>,
  tapViewport: Offset,
  artboardLeft: Float,
  artboardTop: Float,
  scale: Float,
  radiusPx: Float,
): Int {
  for (i in nodes.indices.reversed()) {
    val n = nodes[i]
    val sx = artboardLeft + n.x * scale
    val sy = artboardTop + n.y * scale
    if ((tapViewport - Offset(sx, sy)).getDistance() <= radiusPx) return i
  }
  return -1
}

private fun hitTestResizeHandle(
  element: CanvasElement,
  tapViewport: Offset,
  artboardLeft: Float,
  artboardTop: Float,
  scale: Float,
  radiusPx: Float,
): ResizeHandle? =
  hitTestBoxResizeHandle(
    cx = element.x + element.width / 2f,
    cy = element.y + element.height / 2f,
    width = element.width,
    height = element.height,
    rotationDeg = element.rotationDeg,
    tapViewport = tapViewport,
    artboardLeft = artboardLeft,
    artboardTop = artboardTop,
    scale = scale,
    radiusPx = radiusPx,
  )

private fun hitTestBoxResizeHandle(
  cx: Float,
  cy: Float,
  width: Float,
  height: Float,
  rotationDeg: Float,
  tapViewport: Offset,
  artboardLeft: Float,
  artboardTop: Float,
  scale: Float,
  radiusPx: Float,
): ResizeHandle? {
  val rad = Math.toRadians(rotationDeg.toDouble())
  val hw = width / 2f
  val hh = height / 2f

  val localHandles =
    listOf(
      ResizeHandle.TOP_LEFT to Offset(-hw, -hh),
      ResizeHandle.TOP_CENTER to Offset(0f, -hh),
      ResizeHandle.TOP_RIGHT to Offset(hw, -hh),
      ResizeHandle.MIDDLE_LEFT to Offset(-hw, 0f),
      ResizeHandle.MIDDLE_RIGHT to Offset(hw, 0f),
      ResizeHandle.BOTTOM_LEFT to Offset(-hw, hh),
      ResizeHandle.BOTTOM_CENTER to Offset(0f, hh),
      ResizeHandle.BOTTOM_RIGHT to Offset(hw, hh),
    )

  var bestHandle: ResizeHandle? = null
  var bestDist = radiusPx
  for ((handle, local) in localHandles) {
    val rx = cx + (local.x * cos(rad) - local.y * sin(rad)).toFloat()
    val ry = cy + (local.x * sin(rad) + local.y * cos(rad)).toFloat()
    val screen = Offset(artboardLeft + rx * scale, artboardTop + ry * scale)
    val d = (tapViewport - screen).getDistance()
    if (d <= bestDist) {
      bestDist = d
      bestHandle = handle
    }
  }
  return bestHandle
}

private fun hitTestElement(
  elements: List<CanvasElement>,
  tapViewport: Offset,
  artboardLeft: Float,
  artboardTop: Float,
  scale: Float,
): CanvasElement? {
  val artX = (tapViewport.x - artboardLeft) / scale
  val artY = (tapViewport.y - artboardTop) / scale

  fun matches(el: CanvasElement): Boolean {
    if (!el.isVisible) return false
    val cx = el.x + el.width / 2f
    val cy = el.y + el.height / 2f
    val dx = artX - cx
    val dy = artY - cy
    val rad = Math.toRadians((-el.rotationDeg).toDouble())
    val localX = cx + (dx * cos(rad) - dy * sin(rad)).toFloat()
    val localY = cy + (dx * sin(rad) + dy * cos(rad)).toFloat()
    return localX in (el.x - 10f / scale)..(el.x + el.width + 10f / scale) &&
      localY in (el.y - 10f / scale)..(el.y + el.height + 10f / scale)
  }

  // Pass 1: Prioritize unlocked elements so locking a covering element lets you select/move items behind it
  val unlockedHit = elements.asReversed().firstOrNull { !it.isLocked && matches(it) }
  if (unlockedHit != null) return unlockedHit

  // Pass 2: Fall back to locked elements only when no unlocked element is underneath
  return elements.asReversed().firstOrNull { it.isLocked && matches(it) }
}

@Composable
private fun FloatingMoreMenuRow(
  icon: ImageVector,
  label: String,
  shortcut: String? = null,
  enabled: Boolean = true,
  textColor: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .alpha(if (enabled) 1f else 0.42f)
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 9.dp)
        .testTag("floating_more_${label.lowercase().replace(" ", "_")}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = textColor,
      modifier = Modifier.size(18.dp),
    )
    Spacer(Modifier.width(12.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
      color = textColor,
      modifier = Modifier.weight(1f),
    )
    if (shortcut != null) {
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFF3F4F6),
      ) {
        Text(
          text = shortcut,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
          ),
          color = Color(0xFF4B5563),
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
      }
    }
  }
}

@Composable
private fun FloatingAlignPageIcon(
  action: AlignmentAction = AlignmentAction.LEFT,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeW = (w * 0.09f).coerceAtLeast(1.4f)
    val stroke = Stroke(width = strokeW)
    val r = CornerRadius(w * 0.1f, w * 0.1f)
    when (action) {
      AlignmentAction.LEFT -> {
        drawLine(tint, Offset(w * 0.14f, h * 0.12f), Offset(w * 0.14f, h * 0.88f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.28f, h * 0.22f), Size(w * 0.58f, h * 0.22f), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.28f, h * 0.56f), Size(w * 0.38f, h * 0.22f), r, style = stroke)
      }
      AlignmentAction.CENTER_H -> {
        drawLine(tint, Offset(w * 0.50f, h * 0.08f), Offset(w * 0.50f, h * 0.22f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.44f), Offset(w * 0.50f, h * 0.56f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.50f, h * 0.92f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.22f), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.27f, h * 0.56f), Size(w * 0.46f, h * 0.22f), r, style = stroke)
      }
      AlignmentAction.RIGHT -> {
        drawLine(tint, Offset(w * 0.86f, h * 0.12f), Offset(w * 0.86f, h * 0.88f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.58f, h * 0.22f), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.34f, h * 0.56f), Size(w * 0.38f, h * 0.22f), r, style = stroke)
      }
      AlignmentAction.TOP -> {
        drawLine(tint, Offset(w * 0.12f, h * 0.14f), Offset(w * 0.88f, h * 0.14f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.28f), Size(w * 0.22f, h * 0.58f), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.28f), Size(w * 0.22f, h * 0.38f), r, style = stroke)
      }
      AlignmentAction.MIDDLE_V -> {
        drawLine(tint, Offset(w * 0.08f, h * 0.50f), Offset(w * 0.22f, h * 0.50f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.44f, h * 0.50f), Offset(w * 0.56f, h * 0.50f), strokeW, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.92f, h * 0.50f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.14f), Size(w * 0.22f, h * 0.72f), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.27f), Size(w * 0.22f, h * 0.46f), r, style = stroke)
      }
      AlignmentAction.BOTTOM -> {
        drawLine(tint, Offset(w * 0.12f, h * 0.86f), Offset(w * 0.88f, h * 0.86f), strokeW, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.22f, h * 0.14f), Size(w * 0.22f, h * 0.58f), r, style = stroke)
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.34f), Size(w * 0.22f, h * 0.38f), r, style = stroke)
      }
    }
  }
}

@Composable
private fun FloatingHexComponentIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = min(w, h) * 0.42f
    val strokeW = (w * 0.085f).coerceAtLeast(1.4f)
    val path = Path()
    for (i in 0 until 6) {
      val angle = Math.toRadians((i * 60 - 90).toDouble())
      val px = cx + (r * cos(angle)).toFloat()
      val py = cy + (r * sin(angle)).toFloat()
      if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, tint, style = Stroke(width = strokeW, join = StrokeJoin.Round))
    drawCircle(tint, radius = r * 0.36f, center = Offset(cx, cy), style = Stroke(width = strokeW))
  }
}

@Composable
private fun FloatingProCrownIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val path =
      Path().apply {
        moveTo(w * 0.12f, h * 0.78f)
        lineTo(w * 0.08f, h * 0.30f)
        lineTo(w * 0.34f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.20f)
        lineTo(w * 0.66f, h * 0.52f)
        lineTo(w * 0.92f, h * 0.30f)
        lineTo(w * 0.88f, h * 0.78f)
        close()
      }
    drawPath(path, color = color)
  }
}

@Composable
private fun FloatingQuickFlowIcon(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val boxSize = w * 0.36f
    val strokeW = (w * 0.09f).coerceAtLeast(1.4f)
    drawRoundRect(
      color = tint,
      topLeft = Offset(cx - boxSize / 2f, cy - boxSize / 2f),
      size = Size(boxSize, boxSize),
      cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
      style = Stroke(width = strokeW),
    )
    val dotR = (w * 0.07f).coerceAtLeast(1.3f)
    drawCircle(tint, dotR, Offset(cx, h * 0.14f))
    drawCircle(tint, dotR, Offset(cx, h * 0.86f))
    drawCircle(tint, dotR, Offset(w * 0.14f, cy))
    drawCircle(tint, dotR, Offset(w * 0.86f, cy))
  }
}

private fun sampleArtboardPixelHex(
  bitmap: Bitmap?,
  artX: Float,
  artY: Float,
  artboardWidth: Float,
  artboardHeight: Float,
): String? {
  if (bitmap == null || bitmap.isRecycled) return null
  if (artboardWidth <= 0f || artboardHeight <= 0f) return null
  if (artX < 0f || artX > artboardWidth || artY < 0f || artY > artboardHeight) return null
  val px = ((artX / artboardWidth) * bitmap.width).roundToInt().coerceIn(0, bitmap.width - 1)
  val py = ((artY / artboardHeight) * bitmap.height).roundToInt().coerceIn(0, bitmap.height - 1)
  val argb = bitmap.getPixel(px, py)
  val rgb = argb and 0x00FFFFFF
  return String.format(Locale.US, "#%06X", rgb)
}

private data class ElementGradientData(
  val stops: List<GradientStop>,
  val vector: List<Float>,
  val gradientType: String,
  val isRadial: Boolean,
  val points: List<GradientPoint>,
)

private fun isGradientCapableElement(el: CanvasElement): Boolean =
  el is ShapeElement || el is VectorPathElement || el is TextElement || el is VectorIconElement

private fun defaultGradientStartHex(el: CanvasElement): String {
  val raw =
    when (el) {
      is ShapeElement -> el.fillColorHex
      is VectorPathElement -> el.fillColorHex
      is TextElement -> el.colorHex
      is VectorIconElement -> el.fillColorHex
      else -> null
    }
  return GradientHelper.normalizeHex(raw, "#4F46E5")
}

private fun extractElementGradientData(el: CanvasElement): ElementGradientData? {
  val rawType =
    when (el) {
      is ShapeElement -> GradientHelper.normalizeType(el.gradientType, el.isRadialGradient)
      is VectorPathElement -> GradientHelper.normalizeType(el.gradientType, el.isRadialGradient)
      is TextElement -> GradientHelper.normalizeType(el.gradientType, el.isRadialGradient)
      is VectorIconElement -> GradientHelper.normalizeType(el.gradientType, el.isRadialGradient)
      else -> return null
    }
  val rawPoints =
    when (el) {
      is ShapeElement -> el.gradientPoints
      is VectorPathElement -> el.gradientPoints
      is TextElement -> el.gradientPoints
      is VectorIconElement -> el.gradientPoints
      else -> emptyList()
    }
  val resolvedStops =
    when (el) {
      is ShapeElement -> GradientHelper.resolveStops(el.fillColorHex, el.gradientHexEnd, el.gradientStopsHex, el.gradientStops)
      is VectorPathElement -> GradientHelper.resolveStops(el.fillColorHex, el.gradientHexEnd, el.gradientStopsHex, el.gradientStops)
      is TextElement -> GradientHelper.resolveStops(el.colorHex, el.gradientHexEnd, el.gradientStopsHex, el.gradientStops)
      is VectorIconElement -> GradientHelper.resolveStops(el.fillColorHex, el.gradientHexEnd, el.gradientStopsHex, el.gradientStops)
      else -> null
    }
  val stops =
    resolvedStops
      ?: if (rawType == "free") {
        listOf(
          GradientStop(0f, defaultGradientStartHex(el)),
          GradientStop(1f, "#FB7185"),
        )
      } else {
        return null
      }
  val vec =
    when (el) {
      is ShapeElement -> GradientHelper.resolveVector(el.gradientVector, el.gradientAngleDeg)
      is VectorPathElement -> GradientHelper.resolveVector(el.gradientVector, el.gradientAngleDeg)
      is TextElement -> GradientHelper.resolveVector(el.gradientVector, el.gradientAngleDeg)
      is VectorIconElement -> GradientHelper.resolveVector(el.gradientVector, el.gradientAngleDeg)
      else -> GradientHelper.DEFAULT_VECTOR
    }
  val isRadial = rawType == "radial"
  val points = GradientHelper.resolvePoints(rawPoints)
  return ElementGradientData(
    stops = stops,
    vector = vec,
    gradientType = rawType,
    isRadial = isRadial,
    points = points,
  )
}

private fun pointToSegmentDistance(
  px: Float,
  py: Float,
  ax: Float,
  ay: Float,
  bx: Float,
  by: Float,
): Float {
  val dx = bx - ax
  val dy = by - ay
  val lenSq = dx * dx + dy * dy
  if (lenSq <= 0.0001f) return kotlin.math.hypot(px - ax, py - ay)
  val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0f, 1f)
  val projX = ax + t * dx
  val projY = ay + t * dy
  return kotlin.math.hypot(px - projX, py - projY)
}
