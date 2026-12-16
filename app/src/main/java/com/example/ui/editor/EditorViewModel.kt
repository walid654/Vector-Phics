package com.example.ui.editor

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AdCreativePreset
import com.example.ai.AiIconGenerator
import com.example.ai.ImageAspectOption
import com.example.ai.NanoBananaImageStudio
import com.example.data.catalog.CatalogItem
import com.example.data.catalog.ElementsCatalog
import com.example.data.catalog.FontCombination
import com.example.data.catalog.VectorIconEntry
import com.example.data.repository.DesignRepository
import com.example.export.ArtboardExportEngine
import com.example.export.ExportResult
import com.example.image.BackgroundRemovalEngine
import com.example.image.EnhancePreset
import com.example.image.ImageEnhancerEngine
import com.example.model.BrushKind
import com.example.model.CanvasElement
import com.example.model.CanvasTextAlign
import com.example.model.DesignDocument
import com.example.model.DrawPoint
import com.example.model.DrawStrokeElement
import com.example.model.ElementAnimation
import com.example.model.ElementBlendMode
import com.example.model.ElementEffect
import com.example.model.ExportFormat
import com.example.model.ExportQualityOption
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioToolMode
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorAnchorNode
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.newId
import com.example.model.recomputeCurvatureHandles
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class EditorToolTab(val label: String) {
  ELEMENTS("Elements"),
  BLEND("Blend"),
  TEXT("Text"),
  GALLERY("Gallery"),
  UPLOADS("Uploads"),
  TOOLS("Tools"),
  PROJECTS("Projects"),
}

enum class ContextSheet {
  SHAPE_SWAP,
  SHAPE_EDIT,
  COLOR,
  STYLE,
  CORNERS,
  FORMAT,
  ADVANCED,
  EFFECTS,
  PATHFINDER,
  REFLECT,
  TRANSPARENCY,
  BLEND,
  LAYERS,
  POSITION,
  NUDGE,
  MORE,
  FONT,
  FONT_SIZE,
  TEXT_STYLES,
  TABLE_EDIT,
  ENHANCE,
  AI_EDIT,
}

enum class ReflectDirection(val label: String) {
  UP("Up"),
  DOWN("Down"),
  LEFT("Left"),
  RIGHT("Right"),
}

enum class AlignmentAction {
  LEFT,
  CENTER_H,
  RIGHT,
  TOP,
  MIDDLE_V,
  BOTTOM,
}

@Immutable
data class SnapGuide(
  val isVertical: Boolean,
  val artboardPos: Float,
)

@Immutable
data class DraftVectorNode(
  val x: Float,
  val y: Float,
  val handleInDx: Float = 0f,
  val handleInDy: Float = 0f,
  val handleOutDx: Float = 0f,
  val handleOutDy: Float = 0f,
  val isSmooth: Boolean = false,
)

@Immutable
data class VersionSnapshotItem(
  val index: Int,
  val label: String,
  val elementCount: Int,
)

@Immutable
data class EditorUiState(
  val isLoading: Boolean = true,
  val loadError: String? = null,
  val design: DesignDocument? = null,
  val selectedIds: Set<String> = emptySet(),
  val multiSelectMode: Boolean = false,
  val activeTab: EditorToolTab = EditorToolTab.ELEMENTS,
  val isToolPanelOpen: Boolean = false,
  val isToolsDockOpen: Boolean = false,
  val activeToolMode: StudioToolMode = StudioToolMode.SELECT,
  val shapeEditSubTool: StudioToolMode = StudioToolMode.SELECT,
  val activeContextSheet: ContextSheet? = null,
  val activeBrush: BrushKind? = null,
  val isEraserActive: Boolean = false,
  val brushColorHex: String = "#0F172A",
  val brushStrokeWidthPx: Float = 10f,
  val draftPathNodes: List<DraftVectorNode> = emptyList(),
  val draftPathFillHex: String? = null,
  val selectedDraftNodeIndex: Int? = null,
  val isDirectNodeEditing: Boolean = false,
  val selectedVectorNodeIndex: Int? = null,
  val zoomScale: Float = 1f,
  val panOffset: Offset = Offset.Zero,
  val showGrid: Boolean = true,
  val snapToGuides: Boolean = true,
  val highContrastGuides: Boolean = false,
  val activeGuides: List<SnapGuide> = emptyList(),
  val uploadedImagePaths: List<String> = emptyList(),
  val canUndo: Boolean = false,
  val canRedo: Boolean = false,
  val canPaste: Boolean = false,
  val versionCount: Int = 0,
  val isSaving: Boolean = false,
  val saveStatusLabel: String = "All changes saved",
  val isRemovingBackground: Boolean = false,
  val isEnhancingImage: Boolean = false,
  val isGeneratingAiIcon: Boolean = false,
  val aiIconStatusMessage: String? = null,
  val aiIconError: String? = null,
  val generatedAiIconPaths: List<String> = emptyList(),
  val isAiImageBusy: Boolean = false,
  val aiImageStatusMessage: String? = null,
  val aiImageError: String? = null,
  val generatedAiImagePaths: List<String> = emptyList(),
  val isExporting: Boolean = false,
  val latestExport: ExportResult? = null,
  val savedExportFormat: ExportFormat = ExportFormat.PNG,
  val savedExportScale: Float = 1f,
  val savedExportQuality: ExportQualityOption = ExportQualityOption.HIGH,
  val savedTransparentBg: Boolean = false,
  val messageBanner: String? = null,
) {
  val selectedElements: List<CanvasElement>
    get() {
      val page = design?.activePage ?: return emptyList()
      return page.elements.filter { it.id in selectedIds }
    }

  val primarySelected: CanvasElement?
    get() = selectedElements.lastOrNull()

  val isDrawingMode: Boolean
    get() = activeBrush != null || isEraserActive

  val isVectorDraftingMode: Boolean
    get() = activeToolMode == StudioToolMode.PEN || activeToolMode == StudioToolMode.CURVATURE

  val isGroupedSelection: Boolean
    get() {
      val sel = selectedElements
      if (sel.size < 2) return false
      val gid = sel.first().groupId ?: return false
      return sel.all { it.groupId == gid }
    }
}

class EditorViewModel(
  private val repository: DesignRepository,
  private val designId: String,
) : ViewModel() {

  private val _uiState = MutableStateFlow(EditorUiState())
  val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

  private val undoStack = ArrayDeque<DesignDocument>()
  private val redoStack = ArrayDeque<DesignDocument>()
  private var clipboardElements: List<CanvasElement> = emptyList()
  private var autosaveJob: Job? = null
  private var gestureSnapshotBeforeDrag: DesignDocument? = null
  private var dragStartPositions: Map<String, Pair<Float, Float>> = emptyMap()
  private var dragCumDx: Float = 0f
  private var dragCumDy: Float = 0f

  init {
    loadDesign()
  }

  fun loadDesign() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, loadError = null) }
      repository
        .getDesign(designId)
        .onSuccess { doc ->
          if (doc == null) {
            _uiState.update { it.copy(isLoading = false, loadError = "Design not found.") }
          } else {
            undoStack.clear()
            redoStack.clear()
            _uiState.update {
              it.copy(
                isLoading = false,
                design = doc,
                canUndo = false,
                canRedo = false,
                versionCount = 0,
                saveStatusLabel = "All changes saved",
              )
            }
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isLoading = false,
              loadError = err.localizedMessage ?: "Failed to load design.",
            )
          }
        }
    }
  }

  fun loadUploadsDirectory(context: Context) {
    viewModelScope.launch(Dispatchers.IO) {
      val dir = File(context.filesDir, "uploads").apply { mkdirs() }
      val files =
        dir.listFiles()
          ?.filter { it.isFile }
          ?.sortedByDescending { it.lastModified() }
          ?.map { it.absolutePath }
          .orEmpty()
      _uiState.update { it.copy(uploadedImagePaths = files) }
    }
  }

  fun loadAiIconsDirectory(context: Context) {
    viewModelScope.launch(Dispatchers.IO) {
      val dir = File(context.filesDir, "ai_icons").apply { mkdirs() }
      val files =
        dir.listFiles()
          ?.filter { it.isFile }
          ?.sortedByDescending { it.lastModified() }
          ?.map { it.absolutePath }
          .orEmpty()
      _uiState.update { it.copy(generatedAiIconPaths = files) }
    }
  }

  fun clearAiIconError() {
    _uiState.update { it.copy(aiIconError = null) }
  }

  fun generateAiIcon(context: Context, prompt: String, styleLabel: String) {
    if (_uiState.value.isGeneratingAiIcon) return
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isGeneratingAiIcon = true,
          aiIconStatusMessage = "Connecting to AI…",
          aiIconError = null,
        )
      }
      AiIconGenerator.generateIcon(
        context = context,
        prompt = prompt,
        styleLabel = styleLabel,
        onStatusUpdate = { status ->
          _uiState.update { it.copy(aiIconStatusMessage = status) }
        },
      )
        .onSuccess { res ->
          loadAiIconsDirectory(context)
          addImageFromPath(res.filePath, elementName = res.title, preferredSizeFrac = 0.34f)
          _uiState.update {
            it.copy(
              isGeneratingAiIcon = false,
              aiIconStatusMessage = null,
              aiIconError = null,
              messageBanner = "Generated AI icon: ${res.title}",
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isGeneratingAiIcon = false,
              aiIconStatusMessage = null,
              aiIconError = err.localizedMessage ?: "AI generation failed.",
            )
          }
        }
    }
  }

  fun loadAiStudioImagesDirectory(context: Context) {
    viewModelScope.launch(Dispatchers.IO) {
      val files = NanoBananaImageStudio.listStudioImages(context)
      _uiState.update { it.copy(generatedAiImagePaths = files) }
    }
  }

  fun clearAiImageError() {
    _uiState.update { it.copy(aiImageError = null) }
  }

  fun generateAiStudioImageForCanvas(
    context: Context,
    prompt: String,
    preset: AdCreativePreset,
    aspectOption: ImageAspectOption,
  ) {
    if (_uiState.value.isAiImageBusy) return
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isAiImageBusy = true,
          aiImageStatusMessage = "Preparing ${aspectOption.label} visual (Free Fast AI)…",
          aiImageError = null,
        )
      }
      NanoBananaImageStudio.createImage(
        context = context,
        prompt = prompt,
        preset = preset,
        aspectOption = aspectOption,
        leaveCopySafeSpace = false,
        engine = com.example.ai.ImageStudioEngine.FREE_FAST_CLOUD,
        onStatusUpdate = { status ->
          _uiState.update { it.copy(aiImageStatusMessage = status) }
        },
      )
        .onSuccess { res ->
          loadAiStudioImagesDirectory(context)
          addImageFromPath(res.filePath, elementName = "AI Ad Visual", preferredSizeFrac = 0.78f)
          _uiState.update {
            it.copy(
              isAiImageBusy = false,
              aiImageStatusMessage = null,
              aiImageError = null,
              messageBanner = "Added AI image (${res.width}×${res.height})",
            )
          }
        }
        .onFailure { err ->
          val msg = err.localizedMessage ?: "AI image generation failed."
          _uiState.update {
            it.copy(
              isAiImageBusy = false,
              aiImageStatusMessage = null,
              aiImageError = msg,
            )
          }
        }
    }
  }

  fun selectTab(tab: EditorToolTab) {
    if (tab == EditorToolTab.BLEND) {
      openBlendFromBottomBar()
      return
    }
    if (tab == EditorToolTab.TOOLS) {
      _uiState.update { state ->
        state.copy(
          activeTab = EditorToolTab.TOOLS,
          isToolsDockOpen = !state.isToolsDockOpen,
          isToolPanelOpen = false,
        )
      }
      return
    }
    _uiState.update { state ->
      val sameTab = state.activeTab == tab
      state.copy(
        activeTab = tab,
        isToolsDockOpen = false,
        isToolPanelOpen = if (sameTab) !state.isToolPanelOpen else true,
      )
    }
  }

  fun openBlendFromBottomBar() {
    val state = _uiState.value
    if (state.selectedIds.isNotEmpty()) {
      openContextSheet(ContextSheet.BLEND, forceOpen = true)
      return
    }
    val page = state.design?.activePage
    val target =
      page?.elements?.lastOrNull { it.isVisible && !it.isLocked }
        ?: page?.elements?.lastOrNull()
    if (target == null) {
      _uiState.update {
        it.copy(
          isToolsDockOpen = false,
          isToolPanelOpen = false,
          messageBanner = "Add an image, shape, icon, or text first to apply Blending Options.",
        )
      }
      return
    }
    _uiState.update {
      it.copy(
        selectedIds = setOf(target.id),
        activeContextSheet = ContextSheet.BLEND,
        isToolsDockOpen = false,
        isToolPanelOpen = false,
        activeToolMode = StudioToolMode.SELECT,
      )
    }
  }

  fun closeToolPanel() {
    _uiState.update { it.copy(isToolPanelOpen = false) }
  }

  fun closeToolsDock() {
    if (_uiState.value.draftPathNodes.size >= 2) {
      finishDraftPath(close = false)
    } else {
      _uiState.update { it.copy(draftPathNodes = emptyList(), selectedDraftNodeIndex = null) }
    }
    _uiState.update {
      it.copy(
        isToolsDockOpen = false,
        activeBrush = null,
        isEraserActive = false,
        isDirectNodeEditing = false,
        selectedVectorNodeIndex = null,
        activeToolMode = StudioToolMode.SELECT,
      )
    }
  }

  fun selectStudioTool(mode: StudioToolMode) {
    // Auto-commit any in-progress Pen/Curvature path before switching away from PEN/CURVATURE
    if (_uiState.value.isVectorDraftingMode &&
      mode != StudioToolMode.PEN &&
      mode != StudioToolMode.CURVATURE &&
      _uiState.value.draftPathNodes.size >= 2
    ) {
      finishDraftPath(close = false)
    } else if (mode != StudioToolMode.PEN && mode != StudioToolMode.CURVATURE) {
      _uiState.update { it.copy(draftPathNodes = emptyList(), selectedDraftNodeIndex = null) }
    }

    when (mode) {
      StudioToolMode.SELECT -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = null,
            isEraserActive = false,
            multiSelectMode = false,
            isDirectNodeEditing = false,
            selectedVectorNodeIndex = null,
          )
        }
      }
      StudioToolMode.DIRECT_SELECT -> {
        val sel = _uiState.value.primarySelected
        if (sel is ShapeElement && !sel.isLocked) {
          convertSelectedShapeToEditablePath()
        } else if (sel is VectorPathElement) {
          _uiState.update {
            it.copy(
              activeToolMode = mode,
              activeBrush = null,
              isEraserActive = false,
              isDirectNodeEditing = true,
              isToolsDockOpen = false,
              selectedVectorNodeIndex = 0.takeIf { _ -> sel.nodes.isNotEmpty() },
            )
          }
        } else {
          _uiState.update {
            it.copy(
              activeToolMode = mode,
              activeBrush = null,
              isEraserActive = false,
              isDirectNodeEditing = true,
              multiSelectMode = true,
              messageBanner = "Direct Select: Tap a shape to edit points, or multi-select",
            )
          }
        }
      }
      StudioToolMode.PEN -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = null,
            isEraserActive = false,
            isDirectNodeEditing = false,
            selectedIds = emptySet(),
            activeContextSheet = null,
            isToolsDockOpen = false,
            brushStrokeWidthPx = 6f,
          )
        }
      }
      StudioToolMode.CURVATURE -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = null,
            isEraserActive = false,
            isDirectNodeEditing = false,
            selectedIds = emptySet(),
            activeContextSheet = null,
            isToolsDockOpen = false,
            brushStrokeWidthPx = 6f,
          )
        }
      }
      StudioToolMode.PENCIL -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = BrushKind.PEN,
            isEraserActive = false,
            isDirectNodeEditing = false,
            brushStrokeWidthPx = 5f,
            selectedIds = emptySet(),
          )
        }
      }
      StudioToolMode.PAINT_BRUSH -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = BrushKind.MARKER,
            isEraserActive = false,
            isDirectNodeEditing = false,
            brushStrokeWidthPx = 16f,
            selectedIds = emptySet(),
          )
        }
      }
      StudioToolMode.ERASER -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = null,
            isEraserActive = true,
            isDirectNodeEditing = false,
            selectedIds = emptySet(),
          )
        }
      }
      StudioToolMode.TEXT_TOOL -> {
        _uiState.update { it.copy(activeToolMode = StudioToolMode.SELECT, isToolsDockOpen = false, isDirectNodeEditing = false) }
        addTextPreset("Text Box", "Tap to edit text", 48f, false, "plus_jakarta_sans")
      }
      StudioToolMode.LINE_TOOL -> {
        _uiState.update { it.copy(activeToolMode = StudioToolMode.SELECT, isToolsDockOpen = false, isDirectNodeEditing = false) }
        addShape(ShapeKind.LINE, "#0F172A")
      }
      StudioToolMode.SHAPE_TOOL -> {
        _uiState.update { it.copy(activeToolMode = StudioToolMode.SELECT, isToolsDockOpen = false, isDirectNodeEditing = false) }
        addShape(ShapeKind.RECTANGLE, "#CBD5E1")
      }
      StudioToolMode.ROTATE_TOOL -> {
        val sel = _uiState.value.primarySelected
        if (sel != null) {
          updateElementPosition(
            elementId = sel.id,
            x = sel.x,
            y = sel.y,
            width = sel.width,
            height = sel.height,
            rotationDeg = (sel.rotationDeg + 15f) % 360f,
            opacity = sel.opacity,
          )
        } else {
          _uiState.update { it.copy(messageBanner = "Select an element on the artboard to rotate") }
        }
      }
      StudioToolMode.STICKY_NOTE -> {
        _uiState.update { it.copy(activeToolMode = StudioToolMode.SELECT, isToolsDockOpen = false, isDirectNodeEditing = false) }
        addStickyNote()
      }
      StudioToolMode.GRADIENT_TOOL -> {
        val sel = _uiState.value.primarySelected
        when (sel) {
          is ShapeElement -> {
            if (sel.gradientHexEnd == null) {
              updateSelectedShape { it.copy(fillColorHex = "#4F46E5", gradientHexEnd = "#FB7185") }
            }
            _uiState.update {
              it.copy(
                activeToolMode = mode,
                shapeEditSubTool = StudioToolMode.GRADIENT_TOOL,
                isToolsDockOpen = false,
                activeContextSheet = ContextSheet.SHAPE_EDIT,
              )
            }
          }
          is VectorPathElement -> {
            if (sel.gradientHexEnd == null) {
              updateSelectedVectorPath {
                it.copy(
                  isClosed = true,
                  fillColorHex = it.fillColorHex ?: "#4F46E5",
                  gradientHexEnd = "#FB7185",
                )
              }
            }
            _uiState.update {
              it.copy(
                activeToolMode = mode,
                shapeEditSubTool = StudioToolMode.GRADIENT_TOOL,
                isToolsDockOpen = false,
                activeContextSheet = ContextSheet.SHAPE_EDIT,
              )
            }
          }
          is TextElement -> updateSelectedText { it.copy(colorHex = "#4F46E5", gradientHexEnd = "#FB7185") }
          is VectorIconElement -> {
            if (sel.gradientHexEnd == null && sel.gradientStopsHex.size < 2) {
              updateSelectedVectorIcon {
                it.copy(
                  fillColorHex = if (it.fillColorHex.equals("#0F172A", true)) "#4F46E5" else it.fillColorHex,
                  gradientHexEnd = "#FB7185",
                )
              }
            }
            _uiState.update {
              it.copy(
                activeToolMode = StudioToolMode.SELECT,
                isToolsDockOpen = false,
                activeContextSheet = ContextSheet.COLOR,
              )
            }
          }
          else -> {
            _uiState.update { it.copy(activeToolMode = mode, messageBanner = "Select a shape, path, icon, or text to apply gradient") }
          }
        }
      }
      StudioToolMode.FILL_TOOL -> {
        val sel = _uiState.value.primarySelected
        if (sel != null) {
          _uiState.update { it.copy(isToolsDockOpen = false, activeContextSheet = ContextSheet.COLOR) }
        } else {
          _uiState.update { it.copy(activeToolMode = mode) }
        }
      }
      StudioToolMode.RULER_TOOL -> {
        toggleGrid()
      }
      StudioToolMode.HAND_PAN -> {
        _uiState.update {
          it.copy(
            activeToolMode = mode,
            activeBrush = null,
            isEraserActive = false,
            isDirectNodeEditing = false,
            selectedIds = emptySet(),
            messageBanner = "Hand tool: Drag with 1 finger to pan, pinch with 2 fingers to zoom",
          )
        }
      }
      StudioToolMode.TABLE_TOOL -> {
        _uiState.update { it.copy(activeToolMode = StudioToolMode.SELECT, isToolsDockOpen = false, isDirectNodeEditing = false) }
        addTable(3, 3)
      }
    }
  }

  /** Called when the user picks any Studio Tool from inside the selected Shape/Path Edit panel. */
  fun selectShapeEditTool(mode: StudioToolMode) {
    _uiState.update { it.copy(shapeEditSubTool = mode) }
    when (mode) {
      StudioToolMode.SELECT -> {
        _uiState.update {
          it.copy(
            activeToolMode = StudioToolMode.SELECT,
            isDirectNodeEditing = false,
            selectedVectorNodeIndex = null,
          )
        }
      }
      StudioToolMode.DIRECT_SELECT -> {
        val primary = _uiState.value.primarySelected
        if (primary is ShapeElement) {
          convertSelectedShapeToEditablePath()
        } else if (primary is VectorPathElement) {
          _uiState.update {
            it.copy(
              activeToolMode = StudioToolMode.DIRECT_SELECT,
              isDirectNodeEditing = true,
              selectedVectorNodeIndex = it.selectedVectorNodeIndex ?: 0.takeIf { _ -> primary.nodes.isNotEmpty() },
            )
          }
        }
      }
      StudioToolMode.PEN -> {
        val primary = _uiState.value.primarySelected
        if (primary is ShapeElement) {
          convertSelectedShapeToEditablePath()
        } else if (primary is VectorPathElement) {
          _uiState.update { it.copy(isDirectNodeEditing = true, activeToolMode = StudioToolMode.DIRECT_SELECT) }
        } else {
          selectStudioTool(StudioToolMode.PEN)
        }
      }
      StudioToolMode.CURVATURE -> {
        val primary = _uiState.value.primarySelected
        if (primary is ShapeElement) {
          convertSelectedShapeToEditablePath()
        }
        val pathEl = _uiState.value.primarySelected as? VectorPathElement
        if (pathEl != null) {
          val smoothed = recomputeCurvatureHandles(
            pathEl.nodes.map { it.copy(isSmooth = true) },
            pathEl.isClosed,
          )
          updateSelectedVectorPath { it.copy(nodes = smoothed) }
          _uiState.update {
            it.copy(
              isDirectNodeEditing = true,
              activeToolMode = StudioToolMode.DIRECT_SELECT,
              selectedVectorNodeIndex = it.selectedVectorNodeIndex ?: 0.takeIf { _ -> smoothed.isNotEmpty() },
            )
          }
        } else {
          selectStudioTool(StudioToolMode.CURVATURE)
        }
      }
      StudioToolMode.GRADIENT_TOOL -> {
        when (val sel = _uiState.value.primarySelected) {
          is ShapeElement -> {
            if (sel.gradientHexEnd == null) {
              updateSelectedShape {
                it.copy(
                  fillColorHex = if (it.fillColorHex.equals("#CBD5E1", true)) "#4F46E5" else it.fillColorHex,
                  gradientHexEnd = "#FB7185",
                )
              }
            }
          }
          is VectorPathElement -> {
            if (sel.gradientHexEnd == null) {
              updateSelectedVectorPath {
                it.copy(
                  isClosed = true,
                  fillColorHex = it.fillColorHex ?: "#4F46E5",
                  gradientHexEnd = "#FB7185",
                )
              }
            }
          }
          is VectorIconElement -> {
            if (sel.gradientHexEnd == null && sel.gradientStopsHex.size < 2) {
              updateSelectedVectorIcon {
                it.copy(
                  fillColorHex = if (it.fillColorHex.equals("#0F172A", true)) "#4F46E5" else it.fillColorHex,
                  gradientHexEnd = "#FB7185",
                )
              }
            }
          }
          else -> Unit
        }
      }
      StudioToolMode.FILL_TOOL -> {
        val sel = _uiState.value.primarySelected
        if (sel is VectorPathElement && sel.fillColorHex == null) {
          updateSelectedVectorPath { it.copy(isClosed = true, fillColorHex = "#4F46E5") }
        }
      }
      StudioToolMode.ROTATE_TOOL -> {
        val sel = _uiState.value.primarySelected ?: return
        updateElementPosition(
          elementId = sel.id,
          x = sel.x,
          y = sel.y,
          width = sel.width,
          height = sel.height,
          rotationDeg = (sel.rotationDeg + 15f) % 360f,
          opacity = sel.opacity,
        )
      }
      StudioToolMode.TEXT_TOOL -> Unit
      else -> selectStudioTool(mode)
    }
  }

  fun openContextSheet(sheet: ContextSheet?, forceOpen: Boolean = false) {
    _uiState.update { state ->
      val nextSheet =
        when {
          sheet == null -> null
          forceOpen -> sheet
          state.activeContextSheet == sheet -> null
          else -> sheet
        }
      state.copy(
        activeContextSheet = nextSheet,
        isToolsDockOpen = false,
      )
    }
  }

  fun setDrawBrush(brush: BrushKind?) {
    _uiState.update {
      it.copy(
        activeBrush = brush,
        isEraserActive = false,
        selectedIds = emptySet(),
        activeContextSheet = null,
        isToolPanelOpen = false,
      )
    }
  }

  fun setEraserMode(enabled: Boolean) {
    _uiState.update {
      it.copy(
        activeBrush = null,
        isEraserActive = enabled,
        selectedIds = emptySet(),
        activeContextSheet = null,
        isToolPanelOpen = false,
      )
    }
  }

  fun setBrushColor(hex: String) {
    _uiState.update { it.copy(brushColorHex = hex) }
  }

  fun setBrushWidth(widthPx: Float) {
    _uiState.update { it.copy(brushStrokeWidthPx = widthPx.coerceIn(3f, 48f)) }
  }

  fun toggleMultiSelectMode(force: Boolean? = null) {
    _uiState.update {
      val next = force ?: !it.multiSelectMode
      it.copy(multiSelectMode = next, activeContextSheet = null)
    }
  }

  fun toggleGrid() {
    _uiState.update { it.copy(showGrid = !it.showGrid) }
  }

  fun toggleSnapToGuides() {
    _uiState.update { it.copy(snapToGuides = !it.snapToGuides) }
  }

  fun toggleHighContrastGuides() {
    _uiState.update { it.copy(highContrastGuides = !it.highContrastGuides) }
  }

  fun setZoomScale(scale: Float) {
    val clamped = scale.coerceIn(0.15f, 16.0f)
    _uiState.update {
      it.copy(
        zoomScale = clamped,
        panOffset = if (clamped <= 1.0f) Offset.Zero else it.panOffset,
      )
    }
  }

  fun setZoomAndPan(scale: Float, pan: Offset) {
    val clamped = scale.coerceIn(0.15f, 16.0f)
    _uiState.update {
      it.copy(
        zoomScale = clamped,
        panOffset = if (clamped <= 1.0f) Offset.Zero else pan,
      )
    }
  }

  fun requestFitToScreen() {
    _uiState.update { it.copy(zoomScale = 1f, panOffset = Offset.Zero) }
  }

  fun selectElement(elementId: String, additive: Boolean = false) {
    val doc = _uiState.value.design ?: return
    val elements = doc.activePage.elements
    val clicked = elements.firstOrNull { it.id == elementId } ?: return

    _uiState.update { state ->
      val shouldAdd = additive || state.multiSelectMode
      val groupIds =
        if (!shouldAdd && !clicked.groupId.isNullOrBlank()) {
          elements.filter { it.groupId == clicked.groupId && it.isVisible }.map { it.id }.toSet()
        } else {
          setOf(elementId)
        }
      val nextIds =
        if (shouldAdd) {
          if (elementId in state.selectedIds) state.selectedIds - elementId
          else state.selectedIds + elementId
        } else {
          groupIds
        }
      state.copy(
        selectedIds = nextIds,
        isToolPanelOpen = false,
        isToolsDockOpen = false,
        isDirectNodeEditing = state.isDirectNodeEditing && clicked is VectorPathElement,
        selectedVectorNodeIndex = if (clicked is VectorPathElement && state.isDirectNodeEditing) 0 else null,
        activeContextSheet = if (nextIds.isEmpty()) null else state.activeContextSheet,
      )
    }
  }

  fun clearSelection() {
    _uiState.update {
      it.copy(
        selectedIds = emptySet(),
        multiSelectMode = false,
        isDirectNodeEditing = false,
        selectedVectorNodeIndex = null,
        activeContextSheet = null,
        activeGuides = emptyList(),
      )
    }
  }

  fun renameDocument(newTitle: String) {
    val clean = newTitle.trim().take(120)
    if (clean.isEmpty()) return
    commitMutation { doc -> doc.copy(title = clean) }
  }

  fun resizeArtboard(presetName: String, widthPx: Int, heightPx: Int) {
    commitMutation { doc ->
      doc.copy(
        presetName = presetName,
        widthPx = widthPx.coerceIn(50, 8000),
        heightPx = heightPx.coerceIn(50, 8000),
      )
    }
  }

  fun setPageBackgroundColor(hex: String) {
    commitMutation { doc -> doc.updateActivePage { it.copy(backgroundColorHex = hex) } }
  }

  fun importPickedImage(context: Context, uri: Uri, targetFrameShapeId: String? = null) {
    viewModelScope.launch {
      val importedPath =
        withContext(Dispatchers.IO) {
          try {
            val dir = File(context.filesDir, "uploads").apply { mkdirs() }
            val outFile = File(dir, "img_${System.currentTimeMillis()}.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
              FileOutputStream(outFile).use { output -> input.copyTo(output) }
            }
            outFile.absolutePath
          } catch (_: Exception) {
            null
          }
        }
      if (importedPath == null) {
        _uiState.update { it.copy(messageBanner = "Could not load selected image") }
        return@launch
      }

      loadUploadsDirectory(context)

      if (targetFrameShapeId != null) {
        commitMutation { doc ->
          doc.updateActivePage { p ->
            p.copy(
              elements =
                p.elements.map { el ->
                  if (el.id == targetFrameShapeId && el is ShapeElement) {
                    el.copy(
                      isFrame = true,
                      frameImagePath = importedPath,
                      frameOriginalImagePath = null,
                    )
                  } else el
                }
            )
          }
        }
      } else {
        addImageFromPath(importedPath)
      }
    }
  }

  fun addImageFromPath(
    localFilePath: String,
    elementName: String = "Photo",
    preferredSizeFrac: Float = 0.45f,
  ) {
    val doc = _uiState.value.design ?: return
    viewModelScope.launch {
      val aspect =
        withContext(Dispatchers.IO) {
          val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
          BitmapFactory.decodeFile(localFilePath, opts)
          if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth.toFloat() / opts.outHeight.toFloat()
          else 1f
        }
      val latestDoc = _uiState.value.design ?: doc
      val baseW = (latestDoc.widthPx * preferredSizeFrac).coerceIn(140f, latestDoc.widthPx * 0.85f)
      val baseH = (baseW / aspect).coerceIn(120f, latestDoc.heightPx * 0.85f)

      val imgEl =
        ImageElement(
          id = newId(),
          name = elementName,
          x = (latestDoc.widthPx - baseW) / 2f,
          y = (latestDoc.heightPx - baseH) / 2f,
          width = baseW,
          height = baseH,
          localFilePath = localFilePath,
        )
      commitMutation { d -> d.updateActivePage { p -> p.copy(elements = p.elements + imgEl) } }
      _uiState.update {
        it.copy(
          selectedIds = setOf(imgEl.id),
          isToolPanelOpen = false,
          isToolsDockOpen = false,
          activeBrush = null,
          isEraserActive = false,
        )
      }
    }
  }

  fun addStickyNote() {
    val doc = _uiState.value.design ?: return
    val size = (min(doc.widthPx, doc.heightPx) * 0.36f).coerceIn(180f, 380f)
    val note =
      ShapeElement(
        id = newId(),
        name = "Sticky Note",
        x = (doc.widthPx - size) / 2f,
        y = (doc.heightPx - size) / 2f,
        width = size,
        height = size,
        shapeKind = ShapeKind.RECTANGLE,
        fillColorHex = "#FEF08A",
        cornerRadiusDp = 12f,
        effect = ElementEffect.DROP_SHADOW,
        labelText = "Idea note",
        labelColorHex = "#0F172A",
        labelFontSizeSp = 34f,
      )
    commitMutation { d -> d.updateActivePage { p -> p.copy(elements = p.elements + note) } }
    _uiState.update {
      it.copy(
        selectedIds = setOf(note.id),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
      )
    }
  }

  fun addTextPreset(
    label: String,
    text: String,
    fontSizeSp: Float,
    isBold: Boolean,
    fontKey: String = "space_grotesk",
  ) {
    val doc = _uiState.value.design ?: return
    val w = (doc.widthPx * 0.68f).coerceIn(220f, doc.widthPx * 0.9f)
    val h = (fontSizeSp * 2.1f).coerceAtLeast(84f)
    val el =
      TextElement(
        id = newId(),
        name = label,
        x = (doc.widthPx - w) / 2f,
        y = (doc.heightPx - h) / 2f,
        width = w,
        height = h,
        text = text,
        fontFamilyKey = fontKey,
        fontSizeSp = fontSizeSp,
        colorHex = "#0F172A",
        isBold = isBold,
        textAlign = CanvasTextAlign.CENTER,
      )
    commitMutation { d -> d.updateActivePage { page -> page.copy(elements = page.elements + el) } }
    _uiState.update {
      it.copy(
        selectedIds = setOf(el.id),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
        activeBrush = null,
        isEraserActive = false,
      )
    }
  }

  fun addFontCombination(combo: FontCombination) {
    val doc = _uiState.value.design ?: return
    val created = combo.createElements(doc.widthPx, doc.heightPx)
    commitMutation { d -> d.updateActivePage { page -> page.copy(elements = page.elements + created) } }
    _uiState.update {
      it.copy(
        selectedIds = created.map { el -> el.id }.toSet(),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
        activeBrush = null,
        isEraserActive = false,
      )
    }
  }

  fun addShape(kind: ShapeKind, fillColorHex: String = "#CBD5E1") {
    val doc = _uiState.value.design ?: return
    val baseSize = (min(doc.widthPx, doc.heightPx) * 0.34f).coerceIn(140f, 460f)
    val elWidth =
      when (kind) {
        ShapeKind.LINE, ShapeKind.DASHED_LINE, ShapeKind.DOTTED_LINE -> baseSize * 1.4f
        ShapeKind.UP_ARROW, ShapeKind.DOWN_ARROW -> baseSize * 0.65f
        else -> baseSize
      }
    val elHeight =
      when (kind) {
        ShapeKind.LINE, ShapeKind.DASHED_LINE, ShapeKind.DOTTED_LINE -> 36f
        ShapeKind.ARROW, ShapeKind.LEFT_ARROW, ShapeKind.DOUBLE_ARROW -> baseSize * 0.65f
        else -> baseSize
      }
    val el =
      ShapeElement(
        id = newId(),
        name = kind.label,
        x = (doc.widthPx - elWidth) / 2f,
        y = (doc.heightPx - elHeight) / 2f,
        width = elWidth,
        height = elHeight,
        shapeKind = kind,
        fillColorHex = fillColorHex,
        cornerRadiusDp = 0f,
        sides = if (kind == ShapeKind.STAR) 5 else 6,
      )
    commitMutation { d -> d.updateActivePage { page -> page.copy(elements = page.elements + el) } }
    _uiState.update {
      it.copy(
        selectedIds = setOf(el.id),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
        activeBrush = null,
        isEraserActive = false,
      )
    }
  }

  fun addVectorIcon(
    entry: VectorIconEntry,
    colorHex: String = "#0F172A",
  ) {
    val doc = _uiState.value.design ?: return
    val sizePx = (min(doc.widthPx, doc.heightPx) * 0.24f).coerceIn(120f, 360f)
    val el =
      VectorIconElement(
        id = newId(),
        name = entry.displayName,
        x = (doc.widthPx - sizePx) / 2f,
        y = (doc.heightPx - sizePx) / 2f,
        width = sizePx,
        height = sizePx,
        iconId = entry.id,
        categoryId = entry.category.id,
        primitives = entry.primitives,
        fillColorHex = colorHex,
      )
    commitMutation { d -> d.updateActivePage { page -> page.copy(elements = page.elements + el) } }
    _uiState.update {
      it.copy(
        selectedIds = setOf(el.id),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
        activeBrush = null,
        isEraserActive = false,
      )
    }
  }

  fun addFrameShape(kind: ShapeKind) {
    val doc = _uiState.value.design ?: return
    val baseSize = (min(doc.widthPx, doc.heightPx) * 0.40f).coerceIn(160f, 520f)
    val frame =
      ShapeElement(
        id = newId(),
        name = "${kind.label} Frame",
        x = (doc.widthPx - baseSize) / 2f,
        y = (doc.heightPx - baseSize) / 2f,
        width = baseSize,
        height = baseSize,
        shapeKind = kind,
        fillColorHex = "#CBD5E1",
        isFrame = true,
      )
    commitMutation { d -> d.updateActivePage { p -> p.copy(elements = p.elements + frame) } }
    _uiState.update {
      it.copy(
        selectedIds = setOf(frame.id),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
      )
    }
  }

  fun addPhotoGrid(preset: CatalogItem.GridPresetItem) {
    val doc = _uiState.value.design ?: return
    val spanW = doc.widthPx * 0.80f
    val spanH = doc.heightPx * 0.56f
    val startX = (doc.widthPx - spanW) / 2f
    val startY = (doc.heightPx - spanH) / 2f
    val gid = newId()
    val created =
      preset.cells.mapIndexed { idx, cell ->
        ShapeElement(
          id = newId(),
          name = "${preset.title} ${idx + 1}",
          x = startX + cell.leftFrac * spanW,
          y = startY + cell.topFrac * spanH,
          width = (cell.widthFrac * spanW).coerceAtLeast(48f),
          height = (cell.heightFrac * spanH).coerceAtLeast(48f),
          groupId = gid,
          shapeKind = cell.shapeKind,
          cornerRadiusDp = cell.cornerRadiusDp,
          fillColorHex = "#CBD5E1",
          isFrame = true,
        )
      }
    commitMutation { d -> d.updateActivePage { p -> p.copy(elements = p.elements + created) } }
    _uiState.update {
      it.copy(
        selectedIds = created.map { el -> el.id }.toSet(),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
      )
    }
  }

  fun addCatalogGraphic(
    context: Context,
    item: CatalogItem.GraphicPresetItem,
    customTintHex: String?,
  ) {
    viewModelScope.launch {
      try {
        val filePath = ElementsCatalog.materializeGraphicBitmap(context, item, customTintHex)
        addImageFromPath(filePath, elementName = item.title, preferredSizeFrac = 0.34f)
      } catch (e: Exception) {
        _uiState.update { it.copy(messageBanner = e.localizedMessage ?: "Could not add graphic") }
      }
    }
  }

  fun addTable(rows: Int = 3, cols: Int = 3, defaultCells: List<String> = emptyList()) {
    val doc = _uiState.value.design ?: return
    val w = (doc.widthPx * 0.68f).coerceIn(260f, doc.widthPx * 0.9f)
    val h = (doc.heightPx * 0.34f).coerceIn(160f, doc.heightPx * 0.7f)
    val table =
      TableElement(
        id = newId(),
        name = "Table",
        x = (doc.widthPx - w) / 2f,
        y = (doc.heightPx - h) / 2f,
        width = w,
        height = h,
        rows = rows,
        columns = cols,
        cells = List(rows * cols) { idx -> defaultCells.getOrElse(idx) { "" } },
      )
    commitMutation { d -> d.updateActivePage { page -> page.copy(elements = page.elements + table) } }
    _uiState.update {
      it.copy(
        selectedIds = setOf(table.id),
        isToolPanelOpen = false,
        isToolsDockOpen = false,
        activeBrush = null,
        isEraserActive = false,
      )
    }
  }

  fun addDrawStroke(artboardPoints: List<Offset>) {
    val state = _uiState.value
    val brush = state.activeBrush ?: return
    if (artboardPoints.isEmpty()) return

    val minX = artboardPoints.minOf { it.x }
    val minY = artboardPoints.minOf { it.y }
    val maxX = artboardPoints.maxOf { it.x }
    val maxY = artboardPoints.maxOf { it.y }
    val pad = (state.brushStrokeWidthPx * 1.5f).coerceAtLeast(16f)
    val boxX = minX - pad
    val boxY = minY - pad
    val boxW = (maxX - minX + pad * 2f).coerceAtLeast(48f)
    val boxH = (maxY - minY + pad * 2f).coerceAtLeast(48f)

    val normPoints =
      artboardPoints.map { pt ->
        DrawPoint(
          xFraction = ((pt.x - boxX) / boxW).coerceIn(0f, 1f),
          yFraction = ((pt.y - boxY) / boxH).coerceIn(0f, 1f),
        )
      }

    val strokeEl =
      DrawStrokeElement(
        id = newId(),
        name = brush.label,
        x = boxX,
        y = boxY,
        width = boxW,
        height = boxH,
        brushKind = brush,
        colorHex = state.brushColorHex,
        strokeWidthPx = state.brushStrokeWidthPx,
        points = normPoints,
      )
    commitMutation { doc -> doc.updateActivePage { page -> page.copy(elements = page.elements + strokeEl) } }
  }

  fun eraseStrokeAt(artboardPos: Offset) {
    val doc = _uiState.value.design ?: return
    val hit =
      doc.activePage.elements
        .filterIsInstance<DrawStrokeElement>()
        .lastOrNull { el ->
          !el.isLocked &&
            artboardPos.x in (el.x - 16f)..(el.x + el.width + 16f) &&
            artboardPos.y in (el.y - 16f)..(el.y + el.height + 16f)
        } ?: return
    commitMutation { d ->
      d.updateActivePage { page -> page.copy(elements = page.elements.filterNot { it.id == hit.id }) }
    }
  }

  fun beginElementGesture() {
    if (gestureSnapshotBeforeDrag == null) {
      gestureSnapshotBeforeDrag = _uiState.value.design
    }
    dragCumDx = 0f
    dragCumDy = 0f
    dragStartPositions = _uiState.value.selectedElements.associate { it.id to (it.x to it.y) }
  }

  fun dragSelectedElements(deltaArtboardX: Float, deltaArtboardY: Float) {
    val state = _uiState.value
    val doc = state.design ?: return
    val page = doc.activePage
    val selected = page.elements.filter { it.id in state.selectedIds && !it.isLocked }
    if (selected.isEmpty()) return

    if (dragStartPositions.isEmpty()) {
      dragStartPositions = selected.associate { it.id to (it.x to it.y) }
      dragCumDx = 0f
      dragCumDy = 0f
    }

    dragCumDx += deltaArtboardX
    dragCumDy += deltaArtboardY

    val rawOrigins = selected.associate { el ->
      val origin = dragStartPositions[el.id] ?: (el.x to el.y)
      el.id to ((origin.first + dragCumDx) to (origin.second + dragCumDy))
    }

    val minX = selected.minOf { rawOrigins[it.id]!!.first }
    val minY = selected.minOf { rawOrigins[it.id]!!.second }
    val maxX = selected.maxOf { rawOrigins[it.id]!!.first + it.width }
    val maxY = selected.maxOf { rawOrigins[it.id]!!.second + it.height }
    val centerX = (minX + maxX) / 2f
    val centerY = (minY + maxY) / 2f

    var snapDx = 0f
    var snapDy = 0f
    val guides = mutableListOf<SnapGuide>()

    if (state.snapToGuides) {
      val threshold = (7f / state.zoomScale.coerceAtLeast(0.4f)).coerceIn(1.5f, 8.5f)
      var bestXDist = threshold
      var snappedXTarget: Float? = null
      var bestYDist = threshold
      var snappedYTarget: Float? = null

      fun testXTarget(t: Float) {
        val d1 = abs(t - minX)
        if (d1 < bestXDist) { bestXDist = d1; snapDx = t - minX; snappedXTarget = t }
        val d2 = abs(t - centerX)
        if (d2 < bestXDist) { bestXDist = d2; snapDx = t - centerX; snappedXTarget = t }
        val d3 = abs(t - maxX)
        if (d3 < bestXDist) { bestXDist = d3; snapDx = t - maxX; snappedXTarget = t }
      }

      fun testYTarget(t: Float) {
        val d1 = abs(t - minY)
        if (d1 < bestYDist) { bestYDist = d1; snapDy = t - minY; snappedYTarget = t }
        val d2 = abs(t - centerY)
        if (d2 < bestYDist) { bestYDist = d2; snapDy = t - centerY; snappedYTarget = t }
        val d3 = abs(t - maxY)
        if (d3 < bestYDist) { bestYDist = d3; snapDy = t - maxY; snappedYTarget = t }
      }

      testXTarget(0f)
      testXTarget(doc.widthPx / 2f)
      testXTarget(doc.widthPx.toFloat())
      testYTarget(0f)
      testYTarget(doc.heightPx / 2f)
      testYTarget(doc.heightPx.toFloat())

      for (sibling in page.elements) {
        if (!sibling.isVisible || sibling.id in state.selectedIds) continue
        testXTarget(sibling.x)
        testXTarget(sibling.x + sibling.width / 2f)
        testXTarget(sibling.x + sibling.width)
        testYTarget(sibling.y)
        testYTarget(sibling.y + sibling.height / 2f)
        testYTarget(sibling.y + sibling.height)
      }

      if (snappedXTarget != null) guides.add(SnapGuide(isVertical = true, artboardPos = snappedXTarget!!))
      if (snappedYTarget != null) guides.add(SnapGuide(isVertical = false, artboardPos = snappedYTarget!!))
    }

    val updatedDoc =
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in state.selectedIds && !el.isLocked) {
                val rawPos = rawOrigins[el.id] ?: (el.x to el.y)
                el.withBounds(x = rawPos.first + snapDx, y = rawPos.second + snapDy)
              } else {
                el
              }
            }
        )
      }
    _uiState.update { it.copy(design = updatedDoc, activeGuides = guides) }
  }

  fun setSnapGuides(guides: List<SnapGuide>) {
    _uiState.update { it.copy(activeGuides = guides) }
  }

  fun updateSingleElementLive(elementId: String, transform: (CanvasElement) -> CanvasElement) {
    val doc = _uiState.value.design ?: return
    val updatedDoc =
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id == elementId && !el.isLocked) transform(el) else el
            }
        )
      }
    _uiState.update { it.copy(design = updatedDoc) }
  }

  fun commitElementGesture() {
    val before = gestureSnapshotBeforeDrag
    gestureSnapshotBeforeDrag = null
    dragStartPositions = emptyMap()
    dragCumDx = 0f
    dragCumDy = 0f
    val current = _uiState.value.design
    _uiState.update { it.copy(activeGuides = emptyList()) }
    if (before != null && current != null && before != current) {
      pushUndoSnapshot(before)
      scheduleAutosave(current)
    }
  }

  fun cancelElementGesture() {
    val before = gestureSnapshotBeforeDrag
    gestureSnapshotBeforeDrag = null
    dragStartPositions = emptyMap()
    dragCumDx = 0f
    dragCumDy = 0f
    _uiState.update { state ->
      state.copy(
        design = before ?: state.design,
        activeGuides = emptyList(),
      )
    }
  }

  // --- Adobe Illustrator Pen Tool, Curvature Tool & Direct Selection Node Editing ---

  fun addPenOrCurvatureNode(artX: Float, artY: Float, isCurvature: Boolean) {
    _uiState.update { state ->
      val raw = state.draftPathNodes + DraftVectorNode(x = artX, y = artY, isSmooth = isCurvature)
      val nextNodes = if (isCurvature) recomputeDraftCurvatureHandles(raw, isClosed = false) else raw
      state.copy(
        draftPathNodes = nextNodes,
        selectedDraftNodeIndex = nextNodes.lastIndex,
      )
    }
  }

  fun updateLastPenHandles(handleOutDx: Float, handleOutDy: Float) {
    _uiState.update { state ->
      if (state.draftPathNodes.isEmpty()) return@update state
      val list = state.draftPathNodes.toMutableList()
      val lastIdx = list.lastIndex
      val last = list[lastIdx]
      list[lastIdx] =
        last.copy(
          handleInDx = -handleOutDx,
          handleInDy = -handleOutDy,
          handleOutDx = handleOutDx,
          handleOutDy = handleOutDy,
          isSmooth = true,
        )
      state.copy(draftPathNodes = list, selectedDraftNodeIndex = lastIdx)
    }
  }

  fun moveDraftNode(index: Int, artX: Float, artY: Float) {
    _uiState.update { state ->
      val list = state.draftPathNodes.toMutableList()
      if (index !in list.indices) return@update state
      list[index] = list[index].copy(x = artX, y = artY)
      val updated =
        if (state.activeToolMode == StudioToolMode.CURVATURE) {
          recomputeDraftCurvatureHandles(list, isClosed = false)
        } else {
          list
        }
      state.copy(draftPathNodes = updated, selectedDraftNodeIndex = index)
    }
  }

  fun toggleDraftNodeSmooth(index: Int) {
    _uiState.update { state ->
      val list = state.draftPathNodes.toMutableList()
      if (index !in list.indices) return@update state
      val cur = list[index]
      val nextSmooth = !cur.isSmooth
      list[index] =
        if (!nextSmooth) {
          cur.copy(isSmooth = false, handleInDx = 0f, handleInDy = 0f, handleOutDx = 0f, handleOutDy = 0f)
        } else {
          cur.copy(isSmooth = true)
        }
      val recomputed = recomputeDraftCurvatureHandles(list, isClosed = false)
      // Preserve explicit manual non-curvature handles on other smooth nodes when in PEN mode
      val finalNodes =
        if (state.activeToolMode == StudioToolMode.CURVATURE) recomputed
        else {
          list.mapIndexed { idx, n -> if (idx == index) recomputed[idx] else n }
        }
      state.copy(draftPathNodes = finalNodes, selectedDraftNodeIndex = index)
    }
  }

  fun undoLastDraftNode() {
    _uiState.update { state ->
      if (state.draftPathNodes.isEmpty()) return@update state
      val trimmed = state.draftPathNodes.dropLast(1)
      val next =
        if (state.activeToolMode == StudioToolMode.CURVATURE) recomputeDraftCurvatureHandles(trimmed, false)
        else trimmed
      state.copy(
        draftPathNodes = next,
        selectedDraftNodeIndex = next.lastIndex.takeIf { it >= 0 },
      )
    }
  }

  fun cancelDraftPath() {
    _uiState.update {
      it.copy(
        draftPathNodes = emptyList(),
        selectedDraftNodeIndex = null,
        activeToolMode = StudioToolMode.SELECT,
      )
    }
  }

  fun setDraftPathFillHex(hex: String?) {
    _uiState.update { it.copy(draftPathFillHex = hex) }
  }

  fun finishDraftPath(close: Boolean) {
    val state = _uiState.value
    val rawNodes = state.draftPathNodes
    if (rawNodes.size < 2) {
      _uiState.update { it.copy(draftPathNodes = emptyList(), selectedDraftNodeIndex = null) }
      return
    }
    val nodes =
      if (state.activeToolMode == StudioToolMode.CURVATURE) {
        recomputeDraftCurvatureHandles(rawNodes, isClosed = close && rawNodes.size >= 3)
      } else {
        rawNodes
      }

    // Compute snug bounding box around all anchor points & Bezier handles
    val allX = mutableListOf<Float>()
    val allY = mutableListOf<Float>()
    nodes.forEach { n ->
      allX.add(n.x)
      allY.add(n.y)
      allX.add(n.x + n.handleInDx * 0.5f)
      allY.add(n.y + n.handleInDy * 0.5f)
      allX.add(n.x + n.handleOutDx * 0.5f)
      allY.add(n.y + n.handleOutDy * 0.5f)
    }
    val pad = max(20f, state.brushStrokeWidthPx * 1.6f)
    val minX = allX.minOrNull()!! - pad
    val minY = allY.minOrNull()!! - pad
    val maxX = allX.maxOrNull()!! + pad
    val maxY = allY.maxOrNull()!! + pad
    val boxW = (maxX - minX).coerceAtLeast(48f)
    val boxH = (maxY - minY).coerceAtLeast(48f)

    val normNodes =
      nodes.map { n ->
        VectorAnchorNode(
          xFraction = (n.x - minX) / boxW,
          yFraction = (n.y - minY) / boxH,
          handleInDx = n.handleInDx / boxW,
          handleInDy = n.handleInDy / boxH,
          handleOutDx = n.handleOutDx / boxW,
          handleOutDy = n.handleOutDy / boxH,
          isSmooth = n.isSmooth,
        )
      }

    val isClosed = close && normNodes.size >= 3
    val fillHex = state.draftPathFillHex ?: if (isClosed) "#CBD5E1" else null
    val pathEl =
      VectorPathElement(
        id = newId(),
        name = if (state.activeToolMode == StudioToolMode.CURVATURE) "Curvature Path" else "Pen Path",
        x = minX,
        y = minY,
        width = boxW,
        height = boxH,
        nodes = normNodes,
        isClosed = isClosed,
        fillColorHex = fillHex,
        strokeColorHex = state.brushColorHex,
        strokeWidthDp = (state.brushStrokeWidthPx / 2f).coerceIn(1f, 20f),
      )

    commitMutation { doc -> doc.updateActivePage { p -> p.copy(elements = p.elements + pathEl) } }
    _uiState.update {
      it.copy(
        draftPathNodes = emptyList(),
        selectedDraftNodeIndex = null,
        selectedIds = setOf(pathEl.id),
        activeToolMode = StudioToolMode.SELECT,
      )
    }
  }

  private fun recomputeDraftCurvatureHandles(
    nodes: List<DraftVectorNode>,
    isClosed: Boolean,
    tension: Float = 0.22f,
  ): List<DraftVectorNode> {
    val n = nodes.size
    if (n < 2) return nodes
    return nodes.mapIndexed { idx, node ->
      if (!node.isSmooth) {
        node.copy(handleInDx = 0f, handleInDy = 0f, handleOutDx = 0f, handleOutDy = 0f)
      } else {
        val prev =
          when {
            idx > 0 -> nodes[idx - 1]
            isClosed -> nodes[n - 1]
            else -> node
          }
        val next =
          when {
            idx < n - 1 -> nodes[idx + 1]
            isClosed -> nodes[0]
            else -> node
          }
        val tx = (next.x - prev.x) * tension
        val ty = (next.y - prev.y) * tension
        node.copy(
          handleInDx = if (idx > 0 || isClosed) -tx else 0f,
          handleInDy = if (idx > 0 || isClosed) -ty else 0f,
          handleOutDx = if (idx < n - 1 || isClosed) tx else 0f,
          handleOutDy = if (idx < n - 1 || isClosed) ty else 0f,
        )
      }
    }
  }

  fun convertSelectedShapeToEditablePath() {
    val shape = _uiState.value.primarySelected as? ShapeElement ?: return
    if (shape.isLocked || shape.isFrame) return
    val nodes = shape.toVectorNodes()
    val isClosed = shape.shapeKind != ShapeKind.LINE
    val pathEl =
      VectorPathElement(
        id = shape.id,
        name = "${shape.name} Path",
        x = shape.x,
        y = shape.y,
        width = shape.width,
        height = shape.height,
        rotationDeg = shape.rotationDeg,
        opacity = shape.opacity,
        isLocked = shape.isLocked,
        isVisible = shape.isVisible,
        groupId = shape.groupId,
        comment = shape.comment,
        linkUrl = shape.linkUrl,
        altText = shape.altText,
        animationKind = shape.animationKind,
        animationDurationMs = shape.animationDurationMs,
        nodes = nodes,
        isClosed = isClosed,
        fillColorHex = if (isClosed) shape.fillColorHex else null,
        gradientHexEnd = shape.gradientHexEnd,
        gradientAngleDeg = shape.gradientAngleDeg,
        strokeColorHex = if (shape.shapeKind == ShapeKind.LINE) shape.fillColorHex else shape.strokeColorHex,
        strokeWidthDp = if (shape.shapeKind == ShapeKind.LINE) shape.strokeWidthDp.coerceAtLeast(4f) else shape.strokeWidthDp,
        strokeStyle = shape.strokeStyle,
        effect = shape.effect,
      )
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(elements = p.elements.map { el -> if (el.id == shape.id) pathEl else el })
      }
    }
    _uiState.update {
      it.copy(
        isDirectNodeEditing = true,
        activeToolMode = StudioToolMode.DIRECT_SELECT,
        selectedVectorNodeIndex = 0.takeIf { _ -> nodes.isNotEmpty() },
      )
    }
  }

  fun selectVectorNode(index: Int?) {
    _uiState.update { it.copy(selectedVectorNodeIndex = index) }
  }

  fun dragVectorNode(elementId: String, nodeIndex: Int, artX: Float, artY: Float) {
    updateSingleElementLive(elementId) { el ->
      val pathEl = el as? VectorPathElement ?: return@updateSingleElementLive el
      if (nodeIndex !in pathEl.nodes.indices) return@updateSingleElementLive el
      val fx = (artX - pathEl.x) / pathEl.width
      val fy = (artY - pathEl.y) / pathEl.height
      val updated = pathEl.nodes.toMutableList()
      val target = updated[nodeIndex]
      updated[nodeIndex] = target.copy(xFraction = fx, yFraction = fy)
      pathEl.copy(nodes = updated)
    }
  }

  fun dragVectorHandle(elementId: String, nodeIndex: Int, isOutHandle: Boolean, artX: Float, artY: Float) {
    updateSingleElementLive(elementId) { el ->
      val pathEl = el as? VectorPathElement ?: return@updateSingleElementLive el
      if (nodeIndex !in pathEl.nodes.indices) return@updateSingleElementLive el
      val node = pathEl.nodes[nodeIndex]
      val anchorX = pathEl.x + node.xFraction * pathEl.width
      val anchorY = pathEl.y + node.yFraction * pathEl.height
      val dxFrac = (artX - anchorX) / pathEl.width
      val dyFrac = (artY - anchorY) / pathEl.height
      val updated = pathEl.nodes.toMutableList()
      updated[nodeIndex] =
        if (isOutHandle) {
          if (node.isSmooth) {
            node.copy(handleOutDx = dxFrac, handleOutDy = dyFrac, handleInDx = -dxFrac, handleInDy = -dyFrac)
          } else {
            node.copy(handleOutDx = dxFrac, handleOutDy = dyFrac)
          }
        } else {
          if (node.isSmooth) {
            node.copy(handleInDx = dxFrac, handleInDy = dyFrac, handleOutDx = -dxFrac, handleOutDy = -dyFrac)
          } else {
            node.copy(handleInDx = dxFrac, handleInDy = dyFrac)
          }
        }
      pathEl.copy(nodes = updated)
    }
  }

  fun commitVectorNodeGesture(elementId: String) {
    // Re-normalize element bounding box if dragged nodes moved outside [0..1]
    val doc = _uiState.value.design
    val pathEl = doc?.activePage?.elements?.firstOrNull { it.id == elementId } as? VectorPathElement
    if (pathEl != null && pathEl.nodes.isNotEmpty()) {
      val absNodes =
        pathEl.nodes.map { n ->
          val ax = pathEl.x + n.xFraction * pathEl.width
          val ay = pathEl.y + n.yFraction * pathEl.height
          val inDx = n.handleInDx * pathEl.width
          val inDy = n.handleInDy * pathEl.height
          val outDx = n.handleOutDx * pathEl.width
          val outDy = n.handleOutDy * pathEl.height
          DraftVectorNode(ax, ay, inDx, inDy, outDx, outDy, n.isSmooth)
        }
      val minX = absNodes.minOf { it.x }
      val minY = absNodes.minOf { it.y }
      val maxX = absNodes.maxOf { it.x }
      val maxY = absNodes.maxOf { it.y }
      val newW = (maxX - minX).coerceAtLeast(24f)
      val newH = (maxY - minY).coerceAtLeast(24f)
      val renormalized =
        absNodes.map { d ->
          VectorAnchorNode(
            xFraction = (d.x - minX) / newW,
            yFraction = (d.y - minY) / newH,
            handleInDx = d.handleInDx / newW,
            handleInDy = d.handleInDy / newH,
            handleOutDx = d.handleOutDx / newW,
            handleOutDy = d.handleOutDy / newH,
            isSmooth = d.isSmooth,
          )
        }
      updateSingleElementLive(elementId) {
        (it as? VectorPathElement)?.copy(
          x = minX,
          y = minY,
          width = newW,
          height = newH,
          nodes = renormalized,
        ) ?: it
      }
    }
    commitElementGesture()
  }

  fun toggleSelectedVectorNodeSmooth() {
    val pathEl = _uiState.value.primarySelected as? VectorPathElement ?: return
    val idx = _uiState.value.selectedVectorNodeIndex ?: 0
    if (idx !in pathEl.nodes.indices) return
    val list = pathEl.nodes.toMutableList()
    val cur = list[idx]
    if (cur.isSmooth) {
      list[idx] = cur.copy(isSmooth = false, handleInDx = 0f, handleInDy = 0f, handleOutDx = 0f, handleOutDy = 0f)
      updateSelectedVectorPath { it.copy(nodes = list) }
    } else {
      list[idx] = cur.copy(isSmooth = true)
      val recomputed = recomputeCurvatureHandles(list, pathEl.isClosed)
      list[idx] = recomputed[idx]
      updateSelectedVectorPath { it.copy(nodes = list) }
    }
  }

  fun addMidpointToSelectedVectorPath() {
    val pathEl = _uiState.value.primarySelected as? VectorPathElement ?: return
    if (pathEl.nodes.size < 2) return
    val idx = (_uiState.value.selectedVectorNodeIndex ?: 0).coerceIn(0, pathEl.nodes.lastIndex)
    val nextIdx = (idx + 1) % pathEl.nodes.size
    val a = pathEl.nodes[idx]
    val b = pathEl.nodes[nextIdx]
    val mid = VectorAnchorNode(
      xFraction = (a.xFraction + b.xFraction) / 2f,
      yFraction = (a.yFraction + b.yFraction) / 2f,
      isSmooth = a.isSmooth || b.isSmooth,
    )
    val updated = pathEl.nodes.toMutableList().apply { add(idx + 1, mid) }
    val finalNodes = if (mid.isSmooth) recomputeCurvatureHandles(updated, pathEl.isClosed) else updated
    updateSelectedVectorPath { it.copy(nodes = finalNodes) }
    _uiState.update { it.copy(selectedVectorNodeIndex = idx + 1) }
  }

  fun deleteSelectedVectorNode() {
    val pathEl = _uiState.value.primarySelected as? VectorPathElement ?: return
    if (pathEl.nodes.size <= 2) return
    val idx = (_uiState.value.selectedVectorNodeIndex ?: pathEl.nodes.lastIndex).coerceIn(0, pathEl.nodes.lastIndex)
    val updated = pathEl.nodes.toMutableList().apply { removeAt(idx) }
    updateSelectedVectorPath { it.copy(nodes = updated) }
    _uiState.update { it.copy(selectedVectorNodeIndex = (idx - 1).coerceAtLeast(0)) }
  }

  fun toggleSelectedVectorPathClosed() {
    updateSelectedVectorPath {
      val nextClosed = !it.isClosed
      it.copy(
        isClosed = nextClosed,
        fillColorHex = if (nextClosed) it.fillColorHex ?: "#CBD5E1" else null,
      )
    }
  }

  fun exitDirectNodeEditing() {
    _uiState.update {
      it.copy(
        isDirectNodeEditing = false,
        selectedVectorNodeIndex = null,
        activeToolMode = StudioToolMode.SELECT,
      )
    }
  }

  fun updateSelectedVectorPath(transform: (VectorPathElement) -> VectorPathElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is VectorPathElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun updateSelectedGradient(
    startHex: String?,
    endHex: String?,
    angleDeg: Float?,
    stopsHex: List<String> = emptyList(),
    isRadial: Boolean = false,
  ) {
    val normalizedStops =
      if (stopsHex.size >= 2) stopsHex
      else if (startHex != null && endHex != null) listOf(startHex, endHex)
      else emptyList()
    val effectiveStart = normalizedStops.firstOrNull() ?: startHex
    val effectiveEnd = normalizedStops.lastOrNull() ?: endHex
    when (val sel = _uiState.value.primarySelected) {
      is ShapeElement ->
        updateSelectedShape {
          it.copy(
            fillColorHex = effectiveStart ?: it.fillColorHex,
            gradientHexEnd = effectiveEnd,
            gradientStopsHex = if (effectiveEnd == null) emptyList() else normalizedStops,
            gradientAngleDeg = angleDeg ?: it.gradientAngleDeg,
            isRadialGradient = isRadial,
          )
        }
      is VectorPathElement ->
        updateSelectedVectorPath {
          it.copy(
            isClosed = true,
            fillColorHex = effectiveStart ?: it.fillColorHex ?: "#4F46E5",
            gradientHexEnd = effectiveEnd,
            gradientStopsHex = if (effectiveEnd == null) emptyList() else normalizedStops,
            gradientAngleDeg = angleDeg ?: it.gradientAngleDeg,
            isRadialGradient = isRadial,
          )
        }
      is TextElement ->
        updateSelectedText {
          it.copy(
            colorHex = effectiveStart ?: it.colorHex,
            gradientHexEnd = effectiveEnd,
            gradientStopsHex = if (effectiveEnd == null) emptyList() else normalizedStops,
            gradientAngleDeg = angleDeg ?: it.gradientAngleDeg,
            isRadialGradient = isRadial,
          )
        }
      is VectorIconElement ->
        updateSelectedVectorIcon {
          it.copy(
            fillColorHex = effectiveStart ?: it.fillColorHex,
            gradientHexEnd = effectiveEnd,
            gradientStopsHex = if (effectiveEnd == null) emptyList() else normalizedStops,
            gradientAngleDeg = angleDeg ?: it.gradientAngleDeg,
            isRadialGradient = isRadial,
          )
        }
      else -> Unit
    }
  }

  fun updateSelectedVectorIcon(transform: (VectorIconElement) -> VectorIconElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is VectorIconElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun updateSelectedText(transform: (TextElement) -> TextElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is TextElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun updateSelectedShape(transform: (ShapeElement) -> ShapeElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is ShapeElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun updateSelectedImage(transform: (ImageElement) -> ImageElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is ImageElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun removeBackgroundFromSelected(context: Context) {
    val primary = _uiState.value.primarySelected ?: return
    if (_uiState.value.isRemovingBackground) return
    if (primary.isLocked) {
      _uiState.update { it.copy(messageBanner = "Unlock the element first to remove background") }
      return
    }

    val targetId = primary.id
    val sourcePath =
      when (primary) {
        is ImageElement -> primary.originalFilePath ?: primary.localFilePath
        is ShapeElement ->
          if (primary.isFrame && !primary.frameImagePath.isNullOrBlank()) {
            primary.frameOriginalImagePath ?: primary.frameImagePath
          } else null
        else -> null
      }

    if (sourcePath.isNullOrBlank()) {
      _uiState.update { it.copy(messageBanner = "Select an image to remove its background") }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isRemovingBackground = true, messageBanner = null) }
      BackgroundRemovalEngine.removeBackground(context, sourcePath)
        .onSuccess { result ->
          commitMutation { doc ->
            doc.updateActivePage { p ->
              p.copy(
                elements =
                  p.elements.map { el ->
                    when {
                      el.id == targetId && el is ImageElement ->
                        el.copy(
                          localFilePath = result.cutoutFilePath,
                          originalFilePath = el.originalFilePath ?: el.localFilePath,
                        )
                      el.id == targetId && el is ShapeElement && el.isFrame ->
                        el.copy(
                          frameImagePath = result.cutoutFilePath,
                          frameOriginalImagePath = el.frameOriginalImagePath ?: el.frameImagePath,
                        )
                      else -> el
                    }
                  }
              )
            }
          }
          _uiState.update {
            it.copy(
              isRemovingBackground = false,
              messageBanner = "Background removed (${result.methodUsed})",
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isRemovingBackground = false,
              messageBanner = err.localizedMessage ?: "Failed to remove background",
            )
          }
        }
    }
  }

  fun restoreOriginalBackground() {
    val primary = _uiState.value.primarySelected ?: return
    when (primary) {
      is ImageElement -> {
        val orig = primary.originalFilePath ?: return
        updateSelectedImage {
          it.copy(
            localFilePath = orig,
            originalFilePath = null,
            unenhancedFilePath = null,
            enhancedScale = 1,
          )
        }
        _uiState.update { it.copy(messageBanner = "Restored original image") }
      }
      is ShapeElement -> {
        val orig = primary.frameOriginalImagePath ?: return
        updateSelectedShape {
          it.copy(
            frameImagePath = orig,
            frameOriginalImagePath = null,
            frameUnenhancedImagePath = null,
            frameEnhancedScale = 1,
          )
        }
        _uiState.update { it.copy(messageBanner = "Restored original frame photo") }
      }
      else -> Unit
    }
  }

  fun enhanceSelectedImage(
    context: Context,
    scaleFactor: Int,
    preset: EnhancePreset = EnhancePreset.BALANCED,
  ) {
    val primary = _uiState.value.primarySelected ?: return
    if (_uiState.value.isEnhancingImage) return
    if (primary.isLocked) {
      _uiState.update { it.copy(messageBanner = "Unlock the element first to enhance image") }
      return
    }

    val clampedScale = scaleFactor.coerceIn(1, 4)
    val targetId = primary.id
    val sourcePath =
      when (primary) {
        is ImageElement -> primary.unenhancedFilePath ?: primary.localFilePath
        is ShapeElement ->
          if (primary.isFrame && !primary.frameImagePath.isNullOrBlank()) {
            primary.frameUnenhancedImagePath ?: primary.frameImagePath
          } else null
        else -> null
      }

    if (sourcePath.isNullOrBlank()) {
      _uiState.update { it.copy(messageBanner = "Select an image to enhance") }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isEnhancingImage = true, messageBanner = null) }
      ImageEnhancerEngine.enhanceImage(context, sourcePath, clampedScale, preset)
        .onSuccess { res ->
          commitMutation { doc ->
            doc.updateActivePage { p ->
              p.copy(
                elements =
                  p.elements.map { el ->
                    when {
                      el.id == targetId && el is ImageElement ->
                        el.copy(
                          localFilePath = res.enhancedFilePath,
                          unenhancedFilePath = el.unenhancedFilePath ?: el.localFilePath,
                          enhancedScale = res.appliedScale,
                        )
                      el.id == targetId && el is ShapeElement && el.isFrame ->
                        el.copy(
                          frameImagePath = res.enhancedFilePath,
                          frameUnenhancedImagePath = el.frameUnenhancedImagePath ?: el.frameImagePath,
                          frameEnhancedScale = res.appliedScale,
                        )
                      else -> el
                    }
                  }
              )
            }
          }
          _uiState.update {
            it.copy(
              isEnhancingImage = false,
              messageBanner =
                "Enhanced ${res.appliedScale}× (${res.inputWidth}×${res.inputHeight} → ${res.outputWidth}×${res.outputHeight})",
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isEnhancingImage = false,
              messageBanner = err.localizedMessage ?: "Failed to enhance image",
            )
          }
        }
    }
  }

  fun restorePreEnhanceImage() {
    val primary = _uiState.value.primarySelected ?: return
    when (primary) {
      is ImageElement -> {
        val prev = primary.unenhancedFilePath ?: return
        updateSelectedImage {
          it.copy(localFilePath = prev, unenhancedFilePath = null, enhancedScale = 1)
        }
        _uiState.update { it.copy(messageBanner = "Reverted image enhancement") }
      }
      is ShapeElement -> {
        val prev = primary.frameUnenhancedImagePath ?: return
        updateSelectedShape {
          it.copy(frameImagePath = prev, frameUnenhancedImagePath = null, frameEnhancedScale = 1)
        }
        _uiState.update { it.copy(messageBanner = "Reverted frame enhancement") }
      }
      else -> Unit
    }
  }

  fun aiEditSelectedImage(
    context: Context,
    instruction: String,
    preset: AdCreativePreset? = AdCreativePreset.PRODUCT_HERO,
  ) {
    val primary = _uiState.value.primarySelected ?: return
    if (_uiState.value.isAiImageBusy) return
    if (primary.isLocked) {
      _uiState.update { it.copy(messageBanner = "Unlock the element first to AI-edit image") }
      return
    }
    val targetId = primary.id
    val sourcePath =
      when (primary) {
        is ImageElement -> primary.localFilePath
        is ShapeElement ->
          if (primary.isFrame && !primary.frameImagePath.isNullOrBlank()) {
            primary.frameImagePath
          } else null
        else -> null
      }
    if (sourcePath.isNullOrBlank()) {
      _uiState.update { it.copy(messageBanner = "Select an image to edit with AI") }
      return
    }

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isAiImageBusy = true,
          aiImageStatusMessage = "Preparing AI image edit (Free Fast AI)…",
          aiImageError = null,
          messageBanner = null,
        )
      }
      NanoBananaImageStudio.editImage(
        context = context,
        sourceImagePath = sourcePath,
        instruction = instruction,
        preset = preset,
        engine = com.example.ai.ImageStudioEngine.FREE_FAST_CLOUD,
        onStatusUpdate = { status ->
          _uiState.update { it.copy(aiImageStatusMessage = status) }
        },
      )
        .onSuccess { res ->
          loadAiStudioImagesDirectory(context)
          commitMutation { doc ->
            doc.updateActivePage { p ->
              p.copy(
                elements =
                  p.elements.map { el ->
                    when {
                      el.id == targetId && el is ImageElement ->
                        el.copy(
                          localFilePath = res.filePath,
                          preAiEditFilePath = el.preAiEditFilePath ?: el.localFilePath,
                        )
                      el.id == targetId && el is ShapeElement && el.isFrame ->
                        el.copy(
                          frameImagePath = res.filePath,
                          framePreAiEditImagePath = el.framePreAiEditImagePath ?: el.frameImagePath,
                        )
                      else -> el
                    }
                  }
              )
            }
          }
          _uiState.update {
            it.copy(
              isAiImageBusy = false,
              aiImageStatusMessage = null,
              aiImageError = null,
              messageBanner = "Applied AI Edit (${res.width}×${res.height})",
            )
          }
        }
        .onFailure { err ->
          val msg = err.localizedMessage ?: "AI image editing failed."
          _uiState.update {
            it.copy(
              isAiImageBusy = false,
              aiImageStatusMessage = null,
              aiImageError = msg,
              messageBanner = msg,
            )
          }
        }
    }
  }

  fun restorePreAiEditImage() {
    val primary = _uiState.value.primarySelected ?: return
    when (primary) {
      is ImageElement -> {
        val prev = primary.preAiEditFilePath ?: return
        updateSelectedImage {
          it.copy(localFilePath = prev, preAiEditFilePath = null)
        }
        _uiState.update { it.copy(messageBanner = "Restored photo before AI Edit") }
      }
      is ShapeElement -> {
        val prev = primary.framePreAiEditImagePath ?: return
        updateSelectedShape {
          it.copy(frameImagePath = prev, framePreAiEditImagePath = null)
        }
        _uiState.update { it.copy(messageBanner = "Restored frame photo before AI Edit") }
      }
      else -> Unit
    }
  }

  fun updateSelectedDraw(transform: (DrawStrokeElement) -> DrawStrokeElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is DrawStrokeElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun updateSelectedTable(transform: (TableElement) -> TableElement) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && el is TableElement && !el.isLocked) transform(el) else el
            }
        )
      }
    }
  }

  fun updateSelectedMetadata(
    comment: String? = null,
    linkUrl: String? = null,
    altText: String? = null,
    animationKind: ElementAnimation? = null,
    animationDurationMs: Int? = null,
  ) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids) {
                el.withMetadata(
                  comment = comment ?: el.comment,
                  linkUrl = linkUrl ?: el.linkUrl,
                  altText = altText ?: el.altText,
                  animationKind = animationKind ?: el.animationKind,
                  animationDurationMs = animationDurationMs ?: el.animationDurationMs,
                )
              } else el
            }
        )
      }
    }
  }

  fun convertSelectedShapeToFrame() {
    updateSelectedShape { shape ->
      shape.copy(isFrame = !shape.isFrame)
    }
    _uiState.update { it.copy(messageBanner = "Updated shape frame mode") }
  }

  fun createComponentFromSelected() {
    val sel = _uiState.value.selectedElements
    if (sel.isEmpty()) return
    val compGroupId = newId()
    val clonedIds = mutableSetOf<String>()
    commitMutation { doc ->
      doc.updateActivePage { p ->
        val copies =
          sel.map { el ->
            el.duplicateWithOffset(48f).withGroupId(compGroupId).also { clonedIds.add(it.id) }
          }
        p.copy(elements = p.elements + copies)
      }
    }
    if (clonedIds.isNotEmpty()) {
      _uiState.update {
        it.copy(
          selectedIds = clonedIds,
          messageBanner = "Created reusable component group",
        )
      }
    }
  }

  fun updateSelectedOpacity(opacity: Float) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && !el.isLocked) el.withOpacity(opacity) else el
            }
        )
      }
    }
  }

  fun updateSelectedBlendMode(blendMode: ElementBlendMode) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && !el.isLocked) el.withBlendMode(blendMode) else el
            }
        )
      }
    }
  }

  fun updateElementPosition(
    elementId: String,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
    opacity: Float,
  ) {
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id == elementId && !el.isLocked) {
                el.withBounds(x = x, y = y, width = width, height = height, rotationDeg = rotationDeg)
                  .withOpacity(opacity)
              } else {
                el
              }
            }
        )
      }
    }
  }

  fun nudgeSelected(dx: Float, dy: Float) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && !el.isLocked) el.withBounds(x = el.x + dx, y = el.y + dy) else el
            }
        )
      }
    }
  }

  fun alignSelected(action: AlignmentAction) {
    val doc = _uiState.value.design ?: return
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { d ->
      d.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id !in ids || el.isLocked) el
              else {
                when (action) {
                  AlignmentAction.LEFT -> el.withBounds(x = 0f)
                  AlignmentAction.CENTER_H -> el.withBounds(x = (doc.widthPx - el.width) / 2f)
                  AlignmentAction.RIGHT -> el.withBounds(x = doc.widthPx - el.width)
                  AlignmentAction.TOP -> el.withBounds(y = 0f)
                  AlignmentAction.MIDDLE_V -> el.withBounds(y = (doc.heightPx - el.height) / 2f)
                  AlignmentAction.BOTTOM -> el.withBounds(y = doc.heightPx - el.height)
                }
              }
            }
        )
      }
    }
  }

  fun flipSelectedInPlace(horizontal: Boolean, vertical: Boolean) {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids && !el.isLocked) {
                el.withFlip(
                  flipX = if (horizontal) !el.flipX else el.flipX,
                  flipY = if (vertical) !el.flipY else el.flipY,
                )
              } else el
            }
        )
      }
    }
  }

  fun reflectSelected(
    direction: ReflectDirection,
    opacityMultiplier: Float = 0.65f,
    gapPx: Float = 8f,
  ) {
    val sel = _uiState.value.selectedElements.filter { !it.isLocked }
    if (sel.isEmpty()) return
    val unionMinX = sel.minOf { it.x }
    val unionMinY = sel.minOf { it.y }
    val unionMaxX = sel.maxOf { it.x + it.width }
    val unionMaxY = sel.maxOf { it.y + it.height }
    val newIds = mutableSetOf<String>()

    commitMutation { doc ->
      doc.updateActivePage { p ->
        val reflected =
          sel.map { el ->
            val copy = el.duplicateWithOffset(0f)
            newIds.add(copy.id)
            val nextX =
              when (direction) {
                ReflectDirection.LEFT -> 2f * unionMinX - gapPx - el.x - el.width
                ReflectDirection.RIGHT -> 2f * unionMaxX + gapPx - el.x - el.width
                ReflectDirection.UP, ReflectDirection.DOWN -> el.x
              }
            val nextY =
              when (direction) {
                ReflectDirection.UP -> 2f * unionMinY - gapPx - el.y - el.height
                ReflectDirection.DOWN -> 2f * unionMaxY + gapPx - el.y - el.height
                ReflectDirection.LEFT, ReflectDirection.RIGHT -> el.y
              }
            val nextFlipX =
              if (direction == ReflectDirection.LEFT || direction == ReflectDirection.RIGHT) !el.flipX
              else el.flipX
            val nextFlipY =
              if (direction == ReflectDirection.UP || direction == ReflectDirection.DOWN) !el.flipY
              else el.flipY
            val nextRot =
              if (el.rotationDeg != 0f) ((-el.rotationDeg % 360f) + 360f) % 360f else 0f
            copy
              .withBounds(x = nextX, y = nextY, rotationDeg = nextRot)
              .withFlip(flipX = nextFlipX, flipY = nextFlipY)
              .withOpacity((el.opacity * opacityMultiplier).coerceIn(0.05f, 1f))
          }
        p.copy(elements = p.elements + reflected)
      }
    }

    if (newIds.isNotEmpty()) {
      _uiState.update {
        it.copy(
          selectedIds = newIds,
          messageBanner = "Reflected ${direction.label}",
        )
      }
    }
  }

  fun applyPathfinder(op: PathfinderOp) {
    val doc = _uiState.value.design ?: return
    val sel = _uiState.value.selectedElements.filter {
      !it.isLocked && VectorPathfinderEngine.supportsElement(it)
    }
    if (sel.size < 2) {
      _uiState.update {
        it.copy(messageBanner = "Select 2 or more shapes or vector paths for Pathfinder")
      }
      return
    }
    val combined = VectorPathfinderEngine.combine(sel, op)
    if (combined == null) {
      _uiState.update {
        it.copy(messageBanner = "Selected shapes do not intersect for ${op.label}")
      }
      return
    }

    val selIds = sel.map { it.id }.toSet()
    val firstIdx = doc.activePage.elements.indexOfFirst { it.id in selIds }.coerceAtLeast(0)
    commitMutation { d ->
      d.updateActivePage { p ->
        val remaining = p.elements.filterNot { it.id in selIds }.toMutableList()
        val insertAt = firstIdx.coerceIn(0, remaining.size)
        remaining.add(insertAt, combined)
        p.copy(elements = remaining)
      }
    }
    _uiState.update {
      it.copy(
        selectedIds = setOf(combined.id),
        activeContextSheet = null,
        isDirectNodeEditing = false,
        selectedVectorNodeIndex = null,
        messageBanner = "Applied Pathfinder: ${op.label}",
      )
    }
  }

  fun copySelected() {
    val selected = _uiState.value.selectedElements
    if (selected.isEmpty()) return
    clipboardElements = selected
    _uiState.update { it.copy(canPaste = true, messageBanner = "Copied ${selected.size} item(s)") }
  }

  fun pasteClipboard() {
    if (clipboardElements.isEmpty()) return
    val newIds = mutableSetOf<String>()
    commitMutation { doc ->
      doc.updateActivePage { p ->
        val copies = clipboardElements.map { it.duplicateWithOffset(42f).also { c -> newIds.add(c.id) } }
        p.copy(elements = p.elements + copies)
      }
    }
    if (newIds.isNotEmpty()) {
      _uiState.update { it.copy(selectedIds = newIds) }
    }
  }

  fun groupSelected() {
    val ids = _uiState.value.selectedIds
    if (ids.size < 2) return
    val newGroupId = newId()
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements = p.elements.map { el -> if (el.id in ids) el.withGroupId(newGroupId) else el }
        )
      }
    }
    _uiState.update { it.copy(multiSelectMode = false) }
  }

  fun ungroupSelected() {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements = p.elements.map { el -> if (el.id in ids) el.withGroupId(null) else el }
        )
      }
    }
  }

  fun duplicateSelected() {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    val newIds = mutableSetOf<String>()
    commitMutation { doc ->
      doc.updateActivePage { p ->
        val copies =
          p.elements
            .filter { it.id in ids }
            .map { el -> el.duplicateWithOffset(42f).also { newIds.add(it.id) } }
        p.copy(elements = p.elements + copies)
      }
    }
    if (newIds.isNotEmpty()) {
      _uiState.update { it.copy(selectedIds = newIds) }
    }
  }

  fun deleteSelected() {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(elements = p.elements.filterNot { it.id in ids && !it.isLocked })
      }
    }
    _uiState.update { it.copy(selectedIds = emptySet(), activeContextSheet = null) }
  }

  fun toggleLockSelected() {
    val ids = _uiState.value.selectedIds
    if (ids.isEmpty()) return
    var lockedNow = false
    commitMutation { doc ->
      doc.updateActivePage { p ->
        val anyUnlocked = p.elements.any { it.id in ids && !it.isLocked }
        lockedNow = anyUnlocked
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id in ids) el.withLock(anyUnlocked) else el
            }
        )
      }
    }
    if (lockedNow) {
      _uiState.update { state ->
        state.copy(
          activeContextSheet =
            if (state.activeContextSheet == ContextSheet.LAYERS) ContextSheet.LAYERS else null,
          isDirectNodeEditing = false,
        )
      }
    }
  }

  fun toggleElementLock(elementId: String) {
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id == elementId) el.withLock(!el.isLocked) else el
            }
        )
      }
    }
  }

  fun toggleElementVisibility(elementId: String) {
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              if (el.id == elementId) el.withVisibility(!el.isVisible) else el
            }
        )
      }
    }
  }

  fun moveLayer(elementId: String, delta: Int) {
    commitMutation { doc ->
      doc.updateActivePage { p ->
        val list = p.elements.toMutableList()
        val index = list.indexOfFirst { it.id == elementId }
        if (index == -1) return@updateActivePage p
        val targetIndex = (index + delta).coerceIn(0, list.lastIndex)
        if (targetIndex == index) return@updateActivePage p
        val item = list.removeAt(index)
        list.add(targetIndex, item)
        p.copy(elements = list)
      }
    }
  }

  fun bringSelectedForward() {
    val id = _uiState.value.primarySelected?.id ?: return
    moveLayer(id, +1)
  }

  fun sendSelectedBackward() {
    val id = _uiState.value.primarySelected?.id ?: return
    moveLayer(id, -1)
  }

  fun bringSelectedToFront() {
    val id = _uiState.value.primarySelected?.id ?: return
    val size = _uiState.value.design?.activePage?.elements?.size ?: return
    moveLayer(id, size)
  }

  fun sendSelectedToBack() {
    val id = _uiState.value.primarySelected?.id ?: return
    val size = _uiState.value.design?.activePage?.elements?.size ?: return
    moveLayer(id, -size)
  }

  fun undo() {
    val current = _uiState.value.design ?: return
    val previous = undoStack.removeLastOrNull() ?: return
    redoStack.addLast(current)
    _uiState.update {
      it.copy(
        design = previous,
        selectedIds =
          it.selectedIds.filter { id -> previous.activePage.elements.any { el -> el.id == id } }.toSet(),
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
        versionCount = undoStack.size,
      )
    }
    scheduleAutosave(previous)
  }

  fun redo() {
    val current = _uiState.value.design ?: return
    val next = redoStack.removeLastOrNull() ?: return
    undoStack.addLast(current)
    _uiState.update {
      it.copy(
        design = next,
        selectedIds =
          it.selectedIds.filter { id -> next.activePage.elements.any { el -> el.id == id } }.toSet(),
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
        versionCount = undoStack.size,
      )
    }
    scheduleAutosave(next)
  }

  fun getVersionSnapshots(): List<VersionSnapshotItem> {
    return undoStack.mapIndexed { idx, doc ->
      VersionSnapshotItem(
        index = idx,
        label = if (idx == 0) "Initial saved state" else "Edit revision #$idx",
        elementCount = doc.elementCount,
      )
    }.asReversed()
  }

  fun restoreVersionSnapshot(index: Int) {
    val docToRestore = undoStack.getOrNull(index) ?: return
    commitMutation { docToRestore.copy(updatedAtMillis = System.currentTimeMillis()) }
    _uiState.update { it.copy(messageBanner = "Restored revision #$index") }
  }

  fun saveNow() {
    val doc = _uiState.value.design ?: return
    autosaveJob?.cancel()
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true, saveStatusLabel = "Saving…") }
      repository
        .updateDesign(doc)
        .onSuccess {
          _uiState.update {
            it.copy(
              isSaving = false,
              saveStatusLabel = "All changes saved",
              messageBanner = "All changes saved locally",
            )
          }
        }
        .onFailure {
          _uiState.update { it.copy(isSaving = false, saveStatusLabel = "Save failed") }
        }
    }
  }

  fun makeCopyAndSwitch(onSwitched: (String) -> Unit) {
    val doc = _uiState.value.design ?: return
    viewModelScope.launch {
      repository
        .duplicateDesign(doc)
        .onSuccess { newId ->
          _uiState.update { it.copy(messageBanner = "Created copy in Projects") }
          onSwitched(newId)
        }
        .onFailure { err ->
          _uiState.update { it.copy(messageBanner = err.localizedMessage ?: "Failed to duplicate") }
        }
    }
  }

  fun createNewBlankDesign(onCreated: (String) -> Unit) {
    val cur = _uiState.value.design
    val newDoc =
      DesignDocument(
        id = newId(),
        title = "Untitled design",
        presetName = cur?.presetName ?: "Instagram Post",
        widthPx = cur?.widthPx ?: 1080,
        heightPx = cur?.heightPx ?: 1080,
      )
    viewModelScope.launch {
      repository.createDesign(newDoc).onSuccess { id -> onCreated(id) }
    }
  }

  fun toggleStarred() {
    commitMutation { doc -> doc.copy(isStarred = !doc.isStarred) }
  }

  fun toggleAvailableOffline() {
    commitMutation { doc -> doc.copy(isAvailableOffline = !doc.isAvailableOffline) }
  }

  fun moveToFolder(folder: String) {
    commitMutation { doc -> doc.copy(folderName = folder) }
    _uiState.update { it.copy(messageBanner = "Moved to $folder") }
  }

  fun updateAccessLevel(level: String) {
    commitMutation { doc -> doc.copy(accessLevel = level) }
  }

  fun addCollaborator(emailOrName: String) {
    val clean = emailOrName.trim()
    if (clean.isEmpty()) return
    commitMutation { doc ->
      if (clean in doc.collaborators) doc
      else doc.copy(collaborators = doc.collaborators + clean)
    }
  }

  fun findAndReplaceText(find: String, replace: String): Int {
    if (find.isEmpty()) return 0
    var replacedCount = 0
    commitMutation { doc ->
      doc.updateActivePage { p ->
        p.copy(
          elements =
            p.elements.map { el ->
              when {
                el is TextElement && el.text.contains(find, ignoreCase = true) -> {
                  replacedCount++
                  el.copy(text = el.text.replace(find, replace, ignoreCase = true))
                }
                el is ShapeElement && el.labelText.contains(find, ignoreCase = true) -> {
                  replacedCount++
                  el.copy(labelText = el.labelText.replace(find, replace, ignoreCase = true))
                }
                else -> el
              }
            }
        )
      }
    }
    _uiState.update {
      it.copy(
        messageBanner =
          if (replacedCount > 0) "Replaced $replacedCount item(s)"
          else "No matching text found"
      )
    }
    return replacedCount
  }

  fun moveToTrash(onDeleted: () -> Unit) {
    val id = _uiState.value.design?.id ?: return
    viewModelScope.launch {
      repository.deleteDesign(id).onSuccess { onDeleted() }
    }
  }

  fun exportWithOptions(
    context: Context,
    format: ExportFormat,
    scaleMultiplier: Float,
    qualityOption: ExportQualityOption,
    transparentBackground: Boolean,
    saveSettings: Boolean,
    onCompleted: ((ExportResult) -> Unit)? = null,
  ) {
    val doc = _uiState.value.design ?: return
    if (_uiState.value.isExporting) return
    viewModelScope.launch {
      if (saveSettings) {
        _uiState.update {
          it.copy(
            savedExportFormat = format,
            savedExportScale = scaleMultiplier,
            savedExportQuality = qualityOption,
            savedTransparentBg = transparentBackground,
          )
        }
      }
      _uiState.update { it.copy(isExporting = true, messageBanner = null) }
      ArtboardExportEngine.exportDesign(
        context = context,
        design = doc,
        format = format,
        scaleMultiplier = scaleMultiplier,
        qualityOption = qualityOption,
        transparentBackground = transparentBackground,
      )
        .onSuccess { res ->
          val updatedDoc = doc.copy(exportCount = doc.exportCount + 1)
          _uiState.update {
            it.copy(
              design = updatedDoc,
              isExporting = false,
              latestExport = res,
              messageBanner = "Saved ${format.title} (${res.fileName}) to Gallery / Downloads",
            )
          }
          scheduleAutosave(updatedDoc)
          onCompleted?.invoke(res)
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isExporting = false,
              messageBanner = err.localizedMessage ?: "Export failed.",
            )
          }
        }
    }
  }

  fun quickDownloadPngToGallery(context: Context) {
    exportWithOptions(
      context = context,
      format = ExportFormat.PNG,
      scaleMultiplier = 1f,
      qualityOption = ExportQualityOption.HIGH,
      transparentBackground = false,
      saveSettings = false,
    )
  }

  fun clearMessageBanner() {
    _uiState.update { it.copy(messageBanner = null) }
  }

  fun clearLatestExport() {
    _uiState.update { it.copy(latestExport = null) }
  }

  private fun commitMutation(transform: (DesignDocument) -> DesignDocument) {
    val current = _uiState.value.design ?: return
    val updated = transform(current)
    if (updated == current) return
    pushUndoSnapshot(current)
    _uiState.update { it.copy(design = updated) }
    scheduleAutosave(updated)
  }

  private fun pushUndoSnapshot(snapshot: DesignDocument) {
    if (undoStack.size >= MAX_HISTORY) {
      undoStack.removeFirst()
    }
    undoStack.addLast(snapshot)
    redoStack.clear()
    _uiState.update {
      it.copy(
        canUndo = undoStack.isNotEmpty(),
        canRedo = redoStack.isNotEmpty(),
        versionCount = undoStack.size,
      )
    }
  }

  private fun scheduleAutosave(document: DesignDocument) {
    autosaveJob?.cancel()
    _uiState.update { it.copy(isSaving = true, saveStatusLabel = "Saving…") }
    autosaveJob =
      viewModelScope.launch {
        delay(AUTOSAVE_DEBOUNCE_MS)
        repository
          .updateDesign(document)
          .onSuccess {
            _uiState.update { it.copy(isSaving = false, saveStatusLabel = "All changes saved") }
          }
          .onFailure {
            _uiState.update { it.copy(isSaving = false, saveStatusLabel = "Save failed") }
          }
      }
  }

  companion object {
    private const val MAX_HISTORY = 50
    private const val AUTOSAVE_DEBOUNCE_MS = 1000L

    fun provideFactory(
      repository: DesignRepository,
      designId: String,
    ): ViewModelProvider.Factory = viewModelFactory {
      initializer { EditorViewModel(repository, designId) }
    }
  }
}
