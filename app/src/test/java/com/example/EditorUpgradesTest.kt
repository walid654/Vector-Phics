package com.example

import android.content.Context
import androidx.core.content.res.ResourcesCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.TemplatesCatalog
import com.example.data.local.DesignJsonCodec
import com.example.data.local.VectorPhicsDatabase
import com.example.data.repository.DesignRepository
import com.example.export.ArtboardExportEngine
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StudioFonts
import com.example.model.TextElement
import com.example.model.VectorPathElement
import com.example.ui.editor.ContextSheet
import com.example.ui.editor.EditorViewModel
import com.example.ui.editor.PathfinderOp
import com.example.ui.editor.ReflectDirection
import com.example.ui.editor.VectorPathfinderEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EditorUpgradesTest {

  private lateinit var database: VectorPhicsDatabase
  private lateinit var repository: DesignRepository
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    val context = ApplicationProvider.getApplicationContext<Context>()
    database =
      Room.inMemoryDatabaseBuilder(context, VectorPhicsDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository = DesignRepository(database.designDao())
  }

  @After
  fun tearDown() {
    database.close()
    Dispatchers.resetMain()
  }

  private fun createViewModelWithElements(elements: List<com.example.model.CanvasElement>): EditorViewModel {
    val page = DesignPage(id = "p1", name = "Page 1", backgroundColorHex = "#FFFFFF", elements = elements)
    val doc =
      DesignDocument(
        id = "doc_test",
        title = "Upgrades Test",
        presetName = "Instagram Post",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p1",
        pages = listOf(page),
        elementCount = elements.size,
      )
    kotlinx.coroutines.runBlocking { repository.createDesign(doc) }
    val vm = EditorViewModel(repository, doc.id)
    kotlinx.coroutines.runBlocking {
      vm.uiState.first { !it.isLoading }
    }
    ShadowLooper.idleMainLooper()
    return vm
  }

  @Test
  fun pathfinderSupportsUniteSubtractIntersectExcludeAndCompoundHoles() {
    val outer =
      ShapeElement(
        id = "outer",
        name = "Outer",
        x = 100f,
        y = 100f,
        width = 300f,
        height = 300f,
        shapeKind = ShapeKind.RECTANGLE,
        fillColorHex = "#0D9488",
      )
    val inner =
      ShapeElement(
        id = "inner",
        name = "Inner",
        x = 175f,
        y = 175f,
        width = 150f,
        height = 150f,
        shapeKind = ShapeKind.CIRCLE,
        fillColorHex = "#FB7185",
      )
    val shifted =
      ShapeElement(
        id = "shifted",
        name = "Shifted",
        x = 250f,
        y = 200f,
        width = 250f,
        height = 250f,
        shapeKind = ShapeKind.RECTANGLE,
        fillColorHex = "#4F46E5",
      )

    val united = VectorPathfinderEngine.combine(listOf(outer, shifted), PathfinderOp.UNITE)
    assertNotNull(united)
    assertEquals(100f, united!!.x, 2f)
    assertEquals(100f, united.y, 2f)
    assertEquals(400f, united.width, 2f)
    assertEquals(350f, united.height, 2f)
    assertTrue(united.nodes.size >= 4)

    val subtractedHole = VectorPathfinderEngine.combine(listOf(outer, inner), PathfinderOp.SUBTRACT)
    assertNotNull(subtractedHole)
    assertNotNull("Subtracting an interior shape should produce a compound path with hole", subtractedHole!!.compoundSvgPath)
    assertTrue(subtractedHole.compoundSvgPath!!.contains("M "))

    val intersected = VectorPathfinderEngine.combine(listOf(outer, shifted), PathfinderOp.INTERSECT)
    assertNotNull(intersected)
    assertEquals(250f, intersected!!.x, 2f)
    assertEquals(200f, intersected.y, 2f)
    assertEquals(150f, intersected.width, 2f)
    assertEquals(200f, intersected.height, 2f)

    val excluded = VectorPathfinderEngine.combine(listOf(outer, shifted), PathfinderOp.EXCLUDE)
    assertNotNull(excluded)
    assertTrue(excluded!!.nodes.isNotEmpty())
  }

  @Test
  fun viewModelPathfinderReplacesSelectedShapesWithResultPath() = runTest {
    val s1 = ShapeElement(id = "s1", x = 100f, y = 100f, width = 200f, height = 200f, shapeKind = ShapeKind.RECTANGLE)
    val s2 = ShapeElement(id = "s2", x = 200f, y = 150f, width = 200f, height = 200f, shapeKind = ShapeKind.CIRCLE)
    val vm = createViewModelWithElements(listOf(s1, s2))

    vm.selectElement("s1", additive = false)
    vm.selectElement("s2", additive = true)
    vm.applyPathfinder(PathfinderOp.UNITE)

    val page = vm.uiState.value.design!!.activePage
    assertEquals(1, page.elements.size)
    assertTrue(page.elements.first() is VectorPathElement)
    assertEquals(setOf(page.elements.first().id), vm.uiState.value.selectedIds)
  }

  @Test
  fun zoomSupportsUpTo1600Percent() = runTest {
    val vm = createViewModelWithElements(emptyList())
    vm.setZoomScale(16.0f)
    assertEquals(16.0f, vm.uiState.value.zoomScale, 0.001f)

    vm.setZoomScale(25.0f)
    assertEquals(16.0f, vm.uiState.value.zoomScale, 0.001f)

    vm.setZoomScale(0.05f)
    assertEquals(0.15f, vm.uiState.value.zoomScale, 0.001f)
  }

  @Test
  fun gentleIncrementalDraggingBreaksFreeFromSnapWithoutTrapping() = runTest {
    // Center snap line on 1080px canvas for a 200px wide box is x = 440f.
    val box = ShapeElement(id = "box", x = 440f, y = 440f, width = 200f, height = 200f)
    val vm = createViewModelWithElements(listOf(box))
    vm.selectElement("box", additive = false)
    vm.setZoomScale(1.0f)

    vm.beginElementGesture()
    // Move slightly right by 2px multiple times (cumulative = 10px > ~7px threshold).
    repeat(5) { vm.dragSelectedElements(2f, 0f) }
    vm.commitElementGesture()

    val moved = vm.uiState.value.design!!.activePage.elements.first()
    assertEquals(450f, moved.x, 0.01f)
  }

  @Test
  fun reflectionCreatesMirroredCopyInAllFourDirectionsAndFlipWorksInPlace() = runTest {
    val shape = ShapeElement(id = "s1", x = 300f, y = 400f, width = 200f, height = 100f)
    val vm = createViewModelWithElements(listOf(shape))

    // Test Reflect UP
    vm.selectElement("s1", additive = false)
    vm.reflectSelected(ReflectDirection.UP, opacityMultiplier = 0.6f, gapPx = 10f)
    val upCopy = vm.uiState.value.selectedElements.first()
    assertTrue(upCopy.flipY)
    assertFalse(upCopy.flipX)
    assertEquals(290f, upCopy.y, 0.5f)
    assertEquals(0.6f, upCopy.opacity, 0.01f)

    // Test Reflect DOWN from original
    vm.selectElement("s1", additive = false)
    vm.reflectSelected(ReflectDirection.DOWN, opacityMultiplier = 0.5f, gapPx = 10f)
    val downCopy = vm.uiState.value.selectedElements.first()
    assertTrue(downCopy.flipY)
    assertEquals(510f, downCopy.y, 0.5f)

    // Test Reflect LEFT from original
    vm.selectElement("s1", additive = false)
    vm.reflectSelected(ReflectDirection.LEFT, opacityMultiplier = 1.0f, gapPx = 10f)
    val leftCopy = vm.uiState.value.selectedElements.first()
    assertTrue(leftCopy.flipX)
    assertFalse(leftCopy.flipY)
    assertEquals(90f, leftCopy.x, 0.5f)

    // Test Reflect RIGHT from original
    vm.selectElement("s1", additive = false)
    vm.reflectSelected(ReflectDirection.RIGHT, opacityMultiplier = 1.0f, gapPx = 10f)
    val rightCopy = vm.uiState.value.selectedElements.first()
    assertTrue(rightCopy.flipX)
    assertEquals(510f, rightCopy.x, 0.5f)

    // Test Flip In-Place
    vm.selectElement("s1", additive = false)
    vm.flipSelectedInPlace(horizontal = true, vertical = true)
    val flippedOriginal = vm.uiState.value.selectedElements.first()
    assertTrue(flippedOriginal.flipX)
    assertTrue(flippedOriginal.flipY)
  }

  @Test
  fun banglaFontsAndRichTextPropertiesPersistAndExportCleanly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val banglaFonts = StudioFonts.all.filter { it.isBangla }
    assertEquals(8, banglaFonts.size)
    banglaFonts.forEach { font ->
      val tf = ResourcesCompat.getFont(context, font.resId)
      assertNotNull("Expected bundled TTF resource for ${font.displayName}", tf)
    }

    assertTrue(TemplatesCatalog.fontCombinations.any { it.id == "bangla_editorial" })

    val banglaText =
      TextElement(
        id = "bn_1",
        name = "Bangla Title",
        x = 120f,
        y = 180f,
        width = 600f,
        height = 140f,
        text = "সোনার বাংলা",
        fontFamilyKey = "noto_sans_bengali",
        fontSizeSp = 64f,
        colorHex = "#FFFFFF",
        backgroundColorHex = "#0D9488",
        backgroundCornerRadiusDp = 16f,
        strokeColorHex = "#0F172A",
        strokeWidthDp = 4f,
        flipX = true,
      )
    val compoundPath =
      VectorPathElement(
        id = "vp_1",
        x = 100f,
        y = 400f,
        width = 200f,
        height = 200f,
        compoundSvgPath = "M 0 0 L 1000 0 L 1000 1000 L 0 1000 Z M 300 300 L 700 300 L 700 700 L 300 700 Z",
        fillColorHex = "#4F46E5",
      )
    val page = DesignPage(id = "p1", elements = listOf(banglaText, compoundPath))
    val doc = DesignDocument(id = "d_json", title = "Roundtrip", presetName = "IG", widthPx = 1080, heightPx = 1080, activePageId = "p1", pages = listOf(page))

    val encoded = DesignJsonCodec.encodePages(doc.pages)
    val decodedPage = DesignJsonCodec.decodePages(encoded).first()
    val decodedText = decodedPage.elements[0] as TextElement
    val decodedPath = decodedPage.elements[1] as VectorPathElement

    assertEquals("#0D9488", decodedText.backgroundColorHex)
    assertEquals("#0F172A", decodedText.strokeColorHex)
    assertEquals(4f, decodedText.strokeWidthDp, 0.01f)
    assertTrue(decodedText.flipX)
    assertNotNull(decodedPath.compoundSvgPath)

    val svg = ArtboardExportEngine.buildSvgDocument(decodedPage, doc.widthPx, doc.heightPx, transparentBackground = false)
    assertTrue(svg.contains("fill-rule=\"evenodd\""))
    assertTrue(svg.contains("paint-order=\"stroke fill\""))
    assertTrue(svg.contains("scale(-1 1)"))
  }

  @Test
  fun animationSheetIsRemovedAndPathfinderReflectExist() {
    val names = ContextSheet.entries.map { it.name }.toSet()
    assertFalse("ContextSheet should no longer contain ANIMATE", "ANIMATE" in names)
    assertTrue("PATHFINDER" in names)
    assertTrue("REFLECT" in names)
  }

  @Test
  fun customFontsResolutionCleanArtboardDefaultAndMockupsCategory() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = createViewModelWithElements(emptyList())
    assertFalse("Editor artboard grid should default to clean off state", vm.uiState.value.showGrid)

    val customKey = StudioFonts.customFontKeyForFile("Hind_Siliguri_Custom_1700000000.ttf")
    assertEquals("Hind Siliguri Custom", StudioFonts.displayNameForKey(context, customKey))

    assertEquals(12, com.example.data.catalog.ElementsCategory.entries.size)
    assertTrue(
      com.example.data.catalog.ElementsCategory.entries.any {
        it == com.example.data.catalog.ElementsCategory.MOCKUPS
      }
    )
    assertTrue(com.example.data.catalog.ElementsCatalog.itemsForCategory(com.example.data.catalog.ElementsCategory.MOCKUPS).isNotEmpty())
  }
}
