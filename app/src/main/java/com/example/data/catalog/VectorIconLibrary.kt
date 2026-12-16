package com.example.data.catalog

import android.content.Context
import android.util.Xml
import androidx.compose.runtime.Immutable
import com.example.model.VectorIconFillMode
import com.example.model.VectorIconPrimitive
import com.example.model.VectorIconPrimitiveKind
import java.io.InputStream
import org.xmlpull.v1.XmlPullParser

enum class VectorIconCategory(
  val categoryNo: Int,
  val id: String,
  val label: String,
  val assetFileName: String,
  val primaryHex: String,
  val secondaryHex: String,
) {
  TOOLS(1, "tools", "Tools", "01-tools.svg", "#4F46E5", "#6366F1"),
  SHAPES(2, "shapes", "Shapes", "02-shapes.svg", "#0EA5E9", "#14B8A6"),
  ARROWS(3, "arrows", "Arrows", "03-arrows.svg", "#F97316", "#FB7185"),
  FILES(4, "files", "Files", "04-files.svg", "#10B981", "#22C55E"),
  TEXT(5, "text", "Text", "05-text.svg", "#8B5CF6", "#EC4899"),
  COLOR(6, "color", "Color", "06-color.svg", "#E11D48", "#F59E0B"),
  LAYERS(7, "layers", "Layers", "07-layers.svg", "#06B6D4", "#3B82F6"),
  MEDIA(8, "media", "Media", "08-media.svg", "#A855F7", "#EC4899"),
  INTERFACE(9, "interface", "Interface", "09-interface.svg", "#3B82F6", "#6366F1"),
  NATURE(10, "nature", "Nature", "10-nature.svg", "#16A34A", "#10B981");

  companion object {
    fun byId(id: String): VectorIconCategory? =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
  }
}

@Immutable
data class VectorIconEntry(
  val id: String,
  val displayName: String,
  val category: VectorIconCategory,
  val variant: String,
  val primitives: List<VectorIconPrimitive>,
  val tags: List<String>,
  val searchIndex: String = "",
)

object VectorIconLibrary {
  private const val ASSET_DIR = "vector_icons"
  private val WHITESPACE_REGEX = Regex("\\s+")

  @Volatile private var cachedAll: List<VectorIconEntry>? = null
  @Volatile private var cachedByCategory: Map<VectorIconCategory, List<VectorIconEntry>>? = null
  @Volatile private var cachedById: Map<String, VectorIconEntry>? = null

  fun loadAll(context: Context): List<VectorIconEntry> {
    cachedAll?.let { return it }
    synchronized(this) {
      cachedAll?.let { return it }

      val manifestOrder = loadManifestOrder(context)
      val byCategoryMut = linkedMapOf<VectorIconCategory, List<VectorIconEntry>>()
      val flatList = ArrayList<VectorIconEntry>(1000)

      VectorIconCategory.entries.forEach { category ->
        val rawMap = parseSpriteSheet(context, category)
        val orderedIds = manifestOrder[category.id].orEmpty()
        val orderedList = ArrayList<VectorIconEntry>(rawMap.size.coerceAtLeast(100))

        val seen = HashSet<String>()
        orderedIds.forEach { iconId ->
          val primitives = rawMap[iconId]
          if (primitives != null && seen.add(iconId)) {
            orderedList.add(buildEntry(iconId, category, primitives))
          }
        }
        rawMap.forEach { (iconId, primitives) ->
          if (seen.add(iconId)) {
            orderedList.add(buildEntry(iconId, category, primitives))
          }
        }

        byCategoryMut[category] = orderedList
        flatList.addAll(orderedList)
      }

      cachedByCategory = byCategoryMut
      cachedById = flatList.associateBy { it.id }
      cachedAll = flatList
      return flatList
    }
  }

  fun groupedByCategory(context: Context): Map<VectorIconCategory, List<VectorIconEntry>> {
    cachedByCategory?.let { return it }
    loadAll(context)
    return cachedByCategory.orEmpty()
  }

  fun byCategory(context: Context, category: VectorIconCategory): List<VectorIconEntry> =
    groupedByCategory(context)[category].orEmpty()

  fun findById(context: Context, id: String): VectorIconEntry? {
    cachedById?.let { return it[id] }
    loadAll(context)
    return cachedById?.get(id)
  }

  fun search(context: Context, query: String): List<VectorIconEntry> {
    val clean = query.trim().lowercase()
    val all = loadAll(context)
    if (clean.isEmpty()) return all
    val tokens = clean.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
    return all.filter { entry ->
      tokens.all { tok -> entry.searchIndex.contains(tok) }
    }
  }

  private fun buildEntry(
    iconId: String,
    category: VectorIconCategory,
    primitives: List<VectorIconPrimitive>,
  ): VectorIconEntry {
    val variant = detectVariant(iconId)
    val baseWords = iconId.split("-").filter { it.isNotBlank() }
    val displayName =
      baseWords.joinToString(" ") { part ->
        part.replaceFirstChar { ch -> ch.uppercase() }
      }
    val tags = (baseWords + listOf(category.id, category.label.lowercase(), "vector", "icon", variant)).distinct()
    val searchIndex =
      buildString {
        append(iconId)
        append(' ')
        append(displayName.lowercase())
        append(' ')
        append(category.id)
        append(' ')
        append(category.label.lowercase())
        tags.forEach {
          append(' ')
          append(it)
        }
      }
    return VectorIconEntry(
      id = iconId,
      displayName = displayName,
      category = category,
      variant = variant,
      primitives = primitives,
      tags = tags,
      searchIndex = searchIndex,
    )
  }

  private fun detectVariant(iconId: String): String {
    return when {
      iconId.endsWith("-filled") -> "filled"
      iconId.endsWith("-in-circle") -> "circle"
      iconId.endsWith("-in-square") -> "square"
      iconId.endsWith("-add") -> "badge"
      iconId.endsWith("-remove") -> "badge"
      iconId.endsWith("-check") -> "badge"
      iconId.endsWith("-cancel") -> "badge"
      iconId.endsWith("-external") -> "badge"
      iconId.endsWith("-dot") -> "badge"
      else -> "outline"
    }
  }

  private fun loadManifestOrder(context: Context): Map<String, List<String>> {
    val result = linkedMapOf<String, MutableList<String>>()
    try {
      context.assets.open("$ASSET_DIR/manifest.csv").bufferedReader().useLines { lines ->
        lines.forEachIndexed { idx, line ->
          if (idx == 0 || line.isBlank()) return@forEachIndexed
          val cols = line.split(",")
          if (cols.size >= 3) {
            val cat = cols[1].trim().lowercase()
            val iconId = cols[2].trim()
            if (cat.isNotEmpty() && iconId.isNotEmpty()) {
              result.getOrPut(cat) { mutableListOf() }.add(iconId)
            }
          }
        }
      }
    } catch (_: Exception) {
      // Fallback gracefully to SVG order if manifest is unavailable
    }
    return result
  }

  private fun parseSpriteSheet(
    context: Context,
    category: VectorIconCategory,
  ): LinkedHashMap<String, List<VectorIconPrimitive>> {
    return try {
      context.assets.open("$ASSET_DIR/${category.assetFileName}").use { stream ->
        parseSpriteStream(stream)
      }
    } catch (_: Exception) {
      linkedMapOf()
    }
  }

  private data class SvgStyleState(
    val tx: Float = 0f,
    val ty: Float = 0f,
    val scale: Float = 1f,
    val fill: String = "none",
    val fillOpacity: Float = 1f,
    val stroke: String = "currentColor",
    val strokeWidth: Float = 2f,
  )

  internal fun parseSpriteStream(stream: InputStream): LinkedHashMap<String, List<VectorIconPrimitive>> {
    val map = linkedMapOf<String, List<VectorIconPrimitive>>()
    val parser = Xml.newPullParser()
    parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
    parser.setInput(stream, "UTF-8")

    val stack = ArrayDeque<SvgStyleState>()
    var currentIconId: String? = null
    var currentIconDepth = -1
    var currentPrimitives = mutableListOf<VectorIconPrimitive>()

    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
      when (event) {
        XmlPullParser.START_TAG -> {
          val tag = parser.name
          val depth = parser.depth
          val parent = stack.lastOrNull() ?: SvgStyleState()

          if (tag == "svg") {
            val rootFill = parser.getAttributeValue(null, "fill") ?: "none"
            val rootStroke = parser.getAttributeValue(null, "stroke") ?: "currentColor"
            val rootSw = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull() ?: 2f
            val rootFo = parser.getAttributeValue(null, "fill-opacity")?.toFloatOrNull() ?: 1f
            stack.addLast(
              SvgStyleState(
                fill = rootFill,
                fillOpacity = rootFo,
                stroke = rootStroke,
                strokeWidth = rootSw,
              )
            )
          } else if (tag == "g" && currentIconId == null) {
            val idAttr = parser.getAttributeValue(null, "id")?.trim().orEmpty()
            if (idAttr.isNotEmpty()) {
              currentIconId = idAttr
              currentIconDepth = depth
              currentPrimitives = mutableListOf()
              // Ignore the outer sprite-sheet tile placement transform (translate(...) scale(2));
              // inside each icon tile everything is normalized in a 24x24 viewBox.
              stack.addLast(parent)
            } else {
              stack.addLast(mergeState(parser, parent))
            }
          } else {
            val merged = mergeState(parser, parent)
            stack.addLast(merged)

            if (currentIconId != null) {
              when (tag) {
                "path" -> {
                  val d = parser.getAttributeValue(null, "d")?.trim().orEmpty()
                  if (d.isNotEmpty()) {
                    currentPrimitives.add(
                      buildPrimitive(
                        kind = VectorIconPrimitiveKind.PATH,
                        state = merged,
                        d = d,
                      )
                    )
                  }
                }
                "circle" -> {
                  val cx = parser.getAttributeValue(null, "cx")?.toFloatOrNull() ?: 0f
                  val cy = parser.getAttributeValue(null, "cy")?.toFloatOrNull() ?: 0f
                  val r = parser.getAttributeValue(null, "r")?.toFloatOrNull() ?: 0f
                  if (r > 0f) {
                    currentPrimitives.add(
                      buildPrimitive(
                        kind = VectorIconPrimitiveKind.CIRCLE,
                        state = merged,
                        x = cx,
                        y = cy,
                        rx = r,
                      )
                    )
                  }
                }
                "rect" -> {
                  val x = parser.getAttributeValue(null, "x")?.toFloatOrNull() ?: 0f
                  val y = parser.getAttributeValue(null, "y")?.toFloatOrNull() ?: 0f
                  val w = parser.getAttributeValue(null, "width")?.toFloatOrNull() ?: 0f
                  val h = parser.getAttributeValue(null, "height")?.toFloatOrNull() ?: 0f
                  val rx = parser.getAttributeValue(null, "rx")?.toFloatOrNull() ?: 0f
                  if (w > 0f && h > 0f) {
                    currentPrimitives.add(
                      buildPrimitive(
                        kind = VectorIconPrimitiveKind.RECT,
                        state = merged,
                        x = x,
                        y = y,
                        w = w,
                        h = h,
                        rx = rx,
                      )
                    )
                  }
                }
              }
            }
          }
        }
        XmlPullParser.END_TAG -> {
          val tag = parser.name
          val depth = parser.depth
          if (tag == "g" && currentIconId != null && depth == currentIconDepth) {
            if (currentPrimitives.isNotEmpty()) {
              map[currentIconId!!] = currentPrimitives.toList()
            }
            currentIconId = null
            currentIconDepth = -1
          }
          if (stack.isNotEmpty()) {
            stack.removeLast()
          }
        }
      }
      event = parser.next()
    }
    return map
  }

  private fun parseTransform(raw: String?): Triple<Float, Float, Float> {
    if (raw.isNullOrBlank()) return Triple(0f, 0f, 1f)
    var tx = 0f
    var ty = 0f
    var sc = 1f
    val trMatch = TRANSLATE_REGEX.find(raw)
    if (trMatch != null) {
      tx = trMatch.groupValues[1].toFloatOrNull() ?: 0f
      ty = trMatch.groupValues[2].toFloatOrNull() ?: 0f
    }
    val scMatch = SCALE_REGEX.find(raw)
    if (scMatch != null) {
      sc = scMatch.groupValues[1].toFloatOrNull() ?: 1f
    }
    return Triple(tx, ty, sc)
  }

  private fun mergeState(
    parser: XmlPullParser,
    parent: SvgStyleState,
  ): SvgStyleState {
    val (localTx, localTy, localScale) = parseTransform(parser.getAttributeValue(null, "transform"))
    val fill = parser.getAttributeValue(null, "fill") ?: parent.fill
    val fillOpacity = parser.getAttributeValue(null, "fill-opacity")?.toFloatOrNull() ?: parent.fillOpacity
    val stroke = parser.getAttributeValue(null, "stroke") ?: parent.stroke
    val strokeWidth = parser.getAttributeValue(null, "stroke-width")?.toFloatOrNull() ?: parent.strokeWidth
    return SvgStyleState(
      tx = parent.tx + localTx * parent.scale,
      ty = parent.ty + localTy * parent.scale,
      scale = parent.scale * localScale,
      fill = fill,
      fillOpacity = fillOpacity,
      stroke = stroke,
      strokeWidth = strokeWidth,
    )
  }

  private fun buildPrimitive(
    kind: VectorIconPrimitiveKind,
    state: SvgStyleState,
    d: String = "",
    x: Float = 0f,
    y: Float = 0f,
    w: Float = 0f,
    h: Float = 0f,
    rx: Float = 0f,
  ): VectorIconPrimitive {
    val cleanFill = state.fill.trim().lowercase()
    val fillMode =
      when {
        cleanFill == "none" || cleanFill.isEmpty() -> VectorIconFillMode.NONE
        cleanFill == "#fff" || cleanFill == "#ffffff" || cleanFill == "white" -> VectorIconFillMode.KNOCKOUT_WHITE
        state.fillOpacity < 0.99f -> VectorIconFillMode.TINT_TRANSLUCENT
        else -> VectorIconFillMode.TINT_SOLID
      }
    val hasStroke = !state.stroke.equals("none", ignoreCase = true)
    return VectorIconPrimitive(
      kind = kind,
      d = d,
      x = x,
      y = y,
      w = w,
      h = h,
      rx = rx,
      tx = state.tx,
      ty = state.ty,
      scale = state.scale,
      fillMode = fillMode,
      fillAlpha = state.fillOpacity.coerceIn(0.05f, 1f),
      hasStroke = hasStroke,
      strokeWidth = state.strokeWidth.coerceAtLeast(0.5f),
    )
  }

  private val TRANSLATE_REGEX = Regex("""translate\(\s*([-+0-9.eE]+)[\s,]+([-+0-9.eE]+)\s*\)""")
  private val SCALE_REGEX = Regex("""scale\(\s*([-+0-9.eE]+)(?:[\s,]+[-+0-9.eE]+)?\s*\)""")
}
