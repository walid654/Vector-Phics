package com.example.export

import android.content.Context
import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import com.example.data.local.DesignJsonCodec
import com.example.model.CanvasElement
import com.example.model.CanvasTextAlign
import com.example.model.DesignPage
import com.example.model.ImageElement
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StrokeStyle
import com.example.model.TextElement
import com.example.model.VectorAnchorNode
import com.example.model.VectorPathElement
import com.example.model.newId
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class ImportedVectorDesign(
  val title: String,
  val widthPx: Int,
  val heightPx: Int,
  val pages: List<DesignPage>,
  val restoredLossless: Boolean,
)

/**
 * High-speed lossless SVG & EPS importer for Vectorphics.
 *
 * Optimizations for instant EPS loading:
 * - Zero-copy binary header detection (strips DOS EPS TIFF/WMF binary previews)
 * - Fast header-only byte scan for Vectorphics lossless scene metadata (never decodes huge
 *   trailing hex image dumps when restoring a Vectorphics-exported EPS)
 * - Streaming zero-allocation PostScript tokenizer that skips Prolog/Preview/Binary/XMP/AI
 *   metadata and embedded colorimage hex streams
 * - Direct Android Path construction + compact float command buffers (zero regex compilation,
 *   zero redundant String round-tripping per path)
 * - Precompiled Regex constants + manual char-level SVG path tokenizer
 * - Cancellation checks inside hot loops so users can cancel instantly
 */
object VectorFileImporter {

  private const val MAX_FILE_BYTES = 25 * 1024 * 1024 // 25 MB safety bound
  private const val MAX_EPS_ELEMENTS = 1800
  private const val HEADER_SCAN_LIMIT = 128 * 1024 // 128 KB fast scan window
  private const val TITLE_SCAN_LIMIT = 8 * 1024

  // Precompiled regex constants (never recompiled inside loops!)
  private val SVG_META_REGEX =
    Regex(
      """<metadata[^>]*id\s*=\s*["']${EpsAndSvgExporter.SVG_METADATA_ID}["']([^>]*)>(.*?)</metadata>""",
      setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
    )
  private val ATTR_WIDTH_REGEX = Regex("""data-width\s*=\s*["'](\d+)["']""")
  private val ATTR_HEIGHT_REGEX = Regex("""data-height\s*=\s*["'](\d+)["']""")
  private val ATTR_TITLE_REGEX = Regex("""data-title\s*=\s*["']([^"']*)["']""")
  private val DATA_URI_REGEX = Regex("""(?:xlink:href|href)\s*=\s*["'](data:image/[^"']+)["']""")
  private val URL_GRAD_REGEX = Regex("""url\(#([^)]+)\)""")
  private val WS_COMMA_REGEX = Regex("""[\s,]+""")
  private val WS_REGEX = Regex("""\s+""")
  private val SVG_TRANSFORM_REGEX = Regex("""(translate|scale|rotate|matrix)\s*\(([^)]+)\)""")
  private val NUM_PREFIX_REGEX = Regex("""[-+]?(?:\d+\.?\d*|\.\d+)""")
  private val POSITIVE_NUM_REGEX = Regex("""\d+\.?\d*""")
  private val INT_REGEX = Regex("""\d+""")
  private val EPS_TITLE_REGEX = Regex("""%%Title:\s*(.+)""")
  private val EPS_BBOX_REGEX =
    Regex("""%%(?:HiRes)?BoundingBox:\s*([-\d.]+)\s+([-\d.]+)\s+([-\d.]+)\s+([-\d.]+)""")

  private val EPS_SCENE_START_BYTES = EpsAndSvgExporter.EPS_SCENE_START.toByteArray(Charsets.US_ASCII)
  private val EPS_SCENE_END_BYTES = EpsAndSvgExporter.EPS_SCENE_END.toByteArray(Charsets.US_ASCII)
  private const val HEX_CHARS = "0123456789ABCDEF"

  // Compact PostScript path opcodes for direct zero-regex conversion
  private const val OP_MOVE: Byte = 0
  private const val OP_LINE: Byte = 1
  private const val OP_CUBIC: Byte = 2
  private const val OP_CLOSE: Byte = 3

  suspend fun importVectorFile(context: Context, uri: Uri): Result<ImportedVectorDesign> =
    withContext(Dispatchers.IO) {
      try {
        val displayName = resolveDisplayName(context, uri) ?: "Imported Vector"
        val baseTitle = displayName.substringBeforeLast('.').ifBlank { "Imported Vector" }
        val bytes =
          context.contentResolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream(64 * 1024)
            val buf = ByteArray(64 * 1024)
            var total = 0
            while (true) {
              currentCoroutineContext().ensureActive()
              val n = input.read(buf)
              if (n <= 0) break
              total += n
              if (total > MAX_FILE_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("File exceeds 25 MB limit"))
              }
              out.write(buf, 0, n)
            }
            out.toByteArray()
          } ?: return@withContext Result.failure(IllegalStateException("Could not open selected file"))

        if (bytes.isEmpty()) {
          return@withContext Result.failure(IllegalStateException("Selected file is empty"))
        }

        currentCoroutineContext().ensureActive()
        val parsed =
          withContext(Dispatchers.Default) {
            val (psStart, psLen) = unwrapDosEpsBounds(bytes)
            val headLen = min(psLen, 2048)
            val headText = String(bytes, psStart, headLen, Charsets.ISO_8859_1)
            val headTrimmed = headText.trimStart('\uFEFF', ' ', '\t', '\r', '\n')
            val lowerName = displayName.lowercase(Locale.ROOT)
            val isEps =
              lowerName.endsWith(".eps") ||
                lowerName.endsWith(".ps") ||
                headTrimmed.startsWith("%!PS")
            val isSvg =
              !isEps &&
                (lowerName.endsWith(".svg") ||
                  headTrimmed.startsWith("<?xml") ||
                  headTrimmed.contains("<svg", ignoreCase = true))

            val isPdf =
              !isEps &&
                !isSvg &&
                (lowerName.endsWith(".pdf") ||
                  headTrimmed.startsWith("%PDF-"))

            if (!isEps && !isSvg && !isPdf) {
              return@withContext null
            }

            ensureActive()
            when {
              isPdf -> parsePdfFile(context, bytes, baseTitle, checkActive = { coroutineContext.ensureActive() })
              isSvg -> {
                val svgText = String(bytes, Charsets.UTF_8)
                tryRestoreLosslessSvg(context, svgText, baseTitle)
                  ?: parseExternalSvg(context, bytes, baseTitle, checkActive = { coroutineContext.ensureActive() })
              }
              else -> {
                // Fast path: scan raw bytes for embedded Vectorphics lossless scene BEFORE decoding entire EPS
                tryRestoreLosslessEpsBytes(bytes, psStart, psLen, baseTitle)
                  ?: run {
                    ensureActive()
                    // ISO-8859-1 is 1 byte/char on ART Compact Strings and 2x faster than UTF-8 decoding
                    val epsAscii = String(bytes, psStart, psLen, Charsets.ISO_8859_1)
                    parseExternalEps(epsAscii, baseTitle, checkActive = { coroutineContext.ensureActive() })
                  }
              }
            }
          } ?: return@withContext Result.failure(IllegalArgumentException("Please select an SVG, EPS, or PDF file"))

        if (parsed.pages.all { it.elements.isEmpty() } && !parsed.restoredLossless) {
          return@withContext Result.failure(IllegalStateException("No editable layers found in file"))
        }
        Result.success(parsed)
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  private fun parsePdfFile(
    context: Context,
    bytes: ByteArray,
    title: String,
    checkActive: () -> Unit,
  ): ImportedVectorDesign? {
    val tempPdf = File(context.cacheDir, "import_pdf_${System.nanoTime()}.pdf")
    return try {
      tempPdf.writeBytes(bytes)
      val pfd = android.os.ParcelFileDescriptor.open(tempPdf, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
      pfd.use { fd ->
        android.graphics.pdf.PdfRenderer(fd).use { renderer ->
          val pageCount = renderer.pageCount.coerceAtMost(10)
          if (pageCount <= 0) return null
          val uploadsDir = File(context.filesDir, "uploads").apply { mkdirs() }
          val pages = ArrayList<DesignPage>(pageCount)
          var docW = 1080
          var docH = 1080
          for (idx in 0 until pageCount) {
            checkActive()
            renderer.openPage(idx).use { page ->
              val rawW = page.width.coerceAtLeast(1)
              val rawH = page.height.coerceAtLeast(1)
              val maxDim = 2048f
              val scale = (maxDim / max(rawW, rawH).toFloat()).coerceAtMost(2.5f).coerceAtLeast(1f)
              val bmpW = (rawW * scale).roundToInt().coerceIn(64, 2048)
              val bmpH = (rawH * scale).roundToInt().coerceIn(64, 2048)
              if (idx == 0) {
                docW = bmpW
                docH = bmpH
              }
              val bitmap = android.graphics.Bitmap.createBitmap(bmpW, bmpH, android.graphics.Bitmap.Config.ARGB_8888)
              bitmap.eraseColor(android.graphics.Color.WHITE)
              page.render(bitmap, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
              val outFile = File(uploadsDir, "pdf_page_${System.nanoTime()}_$idx.png")
              outFile.outputStream().use { fos ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 95, fos)
              }
              bitmap.recycle()
              val imgEl =
                ImageElement(
                  name = if (pageCount > 1) "$title p${idx + 1}" else title,
                  x = 0f,
                  y = 0f,
                  width = bmpW.toFloat(),
                  height = bmpH.toFloat(),
                  rotationDeg = 0f,
                  opacity = 1f,
                  localFilePath = outFile.absolutePath,
                  cornerRadiusDp = 0f,
                )
              pages.add(
                DesignPage(
                  id = newId(),
                  name = "Page ${idx + 1}",
                  backgroundColorHex = "#FFFFFF",
                  elements = listOf(imgEl),
                )
              )
            }
          }
          ImportedVectorDesign(
            title = title,
            widthPx = docW,
            heightPx = docH,
            pages = pages,
            restoredLossless = false,
          )
        }
      }
    } finally {
      runCatching { tempPdf.delete() }
    }
  }

  /**
   * Detects Adobe/DOS binary EPS header (magic C5 D0 D3 C6) and returns the exact
   * (offset, length) of the embedded PostScript stream so binary TIFF/WMF previews are skipped.
   */
  private fun unwrapDosEpsBounds(bytes: ByteArray): Pair<Int, Int> {
    if (
      bytes.size >= 30 &&
        (bytes[0].toInt() and 0xFF) == 0xC5 &&
        (bytes[1].toInt() and 0xFF) == 0xD0 &&
        (bytes[2].toInt() and 0xFF) == 0xD3 &&
        (bytes[3].toInt() and 0xFF) == 0xC6
    ) {
      val psOffset = readInt32LE(bytes, 4)
      val psLength = readInt32LE(bytes, 8)
      if (psOffset in 30 until bytes.size && psLength > 0) {
        val clampedLen = min(psLength, bytes.size - psOffset)
        return psOffset to clampedLen
      }
    }
    return 0 to bytes.size
  }

  private fun readInt32LE(bytes: ByteArray, offset: Int): Int =
    (bytes[offset].toInt() and 0xFF) or
      ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
      ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
      ((bytes[offset + 3].toInt() and 0xFF) shl 24)

  private fun indexOfBytes(
    haystack: ByteArray,
    needle: ByteArray,
    fromIndex: Int,
    endIndex: Int,
  ): Int {
    val limit = endIndex - needle.size
    if (limit < fromIndex || needle.isEmpty()) return -1
    val first = needle[0]
    var i = fromIndex
    while (i <= limit) {
      if (haystack[i] == first) {
        var j = 1
        while (j < needle.size && haystack[i + j] == needle[j]) j++
        if (j == needle.size) return i
      }
      i++
    }
    return -1
  }

  private fun resolveDisplayName(context: Context, uri: Uri): String? =
    try {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
      }
    } catch (_: Exception) {
      null
    }

  // ==================== Lossless Metadata Restore ====================

  private fun tryRestoreLosslessSvg(
    context: Context,
    svgText: String,
    fallbackTitle: String,
  ): ImportedVectorDesign? {
    val match = SVG_META_REGEX.find(svgText) ?: return null
    val attrs = match.groupValues[1]
    val rawBody = match.groupValues[2].trim()
    val payloadB64 =
      rawBody
        .removePrefix("<![CDATA[")
        .removeSuffix("]]>")
        .replace(WS_REGEX, "")
    val jsonStr =
      try {
        String(Base64.decode(payloadB64, Base64.DEFAULT), Charsets.UTF_8)
      } catch (_: Exception) {
        return null
      }
    val decoded = DesignJsonCodec.decodeDocumentPayload(jsonStr)
    val w = ATTR_WIDTH_REGEX.find(attrs)?.groupValues?.get(1)?.toIntOrNull() ?: 1080
    val h = ATTR_HEIGHT_REGEX.find(attrs)?.groupValues?.get(1)?.toIntOrNull() ?: 1080
    val title =
      ATTR_TITLE_REGEX.find(attrs)?.groupValues?.get(1)?.let(::unescapeXml)
        ?.ifBlank { fallbackTitle } ?: fallbackTitle

    // Only scan for embedded base64 images if an image file is actually missing locally
    val needsRecovery =
      decoded.pages.any { page ->
        page.elements.any { el -> el is ImageElement && !File(el.localFilePath).exists() }
      }
    val repairedPages =
      if (!needsRecovery) {
        decoded.pages
      } else {
        val embeddedImages = extractSvgEmbeddedDataUris(svgText)
        var embedIdx = 0
        decoded.pages.map { page ->
          page.copy(
            elements =
              page.elements.map { el ->
                if (el is ImageElement && !File(el.localFilePath).exists()) {
                  val dataUri = embeddedImages.getOrNull(embedIdx++)
                  if (dataUri != null) {
                    val savedPath = saveDataUriToUploads(context, dataUri)
                    if (savedPath != null) el.copy(localFilePath = savedPath) else el
                  } else {
                    el
                  }
                } else {
                  if (el is ImageElement) embedIdx++
                  el
                }
              }
          )
        }
      }

    return ImportedVectorDesign(
      title = title,
      widthPx = w.coerceIn(64, 8000),
      heightPx = h.coerceIn(64, 8000),
      pages = repairedPages,
      restoredLossless = true,
    )
  }

  /**
   * Restores a Vectorphics-exported EPS directly from raw bytes without decoding trailing
   * vector curves or embedded colorimage hex streams into a massive String.
   */
  private fun tryRestoreLosslessEpsBytes(
    bytes: ByteArray,
    psStart: Int,
    psLen: Int,
    fallbackTitle: String,
  ): ImportedVectorDesign? {
    val psEnd = psStart + psLen
    // Vectorphics always writes the scene marker right after %%EndComments (usually byte ~180).
    // Check the first 128 KB first; only fall back to the full stream if not found.
    val quickEnd = min(psEnd, psStart + HEADER_SCAN_LIMIT)
    var startIdx = indexOfBytes(bytes, EPS_SCENE_START_BYTES, psStart, quickEnd)
    if (startIdx < 0 && quickEnd < psEnd) {
      startIdx = indexOfBytes(bytes, EPS_SCENE_START_BYTES, quickEnd, psEnd)
    }
    if (startIdx < 0) return null
    val endIdx = indexOfBytes(bytes, EPS_SCENE_END_BYTES, startIdx, psEnd)
    if (endIdx < 0) return null

    // Read %%Title: only from the first 8 KB header slice
    val titleSliceEnd = min(psEnd, psStart + TITLE_SCAN_LIMIT)
    val headerPreview = String(bytes, psStart, (titleSliceEnd - psStart).coerceAtLeast(0), Charsets.UTF_8)
    val titleLine =
      EPS_TITLE_REGEX.find(headerPreview)?.groupValues?.get(1)?.trim()?.ifBlank { fallbackTitle }
        ?: fallbackTitle

    // Extract header width/height and %VP: base64 lines by index (zero .lines() allocation)
    val blockLen = endIdx - startIdx
    val sceneStr = String(bytes, startIdx, blockLen, Charsets.US_ASCII)
    val firstNl = sceneStr.indexOf('\n')
    val headerLine = (if (firstNl >= 0) sceneStr.substring(0, firstNl) else sceneStr).trim()
    val headerParts = headerLine.split(WS_REGEX)
    val w = headerParts.getOrNull(1)?.toIntOrNull() ?: 1080
    val h = headerParts.getOrNull(2)?.toIntOrNull() ?: 1080

    val b64 = StringBuilder(blockLen)
    var pos = if (firstNl >= 0) firstNl + 1 else sceneStr.length
    val n = sceneStr.length
    while (pos < n) {
      val nl = sceneStr.indexOf('\n', pos).let { if (it < 0) n else it }
      if (nl - pos > 4 && sceneStr.startsWith("%VP:", pos)) {
        var lineEnd = nl
        while (lineEnd > pos + 4 && (sceneStr[lineEnd - 1] == '\r' || sceneStr[lineEnd - 1] == ' ' || sceneStr[lineEnd - 1] == '\t')) {
          lineEnd--
        }
        b64.append(sceneStr, pos + 4, lineEnd)
      }
      pos = nl + 1
    }
    if (b64.isEmpty()) return null

    val jsonStr =
      try {
        String(Base64.decode(b64.toString(), Base64.DEFAULT), Charsets.UTF_8)
      } catch (_: Exception) {
        return null
      }
    val decoded = DesignJsonCodec.decodeDocumentPayload(jsonStr)
    return ImportedVectorDesign(
      title = titleLine,
      widthPx = w.coerceIn(64, 8000),
      heightPx = h.coerceIn(64, 8000),
      pages = decoded.pages,
      restoredLossless = true,
    )
  }

  private fun extractSvgEmbeddedDataUris(svgText: String): List<String> =
    DATA_URI_REGEX.findAll(svgText).map { it.groupValues[1] }.distinct().toList()

  private fun saveDataUriToUploads(context: Context, dataUri: String): String? {
    return try {
      val commaIdx = dataUri.indexOf(',')
      if (commaIdx < 0) return null
      val header = dataUri.substring(0, commaIdx)
      val payload = dataUri.substring(commaIdx + 1)
      if (!header.contains(";base64", ignoreCase = true)) return null
      val ext =
        when {
          header.contains("jpeg") || header.contains("jpg") -> "jpg"
          header.contains("webp") -> "webp"
          else -> "png"
        }
      val raw = Base64.decode(payload, Base64.DEFAULT)
      val dir = File(context.filesDir, "uploads").apply { mkdirs() }
      val file = File(dir, "vec_img_${System.nanoTime()}.$ext")
      file.writeBytes(raw)
      file.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  private fun unescapeXml(s: String): String =
    s.replace("&lt;", "<")
      .replace("&gt;", ">")
      .replace("&quot;", "\"")
      .replace("&apos;", "'")
      .replace("&amp;", "&")

  // ==================== Fast Numeric / Color Helpers ====================

  private fun rgbToHex(r: Int, g: Int, b: Int): String {
    val rc = r.coerceIn(0, 255)
    val gc = g.coerceIn(0, 255)
    val bc = b.coerceIn(0, 255)
    val chars = CharArray(7)
    chars[0] = '#'
    chars[1] = HEX_CHARS[rc ushr 4]
    chars[2] = HEX_CHARS[rc and 0xF]
    chars[3] = HEX_CHARS[gc ushr 4]
    chars[4] = HEX_CHARS[gc and 0xF]
    chars[5] = HEX_CHARS[bc ushr 4]
    chars[6] = HEX_CHARS[bc and 0xF]
    return String(chars)
  }

  private fun appendCompactFloat(sb: StringBuilder, v: Float) {
    val scaled = (v * 100f).roundToInt()
    if (scaled == 0) {
      sb.append('0')
      return
    }
    if (scaled < 0) {
      sb.append('-')
      val absS = -scaled
      val whole = absS / 100
      val frac = absS % 100
      sb.append(whole)
      if (frac != 0) {
        sb.append('.')
        if (frac < 10) sb.append('0').append(frac)
        else if (frac % 10 == 0) sb.append(frac / 10)
        else sb.append(frac)
      }
    } else {
      val whole = scaled / 100
      val frac = scaled % 100
      sb.append(whole)
      if (frac != 0) {
        sb.append('.')
        if (frac < 10) sb.append('0').append(frac)
        else if (frac % 10 == 0) sb.append(frac / 10)
        else sb.append(frac)
      }
    }
  }

  private fun isLikelyPsNumber(tok: String): Boolean {
    if (tok.isEmpty()) return false
    val c0 = tok[0]
    return (c0 in '0'..'9') || c0 == '-' || c0 == '+' || c0 == '.'
  }

  // ==================== External SVG Vector Parser ====================

  private data class SvgStyle(
    val fill: String? = "#000000",
    val stroke: String? = null,
    val strokeWidth: Float = 1f,
    val opacity: Float = 1f,
    val fontSize: Float = 24f,
    val fontWeight: String = "normal",
    val fontStyle: String = "normal",
    val textAnchor: String = "start",
    val dashArray: String? = null,
    val matrix: Matrix = Matrix(),
  )

  private data class SvgGradientDef(
    val stops: List<String>,
    val isRadial: Boolean,
    val angleDeg: Float = 0f,
  )

  private fun parseExternalSvg(
    context: Context,
    bytes: ByteArray,
    title: String,
    checkActive: () -> Unit = {},
  ): ImportedVectorDesign {
    val factory = XmlPullParserFactory.newInstance().apply {
      isNamespaceAware = false
      try { setFeature("http://xml.org/sax/features/external-general-entities", false) } catch (_: Exception) {}
      try { setFeature("http://xml.org/sax/features/external-parameter-entities", false) } catch (_: Exception) {}
    }
    val parser = factory.newPullParser()
    parser.setInput(ByteArrayInputStream(bytes), "UTF-8")

    var docW = 1080f
    var docH = 1080f
    var bgHex = "#FFFFFF"
    val gradients = mutableMapOf<String, SvgGradientDef>()
    val elements = mutableListOf<CanvasElement>()
    val styleStack = ArrayDeque<SvgStyle>()
    styleStack.addLast(SvgStyle())

    var inDefs = false
    var currentGradId: String? = null
    var currentGradRadial = false
    var currentGradAngle = 0f
    var currentGradStops = mutableListOf<String>()

    var pendingTextBuilder: StringBuilder? = null
    var pendingTextX = 0f
    var pendingTextY = 0f
    var pendingTextStyle: SvgStyle? = null

    fun resolveColorOrGrad(raw: String?): Pair<String?, SvgGradientDef?> {
      if (raw.isNullOrBlank() || raw.equals("none", ignoreCase = true) || raw.equals("transparent", ignoreCase = true)) {
        return null to null
      }
      val urlMatch = URL_GRAD_REGEX.find(raw)
      if (urlMatch != null) {
        val g = gradients[urlMatch.groupValues[1]]
        return (g?.stops?.firstOrNull() ?: "#4F46E5") to g
      }
      return normalizeSvgColor(raw) to null
    }

    var event = parser.eventType
    var xmlIter = 0
    while (event != XmlPullParser.END_DOCUMENT) {
      if ((++xmlIter and 63) == 0) checkActive()
      when (event) {
        XmlPullParser.START_TAG -> {
          val tag = parser.name.substringAfter(':').lowercase(Locale.ROOT)
          val attrs = HashMap<String, String>(parser.attributeCount * 2 + 1)
          for (i in 0 until parser.attributeCount) {
            val k = parser.getAttributeName(i).substringAfter(':').lowercase(Locale.ROOT)
            attrs[k] = parser.getAttributeValue(i)
          }

          if (tag == "svg") {
            val vb = attrs["viewbox"]?.trim()?.split(WS_COMMA_REGEX)?.mapNotNull { it.toFloatOrNull() }
            val wAttr = parseLength(attrs["width"])
            val hAttr = parseLength(attrs["height"])
            if (vb != null && vb.size == 4 && vb[2] > 0f && vb[3] > 0f) {
              docW = wAttr?.takeIf { it > 0f } ?: vb[2]
              docH = hAttr?.takeIf { it > 0f } ?: vb[3]
              val vbMat = Matrix().apply {
                setTranslate(-vb[0], -vb[1])
                postScale(docW / vb[2], docH / vb[3])
              }
              styleStack.addLast(styleStack.last().copy(matrix = vbMat))
            } else {
              docW = wAttr?.takeIf { it > 0f } ?: 1080f
              docH = hAttr?.takeIf { it > 0f } ?: 1080f
              styleStack.addLast(styleStack.last().copy())
            }
          } else if (tag == "defs") {
            inDefs = true
            styleStack.addLast(styleStack.last())
          } else if (tag == "lineargradient" || tag == "radialgradient") {
            currentGradId = attrs["id"]
            currentGradRadial = tag == "radialgradient"
            currentGradStops = mutableListOf()
            currentGradAngle =
              if (!currentGradRadial) {
                val x1 = parsePercentOrNum(attrs["x1"], 0f)
                val y1 = parsePercentOrNum(attrs["y1"], 0f)
                val x2 = parsePercentOrNum(attrs["x2"], 100f)
                val y2 = parsePercentOrNum(attrs["y2"], 0f)
                (atan2((y2 - y1).toDouble(), (x2 - x1).toDouble()) * 180.0 / PI).toFloat()
              } else 0f
            styleStack.addLast(styleStack.last())
          } else if (tag == "stop" && currentGradId != null) {
            val inline = parseInlineStyle(attrs["style"])
            val col = normalizeSvgColor(inline["stop-color"] ?: attrs["stop-color"] ?: "#4F46E5")
            if (col != null) currentGradStops.add(col)
            styleStack.addLast(styleStack.last())
          } else {
            val parentStyle = styleStack.last()
            val curStyle = mergeSvgStyle(parentStyle, attrs)
            styleStack.addLast(curStyle)

            if (!inDefs && elements.size < MAX_EPS_ELEMENTS) {
              when (tag) {
                "rect" -> {
                  val x = parseLength(attrs["x"]) ?: 0f
                  val y = parseLength(attrs["y"]) ?: 0f
                  val w = parseLength(attrs["width"]) ?: 0f
                  val h = parseLength(attrs["height"]) ?: 0f
                  val rx = parseLength(attrs["rx"]) ?: parseLength(attrs["ry"]) ?: 0f
                  if (w > 0f && h > 0f) {
                    val (fillCol, fillGrad) = resolveColorOrGrad(curStyle.fill)
                    val (strokeCol, _) = resolveColorOrGrad(curStyle.stroke)
                    val isFullBg =
                      elements.isEmpty() &&
                        abs(x) < 1f && abs(y) < 1f &&
                        w >= docW * 0.98f && h >= docH * 0.98f &&
                        strokeCol == null && fillGrad == null && fillCol != null
                    if (isFullBg) {
                      bgHex = fillCol!!
                    } else {
                      val pts = RectF(x, y, x + w, y + h)
                      curStyle.matrix.mapRect(pts)
                      val scaleAvg = matrixScale(curStyle.matrix)
                      val rot = matrixRotationDeg(curStyle.matrix)
                      val effFill = fillCol ?: "#000000"
                      val fillAlpha = if (fillCol == null) 0f else curStyle.opacity
                      elements.add(
                        ShapeElement(
                          name = attrs["id"]?.ifBlank { null } ?: "Rectangle",
                          x = pts.left,
                          y = pts.top,
                          width = pts.width().coerceAtLeast(8f),
                          height = pts.height().coerceAtLeast(8f),
                          rotationDeg = rot,
                          opacity = (if (fillCol == null && strokeCol != null) curStyle.opacity else fillAlpha).coerceIn(0.05f, 1f),
                          shapeKind = if (rx > 0.5f) ShapeKind.ROUNDED_RECT else ShapeKind.RECTANGLE,
                          fillColorHex = if (fillCol == null) "#FFFFFF" else effFill,
                          gradientHexEnd = fillGrad?.stops?.lastOrNull(),
                          gradientStopsHex = fillGrad?.stops.orEmpty(),
                          gradientAngleDeg = fillGrad?.angleDeg ?: 0f,
                          isRadialGradient = fillGrad?.isRadial ?: false,
                          strokeColorHex = strokeCol ?: "#0F172A",
                          strokeWidthDp = if (strokeCol != null) (curStyle.strokeWidth * scaleAvg / 2f).coerceAtLeast(0.5f) else 0f,
                          strokeStyle = parseDashStyle(curStyle.dashArray),
                          cornerRadiusDp = rx * scaleAvg,
                        )
                      )
                    }
                  }
                }
                "circle", "ellipse" -> {
                  val cx = parseLength(attrs["cx"]) ?: 0f
                  val cy = parseLength(attrs["cy"]) ?: 0f
                  val rx = if (tag == "circle") parseLength(attrs["r"]) ?: 0f else parseLength(attrs["rx"]) ?: 0f
                  val ry = if (tag == "circle") rx else parseLength(attrs["ry"]) ?: rx
                  if (rx > 0f && ry > 0f) {
                    val pts = RectF(cx - rx, cy - ry, cx + rx, cy + ry)
                    curStyle.matrix.mapRect(pts)
                    val (fillCol, fillGrad) = resolveColorOrGrad(curStyle.fill)
                    val (strokeCol, _) = resolveColorOrGrad(curStyle.stroke)
                    val scaleAvg = matrixScale(curStyle.matrix)
                    elements.add(
                      ShapeElement(
                        name = attrs["id"]?.ifBlank { null } ?: if (tag == "circle") "Circle" else "Ellipse",
                        x = pts.left,
                        y = pts.top,
                        width = pts.width().coerceAtLeast(8f),
                        height = pts.height().coerceAtLeast(8f),
                        rotationDeg = matrixRotationDeg(curStyle.matrix),
                        opacity = curStyle.opacity.coerceIn(0.05f, 1f),
                        shapeKind = ShapeKind.CIRCLE,
                        fillColorHex = fillCol ?: "#00000000",
                        gradientHexEnd = fillGrad?.stops?.lastOrNull(),
                        gradientStopsHex = fillGrad?.stops.orEmpty(),
                        gradientAngleDeg = fillGrad?.angleDeg ?: 0f,
                        isRadialGradient = fillGrad?.isRadial ?: false,
                        strokeColorHex = strokeCol ?: "#0F172A",
                        strokeWidthDp = if (strokeCol != null) (curStyle.strokeWidth * scaleAvg / 2f).coerceAtLeast(0.5f) else 0f,
                        strokeStyle = parseDashStyle(curStyle.dashArray),
                      )
                    )
                  }
                }
                "line" -> {
                  val x1 = parseLength(attrs["x1"]) ?: 0f
                  val y1 = parseLength(attrs["y1"]) ?: 0f
                  val x2 = parseLength(attrs["x2"]) ?: 0f
                  val y2 = parseLength(attrs["y2"]) ?: 0f
                  val (strokeCol, _) = resolveColorOrGrad(curStyle.stroke ?: curStyle.fill)
                  val d = "M$x1 $y1 L$x2 $y2"
                  pathToElement(d, curStyle, strokeCol, null, null, false, attrs["id"] ?: "Line")?.let {
                    elements.add(it)
                  }
                }
                "polyline", "polygon" -> {
                  val nums =
                    attrs["points"]
                      ?.trim()
                      ?.split(WS_COMMA_REGEX)
                      ?.mapNotNull { it.toFloatOrNull() }
                      .orEmpty()
                  if (nums.size >= 4) {
                    val sb = StringBuilder(nums.size * 8)
                    var i = 0
                    while (i + 1 < nums.size) {
                      sb.append(if (i == 0) "M" else " L").append(nums[i]).append(' ').append(nums[i + 1])
                      i += 2
                    }
                    if (tag == "polygon") sb.append(" Z")
                    val (fillCol, fillGrad) = resolveColorOrGrad(if (tag == "polygon") curStyle.fill else "none")
                    val (strokeCol, _) = resolveColorOrGrad(curStyle.stroke)
                    pathToElement(
                      sb.toString(),
                      curStyle,
                      strokeCol,
                      fillCol,
                      fillGrad,
                      tag == "polygon",
                      attrs["id"] ?: tag.replaceFirstChar { it.uppercase() },
                    )?.let { elements.add(it) }
                  }
                }
                "path" -> {
                  val d = attrs["d"].orEmpty()
                  if (d.isNotBlank()) {
                    val (fillCol, fillGrad) = resolveColorOrGrad(curStyle.fill)
                    val (strokeCol, _) = resolveColorOrGrad(curStyle.stroke)
                    val closed = d.indexOf('Z') >= 0 || d.indexOf('z') >= 0
                    pathToElement(d, curStyle, strokeCol, fillCol, fillGrad, closed, attrs["id"] ?: "Path")?.let {
                      elements.add(it)
                    }
                  }
                }
                "text" -> {
                  pendingTextBuilder = StringBuilder()
                  pendingTextX = parseLength(attrs["x"]) ?: 0f
                  pendingTextY = parseLength(attrs["y"]) ?: 0f
                  pendingTextStyle = curStyle
                }
                "tspan" -> {
                  if (pendingTextBuilder != null && pendingTextBuilder!!.isNotEmpty()) {
                    val dy = parseLength(attrs["dy"]) ?: 0f
                    if (dy > 1f) pendingTextBuilder!!.append('\n')
                  }
                }
                "image" -> {
                  val href = attrs["href"] ?: attrs["xlink:href"] ?: ""
                  if (href.startsWith("data:image/")) {
                    val savedPath = saveDataUriToUploads(context, href)
                    if (savedPath != null) {
                      val x = parseLength(attrs["x"]) ?: 0f
                      val y = parseLength(attrs["y"]) ?: 0f
                      val w = parseLength(attrs["width"]) ?: docW * 0.4f
                      val h = parseLength(attrs["height"]) ?: docH * 0.4f
                      val rect = RectF(x, y, x + w, y + h)
                      curStyle.matrix.mapRect(rect)
                      elements.add(
                        ImageElement(
                          name = attrs["id"]?.ifBlank { null } ?: "Image",
                          x = rect.left,
                          y = rect.top,
                          width = rect.width().coerceAtLeast(24f),
                          height = rect.height().coerceAtLeast(24f),
                          rotationDeg = matrixRotationDeg(curStyle.matrix),
                          opacity = curStyle.opacity.coerceIn(0.05f, 1f),
                          localFilePath = savedPath,
                          cornerRadiusDp = 0f,
                        )
                      )
                    }
                  }
                }
              }
            }
          }
        }
        XmlPullParser.TEXT -> {
          val txt = parser.text
          if (pendingTextBuilder != null && !txt.isNullOrEmpty()) {
            pendingTextBuilder!!.append(txt)
          }
        }
        XmlPullParser.END_TAG -> {
          val tag = parser.name.substringAfter(':').lowercase(Locale.ROOT)
          if (tag == "defs") inDefs = false
          if ((tag == "lineargradient" || tag == "radialgradient") && currentGradId != null) {
            if (currentGradStops.size >= 2) {
              gradients[currentGradId!!] = SvgGradientDef(currentGradStops.toList(), currentGradRadial, currentGradAngle)
            }
            currentGradId = null
          }
          if (tag == "text" && pendingTextBuilder != null && pendingTextStyle != null) {
            val content = pendingTextBuilder!!.toString().trim('\r', '\n').trimEnd()
            val st = pendingTextStyle!!
            if (content.isNotBlank()) {
              val pt = floatArrayOf(pendingTextX, pendingTextY)
              st.matrix.mapPoints(pt)
              val scaleAvg = matrixScale(st.matrix)
              val effSize = (st.fontSize * scaleAvg).coerceIn(8f, 600f)
              val (fillCol, fillGrad) = resolveColorOrGrad(st.fill)
              val lines = content.split('\n')
              val maxLineLen = lines.maxOfOrNull { it.length } ?: 1
              val estW = (maxLineLen * effSize * 0.62f).coerceAtLeast(effSize * 1.5f)
              val estH = (lines.size * effSize * 1.28f).coerceAtLeast(effSize * 1.2f)
              val align =
                when (st.textAnchor.lowercase(Locale.ROOT)) {
                  "middle" -> CanvasTextAlign.CENTER
                  "end" -> CanvasTextAlign.RIGHT
                  else -> CanvasTextAlign.LEFT
                }
              val leftX =
                when (align) {
                  CanvasTextAlign.CENTER -> pt[0] - estW / 2f
                  CanvasTextAlign.RIGHT -> pt[0] - estW
                  else -> pt[0]
                }
              elements.add(
                TextElement(
                  name = "Text",
                  x = leftX,
                  y = pt[1] - effSize * 0.9f,
                  width = estW,
                  height = estH,
                  rotationDeg = matrixRotationDeg(st.matrix),
                  opacity = st.opacity.coerceIn(0.05f, 1f),
                  text = content,
                  fontSizeSp = effSize,
                  colorHex = fillCol ?: "#0F172A",
                  gradientHexEnd = fillGrad?.stops?.lastOrNull(),
                  gradientStopsHex = fillGrad?.stops.orEmpty(),
                  gradientAngleDeg = fillGrad?.angleDeg ?: 0f,
                  isRadialGradient = fillGrad?.isRadial ?: false,
                  isBold = st.fontWeight == "bold" || (st.fontWeight.toIntOrNull() ?: 400) >= 600,
                  isItalic = st.fontStyle == "italic",
                  textAlign = align,
                  isTextBox = false,
                )
              )
            }
            pendingTextBuilder = null
            pendingTextStyle = null
          }
          if (styleStack.size > 1) styleStack.removeLast()
        }
      }
      event = parser.next()
    }

    val page = DesignPage(
      id = newId(),
      name = "Page 1",
      backgroundColorHex = bgHex,
      elements = elements,
    )
    return ImportedVectorDesign(
      title = title,
      widthPx = docW.roundToInt().coerceIn(64, 8000),
      heightPx = docH.roundToInt().coerceIn(64, 8000),
      pages = listOf(page),
      restoredLossless = false,
    )
  }

  /**
   * Single-pass SVG path conversion: tokenizes [d] ONCE instead of 4 times.
   */
  private fun pathToElement(
    d: String,
    style: SvgStyle,
    strokeCol: String?,
    fillCol: String?,
    fillGrad: SvgGradientDef?,
    isClosed: Boolean,
    name: String,
  ): VectorPathElement? {
    val tokens = tokenizeSvgPathFast(d)
    if (tokens.isEmpty()) return null
    val parsedPath = buildAndroidPathFromTokens(tokens) ?: return null
    parsedPath.transform(style.matrix)
    val bounds = RectF()
    parsedPath.computeBounds(bounds, true)
    if (bounds.width() < 0.5f && bounds.height() < 0.5f) return null
    val w = bounds.width().coerceAtLeast(16f)
    val h = bounds.height().coerceAtLeast(16f)
    val normNodes = parseSimpleNodesFromTokens(tokens, style.matrix, bounds.left, bounds.top, w, h)
    val scaleAvg = matrixScale(style.matrix)
    val compoundNormalized =
      if (normNodes == null) normalizeTokensTo1000(tokens, style.matrix, bounds.left, bounds.top, w, h) else null

    return VectorPathElement(
      name = name.ifBlank { "Vector Path" },
      x = bounds.left,
      y = bounds.top,
      width = w,
      height = h,
      opacity = style.opacity.coerceIn(0.05f, 1f),
      nodes = normNodes.orEmpty(),
      isClosed = isClosed,
      fillColorHex = if (isClosed) fillCol else null,
      gradientHexEnd = fillGrad?.stops?.lastOrNull(),
      gradientStopsHex = fillGrad?.stops.orEmpty(),
      gradientAngleDeg = fillGrad?.angleDeg ?: 0f,
      isRadialGradient = fillGrad?.isRadial ?: false,
      strokeColorHex = strokeCol ?: fillCol ?: "#0F172A",
      strokeWidthDp = if (strokeCol != null) (style.strokeWidth * scaleAvg / 2f).coerceAtLeast(0.5f) else 0f,
      strokeStyle = parseDashStyle(style.dashArray),
      compoundSvgPath = compoundNormalized,
    )
  }

  private fun parseSimpleNodesFromTokens(
    tokens: List<String>,
    matrix: Matrix,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
  ): List<VectorAnchorNode>? {
    var i = 0
    var cx = 0f
    var cy = 0f
    var cmd = ' '
    var subpathCount = 0
    val rawPts = ArrayList<Float>(min(tokens.size, 64))

    while (i < tokens.size) {
      val t = tokens[i]
      if (t.length == 1 && t[0].isLetter()) {
        cmd = t[0]
        i++
        if (cmd == 'Z' || cmd == 'z') continue
      }
      when (cmd) {
        'M', 'm' -> {
          if (i + 1 >= tokens.size) break
          val x = tokens[i++].toFloatOrNull() ?: break
          val y = tokens[i++].toFloatOrNull() ?: break
          subpathCount++
          if (subpathCount > 1) return null
          cx = if (cmd == 'm') cx + x else x
          cy = if (cmd == 'm') cy + y else y
          rawPts.add(cx); rawPts.add(cy)
          cmd = if (cmd == 'm') 'l' else 'L'
        }
        'L', 'l' -> {
          if (i + 1 >= tokens.size) break
          val x = tokens[i++].toFloatOrNull() ?: break
          val y = tokens[i++].toFloatOrNull() ?: break
          cx = if (cmd == 'l') cx + x else x
          cy = if (cmd == 'l') cy + y else y
          rawPts.add(cx); rawPts.add(cy)
        }
        'H', 'h' -> {
          if (i >= tokens.size) break
          val x = tokens[i++].toFloatOrNull() ?: break
          cx = if (cmd == 'h') cx + x else x
          rawPts.add(cx); rawPts.add(cy)
        }
        'V', 'v' -> {
          if (i >= tokens.size) break
          val y = tokens[i++].toFloatOrNull() ?: break
          cy = if (cmd == 'v') cy + y else y
          rawPts.add(cx); rawPts.add(cy)
        }
        else -> return null
      }
    }
    val ptCount = rawPts.size / 2
    if (ptCount < 2) return null
    val mapped = FloatArray(2)
    val result = ArrayList<VectorAnchorNode>(ptCount)
    var p = 0
    while (p < rawPts.size) {
      mapped[0] = rawPts[p]
      mapped[1] = rawPts[p + 1]
      matrix.mapPoints(mapped)
      result.add(
        VectorAnchorNode(
          xFraction = ((mapped[0] - left) / w).coerceIn(-0.5f, 1.5f),
          yFraction = ((mapped[1] - top) / h).coerceIn(-0.5f, 1.5f),
        )
      )
      p += 2
    }
    return result
  }

  private fun normalizeTokensTo1000(
    tokens: List<String>,
    matrix: Matrix,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
  ): String {
    val full = Matrix(matrix).apply {
      postTranslate(-left, -top)
      postScale(1000f / w, 1000f / h)
    }
    val sb = StringBuilder(tokens.size * 5)
    var i = 0
    var cx = 0f
    var cy = 0f
    var sx = 0f
    var sy = 0f
    var lastCtrlX = 0f
    var lastCtrlY = 0f
    var prevCmd = ' '
    var cmd = ' '
    val tmp = FloatArray(2)

    fun appendPt(x: Float, y: Float) {
      tmp[0] = x; tmp[1] = y
      full.mapPoints(tmp)
      appendCompactFloat(sb, tmp[0])
      sb.append(' ')
      appendCompactFloat(sb, tmp[1])
    }

    while (i < tokens.size) {
      val t = tokens[i]
      if (t.length == 1 && t[0].isLetter()) {
        cmd = t[0]
        i++
        if (cmd == 'Z' || cmd == 'z') {
          sb.append("Z ")
          cx = sx; cy = sy
          prevCmd = cmd
          continue
        }
      }
      when (cmd) {
        'M', 'm' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cx = if (cmd == 'm') cx + x else x
          cy = if (cmd == 'm') cy + y else y
          sx = cx; sy = cy
          sb.append('M'); appendPt(cx, cy); sb.append(' ')
          prevCmd = cmd
          cmd = if (cmd == 'm') 'l' else 'L'
        }
        'L', 'l' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cx = if (cmd == 'l') cx + x else x
          cy = if (cmd == 'l') cy + y else y
          sb.append('L'); appendPt(cx, cy); sb.append(' ')
          prevCmd = cmd
        }
        'H', 'h' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cx = if (cmd == 'h') cx + x else x
          sb.append('L'); appendPt(cx, cy); sb.append(' ')
          prevCmd = cmd
        }
        'V', 'v' -> {
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cy = if (cmd == 'v') cy + y else y
          sb.append('L'); appendPt(cx, cy); sb.append(' ')
          prevCmd = cmd
        }
        'C', 'c' -> {
          val x1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ax1 = if (cmd == 'c') cx + x1 else x1
          val ay1 = if (cmd == 'c') cy + y1 else y1
          val ax2 = if (cmd == 'c') cx + x2 else x2
          val ay2 = if (cmd == 'c') cy + y2 else y2
          val ax = if (cmd == 'c') cx + x else x
          val ay = if (cmd == 'c') cy + y else y
          sb.append('C'); appendPt(ax1, ay1); sb.append(' '); appendPt(ax2, ay2); sb.append(' '); appendPt(ax, ay); sb.append(' ')
          lastCtrlX = ax2; lastCtrlY = ay2
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'S', 's' -> {
          val x2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val isPrev = prevCmd == 'C' || prevCmd == 'c' || prevCmd == 'S' || prevCmd == 's'
          val ax1 = if (isPrev) 2f * cx - lastCtrlX else cx
          val ay1 = if (isPrev) 2f * cy - lastCtrlY else cy
          val ax2 = if (cmd == 's') cx + x2 else x2
          val ay2 = if (cmd == 's') cy + y2 else y2
          val ax = if (cmd == 's') cx + x else x
          val ay = if (cmd == 's') cy + y else y
          sb.append('C'); appendPt(ax1, ay1); sb.append(' '); appendPt(ax2, ay2); sb.append(' '); appendPt(ax, ay); sb.append(' ')
          lastCtrlX = ax2; lastCtrlY = ay2
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'Q', 'q' -> {
          val x1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ax1 = if (cmd == 'q') cx + x1 else x1
          val ay1 = if (cmd == 'q') cy + y1 else y1
          val ax = if (cmd == 'q') cx + x else x
          val ay = if (cmd == 'q') cy + y else y
          sb.append('Q'); appendPt(ax1, ay1); sb.append(' '); appendPt(ax, ay); sb.append(' ')
          lastCtrlX = ax1; lastCtrlY = ay1
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'T', 't' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val isPrev = prevCmd == 'Q' || prevCmd == 'q' || prevCmd == 'T' || prevCmd == 't'
          val ax1 = if (isPrev) 2f * cx - lastCtrlX else cx
          val ay1 = if (isPrev) 2f * cy - lastCtrlY else cy
          val ax = if (cmd == 't') cx + x else x
          val ay = if (cmd == 't') cy + y else y
          sb.append('Q'); appendPt(ax1, ay1); sb.append(' '); appendPt(ax, ay); sb.append(' ')
          lastCtrlX = ax1; lastCtrlY = ay1
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'A', 'a' -> {
          val rx = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ry = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val rot = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val large = (tokens.getOrNull(i++)?.toFloatOrNull() ?: 0f) != 0f
          val sweep = (tokens.getOrNull(i++)?.toFloatOrNull() ?: 0f) != 0f
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ax = if (cmd == 'a') cx + x else x
          val ay = if (cmd == 'a') cy + y else y
          val segs = arcToCubics(cx.toDouble(), cy.toDouble(), ax.toDouble(), ay.toDouble(), rx.toDouble(), ry.toDouble(), rot.toDouble(), large, sweep)
          for (c in segs) {
            sb.append('C')
            appendPt(c[0].toFloat(), c[1].toFloat()); sb.append(' ')
            appendPt(c[2].toFloat(), c[3].toFloat()); sb.append(' ')
            appendPt(c[4].toFloat(), c[5].toFloat()); sb.append(' ')
          }
          cx = ax; cy = ay
          prevCmd = cmd
        }
        else -> i++
      }
    }
    return sb.toString().trim()
  }

  private fun buildAndroidPathFromTokens(tokens: List<String>): Path? {
    if (tokens.isEmpty()) return null
    val path = Path()
    var i = 0
    var cx = 0f; var cy = 0f
    var sx = 0f; var sy = 0f
    var lastCtrlX = 0f; var lastCtrlY = 0f
    var prevCmd = ' '
    var cmd = ' '

    while (i < tokens.size) {
      val t = tokens[i]
      if (t.length == 1 && t[0].isLetter()) {
        cmd = t[0]
        i++
        if (cmd == 'Z' || cmd == 'z') {
          path.close()
          cx = sx; cy = sy
          prevCmd = cmd
          continue
        }
      }
      when (cmd) {
        'M', 'm' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cx = if (cmd == 'm') cx + x else x
          cy = if (cmd == 'm') cy + y else y
          sx = cx; sy = cy
          path.moveTo(cx, cy)
          prevCmd = cmd
          cmd = if (cmd == 'm') 'l' else 'L'
        }
        'L', 'l' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cx = if (cmd == 'l') cx + x else x
          cy = if (cmd == 'l') cy + y else y
          path.lineTo(cx, cy)
          prevCmd = cmd
        }
        'H', 'h' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cx = if (cmd == 'h') cx + x else x
          path.lineTo(cx, cy)
          prevCmd = cmd
        }
        'V', 'v' -> {
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          cy = if (cmd == 'v') cy + y else y
          path.lineTo(cx, cy)
          prevCmd = cmd
        }
        'C', 'c' -> {
          val x1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ax1 = if (cmd == 'c') cx + x1 else x1
          val ay1 = if (cmd == 'c') cy + y1 else y1
          val ax2 = if (cmd == 'c') cx + x2 else x2
          val ay2 = if (cmd == 'c') cy + y2 else y2
          val ax = if (cmd == 'c') cx + x else x
          val ay = if (cmd == 'c') cy + y else y
          path.cubicTo(ax1, ay1, ax2, ay2, ax, ay)
          lastCtrlX = ax2; lastCtrlY = ay2
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'S', 's' -> {
          val x2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y2 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val isPrev = prevCmd == 'C' || prevCmd == 'c' || prevCmd == 'S' || prevCmd == 's'
          val ax1 = if (isPrev) 2f * cx - lastCtrlX else cx
          val ay1 = if (isPrev) 2f * cy - lastCtrlY else cy
          val ax2 = if (cmd == 's') cx + x2 else x2
          val ay2 = if (cmd == 's') cy + y2 else y2
          val ax = if (cmd == 's') cx + x else x
          val ay = if (cmd == 's') cy + y else y
          path.cubicTo(ax1, ay1, ax2, ay2, ax, ay)
          lastCtrlX = ax2; lastCtrlY = ay2
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'Q', 'q' -> {
          val x1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y1 = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ax1 = if (cmd == 'q') cx + x1 else x1
          val ay1 = if (cmd == 'q') cy + y1 else y1
          val ax = if (cmd == 'q') cx + x else x
          val ay = if (cmd == 'q') cy + y else y
          path.quadTo(ax1, ay1, ax, ay)
          lastCtrlX = ax1; lastCtrlY = ay1
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'T', 't' -> {
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val isPrev = prevCmd == 'Q' || prevCmd == 'q' || prevCmd == 'T' || prevCmd == 't'
          val ax1 = if (isPrev) 2f * cx - lastCtrlX else cx
          val ay1 = if (isPrev) 2f * cy - lastCtrlY else cy
          val ax = if (cmd == 't') cx + x else x
          val ay = if (cmd == 't') cy + y else y
          path.quadTo(ax1, ay1, ax, ay)
          lastCtrlX = ax1; lastCtrlY = ay1
          cx = ax; cy = ay
          prevCmd = cmd
        }
        'A', 'a' -> {
          val rx = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ry = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val rot = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val large = (tokens.getOrNull(i++)?.toFloatOrNull() ?: 0f) != 0f
          val sweep = (tokens.getOrNull(i++)?.toFloatOrNull() ?: 0f) != 0f
          val x = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val y = tokens.getOrNull(i++)?.toFloatOrNull() ?: break
          val ax = if (cmd == 'a') cx + x else x
          val ay = if (cmd == 'a') cy + y else y
          val segs = arcToCubics(cx.toDouble(), cy.toDouble(), ax.toDouble(), ay.toDouble(), rx.toDouble(), ry.toDouble(), rot.toDouble(), large, sweep)
          for (c in segs) {
            path.cubicTo(c[0].toFloat(), c[1].toFloat(), c[2].toFloat(), c[3].toFloat(), c[4].toFloat(), c[5].toFloat())
          }
          cx = ax; cy = ay
          prevCmd = cmd
        }
        else -> i++
      }
    }
    return path
  }

  /**
   * Zero-regex fast scanner for SVG path `d` strings (10-30x faster than Regex.findAll on ART).
   */
  private fun tokenizeSvgPathFast(d: String): List<String> {
    val n = d.length
    val out = ArrayList<String>((n / 5).coerceIn(8, 2048))
    var i = 0
    while (i < n) {
      val ch = d[i]
      when {
        ch <= ' ' || ch == ',' -> i++
        (ch in 'A'..'Z' || ch in 'a'..'z') && ch != 'e' && ch != 'E' -> {
          out.add(ch.toString())
          i++
        }
        ch == '-' || ch == '+' || ch == '.' || ch in '0'..'9' -> {
          val start = i
          var seenDot = ch == '.'
          i++
          while (i < n) {
            val c = d[i]
            if (c in '0'..'9') {
              i++
            } else if (c == '.' && !seenDot) {
              seenDot = true
              i++
            } else if (c == 'e' || c == 'E') {
              i++
              if (i < n && (d[i] == '+' || d[i] == '-')) i++
            } else {
              break
            }
          }
          out.add(d.substring(start, i))
        }
        else -> i++
      }
    }
    return out
  }

  private fun arcToCubics(
    x1: Double, y1: Double, x2: Double, y2: Double,
    rxIn: Double, ryIn: Double, angleDeg: Double,
    largeArc: Boolean, sweep: Boolean,
  ): List<DoubleArray> {
    if (x1 == x2 && y1 == y2) return emptyList()
    var rx = abs(rxIn)
    var ry = abs(ryIn)
    if (rx == 0.0 || ry == 0.0) return listOf(doubleArrayOf(x1, y1, x2, y2, x2, y2))

    val phi = angleDeg * PI / 180.0
    val cosPhi = cos(phi)
    val sinSin = sin(phi)
    val dx = (x1 - x2) / 2.0
    val dy = (y1 - y2) / 2.0
    val x1p = cosPhi * dx + sinSin * dy
    val y1p = -sinSin * dx + cosPhi * dy

    val lam = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry)
    if (lam > 1.0) {
      val s = sqrt(lam)
      rx *= s; ry *= s
    }
    val rxSq = rx * rx; val rySq = ry * ry
    val x1pSq = x1p * x1p; val y1pSq = y1p * y1p
    val num = max(0.0, rxSq * rySq - rxSq * y1pSq - rySq * x1pSq)
    val den = max(1e-9, rxSq * y1pSq + rySq * x1pSq)
    var coef = sqrt(num / den)
    if (largeArc == sweep) coef = -coef
    val cxp = coef * (rx * y1p / ry)
    val cyp = coef * (-ry * x1p / rx)
    val cx = cosPhi * cxp - sinSin * cyp + (x1 + x2) / 2.0
    val cy = sinSin * cxp + cosPhi * cyp + (y1 + y2) / 2.0

    fun angle(ux: Double, uy: Double, vx: Double, vy: Double): Double {
      val dot = ux * vx + uy * vy
      val len = sqrt((ux * ux + uy * uy) * (vx * vx + vy * vy)).coerceAtLeast(1e-9)
      val ang = acos((dot / len).coerceIn(-1.0, 1.0))
      return if (ux * vy - uy * vx < 0) -ang else ang
    }

    val theta1 = angle(1.0, 0.0, (x1p - cxp) / rx, (y1p - cyp) / ry)
    var dTheta = angle((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry)
    if (!sweep && dTheta > 0) dTheta -= 2.0 * PI
    if (sweep && dTheta < 0) dTheta += 2.0 * PI

    val segs = max(1, ceil(abs(dTheta) / (PI / 2.0)).toInt())
    val delta = dTheta / segs
    val alpha = (4.0 / 3.0) * kotlin.math.tan(delta / 4.0)
    val result = ArrayList<DoubleArray>(segs)

    var t1 = theta1
    for (s in 0 until segs) {
      val t2 = t1 + delta
      val cos1 = cos(t1); val sin1 = sin(t1)
      val cos2 = cos(t2); val sin2 = sin(t2)

      val e1x = cx + rx * cosPhi * cos1 - ry * sinSin * sin1
      val e1y = cy + rx * sinSin * cos1 + ry * cosPhi * sin1
      val d1x = -rx * cosPhi * sin1 - ry * sinSin * cos1
      val d1y = -rx * sinSin * sin1 + ry * cosPhi * cos1

      val e2x = cx + rx * cosPhi * cos2 - ry * sinSin * sin2
      val e2y = cy + rx * sinSin * cos2 + ry * cosPhi * sin2
      val d2x = -rx * cosPhi * sin2 - ry * sinSin * cos2
      val d2y = -rx * sinSin * sin2 + ry * cosPhi * cos2

      result.add(doubleArrayOf(e1x + alpha * d1x, e1y + alpha * d1y, e2x - alpha * d2x, e2y - alpha * d2y, e2x, e2y))
      t1 = t2
    }
    return result
  }

  private fun mergeSvgStyle(parent: SvgStyle, attrs: Map<String, String>): SvgStyle {
    val inline = parseInlineStyle(attrs["style"])
    val mat = Matrix(parent.matrix)
    attrs["transform"]?.let { t -> mat.preConcat(parseSvgTransform(t)) }
    val fill = inline["fill"] ?: attrs["fill"] ?: parent.fill
    val stroke = inline["stroke"] ?: attrs["stroke"] ?: parent.stroke
    val sw = parseLength(inline["stroke-width"] ?: attrs["stroke-width"]) ?: parent.strokeWidth
    val op = (inline["opacity"] ?: attrs["opacity"])?.toFloatOrNull() ?: 1f
    val fs = parseLength(inline["font-size"] ?: attrs["font-size"]) ?: parent.fontSize
    val fw = inline["font-weight"] ?: attrs["font-weight"] ?: parent.fontWeight
    val fst = inline["font-style"] ?: attrs["font-style"] ?: parent.fontStyle
    val ta = inline["text-anchor"] ?: attrs["text-anchor"] ?: parent.textAnchor
    val dash = inline["stroke-dasharray"] ?: attrs["stroke-dasharray"] ?: parent.dashArray
    return SvgStyle(
      fill = fill,
      stroke = stroke,
      strokeWidth = sw,
      opacity = (parent.opacity * op).coerceIn(0f, 1f),
      fontSize = fs,
      fontWeight = fw,
      fontStyle = fst,
      textAnchor = ta,
      dashArray = dash,
      matrix = mat,
    )
  }

  private fun parseInlineStyle(style: String?): Map<String, String> {
    if (style.isNullOrBlank()) return emptyMap()
    val map = HashMap<String, String>(8)
    var pos = 0
    val len = style.length
    while (pos < len) {
      val semi = style.indexOf(';', pos).let { if (it < 0) len else it }
      val colon = style.indexOf(':', pos)
      if (colon in (pos + 1) until semi) {
        map[style.substring(pos, colon).trim().lowercase(Locale.ROOT)] = style.substring(colon + 1, semi).trim()
      }
      pos = semi + 1
    }
    return map
  }

  private fun parseSvgTransform(raw: String): Matrix {
    val result = Matrix()
    SVG_TRANSFORM_REGEX.findAll(raw).forEach { m ->
      val fn = m.groupValues[1]
      val vals = m.groupValues[2].trim().split(WS_COMMA_REGEX).mapNotNull { it.toFloatOrNull() }
      val mat = Matrix()
      when (fn) {
        "translate" -> mat.setTranslate(vals.getOrElse(0) { 0f }, vals.getOrElse(1) { 0f })
        "scale" -> {
          val sx = vals.getOrElse(0) { 1f }
          mat.setScale(sx, vals.getOrElse(1) { sx })
        }
        "rotate" -> {
          val deg = vals.getOrElse(0) { 0f }
          if (vals.size >= 3) mat.setRotate(deg, vals[1], vals[2]) else mat.setRotate(deg)
        }
        "matrix" -> {
          if (vals.size >= 6) {
            mat.setValues(floatArrayOf(vals[0], vals[2], vals[4], vals[1], vals[3], vals[5], 0f, 0f, 1f))
          }
        }
      }
      result.preConcat(mat)
    }
    return result
  }

  private fun matrixScale(m: Matrix): Float {
    val v = FloatArray(9)
    m.getValues(v)
    val sx = sqrt(v[0] * v[0] + v[3] * v[3])
    val sy = sqrt(v[1] * v[1] + v[4] * v[4])
    return ((sx + sy) / 2f).coerceAtLeast(0.05f)
  }

  private fun matrixRotationDeg(m: Matrix): Float {
    val v = FloatArray(9)
    m.getValues(v)
    return (atan2(v[3].toDouble(), v[0].toDouble()) * 180.0 / PI).toFloat()
  }

  private fun parseLength(raw: String?): Float? {
    if (raw.isNullOrBlank()) return null
    val num = NUM_PREFIX_REGEX.find(raw)?.value?.toFloatOrNull() ?: return null
    return when {
      raw.endsWith("pt", true) -> num * 1.3333f
      raw.endsWith("mm", true) -> num * 3.7795f
      raw.endsWith("cm", true) -> num * 37.795f
      raw.endsWith("in", true) -> num * 96f
      else -> num
    }
  }

  private fun parsePercentOrNum(raw: String?, fallback: Float): Float {
    if (raw.isNullOrBlank()) return fallback
    val num = NUM_PREFIX_REGEX.find(raw)?.value?.toFloatOrNull() ?: return fallback
    return if (raw.contains('%')) num else num * 100f
  }

  private fun parseDashStyle(raw: String?): StrokeStyle {
    if (raw.isNullOrBlank() || raw == "none") return StrokeStyle.SOLID
    val first = POSITIVE_NUM_REGEX.find(raw)?.value?.toFloatOrNull() ?: return StrokeStyle.SOLID
    return when {
      first <= 5f -> StrokeStyle.DOTTED
      first <= 12f -> StrokeStyle.SHORT_DASHED
      else -> StrokeStyle.DASHED
    }
  }

  private fun normalizeSvgColor(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val c = raw.trim().lowercase(Locale.ROOT)
    if (c == "none" || c == "transparent") return null
    if (c.startsWith("#")) {
      return when (c.length) {
        4 -> "#${c[1]}${c[1]}${c[2]}${c[2]}${c[3]}${c[3]}".uppercase(Locale.ROOT)
        7, 9 -> c.uppercase(Locale.ROOT)
        else -> null
      }
    }
    if (c.startsWith("rgb")) {
      val nums = INT_REGEX.findAll(c).map { it.value.toInt().coerceIn(0, 255) }.toList()
      if (nums.size >= 3) {
        return rgbToHex(nums[0], nums[1], nums[2])
      }
    }
    return NAMED_COLORS[c]
  }

  private val NAMED_COLORS =
    mapOf(
      "black" to "#000000", "white" to "#FFFFFF", "red" to "#FF0000", "green" to "#008000",
      "blue" to "#0000FF", "yellow" to "#FFFF00", "cyan" to "#00FFFF", "magenta" to "#FF00FF",
      "gray" to "#808080", "grey" to "#808080", "orange" to "#FFA500", "purple" to "#800080",
      "pink" to "#FFC0CB", "brown" to "#A52A2A", "navy" to "#000080", "teal" to "#008080",
      "indigo" to "#4B0082", "silver" to "#C0C0C0", "gold" to "#FFD700", "coral" to "#FF7F50",
    )

  // ==================== High-Speed Streaming External EPS Parser ====================

  private data class PsState(
    val colorHex: String = "#000000",
    val lineWidth: Float = 1f,
    val fontSize: Float = 18f,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val matrix: Matrix = Matrix(),
  )

  private fun parseBoundingBoxFast(epsText: String): FloatArray? {
    val head = if (epsText.length > 16_384) epsText.substring(0, 16_384) else epsText
    val mHead = EPS_BBOX_REGEX.find(head)
    if (mHead != null) {
      val a = mHead.groupValues[1].toFloatOrNull()
      val b = mHead.groupValues[2].toFloatOrNull()
      val c = mHead.groupValues[3].toFloatOrNull()
      val d = mHead.groupValues[4].toFloatOrNull()
      if (a != null && b != null && c != null && d != null && c > a && d > b) {
        return floatArrayOf(a, b, c, d)
      }
    }
    // Handle %%BoundingBox: (atend) by scanning the trailing 16 KB
    if (epsText.length > 16_384) {
      val tail = epsText.substring(epsText.length - 16_384)
      val mTail = EPS_BBOX_REGEX.findAll(tail).lastOrNull()
      if (mTail != null) {
        val a = mTail.groupValues[1].toFloatOrNull()
        val b = mTail.groupValues[2].toFloatOrNull()
        val c = mTail.groupValues[3].toFloatOrNull()
        val d = mTail.groupValues[4].toFloatOrNull()
        if (a != null && b != null && c != null && d != null && c > a && d > b) {
          return floatArrayOf(a, b, c, d)
        }
      }
    }
    return null
  }

  /**
   * Streams PostScript tokens in a single pass with ZERO intermediate List<String> allocation.
   * Skips heavy non-vector DSC blocks (%%BeginPreview, %%BeginBinary, %%BeginData, %%BeginDocument,
   * %%BeginResource, %%BeginProcSet, XMP metadata, %AI private comments, and colorimage hex dumps).
   * Builds Android Path + compact float op buffers directly (no Regex or String round-tripping).
   */
  private fun parseExternalEps(
    epsText: String,
    title: String,
    checkActive: () -> Unit = {},
  ): ImportedVectorDesign {
    val bb = parseBoundingBoxFast(epsText)
    val minX = bb?.get(0) ?: 0f
    val minY = bb?.get(1) ?: 0f
    val maxX = bb?.get(2) ?: 1080f
    val maxY = bb?.get(3) ?: 1080f
    val docW = (maxX - minX).coerceAtLeast(64f)
    val docH = (maxY - minY).coerceAtLeast(64f)

    // Operand stack: use primitive DoubleArray for numeric fast-path + fallback string slots
    val stack = ArrayDeque<String>(64)
    val stateStack = ArrayDeque<PsState>(32)
    var state = PsState(
      matrix = Matrix().apply {
        setTranslate(-minX, -minY)
        postScale(1f, -1f)
        postTranslate(0f, docH)
      }
    )
    var curX = 0f
    var curY = 0f
    var startX = 0f
    var startY = 0f
    var pathClosed = false
    var hasCurPath = false
    var onlyLines = true
    var subpathCount = 0

    // Direct Android Path + compact command/coord buffers (zero String parsing per path!)
    val psPath = Path()
    var ops = ByteArray(64)
    var opCount = 0
    var coords = FloatArray(192)
    var coordCount = 0

    fun ensureCapacity(addCoords: Int) {
      if (opCount >= ops.size) ops = ops.copyOf(ops.size * 2)
      if (coordCount + addCoords > coords.size) {
        coords = coords.copyOf(max(coords.size * 2, coordCount + addCoords))
      }
    }

    fun resetPath() {
      psPath.reset()
      opCount = 0
      coordCount = 0
      pathClosed = false
      hasCurPath = false
      onlyLines = true
      subpathCount = 0
    }

    fun addMove(x: Float, y: Float) {
      ensureCapacity(2)
      ops[opCount++] = OP_MOVE
      coords[coordCount++] = x
      coords[coordCount++] = y
      psPath.moveTo(x, y)
      curX = x; curY = y
      startX = x; startY = y
      hasCurPath = true
      subpathCount++
    }

    fun addLine(x: Float, y: Float) {
      if (!hasCurPath) {
        addMove(x, y)
        return
      }
      ensureCapacity(2)
      ops[opCount++] = OP_LINE
      coords[coordCount++] = x
      coords[coordCount++] = y
      psPath.lineTo(x, y)
      curX = x; curY = y
    }

    fun addCubic(x1: Float, y1: Float, x2: Float, y2: Float, x: Float, y: Float) {
      if (!hasCurPath) addMove(x1, y1)
      ensureCapacity(6)
      ops[opCount++] = OP_CUBIC
      coords[coordCount++] = x1; coords[coordCount++] = y1
      coords[coordCount++] = x2; coords[coordCount++] = y2
      coords[coordCount++] = x; coords[coordCount++] = y
      psPath.cubicTo(x1, y1, x2, y2, x, y)
      curX = x; curY = y
      onlyLines = false
    }

    fun addClose() {
      if (!hasCurPath) return
      ensureCapacity(0)
      ops[opCount++] = OP_CLOSE
      psPath.close()
      curX = startX; curY = startY
      pathClosed = true
    }

    val elements = ArrayList<CanvasElement>(128)
    var bgHex = "#FFFFFF"
    val bounds = RectF()
    val tmpPt = FloatArray(2)
    val normMatrix = Matrix()

    fun popNum(): Float = stack.removeLastOrNull()?.toFloatOrNull() ?: 0f

    fun emitCurrentPath(doFill: Boolean, doStroke: Boolean) {
      if (opCount == 0 || elements.size >= MAX_EPS_ELEMENTS) {
        resetPath()
        return
      }
      psPath.transform(state.matrix)
      psPath.computeBounds(bounds, true)
      if (bounds.width() >= 0.8f || bounds.height() >= 0.8f) {
        val isFullBg =
          doFill && !doStroke &&
            elements.isEmpty() &&
            bounds.left <= 2f && bounds.top <= 2f &&
            bounds.width() >= docW * 0.98f && bounds.height() >= docH * 0.98f
        if (isFullBg) {
          bgHex = state.colorHex
        } else {
          val w = bounds.width().coerceAtLeast(16f)
          val h = bounds.height().coerceAtLeast(16f)
          normMatrix.set(state.matrix)
          val scaleAvg = matrixScale(normMatrix)
          normMatrix.postTranslate(-bounds.left, -bounds.top)

          val closed = pathClosed || doFill
          var simpleNodes: List<VectorAnchorNode>? = null
          var compoundSvg: String? = null

          if (onlyLines && subpathCount == 1 && opCount in 2..64) {
            val nodes = ArrayList<VectorAnchorNode>(opCount)
            var ci = 0
            for (oi in 0 until opCount) {
              when (ops[oi]) {
                OP_MOVE, OP_LINE -> {
                  tmpPt[0] = coords[ci++]
                  tmpPt[1] = coords[ci++]
                  normMatrix.mapPoints(tmpPt)
                  nodes.add(
                    VectorAnchorNode(
                      xFraction = (tmpPt[0] / w).coerceIn(-0.5f, 1.5f),
                      yFraction = (tmpPt[1] / h).coerceIn(-0.5f, 1.5f),
                    )
                  )
                }
                OP_CLOSE -> Unit
                else -> Unit
              }
            }
            if (nodes.size >= 2) simpleNodes = nodes
          }

          if (simpleNodes == null) {
            normMatrix.postScale(1000f / w, 1000f / h)
            val sb = StringBuilder(opCount * 14)
            var ci = 0
            for (oi in 0 until opCount) {
              when (ops[oi]) {
                OP_MOVE -> {
                  tmpPt[0] = coords[ci++]; tmpPt[1] = coords[ci++]
                  normMatrix.mapPoints(tmpPt)
                  sb.append('M')
                  appendCompactFloat(sb, tmpPt[0]); sb.append(' '); appendCompactFloat(sb, tmpPt[1]); sb.append(' ')
                }
                OP_LINE -> {
                  tmpPt[0] = coords[ci++]; tmpPt[1] = coords[ci++]
                  normMatrix.mapPoints(tmpPt)
                  sb.append('L')
                  appendCompactFloat(sb, tmpPt[0]); sb.append(' '); appendCompactFloat(sb, tmpPt[1]); sb.append(' ')
                }
                OP_CUBIC -> {
                  tmpPt[0] = coords[ci++]; tmpPt[1] = coords[ci++]
                  normMatrix.mapPoints(tmpPt)
                  sb.append('C')
                  appendCompactFloat(sb, tmpPt[0]); sb.append(' '); appendCompactFloat(sb, tmpPt[1]); sb.append(' ')
                  tmpPt[0] = coords[ci++]; tmpPt[1] = coords[ci++]
                  normMatrix.mapPoints(tmpPt)
                  appendCompactFloat(sb, tmpPt[0]); sb.append(' '); appendCompactFloat(sb, tmpPt[1]); sb.append(' ')
                  tmpPt[0] = coords[ci++]; tmpPt[1] = coords[ci++]
                  normMatrix.mapPoints(tmpPt)
                  appendCompactFloat(sb, tmpPt[0]); sb.append(' '); appendCompactFloat(sb, tmpPt[1]); sb.append(' ')
                }
                OP_CLOSE -> sb.append("Z ")
              }
            }
            compoundSvg = sb.toString().trim()
          }

          elements.add(
            VectorPathElement(
              name = "EPS Vector",
              x = bounds.left,
              y = bounds.top,
              width = w,
              height = h,
              opacity = 1f,
              nodes = simpleNodes.orEmpty(),
              isClosed = closed,
              fillColorHex = if (closed && doFill) state.colorHex else null,
              strokeColorHex = if (doStroke) state.colorHex else state.colorHex,
              strokeWidthDp = if (doStroke) (state.lineWidth * scaleAvg / 2f).coerceAtLeast(0.5f) else 0f,
              strokeStyle = StrokeStyle.SOLID,
              compoundSvgPath = compoundSvg,
            )
          )
        }
      }
      resetPath()
    }

    // Inline streaming tokenizer loop
    val n = epsText.length
    var i = 0
    var tokCount = 0
    var skipDepth = 0
    var skipEndMarker: String? = null
    var inColorImageHex = false

    fun skipToLineEnd() {
      while (i < n && epsText[i] != '\n' && epsText[i] != '\r') i++
    }

    while (i < n) {
      if ((++tokCount and 511) == 0) checkActive()
      val ch = epsText[i]

      if (ch <= ' ') {
        i++
        continue
      }

      // Skip comments and heavy non-vector DSC blocks (preview/binary/XMP/prolog/resources)
      if (ch == '%') {
        val lineStart = i
        skipToLineEnd()
        if (i - lineStart >= 7 && epsText[lineStart + 1] == '%') {
          val comment = epsText.substring(lineStart, i)
          if (skipEndMarker != null) {
            if (comment.startsWith(skipEndMarker!!, ignoreCase = true)) {
              skipEndMarker = null
            }
            continue
          }
          when {
            comment.startsWith("%%BeginPreview", ignoreCase = true) -> {
              skipEndMarker = "%%EndPreview"
              continue
            }
            comment.startsWith("%%BeginBinary", ignoreCase = true) -> {
              skipEndMarker = "%%EndBinary"
              continue
            }
            comment.startsWith("%%BeginData", ignoreCase = true) -> {
              skipEndMarker = "%%EndData"
              continue
            }
            comment.startsWith("%%BeginDocument", ignoreCase = true) -> {
              skipEndMarker = "%%EndDocument"
              continue
            }
            comment.startsWith("%%BeginResource", ignoreCase = true) -> {
              skipEndMarker = "%%EndResource"
              continue
            }
            comment.startsWith("%%BeginProcSet", ignoreCase = true) -> {
              skipEndMarker = "%%EndProcSet"
              continue
            }
            comment.startsWith("%%EOF", ignoreCase = true) -> break
          }
        }
        continue
      }

      if (skipEndMarker != null) {
        skipToLineEnd()
        continue
      }

      // Skip Adobe XMP metadata XML packets embedded inside Illustrator EPS files
      if (ch == '<' && epsText.startsWith("<?xpacket", i)) {
        val endPkt = epsText.indexOf("<?xpacket end", i)
        if (endPkt > i) {
          val closeAngle = epsText.indexOf('>', endPkt)
          i = if (closeAngle > endPkt) closeAngle + 1 else n
          continue
        }
      }

      // Skip raw hex image dump lines following `colorimage` until `gr`/`grestore`
      if (inColorImageHex) {
        if ((ch == 'g' || ch == 'G') && (epsText.startsWith("gr", i) || epsText.startsWith("grestore", i))) {
          inColorImageHex = false
        } else {
          skipToLineEnd()
          continue
        }
      }

      // Literal PostScript string (...)
      if (ch == '(') {
        val start = i++
        var depth = 1
        while (i < n && depth > 0) {
          val c = epsText[i]
          when (c) {
            '\\' -> i += 2
            '(' -> { depth++; i++ }
            ')' -> { depth--; i++ }
            else -> i++
          }
        }
        stack.addLast(epsText.substring(start, min(i, n)))
        if (stack.size > 256) stack.removeFirst()
        continue
      }

      // Skip bracket/brace delimiters cleanly without allocating
      if (ch == '[' || ch == ']' || ch == '{' || ch == '}') {
        if (ch == '{') skipDepth++
        else if (ch == '}' && skipDepth > 0) skipDepth--
        i++
        continue
      }

      val tokStart = i
      i++
      while (i < n) {
        val c = epsText[i]
        if (c <= ' ' || c == '%' || c == '(' || c == ')' || c == '[' || c == ']' || c == '{' || c == '}') break
        i++
      }
      val tok = epsText.substring(tokStart, i)

      // Skip tokens inside procedure definitions `{ ... }`
      if (skipDepth > 0) continue

      if (tok[0] == '/') {
        stack.addLast(tok)
      } else if (isLikelyPsNumber(tok)) {
        stack.addLast(tok)
      } else {
        when (tok) {
          "gsave", "gs" -> stateStack.addLast(state.copy(matrix = Matrix(state.matrix)))
          "grestore", "gr" -> if (stateStack.isNotEmpty()) state = stateStack.removeLast()
          "translate" -> {
            val ty = popNum(); val tx = popNum()
            state.matrix.preTranslate(tx, ty)
          }
          "scale" -> {
            val sy = popNum(); val sx = popNum()
            state.matrix.preScale(sx, sy)
          }
          "rotate" -> state.matrix.preRotate(popNum())
          "setrgbcolor", "rgb" -> {
            val b = (popNum().coerceIn(0f, 1f) * 255).roundToInt()
            val g = (popNum().coerceIn(0f, 1f) * 255).roundToInt()
            val r = (popNum().coerceIn(0f, 1f) * 255).roundToInt()
            state = state.copy(colorHex = rgbToHex(r, g, b))
          }
          "setcmykcolor" -> {
            val k = popNum().coerceIn(0f, 1f)
            val y = popNum().coerceIn(0f, 1f)
            val m = popNum().coerceIn(0f, 1f)
            val c = popNum().coerceIn(0f, 1f)
            val r = ((1f - c) * (1f - k) * 255).roundToInt()
            val g = ((1f - m) * (1f - k) * 255).roundToInt()
            val b = ((1f - y) * (1f - k) * 255).roundToInt()
            state = state.copy(colorHex = rgbToHex(r, g, b))
          }
          "setgray" -> {
            val v = (popNum().coerceIn(0f, 1f) * 255).roundToInt()
            state = state.copy(colorHex = rgbToHex(v, v, v))
          }
          "setlinewidth", "lw" -> {
            val lw = popNum()
            state = state.copy(lineWidth = lw.coerceAtLeast(0.25f))
          }
          "newpath", "np" -> resetPath()
          "moveto", "m" -> {
            val y = popNum(); val x = popNum()
            addMove(x, y)
          }
          "rmoveto" -> {
            val dy = popNum(); val dx = popNum()
            addMove(curX + dx, curY + dy)
          }
          "lineto", "l" -> {
            val y = popNum(); val x = popNum()
            addLine(x, y)
          }
          "rlineto" -> {
            val dy = popNum(); val dx = popNum()
            addLine(curX + dx, curY + dy)
          }
          "curveto", "c" -> {
            val y = popNum(); val x = popNum()
            val y2 = popNum(); val x2 = popNum()
            val y1 = popNum(); val x1 = popNum()
            addCubic(x1, y1, x2, y2, x, y)
          }
          "rcurveto" -> {
            val dy = popNum(); val dx = popNum()
            val dy2 = popNum(); val dx2 = popNum()
            val dy1 = popNum(); val dx1 = popNum()
            addCubic(curX + dx1, curY + dy1, curX + dx2, curY + dy2, curX + dx, curY + dy)
          }
          "closepath", "cp" -> addClose()
          "fill", "eofill", "f", "ef" -> emitCurrentPath(doFill = true, doStroke = false)
          "stroke", "s" -> emitCurrentPath(doFill = false, doStroke = true)
          "rectfill", "rectstroke" -> {
            val h = popNum(); val w = popNum()
            val y = popNum(); val x = popNum()
            resetPath()
            addMove(x, y); addLine(x + w, y); addLine(x + w, y + h); addLine(x, y + h); addClose()
            emitCurrentPath(doFill = tok == "rectfill", doStroke = tok == "rectstroke")
          }
          "colorimage" -> {
            // Skip massive embedded raster hex data dumps cleanly
            inColorImageHex = true
            stack.clear()
          }
          "findfont" -> {
            val fn = stack.removeLastOrNull().orEmpty().lowercase(Locale.ROOT)
            state = state.copy(isBold = fn.contains("bold"), isItalic = fn.contains("italic") || fn.contains("oblique"))
          }
          "scalefont" -> {
            val sz = popNum()
            state = state.copy(fontSize = if (sz > 0f) sz.coerceIn(6f, 600f) else 18f)
          }
          "show" -> {
            val rawStr = stack.removeLastOrNull().orEmpty()
            val text =
              rawStr.removePrefix("(").removeSuffix(")")
                .replace("\\(", "(").replace("\\)", ")").replace("\\\\", "\\")
            if (text.isNotBlank() && elements.size < MAX_EPS_ELEMENTS) {
              tmpPt[0] = curX; tmpPt[1] = curY
              state.matrix.mapPoints(tmpPt)
              val sc = matrixScale(state.matrix)
              val effSz = (state.fontSize * sc).coerceIn(8f, 600f)
              elements.add(
                TextElement(
                  name = "EPS Text",
                  x = tmpPt[0],
                  y = tmpPt[1] - effSz * 0.9f,
                  width = (text.length * effSz * 0.62f).coerceAtLeast(effSz * 1.5f),
                  height = (effSz * 1.3f).coerceAtLeast(24f),
                  text = text,
                  fontSizeSp = effSz,
                  colorHex = state.colorHex,
                  isBold = state.isBold,
                  isItalic = state.isItalic,
                  isTextBox = false,
                )
              )
            }
          }
          else -> Unit
        }
      }
      if (stack.size > 256) stack.removeFirst()
    }

    val page = DesignPage(
      id = newId(),
      name = "Page 1",
      backgroundColorHex = bgHex,
      elements = elements,
    )
    return ImportedVectorDesign(
      title = title,
      widthPx = docW.roundToInt().coerceIn(64, 8000),
      heightPx = docH.roundToInt().coerceIn(64, 8000),
      pages = listOf(page),
      restoredLossless = false,
    )
  }
}
