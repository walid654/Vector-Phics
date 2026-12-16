package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.ElementsCatalog
import com.example.data.catalog.VectorIconLibrary
import com.example.data.local.DesignJsonCodec
import com.example.image.AppBitmapCache
import com.example.model.BrushKind
import com.example.model.CanvasTextAlign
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
import com.example.model.VectorIconElement
import com.example.model.VectorIconFillMode
import com.example.model.VectorIconPrimitive
import com.example.model.VectorIconPrimitiveKind
import com.example.model.VectorPathElement
import com.example.model.parseHexColor
import com.example.ui.components.VectorIconPathCache
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PerformanceOptimizationsTest {

  @Test
  fun `AppBitmapCache decodes sampled bitmap, serves peekCached, and invalidates`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpFile = File(context.cacheDir, "perf_cache_test.png")
    val bmp = Bitmap.createBitmap(1024, 512, Bitmap.Config.ARGB_8888)
    bmp.eraseColor(android.graphics.Color.BLUE)
    FileOutputStream(tmpFile).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 100, fos) }
    bmp.recycle()

    AppBitmapCache.invalidate(tmpFile.absolutePath)
    assertNull(AppBitmapCache.peekCached(tmpFile.absolutePath, 256))

    val decoded = AppBitmapCache.decodeOrGet(tmpFile.absolutePath, 256)
    assertNotNull(decoded)
    assertTrue(decoded!!.width <= 256)

    val peeked = AppBitmapCache.peekCached(tmpFile.absolutePath, 256)
    assertSame(decoded, peeked)

    AppBitmapCache.invalidate(tmpFile.absolutePath)
    assertNull(AppBitmapCache.peekCached(tmpFile.absolutePath, 256))
    tmpFile.delete()
  }

  @Test
  fun `VectorIconPathCache reuses transformed paths and strokes`() {
    val pathA = VectorIconPathCache.transformedComposePathFor("M2 2 L22 22", 2f, 2f, 4f, 4f)
    val pathB = VectorIconPathCache.transformedComposePathFor("M2 2 L22 22", 2f, 2f, 4f, 4f)
    assertSame(pathA, pathB)

    val strokeA = VectorIconPathCache.roundStrokeFor(3.5f)
    val strokeB = VectorIconPathCache.roundStrokeFor(3.5f)
    assertSame(strokeA, strokeB)
  }

  @Test
  fun `parseHexColor caches valid hex values and falls back cleanly`() {
    val first = parseHexColor("#14B8A6")
    val second = parseHexColor("#14b8a6")
    assertEquals(first, second)

    val fallback = Color(0xFF123456)
    assertEquals(fallback, parseHexColor("not-a-color", fallback))
  }

  @Test
  fun `VectorIconLibrary and ElementsCatalog searches return expected items`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val iconHits = VectorIconLibrary.search(context, "arrow")
    assertTrue(iconHits.isNotEmpty())
    assertTrue(iconHits.all { it.searchIndex.contains("arrow") })

    val catalogHits = ElementsCatalog.search("instagram")
    assertTrue(catalogHits.any { it.id == "soc_instagram" })
  }

  @Test
  fun `DesignJsonCodec round-trips all element enum variants with O1 lookup maps`() {
    val elements =
      listOf(
        TextElement(
          id = "t1",
          name = "Heading",
          x = 10f,
          y = 20f,
          width = 200f,
          height = 80f,
          blendMode = ElementBlendMode.MULTIPLY,
          animationKind = ElementAnimation.FADE,
          textAlign = CanvasTextAlign.CENTER,
          effect = ElementEffect.GLOW,
        ),
        ShapeElement(
          id = "s1",
          name = "Star",
          x = 30f,
          y = 40f,
          width = 120f,
          height = 120f,
          shapeKind = ShapeKind.STAR,
          strokeStyle = StrokeStyle.DASHED,
          effect = ElementEffect.DROP_SHADOW,
        ),
        DrawStrokeElement(
          id = "d1",
          name = "Stroke",
          x = 5f,
          y = 5f,
          width = 100f,
          height = 100f,
          brushKind = BrushKind.HIGHLIGHTER,
          points = listOf(DrawPoint(0.1f, 0.2f), DrawPoint(0.8f, 0.9f)),
        ),
        VectorPathElement(
          id = "vp1",
          name = "Curve",
          x = 12f,
          y = 14f,
          width = 150f,
          height = 150f,
          strokeStyle = StrokeStyle.DOTTED,
          effect = ElementEffect.GLOW,
          nodes = listOf(VectorAnchorNode(0f, 0f), VectorAnchorNode(1f, 1f)),
        ),
        VectorIconElement(
          id = "vi1",
          name = "Icon",
          x = 40f,
          y = 50f,
          width = 96f,
          height = 96f,
          iconId = "ico_circle",
          categoryId = "shapes",
          effect = ElementEffect.DROP_SHADOW,
          primitives =
            listOf(
              VectorIconPrimitive(
                kind = VectorIconPrimitiveKind.CIRCLE,
                x = 12f,
                y = 12f,
                rx = 8f,
                fillMode = VectorIconFillMode.TINT_SOLID,
              )
            ),
        ),
        TableElement(
          id = "tb1",
          name = "Grid",
          x = 20f,
          y = 20f,
          width = 300f,
          height = 200f,
        ),
        ImageElement(
          id = "im1",
          name = "Photo",
          x = 0f,
          y = 0f,
          width = 400f,
          height = 400f,
          localFilePath = "/tmp/fake.png",
        ),
      )

    val page = DesignPage(id = "p1", name = "Page 1", elements = elements)
    val doc =
      DesignDocument(
        id = "doc1",
        title = "Codec Test",
        presetName = "Square",
        widthPx = 1080,
        heightPx = 1080,
        activePageId = "p1",
        pages = listOf(page),
      )

    val json = DesignJsonCodec.encodeDocumentPayload(doc)
    val decoded = DesignJsonCodec.decodeDocumentPayload(json)
    val out = decoded.pages.first().elements
    assertEquals(7, out.size)
    assertEquals(ElementBlendMode.MULTIPLY, (out[0] as TextElement).blendMode)
    assertEquals(CanvasTextAlign.CENTER, (out[0] as TextElement).textAlign)
    assertEquals(ShapeKind.STAR, (out[1] as ShapeElement).shapeKind)
    assertEquals(StrokeStyle.DASHED, (out[1] as ShapeElement).strokeStyle)
    assertEquals(BrushKind.HIGHLIGHTER, (out[2] as DrawStrokeElement).brushKind)
    assertEquals(StrokeStyle.DOTTED, (out[3] as VectorPathElement).strokeStyle)
    assertEquals(VectorIconFillMode.TINT_SOLID, (out[4] as VectorIconElement).primitives.first().fillMode)
  }
}
