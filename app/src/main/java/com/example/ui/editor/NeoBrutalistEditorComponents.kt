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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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

// ===== RETRO THEME (exact match to approved HTML Editor design) =====
internal val SoftCanvasBg = Color(0xFFE6E4DF) // .phone background
internal val RetroPanelTop = Color(0xFFF2F1ED)
internal val RetroPanelBottom = Color(0xFFE8E6E1)
internal val RetroPanelBrush = Brush.verticalGradient(listOf(RetroPanelTop, RetroPanelBottom))
internal val RetroPanelRing = Color(0xFFD3D0C8)
internal val RetroBtnTop = Color(0xFFFBFAF7)
internal val RetroBtnBottom = Color(0xFFE9E7E1)
internal val RetroBtnBrush = Brush.verticalGradient(listOf(RetroBtnTop, RetroBtnBottom))
internal val RetroBtnInk = Color(0xFF3A342A)
internal val RetroActiveTop = Color(0xFFFFE08A)
internal val RetroActiveBottom = Color(0xFFF5B83A)
internal val RetroActiveBrush = Brush.verticalGradient(listOf(RetroActiveTop, RetroActiveBottom))
internal val RetroActiveInk = Color(0xFF4A3000)
internal val RetroHiTop = Color(0xFFFFF0C2)
internal val RetroHiBottom = Color(0xFFF5C969)
internal val RetroHiBrush = Brush.verticalGradient(listOf(RetroHiTop, RetroHiBottom))
internal val RetroPuTop = Color(0xFFFFB347)
internal val RetroPuBottom = Color(0xFFF08A1C)
internal val RetroPuBrush = Brush.verticalGradient(listOf(RetroPuTop, RetroPuBottom))
internal val RetroPuInk = Color(0xFF3A2000)
internal val RetroPuEdge = Color(0xFFB85F0C)
internal val RetroWell = Color(0xFFE0DED8)
internal val RetroLabel = Color(0xFF857F73)
internal val RetroHeading = Color(0xFF6F6A60)
internal val RetroGrab = Color(0xFFB9B5AA)
internal val RetroSwatchBorder = Color(0xFF7D776B)
internal val RetroFocusAmber = Color(0xFFF5A623)
internal val RetroYellowShape = Color(0xFFFFD21F)
internal val RetroShadowPanel = Color(0x333C372D) // rgba(60,55,45,.20)
internal val RetroShadowPanelStrong = Color(0x403C372D) // rgba(60,55,45,.25)
internal val RetroShadowBtn = Color(0x38000000) // rgba(0,0,0,.22)
internal val RetroShadowInsetAmber = Color(0x59784600) // rgba(120,70,0,.35)
internal val RetroSlashRed = Color(0xFFEE1111)

// Semantic aliases kept compatible with other editor files
internal val SoftSurface = RetroPanelTop
internal val SoftSurfaceBright = RetroBtnTop
internal val SoftWell = RetroWell
internal val SoftHairline = RetroPanelRing
internal val SoftHighlight = Color(0xE6FFFFFF)
internal val SoftShadowDark = RetroShadowPanel
internal val SoftShadowAmber = RetroShadowInsetAmber
internal val SoftAmberTop = RetroActiveTop
internal val SoftAmberBottom = RetroActiveBottom
internal val SoftAmberBrush = RetroActiveBrush
internal val SoftAmber = RetroActiveBottom
internal val SoftCrimson = RetroHiBottom
internal val SoftInk = RetroBtnInk
internal val SoftActiveDark = RetroActiveInk
internal val SoftMuted = RetroLabel

// Mapped legacy aliases
internal val NeoEdYellow = RetroActiveBottom
internal val NeoEdPink = RetroHiBottom
internal val NeoEdPurple = RetroPuBottom
internal val NeoEdWhite = RetroPanelTop
internal val NeoEdBlack = RetroBtnInk
internal val NeoEdMuted = RetroLabel
internal val NeoEdMutedLight = RetroHeading
internal val NeoEdDash = RetroPanelRing

internal val NeoEdSpaceGrotesk =
  FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
  )

internal val NeoEdSpaceMono =
  FontFamily(
    Font(R.font.space_mono, FontWeight.Normal),
    Font(R.font.space_mono, FontWeight.Medium),
    Font(R.font.space_mono, FontWeight.SemiBold),
    Font(R.font.space_mono, FontWeight.Bold),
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

/**
 * Soft retro ambient drop shadow matching CSS box-shadow: 0 10px 22px rgba(60,55,45,.20).
 */
internal fun Modifier.neoEdHardShadow(
  offsetX: Dp = 0.dp,
  offsetY: Dp = 4.dp,
  cornerRadius: Dp = 10.dp,
  color: Color = RetroShadowPanel,
): Modifier =
  this.drawBehind {
    val ox = offsetX.toPx()
    val oy = offsetY.toPx()
    val cr = cornerRadius.toPx()
    val isAmberTint = color == SoftAmber || color == SoftAmberBottom || color == RetroPuBottom
    val baseShadow =
      when {
        isAmberTint -> Color(0x38000000)
        color == SoftInk || color == Color.Black -> RetroShadowBtn
        else -> color.copy(alpha = color.alpha.coerceAtMost(0.28f))
      }
    val expand1 = (oy * 0.45f).coerceAtLeast(1.dp.toPx())
    val expand2 = (oy * 0.85f).coerceAtLeast(2.dp.toPx())
    drawRoundRect(
      color = baseShadow.copy(alpha = baseShadow.alpha * 0.35f),
      topLeft = Offset(ox - expand2 * 0.5f, oy * 0.7f),
      size = androidx.compose.ui.geometry.Size(size.width + expand2, size.height + expand1 * 0.9f),
      cornerRadius = CornerRadius(cr + expand2 * 0.4f, cr + expand2 * 0.4f),
    )
    drawRoundRect(
      color = baseShadow.copy(alpha = baseShadow.alpha * 0.75f),
      topLeft = Offset(ox, oy * 0.55f),
      size = size,
      cornerRadius = CornerRadius(cr, cr),
    )
  }

/**
 * Smooth, multi-layered diffused ambient drop shadow matching CSS box-shadow without hard edges.
 */
internal fun Modifier.softDiffusedShadow(
  offsetX: Dp = 0.dp,
  offsetY: Dp = 7.dp,
  blurRadius: Dp = 20.dp,
  cornerRadius: Dp = 0.dp,
  color: Color = Color(0xFF3C3426),
  peakAlpha: Float = 0.22f,
  layers: Int = 18,
): Modifier =
  this.drawBehind {
    val ox = offsetX.toPx()
    val oy = offsetY.toPx()
    val maxBlur = blurRadius.toPx()
    val baseCr = cornerRadius.toPx()
    val steps = layers.coerceAtLeast(1)
    // Scale layer alpha so cumulative composited opacity smoothly hits ~peakAlpha at the edge.
    val stepNorm = peakAlpha * 0.16f
    for (i in 0 until steps) {
      val t = i.toFloat() / (steps - 1).coerceAtLeast(1).toFloat()
      val spread = (1f - t) * maxBlur
      val alpha = (t * t * stepNorm).coerceIn(0f, 1f)
      if (alpha <= 0.0005f) continue
      val cr = baseCr + spread * 0.62f
      drawRoundRect(
        color = color.copy(alpha = alpha),
        topLeft = Offset(ox - spread, oy - spread * 0.85f),
        size = androidx.compose.ui.geometry.Size(size.width + spread * 2f, size.height + spread * 2f),
        cornerRadius = CornerRadius(cr, cr),
      )
    }
  }

internal fun Modifier.softRaisedCard(
  cornerRadius: Dp = 20.dp,
  surfaceColor: Color = RetroPanelTop,
  borderColor: Color = RetroPanelRing,
  shadowOffsetY: Dp = 10.dp,
): Modifier =
  this
    .neoEdHardShadow(offsetY = shadowOffsetY, cornerRadius = cornerRadius, color = RetroShadowPanel)
    .background(RetroPanelBrush, RoundedCornerShape(cornerRadius))
    .drawBehind {
      val cr = cornerRadius.toPx()
      // Subtle top white inner highlight: 0 1px 0 #fff inset
      drawLine(
        color = Color(0xE6FFFFFF),
        start = Offset(cr * 0.6f, 1.dp.toPx()),
        end = Offset(size.width - cr * 0.6f, 1.dp.toPx()),
        strokeWidth = 1.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
    .border(1.dp, borderColor, RoundedCornerShape(cornerRadius))

internal fun Modifier.softWellSurface(
  cornerRadius: Dp = 10.dp,
  wellColor: Color = RetroWell,
): Modifier =
  this
    .background(wellColor, RoundedCornerShape(cornerRadius))
    .drawBehind {
      val cr = cornerRadius.toPx()
      // Inset top shadow + bottom 1px white highlight
      drawLine(
        color = Color(0x33000000),
        start = Offset(cr * 0.4f, 1.dp.toPx()),
        end = Offset(size.width - cr * 0.4f, 1.dp.toPx()),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = Color(0xCCFFFFFF),
        start = Offset(cr * 0.4f, size.height - 0.5.dp.toPx()),
        end = Offset(size.width - cr * 0.4f, size.height - 0.5.dp.toPx()),
        strokeWidth = 1.dp.toPx(),
        cap = StrokeCap.Round,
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
      EditorMenuItem("Artboard setting"),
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
 * Pressable Retro Theme button: ivory raised gradient (#fbfaf7 -> #e9e7e1),
 * amber gradient (#ffe08a -> #f5b83a) when active, orange gradient (#ffb347 -> #f08a1c) for primary CTAs.
 */
@Composable
internal fun NeoEdButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  backgroundColor: Color = RetroBtnTop,
  borderColor: Color = Color.Transparent,
  cornerRadius: Dp = 10.dp,
  shadowHeight: Dp = 2.dp,
  enabled: Boolean = true,
  prefersReducedMotion: Boolean = false,
  content: @Composable () -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()

  val isActiveAmber = backgroundColor == RetroActiveBottom || backgroundColor == SoftAmber || backgroundColor == NeoEdYellow
  val isHighlightHi = backgroundColor == RetroHiBottom
  val isOrangePu = backgroundColor == RetroPuBottom || backgroundColor == NeoEdPurple
  val isDark = backgroundColor == Color(0xFF141413)
  val isSpecial = isActiveAmber || isHighlightHi || isOrangePu || isDark

  val shape = RoundedCornerShape(cornerRadius)
  val bgBrush =
    when {
      isOrangePu -> RetroPuBrush
      isHighlightHi -> RetroHiBrush
      isActiveAmber -> RetroActiveBrush
      isDark -> Brush.verticalGradient(listOf(backgroundColor, backgroundColor))
      backgroundColor == RetroBtnTop || backgroundColor == SoftSurfaceBright || backgroundColor == RetroPanelTop || backgroundColor == Color.White -> RetroBtnBrush
      else -> Brush.verticalGradient(listOf(backgroundColor, backgroundColor))
    }

  val showPressedInset = pressed && enabled
  val drawShadow = shadowHeight > 0.dp && !showPressedInset && !isActiveAmber

  Box(
    modifier =
      modifier
        .then(
          if (drawShadow) {
            Modifier.neoEdHardShadow(offsetY = shadowHeight, cornerRadius = cornerRadius, color = RetroShadowBtn)
          } else {
            Modifier
          }
        )
        .background(bgBrush, shape)
        .drawBehind {
          val cr = cornerRadius.toPx()
          if (showPressedInset || isActiveAmber) {
            // Inset top shadow matching CSS: inset 0 2px 4px rgba(120,70,0,.35) / rgba(0,0,0,.25)
            val tint = if (isActiveAmber) RetroShadowInsetAmber else Color(0x40000000)
            drawLine(
              color = tint,
              start = Offset(cr * 0.45f, 1.dp.toPx()),
              end = Offset(size.width - cr * 0.45f, 1.dp.toPx()),
              strokeWidth = 2.dp.toPx(),
              cap = StrokeCap.Round,
            )
          } else if (!isSpecial || isHighlightHi || isOrangePu) {
            // Top 1px white highlight: 0 1px 0 #fff inset
            drawLine(
              color = Color(0xCCFFFFFF),
              start = Offset(cr * 0.5f, 0.8.dp.toPx()),
              end = Offset(size.width - cr * 0.5f, 0.8.dp.toPx()),
              strokeWidth = 1.dp.toPx(),
              cap = StrokeCap.Round,
            )
          }
          if (isOrangePu && shadowHeight >= 4.dp && !showPressedInset) {
            // 3D bottom lip #b85f0c for .go buttons
            drawRoundRect(
              color = RetroPuEdge,
              topLeft = Offset(0f, size.height - 3.dp.toPx()),
              size = androidx.compose.ui.geometry.Size(size.width, 3.dp.toPx()),
              cornerRadius = CornerRadius(cr, cr),
            )
          }
        }
        .then(
          if (borderColor != Color.Transparent && borderColor != NeoEdBlack && borderColor != SoftHairline && borderColor != SoftHighlight) {
            Modifier.border(1.dp, borderColor, shape)
          } else {
            Modifier
          }
        )
        .clip(shape)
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
 * Floating Retro Theme top bar: row 1 = inset file name field + undo/redo,
 * row 2 = ivory raised Home | File | Edit | Object | Effect tabs (amber gradient when active).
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
        .padding(horizontal = 10.dp)
        .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 10.dp)
        .padding(8.dp)
        .testTag("editor_top_box"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.weight(1f)
            .softWellSurface(cornerRadius = 10.dp, wellColor = RetroWell)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onTitleClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("editor_title_text"),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = title.ifBlank { "Untitled-1" },
          fontFamily = NeoEdSpaceMono,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = RetroBtnInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        NeoEdButton(
          onClick = onUndo,
          enabled = canUndo,
          backgroundColor = RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(32.dp)
              .graphicsLayer { alpha = if (canUndo) 1f else 0.35f }
              .semantics { contentDescription = "Undo" }
              .testTag("editor_undo_button"),
        ) {
          Canvas(modifier = Modifier.size(17.dp)) {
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
            val st = Stroke(width = 2.6f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(arrow, Color.Black, style = st)
            drawPath(curve, Color.Black, style = st)
          }
        }

        NeoEdButton(
          onClick = onRedo,
          enabled = canRedo,
          backgroundColor = RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .size(32.dp)
              .graphicsLayer { alpha = if (canRedo) 1f else 0.35f }
              .semantics { contentDescription = "Redo" }
              .testTag("editor_redo_button"),
        ) {
          Canvas(modifier = Modifier.size(17.dp)) {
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
            val st = Stroke(width = 2.6f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(arrow, Color.Black, style = st)
            drawPath(curve, Color.Black, style = st)
          }
        }
      }
    }

    Spacer(Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      EditorTopMenu.entries.forEach { menu ->
        val isOn = activeMenu == menu
        NeoEdButton(
          onClick = { onToggleMenu(menu) },
          backgroundColor = if (isOn) RetroActiveBottom else RetroBtnTop,
          cornerRadius = 10.dp,
          shadowHeight = if (isOn) 0.dp else 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier =
            Modifier.weight(1f)
              .testTag("editor_menu_tab_${menu.name.lowercase()}"),
        ) {
          Text(
            text = menu.label.uppercase(),
            fontFamily = NeoEdSpaceMono,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 0.3.sp,
            color = if (isOn) RetroActiveInk else RetroBtnInk,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 7.dp),
          )
        }
      }
    }
  }
}

/**
 * 3-column menu options panel below the top box (.pan).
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
    modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    val menu = activeMenu ?: return@AnimatedVisibility
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 10.dp)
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
                EditorMenuAccent.PINK -> RetroHiBottom
                EditorMenuAccent.PURPLE -> RetroPuBottom
                EditorMenuAccent.DEFAULT -> RetroBtnTop
              }
            val fg = if (item.accent == EditorMenuAccent.PURPLE) RetroPuInk else RetroBtnInk
            NeoEdButton(
              onClick = { onSelectItem(menu, item.label) },
              backgroundColor = bg,
              cornerRadius = 10.dp,
              shadowHeight = 2.dp,
              prefersReducedMotion = prefersReducedMotion,
              modifier =
                Modifier.weight(1f)
                  .testTag("editor_menu_item_${item.label.lowercase().replace(' ', '_')}"),
            ) {
              Text(
                text = item.label.uppercase(),
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = if (item.label.length > 13) 9.sp else 11.sp,
                letterSpacing = if (item.label.length > 13) 0.sp else 0.3.sp,
                color = fg,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp, vertical = 10.dp),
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
)

/**
 * Unified horizontal scrollable bottom tool bar matching the exact HTML Retro Theme (.tools):
 * Select, Pen, Type, Shape, Brush. (Rotate, Warp, Builder, Gradient, Dropper live in the shape contextual bar.)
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

  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.Start,
  ) {
    // Grouped tool flyout popover (.fp)
    NeoToolFlyoutPopover(
      activeFlyout = activeToolFlyout,
      activeToolMode = activeToolMode,
      prefersReducedMotion = prefersReducedMotion,
      onSelectTool = onSelectTool,
      onAddShape = onAddShape,
      onOpenTextSheet = onOpenTextSheet,
      onDismiss = { onChangeToolFlyout(null) },
    )

    // Optional Fill swatch strip above scrollable tool bar
    if (activeToolFlyout == null && activeToolMode == StudioToolMode.FILL_TOOL) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .softRaisedCard(cornerRadius = 18.dp, shadowOffsetY = 6.dp)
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
                .clip(RoundedCornerShape(6.dp))
                .background(parseHexColor(hex))
                .border(
                  width = if (sel) 2.5.dp else 2.dp,
                  color = if (sel) RetroFocusAmber else RetroSwatchBorder,
                  shape = RoundedCornerShape(6.dp),
                )
                .clickable { onSetBrushColor(hex) },
          )
        }
      }
    }

    // Horizontal scrollable Retro Theme pill container (.tools)
    LazyRow(
      modifier =
        Modifier.fillMaxWidth()
          .softRaisedCard(cornerRadius = 20.dp, shadowOffsetY = 10.dp)
          .padding(8.dp)
          .testTag("editor_bottom_dock"),
      contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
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
            StudioToolMode.WARP_TOOL -> EditorToolFlyout.WARP
            else -> null
          }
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
            EditorToolFlyout.PEN -> "Pen"
            EditorToolFlyout.TYPE -> "Type"
            EditorToolFlyout.ROTATE ->
              if (activeToolMode == StudioToolMode.REFLECT_TOOL) "Reflect" else "Rotate"
            EditorToolFlyout.WARP -> "Warp"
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
        val bg = if (isOn) RetroActiveBottom else RetroBtnTop
        val fg = if (isOn) RetroActiveInk else RetroBtnInk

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
          cornerRadius = 10.dp,
          shadowHeight = if (isOn) 0.dp else 2.dp,
          prefersReducedMotion = prefersReducedMotion,
          modifier = Modifier.testTag("bottom_tool_${tool.label.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            TrayToolSvgIcon(mode = effectiveMode, color = Color.Black, filled = isOn)
            Text(
              text = effectiveLabel.uppercase(),
              fontFamily = NeoEdSpaceMono,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              letterSpacing = 0.3.sp,
              color = fg,
              maxLines = 1,
            )
            if (flyoutForSlot != null) {
              Text(
                text = "▾",
                fontFamily = NeoEdSpaceMono,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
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
      mode == StudioToolMode.GRADIENT_TOOL ||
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
        Modifier.background(Color.Black, RoundedCornerShape(12.dp))
          .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
      Text(
        text = message.orEmpty(),
        fontFamily = NeoEdSpaceMono,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = Color.White,
      )
    }
  }
}

/**
 * Floating bottom-left Fill/Stroke/Gradient/None quick widget matching the approved
 * reference screenshot (image_bdaed0aa.png) pixel-for-pixel.
 */
@OptIn(ExperimentalFoundationApi::class)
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
      else -> "#BFC3C6"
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
  val slashRed = RetroSlashRed

  // Helper to paint crisp outside CSS-style outline (`outline: 3px solid #f5a623; outline-offset: gap`)
  fun Modifier.retroAmberOutline(
    active: Boolean,
    cornerRadius: Dp,
    gap: Dp,
    strokeWidth: Dp = 3.dp,
  ): Modifier =
    if (!active) this
    else this.drawBehind {
      val sw = strokeWidth.toPx()
      val g = gap.toPx()
      if (g > 0f) {
        val gapCr = (cornerRadius.toPx() + g).coerceAtLeast(0f)
        drawRoundRect(
          color = Color(0xFFF6F5F1),
          topLeft = Offset(-g, -g),
          size = androidx.compose.ui.geometry.Size(size.width + g * 2f, size.height + g * 2f),
          cornerRadius = CornerRadius(gapCr, gapCr),
        )
      }
      val inset = g + sw / 2f
      val cr = (cornerRadius.toPx() + inset).coerceAtLeast(0f)
      drawRoundRect(
        color = RetroFocusAmber,
        topLeft = Offset(-inset, -inset),
        size = androidx.compose.ui.geometry.Size(size.width + inset * 2f, size.height + inset * 2f),
        cornerRadius = CornerRadius(cr, cr),
        style = Stroke(width = sw),
      )
    }

  val darkBorder = Color(0xFF1F1D1B)

  Column(
    modifier =
      modifier
        .softRaisedCard(cornerRadius = 18.dp, shadowOffsetY = 8.dp)
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag("neo_fill_stroke_widget"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Top: overlapping sharp Fill & Stroke squares + curved 90° double-headed swap arrow
    Box(modifier = Modifier.width(68.dp).height(58.dp)) {
      // Stroke square bottom-right — comes to front when active
      Box(
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .padding(end = 1.dp, bottom = 1.dp)
            .size(37.dp)
            .zIndex(if (activeTargetStroke) 2f else 0f)
            .retroAmberOutline(active = activeTargetStroke, cornerRadius = 0.dp, gap = 1.dp, strokeWidth = 2.5.dp)
            .combinedClickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
              onClick = { onSelectTargetStroke(true) },
              onDoubleClick = {
                onSelectTargetStroke(true)
                onOpenSolidColor(true)
              },
            )
            .semantics { contentDescription = "Stroke color" }
            .testTag("quick_stroke_swatch"),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val outerBorder = 1.8.dp.toPx()
          // Cream-white background
          drawRect(color = Color(0xFFF6F5F1), size = size)
          if (isNoStroke) {
            // Diagonal red slash matching reference image
            drawLine(
              color = slashRed,
              start = Offset(outerBorder * 0.5f, h - outerBorder * 0.5f),
              end = Offset(w - outerBorder * 0.5f, outerBorder * 0.5f),
              strokeWidth = 2.8.dp.toPx(),
            )
            drawRect(
              color = darkBorder,
              topLeft = Offset(outerBorder / 2f, outerBorder / 2f),
              size = androidx.compose.ui.geometry.Size(w - outerBorder, h - outerBorder),
              style = Stroke(width = outerBorder),
            )
          } else {
            val borderColor = parseHexColor(strokeHex)
            val borderWidth = 6.dp.toPx()
            drawRect(
              color = borderColor,
              topLeft = Offset(borderWidth / 2f, borderWidth / 2f),
              size = androidx.compose.ui.geometry.Size(w - borderWidth, h - borderWidth),
              style = Stroke(width = borderWidth),
            )
            drawRect(
              color = darkBorder,
              topLeft = Offset(outerBorder / 2f, outerBorder / 2f),
              size = androidx.compose.ui.geometry.Size(w - outerBorder, h - outerBorder),
              style = Stroke(width = outerBorder),
            )
          }
        }
      }

      // Fill square top-left — comes to front when active
      Box(
        modifier =
          Modifier.align(Alignment.TopStart)
            .padding(start = 1.dp, top = 2.dp)
            .size(38.dp)
            .zIndex(if (!activeTargetStroke) 2f else 0f)
            .retroAmberOutline(active = !activeTargetStroke, cornerRadius = 0.dp, gap = 1.dp, strokeWidth = 2.5.dp)
            .let { base ->
              when {
                hasGradient -> base.background(Brush.linearGradient(fillGradientHexes.map { parseHexColor(it) }))
                isNoFill -> base.background(Color(0xFFF6F5F1))
                else -> base.background(parseHexColor(fillHex))
              }
            }
            .border(width = 1.8.dp, color = darkBorder)
            .combinedClickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
              onClick = { onSelectTargetStroke(false) },
              onDoubleClick = {
                onSelectTargetStroke(false)
                onOpenSolidColor(false)
              },
            )
            .semantics { contentDescription = "Fill color" }
            .testTag("quick_fill_swatch"),
      ) {
        if (isNoFill) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
              color = slashRed,
              start = Offset(2.dp.toPx(), size.height - 2.dp.toPx()),
              end = Offset(size.width - 2.dp.toPx(), 2.dp.toPx()),
              strokeWidth = 2.8.dp.toPx(),
            )
          }
        }
      }

      // Curved double-headed swap arrow top-right matching reference image
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(top = 0.dp, end = 0.dp)
            .size(22.dp)
            .zIndex(3f)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
              onClick = onSwapFillStroke,
            )
            .semantics { contentDescription = "Swap fill and stroke" }
            .testTag("quick_swap_fill_stroke"),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(16.dp)) {
          val sx = size.width / 16f
          val sy = size.height / 16f
          val sw = 1.55f * sx
          val ink = darkBorder
          // 90° curved elbow arc from top-left to bottom-right
          val arcPath = Path().apply {
            moveTo(4.8f * sx, 4.2f * sy)
            quadraticTo(11.8f * sx, 4.2f * sy, 11.8f * sx, 11.2f * sy)
          }
          drawPath(arcPath, ink, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
          // Left filled arrowhead
          val leftHead = Path().apply {
            moveTo(1.8f * sx, 4.2f * sy)
            lineTo(5.8f * sx, 1.4f * sy)
            lineTo(5.8f * sx, 7.0f * sy)
            close()
          }
          drawPath(leftHead, ink)
          // Bottom filled arrowhead
          val downHead = Path().apply {
            moveTo(11.8f * sx, 14.2f * sy)
            lineTo(9.0f * sx, 10.2f * sy)
            lineTo(14.6f * sx, 10.2f * sy)
            close()
          }
          drawPath(downHead, ink)
        }
      }
    }

    // Bottom horizontal row: Color | Gradient | None
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val previewColor =
        if (activeTargetStroke) {
          if (isNoStroke) Color.Black else parseHexColor(strokeHex)
        } else {
          if (isNoFill || hasGradient) Color(0xFFE91E63) else parseHexColor(fillHex)
        }
      // Solid color chip
      Box(
        modifier =
          Modifier.size(20.dp)
            .retroAmberOutline(active = targetIsSolid, cornerRadius = 1.dp, gap = 0.dp, strokeWidth = 2.dp)
            .background(previewColor)
            .border(width = 1.4.dp, color = darkBorder)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
            ) { onOpenSolidColor(activeTargetStroke) }
            .semantics { contentDescription = "Pick color" }
            .testTag("quick_mode_color"),
      )

      // Gradient chip
      val chipGradientColors =
        if (fillGradientHexes.size >= 2) fillGradientHexes.map { parseHexColor(it) }
        else listOf(Color(0xFFF68A55), Color(0xFFD92626))
      Box(
        modifier =
          Modifier.size(20.dp)
            .retroAmberOutline(active = targetIsGradient, cornerRadius = 1.dp, gap = 0.dp, strokeWidth = 2.dp)
            .background(Brush.horizontalGradient(chipGradientColors))
            .border(width = 1.4.dp, color = darkBorder)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
              onClick = onOpenGradient,
            )
            .semantics { contentDescription = "Gradient" }
            .testTag("quick_mode_gradient"),
      )

      // None chip (ivory bg with diagonal red slash)
      Box(
        modifier =
          Modifier.size(20.dp)
            .retroAmberOutline(active = targetIsNone, cornerRadius = 1.dp, gap = 0.dp, strokeWidth = 2.dp)
            .background(Color(0xFFF6F5F1))
            .border(width = 1.4.dp, color = darkBorder)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
            ) { onClearActiveTarget(activeTargetStroke) }
            .semantics { contentDescription = "None" }
            .testTag("quick_mode_none"),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawLine(
            color = slashRed,
            start = Offset(1.dp.toPx(), size.height - 1.dp.toPx()),
            end = Offset(size.width - 1.dp.toPx(), 1.dp.toPx()),
            strokeWidth = 2.2.dp.toPx(),
          )
        }
      }
    }
  }
}

/**
 * Compact floating bottom-right Selection + Direct Selection capsule pill
 * matching reference screenshot (image_8dce72ad.png).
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
  val pillShape = RoundedCornerShape(percent = 50)

  Row(
    modifier =
      modifier
        .softDiffusedShadow(
          offsetY = 5.dp,
          blurRadius = 12.dp,
          cornerRadius = 28.dp,
          color = Color(0xFF3C3426),
          peakAlpha = 0.16f,
          layers = 12,
        )
        .background(
          Brush.verticalGradient(listOf(Color(0xFFFAF9F5), Color(0xFFECEBE6))),
          pillShape,
        )
        .border(width = 1.dp, color = Color(0xF2FFFFFF), shape = pillShape)
        .padding(horizontal = 7.dp, vertical = 6.dp)
        .testTag("neo_selection_tools_pill"),
    horizontalArrangement = Arrangement.spacedBy(7.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RetroToolToggleKeycap(
      isActive = isSelectActive,
      onClick = onSelectSelectionTool,
      contentDescription = "Selection tool",
      testTag = "quick_selection_tool_button",
    ) {
      Canvas(modifier = Modifier.size(18.dp)) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val arrow = Path().apply {
          moveTo(6.5f * sx, 4.5f * sy)
          lineTo(19.0f * sx, 11.8f * sy)
          lineTo(12.6f * sx, 13.0f * sy)
          lineTo(11.0f * sx, 19.6f * sy)
          close()
        }
        drawPath(arrow, Color(0xFF0A0A0A), style = Fill)
      }
    }

    RetroToolToggleKeycap(
      isActive = isDirectActive,
      onClick = onSelectDirectTool,
      contentDescription = "Direct selection tool",
      testTag = "quick_direct_selection_tool_button",
    ) {
      Canvas(modifier = Modifier.size(18.dp)) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val arrow = Path().apply {
          moveTo(6.5f * sx, 4.5f * sy)
          lineTo(19.0f * sx, 11.8f * sy)
          lineTo(12.6f * sx, 13.0f * sy)
          lineTo(11.0f * sx, 19.6f * sy)
          close()
        }
        drawPath(
          arrow,
          Color(0xFF0A0A0A),
          style = Stroke(width = 2.1f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }
    }
  }
}

@Composable
private fun RetroToolToggleKeycap(
  isActive: Boolean,
  onClick: () -> Unit,
  contentDescription: String,
  testTag: String,
  iconContent: @Composable () -> Unit,
) {
  val keyRadius = 12.dp
  val keyShape = RoundedCornerShape(keyRadius)
  Box(
    modifier =
      Modifier.size(40.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onClick,
        )
        .semantics { this.contentDescription = contentDescription }
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    if (isActive) {
      // Recessed tactile golden-amber cushion with soft top/side inner shadows
      Box(
        modifier =
          Modifier.fillMaxSize()
            .clip(keyShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFAD87C), Color(0xFFF5BB3F))))
            .drawBehind {
              // Top inner shadow
              drawRect(
                brush = Brush.verticalGradient(
                  colors = listOf(Color(0x479E630A), Color.Transparent),
                  startY = 0f,
                  endY = 6.dp.toPx(),
                ),
              )
              // Left inner shadow
              drawRect(
                brush = Brush.horizontalGradient(
                  colors = listOf(Color(0x339E630A), Color.Transparent),
                  startX = 0f,
                  endX = 5.dp.toPx(),
                ),
              )
              // Right inner shadow
              drawRect(
                brush = Brush.horizontalGradient(
                  colors = listOf(Color.Transparent, Color(0x339E630A)),
                  startX = size.width - 5.dp.toPx(),
                  endX = size.width,
                ),
              )
            }
            .border(width = 0.75.dp, color = Color(0x52B8780E), shape = keyShape),
        contentAlignment = Alignment.Center,
      ) {
        iconContent()
      }
    } else {
      // Raised ivory keycap with curved black 3D bottom crescent lip
      Box(
        modifier =
          Modifier.fillMaxSize()
            .drawBehind {
              val cr = keyRadius.toPx()
              val lipPx = 2.dp.toPx()
              val faceH = size.height - lipPx
              // Black bottom 3D lip peeking smoothly below bottom corners
              drawRoundRect(
                color = Color(0xFF0A0A0A),
                topLeft = Offset(0f, lipPx),
                size = androidx.compose.ui.geometry.Size(size.width, faceH),
                cornerRadius = CornerRadius(cr, cr),
              )
              // White/ivory raised keycap face
              drawRoundRect(
                brush = Brush.verticalGradient(
                  colors = listOf(Color(0xFFFDFDFB), Color(0xFFF4F3EE)),
                  startY = 0f,
                  endY = faceH,
                ),
                topLeft = Offset(0f, 0f),
                size = androidx.compose.ui.geometry.Size(size.width, faceH),
                cornerRadius = CornerRadius(cr, cr),
              )
            }
            .padding(bottom = 2.dp),
        contentAlignment = Alignment.Center,
      ) {
        iconContent()
      }
    }
  }
}
