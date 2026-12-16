package com.example.data.catalog

import android.content.Context
import android.graphics.RectF
import androidx.test.core.app.ApplicationProvider
import com.example.ai.SvgPathParser
import com.example.data.local.DesignJsonCodec
import com.example.export.ArtboardExportEngine
import com.example.model.DesignPage
import com.example.model.ElementEffect
import com.example.model.VectorIconElement
import com.example.model.VectorIconPrimitiveKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VectorIconLibraryTest {

  private fun appContext(): Context = ApplicationProvider.getApplicationContext()

  @Test
  fun svgPathParserHandlesCompactArcFlagsCleanly() {
    val samples =
      listOf(
        "M12 2a4 4 0 014 4v2a4 4 0 01-8 0V6a4 4 0 014-4z",
        "M4 12A8 8 0 0120 12A8 8 0 014 12z",
        "M2 12a2 2 0 004 0a2 2 0 00-4 0",
        "M5 5h14v14H5z",
      )
    samples.forEach { d ->
      val path = SvgPathParser.parse(d)
      val bounds = RectF()
      @Suppress("DEPRECATION")
      path.computeBounds(bounds, true)
      assertTrue(
        "Expected non-zero geometry for SVG path: $d (got $bounds)",
        bounds.width() > 0f || bounds.height() > 0f,
      )
    }
  }

  @Test
  @GraphicsMode(GraphicsMode.Mode.NATIVE)
  fun allThousandVectorIconsLoadAndParseAcrossTenCategories() {
    val context = appContext()
    val all = VectorIconLibrary.loadAll(context)
    assertEquals("Expected all 1,000 vector icons loaded", 1000, all.size)

    val grouped = VectorIconLibrary.groupedByCategory(context)
    assertEquals(10, grouped.size)
    VectorIconCategory.entries.forEach { cat ->
      val entries = grouped[cat].orEmpty()
      assertEquals("Category ${cat.label} must contain exactly 100 icons", 100, entries.size)
    }

    assertNotNull(VectorIconLibrary.findById(context, "select"))
    assertNotNull(VectorIconLibrary.findById(context, "eyedropper-add"))
    assertNotNull(VectorIconLibrary.findById(context, "scissors-in-circle"))
    assertNotNull(VectorIconLibrary.findById(context, "arrow-up"))

    all.forEach { entry ->
      assertTrue("Icon ${entry.id} must have primitives", entry.primitives.isNotEmpty())
      entry.primitives.forEach { prim ->
        if (prim.kind == VectorIconPrimitiveKind.PATH) {
          val path = SvgPathParser.parse(prim.d)
          val bounds = RectF()
          @Suppress("DEPRECATION")
          path.computeBounds(bounds, true)
          assertTrue(
            "Icon ${entry.id} path '${prim.d}' parsed to empty geometry ($bounds)",
            bounds.width() > 0f || bounds.height() > 0f,
          )
        }
      }
    }
  }

  @Test
  fun vectorIconSearchFindsRelevantIconsAcrossCategories() {
    val context = appContext()
    val scissorsHits = VectorIconLibrary.search(context, "scissors")
    assertTrue("Search 'scissors' should return results", scissorsHits.isNotEmpty())
    assertTrue(scissorsHits.any { it.id == "scissors" })

    val arrowHits = VectorIconLibrary.search(context, "arrow")
    assertTrue("Search 'arrow' should match many arrow icons", arrowHits.size >= 20)
  }

  @Test
  @GraphicsMode(GraphicsMode.Mode.NATIVE)
  fun vectorIconElementPersistsRendersToBitmapAndExportsAsPureSvg() {
    val context = appContext()
    val entry = VectorIconLibrary.findById(context, "eyedropper-add")!!
    val element =
      VectorIconElement(
        id = "vec_icon_1",
        name = entry.displayName,
        x = 60f,
        y = 60f,
        width = 180f,
        height = 180f,
        iconId = entry.id,
        categoryId = entry.category.id,
        primitives = entry.primitives,
        fillColorHex = "#4F46E5",
        gradientHexEnd = "#FB7185",
        strokeWidthScale = 1.25f,
        effect = ElementEffect.DROP_SHADOW,
      )
    val page =
      DesignPage(
        id = "p1",
        name = "Page 1",
        backgroundColorHex = "#FFFFFF",
        elements = listOf(element),
      )

    // 1. JSON persistence round-trip
    val encoded = DesignJsonCodec.encodePages(listOf(page))
    val decodedPages = DesignJsonCodec.decodePages(encoded)
    assertEquals(1, decodedPages.size)
    val restored = decodedPages.first().elements.first() as VectorIconElement
    assertEquals(element.iconId, restored.iconId)
    assertEquals(element.categoryId, restored.categoryId)
    assertEquals(element.primitives.size, restored.primitives.size)
    assertEquals(element.fillColorHex, restored.fillColorHex)
    assertEquals(element.gradientHexEnd, restored.gradientHexEnd)
    assertEquals(element.strokeWidthScale, restored.strokeWidthScale, 0.001f)
    assertEquals(element.effect, restored.effect)

    // 2. Bitmap render (non-blank pixels)
    val bmp =
      ArtboardExportEngine.renderPageToBitmap(
        context = context,
        page = page,
        artboardWidth = 300,
        artboardHeight = 300,
      )
    var nonWhitePixels = 0
    for (py in 60 until 240 step 3) {
      for (px in 60 until 240 step 3) {
        if (bmp.getPixel(px, py) != android.graphics.Color.WHITE) {
          nonWhitePixels++
        }
      }
    }
    assertTrue("Rendered bitmap should draw non-white icon strokes/fills", nonWhitePixels > 10)
    bmp.recycle()

    // 3. True vector SVG export (no <image> raster tag)
    val svg = ArtboardExportEngine.buildSvgDocument(page, width = 300, height = 300)
    assertTrue("SVG should contain vector primitives", svg.contains("<path") || svg.contains("<circle"))
    assertFalse("SVG export of VectorIconElement must NOT embed raster <image>", svg.contains("<image"))
  }

  @Test
  fun aiIconGeneratorDetectsRetryableWrappedAndUnexpectedErrors() {
    assertTrue(
      com.example.ai.AiIconGenerator.isRetryableError(
        RuntimeException("Something unexpected happened.")
      )
    )
    assertTrue(
      com.example.ai.AiIconGenerator.isRetryableError(
        RuntimeException("Wrapper", java.io.IOException("Connection reset by peer"))
      )
    )
    assertFalse(
      com.example.ai.AiIconGenerator.isRetryableError(
        IllegalArgumentException("Bad prompt")
      )
    )
  }

  @Test
  @GraphicsMode(GraphicsMode.Mode.NATIVE)
  fun aiIconGeneratorHandlesGradientsBackdropRemovalAndKeywordNormalization() {
    assertEquals(
      "facebook icon",
      com.example.ai.AiIconGenerator.normalizeIconKeyword("please make facebook icon"),
    )
    assertEquals(
      "mango",
      com.example.ai.AiIconGenerator.normalizeIconKeyword("create a mango"),
    )

    val studioJson =
      """
      {
        "title": "Golden Mango",
        "paths": [
          {
            "d": "M 22 86 A 28 6 0 1 0 78 86 A 28 6 0 1 0 22 86 Z",
            "fillHex": "#0F172A",
            "opacity": 0.15
          },
          {
            "d": "M 48 22 C 70 18 82 38 74 64 C 66 86 36 90 24 72 C 14 54 26 26 48 22 Z",
            "fillHex": "#FACC15",
            "gradientEndHex": "#EA580C",
            "gradientAngleDeg": 135,
            "opacity": 1.0
          },
          {
            "d": "M 34 36 C 40 30 50 30 52 38 C 46 38 38 44 34 52 Z",
            "fillHex": "#FFFFFF",
            "opacity": 0.35
          }
        ]
      }
      """.trimIndent()

    val spec = com.example.ai.AiIconGenerator.parseSpecFromJson(studioJson, "Mango")
    assertEquals(3, spec.paths.size)
    assertEquals("#EA580C", spec.paths[1].gradientEndHex)
    assertEquals(0.35f, spec.paths[2].opacity, 0.001f)

    val context = appContext()
    val outFile = java.io.File(context.cacheDir, "test_mango_gradient.png")
    if (outFile.exists()) outFile.delete()
    com.example.ai.AiIconGenerator.renderVectorSpecToFile(outFile, spec, sizePx = 512)
    val rendered = android.graphics.BitmapFactory.decodeFile(outFile.absolutePath)
    assertNotNull(rendered)
    assertEquals(512, rendered.width)
    assertEquals(0, android.graphics.Color.alpha(rendered.getPixel(4, 4)))
    assertTrue(android.graphics.Color.alpha(rendered.getPixel(256, 256)) > 0)
    rendered.recycle()
    outFile.delete()

    // Test flood-fill solid white studio backdrop removal preserves enclosed inner white pixels
    val studio = android.graphics.Bitmap.createBitmap(64, 64, android.graphics.Bitmap.Config.ARGB_8888)
    studio.eraseColor(android.graphics.Color.WHITE)
    val c = android.graphics.Canvas(studio)
    val ringPaint =
      android.graphics.Paint().apply {
        color = android.graphics.Color.parseColor("#2563EB")
        style = android.graphics.Paint.Style.STROKE
        strokeWidth = 8f
      }
    c.drawCircle(32f, 32f, 18f, ringPaint)
    val stripped = com.example.ai.AiIconGenerator.stripSolidStudioBackground(studio, targetSizePx = 64)
    assertEquals(0, android.graphics.Color.alpha(stripped.getPixel(2, 2)))
    assertEquals(255, android.graphics.Color.alpha(stripped.getPixel(32, 32)))
    studio.recycle()
    stripped.recycle()
  }

  @Test
  fun blendTabIsPositionedBetweenElementsAndText() {
    val tabs = com.example.ui.editor.EditorToolTab.entries
    val elementsIdx = tabs.indexOf(com.example.ui.editor.EditorToolTab.ELEMENTS)
    val blendIdx = tabs.indexOf(com.example.ui.editor.EditorToolTab.BLEND)
    val textIdx = tabs.indexOf(com.example.ui.editor.EditorToolTab.TEXT)
    assertTrue(elementsIdx >= 0)
    assertEquals(elementsIdx + 1, blendIdx)
    assertEquals(blendIdx + 1, textIdx)
  }
}
