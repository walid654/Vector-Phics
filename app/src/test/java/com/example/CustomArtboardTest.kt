package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.VectorPhicsDatabase
import com.example.data.repository.DesignRepository
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.ShapeElement
import com.example.ui.components.ArtboardUnit
import com.example.ui.components.computeArtboardRatioSummary
import com.example.ui.editor.EditorViewModel
import com.example.ui.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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
class CustomArtboardTest {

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

  @Test
  fun artboardUnitConversionsAndRatioSummaryWorkAccurately() {
    assertEquals(1080, ArtboardUnit.PX.toPixels(1080f))
    assertEquals(1200, ArtboardUnit.IN.toPixels(4f))
    assertEquals("4", ArtboardUnit.IN.formatFromPixels(1200))
    assertEquals(1181, ArtboardUnit.CM.toPixels(10f))
    assertEquals(591, ArtboardUnit.MM.toPixels(50f))

    assertEquals("1:1 • Square", computeArtboardRatioSummary(1080, 1080))
    assertEquals("9:16 • Portrait", computeArtboardRatioSummary(1080, 1920))
    assertEquals("16:9 • Landscape", computeArtboardRatioSummary(1920, 1080))
  }

  @Test
  fun homeViewModelCreatesCustomArtboardWithCustomSizeAndBackground() = runTest {
    val homeVm = HomeViewModel(repository)
    var createdId: String? = null

    homeVm.createBlankDesign(
      title = "Banner Custom",
      presetName = "Custom",
      widthPx = 1600,
      heightPx = 900,
      backgroundColorHex = "#0F172A",
      onCreated = { createdId = it },
    )

    val designs = repository.observeDesigns().first { it.isNotEmpty() }
    ShadowLooper.idleMainLooper()
    val loaded = designs.first()
    assertEquals("Banner Custom", loaded.title)
    assertEquals("Custom", loaded.presetName)
    assertEquals(1600, loaded.widthPx)
    assertEquals(900, loaded.heightPx)
    assertEquals("#0F172A", loaded.activePage.backgroundColorHex)
    if (createdId != null) {
      assertEquals(createdId, loaded.id)
    }
  }

  @Test
  fun editorViewModelSupportsMultiArtboardPagesAndCustomCreation() = runTest {
    val page1 =
      DesignPage(
        id = "p1",
        name = "Page 1",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(ShapeElement(id = "el1", name = "Box")),
      )
    val doc =
      DesignDocument(
        id = "doc_pages",
        title = "Multi Artboard",
        presetName = "Custom",
        widthPx = 1200,
        heightPx = 800,
        activePageId = "p1",
        pages = listOf(page1),
        elementCount = 1,
      )
    repository.createDesign(doc)

    val vm = EditorViewModel(repository, doc.id)
    vm.uiState.first { !it.isLoading }
    ShadowLooper.idleMainLooper()

    vm.addArtboardPage(name = "Page 2", backgroundColorHex = "#DBEAFE")
    val afterAdd = vm.uiState.value.design!!
    assertEquals(2, afterAdd.pages.size)
    assertEquals("Page 2", afterAdd.activePage.name)
    assertEquals("#DBEAFE", afterAdd.activePage.backgroundColorHex)

    vm.switchPage("p1")
    assertEquals("p1", vm.uiState.value.design!!.activePage.id)

    vm.duplicateActivePage()
    val afterDup = vm.uiState.value.design!!
    assertEquals(3, afterDup.pages.size)
    assertTrue(afterDup.activePage.name.contains("Copy"))
    assertEquals(1, afterDup.activePage.elements.size)
    assertNotEquals("el1", afterDup.activePage.elements.first().id)

    val dupId = afterDup.activePage.id
    vm.deletePage(dupId)
    assertEquals(2, vm.uiState.value.design!!.pages.size)

    var newCustomId: String? = null
    vm.createCustomBlankDesign(
      title = "Flyer Custom",
      presetName = "Custom",
      widthPx = 1500,
      heightPx = 2100,
      backgroundColorHex = "#FEF3C7",
      onCreated = { newCustomId = it },
    )

    val createdList = repository.observeDesigns().first { list -> list.any { it.title == "Flyer Custom" } }
    ShadowLooper.idleMainLooper()
    val createdDoc = createdList.first { it.title == "Flyer Custom" }
    assertEquals(1500, createdDoc.widthPx)
    assertEquals(2100, createdDoc.heightPx)
    assertEquals("#FEF3C7", createdDoc.activePage.backgroundColorHex)
    if (newCustomId != null) {
      assertEquals(newCustomId, createdDoc.id)
    }
  }

  @Test
  fun starterTemplatesProvideDefaultWhiteBlankArtboards() = runTest {
    assertTrue(com.example.data.catalog.TemplatesCatalog.starterTemplates.isNotEmpty())
    com.example.data.catalog.TemplatesCatalog.starterTemplates.forEach { template ->
      val page = template.pageFactory()
      assertEquals("#FFFFFF", page.backgroundColorHex)
      assertTrue(
        "Expected empty blank artboard for ${template.title}",
        page.elements.isEmpty(),
      )
    }
  }
}
