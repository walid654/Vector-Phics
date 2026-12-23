package com.example.ui.editor

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Interests
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoFixNormal
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.JoinFull
import androidx.compose.material.icons.rounded.LineWeight
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Comment
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Note
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AdCreativePreset
import com.example.ai.ImageAspectOption
import com.example.data.catalog.CatalogItem
import com.example.data.catalog.ElementsCatalog
import com.example.data.catalog.ElementsCategory
import com.example.data.catalog.FontCombination
import com.example.data.catalog.TemplatesCatalog
import com.example.data.catalog.VectorIconEntry
import com.example.data.firebase.isFirebaseConfigured
import com.example.model.CustomFontEntry
import com.example.model.DesignDocument
import com.example.model.FontFamilyGroup
import com.example.model.ShapeCategory
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioFonts
import com.example.model.StudioToolMode
import com.example.model.parseHexColor
import com.example.ui.components.ArtboardPreview
import com.example.ui.components.drawVectorShape
import com.example.ui.components.rememberDecodedImageBitmap
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalStudioPalette
import com.example.ui.theme.StitchPageBgSwatchHexes
import com.example.ui.theme.StudioCyan
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioSwatchHexes
import com.example.ui.theme.StudioViolet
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
  val palette = LocalStudioPalette.current
  val isDrawingOrColorActive =
    uiState.isDrawingMode || uiState.activeToolMode == StudioToolMode.FILL_TOOL

  Surface(
    color = palette.drawerBg,
    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    shadowElevation = 10.dp,
    tonalElevation = 0.dp,
    modifier =
      modifier
        .fillMaxWidth()
        .border(1.dp, palette.drawerCardBorder, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
        .testTag("tools_slide_up_dock"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Subtle top handle bar
      Box(
        modifier =
          Modifier.padding(top = 8.dp, bottom = 4.dp)
            .width(36.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(palette.textSecondary.copy(alpha = 0.35f))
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
                    Modifier.minimumInteractiveComponentSize()
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(parseHexColor(hex))
                      .border(
                        width = if (sel) 2.5.dp else 1.dp,
                        color = if (sel) IndigoDeep else MaterialTheme.colorScheme.outline,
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

      // Horizontal scrollable toolset matching Images 5 & 6
      val visibleTools = remember {
        StudioToolMode.entries.filter {
          it != StudioToolMode.CURVATURE &&
            it != StudioToolMode.TABLE_TOOL &&
            it != StudioToolMode.STICKY_NOTE
        }
      }
      LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items(visibleTools) { tool ->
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
    StudioToolMode.ADD_ANCHOR_POINT -> Icons.Rounded.AddBox
    StudioToolMode.DELETE_ANCHOR_POINT -> Icons.Rounded.DeleteOutline
    StudioToolMode.ANCHOR_POINT -> Icons.Rounded.Gesture
    StudioToolMode.CURVATURE -> Icons.Rounded.Gesture
    StudioToolMode.TEXT_TOOL,
    StudioToolMode.AREA_TYPE_TOOL,
    StudioToolMode.TYPE_ON_PATH_TOOL,
    StudioToolMode.VERTICAL_TYPE_TOOL,
    StudioToolMode.VERTICAL_AREA_TYPE_TOOL,
    StudioToolMode.VERTICAL_TYPE_ON_PATH_TOOL,
    StudioToolMode.TOUCH_TYPE_TOOL -> Icons.Rounded.Title
    StudioToolMode.LINE_TOOL -> Icons.AutoMirrored.Rounded.TrendingFlat
    StudioToolMode.SHAPE_TOOL -> Icons.Rounded.Category
    StudioToolMode.PAINT_BRUSH -> Icons.Rounded.Brush
    StudioToolMode.PENCIL -> Icons.Rounded.Edit
    StudioToolMode.ERASER -> Icons.Rounded.AutoFixNormal
    StudioToolMode.ROTATE_TOOL -> Icons.Rounded.RotateRight
    StudioToolMode.REFLECT_TOOL -> Icons.Rounded.RotateRight
    StudioToolMode.STICKY_NOTE -> Icons.Rounded.Note
    StudioToolMode.GRADIENT_TOOL -> Icons.Rounded.Gradient
    StudioToolMode.FILL_TOOL -> Icons.Rounded.FormatColorFill
    StudioToolMode.RULER_TOOL -> Icons.Rounded.Straighten
    StudioToolMode.HAND_PAN -> Icons.Rounded.OpenWith
    StudioToolMode.TABLE_TOOL -> Icons.Rounded.TableChart
    StudioToolMode.MAGIC_WAND -> Icons.Rounded.AutoFixHigh
    StudioToolMode.WIDTH_TOOL -> Icons.Rounded.LineWeight
    StudioToolMode.WARP_TOOL,
    StudioToolMode.TWIRL_TOOL,
    StudioToolMode.PUCKER_TOOL,
    StudioToolMode.BLOAT_TOOL,
    StudioToolMode.SCALLOP_TOOL,
    StudioToolMode.CRYSTALLIZE_TOOL,
    StudioToolMode.WRINKLE_TOOL -> Icons.Rounded.Gesture
    StudioToolMode.SHAPE_BUILDER -> Icons.Rounded.JoinFull
    StudioToolMode.EYEDROPPER -> Icons.Rounded.Colorize
  }

@Composable
internal fun studioToolTint(mode: StudioToolMode): Color =
  when (mode) {
    StudioToolMode.SELECT,
    StudioToolMode.DIRECT_SELECT,
    StudioToolMode.GRADIENT_TOOL,
    StudioToolMode.FILL_TOOL,
    StudioToolMode.EYEDROPPER,
    StudioToolMode.SHAPE_BUILDER -> IndigoDeep
    StudioToolMode.PEN,
    StudioToolMode.ADD_ANCHOR_POINT,
    StudioToolMode.DELETE_ANCHOR_POINT,
    StudioToolMode.ANCHOR_POINT,
    StudioToolMode.CURVATURE,
    StudioToolMode.TEXT_TOOL,
    StudioToolMode.AREA_TYPE_TOOL,
    StudioToolMode.TYPE_ON_PATH_TOOL,
    StudioToolMode.VERTICAL_TYPE_TOOL,
    StudioToolMode.VERTICAL_AREA_TYPE_TOOL,
    StudioToolMode.VERTICAL_TYPE_ON_PATH_TOOL,
    StudioToolMode.TOUCH_TYPE_TOOL,
    StudioToolMode.PAINT_BRUSH,
    StudioToolMode.PENCIL,
    StudioToolMode.MAGIC_WAND,
    StudioToolMode.WIDTH_TOOL,
    StudioToolMode.WARP_TOOL,
    StudioToolMode.TWIRL_TOOL,
    StudioToolMode.PUCKER_TOOL,
    StudioToolMode.BLOAT_TOOL,
    StudioToolMode.SCALLOP_TOOL,
    StudioToolMode.CRYSTALLIZE_TOOL,
    StudioToolMode.WRINKLE_TOOL -> ElectricIndigo
    else -> MaterialTheme.colorScheme.onSurface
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
  onAddTextPreset: (String, String, Float, Boolean, String, Boolean) -> Unit,
  onAddFontCombination: (FontCombination) -> Unit,
  onImportCustomFont: (Boolean) -> Unit = {},
  onImportVectorFile: () -> Unit = {},
  onPickGalleryImage: () -> Unit,
  onAddUploadedImage: (String) -> Unit,
  onSwitchDesign: (String) -> Unit,
  onInsertSampleGraphic: () -> Unit = {},
  onRenameClick: () -> Unit = {},
  onCreateNewDesign: () -> Unit = {},
  onMakeCopy: () -> Unit = {},
  onOpenResize: () -> Unit = {},
  onToggleGrid: () -> Unit = {},
  onToggleSnap: () -> Unit = {},
  onSaveNow: () -> Unit = {},
  onToggleOffline: () -> Unit = {},
  onToggleStar: () -> Unit = {},
  onMoveToFolder: (String) -> Unit = {},
  onOpenDownload: () -> Unit = {},
  onOpenShare: () -> Unit = {},
  onOpenVersionHistory: () -> Unit = {},
  onMoveToTrash: () -> Unit = {},
  onToggleHighContrastGuides: () -> Unit = {},
  onViewAllComments: () -> Unit = {},
  onOpenFindAndReplace: () -> Unit = {},
  onOpenAnalytics: () -> Unit = {},
  onOpenHelp: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  Column(modifier = modifier.fillMaxSize().background(palette.drawerBg)) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.width(40.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(palette.textSecondary.copy(alpha = 0.35f))
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = activeTab.label,
        style = MaterialTheme.typography.headlineMedium,
        color = palette.textPrimary,
      )
      Surface(
        onClick = onClose,
        shape = CircleShape,
        color = palette.editorWorkspace,
        modifier = Modifier.minimumInteractiveComponentSize().size(32.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.Rounded.Close,
            contentDescription = "Close panel",
            tint = palette.textPrimary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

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
            color = palette.textSecondary,
          )
        }
      EditorToolTab.TEXT ->
        TextTabContent(
          customFonts = uiState.customFonts,
          onAddTextPreset = onAddTextPreset,
          onAddFontCombination = onAddFontCombination,
          onImportCustomFont = onImportCustomFont,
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
      EditorToolTab.IMPORT ->
        ImportTabContent(
          design = uiState.design,
          uiState = uiState,
          onClose = onClose,
          onPickGalleryImage = onPickGalleryImage,
          onInsertSampleGraphic = onInsertSampleGraphic,
          onImportCustomFont = onImportCustomFont,
          onImportVectorFile = onImportVectorFile,
          onAddUploadedImage = onAddUploadedImage,
          onRenameClick = onRenameClick,
          onCreateNewDesign = onCreateNewDesign,
          onMakeCopy = onMakeCopy,
          onOpenResize = onOpenResize,
          onToggleGrid = onToggleGrid,
          onToggleSnap = onToggleSnap,
          onSaveNow = onSaveNow,
          onToggleOffline = onToggleOffline,
          onToggleStar = onToggleStar,
          onMoveToFolder = onMoveToFolder,
          onOpenDownload = onOpenDownload,
          onOpenShare = onOpenShare,
          onOpenVersionHistory = onOpenVersionHistory,
          onMoveToTrash = onMoveToTrash,
          onToggleHighContrastGuides = onToggleHighContrastGuides,
          onViewAllComments = onViewAllComments,
          onOpenFindAndReplace = onOpenFindAndReplace,
          onOpenAnalytics = onOpenAnalytics,
          onOpenHelp = onOpenHelp,
        )
      EditorToolTab.TOOLS ->
        Box(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Use the Tools popup bar to switch between Select, Pen, Curvature, Brush, Eraser, Gradient, Rulers, Hand, and Table.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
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
  var shapeCategoryDrilldown by remember { mutableStateOf<ShapeCategory?>(null) }
  var graphicsSubTab by remember { mutableStateOf("icons") }
  var showAiGenerator by remember { mutableStateOf(false) }
  var aiMode by remember { mutableStateOf("image") }
  var aiPrompt by remember { mutableStateOf("") }
  var aiStyle by remember { mutableStateOf("Flat") }
  var aiAdPreset by remember { mutableStateOf(AdCreativePreset.PRODUCT_HERO) }
  var aiAspectOption by remember { mutableStateOf(ImageAspectOption.SQUARE_1_1) }
  var activeColorHex by remember { mutableStateOf("#4F46E5") }
  var shapeTintHex by remember { mutableStateOf("#B4B4B4") }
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
      is CatalogItem.ShapeItem -> onAddShape(item.shapeKind, shapeTintHex)
      is CatalogItem.FrameItem -> onAddFrameShape(item.shapeKind)
      is CatalogItem.GridPresetItem -> onAddPhotoGrid(item)
      is CatalogItem.TablePresetItem -> onAddTable(item.rows, item.cols, item.defaultCells)
      is CatalogItem.GraphicPresetItem -> onAddCatalogGraphic(item, activeColorHex)
    }
  }

  val palette = LocalStudioPalette.current
  val focusManager = LocalFocusManager.current
  Column(modifier = Modifier.fillMaxSize()) {
    // Top Pill Search bar + Solid Indigo "Generate" pill button matching Stitch Elements sheet
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = {
          searchQuery = it
          if (it.isNotBlank()) selectedCategory = null
        },
        placeholder = {
          Text(
            "Search icons, shapes...",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            Icons.Rounded.Search,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(18.dp),
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { searchQuery = "" },
              modifier = Modifier.minimumInteractiveComponentSize().size(28.dp),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
            }
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        shape = RoundedCornerShape(999.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = palette.editorWorkspace,
            unfocusedContainerColor = palette.editorWorkspace,
            focusedBorderColor = ElectricIndigo,
            unfocusedBorderColor = palette.homeCardBorder,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
          ),
        modifier = Modifier.weight(1f).testTag("elements_search_input"),
      )

      Surface(
        onClick = {
          showAiGenerator = !showAiGenerator
          if (showAiGenerator && aiPrompt.isBlank() && searchQuery.isNotBlank()) {
            aiPrompt = searchQuery
          }
        },
        shape = RoundedCornerShape(999.dp),
        color = IndigoDeep,
        modifier = Modifier.height(48.dp).testTag("elements_generate_ai_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            Icons.Rounded.AutoAwesome,
            contentDescription = "Generate icon with AI",
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Generate",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
          )
        }
      }
    }

    if (searchQuery.isBlank() && selectedCategory == ElementsCategory.SHAPES) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = {
              if (shapeCategoryDrilldown != null) shapeCategoryDrilldown = null
              else selectedCategory = null
            },
            modifier = Modifier.size(48.dp).testTag("elements_back_to_categories"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
          Text(
            text = shapeCategoryDrilldown?.title ?: "Shapes",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
        }
        val countLabel =
          shapeCategoryDrilldown?.let { cat ->
            "${ShapeKind.entries.count { it.category == cat }} items"
          } ?: "5 shapes • 5 lines"
        Text(
          text = countLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(listOf("#B4B4B4", "#4F46E5", "#CBD5E1", "#FB7185", "#0F172A", "#10B981", "#F59E0B", "#0EA5E9", "#EC4899")) { hex ->
          val sel = hex.equals(shapeTintHex, true)
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(30.dp)
                .clip(CircleShape)
                .background(parseHexColor(hex))
                .border(
                  width = if (sel) 2.5.dp else 1.dp,
                  color = if (sel) ElectricIndigo else MaterialTheme.colorScheme.outline,
                  shape = CircleShape,
                )
                .clickable { shapeTintHex = hex }
          )
        }
      }
      CategorizedShapePickerContent(
        selectedKind = null,
        previewColorHex = shapeTintHex,
        drilldownCategory = shapeCategoryDrilldown,
        onDrilldownCategory = { shapeCategoryDrilldown = it },
        onSelectShape = { kind -> onAddShape(kind, shapeTintHex) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    } else {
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
                shapeTintHex = shapeTintHex,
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
                      Modifier.minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                          width = if (sel) 2.5.dp else 1.dp,
                          color = if (sel) ElectricIndigo else MaterialTheme.colorScheme.outline,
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
            val currentSwatchHex = if (cat == ElementsCategory.SHAPES) shapeTintHex else activeColorHex
            val swatchOptions =
              if (cat == ElementsCategory.SHAPES) {
                listOf("#B4B4B4", "#4F46E5", "#CBD5E1", "#FB7185", "#0F172A", "#10B981", "#F59E0B", "#0EA5E9", "#EC4899")
              } else {
                listOf("#4F46E5", "#CBD5E1", "#FB7185", "#0F172A", "#10B981", "#F59E0B", "#0EA5E9", "#EC4899")
              }
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(swatchOptions) { hex ->
                  val sel = hex.equals(currentSwatchHex, true)
                  Box(
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(
                          width = if (sel) 2.5.dp else 1.dp,
                          color = if (sel) ElectricIndigo else MaterialTheme.colorScheme.outline,
                          shape = CircleShape,
                        )
                        .clickable {
                          if (cat == ElementsCategory.SHAPES) shapeTintHex = hex
                          else activeColorHex = hex
                        }
                  )
                }
              }
            }
          }

          items(catItems.chunked(3)) { rowItems ->
            CatalogItemsRow(
              rowItems = rowItems,
              tintHex = activeColorHex,
              shapeTintHex = shapeTintHex,
              onSelectItem = onInsertCatalogItem,
            )
          }
        }
      } else {
        // Default Home: 3x4 Grid of 12 Uniform Soft-Indigo Cards matching Stitch Elements Sheet
        item {
          Text(
            text = "Browse categories",
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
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
          HorizontalDivider(color = palette.homeCardBorder)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Page Background",
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
          )
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StitchPageBgSwatchHexes) { hex ->
              val sel = hex.equals(currentBgHex, ignoreCase = true)
              val isIndigoTintSwatch = hex.equals("#EEF2FF", ignoreCase = true)
              val isElectricIndigoSwatch = hex.equals("#6366F1", ignoreCase = true)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                      width = if (sel) 2.dp else 1.dp,
                      color =
                        when {
                          sel -> ElectricIndigo
                          isIndigoTintSwatch -> IndigoBorder
                          isElectricIndigoSwatch -> IndigoDeep
                          else -> MaterialTheme.colorScheme.outline
                        },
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
  val context = LocalContext.current
  val firebaseConfigured = remember(context) { isFirebaseConfigured(context) }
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

      if (!firebaseConfigured && !isImageMode) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
          modifier = Modifier.fillMaxWidth().testTag("ai_icon_firebase_notice"),
        ) {
          Text(
            text = "Gemini AI icon features require Firebase. Sample placeholder icons are shown until Firebase is enabled.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(10.dp),
          )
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
  val palette = LocalStudioPalette.current
  val icon = remember(category) { elementsCategoryIcon(category) }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = if (palette.isDark) palette.homeCard else IndigoCard,
    modifier =
      modifier
        .heightIn(min = 76.dp)
        .border(
          width = 1.dp,
          color = if (palette.isDark) palette.homeCardBorder else IndigoBorder,
          shape = RoundedCornerShape(16.dp),
        ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (palette.isDark) ElectricIndigo else IndigoDeep,
        modifier = Modifier.size(26.dp),
      )
      Text(
        text = category.title,
        style = MaterialTheme.typography.labelMedium,
        color = palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

private fun elementsCategoryIcon(category: ElementsCategory): ImageVector =
  when (category) {
    ElementsCategory.SHAPES -> Icons.Outlined.Category
    ElementsCategory.GRAPHICS -> Icons.Outlined.Draw
    ElementsCategory.THREED -> Icons.Outlined.ViewInAr
    ElementsCategory.ICONS -> Icons.Outlined.Interests
    ElementsCategory.SOCIAL -> Icons.Outlined.Share
    ElementsCategory.FRAMES -> Icons.Outlined.CropFree
    ElementsCategory.GRIDS -> Icons.Outlined.GridView
    ElementsCategory.STICKERS -> Icons.Outlined.Sell
    ElementsCategory.CHARTS -> Icons.Outlined.BarChart
    ElementsCategory.TABLES -> Icons.Outlined.TableChart
    ElementsCategory.PHOTOS -> Icons.Outlined.Image
    ElementsCategory.MOCKUPS -> Icons.Outlined.Devices
  }

@Composable
private fun CatalogItemsRow(
  rowItems: List<CatalogItem>,
  tintHex: String,
  shapeTintHex: String = "#B4B4B4",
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
          CatalogItemPreview(
            item = item,
            tintHex = if (item is CatalogItem.ShapeItem) shapeTintHex else tintHex,
            modifier = Modifier.size(48.dp),
          )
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
  customFonts: List<CustomFontEntry>,
  onAddTextPreset: (String, String, Float, Boolean, String, Boolean) -> Unit,
  onAddFontCombination: (FontCombination) -> Unit,
  onImportCustomFont: (Boolean) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val context = LocalContext.current
  var selectedLanguage by remember { mutableStateOf("en") }
  var searchQuery by remember { mutableStateOf("") }
  var expandedGroupName by remember { mutableStateOf<String?>(null) }
  val isBanglaTab = selectedLanguage == "bn"
  val trimmedQuery = searchQuery.trim().lowercase()
  val filteredCustomFonts =
    remember(customFonts, isBanglaTab) {
      customFonts.filter { it.isBangla == isBanglaTab }
    }
  val searchedCustomFonts =
    remember(customFonts, trimmedQuery) {
      if (trimmedQuery.isEmpty()) emptyList()
      else customFonts.filter { it.displayName.lowercase().contains(trimmedQuery) }
    }
  val searchedStudioFonts =
    remember(trimmedQuery) {
      if (trimmedQuery.isEmpty()) emptyList()
      else StudioFonts.all.filter {
        it.displayName.lowercase().contains(trimmedQuery) ||
          it.familyGroupName.lowercase().contains(trimmedQuery) ||
          it.key.lowercase().contains(trimmedQuery)
      }
    }
  val bundledEnglishGroups = remember { StudioFonts.groupFamilies(StudioFonts.all.filter { !it.isBangla }) }
  val bundledBanglaGroups = remember { StudioFonts.groupFamilies(StudioFonts.all.filter { it.showInBanglaTab }) }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Top "Search fonts" bar (matches Canva Text drawer)
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search fonts", style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricIndigo,
            unfocusedBorderColor = palette.homeCardBorder,
            focusedContainerColor = palette.editorWorkspace,
            unfocusedContainerColor = palette.editorWorkspace,
          ),
        modifier = Modifier.fillMaxWidth().testTag("text_drawer_font_search"),
      )
    }

    if (trimmedQuery.isNotEmpty()) {
      if (searchedCustomFonts.isNotEmpty()) {
        item {
          Text(
            text = "Uploaded Fonts (${searchedCustomFonts.size})",
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
          )
        }
        items(searchedCustomFonts, key = { "search_cf_${it.key}" }) { fontEntry ->
          val resolvedFamily = remember(fontEntry.key) { StudioFonts.resolveComposeFontFamily(context, fontEntry.key) }
          Surface(
            onClick = {
              onAddTextPreset(
                fontEntry.displayName,
                if (fontEntry.isBangla) "সোনার বাংলা" else "Sample Text",
                56f,
                false,
                fontEntry.key,
                false,
              )
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(fontEntry.displayName, fontFamily = resolvedFamily, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
              Text(if (fontEntry.isBangla) "বাংলা" else "English", style = MaterialTheme.typography.labelSmall, color = IndigoDeep)
            }
          }
        }
      }
      if (searchedStudioFonts.isNotEmpty()) {
        item {
          Text(
            text = "Fonts (${searchedStudioFonts.size})",
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary,
          )
        }
        items(searchedStudioFonts, key = { "search_sf_${it.key}" }) { opt ->
          Surface(
            onClick = {
              onAddTextPreset(
                opt.displayName.replace(" (বাংলা)", ""),
                if (opt.isBangla) "সোনার বাংলা" else "Add a heading",
                58f,
                false,
                opt.key,
                false,
              )
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(opt.displayName, fontFamily = opt.fontFamily, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
              Text(if (opt.isBangla) "ক খ গ" else "Aa Bb", fontFamily = opt.fontFamily, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            }
          }
        }
      }
      if (searchedCustomFonts.isEmpty() && searchedStudioFonts.isEmpty()) {
        item {
          Text(
            text = "No fonts match \"$searchQuery\"",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.padding(vertical = 8.dp),
          )
        }
      }
    }

    // Top Language Tabs: "English" (left) and "বাংলা" (right)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val enSelected = selectedLanguage == "en"
        Surface(
          onClick = { selectedLanguage = "en" },
          shape = RoundedCornerShape(12.dp),
          color =
            if (enSelected) IndigoDeep
            else if (palette.isDark) palette.homeCard
            else IndigoCard,
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .then(
                if (enSelected) Modifier
                else Modifier.border(1.dp, ElectricIndigo, RoundedCornerShape(12.dp))
              )
              .testTag("text_tab_english"),
        ) {
          Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "English",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color =
                if (enSelected) Color.White
                else if (palette.isDark) IndigoSoft
                else IndigoDeep,
              maxLines = 1,
            )
          }
        }

        val bnSelected = selectedLanguage == "bn"
        Surface(
          onClick = { selectedLanguage = "bn" },
          shape = RoundedCornerShape(12.dp),
          color =
            if (bnSelected) IndigoDeep
            else if (palette.isDark) palette.homeCard
            else IndigoCard,
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .then(
                if (bnSelected) Modifier
                else Modifier.border(1.dp, ElectricIndigo, RoundedCornerShape(12.dp))
              )
              .testTag("text_tab_bangla"),
        ) {
          Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "বাংলা",
              fontFamily = HindSiliguriFontFamily,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color =
                if (bnSelected) Color.White
                else if (palette.isDark) IndigoSoft
                else IndigoDeep,
              maxLines = 1,
            )
          }
        }
      }
    }

    // Dedicated Upload Font Card (English in English tab, Bangla in বাংলা tab)
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (palette.isDark) palette.homeCard else IndigoTint,
        modifier =
          Modifier.fillMaxWidth()
            .border(
              1.dp,
              if (palette.isDark) palette.homeCardBorder else IndigoBorder,
              RoundedCornerShape(16.dp),
            ),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = if (isBanglaTab) "ফন্ট আপলোড" else "Upload Font",
                fontFamily = if (isBanglaTab) HindSiliguriFontFamily else null,
                style = MaterialTheme.typography.titleSmall,
                color = if (palette.isDark) palette.textPrimary else Color(0xFF1E1B4B),
              )
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (palette.isDark) palette.subtleSurface else Color.White,
                modifier =
                  Modifier.border(
                    1.dp,
                    if (palette.isDark) palette.homeCardBorder else IndigoBorder,
                    RoundedCornerShape(999.dp),
                  ),
              ) {
                Text(
                  text = "TTF • OTF • WOFF",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (palette.isDark) IndigoSoft else IndigoDeep,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text =
                if (isBanglaTab) "ডাউনলোড করা বাংলা ফন্ট ইমপোর্ট করুন"
                else "Import downloaded English fonts",
              fontFamily = if (isBanglaTab) HindSiliguriFontFamily else null,
              style = MaterialTheme.typography.bodySmall,
              color = if (palette.isDark) palette.textSecondary else Color(0xFF1E1B4B),
            )
          }
          Surface(
            onClick = { onImportCustomFont(isBanglaTab) },
            shape = RoundedCornerShape(999.dp),
            color = IndigoDeep,
            modifier =
              Modifier.heightIn(min = 48.dp)
                .testTag(if (isBanglaTab) "upload_bangla_font_button" else "upload_custom_font_button"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
              Text(
                text = if (isBanglaTab) "ফন্ট আপলোড" else "Upload Font",
                fontFamily = if (isBanglaTab) HindSiliguriFontFamily else null,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    // Uploaded custom fonts filtered strictly to active tab language
    if (filteredCustomFonts.isNotEmpty()) {
      item {
        Text(
          text =
            if (isBanglaTab) "আপলোড করা বাংলা ফন্ট (${filteredCustomFonts.size})"
            else "Uploaded English Fonts (${filteredCustomFonts.size})",
          fontFamily = if (isBanglaTab) HindSiliguriFontFamily else null,
          style = MaterialTheme.typography.labelMedium,
          color = palette.textSecondary,
        )
      }
      items(filteredCustomFonts.chunked(2), key = { row -> "cf_${selectedLanguage}_${row.first().key}" }) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          pair.forEach { fontEntry ->
            val resolvedFamily = remember(fontEntry.key) { StudioFonts.resolveComposeFontFamily(context, fontEntry.key) }
            Surface(
              onClick = {
                onAddTextPreset(
                  fontEntry.displayName,
                  if (isBanglaTab) "সোনার বাংলা" else "Sample Text",
                  56f,
                  false,
                  fontEntry.key,
                  false,
                )
              },
              shape = RoundedCornerShape(12.dp),
              color = palette.editorWorkspace,
              modifier =
                Modifier.weight(1f)
                  .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                  .testTag("custom_font_card_${fontEntry.displayName}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = if (isBanglaTab) "সোনার বাংলা" else "Abc Xyz",
                  fontFamily = resolvedFamily,
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = fontEntry.displayName,
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
      }
    }

    if (!isBanglaTab) {
      // English Default Text Styles + Text Box
      item {
        Text(
          text = "Default English text styles",
          style = MaterialTheme.typography.labelMedium,
          color = palette.textSecondary,
        )
      }
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            onClick = {
              onAddTextPreset("Heading", "Add a heading", 76f, true, "plus_jakarta_sans", false)
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                .testTag("add_heading_button"),
          ) {
            Box(
              contentAlignment = Alignment.CenterStart,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = "Add a heading",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
              )
            }
          }
          Surface(
            onClick = {
              onAddTextPreset("Subheading", "Add a subheading", 46f, true, "plus_jakarta_sans", false)
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                .testTag("add_subheading_button"),
          ) {
            Box(
              contentAlignment = Alignment.CenterStart,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = "Add a subheading",
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary,
              )
            }
          }
          Surface(
            onClick = {
              onAddTextPreset(
                "Body Text",
                "Add a little bit of body text",
                30f,
                false,
                "plus_jakarta_sans",
                false,
              )
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                .testTag("add_body_text_button"),
          ) {
            Box(
              contentAlignment = Alignment.CenterStart,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = "Add a little bit of body text",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
            }
          }
          Surface(
            onClick = {
              onAddTextPreset("Text Box", "Your text here", 36f, false, "plus_jakarta_sans", true)
            },
            shape = RoundedCornerShape(12.dp),
            color = if (palette.isDark) palette.homeCard else IndigoCard,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, if (palette.isDark) palette.homeCardBorder else IndigoBorder, RoundedCornerShape(12.dp))
                .testTag("add_text_box_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
              Text(
                text = "T",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (palette.isDark) IndigoSoft else IndigoDeep,
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = "Add a text box",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (palette.isDark) IndigoSoft else IndigoDeep,
              )
            }
          }
        }
      }
      item {
        Text(
          text = "English Fonts (${bundledEnglishGroups.size})",
          style = MaterialTheme.typography.labelMedium,
          color = palette.textSecondary,
        )
      }
      bundledEnglishGroups.forEach { group ->
        val isExpanded = expandedGroupName == "en_${group.groupName}"
        item(key = "en_grp_${group.groupName}") {
          DrawerFontGroupItem(
            group = group,
            isBanglaSample = false,
            isExpanded = isExpanded,
            onToggleExpand = {
              expandedGroupName = if (isExpanded) null else "en_${group.groupName}"
            },
            onSelectVariant = { opt ->
              onAddTextPreset(
                opt.shortDisplayName,
                if (opt.isBangla) "সোনার বাংলা" else "Sample Text",
                56f,
                false,
                opt.key,
                false,
              )
            },
          )
        }
      }
    } else {
      // Bangla Default Text Styles + Text Box (exact mirror in Bangla)
      item {
        Text(
          text = "ডিফল্ট বাংলা টেক্সট স্টাইল",
          fontFamily = HindSiliguriFontFamily,
          style = MaterialTheme.typography.labelMedium,
          color = palette.textSecondary,
        )
      }
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            onClick = {
              onAddTextPreset("বাংলা হেডিং", "নতুন শিরোনাম", 72f, true, "baloo_da_2", false)
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                .testTag("add_bangla_heading_button"),
          ) {
            Box(
              contentAlignment = Alignment.CenterStart,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = "শিরোনাম যোগ করুন (হেডিং)",
                fontFamily = StudioFonts.find("baloo_da_2").fontFamily,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
            }
          }
          Surface(
            onClick = {
              onAddTextPreset("বাংলা উপশিরোনাম", "সুন্দর উপশিরোনাম", 46f, true, "hind_siliguri", false)
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                .testTag("add_bangla_subheading_button"),
          ) {
            Box(
              contentAlignment = Alignment.CenterStart,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = "উপশিরোনাম যোগ করুন (সাবহেডিং)",
                fontFamily = StudioFonts.find("hind_siliguri").fontFamily,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
              )
            }
          }
          Surface(
            onClick = {
              onAddTextPreset("বাংলা অনুচ্ছেদ", "আপনার লেখা এখানে যোগ করুন", 32f, false, "noto_sans_bengali", false)
            },
            shape = RoundedCornerShape(12.dp),
            color = palette.editorWorkspace,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(12.dp))
                .testTag("add_bangla_body_button"),
          ) {
            Box(
              contentAlignment = Alignment.CenterStart,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = "সাধারণ লেখা (বডি টেক্সট)",
                fontFamily = StudioFonts.find("noto_sans_bengali").fontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
            }
          }
          Surface(
            onClick = {
              onAddTextPreset("বাংলা টেক্সট বক্স", "আপনার লেখা লিখুন", 36f, false, "hind_siliguri", true)
            },
            shape = RoundedCornerShape(12.dp),
            color = if (palette.isDark) palette.homeCard else IndigoCard,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, if (palette.isDark) palette.homeCardBorder else IndigoBorder, RoundedCornerShape(12.dp))
                .testTag("add_bangla_text_box_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
              Text(
                text = "T",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (palette.isDark) IndigoSoft else IndigoDeep,
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = "টেক্সট বক্স যোগ করুন",
                fontFamily = HindSiliguriFontFamily,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (palette.isDark) IndigoSoft else IndigoDeep,
              )
            }
          }
        }
      }
      item {
        Text(
          text = "বাংলা ফন্ট (${bundledBanglaGroups.size})",
          fontFamily = HindSiliguriFontFamily,
          style = MaterialTheme.typography.labelMedium,
          color = palette.textSecondary,
        )
      }
      bundledBanglaGroups.forEach { group ->
        val isExpanded = expandedGroupName == "bn_${group.groupName}"
        item(key = "bn_grp_${group.groupName}") {
          DrawerFontGroupItem(
            group = group,
            isBanglaSample = true,
            isExpanded = isExpanded,
            onToggleExpand = {
              expandedGroupName = if (isExpanded) null else "bn_${group.groupName}"
            },
            onSelectVariant = { opt ->
              onAddTextPreset(
                opt.shortDisplayName,
                "আমার সোনার বাংলা",
                56f,
                false,
                opt.key,
                false,
              )
            },
          )
        }
      }
    }
  }
}

@Composable
private fun DrawerFontGroupItem(
  group: FontFamilyGroup,
  isBanglaSample: Boolean,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
  onSelectVariant: (com.example.model.FontOption) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val sampleText = if (isBanglaSample) "আমার সোনার বাংলা" else "Sample Text Aa"
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(palette.editorWorkspace)
        .border(
          width = if (isExpanded) 1.5.dp else 1.dp,
          color = if (isExpanded) ElectricIndigo else palette.homeCardBorder,
          shape = RoundedCornerShape(12.dp),
        ),
  ) {
    Surface(
      onClick = {
        if (group.isMultiVariant) onToggleExpand() else onSelectVariant(group.primary)
      },
      color = Color.Transparent,
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 56.dp)
          .testTag("drawer_font_${group.primary.key}"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (group.isMultiVariant) {
          Icon(
            imageVector =
              if (isExpanded) Icons.Rounded.KeyboardArrowDown
              else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = if (isExpanded) "Collapse styles" else "Expand styles",
            tint = if (isExpanded) IndigoDeep else palette.textSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = sampleText,
            fontFamily = group.primary.fontFamily,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              if (group.isMultiVariant) "${group.groupName} (${group.variants.size})"
              else group.groupName,
            style = MaterialTheme.typography.labelSmall,
            color = if (isExpanded) IndigoDeep else palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    if (group.isMultiVariant && isExpanded) {
      HorizontalDivider(color = palette.homeCardBorder.copy(alpha = 0.6f))
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        group.variants.forEach { variant ->
          Surface(
            onClick = { onSelectVariant(variant) },
            shape = RoundedCornerShape(9.dp),
            color = palette.homeCard,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .border(1.dp, palette.homeCardBorder, RoundedCornerShape(9.dp))
                .testTag("drawer_font_variant_${variant.key}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = variant.variantLabel ?: variant.shortDisplayName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
              )
              Text(
                text = if (isBanglaSample) "সোনার বাংলা" else "Abc Xyz",
                fontFamily = variant.fontFamily,
                style = MaterialTheme.typography.titleSmall,
                color = IndigoDeep,
                maxLines = 1,
              )
            }
          }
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
      Surface(
        onClick = { if (!isCurrent) onSwitchDesign(doc.id) },
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrent) IndigoCard else Color(0xFFF3F4F6),
        modifier =
          Modifier.fillMaxWidth()
            .border(
              width = 1.dp,
              color = if (isCurrent) ElectricIndigo else Color(0xFFE5E7EB),
              shape = RoundedCornerShape(14.dp),
            ),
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
                  tint = ElectricIndigo,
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

@Composable
private fun ImportTabContent(
  design: DesignDocument?,
  uiState: EditorUiState,
  onClose: () -> Unit,
  onPickGalleryImage: () -> Unit,
  onInsertSampleGraphic: () -> Unit,
  onImportCustomFont: (Boolean) -> Unit,
  onImportVectorFile: () -> Unit,
  onAddUploadedImage: (String) -> Unit,
  onRenameClick: () -> Unit,
  onCreateNewDesign: () -> Unit,
  onMakeCopy: () -> Unit,
  onOpenResize: () -> Unit,
  onToggleGrid: () -> Unit,
  onToggleSnap: () -> Unit,
  onSaveNow: () -> Unit,
  onToggleOffline: () -> Unit,
  onToggleStar: () -> Unit,
  onMoveToFolder: (String) -> Unit,
  onOpenDownload: () -> Unit,
  onOpenShare: () -> Unit,
  onOpenVersionHistory: () -> Unit,
  onMoveToTrash: () -> Unit,
  onToggleHighContrastGuides: () -> Unit,
  onViewAllComments: () -> Unit,
  onOpenFindAndReplace: () -> Unit,
  onOpenAnalytics: () -> Unit,
  onOpenHelp: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  var expandedSection by remember { mutableStateOf<String?>(null) }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Quick Import Actions (Media, Sample Graphic, Custom Font)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          onClick = {
            onClose()
            onPickGalleryImage()
          },
          shape = RoundedCornerShape(16.dp),
          color = IndigoDeep,
          modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("import_add_image_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              Icons.Rounded.AddPhotoAlternate,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Add Image",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color.White,
              maxLines = 1,
            )
          }
        }
        Surface(
          onClick = {
            onClose()
            onInsertSampleGraphic()
          },
          shape = RoundedCornerShape(16.dp),
          color = IndigoCard,
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 56.dp)
              .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp))
              .testTag("import_sample_photo_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = IndigoDeep,
              modifier = Modifier.size(19.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = "Sample Photo",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = IndigoDeep,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    item {
      Surface(
        onClick = { onImportCustomFont(false) },
        shape = RoundedCornerShape(14.dp),
        color = palette.editorWorkspace,
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.homeCardBorder, RoundedCornerShape(14.dp))
            .testTag("import_font_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(IndigoTint),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = IndigoDeep, modifier = Modifier.size(20.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Import Custom Font",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textPrimary,
            )
            Text(
              text = "TTF • OTF • WOFF font file",
              style = MaterialTheme.typography.labelSmall,
              color = palette.textSecondary,
            )
          }
        }
      }
    }

    item {
      Surface(
        onClick = {
          onClose()
          onImportVectorFile()
        },
        shape = RoundedCornerShape(14.dp),
        color = palette.editorWorkspace,
        modifier =
          Modifier.fillMaxWidth()
            .border(1.dp, palette.homeCardBorder, RoundedCornerShape(14.dp))
            .testTag("import_vector_file_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(TealAccent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = TealAccent, modifier = Modifier.size(20.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Import SVG / EPS",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textPrimary,
            )
            Text(
              text = "SVG • EPS editable vector (lossless reopen)",
              style = MaterialTheme.typography.labelSmall,
              color = palette.textSecondary,
            )
          }
        }
      }
    }

    if (uiState.uploadedImagePaths.isNotEmpty()) {
      item {
        Text(
          text = "Imported Media",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = palette.textSecondary,
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(uiState.uploadedImagePaths) { path ->
            UploadedThumbCard(
              path = path,
              onClick = {
                onAddUploadedImage(path)
                onClose()
              },
              modifier = Modifier.width(104.dp),
            )
          }
        }
      }
    }

    if (design != null) {
      item {
        HorizontalDivider(color = palette.homeCardBorder, modifier = Modifier.padding(vertical = 2.dp))
        Surface(
          onClick = {
            onClose()
            onRenameClick()
          },
          shape = RoundedCornerShape(14.dp),
          color = palette.editorWorkspace,
          modifier = Modifier.fillMaxWidth().border(1.dp, palette.homeCardBorder, RoundedCornerShape(14.dp)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = IndigoDeep, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${design.title} - ${design.presetName}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${design.folderName} • ${design.widthPx}×${design.heightPx}px",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(Icons.Rounded.Edit, contentDescription = "Rename design", tint = IndigoDeep, modifier = Modifier.size(18.dp))
          }
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = palette.editorSurface,
          modifier = Modifier.fillMaxWidth().border(1.dp, palette.homeCardBorder, RoundedCornerShape(16.dp)),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            ImportFileRowItem(Icons.Rounded.AddBox, "Create custom artboard") {
              onClose()
              onCreateNewDesign()
            }
            ImportFileRowItem(Icons.Rounded.ContentCopy, "Make a copy") {
              onClose()
              onMakeCopy()
            }
            ImportFileRowItem(Icons.Rounded.AspectRatio, "Resize artboard") {
              onClose()
              onOpenResize()
            }
            HorizontalDivider(color = palette.homeCardBorder)
            ImportFileRowItem(
              icon = Icons.Rounded.Straighten,
              title = "Rulers and guides",
              trailingChevron = true,
              onClick = { expandedSection = if (expandedSection == "rulers") null else "rulers" },
            )
            AnimatedVisibility(visible = expandedSection == "rulers") {
              Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Show rulers & grid", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                  Switch(
                    checked = uiState.showGrid,
                    onCheckedChange = { onToggleGrid() },
                    colors = SwitchDefaults.colors(checkedTrackColor = IndigoDeep, checkedThumbColor = Color.White),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Smart snap guides", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                  Switch(
                    checked = uiState.snapToGuides,
                    onCheckedChange = { onToggleSnap() },
                    colors = SwitchDefaults.colors(checkedTrackColor = IndigoDeep, checkedThumbColor = Color.White),
                  )
                }
              }
            }
            HorizontalDivider(color = palette.homeCardBorder)
            ImportFileRowItem(
              icon = Icons.Rounded.CloudDone,
              title = "Save",
              trailingText = uiState.saveStatusLabel,
              onClick = onSaveNow,
            )
            ImportFileRowItem(
              icon = Icons.Rounded.CloudDownload,
              title = "Make available offline",
              trailingText = if (design.isAvailableOffline) "Enabled" else null,
              onClick = onToggleOffline,
            )
            ImportFileRowItem(
              icon = if (design.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
              title = if (design.isStarred) "Starred" else "Star",
              iconTint = if (design.isStarred) IndigoDeep else palette.textPrimary,
              onClick = onToggleStar,
            )
            ImportFileRowItem(
              icon = Icons.Rounded.DriveFileMove,
              title = "Move",
              trailingText = design.folderName,
              onClick = { expandedSection = if (expandedSection == "move") null else "move" },
            )
            AnimatedVisibility(visible = expandedSection == "move") {
              LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(listOf("Your projects", "Social Posts", "Brand Kit", "Client Work")) { folder ->
                  AssistChip(
                    onClick = {
                      onMoveToFolder(folder)
                      expandedSection = null
                    },
                    label = { Text(folder) },
                  )
                }
              }
            }
            ImportFileRowItem(Icons.Rounded.Download, "Download") {
              onClose()
              onOpenDownload()
            }
            ImportFileRowItem(Icons.Rounded.PersonAdd, "Share") {
              onClose()
              onOpenShare()
            }
            ImportFileRowItem(
              icon = Icons.Rounded.History,
              title = "Version history",
              trailingText = "${uiState.versionCount} edits",
              onClick = {
                onClose()
                onOpenVersionHistory()
              },
            )
            HorizontalDivider(color = palette.homeCardBorder)
            ImportFileRowItem(
              icon = Icons.Rounded.AccessibilityNew,
              title = "Accessibility",
              trailingChevron = true,
              onClick = { expandedSection = if (expandedSection == "a11y") null else "a11y" },
            )
            AnimatedVisibility(visible = expandedSection == "a11y") {
              val altCount = design.activePage.elements.count { it.altText.isNotBlank() }
              Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("High-contrast guides", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                  Switch(
                    checked = uiState.highContrastGuides,
                    onCheckedChange = { onToggleHighContrastGuides() },
                    colors = SwitchDefaults.colors(checkedTrackColor = IndigoDeep, checkedThumbColor = Color.White),
                  )
                }
                Text(
                  text = "$altCount of ${design.elementCount} layers have alt text",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
              }
            }
            val commentCount = design.activePage.elements.count { it.comment.isNotBlank() }
            ImportFileRowItem(
              icon = Icons.Rounded.Comment,
              title = "View all comments",
              trailingText = if (commentCount > 0) "$commentCount" else null,
              onClick = {
                onClose()
                onViewAllComments()
              },
            )
            ImportFileRowItem(Icons.Rounded.FindReplace, "Find and replace text") {
              onClose()
              onOpenFindAndReplace()
            }
            ImportFileRowItem(Icons.Rounded.Analytics, "Analytics") {
              onClose()
              onOpenAnalytics()
            }
            ImportFileRowItem(
              icon = Icons.AutoMirrored.Rounded.HelpOutline,
              title = "Help",
              trailingChevron = true,
              onClick = {
                onClose()
                onOpenHelp()
              },
            )
            HorizontalDivider(color = palette.homeCardBorder)
            ImportFileRowItem(
              icon = Icons.Rounded.DeleteOutline,
              title = "Move to Trash",
              iconTint = MaterialTheme.colorScheme.error,
              onClick = {
                onClose()
                onMoveToTrash()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ImportFileRowItem(
  icon: ImageVector,
  title: String,
  trailingText: String? = null,
  trailingChevron: Boolean = false,
  iconTint: Color = LocalStudioPalette.current.textPrimary,
  onClick: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
      color = palette.textPrimary,
      modifier = Modifier.weight(1f),
    )
    if (!trailingText.isNullOrBlank()) {
      Text(
        text = trailingText,
        style = MaterialTheme.typography.labelSmall,
        color = palette.textSecondary,
      )
    }
    if (trailingChevron) {
      Icon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = palette.textSecondary,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
