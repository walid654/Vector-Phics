package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiIconGenerator
import com.example.data.catalog.CatalogItem
import com.example.data.catalog.ElementsCatalog
import com.example.data.catalog.ElementsCategory
import com.example.data.local.VectorPhicsDatabase
import com.example.export.ArtboardExportEngine
import com.example.model.BrushKind
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.DrawPoint
import com.example.model.DrawStrokeElement
import com.example.model.ElementAnimation
import com.example.model.ElementBlendMode
import com.example.model.ElementEffect
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.TableElement
import com.example.model.TextElement
import com.example.model.VectorAnchorNode
import com.example.model.VectorPathElement
import com.example.model.recomputeCurvatureHandles
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DesignRepositoryTest {

  private lateinit var database: VectorPhicsDatabase
  private lateinit var repository: DesignRepository

  @Before
  fun setUp() {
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
  }

  @Test
  fun createUpdateDuplicateAndDeleteDesignPersistsElementsCleanly() = runTest {
    val textEl = TextElement(id = "t1", name = "Headline", text = "Studio Launch", fontSizeSp = 64f)
    val shapeEl =
      ShapeElement(
        id = "s1",
        name = "Badge",
        shapeKind = ShapeKind.STAR,
        fillColorHex = "#FB7185",
      )
    val page = DesignPage(id = "p1", name = "Page 1", backgroundColorHex = "#F8FAFC", elements = listOf(shapeEl, textEl))
    val doc =
      DesignDocument(
        id = "d1",
        title = "Launch Poster",
        presetName = "Poster",
        widthPx = 1080,
        heightPx = 1350,
        activePageId = "p1",
        pages = listOf(page),
        elementCount = 2,
      )

    val createRes = repository.createDesign(doc)
    assertTrue(createRes.isSuccess)

    val observed = repository.observeDesigns().first()
    assertEquals(1, observed.size)
    assertEquals("Launch Poster", observed.first().title)
    assertEquals(2, observed.first().activePage.elements.size)

    val updated = observed.first().copy(title = "Launch Poster v2")
    assertTrue(repository.updateDesign(updated).isSuccess)
    val fetched = repository.getDesign("d1").getOrNull()
    assertNotNull(fetched)
    assertEquals("Launch Poster v2", fetched?.title)
    assertEquals(ShapeKind.STAR, (fetched?.activePage?.elements?.first() as? ShapeElement)?.shapeKind)

    val copyId = repository.duplicateDesign(fetched!!).getOrThrow()
    val allAfterCopy = repository.observeDesigns().first()
    assertEquals(2, allAfterCopy.size)
    assertTrue(allAfterCopy.any { it.id == copyId && it.title == "Launch Poster v2 (Copy)" })

    assertTrue(repository.deleteDesign("d1").isSuccess)
    assertNull(repository.getDesign("d1").getOrNull())
    assertEquals(1, repository.observeDesigns().first().size)
  }

  @Test
  fun drawStrokeTableGroupAndFormattingRoundTripCorrectly() = runTest {
    val bulletText =
      TextElement(
        id = "t_bullet",
        groupId = "grp_1",
        text = "first\nsecond",
        isUppercase = true,
        isBulletList = true,
        effect = ElementEffect.GLOW,
        gradientHexEnd = "#FB7185",
      )
    assertEquals("• FIRST\n• SECOND", bulletText.formattedDisplayText())

    val poly =
      ShapeElement(
        id = "s_poly",
        groupId = "grp_1",
        shapeKind = ShapeKind.POLYGON,
        sides = 8,
        strokeStyle = StrokeStyle.DASHED,
        strokeWidthDp = 4f,
        effect = ElementEffect.DROP_SHADOW,
      )
    val stroke =
      DrawStrokeElement(
        id = "draw_1",
        brushKind = BrushKind.HIGHLIGHTER,
        colorHex = "#F59E0B",
        strokeWidthPx = 18f,
        points = listOf(DrawPoint(0f, 0f), DrawPoint(0.5f, 0.8f), DrawPoint(1f, 0.2f)),
      )
    val table =
      TableElement(
        id = "tbl_1",
        rows = 2,
        columns = 2,
        cells = listOf("Q1", "Q2", "120", "185"),
        borderWidthDp = 3f,
      )
    val page =
      DesignPage(
        id = "p_adv",
        name = "Advanced",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(bulletText, poly, stroke, table),
      )
    val doc =
      DesignDocument(
        id = "d_adv",
        title = "Studio Tools Test",
        presetName = "Poster",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p_adv",
        pages = listOf(page),
        elementCount = 4,
      )

    assertTrue(repository.createDesign(doc).isSuccess)
    val loaded = repository.getDesign("d_adv").getOrNull()
    assertNotNull(loaded)
    val elements = loaded!!.activePage.elements
    assertEquals(4, elements.size)

    val loadedText = elements[0] as TextElement
    assertEquals("grp_1", loadedText.groupId)
    assertTrue(loadedText.isBulletList)
    assertEquals(ElementEffect.GLOW, loadedText.effect)
    assertEquals("#FB7185", loadedText.gradientHexEnd)

    val loadedPoly = elements[1] as ShapeElement
    assertEquals("grp_1", loadedPoly.groupId)
    assertEquals(8, loadedPoly.sides)
    assertEquals(StrokeStyle.DASHED, loadedPoly.strokeStyle)
    assertEquals(ElementEffect.DROP_SHADOW, loadedPoly.effect)

    val loadedStroke = elements[2] as DrawStrokeElement
    assertEquals(BrushKind.HIGHLIGHTER, loadedStroke.brushKind)
    assertEquals(3, loadedStroke.points.size)
    assertEquals(0.8f, loadedStroke.points[1].yFraction, 0.001f)

    val loadedTable = elements[3] as TableElement
    assertEquals(2, loadedTable.rows)
    assertEquals(2, loadedTable.columns)
    assertEquals(listOf("Q1", "Q2", "120", "185"), loadedTable.cells)
    assertEquals(3f, loadedTable.borderWidthDp, 0.001f)
  }

  @Test
  fun imageElementFrameMetadataAndSvgExportRoundTrip() = runTest {
    val frameShape =
      ShapeElement(
        id = "s_frame",
        name = "Hero Frame",
        shapeKind = ShapeKind.CIRCLE,
        isFrame = true,
        frameImagePath = "/tmp/sample.png",
        labelText = "SALE",
        comment = "Review frame contrast",
        linkUrl = "https://vectorphics.app",
        altText = "Circular promo badge",
        animationKind = ElementAnimation.POP,
        animationDurationMs = 950,
      )
    val imgEl =
      ImageElement(
        id = "img_1",
        name = "Product",
        localFilePath = "/tmp/product.png",
        cornerRadiusDp = 16f,
        borderColorHex = "#4F46E5",
        borderWidthDp = 4f,
        comment = "Center align",
      )
    val page =
      DesignPage(
        id = "p_meta",
        name = "Page 1",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(frameShape, imgEl),
      )
    val doc =
      DesignDocument(
        id = "d_meta",
        title = "Metadata Export",
        presetName = "Instagram Post (4:5)",
        widthPx = 1080,
        heightPx = 1350,
        activePageId = "p_meta",
        pages = listOf(page),
        elementCount = 2,
        isStarred = true,
        isAvailableOffline = true,
        folderName = "Brand Kit",
        accessLevel = "Anyone with link can view",
        collaborators = listOf("alex@studio.dev"),
        exportCount = 3,
      )

    assertTrue(repository.createDesign(doc).isSuccess)
    val fetched = repository.getDesign("d_meta").getOrNull()!!
    assertTrue(fetched.isStarred)
    assertTrue(fetched.isAvailableOffline)
    assertEquals("Brand Kit", fetched.folderName)
    assertEquals("Anyone with link can view", fetched.accessLevel)
    assertEquals(listOf("alex@studio.dev"), fetched.collaborators)
    assertEquals(3, fetched.exportCount)

    val loadedFrame = fetched.activePage.elements[0] as ShapeElement
    assertTrue(loadedFrame.isFrame)
    assertEquals("/tmp/sample.png", loadedFrame.frameImagePath)
    assertEquals("SALE", loadedFrame.labelText)
    assertEquals("Review frame contrast", loadedFrame.comment)
    assertEquals("https://vectorphics.app", loadedFrame.linkUrl)
    assertEquals("Circular promo badge", loadedFrame.altText)
    assertEquals(ElementAnimation.POP, loadedFrame.animationKind)
    assertEquals(950, loadedFrame.animationDurationMs)

    val loadedImg = fetched.activePage.elements[1] as ImageElement
    assertEquals("/tmp/product.png", loadedImg.localFilePath)
    assertEquals(16f, loadedImg.cornerRadiusDp, 0.001f)
    assertEquals("#4F46E5", loadedImg.borderColorHex)

    val svg = ArtboardExportEngine.buildSvgDocument(page, 1080, 1350, transparentBackground = true)
    assertTrue(svg.startsWith("<svg"))
    assertTrue(svg.contains("SALE"))
    assertTrue(svg.endsWith("</svg>"))
  }

  @Test
  fun backgroundRemovalIsolatesCenterSubjectAndPreservesOriginalPath() = runTest {
    val w = 120
    val h = 120
    val pixels = IntArray(w * h)
    for (y in 0 until h) {
      for (x in 0 until w) {
        // Subtle light studio gradient background
        val shade = 240 + (y * 12) / h
        val isSubject = x in 32..88 && y in 28..92
        pixels[y * w + x] =
          if (isSubject) android.graphics.Color.argb(255, 79, 70, 229)
          else android.graphics.Color.argb(255, shade, shade + 2, 255)
      }
    }
    val src = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
    src.setPixels(pixels, 0, w, 0, 0, w, h)

    val cutout = com.example.image.BackgroundRemovalEngine.isolateForegroundAlgorithmic(src)
    val cornerAlpha = (cutout.getPixel(4, 4) ushr 24) and 0xFF
    val centerAlpha = (cutout.getPixel(60, 60) ushr 24) and 0xFF

    assertEquals(0, cornerAlpha)
    assertEquals(255, centerAlpha)
    src.recycle()
    cutout.recycle()

    val imgWithBgRemoved =
      ImageElement(
        id = "img_cutout",
        localFilePath = "/tmp/cutout.png",
        originalFilePath = "/tmp/original.png",
      )
    val page = DesignPage(id = "p_bg", elements = listOf(imgWithBgRemoved))
    val doc =
      DesignDocument(
        id = "d_bg",
        title = "BG Cutout",
        presetName = "Square",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p_bg",
        pages = listOf(page),
        elementCount = 1,
      )
    assertTrue(repository.createDesign(doc).isSuccess)
    val loaded = repository.getDesign("d_bg").getOrNull()!!.activePage.elements.first() as ImageElement
    assertTrue(loaded.hasRemovedBackground)
    assertEquals("/tmp/original.png", loaded.originalFilePath)
  }

  @Test
  fun vectorPathAndCurvatureHandlesRoundTripAndSvgExport() = runTest {
    val rectShape =
      ShapeElement(
        id = "s_conv",
        x = 100f,
        y = 120f,
        width = 300f,
        height = 240f,
        shapeKind = ShapeKind.RECTANGLE,
        fillColorHex = "#4F46E5",
        gradientHexEnd = "#FB7185",
        gradientAngleDeg = 90f,
      )
    val convertedNodes = rectShape.toVectorNodes()
    assertEquals(4, convertedNodes.size)

    val rawCurve =
      listOf(
        VectorAnchorNode(0.0f, 0.5f, isSmooth = true),
        VectorAnchorNode(0.5f, 0.0f, isSmooth = true),
        VectorAnchorNode(1.0f, 0.5f, isSmooth = true),
        VectorAnchorNode(0.5f, 1.0f, isSmooth = true),
      )
    val smoothNodes = recomputeCurvatureHandles(rawCurve, isClosed = true)
    assertTrue(kotlin.math.abs(smoothNodes[1].handleOutDx) > 0.05f)

    val vectorEl =
      VectorPathElement(
        id = "vp_1",
        name = "Curvature Shape",
        x = 120f,
        y = 140f,
        width = 400f,
        height = 360f,
        nodes = smoothNodes,
        isClosed = true,
        fillColorHex = "#4F46E5",
        gradientHexEnd = "#FB7185",
        gradientAngleDeg = 135f,
        strokeColorHex = "#0F172A",
        strokeWidthDp = 3f,
      )
    val page =
      DesignPage(
        id = "p_vec",
        name = "Vector",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(rectShape, vectorEl),
      )
    val doc =
      DesignDocument(
        id = "d_vec",
        title = "Vector Bezier",
        presetName = "Square",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p_vec",
        pages = listOf(page),
        elementCount = 2,
      )

    assertTrue(repository.createDesign(doc).isSuccess)
    val loaded = repository.getDesign("d_vec").getOrNull()!!
    val loadedShape = loaded.activePage.elements[0] as ShapeElement
    assertEquals(90f, loadedShape.gradientAngleDeg, 0.01f)

    val loadedVec = loaded.activePage.elements[1] as VectorPathElement
    assertEquals(4, loadedVec.nodes.size)
    assertTrue(loadedVec.isClosed)
    assertEquals("#FB7185", loadedVec.gradientHexEnd)
    assertEquals(135f, loadedVec.gradientAngleDeg, 0.01f)
    assertTrue(loadedVec.nodes[1].isSmooth)

    val svg = ArtboardExportEngine.buildSvgDocument(page, 1080, 1080, transparentBackground = false)
    assertTrue(svg.contains("<path d=\"M"))
    assertTrue(svg.contains(" C"))
    assertTrue(svg.contains(" Z\""))
  }

  @Test
  fun imageEnhancerUpscalesUpTo4xPreservesAlphaAndRoundTrips() = runTest {
    val w = 32
    val h = 24
    val pixels = IntArray(w * h)
    for (y in 0 until h) {
      for (x in 0 until w) {
        val isFg = x in 8..23 && y in 6..17
        pixels[y * w + x] =
          if (isFg) {
            val stripe = if ((x + y) % 2 == 0) 90 else 170
            android.graphics.Color.argb(255, stripe, 110, 210)
          } else {
            android.graphics.Color.argb(0, 0, 0, 0)
          }
      }
    }
    val src = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
    src.setPixels(pixels, 0, w, 0, 0, w, h)

    val enhanced4x =
      com.example.image.ImageEnhancerEngine.enhanceBitmapAlgorithmic(
        source = src,
        scaleFactor = 4,
        preset = com.example.image.EnhancePreset.CRISP,
      )
    assertEquals(w * 4, enhanced4x.width)
    assertEquals(h * 4, enhanced4x.height)
    assertEquals(0, (enhanced4x.getPixel(2, 2) ushr 24) and 0xFF)
    assertEquals(255, (enhanced4x.getPixel(64, 48) ushr 24) and 0xFF)

    // Verify fine high-frequency texture contrast inside subject is NOT smoothed away
    var minStripeLuma = 255f
    var maxStripeLuma = 0f
    for (py in 40..56) {
      for (px in 52..76) {
        val c = enhanced4x.getPixel(px, py)
        val y =
          0.299f * ((c ushr 16) and 0xFF) +
            0.587f * ((c ushr 8) and 0xFF) +
            0.114f * (c and 0xFF)
        if (y < minStripeLuma) minStripeLuma = y
        if (y > maxStripeLuma) maxStripeLuma = y
      }
    }
    assertTrue(
      "Fine micro-detail contrast must remain strong and never over-smoothed (delta=${maxStripeLuma - minStripeLuma})",
      (maxStripeLuma - minStripeLuma) >= 18f,
    )
    src.recycle()
    enhanced4x.recycle()

    // Verify 1600x1200 source is decoded cleanly at full native resolution for 4x enhance
    val appCtx = ApplicationProvider.getApplicationContext<Context>()
    val hiResFile = java.io.File(appCtx.cacheDir, "test_enh_1600x1200.png")
    val hiBmp = android.graphics.Bitmap.createBitmap(1600, 1200, android.graphics.Bitmap.Config.ARGB_8888)
    hiBmp.eraseColor(android.graphics.Color.rgb(120, 140, 160))
    java.io.FileOutputStream(hiResFile).use { fos ->
      hiBmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos)
    }
    hiBmp.recycle()
    val resHi =
      com.example.image.ImageEnhancerEngine.enhanceImage(
        context = appCtx,
        sourceImagePath = hiResFile.absolutePath,
        scaleFactor = 4,
        preset = com.example.image.EnhancePreset.PORTRAIT,
      ).getOrThrow()
    assertEquals(1600, resHi.inputWidth)
    assertEquals(1200, resHi.inputHeight)
    assertEquals(4096, resHi.outputWidth)
    assertEquals(3072, resHi.outputHeight)
    hiResFile.delete()
    java.io.File(resHi.enhancedFilePath).delete()

    val enhancedImg =
      ImageElement(
        id = "img_enh",
        localFilePath = "/tmp/enhanced_4x.png",
        unenhancedFilePath = "/tmp/raw.png",
        enhancedScale = 4,
      )
    val enhancedFrame =
      ShapeElement(
        id = "shp_enh",
        isFrame = true,
        frameImagePath = "/tmp/frame_4x.png",
        frameUnenhancedImagePath = "/tmp/frame_raw.png",
        frameEnhancedScale = 4,
      )
    val page = DesignPage(id = "p_enh", elements = listOf(enhancedImg, enhancedFrame))
    val doc =
      DesignDocument(
        id = "d_enh",
        title = "Enhanced Assets",
        presetName = "Square",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p_enh",
        pages = listOf(page),
        elementCount = 2,
      )
    assertTrue(repository.createDesign(doc).isSuccess)
    val loaded = repository.getDesign("d_enh").getOrNull()!!.activePage.elements
    val loadedImg = loaded[0] as ImageElement
    val loadedFrame = loaded[1] as ShapeElement
    assertTrue(loadedImg.hasEnhancedImage)
    assertEquals(4, loadedImg.enhancedScale)
    assertEquals("/tmp/raw.png", loadedImg.unenhancedFilePath)
    assertTrue(loadedFrame.hasEnhancedFrameImage)
    assertEquals(4, loadedFrame.frameEnhancedScale)
    assertEquals("/tmp/frame_raw.png", loadedFrame.frameUnenhancedImagePath)
  }

  @Test
  fun multiStopRadialGradientsAndVideoRemovalAndPhotoMatrixWorkCleanly() = runTest {
    val stops = listOf("#7C3AED", "#EC4899", "#F59E0B")
    val shape =
      ShapeElement(
        id = "s_grad",
        shapeKind = ShapeKind.CIRCLE,
        fillColorHex = stops.first(),
        gradientHexEnd = stops.last(),
        gradientStopsHex = stops,
        isRadialGradient = true,
        gradientAngleDeg = 135f,
      )
    val text =
      TextElement(
        id = "t_grad",
        text = "GRADIENT",
        colorHex = stops.first(),
        gradientHexEnd = stops.last(),
        gradientStopsHex = stops,
        isRadialGradient = true,
        gradientAngleDeg = 90f,
      )
    val vec =
      VectorPathElement(
        id = "v_grad",
        nodes =
          listOf(
            VectorAnchorNode(0f, 0f),
            VectorAnchorNode(1f, 0f),
            VectorAnchorNode(0.5f, 1f),
          ),
        isClosed = true,
        fillColorHex = stops.first(),
        gradientHexEnd = stops.last(),
        gradientStopsHex = stops,
        isRadialGradient = false,
        gradientAngleDeg = 225f,
      )
    val page = DesignPage(id = "p_grad", elements = listOf(shape, vec, text))
    val doc =
      DesignDocument(
        id = "d_grad",
        title = "Gradient Stops Test",
        presetName = "Instagram Post",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p_grad",
        pages = listOf(page),
        elementCount = 3,
      )

    assertTrue(repository.createDesign(doc).isSuccess)
    val loaded = repository.getDesign("d_grad").getOrNull()!!.activePage.elements
    val loadedShape = loaded[0] as ShapeElement
    val loadedVec = loaded[1] as VectorPathElement
    val loadedText = loaded[2] as TextElement

    assertEquals(stops, loadedShape.gradientStopsHex)
    assertTrue(loadedShape.isRadialGradient)
    assertEquals(stops, loadedVec.gradientStopsHex)
    assertEquals(225f, loadedVec.gradientAngleDeg, 0.01f)
    assertEquals(stops, loadedText.gradientStopsHex)
    assertTrue(loadedText.isRadialGradient)
    assertEquals(90f, loadedText.gradientAngleDeg, 0.01f)

    val svg = ArtboardExportEngine.buildSvgDocument(page, 1080, 1080, transparentBackground = false)
    assertTrue(svg.startsWith("<svg") && svg.endsWith("</svg>"))

    assertTrue(
      com.example.data.catalog.TemplatesCatalog.presets.none {
        it.category.equals("Video", ignoreCase = true) || it.name.contains("YouTube", ignoreCase = true)
      },
    )
    assertTrue(
      com.example.data.catalog.TemplatesCatalog.starterTemplates.none {
        it.category.equals("Video", ignoreCase = true) ||
          it.category.contains("YouTube", ignoreCase = true) ||
          it.presetName.contains("YouTube", ignoreCase = true)
      },
    )

    val cm =
      com.example.image.PhotoEditEngine.buildAndroidColorMatrix(
        com.example.image.PhotoAdjustState(
          brightness = 15f,
          contrast = 20f,
          saturation = -10f,
          temperature = 25f,
          filterPreset = com.example.image.PhotoFilterPreset.VIVID,
        ),
      )
    assertEquals(20, cm.array.size)
  }

  @Test
  fun elementBlendModesPersistAndRenderAndExportCleanly() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bgShape =
      ShapeElement(
        id = "blend_bg",
        shapeKind = ShapeKind.RECTANGLE,
        x = 50f,
        y = 50f,
        width = 300f,
        height = 300f,
        fillColorHex = "#3B82F6",
        blendMode = ElementBlendMode.NORMAL,
      )
    val overlayShape =
      ShapeElement(
        id = "blend_shp",
        shapeKind = ShapeKind.CIRCLE,
        x = 120f,
        y = 120f,
        width = 240f,
        height = 240f,
        fillColorHex = "#F43F5E",
        blendMode = ElementBlendMode.MULTIPLY,
      )
    val screenText =
      TextElement(
        id = "blend_txt",
        text = "BLEND",
        x = 80f,
        y = 200f,
        width = 220f,
        height = 90f,
        colorHex = "#10B981",
        blendMode = ElementBlendMode.SCREEN,
      )
    val diffImg =
      ImageElement(
        id = "blend_img",
        localFilePath = "/tmp/blend_test.png",
        x = 140f,
        y = 140f,
        width = 180f,
        height = 180f,
        blendMode = ElementBlendMode.DIFFERENCE,
      )
    val colorDodgeShape =
      ShapeElement(
        id = "blend_dodge",
        shapeKind = ShapeKind.STAR,
        x = 160f,
        y = 160f,
        width = 120f,
        height = 120f,
        fillColorHex = "#F59E0B",
        blendMode = ElementBlendMode.COLOR_DODGE,
      )
    val overlayBlendShape =
      ShapeElement(
        id = "blend_ov",
        shapeKind = ShapeKind.HEART,
        x = 90f,
        y = 90f,
        width = 140f,
        height = 140f,
        fillColorHex = "#8B5CF6",
        blendMode = ElementBlendMode.OVERLAY,
      )

    val page =
      DesignPage(
        id = "p_blend",
        elements = listOf(bgShape, overlayShape, screenText, diffImg, colorDodgeShape, overlayBlendShape),
      )
    val doc =
      DesignDocument(
        id = "d_blend",
        title = "Blend Modes Test",
        presetName = "Square",
        widthPx = 540,
        heightPx = 540,
        activePageId = "p_blend",
        pages = listOf(page),
        elementCount = page.elements.size,
      )

    assertTrue(repository.createDesign(doc).isSuccess)
    val loaded = repository.getDesign("d_blend").getOrNull()!!.activePage.elements
    assertEquals(ElementBlendMode.MULTIPLY, (loaded[1] as ShapeElement).blendMode)
    assertEquals(ElementBlendMode.SCREEN, (loaded[2] as TextElement).blendMode)
    assertEquals(ElementBlendMode.DIFFERENCE, (loaded[3] as ImageElement).blendMode)
    assertEquals(ElementBlendMode.COLOR_DODGE, (loaded[4] as ShapeElement).blendMode)
    assertEquals(ElementBlendMode.OVERLAY, (loaded[5] as ShapeElement).blendMode)

    val svg = ArtboardExportEngine.buildSvgDocument(page, 540, 540, transparentBackground = false)
    assertTrue(svg.contains("mix-blend-mode:multiply"))
    assertTrue(svg.contains("mix-blend-mode:screen"))
    assertTrue(svg.contains("mix-blend-mode:difference"))

    val rendered = ArtboardExportEngine.renderPageToBitmap(context, page, 540, 540, 270, 270)
    assertEquals(270, rendered.width)
    assertEquals(270, rendered.height)
    rendered.recycle()
  }

  @Test
  fun all36ShapesProduceVectorNodesAndRenderCleanly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals(36, ShapeKind.entries.size)

    val shapes =
      ShapeKind.entries.mapIndexed { idx, kind ->
        val el =
          ShapeElement(
            id = "s_all_$idx",
            shapeKind = kind,
            x = 20f + (idx % 6) * 80f,
            y = 20f + (idx / 6) * 80f,
            width = 70f,
            height = 70f,
            fillColorHex = "#4F46E5",
          )
        assertTrue("Expected vector nodes for $kind", el.toVectorNodes().isNotEmpty())
        el
      }
    val page = DesignPage(id = "p_all_shapes", elements = shapes)
    val bmp = ArtboardExportEngine.renderPageToBitmap(context, page, 520, 520, 260, 260)
    assertEquals(260, bmp.width)
    assertEquals(260, bmp.height)
    bmp.recycle()
  }

  @Test
  fun elementsCatalogCategoriesSearchAndBitmapMaterializationWork() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()

    ElementsCategory.entries.filter { it != ElementsCategory.PHOTOS }.forEach { category ->
      val items = ElementsCatalog.itemsForCategory(category)
      assertTrue("Category ${category.title} should not be empty", items.isNotEmpty())
    }

    val igResults = ElementsCatalog.search("instagram")
    assertTrue(igResults.any { it.title.contains("Instagram", ignoreCase = true) })

    val heartResults = ElementsCatalog.search("heart")
    assertTrue(heartResults.isNotEmpty())

    val threeDResults = ElementsCatalog.search("3d")
    assertTrue(threeDResults.any { it.category == ElementsCategory.THREED })

    val sampleGraphic =
      ElementsCatalog.socialItems.first { it.graphicKey == "soc_instagram" }
    val outPath = ElementsCatalog.materializeGraphicBitmap(context, sampleGraphic, sizePx = 128)
    val outFile = File(outPath)
    assertTrue(outFile.exists() && outFile.length() > 0L)
    val decoded: Bitmap? = BitmapFactory.decodeFile(outPath)
    assertNotNull(decoded)
    assertEquals(128, decoded!!.width)
    assertEquals(128, decoded.height)
    decoded.recycle()
    outFile.delete()
  }

  @Test
  @GraphicsMode(GraphicsMode.Mode.NATIVE)
  fun aiIconGeneratorParsesSvgCommandsAndRendersTransparent512Png() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val payload =
      """
      {
        "title": "Rocket Spark",
        "paths": [
          {
            "d": "M 50 12 C 66 26 70 50 62 72 L 38 72 C 30 50 34 26 50 12 Z",
            "fillHex": "#4F46E5",
            "strokeHex": "#1E1B4B",
            "strokeWidth": 3.0
          },
          {
            "d": "M 42 42 A 8 8 0 1 0 58 42 A 8 8 0 1 0 42 42 Z",
            "fillHex": "#F59E0B"
          },
          {
            "d": "M 40 74 Q 50 90 60 74 L 50 86 Z",
            "fillHex": "#F43F5E"
          }
        ]
      }
      """.trimIndent()

    val spec = AiIconGenerator.parseSpecFromJson(payload, fallbackTitle = "Fallback")
    assertEquals("Rocket Spark", spec.title)
    assertEquals(3, spec.paths.size)

    val outFile = File(context.cacheDir, "test_ai_rocket.png")
    if (outFile.exists()) outFile.delete()

    AiIconGenerator.renderVectorSpecToFile(outFile, spec, sizePx = 512)
    assertTrue(outFile.exists() && outFile.length() > 0L)

    val bmp = BitmapFactory.decodeFile(outFile.absolutePath)
    assertNotNull(bmp)
    assertEquals(512, bmp.width)
    assertEquals(512, bmp.height)
    assertEquals(0, Color.alpha(bmp.getPixel(4, 4)))
    assertTrue(Color.alpha(bmp.getPixel(256, 256)) > 0)
    bmp.recycle()
    outFile.delete()
  }

  @Test
  fun aiIconGeneratorRetriesWithExponentialBackoffOn503Errors() = runTest {
    var attempts = 0
    val recordedDelays = mutableListOf<Long>()

    val result =
      AiIconGenerator.executeWithRetry(
        maxRetries = 3,
        initialDelayMs = 10L,
        onRetry = { _, delayMs -> recordedDelays.add(delayMs) },
      ) {
        attempts++
        if (attempts < 3) {
          throw RuntimeException("503 Service Unavailable: Model is experiencing high demand")
        }
        "ok"
      }

    assertEquals("ok", result)
    assertEquals(3, attempts)
    assertEquals(listOf(10L, 20L), recordedDelays)
    assertTrue(AiIconGenerator.isRetryableError(RuntimeException("429 Resource exhausted")))
    assertTrue(!AiIconGenerator.isRetryableError(IllegalArgumentException("Bad prompt")))
  }
}
