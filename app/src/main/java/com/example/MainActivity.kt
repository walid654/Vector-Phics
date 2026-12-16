package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.configureAppCheck
import com.example.data.repository.DesignRepository
import com.example.image.BackgroundRemovalEngine
import com.example.ui.editor.EditorScreen
import com.example.ui.editor.EditorViewModel
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.photoeditor.PhotoEditorScreen
import com.example.ui.theme.VectorPhicsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_EDITOR = "editor/{designId}"
const val ROUTE_PHOTO_EDITOR = "photo_editor?path={path}&tool={tool}"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure 120Hz high-refresh-rate display mode preference and minimal post processing
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
        window.let { win ->
            val lp = win.attributes
            win.decorView.display?.supportedModes?.maxByOrNull { it.refreshRate }?.let { mode ->
                lp.preferredDisplayModeId = mode.modeId
                win.attributes = lp
            }
        }
    }
    if (android.os.Build.VERSION.SDK_INT >= 34) {
        try {
            window.let { win ->
                val lp = win.attributes
                val method = lp.javaClass.getMethod("setPreferredFrameRate", Float::class.java)
                method.invoke(lp, 120f)
                win.attributes = lp
            }
        } catch (_: Exception) {}
    }
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        window.setPreferMinimalPostProcessing(true)
    }

    // Configure Firebase App Check with launch intent before setContent or any Firebase AI calls
    configureAppCheck(this, intent)

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
    )

    setContent { VectorPhicsRoot() }

    lifecycleScope.launch(Dispatchers.IO) {
      delay(800L)
      BackgroundRemovalEngine.prefetchSubjectModel(applicationContext)
    }
  }
}

@Composable
fun VectorPhicsRoot() {
  VectorPhicsTheme(darkTheme = true) {
    StudioNav()
  }
}

@Composable
private fun StudioNav() {
  val context = LocalContext.current
  val navController = rememberNavController()
  val repository = remember(context) { DesignRepository(context.applicationContext) }

  val homeViewModel: HomeViewModel =
    viewModel(
      key = "home_studio",
      factory = HomeViewModel.provideFactory(repository),
    )

  NavHost(
    navController = navController,
    startDestination = ROUTE_HOME,
    enterTransition = { fadeIn(animationSpec = tween(180)) },
    exitTransition = { fadeOut(animationSpec = tween(140)) },
    popEnterTransition = { fadeIn(animationSpec = tween(180)) },
    popExitTransition = { fadeOut(animationSpec = tween(140)) },
  ) {
    composable(ROUTE_HOME) {
      HomeScreen(
        viewModel = homeViewModel,
        onOpenDesign = { designId -> navController.navigate("editor/$designId") },
        onOpenPhotoEditor = { path, toolHint ->
          val encPath = Uri.encode(path)
          val encTool = Uri.encode(toolHint.orEmpty())
          navController.navigate("photo_editor?path=$encPath&tool=$encTool")
        },
      )
    }

    composable(
      route = ROUTE_EDITOR,
      arguments = listOf(navArgument("designId") { type = NavType.StringType }),
    ) { backStackEntry ->
      val designId = backStackEntry.arguments?.getString("designId") ?: return@composable
      val editorViewModel: EditorViewModel =
        viewModel(
          key = "editor_$designId",
          factory = EditorViewModel.provideFactory(repository, designId),
        )

      EditorScreen(
        viewModel = editorViewModel,
        designsStateFlow = homeViewModel.designsState,
        onNavigateHome = { navController.popBackStack(ROUTE_HOME, inclusive = false) },
        onSwitchDesign = { targetId ->
          navController.navigate("editor/$targetId") {
            popUpTo(ROUTE_HOME) { inclusive = false }
          }
        },
      )
    }

    composable(
      route = ROUTE_PHOTO_EDITOR,
      arguments =
        listOf(
          navArgument("path") {
            type = NavType.StringType
            defaultValue = ""
          },
          navArgument("tool") {
            type = NavType.StringType
            defaultValue = ""
          },
        ),
    ) { backStackEntry ->
      val path = Uri.decode(backStackEntry.arguments?.getString("path").orEmpty())
      val tool = Uri.decode(backStackEntry.arguments?.getString("tool").orEmpty()).takeIf { it.isNotBlank() }
      if (path.isBlank()) {
        navController.popBackStack()
      } else {
        PhotoEditorScreen(
          sourceImagePath = path,
          initialToolHint = tool,
          onClose = { navController.popBackStack() },
          onOpenInDesign = { finalPath ->
            homeViewModel.createDesignFromImageFile(finalPath, "Edited Photo") { designId ->
              navController.navigate("editor/$designId") {
                popUpTo(ROUTE_HOME) { inclusive = false }
              }
            }
          },
        )
      }
    }
  }
}
