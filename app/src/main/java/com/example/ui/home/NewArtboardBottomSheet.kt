package com.example.ui.home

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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class ArtboardUnit(val label: String) {
  PX("px"),
  IN("inch"),
}

private fun r2(v: Double): Double = kotlin.math.round(v * 100.0) / 100.0

private fun formatNum(v: Double): String {
  val rounded = r2(v)
  return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
  else rounded.toString()
}

/**
 * Exact neo-brutalist "New artboard" bottom sheet matching the user's HTML spec with:
 * - Spring slide-up, overlay fade, drag-down to dismiss
 * - Sliding px / inch yellow highlight toggle
 * - Smoothly animating preview rectangle on diagonal checkerboard
 * - 72–300 ppi slider + 72/150/300 chips + purple info box + yellow Create artboard button
 */
@Composable
internal fun NeoNewArtboardBottomSheet(
  visible: Boolean,
  initialTitle: String,
  initialWidthPx: Int,
  initialHeightPx: Int,
  initialPpi: Int,
  prefersReducedMotion: Boolean,
  onDismiss: () -> Unit,
  onCreate: (title: String, widthPx: Int, heightPx: Int, ppi: Int) -> Unit,
) {
  var unit by remember(visible, initialWidthPx, initialHeightPx, initialPpi) {
    mutableStateOf(ArtboardUnit.PX)
  }
  var ppi by remember(visible, initialPpi) {
    mutableIntStateOf(initialPpi.coerceIn(72, 300))
  }
  var widthText by remember(visible, initialWidthPx) {
    mutableStateOf(initialWidthPx.coerceAtLeast(1).toString())
  }
  var heightText by remember(visible, initialHeightPx) {
    mutableStateOf(initialHeightPx.coerceAtLeast(1).toString())
  }

  val numericW = widthText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val numericH = heightText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

  val pxW = if (unit == ArtboardUnit.PX) numericW else numericW * ppi
  val pxH = if (unit == ArtboardUnit.PX) numericH else numericH * ppi
  val inW = if (ppi > 0) pxW / ppi else 0.0
  val inH = if (ppi > 0) pxH / ppi else 0.0

  val scope = rememberCoroutineScope()
  val density = LocalDensity.current
  val offScreenPx = with(density) { 760.dp.toPx() }
  val dragOffsetY = remember { mutableFloatStateOf(0f) }

  val sheetProgress by animateFloatAsState(
    targetValue = if (visible) 0f else 1f,
    animationSpec =
      if (prefersReducedMotion) snap()
      else if (visible) spring(dampingRatio = 0.80f, stiffness = 360f)
      else tween(durationMillis = 200),
    label = "sheet_slide",
  )

  val overlayAlpha by animateFloatAsState(
    targetValue = if (visible) 0.5f else 0f,
    animationSpec = if (prefersReducedMotion) snap() else tween(durationMillis = 200),
    label = "overlay_fade",
  )

  LaunchedEffect(visible) {
    if (visible) {
      dragOffsetY.floatValue = 0f
    }
  }

  val keepMounted = visible || overlayAlpha > 0.01f || sheetProgress < 0.99f
  if (!keepMounted) return

  val dismissThresholdPx = with(density) { 120.dp.toPx() }

  Box(modifier = Modifier.fillMaxSize()) {
    // Dark fade overlay
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(NeoBlack.copy(alpha = overlayAlpha))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = visible,
            onClick = onDismiss,
          ),
    )

    // Sheet container
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .graphicsLayer {
            translationY = (sheetProgress * offScreenPx) + dragOffsetY.floatValue
          }
          .background(NeoCream, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
          .border(3.dp, NeoBlack, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
          .pointerInput(visible) {
            if (!visible) return@pointerInput
            detectVerticalDragGestures(
              onVerticalDrag = { _, dragAmount ->
                val next = (dragOffsetY.floatValue + dragAmount).coerceAtLeast(0f)
                dragOffsetY.floatValue = next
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
          .navigationBarsPadding()
          .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 22.dp)
          .testTag("new_artboard_sheet"),
    ) {
      // Grab handle
      Box(
        modifier =
          Modifier.align(Alignment.CenterHorizontally)
            .padding(bottom = 12.dp)
            .width(46.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(NeoBlack),
      )

      // Header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = initialTitle.ifBlank { "New artboard" },
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          letterSpacing = (-0.44).sp,
          color = NeoBlack,
          maxLines = 1,
        )
        NeoCloseButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("new_artboard_close_button"),
        )
      }

      Spacer(Modifier.height(14.dp))

      // px / inch segmented toggle with smooth sliding yellow highlight
      NeoUnitToggle(
        selected = unit,
        prefersReducedMotion = prefersReducedMotion,
        onSelect = { targetUnit ->
          if (targetUnit != unit) {
            val curW = widthText.toDoubleOrNull() ?: 0.0
            val curH = heightText.toDoubleOrNull() ?: 0.0
            if (targetUnit == ArtboardUnit.IN) {
              widthText = formatNum(r2(curW / ppi))
              heightText = formatNum(r2(curH / ppi))
            } else {
              widthText = (curW * ppi).roundToInt().coerceAtLeast(1).toString()
              heightText = (curH * ppi).roundToInt().coerceAtLeast(1).toString()
            }
            unit = targetUnit
          }
        },
      )

      Spacer(Modifier.height(14.dp))

      // Width × Height inputs
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        NeoDimensionField(
          label = "Width",
          value = widthText,
          onValueChange = { widthText = it },
          modifier = Modifier.weight(1f),
          inputTag = "new_artboard_width_input",
        )
        Text(
          text = "×",
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          color = NeoBlack,
          modifier = Modifier.padding(top = 18.dp),
        )
        NeoDimensionField(
          label = "Height",
          value = heightText,
          onValueChange = { heightText = it },
          modifier = Modifier.weight(1f),
          inputTag = "new_artboard_height_input",
        )
      }

      Spacer(Modifier.height(14.dp))

      // Checkerboard preview box with smoothly animating artboard rectangle
      val maxSide = max(pxW, pxH).takeIf { it > 0.0 } ?: 1.0
      val scaleFactor = 64.0 / maxSide
      val targetPreviewW = max(8.0, pxW * scaleFactor).dp
      val targetPreviewH = max(8.0, pxH * scaleFactor).dp
      val animatedPreviewW by animateDpAsState(
        targetValue = targetPreviewW,
        animationSpec =
          if (prefersReducedMotion) snap()
          else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "preview_width",
      )
      val animatedPreviewH by animateDpAsState(
        targetValue = targetPreviewH,
        animationSpec =
          if (prefersReducedMotion) snap()
          else spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "preview_height",
      )

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(NeoCream)
            .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
      ) {
        // 45-degree repeating checkerboard stripes (#f0ecdf 0..8dp, #fbf9f4 8..16dp)
        Canvas(modifier = Modifier.fillMaxSize()) {
          val stripe = 8.dp.toPx()
          val period = stripe * 2f
          val span = size.width + size.height
          var offset = -size.height
          while (offset < span) {
            val path = Path().apply {
              moveTo(offset, 0f)
              lineTo(offset + stripe, 0f)
              lineTo(offset + stripe + size.height, size.height)
              lineTo(offset + size.height, size.height)
              close()
            }
            drawPath(path, color = NeoCreamStripe)
            offset += period
          }
        }
        Box(
          modifier =
            Modifier.width(animatedPreviewW)
              .height(animatedPreviewH)
              .neoHardShadow(offsetX = 4.dp, offsetY = 4.dp, cornerRadius = 0.dp, color = NeoPurple)
              .background(NeoWhite)
              .border(2.5.dp, NeoBlack),
        )
      }

      Spacer(Modifier.height(14.dp))

      // Resolution label & value
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Text(
          text = "Resolution",
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = NeoBlack,
        )
        Text(
          text = "$ppi ppi",
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 22.sp,
          color = NeoBlack,
        )
      }

      Slider(
        value = ppi.toFloat(),
        onValueChange = { next -> ppi = next.roundToInt().coerceIn(72, 300) },
        valueRange = 72f..300f,
        colors =
          SliderDefaults.colors(
            thumbColor = NeoPink,
            activeTrackColor = NeoPink,
            inactiveTrackColor = NeoBlack.copy(alpha = 0.2f),
          ),
        modifier =
          Modifier.fillMaxWidth()
            .semantics { contentDescription = "Resolution in ppi" }
            .testTag("new_artboard_ppi_slider"),
      )

      // Preset ppi chips (72, 150, 300)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(72, 150, 300).forEach { chipPpi ->
          val isOn = ppi == chipPpi
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .neoHardShadow(offsetY = 3.dp, cornerRadius = 10.dp, color = NeoBlack)
                .background(if (isOn) NeoPink else NeoWhite, RoundedCornerShape(10.dp))
                .border(2.5.dp, NeoBlack, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { ppi = chipPpi }
                .padding(vertical = 8.dp)
                .testTag("new_artboard_ppi_chip_$chipPpi"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = chipPpi.toString(),
              fontFamily = NeoSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = NeoBlack,
            )
          }
        }
      }

      Spacer(Modifier.height(14.dp))

      // Purple info summary box
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(NeoPurple, RoundedCornerShape(12.dp))
            .border(2.5.dp, NeoBlack, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
      ) {
        Text(
          text = "${pxW.roundToInt()} × ${pxH.roundToInt()} px\n${formatNum(inW)} × ${formatNum(inH)} in at $ppi ppi",
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          lineHeight = 19.sp,
          color = NeoWhite,
        )
      }

      Spacer(Modifier.height(14.dp))

      // Yellow "Create artboard" CTA button
      val goInteraction = remember { MutableInteractionSource() }
      val goPressed by goInteraction.collectIsPressedAsState()
      val goShiftY = if (goPressed) 4.dp else 0.dp
      val goShadowY = if (goPressed) 1.dp else 5.dp

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .offset(y = goShiftY)
            .neoHardShadow(offsetY = goShadowY, cornerRadius = 14.dp, color = NeoBlack)
            .background(NeoYellow, RoundedCornerShape(14.dp))
            .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(
              interactionSource = goInteraction,
              indication = null,
              role = Role.Button,
              onClick = {
                val finalW = pxW.roundToInt().coerceIn(50, 8000)
                val finalH = pxH.roundToInt().coerceIn(50, 8000)
                onCreate(initialTitle.ifBlank { "Untitled Design" }, finalW, finalH, ppi)
              },
            )
            .padding(14.dp)
            .testTag("new_artboard_create_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Create artboard",
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          color = NeoBlack,
        )
      }
    }
  }
}

@Composable
private fun NeoCloseButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .size(34.dp)
        .neoHardShadow(offsetY = 3.dp, cornerRadius = 10.dp, color = NeoBlack)
        .background(NeoWhite, RoundedCornerShape(10.dp))
        .border(2.5.dp, NeoBlack, RoundedCornerShape(10.dp))
        .clip(RoundedCornerShape(10.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .semantics { contentDescription = "Close" },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "✕",
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 16.sp,
      color = NeoBlack,
    )
  }
}

@Composable
private fun NeoUnitToggle(
  selected: ArtboardUnit,
  prefersReducedMotion: Boolean,
  onSelect: (ArtboardUnit) -> Unit,
) {
  BoxWithConstraints(
    modifier =
      Modifier.fillMaxWidth()
        .height(44.dp)
        .neoHardShadow(offsetY = 4.dp, cornerRadius = 12.dp, color = NeoBlack)
        .background(NeoWhite, RoundedCornerShape(12.dp))
        .border(2.5.dp, NeoBlack, RoundedCornerShape(12.dp))
        .clip(RoundedCornerShape(12.dp)),
  ) {
    val halfWidth = maxWidth / 2
    val targetOffset = if (selected == ArtboardUnit.PX) 0.dp else halfWidth
    val slideOffset by animateDpAsState(
      targetValue = targetOffset,
      animationSpec =
        if (prefersReducedMotion) snap()
        else spring(dampingRatio = 0.80f, stiffness = 420f),
      label = "unit_toggle_slide",
    )

    // Sliding yellow highlight pill behind active label
    Box(
      modifier =
        Modifier.offset { IntOffset(slideOffset.roundToPx(), 0) }
          .width(halfWidth)
          .fillMaxHeight()
          .background(NeoYellow),
    )

    // Center dividing border
    Box(
      modifier =
        Modifier.align(Alignment.Center)
          .width(2.5.dp)
          .fillMaxHeight()
          .background(NeoBlack),
    )

    Row(modifier = Modifier.fillMaxSize()) {
      ArtboardUnit.entries.forEach { u ->
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = { onSelect(u) },
              )
              .testTag("unit_toggle_${u.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = u.label,
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = NeoBlack,
          )
        }
      }
    }
  }
}

@Composable
private fun NeoDimensionField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  inputTag: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = label,
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = NeoBlack,
    )
    Spacer(Modifier.height(4.dp))
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .neoHardShadow(offsetY = 4.dp, cornerRadius = 12.dp, color = NeoBlack)
          .background(NeoWhite, RoundedCornerShape(12.dp))
          .border(2.5.dp, NeoBlack, RoundedCornerShape(12.dp))
          .padding(horizontal = 12.dp, vertical = 11.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = { raw ->
          if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
            onValueChange(raw)
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = TextStyle(
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          color = NeoBlack,
        ),
        cursorBrush = SolidColor(NeoBlack),
        modifier = Modifier.fillMaxWidth().testTag(inputTag),
      )
    }
  }
}
