package com.example.ui.home

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AdCreativePreset
import com.example.ai.ImageAspectOption
import com.example.ai.ImageGenUiState
import com.example.ai.NanoBananaImageStudio
import com.example.data.catalog.TemplatesCatalog
import com.example.data.repository.DesignRepository
import com.example.image.PhotoEditEngine
import com.example.model.CanvasElement
import com.example.model.CanvasTextAlign
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.DesignPreset
import com.example.model.ElementEffect
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StarterTemplate
import com.example.model.TextElement
import com.example.model.newId
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface DesignsListUiState {
  data object Loading : DesignsListUiState

  data class Success(val designs: List<DesignDocument>) : DesignsListUiState

  data class Error(val message: String) : DesignsListUiState
}

class HomeViewModel(
  private val repository: DesignRepository,
) : ViewModel() {

  val designsState: StateFlow<DesignsListUiState> =
    repository
      .observeDesigns()
      .map<List<DesignDocument>, DesignsListUiState> { DesignsListUiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Error observing designs", error)
        emit(DesignsListUiState.Error(error.localizedMessage ?: "Failed to load designs"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DesignsListUiState.Loading,
      )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _actionError = MutableStateFlow<String?>(null)
  val actionError: StateFlow<String?> = _actionError.asStateFlow()

  private val _isCreating = MutableStateFlow(false)
  val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()

  private val _aiImageState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
  val aiImageState: StateFlow<ImageGenUiState> = _aiImageState.asStateFlow()

  private val _aiStudioImages = MutableStateFlow<List<String>>(emptyList())
  val aiStudioImages: StateFlow<List<String>> = _aiStudioImages.asStateFlow()

  private val _recentPhotos = MutableStateFlow<List<String>>(emptyList())
  val recentPhotos: StateFlow<List<String>> = _recentPhotos.asStateFlow()

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun clearError() {
    _actionError.value = null
  }

  fun resetAiImageState() {
    _aiImageState.value = ImageGenUiState.Idle
  }

  fun loadAiStudioImages(context: Context) {
    viewModelScope.launch(Dispatchers.IO) {
      _aiStudioImages.value = NanoBananaImageStudio.listStudioImages(context)
    }
  }

  fun loadRecentPhotos(context: Context) {
    val appCtx = context.applicationContext
    viewModelScope.launch(Dispatchers.IO) {
      _recentPhotos.value = PhotoEditEngine.listRecentPhotos(appCtx)
    }
  }

  fun generateAdCreativeImage(
    context: Context,
    prompt: String,
    preset: AdCreativePreset,
    aspectOption: ImageAspectOption,
    leaveCopySafeSpace: Boolean,
    engine: com.example.ai.ImageStudioEngine = com.example.ai.ImageStudioEngine.FREE_FAST_CLOUD,
  ) {
    if (_aiImageState.value is ImageGenUiState.Loading) return
    viewModelScope.launch {
      _aiImageState.value =
        ImageGenUiState.Loading("Preparing ${aspectOption.label} visual (${engine.label})…")
      NanoBananaImageStudio.createImage(
        context = context,
        prompt = prompt,
        preset = preset,
        aspectOption = aspectOption,
        leaveCopySafeSpace = leaveCopySafeSpace,
        engine = engine,
        onStatusUpdate = { status ->
          _aiImageState.value = ImageGenUiState.Loading(status)
        },
      )
        .onSuccess { result ->
          loadAiStudioImages(context)
          _aiImageState.value = ImageGenUiState.Success(result)
        }
        .onFailure { err ->
          _aiImageState.value =
            ImageGenUiState.Error(err.localizedMessage ?: "Failed to generate image.")
        }
    }
  }

  fun editPhotoWithAi(
    context: Context,
    sourceImagePath: String,
    instruction: String,
    preset: AdCreativePreset?,
    engine: com.example.ai.ImageStudioEngine = com.example.ai.ImageStudioEngine.FREE_FAST_CLOUD,
  ) {
    if (_aiImageState.value is ImageGenUiState.Loading) return
    viewModelScope.launch {
      _aiImageState.value =
        ImageGenUiState.Loading("Preparing AI edit (${engine.label})…")
      NanoBananaImageStudio.editImage(
        context = context,
        sourceImagePath = sourceImagePath,
        instruction = instruction,
        preset = preset,
        engine = engine,
        onStatusUpdate = { status ->
          _aiImageState.value = ImageGenUiState.Loading(status)
        },
      )
        .onSuccess { result ->
          loadAiStudioImages(context)
          _aiImageState.value = ImageGenUiState.Success(result)
        }
        .onFailure { err ->
          _aiImageState.value =
            ImageGenUiState.Error(err.localizedMessage ?: "Failed to edit image.")
        }
    }
  }

  fun recentPhotos(context: Context): List<String> = PhotoEditEngine.listRecentPhotos(context)

  fun importPhotoForEditor(context: Context, uri: Uri, onReady: (String) -> Unit) {
    if (_isCreating.value) return
    viewModelScope.launch {
      _isCreating.value = true
      val imported = withContext(Dispatchers.IO) { PhotoEditEngine.importUriToAppFile(context, uri) }
      _isCreating.value = false
      if (imported != null) {
        onReady(imported)
      } else {
        _actionError.value = "Could not load selected photo."
      }
    }
  }

  fun importDocumentUri(context: Context, uri: Uri, onCreated: (String) -> Unit) {
    if (_isCreating.value) return
    val mime = runCatching { context.contentResolver.getType(uri).orEmpty().lowercase() }.getOrDefault("")
    val pathOrName = uri.lastPathSegment.orEmpty().lowercase()
    val looksLikeVector =
      mime.contains("svg") ||
        mime.contains("postscript") ||
        mime.contains("eps") ||
        pathOrName.endsWith(".svg") ||
        pathOrName.endsWith(".eps") ||
        pathOrName.endsWith(".ps") ||
        pathOrName.endsWith(".ai")

    if (looksLikeVector) {
      importVectorFileAsNewDesign(context, uri, onCreated)
    } else {
      // Fallback: try sniffing header if MIME is generic octet-stream, otherwise import as image
      viewModelScope.launch {
        val sniffVector =
          withContext(Dispatchers.IO) {
            runCatching {
              context.contentResolver.openInputStream(uri)?.use { stream ->
                val buf = ByteArray(512)
                val n = stream.read(buf)
                if (n <= 0) return@use false
                val head = String(buf, 0, n, Charsets.ISO_8859_1)
                val isDosEps =
                  n >= 4 &&
                    (buf[0].toInt() and 0xFF) == 0xC5 &&
                    (buf[1].toInt() and 0xFF) == 0xD0 &&
                    (buf[2].toInt() and 0xFF) == 0xD3 &&
                    (buf[3].toInt() and 0xFF) == 0xC6
                isDosEps ||
                  head.startsWith("%!PS") ||
                  head.contains("<svg", ignoreCase = true) ||
                  head.contains("<?xml", ignoreCase = true) && head.contains("svg", ignoreCase = true)
              } ?: false
            }.getOrDefault(false)
          }
        if (sniffVector) {
          importVectorFileAsNewDesign(context, uri, onCreated)
        } else {
          createDesignWithImageUri(context, uri, onCreated)
        }
      }
    }
  }

  fun importVectorFileAsNewDesign(context: Context, uri: Uri, onCreated: (String) -> Unit) {
    if (_isCreating.value) return
    viewModelScope.launch {
      _isCreating.value = true
      val result = com.example.export.VectorFileImporter.importVectorFile(context, uri)
      result
        .onSuccess { imported ->
          val firstPage = imported.pages.firstOrNull()
            ?: DesignPage(id = newId(), name = "Page 1", backgroundColorHex = "#FFFFFF")
          val totalElements = imported.pages.sumOf { it.elements.size }
          val doc =
            DesignDocument(
              id = newId(),
              title = imported.title.ifBlank { "Imported Vector" },
              presetName = "Imported (${imported.widthPx}×${imported.heightPx})",
              widthPx = imported.widthPx.coerceIn(50, 8000),
              heightPx = imported.heightPx.coerceIn(50, 8000),
              activePageId = firstPage.id,
              pages = imported.pages.ifEmpty { listOf(firstPage) },
              elementCount = totalElements,
            )
          repository
            .createDesign(doc)
            .onSuccess { id ->
              _isCreating.value = false
              onCreated(id)
            }
            .onFailure { err ->
              _isCreating.value = false
              _actionError.value = err.localizedMessage ?: "Could not save imported vector."
            }
        }
        .onFailure { err ->
          _isCreating.value = false
          _actionError.value = err.localizedMessage ?: "Could not import SVG or EPS file."
        }
    }
  }

  fun createDesignWithImageUri(context: Context, uri: Uri, onCreated: (String) -> Unit) {
    if (_isCreating.value) return
    viewModelScope.launch {
      _isCreating.value = true
      val imported = withContext(Dispatchers.IO) { PhotoEditEngine.importUriToAppFile(context, uri) }
      if (imported == null) {
        _isCreating.value = false
        _actionError.value = "Could not import photo."
        return@launch
      }
      createDesignFromLocalPhotoInternal(imported, "Photo Design", onCreated)
    }
  }

  fun createDesignFromImageFile(filePath: String, title: String = "Photo Edit", onCreated: (String) -> Unit) {
    if (_isCreating.value) return
    viewModelScope.launch {
      _isCreating.value = true
      createDesignFromLocalPhotoInternal(filePath, title, onCreated)
    }
  }

  private suspend fun createDesignFromLocalPhotoInternal(
    filePath: String,
    title: String,
    onCreated: (String) -> Unit,
  ) {
    if (!File(filePath).exists()) {
      _isCreating.value = false
      _actionError.value = "Image file is unavailable."
      return
    }
    val dims = withContext(Dispatchers.IO) { PhotoEditEngine.readImageDimensions(filePath) } ?: (1080 to 1080)
    val rawW = dims.first.coerceAtLeast(1)
    val rawH = dims.second.coerceAtLeast(1)
    val maxSide = max(rawW, rawH).toFloat()
    val scale = if (maxSide > 1800f) 1800f / maxSide else if (maxSide < 720f) 1080f / maxSide else 1f
    val artW = (rawW * scale).roundToInt().coerceIn(240, 2400)
    val artH = (rawH * scale).roundToInt().coerceIn(240, 2400)

    val imgEl =
      ImageElement(
        id = newId(),
        name = "Photo",
        x = 0f,
        y = 0f,
        width = artW.toFloat(),
        height = artH.toFloat(),
        localFilePath = filePath,
        cornerRadiusDp = 0f,
      )
    val page =
      DesignPage(
        id = newId(),
        name = "Page 1",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(imgEl),
      )
    val doc =
      DesignDocument(
        id = newId(),
        title = title,
        presetName = "Photo (${artW}×${artH})",
        widthPx = artW,
        heightPx = artH,
        activePageId = page.id,
        pages = listOf(page),
        elementCount = 1,
      )
    repository
      .createDesign(doc)
      .onSuccess { id ->
        _isCreating.value = false
        onCreated(id)
      }
      .onFailure { err ->
        _isCreating.value = false
        _actionError.value = err.localizedMessage ?: "Could not create photo design."
      }
  }

  fun createAdCreativeDesignFromImage(
    filePath: String,
    headlineText: String,
    ctaText: String,
    targetWidthPx: Int,
    targetHeightPx: Int,
    includeOverlayCopy: Boolean,
    onCreated: (String) -> Unit,
  ) {
    if (_isCreating.value) return
    if (!File(filePath).exists()) {
      _actionError.value = "Generated image file is unavailable."
      return
    }
    viewModelScope.launch {
      _isCreating.value = true
      val artW = targetWidthPx.coerceIn(320, 2400)
      val artH = targetHeightPx.coerceIn(320, 2400)
      val elements = mutableListOf<CanvasElement>()
      elements +=
        ImageElement(
          id = newId(),
          name = "AI Ad Visual",
          x = 0f,
          y = 0f,
          width = artW.toFloat(),
          height = artH.toFloat(),
          localFilePath = filePath,
          cornerRadiusDp = 0f,
        )
      if (includeOverlayCopy) {
        val cleanHeadline =
          headlineText.trim().takeIf { it.isNotBlank() }?.take(48) ?: "NEW COLLECTION"
        val cleanCta = ctaText.trim().takeIf { it.isNotBlank() }?.take(24) ?: "SHOP NOW"
        val padX = artW * 0.08f
        val headWidth = artW * 0.84f
        val headSize = (artW * 0.068f).coerceIn(30f, 88f)
        elements +=
          TextElement(
            id = newId(),
            name = "Ad Headline",
            x = padX,
            y = artH * 0.08f,
            width = headWidth,
            height = (headSize * 2.6f).coerceAtLeast(110f),
            text = cleanHeadline,
            fontFamilyKey = "space_grotesk",
            fontSizeSp = headSize,
            colorHex = "#FFFFFF",
            isBold = true,
            textAlign = CanvasTextAlign.CENTER,
            effect = ElementEffect.DROP_SHADOW,
          )
        val ctaW = (artW * 0.42f).coerceIn(240f, 520f)
        val ctaH = (artH * 0.075f).coerceIn(68f, 110f)
        val ctaX = (artW - ctaW) / 2f
        val ctaY = artH - ctaH - artH * 0.08f
        elements +=
          ShapeElement(
            id = newId(),
            name = "CTA Pill",
            x = ctaX,
            y = ctaY,
            width = ctaW,
            height = ctaH,
            shapeKind = ShapeKind.ROUNDED_RECT,
            fillColorHex = "#4F46E5",
            cornerRadiusDp = ctaH / 2f,
            effect = ElementEffect.DROP_SHADOW,
          )
        elements +=
          TextElement(
            id = newId(),
            name = "CTA Label",
            x = ctaX,
            y = ctaY + (ctaH * 0.22f),
            width = ctaW,
            height = ctaH * 0.65f,
            text = cleanCta.uppercase(),
            fontFamilyKey = "plus_jakarta_sans",
            fontSizeSp = (ctaH * 0.34f).coerceIn(20f, 36f),
            colorHex = "#FFFFFF",
            isBold = true,
            isUppercase = true,
            textAlign = CanvasTextAlign.CENTER,
          )
      }
      val page =
        DesignPage(
          id = newId(),
          name = "Ad Creative",
          backgroundColorHex = "#0F172A",
          elements = elements,
        )
      val doc =
        DesignDocument(
          id = newId(),
          title = headlineText.trim().takeIf { it.isNotBlank() }?.take(32) ?: "AI Ad Creative",
          presetName = "Ad (${artW}×${artH})",
          widthPx = artW,
          heightPx = artH,
          activePageId = page.id,
          pages = listOf(page),
          elementCount = elements.size,
        )
      repository
        .createDesign(doc)
        .onSuccess { id ->
          _isCreating.value = false
          onCreated(id)
        }
        .onFailure { err ->
          _isCreating.value = false
          _actionError.value = err.localizedMessage ?: "Could not create ad creative design."
        }
    }
  }

  fun createFromPreset(preset: DesignPreset, onCreated: (String) -> Unit) {
    createBlankDesign(
      title = "Untitled ${preset.name}",
      presetName = preset.name,
      widthPx = preset.widthPx,
      heightPx = preset.heightPx,
      onCreated = onCreated,
    )
  }

  fun createBlankDesign(
    title: String,
    presetName: String,
    widthPx: Int,
    heightPx: Int,
    backgroundColorHex: String = "#FFFFFF",
    artboardCount: Int = 1,
    onCreated: (String) -> Unit,
  ) {
    if (_isCreating.value) return
    viewModelScope.launch {
      _isCreating.value = true
      val count = artboardCount.coerceIn(1, 20)
      val bg = backgroundColorHex.ifBlank { "#FFFFFF" }
      val pages =
        (1..count).map { idx ->
          DesignPage(
            id = newId(),
            name = if (count == 1) "Page 1" else "Artboard $idx",
            backgroundColorHex = bg,
          )
        }
      val firstPage = pages.first()
      val doc =
        DesignDocument(
          id = newId(),
          title = title.trim().ifEmpty { "Untitled Design" },
          presetName = presetName,
          widthPx = widthPx.coerceIn(50, 8000),
          heightPx = heightPx.coerceIn(50, 8000),
          activePageId = firstPage.id,
          pages = pages,
          elementCount = 0,
        )
      repository
        .createDesign(doc)
        .onSuccess { id ->
          _isCreating.value = false
          onCreated(id)
        }
        .onFailure { err ->
          _isCreating.value = false
          _actionError.value = err.localizedMessage ?: "Could not create design."
        }
    }
  }

  fun createFromTemplate(template: StarterTemplate, onCreated: (String) -> Unit) {
    if (_isCreating.value) return
    viewModelScope.launch {
      _isCreating.value = true
      val page = template.pageFactory()
      val doc =
        DesignDocument(
          id = newId(),
          title = template.title,
          presetName = template.presetName,
          widthPx = template.widthPx,
          heightPx = template.heightPx,
          activePageId = page.id,
          pages = listOf(page),
          elementCount = page.elements.size,
        )
      repository
        .createDesign(doc)
        .onSuccess { id ->
          _isCreating.value = false
          onCreated(id)
        }
        .onFailure { err ->
          _isCreating.value = false
          _actionError.value = err.localizedMessage ?: "Could not create design from template."
        }
    }
  }

  fun duplicateDesign(design: DesignDocument) {
    viewModelScope.launch {
      repository.duplicateDesign(design).onFailure { err ->
        _actionError.value = err.localizedMessage ?: "Could not duplicate design."
      }
    }
  }

  fun renameDesign(design: DesignDocument, newTitle: String) {
    val trimmed = newTitle.trim()
    if (trimmed.isEmpty()) return
    viewModelScope.launch {
      repository.updateDesign(design.copy(title = trimmed)).onFailure { err ->
        _actionError.value = err.localizedMessage ?: "Could not rename design."
      }
    }
  }

  fun deleteDesign(designId: String) {
    viewModelScope.launch {
      repository.deleteDesign(designId).onFailure { err ->
        _actionError.value = err.localizedMessage ?: "Could not delete design."
      }
    }
  }

  val presets: List<DesignPreset> = TemplatesCatalog.presets
  val templates: List<StarterTemplate> = TemplatesCatalog.starterTemplates

  companion object {
    private const val TAG = "HomeViewModel"

    fun provideFactory(
      repository: DesignRepository,
    ): ViewModelProvider.Factory = viewModelFactory {
      initializer { HomeViewModel(repository) }
    }
  }
}
