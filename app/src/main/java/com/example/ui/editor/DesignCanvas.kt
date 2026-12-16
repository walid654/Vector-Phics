package com.example.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GroupWork
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import com.example.model.BrushKind
import com.example.model.CanvasElement
import com.example.model.DesignDocument
import com.example.model.ElementBlendMode
import com.example.model.ShapeElement
import com.example.model.StudioToolMode
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import com.example.ui.components.ArtboardElementsLayer
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealPrimary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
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
  DIRECT_DRAG_NODE,
  DIRECT_DRAG_HANDLE,
  RESIZE_HANDLE,
  ROTATE_KNOB,
  MOVE_KNOB,
  DRAG_ELEMENT,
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
  draftPathNodes: List<DraftVectorNode>,
  selectedDraftNodeIndex: Int?,
  isDirectNodeEditing: Boolean,
  selectedVectorNodeIndex: Int?,
  onUpdateZoomAndPan: (Float, Offset) -> Unit,
  onSnapGuidesChanged: (List<SnapGuide>) -> Unit,
  onSelectElement: (String, Boolean) -> Unit,
  onClearSelection: () -> Unit,
  onBeginGesture: () -> Unit,
  onDragSelected: (Float, Float) -> Unit,
  onUpdateElementLive: (String, (CanvasElement) -> CanvasElement) -> Unit,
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
  onOpenComment: () -> Unit,
  onDuplicateSelected: () -> Unit,
  onDeleteSelected: () -> Unit,
  onToggleGroup: () -> Unit,
  onToggleLock: () -> Unit,
  onOpenMoreSheet: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val gridColor =
    MaterialTheme.colorScheme.outline.copy(alpha = if (highContrastGuides) 0.45f else 0.22f)
  val rulerBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
  val rulerTickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

  var rotatingAngleBadge by remember { mutableStateOf<Int?>(null) }
  var liveResizeBadge by remember { mutableStateOf<String?>(null) }
  val liveStrokePoints = remember { mutableStateListOf<Offset>() }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
  ) {
    val viewportW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
    val viewportH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

    val padPx = with(density) { 28.dp.toPx() }
    val baseScale =
      min(
        (viewportW - padPx * 2f).coerceAtLeast(48f) / design.widthPx.toFloat(),
        (viewportH - padPx * 2f).coerceAtLeast(48f) / design.heightPx.toFloat(),
      )
    val effectiveScale = (baseScale * zoomScale).coerceAtLeast(0.02f)
    val artboardW = design.widthPx * effectiveScale
    val artboardH = design.heightPx * effectiveScale
    val artboardLeft = (viewportW - artboardW) / 2f + panOffset.x
    val artboardTop = (viewportH - artboardH) / 2f + panOffset.y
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
    val latestElements by rememberUpdatedState(design.activePage.elements)
    val latestSelectedIds by rememberUpdatedState(selectedIds)
    val latestToolMode by rememberUpdatedState(activeToolMode)
    val latestBrush by rememberUpdatedState(activeBrush)
    val latestEraser by rememberUpdatedState(isEraserActive)
    val latestSnapToGuides by rememberUpdatedState(snapToGuides)
    val latestDraftNodes by rememberUpdatedState(draftPathNodes)
    val latestIsDirectNodeEditing by rememberUpdatedState(isDirectNodeEditing)
    val latestSelectedVectorNodeIdx by rememberUpdatedState(selectedVectorNodeIndex)
    val latestViewportW by rememberUpdatedState(viewportW)
    val latestViewportH by rememberUpdatedState(viewportH)
    val latestBaseScale by rememberUpdatedState(baseScale)

    fun clampPanOffset(targetScale: Float, rawPan: Offset, doc: DesignDocument): Offset {
      val eff = (latestBaseScale * targetScale).coerceAtLeast(0.02f)
      val newArtW = doc.widthPx * eff
      val newArtH = doc.heightPx * eff
      val fitW = (latestViewportW - padPx * 2f).coerceAtLeast(48f)
      val fitH = (latestViewportH - padPx * 2f).coerceAtLeast(48f)
      val maxPanX = ((newArtW - fitW) / 2f).coerceAtLeast(0f)
      val maxPanY = ((newArtH - fitH) / 2f).coerceAtLeast(0f)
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
              var rotateStartElement: CanvasElement? = null
              var rotateStartAngleRad = 0f
              var activeDraftNodeIdx = -1
              var activeVectorElementId: String? = null
              var activeVectorNodeIdx = -1
              var activeVectorHandleOut = false
              var hitOnDown: CanvasElement? = null

              val selectedListDown = latestElements.filter { it.id in latestSelectedIds }
              val primaryDown = selectedListDown.lastOrNull()
              val isPenOrCurvature =
                latestToolMode == StudioToolMode.PEN || latestToolMode == StudioToolMode.CURVATURE

              when {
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

                  // Check 8 Resize Handles (when single unlocked element selected)
                  if (!matchedDirect && selectedListDown.size == 1 && !selectedListDown.first().isLocked) {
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
                      matchedDirect = true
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
                  gestureKind = WorkspaceGestureKind.NONE
                  resizeStartElement = null
                  rotateStartElement = null

                  val zoomChange = event.calculateZoom()
                  val panChange = event.calculatePan()
                  val centroid = event.calculateCentroid(useCurrent = false)
                  if (zoomChange != 1f || panChange != Offset.Zero) {
                    val oldScale = activeZoom
                    val newScale = (oldScale * zoomChange).coerceIn(0.15f, 16.0f)
                    val factor = newScale / oldScale
                    val viewCenter = Offset(latestViewportW / 2f, latestViewportH / 2f)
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
                        liveStrokePoints.add(Offset(artCurX, artCurY))
                        primary.consume()
                      }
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
                    WorkspaceGestureKind.DIRECT_DRAG_NODE -> {
                      val elId = activeVectorElementId
                      if (elId != null && activeVectorNodeIdx >= 0 && totalMoved > touchSlopPx) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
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
                      val handle = activeResizeHandle
                      if (startEl != null && handle != null && totalMoved > touchSlopPx * 0.45f && delta != Offset.Zero) {
                        if (!gestureBegan) {
                          onBeginGesture()
                          gestureBegan = true
                        }
                        val worldDx = (primary.position.x - downPos.x) / curScale
                        val worldDy = (primary.position.y - downPos.y) / curScale
                        val radNeg = Math.toRadians((-startEl.rotationDeg).toDouble())
                        val localDx = (worldDx * cos(radNeg) - worldDy * sin(radNeg)).toFloat()
                        val localDy = (worldDx * sin(radNeg) + worldDy * cos(radNeg)).toFloat()

                        val minSize = 36f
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
                        val canSnap = latestSnapToGuides && abs(startEl.rotationDeg) < 0.05f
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
                          // Corners resize proportionally in all directions around opposite corner
                          val signX =
                            if (handle == ResizeHandle.TOP_RIGHT || handle == ResizeHandle.BOTTOM_RIGHT) 1f else -1f
                          val signY =
                            if (handle == ResizeHandle.BOTTOM_LEFT || handle == ResizeHandle.BOTTOM_RIGHT) 1f else -1f
                          val sw = startEl.width.coerceAtLeast(minSize)
                          val sh = startEl.height.coerceAtLeast(minSize)
                          val diagSq = sw * sw + sh * sh
                          val rawScale =
                            ((sw + signX * localDx) * sw + (sh + signY * localDy) * sh) / diagSq
                          val minScale = max(minSize / sw, minSize / sh)
                          var s = rawScale.coerceAtLeast(minScale)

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
                          if (signX > 0f) dr = targetW - sw else dl = sw - targetW
                          if (signY > 0f) db = targetH - sh else dt = sh - targetH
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
                          if (isCornerHandle && resized is TextElement && startEl is TextElement) {
                            resized.copy(
                              fontSizeSp = (startEl.fontSizeSp * appliedScaleFactor).coerceIn(10f, 240f)
                            )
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
                        }
                        onDragSelected(delta.x / curScale, delta.y / curScale)
                        primary.consume()
                      }
                    }
                    WorkspaceGestureKind.NONE,
                    WorkspaceGestureKind.DRAG_ELEMENT,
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
                          } else {
                            gestureKind = WorkspaceGestureKind.PAN_CANVAS
                          }
                        }

                        if (gestureKind == WorkspaceGestureKind.DRAG_ELEMENT && delta != Offset.Zero) {
                          onDragSelected(delta.x / curScale, delta.y / curScale)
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

              // Gesture finished cleanly
              when (gestureKind) {
                WorkspaceGestureKind.DRAW_BRUSH -> {
                  if (liveStrokePoints.isNotEmpty() && !isMultiTouch) {
                    onCommitDrawStroke(liveStrokePoints.toList())
                    liveStrokePoints.clear()
                  }
                }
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
                    onSelectElement(hitOnDown.id, false)
                    lastTapTime = upTime
                    lastTapTargetId = hitOnDown.id
                  } else if (latestToolMode != StudioToolMode.HAND_PAN) {
                    onClearSelection()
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

      // 2. Artboard Page Surface (pixel-exact dimensions)
      val artboardWdp = with(density) { (artboardW.roundToInt().coerceAtLeast(1)).toDp() }
      val artboardHdp = with(density) { (artboardH.roundToInt().coerceAtLeast(1)).toDp() }
      val artboardLayerMod =
        if (hasBlendModes) {
          Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        } else {
          Modifier
        }

      Box(
        modifier =
          Modifier.offset { IntOffset(artboardLeftPx, artboardTopPx) }
            .wrapContentSize(align = Alignment.TopStart, unbounded = true)
            .size(width = artboardWdp, height = artboardHdp)
            .shadow(10.dp, RoundedCornerShape(3.dp))
            .clipToBounds()
            .then(artboardLayerMod)
            .background(parseHexColor(design.activePage.backgroundColorHex, Color.White))
            .testTag("artboard_page_surface")
      ) {
        ArtboardElementsLayer(
          elements = design.activePage.elements,
          scale = effectiveScale,
          modifier = Modifier.fillMaxSize(),
        )

        // Live Ink Stroke while actively drawing
        if (liveStrokePoints.isNotEmpty() && activeBrush != null) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val baseColor = parseHexColor(brushColorHex, Color(0xFF0F172A))
            val color =
              if (activeBrush == BrushKind.HIGHLIGHTER) baseColor.copy(alpha = 0.42f) else baseColor
            val mult =
              when (activeBrush) {
                BrushKind.PEN -> 1f
                BrushKind.MARKER -> 1.8f
                BrushKind.HIGHLIGHTER -> 3.0f
              }
            val strokeWidth = (brushStrokeWidthPx * mult * effectiveScale).coerceAtLeast(2f)
            val cap =
              if (activeBrush == BrushKind.HIGHLIGHTER) StrokeCap.Square else StrokeCap.Round
            val path = Path()
            val first = liveStrokePoints.first()
            path.moveTo(first.x * effectiveScale, first.y * effectiveScale)
            for (i in 1 until liveStrokePoints.size) {
              val prev = liveStrokePoints[i - 1]
              val curr = liveStrokePoints[i]
              path.quadraticTo(
                prev.x * effectiveScale,
                prev.y * effectiveScale,
                ((prev.x + curr.x) / 2f) * effectiveScale,
                ((prev.y + curr.y) / 2f) * effectiveScale,
              )
            }
            val last = liveStrokePoints.last()
            path.lineTo(last.x * effectiveScale, last.y * effectiveScale)
            drawPath(
              path = path,
              color = color,
              style = Stroke(width = strokeWidth, cap = cap, join = StrokeJoin.Round),
            )
          }
        }

        // Smart Snap Alignment Guides inside artboard
        if (activeGuides.isNotEmpty()) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val guideStroke = 1.8.dp.toPx()
            activeGuides.forEach { guide ->
              val posPx = guide.artboardPos * effectiveScale
              if (guide.isVertical) {
                drawLine(
                  color = CoralAccent,
                  start = Offset(posPx, 0f),
                  end = Offset(posPx, size.height),
                  strokeWidth = guideStroke,
                  pathEffect = guideDashEffect,
                )
              } else {
                drawLine(
                  color = CoralAccent,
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
              drawLine(TealAccent.copy(alpha = 0.7f), Offset(ax, ay), Offset(hx, hy), 1.5.dp.toPx())
              drawCircle(TealAccent, handleRadius, Offset(hx, hy))
            }
            if (abs(node.handleOutDx) > 0.5f || abs(node.handleOutDy) > 0.5f) {
              val hx = artboardLeft + (node.x + node.handleOutDx) * effectiveScale
              val hy = artboardTop + (node.y + node.handleOutDy) * effectiveScale
              drawLine(TealAccent.copy(alpha = 0.7f), Offset(ax, ay), Offset(hx, hy), 1.5.dp.toPx())
              drawCircle(TealAccent, handleRadius, Offset(hx, hy))
            }

            val isSelectedNode = idx == selectedDraftNodeIndex
            val isCloseTarget = idx == 0 && draftPathNodes.size >= 3
            val strokeColor = if (isCloseTarget) Color(0xFF10B981) else TealAccent
            val fillColor = if (isSelectedNode) TealAccent else Color.White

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
            // Dashed crisp Teal selection frame matching reference mockup
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawRect(
                color = TealAccent,
                style =
                  Stroke(
                    width = if (sel.isLocked) 1.5.dp.toPx() else 2.dp.toPx(),
                    pathEffect = selectionDashEffect,
                  ),
              )
            }
            if (multiSelectMode || selectedList.size > 1) {
              Surface(
                shape = CircleShape,
                color = TealPrimary,
                modifier = Modifier.align(Alignment.Center).size(22.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${idx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                  )
                }
              }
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
              color = TealAccent,
              topLeft = Offset(unionMinX, unionMinY),
              size = Size(unionW, unionH),
              style =
                Stroke(
                  width = 1.6.dp.toPx(),
                  pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                ),
            )
          }
        }

        // Visual 8 Resize Handles (gestures handled seamlessly by stationary workspace Box)
        if (selectedList.size == 1 && !selectedList.first().isLocked) {
          val sel = selectedList.first()
          SelectionHandlesVisualOverlay(
            element = sel,
            screenLeft = unionMinX,
            screenTop = unionMinY,
            screenW = unionW,
            screenH = unionH,
          )
        }

        // Direct Selection Vector Nodes + Bezier Handles Overlay
        val primarySel = selectedList.lastOrNull()
        if (isDirectNodeEditing && primarySel is VectorPathElement && !primarySel.isLocked) {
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
                  drawLine(TealAccent, aPos, inPos, 1.5.dp.toPx())
                  drawCircle(Color.White, hRad, inPos)
                  drawCircle(TealAccent, hRad, inPos, style = Stroke(2.dp.toPx()))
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
                  drawLine(TealAccent, aPos, outPos, 1.5.dp.toPx())
                  drawCircle(Color.White, hRad, outPos)
                  drawCircle(TealAccent, hRad, outPos, style = Stroke(2.dp.toPx()))
                }
              }

              val fillColor = if (isNodeSel) TealAccent else Color.White
              if (node.isSmooth) {
                drawCircle(fillColor, aRad, aPos)
                drawCircle(TealAccent, aRad, aPos, style = Stroke(2.dp.toPx()))
              } else {
                drawRect(fillColor, Offset(aPos.x - aRad, aPos.y - aRad), Size(aRad * 2f, aRad * 2f))
                drawRect(TealAccent, Offset(aPos.x - aRad, aPos.y - aRad), Size(aRad * 2f, aRad * 2f), style = Stroke(2.dp.toPx()))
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
          val offsetHalf = with(density) { 23.dp.toPx() }
          val knobSizePx = with(density) { 34.dp.toPx() }

          if (selectedList.size == 1) {
            val rx = groupCenterX - offsetHalf - knobSizePx / 2f
            val ry = knobCenterY - knobSizePx / 2f
            Surface(
              modifier = Modifier.offset { IntOffset(rx.roundToInt(), ry.roundToInt()) }.size(34.dp),
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surface,
              shadowElevation = 4.dp,
            ) {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = "Rotate element",
                  tint = TealPrimary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          val mx = (if (selectedList.size == 1) groupCenterX + offsetHalf else groupCenterX) - knobSizePx / 2f
          val my = knobCenterY - knobSizePx / 2f
          Surface(
            modifier = Modifier.offset { IntOffset(mx.roundToInt(), my.roundToInt()) }.size(34.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .border(1.dp, Color(0xFFE2E8F0), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.OpenWith,
                contentDescription = "Move selected",
                tint = TealPrimary,
                modifier = Modifier.size(18.dp),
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

    // Sibling Overlay for Floating Action Pill + Live HUD Badge
    // Kept OUTSIDE the canvas pointerInput so tapping •••/Duplicate/Delete/Comment is instant & race-free!
    val selectedListOverlay = selectedList
    if (selectedListOverlay.isNotEmpty() &&
      activeBrush == null &&
      !isEraserActive &&
      activeToolMode != StudioToolMode.PEN &&
      activeToolMode != StudioToolMode.CURVATURE
    ) {
      val unionMinX = selectedListOverlay.minOf { artboardLeftPx + (it.x * effectiveScale).roundToInt() }.toFloat()
      val unionMinY = selectedListOverlay.minOf { artboardTopPx + (it.y * effectiveScale).roundToInt() }.toFloat()
      val unionMaxX = selectedListOverlay.maxOf { artboardLeftPx + ((it.x + it.width) * effectiveScale).roundToInt() }.toFloat()

      val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
      val minPillY = statusBarTopPx + with(density) { 68.dp.toPx() }
      val maxPillY = (viewportH - with(density) { 128.dp.toPx() }).coerceAtLeast(minPillY + 4f)
      val pillY = (unionMinY - with(density) { 64.dp.toPx() }).coerceIn(minPillY, maxPillY)
      val allLockedOverlay = selectedListOverlay.all { it.isLocked }
      val pillWidthEst =
        with(density) {
          when {
            allLockedOverlay -> 104.dp.toPx()
            selectedListOverlay.size >= 2 -> 280.dp.toPx()
            else -> 200.dp.toPx()
          }
        }
      val pillX =
        ((unionMinX + unionMaxX) / 2f - pillWidthEst / 2f).coerceIn(
          with(density) { 10.dp.toPx() },
          (viewportW - pillWidthEst - with(density) { 10.dp.toPx() }).coerceAtLeast(12f),
        )

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp,
        modifier =
          Modifier.offset { IntOffset(pillX.roundToInt(), pillY.roundToInt()) }
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(999.dp)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          if (allLockedOverlay) {
            IconButton(onClick = onOpenComment, modifier = Modifier.size(44.dp)) {
              Icon(
                Icons.Rounded.AddComment,
                contentDescription = "Add comment",
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(
              onClick = onToggleLock,
              modifier = Modifier.size(44.dp).testTag("floating_pill_unlock"),
            ) {
              Icon(
                Icons.Rounded.Lock,
                contentDescription = "Unlock element",
                tint = TealPrimary,
                modifier = Modifier.size(19.dp),
              )
            }
          } else {
            if (selectedListOverlay.size >= 2) {
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onToggleGroup)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Rounded.GroupWork,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                  tint = TealPrimary,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isGroupedSelection) "Ungroup" else "Group",
                  style = MaterialTheme.typography.labelLarge,
                  color = TealPrimary,
                )
              }
            }
            IconButton(onClick = onOpenComment, modifier = Modifier.size(44.dp)) {
              Icon(
                Icons.Rounded.AddComment,
                contentDescription = "Add comment",
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(onClick = onDuplicateSelected, modifier = Modifier.size(44.dp)) {
              Icon(
                Icons.Rounded.ContentCopy,
                contentDescription = "Duplicate",
                modifier = Modifier.size(19.dp),
              )
            }
            IconButton(onClick = onDeleteSelected, modifier = Modifier.size(44.dp)) {
              Icon(
                Icons.Rounded.DeleteOutline,
                contentDescription = "Delete",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onOpenMoreSheet,
              modifier = Modifier.size(44.dp).testTag("floating_pill_more"),
            ) {
              Icon(
                Icons.Rounded.MoreHoriz,
                contentDescription = "More options",
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }

    val hudText = liveResizeBadge ?: rotatingAngleBadge?.let { "$it°" }
    hudText?.let { text ->
      Surface(
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp),
        shape = RoundedCornerShape(999.dp),
        color = Color(0xFF0F172A),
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

    // Compact Zoom Pill (lets user inspect zoom level up to 1600%, step zoom +/-, or tap % to reset 1x)
    val zoomPct = (zoomScale * 100f).roundToInt()
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = Color.White.copy(alpha = 0.94f),
      shadowElevation = 4.dp,
      modifier =
        Modifier.align(Alignment.TopEnd)
          .statusBarsPadding()
          .padding(top = 64.dp, end = 12.dp)
          .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(999.dp)),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
      ) {
        Text(
          text = "−",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFF334155),
          modifier =
            Modifier.clip(CircleShape)
              .clickable {
                val next = (zoomScale / 1.4f).coerceIn(0.15f, 16.0f)
                onUpdateZoomAndPan(
                  next,
                  if (next <= 1f) Offset.Zero else clampPanOffset(next, panOffset, design),
                )
              }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("zoom_out_button"),
        )
        Text(
          text = "$zoomPct%",
          style = MaterialTheme.typography.labelMedium,
          color = if (abs(zoomScale - 1f) > 0.05f) TealPrimary else Color(0xFF0F172A),
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .clickable { onUpdateZoomAndPan(1f, Offset.Zero) }
              .padding(horizontal = 6.dp, vertical = 4.dp)
              .testTag("zoom_reset_button"),
        )
        Text(
          text = "+",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFF334155),
          modifier =
            Modifier.clip(CircleShape)
              .clickable {
                val next = (zoomScale * 1.4f).coerceIn(0.15f, 16.0f)
                onUpdateZoomAndPan(next, clampPanOffset(next, panOffset, design))
              }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("zoom_in_button"),
        )
      }
    }
  }
}

@Composable
private fun SelectionHandlesVisualOverlay(
  element: CanvasElement,
  screenLeft: Float,
  screenTop: Float,
  screenW: Float,
  screenH: Float,
) {
  val density = LocalDensity.current
  val cornerHalfPx = with(density) { 6.dp.toPx() }
  val pillLongHalfPx = with(density) { 10.dp.toPx() }
  val pillShortHalfPx = with(density) { 3.5.dp.toPx() }

  Box(
    modifier =
      Modifier.offset { IntOffset(screenLeft.roundToInt(), screenTop.roundToInt()) }
        .size(
          width = with(density) { screenW.toDp() },
          height = with(density) { screenH.toDp() },
        )
        .graphicsLayer { rotationZ = element.rotationDeg }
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
          isCorner -> 12.dp
          isHorizontalPill -> 20.dp
          else -> 7.dp
        }
      val hDp =
        when {
          isCorner -> 12.dp
          isHorizontalPill -> 7.dp
          else -> 20.dp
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
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .border(2.dp, TealAccent, CircleShape)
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
): ResizeHandle? {
  val cx = element.x + element.width / 2f
  val cy = element.y + element.height / 2f
  val rad = Math.toRadians(element.rotationDeg.toDouble())
  val hw = element.width / 2f
  val hh = element.height / 2f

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
