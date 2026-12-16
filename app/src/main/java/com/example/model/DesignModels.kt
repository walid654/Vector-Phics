package com.example.model

import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import java.util.UUID

enum class ShapeKind(val label: String) {
  RECTANGLE("Rectangle"),
  ROUNDED_RECT("Rounded"),
  PILL("Pill"),
  CIRCLE("Circle"),
  OVAL("Oval"),
  TRIANGLE("Triangle"),
  DIAMOND("Diamond"),
  PENTAGON("Pentagon"),
  HEXAGON("Hexagon"),
  OCTAGON("Octagon"),
  STAR("Star"),
  STAR_4("4-Pt Star"),
  STAR_8("8-Pt Star"),
  BURST("Burst"),
  POLYGON("Polygon"),
  HEART("Heart"),
  CLOUD("Cloud"),
  CROSS("Plus"),
  SHIELD("Shield"),
  CRESCENT("Crescent"),
  RING("Ring"),
  ARCH("Arch"),
  SEMICIRCLE("Half Circle"),
  PARALLELOGRAM("Slanted"),
  TRAPEZOID("Trapezoid"),
  WAVE("Wave"),
  LINE("Line"),
  DASHED_LINE("Dashed"),
  DOTTED_LINE("Dotted"),
  ARROW("Right Arrow"),
  LEFT_ARROW("Left Arrow"),
  UP_ARROW("Up Arrow"),
  DOWN_ARROW("Down Arrow"),
  DOUBLE_ARROW("2-Way Arrow"),
  CHEVRON("Chevron"),
  SPEECH_BUBBLE("Bubble"),
}

enum class ElementBlendMode(val label: String, val group: String) {
  NORMAL("Normal", "Normal"),
  DARKEN("Darken", "Darken"),
  MULTIPLY("Multiply", "Darken"),
  COLOR_BURN("Color Burn", "Darken"),
  LIGHTEN("Lighten", "Lighten"),
  SCREEN("Screen", "Lighten"),
  COLOR_DODGE("Color Dodge", "Lighten"),
  OVERLAY("Overlay", "Contrast"),
  SOFT_LIGHT("Soft Light", "Contrast"),
  HARD_LIGHT("Hard Light", "Contrast"),
  DIFFERENCE("Difference", "Inversion"),
  EXCLUSION("Exclusion", "Inversion"),
  HUE("Hue", "Color"),
  SATURATION("Saturation", "Color"),
  COLOR("Color", "Color"),
  LUMINOSITY("Luminosity", "Color"),
}

enum class CanvasTextAlign(val label: String) {
  LEFT("Left"),
  CENTER("Center"),
  RIGHT("Right"),
}

enum class StrokeStyle(val label: String) {
  SOLID("Solid"),
  DASHED("Dashed"),
  DOTTED("Dotted"),
}

enum class ElementEffect(val label: String) {
  NONE("None"),
  DROP_SHADOW("Drop"),
  GLOW("Glow"),
  ECHO("Echo"),
  HOLLOW("Hollow"),
}

enum class ElementAnimation(val label: String) {
  NONE("None"),
  FADE("Fade"),
  RISE("Rise"),
  POP("Pop"),
  SLIDE("Slide"),
  PULSE("Pulse"),
}

enum class BrushKind(val label: String) {
  PEN("Pen"),
  MARKER("Marker"),
  HIGHLIGHTER("Highlighter"),
}

enum class StudioToolMode(val label: String) {
  SELECT("Select"),
  DIRECT_SELECT("Direct"),
  PEN("Pen"),
  CURVATURE("Curvature"),
  TEXT_TOOL("Text"),
  LINE_TOOL("Line"),
  SHAPE_TOOL("Shape"),
  PAINT_BRUSH("Paint"),
  PENCIL("Pencil"),
  ERASER("Eraser"),
  ROTATE_TOOL("Rotate"),
  STICKY_NOTE("Note"),
  GRADIENT_TOOL("Gradient"),
  FILL_TOOL("Fill"),
  RULER_TOOL("Rulers"),
  HAND_PAN("Hand"),
  TABLE_TOOL("Table"),
}

enum class ExportFormat(
  val extension: String,
  val mimeType: String,
  val title: String,
  val subtitle: String,
  val isSuggested: Boolean = false,
) {
  JPG("jpg", "image/jpeg", "JPG", "Best for sharing"),
  PNG("png", "image/png", "PNG", "Best for complex images, illustrations", isSuggested = true),
  PDF("pdf", "application/pdf", "PDF", "Best for documents and printing"),
  SVG("svg", "image/svg+xml", "SVG", "Best for web design and animations"),
  MP4("mp4", "video/mp4", "MP4 Video", "High quality video"),
  GIF("gif", "image/gif", "GIF", "Short clip, no sound"),
  PPTX(
    "pptx",
    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
    "PPTX",
    "Microsoft PowerPoint document",
  ),
  WEBP("webp", "image/webp", "WebP", "Smaller file size for web"),
}

enum class ExportQualityOption(val label: String, val qualityPercent: Int) {
  COMPRESS("Compress", 65),
  HIGH("High", 96),
  LIMIT_SIZE("Limit size", 80),
}

@Immutable
data class DrawPoint(
  val xFraction: Float,
  val yFraction: Float,
)

@Immutable
data class VectorAnchorNode(
  val xFraction: Float,
  val yFraction: Float,
  val handleInDx: Float = 0f,
  val handleInDy: Float = 0f,
  val handleOutDx: Float = 0f,
  val handleOutDy: Float = 0f,
  val isSmooth: Boolean = false,
)

@Immutable
data class FontOption(
  val key: String,
  val displayName: String,
  val resId: Int,
  val isBangla: Boolean = false,
) {
  val fontFamily: FontFamily by lazy { FontFamily(Font(resId)) }
}

object StudioFonts {
  val all: List<FontOption> =
    listOf(
      FontOption("plus_jakarta_sans", "Plus Jakarta Sans", R.font.plus_jakarta_sans),
      FontOption("space_grotesk", "Space Grotesk", R.font.space_grotesk),
      FontOption("inter", "Inter", R.font.inter),
      FontOption("montserrat", "Montserrat", R.font.montserrat),
      FontOption("playfair_display", "Playfair Display", R.font.playfair_display),
      FontOption("oswald", "Oswald", R.font.oswald),
      FontOption("lora", "Lora", R.font.lora),
      FontOption("pacifico", "Pacifico", R.font.pacifico),
      FontOption("poppins", "Poppins", R.font.poppins),
      FontOption("bebas_neue", "Bebas Neue", R.font.bebas_neue),
      FontOption("merriweather", "Merriweather", R.font.merriweather),
      FontOption("raleway", "Raleway", R.font.raleway),
      FontOption("nunito", "Nunito", R.font.nunito),
      FontOption("dm_sans", "DM Sans", R.font.dm_sans),
      FontOption("roboto_mono", "Roboto Mono", R.font.roboto_mono),
      FontOption("jetbrains_mono", "JetBrains Mono", R.font.jetbrains_mono),
      FontOption("caveat", "Caveat", R.font.caveat),
      FontOption("abril_fatface", "Abril Fatface", R.font.abril_fatface),
      FontOption("quicksand", "Quicksand", R.font.quicksand),
      FontOption("bitter", "Bitter", R.font.bitter),
      // Bangla / Bengali fonts
      FontOption("hind_siliguri", "Hind Siliguri (বাংলা)", R.font.hind_siliguri, isBangla = true),
      FontOption("noto_sans_bengali", "Noto Sans Bengali (বাংলা)", R.font.noto_sans_bengali, isBangla = true),
      FontOption("noto_serif_bengali", "Noto Serif Bengali (বাংলা)", R.font.noto_serif_bengali, isBangla = true),
      FontOption("baloo_da_2", "Baloo Da 2 (বাংলা)", R.font.baloo_da_2, isBangla = true),
      FontOption("tiro_bangla", "Tiro Bangla (বাংলা)", R.font.tiro_bangla, isBangla = true),
      FontOption("atma", "Atma (বাংলা)", R.font.atma, isBangla = true),
      FontOption("galada", "Galada (বাংলা)", R.font.galada, isBangla = true),
      FontOption("mina", "Mina (বাংলা)", R.font.mina, isBangla = true),
    )

  fun find(key: String): FontOption = all.firstOrNull { it.key == key } ?: all.first()
}

@Immutable
sealed interface CanvasElement {
  val id: String
  val name: String
  val x: Float
  val y: Float
  val width: Float
  val height: Float
  val rotationDeg: Float
  val opacity: Float
  val blendMode: ElementBlendMode
  val isLocked: Boolean
  val isVisible: Boolean
  val groupId: String?
  val comment: String
  val linkUrl: String
  val altText: String
  val animationKind: ElementAnimation
  val animationDurationMs: Int
  val flipX: Boolean
  val flipY: Boolean

  fun withBounds(
    x: Float = this.x,
    y: Float = this.y,
    width: Float = this.width,
    height: Float = this.height,
    rotationDeg: Float = this.rotationDeg,
  ): CanvasElement

  fun withFlip(flipX: Boolean = this.flipX, flipY: Boolean = this.flipY): CanvasElement

  fun withLock(locked: Boolean): CanvasElement

  fun withOpacity(opacity: Float): CanvasElement

  fun withBlendMode(blendMode: ElementBlendMode): CanvasElement

  fun withVisibility(visible: Boolean): CanvasElement

  fun withGroupId(groupId: String?): CanvasElement

  fun withMetadata(
    comment: String = this.comment,
    linkUrl: String = this.linkUrl,
    altText: String = this.altText,
    animationKind: ElementAnimation = this.animationKind,
    animationDurationMs: Int = this.animationDurationMs,
  ): CanvasElement

  fun duplicateWithOffset(offsetPx: Float = 36f): CanvasElement
}

@Immutable
data class TextElement(
  override val id: String = newId(),
  override val name: String = "Text",
  override val x: Float = 120f,
  override val y: Float = 120f,
  override val width: Float = 480f,
  override val height: Float = 140f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val text: String = "Double-tap to edit",
  val fontFamilyKey: String = "space_grotesk",
  val fontSizeSp: Float = 56f,
  val colorHex: String = "#0F172A",
  val gradientHexEnd: String? = null,
  val gradientStopsHex: List<String> = emptyList(),
  val gradientAngleDeg: Float = 0f,
  val isRadialGradient: Boolean = false,
  val isBold: Boolean = false,
  val isItalic: Boolean = false,
  val isUnderline: Boolean = false,
  val isStrikethrough: Boolean = false,
  val isUppercase: Boolean = false,
  val isBulletList: Boolean = false,
  val isNumberedList: Boolean = false,
  val textAlign: CanvasTextAlign = CanvasTextAlign.LEFT,
  val lineHeightMultiplier: Float = 1.2f,
  val letterSpacingEm: Float = 0f,
  val effect: ElementEffect = ElementEffect.NONE,
  val backgroundColorHex: String? = null,
  val backgroundCornerRadiusDp: Float = 14f,
  val strokeColorHex: String? = null,
  val strokeWidthDp: Float = 0f,
) : CanvasElement {
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): TextElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(48f),
      height = height.coerceAtLeast(36f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): TextElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): TextElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): TextElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): TextElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): TextElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): TextElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): TextElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): TextElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )

  fun formattedDisplayText(): String {
    val base = if (isUppercase) text.uppercase() else text
    return when {
      isBulletList ->
        base.lines().joinToString("\n") { line ->
          if (line.isBlank()) line else "• $line"
        }
      isNumberedList ->
        base.lines().mapIndexed { idx, line ->
          if (line.isBlank()) line else "${idx + 1}. $line"
        }.joinToString("\n")
      else -> base
    }
  }
}

@Immutable
data class ShapeElement(
  override val id: String = newId(),
  override val name: String = "Shape",
  override val x: Float = 160f,
  override val y: Float = 160f,
  override val width: Float = 280f,
  override val height: Float = 280f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val shapeKind: ShapeKind = ShapeKind.RECTANGLE,
  val fillColorHex: String = "#CBD5E1",
  val gradientHexEnd: String? = null,
  val gradientStopsHex: List<String> = emptyList(),
  val gradientAngleDeg: Float = 45f,
  val isRadialGradient: Boolean = false,
  val strokeColorHex: String = "#0F172A",
  val strokeWidthDp: Float = 0f,
  val strokeStyle: StrokeStyle = StrokeStyle.SOLID,
  val cornerRadiusDp: Float = 0f,
  val sides: Int = 6,
  val effect: ElementEffect = ElementEffect.NONE,
  val labelText: String = "",
  val labelColorHex: String = "#0F172A",
  val labelFontSizeSp: Float = 36f,
  val isFrame: Boolean = false,
  val frameImagePath: String? = null,
  val frameOriginalImagePath: String? = null,
  val frameUnenhancedImagePath: String? = null,
  val framePreAiEditImagePath: String? = null,
  val frameEnhancedScale: Int = 1,
) : CanvasElement {
  val hasRemovedFrameBackground: Boolean
    get() = isFrame && !frameOriginalImagePath.isNullOrBlank() && frameOriginalImagePath != frameImagePath

  val hasEnhancedFrameImage: Boolean
    get() =
      isFrame &&
        frameEnhancedScale > 1 &&
        !frameUnenhancedImagePath.isNullOrBlank() &&
        frameUnenhancedImagePath != frameImagePath

  val hasAiEditedFrameImage: Boolean
    get() =
      isFrame &&
        !framePreAiEditImagePath.isNullOrBlank() &&
        framePreAiEditImagePath != frameImagePath

  fun toVectorNodes(): List<VectorAnchorNode> {
    return when (shapeKind) {
      ShapeKind.RECTANGLE,
      ShapeKind.ROUNDED_RECT,
      ShapeKind.PILL,
      ShapeKind.SPEECH_BUBBLE -> listOf(
        VectorAnchorNode(0f, 0f),
        VectorAnchorNode(1f, 0f),
        VectorAnchorNode(1f, 1f),
        VectorAnchorNode(0f, 1f),
      )
      ShapeKind.CIRCLE,
      ShapeKind.OVAL,
      ShapeKind.RING,
      ShapeKind.CRESCENT -> {
        val k = 0.27614237f
        listOf(
          VectorAnchorNode(0.5f, 0f, handleInDx = -k, handleInDy = 0f, handleOutDx = k, handleOutDy = 0f, isSmooth = true),
          VectorAnchorNode(1f, 0.5f, handleInDx = 0f, handleInDy = -k, handleOutDx = 0f, handleOutDy = k, isSmooth = true),
          VectorAnchorNode(0.5f, 1f, handleInDx = k, handleInDy = 0f, handleOutDx = -k, handleOutDy = 0f, isSmooth = true),
          VectorAnchorNode(0f, 0.5f, handleInDx = 0f, handleInDy = k, handleOutDx = 0f, handleOutDy = -k, isSmooth = true),
        )
      }
      ShapeKind.TRIANGLE -> listOf(
        VectorAnchorNode(0.5f, 0f),
        VectorAnchorNode(1f, 1f),
        VectorAnchorNode(0f, 1f),
      )
      ShapeKind.DIAMOND -> listOf(
        VectorAnchorNode(0.5f, 0f),
        VectorAnchorNode(1f, 0.5f),
        VectorAnchorNode(0.5f, 1f),
        VectorAnchorNode(0f, 0.5f),
      )
      ShapeKind.PARALLELOGRAM -> listOf(
        VectorAnchorNode(0.18f, 0f),
        VectorAnchorNode(1f, 0f),
        VectorAnchorNode(0.82f, 1f),
        VectorAnchorNode(0f, 1f),
      )
      ShapeKind.TRAPEZOID -> listOf(
        VectorAnchorNode(0.2f, 0f),
        VectorAnchorNode(0.8f, 0f),
        VectorAnchorNode(1f, 1f),
        VectorAnchorNode(0f, 1f),
      )
      ShapeKind.PENTAGON -> polygonNodes(5)
      ShapeKind.HEXAGON -> polygonNodes(6)
      ShapeKind.OCTAGON -> polygonNodes(8)
      ShapeKind.POLYGON -> polygonNodes(sides.coerceIn(3, 12))
      ShapeKind.STAR -> starNodes(sides.coerceIn(4, 12), 0.21f)
      ShapeKind.STAR_4 -> starNodes(4, 0.20f)
      ShapeKind.STAR_8 -> starNodes(8, 0.24f)
      ShapeKind.BURST -> starNodes(12, 0.34f)
      ShapeKind.CROSS -> listOf(
        VectorAnchorNode(0.35f, 0f), VectorAnchorNode(0.65f, 0f),
        VectorAnchorNode(0.65f, 0.35f), VectorAnchorNode(1f, 0.35f),
        VectorAnchorNode(1f, 0.65f), VectorAnchorNode(0.65f, 0.65f),
        VectorAnchorNode(0.65f, 1f), VectorAnchorNode(0.35f, 1f),
        VectorAnchorNode(0.35f, 0.65f), VectorAnchorNode(0f, 0.65f),
        VectorAnchorNode(0f, 0.35f), VectorAnchorNode(0.35f, 0.35f),
      )
      ShapeKind.SHIELD -> listOf(
        VectorAnchorNode(0.1f, 0f),
        VectorAnchorNode(0.9f, 0f),
        VectorAnchorNode(0.92f, 0.52f),
        VectorAnchorNode(0.5f, 1f),
        VectorAnchorNode(0.08f, 0.52f),
      )
      ShapeKind.HEART -> listOf(
        VectorAnchorNode(0.5f, 0.24f, isSmooth = true),
        VectorAnchorNode(0.86f, 0.1f, isSmooth = true),
        VectorAnchorNode(0.96f, 0.44f, isSmooth = true),
        VectorAnchorNode(0.5f, 0.96f),
        VectorAnchorNode(0.04f, 0.44f, isSmooth = true),
        VectorAnchorNode(0.14f, 0.1f, isSmooth = true),
      )
      ShapeKind.CLOUD,
      ShapeKind.ARCH,
      ShapeKind.SEMICIRCLE,
      ShapeKind.WAVE -> listOf(
        VectorAnchorNode(0f, 0.65f, isSmooth = true),
        VectorAnchorNode(0.28f, 0.18f, isSmooth = true),
        VectorAnchorNode(0.68f, 0.22f, isSmooth = true),
        VectorAnchorNode(1f, 0.65f, isSmooth = true),
        VectorAnchorNode(0.9f, 0.95f),
        VectorAnchorNode(0.1f, 0.95f),
      )
      ShapeKind.LINE,
      ShapeKind.DASHED_LINE,
      ShapeKind.DOTTED_LINE -> listOf(
        VectorAnchorNode(0f, 0.5f),
        VectorAnchorNode(1f, 0.5f),
      )
      ShapeKind.ARROW -> listOf(
        VectorAnchorNode(0f, 0.34f),
        VectorAnchorNode(0.62f, 0.34f),
        VectorAnchorNode(0.62f, 0f),
        VectorAnchorNode(1f, 0.5f),
        VectorAnchorNode(0.62f, 1f),
        VectorAnchorNode(0.62f, 0.66f),
        VectorAnchorNode(0f, 0.66f),
      )
      ShapeKind.LEFT_ARROW -> listOf(
        VectorAnchorNode(0f, 0.5f),
        VectorAnchorNode(0.38f, 0f),
        VectorAnchorNode(0.38f, 0.34f),
        VectorAnchorNode(1f, 0.34f),
        VectorAnchorNode(1f, 0.66f),
        VectorAnchorNode(0.38f, 0.66f),
        VectorAnchorNode(0.38f, 1f),
      )
      ShapeKind.UP_ARROW -> listOf(
        VectorAnchorNode(0.5f, 0f),
        VectorAnchorNode(1f, 0.38f),
        VectorAnchorNode(0.66f, 0.38f),
        VectorAnchorNode(0.66f, 1f),
        VectorAnchorNode(0.34f, 1f),
        VectorAnchorNode(0.34f, 0.38f),
        VectorAnchorNode(0f, 0.38f),
      )
      ShapeKind.DOWN_ARROW -> listOf(
        VectorAnchorNode(0.34f, 0f),
        VectorAnchorNode(0.66f, 0f),
        VectorAnchorNode(0.66f, 0.62f),
        VectorAnchorNode(1f, 0.62f),
        VectorAnchorNode(0.5f, 1f),
        VectorAnchorNode(0f, 0.62f),
        VectorAnchorNode(0.34f, 0.62f),
      )
      ShapeKind.DOUBLE_ARROW -> listOf(
        VectorAnchorNode(0f, 0.5f),
        VectorAnchorNode(0.26f, 0.1f),
        VectorAnchorNode(0.26f, 0.34f),
        VectorAnchorNode(0.74f, 0.34f),
        VectorAnchorNode(0.74f, 0.1f),
        VectorAnchorNode(1f, 0.5f),
        VectorAnchorNode(0.74f, 0.9f),
        VectorAnchorNode(0.74f, 0.66f),
        VectorAnchorNode(0.26f, 0.66f),
        VectorAnchorNode(0.26f, 0.9f),
      )
      ShapeKind.CHEVRON -> listOf(
        VectorAnchorNode(0f, 0.15f),
        VectorAnchorNode(0.6f, 0.15f),
        VectorAnchorNode(1f, 0.5f),
        VectorAnchorNode(0.6f, 0.85f),
        VectorAnchorNode(0f, 0.85f),
        VectorAnchorNode(0.38f, 0.5f),
      )
    }
  }

  private fun polygonNodes(n: Int): List<VectorAnchorNode> =
    (0 until n).map { i ->
      val angle = -kotlin.math.PI / 2.0 + i * 2.0 * kotlin.math.PI / n
      VectorAnchorNode(
        xFraction = 0.5f + (0.5f * kotlin.math.cos(angle)).toFloat(),
        yFraction = 0.5f + (0.5f * kotlin.math.sin(angle)).toFloat(),
      )
    }

  private fun starNodes(pts: Int, innerRadius: Float): List<VectorAnchorNode> =
    (0 until pts * 2).map { i ->
      val angle = -kotlin.math.PI / 2.0 + i * kotlin.math.PI / pts
      val r = if (i % 2 == 0) 0.5f else innerRadius
      VectorAnchorNode(
        xFraction = 0.5f + (r * kotlin.math.cos(angle)).toFloat(),
        yFraction = 0.5f + (r * kotlin.math.sin(angle)).toFloat(),
      )
    }
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): ShapeElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(24f),
      height = height.coerceAtLeast(24f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): ShapeElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): ShapeElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): ShapeElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): ShapeElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): ShapeElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): ShapeElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): ShapeElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): ShapeElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )
}

@Immutable
data class ImageElement(
  override val id: String = newId(),
  override val name: String = "Image",
  override val x: Float = 160f,
  override val y: Float = 160f,
  override val width: Float = 420f,
  override val height: Float = 420f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val localFilePath: String,
  val originalFilePath: String? = null,
  val unenhancedFilePath: String? = null,
  val preAiEditFilePath: String? = null,
  val enhancedScale: Int = 1,
  val cornerRadiusDp: Float = 12f,
  val borderColorHex: String = "#0F172A",
  val borderWidthDp: Float = 0f,
) : CanvasElement {
  val hasRemovedBackground: Boolean
    get() = !originalFilePath.isNullOrBlank() && originalFilePath != localFilePath

  val hasEnhancedImage: Boolean
    get() =
      enhancedScale > 1 &&
        !unenhancedFilePath.isNullOrBlank() &&
        unenhancedFilePath != localFilePath

  val hasAiEditedImage: Boolean
    get() = !preAiEditFilePath.isNullOrBlank() && preAiEditFilePath != localFilePath
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): ImageElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(36f),
      height = height.coerceAtLeast(36f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): ImageElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): ImageElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): ImageElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): ImageElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): ImageElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): ImageElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): ImageElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): ImageElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )
}

@Immutable
data class DrawStrokeElement(
  override val id: String = newId(),
  override val name: String = "Drawing",
  override val x: Float = 100f,
  override val y: Float = 100f,
  override val width: Float = 200f,
  override val height: Float = 200f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val brushKind: BrushKind = BrushKind.PEN,
  val colorHex: String = "#0F172A",
  val strokeWidthPx: Float = 10f,
  val points: List<DrawPoint> = emptyList(),
) : CanvasElement {
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): DrawStrokeElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(24f),
      height = height.coerceAtLeast(24f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): DrawStrokeElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): DrawStrokeElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): DrawStrokeElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): DrawStrokeElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): DrawStrokeElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): DrawStrokeElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): DrawStrokeElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): DrawStrokeElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )
}

@Immutable
data class TableElement(
  override val id: String = newId(),
  override val name: String = "Table",
  override val x: Float = 140f,
  override val y: Float = 240f,
  override val width: Float = 600f,
  override val height: Float = 360f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val rows: Int = 3,
  val columns: Int = 3,
  val cells: List<String> = List(9) { "" },
  val fillColorHex: String = "#FFFFFF",
  val borderColorHex: String = "#0F172A",
  val borderWidthDp: Float = 2f,
  val textColorHex: String = "#0F172A",
) : CanvasElement {
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): TableElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(120f),
      height = height.coerceAtLeast(80f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): TableElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): TableElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): TableElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): TableElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): TableElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): TableElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): TableElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): TableElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )

  fun cellAt(row: Int, col: Int): String {
    val idx = row * columns + col
    return cells.getOrNull(idx).orEmpty()
  }

  fun withUpdatedCell(row: Int, col: Int, value: String): TableElement {
    val total = rows * columns
    val padded = List(total) { cells.getOrNull(it).orEmpty() }.toMutableList()
    val idx = row * columns + col
    if (idx in padded.indices) padded[idx] = value
    return copy(cells = padded)
  }

  fun withResizedGrid(newRows: Int, newCols: Int): TableElement {
    val r = newRows.coerceIn(1, 8)
    val c = newCols.coerceIn(1, 8)
    val nextCells =
      MutableList(r * c) { idx ->
        val row = idx / c
        val col = idx % c
        if (row < rows && col < columns) cellAt(row, col) else ""
      }
    return copy(rows = r, columns = c, cells = nextCells)
  }
}

@Immutable
data class VectorPathElement(
  override val id: String = newId(),
  override val name: String = "Vector Path",
  override val x: Float = 160f,
  override val y: Float = 160f,
  override val width: Float = 320f,
  override val height: Float = 320f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val nodes: List<VectorAnchorNode> = emptyList(),
  val isClosed: Boolean = false,
  val fillColorHex: String? = null,
  val gradientHexEnd: String? = null,
  val gradientStopsHex: List<String> = emptyList(),
  val gradientAngleDeg: Float = 45f,
  val isRadialGradient: Boolean = false,
  val strokeColorHex: String = "#0F172A",
  val strokeWidthDp: Float = 4f,
  val strokeStyle: StrokeStyle = StrokeStyle.SOLID,
  val effect: ElementEffect = ElementEffect.NONE,
  val compoundSvgPath: String? = null,
) : CanvasElement {
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): VectorPathElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(24f),
      height = height.coerceAtLeast(24f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): VectorPathElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): VectorPathElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): VectorPathElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): VectorPathElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): VectorPathElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): VectorPathElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): VectorPathElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): VectorPathElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )
}

enum class VectorIconPrimitiveKind {
  PATH,
  CIRCLE,
  RECT,
}

enum class VectorIconFillMode {
  NONE,
  TINT_SOLID,
  TINT_TRANSLUCENT,
  KNOCKOUT_WHITE,
}

@Immutable
data class VectorIconPrimitive(
  val kind: VectorIconPrimitiveKind,
  val d: String = "",
  val x: Float = 0f,
  val y: Float = 0f,
  val w: Float = 0f,
  val h: Float = 0f,
  val rx: Float = 0f,
  val tx: Float = 0f,
  val ty: Float = 0f,
  val scale: Float = 1f,
  val fillMode: VectorIconFillMode = VectorIconFillMode.NONE,
  val fillAlpha: Float = 1f,
  val hasStroke: Boolean = true,
  val strokeWidth: Float = 2f,
)

@Immutable
data class VectorIconElement(
  override val id: String = newId(),
  override val name: String = "Vector Icon",
  override val x: Float = 160f,
  override val y: Float = 160f,
  override val width: Float = 320f,
  override val height: Float = 320f,
  override val rotationDeg: Float = 0f,
  override val opacity: Float = 1f,
  override val blendMode: ElementBlendMode = ElementBlendMode.NORMAL,
  override val isLocked: Boolean = false,
  override val isVisible: Boolean = true,
  override val groupId: String? = null,
  override val comment: String = "",
  override val linkUrl: String = "",
  override val altText: String = "",
  override val animationKind: ElementAnimation = ElementAnimation.NONE,
  override val animationDurationMs: Int = 600,
  override val flipX: Boolean = false,
  override val flipY: Boolean = false,
  val iconId: String,
  val categoryId: String,
  val primitives: List<VectorIconPrimitive> = emptyList(),
  val fillColorHex: String = "#0F172A",
  val gradientHexEnd: String? = null,
  val gradientStopsHex: List<String> = emptyList(),
  val gradientAngleDeg: Float = 45f,
  val isRadialGradient: Boolean = false,
  val strokeWidthScale: Float = 1f,
  val effect: ElementEffect = ElementEffect.NONE,
) : CanvasElement {
  override fun withBounds(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    rotationDeg: Float,
  ): VectorIconElement =
    copy(
      x = x,
      y = y,
      width = width.coerceAtLeast(24f),
      height = height.coerceAtLeast(24f),
      rotationDeg = rotationDeg,
    )

  override fun withFlip(flipX: Boolean, flipY: Boolean): VectorIconElement =
    copy(flipX = flipX, flipY = flipY)

  override fun withLock(locked: Boolean): VectorIconElement = copy(isLocked = locked)

  override fun withOpacity(opacity: Float): VectorIconElement =
    copy(opacity = opacity.coerceIn(0.05f, 1f))

  override fun withBlendMode(blendMode: ElementBlendMode): VectorIconElement = copy(blendMode = blendMode)

  override fun withVisibility(visible: Boolean): VectorIconElement = copy(isVisible = visible)

  override fun withGroupId(groupId: String?): VectorIconElement = copy(groupId = groupId)

  override fun withMetadata(
    comment: String,
    linkUrl: String,
    altText: String,
    animationKind: ElementAnimation,
    animationDurationMs: Int,
  ): VectorIconElement =
    copy(
      comment = comment,
      linkUrl = linkUrl,
      altText = altText,
      animationKind = animationKind,
      animationDurationMs = animationDurationMs.coerceIn(200, 3000),
    )

  override fun duplicateWithOffset(offsetPx: Float): VectorIconElement =
    copy(
      id = newId(),
      name = "$name Copy",
      x = x + offsetPx,
      y = y + offsetPx,
      isLocked = false,
      groupId = null,
    )
}

/**
 * Computes Adobe Illustrator Curvature-style Catmull-Rom cubic Bezier handles
 * for every node flagged with [VectorAnchorNode.isSmooth].
 */
fun recomputeCurvatureHandles(
  nodes: List<VectorAnchorNode>,
  isClosed: Boolean,
  tension: Float = 0.22f,
): List<VectorAnchorNode> {
  val n = nodes.size
  if (n < 2) return nodes
  return nodes.mapIndexed { idx, node ->
    if (!node.isSmooth) {
      node.copy(handleInDx = 0f, handleInDy = 0f, handleOutDx = 0f, handleOutDy = 0f)
    } else {
      val prev =
        when {
          idx > 0 -> nodes[idx - 1]
          isClosed -> nodes[n - 1]
          else -> node
        }
      val next =
        when {
          idx < n - 1 -> nodes[idx + 1]
          isClosed -> nodes[0]
          else -> node
        }
      val tx = (next.xFraction - prev.xFraction) * tension
      val ty = (next.yFraction - prev.yFraction) * tension
      node.copy(
        handleInDx = if (idx > 0 || isClosed) -tx else 0f,
        handleInDy = if (idx > 0 || isClosed) -ty else 0f,
        handleOutDx = if (idx < n - 1 || isClosed) tx else 0f,
        handleOutDy = if (idx < n - 1 || isClosed) ty else 0f,
      )
    }
  }
}

@Immutable
data class DesignPage(
  val id: String = newId(),
  val name: String = "Page 1",
  val backgroundColorHex: String = "#FFFFFF",
  val elements: List<CanvasElement> = emptyList(),
)

@Immutable
data class DesignDocument(
  val id: String = newId(),
  val title: String = "Untitled design",
  val presetName: String = "Instagram Post",
  val widthPx: Int = 1080,
  val heightPx: Int = 1080,
  val activePageId: String = "",
  val pages: List<DesignPage> = listOf(DesignPage()),
  val elementCount: Int = 0,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val isStarred: Boolean = false,
  val isAvailableOffline: Boolean = true,
  val folderName: String = "Your projects",
  val accessLevel: String = "Only you can access",
  val collaborators: List<String> = emptyList(),
  val exportCount: Int = 0,
) {
  val activePage: DesignPage
    get() = pages.firstOrNull { it.id == activePageId } ?: pages.first()

  fun updateActivePage(transform: (DesignPage) -> DesignPage): DesignDocument {
    val targetId = activePage.id
    val updatedPages = pages.map { page -> if (page.id == targetId) transform(page) else page }
    val count = updatedPages.sumOf { it.elements.size }
    return copy(pages = updatedPages, elementCount = count)
  }
}

@Immutable
data class DesignPreset(
  val id: String,
  val name: String,
  val category: String,
  val widthPx: Int,
  val heightPx: Int,
  val badgeHex: String,
)

@Immutable
data class StarterTemplate(
  val id: String,
  val title: String,
  val category: String,
  val presetName: String,
  val widthPx: Int,
  val heightPx: Int,
  val accentHex: String,
  val pageFactory: () -> DesignPage,
)

fun newId(): String = UUID.randomUUID().toString()

private val hexColorCache = LruCache<String, Long>(512)

fun parseHexColor(hex: String, fallback: Color = Color(0xFF4F46E5)): Color {
  val trimmed = hex.trim()
  hexColorCache.get(trimmed)?.let { return Color(it.toULong()) }
  return try {
    val clean = trimmed.removePrefix("#")
    val value =
      when (clean.length) {
        6 -> (0xFF000000L or clean.toLong(16))
        8 -> clean.toLong(16)
        else -> return fallback
      }
    val parsed = Color(value)
    hexColorCache.put(trimmed, parsed.value.toLong())
    parsed
  } catch (_: Exception) {
    fallback
  }
}
