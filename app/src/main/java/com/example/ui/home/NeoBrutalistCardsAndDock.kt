package com.example.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DesignDocument
import com.example.ui.components.ArtboardPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun NeoHeader(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(52.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFFFBF9EC), RoundedCornerShape(14.dp))
          .border(1.dp, Color(0xFFE6E2D3), RoundedCornerShape(14.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.vp_logo_mark),
        contentDescription = "Vectorphic logo",
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize(),
      )
    }
    Text(
      text = "Vectorphic",
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 28.sp,
      letterSpacing = (-0.84).sp,
      color = NeoBlack,
    )
  }
}

@Composable
internal fun NeoSearchAndAddBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onNewClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sqInteraction = remember { MutableInteractionSource() }
  val sqPressed by sqInteraction.collectIsPressedAsState()

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // White search input field with 2.5dp border and 5dp bottom hard shadow
    Row(
      modifier =
        Modifier.weight(1f)
          .height(50.dp)
          .background(NeoCreamStripe, RoundedCornerShape(16.dp))
          .border(1.dp, Color(0xFFDAD6CC), RoundedCornerShape(16.dp))
          .padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Canvas(modifier = Modifier.size(20.dp)) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        drawCircle(
          color = NeoBlack,
          radius = 6.5f * sx,
          center = Offset(10.5f * sx, 10.5f * sy),
          style = Stroke(width = 2.6f * sx, cap = StrokeCap.Round),
        )
        drawLine(
          color = NeoBlack,
          start = Offset(16f * sx, 16f * sy),
          end = Offset(21f * sx, 21f * sy),
          strokeWidth = 2.6f * sx,
          cap = StrokeCap.Round,
        )
      }
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (query.isEmpty()) {
          Text(
            text = "Search templates, tools, projects",
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = NeoMutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = TextStyle(
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = NeoBlack,
          ),
          cursorBrush = SolidColor(NeoBlack),
          modifier = Modifier.fillMaxWidth().testTag("home_search_input"),
        )
      }
    }

    // Yellow square "+" button with press-down hard shadow animation
    val pressShiftY = if (sqPressed) 4.dp else 0.dp
    val shadowY = if (sqPressed) 1.dp else 5.dp
    Box(
      modifier =
        Modifier.size(50.dp)
          .offset(y = pressShiftY)
          .neoHardShadow(offsetY = shadowY, cornerRadius = 16.dp, color = NeoYellow)
          .background(NeoYellow, RoundedCornerShape(16.dp))
          .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(16.dp))
          .clip(RoundedCornerShape(16.dp))
          .clickable(
            interactionSource = sqInteraction,
            indication = null,
            role = Role.Button,
            onClick = onNewClick,
          )
          .semantics { contentDescription = "New design" }
          .testTag("home_square_add_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "+",
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 30.sp,
        color = NeoBlack,
      )
    }
  }
}

@Composable
internal fun NeoCustomArtboardBanner(
  onNewClick: () -> Unit,
  onImportClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier.fillMaxWidth()
        .neoHardShadow(offsetY = 5.dp, cornerRadius = 18.dp, color = NeoYellow)
        .background(NeoYellow, RoundedCornerShape(18.dp))
        .border(1.dp, Color(0x45FFFFFF), RoundedCornerShape(18.dp))
        .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Custom artboard",
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      color = NeoBlack,
      modifier = Modifier.weight(1f),
    )
    NeoMiniButton(
      label = "New",
      onClick = onNewClick,
      modifier = Modifier.testTag("home_custom_new_button"),
    )
    NeoMiniButton(
      label = "Import",
      onClick = onImportClick,
      modifier = Modifier.testTag("home_custom_import_button"),
    )
  }
}

@Composable
private fun NeoMiniButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val shiftY = if (pressed) 3.dp else 0.dp
  val shadowY = if (pressed) 0.dp else 3.dp

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .offset(y = shiftY)
        .neoHardShadow(offsetY = shadowY, cornerRadius = 12.dp, color = NeoBlack)
        .background(Color(0xFFFAF9F6), RoundedCornerShape(12.dp))
        .border(1.dp, Color(0xD9FFFFFF), RoundedCornerShape(12.dp))
        .clip(RoundedCornerShape(12.dp))
        .clickable(
          interactionSource = interaction,
          indication = null,
          role = Role.Button,
          onClick = onClick,
        )
        .padding(horizontal = 11.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = NeoBlack,
    )
  }
}

/**
 * Folder-tab template card matching HTML .card + .card::before with 40ms staggered fade+rise.
 */
@Composable
internal fun NeoFolderTemplateCard(
  template: PlatformTemplate,
  prefersReducedMotion: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()

  val alphaAnim = remember { Animatable(if (prefersReducedMotion) 1f else 0f) }
  val risePxAnim = remember { Animatable(if (prefersReducedMotion) 0f else 28f) }

  LaunchedEffect(prefersReducedMotion, template.globalIndex) {
    if (prefersReducedMotion) {
      alphaAnim.snapTo(1f)
      risePxAnim.snapTo(0f)
    } else {
      val delayMs = (template.globalIndex * 40).coerceAtMost(720)
      delay(delayMs.toLong())
      launch {
        alphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing))
      }
      launch {
        risePxAnim.animateTo(0f, animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing))
      }
    }
  }

  val pressShiftY = if (pressed) 4.dp else 0.dp
  val shadowY = if (pressed) 1.dp else 5.dp
  val tabShape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          alpha = alphaAnim.value
          translationY = risePxAnim.value
        }
        .padding(top = 13.dp)
        .offset(y = pressShiftY),
  ) {
    // Folder tab sticking out top-left
    Box(
      modifier =
        Modifier.fillMaxWidth(0.62f)
          .height(15.dp)
          .align(Alignment.TopStart)
          .offset(x = 10.dp, y = (-12).dp)
          .background(template.color, tabShape),
    )

    // Main card body
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 122.dp)
          .neoHardShadow(offsetY = shadowY, cornerRadius = 18.dp, color = NeoBlack)
          .background(NeoWhite, RoundedCornerShape(18.dp))
          .border(1.dp, Color(0xD9FFFFFF), RoundedCornerShape(18.dp))
          .clip(RoundedCornerShape(18.dp))
          .clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = onClick,
          )
          .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp)
          .testTag("template_card_${template.displayTitle.lowercase().replace(' ', '_').replace('/', '_')}"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        NeoPlatformTile(kind = template.icon, tileColor = template.color)
        Text(
          text = template.ratio,
          fontFamily = NeoSpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = NeoRatioText,
        )
      }
      Spacer(Modifier.height(12.dp))
      Text(
        text = template.displayTitle,
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 16.5.sp,
        color = NeoBlack,
      )
      Spacer(Modifier.height(3.dp))
      Text(
        text = "${template.sizeLabel} px",
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = NeoMutedText,
      )
    }
  }
}

/**
 * Soft neumorphic bottom dock with Home, overlapping amber "+" inside a cream ring, and Projects.
 */
@Composable
internal fun NeoFloatingDock(
  isHomeSelected: Boolean,
  prefersReducedMotion: Boolean,
  onHomeClick: () -> Unit,
  onPlusClick: () -> Unit,
  onProjectsClick: () -> Unit,
  applyNavigationBarsPadding: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val plusInteraction = remember { MutableInteractionSource() }
  val plusPressed by plusInteraction.collectIsPressedAsState()
  val wiggleRotation = remember { Animatable(0f) }

  LaunchedEffect(prefersReducedMotion) {
    if (!prefersReducedMotion) {
      delay(480L)
      wiggleRotation.animateTo(
        targetValue = 0f,
        animationSpec = keyframes {
          durationMillis = 620
          0f at 0
          -14f at 90
          14f at 210
          -9f at 340
          7f at 460
          0f at 620
        },
      )
    }
  }

  val dockTopRadius = 28.dp
  val barShape = RoundedCornerShape(topStart = dockTopRadius, topEnd = dockTopRadius)
  val dockSurface = Color(0xFFF6F4EF)
  val amberTop = Color(0xFFF4B642)
  val amberBottom = Color(0xFFECA329)

  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.BottomCenter,
  ) {
    // Soft warm-cream flush dock with subtle upward shadow & crisp white top highlight (no dark border)
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .padding(top = 24.dp)
          .shadow(
            elevation = 10.dp,
            shape = barShape,
            ambientColor = Color(0x423A342B),
            spotColor = Color(0x4A3A342B),
          )
          .background(dockSurface, barShape)
          .drawBehind {
            val r = dockTopRadius.toPx()
            val strokePx = 1.5.dp.toPx()
            val half = strokePx / 2f
            val highlightPath = Path().apply {
              moveTo(half, size.height)
              lineTo(half, r)
              arcTo(
                rect = androidx.compose.ui.geometry.Rect(half, half, r * 2f - half, r * 2f - half),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
              )
              lineTo(size.width - r, half)
              arcTo(
                rect = androidx.compose.ui.geometry.Rect(
                  size.width - r * 2f + half,
                  half,
                  size.width - half,
                  r * 2f - half,
                ),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
              )
              lineTo(size.width - half, size.height)
            }
            drawPath(
              path = highlightPath,
              color = Color.White.copy(alpha = 0.92f),
              style = Stroke(width = strokePx),
            )
          }
          .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
      ) {
        NeoDockTab(
          label = "Home",
          selected = isHomeSelected,
          isFolder = false,
          onClick = onHomeClick,
          modifier = Modifier.testTag("home_nav_home"),
        )
        Spacer(Modifier.width(72.dp))
        NeoDockTab(
          label = "Projects",
          selected = !isHomeSelected,
          isFolder = true,
          onClick = onProjectsClick,
          modifier = Modifier.testTag("home_nav_projects"),
        )
      }
    }

    // Center overlapping golden-amber "+" circle framed by a thick cream halo ring with soft shadow
    val pressShiftY = if (plusPressed) 2.dp else 0.dp
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset { IntOffset(0, pressShiftY.roundToPx()) }
          .graphicsLayer { rotationZ = wiggleRotation.value }
          .size(68.dp)
          .shadow(
            elevation = 8.dp,
            shape = CircleShape,
            ambientColor = Color(0x523A342B),
            spotColor = Color(0x603A342B),
          )
          .background(dockSurface, CircleShape)
          .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
          .clip(CircleShape)
          .clickable(
            interactionSource = plusInteraction,
            indication = null,
            role = Role.Button,
            onClick = onPlusClick,
          )
          .semantics { contentDescription = "New project" }
          .testTag("home_fab_new"),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.size(56.dp)
            .clip(CircleShape)
            .background(
              brush = Brush.verticalGradient(colors = listOf(amberTop, amberBottom)),
              shape = CircleShape,
            )
            .drawBehind {
              // Subtle top inner crescent highlight matching the reference button
              val inset = 1.dp.toPx()
              drawArc(
                brush = Brush.verticalGradient(
                  colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                  startY = 0f,
                  endY = size.height * 0.45f,
                ),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
              )
            },
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.size(22.dp)) {
          val sx = size.width / 24f
          val sy = size.height / 24f
          val strokePx = 3.6f * sx
          drawLine(
            color = Color(0xFF141210),
            start = Offset(12f * sx, 4f * sy),
            end = Offset(12f * sx, 20f * sy),
            strokeWidth = strokePx,
            cap = StrokeCap.Butt,
          )
          drawLine(
            color = Color(0xFF141210),
            start = Offset(4f * sx, 12f * sy),
            end = Offset(20f * sx, 12f * sy),
            strokeWidth = strokePx,
            cap = StrokeCap.Butt,
          )
        }
      }
    }
  }
}

@Composable
private fun NeoDockTab(
  label: String,
  selected: Boolean,
  isFolder: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val contentColor = if (selected) Color(0xFF141210) else Color(0xFF6B6760)
  Column(
    modifier =
      modifier
        .width(84.dp)
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Tab, onClick = onClick)
        .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Canvas(modifier = Modifier.size(24.dp)) {
      val sx = size.width / 24f
      val sy = size.height / 24f
      if (!isFolder) {
        val home = Path().apply {
          moveTo(12f * sx, 3f * sy)
          lineTo(3.5f * sx, 10.5f * sy)
          lineTo(5f * sx, 10.5f * sy)
          lineTo(5f * sx, 20f * sy)
          lineTo(9.8f * sx, 20f * sy)
          lineTo(9.8f * sx, 14f * sy)
          lineTo(14.2f * sx, 14f * sy)
          lineTo(14.2f * sx, 20f * sy)
          lineTo(19f * sx, 20f * sy)
          lineTo(19f * sx, 10.5f * sy)
          lineTo(20.5f * sx, 10.5f * sy)
          close()
        }
        drawPath(
          home,
          color = contentColor,
          style = if (selected) Fill else Stroke(width = 2.1f * sx, join = StrokeJoin.Round),
        )
      } else {
        val folder = Path().apply {
          moveTo(3f * sx, 6.5f * sy)
          lineTo(9.5f * sx, 6.5f * sy)
          lineTo(11.8f * sx, 9f * sy)
          lineTo(21f * sx, 9f * sy)
          lineTo(21f * sx, 19f * sy)
          lineTo(3f * sx, 19f * sy)
          close()
        }
        drawPath(
          folder,
          color = contentColor,
          style = if (selected) {
            Fill
          } else {
            Stroke(width = 2.3f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
          },
        )
      }
    }
    Spacer(Modifier.height(2.dp))
    Text(
      text = label,
      fontFamily = NeoSpaceGrotesk,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      fontSize = 12.sp,
      color = contentColor,
      maxLines = 1,
    )
  }
}

/**
 * Saved project card styled in the matching neo-brutalist language for the Projects tab.
 */
@Composable
internal fun NeoSavedProjectCard(
  design: DesignDocument,
  subtitle: String,
  onClick: () -> Unit,
  onRename: () -> Unit,
  onDuplicate: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMenu by remember { mutableStateOf(false) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .neoHardShadow(offsetY = 5.dp, cornerRadius = 18.dp, color = NeoBlack)
        .background(NeoWhite, RoundedCornerShape(18.dp))
        .border(1.dp, Color(0xD9FFFFFF), RoundedCornerShape(18.dp))
        .clip(RoundedCornerShape(18.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .padding(8.dp)
        .testTag("project_card_${design.id}"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(4f / 3f)
          .clip(RoundedCornerShape(12.dp))
          .background(NeoCreamStripe)
          .border(1.dp, Color(0xFFE0DDD4), RoundedCornerShape(12.dp)),
      contentAlignment = Alignment.Center,
    ) {
      ArtboardPreview(
        page = design.activePage,
        artboardWidthPx = design.widthPx,
        artboardHeightPx = design.heightPx,
        modifier = Modifier.fillMaxSize().padding(6.dp),
      )

      Box(modifier = Modifier.align(Alignment.TopEnd)) {
        IconButton(
          onClick = { showMenu = true },
          modifier = Modifier.testTag("project_menu_${design.id}"),
        ) {
          Box(
            modifier =
              Modifier.size(28.dp)
                .clip(CircleShape)
                .background(NeoWhite)
                .border(2.dp, NeoBlack, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = "Project options for ${design.title}",
              tint = NeoBlack,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        DropdownMenu(
          expanded = showMenu,
          onDismissRequest = { showMenu = false },
          containerColor = NeoWhite,
        ) {
          DropdownMenuItem(
            text = { Text("Rename", fontFamily = NeoSpaceGrotesk, fontWeight = FontWeight.Bold, color = NeoBlack) },
            onClick = {
              showMenu = false
              onRename()
            },
            leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null, tint = NeoBlack) },
          )
          DropdownMenuItem(
            text = { Text("Duplicate", fontFamily = NeoSpaceGrotesk, fontWeight = FontWeight.Bold, color = NeoBlack) },
            onClick = {
              showMenu = false
              onDuplicate()
            },
            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, tint = NeoBlack) },
          )
          DropdownMenuItem(
            text = { Text("Delete", fontFamily = NeoSpaceGrotesk, fontWeight = FontWeight.Bold, color = Color(0xFFB81918)) },
            onClick = {
              showMenu = false
              onDelete()
            },
            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = Color(0xFFB81918)) },
          )
        }
      }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp)) {
      Text(
        text = design.title,
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = NeoBlack,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        color = NeoMutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
