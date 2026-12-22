package com.example.ui.editor

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExportFormat
import com.example.model.ExportQualityOption
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Shared spring bottom sheet shell: dimmed overlay fade, spring slide-up, drag-down to dismiss.
 */
@Composable
private fun NeoEditorSheetHost(
  visible: Boolean,
  prefersReducedMotion: Boolean,
  testTag: String,
  onDismiss: () -> Unit,
  content: @Composable () -> Unit,
) {
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val offScreenPx = with(density) { 820.dp.toPx() }
  val dismissThresholdPx = with(density) { 120.dp.toPx() }
  val dragOffsetY = remember { mutableFloatStateOf(0f) }

  val slideProgress by animateFloatAsState(
    targetValue = if (visible) 0f else 1f,
    animationSpec =
      if (prefersReducedMotion) snap()
      else if (visible) spring(dampingRatio = 0.80f, stiffness = 360f)
      else tween(200),
    label = "editor_sheet_slide",
  )
  val overlayAlpha by animateFloatAsState(
    targetValue = if (visible) 0.5f else 0f,
    animationSpec = if (prefersReducedMotion) snap() else tween(200),
    label = "editor_sheet_overlay",
  )

  LaunchedEffect(visible) {
    if (visible) dragOffsetY.floatValue = 0f
  }

  val keepMounted = visible || overlayAlpha > 0.01f || slideProgress < 0.99f
  if (!keepMounted) return

  Box(modifier = Modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(NeoEdBlack.copy(alpha = overlayAlpha))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = visible,
            onClick = onDismiss,
          ),
    )

    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .heightIn(max = 760.dp)
          .graphicsLayer {
            translationY = (slideProgress * offScreenPx) + dragOffsetY.floatValue
          }
          .neoEdHardShadow(offsetY = (-6).dp, cornerRadius = 28.dp, color = RetroShadowPanelStrong)
          .background(RetroPanelBrush, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
          .pointerInput(visible) {
            if (!visible) return@pointerInput
            detectVerticalDragGestures(
              onVerticalDrag = { _, delta ->
                dragOffsetY.floatValue = (dragOffsetY.floatValue + delta).coerceAtLeast(0f)
              },
              onDragEnd = {
                if (dragOffsetY.floatValue > dismissThresholdPx) {
                  dragOffsetY.floatValue = 0f
                  onDismiss()
                } else {
                  scope.launch {
                    val anim = Animatable(dragOffsetY.floatValue)
                    anim.animateTo(
                      targetValue = 0f,
                      animationSpec =
                        if (prefersReducedMotion) snap()
                        else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
                    ) {
                      dragOffsetY.floatValue = value
                    }
                  }
                }
              },
              onDragCancel = { dragOffsetY.floatValue = 0f },
            )
          }
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 22.dp)
          .testTag(testTag),
    ) {
      // Grab handle (.grab: #b9b5aa)
      Box(
        modifier =
          Modifier.align(Alignment.CenterHorizontally)
            .padding(bottom = 12.dp)
            .width(46.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(RetroGrab),
      )
      content()
    }
  }
}

@Composable
private fun RetroSheetLabel(text: String, topPaddingDp: Int = 14) {
  Text(
    text = text.uppercase(),
    fontFamily = NeoEdSpaceMono,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
    letterSpacing = 0.8.sp,
    color = RetroLabel,
    modifier = Modifier.padding(top = topPaddingDp.dp, bottom = 5.dp),
  )
}

@Composable
private fun RetroSheetHeader(
  title: String,
  prefersReducedMotion: Boolean,
  onClose: () -> Unit,
  closeTestTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title.uppercase(),
      fontFamily = NeoEdSpaceMono,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      letterSpacing = 1.8.sp,
      color = RetroHeading,
    )
    NeoEdButton(
      onClick = onClose,
      backgroundColor = RetroBtnTop,
      cornerRadius = 10.dp,
      shadowHeight = 2.dp,
      prefersReducedMotion = prefersReducedMotion,
      modifier =
        Modifier.size(34.dp)
          .semantics { contentDescription = "Close" }
          .testTag(closeTestTag),
    ) {
      Text(
        text = "✕",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = RetroBtnInk,
      )
    }
  }
}

/**
 * Exact Retro Theme Text bottom sheet matching approved HTML #tx.
 */
@Composable
internal fun NeoEditorTextBottomSheet(
  visible: Boolean,
  prefersReducedMotion: Boolean,
  onDismiss: () -> Unit,
  onUploadFont: (isBangla: Boolean) -> Unit,
  onAddStyle: (label: String, text: String, sizeSp: Float, isBold: Boolean, fontKey: String, isTextBox: Boolean) -> Unit,
) {
  var isBangla by remember { mutableStateOf(false) }
  var textInput by remember(visible) { mutableStateOf("VECTOR") }
  var selectedStyleIndex by remember(visible) { mutableIntStateOf(0) } // 0=Heading 64, 1=Subheading 44, 2=Body 30
  val fontKey = if (isBangla) "hind_siliguri" else "space_grotesk"

  val styles = listOf(
    Triple("Heading", 64f, true),
    Triple("Subheading", 44f, true),
    Triple("Body", 30f, false),
  )

  NeoEditorSheetHost(
    visible = visible,
    prefersReducedMotion = prefersReducedMotion,
    testTag = "neo_text_sheet",
    onDismiss = onDismiss,
  ) {
    RetroSheetHeader(
      title = "Add text",
      prefersReducedMotion = prefersReducedMotion,
      onClose = onDismiss,
      closeTestTag = "neo_text_close_button",
    )

    // English / বাংলা toggle (.seg)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      NeoEdButton(
        onClick = {
          if (isBangla) {
            isBangla = false
            textInput = "VECTOR"
          }
        },
        backgroundColor = if (!isBangla) RetroActiveBottom else RetroBtnTop,
        cornerRadius = 10.dp,
        shadowHeight = if (!isBangla) 0.dp else 2.dp,
        prefersReducedMotion = prefersReducedMotion,
        modifier = Modifier.weight(1f).testTag("neo_text_lang_en"),
      ) {
        Text(
          text = "ENGLISH",
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          letterSpacing = 0.4.sp,
          color = if (!isBangla) RetroActiveInk else RetroBtnInk,
          modifier = Modifier.padding(vertical = 11.dp),
        )
      }
      NeoEdButton(
        onClick = {
          if (!isBangla) {
            isBangla = true
            textInput = "ভেক্টর"
          }
        },
        backgroundColor = if (isBangla) RetroActiveBottom else RetroBtnTop,
        cornerRadius = 10.dp,
        shadowHeight = if (isBangla) 0.dp else 2.dp,
        prefersReducedMotion = prefersReducedMotion,
        modifier = Modifier.weight(1f).testTag("neo_text_lang_bn"),
      ) {
        Text(
          text = "বাংলা",
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          letterSpacing = 0.4.sp,
          color = if (isBangla) RetroActiveInk else RetroBtnInk,
          modifier = Modifier.padding(vertical = 11.dp),
        )
      }
    }

    // Inset text input (.lab + .in)
    RetroSheetLabel("Text")
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .softWellSurface(cornerRadius = 10.dp, wellColor = RetroWell)
          .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
      BasicTextField(
        value = textInput,
        onValueChange = { textInput = it },
        singleLine = true,
        textStyle = TextStyle(
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = RetroBtnInk,
        ),
        cursorBrush = SolidColor(RetroBtnInk),
        modifier = Modifier.fillMaxWidth().testTag("neo_text_search_input"),
      )
    }

    // Style 3-column chips (.chips)
    RetroSheetLabel("Style")
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      styles.forEachIndexed { idx, (label, _, _) ->
        val isOn = selectedStyleIndex == idx
        NeoEdButton(
          onClick = { selectedStyleIndex = idx },
          backgroundColor = if (isOn) RetroActiveBottom else RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = if (isOn) 0.dp else 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.weight(1f).testTag("neo_text_style_${label.lowercase()}"),
        ) {
          Text(
            text = label.uppercase(),
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 0.3.sp,
            color = if (isOn) RetroActiveInk else RetroBtnInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 10.dp),
          )
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    // Primary orange 3D CTA (.go)
    NeoEdButton(
      onClick = {
        val clean = textInput.trim()
        if (clean.isNotEmpty()) {
          val (label, sizeSp, isBold) = styles[selectedStyleIndex]
          onAddStyle(label, clean, sizeSp * 1.3f, isBold, fontKey, false)
          onDismiss()
        }
      },
      backgroundColor = RetroPuBottom,
      cornerRadius = 12.dp,
      shadowHeight = 4.dp,
      prefersReducedMotion = prefersReducedMotion,
      modifier = Modifier.fillMaxWidth().testTag("neo_text_add_heading"),
    ) {
      Text(
        text = "ADD TO ARTBOARD",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 2.2.sp,
        color = RetroPuInk,
        modifier = Modifier.padding(vertical = 15.dp),
      )
    }

    // Compact Upload Font secondary action
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = if (isBangla) "Custom বাংলা ফন্ট আপলোড…" else "Upload custom font (TTF/OTF)…",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        color = RetroLabel,
        modifier =
          Modifier.clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button) { onUploadFont(isBangla) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("neo_text_upload_font_button"),
      )
    }
  }
}

/**
 * Exact Retro Theme Download bottom sheet matching approved HTML #dl.
 */
@Composable
internal fun NeoEditorDownloadBottomSheet(
  visible: Boolean,
  defaultFileName: String,
  artboardWidthPx: Int,
  artboardHeightPx: Int,
  prefersReducedMotion: Boolean,
  isExporting: Boolean,
  onDismiss: () -> Unit,
  onShare: () -> Unit,
  onDownload: (
    format: ExportFormat,
    fileName: String,
    scaleMultiplier: Float,
    quality: ExportQualityOption,
    transparentBackground: Boolean,
    saveSettings: Boolean,
  ) -> Unit,
) {
  var selectedFormat by remember(visible) { mutableStateOf(ExportFormat.PNG) }
  var fileName by remember(visible, defaultFileName) {
    mutableStateOf(defaultFileName.ifBlank { "Custom Artboard" })
  }
  var quality by remember(visible) { mutableStateOf(ExportQualityOption.HIGH) }
  var scaleMultiplier by remember(visible, artboardWidthPx, artboardHeightPx) {
    mutableFloatStateOf(if (maxOf(artboardWidthPx, artboardHeightPx) <= 1400) 2f else 1f)
  }

  NeoEditorSheetHost(
    visible = visible,
    prefersReducedMotion = prefersReducedMotion,
    testTag = "neo_download_sheet",
    onDismiss = onDismiss,
  ) {
    RetroSheetHeader(
      title = "Download",
      prefersReducedMotion = prefersReducedMotion,
      onClose = onDismiss,
      closeTestTag = "neo_dl_back_button",
    )

    // File type 3-column chips (PNG Suggested, JPG, PDF, SVG, EPS)
    RetroSheetLabel("File type", topPaddingDp = 2)
    ExportFormat.entries.chunked(3).forEachIndexed { rIdx, row ->
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = if (rIdx == 0) 8.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { fmt ->
          val isOn = fmt == selectedFormat
          NeoEdButton(
            onClick = { selectedFormat = fmt },
            backgroundColor = if (isOn) RetroActiveBottom else RetroBtnTop,
            cornerRadius = 10.dp,
            shadowHeight = if (isOn) 0.dp else 2.dp,
            prefersReducedMotion = prefersReducedMotion,
            modifier =
              Modifier.weight(1f)
                .testTag("neo_dl_format_${fmt.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = fmt.title.uppercase(),
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (isOn) RetroActiveInk else RetroBtnInk,
              )
              if (fmt.isSuggested) {
                Text(
                  text = "SUGGESTED",
                  fontFamily = NeoEdSpaceMono,
                  fontWeight = FontWeight.Medium,
                  fontSize = 9.sp,
                  color = RetroHeading,
                )
              }
            }
          }
        }
        repeat(3 - row.size) {
          Spacer(Modifier.weight(1f))
        }
      }
    }

    // Inset file name input
    RetroSheetLabel("File name")
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .softWellSurface(cornerRadius = 10.dp, wellColor = RetroWell)
          .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      BasicTextField(
        value = fileName,
        onValueChange = { fileName = it },
        singleLine = true,
        textStyle = TextStyle(
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = RetroBtnInk,
        ),
        cursorBrush = SolidColor(RetroBtnInk),
        modifier = Modifier.weight(1f).testTag("neo_dl_filename_input"),
      )
      Text(
        text = ".${selectedFormat.extension}",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = RetroHeading,
      )
    }

    // Quality 3-column chips
    RetroSheetLabel("Quality")
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ExportQualityOption.entries.forEach { opt ->
        val isOn = opt == quality
        NeoEdButton(
          onClick = { quality = opt },
          backgroundColor = if (isOn) RetroActiveBottom else RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = if (isOn) 0.dp else 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.weight(1f).testTag("neo_dl_quality_${opt.name.lowercase()}"),
        ) {
          Text(
            text = opt.label.uppercase(),
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            color = if (isOn) RetroActiveInk else RetroBtnInk,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 10.dp),
          )
        }
      }
    }

    // Resolution / Scale chips (1x, 2x, 3x, 4x) for crisp HD exports
    if (selectedFormat == ExportFormat.PNG || selectedFormat == ExportFormat.JPG || selectedFormat == ExportFormat.PDF) {
      RetroSheetLabel("Resolution")
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(1f, 2f, 3f, 4f).forEach { mult ->
          val isOn = scaleMultiplier == mult
          NeoEdButton(
            onClick = { scaleMultiplier = mult },
            backgroundColor = if (isOn) RetroActiveBottom else RetroBtnTop,
            cornerRadius = 10.dp,
            shadowHeight = if (isOn) 0.dp else 2.dp,
            prefersReducedMotion = prefersReducedMotion,
            modifier = Modifier.weight(1f).testTag("neo_dl_scale_${mult.toInt()}x"),
          ) {
            Text(
              text = "${mult.toInt()}X",
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = if (isOn) RetroActiveInk else RetroBtnInk,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(vertical = 10.dp),
            )
          }
        }
      }
      val outW = (artboardWidthPx * scaleMultiplier).roundToInt()
      val outH = (artboardHeightPx * scaleMultiplier).roundToInt()
      Text(
        text = "$outW × $outH px · 300 DPI · ${quality.label} quality",
        fontFamily = NeoEdSpaceMono,
        fontSize = 10.sp,
        color = RetroHeading,
        modifier = Modifier.padding(top = 6.dp),
      )
    }

    Spacer(Modifier.height(16.dp))

    // Primary orange 3D CTA (.go)
    NeoEdButton(
      onClick = {
        onDownload(
          selectedFormat,
          fileName.trim().ifBlank { "Custom Artboard" },
          scaleMultiplier,
          quality,
          false,
          false,
        )
      },
      enabled = !isExporting,
      backgroundColor = RetroPuBottom,
      cornerRadius = 12.dp,
      shadowHeight = 4.dp,
      prefersReducedMotion = prefersReducedMotion,
      modifier = Modifier.fillMaxWidth().testTag("neo_dl_submit_button"),
    ) {
      Text(
        text = if (isExporting) "EXPORTING…" else "DOWNLOAD ${selectedFormat.title.uppercase()}",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 2.2.sp,
        color = RetroPuInk,
        modifier = Modifier.padding(vertical = 15.dp),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = "SHARE",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 1.sp,
        color = RetroLabel,
        modifier =
          Modifier.clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onShare)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("neo_dl_share_button"),
      )
    }
  }
}

private val SAVE_AS_FORMATS = listOf(
  ExportFormat.SVG,
  ExportFormat.EPS,
  ExportFormat.PDF,
)

/**
 * Retro Theme Save As bottom sheet (SVG, EPS, PDF -> Downloads folder).
 */
@Composable
internal fun NeoEditorSaveAsBottomSheet(
  visible: Boolean,
  defaultTitle: String,
  isExporting: Boolean,
  prefersReducedMotion: Boolean,
  onDismiss: () -> Unit,
  onSaveAs: (format: ExportFormat, fileName: String) -> Unit,
) {
  var selectedFormat by remember(visible) { mutableStateOf(ExportFormat.SVG) }
  var fileName by remember(visible, defaultTitle) {
    mutableStateOf(defaultTitle.ifBlank { "Custom Artboard" })
  }

  NeoEditorSheetHost(
    visible = visible,
    prefersReducedMotion = prefersReducedMotion,
    testTag = "editor_save_as_sheet",
    onDismiss = onDismiss,
  ) {
    RetroSheetHeader(
      title = "Save as",
      prefersReducedMotion = prefersReducedMotion,
      onClose = onDismiss,
      closeTestTag = "save_as_close_button",
    )

    RetroSheetLabel("File name", topPaddingDp = 2)
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .softWellSurface(cornerRadius = 10.dp, wellColor = RetroWell)
          .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      BasicTextField(
        value = fileName,
        onValueChange = { fileName = it },
        singleLine = true,
        cursorBrush = SolidColor(RetroBtnInk),
        textStyle =
          TextStyle(
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = RetroBtnInk,
          ),
        modifier = Modifier.weight(1f).testTag("save_as_filename_input"),
        decorationBox = { inner ->
          if (fileName.isEmpty()) {
            Text(
              text = "Enter file name",
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Medium,
              fontSize = 14.sp,
              color = RetroLabel,
            )
          }
          inner()
        },
      )
      Text(
        text = ".${selectedFormat.extension}",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = RetroHeading,
      )
    }

    RetroSheetLabel("Format")
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SAVE_AS_FORMATS.forEach { fmt ->
        val isOn = selectedFormat == fmt
        NeoEdButton(
          onClick = { selectedFormat = fmt },
          backgroundColor = if (isOn) RetroActiveBottom else RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = if (isOn) 0.dp else 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.weight(1f)
              .testTag("save_as_format_${fmt.extension}"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = fmt.title.uppercase(),
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = if (isOn) RetroActiveInk else RetroBtnInk,
              maxLines = 1,
            )
            Text(
              text = ".${fmt.extension}",
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Medium,
              fontSize = 9.sp,
              color = RetroHeading,
              maxLines = 1,
            )
          }
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    NeoEdButton(
      onClick = {
        val safeName = fileName.trim().ifBlank { defaultTitle.ifBlank { "Custom Artboard" } }
        onSaveAs(selectedFormat, safeName)
      },
      enabled = !isExporting,
      backgroundColor = RetroPuBottom,
      cornerRadius = 12.dp,
      shadowHeight = 4.dp,
      prefersReducedMotion = prefersReducedMotion,
      modifier = Modifier.fillMaxWidth().testTag("save_as_confirm_button"),
    ) {
      Text(
        text = if (isExporting) "SAVING…" else "SAVE ${selectedFormat.title.uppercase()}",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 2.2.sp,
        color = RetroPuInk,
        modifier = Modifier.padding(vertical = 15.dp),
      )
    }
  }
}

/**
 * Retro Theme confirmation dialog shown when pressing Android back on EDITOR with unsaved changes.
 */
@Composable
internal fun NeoUnsavedChangesDialog(
  prefersReducedMotion: Boolean,
  onSaveAndExit: () -> Unit,
  onDiscard: () -> Unit,
  onStay: () -> Unit,
) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0x80000000))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onStay,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.padding(horizontal = 24.dp)
          .fillMaxWidth()
          .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 10.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .padding(18.dp)
          .testTag("unsaved_changes_dialog"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "UNSAVED CHANGES",
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 1.6.sp,
        color = RetroHeading,
      )
      Text(
        text = "Save your changes before returning to Home?",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = RetroBtnInk,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        NeoEdButton(
          onClick = onStay,
          backgroundColor = RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.weight(1f).testTag("unsaved_stay_button"),
        ) {
          Text(
            text = "STAY",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            color = RetroBtnInk,
            modifier = Modifier.padding(vertical = 11.dp),
          )
        }
        NeoEdButton(
          onClick = onDiscard,
          backgroundColor = RetroHiBottom,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.weight(1f).testTag("unsaved_discard_button"),
        ) {
          Text(
            text = "LEAVE",
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            color = RetroBtnInk,
            modifier = Modifier.padding(vertical = 11.dp),
          )
        }
      }
      NeoEdButton(
        onClick = onSaveAndExit,
        backgroundColor = RetroPuBottom,
        cornerRadius = 12.dp,
        shadowHeight = 4.dp,
        prefersReducedMotion = prefersReducedMotion,
        modifier = Modifier.fillMaxWidth().testTag("unsaved_save_exit_button"),
      ) {
        Text(
          text = "SAVE & EXIT",
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          letterSpacing = 1.6.sp,
          color = RetroPuInk,
          modifier = Modifier.padding(vertical = 12.dp),
        )
      }
    }
  }
}

