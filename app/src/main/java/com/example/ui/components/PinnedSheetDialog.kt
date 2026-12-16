package com.example.ui.components

import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

/**
 * Fixed-height bottom-anchored dialog sheet that remains completely stationary when the software
 * keyboard opens or is dismissed via the down-arrow. Only internal scrollable content consumes
 * IME bottom insets so the outer panel never drops down or jumps.
 */
@Composable
fun PinnedSheetDialog(
  onDismissRequest: () -> Unit,
  heightFraction: Float = 0.90f,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  content: @Composable ColumnScope.() -> Unit,
) {
  Dialog(
    onDismissRequest = onDismissRequest,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
      ),
  ) {
    val view = LocalView.current
    SideEffect {
      val window = (view.parent as? DialogWindowProvider)?.window
      if (window != null) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
      }
    }

    val scrimInteraction = remember { MutableInteractionSource() }
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.45f))
          .statusBarsPadding()
          .clickable(
            interactionSource = scrimInteraction,
            indication = null,
            onClick = onDismissRequest,
          ),
      contentAlignment = Alignment.BottomCenter,
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = containerColor,
        tonalElevation = 2.dp,
        shadowElevation = 12.dp,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 640.dp)
            .fillMaxHeight(heightFraction.coerceIn(0.45f, 0.96f))
            .pointerInput(Unit) {
              // Consume background taps inside the sheet so scrim dismiss never triggers on sheet clicks
              awaitPointerEventScope {
                while (true) {
                  awaitPointerEvent()
                }
              }
            },
      ) {
        Column(modifier = Modifier.fillMaxSize(), content = content)
      }
    }
  }
}

tailrec fun Context.findActivityWindow(): android.view.Window? =
  when (this) {
    is android.app.Activity -> window
    is ContextWrapper -> baseContext.findActivityWindow()
    else -> null
  }
