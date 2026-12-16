package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioToolMode
import com.example.ui.editor.DesignCanvasWorkspace
import com.example.ui.theme.VectorPhicsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ZoomProportionsRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun zoomedArtboardAndHalfSizeShapePreserveExactProportionsWithoutClamping() {
    val halfShape =
      ShapeElement(
        id = "half_box",
        name = "Half Box",
        x = 0f,
        y = 0f,
        width = 540f,
        height = 540f,
        shapeKind = ShapeKind.RECTANGLE,
      )
    val page =
      DesignPage(
        id = "p1",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(halfShape),
      )
    val doc =
      DesignDocument(
        id = "d1",
        title = "Zoom Ratio Check",
        presetName = "Instagram Post",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p1",
        pages = listOf(page),
        elementCount = 1,
      )

    var zoomState by mutableFloatStateOf(1f)
    var panState by mutableStateOf(Offset.Zero)

    composeTestRule.setContent {
      VectorPhicsTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 520.dp)) {
          DesignCanvasWorkspace(
            design = doc,
            selectedIds = emptySet(),
            multiSelectMode = false,
            isGroupedSelection = false,
            zoomScale = zoomState,
            panOffset = panState,
            showGrid = false,
            snapToGuides = false,
            highContrastGuides = false,
            activeGuides = emptyList(),
            activeToolMode = StudioToolMode.SELECT,
            activeBrush = null,
            isEraserActive = false,
            brushColorHex = "#0F172A",
            brushStrokeWidthPx = 8f,
            draftPathNodes = emptyList(),
            selectedDraftNodeIndex = null,
            isDirectNodeEditing = false,
            selectedVectorNodeIndex = null,
            onUpdateZoomAndPan = { z, p ->
              zoomState = z
              panState = p
            },
            onSnapGuidesChanged = {},
            onSelectElement = { _, _ -> },
            onClearSelection = {},
            onBeginGesture = {},
            onDragSelected = { _, _ -> },
            onUpdateElementLive = { _, _ -> },
            onCommitGesture = {},
            onCancelGesture = {},
            onDoubleTapText = {},
            onDoubleTapShape = {},
            onDoubleTapTable = {},
            onCommitDrawStroke = {},
            onEraseAt = {},
            onAddPenNode = { _, _, _ -> },
            onUpdatePenHandles = { _, _ -> },
            onMoveDraftNode = { _, _, _ -> },
            onToggleDraftNodeSmooth = {},
            onFinishDraftPath = {},
            onSelectVectorNode = {},
            onDragVectorNode = { _, _, _, _ -> },
            onDragVectorHandle = { _, _, _, _, _ -> },
            onCommitVectorNodeGesture = {},
            onOpenComment = {},
            onDuplicateSelected = {},
            onDeleteSelected = {},
            onToggleGroup = {},
            onToggleLock = {},
            onOpenMoreSheet = {},
            modifier = Modifier.size(width = 360.dp, height = 520.dp),
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    val art1x = composeTestRule.onNodeWithTag("artboard_elements_layer").fetchSemanticsNode().size
    val shape1x = composeTestRule.onNodeWithTag("artboard_shape_half_box").fetchSemanticsNode().size
    assertEquals(0.5f, shape1x.width.toFloat() / art1x.width.toFloat(), 0.02f)

    // Zoom in to 3.5x (well above viewport width 360.dp!)
    composeTestRule.runOnUiThread { zoomState = 3.5f }
    composeTestRule.waitForIdle()

    val art35x = composeTestRule.onNodeWithTag("artboard_elements_layer").fetchSemanticsNode().size
    val shape35x = composeTestRule.onNodeWithTag("artboard_shape_half_box").fetchSemanticsNode().size

    // Artboard must actually grow ~3.5x beyond the 360dp viewport instead of clamping!
    assertTrue(
      "Artboard width should scale ~3.5x beyond viewport, was ${art35x.width} vs 1x=${art1x.width}",
      art35x.width > art1x.width * 3.2f,
    )
    // Half-size shape must remain strictly 50% of the artboard width & height at 3.5x zoom!
    assertEquals(0.5f, shape35x.width.toFloat() / art35x.width.toFloat(), 0.02f)
    assertEquals(0.5f, shape35x.height.toFloat() / art35x.height.toFloat(), 0.02f)
  }
}
