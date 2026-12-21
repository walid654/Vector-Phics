package com.example.ui.editor

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.zIndex
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DrawStrokeElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioToolMode
import com.example.model.TextElement
import com.example.model.VectorIconElement
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import com.example.ui.theme.StudioSwatchHexes
import kotlin.math.roundToInt

// Exact neo-brutalist editor tokens from HTML :root
internal val NeoEdYellow = Color(0xFFFFD21F)
internal val NeoEdPink = Color(0xFFFF4F7B)
internal val NeoEdPurple = Color(0xFF7B61FF)
internal val NeoEdWhite = Color(0xFFFFFFFF)
internal val NeoEdBlack = Color(0xFF000000)
internal val NeoEdMuted = Color(0xFF555555)
internal val NeoEdMutedLight = Color(0xFF444444)
internal val NeoEdDash = Color(0xFFCCCCCC)

internal val NeoEdSpaceGrotesk =
  FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
  )

@Composable
internal fun rememberEditorPrefersReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    runCatching {
      val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      )
      scale == 0f
    }.getOrDefault(false)
  }
}

internal fun Modifier.neoEdHardShadow(
  offsetX: Dp = 0.dp,
  offsetY: Dp = 4.dp,
  cornerRadius: Dp = 12.dp,
  color: Color = NeoEdBlack,
): Modifier =
  this.drawBehind {
    val ox = offsetX.toPx()
    val oy = offsetY.toPx()
    val cr = cornerRadius.toPx()
    drawRoundRect(
      color = color,
      topLeft = Offset(ox, oy),
      size = size,
      cornerRadius = CornerRadius(cr, cr),
    )
  }

internal enum class EditorTopMenu(val label: String, val items: List<EditorMenuItem>) {
  HOME(
    "Home",
    listOf(
      EditorMenuItem("New"),
      EditorMenuItem("Open recent"),
      EditorMenuItem("Templates"),
      EditorMenuItem("Projects"),
    ),
  ),
  FILE(
    "File",
    listOf(
      EditorMenuItem("New"),
      EditorMenuItem("Open"),
      EditorMenuItem("Import", accent = EditorMenuAccent.PINK),
      EditorMenuItem("Save"),
      EditorMenuItem("Save as"),
      EditorMenuItem("Export", accent = EditorMenuAccent.PURPLE),
      EditorMenuItem("Share"),
    ),
  ),
  EDIT(
    "Edit",
    listOf(
      EditorMenuItem("Undo"),
      EditorMenuItem("Redo"),
      EditorMenuItem("Cut"),
      EditorMenuItem("Copy"),
      EditorMenuItem("Paste"),
      EditorMenuItem("Duplicate"),
      EditorMenuItem("Delete"),
      EditorMenuItem("Create outlines", accent = EditorMenuAccent.PURPLE),
      EditorMenuItem("Select all"),
    ),
  ),
  OBJECT(
    "Object",
    listOf(
      EditorMenuItem("Group"),
      EditorMenuItem("Ungroup"),
      EditorMenuItem("Arrange"),
      EditorMenuItem("Align"),
      EditorMenuItem("Rotate"),
      EditorMenuItem("Flip"),
      EditorMenuItem("Lock"),
      EditorMenuItem("Hide"),
    ),
  ),
  EFFECT(
    "Effect",
    listOf(
      EditorMenuItem("Drop shadow"),
      EditorMenuItem("Blur"),
      EditorMenuItem("Glow"),
      EditorMenuItem("Opacity"),
      EditorMenuItem("Blend mode"),
      EditorMenuItem("Gradient"),
    ),
  ),
}

internal enum class EditorMenuAccent {
  DEFAULT,
  PINK,
  PURPLE,
}

internal data class EditorMenuItem(
  val label: String,
  val accent: EditorMenuAccent = EditorMenuAccent.DEFAULT,
)

/**
 * Pressable neo-brutalist button: moves down 3dp and shrinks shadow to 1dp, then springs back.
 */
@Composable
internal fun NeoEdButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  backgroundColor: Color = NeoEdWhite,
  borderColor: Color = NeoEdBlack,
  cornerRadius: Dp = 12.dp,
  shadowHeight: Dp = 4.dp,
  enabled: Boolean = true,
  prefersReducedMotion: Boolean = false,
  content: @Composable () -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()

  val shiftY by animateDpAsState(
    targetValue = if (pressed && enabled && shadowHeight > 0.dp) 3.dp else 0.dp,
    animationSpec =
      if (prefersReducedMotion) snap()
      else spring(dampingRatio = 0.65f, stiffness = 700f),
    label = "btn_press_shift",
  )
  val currentShadow by animateDpAsState(
    targetValue =
      if (shadowHeight <= 0.dp) 0.dp
      else if (pressed && enabled) 1.dp
      else shadowHeight,
    animationSpec =
      if (prefersReducedMotion) snap()
      else spring(dampingRatio = 0.65f, stiffness = 700f),
    label = "btn_press_shadow",
  )

  Box(
    modifier =
      modifier
        .offset(y = shiftY)
        .then(
          if (currentShadow > 0.dp) {
            Modifier.neoEdHardShadow(offsetY = currentShadow, cornerRadius = cornerRadius, color = NeoEdBlack)
          } else {
            Modifier
          }
        )
        .background(backgroundColor, RoundedCornerShape(cornerRadius))
        .border(2.5.dp, borderColor, RoundedCornerShape(cornerRadius))
        .clip(RoundedCornerShape(cornerRadius))
        .clickable(
          interactionSource = interaction,
          indication = null,
          enabled = enabled,
          role = Role.Button,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

/**
 * Floating neo-brutalist top box: row 1 = title + undo/redo, row 2 = Home | File | Edit | Object | Effect.
 */
@Composable
internal fun NeoEditorTopBox(
  title: String,
  canUndo: Boolean,
  canRedo: Boolean,
  activeMenu: EditorTopMenu?,
  prefersReducedMotion: Boolean,
  onTitleClick: () -> Unit,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onToggleMenu: (EditorTopMenu) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp)
        .neoEdHardShadow(offsetY = 5.dp, cornerRadius = 18.dp, color = NeoEdBlack)
        .background(NeoEdWhite, RoundedCornerShape(18.dp))
        .border(2.5.dp, NeoEdBlack, RoundedCornerShape(18.dp))
        .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 10.dp)
        .testTag("editor_top_box"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = title.ifBlank { "Custom Artboard" },
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = NeoEdBlack,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
          Modifier.weight(1f)
            .clickable(onClick = onTitleClick)
            .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
            .testTag("editor_title_text"),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NeoEdButton(
          onClick = onUndo,
          enabled = canUndo,
          cornerRadius = 9.dp,
          shadowHeight = 0.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.size(34.dp)
              .graphicsLayer { alpha = if (canUndo) 1f else 0.35f }
              .semantics { contentDescription = "Undo" }
              .testTag("editor_undo_button"),
        ) {
          Canvas(modifier = Modifier.size(16.dp)) {
            val sx = size.width / 24f
            val sy = size.height / 24f
            val arrow = Path().apply {
              moveTo(9f * sx, 7f * sy)
              lineTo(4f * sx, 12f * sy)
              lineTo(9f * sx, 17f * sy)
            }
            val curve = Path().apply {
              moveTo(4f * sx, 12f * sy)
              lineTo(14f * sx, 12f * sy)
              cubicTo(17.3f * sx, 12f * sy, 20f * sx, 14.7f * sy, 20f * sx, 18f * sy)
              lineTo(20f * sx, 20f * sy)
            }
            val st = Stroke(width = 2.5f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(arrow, NeoEdBlack, style = st)
            drawPath(curve, NeoEdBlack, style = st)
          }
        }

        NeoEdButton(
          onClick = onRedo,
          enabled = canRedo,
          cornerRadius = 9.dp,
          shadowHeight = 0.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.size(34.dp)
              .graphicsLayer { alpha = if (canRedo) 1f else 0.35f }
              .semantics { contentDescription = "Redo" }
              .testTag("editor_redo_button"),
        ) {
          Canvas(modifier = Modifier.size(16.dp)) {
            val sx = size.width / 24f
            val sy = size.height / 24f
            val arrow = Path().apply {
              moveTo(15f * sx, 7f * sy)
              lineTo(20f * sx, 12f * sy)
              lineTo(15f * sx, 17f * sy)
            }
            val curve = Path().apply {
              moveTo(20f * sx, 12f * sy)
              lineTo(10f * sx, 12f * sy)
              cubicTo(6.7f * sx, 12f * sy, 4f * sx, 14.7f * sy, 4f * sx, 18f * sy)
              lineTo(4f * sx, 20f * sy)
            }
            val st = Stroke(width = 2.5f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(arrow, NeoEdBlack, style = st)
            drawPath(curve, NeoEdBlack, style = st)
          }
        }
      }
    }

    Spacer(Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      EditorTopMenu.entries.forEach { menu ->
        val isOn = activeMenu == menu
        NeoEdButton(
          onClick = { onToggleMenu(menu) },
          backgroundColor = if (isOn) NeoEdBlack else NeoEdYellow,
          cornerRadius = 10.dp,
          shadowHeight = 3.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.weight(1f)
              .testTag("editor_menu_tab_${menu.name.lowercase()}"),
        ) {
          Text(
            text = menu.label,
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (isOn) NeoEdYellow else NeoEdBlack,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 7.dp),
          )
        }
      }
    }
  }
}

/**
 * 3-column menu options panel below the top box.
 */
@Composable
internal fun NeoEditorMenuPanel(
  activeMenu: EditorTopMenu?,
  prefersReducedMotion: Boolean,
  onSelectItem: (EditorTopMenu, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = activeMenu != null,
    enter =
      if (prefersReducedMotion) fadeIn(snap())
      else fadeIn(tween(150)) + scaleIn(
        initialScale = 0.94f,
        transformOrigin = TransformOrigin(0.5f, 0f),
        animationSpec = tween(150),
      ),
    exit =
      if (prefersReducedMotion) fadeOut(snap())
      else fadeOut(tween(120)) + scaleOut(
        targetScale = 0.95f,
        transformOrigin = TransformOrigin(0.5f, 0f),
        animationSpec = tween(120),
      ),
    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
  ) {
    val menu = activeMenu ?: return@AnimatedVisibility
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .neoEdHardShadow(offsetY = 6.dp, cornerRadius = 16.dp, color = NeoEdBlack)
          .background(NeoEdWhite, RoundedCornerShape(16.dp))
          .border(2.5.dp, NeoEdBlack, RoundedCornerShape(16.dp))
          .padding(10.dp)
          .testTag("editor_menu_panel"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      menu.items.chunked(3).forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          row.forEach { item ->
            val bg =
              when (item.accent) {
                EditorMenuAccent.PINK -> NeoEdPink
                EditorMenuAccent.PURPLE -> NeoEdPurple
                EditorMenuAccent.DEFAULT -> NeoEdWhite
              }
            val fg = if (item.accent == EditorMenuAccent.PURPLE) NeoEdWhite else NeoEdBlack
            NeoEdButton(
              onClick = { onSelectItem(menu, item.label) },
              backgroundColor = bg,
              cornerRadius = 12.dp,
              shadowHeight = 3.dp,
              prefersReducedMotion = prefersReducedMotion,
              modifier =
                Modifier.weight(1f)
                  .testTag("editor_menu_item_${item.label.lowercase().replace(' ', '_')}"),
            ) {
              Text(
                text = item.label,
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = fg,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 11.dp),
              )
            }
          }
          repeat(3 - row.size) {
            Spacer(Modifier.weight(1f))
          }
        }
      }
    }
  }
}

private data class NeoTrayTool(
  val label: String,
  val mode: StudioToolMode,
)

private val NEO_UNIFIED_STRIP_TOOLS = listOf(
  NeoTrayTool("Select", StudioToolMode.SELECT),
  NeoTrayTool("Pen", StudioToolMode.PEN),
  NeoTrayTool("Type", StudioToolMode.TEXT_TOOL),
  NeoTrayTool("Shape", StudioToolMode.SHAPE_TOOL),
  NeoTrayTool("Brush", StudioToolMode.PAINT_BRUSH),
  NeoTrayTool("Rotate", StudioToolMode.ROTATE_TOOL),
  NeoTrayTool("Warp", StudioToolMode.WIDTH_TOOL),
  NeoTrayTool("Builder", StudioToolMode.SHAPE_BUILDER),
  NeoTrayTool("Gradient", StudioToolMode.GRADIENT_TOOL),
  NeoTrayTool("Dropper", StudioToolMode.EYEDROPPER),
)

/**
 * Unified horizontal scrollable bottom tool bar matching image_813880c9.png.
 * Replaces the old Tools | Text dock and tray with all 10 tools in a single scrollable bar,
 * with Direct Selection nested inside the Select slot.
 */
@Composable
internal fun NeoEditorBottomToolStrip(
  uiState: EditorUiState,
  textSheetOpen: Boolean,
  activeToolFlyout: EditorToolFlyout?,
  prefersReducedMotion: Boolean,
  onSelectTool: (StudioToolMode) -> Unit,
  onChangeToolFlyout: (EditorToolFlyout?) -> Unit,
  onAddShape: (ShapeKind) -> Unit,
  onOpenTextSheet: () -> Unit,
  onSetElementStrokeWidth: (Float) -> Unit,
  onApplyWidthProfilePreset: (String) -> Unit = {},
  onSetLiquifyBrushSize: (Float) -> Unit = {},
  onSetLiquifyIntensity: (Float) -> Unit = {},
  onSetLiquifyDetail: (Float) -> Unit = {},
  onSetBrushColor: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeToolMode = uiState.activeToolMode
  val primaryEl = uiState.primarySelected
  val activeWidthDp =
    when (primaryEl) {
      is ShapeElement -> primaryEl.strokeWidthDp
      is VectorPathElement -> primaryEl.strokeWidthDp
      is DrawStrokeElement -> (primaryEl.strokeWidthPx / 2f).coerceIn(1f, 48f)
      is VectorIconElement -> (primaryEl.strokeWidthScale * 4f).coerceIn(1f, 48f)
      else -> uiState.brushStrokeWidthPx
    }

  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.Start,
  ) {
    // Grouped tool flyout popover (Select, Pen, Type, Shape+Line, Rotate+Reflect, Warp+Width)
    NeoToolFlyoutPopover(
      activeFlyout = activeToolFlyout,
      activeToolMode = activeToolMode,
      prefersReducedMotion = prefersReducedMotion,
      onSelectTool = onSelectTool,
      onAddShape = onAddShape,
      onOpenTextSheet = onOpenTextSheet,
      onDismiss = { onChangeToolFlyout(null) },
    )

    // Mobile Width Tool Options Bar (Stroke pt + local variable-width profile presets)
    if (activeToolFlyout == null && activeToolMode == StudioToolMode.WIDTH_TOOL) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 16.dp, color = NeoEdBlack)
            .background(NeoEdWhite, RoundedCornerShape(16.dp))
            .border(2.5.dp, NeoEdBlack, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Width ${activeWidthDp.roundToInt()} pt",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = NeoEdBlack,
          )
          Slider(
            value = activeWidthDp.coerceIn(0f, 48f),
            onValueChange = onSetElementStrokeWidth,
            valueRange = 0f..48f,
            colors = SliderDefaults.colors(
              thumbColor = NeoEdYellow,
              activeTrackColor = NeoEdPurple,
              inactiveTrackColor = Color(0xFFE5E5E5),
            ),
            modifier = Modifier.weight(1f).height(24.dp),
          )
          Surface(
            onClick = { onSelectTool(StudioToolMode.SELECT) },
            shape = RoundedCornerShape(999.dp),
            color = NeoEdBlack,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = "Done",
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = NeoEdWhite,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("Reset", "Taper", "Wedge", "Wave").forEach { preset ->
            Surface(
              onClick = { onApplyWidthProfilePreset(preset) },
              shape = RoundedCornerShape(10.dp),
              color = if (preset == "Reset") Color(0xFFF3F4F6) else NeoEdYellow.copy(alpha = 0.35f),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .border(1.5.dp, NeoEdBlack, RoundedCornerShape(10.dp))
                  .testTag("width_preset_${preset.lowercase()}"),
            ) {
              Text(
                text = preset,
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = NeoEdBlack,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }

    // Mobile Warp/Liquify Tool Options Bar (Size, Intensity, Detail — mobile equivalent of Illustrator Tool Options)
    if (activeToolFlyout == null && activeToolMode.isLiquifyTool) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 16.dp, color = NeoEdBlack)
            .background(NeoEdWhite, RoundedCornerShape(16.dp))
            .border(2.5.dp, NeoEdBlack, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${activeToolMode.label} Options",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = NeoEdBlack,
          )
          Surface(
            onClick = { onSelectTool(StudioToolMode.SELECT) },
            shape = RoundedCornerShape(999.dp),
            color = NeoEdBlack,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = "Done",
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              color = NeoEdWhite,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Size ${uiState.liquifyBrushSizeDp.roundToInt()}",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = NeoEdBlack,
            modifier = Modifier.width(52.dp),
          )
          Slider(
            value = uiState.liquifyBrushSizeDp,
            onValueChange = onSetLiquifyBrushSize,
            valueRange = 16f..110f,
            colors = SliderDefaults.colors(thumbColor = NeoEdYellow, activeTrackColor = NeoEdPurple, inactiveTrackColor = Color(0xFFE5E5E5)),
            modifier = Modifier.weight(1f).height(22.dp),
          )
          Text(
            text = "Power ${uiState.liquifyIntensityPct.roundToInt()}%",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = NeoEdBlack,
            modifier = Modifier.width(66.dp),
          )
          Slider(
            value = uiState.liquifyIntensityPct,
            onValueChange = onSetLiquifyIntensity,
            valueRange = 10f..100f,
            colors = SliderDefaults.colors(thumbColor = NeoEdYellow, activeTrackColor = NeoEdPurple, inactiveTrackColor = Color(0xFFE5E5E5)),
            modifier = Modifier.weight(1f).height(22.dp),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "Detail ${uiState.liquifyDetailLevel.roundToInt()}",
            fontFamily = NeoEdSpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = NeoEdBlack,
            modifier = Modifier.width(52.dp),
          )
          Slider(
            value = uiState.liquifyDetailLevel,
            onValueChange = onSetLiquifyDetail,
            valueRange = 1f..10f,
            colors = SliderDefaults.colors(thumbColor = NeoEdYellow, activeTrackColor = NeoEdPurple, inactiveTrackColor = Color(0xFFE5E5E5)),
            modifier = Modifier.weight(1f).height(22.dp),
          )
        }
      }
    }

    // Optional Fill swatch strip above scrollable tool bar
    if (activeToolFlyout == null && activeToolMode == StudioToolMode.FILL_TOOL) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 16.dp, color = NeoEdBlack)
            .background(NeoEdWhite, RoundedCornerShape(16.dp))
            .border(2.5.dp, NeoEdBlack, RoundedCornerShape(16.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StudioSwatchHexes.take(10).forEach { hex ->
          val sel = hex.equals(uiState.brushColorHex, ignoreCase = true)
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(26.dp)
                .clip(CircleShape)
                .background(parseHexColor(hex))
                .border(
                  width = if (sel) 3.dp else 2.dp,
                  color = if (sel) NeoEdPurple else NeoEdBlack,
                  shape = CircleShape,
                )
                .clickable { onSetBrushColor(hex) },
          )
        }
      }
    }

    // Horizontal scrollable neo-brutalist pill container
    LazyRow(
      modifier =
        Modifier.fillMaxWidth()
          .neoEdHardShadow(offsetY = 5.dp, cornerRadius = 20.dp, color = NeoEdBlack)
          .background(NeoEdWhite, RoundedCornerShape(20.dp))
          .border(2.5.dp, NeoEdBlack, RoundedCornerShape(20.dp))
          .padding(6.dp)
          .testTag("editor_bottom_dock"),
      contentPadding = PaddingValues(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 5.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items(NEO_UNIFIED_STRIP_TOOLS, key = { it.mode.name }) { tool ->
        val flyoutForSlot =
          when (tool.mode) {
            StudioToolMode.SELECT -> EditorToolFlyout.SELECT
            StudioToolMode.PEN -> EditorToolFlyout.PEN
            StudioToolMode.TEXT_TOOL -> EditorToolFlyout.TYPE
            StudioToolMode.SHAPE_TOOL -> EditorToolFlyout.SHAPE
            StudioToolMode.ROTATE_TOOL -> EditorToolFlyout.ROTATE
            StudioToolMode.WIDTH_TOOL -> EditorToolFlyout.WARP
            else -> null
          }
        val isSelectSlot = flyoutForSlot == EditorToolFlyout.SELECT
        val isFlyoutOpen = flyoutForSlot != null && activeToolFlyout == flyoutForSlot
        val effectiveMode =
          when (flyoutForSlot) {
            EditorToolFlyout.SELECT ->
              if (activeToolMode == StudioToolMode.DIRECT_SELECT) StudioToolMode.DIRECT_SELECT
              else StudioToolMode.SELECT
            EditorToolFlyout.PEN ->
              if (activeToolMode.isPenFamilyTool && activeToolMode != StudioToolMode.CURVATURE) activeToolMode
              else StudioToolMode.PEN
            EditorToolFlyout.TYPE ->
              if (activeToolMode.isTypeFamilyTool) activeToolMode else StudioToolMode.TEXT_TOOL
            EditorToolFlyout.ROTATE ->
              if (activeToolMode == StudioToolMode.REFLECT_TOOL) StudioToolMode.REFLECT_TOOL
              else StudioToolMode.ROTATE_TOOL
            EditorToolFlyout.WARP ->
              if (activeToolMode.isWarpFamilyTool) activeToolMode else StudioToolMode.WARP_TOOL
            else -> tool.mode
          }
        val effectiveLabel =
          when (flyoutForSlot) {
            EditorToolFlyout.SELECT ->
              if (activeToolMode == StudioToolMode.DIRECT_SELECT) "Direct" else "Select"
            EditorToolFlyout.PEN ->
              when (activeToolMode) {
                StudioToolMode.ADD_ANCHOR_POINT -> "Add Pt"
                StudioToolMode.DELETE_ANCHOR_POINT -> "Del Pt"
                StudioToolMode.ANCHOR_POINT -> "Anchor"
                else -> "Pen"
              }
            EditorToolFlyout.TYPE ->
              when (activeToolMode) {
                StudioToolMode.AREA_TYPE_TOOL -> "Area"
                StudioToolMode.TYPE_ON_PATH_TOOL -> "Path"
                StudioToolMode.VERTICAL_TYPE_TOOL -> "V.Type"
                StudioToolMode.VERTICAL_AREA_TYPE_TOOL -> "V.Area"
                StudioToolMode.VERTICAL_TYPE_ON_PATH_TOOL -> "V.Path"
                StudioToolMode.TOUCH_TYPE_TOOL -> "Touch"
                else -> "Type"
              }
            EditorToolFlyout.ROTATE ->
              if (activeToolMode == StudioToolMode.REFLECT_TOOL) "Reflect" else "Rotate"
            EditorToolFlyout.WARP ->
              when (activeToolMode) {
                StudioToolMode.WIDTH_TOOL -> "Width"
                StudioToolMode.TWIRL_TOOL -> "Twirl"
                StudioToolMode.PUCKER_TOOL -> "Pucker"
                StudioToolMode.BLOAT_TOOL -> "Bloat"
                StudioToolMode.SCALLOP_TOOL -> "Scallop"
                StudioToolMode.CRYSTALLIZE_TOOL -> "Crystal"
                StudioToolMode.WRINKLE_TOOL -> "Wrinkle"
                else -> "Warp"
              }
            else -> tool.label
          }
        val isOn =
          isFlyoutOpen ||
            when (flyoutForSlot) {
              EditorToolFlyout.SELECT ->
                activeToolMode == StudioToolMode.SELECT || activeToolMode == StudioToolMode.DIRECT_SELECT
              EditorToolFlyout.PEN -> activeToolMode.isPenFamilyTool
              EditorToolFlyout.TYPE -> textSheetOpen || activeToolMode.isTypeFamilyTool
              EditorToolFlyout.SHAPE ->
                activeToolMode == StudioToolMode.SHAPE_TOOL || activeToolMode == StudioToolMode.LINE_TOOL
              EditorToolFlyout.ROTATE ->
                activeToolMode == StudioToolMode.ROTATE_TOOL || activeToolMode == StudioToolMode.REFLECT_TOOL
              EditorToolFlyout.WARP -> activeToolMode.isWarpFamilyTool
              null -> activeToolMode == tool.mode
            }
        val bg =
          when {
            isOn && isSelectSlot -> NeoEdYellow
            isOn -> NeoEdPurple
            else -> NeoEdWhite
          }
        val fg = if (isOn && !isSelectSlot) NeoEdWhite else NeoEdBlack

        NeoEdButton(
          onClick = {
            if (flyoutForSlot != null) {
              onChangeToolFlyout(if (activeToolFlyout == flyoutForSlot) null else flyoutForSlot)
            } else {
              onChangeToolFlyout(null)
              onSelectTool(tool.mode)
            }
          },
          backgroundColor = bg,
          cornerRadius = 12.dp,
          shadowHeight = 3.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.testTag("bottom_tool_${tool.label.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            TrayToolSvgIcon(mode = effectiveMode, color = fg, filled = isOn)
            Text(
              text = effectiveLabel,
              fontFamily = NeoEdSpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = fg,
              maxLines = 1,
            )
            if (flyoutForSlot != null) {
              Text(
                text = if (isFlyoutOpen) "▴" else "▾",
                fontFamily = NeoEdSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = fg,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun TrayToolSvgIcon(
  mode: StudioToolMode,
  color: Color,
  filled: Boolean,
) {
  when {
    mode == StudioToolMode.SELECT ||
      mode == StudioToolMode.DIRECT_SELECT ||
      mode == StudioToolMode.ROTATE_TOOL ||
      mode == StudioToolMode.REFLECT_TOOL ||
      mode.isPenFamilyTool && mode != StudioToolMode.CURVATURE ||
      mode.isTypeFamilyTool ||
      mode.isWarpFamilyTool -> {
      NeoSubToolIcon(mode = mode, color = color, filled = filled)
    }
    mode == StudioToolMode.MAGIC_WAND -> {
      Canvas(modifier = Modifier.size(18.dp)) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        drawLine(color, Offset(4f * sx, 20f * sy), Offset(15f * sx, 9f * sy), 2.4f * sx, StrokeCap.Round)
        drawLine(color, Offset(15f * sx, 4f * sy), Offset(15f * sx, 8f * sy), 2.4f * sx, StrokeCap.Round)
        drawLine(color, Offset(13f * sx, 6f * sy), Offset(17f * sx, 6f * sy), 2.4f * sx, StrokeCap.Round)
        drawLine(color, Offset(19f * sx, 12f * sy), Offset(19f * sx, 15f * sy), 2.4f * sx, StrokeCap.Round)
        drawLine(color, Offset(17.5f * sx, 13.5f * sy), Offset(20.5f * sx, 13.5f * sy), 2.4f * sx, StrokeCap.Round)
      }
    }
    else -> {
      Icon(
        imageVector = studioToolIcon(mode),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
internal fun NeoEditorToast(
  message: String?,
  prefersReducedMotion: Boolean,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = message != null,
    enter = if (prefersReducedMotion) fadeIn(snap()) else fadeIn(tween(180)),
    exit = if (prefersReducedMotion) fadeOut(snap()) else fadeOut(tween(180)),
    modifier = modifier,
  ) {
    Box(
      modifier =
        Modifier.background(NeoEdBlack, RoundedCornerShape(12.dp))
          .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
      Text(
        text = message.orEmpty(),
        fontFamily = NeoEdSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = NeoEdWhite,
      )
    }
  }
}

/**
 * Floating bottom-left Fill/Stroke/Gradient/None quick widget
 * rendered cleanly on the canvas without a heavy outer card box, matching the user's reference.
 */
@Composable
internal fun NeoEditorFillStrokeWidget(
  uiState: EditorUiState,
  activeTargetStroke: Boolean,
  onSelectTargetStroke: (Boolean) -> Unit,
  onSwapFillStroke: () -> Unit,
  onResetDefault: () -> Unit,
  onOpenSolidColor: (Boolean) -> Unit,
  onOpenGradient: () -> Unit,
  onClearActiveTarget: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = uiState.primarySelected
  val fillHex =
    when (primary) {
      is ShapeElement -> primary.fillColorHex
      is VectorPathElement -> primary.fillColorHex ?: "#00000000"
      is TextElement -> primary.colorHex
      is VectorIconElement -> primary.fillColorHex
      is DrawStrokeElement -> primary.colorHex
      else -> "#000000"
    }
  val fillGradientHexes =
    when (primary) {
      is ShapeElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex, primary.gradientHexEnd)
          else -> emptyList()
        }
      is VectorPathElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() ->
            listOf(primary.fillColorHex ?: "#FFFFFF", primary.gradientHexEnd)
          else -> emptyList()
        }
      is TextElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.colorHex, primary.gradientHexEnd)
          else -> emptyList()
        }
      is VectorIconElement ->
        when {
          primary.gradientStopsHex.size >= 2 -> primary.gradientStopsHex
          !primary.gradientHexEnd.isNullOrBlank() -> listOf(primary.fillColorHex, primary.gradientHexEnd)
          else -> emptyList()
        }
      else -> emptyList()
    }
  val hasGradient = fillGradientHexes.size >= 2
  val isNoFill = !hasGradient && (fillHex.equals("#00000000", true) || fillHex.isBlank())

  val strokeWidthDp =
    when (primary) {
      is ShapeElement -> primary.strokeWidthDp
      is VectorPathElement -> primary.strokeWidthDp
      else -> 0f
    }
  val strokeHex =
    when (primary) {
      is ShapeElement -> primary.strokeColorHex
      is VectorPathElement -> primary.strokeColorHex
      else -> "#0F172A"
    }
  val isNoStroke =
    when (primary) {
      is ShapeElement, is VectorPathElement -> strokeWidthDp <= 0f || strokeHex.equals("#00000000", true)
      else -> true
    }

  val targetIsNone = if (activeTargetStroke) isNoStroke else isNoFill
  val targetIsGradient = !activeTargetStroke && hasGradient
  val targetIsSolid = !targetIsNone && !targetIsGradient
  val slashRed = Color(0xFFEF4444)

  Row(
    modifier =
      modifier
        .neoEdHardShadow(offsetY = 4.dp, cornerRadius = 14.dp, color = NeoEdBlack)
        .background(NeoEdWhite, RoundedCornerShape(14.dp))
        .border(2.5.dp, NeoEdBlack, RoundedCornerShape(14.dp))
        .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
        .testTag("neo_fill_stroke_widget"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    // Left side: larger overlapping Fill & Stroke squares + Swap curved arrow
    Box(
      modifier = Modifier.width(82.dp).height(70.dp),
    ) {
      // Top-right inside this area: Swap Fill & Stroke curved arrow
      Box(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .offset(x = 2.dp, y = (-2).dp)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onSwapFillStroke)
            .semantics { contentDescription = "Swap fill and stroke" }
            .testTag("quick_swap_fill_stroke"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(18.dp)) {
          val w = size.width
          val h = size.height
          val strokePx = 2.1.dp.toPx()
          val arc = Path().apply {
            moveTo(w * 0.22f, h * 0.26f)
            cubicTo(w * 0.68f, h * 0.14f, w * 0.86f, h * 0.34f, w * 0.74f, h * 0.78f)
          }
          drawPath(arc, NeoEdBlack, style = Stroke(width = strokePx, cap = StrokeCap.Round))
          val topHead = Path().apply {
            moveTo(w * 0.10f, h * 0.26f)
            lineTo(w * 0.36f, h * 0.12f)
            lineTo(w * 0.34f, h * 0.40f)
            close()
          }
          drawPath(topHead, NeoEdBlack, style = Fill)
          val bottomHead = Path().apply {
            moveTo(w * 0.74f, h * 0.90f)
            lineTo(w * 0.58f, h * 0.66f)
            lineTo(w * 0.88f, h * 0.66f)
            close()
          }
          drawPath(bottomHead, NeoEdBlack, style = Fill)
        }
      }

      // Bottom-right overlapping: Hollow Stroke square
      Box(
        modifier =
          Modifier
            .align(Alignment.Center)
            .offset(x = 7.dp, y = 11.dp)
            .zIndex(if (activeTargetStroke) 2f else 0f)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button) {
              if (activeTargetStroke && primary != null) {
                onOpenSolidColor(true)
              } else {
                onSelectTargetStroke(true)
              }
            }
            .semantics { contentDescription = "Stroke color" }
            .testTag("quick_stroke_swatch"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .size(32.dp)
              .background(
                if (isNoStroke) NeoEdWhite else parseHexColor(strokeHex),
                RoundedCornerShape(5.dp),
              )
              .border(
                width = if (activeTargetStroke) 2.5.dp else 2.dp,
                color = if (activeTargetStroke) NeoEdYellow else NeoEdBlack,
                shape = RoundedCornerShape(5.dp),
              ),
          contentAlignment = Alignment.Center,
        ) {
          if (isNoStroke) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawLine(
                color = slashRed,
                start = Offset(3.dp.toPx(), size.height - 3.dp.toPx()),
                end = Offset(size.width - 3.dp.toPx(), 3.dp.toPx()),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
              )
            }
          }
          // Inner hollow cutout matching white card
          Box(
            modifier =
              Modifier
                .size(15.dp)
                .background(NeoEdWhite, RoundedCornerShape(2.5.dp))
                .border(1.8.dp, NeoEdBlack, RoundedCornerShape(2.5.dp)),
          )
        }
      }

      // Top-left overlapping: Solid/Gradient Fill square
      Box(
        modifier =
          Modifier
            .align(Alignment.Center)
            .offset(x = (-16).dp, y = (-10).dp)
            .zIndex(if (!activeTargetStroke) 2f else 1f)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button) {
              if (!activeTargetStroke && primary != null) {
                onOpenSolidColor(false)
              } else {
                onSelectTargetStroke(false)
              }
            }
            .semantics { contentDescription = "Fill color" }
            .testTag("quick_fill_swatch"),
        contentAlignment = Alignment.Center,
      ) {
        val fillMod =
          Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(5.dp))
            .let { base ->
              when {
                hasGradient ->
                  base.background(Brush.linearGradient(fillGradientHexes.map { parseHexColor(it) }))
                isNoFill -> base.background(NeoEdWhite)
                else -> base.background(parseHexColor(fillHex))
              }
            }
            .border(
              width = if (!activeTargetStroke) 2.5.dp else 2.dp,
              color = if (!activeTargetStroke) NeoEdYellow else NeoEdBlack,
              shape = RoundedCornerShape(5.dp),
            )
        Box(modifier = fillMod) {
          if (isNoFill) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawLine(
                color = slashRed,
                start = Offset(3.dp.toPx(), size.height - 3.dp.toPx()),
                end = Offset(size.width - 3.dp.toPx(), 3.dp.toPx()),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
              )
            }
          }
        }
      }
    }

    // Right stacked mini column inside the box: Solid Color | Gradient | None
    Box(
      modifier = Modifier.width(26.dp).height(70.dp),
      contentAlignment = Alignment.Center,
    ) {
      // 1. Top: Solid Color
      Box(
        modifier =
          Modifier
            .offset(y = (-22).dp)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button) { onOpenSolidColor(activeTargetStroke) }
            .semantics { contentDescription = "Solid color" }
            .testTag("quick_mode_color"),
        contentAlignment = Alignment.Center,
      ) {
        val previewColor =
          if (activeTargetStroke) {
            if (isNoStroke) NeoEdBlack else parseHexColor(strokeHex)
          } else {
            if (isNoFill || hasGradient) NeoEdBlack else parseHexColor(fillHex)
          }
        Box(
          modifier =
            Modifier
              .size(18.dp)
              .background(previewColor, RoundedCornerShape(4.dp))
              .border(
                width = if (targetIsSolid) 2.dp else 1.5.dp,
                color = if (targetIsSolid) NeoEdYellow else NeoEdBlack,
                shape = RoundedCornerShape(4.dp),
              ),
        )
      }

      // 2. Middle: Gradient
      Box(
        modifier =
          Modifier
            .offset(y = 0.dp)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onOpenGradient)
            .semantics { contentDescription = "Gradient" }
            .testTag("quick_mode_gradient"),
        contentAlignment = Alignment.Center,
      ) {
        val gradPalette =
          if (hasGradient) fillGradientHexes.map { parseHexColor(it) }
          else listOf(NeoEdBlack, Color(0xFF7B61FF), NeoEdWhite)
        Box(
          modifier =
            Modifier
              .size(18.dp)
              .background(Brush.horizontalGradient(gradPalette), RoundedCornerShape(4.dp))
              .border(
                width = if (targetIsGradient) 2.dp else 1.5.dp,
                color = if (targetIsGradient) NeoEdYellow else NeoEdBlack,
                shape = RoundedCornerShape(4.dp),
              ),
        )
      }

      // 3. Bottom: None / Off
      Box(
        modifier =
          Modifier
            .offset(y = 22.dp)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button) { onClearActiveTarget(activeTargetStroke) }
            .semantics { contentDescription = "None" }
            .testTag("quick_mode_none"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .size(18.dp)
              .background(NeoEdWhite, RoundedCornerShape(4.dp))
              .border(
                width = if (targetIsNone) 2.dp else 1.5.dp,
                color = if (targetIsNone) NeoEdYellow else NeoEdBlack,
                shape = RoundedCornerShape(4.dp),
              ),
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
              color = slashRed,
              start = Offset(2.dp.toPx(), size.height - 2.dp.toPx()),
              end = Offset(size.width - 2.dp.toPx(), 2.dp.toPx()),
              strokeWidth = 2.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }
  }
}

/**
 * Compact floating bottom-right Selection + Direct Selection pill matching the editor's neo-brutalist theme.
 */
@Composable
internal fun NeoEditorSelectionToolsPill(
  activeToolMode: StudioToolMode,
  prefersReducedMotion: Boolean,
  onSelectSelectionTool: () -> Unit,
  onSelectDirectTool: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSelectActive = activeToolMode == StudioToolMode.SELECT
  val isDirectActive = activeToolMode == StudioToolMode.DIRECT_SELECT

  Row(
    modifier =
      modifier
        .neoEdHardShadow(offsetY = 3.dp, cornerRadius = 10.dp, color = NeoEdBlack)
        .background(NeoEdWhite, RoundedCornerShape(10.dp))
        .border(2.dp, NeoEdBlack, RoundedCornerShape(10.dp))
        .padding(horizontal = 2.dp, vertical = 1.dp)
        .testTag("neo_selection_tools_pill"),
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Selection Tool (solid arrow)
    Box(
      modifier =
        Modifier
          .minimumInteractiveComponentSize()
          .clickable(role = Role.Button, onClick = onSelectSelectionTool)
          .semantics { contentDescription = "Selection tool" }
          .testTag("quick_selection_tool_button"),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .background(
              if (isSelectActive) NeoEdYellow else Color.Transparent,
              RoundedCornerShape(7.dp),
            )
            .border(
              width = if (isSelectActive) 1.8.dp else 0.dp,
              color = if (isSelectActive) NeoEdBlack else Color.Transparent,
              shape = RoundedCornerShape(7.dp),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(18.dp)) {
          val sx = size.width / 24f
          val sy = size.height / 24f
          val arrow = Path().apply {
            moveTo(5f * sx, 3f * sy)
            lineTo(19f * sx, 11f * sy)
            lineTo(12.2f * sx, 13f * sy)
            lineTo(9f * sx, 20f * sy)
            close()
          }
          drawPath(arrow, NeoEdBlack, style = Fill)
        }
      }
    }

    // Direct Selection Tool (hollow white/outlined pointer arrow)
    Box(
      modifier =
        Modifier
          .minimumInteractiveComponentSize()
          .clickable(role = Role.Button, onClick = onSelectDirectTool)
          .semantics { contentDescription = "Direct selection tool" }
          .testTag("quick_direct_selection_tool_button"),
      contentAlignment = Alignment.Center,
    ) {
      val strokeColor = if (isDirectActive) NeoEdWhite else NeoEdBlack
      val fillColor = if (isDirectActive) NeoEdPurple else NeoEdWhite
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .background(
              if (isDirectActive) NeoEdPurple else Color.Transparent,
              RoundedCornerShape(7.dp),
            )
            .border(
              width = if (isDirectActive) 1.8.dp else 0.dp,
              color = if (isDirectActive) NeoEdBlack else Color.Transparent,
              shape = RoundedCornerShape(7.dp),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(18.dp)) {
          val sx = size.width / 24f
          val sy = size.height / 24f
          val arrow = Path().apply {
            moveTo(5f * sx, 3f * sy)
            lineTo(19f * sx, 11f * sy)
            lineTo(12.2f * sx, 13f * sy)
            lineTo(9f * sx, 20f * sy)
            close()
          }
          drawPath(arrow, fillColor, style = Fill)
          drawPath(
            arrow,
            strokeColor,
            style = Stroke(width = 2.2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          drawRect(
            color = strokeColor,
            topLeft = Offset(17.5f * sx, 17.5f * sy),
            size = androidx.compose.ui.geometry.Size(3.5f * sx, 3.5f * sy),
          )
        }
      }
    }
  }
}
