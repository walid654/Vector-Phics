package com.example.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropOriginal
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoFilter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WebStories
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.DesignDocument
import com.example.model.DesignPreset
import com.example.model.StarterTemplate
import com.example.model.parseHexColor
import com.example.ui.components.ArtboardPreview
import com.example.ui.components.VectorPhicsLogo
import com.example.ui.components.rememberDecodedImageBitmap
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

private enum class HomeBottomTab(val label: String, val icon: ImageVector) {
  HOME("Home", Icons.Rounded.Home),
  PROJECTS("Projects", Icons.Rounded.Folder),
  DISCOVER("Discover", Icons.Rounded.Explore),
  PROFILE("Profile", Icons.Rounded.Person),
}

private enum class PhotoPickPurpose {
  DIRECT_TO_EDITOR,
  PHOTO_EDITOR_DEFAULT,
  PHOTO_EDITOR_BG_REMOVER,
  PHOTO_EDITOR_ENHANCE,
  PHOTO_EDITOR_AI_EDIT,
  AI_AD_STUDIO_EDIT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  viewModel: HomeViewModel,
  onOpenDesign: (String) -> Unit,
  onOpenPhotoEditor: (path: String, toolHint: String?) -> Unit,
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val designsState by viewModel.designsState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val actionError by viewModel.actionError.collectAsStateWithLifecycle()
  val isCreating by viewModel.isCreating.collectAsStateWithLifecycle()
  val aiImageState by viewModel.aiImageState.collectAsStateWithLifecycle()
  val aiStudioImages by viewModel.aiStudioImages.collectAsStateWithLifecycle()
  val recentPhotos by viewModel.recentPhotos.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  var selectedTab by remember { mutableStateOf(HomeBottomTab.HOME) }
  var showCustomSizeDialog by remember { mutableStateOf(false) }
  var showPhotoLibrarySheet by remember { mutableStateOf(false) }
  var showAiStudioSheet by remember { mutableStateOf(false) }
  var aiStudioInitialEditMode by remember { mutableStateOf(false) }
  var aiStudioSelectedPhotoPath by remember { mutableStateOf<String?>(null) }
  var renameTarget by remember { mutableStateOf<DesignDocument?>(null) }
  var pickPurpose by remember { mutableStateOf(PhotoPickPurpose.DIRECT_TO_EDITOR) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        when (pickPurpose) {
          PhotoPickPurpose.DIRECT_TO_EDITOR -> {
            viewModel.createDesignWithImageUri(context, uri, onOpenDesign)
          }
          PhotoPickPurpose.PHOTO_EDITOR_DEFAULT -> {
            showPhotoLibrarySheet = false
            viewModel.importPhotoForEditor(context, uri) { path ->
              onOpenPhotoEditor(path, null)
            }
          }
          PhotoPickPurpose.PHOTO_EDITOR_BG_REMOVER -> {
            showPhotoLibrarySheet = false
            viewModel.importPhotoForEditor(context, uri) { path ->
              onOpenPhotoEditor(path, "bg_remover")
            }
          }
          PhotoPickPurpose.PHOTO_EDITOR_ENHANCE -> {
            showPhotoLibrarySheet = false
            viewModel.importPhotoForEditor(context, uri) { path ->
              onOpenPhotoEditor(path, "enhance")
            }
          }
          PhotoPickPurpose.PHOTO_EDITOR_AI_EDIT -> {
            showPhotoLibrarySheet = false
            viewModel.importPhotoForEditor(context, uri) { path ->
              onOpenPhotoEditor(path, "ai_edit")
            }
          }
          PhotoPickPurpose.AI_AD_STUDIO_EDIT -> {
            viewModel.importPhotoForEditor(context, uri) { path ->
              aiStudioSelectedPhotoPath = path
              aiStudioInitialEditMode = true
              showAiStudioSheet = true
            }
          }
        }
      }
    }

  fun launchImagePick(purpose: PhotoPickPurpose) {
    pickPurpose = purpose
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )
  }

  LaunchedEffect(actionError) {
    if (actionError != null) {
      snackbarHostState.showSnackbar(actionError.orEmpty())
      viewModel.clearError()
    }
  }

  LaunchedEffect(showPhotoLibrarySheet, showAiStudioSheet) {
    if (showPhotoLibrarySheet || showAiStudioSheet) {
      viewModel.loadRecentPhotos(context)
    }
  }

  val filteredTemplates =
    remember(searchQuery, viewModel.templates) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) viewModel.templates
      else
        viewModel.templates.filter {
          it.title.lowercase().contains(q) ||
            it.category.lowercase().contains(q) ||
            it.presetName.lowercase().contains(q)
        }
    }

  val allDesigns = (designsState as? DesignsListUiState.Success)?.designs.orEmpty()
  val filteredDesigns =
    remember(searchQuery, allDesigns) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) allDesigns
      else
        allDesigns.filter {
          it.title.lowercase().contains(q) || it.presetName.lowercase().contains(q)
        }
    }

  val darkBg = Color(0xFF0B0F19)
  val cardBg = Color(0xFF131B2E)
  val borderColor = Color(0xFF1E293B)
  val heroGradient =
    remember {
      Brush.horizontalGradient(
        listOf(Color(0xFF7C3AED), Color(0xFF3B82F6), Color(0xFF06B6D4))
      )
    }

  Scaffold(
    containerColor = darkBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { launchImagePick(PhotoPickPurpose.DIRECT_TO_EDITOR) },
        shape = CircleShape,
        containerColor = Color.Transparent,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        modifier =
          Modifier.size(58.dp)
            .background(
              Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF38BDF8))),
              CircleShape
            )
            .testTag("home_add_photo_fab"),
      ) {
        if (isCreating) {
          CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = Color.White,
            strokeWidth = 2.5.dp,
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Create design",
            tint = Color.White,
            modifier = Modifier.size(28.dp),
          )
        }
      }
    },
    bottomBar = {
      NavigationBar(
        containerColor = Color(0xFF0F172A),
        tonalElevation = 0.dp,
      ) {
        HomeBottomTab.entries.forEach { tab ->
          NavigationBarItem(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            icon = { Icon(tab.icon, contentDescription = tab.label) },
            label = { Text(tab.label) },
            colors =
              NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF38BDF8),
                selectedTextColor = Color(0xFF38BDF8),
                unselectedIconColor = Color(0xFF94A3B8),
                unselectedTextColor = Color(0xFF94A3B8),
                indicatorColor = Color(0xFF1E293B),
              ),
            modifier = Modifier.testTag("home_nav_${tab.name.lowercase()}"),
          )
        }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding()),
      contentPadding = PaddingValues(bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // 1. Header with Logo + Subtitle & Pro Badge + Settings
      item {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(darkBg)
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              VectorPhicsLogo(iconSize = 34.dp, showWordmark = true)
              Text(
                text = "Create • Design • Inspire",
                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)),
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                onClick = {
                  coroutineScope.launch { snackbarHostState.showSnackbar("Vectorphics Pro is active!") }
                },
                shape = RoundedCornerShape(99.dp),
                color = Color(0xFF1E1B4B),
                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                modifier = Modifier.height(36.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Rounded.MilitaryTech, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                  Text(
                    "Pro",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFF59E0B),
                  )
                }
              }

              IconButton(
                onClick = { showPhotoLibrarySheet = true },
                modifier =
                  Modifier.size(38.dp)
                    .background(cardBg, CircleShape)
                    .border(1.dp, borderColor, CircleShape),
              ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color(0xFF94A3B8), modifier = Modifier.size(20.dp))
              }
            }
          }

          // Search Bar
          OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            placeholder = { Text("Search templates, tools, or projects...", color = Color(0xFF64748B)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF94A3B8)) },
            trailingIcon = {
              AnimatedVisibility(visible = searchQuery.isNotEmpty()) {
                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = Color(0xFF94A3B8))
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(26.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = cardBg,
                unfocusedContainerColor = cardBg,
                focusedBorderColor = Color(0xFF38BDF8),
                unfocusedBorderColor = borderColor,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
              ),
            modifier = Modifier.fillMaxWidth().testTag("home_search_input"),
          )
        }
      }

      when (selectedTab) {
        HomeBottomTab.HOME -> {
          // 2. Hero Banner ("Design Without Limits")
          item {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 16.dp)
                  .clip(RoundedCornerShape(24.dp))
                  .background(heroGradient)
                  .clickable { showPhotoLibrarySheet = true }
                  .padding(20.dp),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = "Design\nWithout Limits",
                      style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                      ),
                    )
                    Text(
                      text = "Turn your ideas into stunning designs.",
                      style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f)),
                    )
                  }

                  Box(
                    modifier =
                      Modifier.size(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      Icons.Rounded.Brush,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(46.dp),
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    onClick = { showPhotoLibrarySheet = true },
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White,
                    modifier = Modifier.height(36.dp),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        "Browse Templates →",
                        style = MaterialTheme.typography.labelMedium.copy(
                          fontWeight = FontWeight.Bold,
                          color = Color(0xFF0F172A),
                        ),
                      )
                    }
                  }

                  // Dots indicator
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.5f)))
                    Box(modifier = Modifier.size(16.dp, 6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.5f)))
                  }
                }
              }
            }
          }

          // 3. 2x4 Grid of Tool Cards (Templates, Photo Editing, Background Remover, Text Design, Filters & Effects, Adjust, Graphics, Layers)
          item {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              val toolsGrid =
                listOf(
                  Triple("Templates", Icons.Rounded.GridView, Color(0xFF8B5CF6)),
                  Triple("Photo Editing", Icons.Rounded.PhotoFilter, Color(0xFF3B82F6)),
                  Triple("Background Remover", Icons.Rounded.AutoFixHigh, Color(0xFF10B981)),
                  Triple("Text Design", Icons.Rounded.Title, Color(0xFFF59E0B)),
                  Triple("Filters & Effects", Icons.Rounded.AutoAwesome, Color(0xFFEC4899)),
                  Triple("Adjust", Icons.Rounded.Tune, Color(0xFF06B6D4)),
                  Triple("Graphics", Icons.Rounded.Category, Color(0xFF6366F1)),
                  Triple("Layers", Icons.Rounded.Layers, Color(0xFFF97316)),
                )

              toolsGrid.chunked(4).forEach { rowItems ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  rowItems.forEach { (label, icon, iconColor) ->
                    Surface(
                      onClick = {
                        when (label) {
                          "Templates" -> selectedTab = HomeBottomTab.DISCOVER
                          "Photo Editing" -> launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_DEFAULT)
                          "Background Remover" -> launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_BG_REMOVER)
                          "Text Design" -> showCustomSizeDialog = true
                          "Filters & Effects" -> launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_AI_EDIT)
                          "Adjust" -> launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_DEFAULT)
                          "Graphics" -> showAiStudioSheet = true
                          "Layers" -> showPhotoLibrarySheet = true
                          else -> launchImagePick(PhotoPickPurpose.DIRECT_TO_EDITOR)
                        }
                      },
                      shape = RoundedCornerShape(18.dp),
                      color = cardBg,
                      border = BorderStroke(1.dp, borderColor),
                      modifier = Modifier.weight(1f).aspectRatio(0.92f),
                    ) {
                      Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                      ) {
                        Box(
                          modifier =
                            Modifier.size(44.dp)
                              .clip(RoundedCornerShape(14.dp))
                              .background(iconColor.copy(alpha = 0.18f)),
                          contentAlignment = Alignment.Center,
                        ) {
                          Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = iconColor,
                            modifier = Modifier.size(22.dp),
                          )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                          text = label,
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFE2E8F0),
                          ),
                          textAlign = TextAlign.Center,
                          maxLines = 2,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // 4. Template Categories ("Template Categories" with "See All →")
          item {
            Column(
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Template Categories",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  ),
                )
                TextButton(onClick = { selectedTab = HomeBottomTab.DISCOVER }) {
                  Text("See All →", color = Color(0xFF38BDF8))
                }
              }

              val categories =
                listOf(
                  Triple("Social Media", Icons.Rounded.CropOriginal, Brush.verticalGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899)))),
                  Triple("Poster", Icons.Rounded.Campaign, Brush.verticalGradient(listOf(Color(0xFFF97316), Color(0xFFEF4444)))),
                  Triple("Business", Icons.Rounded.Description, Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))),
                  Triple("YouTube", Icons.Rounded.Slideshow, Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFF991B1B)))),
                )

              LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                items(categories) { (title, icon, gradient) ->
                  Surface(
                    onClick = { selectedTab = HomeBottomTab.DISCOVER },
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    modifier = Modifier.width(130.dp).height(150.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .clip(RoundedCornerShape(20.dp))
                          .background(gradient)
                          .padding(14.dp),
                    ) {
                      Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Box(
                            modifier =
                              Modifier.size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                          ) {
                            Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                          }
                          Icon(Icons.Rounded.MoreVert, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                        }
                        Text(
                          text = title,
                          style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                          ),
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // 5. Recent Projects
          item {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Recent Projects",
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  ),
                )
                if (allDesigns.isNotEmpty()) {
                  TextButton(onClick = { selectedTab = HomeBottomTab.PROJECTS }) {
                    Text("See all", color = Color(0xFF38BDF8))
                  }
                }
              }

              when (designsState) {
                is DesignsListUiState.Loading -> {
                  Box(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    CircularProgressIndicator(color = Color(0xFF38BDF8))
                  }
                }
                is DesignsListUiState.Error -> {
                  Text(
                    text = (designsState as DesignsListUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp),
                  )
                }
                is DesignsListUiState.Success -> {
                  if (filteredDesigns.isEmpty()) {
                    Card(
                      onClick = { launchImagePick(PhotoPickPurpose.DIRECT_TO_EDITOR) },
                      shape = RoundedCornerShape(18.dp),
                      colors = CardDefaults.cardColors(containerColor = cardBg),
                      modifier =
                        Modifier.fillMaxWidth()
                          .padding(horizontal = 16.dp)
                          .border(1.dp, borderColor, RoundedCornerShape(18.dp)),
                    ) {
                      Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                      ) {
                        Box(
                          modifier =
                            Modifier.size(48.dp)
                              .clip(RoundedCornerShape(14.dp))
                              .background(Color(0xFF38BDF8).copy(alpha = 0.15f)),
                          contentAlignment = Alignment.Center,
                        ) {
                          Icon(Icons.Rounded.AddPhotoAlternate, null, tint = Color(0xFF38BDF8))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = "Start your first project",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                          )
                          Text(
                            text = "Tap here to pick a photo or start designing.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8)),
                          )
                        }
                      }
                    }
                  } else {
                    LazyRow(
                      contentPadding = PaddingValues(horizontal = 16.dp),
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      items(filteredDesigns, key = { it.id }) { design ->
                        RecentDesignCard(
                          design = design,
                          onClick = { onOpenDesign(design.id) },
                          onRename = { renameTarget = design },
                          onDuplicate = { viewModel.duplicateDesign(design) },
                          onDelete = { viewModel.deleteDesign(design.id) },
                          modifier = Modifier.width(172.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        HomeBottomTab.PROJECTS -> {
          item {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = "All Projects",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                ),
              )
              if (filteredDesigns.isEmpty()) {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(48.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(Icons.Rounded.Folder, null, tint = Color(0xFF38BDF8), modifier = Modifier.size(48.dp))
                    Text("No projects yet", style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                    Text(
                      "Create your first design or edit a photo.",
                      style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF94A3B8)),
                    )
                  }
                }
              } else {
                val rows = filteredDesigns.chunked(2)
                rows.forEach { rowItems ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    rowItems.forEach { design ->
                      RecentDesignCard(
                        design = design,
                        onClick = { onOpenDesign(design.id) },
                        onRename = { renameTarget = design },
                        onDuplicate = { viewModel.duplicateDesign(design) },
                        onDelete = { viewModel.deleteDesign(design.id) },
                        modifier = Modifier.weight(1f),
                      )
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }

        HomeBottomTab.DISCOVER -> {
          item {
            Column(
              modifier = Modifier.padding(horizontal = 16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = "Discover Templates",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                ),
              )
              val tplRows = filteredTemplates.chunked(2)
              tplRows.forEach { rowItems ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  rowItems.forEach { template ->
                    StarterTemplateCard(
                      template = template,
                      onClick = { viewModel.createFromTemplate(template, onOpenDesign) },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
              }
            }
          }
        }

        HomeBottomTab.PROFILE -> {
          item {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(80.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF38BDF8))), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Badge, null, tint = Color.White, modifier = Modifier.size(40.dp))
              }
              Text(
                text = "Vectorphics Creator",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White),
              )
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = cardBg,
                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(Icons.Rounded.MilitaryTech, null, tint = Color(0xFFF59E0B))
                  Text("Pro Account Active", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFFF59E0B)))
                }
              }
            }
          }
        }
      }
    }
  }

  // Photo Editor Library Modal Bottom Sheet
  if (showPhotoLibrarySheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
      onDismissRequest = { showPhotoLibrarySheet = false },
      sheetState = sheetState,
      containerColor = cardBg,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Photo editor",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White),
          )
          IconButton(onClick = { showPhotoLibrarySheet = false }) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
          }
        }

        Text(
          text = "Quick actions",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFFE2E8F0)),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            onClick = { launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_AI_EDIT) },
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF7C3AED).copy(alpha = 0.25f),
            modifier = Modifier.weight(1f).height(54.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFC084FC), modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(5.dp))
              Text("AI Edit", style = MaterialTheme.typography.labelMedium.copy(color = Color.White), maxLines = 1)
            }
          }
          Surface(
            onClick = { launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_BG_REMOVER) },
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF10B981).copy(alpha = 0.25f),
            modifier = Modifier.weight(1f).height(54.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(Icons.Rounded.AutoFixHigh, null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(5.dp))
              Text("BG Remove", style = MaterialTheme.typography.labelMedium.copy(color = Color.White), maxLines = 1)
            }
          }
          Surface(
            onClick = { launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_ENHANCE) },
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF3B82F6).copy(alpha = 0.25f),
            modifier = Modifier.weight(1f).height(54.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(Icons.Rounded.HighQuality, null, tint = Color(0xFF60A5FA), modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(5.dp))
              Text("4× Enhance", style = MaterialTheme.typography.labelMedium.copy(color = Color.White), maxLines = 1)
            }
          }
        }

        Text(
          text = "Edit your photo",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFFE2E8F0)),
        )

        val gridEntries: List<String?> = listOf(null) + recentPhotos
        LazyColumn(
          modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(gridEntries.chunked(3)) { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              row.forEach { path ->
                if (path == null) {
                  Surface(
                    onClick = { launchImagePick(PhotoPickPurpose.PHOTO_EDITOR_DEFAULT) },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B),
                    modifier =
                      Modifier.weight(1f)
                        .aspectRatio(1f)
                        .border(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .testTag("photo_library_pick_gallery"),
                  ) {
                    Column(
                      modifier = Modifier.fillMaxSize().padding(8.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.Center,
                    ) {
                      Icon(
                        Icons.Rounded.AddPhotoAlternate,
                        contentDescription = "Pick from Gallery",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(30.dp),
                      )
                      Spacer(Modifier.height(4.dp))
                      Text(
                        text = "Gallery",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF38BDF8),
                      )
                    }
                  }
                } else {
                  val thumbBitmap = rememberDecodedImageBitmap(path, maxDim = 384)
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .clickable {
                          showPhotoLibrarySheet = false
                          onOpenPhotoEditor(path, null)
                        },
                    contentAlignment = Alignment.Center,
                  ) {
                    if (thumbBitmap != null) {
                      Image(
                        bitmap = thumbBitmap,
                        contentDescription = "Recent photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                      )
                    } else {
                      Icon(
                        Icons.Rounded.Image,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                      )
                    }
                  }
                }
              }
              repeat((3 - row.size).coerceAtLeast(0)) {
                Spacer(Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }

  if (showAiStudioSheet) {
    AiAdCreativeStudioSheet(
      aiState = aiImageState,
      recentPhotos = recentPhotos,
      studioHistoryPaths = aiStudioImages,
      selectedSourcePath = aiStudioSelectedPhotoPath,
      initialEditMode = aiStudioInitialEditMode,
      onPickSourcePhotoFromGallery = { launchImagePick(PhotoPickPurpose.AI_AD_STUDIO_EDIT) },
      onSelectSourcePath = { aiStudioSelectedPhotoPath = it },
      onGenerateNew = { prompt, preset, aspect, leaveCopySpace, engine ->
        viewModel.generateAdCreativeImage(context, prompt, preset, aspect, leaveCopySpace, engine)
      },
      onEditExisting = { sourcePath, instruction, preset, engine ->
        viewModel.editPhotoWithAi(context, sourcePath, instruction, preset, engine)
      },
      onResetState = viewModel::resetAiImageState,
      onOpenAsAdCreative = { filePath, headline, cta, widthPx, heightPx, includeOverlay ->
        showAiStudioSheet = false
        viewModel.createAdCreativeDesignFromImage(
          filePath = filePath,
          headlineText = headline,
          ctaText = cta,
          targetWidthPx = widthPx,
          targetHeightPx = heightPx,
          includeOverlayCopy = includeOverlay,
          onCreated = onOpenDesign,
        )
      },
      onOpenInPhotoEditor = { filePath ->
        showAiStudioSheet = false
        onOpenPhotoEditor(filePath, "ai_edit")
      },
      onDismiss = { showAiStudioSheet = false },
    )
  }

  if (showCustomSizeDialog) {
    CustomSizeDialog(
      onDismiss = { showCustomSizeDialog = false },
      onCreate = { title, width, height ->
        showCustomSizeDialog = false
        viewModel.createBlankDesign(
          title = title,
          presetName = "Custom",
          widthPx = width,
          heightPx = height,
          onCreated = onOpenDesign,
        )
      },
    )
  }

  renameTarget?.let { target ->
    RenameDialog(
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
private fun RecentDesignCard(
  design: DesignDocument,
  onClick: () -> Unit,
  onRename: () -> Unit,
  onDuplicate: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showMenu by remember { mutableStateOf(false) }
  val cardBg = Color(0xFF131B2E)
  val borderColor = Color(0xFF1E293B)

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = cardBg,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A)),
        contentAlignment = Alignment.Center,
      ) {
        val page = design.activePage
        if (page != null) {
          ArtboardPreview(
            page = page,
            artboardWidthPx = design.widthPx,
            artboardHeightPx = design.heightPx,
            modifier = Modifier.fillMaxSize().padding(8.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = design.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = Color.White),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${design.widthPx} × ${design.heightPx} px",
            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)),
          )
        }
        Box {
          IconButton(onClick = { showMenu = true }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = Color(0xFF94A3B8))
          }
          DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
              text = { Text("Rename") },
              onClick = { showMenu = false; onRename() },
              leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
            )
            DropdownMenuItem(
              text = { Text("Duplicate") },
              onClick = { showMenu = false; onDuplicate() },
              leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
            )
            DropdownMenuItem(
              text = { Text("Delete") },
              onClick = { showMenu = false; onDelete() },
              leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StarterTemplateCard(
  template: StarterTemplate,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cardBg = Color(0xFF131B2E)
  val borderColor = Color(0xFF1E293B)
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = cardBg,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.width(160.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(parseHexColor(template.accentHex).copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = presetIconFor(template.presetName),
          contentDescription = null,
          tint = parseHexColor(template.accentHex),
          modifier = Modifier.size(36.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = template.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = Color.White),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = template.category,
          style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF94A3B8)),
        )
      }
    }
  }
}

@Composable
private fun CustomSizeDialog(
  onDismiss: () -> Unit,
  onCreate: (title: String, width: Int, height: Int) -> Unit,
) {
  var titleText by remember { mutableStateOf("Custom Design") }
  var widthText by remember { mutableStateOf("1080") }
  var heightText by remember { mutableStateOf("1080") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create custom size") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = titleText,
          onValueChange = { titleText = it },
          label = { Text("Design Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = widthText,
            onValueChange = { widthText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Width (px)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = heightText,
            onValueChange = { heightText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Height (px)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val w = widthText.toIntOrNull()?.coerceIn(64, 4096) ?: 1080
          val h = heightText.toIntOrNull()?.coerceIn(64, 4096) ?: 1080
          onCreate(titleText.ifBlank { "Custom Design" }, w, h)
        },
      ) {
        Text("Create")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

@Composable
private fun RenameDialog(
  initialTitle: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var title by remember { mutableStateOf(initialTitle) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rename project") },
    text = {
      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Project title") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
    },
    confirmButton = {
      Button(
        onClick = { if (title.isNotBlank()) onConfirm(title.trim()) },
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

private fun presetIconFor(presetId: String): ImageVector =
  when (presetId) {
    "ig_post", "ig_portrait" -> Icons.Rounded.CropOriginal
    "story" -> Icons.Rounded.WebStories
    "fb_post" -> Icons.Rounded.Image
    "poster" -> Icons.Rounded.Newspaper
    "a4_doc" -> Icons.Rounded.Description
    "presentation" -> Icons.Rounded.Slideshow
    "flyer" -> Icons.Rounded.Description
    "logo" -> Icons.Rounded.Brush
    "biz_card" -> Icons.Rounded.Badge
    else -> Icons.Rounded.AspectRatio
  }
