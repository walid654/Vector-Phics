package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AdCreativePreset
import com.example.ai.FreeAiImageClient
import com.example.ai.ImageAspectOption
import com.example.ai.NanoBananaImageStudio
import com.example.data.repository.DesignRepository
import com.example.model.DesignDocument
import com.example.model.DesignPage
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.newId
import kotlinx.coroutines.test.runTest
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
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NanoBananaImageStudioTest {

  @Test
  fun buildAdCreativePromptFormatsFreeformAndPresetsCorrectly() {
    val freeform =
      NanoBananaImageStudio.buildAdCreativePrompt(
        userPrompt = "  Neon sneaker floating in studio  ",
        preset = AdCreativePreset.FREEFORM,
        aspectOption = ImageAspectOption.SQUARE_1_1,
        leaveCopySafeSpace = true,
      )
    assertEquals("Neon sneaker floating in studio", freeform)

    val hero =
      NanoBananaImageStudio.buildAdCreativePrompt(
        userPrompt = "Luxury glass perfume bottle",
        preset = AdCreativePreset.LUXURY_MINIMAL,
        aspectOption = ImageAspectOption.STORY_9_16,
        leaveCopySafeSpace = true,
      )
    assertTrue(hero.contains("Luxury glass perfume bottle"))
    assertTrue(hero.contains("9:16 Story"))
    assertTrue(hero.contains("travertine", ignoreCase = true))
    assertTrue(hero.contains("headline"))
  }

  @Test
  fun buildEditPromptIncludesSubjectPreservationAndInstruction() {
    val prompt =
      NanoBananaImageStudio.buildEditPrompt(
        userInstruction = "Change backdrop to sunlit coastal marble",
        preset = AdCreativePreset.PROMO_POSTER,
      )
    assertTrue(prompt.contains("Change backdrop to sunlit coastal marble"))
    assertTrue(prompt.contains("Preserve the core subject"))
    assertTrue(prompt.contains("promotional campaign"))
  }

  @Test
  fun scaleBitmapForPromptCapsOversizedInputs() {
    val small = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
    val untouched = NanoBananaImageStudio.scaleBitmapForPrompt(small, maxDim = 1536)
    assertEquals(800, untouched.width)
    assertEquals(600, untouched.height)

    val huge = Bitmap.createBitmap(3072, 1536, Bitmap.Config.ARGB_8888)
    val scaled = NanoBananaImageStudio.scaleBitmapForPrompt(huge, maxDim = 1536)
    assertEquals(1536, scaled.width)
    assertEquals(768, scaled.height)
    small.recycle()
    huge.recycle()
    if (scaled !== huge) scaled.recycle()
  }

  @Test
  fun saveAndListStudioImagesRoundTripsPng() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
    val savedFile = NanoBananaImageStudio.saveStudioBitmap(context, bmp, prefix = "unit_test_ad")
    bmp.recycle()

    assertTrue(savedFile.exists())
    val decoded = BitmapFactory.decodeFile(savedFile.absolutePath)
    assertNotNull(decoded)
    assertEquals(128, decoded.width)
    assertEquals(128, decoded.height)
    decoded.recycle()

    val listed = NanoBananaImageStudio.listStudioImages(context)
    assertTrue(listed.contains(savedFile.absolutePath))
  }

  @Test
  fun createAndEditRejectBlankPromptsWithoutFakeFallback() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val createRes = NanoBananaImageStudio.createImage(context, prompt = "   ")
    assertTrue(createRes.isFailure)

    val editRes = NanoBananaImageStudio.editImage(context, sourceImagePath = "/nonexistent.png", instruction = "")
    assertTrue(editRes.isFailure)
  }

  @Test
  fun aiEditRestorePathsPersistThroughDesignRepository() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = DesignRepository(context)
    val img =
      ImageElement(
        id = newId(),
        name = "Ad Hero",
        localFilePath = "/tmp/ai_edited.png",
        preAiEditFilePath = "/tmp/original.png",
      )
    val frame =
      ShapeElement(
        id = newId(),
        name = "Ad Frame",
        shapeKind = ShapeKind.CIRCLE,
        isFrame = true,
        frameImagePath = "/tmp/frame_ai.png",
        framePreAiEditImagePath = "/tmp/frame_orig.png",
      )
    assertTrue(img.hasAiEditedImage)
    assertTrue(frame.hasAiEditedFrameImage)

    val untouched = ImageElement(localFilePath = "/tmp/clean.png")
    assertFalse(untouched.hasAiEditedImage)

    val doc =
      DesignDocument(
        id = newId(),
        title = "AI Creative Persistence",
        pages = listOf(DesignPage(elements = listOf(img, frame))),
        elementCount = 2,
      )
    val createdId = repo.createDesign(doc).getOrThrow()
    val loaded = repo.getDesign(createdId).getOrNull()
    assertNotNull(loaded)
    val loadedImg = loaded!!.activePage.elements[0] as ImageElement
    val loadedFrame = loaded.activePage.elements[1] as ShapeElement
    assertEquals("/tmp/original.png", loadedImg.preAiEditFilePath)
    assertEquals("/tmp/frame_orig.png", loadedFrame.framePreAiEditImagePath)
    assertTrue(loadedImg.hasAiEditedImage)
    assertTrue(loadedFrame.hasAiEditedFrameImage)
  }

  @Test
  fun friendlyErrorFormatsFreeTierLimitZeroConciselyWithoutRawDump() {
    val rawFreeTierQuota =
      """
      You exceeded your current quota, please check your plan and billing details.
      For more information on this error, head to: https://aistudio.google.com/docs/rate-limits.
      * Quota exceeded for metric: generativelanguage.googleapis.com/generate_content_free_tier_input_token_count, limit: 0, model: gemini-nano-banana-2.1
      * Quota exceeded for metric: generativelanguage.googleapis.com/generate_content_free_tier_requests, limit: 0, model: gemini-nano-banana-2.1
      Please retry in 16h53m27.75524509s.
      """.trimIndent()

    val formatted =
      NanoBananaImageStudio.friendlyAiImageErrorMessage(
        rawMessage = rawFreeTierQuota,
        isQuotaException = true,
      )

    assertTrue(formatted.contains("Blaze", ignoreCase = true))
    assertTrue(formatted.contains("Vector Icon"))
    assertFalse(formatted.contains("https://aistudio.google.com"))
    assertFalse(formatted.contains("generate_content_free_tier"))

    val rateLimitOnly =
      NanoBananaImageStudio.friendlyAiImageErrorMessage(
        rawMessage = "Quota exceeded for requests per minute. Please retry in 42.1923s.",
        isQuotaException = true,
      )
    assertTrue(rateLimitOnly.contains("Rate limit reached"))
    assertTrue(rateLimitOnly.contains("42s"))
  }

  @Test
  fun freeAiClientPicksLowestTrafficCuratedModelAndFreeDimensions() {
    val modelsJson =
      """
      [
        {"name":"BusyAnimeHentai","count":50,"eta":1,"queued":0},
        {"name":"AlbedoBase XL (SDXL)","count":10,"eta":45,"queued":120},
        {"name":"Flux.1-Schnell","count":6,"eta":4,"queued":2},
        {"name":"Juggernaut XL","count":8,"eta":7,"queued":5},
        {"name":"OfflineZero","count":0,"eta":0,"queued":0}
      ]
      """.trimIndent()

    val txtCandidates = FreeAiImageClient.selectLowestTrafficModels(modelsJson, isImg2Img = false)
    assertTrue(txtCandidates.isNotEmpty())
    assertEquals("Flux.1-Schnell", txtCandidates.first().name)
    assertFalse(txtCandidates.any { it.name.contains("Anime") || it.name.contains("Offline") })

    val editCandidates = FreeAiImageClient.selectLowestTrafficModels(modelsJson, isImg2Img = true)
    assertTrue(editCandidates.isNotEmpty())
    assertEquals("Juggernaut XL", editCandidates.first().name)
    assertFalse(editCandidates.any { it.name.contains("Flux", ignoreCase = true) })

    ImageAspectOption.entries.forEach { aspect ->
      val (w, h) = FreeAiImageClient.dimensionsForAspect(aspect)
      assertEquals(0, w % 64)
      assertEquals(0, h % 64)
      assertTrue(w * h <= 512 * 512)
    }

    val (ew, eh) = FreeAiImageClient.img2ImgDimensionsForBitmap(1080, 1920)
    assertEquals(0, ew % 64)
    assertEquals(0, eh % 64)
    assertTrue(ew <= 512 && eh <= 512)
  }

  @Test
  fun gradioSseParserHandlesSingleImageGalleryAndErrors() {
    val singleSse =
      sequenceOf(
        "event: heartbeat",
        "data: null",
        "",
        "event: complete",
        """data: [{"path": "/tmp/gradio/abc/image.webp", "url": "https://black-forest-labs-flux-1-schnell.hf.space/gradio_api/file=/tmp/gradio/abc/image.webp"}, 42]""",
        "",
      )
    val singleUrl =
      FreeAiImageClient.readImageUrlFromGradioSse(
        lines = singleSse,
        baseUrl = "https://black-forest-labs-flux-1-schnell.hf.space",
        apiPrefix = "/gradio_api",
      )
    assertEquals(
      "https://black-forest-labs-flux-1-schnell.hf.space/gradio_api/file=/tmp/gradio/abc/image.webp",
      singleUrl,
    )

    val galleryRelativeJson =
      """[[{"image": {"path": "/tmp/gradio/z1/out.png", "url": "/gradio_api/file=/tmp/gradio/z1/out.png"}, "caption": null}], "99", 99]"""
    val galleryUrl =
      FreeAiImageClient.extractImageUrlFromGradioCompleteJson(
        dataJson = galleryRelativeJson,
        baseUrl = "https://tongyi-mai-z-image-turbo.hf.space",
      )
    assertEquals(
      "https://tongyi-mai-z-image-turbo.hf.space/gradio_api/file=/tmp/gradio/z1/out.png",
      galleryUrl,
    )

    val errorSse =
      sequenceOf(
        "event: error",
        "data: \"You have exceeded your GPU quota.\"",
        "",
      )
    var caught: String? = null
    try {
      FreeAiImageClient.readImageUrlFromGradioSse(
        lines = errorSse,
        baseUrl = "https://black-forest-labs-flux-1-schnell.hf.space",
        apiPrefix = "/gradio_api",
      )
    } catch (e: Exception) {
      caught = e.message
    }
    assertNotNull(caught)
    assertTrue(caught!!.contains("quota", ignoreCase = true))
  }

  @Test
  fun gradioSchemaParserBindsZImageAndEditParametersDynamically() {
    val infoJson =
      """
      {
        "named_endpoints": {
          "/generate": {
            "parameters": [
              {"parameter_name": "prompt", "label": "Prompt", "component": "Textbox", "python_type": {"type": "str"}, "parameter_default": null},
              {"parameter_name": "resolution", "label": "Resolution", "component": "Dropdown", "python_type": {"type": "str"}, "parameter_default": "1024x1024 ( 1:1 )"},
              {"parameter_name": "seed", "label": "Seed", "component": "Number", "python_type": {"type": "int"}, "parameter_default": 42},
              {"parameter_name": "steps", "label": "Steps", "component": "Slider", "python_type": {"type": "int"}, "parameter_default": 8},
              {"parameter_name": "shift", "label": "Shift", "component": "Slider", "python_type": {"type": "float"}, "parameter_default": 3.0},
              {"parameter_name": "random_seed", "label": "Random Seed", "component": "Checkbox", "python_type": {"type": "bool"}, "parameter_default": true},
              {"parameter_name": "gallery", "label": "Gallery", "component": "Gallery", "python_type": {"type": "list"}, "parameter_default": []}
            ]
          }
        }
      }
      """.trimIndent()

    val parsed = FreeAiImageClient.parseGradioInfoJson(infoJson)
    assertNotNull(parsed)
    val endpoint = parsed!!["generate"]
    assertNotNull(endpoint)
    assertEquals(7, endpoint!!.params.size)

    val dummySpace =
      FreeAiImageClient.GradioSpaceSpec(
        id = "z_image_turbo",
        displayName = "Z-Image Turbo",
        baseUrl = "https://tongyi-mai-z-image-turbo.hf.space",
        preferredApiNames = listOf("generate"),
        defaultSteps = 8,
        defaultGuidance = 0.0,
        supportsNegativePrompt = false,
      )
    val payload =
      FreeAiImageClient.buildDynamicGradioDataArray(
        params = endpoint.params,
        space = dummySpace,
        prompt = "Minimalist watch product ad",
        aspectOption = ImageAspectOption.STORY_9_16,
        width = 768,
        height = 1344,
        sourceFileData = null,
      )
    assertEquals(7, payload.length())
    assertEquals("Minimalist watch product ad", payload.getString(0))
    assertEquals("720x1280 ( 9:16 )", payload.getString(1))
    assertEquals(8, payload.getInt(3))
    assertEquals(true, payload.getBoolean(5))

    val networkMsg = FreeAiImageClient.formatMultiProviderExhaustedError(listOf("Z-Image: Unable to resolve host"))
    assertTrue(networkMsg.contains("internet connection", ignoreCase = true))

    val quotaMsg = FreeAiImageClient.formatMultiProviderExhaustedError(listOf("FLUX: ZeroGPU quota exceeded"))
    assertTrue(quotaMsg.contains("burst limit", ignoreCase = true))
  }
}
