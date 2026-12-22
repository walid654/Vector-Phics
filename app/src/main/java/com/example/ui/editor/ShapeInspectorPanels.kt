package com.example.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ElementEffect
import com.example.model.ShapeCategory
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.parseHexColor
import com.example.ui.components.drawVectorShape
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalStudioPalette
import kotlin.math.roundToInt

private data class ShapePickerEntry(
  val kind: ShapeKind,
  val label: String,
)

private val ILLUSTRATOR_SHAPE_ENTRIES = listOf(
  ShapePickerEntry(ShapeKind.RECTANGLE, "Rectangle"),
  ShapePickerEntry(ShapeKind.ROUNDED_RECT, "Rounded Rect"),
  ShapePickerEntry(ShapeKind.CIRCLE, "Ellipse"),
  ShapePickerEntry(ShapeKind.POLYGON, "Polygon"),
  ShapePickerEntry(ShapeKind.STAR, "Star"),
)

private val ILLUSTRATOR_LINE_ENTRIES = listOf(
  ShapePickerEntry(ShapeKind.LINE, "Line Segment"),
  ShapePickerEntry(ShapeKind.ARC_LINE, "Arc"),
  ShapePickerEntry(ShapeKind.SPIRAL_LINE, "Spiral"),
  ShapePickerEntry(ShapeKind.RECT_GRID, "Rect Grid"),
  ShapePickerEntry(ShapeKind.POLAR_GRID, "Polar Grid"),
)

@Composable
fun CategorizedShapePickerContent(
  selectedKind: ShapeKind?,
  previewColorHex: String = "#9CA3AF",
  drilldownCategory: ShapeCategory?,
  onDrilldownCategory: (ShapeCategory?) -> Unit,
  onSelectShape: (ShapeKind) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  val sections = remember {
    listOf(
      "Shape Tool" to ILLUSTRATOR_SHAPE_ENTRIES,
      "Line Tool" to ILLUSTRATOR_LINE_ENTRIES,
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    items(sections, key = { it.first }) { (title, entries) ->
      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.textPrimary,
        )
        entries.chunked(3).forEach { rowEntries ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            rowEntries.forEach { entry ->
              ShapeTileCard(
                kind = entry.kind,
                label = entry.label,
                previewColorHex = if (entry.kind.isStrokeOnlyLineTool) "#0F172A" else previewColorHex,
                selected = entry.kind == selectedKind,
                onClick = { onSelectShape(entry.kind) },
                modifier = Modifier.weight(1f),
              )
            }
            repeat(3 - rowEntries.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShapeTileCard(
  kind: ShapeKind,
  label: String,
  previewColorHex: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalStudioPalette.current
  val previewShape =
    remember(kind, previewColorHex) {
      ShapeElement(
        shapeKind = kind,
        fillColorHex = if (kind.isStrokeOnlyLineTool) "#0F172A" else previewColorHex,
        strokeColorHex = "#0F172A",
        strokeWidthDp = if (kind.isStrokeOnlyLineTool) 4f else 0f,
        cornerRadiusDp = 0f,
        sides =
          when (kind) {
            ShapeKind.STAR -> 5
            ShapeKind.STAR_4 -> 4
            ShapeKind.STAR_6 -> 6
            ShapeKind.STAR_7 -> 7
            ShapeKind.STAR_8 -> 8
            ShapeKind.STAR_10 -> 10
            ShapeKind.BURST -> 14
            else -> 6
          },
      )
    }
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) IndigoTint else palette.drawerCard,
    modifier =
      modifier
        .heightIn(min = 76.dp)
        .border(
          width = if (selected) 2.dp else 1.dp,
          color = if (selected) ElectricIndigo else palette.homeCardBorder,
          shape = RoundedCornerShape(12.dp),
        )
        .testTag("shape_tile_${kind.name.lowercase()}"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
    ) {
      Canvas(modifier = Modifier.size(32.dp)) {
        drawVectorShape(previewShape, 0.35f)
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = palette.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun ShapeStyleSheetContent(
  shape: ShapeElement,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onOpenStrokeColor: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val isNone = shape.strokeWidthDp <= 0.1f

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = "Border style",
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      color = palette.textPrimary,
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // None tile
      Surface(
        onClick = { onUpdateShape { it.copy(strokeWidthDp = 0f) } },
        shape = RoundedCornerShape(12.dp),
        color = if (isNone) IndigoTint else palette.drawerCard,
        modifier =
          Modifier.size(width = 64.dp, height = 52.dp)
            .border(
              width = if (isNone) 2.dp else 1.dp,
              color = if (isNone) ElectricIndigo else palette.homeCardBorder,
              shape = RoundedCornerShape(12.dp),
            )
            .testTag("stroke_style_none"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Block,
            contentDescription = "No border",
            tint = if (isNone) IndigoDeep else palette.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      StrokeStyle.entries.forEach { st ->
        val sel = !isNone && shape.strokeStyle == st
        Surface(
          onClick = {
            onUpdateShape {
              it.copy(
                strokeStyle = st,
                strokeWidthDp = if (it.strokeWidthDp <= 0.1f) 4f else it.strokeWidthDp,
              )
            }
          },
          shape = RoundedCornerShape(12.dp),
          color = if (sel) IndigoTint else palette.drawerCard,
          modifier =
            Modifier.size(width = 64.dp, height = 52.dp)
              .border(
                width = if (sel) 2.dp else 1.dp,
                color = if (sel) ElectricIndigo else palette.homeCardBorder,
                shape = RoundedCornerShape(12.dp),
              )
              .testTag("stroke_style_${st.name.lowercase()}"),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
            val lineColor = if (sel) IndigoDeep else palette.textPrimary
            Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
              val y = size.height / 2f
              val eff =
                when (st) {
                  StrokeStyle.SOLID -> null
                  StrokeStyle.DASHED -> PathEffect.dashPathEffect(floatArrayOf(18f, 10f))
                  StrokeStyle.SHORT_DASHED -> PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                  StrokeStyle.DOTTED -> PathEffect.dashPathEffect(floatArrayOf(3f, 8f))
                }
              drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 3.2.dp.toPx(),
                cap = if (st == StrokeStyle.DOTTED) StrokeCap.Round else StrokeCap.Butt,
                pathEffect = eff,
              )
            }
          }
        }
      }
    }

    ShapeSliderWithStepper(
      label = "Stroke weight",
      value = shape.strokeWidthDp,
      valueRange = 0f..100f,
      step = 1f,
      onValueChange = { w -> onUpdateShape { it.copy(strokeWidthDp = w.coerceIn(0f, 100f)) } },
      testTagPrefix = "stroke_weight",
    )

    if (!isNone) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Stroke color",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
          color = palette.textPrimary,
        )
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(34.dp)
              .clip(CircleShape)
              .background(parseHexColor(shape.strokeColorHex, Color.Black))
              .border(1.5.dp, palette.homeCardBorder, CircleShape)
              .clickable(onClick = onOpenStrokeColor)
              .testTag("style_stroke_color_swatch")
        )
      }
    }
  }
}

@Composable
fun ShapeCornersSheetContent(
  shape: ShapeElement,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val showSidesSlider =
    shape.shapeKind == ShapeKind.POLYGON ||
      shape.shapeKind.category == ShapeCategory.POLYGONS ||
      shape.shapeKind.category == ShapeCategory.STARS

  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (shape.shapeKind.isCornerRoundable) {
      ShapeSliderWithStepper(
        label = "Corner rounding",
        value = shape.cornerRadiusDp,
        valueRange = 0f..100f,
        step = 1f,
        onValueChange = { r -> onUpdateShape { it.copy(cornerRadiusDp = r.coerceIn(0f, 100f)) } },
        testTagPrefix = "corner_rounding",
      )
    } else {
      Text(
        text = "Corner rounding is not applicable to ${shape.shapeKind.label}.",
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
      )
    }

    if (showSidesSlider) {
      val currentSides =
        when (shape.shapeKind) {
          ShapeKind.PENTAGON -> 5
          ShapeKind.HEXAGON -> 6
          ShapeKind.HEPTAGON -> 7
          ShapeKind.OCTAGON -> 8
          ShapeKind.DECAGON -> 10
          ShapeKind.DODECAGON -> 12
          else -> shape.sides
        }.coerceIn(3, 20)
      ShapeSliderWithStepper(
        label = "Sides",
        value = currentSides.toFloat(),
        valueRange = 3f..20f,
        step = 1f,
        onValueChange = { s ->
          val nextCount = s.roundToInt().coerceIn(3, 20)
          onUpdateShape { cur ->
            val nextKind =
              if (cur.shapeKind.category == ShapeCategory.STARS) ShapeKind.STAR
              else ShapeKind.POLYGON
            cur.copy(shapeKind = nextKind, sides = nextCount)
          }
        },
        testTagPrefix = "polygon_sides",
      )
    }
  }
}

@Composable
fun ShapeEffectsSheetContent(
  shape: ShapeElement,
  editingShadowEffect: ElementEffect?,
  onEditingShadowEffectChange: (ElementEffect?) -> Unit,
  onUpdateShape: ((ShapeElement) -> ShapeElement) -> Unit,
  onOpenEffectPrimaryColor: () -> Unit,
  onOpenEffectSecondaryColor: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  var effectTab by
    remember(shape.id, shape.effect) {
      mutableIntStateOf(if (shape.effect.isShapeAdvancedEffect) 1 else 0)
    }

  val shadowOptions = remember {
    listOf(
      ElementEffect.NONE,
      ElementEffect.DROP_SHADOW,
      ElementEffect.GLOW,
      ElementEffect.ECHO,
      ElementEffect.GLITCH,
    )
  }
  val advancedOptions = remember {
    listOf(
      ElementEffect.NONE,
      ElementEffect.RADIOACTIVE,
      ElementEffect.RETRO,
      ElementEffect.MIDNIGHT,
      ElementEffect.MALIBU,
      ElementEffect.CHROMA,
      ElementEffect.DIGITAL,
      ElementEffect.AURA,
      ElementEffect.VHS,
      ElementEffect.SUNSET,
      ElementEffect.METALLIC,
      ElementEffect.LASER,
    )
  }

  if (editingShadowEffect != null) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      when (editingShadowEffect) {
        ElementEffect.DROP_SHADOW -> {
          ShapeSliderWithStepper(
            label = "Direction",
            value = shape.effectDirectionDeg,
            valueRange = -180f..180f,
            step = 5f,
            onValueChange = { d -> onUpdateShape { it.copy(effectDirectionDeg = d) } },
            testTagPrefix = "effect_drop_direction",
          )
          ShapeSliderWithStepper(
            label = "Offset",
            value = shape.effectOffset,
            valueRange = 0f..100f,
            step = 1f,
            onValueChange = { v -> onUpdateShape { it.copy(effectOffset = v) } },
            testTagPrefix = "effect_drop_offset",
          )
          ShapeSliderWithStepper(
            label = "Blur",
            value = shape.effectBlur,
            valueRange = 0f..100f,
            step = 1f,
            onValueChange = { v -> onUpdateShape { it.copy(effectBlur = v) } },
            testTagPrefix = "effect_drop_blur",
          )
          ShapeSliderWithStepper(
            label = "Transparency",
            value = shape.effectTransparency,
            valueRange = 0f..100f,
            step = 1f,
            onValueChange = { v -> onUpdateShape { it.copy(effectTransparency = v) } },
            testTagPrefix = "effect_drop_transparency",
          )
          EffectColorRow(
            label = "Color",
            primaryHex = shape.effectColorHex,
            onClickPrimary = onOpenEffectPrimaryColor,
          )
        }

        ElementEffect.GLOW -> {
          ShapeSliderWithStepper(
            label = "Intensity",
            value = shape.effectIntensity,
            valueRange = 0f..100f,
            step = 1f,
            onValueChange = { v -> onUpdateShape { it.copy(effectIntensity = v) } },
            testTagPrefix = "effect_glow_intensity",
          )
          EffectColorRow(
            label = "Color",
            primaryHex = shape.effectColorHex,
            onClickPrimary = onOpenEffectPrimaryColor,
          )
        }

        ElementEffect.ECHO -> {
          ShapeSliderWithStepper(
            label = "Direction",
            value = shape.effectDirectionDeg,
            valueRange = -180f..180f,
            step = 5f,
            onValueChange = { d -> onUpdateShape { it.copy(effectDirectionDeg = d) } },
            testTagPrefix = "effect_echo_direction",
          )
          ShapeSliderWithStepper(
            label = "Offset",
            value = shape.effectOffset,
            valueRange = 0f..100f,
            step = 1f,
            onValueChange = { v -> onUpdateShape { it.copy(effectOffset = v) } },
            testTagPrefix = "effect_echo_offset",
          )
          EffectColorRow(
            label = "Color",
            primaryHex = shape.effectColorHex,
            onClickPrimary = onOpenEffectPrimaryColor,
          )
        }

        ElementEffect.GLITCH -> {
          ShapeSliderWithStepper(
            label = "Direction",
            value = shape.effectDirectionDeg,
            valueRange = -180f..180f,
            step = 5f,
            onValueChange = { d -> onUpdateShape { it.copy(effectDirectionDeg = d) } },
            testTagPrefix = "effect_glitch_direction",
          )
          ShapeSliderWithStepper(
            label = "Offset",
            value = shape.effectOffset,
            valueRange = 0f..100f,
            step = 1f,
            onValueChange = { v -> onUpdateShape { it.copy(effectOffset = v) } },
            testTagPrefix = "effect_glitch_offset",
          )
          EffectColorRow(
            label = "Colors",
            primaryHex = shape.effectColorHex,
            secondaryHex = shape.effectSecondaryColorHex,
            onClickPrimary = onOpenEffectPrimaryColor,
            onClickSecondary = onOpenEffectSecondaryColor,
          )
        }

        else -> onEditingShadowEffectChange(null)
      }
    }
    return
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    when (effectTab) {
      0 -> {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(shadowOptions, key = { it.name }) { ef ->
            val sel = shape.effect == ef
            ShapeEffectPreviewTile(
              baseShape = shape,
              effect = ef,
              selected = sel,
              showSettingsBadge = sel && ef != ElementEffect.NONE,
              onClick = {
                if (ef == ElementEffect.NONE) {
                  onUpdateShape { it.copy(effect = ElementEffect.NONE) }
                } else if (sel) {
                  onEditingShadowEffectChange(ef)
                } else {
                  onUpdateShape { cur ->
                    val defaultColor =
                      when (ef) {
                        ElementEffect.GLITCH -> "#FF00FF"
                        ElementEffect.ECHO -> cur.fillColorHex
                        else -> if (cur.effect == ElementEffect.GLITCH) "#000000" else cur.effectColorHex
                      }
                    cur.copy(
                      effect = ef,
                      effectColorHex = defaultColor,
                      effectSecondaryColorHex = "#00FFFF",
                    )
                  }
                }
              },
            )
          }
        }
      }

      else -> {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(advancedOptions, key = { it.name }) { ef ->
            val sel = shape.effect == ef
            ShapeEffectPreviewTile(
              baseShape = shape,
              effect = ef,
              selected = sel,
              showSettingsBadge = false,
              onClick = {
                onUpdateShape { cur ->
                  val tintColor =
                    when (ef) {
                      ElementEffect.RADIOACTIVE -> "#A3E635"
                      ElementEffect.MIDNIGHT -> "#312E81"
                      ElementEffect.AURA -> "#A855F7"
                      ElementEffect.SUNSET -> "#F43F5E"
                      ElementEffect.LASER -> "#EC4899"
                      else -> cur.effectColorHex
                    }
                  cur.copy(effect = ef, effectColorHex = tintColor)
                }
              },
            )
          }
        }
      }
    }

    TabRow(selectedTabIndex = effectTab) {
      Tab(
        selected = effectTab == 0,
        onClick = { effectTab = 0 },
        text = { Text("Shadows", style = MaterialTheme.typography.labelLarge) },
      )
      Tab(
        selected = effectTab == 1,
        onClick = { effectTab = 1 },
        text = { Text("Advanced", style = MaterialTheme.typography.labelLarge) },
      )
    }
  }
}

@Composable
private fun ShapeEffectPreviewTile(
  baseShape: ShapeElement,
  effect: ElementEffect,
  selected: Boolean,
  showSettingsBadge: Boolean,
  onClick: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val tileFill = if (effect == ElementEffect.GLITCH || effect.isShapeAdvancedEffect) "#7C3AED" else "#8B5CF6"
  val tileColorA =
    when (effect) {
      ElementEffect.GLITCH -> "#FF00FF"
      ElementEffect.RADIOACTIVE -> "#A3E635"
      ElementEffect.MIDNIGHT -> "#312E81"
      ElementEffect.LASER -> "#EC4899"
      else -> "#000000"
    }
  val previewShape =
    remember(baseShape.shapeKind, effect, baseShape.cornerRadiusDp, baseShape.sides) {
      ShapeElement(
        shapeKind = baseShape.shapeKind,
        fillColorHex = tileFill,
        cornerRadiusDp = baseShape.cornerRadiusDp,
        sides = baseShape.sides,
        effect = effect,
        effectDirectionDeg = -45f,
        effectOffset = 34f,
        effectBlur = 22f,
        effectTransparency = 50f,
        effectIntensity = 68f,
        effectColorHex = tileColorA,
        effectSecondaryColorHex = "#00FFFF",
      )
    }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp),
    modifier = Modifier.width(74.dp),
  ) {
    Surface(
      onClick = onClick,
      shape = RoundedCornerShape(12.dp),
      color = if (selected) IndigoTint else palette.drawerCard,
      modifier =
        Modifier.size(66.dp)
          .border(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) ElectricIndigo else palette.homeCardBorder,
            shape = RoundedCornerShape(12.dp),
          )
          .testTag("shape_effect_${effect.name.lowercase()}"),
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        if (effect == ElementEffect.NONE) {
          Icon(
            imageVector = Icons.Rounded.Block,
            contentDescription = "No effect",
            tint = if (selected) IndigoDeep else palette.textSecondary,
            modifier = Modifier.size(24.dp),
          )
        } else {
          Canvas(modifier = Modifier.size(34.dp)) {
            drawVectorShape(previewShape, 0.25f)
          }
          if (showSettingsBadge) {
            Box(
              modifier =
                Modifier.size(26.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.88f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Adjust ${effect.label}",
                tint = IndigoDeep,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }
    Text(
      text = effect.label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      ),
      color = if (selected) IndigoDeep else palette.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
internal fun ShapeSliderWithStepper(
  label: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  step: Float,
  onValueChange: (Float) -> Unit,
  testTagPrefix: String,
) {
  val palette = LocalStudioPalette.current
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
      color = palette.textPrimary,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        valueRange = valueRange,
        colors = SliderDefaults.colors(thumbColor = ElectricIndigo, activeTrackColor = ElectricIndigo),
        modifier = Modifier.weight(1f).height(26.dp).testTag("${testTagPrefix}_slider"),
      )
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.drawerCard,
        modifier = Modifier.border(1.dp, palette.homeCardBorder, RoundedCornerShape(10.dp)),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { onValueChange((value - step).coerceIn(valueRange.start, valueRange.endInclusive)) },
            modifier = Modifier.minimumInteractiveComponentSize().size(36.dp),
          ) {
            Icon(
              Icons.Rounded.Remove,
              contentDescription = "Decrease $label",
              modifier = Modifier.size(15.dp),
            )
          }
          Text(
            text = "${value.roundToInt()}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          IconButton(
            onClick = { onValueChange((value + step).coerceIn(valueRange.start, valueRange.endInclusive)) },
            modifier = Modifier.minimumInteractiveComponentSize().size(36.dp),
          ) {
            Icon(
              Icons.Rounded.Add,
              contentDescription = "Increase $label",
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun EffectColorRow(
  label: String,
  primaryHex: String,
  secondaryHex: String? = null,
  onClickPrimary: () -> Unit,
  onClickSecondary: (() -> Unit)? = null,
) {
  val palette = LocalStudioPalette.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
      color = palette.textPrimary,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(parseHexColor(primaryHex, Color.Black))
            .border(1.5.dp, palette.homeCardBorder, CircleShape)
            .clickable(onClick = onClickPrimary)
            .testTag("effect_primary_color_swatch")
      )
      if (!secondaryHex.isNullOrBlank() && onClickSecondary != null) {
        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(34.dp)
              .clip(CircleShape)
              .background(parseHexColor(secondaryHex, Color.Cyan))
              .border(1.5.dp, palette.homeCardBorder, CircleShape)
              .clickable(onClick = onClickSecondary)
              .testTag("effect_secondary_color_swatch")
        )
      }
    }
  }
}
