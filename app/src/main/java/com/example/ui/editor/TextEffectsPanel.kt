package com.example.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignCenter
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ElementEffect
import com.example.model.TextElement
import com.example.model.TextPositionMode
import com.example.model.TextVerticalAnchor
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalStudioPalette
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val TEXT_ADVANCED_PRESETS =
  listOf(
    ElementEffect.NONE,
    ElementEffect.NEON_LIGHTS,
    ElementEffect.TV_STATIC,
    ElementEffect.RETRO_70S,
    ElementEffect.SCI_FI,
    ElementEffect.SCREENPRINT,
    ElementEffect.WESTERN,
    ElementEffect.GRAFFITI,
    ElementEffect.BUBBLE,
    ElementEffect.AEROBICS,
    ElementEffect.ARCADE,
    ElementEffect.COSMIC,
    ElementEffect.PIXEL,
  )

private val TEXT_SHADOW_EFFECTS =
  listOf(
    ElementEffect.NONE,
    ElementEffect.DROP_SHADOW,
    ElementEffect.GLOW,
    ElementEffect.ECHO,
    ElementEffect.OUTLINE,
    ElementEffect.BACKGROUND,
    ElementEffect.SPLICE,
    ElementEffect.HOLLOW,
    ElementEffect.NEON,
    ElementEffect.GLITCH,
  )

@Composable
internal fun TextAdvancedSettingsPanel(
  primary: TextElement,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onOpenEffects: () -> Unit,
  onOpenStyles: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val letterVal = (primary.letterSpacingEm * 1000f).coerceIn(-50f, 500f)
  val lineVal = primary.lineHeightMultiplier.coerceIn(0.50f, 2.50f)
  val hasBangla = remember(primary.text) { primary.text.any { it in '\u0980'..'\u09FF' } }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Spacing Section
    Text(
      text = "Spacing",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = palette.textPrimary,
    )

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Letter spacing", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
        if (hasBangla) {
          Text(
            text = "Bangla safe",
            style = MaterialTheme.typography.labelSmall,
            color = IndigoDeep,
          )
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Slider(
          value = letterVal,
          onValueChange = { v -> onUpdateText { it.copy(letterSpacingEm = v / 1000f) } },
          valueRange = -50f..500f,
          modifier = Modifier.weight(1f).testTag("advanced_letter_spacing_slider"),
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = palette.drawerCard,
          modifier = Modifier.width(58.dp).border(1.dp, palette.homeCardBorder, RoundedCornerShape(8.dp)),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
            Text("${letterVal.roundToInt()}", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text("Line spacing", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Slider(
          value = lineVal,
          onValueChange = { lh -> onUpdateText { it.copy(lineHeightMultiplier = lh) } },
          valueRange = 0.50f..2.50f,
          modifier = Modifier.weight(1f).testTag("advanced_line_spacing_slider"),
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = palette.drawerCard,
          modifier = Modifier.width(58.dp).border(1.dp, palette.homeCardBorder, RoundedCornerShape(8.dp)),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
            Text(String.format(Locale.US, "%.2f", lineVal), style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    // Anchor text box (Top / Middle / Bottom)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Anchor text box", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
          TextVerticalAnchor.TOP to Icons.Rounded.VerticalAlignTop,
          TextVerticalAnchor.MIDDLE to Icons.Rounded.VerticalAlignCenter,
          TextVerticalAnchor.BOTTOM to Icons.Rounded.VerticalAlignBottom,
        ).forEach { (anchor, icon) ->
          val sel = primary.verticalAnchor == anchor
          Surface(
            onClick = { onUpdateText { it.copy(verticalAnchor = anchor) } },
            shape = RoundedCornerShape(10.dp),
            color = if (sel) IndigoTint else palette.drawerCard,
            border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) ElectricIndigo else palette.homeCardBorder),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .testTag("anchor_${anchor.name.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                icon,
                contentDescription = anchor.label,
                tint = if (sel) IndigoDeep else palette.textPrimary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }

    HorizontalDivider(color = palette.homeCardBorder)

    // Formatting Section (Text position)
    Text(
      text = "Formatting",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = palette.textPrimary,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Text position", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TextPositionMode.entries.forEach { posMode ->
          val sel = primary.textPosition == posMode
          Surface(
            onClick = { onUpdateText { it.copy(textPosition = posMode) } },
            shape = RoundedCornerShape(10.dp),
            color = if (sel) IndigoTint else palette.drawerCard,
            border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) ElectricIndigo else palette.homeCardBorder),
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .testTag("text_position_${posMode.name.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = posMode.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (sel) IndigoDeep else palette.textPrimary,
              )
            }
          }
        }
      }
    }

    HorizontalDivider(color = palette.homeCardBorder)

    // Typography Section (Kerning & Ligatures)
    Text(
      text = "Typography",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = palette.textPrimary,
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Column {
        Text("Kerning", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
        Text(
          "Refine letter spacing for visual balance",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TypographyToggleSegment(
          label = "-",
          selected = !primary.kerningEnabled,
          onClick = { onUpdateText { it.copy(kerningEnabled = false) } },
          modifier = Modifier.weight(1f).testTag("kerning_off_button"),
        )
        TypographyToggleSegment(
          label = "VA",
          selected = primary.kerningEnabled,
          onClick = { onUpdateText { it.copy(kerningEnabled = true) } },
          modifier = Modifier.weight(1f).testTag("kerning_on_button"),
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Column {
        Text("Ligatures", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
        Text(
          "Combine specific characters elegantly",
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TypographyToggleSegment(
          label = "f i",
          selected = !primary.ligaturesEnabled,
          onClick = { onUpdateText { it.copy(ligaturesEnabled = false) } },
          modifier = Modifier.weight(1f).testTag("ligatures_off_button"),
        )
        TypographyToggleSegment(
          label = "fi",
          selected = primary.ligaturesEnabled,
          onClick = { onUpdateText { it.copy(ligaturesEnabled = true) } },
          modifier = Modifier.weight(1f).testTag("ligatures_on_button"),
        )
      }
    }

    HorizontalDivider(color = palette.homeCardBorder)

    // Quick access to Text styles and Effects right inside Advanced
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Surface(
        onClick = onOpenStyles,
        shape = RoundedCornerShape(12.dp),
        color = palette.drawerCard,
        border = BorderStroke(1.dp, palette.homeCardBorder),
        modifier = Modifier.weight(1f).height(48.dp).testTag("advanced_open_styles_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text("Text styles", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
        }
      }
      Surface(
        onClick = onOpenEffects,
        shape = RoundedCornerShape(12.dp),
        color = IndigoTint,
        border = BorderStroke(1.dp, ElectricIndigo),
        modifier = Modifier.weight(1f).height(48.dp).testTag("advanced_open_effects_button"),
      ) {
        Row(
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 8.dp),
        ) {
          Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = IndigoDeep, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Effects", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = IndigoDeep)
        }
      }
    }
  }
}

@Composable
private fun TypographyToggleSegment(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (selected) IndigoTint else palette.drawerCard,
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ElectricIndigo else palette.homeCardBorder),
    modifier = modifier.height(48.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = if (selected) IndigoDeep else palette.textPrimary,
      )
    }
  }
}

@Composable
internal fun TextEffectsSheetContent(
  primary: TextElement,
  editingEffect: ElementEffect?,
  editingCurve: Boolean,
  onEditingEffectChange: (ElementEffect?) -> Unit,
  onEditingCurveChange: (Boolean) -> Unit,
  onUpdateText: ((TextElement) -> TextElement) -> Unit,
  onOpenEffectPrimaryColor: () -> Unit,
  onOpenEffectSecondaryColor: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  var effectTab by remember(primary.id) {
    mutableIntStateOf(
      when {
        abs(primary.curveDegrees) >= 1f -> 1
        primary.effect in TEXT_ADVANCED_PRESETS && primary.effect != ElementEffect.NONE -> 2
        else -> 0
      }
    )
  }

  // Sub-panel when user taps a selected Curve tile
  if (editingCurve) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ShapeSliderWithStepper(
        label = "Curve",
        value = primary.curveDegrees,
        valueRange = -100f..100f,
        step = 1f,
        onValueChange = { deg -> onUpdateText { it.copy(curveDegrees = deg) } },
        testTagPrefix = "text_effect_curve",
      )
    }
    return
  }

  // Sub-panel when user taps a selected Shadows effect tile
  if (editingEffect != null) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      when (editingEffect) {
        ElementEffect.DROP_SHADOW -> {
          ShapeSliderWithStepper("Direction", primary.effectDirectionDeg, -180f..180f, 5f, { d -> onUpdateText { it.copy(effectDirectionDeg = d) } }, "text_drop_dir")
          ShapeSliderWithStepper("Offset", primary.effectOffset, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectOffset = v) } }, "text_drop_offset")
          ShapeSliderWithStepper("Blur", primary.effectBlur, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectBlur = v) } }, "text_drop_blur")
          ShapeSliderWithStepper("Transparency", primary.effectTransparency, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectTransparency = v) } }, "text_drop_alpha")
          EffectColorRow("Color", primary.effectColorHex, onClickPrimary = onOpenEffectPrimaryColor)
        }
        ElementEffect.GLOW -> {
          ShapeSliderWithStepper("Intensity", primary.effectIntensity, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectIntensity = v) } }, "text_glow_intensity")
        }
        ElementEffect.ECHO -> {
          ShapeSliderWithStepper("Direction", primary.effectDirectionDeg, -180f..180f, 5f, { d -> onUpdateText { it.copy(effectDirectionDeg = d) } }, "text_echo_dir")
          ShapeSliderWithStepper("Offset", primary.effectOffset, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectOffset = v) } }, "text_echo_offset")
          EffectColorRow("Color", primary.effectColorHex, onClickPrimary = onOpenEffectPrimaryColor)
        }
        ElementEffect.OUTLINE -> {
          ShapeSliderWithStepper("Thickness", primary.effectThickness, 0f..200f, 1f, { v -> onUpdateText { it.copy(effectThickness = v) } }, "text_outline_thickness")
          EffectColorRow("Color", primary.effectColorHex, onClickPrimary = onOpenEffectPrimaryColor)
        }
        ElementEffect.BACKGROUND -> {
          ShapeSliderWithStepper("Roundness", primary.effectRoundness, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectRoundness = v) } }, "text_bg_roundness")
          ShapeSliderWithStepper("Spread", primary.effectSpread, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectSpread = v) } }, "text_bg_spread")
          ShapeSliderWithStepper("Transparency", primary.effectTransparency, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectTransparency = v) } }, "text_bg_alpha")
          EffectColorRow("Color", primary.backgroundColorHex ?: primary.effectColorHex, onClickPrimary = onOpenEffectPrimaryColor)
        }
        ElementEffect.SPLICE -> {
          ShapeSliderWithStepper("Thickness", primary.effectThickness, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectThickness = v) } }, "text_splice_thickness")
          ShapeSliderWithStepper("Offset", primary.effectOffset, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectOffset = v) } }, "text_splice_offset")
          ShapeSliderWithStepper("Direction", primary.effectDirectionDeg, -180f..180f, 5f, { d -> onUpdateText { it.copy(effectDirectionDeg = d) } }, "text_splice_dir")
          EffectColorRow("Color", primary.effectColorHex, onClickPrimary = onOpenEffectPrimaryColor)
        }
        ElementEffect.HOLLOW -> {
          ShapeSliderWithStepper("Thickness", primary.effectThickness, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectThickness = v) } }, "text_hollow_thickness")
        }
        ElementEffect.NEON -> {
          ShapeSliderWithStepper("Intensity", primary.effectIntensity, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectIntensity = v) } }, "text_neon_intensity")
        }
        ElementEffect.GLITCH -> {
          ShapeSliderWithStepper("Direction", primary.effectDirectionDeg, -180f..180f, 5f, { d -> onUpdateText { it.copy(effectDirectionDeg = d) } }, "text_glitch_dir")
          ShapeSliderWithStepper("Offset", primary.effectOffset, 0f..100f, 1f, { v -> onUpdateText { it.copy(effectOffset = v) } }, "text_glitch_offset")
          EffectColorRow(
            label = "Colors",
            primaryHex = primary.effectColorHex,
            secondaryHex = primary.effectSecondaryColorHex,
            onClickPrimary = onOpenEffectPrimaryColor,
            onClickSecondary = onOpenEffectSecondaryColor,
          )
        }
        else -> onEditingEffectChange(null)
      }
    }
    return
  }

  // Main Effects Panel with Preview Tiles + 3 Tabs (Shadows / Shape / Advanced)
  Column(modifier = Modifier.fillMaxWidth()) {
    when (effectTab) {
      0 -> {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(TEXT_SHADOW_EFFECTS, key = { it.name }) { ef ->
            val sel = primary.effect == ef
            TextEffectPreviewTile(
              effect = ef,
              selected = sel,
              showSettingsBadge = sel && ef != ElementEffect.NONE,
              onClick = {
                if (ef == ElementEffect.NONE) {
                  onUpdateText { it.copy(effect = ElementEffect.NONE, backgroundColorHex = null) }
                } else if (sel) {
                  onEditingEffectChange(ef)
                } else {
                  onUpdateText { cur -> applyDefaultTextEffect(cur, ef) }
                }
              },
            )
          }
        }
      }
      1 -> {
        val isCurved = abs(primary.curveDegrees) >= 1f
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
              onClick = { onUpdateText { it.copy(curveDegrees = 0f) } },
              shape = RoundedCornerShape(14.dp),
              color = if (!isCurved) IndigoTint else palette.drawerCard,
              border = BorderStroke(if (!isCurved) 2.dp else 1.dp, if (!isCurved) ElectricIndigo else palette.homeCardBorder),
              modifier = Modifier.width(88.dp).testTag("shape_effect_none"),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier.size(width = 58.dp, height = 44.dp).clip(RoundedCornerShape(8.dp)).background(palette.editorSurface),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Rounded.Block, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(22.dp))
                }
                Text("None", style = MaterialTheme.typography.labelSmall)
              }
            }
            Surface(
              onClick = {
                if (isCurved) {
                  onEditingCurveChange(true)
                } else {
                  onUpdateText { it.copy(curveDegrees = 55f) }
                }
              },
              shape = RoundedCornerShape(14.dp),
              color = if (isCurved) IndigoTint else palette.drawerCard,
              border = BorderStroke(if (isCurved) 2.dp else 1.dp, if (isCurved) ElectricIndigo else palette.homeCardBorder),
              modifier = Modifier.width(88.dp).testTag("shape_effect_curve"),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier.size(width = 58.dp, height = 44.dp).clip(RoundedCornerShape(8.dp)).background(palette.editorSurface),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    "ABCD",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = IndigoDeep,
                  )
                  if (isCurved) {
                    Box(
                      modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(Icons.Rounded.Tune, contentDescription = "Customize", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                  }
                }
                Text("Curve", style = MaterialTheme.typography.labelSmall, color = if (isCurved) IndigoDeep else palette.textPrimary)
              }
            }
          }
          if (isCurved) {
            Text(
              text = "Tap Curve again to adjust amount (${primary.curveDegrees.roundToInt()})",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          }
        }
      }
      else -> {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(TEXT_ADVANCED_PRESETS, key = { it.name }) { ef ->
            val sel = primary.effect == ef
            TextEffectPreviewTile(
              effect = ef,
              selected = sel,
              showSettingsBadge = false,
              onClick = { onUpdateText { it.copy(effect = ef, backgroundColorHex = null) } },
            )
          }
        }
      }
    }

    TabRow(selectedTabIndex = effectTab) {
      Tab(selected = effectTab == 0, onClick = { effectTab = 0 }, text = { Text("Shadows") })
      Tab(selected = effectTab == 1, onClick = { effectTab = 1 }, text = { Text("Shape") })
      Tab(selected = effectTab == 2, onClick = { effectTab = 2 }, text = { Text("Advanced") })
    }
  }
}

private fun applyDefaultTextEffect(cur: TextElement, ef: ElementEffect): TextElement =
  when (ef) {
    ElementEffect.DROP_SHADOW ->
      cur.copy(
        effect = ef,
        backgroundColorHex = null,
        effectDirectionDeg = -45f,
        effectOffset = 20f,
        effectBlur = 10f,
        effectTransparency = 30f,
        effectColorHex = "#000000",
      )
    ElementEffect.GLOW -> cur.copy(effect = ef, backgroundColorHex = null, effectIntensity = 40f)
    ElementEffect.ECHO ->
      cur.copy(
        effect = ef,
        backgroundColorHex = null,
        effectDirectionDeg = -52f,
        effectOffset = 18f,
        effectColorHex = cur.colorHex,
      )
    ElementEffect.OUTLINE ->
      cur.copy(
        effect = ef,
        backgroundColorHex = null,
        effectThickness = 50f,
        effectColorHex = "#64748B",
      )
    ElementEffect.BACKGROUND ->
      cur.copy(
        effect = ef,
        backgroundColorHex = "#FEF08A",
        effectRoundness = 50f,
        effectSpread = 50f,
        effectTransparency = 100f,
        effectColorHex = "#FEF08A",
      )
    ElementEffect.SPLICE ->
      cur.copy(
        effect = ef,
        backgroundColorHex = null,
        effectThickness = 50f,
        effectOffset = 50f,
        effectDirectionDeg = -45f,
        effectColorHex = "#94A3B8",
      )
    ElementEffect.HOLLOW -> cur.copy(effect = ef, backgroundColorHex = null, effectThickness = 36f)
    ElementEffect.NEON -> cur.copy(effect = ef, backgroundColorHex = null, effectIntensity = 50f)
    ElementEffect.GLITCH ->
      cur.copy(
        effect = ef,
        backgroundColorHex = null,
        effectDirectionDeg = -55f,
        effectOffset = 14f,
        effectColorHex = "#EC4899",
        effectSecondaryColorHex = "#06B6D4",
      )
    else -> cur.copy(effect = ef, backgroundColorHex = null)
  }

@Composable
internal fun TextEffectPreviewTile(
  effect: ElementEffect,
  selected: Boolean,
  showSettingsBadge: Boolean = false,
  onClick: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val previewBg =
    when (effect) {
      ElementEffect.BACKGROUND -> Color(0xFFFEF08A)
      ElementEffect.NEON,
      ElementEffect.NEON_LIGHTS,
      ElementEffect.SCI_FI -> Color(0xFF0F172A)
      ElementEffect.RETRO_70S -> Color(0xFFFEF3C7)
      ElementEffect.AEROBICS -> Color(0xFFFDF2F8)
      ElementEffect.ARCADE -> Color(0xFF052E16)
      ElementEffect.COSMIC -> Color(0xFF1E1B4B)
      else -> palette.editorSurface
    }
  val previewColor =
    when (effect) {
      ElementEffect.NEON,
      ElementEffect.NEON_LIGHTS -> Color(0xFFEC4899)
      ElementEffect.GLITCH -> Color(0xFF0F172A)
      ElementEffect.TV_STATIC -> Color(0xFF1E3A8A)
      ElementEffect.SCI_FI -> Color(0xFF4ADE80)
      ElementEffect.RETRO_70S -> Color(0xFFFACC15)
      ElementEffect.WESTERN -> Color(0xFFDC2626)
      ElementEffect.GRAFFITI -> Color(0xFF0F172A)
      ElementEffect.BUBBLE -> Color(0xFF38BDF8)
      ElementEffect.SCREENPRINT -> Color(0xFFDB2777)
      ElementEffect.AEROBICS -> Color(0xFFF472B6)
      ElementEffect.ARCADE -> Color(0xFF22C55E)
      ElementEffect.COSMIC -> Color(0xFFC084FC)
      ElementEffect.PIXEL -> Color(0xFF4F46E5)
      else -> IndigoDeep
    }
  val previewStyle =
    when (effect) {
      ElementEffect.DROP_SHADOW ->
        TextStyle(shadow = Shadow(color = Color.Black.copy(alpha = 0.45f), offset = Offset(3f, 3f), blurRadius = 5f))
      ElementEffect.GLOW,
      ElementEffect.NEON,
      ElementEffect.NEON_LIGHTS,
      ElementEffect.SCI_FI,
      ElementEffect.ARCADE,
      ElementEffect.COSMIC ->
        TextStyle(shadow = Shadow(color = previewColor.copy(alpha = 0.9f), offset = Offset.Zero, blurRadius = 10f))
      ElementEffect.ECHO,
      ElementEffect.SPLICE,
      ElementEffect.SCREENPRINT,
      ElementEffect.RETRO_70S,
      ElementEffect.PIXEL ->
        TextStyle(shadow = Shadow(color = previewColor.copy(alpha = 0.55f), offset = Offset(4f, 3f), blurRadius = 0f))
      ElementEffect.GLITCH,
      ElementEffect.TV_STATIC ->
        TextStyle(shadow = Shadow(color = Color(0xFF06B6D4).copy(alpha = 0.85f), offset = Offset(-3f, 0f), blurRadius = 0f))
      else -> TextStyle.Default
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) IndigoTint else palette.drawerCard,
    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) ElectricIndigo else palette.homeCardBorder),
    modifier = Modifier.width(82.dp).testTag("text_effect_tile_${effect.name.lowercase()}"),
  ) {
    Column(
      modifier = Modifier.padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(
        modifier =
          Modifier.size(width = 62.dp, height = 46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(previewBg),
        contentAlignment = Alignment.Center,
      ) {
        if (effect == ElementEffect.NONE) {
          Icon(
            Icons.Rounded.Block,
            contentDescription = "None",
            tint = palette.textSecondary,
            modifier = Modifier.size(22.dp),
          )
        } else {
          if (effect == ElementEffect.GLITCH || effect == ElementEffect.TV_STATIC) {
            Text(
              text = "Ag",
              style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFEC4899)),
              modifier = Modifier.padding(start = 4.dp),
            )
          }
          if (effect == ElementEffect.OUTLINE || effect == ElementEffect.BUBBLE || effect == ElementEffect.GRAFFITI) {
            Text(
              text = "Ag",
              style =
                TextStyle(
                  fontSize = 22.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = if (effect == ElementEffect.BUBBLE) Color(0xFF2563EB) else Color(0xFF0F172A),
                  drawStyle = Stroke(width = 4f, join = StrokeJoin.Round),
                ),
            )
          }
          Text(
            text = "Ag",
            style =
              previewStyle.copy(
                fontSize = 22.sp,
                fontWeight = if (effect == ElementEffect.RETRO_70S || effect == ElementEffect.BUBBLE || effect == ElementEffect.PIXEL) FontWeight.ExtraBold else FontWeight.Bold,
                fontStyle = if (effect == ElementEffect.GRAFFITI || effect == ElementEffect.AEROBICS) FontStyle.Italic else FontStyle.Normal,
                color = if (effect == ElementEffect.HOLLOW || effect == ElementEffect.NEON_LIGHTS) Color.Transparent else previewColor,
                drawStyle =
                  if (effect == ElementEffect.HOLLOW || effect == ElementEffect.SPLICE || effect == ElementEffect.NEON_LIGHTS)
                    Stroke(width = 2.4f, join = StrokeJoin.Round)
                  else null,
              ),
          )
          if (effect == ElementEffect.HOLLOW || effect == ElementEffect.NEON_LIGHTS) {
            Text(
              text = "Ag",
              style =
                TextStyle(
                  fontSize = 22.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (effect == ElementEffect.NEON_LIGHTS) Color.White else IndigoDeep,
                  drawStyle = Stroke(width = 2f, join = StrokeJoin.Round),
                ),
            )
          }
        }
        if (showSettingsBadge) {
          Box(
            modifier =
              Modifier.size(26.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.58f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              Icons.Rounded.Tune,
              contentDescription = "Customize effect",
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
      Text(
        text = effect.label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
        color = if (selected) IndigoDeep else palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
