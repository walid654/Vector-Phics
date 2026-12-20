package com.example.ui.home

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.DesignDocument
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class HomeBottomTab {
  HOME,
  PROJECTS,
}

@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  @Suppress("UNUSED_PARAMETER") isDarkMode: Boolean = false,
  @Suppress("UNUSED_PARAMETER") onToggleTheme: () -> Unit = {},
  onOpenDesign: (String) -> Unit,
) {
  val context = LocalContext.current
  val designsState by viewModel.designsState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val actionError by viewModel.actionError.collectAsStateWithLifecycle()
  val isCreating by viewModel.isCreating.collectAsStateWithLifecycle()

  val prefersReducedMotion = rememberPrefersReducedMotion()
  val snackbarHostState = remember { SnackbarHostState() }

  var selectedTab by remember { mutableStateOf(HomeBottomTab.HOME) }
  var renameTarget by remember { mutableStateOf<DesignDocument?>(null) }

  // New artboard bottom sheet state
  var showArtboardSheet by remember { mutableStateOf(false) }
  var sheetTitle by remember { mutableStateOf("New artboard") }
  var sheetWidthPx by remember { mutableIntStateOf(1080) }
  var sheetHeightPx by remember { mutableIntStateOf(1080) }
  var sheetPpi by remember { mutableIntStateOf(72) }

  fun openArtboardSheet(title: String, widthPx: Int, heightPx: Int, ppi: Int) {
    sheetTitle = title
    sheetWidthPx = widthPx
    sheetHeightPx = heightPx
    sheetPpi = ppi
    showArtboardSheet = true
  }

  // System back closes sheet first, then returns from Projects tab to Home
  BackHandler(enabled = showArtboardSheet || selectedTab != HomeBottomTab.HOME) {
    when {
      showArtboardSheet -> showArtboardSheet = false
      selectedTab != HomeBottomTab.HOME -> selectedTab = HomeBottomTab.HOME
    }
  }

  LaunchedEffect(actionError) {
    val err = actionError ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(err)
    viewModel.clearError()
  }

  // Zero-permission OpenDocument picker supporting SVG, EPS, PS, PNG, JPG & PDF files
  val importDocumentLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        viewModel.importDocumentUri(context, uri, onOpenDesign)
      }
    }

  fun launchImportPicker() {
    importDocumentLauncher.launch(
      arrayOf(
        "image/svg+xml",
        "application/postscript",
        "application/eps",
        "application/x-eps",
        "image/x-eps",
        "image/png",
        "image/jpeg",
        "image/webp",
        "application/pdf",
        "application/octet-stream",
      ),
    )
  }

  val filteredGroups =
    remember(searchQuery) {
      val q = searchQuery.trim().lowercase(Locale.getDefault())
      if (q.isEmpty()) {
        PLATFORM_TEMPLATE_GROUPS
      } else {
        PLATFORM_TEMPLATE_GROUPS.mapNotNull { group ->
          val hits = group.templates.filter { tpl ->
            tpl.displayTitle.lowercase(Locale.getDefault()).contains(q) ||
              group.name.lowercase(Locale.getDefault()).contains(q) ||
              tpl.sizeLabel.contains(q) ||
              tpl.ratio.lowercase(Locale.getDefault()).contains(q)
          }
          if (hits.isEmpty()) null else group.copy(templates = hits)
        }
      }
    }

  val allDesigns: List<DesignDocument> =
    when (val s = designsState) {
      is DesignsListUiState.Success -> s.designs
      else -> emptyList()
    }

  val filteredDesigns =
    remember(allDesigns, searchQuery) {
      val q = searchQuery.trim().lowercase(Locale.getDefault())
      if (q.isEmpty()) allDesigns
      else allDesigns.filter {
        it.title.lowercase(Locale.getDefault()).contains(q) ||
          it.presetName.lowercase(Locale.getDefault()).contains(q)
      }
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isTabletFrame = maxWidth > 500.dp

    if (isTabletFrame) {
      // Wide screen: signature yellow backdrop with pink circle & purple skewed shape
      Box(
        modifier = Modifier.fillMaxSize().background(NeoYellow),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          // Pink circle left:-120, top:90, diameter:300
          drawCircle(
            color = NeoPink,
            radius = 150.dp.toPx(),
            center = Offset(30.dp.toPx(), 240.dp.toPx()),
          )
          // Purple skewed polygon bottom-right
          val poly = Path().apply {
            moveTo(size.width * 0.42f, size.height * 0.72f)
            lineTo(size.width * 1.1f, size.height * 0.58f)
            lineTo(size.width * 1.1f, size.height * 1.1f)
            lineTo(size.width * 0.42f, size.height * 1.1f)
            close()
          }
          drawPath(poly, color = NeoPurple)
        }

        Box(
          modifier =
            Modifier.widthIn(max = 412.dp)
              .fillMaxWidth()
              .heightIn(min = 640.dp, max = 915.dp)
              .padding(vertical = 20.dp, horizontal = 8.dp)
              .neoHardShadow(offsetX = 12.dp, offsetY = 12.dp, cornerRadius = 38.dp, color = NeoBlack)
              .clip(RoundedCornerShape(38.dp))
              .background(NeoCream)
              .border(3.dp, NeoBlack, RoundedCornerShape(38.dp)),
        ) {
          NeoPhoneViewportContent(
            selectedTab = selectedTab,
            searchQuery = searchQuery,
            filteredGroups = filteredGroups,
            designsState = designsState,
            filteredDesigns = filteredDesigns,
            isCreating = isCreating,
            prefersReducedMotion = prefersReducedMotion,
            snackbarHostState = snackbarHostState,
            applySystemBarsPadding = false,
            onSearchChange = viewModel::updateSearchQuery,
            onNewDefault = { openArtboardSheet("New artboard", 1080, 1080, 72) },
            onImportClick = ::launchImportPicker,
            onSelectTemplate = { tpl ->
              viewModel.createBlankDesign(
                title = tpl.displayTitle,
                presetName = "${tpl.displayTitle} (${tpl.widthPx}×${tpl.heightPx})",
                widthPx = tpl.widthPx,
                heightPx = tpl.heightPx,
                onCreated = onOpenDesign,
              )
            },
            onSelectTab = { selectedTab = it },
            onOpenDesign = onOpenDesign,
            onRenameDesign = { renameTarget = it },
            onDuplicateDesign = { viewModel.duplicateDesign(it) },
            onDeleteDesign = { viewModel.deleteDesign(it.id) },
            showArtboardSheet = showArtboardSheet,
            sheetTitle = sheetTitle,
            sheetWidthPx = sheetWidthPx,
            sheetHeightPx = sheetHeightPx,
            sheetPpi = sheetPpi,
            onDismissSheet = { showArtboardSheet = false },
            onCreateArtboard = { title, w, h, ppi ->
              showArtboardSheet = false
              val presetLabel = if (title == "New artboard") "Custom (${w}×${h} · ${ppi}ppi)" else "$title (${ppi}ppi)"
              viewModel.createBlankDesign(
                title = if (title == "New artboard") "Untitled Design" else title,
                presetName = presetLabel,
                widthPx = w,
                heightPx = h,
                onCreated = onOpenDesign,
              )
            },
          )
        }
      }
    } else {
      // Android phone viewport: full edge-to-edge cream canvas
      Box(modifier = Modifier.fillMaxSize().background(NeoCream)) {
        NeoPhoneViewportContent(
          selectedTab = selectedTab,
          searchQuery = searchQuery,
          filteredGroups = filteredGroups,
          designsState = designsState,
          filteredDesigns = filteredDesigns,
          isCreating = isCreating,
          prefersReducedMotion = prefersReducedMotion,
          snackbarHostState = snackbarHostState,
          applySystemBarsPadding = true,
          onSearchChange = viewModel::updateSearchQuery,
          onNewDefault = { openArtboardSheet("New artboard", 1080, 1080, 72) },
          onImportClick = ::launchImportPicker,
          onSelectTemplate = { tpl ->
            viewModel.createBlankDesign(
              title = tpl.displayTitle,
              presetName = "${tpl.displayTitle} (${tpl.widthPx}×${tpl.heightPx})",
              widthPx = tpl.widthPx,
              heightPx = tpl.heightPx,
              onCreated = onOpenDesign,
            )
          },
          onSelectTab = { selectedTab = it },
          onOpenDesign = onOpenDesign,
          onRenameDesign = { renameTarget = it },
          onDuplicateDesign = { viewModel.duplicateDesign(it) },
          onDeleteDesign = { viewModel.deleteDesign(it.id) },
          showArtboardSheet = showArtboardSheet,
          sheetTitle = sheetTitle,
          sheetWidthPx = sheetWidthPx,
          sheetHeightPx = sheetHeightPx,
          sheetPpi = sheetPpi,
          onDismissSheet = { showArtboardSheet = false },
          onCreateArtboard = { title, w, h, ppi ->
            showArtboardSheet = false
            val presetLabel = if (title == "New artboard") "Custom (${w}×${h} · ${ppi}ppi)" else "$title (${ppi}ppi)"
            viewModel.createBlankDesign(
              title = if (title == "New artboard") "Untitled Design" else title,
              presetName = presetLabel,
              widthPx = w,
              heightPx = h,
              onCreated = onOpenDesign,
            )
          },
        )
      }
    }
  }

  renameTarget?.let { target ->
    RenameProjectDialog(
      initialTitle = target.title,
      onDismiss = { renameTarget = null },
      onConfirm = { newTitle ->
        viewModel.renameDesign(target, newTitle)
        renameTarget = null
      },
    )
  }
}

@Composable
private fun NeoPhoneViewportContent(
  selectedTab: HomeBottomTab,
  searchQuery: String,
  filteredGroups: List<PlatformTemplateGroup>,
  designsState: DesignsListUiState,
  filteredDesigns: List<DesignDocument>,
  isCreating: Boolean,
  prefersReducedMotion: Boolean,
  snackbarHostState: SnackbarHostState,
  applySystemBarsPadding: Boolean,
  onSearchChange: (String) -> Unit,
  onNewDefault: () -> Unit,
  onImportClick: () -> Unit,
  onSelectTemplate: (PlatformTemplate) -> Unit,
  onSelectTab: (HomeBottomTab) -> Unit,
  onOpenDesign: (String) -> Unit,
  onRenameDesign: (DesignDocument) -> Unit,
  onDuplicateDesign: (DesignDocument) -> Unit,
  onDeleteDesign: (DesignDocument) -> Unit,
  showArtboardSheet: Boolean,
  sheetTitle: String,
  sheetWidthPx: Int,
  sheetHeightPx: Int,
  sheetPpi: Int,
  onDismissSheet: () -> Unit,
  onCreateArtboard: (title: String, widthPx: Int, heightPx: Int, ppi: Int) -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize().background(NeoCream)) {
    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .then(if (applySystemBarsPadding) Modifier.statusBarsPadding() else Modifier),
      contentPadding =
        PaddingValues(
          start = 18.dp,
          end = 18.dp,
          top = 12.dp,
          bottom = 120.dp,
        ),
    ) {
      item(key = "header") {
        NeoHeader()
      }

      if (selectedTab == HomeBottomTab.HOME) {
        item(key = "headline") {
          Text(
            text = "Pick a size.\nStart designing.",
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 32.6.sp,
            letterSpacing = (-1.12).sp,
            color = NeoBlack,
            modifier = Modifier.padding(top = 18.dp, bottom = 12.dp),
          )
        }

        item(key = "search_bar") {
          NeoSearchAndAddBar(
            query = searchQuery,
            onQueryChange = onSearchChange,
            onNewClick = onNewDefault,
          )
        }

        item(key = "custom_banner") {
          NeoCustomArtboardBanner(
            onNewClick = onNewDefault,
            onImportClick = onImportClick,
            modifier = Modifier.padding(top = 18.dp),
          )
        }

        item(key = "templates_heading") {
          Text(
            text = "Templates by size",
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = NeoBlack,
            modifier = Modifier.padding(start = 2.dp, top = 22.dp, bottom = 6.dp),
          )
        }

        if (filteredGroups.isEmpty()) {
          item(key = "templates_empty") {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(top = 14.dp)
                  .neoHardShadow(offsetY = 5.dp, cornerRadius = 14.dp, color = NeoBlack)
                  .background(NeoWhite, RoundedCornerShape(14.dp))
                  .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
                  .padding(18.dp),
            ) {
              Text(
                text = "No templates match \"$searchQuery\".",
                fontFamily = NeoSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = NeoBlack,
              )
            }
          }
        } else {
          filteredGroups.forEach { group ->
            item(key = "grp_${group.name}") {
              Text(
                text = group.name,
                fontFamily = NeoSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = NeoBlack.copy(alpha = 0.65f),
                modifier = Modifier.padding(start = 2.dp, top = 14.dp, bottom = 14.dp),
              )
            }

            val rows = group.templates.chunked(2)
            items(
              items = rows,
              key = { row -> "row_${group.name}_${row.joinToString("_") { it.name }}" },
            ) { pair ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
              ) {
                NeoFolderTemplateCard(
                  template = pair[0],
                  prefersReducedMotion = prefersReducedMotion,
                  onClick = { onSelectTemplate(pair[0]) },
                  modifier = Modifier.weight(1f),
                )
                if (pair.size > 1) {
                  NeoFolderTemplateCard(
                    template = pair[1],
                    prefersReducedMotion = prefersReducedMotion,
                    onClick = { onSelectTemplate(pair[1]) },
                    modifier = Modifier.weight(1f),
                  )
                } else {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      } else {
        // PROJECTS TAB
        item(key = "projects_headline") {
          Text(
            text = "Your projects",
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 33.sp,
            letterSpacing = (-1.12).sp,
            color = NeoBlack,
            modifier = Modifier.padding(top = 18.dp, bottom = 12.dp),
          )
        }

        item(key = "projects_search_bar") {
          NeoSearchAndAddBar(
            query = searchQuery,
            onQueryChange = onSearchChange,
            onNewClick = onNewDefault,
          )
          Spacer(Modifier.height(18.dp))
        }

        when (designsState) {
          is DesignsListUiState.Loading -> {
            item(key = "projects_loading") {
              Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = NeoPurple, strokeWidth = 3.dp)
              }
            }
          }
          is DesignsListUiState.Error -> {
            item(key = "projects_error") {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .background(NeoPink, RoundedCornerShape(14.dp))
                    .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
                    .padding(16.dp),
              ) {
                Text(
                  text = designsState.message,
                  fontFamily = NeoSpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = NeoWhite,
                )
              }
            }
          }
          is DesignsListUiState.Success -> {
            if (filteredDesigns.isEmpty()) {
              item(key = "projects_empty") {
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .neoHardShadow(offsetY = 5.dp, cornerRadius = 14.dp, color = NeoBlack)
                      .background(NeoWhite, RoundedCornerShape(14.dp))
                      .border(2.5.dp, NeoBlack, RoundedCornerShape(14.dp))
                      .padding(20.dp),
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Text(
                    text = if (searchQuery.isBlank()) "No projects yet" else "No matching projects",
                    fontFamily = NeoSpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NeoBlack,
                  )
                  Text(
                    text = "Pick a template size or tap + to start designing.",
                    fontFamily = NeoSpaceGrotesk,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = NeoMutedText,
                  )
                  Box(
                    modifier =
                      Modifier.fillMaxWidth()
                        .neoHardShadow(offsetY = 4.dp, cornerRadius = 12.dp, color = NeoBlack)
                        .background(NeoYellow, RoundedCornerShape(12.dp))
                        .border(2.5.dp, NeoBlack, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onNewDefault)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "New artboard",
                      fontFamily = NeoSpaceGrotesk,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.sp,
                      color = NeoBlack,
                    )
                  }
                }
              }
            } else {
              val rows = filteredDesigns.chunked(2)
              items(
                items = rows,
                key = { pair -> "proj_row_${pair.joinToString("_") { it.id }}" },
              ) { pair ->
                Row(
                  modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  NeoSavedProjectCard(
                    design = pair[0],
                    subtitle = formatEditedTimestamp(pair[0].updatedAtMillis),
                    onClick = { onOpenDesign(pair[0].id) },
                    onRename = { onRenameDesign(pair[0]) },
                    onDuplicate = { onDuplicateDesign(pair[0]) },
                    onDelete = { onDeleteDesign(pair[0]) },
                    modifier = Modifier.weight(1f),
                  )
                  if (pair.size > 1) {
                    NeoSavedProjectCard(
                      design = pair[1],
                      subtitle = formatEditedTimestamp(pair[1].updatedAtMillis),
                      onClick = { onOpenDesign(pair[1].id) },
                      onRename = { onRenameDesign(pair[1]) },
                      onDuplicate = { onDuplicateDesign(pair[1]) },
                      onDelete = { onDeleteDesign(pair[1]) },
                      modifier = Modifier.weight(1f),
                    )
                  } else {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
      }
    }

    // Floating dock anchored at bottom
    NeoFloatingDock(
      isHomeSelected = selectedTab == HomeBottomTab.HOME,
      prefersReducedMotion = prefersReducedMotion,
      onHomeClick = { onSelectTab(HomeBottomTab.HOME) },
      onPlusClick = onNewDefault,
      onProjectsClick = { onSelectTab(HomeBottomTab.PROJECTS) },
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .then(if (applySystemBarsPadding) Modifier.navigationBarsPadding() else Modifier),
    )

    // Loading pill when creating/importing an artboard
    if (isCreating) {
      Box(
        modifier =
          Modifier.align(Alignment.TopCenter)
            .then(if (applySystemBarsPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(top = 12.dp)
            .neoHardShadow(offsetY = 3.dp, cornerRadius = 999.dp, color = NeoBlack)
            .background(NeoYellow, RoundedCornerShape(999.dp))
            .border(2.5.dp, NeoBlack, RoundedCornerShape(999.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.5.dp,
            color = NeoBlack,
          )
          Text(
            text = "Opening artboard…",
            fontFamily = NeoSpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = NeoBlack,
          )
        }
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(bottom = 100.dp, start = 16.dp, end = 16.dp),
    )

    // Animated neo-brutalist New artboard bottom sheet
    NeoNewArtboardBottomSheet(
      visible = showArtboardSheet,
      initialTitle = sheetTitle,
      initialWidthPx = sheetWidthPx,
      initialHeightPx = sheetHeightPx,
      initialPpi = sheetPpi,
      prefersReducedMotion = prefersReducedMotion,
      onDismiss = onDismissSheet,
      onCreate = onCreateArtboard,
    )
  }
}

@Composable
private fun RenameProjectDialog(
  initialTitle: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var title by remember { mutableStateOf(initialTitle) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = NeoCream,
    shape = RoundedCornerShape(20.dp),
    title = {
      Text(
        "Rename project",
        fontFamily = NeoSpaceGrotesk,
        fontWeight = FontWeight.Bold,
        color = NeoBlack,
      )
    },
    text = {
      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Project title", fontFamily = NeoSpaceGrotesk) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("rename_project_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = { if (title.isNotBlank()) onConfirm(title.trim()) },
        colors = ButtonDefaults.buttonColors(containerColor = NeoYellow, contentColor = NeoBlack),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(2.dp, NeoBlack, RoundedCornerShape(10.dp)).testTag("rename_project_confirm_button"),
      ) {
        Text("Save", fontFamily = NeoSpaceGrotesk, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", fontFamily = NeoSpaceGrotesk, fontWeight = FontWeight.Bold, color = NeoBlack)
      }
    },
  )
}

private fun formatEditedTimestamp(updatedAtMillis: Long): String {
  if (updatedAtMillis <= 0L) return "Edited recently"
  val now = System.currentTimeMillis()
  val diffMs = (now - updatedAtMillis).coerceAtLeast(0L)
  val minutes = diffMs / 60_000L
  val hours = minutes / 60L
  return when {
    minutes < 1L -> "Edited just now"
    minutes < 60L -> "Edited ${minutes}m ago"
    hours < 24L -> "Edited ${hours}h ago"
    else -> {
      val nowCal = Calendar.getInstance()
      val updatedCal = Calendar.getInstance().apply { timeInMillis = updatedAtMillis }
      val isYesterday =
        nowCal.get(Calendar.YEAR) == updatedCal.get(Calendar.YEAR) &&
          nowCal.get(Calendar.DAY_OF_YEAR) - updatedCal.get(Calendar.DAY_OF_YEAR) == 1
      if (isYesterday) {
        "Edited yesterday"
      } else {
        val dateText = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(updatedAtMillis))
        "Edited $dateText"
      }
    }
  }
}
