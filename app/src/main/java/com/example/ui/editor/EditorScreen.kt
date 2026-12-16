package com.example.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.TemplatesCatalog
import com.example.export.ArtboardExportEngine
import com.example.model.CanvasTextAlign
import com.example.model.DesignDocument
import com.example.model.ElementBlendMode
import com.example.model.ExportFormat
import com.example.model.ExportQualityOption
import com.example.model.ShapeElement
import com.example.model.StudioFonts
import com.example.model.StudioToolMode
import com.example.model.TextElement
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.DrawStrokeElement
import com.example.model.ImageElement
import com.example.model.parseHexColor
import com.example.ui.components.PinnedSheetDialog
import com.example.ui.home.DesignsListUiState
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainerLight
import com.example.ui.theme.TealOnContainerLight
import com.example.ui.theme.TealPrimary
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
  viewModel: EditorViewModel,
  designsStateFlow: StateFlow<DesignsListUiState>,
  onNavigateHome: () -> Unit,
  onSwitchDesign: (String) -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val showProjectsPanel = uiState.isToolPanelOpen && uiState.activeTab == EditorToolTab.PROJECTS
  val recentDesigns: List<DesignDocument> =
    if (showProjectsPanel) {
      val designsState by designsStateFlow.collectAsStateWithLifecycle()
      (designsState as? DesignsListUiState.Success)?.designs.orEmpty()
    } else {
      emptyList()
    }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var showRenameDialog by remember { mutableStateOf(false) }
  var showResizeDialog by remember { mutableStateOf(false) }
  var showFileSheet by remember { mutableStateOf(false) }
  var showShareSheet by remember { mutableStateOf(false) }
  var showDownloadSheet by remember { mutableStateOf(false) }
  var downloadOpenedFromShare by remember { mutableStateOf(false) }
  var showAddCanvasSheet by remember { mutableStateOf(false) }
  var showPageColorInspectorSheet by remember { mutableStateOf(false) }
  var showCommentDialog by remember { mutableStateOf(false) }
  var showFindReplaceDialog by remember { mutableStateOf(false) }
  var showVersionHistoryDialog by remember { mutableStateOf(false) }
  var showAllCommentsDialog by remember { mutableStateOf(false) }
  var showAnalyticsDialog by remember { mutableStateOf(false) }
  var showHelpDialog by remember { mutableStateOf(false) }
  var editingShapeId by remember { mutableStateOf<String?>(null) }
  var editingTextElementId by remember { mutableStateOf<String?>(null) }
  var pendingFrameShapeId by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        viewModel.importPickedImage(context, uri, pendingFrameShapeId)
      }
      pendingFrameShapeId = null
    }

  val launchImagePicker: (String?) -> Unit = { frameShapeId ->
    pendingFrameShapeId = frameShapeId
    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
  }

  val liveEditingText =
    uiState.design?.activePage?.elements?.firstOrNull { it.id == editingTextElementId } as? TextElement
  val liveEditingShape =
    uiState.design?.activePage?.elements?.firstOrNull { it.id == editingShapeId } as? ShapeElement

  LaunchedEffect(Unit) {
    viewModel.loadUploadsDirectory(context)
    viewModel.loadAiIconsDirectory(context)
    viewModel.loadAiStudioImagesDirectory(context)
  }

  LaunchedEffect(uiState.messageBanner) {
    val msg = uiState.messageBanner
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessageBanner()
    }
  }

  BackHandler(
    enabled =
      showAddCanvasSheet ||
        showPageColorInspectorSheet ||
        uiState.activeContextSheet != null ||
        uiState.isToolsDockOpen ||
        uiState.isToolPanelOpen ||
        uiState.isVectorDraftingMode ||
        uiState.isDirectNodeEditing ||
        uiState.selectedIds.isNotEmpty() ||
        editingTextElementId != null
  ) {
    when {
      showAddCanvasSheet -> showAddCanvasSheet = false
      showPageColorInspectorSheet -> showPageColorInspectorSheet = false
      editingTextElementId != null -> editingTextElementId = null
      uiState.isVectorDraftingMode -> viewModel.cancelDraftPath()
      uiState.isDirectNodeEditing -> viewModel.exitDirectNodeEditing()
      uiState.activeContextSheet != null -> viewModel.openContextSheet(null)
      uiState.selectedIds.isNotEmpty() -> viewModel.clearSelection()
      uiState.isToolsDockOpen -> viewModel.closeToolsDock()
      uiState.isToolPanelOpen -> viewModel.closeToolPanel()
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0.dp),
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    val design = uiState.design
    if (uiState.isLoading) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(color = TealPrimary)
      }
    } else if (uiState.loadError != null || design == null) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = uiState.loadError ?: "Design unavailable",
            style = MaterialTheme.typography.titleMedium,
          )
          Button(
            onClick = onNavigateHome,
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
          ) { Text("Back to Home") }
        }
      }
    } else {
      BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        val isWideScreen = maxWidth >= 780.dp
        val isDockedMode =
          liveEditingText != null ||
            uiState.isVectorDraftingMode ||
            (uiState.isDrawingMode && !uiState.isToolsDockOpen) ||
            uiState.selectedElements.isNotEmpty()

        Box(modifier = Modifier.fillMaxSize()) {
          Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
              if (isWideScreen) {
                NavigationRail(
                  containerColor = Color.White,
                  modifier = Modifier.fillMaxHeight(),
                ) {
                  EditorToolTab.entries.forEach { tab ->
                    val isSel =
                      (tab == EditorToolTab.BLEND && uiState.activeContextSheet == ContextSheet.BLEND) ||
                        (tab == EditorToolTab.TOOLS && uiState.isToolsDockOpen) ||
                        (uiState.isToolPanelOpen && uiState.activeTab == tab)
                    NavigationRailItem(
                      selected = isSel,
                      onClick = {
                        if (tab == EditorToolTab.GALLERY) launchImagePicker(null)
                        else viewModel.selectTab(tab)
                      },
                      icon = {
                        if (tab == EditorToolTab.BLEND) {
                          BlendModeDockIcon(
                            tint = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                          )
                        } else {
                          Icon(tabIcon(tab), contentDescription = tab.label)
                        }
                      },
                      label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                    )
                  }
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                AnimatedVisibility(
                  visible = uiState.isToolPanelOpen,
                  enter = expandHorizontally(),
                  exit = shrinkHorizontally(),
                ) {
                  Row(modifier = Modifier.fillMaxHeight()) {
                    EditorToolPanelContent(
                      activeTab = uiState.activeTab,
                      uiState = uiState,
                      recentDesigns = recentDesigns,
                      onClose = viewModel::closeToolPanel,
                      onSetBackgroundHex = viewModel::setPageBackgroundColor,
                      onAddShape = viewModel::addShape,
                      onAddFrameShape = viewModel::addFrameShape,
                      onAddPhotoGrid = viewModel::addPhotoGrid,
                      onAddCatalogGraphic = { item, tint -> viewModel.addCatalogGraphic(context, item, tint) },
                      onAddVectorIcon = viewModel::addVectorIcon,
                      onAddTable = { r, c, cells -> viewModel.addTable(r, c, cells) },
                      onGenerateAiIcon = { prompt, style -> viewModel.generateAiIcon(context, prompt, style) },
                      onClearAiIconError = viewModel::clearAiIconError,
                      onGenerateAiStudioImage = { prompt, preset, aspect ->
                        viewModel.generateAiStudioImageForCanvas(context, prompt, preset, aspect)
                      },
                      onClearAiImageError = viewModel::clearAiImageError,
                      onAddTextPreset = viewModel::addTextPreset,
                      onAddFontCombination = viewModel::addFontCombination,
                      onPickGalleryImage = { launchImagePicker(null) },
                      onAddUploadedImage = { path -> viewModel.addImageFromPath(path) },
                      onSwitchDesign = onSwitchDesign,
                      modifier = Modifier.width(300.dp).fillMaxHeight(),
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                  }
                }
              }

              // Clean Light Artboard Workspace (no dotted grid behind artboard)
              DesignCanvasWorkspace(
                design = design,
                selectedIds = uiState.selectedIds,
                multiSelectMode = uiState.multiSelectMode,
                isGroupedSelection = uiState.isGroupedSelection,
                zoomScale = uiState.zoomScale,
                panOffset = uiState.panOffset,
                showGrid = uiState.showGrid,
                snapToGuides = uiState.snapToGuides,
                highContrastGuides = uiState.highContrastGuides,
                activeGuides = uiState.activeGuides,
                activeToolMode = uiState.activeToolMode,
                activeBrush = uiState.activeBrush,
                isEraserActive = uiState.isEraserActive,
                brushColorHex = uiState.brushColorHex,
                brushStrokeWidthPx = uiState.brushStrokeWidthPx,
                draftPathNodes = uiState.draftPathNodes,
                selectedDraftNodeIndex = uiState.selectedDraftNodeIndex,
                isDirectNodeEditing = uiState.isDirectNodeEditing,
                selectedVectorNodeIndex = uiState.selectedVectorNodeIndex,
                onUpdateZoomAndPan = viewModel::setZoomAndPan,
                onSnapGuidesChanged = viewModel::setSnapGuides,
                onSelectElement = viewModel::selectElement,
                onClearSelection = {
                  editingTextElementId = null
                  viewModel.clearSelection()
                },
                onBeginGesture = viewModel::beginElementGesture,
                onDragSelected = viewModel::dragSelectedElements,
                onUpdateElementLive = viewModel::updateSingleElementLive,
                onCommitGesture = viewModel::commitElementGesture,
                onCancelGesture = viewModel::cancelElementGesture,
                onDoubleTapText = { textEl -> editingTextElementId = textEl.id },
                onDoubleTapShape = { shapeEl -> editingShapeId = shapeEl.id },
                onDoubleTapTable = { _ -> viewModel.openContextSheet(ContextSheet.TABLE_EDIT) },
                onCommitDrawStroke = viewModel::addDrawStroke,
                onEraseAt = viewModel::eraseStrokeAt,
                onAddPenNode = viewModel::addPenOrCurvatureNode,
                onUpdatePenHandles = viewModel::updateLastPenHandles,
                onMoveDraftNode = viewModel::moveDraftNode,
                onToggleDraftNodeSmooth = viewModel::toggleDraftNodeSmooth,
                onFinishDraftPath = viewModel::finishDraftPath,
                onSelectVectorNode = viewModel::selectVectorNode,
                onDragVectorNode = viewModel::dragVectorNode,
                onDragVectorHandle = viewModel::dragVectorHandle,
                onCommitVectorNodeGesture = viewModel::commitVectorNodeGesture,
                onOpenComment = { showCommentDialog = true },
                onDuplicateSelected = viewModel::duplicateSelected,
                onDeleteSelected = viewModel::deleteSelected,
                onToggleGroup = {
                  if (uiState.isGroupedSelection) viewModel.ungroupSelected()
                  else viewModel.groupSelected()
                },
                onToggleLock = viewModel::toggleLockSelected,
                onOpenMoreSheet = { viewModel.openContextSheet(ContextSheet.MORE, forceOpen = true) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
              )
            }

            // Bottom Dock: Live text editor / Pen & Curvature bar / Drawing strip / Element Inspector Dock
            when {
              liveEditingText != null -> {
                InlineLiveTextEditorBar(
                  element = liveEditingText,
                  onUpdateText = viewModel::updateSelectedText,
                  onOpenColor = {
                    editingTextElementId = null
                    viewModel.openContextSheet(ContextSheet.COLOR)
                  },
                  onOpenBlend = {
                    editingTextElementId = null
                    viewModel.openContextSheet(ContextSheet.BLEND)
                  },
                  onOpenFont = {
                    editingTextElementId = null
                    viewModel.openContextSheet(ContextSheet.FONT)
                  },
                  onOpenSize = {
                    editingTextElementId = null
                    viewModel.openContextSheet(ContextSheet.FONT_SIZE)
                  },
                  onOpenFormat = {
                    editingTextElementId = null
                    viewModel.openContextSheet(ContextSheet.FORMAT)
                  },
                  onOpenStyles = {
                    editingTextElementId = null
                    viewModel.openContextSheet(ContextSheet.TEXT_STYLES)
                  },
                  onDone = { editingTextElementId = null },
                )
              }
              uiState.isVectorDraftingMode -> {
                PenCurvatureDraftBar(
                  uiState = uiState,
                  onUndoNode = viewModel::undoLastDraftNode,
                  onFinishPath = viewModel::finishDraftPath,
                  onCancelPath = viewModel::cancelDraftPath,
                  onSetStrokeColor = viewModel::setBrushColor,
                  onSetFillColor = viewModel::setDraftPathFillHex,
                  onSetStrokeWidth = viewModel::setBrushWidth,
                )
              }
              uiState.isDrawingMode && !uiState.isToolsDockOpen -> {
                DrawingModeBottomStrip(
                  activeBrush = uiState.activeBrush,
                  isEraserActive = uiState.isEraserActive,
                  brushColorHex = uiState.brushColorHex,
                  brushStrokeWidthPx = uiState.brushStrokeWidthPx,
                  onSelectBrush = viewModel::setDrawBrush,
                  onSelectEraser = viewModel::setEraserMode,
                  onSetColor = viewModel::setBrushColor,
                  onSetWidth = viewModel::setBrushWidth,
                  onDone = viewModel::closeToolsDock,
                )
              }
              uiState.selectedElements.isNotEmpty() -> {
                BottomContextualDock(
                  uiState = uiState,
                  onOpenSheet = viewModel::openContextSheet,
                  onOpenMoreModal = { viewModel.openContextSheet(ContextSheet.MORE, forceOpen = true) },
                  onEditText = { textEl -> editingTextElementId = textEl.id },
                  onPickFrameImage = { shapeId -> launchImagePicker(shapeId) },
                  onSelectShapeEditTool = viewModel::selectShapeEditTool,
                  onUpdateGradient = viewModel::updateSelectedGradient,
                  onConvertShapeToPath = viewModel::convertSelectedShapeToEditablePath,
                  onToggleNodeSmooth = viewModel::toggleSelectedVectorNodeSmooth,
                  onAddMidpoint = viewModel::addMidpointToSelectedVectorPath,
                  onDeleteNode = viewModel::deleteSelectedVectorNode,
                  onTogglePathClosed = viewModel::toggleSelectedVectorPathClosed,
                  onExitNodeEdit = viewModel::exitDirectNodeEditing,
                  onUpdateText = viewModel::updateSelectedText,
                  onUpdateShape = viewModel::updateSelectedShape,
                  onUpdateVectorPath = viewModel::updateSelectedVectorPath,
                  onUpdateVectorIcon = viewModel::updateSelectedVectorIcon,
                  onUpdateImage = viewModel::updateSelectedImage,
                  onUpdateDraw = viewModel::updateSelectedDraw,
                  onUpdateTable = viewModel::updateSelectedTable,
                  onUpdateMetadata = viewModel::updateSelectedMetadata,
                  onUpdateOpacity = viewModel::updateSelectedOpacity,
                  onUpdateBlendMode = viewModel::updateSelectedBlendMode,
                  onUpdateElementPosition = viewModel::updateElementPosition,
                  onAlign = viewModel::alignSelected,
                  onNudge = viewModel::nudgeSelected,
                  onBeginTweakHold = viewModel::beginElementGesture,
                  onTweakHoldStep = viewModel::dragSelectedElements,
                  onEndTweakHold = viewModel::commitElementGesture,
                  onBringForward = viewModel::bringSelectedForward,
                  onSendBackward = viewModel::sendSelectedBackward,
                  onBringToFront = viewModel::bringSelectedToFront,
                  onSendToBack = viewModel::sendSelectedToBack,
                  onSelectElement = { id -> viewModel.selectElement(id, additive = false) },
                  onMoveLayer = viewModel::moveLayer,
                  onToggleElementVisibility = viewModel::toggleElementVisibility,
                  onToggleElementLock = viewModel::toggleElementLock,
                  onCopy = viewModel::copySelected,
                  onPaste = viewModel::pasteClipboard,
                  onDuplicate = viewModel::duplicateSelected,
                  onDelete = viewModel::deleteSelected,
                  onChangeToFrame = viewModel::convertSelectedShapeToFrame,
                  onCreateComponent = viewModel::createComponentFromSelected,
                  onToggleMultiSelect = { viewModel.toggleMultiSelectMode() },
                  onToggleGroup = {
                    if (uiState.isGroupedSelection) viewModel.ungroupSelected()
                    else viewModel.groupSelected()
                  },
                  onToggleLock = viewModel::toggleLockSelected,
                  onRemoveBackground = { viewModel.removeBackgroundFromSelected(context) },
                  onRestoreOriginalBackground = viewModel::restoreOriginalBackground,
                  onEnhanceImage = { scale, preset ->
                    viewModel.enhanceSelectedImage(context, scale, preset)
                  },
                  onRestorePreEnhanceImage = viewModel::restorePreEnhanceImage,
                  onAiEditImage = { instruction, preset ->
                    viewModel.aiEditSelectedImage(context, instruction, preset)
                  },
                  onRestorePreAiEditImage = viewModel::restorePreAiEditImage,
                  onClearAiImageError = viewModel::clearAiImageError,
                  onApplyPathfinder = viewModel::applyPathfinder,
                  onReflect = { dir, op -> viewModel.reflectSelected(dir, op) },
                  onFlipInPlace = viewModel::flipSelectedInPlace,
                  onClearSelection = viewModel::clearSelection,
                )
              }
            }
          }

          // Floating Top Pill HUD (image_46865aeb in Pure Light Mode)
          MinimalistEditorTopBar(
            designTitle = design.title,
            canUndo = uiState.canUndo,
            canRedo = uiState.canRedo,
            isExporting = uiState.isExporting,
            onBackHome = onNavigateHome,
            onFileClick = { showFileSheet = true },
            onUndo = viewModel::undo,
            onRedo = viewModel::redo,
            onExportClick = {
              downloadOpenedFromShare = false
              showDownloadSheet = true
            },
            modifier = Modifier.align(Alignment.TopCenter),
          )

          // Floating 4-Column Tool Grid Popup (image_4151802e in Pure Light Mode)
          AnimatedVisibility(
            visible = uiState.isToolsDockOpen && !isDockedMode,
            enter = slideInVertically { it / 3 } + fadeIn(),
            exit = slideOutVertically { it / 3 } + fadeOut(),
            modifier =
              Modifier.align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 86.dp),
          ) {
            FloatingToolsGridPopup(
              uiState = uiState,
              onSelectTool = viewModel::selectStudioTool,
              onSetBrushColor = { hex ->
                if (uiState.activeToolMode == StudioToolMode.FILL_TOOL) {
                  viewModel.setPageBackgroundColor(hex)
                }
                viewModel.setBrushColor(hex)
              },
              onSetBrushWidth = viewModel::setBrushWidth,
              onClose = viewModel::closeToolsDock,
            )
          }

          // Bottom 3 Floating Circular Action Buttons (image_46865aeb in Pure Light Mode)
          if (!isWideScreen && !isDockedMode) {
            val previewSwatchColor =
              remember(uiState.selectedElements, design.activePage.backgroundColorHex) {
                val p = uiState.primarySelected
                val hex =
                  when (p) {
                    is ShapeElement -> p.fillColorHex
                    is TextElement -> p.colorHex
                    is VectorPathElement -> p.fillColorHex ?: p.strokeColorHex
                    is VectorIconElement -> p.fillColorHex
                    is DrawStrokeElement -> p.colorHex
                    is ImageElement -> p.borderColorHex
                    else -> design.activePage.backgroundColorHex
                  }
                parseHexColor(hex, TealAccent)
              }

            CanvaStyleBottomNavigationBar(
              uiState = uiState,
              onTabSelected = { tab ->
                if (tab == EditorToolTab.GALLERY) {
                  launchImagePicker(null)
                } else {
                  viewModel.selectTab(tab)
                }
              },
              modifier = Modifier.align(Alignment.BottomCenter),
            )
          }

          // Compact Mobile Pinned Sheet Dialog for Elements, Text, Uploads, Projects
          // Stays fixed in place when keyboard opens or lowers via the down-arrow
          if (!isWideScreen && uiState.isToolPanelOpen) {
            PinnedSheetDialog(
              onDismissRequest = viewModel::closeToolPanel,
              heightFraction = 0.84f,
              containerColor = Color.White,
            ) {
              Box(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Box(
                  modifier =
                    Modifier.width(38.dp)
                      .height(4.dp)
                      .clip(RoundedCornerShape(99.dp))
                      .background(Color(0xFFCBD5E1))
                )
              }
              Box(
                modifier =
                  Modifier.weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
              ) {
                EditorToolPanelContent(
                  activeTab = uiState.activeTab,
                  uiState = uiState,
                  recentDesigns = recentDesigns,
                  onClose = viewModel::closeToolPanel,
                  onSetBackgroundHex = viewModel::setPageBackgroundColor,
                  onAddShape = viewModel::addShape,
                  onAddFrameShape = viewModel::addFrameShape,
                  onAddPhotoGrid = viewModel::addPhotoGrid,
                  onAddCatalogGraphic = { item, tint -> viewModel.addCatalogGraphic(context, item, tint) },
                  onAddVectorIcon = viewModel::addVectorIcon,
                  onAddTable = { r, c, cells -> viewModel.addTable(r, c, cells) },
                  onGenerateAiIcon = { prompt, style -> viewModel.generateAiIcon(context, prompt, style) },
                  onClearAiIconError = viewModel::clearAiIconError,
                  onGenerateAiStudioImage = { prompt, preset, aspect ->
                    viewModel.generateAiStudioImageForCanvas(context, prompt, preset, aspect)
                  },
                  onClearAiImageError = viewModel::clearAiImageError,
                  onAddTextPreset = viewModel::addTextPreset,
                  onAddFontCombination = viewModel::addFontCombination,
                  onPickGalleryImage = { launchImagePicker(null) },
                  onAddUploadedImage = { path -> viewModel.addImageFromPath(path) },
                  onSwitchDesign = onSwitchDesign,
                )
              }
            }
          }

          // Sleek floating feedback pill while separating subject from background or running AI edit
          if (uiState.isRemovingBackground || uiState.isAiImageBusy) {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                shape = RoundedCornerShape(99.dp),
                color = Color.White,
                shadowElevation = 10.dp,
                tonalElevation = 0.dp,
                modifier = Modifier.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(99.dp)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = TealPrimary,
                  )
                  Text(
                    text =
                      if (uiState.isAiImageBusy) uiState.aiImageStatusMessage ?: "Editing with AI…"
                      else "Removing background…",
                    style = MaterialTheme.typography.titleSmall,
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  val primarySel = uiState.primarySelected
  val activeDoc = uiState.design

  // Add to Canvas Modal Sheet (image_8f61a082 in Pure Light Mode)
  if (showAddCanvasSheet) {
    AddToCanvasBottomSheet(
      onDismiss = { showAddCanvasSheet = false },
      onSelectElements = {
        showAddCanvasSheet = false
        viewModel.selectTab(EditorToolTab.ELEMENTS)
      },
      onPickImage = {
        showAddCanvasSheet = false
        launchImagePicker(null)
      },
      onSelectAiStudio = {
        showAddCanvasSheet = false
        viewModel.selectTab(EditorToolTab.ELEMENTS)
      },
      onSelectText = {
        showAddCanvasSheet = false
        viewModel.selectTab(EditorToolTab.TEXT)
      },
      onSelectGallery = {
        showAddCanvasSheet = false
        launchImagePicker(null)
      },
      onSelectUploads = {
        showAddCanvasSheet = false
        viewModel.selectTab(EditorToolTab.UPLOADS)
      },
      onSelectBlend = {
        showAddCanvasSheet = false
        viewModel.openBlendFromBottomBar()
      },
      onSelectProjects = {
        showAddCanvasSheet = false
        viewModel.selectTab(EditorToolTab.PROJECTS)
      },
      onSelectPageColor = {
        showAddCanvasSheet = false
        showPageColorInspectorSheet = true
      },
    )
  }

  // Page Color & Layers Inspector Sheet (when right circular ring tapped with no element selected)
  if (showPageColorInspectorSheet && activeDoc != null) {
    PageInspectorBottomSheet(
      design = activeDoc,
      onDismiss = { showPageColorInspectorSheet = false },
      onSetBackgroundHex = viewModel::setPageBackgroundColor,
      onSelectElement = { id ->
        showPageColorInspectorSheet = false
        viewModel.selectElement(id, additive = false)
        viewModel.openContextSheet(ContextSheet.COLOR, forceOpen = true)
      },
    )
  }

  // File Menu Sheet (image_6209477d in Pure Light Mode, Dark mode removed)
  if (showFileSheet && activeDoc != null) {
    FileMenuBottomSheet(
      design = activeDoc,
      uiState = uiState,
      onDismiss = { showFileSheet = false },
      onRenameClick = { showRenameDialog = true },
      onCreateNewDesign = {
        viewModel.createNewBlankDesign { newId -> onSwitchDesign(newId) }
      },
      onUploadFiles = { launchImagePicker(null) },
      onMakeCopy = {
        viewModel.makeCopyAndSwitch { newId -> onSwitchDesign(newId) }
      },
      onOpenResize = { showResizeDialog = true },
      onToggleGrid = viewModel::toggleGrid,
      onToggleSnap = viewModel::toggleSnapToGuides,
      onSaveNow = viewModel::saveNow,
      onToggleOffline = viewModel::toggleAvailableOffline,
      onToggleStar = viewModel::toggleStarred,
      onMoveToFolder = viewModel::moveToFolder,
      onOpenDownload = {
        downloadOpenedFromShare = false
        showDownloadSheet = true
      },
      onOpenShare = { showShareSheet = true },
      onOpenVersionHistory = { showVersionHistoryDialog = true },
      onMoveToTrash = { viewModel.moveToTrash(onNavigateHome) },
      onToggleHighContrastGuides = viewModel::toggleHighContrastGuides,
      onViewAllComments = { showAllCommentsDialog = true },
      onOpenFindAndReplace = { showFindReplaceDialog = true },
      onOpenAnalytics = { showAnalyticsDialog = true },
      onOpenHelp = { showHelpDialog = true },
    )
  }

  // Share Design Sheet
  if (showShareSheet && activeDoc != null) {
    ShareDesignBottomSheet(
      design = activeDoc,
      onDismiss = { showShareSheet = false },
      onAddCollaborator = viewModel::addCollaborator,
      onChangeAccessLevel = viewModel::updateAccessLevel,
      onCopyLink = { url ->
        copyToClipboard(context, "Vector Phics Link", url)
        scope.launch { snackbarHostState.showSnackbar("Copied link to clipboard") }
      },
      onOpenDownloadOptions = {
        downloadOpenedFromShare = true
        showDownloadSheet = true
      },
      onQuickSharePng = { chooserTitle ->
        viewModel.exportWithOptions(
          context = context,
          format = ExportFormat.PNG,
          scaleMultiplier = 1f,
          qualityOption = ExportQualityOption.HIGH,
          transparentBackground = false,
          saveSettings = false,
        ) { res ->
          val intent =
            ArtboardExportEngine.createShareIntent(
              shareUri = res.shareUri,
              title = activeDoc.title,
              mimeType = res.format.mimeType,
            )
          context.startActivity(Intent.createChooser(intent, chooserTitle))
        }
      },
      onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
    )
  }

  // Download Format Options Sheet (image_288e8444 in Pure Light Mode)
  if (showDownloadSheet && activeDoc != null) {
    DownloadOptionsBottomSheet(
      design = activeDoc,
      uiState = uiState,
      onBack = {
        showDownloadSheet = false
        if (downloadOpenedFromShare) {
          showShareSheet = true
        }
      },
      onOpenShare = { showShareSheet = true },
      onDismiss = {
        viewModel.clearLatestExport()
        showDownloadSheet = false
      },
      onDownload = { format, scale, quality, transparentBg, saveSettings ->
        viewModel.exportWithOptions(
          context = context,
          format = format,
          scaleMultiplier = scale,
          qualityOption = quality,
          transparentBackground = transparentBg,
          saveSettings = saveSettings,
        )
      },
      onShareUri = { uri, mime ->
        val intent = ArtboardExportEngine.createShareIntent(uri, activeDoc.title, mime)
        context.startActivity(Intent.createChooser(intent, "Share ${activeDoc.title}"))
      },
    )
  }

  // Rename Document Dialog
  if (showRenameDialog && activeDoc != null) {
    EditTitleDialog(
      initialText = activeDoc.title,
      onDismiss = { showRenameDialog = false },
      onConfirm = { newTitle ->
        viewModel.renameDocument(newTitle)
        showRenameDialog = false
      },
    )
  }

  // Resize Artboard Dialog
  if (showResizeDialog && activeDoc != null) {
    ResizeArtboardDialog(
      currentDesign = activeDoc,
      onDismiss = { showResizeDialog = false },
      onApply = { presetName, w, h ->
        viewModel.resizeArtboard(presetName, w, h)
        showResizeDialog = false
      },
    )
  }

  // Element Comment Dialog (from Floating Pill)
  if (showCommentDialog && primarySel != null) {
    CommentEditDialog(
      element = primarySel,
      onDismiss = { showCommentDialog = false },
      onSave = { commentText ->
        viewModel.updateSelectedMetadata(comment = commentText)
        showCommentDialog = false
      },
    )
  }

  // Shape Double-Tap Text Label Dialog
  if (liveEditingShape != null) {
    EditShapeLabelDialog(
      shape = liveEditingShape,
      onDismiss = { editingShapeId = null },
      onSave = { newLabel ->
        viewModel.updateSelectedShape { it.copy(labelText = newLabel) }
        editingShapeId = null
      },
    )
  }

  // Find & Replace Dialog
  if (showFindReplaceDialog) {
    FindAndReplaceDialog(
      onDismiss = { showFindReplaceDialog = false },
      onReplace = { find, replace ->
        viewModel.findAndReplaceText(find, replace)
        showFindReplaceDialog = false
      },
    )
  }

  // Version History Dialog
  if (showVersionHistoryDialog) {
    VersionHistoryDialog(
      snapshots = viewModel.getVersionSnapshots(),
      onDismiss = { showVersionHistoryDialog = false },
      onRestore = viewModel::restoreVersionSnapshot,
    )
  }

  // View All Comments Dialog
  if (showAllCommentsDialog && activeDoc != null) {
    AllCommentsDialog(
      elements = activeDoc.activePage.elements,
      onDismiss = { showAllCommentsDialog = false },
      onSelectElement = { id -> viewModel.selectElement(id, additive = false) },
    )
  }

  // Design Analytics Dialog
  if (showAnalyticsDialog && activeDoc != null) {
    DesignAnalyticsDialog(
      design = activeDoc,
      onDismiss = { showAnalyticsDialog = false },
    )
  }

  // Help Gestures Dialog
  if (showHelpDialog) {
    HelpGesturesDialog(onDismiss = { showHelpDialog = false })
  }
}

@Composable
private fun MinimalistEditorTopBar(
  designTitle: String,
  canUndo: Boolean,
  canRedo: Boolean,
  isExporting: Boolean,
  onBackHome: () -> Unit,
  onFileClick: () -> Unit,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onExportClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxWidth().statusBarsPadding().padding(top = 10.dp, start = 14.dp, end = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = Color.White.copy(alpha = 0.96f),
      shadowElevation = 8.dp,
      tonalElevation = 0.dp,
      modifier = Modifier.border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(999.dp)),
    ) {
      Row(
        modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        IconButton(
          onClick = onBackHome,
          modifier = Modifier.size(44.dp).testTag("editor_home_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Home",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        // Design title + dropdown opens File Menu (matches mockup "< Logo draft ▾")
        Row(
          modifier =
            Modifier
              .weight(1f, fill = false)
              .clip(RoundedCornerShape(999.dp))
              .clickable(onClick = onFileClick)
              .padding(horizontal = 8.dp, vertical = 10.dp)
              .testTag("editor_file_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = designTitle.ifBlank { "Untitled" },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Icon(
            Icons.Rounded.KeyboardArrowDown,
            contentDescription = "File menu",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
        }

        IconButton(
          onClick = onUndo,
          enabled = canUndo,
          modifier = Modifier.size(44.dp).testTag("editor_undo_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Undo,
            contentDescription = "Undo",
            tint =
              if (canUndo) MaterialTheme.colorScheme.onSurface
              else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp),
          )
        }

        IconButton(
          onClick = onRedo,
          enabled = canRedo,
          modifier = Modifier.size(44.dp).testTag("editor_redo_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Redo,
            contentDescription = "Redo",
            tint =
              if (canRedo) MaterialTheme.colorScheme.onSurface
              else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp),
          )
        }

        Spacer(Modifier.width(2.dp))

        // Teal "Export" pill button matching mockup
        Surface(
          onClick = onExportClick,
          shape = RoundedCornerShape(999.dp),
          color = TealAccent,
          modifier = Modifier.height(38.dp).testTag("editor_export_button"),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
          ) {
            if (isExporting) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Color.White,
                strokeWidth = 2.dp,
              )
            } else {
              Text(
                text = "Export",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CanvaStyleBottomNavigationBar(
  uiState: EditorUiState,
  onTabSelected: (EditorToolTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tabs = remember {
    listOf(
      EditorToolTab.ELEMENTS,
      EditorToolTab.TEXT,
      EditorToolTab.GALLERY,
      EditorToolTab.UPLOADS,
      EditorToolTab.TOOLS,
      EditorToolTab.PROJECTS,
    )
  }

  Surface(
    color = Color(0xFF0F172A),
    tonalElevation = 0.dp,
    modifier = modifier.fillMaxWidth().navigationBarsPadding(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .padding(top = 8.dp, bottom = 6.dp)
          .width(36.dp)
          .height(4.dp)
          .clip(CircleShape)
          .background(Color(0xFF475569))
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        tabs.forEach { tab ->
          val isSel =
            (tab == EditorToolTab.TOOLS && uiState.isToolsDockOpen) ||
              (uiState.isToolPanelOpen && uiState.activeTab == tab)
          val tint = if (isSel) TealAccent else Color.White

          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable { onTabSelected(tab) }
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("editor_bottom_tab_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = tabIcon(tab),
              contentDescription = tab.label,
              tint = tint,
              modifier = Modifier.size(24.dp),
            )
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium),
              color = tint,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FloatingToolsGridPopup(
  uiState: EditorUiState,
  onSelectTool: (StudioToolMode) -> Unit,
  onSetBrushColor: (String) -> Unit,
  onSetBrushWidth: (Float) -> Unit,
  onClose: () -> Unit,
) {
  val isDrawingOrColorActive =
    uiState.isDrawingMode || uiState.activeToolMode == StudioToolMode.FILL_TOOL

  val primaryGridRows =
    remember {
      listOf(
        listOf(StudioToolMode.SELECT, StudioToolMode.DIRECT_SELECT, StudioToolMode.PEN, StudioToolMode.SHAPE_TOOL),
        listOf(StudioToolMode.TEXT_TOOL, StudioToolMode.PAINT_BRUSH, StudioToolMode.ERASER, StudioToolMode.GRADIENT_TOOL),
        listOf(StudioToolMode.FILL_TOOL, StudioToolMode.HAND_PAN, StudioToolMode.RULER_TOOL, StudioToolMode.ROTATE_TOOL),
        listOf(StudioToolMode.CURVATURE, StudioToolMode.PENCIL, StudioToolMode.LINE_TOOL, StudioToolMode.TABLE_TOOL),
      )
    }

  Surface(
    color = Color.White,
    shape = RoundedCornerShape(22.dp),
    shadowElevation = 14.dp,
    tonalElevation = 0.dp,
    modifier =
      Modifier.width(316.dp)
        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(22.dp))
        .testTag("tools_slide_up_dock"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (isDrawingOrColorActive) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text =
                if (uiState.isEraserActive) "Eraser: tap strokes to erase"
                else if (uiState.activeToolMode == StudioToolMode.FILL_TOOL) "Pick page fill color"
                else "${uiState.activeToolMode.label} • ${uiState.brushStrokeWidthPx.roundToInt()} px",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
              text = "Done",
              style = MaterialTheme.typography.labelLarge,
              color = TealPrimary,
              modifier =
                Modifier.clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onClose)
                  .padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          if (!uiState.isEraserActive && uiState.activeToolMode != StudioToolMode.FILL_TOOL) {
            Slider(
              value = uiState.brushStrokeWidthPx,
              onValueChange = onSetBrushWidth,
              valueRange = 3f..42f,
              colors = SliderDefaults.colors(thumbColor = TealAccent, activeTrackColor = TealAccent),
              modifier = Modifier.height(26.dp),
            )
          }
          if (!uiState.isEraserActive) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(StudioSwatchHexes.take(10)) { hex ->
                val sel = hex.equals(uiState.brushColorHex, ignoreCase = true)
                Box(
                  modifier =
                    Modifier.size(26.dp)
                      .clip(CircleShape)
                      .background(parseHexColor(hex))
                      .border(
                        width = if (sel) 2.5.dp else 1.dp,
                        color = if (sel) TealPrimary else Color(0xFFCBD5E1),
                        shape = CircleShape,
                      )
                      .clickable { onSetBrushColor(hex) }
                )
              }
            }
          }
          HorizontalDivider(color = Color(0xFFE2E8F0))
        }
      }

      primaryGridRows.forEach { rowTools ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          rowTools.forEach { tool ->
            val isSelected =
              uiState.activeToolMode == tool ||
                (tool == StudioToolMode.RULER_TOOL && uiState.showGrid)
            val labelText =
              when (tool) {
                StudioToolMode.PAINT_BRUSH -> "Brush"
                StudioToolMode.FILL_TOOL -> "Picker"
                else -> tool.label
              }
            Surface(
              onClick = { onSelectTool(tool) },
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) TealAccent else Color.Transparent,
              modifier =
                Modifier.weight(1f)
                  .height(64.dp)
                  .testTag("studio_tool_${tool.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = studioToolIcon(tool),
                  contentDescription = tool.label,
                  tint = if (isSelected) Color.White else Color(0xFF334155),
                  modifier = Modifier.size(21.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = labelText,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = if (isSelected) Color.White else Color(0xFF334155),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Sticky Note shortcut strip cleanly accessible
      Surface(
        onClick = { onSelectTool(StudioToolMode.STICKY_NOTE) },
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF8FAFC),
        modifier =
          Modifier.fillMaxWidth()
            .height(36.dp)
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .testTag("studio_tool_sticky_note"),
      ) {
        Row(
          modifier = Modifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = studioToolIcon(StudioToolMode.STICKY_NOTE),
            contentDescription = "Sticky Note",
            tint = Color(0xFFF59E0B),
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Sticky Note",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToCanvasBottomSheet(
  onDismiss: () -> Unit,
  onSelectElements: () -> Unit,
  onPickImage: () -> Unit,
  onSelectAiStudio: () -> Unit,
  onSelectText: () -> Unit,
  onSelectGallery: () -> Unit,
  onSelectUploads: () -> Unit,
  onSelectBlend: () -> Unit,
  onSelectProjects: () -> Unit,
  onSelectPageColor: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color.White,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      Text(
        text = "Add to canvas",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Row 1 matching image_8f61a082
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AddCanvasTile(
          label = "Elements",
          icon = Icons.Rounded.AutoAwesome,
          tileColor = TealAccent,
          onClick = onSelectElements,
          modifier = Modifier.weight(1f).testTag("studio_tab_elements"),
        )
        AddCanvasTile(
          label = "Image",
          icon = Icons.Rounded.AddPhotoAlternate,
          tileColor = Color(0xFF3B82F6),
          onClick = onPickImage,
          modifier = Modifier.weight(1f).testTag("studio_tab_gallery"),
        )
        AddCanvasTile(
          label = "AI Studio",
          icon = Icons.Rounded.AutoFixHigh,
          tileColor = Color(0xFFE11D48),
          onClick = onSelectAiStudio,
          modifier = Modifier.weight(1f),
        )
      }

      // Row 2 matching image_8f61a082
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AddCanvasTile(
          label = "Text",
          icon = Icons.Rounded.TextFields,
          tileColor = Color(0xFF9333EA),
          onClick = onSelectText,
          modifier = Modifier.weight(1f).testTag("studio_tab_text"),
        )
        AddCanvasTile(
          label = "Gallery",
          icon = Icons.Rounded.PhotoCamera,
          tileColor = Color(0xFFF59E0B),
          onClick = onSelectGallery,
          modifier = Modifier.weight(1f),
        )
        AddCanvasTile(
          label = "Upload",
          icon = Icons.Rounded.CloudUpload,
          tileColor = Color(0xFF16A34A),
          onClick = onSelectUploads,
          modifier = Modifier.weight(1f).testTag("studio_tab_uploads"),
        )
      }

      // Row 3 preserving Blend, Projects & Page Color
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onSelectBlend)
              .padding(vertical = 6.dp)
              .testTag("studio_tab_blend"),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F766E),
            modifier = Modifier.size(56.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              BlendModeDockIcon(tint = Color.White, modifier = Modifier.size(26.dp))
            }
          }
          Text(
            text = "Blend",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        AddCanvasTile(
          label = "Projects",
          icon = Icons.Rounded.FolderOpen,
          tileColor = Color(0xFF475569),
          onClick = onSelectProjects,
          modifier = Modifier.weight(1f).testTag("studio_tab_projects"),
        )

        AddCanvasTile(
          label = "BG Color",
          icon = Icons.Rounded.FormatColorFill,
          tileColor = Color(0xFF0891B2),
          onClick = onSelectPageColor,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun AddCanvasTile(
  label: String,
  icon: ImageVector,
  tileColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = tileColor,
      modifier = Modifier.size(56.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PageInspectorBottomSheet(
  design: DesignDocument,
  onDismiss: () -> Unit,
  onSetBackgroundHex: (String) -> Unit,
  onSelectElement: (String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Page Color, 1 = Layers

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color.White,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 18.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        listOf("Color" to 0, "Layers (${design.activePage.elements.size})" to 1).forEach { (title, idx) ->
          val isSel = selectedTab == idx
          Surface(
            onClick = { selectedTab = idx },
            shape = RoundedCornerShape(12.dp),
            color = if (isSel) TealContainerLight.copy(alpha = 0.45f) else Color(0xFFF8FAFC),
            modifier =
              Modifier.height(38.dp)
                .border(
                  width = if (isSel) 1.5.dp else 1.dp,
                  color = if (isSel) TealAccent else Color(0xFFE2E8F0),
                  shape = RoundedCornerShape(12.dp),
                ),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSel) TealOnContainerLight else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (selectedTab == 0) {
        Text(
          text = "Canvas Background",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          StudioSwatchHexes.chunked(8).forEach { rowHexes ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowHexes.forEach { hex ->
                val isSel = hex.equals(design.activePage.backgroundColorHex, ignoreCase = true)
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .height(36.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(parseHexColor(hex))
                      .border(
                        width = if (isSel) 2.5.dp else 1.dp,
                        color = if (isSel) TealAccent else Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onSetBackgroundHex(hex) }
                )
              }
            }
          }
        }
      } else {
        val elements = design.activePage.elements.asReversed()
        if (elements.isEmpty()) {
          Text(
            text = "No layers yet. Tap the + button to add text, shapes, or images.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(elements, key = { it.id }) { el ->
              Surface(
                onClick = { onSelectElement(el.id) },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = el.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = "Inspect",
                    style = MaterialTheme.typography.labelLarge,
                    color = TealPrimary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InlineLiveTextEditorBar(
  element: TextElement,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onOpenColor: () -> Unit,
  onOpenBlend: () -> Unit,
  onOpenFont: () -> Unit,
  onOpenSize: () -> Unit,
  onOpenFormat: () -> Unit = {},
  onOpenStyles: () -> Unit = {},
  onDone: () -> Unit,
) {
  Surface(
    color = Color.White,
    tonalElevation = 0.dp,
    shadowElevation = 8.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding(),
    ) {
      HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE2E8F0))
      Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = element.text,
          onValueChange = { updated -> onUpdateText { it.copy(text = updated) } },
          placeholder = { Text("Type English or বাংলা text...") },
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("inline_text_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.size(28.dp)
                  .clip(CircleShape)
                  .background(parseHexColor(element.colorHex))
                  .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                  .clickable(onClick = onOpenColor)
            )
            OutlinedButton(onClick = onOpenFont, modifier = Modifier.height(34.dp).testTag("inline_text_font_button")) {
              Text(StudioFonts.find(element.fontFamilyKey).displayName, maxLines = 1)
            }
            OutlinedButton(onClick = onOpenSize, modifier = Modifier.height(34.dp)) {
              Text("${element.fontSizeSp.roundToInt()} pt")
            }
            OutlinedButton(
              onClick = onOpenFormat,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp).testTag("inline_text_format_button"),
            ) {
              Text("Format", maxLines = 1)
            }
            OutlinedButton(
              onClick = onOpenStyles,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp).testTag("inline_text_styles_button"),
            ) {
              Text("Styles", maxLines = 1)
            }
            OutlinedButton(
              onClick = {
                val nextAlign =
                  when (element.textAlign) {
                    CanvasTextAlign.LEFT -> CanvasTextAlign.CENTER
                    CanvasTextAlign.CENTER -> CanvasTextAlign.RIGHT
                    CanvasTextAlign.RIGHT -> CanvasTextAlign.LEFT
                  }
                onUpdateText { it.copy(textAlign = nextAlign) }
              },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp).testTag("inline_text_align_button"),
            ) {
              Text(element.textAlign.name.lowercase().replaceFirstChar { it.uppercase() }, maxLines = 1)
            }
            OutlinedButton(
              onClick = onOpenBlend,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp).testTag("inline_text_blend_button"),
            ) {
              BlendModeDockIcon(tint = TealPrimary, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(
                if (element.blendMode != ElementBlendMode.NORMAL) element.blendMode.label else "Blend",
                maxLines = 1,
              )
            }
            IconButton(
              onClick = { onUpdateText { it.copy(isBold = !it.isBold) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (element.isBold) TealContainerLight else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatBold, contentDescription = "Bold") }
            IconButton(
              onClick = { onUpdateText { it.copy(isItalic = !it.isItalic) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (element.isItalic) TealContainerLight else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatItalic, contentDescription = "Italic") }
            IconButton(
              onClick = { onUpdateText { it.copy(isUnderline = !it.isUnderline) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (element.isUnderline) TealContainerLight else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatUnderlined, contentDescription = "Underline") }
            IconButton(
              onClick = { onUpdateText { it.copy(isStrikethrough = !it.isStrikethrough) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (element.isStrikethrough) TealContainerLight else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatStrikethrough, contentDescription = "Strikethrough") }
          }
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            onClick = onDone,
            shape = CircleShape,
            color = TealPrimary,
            modifier = Modifier.size(38.dp).testTag("inline_text_done"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Check, contentDescription = "Done editing text", tint = Color.White)
            }
          }
        }
      }
    }
  }
}

private fun tabIcon(tab: EditorToolTab): ImageVector =
  when (tab) {
    EditorToolTab.ELEMENTS -> Icons.Rounded.Category
    EditorToolTab.BLEND -> Icons.Rounded.Layers
    EditorToolTab.TEXT -> Icons.Rounded.TextFields
    EditorToolTab.GALLERY -> Icons.Rounded.PhotoCamera
    EditorToolTab.UPLOADS -> Icons.Rounded.CloudUpload
    EditorToolTab.TOOLS -> Icons.Rounded.Build
    EditorToolTab.PROJECTS -> Icons.Rounded.FolderOpen
  }

@Composable
private fun EditTitleDialog(
  initialText: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var value by remember { mutableStateOf(initialText) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rename Design") },
    text = {
      OutlinedTextField(
        value = value,
        onValueChange = { value = it },
        label = { Text("Document title") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("edit_text_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(value) },
        enabled = value.isNotBlank(),
        modifier = Modifier.testTag("confirm_edit_text_button"),
      ) {
        Text("Apply")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun ResizeArtboardDialog(
  currentDesign: DesignDocument,
  onDismiss: () -> Unit,
  onApply: (String, Int, Int) -> Unit,
) {
  var widthText by remember { mutableStateOf(currentDesign.widthPx.toString()) }
  var heightText by remember { mutableStateOf(currentDesign.heightPx.toString()) }
  var selectedPreset by remember { mutableStateOf(currentDesign.presetName) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Resize Artboard") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = widthText,
            onValueChange = {
              widthText = it.filter { ch -> ch.isDigit() }.take(4)
              selectedPreset = "Custom"
            },
            label = { Text("Width") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = heightText,
            onValueChange = {
              heightText = it.filter { ch -> ch.isDigit() }.take(4)
              selectedPreset = "Custom"
            },
            label = { Text("Height") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Text("Quick Presets", style = MaterialTheme.typography.labelLarge)
        TemplatesCatalog.presets.take(6).chunked(2).forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            pair.forEach { preset ->
              OutlinedButton(
                onClick = {
                  widthText = preset.widthPx.toString()
                  heightText = preset.heightPx.toString()
                  selectedPreset = preset.name
                },
                modifier = Modifier.weight(1f),
              ) {
                Text(preset.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val w = widthText.toIntOrNull()?.coerceIn(50, 8000) ?: currentDesign.widthPx
          val h = heightText.toIntOrNull()?.coerceIn(50, 8000) ?: currentDesign.heightPx
          onApply(selectedPreset, w, h)
        }
      ) {
        Text("Resize")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
