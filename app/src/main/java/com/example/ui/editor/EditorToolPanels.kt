package com.example.ui.editor

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixNormal
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Note
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AdCreativePreset
import com.example.ai.ImageAspectOption
import com.example.data.catalog.CatalogItem
import com.example.data.catalog.ElementsCatalog
import com.example.data.catalog.ElementsCategory
import com.example.data.catalog.FontCombination
import com.example.data.catalog.TemplatesCatalog
import com.example.data.catalog.VectorIconEntry
import com.example.model.DesignDocument
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioFonts
import com.example.model.StudioToolMode
import com.example.model.parseHexColor
import com.example.ui.components.ArtboardPreview
import com.example.ui.components.drawVectorShape
import com.example.ui.components.rememberDecodedImageBitmap
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealPrimary
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ToolsSlideUpDock(
  uiState: EditorUiState,
  onSelectTool: (StudioToolMode) -> Unit,
  onSetBrushColor: (String) -> Unit,
  onSetBrushWidth: (Float) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDrawingOrColorActive =
    uiState.isDrawingMode || uiState.activeToolMode == StudioToolMode.FILL_TOOL

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    shadowElevation = 10.dp,
    tonalElevation = 4.dp,
    modifier = modifier.fillMaxWidth().testTag("tools_slide_up_dock"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Subtle top handle bar matching Image 5
      Box(
        modifier =
          Modifier.padding(top = 8.dp, bottom = 4.dp)
            .width(36.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            .clickable(onClick = onClose)
      )

      // Inline brush/fill controls when Pen, Pencil, Paint Brush, Curvature, Eraser, or Fill is active
      if (isDrawingOrColorActive) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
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
              modifier = Modifier.height(28.dp),
            )
          }

          if (!uiState.isEraserActive) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(StudioSwatchHexes.take(12)) { hex ->
                val sel = hex.equals(uiState.brushColorHex, ignoreCase = true)
                Box(
                  modifier =
                    Modifier.size(28.dp)
                      .clip(CircleShape)
                      .background(parseHexColor(hex))
                      .border(
                        width = if (sel) 2.5.dp else 1.dp,
                        color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                      )
                      .clickable { onSetBrushColor(hex) }
                )
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }

      // Horizontal scrollable toolset matching Images 5 & 6 + Table tool at end
      LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items(StudioToolMode.entries) { tool ->
          val isSelected =
            uiState.activeToolMode == tool ||
              (tool == StudioToolMode.RULER_TOOL && uiState.showGrid)
          val accentTint = studioToolTint(tool)

          Column(
            modifier =
              Modifier.clip(RoundedCornerShape(14.dp))
                .clickable { onSelectTool(tool) }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("studio_tool_${tool.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier.size(46.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(
                    if (isSelected) TealPrimary.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                  )
                  .border(
                    width = if (isSelected) 1.5.dp else 0.dp,
                    color = if (isSelected) TealPrimary else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = studioToolIcon(tool),
                contentDescription = tool.label,
                tint = if (isSelected) TealPrimary else accentTint,
                modifier = Modifier.size(22.dp),
              )
            }
            Text(
              text = tool.label,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isSelected) TealPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

internal fun studioToolIcon(mode: StudioToolMode): ImageVector =
  when (mode) {
    StudioToolMode.SELECT -> Icons.Rounded.NearMe
    StudioToolMode.DIRECT_SELECT -> Icons.Rounded.PanToolAlt
    StudioToolMode.PEN -> Icons.Rounded.Create
    StudioToolMode.CURVATURE -> Icons.Rounded.Gesture
    StudioToolMode.TEXT_TOOL -> Icons.Rounded.Title
    StudioToolMode.LINE_TOOL -> Icons.AutoMirrored.Rounded.TrendingFlat
    StudioToolMode.SHAPE_TOOL -> Icons.Rounded.Category
    StudioToolMode.PAINT_BRUSH -> Icons.Rounded.Brush
    StudioToolMode.PENCIL -> Icons.Rounded.Edit
    StudioToolMode.ERASER -> Icons.Rounded.AutoFixNormal
    StudioToolMode.ROTATE_TOOL -> Icons.Rounded.RotateRight
    StudioToolMode.STICKY_NOTE -> Icons.Rounded.Note
    StudioToolMode.GRADIENT_TOOL -> Icons.Rounded.Gradient
    StudioToolMode.FILL_TOOL -> Icons.Rounded.FormatColorFill
    StudioToolMode.RULER_TOOL -> Icons.Rounded.Straighten
    StudioToolMode.HAND_PAN -> Icons.Rounded.OpenWith
    StudioToolMode.TABLE_TOOL -> Icons.Rounded.TableChart
  }

@Composable
internal fun studioToolTint(mode: StudioToolMode): Color =
  when (mode) {
    StudioToolMode.SELECT,
    StudioToolMode.DIRECT_SELECT -> TealPrimary
    StudioToolMode.PEN,
    StudioToolMode.CURVATURE -> Color(0xFFEF4444)
    StudioToolMode.TEXT_TOOL -> Color(0xFF8B5CF6)
    StudioToolMode.LINE_TOOL -> Color(0xFF0EA5E9)
    StudioToolMode.SHAPE_TOOL -> MaterialTheme.colorScheme.onSurface
    StudioToolMode.PAINT_BRUSH,
    StudioToolMode.PENCIL -> Color(0xFFEC4899)
    StudioToolMode.ERASER -> Color(0xFF64748B)
    StudioToolMode.ROTATE_TOOL -> Color(0xFF10B981)
    StudioToolMode.STICKY_NOTE -> Color(0xFFF59E0B)
    StudioToolMode.GRADIENT_TOOL -> Color(0xFF6366F1)
    StudioToolMode.FILL_TOOL -> Color(0xFF14B8A6)
    StudioToolMode.RULER_TOOL,
    StudioToolMode.HAND_PAN -> MaterialTheme.colorScheme.onSurface
    StudioToolMode.TABLE_TOOL -> Color(0xFF1E3A8A)
  }

@Composable
fun EditorToolPanelContent(
  activeTab: EditorToolTab,
  uiState: EditorUiState,
  recentDesigns: List<DesignDocument>,
  onClose: () -> Unit,
  onSetBackgroundHex: (String) -> Unit,
  onAddShape: (ShapeKind, String) -> Unit,
  onAddFrameShape: (ShapeKind) -> Unit,
  onAddPhotoGrid: (CatalogItem.GridPresetItem) -> Unit,
  onAddCatalogGraphic: (CatalogItem.GraphicPresetItem, String?) -> Unit,
  onAddVectorIcon: (VectorIconEntry, String) -> Unit,
  onAddTable: (Int, Int, List<String>) -> Unit,
  onGenerateAiIcon: (String, String) -> Unit,
  onClearAiIconError: () -> Unit,
  onGenerateAiStudioImage: (String, AdCreativePreset, ImageAspectOption) -> Unit = { _, _, _ -> },
  onClearAiImageError: () -> Unit = {},
  onAddTextPreset: (String, String, Float, Boolean, String) -> Unit,
  onAddFontCombination: (FontCombination) -> Unit,
  onPickGalleryImage: () -> Unit,
  onAddUploadedImage: (String) -> Unit,
  onSwitchDesign: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = activeTab.label,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      IconButton(onClick = onClose) {
        Icon(Icons.Rounded.Close, contentDescription = "Close panel")
      }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    when (activeTab) {
      EditorToolTab.ELEMENTS ->
        ElementsTabContent(
          uiState = uiState,
          currentBgHex = uiState.design?.activePage?.backgroundColorHex ?: "#FFFFFF",
          onSetBackgroundHex = onSetBackgroundHex,
          onAddShape = onAddShape,
          onAddFrameShape = onAddFrameShape,
          onAddPhotoGrid = onAddPhotoGrid,
          onAddCatalogGraphic = onAddCatalogGraphic,
          onAddVectorIcon = onAddVectorIcon,
          onAddTable = onAddTable,
          onPickGalleryImage = onPickGalleryImage,
          onAddUploadedImage = onAddUploadedImage,
          onGenerateAiIcon = onGenerateAiIcon,
          onClearAiIconError = onClearAiIconError,
          onGenerateAiStudioImage = onGenerateAiStudioImage,
          onClearAiImageError = onClearAiImageError,
        )
      EditorToolTab.BLEND ->
        Box(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Select any image, shape, icon, or text on your artboard to adjust Blending Options (Multiply, Screen, Overlay, etc.).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      EditorToolTab.TEXT ->
        TextTabContent(
          onAddTextPreset = onAddTextPreset,
          onAddFontCombination = onAddFontCombination,
        )
      EditorToolTab.GALLERY ->
        UploadsTabContent(
          uploadedPaths = uiState.uploadedImagePaths,
          onPickImage = onPickGalleryImage,
          onInsertPath = onAddUploadedImage,
          buttonLabel = "Choose photo from device",
        )
      EditorToolTab.UPLOADS ->
        UploadsTabContent(
          uploadedPaths = uiState.uploadedImagePaths,
          onPickImage = onPickGalleryImage,
          onInsertPath = onAddUploadedImage,
          buttonLabel = "Upload files from device",
        )
      EditorToolTab.TOOLS ->
        Box(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Use the Tools slide-up bar to switch between Select, Pen, Curvature, Brush, Eraser, Gradient, Rulers, Hand, and Table.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      EditorToolTab.PROJECTS ->
        ProjectsTabContent(
          currentDesignId = uiState.design?.id.orEmpty(),
          designs = recentDesigns,
          onSwitchDesign = onSwitchDesign,
        )
    }
  }
}

@Composable
private fun ElementsTabContent(
  uiState: EditorUiState,
  currentBgHex: String,
  onSetBackgroundHex: (String) -> Unit,
  onAddShape: (ShapeKind, String) -> Unit,
  onAddFrameShape: (ShapeKind) -> Unit,
  onAddPhotoGrid: (CatalogItem.GridPresetItem) -> Unit,
  onAddCatalogGraphic: (CatalogItem.GraphicPresetItem, String?) -> Unit,
  onAddVectorIcon: (VectorIconEntry, String) -> Unit,
  onAddTable: (Int, Int, List<String>) -> Unit,
  onPickGalleryImage: () -> Unit,
  onAddUploadedImage: (String) -> Unit,
  onGenerateAiIcon: (String, String) -> Unit,
  onClearAiIconError: () -> Unit,
  onGenerateAiStudioImage: (String, AdCreativePreset, ImageAspectOption) -> Unit,
  onClearAiImageError: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<ElementsCategory?>(null) }
  var graphicsSubTab by remember { mutableStateOf("icons") }
  var showAiGenerator by remember { mutableStateOf(false) }
  var aiMode by remember { mutableStateOf("image") }
  var aiPrompt by remember { mutableStateOf("") }
  var aiStyle by remember { mutableStateOf("Flat") }
  var aiAdPreset by remember { mutableStateOf(AdCreativePreset.PRODUCT_HERO) }
  var aiAspectOption by remember { mutableStateOf(ImageAspectOption.SQUARE_1_1) }
  var activeColorHex by remember { mutableStateOf("#4F46E5") }
  var vectorIconTintHex by remember { mutableStateOf("#0F172A") }
  val vectorIconsBrowserState = remember { VectorIconsBrowserState() }
  val groupedVectorIcons = rememberVectorIconLibraryMap()

  val searchResults =
    remember(searchQuery) {
      if (searchQuery.isBlank()) emptyList() else ElementsCatalog.search(searchQuery)
    }
  val vectorSearchResults = rememberVectorIconSearchResults(searchQuery)

  val onInsertCatalogItem: (CatalogItem) -> Unit = { item ->
    when (item) {
      is CatalogItem.ShapeItem -> onAddShape(item.shapeKind, activeColorHex)
      is CatalogItem.FrameItem -> onAddFrameShape(item.shapeKind)
      is CatalogItem.GridPresetItem -> onAddPhotoGrid(item)
      is CatalogItem.TablePresetItem -> onAddTable(item.rows, item.cols, item.defaultCells)
      is CatalogItem.GraphicPresetItem -> onAddCatalogGraphic(item, activeColorHex)
    }
  }

  val focusManager = LocalFocusManager.current
  Column(modifier = Modifier.fillMaxSize()) {
    // Top Search bar + "Generate" button right beside Search!
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = {
          searchQuery = it
          if (it.isNotBlank()) selectedCategory = null
        },
        placeholder = { Text("Search icons, shapes...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
            }
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1f).testTag("elements_search_input"),
      )

      Surface(
        onClick = {
          showAiGenerator = !showAiGenerator
          if (showAiGenerator && aiPrompt.isBlank() && searchQuery.isNotBlank()) {
            aiPrompt = searchQuery
          }
        },
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        modifier =
          Modifier.height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
              Brush.linearGradient(listOf(TealPrimary, TealAccent))
            )
            .testTag("elements_generate_ai_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            Icons.Rounded.AutoAwesome,
            contentDescription = "Generate icon with AI",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Generate",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (showAiGenerator) {
        item {
          AiIconGeneratorCard(
            aiMode = aiMode,
            onModeChange = { aiMode = it },
            prompt = aiPrompt,
            onPromptChange = {
              aiPrompt = it
              if (uiState.aiIconError != null) onClearAiIconError()
              if (uiState.aiImageError != null) onClearAiImageError()
            },
            selectedStyle = aiStyle,
            onStyleSelect = { aiStyle = it },
            selectedAdPreset = aiAdPreset,
            onAdPresetSelect = { aiAdPreset = it },
            selectedAspect = aiAspectOption,
            onAspectSelect = { aiAspectOption = it },
            isGenerating = if (aiMode == "image") uiState.isAiImageBusy else uiState.isGeneratingAiIcon,
            statusMessage = if (aiMode == "image") uiState.aiImageStatusMessage else uiState.aiIconStatusMessage,
            errorMessage = if (aiMode == "image") uiState.aiImageError else uiState.aiIconError,
            recentAiPaths = if (aiMode == "image") uiState.generatedAiImagePaths else uiState.generatedAiIconPaths,
            onGenerate = {
              if (aiMode == "image") {
                onGenerateAiStudioImage(aiPrompt, aiAdPreset, aiAspectOption)
              } else {
                onGenerateAiIcon(aiPrompt, aiStyle)
              }
            },
            onClearError = {
              if (aiMode == "image") onClearAiImageError() else onClearAiIconError()
            },
            onInsertExisting = onAddUploadedImage,
          )
        }
      }

      if (searchQuery.isNotBlank()) {
        val totalCount = vectorSearchResults.size + searchResults.size
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Results ($totalCount)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            OutlinedButton(
              onClick = {
                aiPrompt = searchQuery
                showAiGenerator = true
                onGenerateAiIcon(searchQuery, aiStyle)
              },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.height(32.dp),
            ) {
              Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(14.dp))
              Spacer(Modifier.width(4.dp))
              Text("AI \"$searchQuery\"", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
          }
        }

        if (vectorSearchResults.isEmpty() && searchResults.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text("No preset matches \"$searchQuery\"", style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "Tap Generate above to create \"$searchQuery\" with AI in seconds.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          if (vectorSearchResults.isNotEmpty()) {
            item {
              Text(
                text = "Vector Icons (${vectorSearchResults.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = TealPrimary,
              )
            }
            items(vectorSearchResults.take(90).chunked(3), key = { row -> "svec_${row.first().id}" }) { rowIcons ->
              VectorIconCardsRow(
                rowIcons = rowIcons,
                tintHex = vectorIconTintHex,
                onSelectIcon = { entry -> onAddVectorIcon(entry, vectorIconTintHex) },
              )
            }
          }
          if (searchResults.isNotEmpty()) {
            item {
              Text(
                text = "Elements (${searchResults.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              )
            }
            items(searchResults.chunked(3)) { rowItems ->
              CatalogItemsRow(
                rowItems = rowItems,
                tintHex = activeColorHex,
                onSelectItem = onInsertCatalogItem,
              )
            }
          }
        }
      } else if (selectedCategory != null) {
        val cat = selectedCategory!!
        val catItems = ElementsCatalog.itemsForCategory(cat)

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              IconButton(
                onClick = { selectedCategory = null },
                modifier = Modifier.size(48.dp).testTag("elements_back_to_categories"),
              ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to categories")
              }
              Text(
                text = cat.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              )
            }
            Text(
              text =
                when {
                  cat == ElementsCategory.GRAPHICS && graphicsSubTab == "icons" -> "1,000 vectors"
                  cat == ElementsCategory.ICONS -> "${1000 + catItems.size} items"
                  else -> "${catItems.size} items"
                },
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (cat == ElementsCategory.GRAPHICS) {
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = graphicsSubTab == "icons",
                onClick = { graphicsSubTab = "icons" },
                label = { Text("Icons (1,000)") },
                modifier = Modifier.testTag("graphics_subtab_icons"),
              )
              FilterChip(
                selected = graphicsSubTab == "illustrations",
                onClick = { graphicsSubTab = "illustrations" },
                label = { Text("Illustrations (${catItems.size})") },
                modifier = Modifier.testTag("graphics_subtab_illustrations"),
              )
            }
          }

          if (graphicsSubTab == "icons") {
            vectorIconsSection(
              state = vectorIconsBrowserState,
              groupedIcons = groupedVectorIcons,
              tintHex = vectorIconTintHex,
              onTintHexChange = { vectorIconTintHex = it },
              onSelectIcon = { entry -> onAddVectorIcon(entry, vectorIconTintHex) },
            )
          } else {
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("#4F46E5", "#CBD5E1", "#FB7185", "#0F172A", "#10B981", "#F59E0B", "#0EA5E9", "#EC4899")) { hex ->
                  val sel = hex.equals(activeColorHex, true)
                  Box(
                    modifier =
                      Modifier.size(30.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                          width = if (sel) 2.5.dp else 1.dp,
                          color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
                          shape = CircleShape,
                        )
                        .clickable { activeColorHex = hex }
                  )
                }
              }
            }
            items(catItems.chunked(3)) { rowItems ->
              CatalogItemsRow(
                rowItems = rowItems,
                tintHex = activeColorHex,
                onSelectItem = onInsertCatalogItem,
              )
            }
          }
        } else if (cat == ElementsCategory.ICONS) {
          vectorIconsSection(
            state = vectorIconsBrowserState,
            groupedIcons = groupedVectorIcons,
            tintHex = vectorIconTintHex,
            onTintHexChange = { vectorIconTintHex = it },
            onSelectIcon = { entry -> onAddVectorIcon(entry, vectorIconTintHex) },
          )
          if (vectorIconsBrowserState.selectedCategory == null && catItems.isNotEmpty()) {
            item {
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Featured Icons",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
            }
            items(catItems.chunked(3)) { rowItems ->
              CatalogItemsRow(
                rowItems = rowItems,
                tintHex = activeColorHex,
                onSelectItem = onInsertCatalogItem,
              )
            }
          }
        } else {
          if (cat == ElementsCategory.SHAPES || cat == ElementsCategory.THREED) {
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("#4F46E5", "#CBD5E1", "#FB7185", "#0F172A", "#10B981", "#F59E0B", "#0EA5E9", "#EC4899")) { hex ->
                  val sel = hex.equals(activeColorHex, true)
                  Box(
                    modifier =
                      Modifier.size(30.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                          width = if (sel) 2.5.dp else 1.dp,
                          color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
                          shape = CircleShape,
                        )
                        .clickable { activeColorHex = hex }
                  )
                }
              }
            }
          }

          items(catItems.chunked(3)) { rowItems ->
            CatalogItemsRow(
              rowItems = rowItems,
              tintHex = activeColorHex,
              onSelectItem = onInsertCatalogItem,
            )
          }
        }
      } else {
        // Default Home: Canva-style "Browse categories" 3-column grid
        item {
          Text(
            text = "Browse categories",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.testTag("browse_categories_heading"),
          )
        }

        items(ElementsCategory.entries.chunked(3)) { catRow ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            catRow.forEach { category ->
              BrowseCategoryTile(
                category = category,
                onClick = {
                  if (category == ElementsCategory.PHOTOS) {
                    onPickGalleryImage()
                  } else {
                    selectedCategory = category
                  }
                },
                modifier = Modifier.weight(1f).testTag("browse_cat_${category.id}"),
              )
            }
            repeat(3 - catRow.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }

        item {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(10.dp))
          Text("Page Background", style = MaterialTheme.typography.titleSmall)
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StudioSwatchHexes.take(12)) { hex ->
              val sel = hex.equals(currentBgHex, ignoreCase = true)
              Box(
                modifier =
                  Modifier.size(32.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                      width = if (sel) 3.dp else 1.dp,
                      color = if (sel) TealPrimary else MaterialTheme.colorScheme.outline,
                      shape = CircleShape,
                    )
                    .clickable { onSetBackgroundHex(hex) }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AiIconGeneratorCard(
  aiMode: String,
  onModeChange: (String) -> Unit,
  prompt: String,
  onPromptChange: (String) -> Unit,
  selectedStyle: String,
  onStyleSelect: (String) -> Unit,
  selectedAdPreset: AdCreativePreset,
  onAdPresetSelect: (AdCreativePreset) -> Unit,
  selectedAspect: ImageAspectOption,
  onAspectSelect: (ImageAspectOption) -> Unit,
  isGenerating: Boolean,
  statusMessage: String?,
  errorMessage: String?,
  recentAiPaths: List<String>,
  onGenerate: () -> Unit,
  onClearError: () -> Unit,
  onInsertExisting: (String) -> Unit,
) {
  val isImageMode = aiMode == "image"
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, TealPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        .testTag("ai_icon_generator_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
          Text(
            text = if (isImageMode) "AI Image & Ad Studio" else "AI Icon & Graphic Generator",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
        }
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = TealPrimary.copy(alpha = 0.12f),
        ) {
          Text(
            text = if (isImageMode) "Free Fast AI" else "Online AI",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TealPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = isImageMode,
          onClick = { if (!isGenerating) onModeChange("image") },
          label = { Text("AI Image / Ad", style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f).testTag("elements_ai_mode_image"),
        )
        FilterChip(
          selected = !isImageMode,
          onClick = { if (!isGenerating) onModeChange("icon") },
          label = { Text("Vector Icon", style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.weight(1f).testTag("elements_ai_mode_icon"),
        )
      }

      OutlinedTextField(
        value = prompt,
        onValueChange = onPromptChange,
        label = { Text(if (isImageMode) "Describe ad image or scene" else "Describe icon or graphic") },
        placeholder = {
          Text(if (isImageMode) "e.g. Luxury sneaker on marble podium ad" else "e.g. Golden trophy, Rocket, Camera")
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (prompt.isNotBlank() && !isGenerating) onGenerate() }),
        modifier = Modifier.fillMaxWidth().testTag("ai_icon_prompt_input"),
      )

      if (isImageMode) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(AdCreativePreset.entries) { preset ->
            FilterChip(
              selected = selectedAdPreset == preset,
              onClick = { if (!isGenerating) onAdPresetSelect(preset) },
              label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ImageAspectOption.entries) { ratio ->
            FilterChip(
              selected = selectedAspect == ratio,
              onClick = { if (!isGenerating) onAspectSelect(ratio) },
              label = { Text(ratio.label, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      } else {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(listOf("Flat", "Outline", "Gradient", "Sticker")) { style ->
            val sel = selectedStyle == style
            FilterChip(
              selected = sel,
              onClick = { onStyleSelect(style) },
              label = { Text(style, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }

      if (isGenerating && !statusMessage.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = TealPrimary.copy(alpha = 0.10f),
          modifier = Modifier.fillMaxWidth().testTag("ai_icon_status_banner"),
        ) {
          Text(
            text = statusMessage,
            style = MaterialTheme.typography.bodySmall,
            color = TealPrimary,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      if (!errorMessage.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth().testTag("ai_icon_error_banner"),
        ) {
          Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = errorMessage,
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
        onClick = onGenerate,
        enabled = prompt.isNotBlank() && !isGenerating,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_icon_submit_button"),
      ) {
        if (isGenerating) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = Color.White,
          )
          Spacer(Modifier.width(8.dp))
          Text(if (isImageMode) "Creating Ad Visual (30–60s)…" else "Generating (Auto-Retrying if Busy)…")
        } else {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text(if (isImageMode) "Create & Add to Canvas" else "Generate & Add to Canvas")
        }
      }

      if (recentAiPaths.isNotEmpty()) {
        Text(
          text = "Previously Generated",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(recentAiPaths.take(10), key = { it }) { path ->
            AiIconRecentThumb(path = path, onClick = { onInsertExisting(path) })
          }
        }
      }
    }
  }
}

@Composable
private fun AiIconRecentThumb(
  path: String,
  onClick: () -> Unit,
) {
  val bmp = rememberDecodedImageBitmap(path, maxDim = 256)
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.size(56.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
  ) {
    Box(modifier = Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
      if (bmp != null) {
        Image(bitmap = bmp!!, contentDescription = "AI Generated Icon", modifier = Modifier.fillMaxSize())
      } else {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
      }
    }
  }
}

@Composable
private fun BrowseCategoryTile(
  category: ElementsCategory,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = remember(category) { parseHexColor(category.primaryHex) }
  val secondary = remember(category) { parseHexColor(category.secondaryHex) }

  Column(
    modifier = modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier.size(80.dp),
      contentAlignment = Alignment.Center,
    ) {
      // Tilted layered back card matching Canva Browse Categories aesthetic
      Box(
        modifier =
          Modifier.size(68.dp)
            .offset(x = 5.dp, y = (-2).dp)
            .rotate(9f)
            .clip(RoundedCornerShape(18.dp))
            .background(secondary.copy(alpha = 0.34f))
      )
      // Front colorful gradient card with custom vector illustration inside
      Box(
        modifier =
          Modifier.size(68.dp)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(primary, secondary))),
        contentAlignment = Alignment.Center,
      ) {
        BrowseCategoryArtwork(category = category, modifier = Modifier.fillMaxSize().padding(9.dp))
      }
    }

    Text(
      text = category.title,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun BrowseCategoryArtwork(
  category: ElementsCategory,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    when (category) {
      ElementsCategory.SHAPES -> {
        drawCircle(Color.White.copy(alpha = 0.35f), radius = w * 0.28f, center = Offset(w * 0.34f, h * 0.34f))
        val tri = Path().apply { moveTo(w * 0.64f, h * 0.24f); lineTo(w * 0.92f, h * 0.72f); lineTo(w * 0.36f, h * 0.72f); close() }
        drawPath(tri, Color(0xFFF9A8D4))
        for (i in 0..4) {
          drawCircle(Color(0xFF0F172A), radius = w * 0.038f, center = Offset(w * (0.18f + i * 0.16f), h * 0.86f))
        }
      }
      ElementsCategory.GRAPHICS -> {
        drawRect(Color(0xFF16A34A), topLeft = Offset(w * 0.45f, h * 0.56f), size = Size(w * 0.1f, h * 0.36f))
        for (i in 0 until 8) {
          val a = i * 45.0 * kotlin.math.PI / 180.0
          val px = w * 0.5f + (w * 0.22f * kotlin.math.cos(a)).toFloat()
          val py = h * 0.38f + (h * 0.22f * kotlin.math.sin(a)).toFloat()
          drawCircle(Color(0xFFFDE047), radius = w * 0.12f, center = Offset(px, py))
        }
        drawCircle(Color(0xFF92400E), radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.38f))
      }
      ElementsCategory.THREED -> {
        val stroke = Stroke(width = w * 0.03f)
        for (g in 1..3) {
          val y = h * (0.58f + g * 0.1f)
          drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.08f, y), Offset(w * 0.92f, y), strokeWidth = stroke.width)
        }
        drawRoundRect(Color(0xFF6366F1), topLeft = Offset(w * 0.25f, h * 0.2f), size = Size(w * 0.5f, h * 0.48f), cornerRadius = CornerRadius(w * 0.12f))
        drawRoundRect(Color.White.copy(alpha = 0.35f), topLeft = Offset(w * 0.32f, h * 0.26f), size = Size(w * 0.22f, h * 0.16f), cornerRadius = CornerRadius(w * 0.06f))
      }
      ElementsCategory.ICONS -> {
        val star = Path().apply {
          moveTo(w * 0.5f, h * 0.1f); lineTo(w * 0.62f, h * 0.38f); lineTo(w * 0.92f, h * 0.42f)
          lineTo(w * 0.7f, h * 0.62f); lineTo(w * 0.76f, h * 0.9f); lineTo(w * 0.5f, h * 0.74f)
          lineTo(w * 0.24f, h * 0.9f); lineTo(w * 0.3f, h * 0.62f); lineTo(w * 0.08f, h * 0.42f)
          lineTo(w * 0.38f, h * 0.38f); close()
        }
        drawPath(star, Color.White)
      }
      ElementsCategory.SOCIAL -> {
        drawRoundRect(Color.White, topLeft = Offset(w * 0.14f, h * 0.18f), size = Size(w * 0.72f, h * 0.64f), cornerRadius = CornerRadius(w * 0.18f), style = Stroke(width = w * 0.08f))
        drawCircle(Color.White, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.07f))
        drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.7f, h * 0.32f))
      }
      ElementsCategory.FRAMES -> {
        drawCircle(Color(0xFFDBEAFE), radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(Color.White, radius = w * 0.12f, center = Offset(w * 0.38f, h * 0.34f))
        val hill = Path().apply {
          moveTo(w * 0.14f, h * 0.68f); lineTo(w * 0.38f, h * 0.48f); lineTo(w * 0.58f, h * 0.62f)
          lineTo(w * 0.76f, h * 0.44f); lineTo(w * 0.88f, h * 0.72f); lineTo(w * 0.5f, h * 0.88f); close()
        }
        drawPath(hill, Color(0xFF15803D))
      }
      ElementsCategory.GRIDS -> {
        drawRoundRect(Color.White, topLeft = Offset(w * 0.12f, h * 0.12f), size = Size(w * 0.35f, h * 0.76f), cornerRadius = CornerRadius(4f))
        drawRoundRect(Color(0xFFDBEAFE), topLeft = Offset(w * 0.53f, h * 0.12f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(4f))
        drawRoundRect(Color(0xFFDCFCE7), topLeft = Offset(w * 0.53f, h * 0.53f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(4f))
      }
      ElementsCategory.STICKERS -> {
        drawCircle(Color.White, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(Color(0xFFFACC15), radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f))
        drawCircle(Color(0xFF1E1B4B), radius = w * 0.045f, center = Offset(w * 0.38f, h * 0.42f))
        drawCircle(Color(0xFF1E1B4B), radius = w * 0.045f, center = Offset(w * 0.62f, h * 0.42f))
        drawArc(Color(0xFF1E1B4B), 20f, 140f, false, topLeft = Offset(w * 0.32f, h * 0.34f), size = Size(w * 0.36f, h * 0.34f), style = Stroke(w * 0.06f, cap = StrokeCap.Round))
      }
      ElementsCategory.CHARTS -> {
        drawRoundRect(Color.White.copy(alpha = 0.9f), topLeft = Offset(w * 0.14f, h * 0.54f), size = Size(w * 0.18f, h * 0.32f), cornerRadius = CornerRadius(3f))
        drawRoundRect(Color(0xFFC4B5FD), topLeft = Offset(w * 0.41f, h * 0.34f), size = Size(w * 0.18f, h * 0.52f), cornerRadius = CornerRadius(3f))
        drawRoundRect(Color(0xFF67E8F9), topLeft = Offset(w * 0.68f, h * 0.18f), size = Size(w * 0.18f, h * 0.68f), cornerRadius = CornerRadius(3f))
      }
      ElementsCategory.TABLES -> {
        drawRoundRect(Color.White, topLeft = Offset(w * 0.12f, h * 0.16f), size = Size(w * 0.76f, h * 0.68f), cornerRadius = CornerRadius(6f))
        drawRect(Color(0xFFEA580C), topLeft = Offset(w * 0.12f, h * 0.16f), size = Size(w * 0.76f, h * 0.18f))
        drawLine(Color(0xFFE2E8F0), Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.84f), strokeWidth = 3f)
        drawLine(Color(0xFFE2E8F0), Offset(w * 0.12f, h * 0.52f), Offset(w * 0.88f, h * 0.52f), strokeWidth = 3f)
        drawLine(Color(0xFFE2E8F0), Offset(w * 0.12f, h * 0.68f), Offset(w * 0.88f, h * 0.68f), strokeWidth = 3f)
      }
      ElementsCategory.PHOTOS -> {
        drawRoundRect(Color.White, topLeft = Offset(w * 0.12f, h * 0.16f), size = Size(w * 0.76f, h * 0.68f), cornerRadius = CornerRadius(8f))
        drawCircle(Color(0xFFFBBF24), radius = w * 0.09f, center = Offset(w * 0.34f, h * 0.36f))
        val mtn = Path().apply { moveTo(w * 0.16f, h * 0.78f); lineTo(w * 0.44f, h * 0.48f); lineTo(w * 0.64f, h * 0.66f); lineTo(w * 0.84f, h * 0.44f); lineTo(w * 0.84f, h * 0.78f); close() }
        drawPath(mtn, Color(0xFF2563EB))
      }
    }
  }
}

@Composable
private fun CatalogItemsRow(
  rowItems: List<CatalogItem>,
  tintHex: String,
  onSelectItem: (CatalogItem) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rowItems.forEach { item ->
      Card(
        onClick = { onSelectItem(item) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
        modifier = Modifier.weight(1f).testTag("catalog_item_${item.id}"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CatalogItemPreview(item = item, tintHex = tintHex, modifier = Modifier.size(48.dp))
          Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
    repeat(3 - rowItems.size) {
      Spacer(modifier = Modifier.weight(1f))
    }
  }
}

@Composable
private fun CatalogItemPreview(
  item: CatalogItem,
  tintHex: String,
  modifier: Modifier = Modifier,
) {
  when (item) {
    is CatalogItem.ShapeItem -> {
      val shape =
        remember(item.shapeKind, tintHex) {
          ShapeElement(shapeKind = item.shapeKind, fillColorHex = tintHex, cornerRadiusDp = 6f)
        }
      Canvas(modifier = modifier) {
        drawVectorShape(shape = shape, scale = 0.42f)
      }
    }
    is CatalogItem.FrameItem -> {
      val frame =
        remember(item.shapeKind) {
          ShapeElement(shapeKind = item.shapeKind, fillColorHex = "#CBD5E1", isFrame = true, cornerRadiusDp = 6f)
        }
      Canvas(modifier = modifier) {
        drawVectorShape(shape = frame, scale = 0.42f)
      }
    }
    is CatalogItem.GridPresetItem -> {
      Canvas(modifier = modifier) {
        item.cells.forEach { cell ->
          drawRoundRect(
            color = TealPrimary.copy(alpha = 0.25f),
            topLeft = Offset(cell.leftFrac * size.width, cell.topFrac * size.height),
            size = Size(cell.widthFrac * size.width, cell.heightFrac * size.height),
            cornerRadius = CornerRadius(4f, 4f),
          )
          drawRoundRect(
            color = TealPrimary,
            topLeft = Offset(cell.leftFrac * size.width, cell.topFrac * size.height),
            size = Size(cell.widthFrac * size.width, cell.heightFrac * size.height),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2f),
          )
        }
      }
    }
    is CatalogItem.TablePresetItem -> {
      Canvas(modifier = modifier) {
        val rows = item.rows.coerceIn(1, 5)
        val cols = item.cols.coerceIn(1, 5)
        val cw = size.width / cols
        val ch = size.height / rows
        drawRoundRect(Color.White, Offset.Zero, size, CornerRadius(6f))
        drawRect(TealPrimary.copy(alpha = 0.22f), Offset.Zero, Size(size.width, ch))
        for (r in 1 until rows) {
          drawLine(TealPrimary, Offset(0f, r * ch), Offset(size.width, r * ch), strokeWidth = 1.6f)
        }
        for (c in 1 until cols) {
          drawLine(TealPrimary, Offset(c * cw, 0f), Offset(c * cw, size.height), strokeWidth = 1.6f)
        }
        drawRoundRect(TealPrimary, Offset.Zero, size, CornerRadius(6f), style = Stroke(width = 2.2f))
      }
    }
    is CatalogItem.GraphicPresetItem -> {
      val effHex = if (item.supportsCustomTint) tintHex else item.accentHex
      val c1 = remember(effHex) { parseHexColor(effHex).toArgb() }
      val c2 = remember(item.secondaryHex) { parseHexColor(item.secondaryHex).toArgb() }
      Canvas(modifier = modifier) {
        ElementsCatalog.drawGraphicToCanvas(
          canvas = drawContext.canvas.nativeCanvas,
          size = size.minDimension,
          graphicKey = item.graphicKey,
          primaryColor = c1,
          secondaryColor = c2,
        )
      }
    }
  }
}

@Composable
private fun TextTabContent(
  onAddTextPreset: (String, String, Float, Boolean, String) -> Unit,
  onAddFontCombination: (FontCombination) -> Unit,
) {
  val banglaFonts = remember { StudioFonts.all.filter { it.isBangla } }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = {
            onAddTextPreset("Text Box", "Your paragraph text", 36f, false, "plus_jakarta_sans")
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(50.dp).testTag("add_text_box_button"),
        ) {
          Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Add Text", style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
        OutlinedButton(
          onClick = {
            onAddTextPreset("বাংলা টেক্সট", "নতুন বাংলা লেখা", 44f, true, "hind_siliguri")
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(50.dp).testTag("add_bangla_text_box_button"),
        ) {
          Icon(Icons.Rounded.Title, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("বাংলা টেক্সট", style = MaterialTheme.typography.titleSmall, maxLines = 1)
        }
      }
    }

    item {
      Text("বাংলা টাইপোগ্রাফি (Bangla Text)", style = MaterialTheme.typography.titleSmall)
    }
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = {
            onAddTextPreset("বাংলা হেডিং", "নতুন শিরোনাম", 72f, true, "baloo_da_2")
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("add_bangla_heading_button"),
        ) {
          Text(
            "বাংলা হেডিং যোগ করুন (শিরোনাম)",
            fontFamily = StudioFonts.find("baloo_da_2").fontFamily,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
        }
        OutlinedButton(
          onClick = {
            onAddTextPreset("বাংলা উপশিরোনাম", "সুন্দর উপশিরোনাম", 46f, true, "hind_siliguri")
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_bangla_subheading_button"),
        ) {
          Text(
            "বাংলা উপশিরোনাম যোগ করুন",
            fontFamily = StudioFonts.find("hind_siliguri").fontFamily,
            style = MaterialTheme.typography.titleSmall,
          )
        }
        OutlinedButton(
          onClick = {
            onAddTextPreset("বাংলা অনুচ্ছেদ", "আপনার লেখা এখানে যোগ করুন", 32f, false, "noto_sans_bengali")
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(46.dp).testTag("add_bangla_body_button"),
        ) {
          Text(
            "বাংলা অনুচ্ছেদ (বডি টেক্সট)",
            fontFamily = StudioFonts.find("noto_sans_bengali").fontFamily,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      }
    }

    item {
      Text("বাংলা ফন্ট সমূহ (Bangla Fonts)", style = MaterialTheme.typography.titleSmall)
      Spacer(Modifier.height(6.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(banglaFonts, key = { it.key }) { fontOpt ->
          Card(
            onClick = {
              onAddTextPreset(fontOpt.displayName, "সোনার বাংলা", 62f, false, fontOpt.key)
            },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.width(142.dp).testTag("bangla_font_card_${fontOpt.key}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = "সোনার বাংলা",
                fontFamily = fontOpt.fontFamily,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = fontOpt.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    item {
      Text("Default English text styles", style = MaterialTheme.typography.titleSmall)
    }
    item {
      OutlinedButton(
        onClick = {
          onAddTextPreset("Heading", "Add a heading", 76f, true, "space_grotesk")
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("add_heading_button"),
      ) {
        Text("Add a heading", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
      }
    }
    item {
      OutlinedButton(
        onClick = {
          onAddTextPreset("Subheading", "Add a subheading", 46f, true, "plus_jakarta_sans")
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_subheading_button"),
      ) {
        Text("Add a subheading", style = MaterialTheme.typography.titleSmall)
      }
    }
    item {
      OutlinedButton(
        onClick = {
          onAddTextPreset(
            "Body Text",
            "Add a little bit of body text",
            30f,
            false,
            "plus_jakarta_sans",
          )
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("add_body_text_button"),
      ) {
        Text("Add a little bit of body text", style = MaterialTheme.typography.bodyLarge)
      }
    }

    item {
      Spacer(modifier = Modifier.height(6.dp))
      Text("Font Combinations", style = MaterialTheme.typography.titleSmall)
    }

    items(TemplatesCatalog.fontCombinations, key = { it.id }) { combo ->
      Card(
        onClick = { onAddFontCombination(combo) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(text = combo.name, style = MaterialTheme.typography.titleSmall)
          Text(
            text = combo.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun UploadsTabContent(
  uploadedPaths: List<String>,
  onPickImage: () -> Unit,
  onInsertPath: (String) -> Unit,
  buttonLabel: String,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Button(
        onClick = onPickImage,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("upload_pick_image_button"),
      ) {
        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(buttonLabel, style = MaterialTheme.typography.titleSmall)
      }
    }

    if (uploadedPaths.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              Icons.Rounded.CloudUpload,
              contentDescription = null,
              tint = TealPrimary,
              modifier = Modifier.size(32.dp),
            )
            Text("No uploaded media yet", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "Images picked from your device are saved locally in Uploads for quick reuse.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      item { Text("Your Uploaded Images", style = MaterialTheme.typography.titleSmall) }
      items(uploadedPaths.chunked(2)) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { path ->
            UploadedThumbCard(
              path = path,
              onClick = { onInsertPath(path) },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun UploadedThumbCard(
  path: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val thumb = rememberDecodedImageBitmap(path, maxDim = 320)

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = modifier.height(110.dp),
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      val bmp = thumb
      if (bmp != null) {
        Image(
          bitmap = bmp,
          contentDescription = "Uploaded image",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        Icon(
          Icons.Rounded.PhotoLibrary,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ProjectsTabContent(
  currentDesignId: String,
  designs: List<DesignDocument>,
  onSwitchDesign: (String) -> Unit,
) {
  var filterFolder by remember { mutableStateOf("All") }
  val folders = remember(designs) { listOf("All") + designs.map { it.folderName }.distinct() }
  val filtered =
    remember(designs, filterFolder) {
      if (filterFolder == "All") designs else designs.filter { it.folderName == filterFolder }
    }

  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(folders) { folder ->
          FilterChip(
            selected = filterFolder == folder,
            onClick = { filterFolder = folder },
            label = { Text(folder) },
          )
        }
      }
    }
    items(filtered, key = { it.id }) { doc ->
      val isCurrent = doc.id == currentDesignId
      Card(
        onClick = { if (!isCurrent) onSwitchDesign(doc.id) },
        shape = RoundedCornerShape(14.dp),
        colors =
          CardDefaults.cardColors(
            containerColor =
              if (isCurrent) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant
          ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val ratio = doc.widthPx.toFloat() / doc.heightPx.toFloat()
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
          ) {
            ArtboardPreview(
              page = doc.activePage,
              artboardWidthPx = doc.widthPx,
              artboardHeightPx = doc.heightPx,
              modifier = Modifier.aspectRatio(ratio.coerceIn(0.5f, 2f)),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = doc.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              if (doc.isStarred) {
                Icon(
                  Icons.Rounded.Star,
                  contentDescription = "Starred",
                  tint = Color(0xFFF59E0B),
                  modifier = Modifier.size(14.dp),
                )
              }
            }
            Text(
              text = "${doc.widthPx}×${doc.heightPx} • ${doc.folderName}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
