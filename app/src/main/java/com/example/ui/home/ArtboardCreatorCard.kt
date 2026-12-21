package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

private enum class CreatorUnit(val label: String, val shortCode: String) {
  PIXELS("PIXELS", "PX"),
  INCHES("INCHES", "IN"),
  CENTIMETERS("CENTIMETERS", "CM"),
}

private enum class CreatorColorMode(val label: String) {
  RGB("RGB COLOR"),
  CMYK("CMYK COLOR"),
}

private enum class CreatorResolution(val title: String, val subtitle: String, val ppi: Int) {
  SCREEN("SCREEN", "72 PPI", 72),
  MEDIUM("MEDIUM", "150 PPI", 150),
  HIGH("HIGH", "300 PPI", 300),
}

private val CreatorSurface = Color(0xFFF6F4EF)
private val CreatorSurfaceBright = Color(0xFFFAF9F6)
private val CreatorWell = Color(0xFFE5E2DA)
private val CreatorWellBorder = Color(0xFFD7D3C9)
private val CreatorHighlight = Color(0xE6FFFFFF)
private val CreatorLabel = Color(0xFF6E6A61)
private val CreatorInk = Color(0xFF1A1815)
private val CreatorAmberTop = Color(0xFFF6B945)
private val CreatorAmberBottom = Color(0xFFE4961E)
private val CreatorAmberBrush = Brush.verticalGradient(listOf(CreatorAmberTop, CreatorAmberBottom))
private val CreatorShadowDark = Color(0x1C3A342B)
private val CreatorShadowAmber = Color(0x40D88A16)

private fun Modifier.creatorSoftShadow(
  offsetY: Dp = 4.dp,
  cornerRadius: Dp = 14.dp,
  color: Color = CreatorShadowDark,
): Modifier =
  this.drawBehind {
    val oy = offsetY.toPx()
    val cr = cornerRadius.toPx()
    val expand = 2.dp.toPx()
    drawRoundRect(
      color = color.copy(alpha = color.alpha * 0.45f),
      topLeft = Offset(-expand, oy * 0.85f),
      size = Size(size.width + expand * 2f, size.height + expand * 1.2f),
      cornerRadius = CornerRadius(cr + expand, cr + expand),
    )
    drawRoundRect(
      color = color,
      topLeft = Offset(0f, oy * 0.65f),
      size = size,
      cornerRadius = CornerRadius(cr, cr),
    )
  }

private fun fmtUnitVal(v: Double, unit: CreatorUnit): String =
  when (unit) {
    CreatorUnit.PIXELS -> v.roundToInt().coerceAtLeast(1).toString()
    CreatorUnit.INCHES,
    CreatorUnit.CENTIMETERS -> String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
  }

private fun toPixels(raw: Double, unit: CreatorUnit, ppi: Int): Double =
  when (unit) {
    CreatorUnit.PIXELS -> raw
    CreatorUnit.INCHES -> raw * ppi
    CreatorUnit.CENTIMETERS -> (raw / 2.54) * ppi
  }

private fun fromPixels(px: Double, unit: CreatorUnit, ppi: Int): Double =
  when (unit) {
    CreatorUnit.PIXELS -> px
    CreatorUnit.INCHES -> px / ppi
    CreatorUnit.CENTIMETERS -> (px / ppi) * 2.54
  }

/**
 * Full-page Warm Neumorphic Soft UI artboard creator card matching the user's exact reference screenshot.
 */
@Composable
internal fun ArtboardCreatorCard(
  onCreate: (title: String, widthPx: Int, heightPx: Int, unitLabel: String, artboardsCount: Int, colorModeLabel: String, ppi: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var name by remember { mutableStateOf("Untitled-1") }
  var unit by remember { mutableStateOf(CreatorUnit.PIXELS) }
  var widthText by remember { mutableStateOf("1080") }
  var heightText by remember { mutableStateOf("1080") }
  var isPortrait by remember { mutableStateOf(true) }
  var artboardsCount by remember { mutableIntStateOf(1) }
  var bleedTop by remember { mutableStateOf("0") }
  var bleedBottom by remember { mutableStateOf("0") }
  var bleedLeft by remember { mutableStateOf("0") }
  var bleedRight by remember { mutableStateOf("0") }
  var bleedLinked by remember { mutableStateOf(true) }
  var colorMode by remember { mutableStateOf(CreatorColorMode.RGB) }
  var resolution by remember { mutableStateOf(CreatorResolution.SCREEN) }

  fun updateBleed(raw: String, slot: Int) {
    val clean = raw.filter { it.isDigit() || it == '.' }.take(5)
    if (bleedLinked) {
      bleedTop = clean
      bleedBottom = clean
      bleedLeft = clean
      bleedRight = clean
    } else {
      when (slot) {
        0 -> bleedTop = clean
        1 -> bleedBottom = clean
        2 -> bleedLeft = clean
        else -> bleedRight = clean
      }
    }
  }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .creatorSoftShadow(offsetY = 6.dp, cornerRadius = 28.dp, color = CreatorShadowDark)
        .background(CreatorSurface, RoundedCornerShape(28.dp))
        .border(1.dp, CreatorHighlight, RoundedCornerShape(28.dp))
        .padding(horizontal = 16.dp, vertical = 16.dp)
        .testTag("artboard_creator_card"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // NAME
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      SectionCapLabel("NAME")
      CreatorWellTextField(
        value = name,
        onValueChange = { name = it },
        keyboardType = KeyboardType.Text,
        testTag = "creator_name_input",
      )
    }

    // UNITS
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      SectionCapLabel("UNITS")
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(CreatorWell, RoundedCornerShape(14.dp))
            .border(1.dp, CreatorWellBorder, RoundedCornerShape(14.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        CreatorUnit.entries.forEach { targetUnit ->
          val active = unit == targetUnit
          CreatorSegmentButton(
            text = targetUnit.label,
            selected = active,
            onClick = {
              if (targetUnit != unit) {
                val curW = toPixels(widthText.toDoubleOrNull() ?: 1080.0, unit, resolution.ppi)
                val curH = toPixels(heightText.toDoubleOrNull() ?: 1080.0, unit, resolution.ppi)
                widthText = fmtUnitVal(fromPixels(curW, targetUnit, resolution.ppi), targetUnit)
                heightText = fmtUnitVal(fromPixels(curH, targetUnit, resolution.ppi), targetUnit)
                unit = targetUnit
              }
            },
            modifier = Modifier.weight(1f).testTag("creator_unit_${targetUnit.name.lowercase()}"),
          )
        }
      }
    }

    // WIDTH & HEIGHT
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SectionCapLabel("WIDTH")
        CreatorWellTextField(
          value = widthText,
          onValueChange = { raw ->
            val clean =
              if (unit == CreatorUnit.PIXELS) raw.filter { it.isDigit() }.take(5)
              else raw.filter { it.isDigit() || it == '.' }.take(7)
            widthText = clean
            val w = clean.toDoubleOrNull() ?: 0.0
            val h = heightText.toDoubleOrNull() ?: 0.0
            if (w > 0 && h > 0 && w != h) isPortrait = h > w
          },
          keyboardType = if (unit == CreatorUnit.PIXELS) KeyboardType.Number else KeyboardType.Decimal,
          testTag = "creator_width_input",
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SectionCapLabel("HEIGHT")
        CreatorWellTextField(
          value = heightText,
          onValueChange = { raw ->
            val clean =
              if (unit == CreatorUnit.PIXELS) raw.filter { it.isDigit() }.take(5)
              else raw.filter { it.isDigit() || it == '.' }.take(7)
            heightText = clean
            val w = widthText.toDoubleOrNull() ?: 0.0
            val h = clean.toDoubleOrNull() ?: 0.0
            if (w > 0 && h > 0 && w != h) isPortrait = h > w
          },
          keyboardType = if (unit == CreatorUnit.PIXELS) KeyboardType.Number else KeyboardType.Decimal,
          testTag = "creator_height_input",
        )
      }
    }

    // ORIENTATION & ARTBOARDS
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Bottom,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SectionCapLabel("ORIENTATION")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OrientationToggleTile(
            portrait = true,
            selected = isPortrait,
            onClick = {
              if (!isPortrait) {
                isPortrait = true
                val w = widthText.toDoubleOrNull() ?: 1080.0
                val h = heightText.toDoubleOrNull() ?: 1080.0
                if (w > h) {
                  val tmp = widthText
                  widthText = heightText
                  heightText = tmp
                }
              }
            },
            modifier = Modifier.weight(1f).testTag("creator_orientation_portrait"),
          )
          OrientationToggleTile(
            portrait = false,
            selected = !isPortrait,
            onClick = {
              if (isPortrait) {
                isPortrait = false
                val w = widthText.toDoubleOrNull() ?: 1080.0
                val h = heightText.toDoubleOrNull() ?: 1080.0
                if (h > w) {
                  val tmp = widthText
                  widthText = heightText
                  heightText = tmp
                }
              }
            },
            modifier = Modifier.weight(1f).testTag("creator_orientation_landscape"),
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SectionCapLabel("ARTBOARDS")
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .height(42.dp)
              .background(CreatorWell, RoundedCornerShape(999.dp))
              .border(1.dp, CreatorWellBorder, RoundedCornerShape(999.dp))
              .padding(horizontal = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(34.dp)
                .creatorSoftShadow(offsetY = 2.dp, cornerRadius = 17.dp)
                .background(CreatorSurfaceBright, CircleShape)
                .border(1.dp, CreatorHighlight, CircleShape)
                .clip(CircleShape)
                .clickable(role = Role.Button) {
                  artboardsCount = (artboardsCount - 1).coerceAtLeast(1)
                }
                .semantics { contentDescription = "Decrease artboards" }
                .testTag("creator_artboards_minus"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Remove, contentDescription = null, tint = CreatorInk, modifier = Modifier.size(16.dp))
          }
          Text(
            text = artboardsCount.toString(),
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = CreatorInk,
          )
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(34.dp)
                .creatorSoftShadow(offsetY = 2.dp, cornerRadius = 17.dp)
                .background(CreatorSurfaceBright, CircleShape)
                .border(1.dp, CreatorHighlight, CircleShape)
                .clip(CircleShape)
                .clickable(role = Role.Button) {
                  artboardsCount = (artboardsCount + 1).coerceAtMost(20)
                }
                .semantics { contentDescription = "Increase artboards" }
                .testTag("creator_artboards_plus"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = CreatorInk, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // BLEED (PX)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      SectionCapLabel("BLEED (${unit.shortCode})")
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        BleedField("TOP", bleedTop, { updateBleed(it, 0) }, Modifier.weight(1f), "creator_bleed_top")
        BleedField("BOTTOM", bleedBottom, { updateBleed(it, 1) }, Modifier.weight(1f), "creator_bleed_bottom")
        BleedField("LEFT", bleedLeft, { updateBleed(it, 2) }, Modifier.weight(1f), "creator_bleed_left")
        BleedField("RIGHT", bleedRight, { updateBleed(it, 3) }, Modifier.weight(1f), "creator_bleed_right")

        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .width(50.dp)
              .height(40.dp)
              .creatorSoftShadow(
                offsetY = 3.dp,
                cornerRadius = 12.dp,
                color = if (bleedLinked) CreatorShadowAmber else CreatorShadowDark,
              )
              .then(
                if (bleedLinked) Modifier.background(CreatorAmberBrush, RoundedCornerShape(12.dp))
                else Modifier.background(CreatorSurfaceBright, RoundedCornerShape(12.dp))
              )
              .border(
                1.dp,
                if (bleedLinked) Color(0x45FFFFFF) else CreatorHighlight,
                RoundedCornerShape(12.dp),
              )
              .clip(RoundedCornerShape(12.dp))
              .clickable(role = Role.Button) { bleedLinked = !bleedLinked }
              .semantics { contentDescription = if (bleedLinked) "Unlink bleed values" else "Link bleed values" }
              .testTag("creator_bleed_link"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (bleedLinked) Icons.Rounded.Link else Icons.Rounded.LinkOff,
            contentDescription = null,
            tint = CreatorInk,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    // COLOR MODE
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      SectionCapLabel("COLOR MODE")
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(CreatorWell, RoundedCornerShape(14.dp))
            .border(1.dp, CreatorWellBorder, RoundedCornerShape(14.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        CreatorColorMode.entries.forEach { mode ->
          CreatorSegmentButton(
            text = mode.label,
            selected = colorMode == mode,
            onClick = { colorMode = mode },
            modifier = Modifier.weight(1f).testTag("creator_color_${mode.name.lowercase()}"),
          )
        }
      }
    }

    // RESOLUTION (RASTER EFFECTS)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      SectionCapLabel("RESOLUTION (RASTER EFFECTS)")
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CreatorResolution.entries.forEach { res ->
          val active = resolution == res
          Box(
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .creatorSoftShadow(
                  offsetY = 3.dp,
                  cornerRadius = 14.dp,
                  color = if (active) CreatorShadowAmber else CreatorShadowDark,
                )
                .then(
                  if (active) Modifier.background(CreatorAmberBrush, RoundedCornerShape(14.dp))
                  else Modifier.background(CreatorSurfaceBright, RoundedCornerShape(14.dp))
                )
                .border(
                  1.dp,
                  if (active) Color(0x45FFFFFF) else CreatorHighlight,
                  RoundedCornerShape(14.dp),
                )
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.RadioButton) { resolution = res }
                .testTag("creator_res_${res.ppi}"),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = res.title,
                fontFamily = NeoSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                lineHeight = 13.sp,
                color = CreatorInk,
                maxLines = 1,
              )
              Text(
                text = res.subtitle,
                fontFamily = NeoSpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = CreatorInk.copy(alpha = 0.7f),
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    Spacer(Modifier.height(2.dp))

    // CREATE button
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shiftY = if (pressed) 1.5.dp else 0.dp
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(50.dp)
          .offset(y = shiftY)
          .creatorSoftShadow(
            offsetY = if (pressed) 1.dp else 4.dp,
            cornerRadius = 16.dp,
            color = CreatorShadowAmber,
          )
          .background(CreatorAmberBrush, RoundedCornerShape(16.dp))
          .border(1.dp, Color(0x45FFFFFF), RoundedCornerShape(16.dp))
          .clip(RoundedCornerShape(16.dp))
          .clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = {
              val wRaw = widthText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1080.0
              val hRaw = heightText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1080.0
              val wPx = toPixels(wRaw, unit, resolution.ppi).roundToInt().coerceIn(50, 8000)
              val hPx = toPixels(hRaw, unit, resolution.ppi).roundToInt().coerceIn(50, 8000)
              val finalName = name.trim().ifEmpty { "Untitled-1" }
              onCreate(finalName, wPx, hPx, unit.shortCode, artboardsCount, colorMode.name, resolution.ppi)
            },
          )
          .testTag("creator_submit_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "CREATE",
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 0.8.sp,
        color = CreatorInk,
      )
    }
  }
}

@Composable
private fun SectionCapLabel(text: String) {
  Text(
    text = text,
    fontFamily = NeoSpaceGrotesk,
    fontWeight = FontWeight.SemiBold,
    fontSize = 10.5.sp,
    letterSpacing = 0.6.sp,
    color = CreatorLabel,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun CreatorWellTextField(
  value: String,
  onValueChange: (String) -> Unit,
  keyboardType: KeyboardType,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(40.dp)
        .background(CreatorWell, RoundedCornerShape(12.dp))
        .border(1.dp, CreatorWellBorder, RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      textStyle = TextStyle(
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        color = CreatorInk,
      ),
      cursorBrush = SolidColor(CreatorInk),
      modifier = Modifier.fillMaxWidth().testTag(testTag),
    )
  }
}

@Composable
private fun BleedField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(
      text = label,
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Medium,
      fontSize = 9.5.sp,
      letterSpacing = 0.3.sp,
      color = CreatorLabel,
      maxLines = 1,
    )
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(40.dp)
          .background(CreatorWell, RoundedCornerShape(12.dp))
          .border(1.dp, CreatorWellBorder, RoundedCornerShape(12.dp))
          .padding(horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = TextStyle(
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          color = CreatorInk,
          textAlign = TextAlign.Center,
        ),
        cursorBrush = SolidColor(CreatorInk),
        modifier = Modifier.fillMaxWidth().testTag(testTag),
      )
    }
  }
}

@Composable
private fun CreatorSegmentButton(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .height(38.dp)
        .then(
          if (selected) {
            Modifier
              .creatorSoftShadow(offsetY = 2.dp, cornerRadius = 11.dp, color = CreatorShadowAmber)
              .background(CreatorAmberBrush, RoundedCornerShape(11.dp))
          } else {
            Modifier
              .background(CreatorSurfaceBright, RoundedCornerShape(11.dp))
              .border(1.dp, CreatorHighlight, RoundedCornerShape(11.dp))
          }
        )
        .clip(RoundedCornerShape(11.dp))
        .clickable(role = Role.Tab, onClick = onClick)
        .padding(horizontal = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 10.5.sp,
      letterSpacing = 0.2.sp,
      color = CreatorInk,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun OrientationToggleTile(
  portrait: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .height(42.dp)
        .creatorSoftShadow(
          offsetY = 2.dp,
          cornerRadius = 12.dp,
          color = if (selected) CreatorShadowAmber else CreatorShadowDark,
        )
        .then(
          if (selected) Modifier.background(CreatorAmberBrush, RoundedCornerShape(12.dp))
          else Modifier.background(CreatorSurfaceBright, RoundedCornerShape(12.dp))
        )
        .border(
          1.dp,
          if (selected) Color(0x45FFFFFF) else CreatorHighlight,
          RoundedCornerShape(12.dp),
        )
        .clip(RoundedCornerShape(12.dp))
        .clickable(role = Role.RadioButton, onClick = onClick)
        .semantics { contentDescription = if (portrait) "Portrait orientation" else "Landscape orientation" },
    contentAlignment = Alignment.Center,
  ) {
    val rectW = if (portrait) 12.dp else 18.dp
    val rectH = if (portrait) 17.dp else 13.dp
    Box(
      modifier =
        Modifier.size(width = rectW, height = rectH)
          .border(1.8.dp, CreatorInk, RoundedCornerShape(2.5.dp)),
    )
  }
}
