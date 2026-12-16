package com.example.ui.photoeditor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Filter
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AdCreativePreset
import com.example.ai.NanoBananaImageStudio
import com.example.image.BackgroundRemovalEngine
import com.example.image.CropAspectPreset
import com.example.image.EnhancePreset
import com.example.image.ImageEnhancerEngine
import com.example.image.PhotoAdjustState
import com.example.image.PhotoEditEngine
import com.example.image.PhotoFilterPreset
import com.example.ui.components.rememberDecodedImageBitmap
import com.example.ui.theme.TealPrimary
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class PhotoEditorTab(val label: String, val icon: ImageVector) {
  ADJUST("Adjust", Icons.Rounded.Tune),
  FILTERS("Filters", Icons.Rounded.Filter),
  AI_EDIT("AI Edit", Icons.Rounded.AutoAwesome),
  TOOLS("Tools", Icons.Rounded.AutoFixHigh),
  CROP("Crop", Icons.Rounded.Crop),
}

private enum class AdjustField(val label: String, val min: Float, val max: Float) {
  BRIGHTNESS("Brightness", -100f, 100f),
  CONTRAST("Contrast", -100f, 100f),
  HIGHLIGHTS("Highlights", -100f, 100f),
  SHADOWS("Shadows", -100f, 100f),
  TEMPERATURE("Temp", -100f, 100f),
  TINT("Tint", -100f, 100f),
  SATURATION("Saturation", -100f, 100f),
  SHARPNESS("Sharpness", 0f, 100f),
  VIGNETTE("Vignette", 0f, 100f),
}

@Composable
fun PhotoEditorScreen(
  sourceImagePath: String,
  initialToolHint: String? = null,
  onClose: () -> Unit,
  onOpenInDesign: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var originalPath by remember(sourceImagePath) { mutableStateOf(sourceImagePath) }
  var workingPath by remember(sourceImagePath) { mutableStateOf(sourceImagePath) }
  var adjust by remember { mutableStateOf(PhotoAdjustState()) }
  var activeTab by remember {
    mutableStateOf(
      when (initialToolHint) {
        "ai_edit" -> PhotoEditorTab.AI_EDIT
        "bg_remover", "enhance" -> PhotoEditorTab.TOOLS
        else -> PhotoEditorTab.ADJUST
      }
    )
  }
  var activeAdjust by remember { mutableStateOf(AdjustField.BRIGHTNESS) }
  var aiPrompt by remember { mutableStateOf("") }
  var aiPreset by remember { mutableStateOf(AdCreativePreset.PRODUCT_HERO) }
  var aiEditError by remember { mutableStateOf<String?>(null) }
  var isComparingOriginal by remember { mutableStateOf(false) }
  var isProcessing by remember { mutableStateOf(false) }
  var processingLabel by remember { mutableStateOf("") }

  val workingBitmap = rememberDecodedImageBitmap(workingPath, maxDim = 1800)
  val originalBitmap =
    if (workingPath != originalPath) rememberDecodedImageBitmap(originalPath, maxDim = 1800)
    else workingBitmap
  val thumbBitmap =
    if (activeTab == PhotoEditorTab.FILTERS) rememberDecodedImageBitmap(workingPath, maxDim = 256)
    else null

  val composeFilter =
    remember(adjust, isComparingOriginal) {
      if (isComparingOriginal) null
      else ColorFilter.colorMatrix(ComposeColorMatrix(PhotoEditEngine.buildAndroidColorMatrix(adjust).array))
    }

  fun valueFor(field: AdjustField): Float =
    when (field) {
      AdjustField.TEMPERATURE -> adjust.temperature
      AdjustField.TINT -> adjust.tint
      AdjustField.BRIGHTNESS -> adjust.brightness
      AdjustField.CONTRAST -> adjust.contrast
      AdjustField.HIGHLIGHTS -> adjust.highlights
      AdjustField.SHADOWS -> adjust.shadows
      AdjustField.SATURATION -> adjust.saturation
      AdjustField.SHARPNESS -> adjust.sharpness
      AdjustField.VIGNETTE -> adjust.vignette
    }

  fun updateValue(field: AdjustField, v: Float) {
    adjust =
      when (field) {
        AdjustField.TEMPERATURE -> adjust.copy(temperature = v)
        AdjustField.TINT -> adjust.copy(tint = v)
        AdjustField.BRIGHTNESS -> adjust.copy(brightness = v)
        AdjustField.CONTRAST -> adjust.copy(contrast = v)
        AdjustField.HIGHLIGHTS -> adjust.copy(highlights = v)
        AdjustField.SHADOWS -> adjust.copy(shadows = v)
        AdjustField.SATURATION -> adjust.copy(saturation = v)
        AdjustField.SHARPNESS -> adjust.copy(sharpness = v)
        AdjustField.VIGNETTE -> adjust.copy(vignette = v)
      }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onClose,
              modifier = Modifier.testTag("photo_editor_close_btn"),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "Close photo editor")
            }
            Text(
              text = "Photo Editor",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            IconButton(
              onClick = {
                adjust = PhotoAdjustState()
                workingPath = originalPath
              },
              enabled = !isProcessing && (adjust.hasAnyEdit || workingPath != originalPath),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = "Reset edits")
            }

            IconButton(
              onClick = {
                if (isProcessing) return@IconButton
                scope.launch {
                  isProcessing = true
                  processingLabel = "Saving to Gallery…"
                  val rendered =
                    if (adjust.hasAnyEdit) {
                      PhotoEditEngine.renderEditedPhoto(context, workingPath, adjust).getOrElse { workingPath }
                    } else {
                      workingPath
                    }
                  PhotoEditEngine.savePhotoToDeviceGallery(context, rendered)
                    .onSuccess {
                      snackbarHostState.showSnackbar("Saved to Pictures/VectorPhics")
                    }
                    .onFailure { err ->
                      snackbarHostState.showSnackbar(err.localizedMessage ?: "Failed to save image")
                    }
                  isProcessing = false
                  processingLabel = ""
                }
              },
              enabled = !isProcessing,
              modifier = Modifier.testTag("photo_editor_save_btn"),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = "Save photo")
            }

            Button(
              onClick = {
                if (isProcessing) return@Button
                scope.launch {
                  isProcessing = true
                  processingLabel = "Preparing Design…"
                  val finalPath =
                    if (adjust.hasAnyEdit) {
                      PhotoEditEngine.renderEditedPhoto(context, workingPath, adjust).getOrElse { workingPath }
                    } else {
                      workingPath
                    }
                  isProcessing = false
                  processingLabel = ""
                  onOpenInDesign(finalPath)
                }
              },
              enabled = !isProcessing,
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
              modifier = Modifier.height(40.dp).testTag("photo_editor_use_design_btn"),
            ) {
              Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Use", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    },
    bottomBar = {
      Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          when (activeTab) {
            PhotoEditorTab.ADJUST -> {
              val curVal = valueFor(activeAdjust)
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${activeAdjust.label}: ${curVal.roundToInt()}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  )
                  TextButton(
                    onClick = { updateValue(activeAdjust, 0f) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp),
                  ) { Text("Reset", style = MaterialTheme.typography.labelMedium) }
                }

                Slider(
                  value = curVal,
                  onValueChange = { v -> updateValue(activeAdjust, v) },
                  valueRange = activeAdjust.min..activeAdjust.max,
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(AdjustField.entries) { field ->
                    val isSel = field == activeAdjust
                    val modified = valueFor(field) != 0f
                    Surface(
                      onClick = { activeAdjust = field },
                      shape = RoundedCornerShape(12.dp),
                      color =
                        when {
                          isSel -> TealPrimary.copy(alpha = 0.14f)
                          modified -> MaterialTheme.colorScheme.secondaryContainer
                          else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                      modifier =
                        Modifier.border(
                          width = if (isSel) 1.5.dp else 0.dp,
                          color = if (isSel) TealPrimary else Color.Transparent,
                          shape = RoundedCornerShape(12.dp),
                        ),
                    ) {
                      Text(
                        text = field.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      )
                    }
                  }
                }
              }
            }

            PhotoEditorTab.FILTERS -> {
              LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                items(PhotoFilterPreset.entries) { preset ->
                  val isSel = adjust.filterPreset == preset
                  val thumbAdjust = remember(preset) { PhotoAdjustState(filterPreset = preset) }
                  val thumbFilter =
                    remember(preset) {
                      ColorFilter.colorMatrix(
                        ComposeColorMatrix(PhotoEditEngine.buildAndroidColorMatrix(thumbAdjust).array)
                      )
                    }
                  Column(
                    modifier =
                      Modifier.width(74.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { adjust = adjust.copy(filterPreset = preset) }
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    if (thumbBitmap != null) {
                      Image(
                        bitmap = thumbBitmap,
                        contentDescription = preset.label,
                        contentScale = ContentScale.Crop,
                        colorFilter = thumbFilter,
                        modifier =
                          Modifier.size(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                              width = if (isSel) 2.5.dp else 1.dp,
                              color = if (isSel) TealPrimary else MaterialTheme.colorScheme.outlineVariant,
                              shape = RoundedCornerShape(10.dp),
                            ),
                      )
                    } else {
                      Box(
                        modifier =
                          Modifier.size(58.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                      )
                    }
                    Text(
                      text = preset.label,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            PhotoEditorTab.AI_EDIT -> {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = aiPrompt,
                  onValueChange = {
                    aiPrompt = it
                    aiEditError = null
                  },
                  label = { Text("Describe AI edit or ad creative look") },
                  placeholder = { Text("e.g. Luxury marble studio podium with warm light") },
                  singleLine = true,
                  enabled = !isProcessing,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth().testTag("photo_editor_ai_prompt_input"),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  items(AdCreativePreset.entries) { preset ->
                    FilterChip(
                      selected = aiPreset == preset,
                      onClick = { if (!isProcessing) aiPreset = preset },
                      label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                    )
                  }
                }

                if (!aiEditError.isNullOrBlank()) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth().testTag("photo_editor_ai_error"),
                  ) {
                    Row(
                      modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                      verticalAlignment = Alignment.Top,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = aiEditError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                      )
                      IconButton(onClick = { aiEditError = null }, modifier = Modifier.size(28.dp)) {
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

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = {
                      if (isProcessing) return@Button
                      scope.launch {
                        isProcessing = true
                        aiEditError = null
                        processingLabel = "Preparing AI edit (Free Fast AI)…"
                        NanoBananaImageStudio.editImage(
                          context = context,
                          sourceImagePath = workingPath,
                          instruction = aiPrompt,
                          preset = aiPreset,
                          engine = com.example.ai.ImageStudioEngine.FREE_FAST_CLOUD,
                          onStatusUpdate = { status -> processingLabel = status },
                        )
                          .onSuccess { res ->
                            workingPath = res.filePath
                            snackbarHostState.showSnackbar("AI Edit applied (${res.width}×${res.height})")
                          }
                          .onFailure { err ->
                            aiEditError = err.localizedMessage ?: "AI image editing failed."
                          }
                        isProcessing = false
                        processingLabel = ""
                      }
                    },
                    enabled = !isProcessing && aiPrompt.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("photo_editor_ai_apply_btn"),
                  ) {
                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Apply AI Edit", maxLines = 1)
                  }
                  if (workingPath != originalPath) {
                    OutlinedButton(
                      onClick = {
                        workingPath = originalPath
                        aiEditError = null
                      },
                      enabled = !isProcessing,
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.height(48.dp),
                    ) {
                      Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }

            PhotoEditorTab.TOOLS -> {
              Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Button(
                    onClick = {
                      if (isProcessing) return@Button
                      scope.launch {
                        isProcessing = true
                        processingLabel = "Removing Background…"
                        BackgroundRemovalEngine.removeBackground(context, workingPath)
                          .onSuccess { res ->
                            workingPath = res.cutoutFilePath
                            snackbarHostState.showSnackbar("Background removed (${res.methodUsed})")
                          }
                          .onFailure { err ->
                            snackbarHostState.showSnackbar(err.localizedMessage ?: "Failed to remove background")
                          }
                        isProcessing = false
                        processingLabel = ""
                      }
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("photo_editor_bg_remove_btn"),
                  ) {
                    Icon(Icons.Rounded.AutoFixHigh, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("BG Remover", maxLines = 1)
                  }

                  Button(
                    onClick = {
                      if (isProcessing) return@Button
                      scope.launch {
                        isProcessing = true
                        processingLabel = "Enhancing 4× HD…"
                        ImageEnhancerEngine.enhanceImage(context, workingPath, 4, EnhancePreset.BALANCED)
                          .onSuccess { res ->
                            workingPath = res.enhancedFilePath
                            snackbarHostState.showSnackbar(
                              "Enhanced 4× (${res.outputWidth}×${res.outputHeight})"
                            )
                          }
                          .onFailure { err ->
                            snackbarHostState.showSnackbar(err.localizedMessage ?: "Enhancement failed")
                          }
                        isProcessing = false
                        processingLabel = ""
                      }
                    },
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("photo_editor_enhance_btn"),
                  ) {
                    Icon(Icons.Rounded.HighQuality, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("4× Enhance", maxLines = 1)
                  }
                }
                if (workingPath != originalPath) {
                  OutlinedButton(
                    onClick = { workingPath = originalPath },
                    enabled = !isProcessing,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                  ) {
                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restore Original Photo")
                  }
                }
              }
            }

            PhotoEditorTab.CROP -> {
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = { adjust = adjust.copy(rotationQuarter = (adjust.rotationQuarter + 1) % 4) },
                    modifier = Modifier.weight(1f).height(44.dp),
                  ) {
                    Icon(Icons.Rounded.RotateRight, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Rotate")
                  }
                  OutlinedButton(
                    onClick = { adjust = adjust.copy(flipHorizontal = !adjust.flipHorizontal) },
                    modifier = Modifier.weight(1f).height(44.dp),
                  ) {
                    Icon(Icons.Rounded.Flip, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Flip H")
                  }
                  OutlinedButton(
                    onClick = { adjust = adjust.copy(flipVertical = !adjust.flipVertical) },
                    modifier = Modifier.weight(1f).height(44.dp),
                  ) {
                    Text("Flip V")
                  }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(CropAspectPreset.entries) { ratio ->
                    val isSel = adjust.cropPreset == ratio
                    Surface(
                      onClick = { adjust = adjust.copy(cropPreset = ratio) },
                      shape = RoundedCornerShape(10.dp),
                      color = if (isSel) TealPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                      modifier =
                        Modifier.border(
                          if (isSel) 1.5.dp else 0.dp,
                          if (isSel) TealPrimary else Color.Transparent,
                          RoundedCornerShape(10.dp),
                        ),
                    ) {
                      Text(
                        text = ratio.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            PhotoEditorTab.entries.forEach { tab ->
              val isSel = tab == activeTab
              Column(
                modifier =
                  Modifier.clip(RoundedCornerShape(12.dp))
                    .background(if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .clickable { activeTab = tab }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("photo_editor_tab_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Icon(
                  tab.icon,
                  contentDescription = tab.label,
                  tint = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = tab.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isSel) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .padding(16.dp),
      contentAlignment = Alignment.Center,
    ) {
      val cropRatio = adjust.cropPreset.ratio
      val previewMod =
        if (cropRatio != null) {
          Modifier.fillMaxWidth().aspectRatio(cropRatio.coerceIn(0.4f, 2.2f))
        } else {
          Modifier.fillMaxSize()
        }

      Box(
        modifier = previewMod.clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        val displayBitmap = if (isComparingOriginal) originalBitmap else workingBitmap
        if (displayBitmap != null) {
          Image(
            bitmap = displayBitmap,
            contentDescription = "Photo preview",
            contentScale = if (cropRatio != null) ContentScale.Crop else ContentScale.Fit,
            colorFilter = composeFilter,
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer {
                  rotationZ = (adjust.rotationQuarter % 4) * 90f
                  scaleX = if (adjust.flipHorizontal) -1f else 1f
                  scaleY = if (adjust.flipVertical) -1f else 1f
                },
          )
        }

        if (!isComparingOriginal && adjust.vignette > 1f) {
          val vigAlpha = ((adjust.vignette / 100f) * 0.72f).coerceIn(0f, 0.8f)
          val vigBrush =
            remember(vigAlpha) {
              Brush.radialGradient(
                0.45f to Color.Transparent,
                0.76f to Color.Black.copy(alpha = vigAlpha * 0.38f),
                1.0f to Color.Black.copy(alpha = vigAlpha),
              )
            }
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = vigBrush)
          }
        }
      }

      // Press-and-hold Compare badge
      Surface(
        shape = RoundedCornerShape(99.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        shadowElevation = 2.dp,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(4.dp)
            .pointerInput(Unit) {
              detectTapGestures(
                onPress = {
                  isComparingOriginal = true
                  tryAwaitRelease()
                  isComparingOriginal = false
                }
              )
            },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Rounded.Compare, contentDescription = "Hold to compare", modifier = Modifier.size(16.dp))
          Text(
            text = if (isComparingOriginal) "Original" else "Compare",
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }

      if (isProcessing) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
          shadowElevation = 6.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            Text(processingLabel.ifBlank { "Processing…" }, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}
