package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.PhotoFilter
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AdCreativePreset
import com.example.ai.ImageAspectOption
import com.example.ai.ImageGenUiState
import com.example.ai.ImageStudioEngine
import com.example.data.firebase.isFirebaseConfigured
import com.example.ui.components.PinnedSheetDialog
import com.example.ui.components.rememberDecodedImageBitmap
import com.example.ui.theme.TealPrimary

private val QuickAdPrompts =
  listOf(
    "Matte black smartwatch on travertine marble podium, warm sunlight",
    "Iced artisan matcha latte splash, neon mint botanical summer drop",
    "Minimalist skincare dropper bottle with water ripples & golden glow",
    "Retro running sneaker floating in studio neon rim light",
  )

private val QuickEditPrompts =
  listOf(
    "Place subject on a luxury marble studio podium with warm soft shadows",
    "Transform backdrop into a vibrant summer sale gradient studio set",
    "Add crisp golden-hour rim light and sleek editorial commercial bokeh",
    "Clean minimalist white studio backdrop for e-commerce product ad",
  )

@Composable
fun AiAdCreativeStudioSheet(
  aiState: ImageGenUiState,
  recentPhotos: List<String>,
  studioHistoryPaths: List<String>,
  selectedSourcePath: String?,
  initialEditMode: Boolean,
  onPickSourcePhotoFromGallery: () -> Unit,
  onSelectSourcePath: (String?) -> Unit,
  onGenerateNew: (prompt: String, preset: AdCreativePreset, aspect: ImageAspectOption, leaveCopySpace: Boolean, engine: ImageStudioEngine) -> Unit,
  onEditExisting: (sourcePath: String, instruction: String, preset: AdCreativePreset?, engine: ImageStudioEngine) -> Unit,
  onResetState: () -> Unit,
  onOpenAsAdCreative: (filePath: String, headline: String, cta: String, widthPx: Int, heightPx: Int, includeOverlay: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val firebaseConfigured = remember(context) { isFirebaseConfigured(context) }
  val listState = rememberLazyListState()
  val focusManager = LocalFocusManager.current
  var modeIndex by remember(initialEditMode) { mutableIntStateOf(if (initialEditMode) 1 else 0) }
  var selectedEngine by remember { mutableStateOf(ImageStudioEngine.FREE_FAST_CLOUD) }
  var promptText by remember { mutableStateOf("") }
  var headlineText by remember { mutableStateOf("NEW ARRIVAL") }
  var ctaText by remember { mutableStateOf("SHOP NOW") }
  var selectedPreset by remember { mutableStateOf(AdCreativePreset.PRODUCT_HERO) }
  var selectedAspect by remember { mutableStateOf(ImageAspectOption.SQUARE_1_1) }
  var includeAdCopyLayers by remember { mutableStateOf(true) }
  var showOriginalCompare by remember { mutableStateOf(false) }

  LaunchedEffect(selectedSourcePath) {
    if (!selectedSourcePath.isNullOrBlank()) {
      modeIndex = 1
    }
  }

  val isLoading = aiState is ImageGenUiState.Loading
  val result = (aiState as? ImageGenUiState.Success)?.result
  val errorMessage = (aiState as? ImageGenUiState.Error)?.message

  PinnedSheetDialog(
    onDismissRequest = onDismiss,
    heightFraction = 0.92f,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    // Pinned top drag indicator + studio header (never shifts or drops on keyboard dismiss)
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier =
          Modifier.padding(top = 10.dp, bottom = 6.dp)
            .width(38.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
      )
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(TealPrimary, Color(0xFF6366F1)))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = Color.White)
          }
          Column {
            Text(
              text = "AI Ad & Image Studio",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
              text = "${selectedEngine.label} • ${selectedEngine.subtitle}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Close studio")
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }

    LazyColumn(
      state = listState,
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
          .padding(horizontal = 16.dp)
          .testTag("ai_ad_studio_sheet"),
      contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {

      // Create vs Edit Photo mode switcher
      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = modeIndex == 0,
            onClick = {
              modeIndex = 0
              onResetState()
            },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("ai_studio_mode_create"),
          ) {
            Text("Create Ad / Image")
          }
          SegmentedButton(
            selected = modeIndex == 1,
            onClick = {
              modeIndex = 1
              onResetState()
            },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("ai_studio_mode_edit"),
          ) {
            Text("Edit Image Ad")
          }
        }
      }

      // Source image picker when in Edit Photo mode
      if (modeIndex == 1) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "1. Choose photo to transform",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              )
              OutlinedButton(
                onClick = onPickSourcePhotoFromGallery,
                enabled = !isLoading,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp).testTag("ai_studio_pick_photo_btn"),
              ) {
                Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Gallery", style = MaterialTheme.typography.labelMedium)
              }
            }

            if (selectedSourcePath != null) {
              val srcBmp = rememberDecodedImageBitmap(selectedSourcePath, maxDim = 640)
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, TealPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                if (srcBmp != null) {
                  Image(
                    bitmap = srcBmp,
                    contentDescription = "Selected photo for AI editing",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Source photo ready",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  )
                  Text(
                    text = "Describe background, lighting, or ad creative edits below.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { onSelectSourcePath(null) }, enabled = !isLoading) {
                  Icon(Icons.Rounded.Close, contentDescription = "Remove selected photo")
                }
              }
            } else if (recentPhotos.isNotEmpty()) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentPhotos.take(8), key = { it }) { path ->
                  val thumb = rememberDecodedImageBitmap(path, maxDim = 256)
                  Box(
                    modifier =
                      Modifier.size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable(enabled = !isLoading) { onSelectSourcePath(path) },
                  ) {
                    if (thumb != null) {
                      Image(
                        bitmap = thumb,
                        contentDescription = "Pick recent photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }
                  }
                }
              }
            } else {
              Surface(
                onClick = onPickSourcePhotoFromGallery,
                shape = RoundedCornerShape(14.dp),
                color = TealPrimary.copy(alpha = 0.08f),
                modifier =
                  Modifier.fillMaxWidth()
                    .border(1.dp, TealPrimary.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(Icons.Rounded.AddPhotoAlternate, null, tint = TealPrimary)
                  Text(
                    text = "Tap to pick a product or portrait photo from Gallery",
                    style = MaterialTheme.typography.bodySmall,
                    color = TealPrimary,
                  )
                }
              }
            }
          }
        }
      }

      // Prompt input + quick suggestions
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = promptText,
            onValueChange = { promptText = it },
            label = {
              Text(
                if (modeIndex == 0) "Describe the ad visual or scene"
                else "Describe how to edit this image"
              )
            },
            placeholder = {
              Text(
                if (modeIndex == 0) "e.g. Luxury perfume bottle on sunlit marble podium"
                else "e.g. Place on marble pedestal with neon summer sale lighting"
              )
            },
            minLines = 2,
            maxLines = 4,
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("ai_studio_prompt_input"),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val suggestions = if (modeIndex == 0) QuickAdPrompts else QuickEditPrompts
            items(suggestions) { suggestion ->
              Surface(
                onClick = { if (!isLoading) promptText = suggestion },
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(99.dp)),
              ) {
                Text(
                  text = suggestion,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp).width(170.dp),
                )
              }
            }
          }
        }
      }

      // Ad Creative Preset Chips + Aspect Ratio + Editable Copy Option
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Ad Creative Style",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdCreativePreset.entries) { preset ->
              FilterChip(
                selected = selectedPreset == preset,
                onClick = { if (!isLoading) selectedPreset = preset },
                label = { Text(preset.label, style = MaterialTheme.typography.labelMedium) },
              )
            }
          }

          if (modeIndex == 0) {
            Text(
              text = "Format & Aspect Ratio",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(ImageAspectOption.entries) { aspect ->
                FilterChip(
                  selected = selectedAspect == aspect,
                  onClick = { if (!isLoading) selectedAspect = aspect },
                  label = { Text(aspect.label, style = MaterialTheme.typography.labelMedium) },
                )
              }
            }
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Include editable ad headline & CTA",
                    style = MaterialTheme.typography.labelLarge,
                  )
                  Text(
                    text = "Drops crisp headline & pill CTA onto canvas when opened",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = includeAdCopyLayers,
                  onCheckedChange = { includeAdCopyLayers = it },
                )
              }

              AnimatedVisibility(visible = includeAdCopyLayers) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedTextField(
                    value = headlineText,
                    onValueChange = { headlineText = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f),
                  )
                  OutlinedTextField(
                    value = ctaText,
                    onValueChange = { ctaText = it },
                    label = { Text("CTA") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }

      // Engine switcher: Free Low-Traffic Fast AI (default) or Nano Banana 2.1 (Blaze)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ImageStudioEngine.entries.forEach { engineOption ->
              val sel = selectedEngine == engineOption
              FilterChip(
                selected = sel,
                onClick = {
                  if (!isLoading) {
                    selectedEngine = engineOption
                    onResetState()
                  }
                },
                label = {
                  Text(
                    text = if (engineOption == ImageStudioEngine.FREE_FAST_CLOUD) "Free Cloud (FLUX • Z-Image • 5+)" else "Nano Banana (Gemini)",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.weight(1f).testTag("ai_studio_engine_${engineOption.id}"),
              )
            }
          }
          if (!firebaseConfigured) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
              modifier = Modifier.fillMaxWidth().testTag("ai_studio_firebase_notice"),
            ) {
              Text(
                text = "Gemini AI features require Firebase. Nano Banana returns sample placeholder previews until Firebase is enabled.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              )
            }
          }
        }
      }

      // Generate / Apply Edit Action Button
      item {
        val canSubmit =
          !isLoading &&
            promptText.isNotBlank() &&
            (modeIndex == 0 || !selectedSourcePath.isNullOrBlank())

        Button(
          onClick = {
            if (modeIndex == 0) {
              onGenerateNew(promptText, selectedPreset, selectedAspect, includeAdCopyLayers, selectedEngine)
            } else {
              selectedSourcePath?.let { path ->
                onEditExisting(path, promptText, selectedPreset, selectedEngine)
              }
            }
          },
          enabled = canSubmit,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ai_studio_generate_btn"),
        ) {
          if (isLoading) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              color = Color.White,
              strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(10.dp))
            Text((aiState as? ImageGenUiState.Loading)?.statusLabel ?: "Synthesizing…")
          } else {
            Icon(
              imageVector = if (modeIndex == 0) Icons.Rounded.AutoAwesome else Icons.Rounded.AutoFixHigh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(if (modeIndex == 0) "Create Ad Image" else "Apply AI Image Edit")
          }
        }
      }

      // Active loading shimmer placeholder (30-60s visual feedback)
      if (isLoading) {
        item {
          AiSynthesisShimmerPlaceholder(
            statusLabel = (aiState as ImageGenUiState.Loading).statusLabel,
          )
        }
      }

      // Real Backend / Quota / Network Error Banner (No mock fallbacks)
      if (!errorMessage.isNullOrBlank()) {
        item {
          val isBillingIssue = errorMessage.contains("Blaze", ignoreCase = true)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth().testTag("ai_studio_error_banner"),
          ) {
            Column(
              modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = if (isBillingIssue) "Firebase Blaze Plan Required" else "Generation Error",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                IconButton(onClick = onResetState, modifier = Modifier.size(32.dp)) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss error",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
              Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(end = 8.dp),
              )
              if (isBillingIssue && selectedEngine != ImageStudioEngine.FREE_FAST_CLOUD) {
                OutlinedButton(
                  onClick = {
                    selectedEngine = ImageStudioEngine.FREE_FAST_CLOUD
                    onResetState()
                  },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.padding(top = 4.dp, end = 8.dp).fillMaxWidth().height(40.dp),
                ) {
                  Text("Switch to Free Multi-Cloud AI (No Billing)", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }

      // Result Preview + Open as Editable Ad Creative / Photo Editor Actions
      if (result != null) {
        item {
          val previewPath =
            if (showOriginalCompare && result.isEdit && !selectedSourcePath.isNullOrBlank()) {
              selectedSourcePath
            } else {
              result.filePath
            }
          val outBmp = rememberDecodedImageBitmap(previewPath, maxDim = 1200)

          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier =
              Modifier.fillMaxWidth()
                .border(1.dp, TealPrimary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .testTag("ai_studio_result_card"),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column {
                  Text(
                    text = if (result.isEdit) "Edited Result (${result.width}×${result.height})"
                    else "Created Visual (${result.width}×${result.height})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = TealPrimary,
                  )
                  Text(
                    text = result.engineLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (result.isEdit && !selectedSourcePath.isNullOrBlank()) {
                  Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier =
                      Modifier.pointerInput(Unit) {
                        detectTapGestures(
                          onPress = {
                            showOriginalCompare = true
                            tryAwaitRelease()
                            showOriginalCompare = false
                          }
                        )
                      },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(Icons.Rounded.Compare, null, modifier = Modifier.size(14.dp))
                      Text(
                        text = if (showOriginalCompare) "Original" else "Compare",
                        style = MaterialTheme.typography.labelSmall,
                      )
                    }
                  }
                }
              }

              if (outBmp != null) {
                Image(
                  bitmap = outBmp,
                  contentDescription = "Generated ad creative preview",
                  contentScale = ContentScale.Fit,
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(max = 260.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color(0xFF0F172A).copy(alpha = 0.08f)),
                )
              }

              Button(
                onClick = {
                  val targetW = if (modeIndex == 0) selectedAspect.widthPx else result.width.coerceIn(720, 1800)
                  val targetH = if (modeIndex == 0) selectedAspect.heightPx else result.height.coerceIn(720, 1800)
                  onOpenAsAdCreative(
                    result.filePath,
                    headlineText,
                    ctaText,
                    targetW,
                    targetH,
                    includeAdCopyLayers,
                  )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_studio_open_ad_btn"),
              ) {
                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open as Ad Creative")
              }

              OutlinedButton(
                onClick = {
                  if (modeIndex == 0) {
                    onGenerateNew(promptText, selectedPreset, selectedAspect, includeAdCopyLayers, selectedEngine)
                  } else if (!selectedSourcePath.isNullOrBlank()) {
                    onEditExisting(selectedSourcePath, promptText, selectedPreset, selectedEngine)
                  }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(44.dp),
              ) {
                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Regenerate", maxLines = 1)
              }
            }
          }
        }
      }

      // Recent AI Studio History
      if (studioHistoryPaths.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Recent AI Studio Creations",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(studioHistoryPaths.take(10), key = { it }) { path ->
                val bmp = rememberDecodedImageBitmap(path, maxDim = 256)
                Box(
                  modifier =
                    Modifier.size(72.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.surfaceVariant)
                      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                      .clickable {
                        onOpenAsAdCreative(
                          path,
                          headlineText,
                          ctaText,
                          selectedAspect.widthPx,
                          selectedAspect.heightPx,
                          includeAdCopyLayers,
                        )
                      },
                ) {
                  if (bmp != null) {
                    Image(
                      bitmap = bmp,
                      contentDescription = "Recent AI studio creative",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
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
fun AiSynthesisShimmerPlaceholder(
  statusLabel: String,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "ai_shimmer")
  val shift by
    transition.animateFloat(
      initialValue = -300f,
      targetValue = 900f,
      animationSpec = infiniteRepeatable(animation = tween(1300, easing = LinearEasing), repeatMode = RepeatMode.Restart),
      label = "shimmer_x",
    )
  val brush =
    Brush.linearGradient(
      colors =
        listOf(
          TealPrimary.copy(alpha = 0.08f),
          Color(0xFF6366F1).copy(alpha = 0.22f),
          TealPrimary.copy(alpha = 0.08f),
        ),
      start = Offset(shift, 0f),
      end = Offset(shift + 320f, 220f),
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(148.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(brush)
        .border(1.dp, TealPrimary.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.padding(16.dp),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(28.dp),
        strokeWidth = 3.dp,
        color = TealPrimary,
      )
      Text(
        text = statusLabel,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = TealPrimary,
      )
    }
  }
}
