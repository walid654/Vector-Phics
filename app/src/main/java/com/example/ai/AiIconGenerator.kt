package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.firebase.isFirebaseConfigured
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import java.io.File
import java.io.FileOutputStream
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiIconPathSpec(
  val d: String,
  val fillHex: String? = null,
  val strokeHex: String? = null,
  val strokeWidth: Float = 0f,
  val gradientEndHex: String? = null,
  val gradientAngleDeg: Float = 135f,
  val opacity: Float = 1f,
)

data class AiIconVectorSpec(
  val title: String,
  val paths: List<AiIconPathSpec>,
)

data class AiGeneratedIconResult(
  val title: String,
  val filePath: String,
)

object AiIconGenerator {
  private const val TAG = "AiIconGenerator"
  private const val VIEWBOX_SIZE = 100f
  private const val OUTPUT_SIZE_PX = 512
  private const val MAX_VECTOR_RETRIES = 3
  private const val INITIAL_RETRY_DELAY_MS = 2000L
  private const val IMAGE_TIMEOUT_MS = 50_000L
  private const val VECTOR_TIMEOUT_MS = 45_000L

  // Low-congestion fast models first with automatic flagship failover
  private const val MODEL_IMAGE_LITE = "gemini-3.1-flash-lite-image"
  private const val MODEL_IMAGE_DEFAULT = "gemini-nano-banana-2.1"
  private const val MODEL_FLASH = "gemini-3.8-flash"
  private const val MODEL_FLASH_LITE = "gemini-3.5-flash-lite"

  private val iconResponseSchema =
    Schema.obj(
      properties =
        mapOf(
          "title" to Schema.string(description = "Short 1-3 word title for the generated icon"),
          "paths" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "d" to
                        Schema.string(
                          description =
                            "Valid SVG path d string in 0..100 viewBox coordinates using M, L, H, V, C, S, Q, T, A, Z commands"
                        ),
                      "fillHex" to
                        Schema.string(
                          description = "Primary or gradient-start hex color like #FF9800, or null if stroke-only",
                          nullable = true,
                        ),
                      "gradientEndHex" to
                        Schema.string(
                          description = "Optional gradient-end hex color like #EA580C for rich tonal depth",
                          nullable = true,
                        ),
                      "gradientAngleDeg" to
                        Schema.double(
                          description = "Linear gradient angle in degrees (default 135 for top-left studio lighting)",
                          nullable = true,
                        ),
                      "opacity" to
                        Schema.double(
                          description = "Layer opacity from 0.05 to 1.0 (use 0.14..0.38 for shadows and highlights)",
                          nullable = true,
                        ),
                      "strokeHex" to
                        Schema.string(
                          description = "Hex stroke color like #0F172A or null for no stroke",
                          nullable = true,
                        ),
                      "strokeWidth" to
                        Schema.double(
                          description = "Stroke width in 0..100 viewBox units (0 if no stroke)",
                          nullable = true,
                        ),
                    ),
                  optionalProperties =
                    listOf(
                      "fillHex",
                      "gradientEndHex",
                      "gradientAngleDeg",
                      "opacity",
                      "strokeHex",
                      "strokeWidth",
                    ),
                ),
              description =
                "8 to 18 rich, precision layered vector paths forming a studio-grade icon inside x=8..92, y=8..92",
            ),
        ),
    )

  private val imageConfig by lazy {
    generationConfig {
      responseModalities = listOf(ResponseModality.IMAGE)
    }
  }

  private val imageLiteModel by lazy {
    Firebase.ai.generativeModel(
      modelName = MODEL_IMAGE_LITE,
      generationConfig = imageConfig,
    )
  }

  private val imageDefaultModel by lazy {
    Firebase.ai.generativeModel(
      modelName = MODEL_IMAGE_DEFAULT,
      generationConfig = imageConfig,
    )
  }

  private val vectorSystemInstruction by lazy {
    content {
      text(
        """
        You are a principal iconography & vector illustration director (Dribbble / Apple SF / Fluent / Material Studio level).
        Your job is to craft unmistakably recognizable, studio-grade, keyword-accurate icons in 100x100 SVG coordinate space inside safe bounds x=8..92, y=8..92.

        CRITICAL QUALITY STANDARDS:
        1. NEVER produce crude amateur clip-art! Avoid:
           - blocky 2-rectangle + 2-circle wireframe cars
           - plain tilted 1-oval fruits without curved stem, blush shading, highlight & veined leaf
           - stiff 2-triangle/diamond planes
           Use organic, sculpted cubic Bezier curves (C, S, Q) and arcs (A) across 8 to 18 layered paths.
        2. Build every icon with professional illustration depth:
           - Layer 1 (base shadow): subtle ambient ground ellipse/shadow beneath the object (fillHex "#0F172A", opacity 0.12..0.16).
           - Main body/silhouette: smooth sculpted Beziers with tonal linear gradient (`fillHex` bright key color -> `gradientEndHex` rich shadow color, gradientAngleDeg 135).
           - Secondary anatomical contours: shaded cheek/panel/wings/windows/grille/tailfin/leaf curves.
           - Specular shine highlight: crescent or diagonal highlight ribbon (`fillHex` "#FFFFFF", opacity 0.26..0.42).
           - Crisp signature details: e.g.,
             * Fruit ("mango"): curved kidney/teardrop mango silhouette with warm golden-amber to deep orange-red blush gradient, dark woody top stem, emerald-green curved leaf with central vein highlight, and glossy shine arc.
             * Vehicle ("car"): sleek modern aerodynamic coupe/sedan profile with sloped hood, curved roofline, tinted glass side windows (`#38BDF8` -> `#1E3A8A`), glowing LED headlight + red tail accent, bumper trim, wheel well arches, and two concentric tire + metallic rim + center hubcap circles.
             * Aviation ("plane", "airplane"): sleek angled commercial jet or streamlined fuselage with tapered nose, swept metallic wings with underside shading gradient, engine pods, vertical tail stabilizer, glossy cockpit windshield, and subtle motion sheen.
             * Apps/brands: clean unmistakable iconic emblem silhouette matching brand colors in crisp layered geometry.
        3. Obey requested style:
           - Flat: bold vibrant fillHex & subtle tonal shadow/highlight sub-layers (no harsh heavy black outlines).
           - Outline: sleek duotone pro stroke look (smooth rounded uniform strokeWidth 3.2..4.8 over subtle soft-tinted accent fills with opacity 0.14..0.22).
           - Gradient: vivid linear gradients (`fillHex` + `gradientEndHex`), luminous glass highlights, dimensional shading layers.
           - Sticker: bold crisp white ("#FFFFFF") thick backing silhouette paths under a vivid multi-layer illustrated icon.
        4. Output pure geometry layers ONLY — never full-canvas background squares.
        """.trimIndent()
      )
    }
  }

  private val vectorModelConfig by lazy {
    generationConfig {
      responseMimeType = "application/json"
      responseSchema = iconResponseSchema
      temperature = 0.28f
      maxOutputTokens = 3600
    }
  }

  // Flagship Gemini 3.8 Flash primary for studio-quality vector curve synthesis
  private val flashVectorModel by lazy {
    Firebase.ai.generativeModel(
      modelName = MODEL_FLASH,
      generationConfig = vectorModelConfig,
      systemInstruction = vectorSystemInstruction,
    )
  }

  // Ultra-fast low-traffic workhorse failover if primary vector pool is congested
  private val flashLiteVectorModel by lazy {
    Firebase.ai.generativeModel(
      modelName = MODEL_FLASH_LITE,
      generationConfig = vectorModelConfig,
      systemInstruction = vectorSystemInstruction,
    )
  }

  private fun vectorModelForAttempt(attemptIndex: Int): Pair<String, GenerativeModel> =
    when (attemptIndex % 2) {
      0 -> MODEL_FLASH to flashVectorModel
      else -> MODEL_FLASH_LITE to flashLiteVectorModel
    }

  suspend fun generateIcon(
    context: Context,
    prompt: String,
    styleLabel: String,
    onStatusUpdate: (String) -> Unit = {},
  ): Result<AiGeneratedIconResult> {
    val cleanRaw = prompt.trim()
    if (cleanRaw.isEmpty()) {
      return Result.failure(IllegalArgumentException("Enter an icon or graphic name first."))
    }

    if (!hasInternetConnection(context)) {
      return Result.failure(
        IllegalStateException("Internet connection required. Turn on Wi-Fi or mobile data and try again.")
      )
    }

    val keyword = normalizeIconKeyword(cleanRaw)

    if (!isFirebaseConfigured(context)) {
      onStatusUpdate("Firebase not enabled — creating sample placeholder icon…")
      val sampleSpec =
        AiIconVectorSpec(
          title = "${keyword.toDisplayTitle()} (Sample)",
          paths =
            listOf(
              AiIconPathSpec(
                d = "M 50 12 C 71 12 88 29 88 50 C 88 71 71 88 50 88 C 29 88 12 71 12 50 C 12 29 29 12 50 12 Z",
                fillHex = "#4F46E5",
                gradientEndHex = "#06B6D4",
                gradientAngleDeg = 135f,
              ),
              AiIconPathSpec(
                d = "M 50 25 L 57 42 L 75 44 L 61 56 L 65 74 L 50 64 L 35 74 L 39 56 L 25 44 L 43 42 Z",
                fillHex = "#FFFFFF",
                opacity = 0.94f,
              ),
            ),
        )
      val outFile =
        withContext(Dispatchers.IO) {
          val dir = File(context.filesDir, "ai_icons").apply { mkdirs() }
          val target = File(dir, "sample_icon_${System.currentTimeMillis()}.png")
          renderVectorSpecToFile(target, sampleSpec, OUTPUT_SIZE_PX)
          target
        }
      return Result.success(
        AiGeneratedIconResult(
          title = sampleSpec.title,
          filePath = outFile.absolutePath,
        )
      )
    }

    // 1. Try native Gemini Image Studio models first (Blaze tier / image endpoint)
    val studioBitmap =
      tryGenerateNativeStudioBitmap(
        keyword = keyword,
        styleLabel = styleLabel,
        onStatusUpdate = onStatusUpdate,
      )
    if (studioBitmap != null) {
      onStatusUpdate("Removing backdrop & preparing crisp icon…")
      val outFile =
        withContext(Dispatchers.IO) {
          val processed = stripSolidStudioBackground(studioBitmap, OUTPUT_SIZE_PX)
          if (processed !== studioBitmap && !studioBitmap.isRecycled) {
            studioBitmap.recycle()
          }
          val dir = File(context.filesDir, "ai_icons").apply { mkdirs() }
          val target = File(dir, "ai_icon_${System.currentTimeMillis()}.png")
          FileOutputStream(target).use { fos ->
            processed.compress(Bitmap.CompressFormat.PNG, 100, fos)
          }
          processed.recycle()
          target
        }
      return Result.success(
        AiGeneratedIconResult(
          title = keyword.toDisplayTitle(),
          filePath = outFile.absolutePath,
        )
      )
    }

    // 2. Studio Multi-Layer Gradient Vector AI via Gemini 3.8 Flash / 3.5 Flash-Lite
    val vectorPrompt =
      """
      Create a studio-grade, layered vector icon for keyword: "$keyword" (user query: "$cleanRaw") in "$styleLabel" style.
      Requirements:
      - Compose 8 to 18 precision vector layers inside 100x100 viewBox (margins x=8..92, y=8..92).
      - Make the silhouette and anatomical details unmistakably recognizable at first glance (smooth cubic curves, tonal gradients via fillHex + gradientEndHex, highlights, and depth).
      - No plain boxes, crude wireframes, or background squares.
      """.trimIndent()

    return try {
      onStatusUpdate("Crafting studio vector icon with Gemini 3.8 Flash…")
      val attemptCounter = AtomicInteger(0)
      val spec =
        executeWithRetry(
          maxRetries = MAX_VECTOR_RETRIES,
          initialDelayMs = INITIAL_RETRY_DELAY_MS,
          onRetry = { nextAttemptNum, delayMs ->
            val secs = (delayMs / 1000L).coerceAtLeast(1L)
            val nextModelName = vectorModelForAttempt(nextAttemptNum - 1).first
            onStatusUpdate(
              "Server busy — switching to $nextModelName ($nextAttemptNum/$MAX_VECTOR_RETRIES) in ${secs}s…"
            )
          },
        ) {
          val attemptIdx = attemptCounter.getAndIncrement()
          val (modelName, model) = vectorModelForAttempt(attemptIdx)
          val response =
            withTimeout(VECTOR_TIMEOUT_MS) {
              model.generateContent(vectorPrompt)
            }
          val jsonString = response.text?.trim().orEmpty()
          if (jsonString.isBlank()) {
            throw IllegalStateException("AI model ($modelName) returned an empty response.")
          }
          val parsed = parseSpecFromJson(jsonString, fallbackTitle = keyword.toDisplayTitle())
          if (parsed.paths.isEmpty()) {
            throw IllegalStateException("AI model ($modelName) returned zero vector paths.")
          }
          parsed
        }

      onStatusUpdate("Rendering high-res studio icon…")
      val outFile =
        withContext(Dispatchers.IO) {
          val dir = File(context.filesDir, "ai_icons").apply { mkdirs() }
          val target = File(dir, "ai_icon_${System.currentTimeMillis()}.png")
          renderVectorSpecToFile(target, spec, OUTPUT_SIZE_PX)
          target
        }

      Result.success(AiGeneratedIconResult(title = spec.title, filePath = outFile.absolutePath))
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "AI icon generation timed out after retries", e)
      Result.failure(
        RuntimeException(
          "AI servers took too long to respond across both models. Please try again in a moment."
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "AI icon generation failed: ${buildDiagnosticSummary(e)}", e)
      Result.failure(RuntimeException(buildUserFriendlyErrorMessage(e)))
    }
  }

  private suspend fun tryGenerateNativeStudioBitmap(
    keyword: String,
    styleLabel: String,
    onStatusUpdate: (String) -> Unit,
  ): Bitmap? {
    val styleArtDirection =
      when (styleLabel.lowercase()) {
        "outline" ->
          "crisp modern UI duotone line-art icon with refined smooth rounded strokes, minimal pastel tint accents, Apple SF Symbols / Phosphor Pro precision"
        "gradient" ->
          "sleek modern 3D glassmorphic and smooth linear-gradient vector app icon, vibrant studio lighting, glossy specular highlights, Apple / Dribbble pro UI icon quality"
        "sticker" ->
          "die-cut glossy vinyl sticker icon with crisp thick pure white contour outline around vibrant colorful illustrated artwork"
        else ->
          "modern Behance / Dribbble flat vector UI icon with crisp smooth silhouettes, harmonious rich color palette, subtle micro-shading, bold clean proportions"
      }

    val studioPrompt =
      """
      Design ONE single, centered, ultra-clean studio UI icon specifically depicting "$keyword" in $styleArtDirection.
      Composition rules:
      - Centered subject occupying ~72% of the square frame with clean balanced margins on all sides.
      - Isolated on a completely uniform pure flat solid white (#FFFFFF) background with ZERO floor patterns, grids, or gradients in the background.
      - Strictly NO text, NO typography labels, NO watermarks, NO grid of multiple variations — just ONE iconic hero illustration of "$keyword".
      """.trimIndent()

    val candidates =
      listOf(
        MODEL_IMAGE_LITE to imageLiteModel,
        MODEL_IMAGE_DEFAULT to imageDefaultModel,
      )

    for ((idx, pair) in candidates.withIndex()) {
      val (modelName, model) = pair
      try {
        onStatusUpdate(
          if (idx == 0) "Designing \"$keyword\" with Studio Image AI…"
          else "Retrying \"$keyword\" with Nano Banana 2.1…"
        )
        val response =
          withTimeout(IMAGE_TIMEOUT_MS) {
            model.generateContent(studioPrompt)
          }
        val imagePart =
          response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
        val bmp = imagePart?.image
        if (bmp != null && bmp.width >= 32 && bmp.height >= 32) {
          return bmp
        }
      } catch (e: CancellationException) {
        if (e !is TimeoutCancellationException) throw e
        Log.w(TAG, "Image model $modelName timed out: ${e.message}")
      } catch (e: Exception) {
        val summary = buildDiagnosticSummary(e)
        Log.w(TAG, "Image model $modelName unavailable or errored ($summary); trying next.")
        val lower = summary.lowercase()
        // If App Check attestation itself failed or offline, stop early so real error surfaces on vector call too
        if (lower.contains("unknownhost") || lower.contains("unable to resolve host")) {
          return null
        }
        // If Blaze billing / permission / not-found error on image tier, immediately switch to free-tier 3.8-flash vector studio
        if (lower.contains("billing") || lower.contains("blaze") || lower.contains("not found") || lower.contains("404") || lower.contains("403")) {
          return null
        }
      }
    }
    return null
  }

  internal fun normalizeIconKeyword(rawPrompt: String): String {
    var s = rawPrompt.trim().replace(Regex("\\s+"), " ")
    val prefixRegex =
      Regex(
        "^(?:please|pls|kindly|can you|could you|make|create|generate|draw|design|give me|show me|an|a|the)\\s+",
        RegexOption.IGNORE_CASE,
      )
    var prev: String
    do {
      prev = s
      s = s.replace(prefixRegex, "").trim()
    } while (s != prev && s.isNotEmpty())
    return if (s.isNotEmpty()) s else rawPrompt.trim()
  }

  private fun String.toDisplayTitle(): String =
    split(' ')
      .filter { it.isNotBlank() }
      .take(3)
      .joinToString(" ") { word ->
        word.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() }
      }
      .ifBlank { "AI Icon" }
      .take(40)

  /**
   * Removes border-connected solid light studio background via 4-edge BFS flood-fill + anti-aliased
   * 1px feathering so internal whites (windshields, shine highlights, sticker borders) remain intact.
   */
  internal fun stripSolidStudioBackground(source: Bitmap, targetSizePx: Int = OUTPUT_SIZE_PX): Bitmap {
    val scaled =
      if (source.width == targetSizePx && source.height == targetSizePx && source.config == Bitmap.Config.ARGB_8888) {
        source.copy(Bitmap.Config.ARGB_8888, true)
      } else {
        val tmp = Bitmap.createScaledBitmap(source, targetSizePx, targetSizePx, true)
        if (tmp.config == Bitmap.Config.ARGB_8888) tmp else tmp.copy(Bitmap.Config.ARGB_8888, true)
      }

    val w = scaled.width
    val h = scaled.height
    val pixels = IntArray(w * h)
    scaled.getPixels(pixels, 0, w, 0, 0, w, h)

    // Sample corner background color
    val cornerSamples = listOf(pixels[0], pixels[w - 1], pixels[(h - 1) * w], pixels[h * w - 1])
    val bgR = cornerSamples.map { Color.red(it) }.average().roundToInt()
    val bgG = cornerSamples.map { Color.green(it) }.average().roundToInt()
    val bgB = cornerSamples.map { Color.blue(it) }.average().roundToInt()

    // Only key out uniform light studio backgrounds (preserve intentionally colored artwork cards)
    val bgMinChannel = min(bgR, min(bgG, bgB))
    val bgChroma = max(bgR, max(bgG, bgB)) - bgMinChannel
    if (bgMinChannel < 210 || bgChroma > 36) {
      return scaled
    }

    val total = w * h
    val visited = BooleanArray(total)
    val queue = ArrayDeque<Int>(w * 4)

    fun colorDistSq(argb: Int): Int {
      val dr = Color.red(argb) - bgR
      val dg = Color.green(argb) - bgG
      val db = Color.blue(argb) - bgB
      return dr * dr + dg * dg + db * db
    }

    val solidBgThresholdSq = 42 * 42
    val featherThresholdSq = 68 * 68

    fun enqueueIfBg(idx: Int) {
      if (!visited[idx] && colorDistSq(pixels[idx]) <= solidBgThresholdSq) {
        visited[idx] = true
        queue.addLast(idx)
      }
    }

    for (x in 0 until w) {
      enqueueIfBg(x)
      enqueueIfBg((h - 1) * w + x)
    }
    for (y in 0 until h) {
      enqueueIfBg(y * w)
      enqueueIfBg(y * w + (w - 1))
    }

    while (queue.isNotEmpty()) {
      val idx = queue.removeFirst()
      pixels[idx] = Color.TRANSPARENT
      val x = idx % w
      val y = idx / w
      if (x > 0) enqueueIfBg(idx - 1)
      if (x < w - 1) enqueueIfBg(idx + 1)
      if (y > 0) enqueueIfBg(idx - w)
      if (y < h - 1) enqueueIfBg(idx + w)
    }

    // Soft 1-pixel fringe feathering next to transparent cells
    val toFeather = IntArray(total)
    var featherCount = 0
    for (y in 1 until h - 1) {
      val row = y * w
      for (x in 1 until w - 1) {
        val idx = row + x
        if (!visited[idx]) {
          val adjacentTransparent =
            visited[idx - 1] || visited[idx + 1] || visited[idx - w] || visited[idx + w]
          if (adjacentTransparent) {
            val dSq = colorDistSq(pixels[idx])
            if (dSq <= featherThresholdSq) {
              toFeather[featherCount++] = idx
            }
          }
        }
      }
    }
    for (i in 0 until featherCount) {
      val idx = toFeather[i]
      val d = sqrt(colorDistSq(pixels[idx]).toDouble()).toFloat()
      val t = ((d - 22f) / (68f - 22f)).coerceIn(0f, 1f)
      val c = pixels[idx]
      val newAlpha = (Color.alpha(c) * t).roundToInt().coerceIn(0, 255)
      pixels[idx] = Color.argb(newAlpha, Color.red(c), Color.green(c), Color.blue(c))
    }

    scaled.setPixels(pixels, 0, w, 0, 0, w, h)
    return scaled
  }

  /**
   * Executes [block] up to [maxRetries] times with exponential backoff (2s, 4s, ...)
   * whenever a 503, high-demand, rate-limit (429), or transient/unknown error occurs.
   */
  internal suspend fun <T> executeWithRetry(
    maxRetries: Int = MAX_VECTOR_RETRIES,
    initialDelayMs: Long = INITIAL_RETRY_DELAY_MS,
    onRetry: (attemptNum: Int, delayMs: Long) -> Unit = { _, _ -> },
    block: suspend () -> T,
  ): T {
    var lastError: Exception? = null
    for (attempt in 0 until maxRetries) {
      try {
        return block()
      } catch (e: CancellationException) {
        if (e !is TimeoutCancellationException) {
          throw e
        }
        lastError = e
        Log.w(TAG, "Attempt ${attempt + 1}/$maxRetries timed out.", e)
      } catch (e: Exception) {
        lastError = e
        Log.w(TAG, "Attempt ${attempt + 1}/$maxRetries failed: ${buildDiagnosticSummary(e)}", e)
        if (!isRetryableError(e)) {
          throw e
        }
      }
      if (attempt < maxRetries - 1) {
        val waitMs = initialDelayMs * (1L shl attempt)
        onRetry(attempt + 2, waitMs)
        delay(waitMs)
      }
    }
    throw lastError ?: IllegalStateException("Model is currently experiencing high demand. Please try again.")
  }

  internal fun isRetryableError(error: Throwable): Boolean {
    if (error is TimeoutCancellationException) return true
    if (error is IllegalArgumentException && error.cause == null) return false

    val chain = generateSequence(error) { it.cause }.take(6).toList()
    val combinedText =
      chain.joinToString(" ") { t ->
        "${t::class.java.simpleName} ${t.message.orEmpty()}"
      }.lowercase()

    return combinedText.contains("503") ||
      combinedText.contains("502") ||
      combinedText.contains("500") ||
      combinedText.contains("429") ||
      combinedText.contains("unavailable") ||
      combinedText.contains("high demand") ||
      combinedText.contains("overloaded") ||
      combinedText.contains("resource exhausted") ||
      combinedText.contains("quota") ||
      combinedText.contains("rate limit") ||
      combinedText.contains("timeout") ||
      combinedText.contains("timed out") ||
      combinedText.contains("try again") ||
      combinedText.contains("something unexpected") ||
      combinedText.contains("unknownexception") ||
      combinedText.contains("empty response") ||
      combinedText.contains("zero vector paths") ||
      combinedText.contains("socket") ||
      combinedText.contains("connection") ||
      combinedText.contains("eof") ||
      combinedText.contains("reset") ||
      combinedText.contains("server")
  }

  private fun buildDiagnosticSummary(error: Throwable): String =
    generateSequence(error) { it.cause }
      .take(5)
      .map { "${it::class.java.simpleName}: ${it.message.orEmpty()}" }
      .joinToString(" -> ")

  private fun buildUserFriendlyErrorMessage(error: Throwable): String {
    val chain = generateSequence(error) { it.cause }.take(5).toList()
    val detailed =
      chain.mapNotNull { it.message?.trim()?.takeIf { m -> m.isNotEmpty() } }.distinct()
    val lower = detailed.joinToString(" ").lowercase() + " " +
      chain.joinToString(" ") { it::class.java.simpleName.lowercase() }

    return when {
      lower.contains("403") || lower.contains("app check") || lower.contains("appcheck") || lower.contains("attestation") ->
        "App verification failed (HTTP 403). Please update the APK or check internet & Google Play services."
      lower.contains("unknownhost") || lower.contains("unable to resolve host") || lower.contains("failed to connect") ->
        "Cannot reach AI server. Please check your internet connection and try again."
      lower.contains("429") || lower.contains("503") || lower.contains("high demand") || lower.contains("quota") || lower.contains("unavailable") ->
        "AI service is currently busy. Please wait a few seconds and try again."
      detailed.size > 1 ->
        detailed.last().take(180)
      detailed.isNotEmpty() ->
        detailed.first().take(180)
      else -> "Failed to generate icon over internet."
    }
  }

  private fun hasInternetConnection(context: Context): Boolean {
    return try {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
      val network = cm.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(network) ?: return false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
      true
    }
  }

  fun parseSpecFromJson(jsonString: String, fallbackTitle: String = "AI Icon"): AiIconVectorSpec {
    val root = JSONObject(jsonString)
    val title = root.optString("title").ifBlank { fallbackTitle }.take(40)
    val pathsArr = root.optJSONArray("paths")
    val parsedPaths = mutableListOf<AiIconPathSpec>()
    if (pathsArr != null) {
      for (i in 0 until pathsArr.length()) {
        val obj = pathsArr.optJSONObject(i) ?: continue
        val d = obj.optString("d").trim()
        if (d.isEmpty()) continue
        val fillHex = obj.optString("fillHex").trim().takeIf { it.startsWith("#") }
        val gradientEndHex = obj.optString("gradientEndHex").trim().takeIf { it.startsWith("#") }
        val gradientAngleDeg =
          if (obj.isNull("gradientAngleDeg")) 135f
          else obj.optDouble("gradientAngleDeg", 135.0).toFloat()
        val opacity =
          if (obj.isNull("opacity")) 1f
          else obj.optDouble("opacity", 1.0).toFloat().coerceIn(0.05f, 1f)
        val strokeHex = obj.optString("strokeHex").trim().takeIf { it.startsWith("#") }
        val strokeW =
          if (obj.isNull("strokeWidth")) 0f else obj.optDouble("strokeWidth", 0.0).toFloat()
        parsedPaths.add(
          AiIconPathSpec(
            d = d,
            fillHex = fillHex,
            strokeHex = strokeHex,
            strokeWidth = strokeW.coerceIn(0f, 16f),
            gradientEndHex = gradientEndHex,
            gradientAngleDeg = gradientAngleDeg,
            opacity = opacity,
          )
        )
      }
    }
    return AiIconVectorSpec(title = title, paths = parsedPaths)
  }

  fun renderVectorSpecToFile(
    outFile: File,
    spec: AiIconVectorSpec,
    sizePx: Int = OUTPUT_SIZE_PX,
  ) {
    // Render 2x supersampled and bilinearly downsample for razor-sharp studio anti-aliasing
    val workSize = if (sizePx <= 512) sizePx * 2 else sizePx
    val workBitmap = Bitmap.createBitmap(workSize, workSize, Bitmap.Config.ARGB_8888)
    workBitmap.eraseColor(Color.TRANSPARENT)
    val canvas = Canvas(workBitmap)
    val scale = workSize / VIEWBOX_SIZE

    val parsed =
      spec.paths.mapNotNull { layer ->
        val rawPath = SvgPathParser.parse(layer.d)
        val bounds = RectF()
        @Suppress("DEPRECATION")
        rawPath.computeBounds(bounds, true)
        if (bounds.isEmpty && layer.strokeWidth <= 0f) null
        else layer to rawPath
      }

    // Normalize bounding box cleanly into 8%..92% padding if artwork drifted slightly outside 0..100
    val unionBounds = RectF()
    var hasBounds = false
    parsed.forEach { (_, p) ->
      val r = RectF()
      @Suppress("DEPRECATION")
      p.computeBounds(r, true)
      if (!hasBounds) {
        unionBounds.set(r)
        hasBounds = true
      } else {
        unionBounds.union(r)
      }
    }

    val fitMatrix = Matrix()
    val extraScale: Float
    if (hasBounds && unionBounds.width() > 1f && unionBounds.height() > 1f &&
      (unionBounds.left < 4f || unionBounds.top < 4f || unionBounds.right > 96f || unionBounds.bottom > 96f ||
        (unionBounds.width() < 55f && unionBounds.height() < 55f))
    ) {
      val targetSpan = 82f
      val factor = min(targetSpan / unionBounds.width(), targetSpan / unionBounds.height())
      val cx = unionBounds.centerX()
      val cy = unionBounds.centerY()
      fitMatrix.postTranslate(-cx, -cy)
      fitMatrix.postScale(factor * scale, factor * scale)
      fitMatrix.postTranslate(workSize * 0.5f, workSize * 0.5f)
      extraScale = factor * scale
    } else {
      fitMatrix.setScale(scale, scale)
      extraScale = scale
    }

    parsed.forEach { (layer, rawPath) ->
      val path = Path(rawPath).apply { transform(fitMatrix) }
      val layerBounds = RectF()
      @Suppress("DEPRECATION")
      path.computeBounds(layerBounds, true)

      val fillColor = parseSafeColor(layer.fillHex)
      val gradEndColor = parseSafeColor(layer.gradientEndHex)
      val strokeColor = parseSafeColor(layer.strokeHex)
      val resolvedFill =
        fillColor
          ?: if (strokeColor == null) Color.parseColor("#4F46E5") else null
      val layerAlpha = (layer.opacity.coerceIn(0.05f, 1f) * 255f).roundToInt()

      if (resolvedFill != null) {
        val fillPaint =
          Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
            style = Paint.Style.FILL
            if (gradEndColor != null && layerBounds.width() > 1f && layerBounds.height() > 1f) {
              val cx = layerBounds.centerX()
              val cy = layerBounds.centerY()
              val rad = layer.gradientAngleDeg * PI / 180.0
              val dx = cos(rad).toFloat() * (layerBounds.width() * 0.5f)
              val dy = sin(rad).toFloat() * (layerBounds.height() * 0.5f)
              shader =
                LinearGradient(
                  cx - dx,
                  cy - dy,
                  cx + dx,
                  cy + dy,
                  applyLayerOpacity(resolvedFill, layer.opacity),
                  applyLayerOpacity(gradEndColor, layer.opacity),
                  Shader.TileMode.CLAMP,
                )
            } else {
              color = resolvedFill
              alpha = (Color.alpha(resolvedFill) * layer.opacity.coerceIn(0.05f, 1f)).roundToInt()
            }
          }
        canvas.drawPath(path, fillPaint)
      }

      if (strokeColor != null && layer.strokeWidth > 0f) {
        val strokePaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = strokeColor
            alpha = min(255, (Color.alpha(strokeColor) * (layerAlpha / 255f)).roundToInt())
            strokeWidth = (layer.strokeWidth * extraScale).coerceAtLeast(2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
          }
        canvas.drawPath(path, strokePaint)
      }
    }

    val outputBitmap =
      if (workSize != sizePx) {
        val downsampled = Bitmap.createScaledBitmap(workBitmap, sizePx, sizePx, true)
        workBitmap.recycle()
        downsampled
      } else {
        workBitmap
      }

    FileOutputStream(outFile).use { fos ->
      outputBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
    }
    outputBitmap.recycle()
  }

  private fun applyLayerOpacity(argb: Int, opacity: Float): Int {
    val newAlpha = (Color.alpha(argb) * opacity.coerceIn(0.05f, 1f)).roundToInt().coerceIn(0, 255)
    return Color.argb(newAlpha, Color.red(argb), Color.green(argb), Color.blue(argb))
  }

  private fun parseSafeColor(hex: String?): Int? {
    if (hex.isNullOrBlank() || hex.equals("none", ignoreCase = true) || hex.equals("transparent", ignoreCase = true)) {
      return null
    }
    return try {
      Color.parseColor(if (hex.startsWith("#")) hex else "#$hex")
    } catch (_: Exception) {
      null
    }
  }
}

/** Lightweight pure-Kotlin SVG path `d` parser supporting M,L,H,V,C,S,Q,T,A,Z (abs & rel). */
object SvgPathParser {
  fun parse(d: String): Path {
    val path = Path()
    val scanner = Scanner(d)
    var curX = 0f
    var curY = 0f
    var startX = 0f
    var startY = 0f
    var lastCtrlX = 0f
    var lastCtrlY = 0f
    var lastCmd = ' '

    while (scanner.hasMore()) {
      scanner.skipSeparators()
      if (!scanner.hasMore()) break
      val cmd: Char =
        if (scanner.peekIsLetter()) {
          scanner.nextChar()
        } else if (lastCmd != ' ' && scanner.peekIsNumberStart()) {
          when (lastCmd) {
            'M' -> 'L'
            'm' -> 'l'
            else -> lastCmd
          }
        } else {
          scanner.nextChar()
          continue
        }

      when (cmd) {
        'M', 'm' -> {
          var first = true
          while (scanner.hasNextNumber()) {
            val x = scanner.nextFloat() + if (cmd == 'm') curX else 0f
            val y = scanner.nextFloat() + if (cmd == 'm') curY else 0f
            if (first) {
              path.moveTo(x, y)
              startX = x
              startY = y
              first = false
            } else {
              path.lineTo(x, y)
            }
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'L', 'l' -> {
          while (scanner.hasNextNumber()) {
            val x = scanner.nextFloat() + if (cmd == 'l') curX else 0f
            val y = scanner.nextFloat() + if (cmd == 'l') curY else 0f
            path.lineTo(x, y)
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'H', 'h' -> {
          while (scanner.hasNextNumber()) {
            val x = scanner.nextFloat() + if (cmd == 'h') curX else 0f
            path.lineTo(x, curY)
            curX = x
          }
          lastCmd = cmd
        }
        'V', 'v' -> {
          while (scanner.hasNextNumber()) {
            val y = scanner.nextFloat() + if (cmd == 'v') curY else 0f
            path.lineTo(curX, y)
            curY = y
          }
          lastCmd = cmd
        }
        'C', 'c' -> {
          while (scanner.hasNextNumber()) {
            val rel = cmd == 'c'
            val x1 = scanner.nextFloat() + if (rel) curX else 0f
            val y1 = scanner.nextFloat() + if (rel) curY else 0f
            val x2 = scanner.nextFloat() + if (rel) curX else 0f
            val y2 = scanner.nextFloat() + if (rel) curY else 0f
            val x = scanner.nextFloat() + if (rel) curX else 0f
            val y = scanner.nextFloat() + if (rel) curY else 0f
            path.cubicTo(x1, y1, x2, y2, x, y)
            lastCtrlX = x2
            lastCtrlY = y2
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'S', 's' -> {
          while (scanner.hasNextNumber()) {
            val rel = cmd == 's'
            val x1 =
              if (lastCmd in listOf('C', 'c', 'S', 's')) 2f * curX - lastCtrlX else curX
            val y1 =
              if (lastCmd in listOf('C', 'c', 'S', 's')) 2f * curY - lastCtrlY else curY
            val x2 = scanner.nextFloat() + if (rel) curX else 0f
            val y2 = scanner.nextFloat() + if (rel) curY else 0f
            val x = scanner.nextFloat() + if (rel) curX else 0f
            val y = scanner.nextFloat() + if (rel) curY else 0f
            path.cubicTo(x1, y1, x2, y2, x, y)
            lastCtrlX = x2
            lastCtrlY = y2
            curX = x
            curY = y
            lastCmd = cmd
          }
        }
        'Q', 'q' -> {
          while (scanner.hasNextNumber()) {
            val rel = cmd == 'q'
            val x1 = scanner.nextFloat() + if (rel) curX else 0f
            val y1 = scanner.nextFloat() + if (rel) curY else 0f
            val x = scanner.nextFloat() + if (rel) curX else 0f
            val y = scanner.nextFloat() + if (rel) curY else 0f
            path.quadTo(x1, y1, x, y)
            lastCtrlX = x1
            lastCtrlY = y1
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'T', 't' -> {
          while (scanner.hasNextNumber()) {
            val rel = cmd == 't'
            val x1 =
              if (lastCmd in listOf('Q', 'q', 'T', 't')) 2f * curX - lastCtrlX else curX
            val y1 =
              if (lastCmd in listOf('Q', 'q', 'T', 't')) 2f * curY - lastCtrlY else curY
            val x = scanner.nextFloat() + if (rel) curX else 0f
            val y = scanner.nextFloat() + if (rel) curY else 0f
            path.quadTo(x1, y1, x, y)
            lastCtrlX = x1
            lastCtrlY = y1
            curX = x
            curY = y
            lastCmd = cmd
          }
        }
        'A', 'a' -> {
          while (scanner.hasNextNumber()) {
            val rx = abs(scanner.nextFloat())
            val ry = abs(scanner.nextFloat())
            val xAxisRot = scanner.nextFloat()
            val largeArc = scanner.nextFlag()
            val sweep = scanner.nextFlag()
            val rel = cmd == 'a'
            val x = scanner.nextFloat() + if (rel) curX else 0f
            val y = scanner.nextFloat() + if (rel) curY else 0f
            drawArcSegment(path, curX, curY, x, y, rx, ry, xAxisRot, largeArc, sweep)
            curX = x
            curY = y
          }
          lastCmd = cmd
        }
        'Z', 'z' -> {
          path.close()
          curX = startX
          curY = startY
          lastCmd = cmd
        }
        else -> lastCmd = cmd
      }
    }
    return path
  }

  private class Scanner(private val d: String) {
    private var idx = 0
    private val len = d.length

    fun hasMore(): Boolean = idx < len

    fun skipSeparators() {
      while (idx < len && (d[idx].isWhitespace() || d[idx] == ',')) {
        idx++
      }
    }

    fun peekIsLetter(): Boolean = idx < len && d[idx].isLetter()

    fun peekIsNumberStart(): Boolean {
      if (idx >= len) return false
      val c = d[idx]
      return c == '-' || c == '+' || c == '.' || c in '0'..'9'
    }

    fun hasNextNumber(): Boolean {
      skipSeparators()
      return peekIsNumberStart()
    }

    fun nextChar(): Char = d[idx++]

    fun nextFlag(): Boolean {
      skipSeparators()
      if (idx < len && (d[idx] == '0' || d[idx] == '1')) {
        return d[idx++] != '0'
      }
      return nextFloat() != 0f
    }

    fun nextFloat(): Float {
      skipSeparators()
      if (idx >= len) return 0f
      val start = idx
      var hasDot = false
      var hasExp = false
      if (d[idx] == '-' || d[idx] == '+') {
        idx++
      }
      while (idx < len) {
        val c = d[idx]
        if (c in '0'..'9') {
          idx++
        } else if (c == '.' && !hasDot && !hasExp) {
          hasDot = true
          idx++
        } else if ((c == 'e' || c == 'E') && !hasExp) {
          hasExp = true
          idx++
          if (idx < len && (d[idx] == '+' || d[idx] == '-')) idx++
        } else {
          break
        }
      }
      if (idx == start) return 0f
      return d.substring(start, idx).toFloatOrNull() ?: 0f
    }
  }

  private fun drawArcSegment(
    path: Path,
    x0: Float,
    y0: Float,
    x: Float,
    y: Float,
    rxIn: Float,
    ryIn: Float,
    angleDeg: Float,
    largeArc: Boolean,
    sweep: Boolean,
  ) {
    if (x0 == x && y0 == y) return
    if (rxIn == 0f || ryIn == 0f) {
      path.lineTo(x, y)
      return
    }
    val rad = angleDeg * PI / 180.0
    val cosA = cos(rad)
    val sinA = sin(rad)
    val dx2 = (x0 - x) / 2.0
    val dy2 = (y0 - y) / 2.0
    val x1p = cosA * dx2 + sinA * dy2
    val y1p = -sinA * dx2 + cosA * dy2

    var rx = rxIn.toDouble()
    var ry = ryIn.toDouble()
    val lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry)
    if (lambda > 1.0) {
      val s = sqrt(lambda)
      rx *= s
      ry *= s
    }

    val sign = if (largeArc == sweep) -1.0 else 1.0
    val num = max(0.0, rx * rx * ry * ry - rx * rx * y1p * y1p - ry * ry * x1p * x1p)
    val den = rx * rx * y1p * y1p + ry * ry * x1p * x1p
    val coef = if (den > 1e-9) sign * sqrt(num / den) else 0.0
    val cxp = coef * (rx * y1p) / ry
    val cyp = coef * -(ry * x1p) / rx

    val cx = cosA * cxp - sinA * cyp + (x0 + x) / 2.0
    val cy = sinA * cxp + cosA * cyp + (y0 + y) / 2.0

    fun vecAngle(ux: Double, uy: Double, vx: Double, vy: Double): Double {
      val dot = ux * vx + uy * vy
      val len = sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy)
      val c = if (len > 1e-9) (dot / len).coerceIn(-1.0, 1.0) else 1.0
      val a = acos(c)
      return if (ux * vy - uy * vx < 0) -a else a
    }

    val ux = (x1p - cxp) / rx
    val uy = (y1p - cyp) / ry
    val vx = (-x1p - cxp) / rx
    val vy = (-y1p - cyp) / ry
    val theta1 = vecAngle(1.0, 0.0, ux, uy)
    var dTheta = vecAngle(ux, uy, vx, vy)
    if (!sweep && dTheta > 0) dTheta -= 2 * PI
    if (sweep && dTheta < 0) dTheta += 2 * PI

    val segments = max(1, ceil(abs(dTheta) / (PI / 2.0)).toInt())
    val delta = dTheta / segments
    val alpha = (4.0 / 3.0) * kotlin.math.tan(delta / 4.0)

    var t = theta1
    for (seg in 0 until segments) {
      val tNext = t + delta
      val cosT = cos(t)
      val sinT = sin(t)
      val cosN = cos(tNext)
      val sinN = sin(tNext)

      val ep1x = cosT - alpha * sinT
      val ep1y = sinT + alpha * cosT
      val ep2x = cosN + alpha * sinN
      val ep2y = sinN - alpha * cosN

      val c1x = cx + cosA * rx * ep1x - sinA * ry * ep1y
      val c1y = cy + sinA * rx * ep1x + cosA * ry * ep1y
      val c2x = cx + cosA * rx * ep2x - sinA * ry * ep2y
      val c2y = cy + sinA * rx * ep2x + cosA * ry * ep2y
      val endX = cx + cosA * rx * cosN - sinA * ry * sinN
      val endY = cy + sinA * rx * cosN + cosA * ry * sinN

      path.cubicTo(
        c1x.toFloat(),
        c1y.toFloat(),
        c2x.toFloat(),
        c2y.toFloat(),
        endX.toFloat(),
        endY.toFloat(),
      )
      t = tNext
    }
  }
}
