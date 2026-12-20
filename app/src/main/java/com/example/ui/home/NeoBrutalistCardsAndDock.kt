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
import androidx.compose.ui.geometry.Offset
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
          .neoHardShadow(offsetX = 3.dp, offsetY = 3.dp, cornerRadius = 14.dp, color = NeoPurple)
          .background(NeoBlack, RoundedCornerShape(14.dp))
          .border(3.dp, NeoBlack, RoundedCornerShape(14.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.vp_logo_mark),
        contentDescription = "Vectorphic logo",
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(42.dp),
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
          .neoHardShadow(offsetY = 5.dp, cornerRadius = 14.dp, color = NeoBlack)
          .background(NeoWhite, RoundedCornerShape(14.dp))
          .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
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
          .neoHardShadow(offsetY = shadowY, cornerRadius = 14.dp, color = NeoBlack)
          .background(NeoYellow, RoundedCornerShape(14.dp))
          .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
          .clip(RoundedCornerShape(14.dp))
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
        .neoHardShadow(offsetY = 5.dp, cornerRadius = 14.dp, color = NeoBlack)
        .background(NeoPurple, RoundedCornerShape(14.dp))
        .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
        .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Custom artboard",
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      color = NeoWhite,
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
        .neoHardShadow(offsetY = shadowY, cornerRadius = 10.dp, color = NeoBlack)
        .background(NeoWhite, RoundedCornerShape(10.dp))
        .border(2.5.dp, NeoBlack, RoundedCornerShape(10.dp))
        .clip(RoundedCornerShape(10.dp))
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
    // Folder tab sticking out top-left (left: 10dp, top: -13dp, width: 62%, height: 13dp)
    Box(
      modifier =
        Modifier.fillMaxWidth(0.62f)
          .height(15.dp)
          .align(Alignment.TopStart)
          .offset(x = 10.dp, y = (-13).dp)
          .background(template.color, tabShape)
          .border(2.5.dp, NeoBlack, tabShape),
    )

    // Main card body
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 122.dp)
          .neoHardShadow(offsetY = shadowY, cornerRadius = 14.dp, color = NeoBlack)
          .background(NeoWhite, RoundedCornerShape(14.dp))
          .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
          .clip(RoundedCornerShape(14.dp))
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
 * Floating neo-brutalist dock with Home, overlapping pink "+" (wiggles once after load), Projects.
 */
@Composable
internal fun NeoFloatingDock(
  isHomeSelected: Boolean,
  prefersReducedMotion: Boolean,
  onHomeClick: () -> Unit,
  onPlusClick: () -> Unit,
  onProjectsClick: () -> Unit,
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

  Box(
    modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    // White capsule dock
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(68.dp)
          .neoHardShadow(offsetY = 5.dp, cornerRadius = 22.dp, color = NeoBlack)
          .background(NeoWhite, RoundedCornerShape(22.dp))
          .border(2.5.dp, NeoBlack, RoundedCornerShape(22.dp)),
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
      Spacer(Modifier.width(58.dp))
      NeoDockTab(
        label = "Projects",
        selected = !isHomeSelected,
        isFolder = true,
        onClick = onProjectsClick,
        modifier = Modifier.testTag("home_nav_projects"),
      )
    }

    // Center overlapping pink "+" button with single post-load wiggle
    val pressShiftY = if (plusPressed) 4.dp else 0.dp
    val shadowY = if (plusPressed) 1.dp else 5.dp
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset { IntOffset(0, (-17.dp + pressShiftY).roundToPx()) }
          .graphicsLayer { rotationZ = wiggleRotation.value }
          .size(58.dp)
          .neoHardShadow(offsetY = shadowY, isCircle = true, color = NeoBlack)
          .background(NeoPink, CircleShape)
          .border(2.5.dp, NeoBlack, CircleShape)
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
      Canvas(modifier = Modifier.size(26.dp)) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        drawLine(
          color = NeoBlack,
          start = Offset(12f * sx, 5f * sy),
          end = Offset(12f * sx, 19f * sy),
          strokeWidth = 3.4f * sx,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = NeoBlack,
          start = Offset(5f * sx, 12f * sy),
          end = Offset(19f * sx, 12f * sy),
          strokeWidth = 3.4f * sx,
          cap = StrokeCap.Round,
        )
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
  val textColor = if (selected) NeoBlack else NeoInactiveTab
  Column(
    modifier =
      modifier
        .width(80.dp)
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Tab, onClick = onClick)
        .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Canvas(modifier = Modifier.size(22.dp)) {
      val sx = size.width / 24f
      val sy = size.height / 24f
      if (!isFolder) {
        val home = Path().apply {
          moveTo(12f * sx, 3f * sy)
          lineTo(3f * sx, 11f * sy)
          lineTo(5f * sx, 11f * sy)
          lineTo(5f * sx, 20f * sy)
          lineTo(10f * sx, 20f * sy)
          lineTo(10f * sx, 14f * sy)
          lineTo(14f * sx, 14f * sy)
          lineTo(14f * sx, 20f * sy)
          lineTo(19f * sx, 20f * sy)
          lineTo(19f * sx, 11f * sy)
          lineTo(21f * sx, 11f * sy)
          close()
        }
        drawPath(home, color = NeoBlack, style = Fill)
      } else {
        val folder = Path().apply {
          moveTo(3f * sx, 6f * sy)
          lineTo(10f * sx, 6f * sy)
          lineTo(12f * sx, 8f * sy)
          lineTo(21f * sx, 8f * sy)
          lineTo(21f * sx, 19f * sy)
          lineTo(3f * sx, 19f * sy)
          close()
        }
        drawPath(
          folder,
          color = NeoBlack,
          style = Stroke(width = 2.4f * sx, join = StrokeJoin.Round),
        )
      }
    }
    Spacer(Modifier.height(2.dp))
    Text(
      text = label,
      fontFamily = NeoSpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = textColor,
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
        .neoHardShadow(offsetY = 5.dp, cornerRadius = 14.dp, color = NeoBlack)
        .background(NeoWhite, RoundedCornerShape(14.dp))
        .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .padding(8.dp)
        .testTag("project_card_${design.id}"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(4f / 3f)
          .clip(RoundedCornerShape(10.dp))
          .background(NeoCreamStripe)
          .border(2.dp, NeoBlack, RoundedCornerShape(10.dp)),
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
            text = { Text("Delete", fontFamily = NeoSpaceGrotesk, fontWeight = FontWeight.Bold, color = NeoPink) },
            onClick = {
              showMenu = false
              onDelete()
            },
            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = NeoPink) },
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
