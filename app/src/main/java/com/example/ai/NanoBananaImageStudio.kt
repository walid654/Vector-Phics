package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.media.ExifInterface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.firebase.isFirebaseConfigured
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

enum class AdCreativePreset(
  val id: String,
  val label: String,
  val subtitle: String,
  val promptDirective: String,
) {
  PRODUCT_HERO(
    id = "product_hero",
    label = "Product Hero",
    subtitle = "Crisp commercial spotlight",
    promptDirective =
      "High-converting commercial product photography ad creative, crisp studio key lighting, clean sculptural podium, rich contrast, negative space for campaign headline.",
  ),
  PROMO_POSTER(
    id = "promo_poster",
    label = "Promo Poster",
    subtitle = "Vibrant campaign visual",
    promptDirective =
      "Modern high-impact promotional campaign key visual, vibrant dimensional lighting, sleek studio reflections, bold commercial advertising aesthetic.",
  ),
  LUXURY_MINIMAL(
    id = "luxury_minimal",
    label = "Luxury Minimal",
    subtitle = "Warm editorial marble",
    promptDirective =
      "Minimalist luxury editorial advertisement scene, natural travertine stone pedestal, warm golden sunlight shadows, refined high-fashion brand look.",
  ),
  LIFESTYLE_AD(
    id = "lifestyle_ad",
    label = "Lifestyle Ad",
    subtitle = "Natural sunlit scene",
    promptDirective =
      "Authentic aspirational lifestyle advertisement photography, warm natural daylight, creamy shallow depth of field, vibrant editorial color grading.",
  ),
  FREEFORM(
    id = "freeform",
    label = "Custom Image",
    subtitle = "Pure prompt synthesis",
    promptDirective = "",
  ),
}

enum class ImageAspectOption(
  val id: String,
  val label: String,
  val widthPx: Int,
  val heightPx: Int,
) {
  SQUARE_1_1("square_1_1", "1:1 Post", 1080, 1080),
  PORTRAIT_4_5("portrait_4_5", "4:5 Feed", 1080, 1350),
  STORY_9_16("story_9_16", "9:16 Story", 1080, 1920),
  BANNER_16_9("banner_16_9", "16:9 Banner", 1920, 1080),
}

enum class ImageStudioEngine(
  val id: String,
  val label: String,
  val subtitle: String,
) {
  FREE_FAST_CLOUD("free_fast", "Free Multi-Cloud", "Z-Image • FLUX • SD 3.5 • Free 5+"),
  NANO_BANANA_BLAZE("nano_banana", "Nano Banana 2.1", "Firebase Blaze billing required"),
}

data class AiCreatedImageResult(
  val filePath: String,
  val width: Int,
  val height: Int,
  val promptUsed: String,
  val isEdit: Boolean,
  val engineLabel: String = "Free Fast AI",
)

sealed interface ImageGenUiState {
  data object Idle : ImageGenUiState

  data class Loading(val statusLabel: String) : ImageGenUiState

  data class Success(val result: AiCreatedImageResult) : ImageGenUiState

  data class Error(val message: String) : ImageGenUiState
}

object NanoBananaImageStudio {
  private const val TAG = "NanoBananaImageStudio"
  const val MODEL_NAME = "gemini-nano-banana-2.1"
  private const val TIMEOUT_MS = 60_000L
  private const val MAX_INPUT_DIM = 1536

  fun buildAdCreativePrompt(
    userPrompt: String,
    preset: AdCreativePreset,
    aspectOption: ImageAspectOption,
    leaveCopySafeSpace: Boolean = true,
  ): String {
    val clean = userPrompt.trim()
    if (preset == AdCreativePreset.FREEFORM) {
      return clean
    }
    return buildString {
      append(clean)
      append(". ")
      append(preset.promptDirective)
      append(" Composition framed for a ")
      append(aspectOption.label)
      append(" advertising layout.")
      if (leaveCopySafeSpace) {
        append(" Keep uncluttered breathing room near the upper or lower edge without baked-in gibberish text so an editable ad headline and CTA button overlay cleanly.")
      }
    }
  }

  fun buildEditPrompt(
    userInstruction: String,
    preset: AdCreativePreset? = null,
  ): String {
    val clean = userInstruction.trim()
    val presetHint =
      preset?.takeIf { it != AdCreativePreset.FREEFORM }?.promptDirective.orEmpty()
    return buildString {
      append("Edit the provided image according to this instruction: ")
      append(clean)
      append(". Preserve the core subject's identity, silhouette, and natural texture while seamlessly upgrading the lighting, environment, and visual polish.")
      if (presetHint.isNotBlank()) {
        append(" Style direction: ")
        append(presetHint)
      }
    }
  }

  fun scaleBitmapForPrompt(bitmap: Bitmap, maxDim: Int = MAX_INPUT_DIM): Bitmap {
    val w = bitmap.width.coerceAtLeast(1)
    val h = bitmap.height.coerceAtLeast(1)
    val longest = max(w, h)
    if (longest <= maxDim) return bitmap
    val scale = maxDim.toFloat() / longest.toFloat()
    val targetW = (w * scale).roundToInt().coerceAtLeast(1)
    val targetH = (h * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }

  fun extractFirstImageBitmap(response: GenerateContentResponse): Bitmap? =
    response.candidates
      .firstOrNull()
      ?.content
      ?.parts
      ?.filterIsInstance<ImagePart>()
      ?.firstOrNull()
      ?.image

  fun saveStudioBitmap(
    context: Context,
    bitmap: Bitmap,
    prefix: String = "nano_ad",
  ): File {
    val dir = File(context.filesDir, "ai_studio").apply { mkdirs() }
    val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.png")
    val tmpFile = File(dir, "${prefix}_${System.currentTimeMillis()}.tmp")
    FileOutputStream(tmpFile).use { out ->
      if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
        throw IllegalStateException("Could not encode generated image to PNG.")
      }
    }
    if (!tmpFile.renameTo(outFile)) {
      tmpFile.copyTo(outFile, overwrite = true)
      tmpFile.delete()
    }
    return outFile
  }

  fun listStudioImages(context: Context, limit: Int = 24): List<String> {
    val dir = File(context.filesDir, "ai_studio")
    if (!dir.exists()) return emptyList()
    return dir
      .listFiles()
      ?.filter {
        it.isFile &&
          (it.extension.equals("png", true) ||
            it.extension.equals("jpg", true) ||
            it.extension.equals("jpeg", true) ||
            it.extension.equals("webp", true))
      }
      ?.sortedByDescending { it.lastModified() }
      ?.take(limit)
      ?.map { it.absolutePath }
      .orEmpty()
  }

  suspend fun createImage(
    context: Context,
    prompt: String,
    preset: AdCreativePreset = AdCreativePreset.PRODUCT_HERO,
    aspectOption: ImageAspectOption = ImageAspectOption.SQUARE_1_1,
    leaveCopySafeSpace: Boolean = true,
    engine: ImageStudioEngine = ImageStudioEngine.FREE_FAST_CLOUD,
    onStatusUpdate: (String) -> Unit = {},
  ): Result<AiCreatedImageResult> =
    withContext(Dispatchers.IO) {
      val cleanPrompt = prompt.trim()
      if (cleanPrompt.isEmpty()) {
        return@withContext Result.failure(IllegalArgumentException("Please enter a prompt to create an image."))
      }
      if (!isNetworkAvailable(context)) {
        return@withContext Result.failure(
          IllegalStateException("No internet connection. Connect to the internet to generate AI images.")
        )
      }

      if (engine == ImageStudioEngine.FREE_FAST_CLOUD) {
        return@withContext FreeAiImageClient.createImage(
          context = context,
          prompt = cleanPrompt,
          preset = preset,
          aspectOption = aspectOption,
          leaveCopySafeSpace = leaveCopySafeSpace,
          onStatusUpdate = onStatusUpdate,
        )
      }

      if (!isFirebaseConfigured(context)) {
        return@withContext Result.success(
          createPlaceholderResult(
            context = context,
            prompt = cleanPrompt,
            aspectOption = aspectOption,
            isEdit = false,
          )
        )
      }

      val finalPrompt =
        buildAdCreativePrompt(
          userPrompt = cleanPrompt,
          preset = preset,
          aspectOption = aspectOption,
          leaveCopySafeSpace = leaveCopySafeSpace,
        )

      try {
        onStatusUpdate("Creating with $MODEL_NAME…")
        val model = createModel(aspectOption = aspectOption)
        val bitmap =
          executeTransientRetry {
            withTimeout(TIMEOUT_MS) {
              val response = model.generateContent(finalPrompt)
              extractFirstImageBitmap(response)
            }
          }
            ?: return@withContext Result.failure(
              IllegalStateException("The model completed without returning an image. Try refining your prompt.")
            )

        val outFile = saveStudioBitmap(context, bitmap, prefix = "nano_ad")
        val w = bitmap.width
        val h = bitmap.height
        bitmap.recycle()
        Result.success(
          AiCreatedImageResult(
            filePath = outFile.absolutePath,
            width = w,
            height = h,
            promptUsed = cleanPrompt,
            isEdit = false,
          )
        )
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Image generation timed out", e)
        Result.failure(
          IllegalStateException("Image generation timed out after 60 seconds. Please try again.")
        )
      } catch (e: QuotaExceededException) {
        Log.e(TAG, "Quota exceeded during image generation", e)
        Result.failure(IllegalStateException(friendlyAiImageError(e)))
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Image generation failed", e)
        Result.failure(IllegalStateException(friendlyAiImageError(e)))
      }
    }

  suspend fun editImage(
    context: Context,
    sourceImagePath: String,
    instruction: String,
    preset: AdCreativePreset? = null,
    engine: ImageStudioEngine = ImageStudioEngine.FREE_FAST_CLOUD,
    onStatusUpdate: (String) -> Unit = {},
  ): Result<AiCreatedImageResult> =
    withContext(Dispatchers.IO) {
      val cleanInstruction = instruction.trim()
      if (cleanInstruction.isEmpty()) {
        return@withContext Result.failure(IllegalArgumentException("Please describe how to edit the image."))
      }
      val srcFile = File(sourceImagePath)
      if (!srcFile.exists()) {
        return@withContext Result.failure(IllegalStateException("Source image file could not be found."))
      }
      if (!isNetworkAvailable(context)) {
        return@withContext Result.failure(
          IllegalStateException("No internet connection. Connect to the internet to edit AI images.")
        )
      }

      if (engine == ImageStudioEngine.FREE_FAST_CLOUD) {
        return@withContext FreeAiImageClient.editImage(
          context = context,
          sourceImagePath = sourceImagePath,
          instruction = cleanInstruction,
          preset = preset,
          onStatusUpdate = onStatusUpdate,
        )
      }

      if (!isFirebaseConfigured(context)) {
        return@withContext Result.success(
          createPlaceholderResult(
            context = context,
            prompt = cleanInstruction,
            aspectOption = ImageAspectOption.SQUARE_1_1,
            isEdit = true,
          )
        )
      }

      val inputBitmap =
        decodeAndScaleInputBitmap(sourceImagePath, MAX_INPUT_DIM)
          ?: return@withContext Result.failure(IllegalStateException("Could not decode the selected image."))

      val finalPrompt = buildEditPrompt(cleanInstruction, preset)

      try {
        onStatusUpdate("Editing with $MODEL_NAME…")
        val model = createModel(aspectOption = null)
        val outputBitmap =
          executeTransientRetry {
            withTimeout(TIMEOUT_MS) {
              val response =
                model.generateContent(
                  content {
                    image(inputBitmap)
                    text(finalPrompt)
                  }
                )
              extractFirstImageBitmap(response)
            }
          }
            ?: return@withContext Result.failure(
              IllegalStateException("No edited image was returned by the model. Try a clearer edit instruction.")
            )

        val outFile = saveStudioBitmap(context, outputBitmap, prefix = "nano_edit")
        val w = outputBitmap.width
        val h = outputBitmap.height
        outputBitmap.recycle()
        Result.success(
          AiCreatedImageResult(
            filePath = outFile.absolutePath,
            width = w,
            height = h,
            promptUsed = cleanInstruction,
            isEdit = true,
          )
        )
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Image editing timed out", e)
        Result.failure(
          IllegalStateException("Image editing timed out after 60 seconds. Please try again.")
        )
      } catch (e: QuotaExceededException) {
        Log.e(TAG, "Quota exceeded during image editing", e)
        Result.failure(IllegalStateException(friendlyAiImageError(e)))
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Image editing failed", e)
        Result.failure(IllegalStateException(friendlyAiImageError(e)))
      } finally {
        if (!inputBitmap.isRecycled) {
          inputBitmap.recycle()
        }
      }
    }

  private fun createModel(aspectOption: ImageAspectOption?): GenerativeModel {
    val mappedAspect =
      when (aspectOption) {
        ImageAspectOption.SQUARE_1_1 -> AspectRatio.SQUARE_1x1
        ImageAspectOption.PORTRAIT_4_5 -> AspectRatio.PORTRAIT_3x4
        ImageAspectOption.STORY_9_16 -> AspectRatio.PORTRAIT_9x16
        ImageAspectOption.BANNER_16_9 -> AspectRatio.LANDSCAPE_16x9
        null -> null
      }

    val config =
      generationConfig {
        responseModalities = listOf(ResponseModality.IMAGE)
        if (mappedAspect != null) {
          imageConfig =
            ImageConfig.builder()
              .setAspectRatio(mappedAspect)
              .setImageSize(ImageSize.SIZE_1K)
              .build()
        }
      }

    return Firebase.ai.generativeModel(
      modelName = MODEL_NAME,
      generationConfig = config,
    )
  }

  private fun decodeAndScaleInputBitmap(path: String, maxDim: Int): Bitmap? {
    return try {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(path, bounds)
      if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

      var sample = 1
      while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim * 2) {
        sample *= 2
      }
      val decoded =
        BitmapFactory.decodeFile(
          path,
          BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
          },
        ) ?: return null

      val oriented = applyExifOrientation(decoded, path)
      if (oriented !== decoded) decoded.recycle()
      val scaled = scaleBitmapForPrompt(oriented, maxDim)
      if (scaled !== oriented) oriented.recycle()
      scaled
    } catch (_: OutOfMemoryError) {
      null
    } catch (_: Exception) {
      null
    }
  }

  private fun applyExifOrientation(bitmap: Bitmap, path: String): Bitmap {
    val orientation =
      try {
        FileInputStream(path).use { input ->
          ExifInterface(input).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
          )
        }
      } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
      }

    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
      ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
      ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
      else -> return bitmap
    }
    return try {
      Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (_: Exception) {
      bitmap
    }
  }

  private suspend fun <T> executeTransientRetry(block: suspend () -> T): T {
    return try {
      block()
    } catch (e: CancellationException) {
      throw e
    } catch (e: QuotaExceededException) {
      throw e
    } catch (e: Exception) {
      val msg = "${e::class.java.simpleName} ${e.message.orEmpty()}".lowercase()
      val isTransient =
        msg.contains("503") ||
          msg.contains("502") ||
          msg.contains("500") ||
          msg.contains("unavailable") ||
          msg.contains("high demand") ||
          msg.contains("overloaded")
      if (!isTransient) throw e
      Log.w(TAG, "Transient AI image error; retrying once after 2s: ${e.message}")
      delay(2_000L)
      block()
    }
  }

  fun friendlyAiImageError(error: Throwable): String {
    val raw = error.localizedMessage ?: error.message ?: "Image request failed."
    return friendlyAiImageErrorMessage(
      rawMessage = raw,
      isQuotaException = error is QuotaExceededException,
    )
  }

  internal fun friendlyAiImageErrorMessage(
    rawMessage: String,
    isQuotaException: Boolean = false,
  ): String {
    val lower = rawMessage.lowercase()
    val isFreeTierZero =
      lower.contains("limit: 0") ||
        lower.contains("free_tier") ||
        lower.contains("billing") ||
        lower.contains("blaze")
    if (isFreeTierZero) {
      return "Firebase Blaze plan required for $MODEL_NAME.\n\n" +
        "This Firebase project is currently on the free Spark tier (Free Tier image quota is 0). " +
        "Enable Blaze pay-as-you-go billing in Firebase Console to create or edit AI images.\n\n" +
        "Tip: Vector Icon generation in Editor → Elements → Vector Icon works free without Blaze."
    }
    if (isQuotaException || lower.contains("quota") || lower.contains("429") || lower.contains("resource exhausted")) {
      val retryMatch = Regex("retry in\\s+([0-9hms]+(?:\\.\\d+)?[hms]?)", RegexOption.IGNORE_CASE).find(rawMessage)
      val cleanRetry =
        retryMatch
          ?.groupValues
          ?.getOrNull(1)
          ?.replace(Regex("\\.\\d+([a-zA-Z]*)$"), "$1")
          ?.takeIf { it.isNotBlank() }
      val retryNote = if (cleanRetry != null) " Please retry in $cleanRetry." else " Please wait a moment and try again."
      return "Rate limit reached for $MODEL_NAME.$retryNote"
    }
    if (lower.contains("app check") || lower.contains("appcheck") || lower.contains("403") || lower.contains("attestation")) {
      return "Firebase App Check verification failed (403). Please verify your App Check token and try again."
    }
    if (lower.contains("safety") || lower.contains("blocked")) {
      return "Request was blocked by content safety filters. Try rephrasing your prompt."
    }
    if (lower.contains("unknownhost") || lower.contains("unable to resolve host") || lower.contains("failed to connect")) {
      return "Cannot reach Gemini AI servers. Check your internet connection and try again."
    }
    if (lower.contains("503") || lower.contains("unavailable") || lower.contains("high demand") || lower.contains("overloaded")) {
      return "Gemini image servers are currently busy. Please wait a few seconds and try again."
    }

    val sanitized =
      rawMessage
        .replace(Regex("https?://\\S+"), "")
        .replace(Regex("\\s*\\*\\s*Quota exceeded for metric:.*$", setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL)), "")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(220)
    return sanitized.ifBlank { "Image request failed. Please try again." }
  }

  private fun createPlaceholderResult(
    context: Context,
    prompt: String,
    aspectOption: ImageAspectOption,
    isEdit: Boolean,
  ): AiCreatedImageResult {
    val w = aspectOption.widthPx.coerceIn(720, 1280)
    val h = aspectOption.heightPx.coerceIn(720, 1280)
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val bgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          LinearGradient(
            0f,
            0f,
            w.toFloat(),
            h.toFloat(),
            intArrayOf(Color.parseColor("#0F172A"), Color.parseColor("#1E1B4B"), Color.parseColor("#0D9488")),
            null,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = w * 0.055f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
      }
    val subPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        textSize = w * 0.032f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText("Sample AI Preview", w / 2f, h * 0.44f, titlePaint)
    canvas.drawText("Enable Firebase for Gemini AI generation", w / 2f, h * 0.52f, subPaint)
    canvas.drawText(prompt.take(36), w / 2f, h * 0.59f, subPaint)

    val outFile = saveStudioBitmap(context, bmp, prefix = "sample_placeholder")
    bmp.recycle()
    return AiCreatedImageResult(
      filePath = outFile.absolutePath,
      width = w,
      height = h,
      promptUsed = prompt,
      isEdit = isEdit,
      engineLabel = "Sample Placeholder (Firebase Required)",
    )
  }

  private fun isNetworkAvailable(context: Context): Boolean {
    return try {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return true
      val net = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(net) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
      true
    }
  }
}
