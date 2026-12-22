package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.TemplatesCatalog
import com.example.model.DesignPreset
import com.example.model.parseHexColor
import com.example.ui.theme.DarkIndigoTile
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.IndigoTint
import java.util.Locale
import kotlin.math.roundToInt

enum class ArtboardUnit(val label: String, val dpiFactor: Float) {
  PX("px", 1f),
  IN("in", 300f),
  CM("cm", 300f / 2.54f),
  MM("mm", 300f / 25.4f);

  fun toPixels(value: Float): Int = (value * dpiFactor).roundToInt()

  fun formatFromPixels(px: Int): String {
    if (this == PX) return px.toString()
    val raw = px / dpiFactor
    return String.format(Locale.US, "%.2f", raw).trimEnd('0').trimEnd('.')
  }
}

fun computeArtboardRatioSummary(widthPx: Int, heightPx: Int): String {
  val w = widthPx.coerceAtLeast(1)
  val h = heightPx.coerceAtLeast(1)
  val divisor = gcd(w, h)
  val rw = w / divisor
  val rh = h / divisor
  val ratioLabel =
    if (rw <= 32 && rh <= 32) "$rw:$rh"
    else {
      val dec = w.toFloat() / h.toFloat()
      String.format(Locale.US, "%.2f:1", dec)
    }
  val orientation =
    when {
      w == h -> "Square"
      w > h -> "Landscape"
      else -> "Portrait"
    }
  return "$ratioLabel • $orientation"
}

private fun gcd(a: Int, b: Int): Int {
  var x = a
  var y = b
  while (y != 0) {
    val t = x % y
    x = y
    y = t
  }
  return x.coerceAtLeast(1)
}

private val ArtboardBackdropSwatches =
  listOf(
    "#FFFFFF",
    "#F8FAFC",
    "#FEF3C7",
    "#FFE4E6",
    "#DBEAFE",
    "#D1FAE5",
    "#F3E8FF",
    "#0F172A",
    "#1E1B4B",
    "#000000",
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomArtboardBottomSheet(
  onDismiss: () -> Unit,
  onCreate: (title: String, presetName: String, widthPx: Int, heightPx: Int, backgroundColorHex: String) -> Unit,
  onImportPhoto: (() -> Unit)? = null,
  initialTitle: String = "Custom Artboard",
  initialWidthPx: Int = 1080,
  initialHeightPx: Int = 1080,
  initialPresetName: String = "Custom",
  initialBackgroundHex: String = "#FFFFFF",
  confirmButtonLabel: String = "Create Artboard",
  sheetTitle: String = "New Custom Artboard",
  darkTheme: Boolean = true,
  showPresetsAndBackground: Boolean = true,
  showArtboardCountControl: Boolean = false,
  initialArtboardCount: Int = 1,
  onArtboardCountConfirm: ((Int) -> Unit)? = null,
  sheetHeightFraction: Float = 0.88f,
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val hideKeyboard: () -> Unit = {
    focusManager.clearFocus()
    keyboardController?.hide()
  }

  var titleText by remember { mutableStateOf(initialTitle) }
  var selectedUnit by remember { mutableStateOf(ArtboardUnit.PX) }
  var widthInput by remember { mutableStateOf(initialWidthPx.toString()) }
  var heightInput by remember { mutableStateOf(initialHeightPx.toString()) }
  var selectedPresetName by remember { mutableStateOf(initialPresetName) }
  var selectedBgHex by remember { mutableStateOf(initialBackgroundHex) }
  var artboardCount by remember(initialArtboardCount) { mutableIntStateOf(initialArtboardCount.coerceIn(1, 20)) }

  val parsedWidthPx =
    remember(widthInput, selectedUnit) {
      val v = widthInput.toFloatOrNull()
      if (v != null && v > 0f) selectedUnit.toPixels(v) else null
    }
  val parsedHeightPx =
    remember(heightInput, selectedUnit) {
      val v = heightInput.toFloatOrNull()
      if (v != null && v > 0f) selectedUnit.toPixels(v) else null
    }

  val isValidSize =
    parsedWidthPx != null &&
      parsedHeightPx != null &&
      parsedWidthPx in 50..8000 &&
      parsedHeightPx in 50..8000

  val previewW = (parsedWidthPx ?: initialWidthPx).coerceIn(50, 8000)
  val previewH = (parsedHeightPx ?: initialHeightPx).coerceIn(50, 8000)

  val sheetBg = if (darkTheme) Color(0xFF131829) else Color(0xFFF6F4EF)
  val cardBg = if (darkTheme) Color(0xFF1C233B) else Color(0xFFEAE7DF)
  val borderColor = if (darkTheme) Color(0xFF28314D) else Color(0xFFDAD6CC)
  val primaryText = if (darkTheme) Color(0xFFF9FAFB) else Color(0xFF1A1815)
  val secondaryText = if (darkTheme) Color(0xFF9CA3AF) else Color(0xFF6E6A61)
  val accentColor = if (darkTheme) ElectricIndigo else Color(0xFFE4961E)
  val tileBg = if (darkTheme) DarkIndigoTile else Color(0xFFFFF3DC)

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = cardBg,
      unfocusedContainerColor = cardBg,
      focusedBorderColor = accentColor,
      unfocusedBorderColor = borderColor,
      focusedTextColor = primaryText,
      unfocusedTextColor = primaryText,
      focusedLabelColor = accentColor,
      unfocusedLabelColor = secondaryText,
    )

  PinnedSheetDialog(
    onDismissRequest = onDismiss,
    heightFraction = sheetHeightFraction,
    containerColor = sheetBg,
  ) {
    // Subtle handle pill
    Box(
      modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.width(36.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(secondaryText.copy(alpha = 0.35f))
      )
    }

    // Fixed Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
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
                .background(tileBg)
                .border(1.dp, if (darkTheme) Color(0xFF28314D) else IndigoBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AspectRatio,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(22.dp),
            )
          }
          Column {
            Text(
              text = sheetTitle,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = primaryText,
            )
            Text(
              text = "Custom dimensions from 50 to 8000 px",
              style = MaterialTheme.typography.labelSmall,
              color = secondaryText,
            )
          }
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("custom_artboard_close_button"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Close", tint = secondaryText)
        }
    }

    // Scrollable Body (consumes IME insets without dismissing or collapsing the outer panel)
    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxWidth()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Live Proportion Preview Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center,
          ) {
            val ratio = (previewW.toFloat() / previewH.toFloat()).coerceIn(0.35f, 2.8f)
            val boxModifier =
              if (ratio >= 1f) Modifier.fillMaxWidth().aspectRatio(ratio)
              else Modifier.height(64.dp).aspectRatio(ratio)
            Box(
              modifier =
                boxModifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(parseHexColor(selectedBgHex, Color.White))
                  .border(1.5.dp, accentColor, RoundedCornerShape(6.dp))
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "$previewW × $previewH px",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = primaryText,
            )
            Text(
              text = "${computeArtboardRatioSummary(previewW, previewH)} • $selectedPresetName",
              style = MaterialTheme.typography.labelMedium,
              color = accentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (!isValidSize) {
              Text(
                text = "Enter width & height between 50 and 8000 px",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
      }

      // Artboard Title
      OutlinedTextField(
        value = titleText,
        onValueChange = { titleText = it },
        label = { Text("Artboard name") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { hideKeyboard() }),
        colors = fieldColors,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("custom_artboard_title_input"),
      )

      // Unit Selector
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Units",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = primaryText,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ArtboardUnit.entries.forEach { unit ->
            val isSel = selectedUnit == unit
            Surface(
              onClick = {
                if (selectedUnit != unit) {
                  val curW = parsedWidthPx ?: initialWidthPx
                  val curH = parsedHeightPx ?: initialHeightPx
                  selectedUnit = unit
                  widthInput = unit.formatFromPixels(curW)
                  heightInput = unit.formatFromPixels(curH)
                }
              },
              shape = RoundedCornerShape(12.dp),
              color = if (isSel) accentColor.copy(alpha = 0.18f) else cardBg,
              border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) accentColor else borderColor),
              modifier = Modifier.weight(1f).height(48.dp).testTag("artboard_unit_${unit.name.lowercase()}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = unit.label.uppercase(),
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = if (isSel) accentColor else secondaryText,
                )
              }
            }
          }
        }
      }

      // Width, Swap Button, Height
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = widthInput,
          onValueChange = { raw ->
            widthInput = sanitizeDimensionInput(raw, allowDecimal = selectedUnit != ArtboardUnit.PX)
            selectedPresetName = "Custom"
          },
          label = { Text("Width (${selectedUnit.label})") },
          keyboardOptions =
            KeyboardOptions(
              keyboardType =
                if (selectedUnit == ArtboardUnit.PX) KeyboardType.Number
                else KeyboardType.Decimal,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { hideKeyboard() }),
          singleLine = true,
          colors = fieldColors,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("custom_artboard_width_input"),
        )

        IconButton(
          onClick = {
            val prevW = widthInput
            widthInput = heightInput
            heightInput = prevW
            selectedPresetName = "Custom"
          },
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .background(cardBg)
              .border(1.dp, borderColor, RoundedCornerShape(12.dp))
              .testTag("custom_artboard_swap_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SwapHoriz,
            contentDescription = "Swap width and height",
            tint = accentColor,
          )
        }

        OutlinedTextField(
          value = heightInput,
          onValueChange = { raw ->
            heightInput = sanitizeDimensionInput(raw, allowDecimal = selectedUnit != ArtboardUnit.PX)
            selectedPresetName = "Custom"
          },
          label = { Text("Height (${selectedUnit.label})") },
          keyboardOptions =
            KeyboardOptions(
              keyboardType =
                if (selectedUnit == ArtboardUnit.PX) KeyboardType.Number
                else KeyboardType.Decimal,
              imeAction = ImeAction.Done,
            ),
          keyboardActions = KeyboardActions(onDone = { hideKeyboard() }),
          singleLine = true,
          colors = fieldColors,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("custom_artboard_height_input"),
        )
      }

      // Artboard Quantity Stepper (Edit Artboard)
      if (showArtboardCountControl) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = cardBg,
          border = BorderStroke(1.dp, borderColor),
          modifier = Modifier.fillMaxWidth().testTag("edit_artboard_count_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "Artboards",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = primaryText,
              )
              Text(
                text = "Add or remove artboards (1–20)",
                style = MaterialTheme.typography.labelSmall,
                color = secondaryText,
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                onClick = { if (artboardCount > 1) artboardCount -= 1 },
                enabled = artboardCount > 1,
                shape = RoundedCornerShape(12.dp),
                color = if (artboardCount > 1) Color(0xFFFFF3DC) else cardBg,
                border = BorderStroke(1.dp, if (artboardCount > 1) accentColor else borderColor),
                modifier = Modifier.size(48.dp).testTag("edit_artboard_count_minus"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Decrease artboards",
                    tint = if (artboardCount > 1) primaryText else secondaryText.copy(alpha = 0.45f),
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Text(
                text = artboardCount.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = primaryText,
                modifier = Modifier.padding(horizontal = 8.dp).testTag("edit_artboard_count_value"),
              )
              Surface(
                onClick = { if (artboardCount < 20) artboardCount += 1 },
                enabled = artboardCount < 20,
                shape = RoundedCornerShape(12.dp),
                color = if (artboardCount < 20) Color(0xFFFFF3DC) else cardBg,
                border = BorderStroke(1.dp, if (artboardCount < 20) accentColor else borderColor),
                modifier = Modifier.size(48.dp).testTag("edit_artboard_count_plus"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Increase artboards",
                    tint = if (artboardCount < 20) primaryText else secondaryText.copy(alpha = 0.45f),
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }

      if (showPresetsAndBackground) {
        // Quick Presets Row
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Quick Presets",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = primaryText,
          )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
          ) {
            items(TemplatesCatalog.presets, key = { it.id }) { preset: DesignPreset ->
              val isSel =
                parsedWidthPx == preset.widthPx &&
                  parsedHeightPx == preset.heightPx &&
                  selectedPresetName == preset.name
              Surface(
                onClick = {
                  selectedPresetName = preset.name
                  widthInput = selectedUnit.formatFromPixels(preset.widthPx)
                  heightInput = selectedUnit.formatFromPixels(preset.heightPx)
                  if (titleText == initialTitle || TemplatesCatalog.presets.any { it.name == titleText }) {
                    titleText = preset.name
                  }
                },
                shape = RoundedCornerShape(12.dp),
                color = if (isSel) accentColor.copy(alpha = 0.18f) else cardBg,
                border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) accentColor else borderColor),
                modifier = Modifier.height(52.dp).testTag("artboard_preset_${preset.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalArrangement = Arrangement.Center,
                ) {
                  Text(
                    text = preset.name,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isSel) accentColor else primaryText,
                    maxLines = 1,
                  )
                  Text(
                    text = "${preset.widthPx} × ${preset.heightPx} px",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Canvas Background Swatches
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Artboard Background",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = primaryText,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(ArtboardBackdropSwatches) { hex ->
              val isSel = selectedBgHex.equals(hex, ignoreCase = true)
              val swatchColor = parseHexColor(hex, Color.White)
              val checkTint =
                if (hex.equals("#0F172A", true) || hex.equals("#1E1B4B", true) || hex.equals("#000000", true))
                  Color.White
                else Color(0xFF0F172A)
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(
                      width = if (isSel) 2.5.dp else 1.dp,
                      color = if (isSel) accentColor else borderColor,
                      shape = CircleShape,
                    )
                    .clickable { selectedBgHex = hex },
                contentAlignment = Alignment.Center,
              ) {
                if (isSel) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected background $hex",
                    tint = checkTint,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
    }

    // Pinned Footer Actions (generous bottom lift so Save Settings never clips on mobile nav bars)
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(sheetBg)
          .navigationBarsPadding()
          .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = {
          hideKeyboard()
          val w = (parsedWidthPx ?: initialWidthPx).coerceIn(50, 8000)
          val h = (parsedHeightPx ?: initialHeightPx).coerceIn(50, 8000)
          onArtboardCountConfirm?.invoke(artboardCount)
          onCreate(
            titleText.trim().ifEmpty { "Custom Artboard" },
            selectedPresetName.ifBlank { "Custom" },
            w,
            h,
            selectedBgHex,
          )
        },
        enabled = isValidSize,
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = Color(0xFFF0A72B),
            contentColor = Color(0xFF1A1815),
          ),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_create_custom_artboard_button"),
      ) {
        Text(
          text = confirmButtonLabel,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
      }

      if (onImportPhoto != null) {
        OutlinedButton(
          onClick = {
            hideKeyboard()
            onImportPhoto()
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, borderColor),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("custom_artboard_import_photo_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddPhotoAlternate,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Or Import Photo as Artboard",
            color = primaryText,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

private fun sanitizeDimensionInput(raw: String, allowDecimal: Boolean): String {
  if (!allowDecimal) return raw.filter { it.isDigit() }.take(4)
  var dotSeen = false
  val sb = StringBuilder()
  for (ch in raw) {
    if (ch.isDigit()) {
      sb.append(ch)
    } else if (ch == '.' && !dotSeen) {
      dotSeen = true
      sb.append(ch)
    }
  }
  return sb.toString().take(7)
}
