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
          .background(NeoEdWhite, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
          .border(3.dp, NeoEdBlack, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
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
          .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 24.dp)
          .testTag(testTag),
    ) {
      // Grab handle
      Box(
        modifier =
          Modifier.align(Alignment.CenterHorizontally)
            .padding(bottom = 12.dp)
            .width(46.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(NeoEdBlack),
      )
      content()
    }
  }
}

/**
 * Exact neo-brutalist Text bottom sheet with font search, English/বাংলা toggle,
 * Upload Font, 3 default styles (dashed divider), and Add a text box.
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
  var fontQuery by remember { mutableStateOf("") }

  val uploadSubtitle =
    if (isBangla) "TTF • OTF • WOFF  ডাউনলোড করা বাংলা ফন্ট ইমপোর্ট করুন"
    else "TTF • OTF • WOFF  Import downloaded English fonts"
  val sectionLabel = if (isBangla) "ডিফল্ট বাংলা টেক্সট স্টাইল" else "Default English text styles"
  val headingText = if (isBangla) "শিরোনাম যোগ করুন" else "Add a heading"
  val subheadingText = if (isBangla) "উপশিরোনাম যোগ করুন" else "Add a subheading"
  val bodyText = if (isBangla) "এখানে সামান্য লেখা যোগ করুন" else "Add a little bit of body text"
  val fontKey = if (isBangla) "hind_siliguri" else "space_grotesk"

  NeoEditorSheetHost(
    visible = visible,
    prefersReducedMotion = prefersReducedMotion,
    testTag = "neo_text_sheet",
    onDismiss = onDismiss,
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Text",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.48).sp,
        color = NeoEdBlack,
      )
      NeoEdButton(
        onClick = onDismiss,
        prefersReducedMotion = prefersReducedMotion,
        modifier =
          Modifier.size(34.dp)
            .semantics { contentDescription = "Close" }
            .testTag("neo_text_close_button"),
      ) {
        Text(
          text = "✕",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = NeoEdBlack,
        )
      }
    }

    // Font search field
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(48.dp)
          .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 14.dp, color = NeoEdBlack)
          .background(NeoEdWhite, RoundedCornerShape(14.dp))
          .border(2.5.dp, NeoEdBlack, RoundedCornerShape(14.dp))
          .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Canvas(modifier = Modifier.size(20.dp)) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        drawCircle(NeoEdBlack, 6.5f * sx, Offset(10.5f * sx, 10.5f * sy), style = Stroke(2.6f * sx))
        drawLine(NeoEdBlack, Offset(16f * sx, 16f * sy), Offset(21f * sx, 21f * sy), 2.6f * sx, StrokeCap.Round)
      }
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (fontQuery.isEmpty()) {
          Text(
            text = "Search fonts",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = NeoEdMuted,
          )
        }
        BasicTextField(
          value = fontQuery,
          onValueChange = { fontQuery = it },
          singleLine = true,
          textStyle = TextStyle(
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = NeoEdBlack,
          ),
          cursorBrush = SolidColor(NeoEdBlack),
          modifier = Modifier.fillMaxWidth().testTag("neo_text_search_input"),
        )
      }
    }

    Spacer(Modifier.height(16.dp))

    // English / বাংলা toggle
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      NeoEdButton(
        onClick = { isBangla = false },
        backgroundColor = if (!isBangla) NeoEdYellow else NeoEdWhite,
        prefersReducedMotion = prefersReducedMotion,
        modifier = Modifier.weight(1f).testTag("neo_text_lang_en"),
      ) {
        Text(
          text = "English",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = NeoEdBlack,
          modifier = Modifier.padding(vertical = 12.dp),
        )
      }
      NeoEdButton(
        onClick = { isBangla = true },
        backgroundColor = if (isBangla) NeoEdYellow else NeoEdWhite,
        prefersReducedMotion = prefersReducedMotion,
        modifier = Modifier.weight(1f).testTag("neo_text_lang_bn"),
      ) {
        Text(
          text = "বাংলা",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = NeoEdBlack,
          modifier = Modifier.padding(vertical = 12.dp),
        )
      }
    }

    Spacer(Modifier.height(16.dp))

    // Upload Font row
    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Upload Font",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = NeoEdBlack,
        )
        Text(
          text = uploadSubtitle,
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          color = NeoEdMuted,
        )
      }
      NeoEdButton(
        onClick = { onUploadFont(isBangla) },
        backgroundColor = NeoEdPurple,
        prefersReducedMotion = prefersReducedMotion,
        modifier = Modifier.testTag("neo_text_upload_font_button"),
      ) {
        Text(
          text = "Upload Font",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = NeoEdWhite,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        )
      }
    }

    // Section label
    Text(
      text = sectionLabel,
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = NeoEdMuted,
      modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
    )

    // 3 dashed-bottom default styles
    NeoDashedStyleRow(
      text = headingText,
      fontSizeSp = 24f,
      isBold = true,
      textColor = NeoEdBlack,
      onClick = {
        onAddStyle("Heading", headingText, 82f, true, fontKey, false)
        onDismiss()
      },
      testTag = "neo_text_add_heading",
    )
    NeoDashedStyleRow(
      text = subheadingText,
      fontSizeSp = 18f,
      isBold = true,
      textColor = NeoEdBlack,
      onClick = {
        onAddStyle("Subheading", subheadingText, 54f, true, fontKey, false)
        onDismiss()
      },
      testTag = "neo_text_add_subheading",
    )
    NeoDashedStyleRow(
      text = bodyText,
      fontSizeSp = 15f,
      isBold = false,
      textColor = NeoEdMutedLight,
      onClick = {
        onAddStyle("Body text", bodyText, 38f, false, fontKey, false)
        onDismiss()
      },
      testTag = "neo_text_add_body",
    )

    // Add a text box link
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .padding(top = 16.dp, bottom = 4.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(role = Role.Button) {
            val boxText = if (isBangla) "টেক্সট বক্স লিখুন" else "Your text box"
            onAddStyle("Text box", boxText, 44f, false, fontKey, true)
            onDismiss()
          }
          .padding(vertical = 8.dp)
          .testTag("neo_text_add_textbox"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "T  Add a text box",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = NeoEdPurple,
      )
    }
  }
}

@Composable
private fun NeoDashedStyleRow(
  text: String,
  fontSizeSp: Float,
  isBold: Boolean,
  textColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 4.dp)
        .testTag(testTag),
  ) {
    Text(
      text = text,
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
      fontSize = fontSizeSp.sp,
      color = textColor,
      modifier = Modifier.padding(vertical = 13.dp),
    )
    Canvas(modifier = Modifier.fillMaxWidth().height(2.dp)) {
      drawLine(
        color = NeoEdDash,
        start = Offset(0f, 1f),
        end = Offset(size.width, 1f),
        strokeWidth = 2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
      )
    }
  }
}

/**
 * Exact neo-brutalist Download bottom sheet with PNG (Suggested), JPG, PDF, SVG, EPS,
 * file name with extension, Size slider, Quality chips, smooth switches, and Download CTA.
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
  var scaleInt by remember(visible) { mutableIntStateOf(1) }
  var quality by remember(visible) { mutableStateOf(ExportQualityOption.HIGH) }
  var transparentBg by remember(visible) { mutableStateOf(false) }
  var saveSettings by remember(visible) { mutableStateOf(false) }

  val isVector = selectedFormat == ExportFormat.SVG || selectedFormat == ExportFormat.EPS
  val isJpg = selectedFormat == ExportFormat.JPG
  val effectiveTransparent = transparentBg && !isJpg
  val outW = artboardWidthPx * scaleInt
  val outH = artboardHeightPx * scaleInt

  val infoLine =
    if (isVector) {
      "Vector · scales to any size"
    } else {
      val qLabel =
        if (isJpg) {
          when (quality) {
            ExportQualityOption.COMPRESS -> "Smaller file"
            ExportQualityOption.HIGH -> "High quality"
            ExportQualityOption.LIMIT_SIZE -> "Fits size limit"
          }
        } else {
          "Lossless"
        }
      "$outW × $outH px · ${scaleInt}x · 300 DPI · $qLabel"
    }

  NeoEditorSheetHost(
    visible = visible,
    prefersReducedMotion = prefersReducedMotion,
    testTag = "neo_download_sheet",
    onDismiss = onDismiss,
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        NeoEdButton(
          onClick = onDismiss,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.size(34.dp)
              .semantics { contentDescription = "Back" }
              .testTag("neo_dl_back_button"),
        ) {
          Text(
            text = "‹",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = NeoEdBlack,
          )
        }
        Text(
          text = "Download",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 24.sp,
          letterSpacing = (-0.48).sp,
          color = NeoEdBlack,
        )
      }
      Text(
        text = "Share",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = NeoEdPurple,
        modifier =
          Modifier.clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onShare)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("neo_dl_share_button"),
      )
    }

    // File type 3-column chips (PNG Suggested, JPG, PDF, SVG, EPS)
    Text(
      text = "File type",
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = NeoEdMuted,
      modifier = Modifier.padding(bottom = 6.dp),
    )

    ExportFormat.entries.chunked(3).forEachIndexed { rIdx, row ->
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = if (rIdx == 0) 10.dp else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        row.forEach { fmt ->
          val isOn = fmt == selectedFormat
          NeoEdButton(
            onClick = {
              selectedFormat = fmt
              if (fmt == ExportFormat.JPG) transparentBg = false
            },
            backgroundColor = if (isOn) NeoEdYellow else NeoEdWhite,
            prefersReducedMotion = prefersReducedMotion,
            modifier =
              Modifier.weight(1f)
                .testTag("neo_dl_format_${fmt.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = fmt.title,
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NeoEdBlack,
              )
              if (fmt.isSuggested) {
                Text(
                  text = "Suggested",
                  fontFamily = NeoEdSpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = NeoEdMutedLight,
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

    Spacer(Modifier.height(18.dp))

    // File name input with floating label and purple extension
    Box(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(52.dp)
            .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 14.dp, color = NeoEdBlack)
            .background(NeoEdWhite, RoundedCornerShape(14.dp))
            .border(2.5.dp, NeoEdBlack, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        BasicTextField(
          value = fileName,
          onValueChange = { fileName = it },
          singleLine = true,
          textStyle = TextStyle(
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = NeoEdBlack,
          ),
          cursorBrush = SolidColor(NeoEdBlack),
          modifier = Modifier.weight(1f).testTag("neo_dl_filename_input"),
        )
        Text(
          text = ".${selectedFormat.extension}",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = NeoEdPurple,
        )
      }
      Text(
        text = "File name",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = NeoEdBlack,
        modifier =
          Modifier.offset(x = 10.dp, y = (-10).dp)
            .background(NeoEdWhite)
            .padding(horizontal = 5.dp),
      )
    }

    Spacer(Modifier.height(18.dp))

    // Size slider
    Text(
      text = "Size",
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = NeoEdMuted,
    )
    Slider(
      value = scaleInt.toFloat(),
      onValueChange = { scaleInt = it.roundToInt().coerceIn(1, 4) },
      valueRange = 1f..4f,
      steps = 2,
      enabled = !isVector,
      colors =
        SliderDefaults.colors(
          thumbColor = NeoEdPink,
          activeTrackColor = NeoEdPink,
          inactiveTrackColor = NeoEdBlack.copy(alpha = 0.2f),
        ),
      modifier =
        Modifier.fillMaxWidth()
          .semantics { contentDescription = "Export scale" }
          .testTag("neo_dl_size_slider"),
    )
    Text(
      text = infoLine,
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = NeoEdMutedLight,
    )

    Spacer(Modifier.height(14.dp))

    // Quality 3-column chips
    Text(
      text = "Quality",
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = NeoEdMuted,
      modifier = Modifier.padding(bottom = 6.dp),
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ExportQualityOption.entries.forEach { opt ->
        val isOn = opt == quality
        NeoEdButton(
          onClick = { quality = opt },
          backgroundColor = if (isOn) NeoEdYellow else NeoEdWhite,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.weight(1f).testTag("neo_dl_quality_${opt.name.lowercase()}"),
        ) {
          Text(
            text = opt.label,
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = NeoEdBlack,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 11.dp),
          )
        }
      }
    }

    Spacer(Modifier.height(8.dp))

    // Smooth sliding switches
    NeoSwitchRow(
      label = "Transparent background",
      checked = effectiveTransparent,
      enabled = !isJpg,
      prefersReducedMotion = prefersReducedMotion,
      onToggle = { transparentBg = !transparentBg },
      testTag = "neo_dl_transparent_switch",
    )
    NeoSwitchRow(
      label = "Save download settings",
      checked = saveSettings,
      enabled = true,
      prefersReducedMotion = prefersReducedMotion,
      onToggle = { saveSettings = !saveSettings },
      testTag = "neo_dl_save_settings_switch",
    )

    Spacer(Modifier.height(10.dp))

    // Full-width yellow Download button
    NeoEdButton(
      onClick = {
        onDownload(
          selectedFormat,
          fileName.trim().ifBlank { "Custom Artboard" },
          scaleInt.toFloat(),
          quality,
          effectiveTransparent,
          saveSettings,
        )
      },
      enabled = !isExporting,
      backgroundColor = NeoEdYellow,
      cornerRadius = 12.dp,
      shadowHeight = 4.dp,
      prefersReducedMotion = prefersReducedMotion,
      modifier = Modifier.fillMaxWidth().testTag("neo_dl_submit_button"),
    ) {
      Text(
        text = if (isExporting) "Exporting…" else "Download ${selectedFormat.title}",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        color = NeoEdBlack,
        modifier = Modifier.padding(vertical = 15.dp),
      )
    }
  }
}

@Composable
private fun NeoSwitchRow(
  label: String,
  checked: Boolean,
  enabled: Boolean,
  prefersReducedMotion: Boolean,
  onToggle: () -> Unit,
  testTag: String,
) {
  val knobX by animateDpAsState(
    targetValue = if (checked) 25.dp else 3.dp,
    animationSpec = if (prefersReducedMotion) snap() else tween(durationMillis = 150),
    label = "switch_knob",
  )

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      fontFamily = NeoEdSpaceGrotesk,
      fontWeight = FontWeight.Medium,
      fontSize = 16.sp,
      color = NeoEdBlack,
    )
    Box(
      modifier =
        Modifier.width(52.dp)
          .height(30.dp)
          .graphicsLayer { alpha = if (enabled) 1f else 0.4f }
          .neoEdHardShadow(offsetY = 3.dp, cornerRadius = 16.dp, color = NeoEdBlack)
          .background(if (checked) NeoEdPink else NeoEdWhite, RoundedCornerShape(16.dp))
          .border(2.5.dp, NeoEdBlack, RoundedCornerShape(16.dp))
          .clip(RoundedCornerShape(16.dp))
          .clickable(enabled = enabled, role = Role.Switch, onClick = onToggle)
          .semantics { contentDescription = label }
          .testTag(testTag),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier =
          Modifier.offset { IntOffset(knobX.roundToPx(), 0) }
            .size(18.dp)
            .clip(CircleShape)
            .background(NeoEdBlack),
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
 * Neo-brutalist Save As bottom sheet: editable file name at top,
 * format selector with ONLY SVG, EPS, PDF, and a yellow Save button
 * that writes the exported file directly to the phone Downloads folder.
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
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Sheet header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Save as",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          color = NeoEdBlack,
        )
        NeoEdButton(
          onClick = onDismiss,
          backgroundColor = NeoEdWhite,
          cornerRadius = 10.dp,
          shadowHeight = 3.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.size(36.dp).semantics { contentDescription = "Close Save As" },
        ) {
          Text(
            text = "✕",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = NeoEdBlack,
          )
        }
      }

      // Editable file name field with floating label & purple extension badge
      Box(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 14.dp, color = NeoEdBlack)
              .background(NeoEdWhite, RoundedCornerShape(14.dp))
              .border(2.5.dp, NeoEdBlack, RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BasicTextField(
            value = fileName,
            onValueChange = { fileName = it },
            singleLine = true,
            cursorBrush = SolidColor(NeoEdBlack),
            textStyle =
              TextStyle(
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = NeoEdBlack,
              ),
            modifier = Modifier.weight(1f).testTag("save_as_filename_input"),
            decorationBox = { inner ->
              if (fileName.isEmpty()) {
                Text(
                  text = "Enter file name",
                  fontFamily = NeoEdSpaceGrotesk,
                  fontWeight = FontWeight.Medium,
                  fontSize = 16.sp,
                  color = NeoEdMuted,
                )
              }
              inner()
            },
          )
          Box(
            modifier =
              Modifier.background(NeoEdPurple, RoundedCornerShape(8.dp))
                .border(2.dp, NeoEdBlack, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = ".${selectedFormat.extension}",
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = NeoEdWhite,
            )
          }
        }
        Text(
          text = "File name",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = NeoEdBlack,
          modifier =
            Modifier.offset(x = 12.dp, y = (-8).dp)
              .background(NeoEdWhite)
              .padding(horizontal = 6.dp),
        )
      }

      // Format picker label
      Text(
        text = "Format",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = NeoEdBlack,
      )

      // ONLY 3 formats: SVG, EPS, PDF
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SAVE_AS_FORMATS.forEach { fmt ->
          val isOn = selectedFormat == fmt
          NeoEdButton(
            onClick = { selectedFormat = fmt },
            backgroundColor = if (isOn) NeoEdPurple else NeoEdWhite,
            cornerRadius = 14.dp,
            shadowHeight = 4.dp,
            prefersReducedMotion = prefersReducedMotion,
            modifier =
              Modifier.weight(1f)
                .testTag("save_as_format_${fmt.extension}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 14.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = fmt.title,
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = if (isOn) NeoEdWhite else NeoEdBlack,
                maxLines = 1,
              )
              Text(
                text = ".${fmt.extension}",
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (isOn) NeoEdWhite.copy(alpha = 0.85f) else NeoEdMuted,
                maxLines = 1,
              )
            }
          }
        }
      }

      Text(
        text = "Saves directly to your phone's Downloads folder.",
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = NeoEdMuted,
      )

      // Primary Save CTA
      NeoEdButton(
        onClick = {
          val safeName = fileName.trim().ifBlank { defaultTitle.ifBlank { "Custom Artboard" } }
          onSaveAs(selectedFormat, safeName)
        },
        enabled = !isExporting,
        backgroundColor = NeoEdYellow,
        cornerRadius = 16.dp,
        shadowHeight = 5.dp,
        prefersReducedMotion = prefersReducedMotion,
        modifier =
          Modifier.fillMaxWidth()
            .height(54.dp)
            .testTag("save_as_confirm_button"),
      ) {
        Text(
          text = if (isExporting) "Saving…" else "Save ${selectedFormat.title}",
          fontFamily = NeoEdSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          color = NeoEdBlack,
        )
      }
    }
  }
}

