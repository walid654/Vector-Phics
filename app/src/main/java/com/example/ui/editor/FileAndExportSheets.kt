package com.example.ui.editor

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Comment
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.export.ExportResult
import com.example.model.CanvasElement
import com.example.model.DesignDocument
import com.example.model.ElementAnimation
import com.example.model.ExportFormat
import com.example.model.ExportQualityOption
import com.example.model.ShapeElement
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoTint
import com.example.ui.theme.LocalStudioPalette
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioViolet
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainerLight
import com.example.ui.theme.TealOnContainerLight
import com.example.ui.theme.TealPrimary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileMenuBottomSheet(
  design: DesignDocument,
  uiState: EditorUiState,
  onDismiss: () -> Unit,
  onRenameClick: () -> Unit,
  onCreateNewDesign: () -> Unit,
  onAddArtboardPage: () -> Unit = {},
  onUploadFiles: () -> Unit,
  onMakeCopy: () -> Unit,
  onOpenResize: () -> Unit,
  onToggleGrid: () -> Unit,
  onToggleSnap: () -> Unit,
  onSaveNow: () -> Unit,
  onToggleOffline: () -> Unit,
  onToggleStar: () -> Unit,
  onMoveToFolder: (String) -> Unit,
  onOpenDownload: () -> Unit,
  onOpenShare: () -> Unit,
  onOpenVersionHistory: () -> Unit,
  onMoveToTrash: () -> Unit,
  onToggleHighContrastGuides: () -> Unit,
  onViewAllComments: () -> Unit,
  onOpenFindAndReplace: () -> Unit,
  onOpenAnalytics: () -> Unit,
  onOpenHelp: () -> Unit,
) {
  val palette = LocalStudioPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var expandedSection by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.drawerBg,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(bottom = 16.dp),
    ) {
      // Header matching Image 7: "Untitled design - <Preset>" + Pencil icon
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.clickable {
            onDismiss()
            onRenameClick()
          },
        ) {
          Text(
            text = "${design.title} - ${design.presetName}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Icon(
            Icons.Rounded.Edit,
            contentDescription = "Rename design",
            modifier = Modifier.size(18.dp),
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            Icons.Rounded.FolderOpen,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "${design.folderName} • ${design.presetName} • ${design.widthPx}px × ${design.heightPx}px",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
        item {
          FileRowItem(Icons.Rounded.AddBox, "Create custom artboard") {
            onDismiss()
            onCreateNewDesign()
          }
          FileRowItem(Icons.Rounded.CloudUpload, "Upload files") {
            onDismiss()
            onUploadFiles()
          }
          FileRowItem(Icons.Rounded.ContentCopy, "Make a copy") {
            onDismiss()
            onMakeCopy()
          }
          // Resize is 100% free (no crown!)
          FileRowItem(Icons.Rounded.AspectRatio, "Resize artboard") {
            onDismiss()
            onOpenResize()
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // Rulers and guides >
        item {
          FileRowItem(
            icon = Icons.Rounded.Straighten,
            title = "Rulers and guides",
            trailingChevron = true,
            onClick = { expandedSection = if (expandedSection == "rulers") null else "rulers" },
          )
          AnimatedVisibility(visible = expandedSection == "rulers") {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Show rulers & grid", style = MaterialTheme.typography.bodyMedium)
                Switch(
                  checked = uiState.showGrid,
                  onCheckedChange = { onToggleGrid() },
                  colors = SwitchDefaults.colors(checkedTrackColor = TealPrimary, checkedThumbColor = Color.White),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Smart snap guides", style = MaterialTheme.typography.bodyMedium)
                Switch(
                  checked = uiState.snapToGuides,
                  onCheckedChange = { onToggleSnap() },
                  colors = SwitchDefaults.colors(checkedTrackColor = TealPrimary, checkedThumbColor = Color.White),
                )
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        item {
          FileRowItem(
            icon = Icons.Rounded.CloudDone,
            title = "Save",
            trailingText = uiState.saveStatusLabel,
            onClick = onSaveNow,
          )
          FileRowItem(
            icon = Icons.Rounded.CloudDownload,
            title = "Make available offline",
            trailingText = if (design.isAvailableOffline) "Enabled" else null,
            onClick = onToggleOffline,
          )
          FileRowItem(
            icon = if (design.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            title = if (design.isStarred) "Starred" else "Star",
            iconTint = if (design.isStarred) TealAccent else MaterialTheme.colorScheme.onSurface,
            onClick = onToggleStar,
          )
          FileRowItem(
            icon = Icons.Rounded.DriveFileMove,
            title = "Move",
            trailingText = design.folderName,
            onClick = { expandedSection = if (expandedSection == "move") null else "move" },
          )
          AnimatedVisibility(visible = expandedSection == "move") {
            LazyRow(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(listOf("Your projects", "Social Posts", "Brand Kit", "Client Work")) { folder ->
                AssistChip(
                  onClick = {
                    onMoveToFolder(folder)
                    expandedSection = null
                  },
                  label = { Text(folder) },
                )
              }
            }
          }
          FileRowItem(Icons.Rounded.Download, "Download") {
            onDismiss()
            onOpenDownload()
          }
          FileRowItem(Icons.Rounded.PersonAdd, "Share") {
            onDismiss()
            onOpenShare()
          }
          FileRowItem(
            icon = Icons.Rounded.History,
            title = "Version history",
            trailingText = "${uiState.versionCount} edits",
            onClick = {
              onDismiss()
              onOpenVersionHistory()
            },
          )
          FileRowItem(
            icon = Icons.Rounded.DeleteOutline,
            title = "Move to Trash",
            iconTint = MaterialTheme.colorScheme.error,
            onClick = {
              onDismiss()
              onMoveToTrash()
            },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        // Accessibility, Comments, Find & replace, Analytics, Help (Dark mode removed)
        item {
          FileRowItem(
            icon = Icons.Rounded.AccessibilityNew,
            title = "Accessibility",
            trailingChevron = true,
            onClick = { expandedSection = if (expandedSection == "a11y") null else "a11y" },
          )
          AnimatedVisibility(visible = expandedSection == "a11y") {
            val altCount = design.activePage.elements.count { it.altText.isNotBlank() }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("High-contrast guides", style = MaterialTheme.typography.bodyMedium)
                Switch(
                  checked = uiState.highContrastGuides,
                  onCheckedChange = { onToggleHighContrastGuides() },
                  colors = SwitchDefaults.colors(checkedTrackColor = TealPrimary, checkedThumbColor = Color.White),
                )
              }
              Text(
                text = "$altCount of ${design.elementCount} layers have alt text",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          val commentCount = design.activePage.elements.count { it.comment.isNotBlank() }
          FileRowItem(
            icon = Icons.Rounded.Comment,
            title = "View all comments",
            trailingText = if (commentCount > 0) "$commentCount" else null,
            onClick = {
              onDismiss()
              onViewAllComments()
            },
          )
          FileRowItem(Icons.Rounded.FindReplace, "Find and replace text") {
            onDismiss()
            onOpenFindAndReplace()
          }
          // Analytics is 100% free (no crown!)
          FileRowItem(Icons.Rounded.Analytics, "Analytics") {
            onDismiss()
            onOpenAnalytics()
          }
          FileRowItem(
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            title = "Help",
            trailingChevron = true,
            onClick = {
              onDismiss()
              onOpenHelp()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun FileRowItem(
  icon: ImageVector,
  title: String,
  trailingText: String? = null,
  trailingChevron: Boolean = false,
  iconTint: Color = MaterialTheme.colorScheme.onSurface,
  onClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    if (!trailingText.isNullOrBlank()) {
      Text(
        text = trailingText,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (trailingChevron) {
      Icon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareDesignBottomSheet(
  design: DesignDocument,
  onDismiss: () -> Unit,
  onAddCollaborator: (String) -> Unit,
  onChangeAccessLevel: (String) -> Unit,
  onCopyLink: (String) -> Unit,
  onOpenDownloadOptions: () -> Unit,
  onQuickSharePng: (String) -> Unit,
  onNotify: (String) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var personInput by remember { mutableStateOf("") }
  var accessMenuOpen by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.drawerBg,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Share design",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        IconButton(onClick = { onNotify("Link sharing settings are active") }) {
          Icon(Icons.Rounded.Settings, contentDescription = "Share settings")
        }
      }

      Text("People with access", style = MaterialTheme.typography.labelLarge)
      OutlinedTextField(
        value = personInput,
        onValueChange = { personInput = it },
        placeholder = { Text("Add people by name or email") },
        singleLine = true,
        trailingIcon = {
          IconButton(
            onClick = {
              if (personInput.isNotBlank()) {
                onAddCollaborator(personInput)
                personInput = ""
              }
            }
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add collaborator")
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          Surface(shape = CircleShape, color = TealContainerLight) {
            Text(
              text = "You (Owner)",
              style = MaterialTheme.typography.labelMedium,
              color = TealOnContainerLight,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
        items(design.collaborators) { person ->
          Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(
              text = person,
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
      }

      Text("Access level", style = MaterialTheme.typography.labelLarge)
      Box {
        Surface(
          onClick = { accessMenuOpen = true },
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              if (design.accessLevel.startsWith("Only")) Icons.Rounded.Lock else Icons.Rounded.Public,
              contentDescription = null,
            )
            Text(
              text = design.accessLevel,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
            )
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null)
          }
        }
        DropdownMenu(expanded = accessMenuOpen, onDismissRequest = { accessMenuOpen = false }) {
          listOf(
            "Only you can access",
            "Anyone with link can view",
            "Anyone with link can edit",
          ).forEach { level ->
            DropdownMenuItem(
              text = { Text(level) },
              onClick = {
                onChangeAccessLevel(level)
                accessMenuOpen = false
              },
            )
          }
        }
      }

      Button(
        onClick = { onCopyLink("https://vectorphics.app/design/${design.id}") },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_copy_link_button"),
      ) {
        Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("Copy link", color = Color.White, style = MaterialTheme.typography.titleSmall)
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // 8 Quick Share Actions
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          ShareGridAction(Icons.Rounded.Download, "Download", Modifier.weight(1f)) {
            onDismiss()
            onOpenDownloadOptions()
          }
          ShareGridAction(
            Icons.Rounded.Campaign,
            "Instagram",
            Modifier.weight(1f),
            tint = CoralAccent,
          ) {
            onQuickSharePng("Share to Instagram")
          }
          ShareGridAction(Icons.Rounded.Link, "Public view link", Modifier.weight(1f)) {
            onChangeAccessLevel("Anyone with link can view")
            onCopyLink("https://vectorphics.app/view/${design.id}")
          }
          ShareGridAction(Icons.Rounded.Widgets, "Template link", Modifier.weight(1f)) {
            onCopyLink("https://vectorphics.app/template/${design.id}")
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          ShareGridAction(Icons.Rounded.Download, "Download\nselection", Modifier.weight(1f)) {
            onDismiss()
            onOpenDownloadOptions()
          }
          ShareGridAction(Icons.Rounded.Share, "Meta Ads", Modifier.weight(1f), tint = TealPrimary) {
            onQuickSharePng("Share to Meta Ads")
          }
          ShareGridAction(Icons.Rounded.Schedule, "Schedule", Modifier.weight(1f)) {
            onNotify("Design post scheduled cleanly in local calendar queue")
          }
          ShareGridAction(Icons.Rounded.MoreHoriz, "See all", Modifier.weight(1f)) {
            onQuickSharePng("Share design")
          }
        }
      }
    }
  }
}

@Composable
private fun ShareGridAction(
  icon: ImageVector,
  label: String,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.onSurface,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(46.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      textAlign = TextAlign.Center,
      maxLines = 2,
      lineHeight = MaterialTheme.typography.labelSmall.lineHeight,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadOptionsBottomSheet(
  design: DesignDocument,
  uiState: EditorUiState,
  onBack: () -> Unit,
  onOpenShare: () -> Unit = {},
  onDismiss: () -> Unit,
  onDownload: (ExportFormat, Float, ExportQualityOption, Boolean, Boolean, String) -> Unit,
  onShareUri: (Uri, String) -> Unit,
) {
  val palette = LocalStudioPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedFormat by remember { mutableStateOf(uiState.savedExportFormat) }
  var scaleMultiplier by remember { mutableFloatStateOf(uiState.savedExportScale) }
  var qualityOption by remember { mutableStateOf(uiState.savedExportQuality) }
  var transparentBg by remember {
    mutableStateOf(
      if (uiState.savedExportFormat == ExportFormat.SVG || uiState.savedExportFormat == ExportFormat.EPS) true
      else uiState.savedTransparentBg
    )
  }
  var customFileName by remember(design.id) { mutableStateOf(design.title) }
  var saveSettings by remember { mutableStateOf(false) }

  val row1Formats = remember {
    listOf(ExportFormat.PNG, ExportFormat.JPG, ExportFormat.PDF)
  }
  val row2Formats = remember {
    listOf(ExportFormat.SVG, ExportFormat.EPS)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.drawerBg,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header "< Download" with quick Share action
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onBack)
              .padding(vertical = 4.dp, horizontal = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = palette.textPrimary,
          )
          Text(
            text = "Download",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
          )
        }
        TextButton(onClick = {
          onDismiss()
          onOpenShare()
        }) {
          Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealAccent)
          Spacer(Modifier.width(4.dp))
          Text("Share", color = TealAccent, style = MaterialTheme.typography.labelLarge)
        }
      }

      Text(
        text = "File type",
        style = MaterialTheme.typography.labelLarge,
        color = palette.textSecondary,
      )

      // 2-row Export Format Pill Grid
      Column(
        modifier = Modifier.fillMaxWidth().testTag("export_format_selector"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(row1Formats, row2Formats).forEach { rowFormats ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowFormats.forEach { fmt ->
              val isSel = selectedFormat == fmt
              val label =
                when (fmt) {
                  ExportFormat.PNG -> "PNG · Suggested"
                  else -> fmt.title
                }
              Surface(
                onClick = {
                  selectedFormat = fmt
                  if (fmt == ExportFormat.SVG || fmt == ExportFormat.EPS) {
                    transparentBg = true
                  }
                },
                shape = RoundedCornerShape(10.dp),
                color = if (isSel) TealAccent.copy(alpha = 0.16f) else palette.drawerCard,
                modifier =
                  Modifier
                    .then(if (fmt == ExportFormat.PNG) Modifier.weight(1.35f) else Modifier.weight(1f))
                    .height(48.dp)
                    .border(
                      width = if (isSel) 1.5.dp else 1.dp,
                      color = if (isSel) TealAccent else palette.drawerCardBorder,
                      shape = RoundedCornerShape(10.dp),
                    ),
              ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isSel) TealAccent else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        }
      }

      // Custom File Name Input (works for PNG, JPG, PDF, SVG, EPS)
      OutlinedTextField(
        value = customFileName,
        onValueChange = { customFileName = it },
        label = { Text("File name") },
        placeholder = { Text(design.title.ifBlank { "vectorphics_design" }) },
        suffix = {
          Text(
            text = ".${selectedFormat.extension}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TealAccent,
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("export_filename_input"),
      )

      // Size Slider + Resolution caption
      val outW = (design.widthPx * scaleMultiplier).roundToInt()
      val outH = (design.heightPx * scaleMultiplier).roundToInt()
      val scaleText = if (scaleMultiplier % 1f == 0f) "${scaleMultiplier.toInt()}x" else "${scaleMultiplier}x"
      val detailCaption =
        when (selectedFormat) {
          ExportFormat.SVG, ExportFormat.EPS -> "$outW × $outH px · $scaleText · Editable Vector · Illustrator Ready"
          ExportFormat.PDF -> "$outW × $outH px · $scaleText · Crisp Vector PDF"
          ExportFormat.PNG -> "$outW × $outH px · $scaleText · 300 DPI · Lossless"
          ExportFormat.JPG ->
            if (qualityOption == ExportQualityOption.HIGH) "$outW × $outH px · $scaleText · 300 DPI · Max Quality"
            else "$outW × $outH px · $scaleText · ${qualityOption.qualityPercent}% Quality"
        }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Size",
          style = MaterialTheme.typography.labelLarge,
          color = palette.textSecondary,
        )
        Slider(
          value = scaleMultiplier,
          onValueChange = { scaleMultiplier = ((it * 4f).roundToInt() / 4f).coerceIn(0.5f, 4f) },
          valueRange = 0.5f..4f,
          colors = SliderDefaults.colors(
            thumbColor = TealAccent,
            activeTrackColor = TealAccent,
            inactiveTrackColor = palette.drawerCardBorder,
          ),
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = detailCaption,
          style = MaterialTheme.typography.labelMedium,
          color = palette.textSecondary,
        )
      }

      // Quality Outlined Pills
      Text(
        text = "Quality",
        style = MaterialTheme.typography.labelLarge,
        color = palette.textSecondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ExportQualityOption.entries.forEach { opt ->
          val isSel = qualityOption == opt
          Surface(
            onClick = { qualityOption = opt },
            shape = RoundedCornerShape(10.dp),
            color = if (isSel) TealAccent.copy(alpha = 0.16f) else palette.drawerCard,
            modifier =
              Modifier.weight(1f)
                .height(48.dp)
                .border(
                  width = if (isSel) 1.5.dp else 1.dp,
                  color = if (isSel) TealAccent else palette.drawerCardBorder,
                  shape = RoundedCornerShape(10.dp),
                ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = opt.label,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSel) TealAccent else palette.textPrimary,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }

      // Transparent background & Save settings toggles
      val supportsAlpha =
        selectedFormat == ExportFormat.PNG ||
          selectedFormat == ExportFormat.SVG ||
          selectedFormat == ExportFormat.EPS
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Transparent background",
          style = MaterialTheme.typography.bodyLarge,
          color =
            if (supportsAlpha) palette.textPrimary
            else palette.textSecondary.copy(alpha = 0.5f),
        )
        Switch(
          checked = transparentBg && supportsAlpha,
          onCheckedChange = { if (supportsAlpha) transparentBg = it },
          enabled = supportsAlpha,
          colors = SwitchDefaults.colors(checkedTrackColor = TealPrimary, checkedThumbColor = Color.White),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Save download settings", style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
        Switch(
          checked = saveSettings,
          onCheckedChange = { saveSettings = it },
          colors = SwitchDefaults.colors(checkedTrackColor = TealPrimary, checkedThumbColor = Color.White),
        )
      }

      // Export Success card
      val latest = uiState.latestExport
      if (latest != null) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = TealAccent.copy(alpha = 0.14f),
          modifier = Modifier.fillMaxWidth().border(1.dp, TealAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              val sizeLabel = formatFileSizeLabel(latest.fileSizeBytes)
              Text(
                text = if (sizeLabel.isNotEmpty()) "Saved ${latest.format.title} · $sizeLabel" else "Saved ${latest.format.title}",
                style = MaterialTheme.typography.titleSmall,
                color = TealAccent,
              )
              Text(
                "${latest.widthPx}×${latest.heightPx} px · ${latest.fileName}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            OutlinedButton(onClick = { onShareUri(latest.shareUri, latest.format.mimeType) }) {
              Text("Share")
            }
          }
        }
      }

      Surface(
        onClick = {
          if (!uiState.isExporting) {
            onDownload(
              selectedFormat,
              scaleMultiplier,
              qualityOption,
              transparentBg && supportsAlpha,
              saveSettings,
              customFileName.trim(),
            )
          }
        },
        enabled = !uiState.isExporting,
        shape = RoundedCornerShape(14.dp),
        color = TealPrimary,
        modifier =
          Modifier.fillMaxWidth()
            .height(50.dp)
            .testTag("confirm_download_format_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          if (uiState.isExporting) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
          } else {
            Text(
              text = "Download ${selectedFormat.title}",
              color = Color.White,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }
    }
  }
}

private fun formatFileSizeLabel(bytes: Long): String {
  if (bytes <= 0L) return ""
  return when {
    bytes >= 1024L * 1024L -> String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format(java.util.Locale.US, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
  }
}

private fun formatIcon(format: ExportFormat): ImageVector =
  when (format) {
    ExportFormat.JPG,
    ExportFormat.PNG,
    ExportFormat.SVG,
    ExportFormat.EPS -> Icons.Rounded.Image
    ExportFormat.PDF -> Icons.Rounded.Description
  }

@Composable
fun CommentEditDialog(
  element: CanvasElement,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var comment by remember(element.id) { mutableStateOf(element.comment) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Element Comment") },
    text = {
      OutlinedTextField(
        value = comment,
        onValueChange = { comment = it },
        label = { Text("Note for ${element.name}") },
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = { Button(onClick = { onSave(comment) }) { Text("Save") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun ElementLinkDialog(
  element: CanvasElement,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var link by remember(element.id) { mutableStateOf(element.linkUrl) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Link Element") },
    text = {
      OutlinedTextField(
        value = link,
        onValueChange = { link = it },
        label = { Text("https://example.com") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("element_link_input"),
      )
    },
    confirmButton = { Button(onClick = { onSave(link.trim()) }) { Text("Apply") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun ElementAltTextDialog(
  element: CanvasElement,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var altText by remember(element.id) { mutableStateOf(element.altText) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Alternative Text") },
    text = {
      OutlinedTextField(
        value = altText,
        onValueChange = { altText = it },
        label = { Text("Describe element for accessibility") },
        maxLines = 4,
        modifier = Modifier.fillMaxWidth().testTag("element_alt_text_input"),
      )
    },
    confirmButton = { Button(onClick = { onSave(altText.trim()) }) { Text("Save") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun ElementTimingDialog(
  element: CanvasElement,
  onDismiss: () -> Unit,
  onSave: (ElementAnimation, Int) -> Unit,
) {
  var selectedAnim by remember(element.id) { mutableStateOf(element.animationKind) }
  var durationMs by remember(element.id) { mutableIntStateOf(element.animationDurationMs.coerceIn(200, 3000)) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Element Timing") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Animation & Duration",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          items(ElementAnimation.entries) { anim ->
            val selected = selectedAnim == anim
            Surface(
              onClick = { selectedAnim = anim },
              shape = RoundedCornerShape(10.dp),
              color = if (selected) IndigoTint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier =
                Modifier.border(
                  width = if (selected) 1.5.dp else 1.dp,
                  color = if (selected) ElectricIndigo else MaterialTheme.colorScheme.outlineVariant,
                  shape = RoundedCornerShape(10.dp),
                ),
            ) {
              Text(
                text = anim.label,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) IndigoDeep else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Duration", style = MaterialTheme.typography.labelMedium)
            Text(
              text = "${durationMs} ms",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = IndigoDeep,
            )
          }
          Slider(
            value = durationMs.toFloat(),
            onValueChange = { durationMs = (it / 50f).toInt() * 50 },
            valueRange = 200f..3000f,
            colors =
              SliderDefaults.colors(
                thumbColor = IndigoDeep,
                activeTrackColor = ElectricIndigo,
              ),
          )
        }
      }
    },
    confirmButton = {
      Button(onClick = { onSave(selectedAnim, durationMs) }) { Text("Apply") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun EditShapeLabelDialog(
  shape: ShapeElement,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var text by remember(shape.id) { mutableStateOf(shape.labelText) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Edit Shape Text") },
    text = {
      OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text("Label inside shape") },
        maxLines = 3,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = { Button(onClick = { onSave(text) }) { Text("Apply") } },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun FindAndReplaceDialog(
  onDismiss: () -> Unit,
  onReplace: (String, String) -> Unit,
) {
  var findText by remember { mutableStateOf("") }
  var replaceText by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Find & Replace Text") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = findText,
          onValueChange = { findText = it },
          label = { Text("Find text") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = replaceText,
          onValueChange = { replaceText = it },
          label = { Text("Replace with") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onReplace(findText, replaceText) },
        enabled = findText.isNotBlank(),
      ) { Text("Replace All") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun VersionHistoryDialog(
  snapshots: List<VersionSnapshotItem>,
  onDismiss: () -> Unit,
  onRestore: (Int) -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Version History") },
    text = {
      if (snapshots.isEmpty()) {
        Text("Make edits on the artboard to record restore points.")
      } else {
        LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          items(snapshots) { snap ->
            Surface(
              onClick = {
                onRestore(snap.index)
                onDismiss()
              },
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(snap.label, style = MaterialTheme.typography.titleSmall)
                  Text("${snap.elementCount} layers", style = MaterialTheme.typography.labelSmall)
                }
                Text("Restore", color = TealPrimary, style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
  )
}

@Composable
fun AllCommentsDialog(
  elements: List<CanvasElement>,
  onDismiss: () -> Unit,
  onSelectElement: (String) -> Unit,
) {
  val commented = elements.filter { it.comment.isNotBlank() }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Design Comments") },
    text = {
      if (commented.isEmpty()) {
        Text("No comments yet. Select any element and tap the Comment bubble above it.")
      } else {
        LazyColumn(modifier = Modifier.heightIn(max = 280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          items(commented) { el ->
            Surface(
              onClick = {
                onSelectElement(el.id)
                onDismiss()
              },
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(el.name, style = MaterialTheme.typography.titleSmall)
                Text(el.comment, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
  )
}

@Composable
fun DesignAnalyticsDialog(
  design: DesignDocument,
  onDismiss: () -> Unit,
) {
  val elements = design.activePage.elements
  val commentsCount = elements.count { it.comment.isNotBlank() }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Design Analytics") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Preset: ${design.presetName} (${design.widthPx} × ${design.heightPx} px)")
        Text("Pages: ${design.pages.size}")
        Text("Total layers: ${elements.size}")
        Text("Comments added: $commentsCount")
        Text("Exports completed: ${design.exportCount}")
        Text("Access status: ${design.accessLevel}")
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
  )
}

@Composable
fun HelpGesturesDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Artboard Controls & Shortcuts") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• 2-finger pinch: Zoom in / zoom out smoothly")
        Text("• 1-finger drag on canvas: Pan artboard left, right, up, or down")
        Text("• Tap element: Select & show contextual toolbar")
        Text("• Double-tap text / shape / table: Edit content inline")
        Text("• Corner & edge pills: Resize; bottom handle: Rotate")
        Text("• Top Download icon: Instant 1-tap PNG save to Gallery")
        Text("• Share icon: Copy link or export PNG, JPG, PDF, SVG, EPS")
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Got it") } },
  )
}
