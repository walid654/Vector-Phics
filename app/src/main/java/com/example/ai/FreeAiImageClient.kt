package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.data.firebase.isFirebaseConfigured
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/**
 * Multi-provider, zero-API-key fast free AI image generation & editing router:
 *
 * Text-to-Image failover cascade:
 * 1. Tongyi-MAI/Z-Image-Turbo (Gradio HF Space — ~3-6s, 1024px+)
 * 2. black-forest-labs/FLUX.1-schnell (Gradio HF Space — ~4-7s, 1024px+)
 * 3. stabilityai/stable-diffusion-3.5-large-turbo (Gradio HF Space — ~4-8s, 1024px+)
 * 4. multimodalart/FLUX.1-merged (Gradio HF Space — ~6-12s, 1024px+)
 * 5. radames/Real-Time-Text-to-Image-SDXL-Lightning (Gradio HF Space — ~3-5s)
 * 6. Pollinations.ai public Flux endpoint (keyless GET)
 * 7. Hardened AI Horde v2 crowdsourced GPU pool (slow_workers-safe fallback)
 *
 * Image Editing (img2img) failover cascade:
 * 1. black-forest-labs/FLUX.1-Kontext-dev (Gradio HF Space)
 * 2. Qwen/Qwen-Image-Edit (Gradio HF Space)
 * 3. Hardened AI Horde v2 img2img
 *
 * Includes Gemini 3.8 Flash prompt optimizer (free tier, no Blaze) to turn short or
 * non-English descriptions into crisp English studio prompts before synthesis.
 */
object FreeAiImageClient {
  private const val TAG = "FreeAiImageClient"
  private const val HORDE_BASE = "https://aihorde.net/api/v2"
  private const val POLLINATIONS_BASE = "https://image.pollinations.ai/prompt"
  private const val ANON_KEY = "0000000000"
  private const val CLIENT_AGENT = "VectorPhics:1.0:app@vectorphics.app"
  private const val USER_AGENT = "VectorPhics/1.0 (Android; Mobile)"
  private const val PROMPT_MODEL = "gemini-3.8-flash"

  private const val HF_SPACE_TIMEOUT_MS = 34_000L
  private const val POLLINATIONS_TIMEOUT_MS = 22_000L
  private const val HORDE_TIMEOUT_MS = 55_000L
  private const val HORDE_POLL_INTERVAL_MS = 1_250L
  private const val COOLDOWN_MS = 8 * 60_000L

  private const val NEGATIVE_PROMPT =
    "blurry, low quality, deformed, distorted, bad anatomy, watermark, signature, gibberish text, artifacts, jpeg noise, nsfw"

  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
  private val jpegMediaType = "image/jpeg".toMediaType()

  // Cooldown timestamps per provider host so quota-exhausted / sleeping nodes are skipped immediately on subsequent runs
  private val providerCooldownUntil = ConcurrentHashMap<String, Long>()
  private val cachedSpaceSchemas = ConcurrentHashMap<String, GradioSchemaCache>()
  private const val HORDE_MODELS_CACHE_TTL_MS = 60_000L
  private val hordeModelsLock = Any()
  @Volatile private var cachedHordeModelsJson: String? = null
  @Volatile private var cachedHordeModelsAtMs: Long = 0L

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(38, TimeUnit.SECONDS)
      .writeTimeout(25, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  private val promptOptimizerModel by lazy {
    Firebase.ai.generativeModel(
      modelName = PROMPT_MODEL,
      generationConfig =
        generationConfig {
          temperature = 0.4f
          maxOutputTokens = 160
        },
      systemInstruction =
        content {
          text(
            """
            You convert short or non-English image descriptions into one crisp, vivid English commercial photography prompt optimized for FLUX and Turbo image models.
            Rules:
            - Translate non-English input cleanly to natural English while keeping the user's exact subject intact.
            - Add studio lighting, texture, depth, and clean composition details.
            - Keep under 50 words, single plain-text sentence, no quotes, no markdown, no labels.
            """.trimIndent()
          )
        },
    )
  }

  internal data class GradioSpaceSpec(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val preferredApiNames: List<String>,
    val defaultSteps: Int,
    val defaultGuidance: Double,
    val supportsNegativePrompt: Boolean,
  )

  internal data class GradioParamSpec(
    val name: String,
    val label: String,
    val component: String,
    val pythonType: String,
    val defaultValue: Any?,
    val exampleInput: Any?,
  )

  internal data class GradioEndpointInfo(
    val apiName: String,
    val params: List<GradioParamSpec>,
  )

  private data class GradioSchemaCache(
    val apiPrefix: String,
    val endpoints: Map<String, GradioEndpointInfo>,
  )

  private val textToImageSpaces: List<GradioSpaceSpec> =
    listOf(
      GradioSpaceSpec(
        id = "z_image_turbo",
        displayName = "Z-Image Turbo (HF)",
        baseUrl = "https://tongyi-mai-z-image-turbo.hf.space",
        preferredApiNames = listOf("generate", "infer", "predict"),
        defaultSteps = 8,
        defaultGuidance = 0.0,
        supportsNegativePrompt = false,
      ),
      GradioSpaceSpec(
        id = "flux_schnell",
        displayName = "FLUX.1 Schnell (HF)",
        baseUrl = "https://black-forest-labs-flux-1-schnell.hf.space",
        preferredApiNames = listOf("infer", "generate", "predict"),
        defaultSteps = 4,
        defaultGuidance = 0.0,
        supportsNegativePrompt = false,
      ),
      GradioSpaceSpec(
        id = "sd35_turbo",
        displayName = "SD 3.5 Large Turbo (HF)",
        baseUrl = "https://stabilityai-stable-diffusion-3-5-large-turbo.hf.space",
        preferredApiNames = listOf("infer", "generate", "predict"),
        defaultSteps = 4,
        defaultGuidance = 0.0,
        supportsNegativePrompt = true,
      ),
      GradioSpaceSpec(
        id = "flux_merged",
        displayName = "FLUX.1 Merged (HF)",
        baseUrl = "https://multimodalart-flux-1-merged.hf.space",
        preferredApiNames = listOf("infer", "generate", "predict"),
        defaultSteps = 8,
        defaultGuidance = 3.5,
        supportsNegativePrompt = false,
      ),
      GradioSpaceSpec(
        id = "sdxl_lightning",
        displayName = "SDXL Lightning (HF)",
        baseUrl = "https://radames-real-time-text-to-image-sdxl-lightning.hf.space",
        preferredApiNames = listOf("predict", "infer", "generate"),
        defaultSteps = 4,
        defaultGuidance = 0.0,
        supportsNegativePrompt = false,
      ),
    )

  private val imageEditSpaces: List<GradioSpaceSpec> =
    listOf(
      GradioSpaceSpec(
        id = "flux_kontext",
        displayName = "FLUX.1 Kontext Edit (HF)",
        baseUrl = "https://black-forest-labs-flux-1-kontext-dev.hf.space",
        preferredApiNames = listOf("infer", "edit", "predict"),
        defaultSteps = 14,
        defaultGuidance = 2.5,
        supportsNegativePrompt = false,
      ),
      GradioSpaceSpec(
        id = "qwen_image_edit",
        displayName = "Qwen Image Edit (HF)",
        baseUrl = "https://qwen-qwen-image-edit.hf.space",
        preferredApiNames = listOf("infer", "edit", "predict"),
        defaultSteps = 16,
        defaultGuidance = 1.0,
        supportsNegativePrompt = false,
      ),
    )

  internal data class ModelCandidate(
    val name: String,
    val workerCount: Int,
    val etaSeconds: Int,
    val queuedMps: Double,
    val isFastTurbo: Boolean,
    val score: Double,
  )

  private val curatedTiers: Map<String, Int> =
    mapOf(
      "flux.1-schnell" to 0,
      "albedobase xl" to 0,
      "juggernaut xl" to 0,
      "dreamshaper xl" to 0,
      "deliberate" to 1,
      "dreamshaper" to 1,
      "icbinp" to 1,
      "epicrealism" to 1,
      "absolutereality" to 1,
      "sdxl 1.0" to 1,
      "realistic vision" to 2,
    )

  internal fun dimensionsForAspect(aspect: ImageAspectOption): Pair<Int, Int> =
    when (aspect) {
      ImageAspectOption.SQUARE_1_1 -> 512 to 512
      ImageAspectOption.PORTRAIT_4_5 -> 448 to 576
      ImageAspectOption.STORY_9_16 -> 384 to 640
      ImageAspectOption.BANNER_16_9 -> 640 to 384
    }

  internal fun gradioDimensionsForAspect(aspect: ImageAspectOption): Pair<Int, Int> =
    when (aspect) {
      ImageAspectOption.SQUARE_1_1 -> 1024 to 1024
      ImageAspectOption.PORTRAIT_4_5 -> 896 to 1152
      ImageAspectOption.STORY_9_16 -> 768 to 1344
      ImageAspectOption.BANNER_16_9 -> 1344 to 768
    }

  internal fun zImageResolutionChoice(aspect: ImageAspectOption): String =
    when (aspect) {
      ImageAspectOption.SQUARE_1_1 -> "1024x1024 ( 1:1 )"
      ImageAspectOption.PORTRAIT_4_5 -> "896x1152 ( 7:9 )"
      ImageAspectOption.STORY_9_16 -> "720x1280 ( 9:16 )"
      ImageAspectOption.BANNER_16_9 -> "1280x720 ( 16:9 )"
    }

  internal fun img2ImgDimensionsForBitmap(width: Int, height: Int): Pair<Int, Int> {
    val safeW = width.coerceAtLeast(1)
    val safeH = height.coerceAtLeast(1)
    val longest = max(safeW, safeH).toFloat()
    val scale = 512f / longest
    val w64 = (((safeW * scale) / 64f).roundToInt() * 64).coerceIn(256, 512)
    val h64 = (((safeH * scale) / 64f).roundToInt() * 64).coerceIn(256, 512)
    return w64 to h64
  }

  internal fun selectLowestTrafficModels(
    modelsJson: String,
    isImg2Img: Boolean,
  ): List<ModelCandidate> {
    val array =
      try {
        JSONArray(modelsJson)
      } catch (_: Exception) {
        return emptyList()
      }

    val candidates = mutableListOf<ModelCandidate>()
    for (i in 0 until array.length()) {
      val obj = array.optJSONObject(i) ?: continue
      val name = obj.optString("name").trim()
      val count = obj.optInt("count", 0)
      val eta = obj.optInt("eta", 999)
      val queued = obj.optDouble("queued", 9999.0)
      if (name.isEmpty() || count <= 0) continue

      val lower = name.lowercase()
      if (lower.contains("nsfw") || lower.contains("hentai") || lower.contains("pony") || lower.contains("anime")) {
        continue
      }
      val isFastTurbo = lower.contains("schnell") || lower.contains("turbo") || lower.contains("lightning")
      if (isImg2Img && lower.contains("flux")) {
        continue
      }

      val tierEntry = curatedTiers.entries.firstOrNull { lower.contains(it.key) } ?: continue
      val loadPerWorker = queued / count.coerceAtLeast(1)
      val tierPenalty = tierEntry.value * 12.0
      val workerBonus = if (count >= 4) -4.0 else 0.0
      val speedBonus = if (isFastTurbo) -6.0 else 0.0
      val score = eta.toDouble() + (loadPerWorker * 0.15) + tierPenalty + workerBonus + speedBonus

      candidates.add(
        ModelCandidate(
          name = name,
          workerCount = count,
          etaSeconds = eta,
          queuedMps = queued,
          isFastTurbo = isFastTurbo,
          score = score,
        )
      )
    }

    return candidates.sortedBy { it.score }.take(3)
  }

  suspend fun createImage(
    context: Context,
    prompt: String,
    preset: AdCreativePreset,
    aspectOption: ImageAspectOption,
    leaveCopySafeSpace: Boolean,
    onStatusUpdate: (String) -> Unit,
  ): Result<AiCreatedImageResult> =
    withContext(Dispatchers.IO) {
      val cleanPrompt = prompt.trim()
      val failureReasons = mutableListOf<String>()
      try {
        onStatusUpdate("Optimizing prompt & connecting to Free Fast Cloud…")
        val enrichedPrompt = buildFreeStudioPrompt(context, cleanPrompt, preset, aspectOption, leaveCopySafeSpace)
        val (gradioW, gradioH) = gradioDimensionsForAspect(aspectOption)

        // Order Hugging Face Spaces putting non-cooled-down servers first
        val now = System.currentTimeMillis()
        val orderedSpaces =
          textToImageSpaces.sortedBy { space ->
            val until = providerCooldownUntil[space.id] ?: 0L
            if (until > now) 1 else 0
          }

        var synthesized: Pair<Bitmap, String>? = null

        for ((idx, space) in orderedSpaces.withIndex()) {
          val cooldownUntil = providerCooldownUntil[space.id] ?: 0L
          if (cooldownUntil > System.currentTimeMillis() && idx == 0) {
            continue
          }
          onStatusUpdate(
            if (idx == 0) "Generating on ${space.displayName} (~5s)…"
            else "Switching to backup fast node: ${space.displayName}…"
          )
          val attempt =
            runCatchingNonCancellation {
              withTimeout(HF_SPACE_TIMEOUT_MS) {
                invokeGradioTextToImage(
                  space = space,
                  prompt = enrichedPrompt,
                  aspectOption = aspectOption,
                  width = gradioW,
                  height = gradioH,
                  onStatusUpdate = onStatusUpdate,
                )
              }
            }
          if (attempt.isSuccess) {
            synthesized = attempt.getOrThrow()
            providerCooldownUntil.remove(space.id)
            break
          } else {
            val errMsg = attempt.exceptionOrNull()?.message.orEmpty()
            Log.w(TAG, "${space.displayName} skipped: $errMsg")
            failureReasons += "${space.displayName}: ${errMsg.take(80)}"
            if (isQuotaOrSleepingError(errMsg)) {
              providerCooldownUntil[space.id] = System.currentTimeMillis() + COOLDOWN_MS
            }
          }
        }

        // Failover to keyless Pollinations edge if all HF Spaces were busy or cooled down
        if (synthesized == null) {
          onStatusUpdate("Trying fast backup cloud node (Pollinations Flux)…")
          val pollinationsAttempt =
            runCatchingNonCancellation {
              withTimeout(POLLINATIONS_TIMEOUT_MS) {
                fetchPollinationsImage(
                  prompt = enrichedPrompt,
                  width = gradioW.coerceAtMost(1024),
                  height = gradioH.coerceAtMost(1024),
                )
              }
            }
          if (pollinationsAttempt.isSuccess) {
            synthesized = pollinationsAttempt.getOrThrow()
          } else {
            val errMsg = pollinationsAttempt.exceptionOrNull()?.message.orEmpty()
            Log.w(TAG, "Pollinations skipped: $errMsg")
            failureReasons += "Pollinations: ${errMsg.take(80)}"
          }
        }

        // Final crowdsourced failover to hardened AI Horde v2
        if (synthesized == null) {
          onStatusUpdate("Trying AI Horde community GPU cluster…")
          val hordeAttempt =
            runCatchingNonCancellation {
              withTimeout(HORDE_TIMEOUT_MS) {
                runHordeTxt2Img(
                  enrichedPrompt = enrichedPrompt,
                  aspectOption = aspectOption,
                  onStatusUpdate = onStatusUpdate,
                )
              }
            }
          if (hordeAttempt.isSuccess) {
            synthesized = hordeAttempt.getOrThrow()
          } else {
            val errMsg = hordeAttempt.exceptionOrNull()?.message.orEmpty()
            Log.w(TAG, "AI Horde skipped: $errMsg")
            failureReasons += "AI Horde: ${errMsg.take(80)}"
          }
        }

        val (rawBitmap, usedEngineLabel) =
          synthesized
            ?: return@withContext Result.failure(
              IllegalStateException(formatMultiProviderExhaustedError(failureReasons))
            )

        onStatusUpdate("Finalizing crisp studio creative…")
        val targetW = aspectOption.widthPx.coerceIn(720, 1440)
        val targetH = aspectOption.heightPx.coerceIn(720, 1440)
        val finalBitmap =
          if (rawBitmap.width != targetW || rawBitmap.height != targetH) {
            Bitmap.createScaledBitmap(rawBitmap, targetW, targetH, true).also {
              if (it !== rawBitmap && !rawBitmap.isRecycled) rawBitmap.recycle()
            }
          } else {
            rawBitmap
          }

        val outFile = NanoBananaImageStudio.saveStudioBitmap(context, finalBitmap, prefix = "free_ad")
        val w = finalBitmap.width
        val h = finalBitmap.height
        finalBitmap.recycle()

        Result.success(
          AiCreatedImageResult(
            filePath = outFile.absolutePath,
            width = w,
            height = h,
            promptUsed = cleanPrompt,
            isEdit = false,
            engineLabel = usedEngineLabel,
          )
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Free image generation failed", e)
        Result.failure(IllegalStateException(formatFreeEngineError(e)))
      }
    }

  suspend fun editImage(
    context: Context,
    sourceImagePath: String,
    instruction: String,
    preset: AdCreativePreset?,
    onStatusUpdate: (String) -> Unit,
  ): Result<AiCreatedImageResult> =
    withContext(Dispatchers.IO) {
      val cleanInstruction = instruction.trim()
      val failureReasons = mutableListOf<String>()
      var preparedBitmap: Bitmap? = null
      try {
        onStatusUpdate("Preparing photo for Free Cloud AI edit…")
        val rawSrc =
          BitmapFactory.decodeFile(sourceImagePath)
            ?: return@withContext Result.failure(IllegalStateException("Could not decode the selected image."))

        val longest = max(rawSrc.width, rawSrc.height).coerceAtLeast(1)
        val scale = if (longest > 1024) 1024f / longest.toFloat() else 1f
        val uploadW = (rawSrc.width * scale).roundToInt().coerceAtLeast(256)
        val uploadH = (rawSrc.height * scale).roundToInt().coerceAtLeast(256)
        preparedBitmap =
          if (scale < 1f) Bitmap.createScaledBitmap(rawSrc, uploadW, uploadH, true) else rawSrc
        if (preparedBitmap !== rawSrc && !rawSrc.isRecycled) rawSrc.recycle()

        val jpegBytes =
          ByteArrayOutputStream().use { baos ->
            preparedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            baos.toByteArray()
          }

        val presetHint = preset?.takeIf { it != AdCreativePreset.FREEFORM }?.promptDirective.orEmpty()
        val optimizedInstruction = translateOrPolishEditInstruction(context, cleanInstruction)
        val fullPrompt =
          buildString {
            append(optimizedInstruction)
            if (presetHint.isNotBlank()) {
              append(", ")
              append(presetHint)
            }
            append(", preserve subject identity, photorealistic commercial studio quality")
          }

        var synthesized: Pair<Bitmap, String>? = null
        for ((idx, space) in imageEditSpaces.withIndex()) {
          val cooldownUntil = providerCooldownUntil[space.id] ?: 0L
          if (cooldownUntil > System.currentTimeMillis() && idx == 0) continue

          onStatusUpdate(
            if (idx == 0) "Editing with ${space.displayName}…"
            else "Switching to backup edit engine: ${space.displayName}…"
          )
          val attempt =
            runCatchingNonCancellation {
              withTimeout(HF_SPACE_TIMEOUT_MS + 10_000L) {
                invokeGradioImageEdit(
                  space = space,
                  imageJpegBytes = jpegBytes,
                  prompt = fullPrompt,
                  onStatusUpdate = onStatusUpdate,
                )
              }
            }
          if (attempt.isSuccess) {
            synthesized = attempt.getOrThrow()
            providerCooldownUntil.remove(space.id)
            break
          } else {
            val errMsg = attempt.exceptionOrNull()?.message.orEmpty()
            Log.w(TAG, "${space.displayName} edit skipped: $errMsg")
            failureReasons += "${space.displayName}: ${errMsg.take(80)}"
            if (isQuotaOrSleepingError(errMsg)) {
              providerCooldownUntil[space.id] = System.currentTimeMillis() + COOLDOWN_MS
            }
          }
        }

        // Fallback to hardened AI Horde img2img
        if (synthesized == null) {
          onStatusUpdate("Trying backup img2img cluster (AI Horde)…")
          val (hordeW, hordeH) = img2ImgDimensionsForBitmap(preparedBitmap.width, preparedBitmap.height)
          val hordeBmp = Bitmap.createScaledBitmap(preparedBitmap, hordeW, hordeH, true)
          val hordeB64 =
            ByteArrayOutputStream().use { baos ->
              hordeBmp.compress(Bitmap.CompressFormat.JPEG, 88, baos)
              Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            }
          if (hordeBmp !== preparedBitmap && !hordeBmp.isRecycled) hordeBmp.recycle()

          val hordeAttempt =
            runCatchingNonCancellation {
              withTimeout(HORDE_TIMEOUT_MS) {
                runHordeImg2Img(
                  prompt = fullPrompt,
                  width = hordeW,
                  height = hordeH,
                  sourceBase64 = hordeB64,
                  onStatusUpdate = onStatusUpdate,
                )
              }
            }
          if (hordeAttempt.isSuccess) {
            synthesized = hordeAttempt.getOrThrow()
          } else {
            val errMsg = hordeAttempt.exceptionOrNull()?.message.orEmpty()
            Log.w(TAG, "AI Horde img2img skipped: $errMsg")
            failureReasons += "AI Horde: ${errMsg.take(80)}"
          }
        }

        val (rawOut, usedEngineLabel) =
          synthesized
            ?: return@withContext Result.failure(
              IllegalStateException(formatMultiProviderExhaustedError(failureReasons))
            )

        onStatusUpdate("Saving HD edited photo…")
        val outMax = max(rawOut.width, rawOut.height).coerceAtLeast(1)
        val hdBitmap =
          if (outMax < 960) {
            val scaleUp = 1080f / outMax.toFloat()
            Bitmap.createScaledBitmap(
              rawOut,
              (rawOut.width * scaleUp).roundToInt(),
              (rawOut.height * scaleUp).roundToInt(),
              true,
            ).also { if (it !== rawOut && !rawOut.isRecycled) rawOut.recycle() }
          } else {
            rawOut
          }

        val outFile = NanoBananaImageStudio.saveStudioBitmap(context, hdBitmap, prefix = "free_edit")
        val w = hdBitmap.width
        val h = hdBitmap.height
        hdBitmap.recycle()

        Result.success(
          AiCreatedImageResult(
            filePath = outFile.absolutePath,
            width = w,
            height = h,
            promptUsed = cleanInstruction,
            isEdit = true,
            engineLabel = usedEngineLabel,
          )
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Free image edit failed", e)
        Result.failure(IllegalStateException(formatFreeEngineError(e)))
      } finally {
        if (preparedBitmap != null && !preparedBitmap.isRecycled) {
          preparedBitmap.recycle()
        }
      }
    }

  private suspend fun buildFreeStudioPrompt(
    context: Context,
    userPrompt: String,
    preset: AdCreativePreset,
    aspectOption: ImageAspectOption,
    leaveCopySafeSpace: Boolean,
  ): String {
    val enhancedBase =
      if (!isFirebaseConfigured(context)) {
        null
      } else {
        try {
          withTimeout(4_500L) {
            val raw = promptOptimizerModel.generateContent(userPrompt).text?.trim().orEmpty()
            raw.takeIf { it.length in 10..400 }
          }
        } catch (_: Exception) {
          null
        }
      } ?: userPrompt

    return NanoBananaImageStudio.buildAdCreativePrompt(
      userPrompt = enhancedBase,
      preset = preset,
      aspectOption = aspectOption,
      leaveCopySafeSpace = leaveCopySafeSpace,
    )
  }

  private suspend fun translateOrPolishEditInstruction(
    context: Context,
    instruction: String,
  ): String {
    if (!isFirebaseConfigured(context)) return instruction
    return try {
      withTimeout(4_000L) {
        val raw =
          promptOptimizerModel
            .generateContent(
              "Convert this photo edit instruction into concise natural English (under 40 words): $instruction"
            )
            .text
            ?.trim()
            .orEmpty()
        raw.takeIf { it.length in 6..320 } ?: instruction
      }
    } catch (_: Exception) {
      instruction
    }
  }

  private suspend fun invokeGradioTextToImage(
    space: GradioSpaceSpec,
    prompt: String,
    aspectOption: ImageAspectOption,
    width: Int,
    height: Int,
    onStatusUpdate: (String) -> Unit,
  ): Pair<Bitmap, String> {
    val schema = getOrFetchGradioSchema(space)
    val endpoint = pickEndpointForRequest(schema, space.preferredApiNames, needsImageInput = false)
    val apiPrefix = schema?.apiPrefix ?: "/gradio_api"
    val apiName = endpoint?.apiName ?: space.preferredApiNames.first()

    val dataArray =
      if (endpoint != null && endpoint.params.isNotEmpty()) {
        buildDynamicGradioDataArray(
          params = endpoint.params,
          space = space,
          prompt = prompt,
          aspectOption = aspectOption,
          width = width,
          height = height,
          sourceFileData = null,
        )
      } else {
        buildFallbackTxt2ImgArray(space, prompt, aspectOption, width, height)
      }

    return executeGradioCallAndDownload(
      space = space,
      apiPrefix = apiPrefix,
      apiName = apiName,
      dataArray = dataArray,
      onStatusUpdate = onStatusUpdate,
    )
  }

  private suspend fun invokeGradioImageEdit(
    space: GradioSpaceSpec,
    imageJpegBytes: ByteArray,
    prompt: String,
    onStatusUpdate: (String) -> Unit,
  ): Pair<Bitmap, String> {
    val schema = getOrFetchGradioSchema(space)
    val apiPrefix = schema?.apiPrefix ?: "/gradio_api"
    val endpoint = pickEndpointForRequest(schema, space.preferredApiNames, needsImageInput = true)
    val apiName = endpoint?.apiName ?: space.preferredApiNames.first()

    onStatusUpdate("Uploading source photo to ${space.displayName}…")
    val serverPath = uploadFileToGradio(space.baseUrl, apiPrefix, imageJpegBytes)
    val fileData =
      JSONObject().apply {
        put("path", serverPath)
        put("meta", JSONObject().put("_type", "gradio.FileData"))
      }

    val dataArray =
      if (endpoint != null && endpoint.params.isNotEmpty()) {
        buildDynamicGradioDataArray(
          params = endpoint.params,
          space = space,
          prompt = prompt,
          aspectOption = ImageAspectOption.SQUARE_1_1,
          width = 1024,
          height = 1024,
          sourceFileData = fileData,
        )
      } else {
        JSONArray().apply {
          put(fileData)
          put(prompt)
          put(42)
          put(true)
          put(space.defaultGuidance)
          put(space.defaultSteps)
        }
      }

    onStatusUpdate("Applying AI edit on ${space.displayName}…")
    return executeGradioCallAndDownload(
      space = space,
      apiPrefix = apiPrefix,
      apiName = apiName,
      dataArray = dataArray,
      onStatusUpdate = onStatusUpdate,
    )
  }

  private fun getOrFetchGradioSchema(space: GradioSpaceSpec): GradioSchemaCache? {
    cachedSpaceSchemas[space.baseUrl]?.let { return it }
    for (prefix in listOf("/gradio_api", "")) {
      try {
        val req =
          Request.Builder()
            .url("${space.baseUrl}$prefix/info")
            .get()
            .addHeader("User-Agent", USER_AGENT)
            .build()
        httpClient.newCall(req).execute().use { resp ->
          if (!resp.isSuccessful) continue
          val body = resp.body?.string().orEmpty()
          val parsed = parseGradioInfoJson(body) ?: continue
          val cache = GradioSchemaCache(apiPrefix = if (prefix.isEmpty()) "" else prefix, endpoints = parsed)
          cachedSpaceSchemas[space.baseUrl] = cache
          return cache
        }
      } catch (_: Exception) {
        // Ignore and try fallback prefix or hardcoded defaults
      }
    }
    return null
  }

  internal fun parseGradioInfoJson(infoJson: String): Map<String, GradioEndpointInfo>? {
    val root =
      try {
        JSONObject(infoJson)
      } catch (_: Exception) {
        return null
      }
    val named = root.optJSONObject("named_endpoints") ?: return null
    val result = linkedMapOf<String, GradioEndpointInfo>()
    val keys = named.keys()
    while (keys.hasNext()) {
      val rawKey = keys.next()
      val cleanName = rawKey.trimStart('/')
      val obj = named.optJSONObject(rawKey) ?: continue
      val paramsArr = obj.optJSONArray("parameters") ?: JSONArray()
      val params = mutableListOf<GradioParamSpec>()
      for (i in 0 until paramsArr.length()) {
        val p = paramsArr.optJSONObject(i) ?: continue
        val pyType = p.optJSONObject("python_type")?.optString("type").orEmpty()
        params.add(
          GradioParamSpec(
            name = p.optString("parameter_name").ifBlank { p.optString("label") },
            label = p.optString("label"),
            component = p.optString("component"),
            pythonType = pyType,
            defaultValue = p.opt("parameter_default"),
            exampleInput = p.opt("example_input"),
          )
        )
      }
      result[cleanName] = GradioEndpointInfo(apiName = cleanName, params = params)
    }
    return result.takeIf { it.isNotEmpty() }
  }

  private fun pickEndpointForRequest(
    schema: GradioSchemaCache?,
    preferredNames: List<String>,
    needsImageInput: Boolean,
  ): GradioEndpointInfo? {
    val endpoints = schema?.endpoints ?: return null
    for (pref in preferredNames) {
      val clean = pref.trimStart('/')
      endpoints[clean]?.let { return it }
    }
    return endpoints.values.firstOrNull { ep ->
      val hasPrompt = ep.params.any { it.name.contains("prompt", true) || it.label.contains("prompt", true) }
      val hasImage =
        ep.params.any {
          it.component.equals("Image", true) || it.name.contains("image", true) || it.label.contains("image", true)
        }
      hasPrompt && (!needsImageInput || hasImage)
    }
  }

  internal fun buildDynamicGradioDataArray(
    params: List<GradioParamSpec>,
    space: GradioSpaceSpec,
    prompt: String,
    aspectOption: ImageAspectOption,
    width: Int,
    height: Int,
    sourceFileData: JSONObject?,
  ): JSONArray {
    val arr = JSONArray()
    val seed = (100..999_999).random()
    var placedImage = false
    var placedPrompt = false

    params.forEach { param ->
      val key = "${param.name} ${param.label}".lowercase()
      val isImageParam =
        sourceFileData != null &&
          !placedImage &&
          !key.contains("gallery") &&
          (param.component.equals("Image", true) || key.contains("input_image") || key == "image image")

      when {
        isImageParam -> {
          placedImage = true
          if (param.pythonType.contains("list", ignoreCase = true)) {
            arr.put(JSONArray().put(sourceFileData))
          } else {
            arr.put(sourceFileData)
          }
        }
        key.contains("negative") -> arr.put(NEGATIVE_PROMPT)
        key.contains("rewrite") -> arr.put(false)
        !placedPrompt && (key.contains("prompt") || param.component.equals("Textbox", true)) -> {
          placedPrompt = true
          arr.put(prompt)
        }
        param.name.equals("resolution", true) || param.label.contains("resolution", true) -> {
          arr.put(zImageResolutionChoice(aspectOption))
        }
        param.name.equals("width", true) || param.label.equals("width", true) -> arr.put(width)
        param.name.equals("height", true) || param.label.equals("height", true) -> arr.put(height)
        key.contains("random") && (param.defaultValue is Boolean || param.component.equals("Checkbox", true)) -> {
          arr.put(true)
        }
        param.name.equals("seed", true) || param.label.equals("seed", true) -> arr.put(seed)
        key.contains("step") -> {
          val defSteps = (param.defaultValue as? Number)?.toInt() ?: space.defaultSteps
          val chosenSteps =
            when {
              defSteps in 1..10 -> defSteps
              else -> space.defaultSteps.coerceAtMost(defSteps.coerceAtLeast(4))
            }
          arr.put(chosenSteps)
        }
        key.contains("guidance") || key.contains("cfg") -> {
          val defVal = (param.defaultValue as? Number)?.toDouble() ?: space.defaultGuidance
          arr.put(defVal)
        }
        param.component.equals("Gallery", true) || key.contains("gallery") -> {
          arr.put(JSONArray())
        }
        param.defaultValue != null && param.defaultValue != JSONObject.NULL -> arr.put(param.defaultValue)
        param.exampleInput != null && param.exampleInput != JSONObject.NULL -> arr.put(param.exampleInput)
        else -> arr.put(JSONObject.NULL)
      }
    }
    return arr
  }

  private fun buildFallbackTxt2ImgArray(
    space: GradioSpaceSpec,
    prompt: String,
    aspectOption: ImageAspectOption,
    width: Int,
    height: Int,
  ): JSONArray {
    val seed = (100..999_999).random()
    return when (space.id) {
      "z_image_turbo" ->
        JSONArray().apply {
          put(prompt)
          put(zImageResolutionChoice(aspectOption))
          put(seed)
          put(8)
          put(3.0)
          put(true)
          put(JSONArray())
        }
      "sd35_turbo" ->
        JSONArray().apply {
          put(prompt)
          put(NEGATIVE_PROMPT)
          put(seed)
          put(true)
          put(width)
          put(height)
          put(0.0)
          put(4)
        }
      "flux_merged" ->
        JSONArray().apply {
          put(prompt)
          put(seed)
          put(true)
          put(width)
          put(height)
          put(3.5)
          put(8)
        }
      else ->
        JSONArray().apply {
          put(prompt)
          put(seed)
          put(true)
          put(width)
          put(height)
          put(space.defaultSteps)
        }
    }
  }

  private fun uploadFileToGradio(
    baseUrl: String,
    apiPrefix: String,
    jpegBytes: ByteArray,
  ): String {
    val reqBody =
      MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart(
          "files",
          "photo_${System.currentTimeMillis()}.jpg",
          jpegBytes.toRequestBody(jpegMediaType),
        )
        .build()

    val candidates = listOf("$baseUrl$apiPrefix/upload", "$baseUrl/gradio_api/upload", "$baseUrl/upload").distinct()
    var lastError = "Upload failed"
    for (url in candidates) {
      val req =
        Request.Builder()
          .url(url)
          .post(reqBody)
          .addHeader("User-Agent", USER_AGENT)
          .build()
      httpClient.newCall(req).execute().use { resp ->
        val body = resp.body?.string().orEmpty()
        if (resp.isSuccessful) {
          val arr = JSONArray(body)
          val path = arr.optString(0).trim()
          if (path.isNotEmpty()) return path
        } else {
          lastError = "Upload HTTP ${resp.code}"
        }
      }
    }
    throw IllegalStateException(lastError)
  }

  private suspend fun executeGradioCallAndDownload(
    space: GradioSpaceSpec,
    apiPrefix: String,
    apiName: String,
    dataArray: JSONArray,
    onStatusUpdate: (String) -> Unit,
  ): Pair<Bitmap, String> {
    var activeCall: okhttp3.Call? = null
    val cancelHandle =
      currentCoroutineContext()[Job]?.invokeOnCompletion {
        try {
          activeCall?.cancel()
        } catch (_: Exception) {}
      }

    try {
      val prefixesToTry = listOf(apiPrefix, "/gradio_api", "").distinct()
      var eventId: String? = null
      var workingPrefix = apiPrefix
      var lastPostErr = "Endpoint call failed"

      val postPayload = JSONObject().put("data", dataArray).toString()
      for (prefix in prefixesToTry) {
        val callUrl = "${space.baseUrl}$prefix/call/$apiName"
        val postReq =
          Request.Builder()
            .url(callUrl)
            .post(postPayload.toRequestBody(jsonMediaType))
            .addHeader("User-Agent", USER_AGENT)
            .addHeader("Content-Type", "application/json")
            .build()
        val call = httpClient.newCall(postReq).also { activeCall = it }
        call.execute().use { resp ->
          val body = resp.body?.string().orEmpty()
          if (resp.isSuccessful) {
            val id = JSONObject(body).optString("event_id").trim()
            if (id.isNotEmpty()) {
              eventId = id
              workingPrefix = prefix
              break
            }
          } else {
            lastPostErr = "HTTP ${resp.code}: ${body.take(120)}"
            if (resp.code == 429 || resp.code == 503) {
              throw IllegalStateException(lastPostErr)
            }
          }
        }
        if (eventId != null) break
      }

      val resolvedEventId = eventId ?: throw IllegalStateException(lastPostErr)

      onStatusUpdate("Synthesizing on ${space.displayName}…")
      val sseUrl = "${space.baseUrl}$workingPrefix/call/$apiName/$resolvedEventId"
      val sseReq =
        Request.Builder()
          .url(sseUrl)
          .get()
          .addHeader("Accept", "text/event-stream")
          .addHeader("User-Agent", USER_AGENT)
          .build()

      val sseCall = httpClient.newCall(sseReq).also { activeCall = it }
      val imageUrl: String =
        sseCall.execute().use { resp ->
          if (!resp.isSuccessful) {
            throw IllegalStateException("SSE HTTP ${resp.code}")
          }
          val stream =
            resp.body?.charStream()?.buffered()
              ?: throw IllegalStateException("Empty Gradio SSE stream.")
          readImageUrlFromGradioSse(stream.lineSequence(), space.baseUrl, workingPrefix)
            ?: throw IllegalStateException("${space.displayName} completed without returning an image.")
        }

      onStatusUpdate("Downloading crisp studio output…")
      val imgReq =
        Request.Builder()
          .url(imageUrl)
          .get()
          .addHeader("User-Agent", USER_AGENT)
          .build()

      val imgCall = httpClient.newCall(imgReq).also { activeCall = it }
      val bmp =
        imgCall.execute().use { resp ->
          if (!resp.isSuccessful) {
            throw IllegalStateException("Download HTTP ${resp.code}")
          }
          val bytes = resp.body?.bytes() ?: throw IllegalStateException("Empty image file.")
          BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: throw IllegalStateException("Downloaded file is not a valid image.")
        }
      return bmp to space.displayName
    } finally {
      cancelHandle?.dispose()
      activeCall = null
    }
  }

  internal fun readImageUrlFromGradioSse(
    lines: Sequence<String>,
    baseUrl: String,
    apiPrefix: String,
  ): String? {
    var currentEvent = ""
    val dataLines = StringBuilder()

    fun flushEvent(): String? {
      val rawPayload = dataLines.toString().trim()
      dataLines.clear()
      if (currentEvent == "error") {
        val msg =
          rawPayload
            .removeSurrounding("\"")
            .takeIf { it.isNotBlank() && it != "null" }
            ?: "ZeroGPU quota or space error"
        throw IllegalStateException(msg)
      }
      if (rawPayload.isEmpty()) return null
      if (currentEvent == "complete") {
        if (rawPayload == "null") return null
        return extractImageUrlFromGradioCompleteJson(rawPayload, baseUrl, apiPrefix)
      }
      return null
    }

    for (rawLine in lines) {
      val line = rawLine.trimEnd('\r')
      if (line.isBlank()) {
        val found = flushEvent()
        if (found != null) return found
        currentEvent = ""
        continue
      }
      if (line.startsWith("event:")) {
        currentEvent = line.substringAfter("event:").trim().lowercase()
      } else if (line.startsWith("data:")) {
        if (dataLines.isNotEmpty()) dataLines.append('\n')
        dataLines.append(line.substringAfter("data:").trim())
      }
    }
    return flushEvent()
  }

  internal fun extractImageUrlFromGradioCompleteJson(
    dataJson: String,
    baseUrl: String,
    apiPrefix: String = "/gradio_api",
  ): String? {
    val root: Any =
      try {
        val trimmed = dataJson.trim()
        if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed)
      } catch (_: Exception) {
        return null
      }

    fun findUrlRecursive(node: Any?): String? {
      when (node) {
        is JSONArray -> {
          for (i in 0 until node.length()) {
            val found = findUrlRecursive(node.opt(i))
            if (found != null) return found
          }
        }
        is JSONObject -> {
          val directUrl = node.optString("url").trim()
          if (directUrl.isNotEmpty() && directUrl != "null") {
            return resolveGradioUrl(directUrl, baseUrl)
          }
          if (node.has("image")) {
            val nested = findUrlRecursive(node.opt("image"))
            if (nested != null) return nested
          }
          val filePath = node.optString("path").trim()
          if (filePath.isNotEmpty() && filePath != "null" && looksLikeImagePath(filePath)) {
            val prefix = if (apiPrefix.isNotEmpty()) "$apiPrefix/file=" else "/file="
            return "${baseUrl.trimEnd('/')}$prefix$filePath"
          }
        }
        is String -> {
          if (node.startsWith("http://", true) || node.startsWith("https://", true)) {
            return node
          }
        }
      }
      return null
    }

    return findUrlRecursive(root)
  }

  private fun resolveGradioUrl(rawUrl: String, baseUrl: String): String {
    return when {
      rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true) -> rawUrl
      rawUrl.startsWith("/") -> "${baseUrl.trimEnd('/')}$rawUrl"
      else -> "${baseUrl.trimEnd('/')}/$rawUrl"
    }
  }

  private fun looksLikeImagePath(path: String): Boolean {
    val lower = path.lowercase()
    return lower.endsWith(".png") ||
      lower.endsWith(".webp") ||
      lower.endsWith(".jpg") ||
      lower.endsWith(".jpeg") ||
      lower.contains("gradio")
  }

  private fun fetchPollinationsImage(
    prompt: String,
    width: Int,
    height: Int,
  ): Pair<Bitmap, String> {
    val encoded = URLEncoder.encode(prompt.take(360), "UTF-8").replace("+", "%20")
    val seed = (1000..9_999_999).random()
    val url =
      "$POLLINATIONS_BASE/$encoded?width=$width&height=$height&nologo=true&enhance=false&model=flux&seed=$seed"

    val req =
      Request.Builder()
        .url(url)
        .get()
        .addHeader("Accept", "image/*")
        .addHeader("User-Agent", USER_AGENT)
        .build()

    httpClient.newCall(req).execute().use { resp ->
      if (!resp.isSuccessful) {
        throw IllegalStateException("Pollinations HTTP ${resp.code}")
      }
      val contentType = resp.header("Content-Type").orEmpty().lowercase()
      if (!contentType.startsWith("image/")) {
        throw IllegalStateException("Pollinations returned non-image response ($contentType)")
      }
      val bytes = resp.body?.bytes() ?: throw IllegalStateException("Empty Pollinations image")
      val bmp =
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
          ?: throw IllegalStateException("Invalid image bytes from Pollinations")
      if (bmp.width < 128 || bmp.height < 128) {
        bmp.recycle()
        throw IllegalStateException("Pollinations returned undersized placeholder")
      }
      return bmp to "Free AI • Pollinations Flux"
    }
  }

  private suspend fun runHordeTxt2Img(
    enrichedPrompt: String,
    aspectOption: ImageAspectOption,
    onStatusUpdate: (String) -> Unit,
  ): Pair<Bitmap, String> {
    var activeId: String? = null
    return try {
      val candidates = fetchLiveLowTrafficModels(isImg2Img = false)
      val primary = candidates.firstOrNull()
      val models =
        candidates.map { it.name }.ifEmpty { listOf("Deliberate", "Dreamshaper", "AlbedoBase XL (SDXL)") }
      val (w, h) = dimensionsForAspect(aspectOption)
      val id =
        submitHordeJob(
          positivePrompt = enrichedPrompt,
          width = w,
          height = h,
          models = models,
          isFastTurbo = primary?.isFastTurbo == true,
          sourceImageBase64 = null,
        )
      activeId = id
      val result =
        pollHordeUntilComplete(
          requestId = id,
          preferredModelName = primary?.name ?: models.first(),
          onStatusUpdate = onStatusUpdate,
        )
      activeId = null
      result.first to "AI Horde • ${result.second}"
    } finally {
      activeId?.let { id ->
        withContext(NonCancellable) { cancelHordeJobQuietly(id) }
      }
    }
  }

  private suspend fun runHordeImg2Img(
    prompt: String,
    width: Int,
    height: Int,
    sourceBase64: String,
    onStatusUpdate: (String) -> Unit,
  ): Pair<Bitmap, String> {
    var activeId: String? = null
    return try {
      val candidates = fetchLiveLowTrafficModels(isImg2Img = true)
      val primary = candidates.firstOrNull()
      val models =
        candidates.map { it.name }.ifEmpty { listOf("Deliberate", "Dreamshaper", "AlbedoBase XL (SDXL)") }
      val id =
        submitHordeJob(
          positivePrompt = prompt,
          width = width,
          height = height,
          models = models,
          isFastTurbo = false,
          sourceImageBase64 = sourceBase64,
        )
      activeId = id
      val result =
        pollHordeUntilComplete(
          requestId = id,
          preferredModelName = primary?.name ?: models.first(),
          onStatusUpdate = onStatusUpdate,
        )
      activeId = null
      result.first to "AI Horde • ${result.second}"
    } finally {
      activeId?.let { id ->
        withContext(NonCancellable) { cancelHordeJobQuietly(id) }
      }
    }
  }

  private fun fetchLiveLowTrafficModels(isImg2Img: Boolean): List<ModelCandidate> {
    return try {
      val now = System.currentTimeMillis()
      val cachedBody =
        synchronized(hordeModelsLock) {
          val existing = cachedHordeModelsJson
          if (existing != null && (now - cachedHordeModelsAtMs) < HORDE_MODELS_CACHE_TTL_MS) existing
          else null
        }
      if (cachedBody != null) {
        return selectLowestTrafficModels(cachedBody, isImg2Img = isImg2Img)
      }
      val req =
        Request.Builder()
          .url("$HORDE_BASE/status/models?type=image&model_state=known")
          .get()
          .addHeader("Client-Agent", CLIENT_AGENT)
          .build()
      httpClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return emptyList()
        val body = resp.body?.string().orEmpty()
        if (body.isNotBlank()) {
          synchronized(hordeModelsLock) {
            cachedHordeModelsJson = body
            cachedHordeModelsAtMs = System.currentTimeMillis()
          }
        }
        selectLowestTrafficModels(body, isImg2Img = isImg2Img)
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun submitHordeJob(
    positivePrompt: String,
    width: Int,
    height: Int,
    models: List<String>,
    isFastTurbo: Boolean,
    sourceImageBase64: String?,
  ): String {
    val firstAttempt =
      executeHordeSubmit(
        positivePrompt = positivePrompt,
        width = width,
        height = height,
        models = models,
        steps = if (isFastTurbo) 6 else 14,
        cfgScale = if (isFastTurbo) 1.5 else 6.5,
        samplerName = if (isFastTurbo) "k_euler" else "k_dpmpp_2m",
        karras = !isFastTurbo,
        slowWorkers = true,
        sourceImageBase64 = sourceImageBase64,
      )
    if (firstAttempt.isSuccess) return firstAttempt.getOrThrow()

    // Fallback to unrestricted anonymous budget so worker pool never stalls
    val fallback =
      executeHordeSubmit(
        positivePrompt = positivePrompt,
        width = width.coerceAtMost(512),
        height = height.coerceAtMost(512),
        models = listOf("Deliberate", "Dreamshaper"),
        steps = 12,
        cfgScale = 6.5,
        samplerName = "k_euler_a",
        karras = true,
        slowWorkers = true,
        sourceImageBase64 = sourceImageBase64,
      )
    return fallback.getOrThrow()
  }

  private fun executeHordeSubmit(
    positivePrompt: String,
    width: Int,
    height: Int,
    models: List<String>,
    steps: Int,
    cfgScale: Double,
    samplerName: String,
    karras: Boolean,
    slowWorkers: Boolean,
    sourceImageBase64: String?,
  ): Result<String> {
    val payload =
      JSONObject().apply {
        put("prompt", "$positivePrompt ### $NEGATIVE_PROMPT")
        put(
          "params",
          JSONObject().apply {
            put("width", width)
            put("height", height)
            put("steps", steps)
            put("cfg_scale", cfgScale)
            put("sampler_name", samplerName)
            put("karras", karras)
            put("n", 1)
            if (sourceImageBase64 != null) {
              put("denoising_strength", 0.56)
            }
          },
        )
        if (models.isNotEmpty()) put("models", JSONArray(models))
        if (sourceImageBase64 != null) {
          put("source_image", sourceImageBase64)
          put("source_processing", "img2img")
        }
        put("nsfw", false)
        put("censor_nsfw", true)
        put("trusted_workers", false)
        put("slow_workers", slowWorkers)
        put("r2", true)
      }

    val request =
      Request.Builder()
        .url("$HORDE_BASE/generate/async")
        .post(payload.toString().toRequestBody(jsonMediaType))
        .addHeader("apikey", ANON_KEY)
        .addHeader("Client-Agent", CLIENT_AGENT)
        .addHeader("Content-Type", "application/json")
        .build()

    httpClient.newCall(request).execute().use { resp ->
      val body = resp.body?.string().orEmpty()
      if (!resp.isSuccessful) {
        val parsedMsg =
          try {
            JSONObject(body).optString("message").ifBlank { body }
          } catch (_: Exception) {
            body
          }
        return Result.failure(IllegalStateException("HTTP ${resp.code}: $parsedMsg"))
      }
      val id = JSONObject(body).optString("id").trim()
      if (id.isEmpty()) {
        return Result.failure(IllegalStateException("AI Horde did not return a job ID."))
      }
      return Result.success(id)
    }
  }

  private suspend fun pollHordeUntilComplete(
    requestId: String,
    preferredModelName: String,
    onStatusUpdate: (String) -> Unit,
  ): Pair<Bitmap, String> {
    while (true) {
      delay(HORDE_POLL_INTERVAL_MS)
      val checkReq =
        Request.Builder()
          .url("$HORDE_BASE/generate/check/$requestId")
          .get()
          .addHeader("Client-Agent", CLIENT_AGENT)
          .build()

      val checkJson =
        httpClient.newCall(checkReq).execute().use { resp ->
          val str = resp.body?.string().orEmpty()
          if (!resp.isSuccessful) throw IllegalStateException("Queue check HTTP ${resp.code}")
          JSONObject(str)
        }

      if (checkJson.optBoolean("faulted", false)) {
        throw IllegalStateException("AI Horde worker faulted.")
      }
      if (!checkJson.optBoolean("is_possible", true)) {
        throw IllegalStateException("No matching AI Horde worker online.")
      }
      if (checkJson.optBoolean("done", false)) break

      val queuePos = checkJson.optInt("queue_position", 0)
      val waitTime = checkJson.optInt("wait_time", 0)
      val processing = checkJson.optInt("processing", 0)
      onStatusUpdate(
        when {
          processing > 0 -> "AI Horde rendering $preferredModelName (~${waitTime.coerceAtLeast(2)}s)…"
          queuePos > 0 -> "AI Horde queue (#$queuePos • ~${waitTime.coerceAtLeast(4)}s)…"
          else -> "Synthesizing with $preferredModelName…"
        }
      )
    }

    val statusReq =
      Request.Builder()
        .url("$HORDE_BASE/generate/status/$requestId")
        .get()
        .addHeader("Client-Agent", CLIENT_AGENT)
        .build()

    val statusJson =
      httpClient.newCall(statusReq).execute().use { resp ->
        val str = resp.body?.string().orEmpty()
        if (!resp.isSuccessful) throw IllegalStateException("Fetch HTTP ${resp.code}")
        JSONObject(str)
      }

    val firstGen =
      statusJson.optJSONArray("generations")?.optJSONObject(0)
        ?: throw IllegalStateException("AI Horde returned empty generations list.")
    val imgPayload = firstGen.optString("img").trim()
    val usedModel = firstGen.optString("model").ifBlank { preferredModelName }
    if (imgPayload.isEmpty()) throw IllegalStateException("Empty AI Horde image payload.")

    val bytes =
      if (imgPayload.startsWith("http://", true) || imgPayload.startsWith("https://", true)) {
        val imgReq = Request.Builder().url(imgPayload).get().build()
        httpClient.newCall(imgReq).execute().use { r ->
          if (!r.isSuccessful) throw IllegalStateException("Image download HTTP ${r.code}")
          r.body?.bytes() ?: throw IllegalStateException("Empty image bytes.")
        }
      } else {
        Base64.decode(imgPayload.substringAfter("base64,", imgPayload), Base64.DEFAULT)
      }

    val bmp =
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        ?: throw IllegalStateException("Could not decode AI Horde image.")
    return bmp to usedModel
  }

  private fun cancelHordeJobQuietly(requestId: String) {
    try {
      val req =
        Request.Builder()
          .url("$HORDE_BASE/generate/status/$requestId")
          .delete()
          .addHeader("Client-Agent", CLIENT_AGENT)
          .build()
      httpClient.newCall(req).execute().close()
    } catch (_: Exception) {
      // Best-effort cleanup
    }
  }

  private suspend inline fun <T> runCatchingNonCancellation(block: () -> T): Result<T> {
    return try {
      Result.success(block())
    } catch (e: CancellationException) {
      if (e is TimeoutCancellationException) {
        Result.failure(e)
      } else {
        throw e
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  private fun isQuotaOrSleepingError(message: String): Boolean {
    val lower = message.lowercase()
    return lower.contains("quota") ||
      lower.contains("429") ||
      lower.contains("503") ||
      lower.contains("sleep") ||
      lower.contains("exceeded") ||
      lower.contains("paused") ||
      lower.contains("building")
  }

  internal fun formatMultiProviderExhaustedError(reasons: List<String>): String {
    val combined = reasons.joinToString(" | ").lowercase()
    return when {
      combined.contains("unknownhost") ||
        combined.contains("unable to resolve") ||
        combined.contains("failed to connect") ||
        combined.contains("network is unreachable") ->
        "Cannot reach free AI cloud servers right now. Check your internet connection and tap retry."
      combined.contains("quota") || combined.contains("429") || combined.contains("exceeded") ->
        "All free cloud GPU nodes reached their short IP burst limit. Wait 30–60 seconds or switch network and tap retry."
      else ->
        "Free AI cloud servers are temporarily busy across all nodes (${reasons.firstOrNull()?.take(90) ?: "timeout"}). Please tap retry."
    }
  }

  internal fun formatFreeEngineError(error: Throwable): String {
    if (error is TimeoutCancellationException) {
      return "Cloud server took too long to respond. Please tap retry to route to another fast node."
    }
    val raw = error.localizedMessage ?: error.message ?: "Free AI image request failed."
    val lower = raw.lowercase()
    return when {
      lower.contains("unknownhost") || lower.contains("unable to resolve host") || lower.contains("failed to connect") ->
        "Cannot reach free image server. Check your internet connection and try again."
      lower.contains("timeout") || lower.contains("timed out") ->
        "Connection timed out waiting for free GPU node. Please try again."
      lower.contains("429") || lower.contains("too many requests") ->
        "Free server is briefly busy. Wait a few seconds and tap again."
      else -> raw.take(240)
    }
  }
}
