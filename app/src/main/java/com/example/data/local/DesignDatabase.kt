package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.BrushKind
import com.example.model.CanvasElement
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
import com.example.model.WidthProfilePoint
import com.example.model.newId
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "designs")
data class DesignEntity(
  @PrimaryKey val id: String,
  val title: String,
  val presetName: String,
  val widthPx: Int,
  val heightPx: Int,
  val activePageId: String,
  val pagesJson: String,
  val elementCount: Int,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
)

@Dao
interface DesignDao {
  @Query("SELECT * FROM designs ORDER BY updatedAtMillis DESC")
  fun observeAll(): Flow<List<DesignEntity>>

  @Query("SELECT * FROM designs WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): DesignEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: DesignEntity)

  @Query("DELETE FROM designs WHERE id = :id")
  suspend fun deleteById(id: String)
}

@Database(entities = [DesignEntity::class], version = 1, exportSchema = false)
abstract class VectorPhicsDatabase : RoomDatabase() {
  abstract fun designDao(): DesignDao

  companion object {
    @Volatile private var instance: VectorPhicsDatabase? = null

    fun getInstance(context: Context): VectorPhicsDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                VectorPhicsDatabase::class.java,
                "vector_phics_studio.db",
              )
              .build()
              .also { instance = it }
        }
    }
  }
}

data class DecodedPayload(
  val pages: List<DesignPage>,
  val isStarred: Boolean = false,
  val isAvailableOffline: Boolean = true,
  val folderName: String = "Your projects",
  val accessLevel: String = "Only you can access",
  val collaborators: List<String> = emptyList(),
  val exportCount: Int = 0,
)

object DesignJsonCodec {
  private val blendModeByName = ElementBlendMode.entries.associateBy { it.name }
  private val animationByName = ElementAnimation.entries.associateBy { it.name }
  private val textAlignByName = CanvasTextAlign.entries.associateBy { it.name }
  private val effectByName = ElementEffect.entries.associateBy { it.name }
  private val shapeKindByName = ShapeKind.entries.associateBy { it.name }
  private val strokeStyleByName = StrokeStyle.entries.associateBy { it.name }
  private val brushKindByName = BrushKind.entries.associateBy { it.name }
  private val iconPrimKindByName = VectorIconPrimitiveKind.entries.associateBy { it.name }
  private val iconFillModeByName = VectorIconFillMode.entries.associateBy { it.name }

  fun encodeDocumentPayload(doc: DesignDocument): String {
    val root = JSONObject()
    root.put("pages", buildPagesArray(doc.pages))
    root.put(
      "meta",
      JSONObject().apply {
        put("isStarred", doc.isStarred)
        put("isAvailableOffline", doc.isAvailableOffline)
        put("folderName", doc.folderName)
        put("accessLevel", doc.accessLevel)
        put("exportCount", doc.exportCount)
        put("collaborators", JSONArray(doc.collaborators))
      },
    )
    return root.toString()
  }

  fun encodePages(pages: List<DesignPage>): String = buildPagesArray(pages).toString()

  private fun buildPagesArray(pages: List<DesignPage>): JSONArray {
    val array = JSONArray()
    pages.forEach { page ->
      val pageObj =
        JSONObject().apply {
          put("id", page.id)
          put("name", page.name)
          put("backgroundColorHex", page.backgroundColorHex)
          val elArray = JSONArray()
          page.elements.forEach { el -> elArray.put(encodeElement(el)) }
          put("elements", elArray)
        }
      array.put(pageObj)
    }
    return array
  }

  fun decodeDocumentPayload(json: String): DecodedPayload {
    return try {
      val trimmed = json.trim()
      if (trimmed.startsWith("{")) {
        val obj = JSONObject(trimmed)
        val pages = parsePagesArray(obj.optJSONArray("pages") ?: JSONArray())
        val meta = obj.optJSONObject("meta")
        val collabArr = meta?.optJSONArray("collaborators") ?: JSONArray()
        val collabs = (0 until collabArr.length()).mapNotNull { i -> collabArr.optString(i).takeIf { it.isNotBlank() } }
        DecodedPayload(
          pages = pages,
          isStarred = meta?.optBoolean("isStarred", false) ?: false,
          isAvailableOffline = meta?.optBoolean("isAvailableOffline", true) ?: true,
          folderName = meta?.optString("folderName", "Your projects")?.ifBlank { "Your projects" } ?: "Your projects",
          accessLevel = meta?.optString("accessLevel", "Only you can access")?.ifBlank { "Only you can access" }
            ?: "Only you can access",
          collaborators = collabs,
          exportCount = meta?.optInt("exportCount", 0) ?: 0,
        )
      } else {
        DecodedPayload(pages = parsePagesArray(JSONArray(trimmed)))
      }
    } catch (_: Exception) {
      DecodedPayload(pages = listOf(DesignPage()))
    }
  }

  fun decodePages(json: String): List<DesignPage> = decodeDocumentPayload(json).pages

  private fun parsePagesArray(array: JSONArray): List<DesignPage> {
    val pages =
      (0 until array.length()).map { idx ->
        val obj = array.getJSONObject(idx)
        val elArray = obj.optJSONArray("elements") ?: JSONArray()
        val elements =
          (0 until elArray.length()).mapNotNull { eIdx ->
            decodeElement(elArray.getJSONObject(eIdx))
          }
        DesignPage(
          id = obj.optString("id").ifBlank { newId() },
          name = obj.optString("name", "Page 1"),
          backgroundColorHex = obj.optString("backgroundColorHex", "#FFFFFF"),
          elements = elements,
        )
      }
    return pages.ifEmpty { listOf(DesignPage()) }
  }

  private fun encodeElement(element: CanvasElement): JSONObject =
    JSONObject().apply {
      put("id", element.id)
      put("name", element.name)
      put("x", element.x.toDouble())
      put("y", element.y.toDouble())
      put("width", element.width.toDouble())
      put("height", element.height.toDouble())
      put("rotationDeg", element.rotationDeg.toDouble())
      put("opacity", element.opacity.toDouble())
      if (element.blendMode != ElementBlendMode.NORMAL) put("blendMode", element.blendMode.name)
      put("isLocked", element.isLocked)
      put("isVisible", element.isVisible)
      if (!element.groupId.isNullOrBlank()) put("groupId", element.groupId)
      if (element.comment.isNotBlank()) put("comment", element.comment)
      if (element.linkUrl.isNotBlank()) put("linkUrl", element.linkUrl)
      if (element.altText.isNotBlank()) put("altText", element.altText)
      if (element.animationKind != ElementAnimation.NONE) put("animationKind", element.animationKind.name)
      if (element.animationDurationMs != 600) put("animationDurationMs", element.animationDurationMs)
      if (element.flipX) put("flipX", true)
      if (element.flipY) put("flipY", true)

      when (element) {
        is TextElement -> {
          put("type", "text")
          put("text", element.text)
          put("fontFamilyKey", element.fontFamilyKey)
          put("fontSizeSp", element.fontSizeSp.toDouble())
          put("colorHex", element.colorHex)
          if (!element.gradientHexEnd.isNullOrBlank()) put("gradientHexEnd", element.gradientHexEnd)
          if (element.gradientStopsHex.size >= 2) {
            put("gradientStopsHex", JSONArray(element.gradientStopsHex))
          }
          if (element.gradientStops.isNotEmpty()) {
            put("gradientStops", encodeGradientStops(element.gradientStops))
          }
          if (element.gradientVector.size >= 4) {
            put("gradientVector", encodeFloatList(element.gradientVector))
          }
          if (element.gradientType != "linear") put("gradientType", element.gradientType)
          if (element.gradientPoints.isNotEmpty()) {
            put("gradientPoints", encodeGradientPoints(element.gradientPoints))
          }
          if (element.gradientAngleDeg != 0f) put("gradientAngleDeg", element.gradientAngleDeg.toDouble())
          if (element.isRadialGradient) put("isRadialGradient", true)
          put("isBold", element.isBold)
          put("isItalic", element.isItalic)
          put("isUnderline", element.isUnderline)
          put("isStrikethrough", element.isStrikethrough)
          put("isUppercase", element.isUppercase)
          put("isBulletList", element.isBulletList)
          put("isNumberedList", element.isNumberedList)
          put("textAlign", element.textAlign.name)
          put("lineHeightMultiplier", element.lineHeightMultiplier.toDouble())
          put("letterSpacingEm", element.letterSpacingEm.toDouble())
          put("effect", element.effect.name)
          if (element.fontSizeSpans.isNotEmpty()) {
            val spansArr = JSONArray()
            element.fontSizeSpans.forEach { sp ->
              spansArr.put(
                JSONObject().apply {
                  put("s", sp.start)
                  put("e", sp.end)
                  put("sz", sp.fontSizeSp.toDouble())
                }
              )
            }
            put("fontSizeSpans", spansArr)
          }
          if (!element.backgroundColorHex.isNullOrBlank()) {
            put("backgroundColorHex", element.backgroundColorHex)
          }
          if (element.backgroundCornerRadiusDp != 14f) {
            put("backgroundCornerRadiusDp", element.backgroundCornerRadiusDp.toDouble())
          }
          if (!element.strokeColorHex.isNullOrBlank()) {
            put("strokeColorHex", element.strokeColorHex)
          }
          if (element.strokeWidthDp > 0f) {
            put("strokeWidthDp", element.strokeWidthDp.toDouble())
          }
          if (element.bulletGlyph != "•") put("bulletGlyph", element.bulletGlyph)
          if (element.verticalAnchor != com.example.model.TextVerticalAnchor.TOP) {
            put("verticalAnchor", element.verticalAnchor.name)
          }
          if (element.textPosition != com.example.model.TextPositionMode.NORMAL) {
            put("textPosition", element.textPosition.name)
          }
          if (element.curveDegrees != 0f) {
            put("curveDegrees", element.curveDegrees.toDouble())
          }
          if (element.isTextBox) {
            put("isTextBox", true)
          }
          if (element.isVertical) {
            put("isVertical", true)
          }
          if (kotlin.math.abs(element.stretchX - 1f) > 0.001f) {
            put("stretchX", element.stretchX.toDouble())
          }
          if (kotlin.math.abs(element.stretchY - 1f) > 0.001f) {
            put("stretchY", element.stretchY.toDouble())
          }
          if (!element.pathSvgD.isNullOrBlank()) {
            put("pathSvgD", element.pathSvgD)
            put("pathStartOffsetFraction", element.pathStartOffsetFraction.toDouble())
            put("isPathClosed", element.isPathClosed)
          }
          if (element.charTransforms.isNotEmpty()) {
            val ctObj = JSONObject()
            element.charTransforms.forEach { (idx, tr) ->
              if (!tr.isIdentity) {
                ctObj.put(
                  idx.toString(),
                  JSONObject().apply {
                    put("sx", tr.scaleX.toDouble())
                    put("sy", tr.scaleY.toDouble())
                    put("ox", tr.offsetXEm.toDouble())
                    put("oy", tr.offsetYEm.toDouble())
                    put("r", tr.rotationDeg.toDouble())
                  }
                )
              }
            }
            if (ctObj.length() > 0) put("charTransforms", ctObj)
          }
        }
        is ShapeElement -> {
          put("type", "shape")
          put("shapeKind", element.shapeKind.name)
          put("fillColorHex", element.fillColorHex)
          if (!element.gradientHexEnd.isNullOrBlank()) put("gradientHexEnd", element.gradientHexEnd)
          if (element.gradientStopsHex.size >= 2) {
            put("gradientStopsHex", JSONArray(element.gradientStopsHex))
          }
          if (element.gradientStops.isNotEmpty()) {
            put("gradientStops", encodeGradientStops(element.gradientStops))
          }
          if (element.gradientVector.size >= 4) {
            put("gradientVector", encodeFloatList(element.gradientVector))
          }
          if (element.gradientType != "linear") put("gradientType", element.gradientType)
          if (element.gradientPoints.isNotEmpty()) {
            put("gradientPoints", encodeGradientPoints(element.gradientPoints))
          }
          put("gradientAngleDeg", element.gradientAngleDeg.toDouble())
          if (element.isRadialGradient) put("isRadialGradient", true)
          put("strokeColorHex", element.strokeColorHex)
          put("strokeWidthDp", element.strokeWidthDp.toDouble())
          put("strokeStyle", element.strokeStyle.name)
          put("cornerRadiusDp", element.cornerRadiusDp.toDouble())
          put("sides", element.sides)
          put("effect", element.effect.name)
          put("effectDirectionDeg", element.effectDirectionDeg.toDouble())
          put("effectOffset", element.effectOffset.toDouble())
          put("effectBlur", element.effectBlur.toDouble())
          put("effectTransparency", element.effectTransparency.toDouble())
          put("effectIntensity", element.effectIntensity.toDouble())
          put("effectColorHex", element.effectColorHex)
          put("effectSecondaryColorHex", element.effectSecondaryColorHex)
          if (element.labelText.isNotEmpty()) put("labelText", element.labelText)
          put("labelColorHex", element.labelColorHex)
          put("labelFontSizeSp", element.labelFontSizeSp.toDouble())
          put("labelFontFamilyKey", element.labelFontFamilyKey)
          put("labelIsBold", element.labelIsBold)
          put("labelIsItalic", element.labelIsItalic)
          put("labelIsUnderline", element.labelIsUnderline)
          put("labelIsStrikethrough", element.labelIsStrikethrough)
          put("isFrame", element.isFrame)
          if (!element.frameImagePath.isNullOrBlank()) put("frameImagePath", element.frameImagePath)
          if (!element.frameOriginalImagePath.isNullOrBlank()) {
            put("frameOriginalImagePath", element.frameOriginalImagePath)
          }
          if (!element.frameUnenhancedImagePath.isNullOrBlank()) {
            put("frameUnenhancedImagePath", element.frameUnenhancedImagePath)
          }
          if (!element.framePreAiEditImagePath.isNullOrBlank()) {
            put("framePreAiEditImagePath", element.framePreAiEditImagePath)
          }
          if (element.frameEnhancedScale > 1) {
            put("frameEnhancedScale", element.frameEnhancedScale)
          }
        }
        is ImageElement -> {
          put("type", "image")
          put("localFilePath", element.localFilePath)
          if (!element.originalFilePath.isNullOrBlank()) {
            put("originalFilePath", element.originalFilePath)
          }
          if (!element.unenhancedFilePath.isNullOrBlank()) {
            put("unenhancedFilePath", element.unenhancedFilePath)
          }
          if (!element.preAiEditFilePath.isNullOrBlank()) {
            put("preAiEditFilePath", element.preAiEditFilePath)
          }
          if (element.enhancedScale > 1) {
            put("enhancedScale", element.enhancedScale)
          }
          put("cornerRadiusDp", element.cornerRadiusDp.toDouble())
          put("borderColorHex", element.borderColorHex)
          put("borderWidthDp", element.borderWidthDp.toDouble())
        }
        is DrawStrokeElement -> {
          put("type", "draw")
          put("brushKind", element.brushKind.name)
          put("colorHex", element.colorHex)
          put("strokeWidthPx", element.strokeWidthPx.toDouble())
          put("nibAngleDeg", element.nibAngleDeg.toDouble())
          put("nibRoundnessPct", element.nibRoundnessPct.toDouble())
          val pts = JSONArray()
          element.points.forEach { p ->
            pts.put(
              JSONObject().apply {
                put("x", p.xFraction.toDouble())
                put("y", p.yFraction.toDouble())
              }
            )
          }
          put("points", pts)
        }
        is TableElement -> {
          put("type", "table")
          put("rows", element.rows)
          put("columns", element.columns)
          put("fillColorHex", element.fillColorHex)
          put("borderColorHex", element.borderColorHex)
          put("borderWidthDp", element.borderWidthDp.toDouble())
          put("textColorHex", element.textColorHex)
          val cellsArr = JSONArray()
          element.cells.forEach { cellsArr.put(it) }
          put("cells", cellsArr)
        }
        is VectorPathElement -> {
          put("type", "vector_path")
          put("isClosed", element.isClosed)
          if (!element.fillColorHex.isNullOrBlank()) put("fillColorHex", element.fillColorHex)
          if (!element.gradientHexEnd.isNullOrBlank()) put("gradientHexEnd", element.gradientHexEnd)
          if (element.gradientStopsHex.size >= 2) {
            put("gradientStopsHex", JSONArray(element.gradientStopsHex))
          }
          if (element.gradientStops.isNotEmpty()) {
            put("gradientStops", encodeGradientStops(element.gradientStops))
          }
          if (element.gradientVector.size >= 4) {
            put("gradientVector", encodeFloatList(element.gradientVector))
          }
          if (element.gradientType != "linear") put("gradientType", element.gradientType)
          if (element.gradientPoints.isNotEmpty()) {
            put("gradientPoints", encodeGradientPoints(element.gradientPoints))
          }
          put("gradientAngleDeg", element.gradientAngleDeg.toDouble())
          if (element.isRadialGradient) put("isRadialGradient", true)
          put("strokeColorHex", element.strokeColorHex)
          put("strokeWidthDp", element.strokeWidthDp.toDouble())
          put("strokeStyle", element.strokeStyle.name)
          put("effect", element.effect.name)
          if (!element.compoundSvgPath.isNullOrBlank()) {
            put("compoundSvgPath", element.compoundSvgPath)
          }
          if (element.widthProfile.isNotEmpty()) {
            val wpArr = JSONArray()
            element.widthProfile.forEach { wp ->
              wpArr.put(
                JSONObject().apply {
                  put("t", wp.t.toDouble())
                  put("w", wp.widthScale.toDouble())
                }
              )
            }
            put("widthProfile", wpArr)
          }
          val nodesArr = JSONArray()
          element.nodes.forEach { node ->
            nodesArr.put(
              JSONObject().apply {
                put("x", node.xFraction.toDouble())
                put("y", node.yFraction.toDouble())
                put("inDx", node.handleInDx.toDouble())
                put("inDy", node.handleInDy.toDouble())
                put("outDx", node.handleOutDx.toDouble())
                put("outDy", node.handleOutDy.toDouble())
                put("smooth", node.isSmooth)
              }
            )
          }
          put("nodes", nodesArr)
        }
        is VectorIconElement -> {
          put("type", "vector_icon")
          put("iconId", element.iconId)
          put("categoryId", element.categoryId)
          put("fillColorHex", element.fillColorHex)
          if (!element.gradientHexEnd.isNullOrBlank()) put("gradientHexEnd", element.gradientHexEnd)
          if (element.gradientStopsHex.size >= 2) {
            put("gradientStopsHex", JSONArray(element.gradientStopsHex))
          }
          if (element.gradientStops.isNotEmpty()) {
            put("gradientStops", encodeGradientStops(element.gradientStops))
          }
          if (element.gradientVector.size >= 4) {
            put("gradientVector", encodeFloatList(element.gradientVector))
          }
          if (element.gradientType != "linear") put("gradientType", element.gradientType)
          if (element.gradientPoints.isNotEmpty()) {
            put("gradientPoints", encodeGradientPoints(element.gradientPoints))
          }
          put("gradientAngleDeg", element.gradientAngleDeg.toDouble())
          if (element.isRadialGradient) put("isRadialGradient", true)
          put("strokeWidthScale", element.strokeWidthScale.toDouble())
          put("effect", element.effect.name)
          val primArr = JSONArray()
          element.primitives.forEach { p ->
            primArr.put(
              JSONObject().apply {
                put("kind", p.kind.name)
                if (p.d.isNotEmpty()) put("d", p.d)
                if (p.x != 0f) put("x", p.x.toDouble())
                if (p.y != 0f) put("y", p.y.toDouble())
                if (p.w != 0f) put("w", p.w.toDouble())
                if (p.h != 0f) put("h", p.h.toDouble())
                if (p.rx != 0f) put("rx", p.rx.toDouble())
                if (p.tx != 0f) put("tx", p.tx.toDouble())
                if (p.ty != 0f) put("ty", p.ty.toDouble())
                if (p.scale != 1f) put("scale", p.scale.toDouble())
                put("fillMode", p.fillMode.name)
                if (p.fillAlpha != 1f) put("fillAlpha", p.fillAlpha.toDouble())
                put("hasStroke", p.hasStroke)
                put("strokeWidth", p.strokeWidth.toDouble())
              }
            )
          }
          put("primitives", primArr)
        }
      }
    }

  private fun decodeElement(obj: JSONObject): CanvasElement? {
    val type = obj.optString("type")
    val id = obj.optString("id").ifBlank { newId() }
    val name = obj.optString("name", "Element")
    val x = obj.optDouble("x", 0.0).toFloat()
    val y = obj.optDouble("y", 0.0).toFloat()
    val width = obj.optDouble("width", 200.0).toFloat().coerceAtLeast(24f)
    val height = obj.optDouble("height", 120.0).toFloat().coerceAtLeast(24f)
    val rotationDeg = obj.optDouble("rotationDeg", 0.0).toFloat()
    val opacity = obj.optDouble("opacity", 1.0).toFloat().coerceIn(0.05f, 1f)
    val blendMode = blendModeByName[obj.optString("blendMode", ElementBlendMode.NORMAL.name)] ?: ElementBlendMode.NORMAL
    val isLocked = obj.optBoolean("isLocked", false)
    val isVisible = obj.optBoolean("isVisible", true)
    val groupId = obj.optString("groupId").takeIf { it.isNotBlank() }
    val comment = obj.optString("comment", "")
    val linkUrl = obj.optString("linkUrl", "")
    val altText = obj.optString("altText", "")
    val animationKind = animationByName[obj.optString("animationKind", ElementAnimation.NONE.name)] ?: ElementAnimation.NONE
    val animationDurationMs = obj.optInt("animationDurationMs", 600).coerceIn(200, 3000)
    val flipX = obj.optBoolean("flipX", false)
    val flipY = obj.optBoolean("flipY", false)

    return when (type) {
      "text" -> {
        val align = textAlignByName[obj.optString("textAlign", CanvasTextAlign.LEFT.name)] ?: CanvasTextAlign.LEFT
        val effect = effectByName[obj.optString("effect", ElementEffect.NONE.name)] ?: ElementEffect.NONE
        TextElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          text = obj.optString("text", "Text"),
          fontFamilyKey = obj.optString("fontFamilyKey", "space_grotesk"),
          fontSizeSp = obj.optDouble("fontSizeSp", 48.0).toFloat(),
          colorHex = obj.optString("colorHex", "#0F172A"),
          gradientHexEnd = obj.optString("gradientHexEnd").takeIf { it.isNotBlank() },
          gradientStopsHex = parseStringList(obj.optJSONArray("gradientStopsHex")),
          gradientStops = parseGradientStops(obj.optJSONArray("gradientStops")),
          gradientVector = parseFloatList(obj.optJSONArray("gradientVector")),
          gradientType = obj.optString("gradientType", "linear").ifBlank { "linear" },
          gradientPoints = parseGradientPoints(obj.optJSONArray("gradientPoints")),
          gradientAngleDeg = obj.optDouble("gradientAngleDeg", 0.0).toFloat(),
          isRadialGradient = obj.optBoolean("isRadialGradient", false),
          isBold = obj.optBoolean("isBold", false),
          isItalic = obj.optBoolean("isItalic", false),
          isUnderline = obj.optBoolean("isUnderline", false),
          isStrikethrough = obj.optBoolean("isStrikethrough", false),
          isUppercase = obj.optBoolean("isUppercase", false),
          isBulletList = obj.optBoolean("isBulletList", false),
          isNumberedList = obj.optBoolean("isNumberedList", false),
          textAlign = align,
          lineHeightMultiplier = obj.optDouble("lineHeightMultiplier", 1.2).toFloat(),
          letterSpacingEm = obj.optDouble("letterSpacingEm", 0.0).toFloat(),
          fontSizeSpans =
            buildList {
              val arr = obj.optJSONArray("fontSizeSpans") ?: return@buildList
              for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val s = item.optInt("s", 0)
                val e = item.optInt("e", 0)
                val sz = item.optDouble("sz", 0.0).toFloat()
                if (e > s && sz >= 6f) {
                  add(com.example.model.TextSizeSpan(s, e, sz))
                }
              }
            },
          effect = effect,
          backgroundColorHex = obj.optString("backgroundColorHex").takeIf { it.isNotBlank() },
          backgroundCornerRadiusDp = obj.optDouble("backgroundCornerRadiusDp", 14.0).toFloat(),
          strokeColorHex = obj.optString("strokeColorHex").takeIf { it.isNotBlank() },
          strokeWidthDp = obj.optDouble("strokeWidthDp", 0.0).toFloat(),
          bulletGlyph = obj.optString("bulletGlyph", "•").ifBlank { "•" },
          verticalAnchor =
            com.example.model.TextVerticalAnchor.entries.firstOrNull {
              it.name == obj.optString("verticalAnchor", com.example.model.TextVerticalAnchor.TOP.name)
            } ?: com.example.model.TextVerticalAnchor.TOP,
          textPosition =
            com.example.model.TextPositionMode.entries.firstOrNull {
              it.name == obj.optString("textPosition", com.example.model.TextPositionMode.NORMAL.name)
            } ?: com.example.model.TextPositionMode.NORMAL,
          curveDegrees = obj.optDouble("curveDegrees", 0.0).toFloat(),
          isTextBox = obj.optBoolean("isTextBox", false),
          isVertical = obj.optBoolean("isVertical", false),
          stretchX = obj.optDouble("stretchX", 1.0).toFloat().coerceIn(0.15f, 8f),
          stretchY = obj.optDouble("stretchY", 1.0).toFloat().coerceIn(0.15f, 8f),
          pathSvgD = obj.optString("pathSvgD").takeIf { it.isNotBlank() },
          pathStartOffsetFraction = obj.optDouble("pathStartOffsetFraction", 0.0).toFloat(),
          isPathClosed = obj.optBoolean("isPathClosed", false),
          charTransforms =
            buildMap {
              val ctObj = obj.optJSONObject("charTransforms") ?: return@buildMap
              val keys = ctObj.keys()
              while (keys.hasNext()) {
                val k = keys.next()
                val idx = k.toIntOrNull() ?: continue
                val tObj = ctObj.optJSONObject(k) ?: continue
                put(
                  idx,
                  com.example.model.CharTransform(
                    scaleX = tObj.optDouble("sx", 1.0).toFloat().coerceIn(0.25f, 4f),
                    scaleY = tObj.optDouble("sy", 1.0).toFloat().coerceIn(0.25f, 4f),
                    offsetXEm = tObj.optDouble("ox", 0.0).toFloat().coerceIn(-5f, 5f),
                    offsetYEm = tObj.optDouble("oy", 0.0).toFloat().coerceIn(-5f, 5f),
                    rotationDeg = tObj.optDouble("r", 0.0).toFloat().coerceIn(-180f, 180f),
                  ),
                )
              }
            },
        )
      }
      "shape" -> {
        val kind = shapeKindByName[obj.optString("shapeKind", ShapeKind.RECTANGLE.name)] ?: ShapeKind.RECTANGLE
        val strokeStyle = strokeStyleByName[obj.optString("strokeStyle", StrokeStyle.SOLID.name)] ?: StrokeStyle.SOLID
        val effect = effectByName[obj.optString("effect", ElementEffect.NONE.name)] ?: ElementEffect.NONE
        ShapeElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          shapeKind = kind,
          fillColorHex = obj.optString("fillColorHex", "#B4B4B4"),
          gradientHexEnd = obj.optString("gradientHexEnd").takeIf { it.isNotBlank() },
          gradientStopsHex = parseStringList(obj.optJSONArray("gradientStopsHex")),
          gradientStops = parseGradientStops(obj.optJSONArray("gradientStops")),
          gradientVector = parseFloatList(obj.optJSONArray("gradientVector")),
          gradientType = obj.optString("gradientType", "linear").ifBlank { "linear" },
          gradientPoints = parseGradientPoints(obj.optJSONArray("gradientPoints")),
          gradientAngleDeg = obj.optDouble("gradientAngleDeg", 45.0).toFloat(),
          isRadialGradient = obj.optBoolean("isRadialGradient", false),
          strokeColorHex = obj.optString("strokeColorHex", "#0F172A"),
          strokeWidthDp = obj.optDouble("strokeWidthDp", 0.0).toFloat(),
          strokeStyle = strokeStyle,
          cornerRadiusDp = obj.optDouble("cornerRadiusDp", 0.0).toFloat(),
          sides = obj.optInt("sides", 6).coerceIn(3, 20),
          effect = effect,
          effectDirectionDeg = obj.optDouble("effectDirectionDeg", -45.0).toFloat(),
          effectOffset = obj.optDouble("effectOffset", 20.0).toFloat(),
          effectBlur = obj.optDouble("effectBlur", 10.0).toFloat(),
          effectTransparency = obj.optDouble("effectTransparency", 30.0).toFloat(),
          effectIntensity = obj.optDouble("effectIntensity", 40.0).toFloat(),
          effectColorHex = obj.optString("effectColorHex", "#000000"),
          effectSecondaryColorHex = obj.optString("effectSecondaryColorHex", "#00FFFF"),
          labelText = obj.optString("labelText", ""),
          labelColorHex = obj.optString("labelColorHex", "#0F172A"),
          labelFontSizeSp = obj.optDouble("labelFontSizeSp", 36.0).toFloat(),
          labelFontFamilyKey = obj.optString("labelFontFamilyKey", "space_grotesk").ifBlank { "space_grotesk" },
          labelIsBold = obj.optBoolean("labelIsBold", true),
          labelIsItalic = obj.optBoolean("labelIsItalic", false),
          labelIsUnderline = obj.optBoolean("labelIsUnderline", false),
          labelIsStrikethrough = obj.optBoolean("labelIsStrikethrough", false),
          isFrame = obj.optBoolean("isFrame", false),
          frameImagePath = obj.optString("frameImagePath").takeIf { it.isNotBlank() },
          frameOriginalImagePath = obj.optString("frameOriginalImagePath").takeIf { it.isNotBlank() },
          frameUnenhancedImagePath = obj.optString("frameUnenhancedImagePath").takeIf { it.isNotBlank() },
          framePreAiEditImagePath = obj.optString("framePreAiEditImagePath").takeIf { it.isNotBlank() },
          frameEnhancedScale = obj.optInt("frameEnhancedScale", 1).coerceIn(1, 4),
        )
      }
      "image" -> {
        ImageElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          localFilePath = obj.optString("localFilePath", ""),
          originalFilePath = obj.optString("originalFilePath").takeIf { it.isNotBlank() },
          unenhancedFilePath = obj.optString("unenhancedFilePath").takeIf { it.isNotBlank() },
          preAiEditFilePath = obj.optString("preAiEditFilePath").takeIf { it.isNotBlank() },
          enhancedScale = obj.optInt("enhancedScale", 1).coerceIn(1, 4),
          cornerRadiusDp = obj.optDouble("cornerRadiusDp", 0.0).toFloat(),
          borderColorHex = obj.optString("borderColorHex", "#0F172A"),
          borderWidthDp = obj.optDouble("borderWidthDp", 0.0).toFloat(),
        )
      }
      "draw" -> {
        val brush = brushKindByName[obj.optString("brushKind", BrushKind.PEN.name)] ?: BrushKind.PEN
        val ptsArr = obj.optJSONArray("points") ?: JSONArray()
        val points =
          (0 until ptsArr.length()).map { i ->
            val pObj = ptsArr.getJSONObject(i)
            DrawPoint(
              xFraction = pObj.optDouble("x", 0.0).toFloat(),
              yFraction = pObj.optDouble("y", 0.0).toFloat(),
            )
          }
        DrawStrokeElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          brushKind = brush,
          colorHex = obj.optString("colorHex", "#0F172A"),
          strokeWidthPx = obj.optDouble("strokeWidthPx", 10.0).toFloat(),
          nibAngleDeg = obj.optDouble("nibAngleDeg", brush.defaultNibAngleDeg.toDouble()).toFloat(),
          nibRoundnessPct = obj.optDouble("nibRoundnessPct", brush.defaultNibRoundnessPct.toDouble()).toFloat(),
          points = points,
        )
      }
      "table" -> {
        val rows = obj.optInt("rows", 3).coerceIn(1, 8)
        val cols = obj.optInt("columns", 3).coerceIn(1, 8)
        val cellsArr = obj.optJSONArray("cells") ?: JSONArray()
        val cells = List(rows * cols) { idx -> cellsArr.optString(idx, "") }
        TableElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          rows = rows,
          columns = cols,
          cells = cells,
          fillColorHex = obj.optString("fillColorHex", "#FFFFFF"),
          borderColorHex = obj.optString("borderColorHex", "#0F172A"),
          borderWidthDp = obj.optDouble("borderWidthDp", 2.0).toFloat(),
          textColorHex = obj.optString("textColorHex", "#0F172A"),
        )
      }
      "vector_path" -> {
        val strokeStyle = strokeStyleByName[obj.optString("strokeStyle", StrokeStyle.SOLID.name)] ?: StrokeStyle.SOLID
        val effect = effectByName[obj.optString("effect", ElementEffect.NONE.name)] ?: ElementEffect.NONE
        val nodesArr = obj.optJSONArray("nodes") ?: JSONArray()
        val nodes =
          (0 until nodesArr.length()).map { i ->
            val nObj = nodesArr.getJSONObject(i)
            VectorAnchorNode(
              xFraction = nObj.optDouble("x", 0.0).toFloat(),
              yFraction = nObj.optDouble("y", 0.0).toFloat(),
              handleInDx = nObj.optDouble("inDx", 0.0).toFloat(),
              handleInDy = nObj.optDouble("inDy", 0.0).toFloat(),
              handleOutDx = nObj.optDouble("outDx", 0.0).toFloat(),
              handleOutDy = nObj.optDouble("outDy", 0.0).toFloat(),
              isSmooth = nObj.optBoolean("smooth", false),
            )
          }
        VectorPathElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          nodes = nodes,
          isClosed = obj.optBoolean("isClosed", false),
          fillColorHex = obj.optString("fillColorHex").takeIf { it.isNotBlank() },
          gradientHexEnd = obj.optString("gradientHexEnd").takeIf { it.isNotBlank() },
          gradientStopsHex = parseStringList(obj.optJSONArray("gradientStopsHex")),
          gradientStops = parseGradientStops(obj.optJSONArray("gradientStops")),
          gradientVector = parseFloatList(obj.optJSONArray("gradientVector")),
          gradientType = obj.optString("gradientType", "linear").ifBlank { "linear" },
          gradientPoints = parseGradientPoints(obj.optJSONArray("gradientPoints")),
          gradientAngleDeg = obj.optDouble("gradientAngleDeg", 45.0).toFloat(),
          isRadialGradient = obj.optBoolean("isRadialGradient", false),
          strokeColorHex = obj.optString("strokeColorHex", "#0F172A"),
          strokeWidthDp = obj.optDouble("strokeWidthDp", 4.0).toFloat(),
          strokeStyle = strokeStyle,
          effect = effect,
          compoundSvgPath = obj.optString("compoundSvgPath").takeIf { it.isNotBlank() },
          widthProfile =
            (obj.optJSONArray("widthProfile") ?: JSONArray()).let { wpArr ->
              (0 until wpArr.length()).mapNotNull { i ->
                val wpObj = wpArr.optJSONObject(i) ?: return@mapNotNull null
                WidthProfilePoint(
                  t = wpObj.optDouble("t", 0.0).toFloat().coerceIn(0f, 1f),
                  widthScale = wpObj.optDouble("w", 1.0).toFloat().coerceIn(0.05f, 6f),
                )
              }
            },
        )
      }
      "vector_icon" -> {
        val effect = effectByName[obj.optString("effect", ElementEffect.NONE.name)] ?: ElementEffect.NONE
        val primArr = obj.optJSONArray("primitives") ?: JSONArray()
        val primitives =
          (0 until primArr.length()).mapNotNull { i ->
            val pObj = primArr.optJSONObject(i) ?: return@mapNotNull null
            val kind = iconPrimKindByName[pObj.optString("kind", VectorIconPrimitiveKind.PATH.name)] ?: VectorIconPrimitiveKind.PATH
            val fillMode = iconFillModeByName[pObj.optString("fillMode", VectorIconFillMode.NONE.name)] ?: VectorIconFillMode.NONE
            VectorIconPrimitive(
              kind = kind,
              d = pObj.optString("d", ""),
              x = pObj.optDouble("x", 0.0).toFloat(),
              y = pObj.optDouble("y", 0.0).toFloat(),
              w = pObj.optDouble("w", 0.0).toFloat(),
              h = pObj.optDouble("h", 0.0).toFloat(),
              rx = pObj.optDouble("rx", 0.0).toFloat(),
              tx = pObj.optDouble("tx", 0.0).toFloat(),
              ty = pObj.optDouble("ty", 0.0).toFloat(),
              scale = pObj.optDouble("scale", 1.0).toFloat(),
              fillMode = fillMode,
              fillAlpha = pObj.optDouble("fillAlpha", 1.0).toFloat(),
              hasStroke = pObj.optBoolean("hasStroke", true),
              strokeWidth = pObj.optDouble("strokeWidth", 2.0).toFloat(),
            )
          }
        VectorIconElement(
          id = id,
          name = name,
          x = x,
          y = y,
          width = width,
          height = height,
          rotationDeg = rotationDeg,
          opacity = opacity,
          blendMode = blendMode,
          isLocked = isLocked,
          isVisible = isVisible,
          groupId = groupId,
          comment = comment,
          linkUrl = linkUrl,
          altText = altText,
          animationKind = animationKind,
          animationDurationMs = animationDurationMs,
          flipX = flipX,
          flipY = flipY,
          iconId = obj.optString("iconId", ""),
          categoryId = obj.optString("categoryId", "tools"),
          primitives = primitives,
          fillColorHex = obj.optString("fillColorHex", "#0F172A"),
          gradientHexEnd = obj.optString("gradientHexEnd").takeIf { it.isNotBlank() },
          gradientStopsHex = parseStringList(obj.optJSONArray("gradientStopsHex")),
          gradientStops = parseGradientStops(obj.optJSONArray("gradientStops")),
          gradientVector = parseFloatList(obj.optJSONArray("gradientVector")),
          gradientType = obj.optString("gradientType", "linear").ifBlank { "linear" },
          gradientPoints = parseGradientPoints(obj.optJSONArray("gradientPoints")),
          gradientAngleDeg = obj.optDouble("gradientAngleDeg", 45.0).toFloat(),
          isRadialGradient = obj.optBoolean("isRadialGradient", false),
          strokeWidthScale = obj.optDouble("strokeWidthScale", 1.0).toFloat().coerceIn(0.4f, 2.5f),
          effect = effect,
        )
      }
      else -> null
    }
  }

  private fun parseStringList(arr: JSONArray?): List<String> {
    if (arr == null || arr.length() == 0) return emptyList()
    return (0 until arr.length()).mapNotNull { i -> arr.optString(i).takeIf { it.isNotBlank() } }
  }

  private fun encodeGradientStops(stops: List<com.example.model.GradientStop>): JSONArray {
    val arr = JSONArray()
    stops.forEach { st ->
      arr.put(
        JSONObject().apply {
          put("o", st.offset.toDouble())
          put("c", st.colorHex)
          if (st.alpha < 99.9f) put("a", st.alpha.toDouble())
          if (kotlin.math.abs(st.midpoint - 0.5f) > 0.005f) put("m", st.midpoint.toDouble())
        }
      )
    }
    return arr
  }

  private fun parseGradientStops(arr: JSONArray?): List<com.example.model.GradientStop> {
    if (arr == null || arr.length() == 0) return emptyList()
    return (0 until arr.length()).mapNotNull { i ->
      val o = arr.optJSONObject(i) ?: return@mapNotNull null
      val color = o.optString("c").takeIf { it.isNotBlank() } ?: return@mapNotNull null
      com.example.model.GradientStop(
        offset = o.optDouble("o", 0.0).toFloat().coerceIn(0f, 1f),
        colorHex = color,
        alpha = o.optDouble("a", 100.0).toFloat().coerceIn(0f, 100f),
        midpoint = o.optDouble("m", 0.5).toFloat().coerceIn(0.1f, 0.9f),
      )
    }
  }

  private fun encodeGradientPoints(points: List<com.example.model.GradientPoint>): JSONArray {
    val arr = JSONArray()
    points.forEach { pt ->
      arr.put(
        JSONObject().apply {
          put("x", pt.x.toDouble())
          put("y", pt.y.toDouble())
          put("c", pt.colorHex)
          if (pt.alpha < 99.9f) put("a", pt.alpha.toDouble())
          if (kotlin.math.abs(pt.radius - 0.7f) > 0.005f) put("r", pt.radius.toDouble())
        }
      )
    }
    return arr
  }

  private fun parseGradientPoints(arr: JSONArray?): List<com.example.model.GradientPoint> {
    if (arr == null || arr.length() == 0) return emptyList()
    return (0 until arr.length()).mapNotNull { i ->
      val o = arr.optJSONObject(i) ?: return@mapNotNull null
      val color = o.optString("c").takeIf { it.isNotBlank() } ?: return@mapNotNull null
      com.example.model.GradientPoint(
        x = o.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
        y = o.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
        colorHex = color,
        alpha = o.optDouble("a", 100.0).toFloat().coerceIn(0f, 100f),
        radius = o.optDouble("r", 0.7).toFloat().coerceIn(0.15f, 1.5f),
      )
    }
  }

  private fun encodeFloatList(values: List<Float>): JSONArray {
    val arr = JSONArray()
    values.forEach { arr.put(it.toDouble()) }
    return arr
  }

  private fun parseFloatList(arr: JSONArray?): List<Float> {
    if (arr == null || arr.length() == 0) return emptyList()
    return (0 until arr.length()).map { i -> arr.optDouble(i, 0.0).toFloat() }
  }
}

fun DesignEntity.toDomainModel(): DesignDocument {
  val decoded = DesignJsonCodec.decodeDocumentPayload(pagesJson)
  val pages = decoded.pages
  val validActiveId = activePageId.takeIf { id -> pages.any { it.id == id } } ?: pages.first().id
  return DesignDocument(
    id = id,
    title = title,
    presetName = presetName,
    widthPx = widthPx,
    heightPx = heightPx,
    activePageId = validActiveId,
    pages = pages,
    elementCount = elementCount,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis,
    isStarred = decoded.isStarred,
    isAvailableOffline = decoded.isAvailableOffline,
    folderName = decoded.folderName,
    accessLevel = decoded.accessLevel,
    collaborators = decoded.collaborators,
    exportCount = decoded.exportCount,
  )
}
