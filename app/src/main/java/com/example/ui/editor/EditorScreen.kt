package com.example.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.export.ArtboardExportEngine
import com.example.model.CanvasTextAlign
import com.example.model.DesignDocument
import com.example.model.DrawStrokeElement
import com.example.model.ElementBlendMode
import com.example.model.ExportFormat
import com.example.model.ExportQualityOption
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioFonts
import com.example.model.StudioToolMode
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import com.example.image.AppBitmapCache
import com.example.ui.components.ArtboardPreview
import com.example.ui.components.CustomArtboardBottomSheet
import com.example.ui.components.PinnedSheetDialog
import com.example.ui.components.VectorIconPathCache
import com.example.ui.components.clearRendererEffectCaches
import com.example.ui.home.DesignsListUiState
import com.example.ui.theme.DaylightStudioPalette
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LightStudioColorScheme
import com.example.ui.theme.LocalStudioPalette
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainerLight
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.VectorPhicsTypography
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
  val context = LocalContext.current
  val hostDarkTheme = LocalStudioPalette.current.isDark
  DisposableEffect(context, hostDarkTheme) {
    val activity = context as? ComponentActivity
    activity?.enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )
    onDispose {
      activity?.enableEdgeToEdge(
        statusBarStyle =
          if (hostDarkTheme) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        navigationBarStyle =
          if (hostDarkTheme) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
          else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      )
    }
  }

  CompositionLocalProvider(LocalStudioPalette provides DaylightStudioPalette) {
    MaterialTheme(
      colorScheme = LightStudioColorScheme,
      typography = VectorPhicsTypography,
    ) {
      EditorScreenContent(
        viewModel = viewModel,
        designsStateFlow = designsStateFlow,
        onNavigateHome = onNavigateHome,
        onSwitchDesign = onSwitchDesign,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorScreenContent(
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
  val studioPalette = LocalStudioPalette.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var showRenameDialog by remember { mutableStateOf(false) }
  var showResizeDialog by remember { mutableStateOf(false) }
  var showNewCustomArtboardSheet by remember { mutableStateOf(false) }
  var showFileSheet by remember { mutableStateOf(false) }
  var showShareSheet by remember { mutableStateOf(false) }
  var showDownloadSheet by remember { mutableStateOf(false) }
  var downloadOpenedFromShare by remember { mutableStateOf(false) }
  var showAddCanvasSheet by remember { mutableStateOf(false) }
  var showPageColorInspectorSheet by remember { mutableStateOf(false) }
  var pageInspectorInitialTab by remember { mutableIntStateOf(0) }
  var showCommentDialog by remember { mutableStateOf(false) }
  var showLinkDialog by remember { mutableStateOf(false) }
  var showTimingDialog by remember { mutableStateOf(false) }
  var showAltTextDialog by remember { mutableStateOf(false) }
  var showFindReplaceDialog by remember { mutableStateOf(false) }
  var showVersionHistoryDialog by remember { mutableStateOf(false) }
  var showAllCommentsDialog by remember { mutableStateOf(false) }
  var showAnalyticsDialog by remember { mutableStateOf(false) }
  var showHelpDialog by remember { mutableStateOf(false) }
  var activeTopMenu by remember { mutableStateOf<EditorTopMenu?>(null) }
  var activeToolFlyout by remember { mutableStateOf<EditorToolFlyout?>(null) }
  var showNeoTextSheet by remember { mutableStateOf(false) }
  var showSaveAsSheet by remember { mutableStateOf(false) }
  var showUnsavedExitDialog by remember { mutableStateOf(false) }
  var neoToastMessage by remember { mutableStateOf<String?>(null) }
  var activeColorTargetStroke by remember { mutableStateOf(false) }
  var editingShapeId by remember { mutableStateOf<String?>(null) }
  var editingTextElementId by remember { mutableStateOf<String?>(null) }
  var initialInlineTextValue by remember { mutableStateOf<String?>(null) }
  var pendingFrameShapeId by remember { mutableStateOf<String?>(null) }
  var pendingCustomFontIsBangla by remember { mutableStateOf(false) }
  var pendingVectorImportUri by remember { mutableStateOf<android.net.Uri?>(null) }
  val prefersReducedMotion = rememberEditorPrefersReducedMotion()
  val keyboardController = LocalSoftwareKeyboardController.current

  fun startEditingText(textEl: TextElement) {
    if (textEl.isLocked) return
    viewModel.beginInlineTextEdit(textEl.id)
    initialInlineTextValue = textEl.text
    editingTextElementId = textEl.id
  }

  fun finishEditingText(preserveSelection: Boolean = false) {
    if (editingTextElementId != null) {
      viewModel.commitInlineTextEdit()
      editingTextElementId = null
      initialInlineTextValue = null
      if (!preserveSelection) {
        viewModel.clearActiveTextSelection()
      }
      keyboardController?.hide()
    }
  }

  // Toast auto-dismiss after 1.4s matching HTML spec
  LaunchedEffect(neoToastMessage) {
    if (neoToastMessage != null) {
      kotlinx.coroutines.delay(1400L)
      neoToastMessage = null
    }
  }

  // Imported image / new element fade + 95% -> 100% scale-in feedback
  val canvasEntryScale = remember { Animatable(1f) }
  val canvasEntryAlpha = remember { Animatable(1f) }
  var lastElementCount by remember { mutableIntStateOf(uiState.design?.activePage?.elements?.size ?: -1) }
  val currentElementCount = uiState.design?.activePage?.elements?.size ?: 0
  LaunchedEffect(currentElementCount) {
    if (lastElementCount >= 0 && currentElementCount > lastElementCount && !prefersReducedMotion) {
      canvasEntryScale.snapTo(0.95f)
      canvasEntryAlpha.snapTo(0.35f)
      canvasEntryScale.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 420f))
      canvasEntryAlpha.snapTo(1f)
    } else if (prefersReducedMotion) {
      canvasEntryScale.snapTo(1f)
      canvasEntryAlpha.snapTo(1f)
    }
    lastElementCount = currentElementCount
  }

  val importAnyFileLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        val mime = runCatching { context.contentResolver.getType(uri).orEmpty().lowercase() }.getOrDefault("")
        val path = uri.lastPathSegment.orEmpty().lowercase()
        val isVectorOrPdf =
          mime.contains("svg") ||
            mime.contains("postscript") ||
            mime.contains("eps") ||
            mime.contains("pdf") ||
            path.endsWith(".svg") ||
            path.endsWith(".eps") ||
            path.endsWith(".ps") ||
            path.endsWith(".ai") ||
            path.endsWith(".pdf")
        if (isVectorOrPdf) {
          viewModel.importVectorFileToCanvas(context, uri)
          neoToastMessage = if (mime.contains("pdf") || path.endsWith(".pdf")) "Importing PDF…" else "Importing vector…"
        } else {
          viewModel.importPickedImage(context, uri, null)
          neoToastMessage = "Imported image"
        }
      }
    }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        viewModel.importPickedImage(context, uri, pendingFrameShapeId)
      }
      pendingFrameShapeId = null
    }

  val customFontPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
      if (uris.isNotEmpty()) {
        viewModel.importCustomFonts(context, uris, isBangla = pendingCustomFontIsBangla)
      }
    }

  val vectorFilePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        pendingVectorImportUri = uri
      }
    }

  val launchImagePicker: (String?) -> Unit = { frameShapeId ->
    pendingFrameShapeId = frameShapeId
    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
  }

  val launchCustomFontPicker: (Boolean) -> Unit = { isBangla ->
    pendingCustomFontIsBangla = isBangla
    customFontPickerLauncher.launch(
      arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "application/octet-stream", "*/*")
    )
  }

  val launchVectorFilePicker: () -> Unit = {
    vectorFilePickerLauncher.launch(arrayOf("image/svg+xml", "application/postscript", "application/eps", "*/*"))
  }

  val liveEditingText =
    uiState.design?.activePage?.elements?.firstOrNull { it.id == editingTextElementId } as? TextElement
  val liveEditingShape =
    uiState.design?.activePage?.elements?.firstOrNull { it.id == editingShapeId } as? ShapeElement

  DisposableEffect(context) {
    val appCtx = context.applicationContext
    val callbacks =
      object : ComponentCallbacks2 {
        override fun onConfigurationChanged(newConfig: Configuration) = Unit

        @Suppress("DEPRECATION")
        override fun onLowMemory() {
          AppBitmapCache.clearAll()
          VectorIconPathCache.trimCaches(fullClear = true)
          StudioFonts.trimCaches()
          clearRendererEffectCaches()
        }

        override fun onTrimMemory(level: Int) {
          AppBitmapCache.trimMemory(level)
          val critical =
            level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE ||
              level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
          VectorIconPathCache.trimCaches(fullClear = critical)
          if (critical || level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            StudioFonts.trimCaches()
            clearRendererEffectCaches()
          }
        }
      }
    appCtx.registerComponentCallbacks(callbacks)
    onDispose {
      appCtx.unregisterComponentCallbacks(callbacks)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.attachContext(context)
    viewModel.loadUploadsDirectory(context)
    viewModel.loadAiIconsDirectory(context)
    viewModel.loadAiStudioImagesDirectory(context)
    viewModel.loadCustomFontsDirectory(context)
  }

  LaunchedEffect(uiState.messageBanner) {
    val msg = uiState.messageBanner
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessageBanner()
    }
  }

  val hasUnsavedChanges =
    uiState.isSaving || uiState.saveStatusLabel != "All changes saved"

  fun requestNavigateHome() {
    if (hasUnsavedChanges) {
      showUnsavedExitDialog = true
    } else {
      onNavigateHome()
    }
  }

  BackHandler(enabled = true) {
    when {
      showUnsavedExitDialog -> showUnsavedExitDialog = false
      activeTopMenu != null -> activeTopMenu = null
      showNeoTextSheet -> showNeoTextSheet = false
      showSaveAsSheet -> showSaveAsSheet = false
      showDownloadSheet -> showDownloadSheet = false
      activeToolFlyout != null -> activeToolFlyout = null
      showAddCanvasSheet -> showAddCanvasSheet = false
      showPageColorInspectorSheet -> showPageColorInspectorSheet = false
      editingTextElementId != null -> finishEditingText()
      editingShapeId != null -> editingShapeId = null
      uiState.isVectorDraftingMode -> viewModel.cancelDraftPath()
      uiState.isDirectNodeEditing -> viewModel.exitDirectNodeEditing()
      uiState.activeToolMode == StudioToolMode.GRADIENT_TOOL ||
        uiState.eyedropperGradientTargetStopIndex != null -> viewModel.exitGradientTool()
      uiState.isBrushOptionsOpen -> viewModel.closeBrushOptions()
      uiState.activeContextSheet != null -> viewModel.openContextSheet(null)
      uiState.selectedIds.isNotEmpty() -> viewModel.clearSelection()
      uiState.isToolsDockOpen -> viewModel.closeToolsDock()
      uiState.isToolPanelOpen -> viewModel.closeToolPanel()
      else -> requestNavigateHome()
    }
  }

  Scaffold(
    containerColor = Color.White,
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
      BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(innerPadding).background(SoftCanvasBg)) {
        val isWideScreen = false
        val isGradientPanelOpen =
          uiState.activeToolMode == StudioToolMode.GRADIENT_TOOL ||
            uiState.eyedropperGradientTargetStopIndex != null
        val isArtboardColorSheetOpen =
          uiState.selectedElements.isEmpty() &&
            (uiState.activeContextSheet == ContextSheet.COLOR ||
              uiState.activeContextSheet == ContextSheet.STROKE_COLOR)
        val isDockedMode =
          liveEditingText != null ||
            liveEditingShape != null ||
            uiState.isVectorDraftingMode ||
            (uiState.isDrawingMode && !uiState.isToolsDockOpen) ||
            uiState.activeToolMode == StudioToolMode.TOUCH_TYPE_TOOL ||
            isGradientPanelOpen ||
            isArtboardColorSheetOpen ||
            uiState.selectedElements.isNotEmpty()

        Box(modifier = Modifier.fillMaxSize().background(SoftCanvasBg)) {
          Column(modifier = Modifier.fillMaxSize().background(SoftCanvasBg)) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
              if (false) {
                NavigationRail(
                  containerColor = studioPalette.editorSurface,
                  modifier = Modifier.fillMaxHeight(),
                ) {
                  listOf(EditorToolTab.TOOLS, EditorToolTab.TEXT).forEach { tab ->
                    NavigationRailItem(selected = false, onClick = {}, icon = {}, label = {})
                  }
                }
                VerticalDivider(color = studioPalette.homeCardBorder)

                AnimatedVisibility(
                  visible = false,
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
                      onImportCustomFont = launchCustomFontPicker,
                      onImportVectorFile = launchVectorFilePicker,
                      onPickGalleryImage = { launchImagePicker(null) },
                      onAddUploadedImage = { path -> viewModel.addImageFromPath(path) },
                      onSwitchDesign = onSwitchDesign,
                      onInsertSampleGraphic = { viewModel.insertSampleGraphicToCanvas(context) },
                      onRenameClick = { showRenameDialog = true },
                      onCreateNewDesign = { showNewCustomArtboardSheet = true },
                      onMakeCopy = { viewModel.makeCopyAndSwitch { newId -> onSwitchDesign(newId) } },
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
                      modifier = Modifier.width(300.dp).fillMaxHeight(),
                    )
                    VerticalDivider(color = studioPalette.homeCardBorder)
                  }
                }
              }

              // Clean Artboard Workspace (Midnight Dark / Daylight Light)
              Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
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
                brushNibAngleDeg = uiState.brushNibAngleDeg,
                brushNibRoundnessPct = uiState.brushNibRoundnessPct,
                draftPathNodes = uiState.draftPathNodes,
                selectedDraftNodeIndex = uiState.selectedDraftNodeIndex,
                isDirectNodeEditing = uiState.isDirectNodeEditing,
                selectedVectorNodeIndex = uiState.selectedVectorNodeIndex,
                onUpdateZoomAndPan = viewModel::setZoomAndPan,
                onSnapGuidesChanged = viewModel::setSnapGuides,
                onSelectElement = viewModel::selectElement,
                onSelectMultipleElements = viewModel::selectElementsByMarquee,
                onSampleEyedropperColor = { hex ->
                  viewModel.applyEyedropperSampledHex(hex, fallbackForStroke = activeColorTargetStroke)
                },
                onClearSelection = {
                  finishEditingText()
                  editingShapeId = null
                  viewModel.clearSelection()
                },
                onBeginGesture = viewModel::beginElementGesture,
                onDragSelected = viewModel::dragSelectedElements,
                onUpdateElementLive = viewModel::updateSingleElementLive,
                onUpdateElementsLive = viewModel::updateElementsLive,
                onCommitGesture = viewModel::commitElementGesture,
                onCancelGesture = viewModel::cancelElementGesture,
                onDoubleTapText = { textEl -> startEditingText(textEl) },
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
                selectedTouchCharIndex = uiState.selectedTouchCharIndex,
                onAttachTypeOnPath = { id, isVert -> viewModel.attachTypeOnPathToElement(id, isVert) },
                onAttachAreaType = { id, isVert -> viewModel.attachAreaTypeToElement(id, isVert) },
                onSelectTouchChar = viewModel::selectTouchChar,
                onUpdateTouchCharLive = viewModel::updateTouchCharTransformLive,
                onCommitTouchCharGesture = viewModel::commitElementGesture,
                selectedGradientStopIndex = uiState.selectedGradientStopIndex,
                onSelectGradientStop = viewModel::selectGradientStop,
                onUpdateGradientLive = viewModel::updateElementGradientLive,
                onAddGradientStopOnLine = viewModel::addGradientStopAt,
                onAddFreeformPointOnShape = viewModel::addFreeformPointAt,
                onExitGradientTool = viewModel::exitGradientTool,
                onConvertShapeToPath = viewModel::convertShapeToEditablePath,
                onInsertVectorNode = viewModel::insertVectorNodeOnClosestSegment,
                onDeleteVectorNode = viewModel::deleteVectorNodeAt,
                onToggleVectorNodeSmooth = viewModel::toggleVectorNodeSmoothAt,
                liquifyBrushSizeDp = uiState.liquifyBrushSizeDp,
                liquifyBrushWidthDp = uiState.liquifyBrushWidthDp,
                liquifyBrushHeightDp = uiState.liquifyBrushHeightDp,
                liquifyBrushAngleDeg = uiState.liquifyBrushAngleDeg,
                liquifyShowBrushSize = uiState.liquifyShowBrushSize,
                onPrepareLiquifyPath = viewModel::prepareElementForLiquifyLive,
                onApplyLiquifyBrush = viewModel::applyLiquifyBrush,
                onPrepareWidthTool = viewModel::prepareElementForWidthTool,
                onApplyWidthToolAtPoint = viewModel::applyWidthToolAtPoint,
                onOpenComment = { showCommentDialog = true },
                onEditSelected = {
                  when (val sel = uiState.primarySelected) {
                    is TextElement -> startEditingText(sel)
                    is ShapeElement -> editingShapeId = sel.id
                    is TableElement -> viewModel.openContextSheet(ContextSheet.TABLE_EDIT, forceOpen = true)
                    else -> if (sel != null) viewModel.openContextSheet(ContextSheet.STYLE, forceOpen = true)
                  }
                },
                onDuplicateSelected = viewModel::duplicateSelected,
                onDeleteSelected = viewModel::deleteSelected,
                onToggleGroup = {
                  if (uiState.isGroupedSelection) viewModel.ungroupSelected()
                  else viewModel.groupSelected()
                },
                onToggleLock = viewModel::toggleLockSelected,
                onToggleMultiSelect = { viewModel.toggleMultiSelectMode() },
                onOpenMoreSheet = { viewModel.openContextSheet(ContextSheet.MORE, forceOpen = true) },
                canPaste = uiState.canPaste,
                isQuickFlowEnabled = uiState.isQuickFlowEnabled,
                onCopySelected = viewModel::copySelected,
                onPasteClipboard = viewModel::pasteClipboard,
                onAlignSelected = viewModel::alignSelected,
                onChangeToFrame = viewModel::convertSelectedShapeToFrame,
                onCreateComponent = viewModel::createComponentFromSelected,
                onOpenLinkDialog = { showLinkDialog = true },
                onOpenTimingDialog = { showTimingDialog = true },
                onOpenAltTextDialog = { showAltTextDialog = true },
                onToggleQuickFlow = viewModel::toggleQuickFlow,
                onAddArtboardPage = { viewModel.addArtboardPage() },
                onDuplicateCurrentPage = { viewModel.duplicateActivePage() },
                onSwitchPage = viewModel::switchPage,
                onDeletePage = viewModel::deletePage,
                onOpenResizeArtboard = { showResizeDialog = true },
                editingTextElementId = editingTextElementId,
                onInlineTextChange = viewModel::updateTextContentLive,
                onInlineTextSelectionChange = viewModel::setActiveTextSelection,
                onInlineTextDone = { finishEditingText() },
                topReserveDp = if (liveEditingText != null) 70f else 104f,
                bottomReserveDp = if (isDockedMode) 12f else 156f,
                  modifier =
                    Modifier.fillMaxSize()
                      .graphicsLayer {
                        scaleX = canvasEntryScale.value
                        scaleY = canvasEntryScale.value
                        alpha = canvasEntryAlpha.value
                      },
                )
                if (uiState.isDrawingMode && !uiState.isToolsDockOpen && uiState.isBrushOptionsOpen) {
                  Box(
                    modifier =
                      Modifier.fillMaxSize()
                        .clickable(
                          interactionSource = remember { MutableInteractionSource() },
                          indication = null,
                          onClick = { viewModel.closeBrushOptions() },
                        )
                        .testTag("brush_options_outside_dismiss"),
                  )
                }
              }
            }

            // Bottom Dock: Compact keyboard text bar / Pen & Curvature bar / Drawing strip / Element Inspector Dock
            EditorBottomDockSection(
              uiState = uiState,
              design = design,
              liveEditingText = liveEditingText,
              liveEditingShape = liveEditingShape,
              initialInlineTextValue = initialInlineTextValue,
              isGradientPanelOpen = isGradientPanelOpen,
              isArtboardColorSheetOpen = isArtboardColorSheetOpen,
              viewModel = viewModel,
              onUpdateInitialInlineText = { initialInlineTextValue = it },
              onClearEditingText = {
                editingTextElementId = null
                initialInlineTextValue = null
                keyboardController?.hide()
              },
              onStartEditingText = { startEditingText(it) },
              onFinishEditingText = { preserve -> finishEditingText(preserveSelection = preserve) },
              onSetEditingShapeId = { editingShapeId = it },
              onShowToast = { neoToastMessage = it },
              onLaunchImagePicker = launchImagePicker,
              onLaunchCustomFontPicker = launchCustomFontPicker,
            )
          }

          // Dismiss Color / Stroke picker sheet when tapping anywhere outside the panel
          if ((uiState.activeContextSheet == ContextSheet.COLOR ||
              uiState.activeContextSheet == ContextSheet.STROKE_COLOR) &&
            uiState.activeToolMode != StudioToolMode.EYEDROPPER
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .fillMaxHeight()
                  .padding(bottom = 368.dp)
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { viewModel.openContextSheet(null) },
                  )
                  .testTag("color_sheet_outside_dismiss"),
            )
          }

          // Dismiss menu panel or open tool flyout when tapping outside
          if (activeTopMenu != null || activeToolFlyout != null) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                      activeTopMenu = null
                      activeToolFlyout = null
                    },
                  ),
            )
          }

          // Floating Top Box + Menu Options Panel + Background Export/Import Banner
          Column(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding().padding(top = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            NeoEditorTopBox(
              title = design.title,
              canUndo = uiState.canUndo,
              canRedo = uiState.canRedo,
              activeMenu = activeTopMenu,
              prefersReducedMotion = prefersReducedMotion,
              onTitleClick = { showRenameDialog = true },
              onUndo = viewModel::undo,
              onRedo = viewModel::redo,
              onToggleMenu = { menu ->
                activeToolFlyout = null
                if (menu == EditorTopMenu.HOME) {
                  activeTopMenu = null
                  requestNavigateHome()
                } else {
                  activeTopMenu = if (activeTopMenu == menu) null else menu
                }
              },
            )
            NeoEditorMenuPanel(
              activeMenu = activeTopMenu,
              prefersReducedMotion = prefersReducedMotion,
              onSelectItem = { menu, label ->
                activeTopMenu = null
                when {
                  menu == EditorTopMenu.HOME -> {
                    when (label) {
                      "New" -> showNewCustomArtboardSheet = true
                      else -> requestNavigateHome()
                    }
                  }
                  menu == EditorTopMenu.FILE ->
                    when (label) {
                      "New" -> showNewCustomArtboardSheet = true
                      "Open" -> {
                        importAnyFileLauncher.launch(
                          arrayOf("image/svg+xml", "application/postscript", "application/eps", "application/pdf", "image/*", "*/*")
                        )
                      }
                      "Import" -> {
                        importAnyFileLauncher.launch(
                          arrayOf("image/*", "image/svg+xml", "application/postscript", "application/eps", "application/pdf", "*/*")
                        )
                      }
                      "Save" -> {
                        viewModel.saveNow()
                        neoToastMessage = "Saved"
                      }
                      "Save as" -> {
                        activeToolFlyout = null
                        showSaveAsSheet = true
                      }
                      "Export" -> {
                        activeToolFlyout = null
                        downloadOpenedFromShare = false
                        showDownloadSheet = true
                      }
                      "Share" -> showShareSheet = true
                      else -> neoToastMessage = label
                    }
                  menu == EditorTopMenu.EDIT ->
                    when (label) {
                      "Undo" -> viewModel.undo()
                      "Redo" -> viewModel.redo()
                      "Edit artboard" -> {
                        activeToolFlyout = null
                        showResizeDialog = true
                      }
                      "Copy" -> {
                        viewModel.copySelected()
                        neoToastMessage = if (uiState.selectedIds.isEmpty()) "Select an object first" else "Copied"
                      }
                      "Paste" -> viewModel.pasteClipboard()
                      "Duplicate" -> viewModel.duplicateSelected()
                      "Delete" -> viewModel.deleteSelected()
                      "Select all" -> viewModel.selectAllElements()
                      else -> neoToastMessage = label
                    }
                  menu == EditorTopMenu.OBJECT ->
                    when (label) {
                      "Group" -> viewModel.groupSelected()
                      "Ungroup" -> viewModel.ungroupSelected()
                      "Create outlines" -> {
                        val count = viewModel.createOutlinesFromSelectedText()
                        neoToastMessage =
                          if (count > 0) "Created $count letter outlines"
                          else "Select a text object first"
                      }
                      "Arrange" -> viewModel.openContextSheet(ContextSheet.LAYERS, forceOpen = true)
                      "Align" -> viewModel.openContextSheet(ContextSheet.POSITION, forceOpen = true)
                      "Rotate" -> viewModel.openContextSheet(ContextSheet.POSITION, forceOpen = true)
                      "Flip" -> viewModel.openContextSheet(ContextSheet.REFLECT, forceOpen = true)
                      "Lock" -> viewModel.toggleLockSelected()
                      "Hide" -> viewModel.toggleHideSelected()
                      else -> neoToastMessage = label
                    }
                  menu == EditorTopMenu.EFFECT ->
                    when (label) {
                      "Drop shadow", "Blur", "Glow" -> {
                        if (uiState.selectedIds.isNotEmpty()) {
                          viewModel.openContextSheet(ContextSheet.EFFECTS, forceOpen = true)
                        } else {
                          neoToastMessage = "Select an object first"
                        }
                      }
                      "Opacity" -> {
                        if (uiState.selectedIds.isNotEmpty()) {
                          viewModel.openContextSheet(ContextSheet.TRANSPARENCY, forceOpen = true)
                        } else {
                          neoToastMessage = "Select an object first"
                        }
                      }
                      "Blend mode" -> viewModel.openBlendFromBottomBar()
                      "Gradient" -> {
                        if (uiState.selectedIds.isNotEmpty()) {
                          viewModel.openContextSheet(ContextSheet.COLOR, forceOpen = true)
                        } else {
                          neoToastMessage = "Select an object first"
                        }
                      }
                      else -> neoToastMessage = label
                    }
                }
              },
            )
            AnimatedVisibility(
              visible = uiState.isExporting || uiState.isImporting,
              enter = fadeIn() + slideInVertically { -it / 2 },
              exit = fadeOut() + slideOutVertically { -it / 2 },
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftAmber,
                shadowElevation = 4.dp,
                modifier =
                  Modifier.padding(top = 8.dp, start = 16.dp, end = 16.dp)
                    .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(16.dp))
                    .testTag("background_task_banner"),
              ) {
                Row(
                  modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = NeoEdBlack,
                  )
                  Text(
                    text =
                      uiState.activeTaskLabel
                        ?: if (uiState.isExporting) "Exporting…" else "Importing SVG / EPS…",
                    fontFamily = NeoEdSpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = NeoEdBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  TextButton(
                    onClick = viewModel::cancelBackgroundTask,
                    modifier = Modifier.testTag("background_task_cancel_button"),
                  ) {
                    Text(
                      text = "Cancel",
                      fontFamily = NeoEdSpaceGrotesk,
                      fontWeight = FontWeight.Bold,
                      color = NeoEdBlack,
                    )
                  }
                }
              }
            }
          }

          // Unified Horizontal Scrollable Bottom Tool Bar with grouped flyout popovers
          if (!isDockedMode) {
            NeoEditorBottomToolStrip(
              uiState = uiState,
              textSheetOpen = showNeoTextSheet,
              activeToolFlyout = activeToolFlyout,
              prefersReducedMotion = prefersReducedMotion,
              onSelectTool = { mode ->
                activeToolFlyout = null
                viewModel.selectStudioTool(mode)
                neoToastMessage = mode.label
              },
              onChangeToolFlyout = { activeToolFlyout = it },
              onAddShape = { kind ->
                activeToolFlyout = null
                viewModel.addShape(kind, if (kind.isStrokeOnlyLineTool) "#0F172A" else "#B4B4B4")
                neoToastMessage = kind.label
              },
              onOpenTextSheet = {
                activeToolFlyout = null
                showNeoTextSheet = true
              },
              onSetElementStrokeWidth = viewModel::applyWidthToolStroke,
              onApplyWidthProfilePreset = viewModel::applyWidthProfilePreset,
              onSetLiquifyBrushSize = viewModel::setLiquifyBrushSize,
              onSetLiquifyIntensity = viewModel::setLiquifyIntensity,
              onSetLiquifyDetail = viewModel::setLiquifyDetail,
              onSetBrushColor = { hex ->
                viewModel.setBrushColor(hex)
              },
              modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp),
            )
          }

          // Floating Fill/Stroke/Gradient/None (bottom-left) & Selection/Direct Selection (bottom-right)
          val showQuickFloatingWidgets =
            !uiState.isVectorDraftingMode &&
              !(uiState.isDrawingMode && !uiState.isToolsDockOpen) &&
              liveEditingText == null &&
              liveEditingShape == null &&
              activeToolFlyout == null &&
              !isGradientPanelOpen &&
              !showNeoTextSheet &&
              !showDownloadSheet &&
              !showSaveAsSheet &&
              uiState.activeContextSheet == null
          if (showQuickFloatingWidgets) {
            Row(
              modifier =
                Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .navigationBarsPadding()
                  .padding(start = 10.dp, end = 10.dp, bottom = 84.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom,
            ) {
              NeoEditorFillStrokeWidget(
                uiState = uiState,
                activeTargetStroke = activeColorTargetStroke,
                onSelectTargetStroke = { targetStroke ->
                  activeColorTargetStroke = targetStroke
                },
                onSwapFillStroke = {
                  viewModel.swapSelectedFillAndStroke()
                  neoToastMessage =
                    if (uiState.primarySelected != null) "Swapped Fill & Stroke"
                    else "Select a shape or path first"
                },
                onResetDefault = {
                  viewModel.applyDefaultFillAndStroke()
                  neoToastMessage = "Default White Fill / Black Stroke"
                },
                onOpenSolidColor = { forStroke ->
                  activeColorTargetStroke = forStroke
                  viewModel.openFillOrStrokeColorSheet(forStroke = forStroke)
                },
                onOpenGradient = {
                  if (uiState.primarySelected != null) {
                    activeColorTargetStroke = false
                    viewModel.selectStudioTool(StudioToolMode.GRADIENT_TOOL)
                  } else {
                    neoToastMessage = "Select a shape, path, icon, or text"
                  }
                },
                onClearActiveTarget = { clearStroke ->
                  viewModel.clearSelectedFillOrStroke(clearStroke = clearStroke)
                  if (uiState.primarySelected != null) {
                    neoToastMessage = if (clearStroke) "Stroke cleared" else "Fill cleared"
                  } else {
                    neoToastMessage = "Select a shape or path first"
                  }
                },
              )

              NeoEditorSelectionToolsPill(
                activeToolMode = uiState.activeToolMode,
                prefersReducedMotion = prefersReducedMotion,
                onSelectSelectionTool = {
                  activeToolFlyout = null
                  viewModel.selectStudioTool(StudioToolMode.SELECT)
                  neoToastMessage = "Selection tool (drag to multi-select)"
                },
                onSelectDirectTool = {
                  activeToolFlyout = null
                  viewModel.selectStudioTool(StudioToolMode.DIRECT_SELECT)
                  neoToastMessage = "Direct Selection"
                },
              )
            }
          }

          EditorNeoSheetsOverlay(
            neoToastMessage = neoToastMessage,
            prefersReducedMotion = prefersReducedMotion,
            showNeoTextSheet = showNeoTextSheet,
            showDownloadSheet = showDownloadSheet,
            showSaveAsSheet = showSaveAsSheet,
            showUnsavedExitDialog = showUnsavedExitDialog,
            designTitle = design.title,
            artboardWidthPx = design.widthPx,
            artboardHeightPx = design.heightPx,
            isExporting = uiState.isExporting,
            context = context,
            viewModel = viewModel,
            onDismissNeoTextSheet = { showNeoTextSheet = false },
            onLaunchCustomFontPicker = launchCustomFontPicker,
            onShowToast = { neoToastMessage = it },
            onDismissDownloadSheet = {
              viewModel.clearLatestExport()
              showDownloadSheet = false
            },
            onShareFromDownload = {
              showDownloadSheet = false
              showShareSheet = true
            },
            onCloseDownloadSheet = { showDownloadSheet = false },
            onDismissSaveAsSheet = { showSaveAsSheet = false },
            onDismissUnsavedDialog = { showUnsavedExitDialog = false },
            onNavigateHome = onNavigateHome,
            toastModifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 150.dp),
          )

          // Compact Mobile Pinned Sheet Dialog for Elements, Text, Uploads, Projects
          // Stays fixed in place when keyboard opens or lowers via the down-arrow
          if (!isWideScreen && uiState.isToolPanelOpen) {
            EditorPinnedToolSheetDialog(
              context = context,
              uiState = uiState,
              recentDesigns = recentDesigns,
              drawerBg = studioPalette.drawerBg,
              handleTint = studioPalette.textSecondary,
              viewModel = viewModel,
              onLaunchCustomFontPicker = launchCustomFontPicker,
              onLaunchVectorFilePicker = launchVectorFilePicker,
              onLaunchImagePicker = { launchImagePicker(null) },
              onSwitchDesign = onSwitchDesign,
              onNavigateHome = onNavigateHome,
              onShowRenameDialog = { showRenameDialog = true },
              onShowNewCustomArtboard = { showNewCustomArtboardSheet = true },
              onShowResizeDialog = { showResizeDialog = true },
              onShowDownloadSheet = {
                downloadOpenedFromShare = false
                showDownloadSheet = true
              },
              onShowShareSheet = { showShareSheet = true },
              onShowVersionHistory = { showVersionHistoryDialog = true },
              onShowAllComments = { showAllCommentsDialog = true },
              onShowFindReplace = { showFindReplaceDialog = true },
              onShowAnalytics = { showAnalyticsDialog = true },
              onShowHelp = { showHelpDialog = true },
            )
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
        pageInspectorInitialTab = 0
        showPageColorInspectorSheet = true
      },
    )
  }

  // Page Color, Layers & Artboard Pages Inspector Sheet
  if (showPageColorInspectorSheet && activeDoc != null) {
    PageInspectorBottomSheet(
      design = activeDoc,
      initialTab = pageInspectorInitialTab,
      onDismiss = { showPageColorInspectorSheet = false },
      onSetBackgroundHex = viewModel::setPageBackgroundColor,
      onSelectElement = { id ->
        showPageColorInspectorSheet = false
        viewModel.selectElement(id, additive = false)
        viewModel.openContextSheet(ContextSheet.COLOR, forceOpen = true)
      },
      onAddPage = { viewModel.addArtboardPage() },
      onDuplicatePage = { viewModel.duplicateActivePage() },
      onSwitchPage = { pageId -> viewModel.switchPage(pageId) },
      onDeletePage = { pageId -> viewModel.deletePage(pageId) },
    )
  }

  // File Menu Sheet (image_6209477d in Pure Light Mode, Dark mode removed)
  if (showFileSheet && activeDoc != null) {
    FileMenuBottomSheet(
      design = activeDoc,
      uiState = uiState,
      onDismiss = { showFileSheet = false },
      onRenameClick = { showRenameDialog = true },
      onCreateNewDesign = { showNewCustomArtboardSheet = true },
      onAddArtboardPage = {
        viewModel.addArtboardPage()
        pageInspectorInitialTab = 2
        showPageColorInspectorSheet = true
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
        val shareScale = if (maxOf(activeDoc.widthPx, activeDoc.heightPx) <= 1400) 2f else 1f
        viewModel.exportWithOptions(
          context = context,
          format = ExportFormat.PNG,
          scaleMultiplier = shareScale,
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

  // Download sheet is rendered inline as NeoEditorDownloadBottomSheet above for spring slide & drag dismiss.

  val importUri = pendingVectorImportUri
  if (importUri != null) {
    AlertDialog(
      onDismissRequest = { pendingVectorImportUri = null },
      title = { Text("Import SVG / EPS") },
      text = {
        Text("Would you like to add these editable vector layers onto the current artboard or open the file as a new design?")
      },
      confirmButton = {
        TextButton(
          onClick = {
            pendingVectorImportUri = null
            viewModel.importVectorFileAsNewDesign(context, importUri, onSwitchDesign)
          }
        ) {
          Text("Open as New Design")
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            pendingVectorImportUri = null
            viewModel.importVectorFileToCanvas(context, importUri)
          }
        ) {
          Text("Add to Canvas")
        }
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

  // New Custom Artboard Sheet (from File -> Create custom artboard)
  if (showNewCustomArtboardSheet) {
    CustomArtboardBottomSheet(
      onDismiss = { showNewCustomArtboardSheet = false },
      onCreate = { title, presetName, w, h, bgHex ->
        showNewCustomArtboardSheet = false
        viewModel.createCustomBlankDesign(
          title = title,
          presetName = presetName,
          widthPx = w,
          heightPx = h,
          backgroundColorHex = bgHex,
          onCreated = onSwitchDesign,
        )
      },
      initialTitle = "Custom Artboard",
      initialWidthPx = activeDoc?.widthPx ?: 1080,
      initialHeightPx = activeDoc?.heightPx ?: 1080,
      initialPresetName = "Custom",
      sheetTitle = "New Custom Artboard",
      confirmButtonLabel = "Create Artboard",
      darkTheme = false,
    )
  }

  // Resize / Edit Artboard Sheet
  if (showResizeDialog && activeDoc != null) {
    CustomArtboardBottomSheet(
      onDismiss = { showResizeDialog = false },
      onCreate = { title, presetName, w, h, _ ->
        viewModel.resizeArtboard(presetName, w, h)
        if (title.isNotBlank() && title != activeDoc.title) {
          viewModel.renameDocument(title)
        }
        showResizeDialog = false
      },
      initialTitle = activeDoc.title,
      initialWidthPx = activeDoc.widthPx,
      initialHeightPx = activeDoc.heightPx,
      initialPresetName = activeDoc.presetName,
      initialBackgroundHex = activeDoc.activePage.backgroundColorHex,
      sheetTitle = "Edit Artboard",
      confirmButtonLabel = "Save Settings",
      darkTheme = false,
      showPresetsAndBackground = false,
      showArtboardCountControl = true,
      initialArtboardCount = activeDoc.pages.size,
      onArtboardCountConfirm = { count -> viewModel.setArtboardCount(count) },
      sheetHeightFraction = 0.72f,
    )
  }

  // Element Comment Dialog (from Floating Pill / Menu)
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

  // Element Link Dialog (from Floating More Menu)
  if (showLinkDialog && primarySel != null) {
    ElementLinkDialog(
      element = primarySel,
      onDismiss = { showLinkDialog = false },
      onSave = { url ->
        viewModel.updateSelectedMetadata(linkUrl = url)
        showLinkDialog = false
      },
    )
  }

  // Element Timing / Animation Dialog (from Floating More Menu)
  if (showTimingDialog && primarySel != null) {
    ElementTimingDialog(
      element = primarySel,
      onDismiss = { showTimingDialog = false },
      onSave = { anim, durationMs ->
        viewModel.updateSelectedMetadata(
          animationKind = anim,
          animationDurationMs = durationMs,
        )
        showTimingDialog = false
      },
    )
  }

  // Element Alternative Text Dialog (from Floating More Menu)
  if (showAltTextDialog && primarySel != null) {
    ElementAltTextDialog(
      element = primarySel,
      onDismiss = { showAltTextDialog = false },
      onSave = { altText ->
        viewModel.updateSelectedMetadata(altText = altText)
        showAltTextDialog = false
      },
    )
  }

  // Shape label editing is handled directly inline by InlineShapeLabelEditorBar above the keyboard.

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
  onRenameClick: () -> Unit,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onExportClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  Box(
    modifier = modifier.fillMaxWidth().statusBarsPadding().padding(top = 12.dp, start = 16.dp, end = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = palette.editorSurface,
      shadowElevation = 4.dp,
      tonalElevation = 0.dp,
      modifier =
        Modifier.fillMaxWidth()
          .border(1.dp, palette.homeCardBorder, RoundedCornerShape(999.dp)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        IconButton(
          onClick = onBackHome,
          modifier = Modifier.testTag("editor_home_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Back to Home",
            tint = palette.textPrimary,
          )
        }

        Text(
          text = designTitle.ifBlank { "Untitled" },
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onRenameClick)
              .padding(horizontal = 4.dp, vertical = 8.dp),
        )

        IconButton(
          onClick = onUndo,
          enabled = canUndo,
          modifier = Modifier.testTag("editor_undo_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Undo,
            contentDescription = "Undo",
            tint = if (canUndo) palette.textPrimary else palette.textSecondary.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp),
          )
        }

        IconButton(
          onClick = onRedo,
          enabled = canRedo,
          modifier = Modifier.testTag("editor_redo_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Redo,
            contentDescription = "Redo",
            tint = if (canRedo) palette.textPrimary else palette.textSecondary.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp),
          )
        }

        Surface(
          onClick = onExportClick,
          shape = RoundedCornerShape(999.dp),
          color = IndigoDeep,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .height(34.dp)
              .testTag("editor_export_button"),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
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
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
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
private fun EditorBottomDockSection(
  uiState: EditorUiState,
  design: DesignDocument,
  liveEditingText: TextElement?,
  liveEditingShape: ShapeElement?,
  initialInlineTextValue: String?,
  isGradientPanelOpen: Boolean,
  isArtboardColorSheetOpen: Boolean,
  viewModel: EditorViewModel,
  onUpdateInitialInlineText: (String?) -> Unit,
  onClearEditingText: () -> Unit,
  onStartEditingText: (TextElement) -> Unit,
  onFinishEditingText: (Boolean) -> Unit,
  onSetEditingShapeId: (String?) -> Unit,
  onShowToast: (String) -> Unit,
  onLaunchImagePicker: (String?) -> Unit,
  onLaunchCustomFontPicker: (Boolean) -> Unit,
) {
  when {
    liveEditingText != null -> {
      val hasUncommittedText =
        initialInlineTextValue != null && liveEditingText.text != initialInlineTextValue
      InlineLiveTextEditorBar(
        element = liveEditingText,
        canUndo = uiState.canUndo || hasUncommittedText,
        onUndo = {
          val editingId = liveEditingText.id
          viewModel.undo()
          val postUndoEl =
            viewModel.uiState.value.design?.activePage?.elements
              ?.firstOrNull { it.id == editingId } as? TextElement
          if (postUndoEl != null) {
            onUpdateInitialInlineText(postUndoEl.text)
          } else {
            onClearEditingText()
          }
        },
        onUpdateText = viewModel::updateSelectedText,
        onOpenColor = {
          onFinishEditingText(true)
          viewModel.openContextSheet(ContextSheet.COLOR)
        },
        onOpenFont = {
          onFinishEditingText(true)
          viewModel.openContextSheet(ContextSheet.FONT)
        },
        onOpenSize = {
          onFinishEditingText(true)
          viewModel.openContextSheet(ContextSheet.FONT_SIZE)
        },
        onDone = { onFinishEditingText(false) },
      )
    }
    liveEditingShape != null -> {
      InlineShapeLabelEditorBar(
        shape = liveEditingShape,
        onUpdateShape = viewModel::updateSelectedShape,
        onOpenFormat = {
          onSetEditingShapeId(null)
          viewModel.openContextSheet(ContextSheet.FORMAT)
        },
        onDone = { onSetEditingShapeId(null) },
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
      NeoBrushStudioPanel(
        activeBrush = uiState.activeBrush,
        isEraserActive = uiState.isEraserActive,
        showCustomizeOptions = uiState.isBrushOptionsOpen,
        brushColorHex = uiState.brushColorHex,
        brushStrokeWidthPx = uiState.brushStrokeWidthPx,
        brushNibAngleDeg = uiState.brushNibAngleDeg,
        brushNibRoundnessPct = uiState.brushNibRoundnessPct,
        onSelectBrush = viewModel::setDrawBrush,
        onSelectEraser = viewModel::setEraserMode,
        onToggleCustomizeOptions = { viewModel.setBrushOptionsOpen(!uiState.isBrushOptionsOpen) },
        onCloseCustomizeOptions = viewModel::closeBrushOptions,
        onResetBrush = {
          viewModel.resetActiveBrush()
          onShowToast("Brush reset")
        },
        onSetColor = viewModel::setBrushColor,
        onSetWidth = viewModel::setBrushWidth,
        onSetNibAngle = viewModel::setBrushNibAngle,
        onSetNibRoundness = viewModel::setBrushNibRoundness,
        onDone = viewModel::closeToolsDock,
      )
    }
    uiState.activeToolMode == StudioToolMode.TOUCH_TYPE_TOOL -> {
      TouchTypeBottomBar(
        textEl = uiState.primarySelected as? TextElement,
        selectedCharIndex = uiState.selectedTouchCharIndex,
        onUpdateTransform = viewModel::updateTouchCharTransform,
        onResetChar = viewModel::resetTouchCharTransform,
        onDone = viewModel::exitTouchTypeMode,
      )
    }
    isGradientPanelOpen -> {
      GradientToolPanel(
        element = uiState.primarySelected,
        selectedStopIndex = uiState.selectedGradientStopIndex,
        onSelectStop = viewModel::selectGradientStop,
        onAddStopAt = viewModel::addGradientStopAt,
        onDeleteStopAt = viewModel::deleteGradientStopAt,
        onUpdateStopColor = viewModel::updateGradientStopColor,
        onUpdateStopOffset = viewModel::updateGradientStopOffset,
        onUpdateStopAlpha = viewModel::updateGradientStopAlpha,
        onUpdateAllStopsAlpha = viewModel::updateAllGradientStopsAlpha,
        onUpdateStopMidpoint = viewModel::updateGradientStopMidpoint,
        onPickColor = viewModel::startGradientStopColorPicker,
        isEyedropperActive =
          uiState.activeToolMode == StudioToolMode.EYEDROPPER &&
            uiState.eyedropperGradientTargetStopIndex != null,
        onSetGradientTypeV2 = viewModel::setGradientTypeV2,
        onBeginGesture = viewModel::beginElementGesture,
        onCommitGesture = viewModel::commitElementGesture,
        onApplyPresetStops = { colors ->
          val curType =
            when (val sel = uiState.primarySelected) {
              is com.example.model.ShapeElement -> sel.gradientType
              is com.example.model.VectorPathElement -> sel.gradientType
              is com.example.model.TextElement -> sel.gradientType
              is com.example.model.VectorIconElement -> sel.gradientType
              else -> "linear"
            }
          val targetType = if (curType.equals("radial", true)) "radial" else "linear"
          viewModel.applyGradientPresetV2(
            com.example.model.GradientHelper.GradientPresetV2(targetType, colors)
          )
        },
        onShowMessage = viewModel::showMessageBanner,
        onClearGradient = viewModel::clearSelectedGradient,
        onClose = viewModel::exitGradientTool,
      )
    }
    uiState.selectedElements.isNotEmpty() -> {
      BottomContextualDock(
        uiState = uiState,
        onOpenSheet = viewModel::openContextSheet,
        onOpenMoreModal = { viewModel.openContextSheet(ContextSheet.MORE, forceOpen = true) },
        onEditText = onStartEditingText,
        onEditShape = { shapeEl -> onSetEditingShapeId(shapeEl.id) },
        onPickFrameImage = onLaunchImagePicker,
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
        onCopyStyle = viewModel::copySelectedStyle,
        onPasteStyle = viewModel::pasteSelectedStyle,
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
        onApplyPathfinder = viewModel::applyPathfinder,
        onReflect = { dir, op -> viewModel.reflectSelected(dir, op) },
        onFlipInPlace = viewModel::flipSelectedInPlace,
        onSelectStudioTool = viewModel::selectStudioTool,
        onSetBrushColor = { hex -> viewModel.setBrushColor(hex) },
        onSetBrushWidth = viewModel::setBrushWidth,
        onSetElementStrokeWidth = viewModel::applyWidthToolStroke,
        onApplyWidthProfilePreset = viewModel::applyWidthProfilePreset,
        onSetLiquifyBrushSize = viewModel::setLiquifyBrushSize,
        onSetLiquifyBrushWidth = viewModel::setLiquifyBrushWidth,
        onSetLiquifyBrushHeight = viewModel::setLiquifyBrushHeight,
        onSetLiquifyBrushAngle = viewModel::setLiquifyBrushAngle,
        onSetLiquifyIntensity = viewModel::setLiquifyIntensity,
        onSetLiquifyDetail = viewModel::setLiquifyDetail,
        onSetLiquifyComplexity = viewModel::setLiquifyComplexity,
        onSetLiquifyShowBrushSize = viewModel::setLiquifyShowBrushSize,
        onSetLiquifyAffectAnchors = viewModel::setLiquifyAffectAnchors,
        onSetLiquifyAffectInHandles = viewModel::setLiquifyAffectInHandles,
        onSetLiquifyAffectOutHandles = viewModel::setLiquifyAffectOutHandles,
        onResetLiquifyOptions = viewModel::resetLiquifyOptions,
        onImportCustomFont = onLaunchCustomFontPicker,
        onSetTextFontSize = viewModel::setSelectedTextFontSize,
        onClearTextSelection = viewModel::clearActiveTextSelection,
        onClearSelection = viewModel::clearSelection,
      )
    }
    isArtboardColorSheetOpen -> {
      val isStrokeSheet = uiState.activeContextSheet == ContextSheet.STROKE_COLOR
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .neoEdHardShadow(offsetY = (-2).dp, cornerRadius = 26.dp, color = SoftShadowDark)
            .background(SoftSurface, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .border(1.dp, SoftHighlight, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .testTag("artboard_color_picker_sheet"),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier.padding(top = 10.dp, bottom = 6.dp)
              .width(42.dp)
              .height(5.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(Color(0xFFD0CCC2))
              .clickable { viewModel.openContextSheet(null) },
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SoftHairline))
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = if (isStrokeSheet) "Stroke color" else "Color",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = NeoEdBlack,
          )
          NeoEdButton(
            onClick = { viewModel.openContextSheet(null) },
            backgroundColor = SoftAmber,
            cornerRadius = 12.dp,
            shadowHeight = 2.dp,
            modifier = Modifier.minimumInteractiveComponentSize().size(34.dp),
          ) {
            Icon(
              Icons.Rounded.Check,
              contentDescription = "Apply and close",
              tint = SoftInk,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SoftHairline))
        SolidColorPickerSheet(
          key = if (isStrokeSheet) "artboard_stroke" else "artboard_bg_${design.activePage.id}",
          currentHex = if (isStrokeSheet) uiState.brushColorHex else design.activePage.backgroundColorHex,
          onSelectSolidHex = { hex ->
            if (isStrokeSheet) viewModel.setBrushColor(hex)
            else viewModel.setPageBackgroundColor(hex)
          },
          onPickEyedropper = { viewModel.selectStudioTool(StudioToolMode.EYEDROPPER) },
          isEyedropperActive = uiState.activeToolMode == StudioToolMode.EYEDROPPER,
        )
      }
    }
  }
}

@Composable
private fun EditorNeoSheetsOverlay(
  neoToastMessage: String?,
  prefersReducedMotion: Boolean,
  showNeoTextSheet: Boolean,
  showDownloadSheet: Boolean,
  showSaveAsSheet: Boolean,
  showUnsavedExitDialog: Boolean,
  designTitle: String,
  artboardWidthPx: Int,
  artboardHeightPx: Int,
  isExporting: Boolean,
  context: android.content.Context,
  viewModel: EditorViewModel,
  onDismissNeoTextSheet: () -> Unit,
  onLaunchCustomFontPicker: (Boolean) -> Unit,
  onShowToast: (String) -> Unit,
  onDismissDownloadSheet: () -> Unit,
  onShareFromDownload: () -> Unit,
  onCloseDownloadSheet: () -> Unit,
  onDismissSaveAsSheet: () -> Unit,
  onDismissUnsavedDialog: () -> Unit,
  onNavigateHome: () -> Unit,
  toastModifier: Modifier = Modifier,
) {
  NeoEditorToast(
    message = neoToastMessage,
    prefersReducedMotion = prefersReducedMotion,
    modifier = toastModifier,
  )

  NeoEditorTextBottomSheet(
    visible = showNeoTextSheet,
    prefersReducedMotion = prefersReducedMotion,
    onDismiss = onDismissNeoTextSheet,
    onUploadFont = onLaunchCustomFontPicker,
    onAddStyle = { label, text, sizeSp, isBold, fontKey, isTextBox ->
      viewModel.addTextPreset(
        label = label,
        text = text,
        fontSizeSp = sizeSp,
        isBold = isBold,
        fontKey = fontKey,
        isTextBox = isTextBox,
      )
      onShowToast("Added $label")
    },
  )

  NeoEditorDownloadBottomSheet(
    visible = showDownloadSheet,
    defaultFileName = designTitle,
    artboardWidthPx = artboardWidthPx,
    artboardHeightPx = artboardHeightPx,
    prefersReducedMotion = prefersReducedMotion,
    isExporting = isExporting,
    onDismiss = onDismissDownloadSheet,
    onShare = onShareFromDownload,
    onDownload = { format, fileName, scale, quality, transparentBg, saveSettings ->
      onCloseDownloadSheet()
      viewModel.exportWithOptions(
        context = context,
        format = format,
        scaleMultiplier = scale,
        qualityOption = quality,
        transparentBackground = transparentBg,
        saveSettings = saveSettings,
        customFileName = fileName,
      )
    },
  )

  NeoEditorSaveAsBottomSheet(
    visible = showSaveAsSheet,
    defaultTitle = designTitle,
    isExporting = isExporting,
    prefersReducedMotion = prefersReducedMotion,
    onDismiss = onDismissSaveAsSheet,
    onSaveAs = { format, fileName ->
      onDismissSaveAsSheet()
      viewModel.exportWithOptions(
        context = context,
        format = format,
        scaleMultiplier = 1f,
        qualityOption = ExportQualityOption.HIGH,
        transparentBackground = false,
        saveSettings = false,
        customFileName = fileName,
        onCompleted = { res ->
          onShowToast("Saved ${res.fileName} to Downloads")
        },
      )
    },
  )

  if (showUnsavedExitDialog) {
    NeoUnsavedChangesDialog(
      prefersReducedMotion = prefersReducedMotion,
      onSaveAndExit = {
        onDismissUnsavedDialog()
        viewModel.saveNow()
        onNavigateHome()
      },
      onDiscard = {
        onDismissUnsavedDialog()
        onNavigateHome()
      },
      onStay = onDismissUnsavedDialog,
    )
  }
}

@Composable
private fun EditorPinnedToolSheetDialog(
  context: android.content.Context,
  uiState: EditorUiState,
  recentDesigns: List<DesignDocument>,
  drawerBg: Color,
  handleTint: Color,
  viewModel: EditorViewModel,
  onLaunchCustomFontPicker: (Boolean) -> Unit,
  onLaunchVectorFilePicker: () -> Unit,
  onLaunchImagePicker: () -> Unit,
  onSwitchDesign: (String) -> Unit,
  onNavigateHome: () -> Unit,
  onShowRenameDialog: () -> Unit,
  onShowNewCustomArtboard: () -> Unit,
  onShowResizeDialog: () -> Unit,
  onShowDownloadSheet: () -> Unit,
  onShowShareSheet: () -> Unit,
  onShowVersionHistory: () -> Unit,
  onShowAllComments: () -> Unit,
  onShowFindReplace: () -> Unit,
  onShowAnalytics: () -> Unit,
  onShowHelp: () -> Unit,
) {
  PinnedSheetDialog(
    onDismissRequest = viewModel::closeToolPanel,
    heightFraction = 0.78f,
    containerColor = drawerBg,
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
            .background(handleTint.copy(alpha = 0.35f))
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
        onImportCustomFont = onLaunchCustomFontPicker,
        onImportVectorFile = onLaunchVectorFilePicker,
        onPickGalleryImage = onLaunchImagePicker,
        onAddUploadedImage = { path -> viewModel.addImageFromPath(path) },
        onSwitchDesign = onSwitchDesign,
        onInsertSampleGraphic = { viewModel.insertSampleGraphicToCanvas(context) },
        onRenameClick = onShowRenameDialog,
        onCreateNewDesign = onShowNewCustomArtboard,
        onMakeCopy = { viewModel.makeCopyAndSwitch { newId -> onSwitchDesign(newId) } },
        onOpenResize = onShowResizeDialog,
        onToggleGrid = viewModel::toggleGrid,
        onToggleSnap = viewModel::toggleSnapToGuides,
        onSaveNow = viewModel::saveNow,
        onToggleOffline = viewModel::toggleAvailableOffline,
        onToggleStar = viewModel::toggleStarred,
        onMoveToFolder = viewModel::moveToFolder,
        onOpenDownload = onShowDownloadSheet,
        onOpenShare = onShowShareSheet,
        onOpenVersionHistory = onShowVersionHistory,
        onMoveToTrash = { viewModel.moveToTrash(onNavigateHome) },
        onToggleHighContrastGuides = viewModel::toggleHighContrastGuides,
        onViewAllComments = onShowAllComments,
        onOpenFindAndReplace = onShowFindReplace,
        onOpenAnalytics = onShowAnalytics,
        onOpenHelp = onShowHelp,
      )
    }
  }
}

@Composable
private fun SeamlessEditorBottomDock(
  uiState: EditorUiState,
  onTabSelected: (EditorToolTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  val primaryTabs = remember {
    listOf(
      EditorToolTab.TOOLS,
      EditorToolTab.TEXT,
    )
  }

  Box(
    modifier =
      modifier.fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = Color.White,
      shadowElevation = 6.dp,
      tonalElevation = 0.dp,
      modifier =
        Modifier.widthIn(min = 210.dp, max = 300.dp)
          .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(999.dp)),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        primaryTabs.forEach { tab ->
          val isSel =
            if (tab == EditorToolTab.TOOLS) uiState.isToolsDockOpen
            else uiState.isToolPanelOpen && uiState.activeTab == tab
          val tint = if (isSel) ElectricIndigo else palette.textPrimary

          Row(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(999.dp))
                .background(if (isSel) IndigoCard else Color.Transparent)
                .clickable { onTabSelected(tab) }
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("editor_bottom_tab_${tab.name.lowercase()}"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector =
                when (tab) {
                  EditorToolTab.TOOLS -> Icons.Outlined.DesignServices
                  EditorToolTab.TEXT -> Icons.Outlined.Title
                  else -> Icons.Outlined.DesignServices
                },
              contentDescription = tab.label,
              tint = tint,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
              ),
              color = tint,
              maxLines = 1,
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
  onSetElementStrokeWidth: (Float) -> Unit,
  onOpenFillColor: () -> Unit,
  onOpenStrokeColor: () -> Unit,
  onSwapFillStroke: () -> Unit,
  onClearFillOrStroke: (clearStroke: Boolean) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  val isDrawingOrColorActive =
    uiState.isDrawingMode ||
      uiState.activeToolMode == StudioToolMode.FILL_TOOL

  // Every Vectorphic & marked Adobe Illustrator tool side-by-side in one scrollable pill bar
  val orderedTools =
    remember {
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

  val primaryEl = uiState.primarySelected
  val activeFillHex =
    when (primaryEl) {
      is ShapeElement -> primaryEl.fillColorHex
      is VectorPathElement -> primaryEl.fillColorHex ?: "#00000000"
      is TextElement -> primaryEl.colorHex
      is VectorIconElement -> primaryEl.fillColorHex
      is DrawStrokeElement -> primaryEl.colorHex
      else -> "#FFFFFF"
    }
  val activeStrokeHex =
    when (primaryEl) {
      is ShapeElement -> if (primaryEl.strokeWidthDp > 0f) primaryEl.strokeColorHex else "#00000000"
      is VectorPathElement -> if (primaryEl.strokeWidthDp > 0f) primaryEl.strokeColorHex else "#00000000"
      else -> "#0F172A"
    }
  val activeWidthDp =
    when (primaryEl) {
      is ShapeElement -> primaryEl.strokeWidthDp
      is VectorPathElement -> primaryEl.strokeWidthDp
      is DrawStrokeElement -> (primaryEl.strokeWidthPx / 2f).coerceIn(1f, 48f)
      is VectorIconElement -> (primaryEl.strokeWidthScale * 4f).coerceIn(1f, 48f)
      else -> uiState.brushStrokeWidthPx
    }

  val isNoFill = activeFillHex.equals("#00000000", true)
  val isNoStroke = activeStrokeHex.equals("#00000000", true)

  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Contextual inline slider & swatch pill shown right above the horizontal tools pill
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
          when {
            uiState.isEraserActive -> {
              Text(
                text = "Eraser: tap strokes to erase",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
              )
            }
            else -> {
              if (uiState.activeToolMode != StudioToolMode.FILL_TOOL) {
                Text(
                  text = "${uiState.brushStrokeWidthPx.roundToInt()} px",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.textPrimary,
                )
                Slider(
                  value = uiState.brushStrokeWidthPx.coerceIn(2f, 80f),
                  onValueChange = onSetBrushWidth,
                  valueRange = 2f..80f,
                  colors = SliderDefaults.colors(thumbColor = IndigoDeep, activeTrackColor = IndigoDeep),
                  modifier = Modifier.width(116.dp).height(26.dp),
                )
              }
              StudioSwatchHexes.take(10).forEach { hex ->
                val sel = hex.equals(uiState.brushColorHex, ignoreCase = true)
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(parseHexColor(hex))
                      .border(
                        width = if (sel) 2.5.dp else 1.dp,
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
    }

    // Sleek floating white horizontal pill bar matching the reference design
    Surface(
      color = Color.White,
      shape = RoundedCornerShape(999.dp),
      shadowElevation = 10.dp,
      tonalElevation = 0.dp,
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 640.dp)
          .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(999.dp))
          .testTag("tools_slide_up_dock"),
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
                StudioToolMode.EYEDROPPER -> "Dropper"
                StudioToolMode.CURVATURE -> "Curve"
                StudioToolMode.PAINT_BRUSH -> "Brush"
                StudioToolMode.WIDTH_TOOL -> "Width"
                StudioToolMode.SHAPE_BUILDER -> "Builder"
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

          // Inline Fill & Stroke swatches, Swap, and Remove Fill inside the scrollable pill
          item(key = "swatches_divider") {
            VerticalDivider(
              modifier = Modifier.height(22.dp).padding(horizontal = 6.dp),
              color = Color(0xFFE5E7EB),
            )
          }

          item(key = "fill_swatch") {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(if (isNoFill) Color.White else parseHexColor(activeFillHex))
                  .border(1.5.dp, Color(0xFF9CA3AF), CircleShape)
                  .clickable(onClick = onOpenFillColor)
                  .testTag("tools_fill_swatch"),
              contentAlignment = Alignment.Center,
            ) {
              if (isNoFill) {
                Icon(
                  imageVector = Icons.Rounded.FormatColorReset,
                  contentDescription = "No Fill",
                  tint = Color(0xFFEF4444),
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }

          item(key = "stroke_swatch") {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(if (isNoStroke) Color.White else parseHexColor(activeStrokeHex))
                  .border(1.5.dp, Color(0xFF9CA3AF), CircleShape)
                  .clickable(onClick = onOpenStrokeColor)
                  .testTag("tools_stroke_swatch"),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier =
                  Modifier.size(12.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFF9CA3AF), CircleShape)
              )
            }
          }

          item(key = "swap_fill_stroke") {
            IconButton(
              onClick = onSwapFillStroke,
              modifier = Modifier.testTag("tools_swap_fill_stroke_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Swap Fill and Stroke",
                tint = palette.textPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          item(key = "clear_fill") {
            IconButton(
              onClick = { onClearFillOrStroke(false) },
              modifier = Modifier.testTag("tools_none_fill_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.FormatColorReset,
                contentDescription = "Remove fill",
                tint = palette.textSecondary,
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }

        // Fixed close icon on right edge of pill
        VerticalDivider(
          modifier = Modifier.height(22.dp),
          color = Color(0xFFE5E7EB),
        )
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("close_tools_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close Tools",
            tint = palette.textSecondary,
            modifier = Modifier.size(18.dp),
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
  val palette = LocalStudioPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.drawerBg,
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

      // Row 1 (unified soft indigo tiles)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AddCanvasTile(
          label = "Elements",
          icon = Icons.Rounded.AutoAwesome,
          onClick = onSelectElements,
          modifier = Modifier.weight(1f).testTag("studio_tab_elements"),
        )
        AddCanvasTile(
          label = "Image",
          icon = Icons.Rounded.AddPhotoAlternate,
          onClick = onPickImage,
          modifier = Modifier.weight(1f).testTag("studio_tab_gallery"),
        )
        AddCanvasTile(
          label = "AI Studio",
          icon = Icons.Rounded.AutoFixHigh,
          onClick = onSelectAiStudio,
          modifier = Modifier.weight(1f),
        )
      }

      // Row 2
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AddCanvasTile(
          label = "Text",
          icon = Icons.Rounded.TextFields,
          onClick = onSelectText,
          modifier = Modifier.weight(1f).testTag("studio_tab_text"),
        )
        AddCanvasTile(
          label = "Gallery",
          icon = Icons.Rounded.PhotoCamera,
          onClick = onSelectGallery,
          modifier = Modifier.weight(1f),
        )
        AddCanvasTile(
          label = "Upload",
          icon = Icons.Rounded.CloudUpload,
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
            color = IndigoCard,
            modifier =
              Modifier.size(56.dp)
                .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp)),
          ) {
            Box(contentAlignment = Alignment.Center) {
              BlendModeDockIcon(tint = IndigoDeep, modifier = Modifier.size(26.dp))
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
          onClick = onSelectProjects,
          modifier = Modifier.weight(1f).testTag("studio_tab_projects"),
        )

        AddCanvasTile(
          label = "BG Color",
          icon = Icons.Rounded.FormatColorFill,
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
      color = IndigoCard,
      modifier =
        Modifier.size(56.dp)
          .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp)),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = IndigoDeep, modifier = Modifier.size(26.dp))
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
  initialTab: Int = 0,
  onDismiss: () -> Unit,
  onSetBackgroundHex: (String) -> Unit,
  onSelectElement: (String) -> Unit,
  onAddPage: () -> Unit = {},
  onDuplicatePage: () -> Unit = {},
  onSwitchPage: (String) -> Unit = {},
  onDeletePage: (String) -> Unit = {},
) {
  val palette = LocalStudioPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
      var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) } // 0 = Color, 1 = Layers

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.drawerBg,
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
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        listOf(
          "Color" to 0,
          "Layers (${design.activePage.elements.size})" to 1,
        ).forEach { (title, idx) ->
          val isSel = selectedTab == idx
          Surface(
            onClick = { selectedTab = idx },
            shape = RoundedCornerShape(12.dp),
            color = if (isSel) TealAccent.copy(alpha = 0.16f) else palette.drawerCard,
            modifier =
              Modifier.height(40.dp)
                .border(
                  width = if (isSel) 1.5.dp else 1.dp,
                  color = if (isSel) TealAccent else palette.drawerCardBorder,
                  shape = RoundedCornerShape(12.dp),
                ),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSel) TealAccent else palette.textPrimary,
              )
            }
          }
        }
      }

      when (selectedTab) {
        0 -> {
          Text(
            text = "Canvas Background",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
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
                          color = if (isSel) TealAccent else palette.drawerCardBorder,
                          shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSetBackgroundHex(hex) }
                  )
                }
              }
            }
          }
        }

        else -> {
          val elements = design.activePage.elements.asReversed()
          if (elements.isEmpty()) {
            Text(
              text = "No layers yet. Tap Elements or Text below to start designing.",
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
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
                  color = palette.drawerCard,
                  modifier = Modifier.fillMaxWidth().border(1.dp, palette.drawerCardBorder, RoundedCornerShape(12.dp)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = el.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = palette.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    Text(
                      text = "Inspect",
                      style = MaterialTheme.typography.labelLarge,
                      color = TealAccent,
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
}

@Composable
private fun InlineLiveTextEditorBar(
  element: TextElement,
  canUndo: Boolean,
  onUndo: () -> Unit,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onOpenColor: () -> Unit,
  onOpenFont: () -> Unit,
  onOpenSize: () -> Unit,
  onDone: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val rainbowBrush = remember {
    Brush.horizontalGradient(
      colors =
        listOf(
          Color(0xFFEF4444),
          Color(0xFFF59E0B),
          Color(0xFF22C55E),
          Color(0xFF06B6D4),
          Color(0xFF6366F1),
          Color(0xFFEC4899),
        )
    )
  }

  Surface(
    color = palette.editorSurface,
    tonalElevation = 0.dp,
    shadowElevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("inline_text_quick_bar"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding(),
    ) {
      HorizontalDivider(thickness = 0.5.dp, color = palette.homeCardBorder)
      Row(
        modifier = Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Pinned Left: Undo (matches video 0:03, 0:09, 0:32)
        IconButton(
          onClick = onUndo,
          enabled = canUndo,
          modifier = Modifier.testTag("inline_text_undo_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Undo,
            contentDescription = "Undo",
            tint = if (canUndo) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f),
            modifier = Modifier.size(21.dp),
          )
        }

        // Scrollable Center: Color, Font, Size, B, I, U, S
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          // Color ("A" with rainbow bar underneath)
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenColor)
                .padding(horizontal = 8.dp)
                .testTag("inline_text_color_button"),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "A",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
                lineHeight = 16.sp,
              )
              Spacer(modifier = Modifier.height(1.dp))
              Box(
                modifier =
                  Modifier.width(18.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(rainbowBrush)
              )
            }
          }

          // Font
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenFont)
                .padding(horizontal = 8.dp)
                .testTag("inline_text_font_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Font",
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = palette.textPrimary,
              maxLines = 1,
            )
          }

          // Size (e.g., "149 pt")
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenSize)
                .padding(horizontal = 8.dp)
                .testTag("inline_text_size_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "${element.fontSizeSp.roundToInt()} pt",
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = palette.textPrimary,
              maxLines = 1,
            )
          }

          // Bold (B)
          InlineFormatToggleButton(
            active = element.isBold,
            onClick = { onUpdateText { it.copy(isBold = !it.isBold) } },
            testTag = "inline_text_bold_button",
          ) {
            Text(
              text = "B",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = if (element.isBold) IndigoDeep else palette.textPrimary,
            )
          }

          // Italic (I)
          InlineFormatToggleButton(
            active = element.isItalic,
            onClick = { onUpdateText { it.copy(isItalic = !it.isItalic) } },
            testTag = "inline_text_italic_button",
          ) {
            Icon(
              imageVector = Icons.Rounded.FormatItalic,
              contentDescription = "Italic",
              tint = if (element.isItalic) IndigoDeep else palette.textPrimary,
              modifier = Modifier.size(20.dp),
            )
          }

          // Underline (U)
          InlineFormatToggleButton(
            active = element.isUnderline,
            onClick = { onUpdateText { it.copy(isUnderline = !it.isUnderline) } },
            testTag = "inline_text_underline_button",
          ) {
            Icon(
              imageVector = Icons.Rounded.FormatUnderlined,
              contentDescription = "Underline",
              tint = if (element.isUnderline) IndigoDeep else palette.textPrimary,
              modifier = Modifier.size(20.dp),
            )
          }

          // Strikethrough (S)
          InlineFormatToggleButton(
            active = element.isStrikethrough,
            onClick = { onUpdateText { it.copy(isStrikethrough = !it.isStrikethrough) } },
            testTag = "inline_text_strike_button",
          ) {
            Icon(
              imageVector = Icons.Rounded.FormatStrikethrough,
              contentDescription = "Strikethrough",
              tint = if (element.isStrikethrough) IndigoDeep else palette.textPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        // Pinned Right: Done (✓)
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(48.dp)
              .clickable(onClick = onDone)
              .testTag("inline_text_done"),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = CircleShape,
            color = palette.editorSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, palette.homeCardBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.size(34.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Done editing text",
                tint = palette.textPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InlineFormatToggleButton(
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .size(48.dp)
        .clickable(onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(CircleShape)
          .background(if (active) IndigoTint else Color.Transparent),
      contentAlignment = Alignment.Center,
    ) {
      content()
    }
  }
}

@Composable
private fun InlineShapeLabelEditorBar(
  shape: ShapeElement,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onOpenFormat: () -> Unit,
  onDone: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val labelColorOptions = remember {
    listOf("#0F172A", "#FFFFFF", "#4F46E5", "#EF4444", "#10B981", "#F59E0B")
  }
  Surface(
    color = palette.editorSurface,
    tonalElevation = 0.dp,
    shadowElevation = 8.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding(),
    ) {
      HorizontalDivider(thickness = 0.5.dp, color = palette.homeCardBorder)
      Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = shape.labelText,
          onValueChange = { updated -> onUpdateShape { it.copy(labelText = updated) } },
          placeholder = { Text("Add text inside shape...") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("inline_shape_label_input"),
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
            labelColorOptions.forEach { hex ->
              val sel = shape.labelColorHex.equals(hex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                      width = if (sel) 2.5.dp else 1.dp,
                      color = if (sel) ElectricIndigo else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    )
                    .clickable { onUpdateShape { it.copy(labelColorHex = hex) } }
              )
            }
            OutlinedButton(
              onClick = {
                onUpdateShape { it.copy(labelFontSizeSp = (it.labelFontSizeSp - 2f).coerceAtLeast(12f)) }
              },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp),
            ) {
              Text("A-")
            }
            Text(
              text = "${shape.labelFontSizeSp.roundToInt()} pt",
              style = MaterialTheme.typography.labelMedium,
              color = palette.textPrimary,
            )
            OutlinedButton(
              onClick = {
                onUpdateShape { it.copy(labelFontSizeSp = (it.labelFontSizeSp + 2f).coerceAtMost(96f)) }
              },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp),
            ) {
              Text("A+")
            }
            IconButton(
              onClick = { onUpdateShape { it.copy(labelIsBold = !it.labelIsBold) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (shape.labelIsBold) IndigoTint else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatBold, contentDescription = "Bold", tint = if (shape.labelIsBold) IndigoDeep else palette.textPrimary) }
            IconButton(
              onClick = { onUpdateShape { it.copy(labelIsItalic = !it.labelIsItalic) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (shape.labelIsItalic) IndigoTint else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatItalic, contentDescription = "Italic", tint = if (shape.labelIsItalic) IndigoDeep else palette.textPrimary) }
            IconButton(
              onClick = { onUpdateShape { it.copy(labelIsUnderline = !it.labelIsUnderline) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (shape.labelIsUnderline) IndigoTint else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatUnderlined, contentDescription = "Underline", tint = if (shape.labelIsUnderline) IndigoDeep else palette.textPrimary) }
            IconButton(
              onClick = { onUpdateShape { it.copy(labelIsStrikethrough = !it.labelIsStrikethrough) } },
              modifier =
                Modifier.size(34.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (shape.labelIsStrikethrough) IndigoTint else Color.Transparent),
            ) { Icon(Icons.Rounded.FormatStrikethrough, contentDescription = "Strikethrough", tint = if (shape.labelIsStrikethrough) IndigoDeep else palette.textPrimary) }
            OutlinedButton(
              onClick = onOpenFormat,
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
              modifier = Modifier.height(34.dp),
            ) {
              Text("Format", maxLines = 1)
            }
          }
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            onClick = onDone,
            shape = CircleShape,
            color = IndigoDeep,
            modifier = Modifier.size(38.dp).testTag("inline_shape_label_done"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Check, contentDescription = "Done editing shape text", tint = Color.White)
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
    EditorToolTab.IMPORT -> Icons.Outlined.CloudUpload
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


private fun copyToClipboard(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
