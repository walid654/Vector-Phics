package com.example.model

import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import java.util.UUID

enum class ShapeCategory(val title: String) {
  BASIC_SHAPES("Basic shapes"),
  POLYGONS("Polygons"),
  STARS("Stars"),
  ARROWS("Arrows"),
  FLOWCHART("Flowchart shapes"),
  SPEECH_BUBBLES("Speech bubbles"),
  CLOUDS("Clouds"),
  HEARTS("Hearts"),
  BANNERS("Banners"),
  TEARDROPS("Teardrops"),
  COGS("Cogs"),
  SQUARE_STARS("Square stars"),
  ORGANIC("Organic shapes"),
  ABSTRACT("Abstract shapes"),
}

enum class ShapeKind(
  val label: String,
  val category: ShapeCategory = ShapeCategory.BASIC_SHAPES,
) {
  // Basic shapes
  RECTANGLE("Square", ShapeCategory.BASIC_SHAPES),
  ROUNDED_RECT("Rounded", ShapeCategory.BASIC_SHAPES),
  CIRCLE("Circle", ShapeCategory.BASIC_SHAPES),
  TRIANGLE("Triangle", ShapeCategory.BASIC_SHAPES),
  INVERTED_TRIANGLE("Inv Triangle", ShapeCategory.BASIC_SHAPES),
  DIAMOND("Diamond", ShapeCategory.BASIC_SHAPES),
  CROSS("Plus", ShapeCategory.BASIC_SHAPES),
  HOME_PLATE("Badge", ShapeCategory.BASIC_SHAPES),
  TICKET("Ticket", ShapeCategory.BASIC_SHAPES),
  INVERTED_TRAPEZOID("Bowl Trap", ShapeCategory.BASIC_SHAPES),
  U_ARCH("U-Arch", ShapeCategory.BASIC_SHAPES),
  ARCH("Arch", ShapeCategory.BASIC_SHAPES),
  RIGHT_TRIANGLE("Right Tri", ShapeCategory.BASIC_SHAPES),
  SEMICIRCLE("Half Circle", ShapeCategory.BASIC_SHAPES),
  QUARTER_CIRCLE("Quarter", ShapeCategory.BASIC_SHAPES),
  RAINBOW_ARC("Rainbow", ShapeCategory.BASIC_SHAPES),
  PILL("Pill", ShapeCategory.BASIC_SHAPES),
  OVAL("Oval", ShapeCategory.BASIC_SHAPES),
  PARALLELOGRAM("Slanted", ShapeCategory.BASIC_SHAPES),
  TRAPEZOID("Trapezoid", ShapeCategory.BASIC_SHAPES),
  SHIELD("Shield", ShapeCategory.BASIC_SHAPES),
  CRESCENT("Crescent", ShapeCategory.BASIC_SHAPES),
  RING("Ring", ShapeCategory.BASIC_SHAPES),
  WAVE("Wave", ShapeCategory.BASIC_SHAPES),
  LINE("Line", ShapeCategory.BASIC_SHAPES),
  DASHED_LINE("Dashed", ShapeCategory.BASIC_SHAPES),
  DOTTED_LINE("Dotted", ShapeCategory.BASIC_SHAPES),

  // Polygons
  PENTAGON("Pentagon", ShapeCategory.POLYGONS),
  HEXAGON("Hexagon", ShapeCategory.POLYGONS),
  HEPTAGON("Heptagon", ShapeCategory.POLYGONS),
  OCTAGON("Octagon", ShapeCategory.POLYGONS),
  DECAGON("Decagon", ShapeCategory.POLYGONS),
  DODECAGON("Dodecagon", ShapeCategory.POLYGONS),
  POLYGON("Polygon", ShapeCategory.POLYGONS),

  // Stars
  STAR_4("4-Pt Star", ShapeCategory.STARS),
  STAR("5-Pt Star", ShapeCategory.STARS),
  STAR_6("6-Pt Star", ShapeCategory.STARS),
  STAR_7("7-Pt Star", ShapeCategory.STARS),
  STAR_8("8-Pt Star", ShapeCategory.STARS),
  STAR_10("10-Pt Star", ShapeCategory.STARS),
  BURST("12-Pt Burst", ShapeCategory.STARS),

  // Arrows
  ARROW("Right Arrow", ShapeCategory.ARROWS),
  LEFT_ARROW("Left Arrow", ShapeCategory.ARROWS),
  UP_ARROW("Up Arrow", ShapeCategory.ARROWS),
  DOWN_ARROW("Down Arrow", ShapeCategory.ARROWS),
  DOUBLE_ARROW("2-Way H", ShapeCategory.ARROWS),
  DOUBLE_VERTICAL_ARROW("2-Way V", ShapeCategory.ARROWS),
  PENTAGON_ARROW("Block Arrow", ShapeCategory.ARROWS),
  NOTCHED_ARROW("Notched Arrow", ShapeCategory.ARROWS),
  CHEVRON("Chevron", ShapeCategory.ARROWS),
  CONCAVE_CHEVRON("Sharp Chevron", ShapeCategory.ARROWS),

  // Flowchart shapes
  PREP_HEXAGON("Flow Hex", ShapeCategory.FLOWCHART),
  RECT_TERMINATOR("Terminator", ShapeCategory.FLOWCHART),
  TALL_ROUNDED_RECT("Soft Box", ShapeCategory.FLOWCHART),
  DECISION_DIAMOND("Decision", ShapeCategory.FLOWCHART),
  DOCUMENT("Document", ShapeCategory.FLOWCHART),
  FLOW_PARALLELOGRAM("Data Input", ShapeCategory.FLOWCHART),

  // Speech bubbles
  SPEECH_BUBBLE_SQUARE("Square Bubble", ShapeCategory.SPEECH_BUBBLES),
  SPEECH_BUBBLE("Round Bubble", ShapeCategory.SPEECH_BUBBLES),
  THOUGHT_CLOUD("Thought Cloud", ShapeCategory.SPEECH_BUBBLES),
  SPEECH_BUBBLE_RIGHT("Right Tail", ShapeCategory.SPEECH_BUBBLES),
  SPEECH_BUBBLE_LEFT("Left Tail", ShapeCategory.SPEECH_BUBBLES),

  // Clouds
  CLOUD("Puffy Cloud", ShapeCategory.CLOUDS),
  CLOUD_PUFFY("Twin Cloud", ShapeCategory.CLOUDS),
  CLOUD_SCALLOP("Scallop Cloud", ShapeCategory.CLOUDS),
  CLOUD_SOFT("Soft Cloud", ShapeCategory.CLOUDS),
  CLOUD_CLASSIC("Sky Cloud", ShapeCategory.CLOUDS),

  // Hearts
  HEART("Classic Heart", ShapeCategory.HEARTS),
  HEART_PLUMP("Plump Heart", ShapeCategory.HEARTS),
  HEART_TALL("Tall Heart", ShapeCategory.HEARTS),
  HEART_TILTED("Tilted Heart", ShapeCategory.HEARTS),
  HEART_SOFT("Soft Heart", ShapeCategory.HEARTS),

  // Banners
  BANNER_SWALLOWTAIL("Swallowtail", ShapeCategory.BANNERS),
  BANNER_BOOKMARK("Bookmark", ShapeCategory.BANNERS),
  BANNER_POINTED("Pointed Flag", ShapeCategory.BANNERS),
  BANNER_RIBBON("Ribbon", ShapeCategory.BANNERS),
  BANNER_NOTCHED("Double Notch", ShapeCategory.BANNERS),

  // Teardrops
  TEARDROP("Teardrop", ShapeCategory.TEARDROPS),
  TEARDROP_LEFT("Left Drop", ShapeCategory.TEARDROPS),
  TEARDROP_INVERTED("Pin Drop", ShapeCategory.TEARDROPS),
  LEAF_DROP("Leaf", ShapeCategory.TEARDROPS),
  TEARDROP_TILTED("Rain Drop", ShapeCategory.TEARDROPS),

  // Cogs
  COG_8("8-Tooth Cog", ShapeCategory.COGS),
  COG_10_SOLID("Solid Gear", ShapeCategory.COGS),
  COG_10("10-Tooth Cog", ShapeCategory.COGS),
  COG_12("12-Tooth Cog", ShapeCategory.COGS),
  COG_14("14-Tooth Cog", ShapeCategory.COGS),
  COG_POINTED("Saw Gear", ShapeCategory.COGS),

  // Square stars
  SQUARE_STAR_8("8-Pt Block", ShapeCategory.SQUARE_STARS),
  SQUARE_STAR_6("6-Pt Block", ShapeCategory.SQUARE_STARS),
  SQUARE_CROSS("Block Cross", ShapeCategory.SQUARE_STARS),
  SQUARE_STAR_5("5-Pt Block", ShapeCategory.SQUARE_STARS),
  SQUARE_ASTERISK("Asterisk", ShapeCategory.SQUARE_STARS),

  // Organic shapes
  FLOWER_6("6-Petal", ShapeCategory.ORGANIC),
  FLOWER_5("5-Petal", ShapeCategory.ORGANIC),
  FLOWER_8("8-Petal", ShapeCategory.ORGANIC),
  CLOVER_4("4-Leaf Clover", ShapeCategory.ORGANIC),
  COMPASS_FLOWER("Bloom", ShapeCategory.ORGANIC),

  // Abstract shapes
  PINWHEEL_4("Pinwheel", ShapeCategory.ABSTRACT),
  ASTROID_4("Spark Diamond", ShapeCategory.ABSTRACT),
  SPLIT_CAPSULE("Split Pill", ShapeCategory.ABSTRACT),
  ANGLE_CAPSULE("Angle Pill", ShapeCategory.ABSTRACT),
  PARALLELOGRAM_PILL("Twin Slant", ShapeCategory.ABSTRACT),
  PINCHED_STAR_8("Curved Star", ShapeCategory.ABSTRACT),

  // Illustrator Line Tools
  ARC_LINE("Arc", ShapeCategory.BASIC_SHAPES),
  SPIRAL_LINE("Spiral", ShapeCategory.BASIC_SHAPES),
  RECT_GRID("Rectangular Grid", ShapeCategory.BASIC_SHAPES),
  POLAR_GRID("Polar Grid", ShapeCategory.BASIC_SHAPES);

  val isLine: Boolean
    get() = this == LINE || this == DASHED_LINE || this == DOTTED_LINE

  val isStrokeOnlyLineTool: Boolean
    get() =
      isLine ||
        this == ARC_LINE ||
        this == SPIRAL_LINE ||
        this == RECT_GRID ||
        this == POLAR_GRID

  val isCornerRoundable: Boolean
    get() = !isStrokeOnlyLineTool && this != CIRCLE && this != OVAL && this != PILL && this != RING
}

enum class ElementBlendMode(val label: String, val group: String) {
  NORMAL("Normal", "Normal"),
  DARKEN("Darken", "Darken"),
  MULTIPLY("Multiply", "Darken"),
  COLOR_BURN("Color Burn", "Darken"),
  LINEAR_BURN("Linear Burn", "Darken"),
  DARKER_COLOR("Darker Color", "Darken"),
  LIGHTEN("Lighten", "Lighten"),
  SCREEN("Screen", "Lighten"),
  COLOR_DODGE("Color Dodge", "Lighten"),
  LINEAR_DODGE("Linear Dodge", "Lighten"),
  LIGHTER_COLOR("Lighter Color", "Lighten"),
  OVERLAY("Overlay", "Contrast"),
  SOFT_LIGHT("Soft Light", "Contrast"),
  HARD_LIGHT("Hard Light", "Contrast"),
  VIVID_LIGHT("Vivid Light", "Contrast"),
  LINEAR_LIGHT("Linear Light", "Contrast"),
  PIN_LIGHT("Pin Light", "Contrast"),
  HARD_MIX("Hard Mix", "Contrast"),
  DIFFERENCE("Difference", "Inversion"),
  EXCLUSION("Exclusion", "Inversion"),
  SUBTRACT("Subtract", "Inversion"),
  DIVIDE("Divide", "Inversion"),
  HUE("Hue", "Color"),
  SATURATION("Saturation", "Color"),
  COLOR("Color", "Color"),
  LUMINOSITY("Luminosity", "Color"),
}

enum class CanvasTextAlign(val label: String) {
  LEFT("Left"),
  CENTER("Center"),
  RIGHT("Right"),
  JUSTIFY("Justify"),
}

enum class TextVerticalAnchor(val label: String) {
  TOP("Top"),
  MIDDLE("Middle"),
  BOTTOM("Bottom"),
}

enum class TextPositionMode(val label: String) {
  NORMAL("A2"),
  SUPERSCRIPT("A²"),
  SUBSCRIPT("A₂"),
}

enum class StrokeStyle(val label: String) {
  SOLID("Solid"),
  DASHED("Dashed"),
  SHORT_DASHED("Short Dashed"),
  DOTTED("Dotted"),
}

enum class ElementEffect(val label: String) {
  NONE("None"),
  DROP_SHADOW("Drop"),
  GLOW("Glow"),
  ECHO("Echo"),
  OUTLINE("Outline"),
  BACKGROUND("Background"),
  SPLICE("Splice"),
  HOLLOW("Hollow"),
  NEON("Neon"),
  GLITCH("Glitch"),
  NEON_LIGHTS("Neon Lights"),
  TV_STATIC("TV Static"),
  RETRO_70S("70s"),
  SCI_FI("Sci-Fi"),
  SCREENPRINT("Screenprint"),
  WESTERN("Western"),
  GRAFFITI("Graffiti"),
  BUBBLE("Bubble"),
  AEROBICS("Aerobics"),
  ARCADE("Arcade"),
  COSMIC("Cosmic"),
  PIXEL("Pixel"),
  // Shape Advanced Effects
  RADIOACTIVE("Radioactive"),
  RETRO("Retro"),
  MIDNIGHT("Midnight"),
  MALIBU("Malibu"),
  CHROMA("Chroma"),
  DIGITAL("Digital"),
  AURA("Aura"),
  VHS("VHS"),
  SUNSET("Sunset"),
  METALLIC("Metallic"),
  LASER("Laser");

  val isShapeShadowEffect: Boolean
    get() =
      this == NONE ||
        this == DROP_SHADOW ||
        this == GLOW ||
        this == ECHO ||
        this == GLITCH

  val isShapeAdvancedEffect: Boolean
    get() =
      this == RADIOACTIVE ||
        this == RETRO ||
        this == MIDNIGHT ||
        this == MALIBU ||
        this == CHROMA ||
        this == DIGITAL ||
        this == AURA ||
        this == VHS ||
        this == SUNSET ||
        this == METALLIC ||
        this == LASER
}

enum class ElementAnimation(val label: String) {
  NONE("None"),
  FADE("Fade"),
  RISE("Rise"),
  POP("Pop"),
  SLIDE("Slide"),
  PULSE("Pulse"),
}

enum class BrushCategory(val label: String) {
  CALLIGRAPHIC("Calligraphic"),
  ARTISTIC("Artistic"),
  CHARCOAL("Charcoal"),
  BRISTLE("Bristle"),
}

enum class BrushKind(
  val label: String,
  val category: BrushCategory = BrushCategory.CALLIGRAPHIC,
  val widthMultiplier: Float = 1f,
  val defaultNibAngleDeg: Float = 0f,
  val defaultNibRoundnessPct: Float = 100f,
  val defaultAlpha: Float = 1f,
) {
  PEN("Round", BrushCategory.CALLIGRAPHIC, widthMultiplier = 1f, defaultNibAngleDeg = 0f, defaultNibRoundnessPct = 100f),
  CALLIGRAPHIC_FLAT("Flat", BrushCategory.CALLIGRAPHIC, widthMultiplier = 1.6f, defaultNibAngleDeg = 0f, defaultNibRoundnessPct = 28f),
  CALLIGRAPHIC_ANGLED("Italic", BrushCategory.CALLIGRAPHIC, widthMultiplier = 1.8f, defaultNibAngleDeg = -35f, defaultNibRoundnessPct = 24f),
  CALLIGRAPHIC_OVAL("Oval", BrushCategory.CALLIGRAPHIC, widthMultiplier = 1.4f, defaultNibAngleDeg = 30f, defaultNibRoundnessPct = 55f),
  MARKER("Marker", BrushCategory.ARTISTIC, widthMultiplier = 1.8f, defaultNibAngleDeg = -20f, defaultNibRoundnessPct = 40f),
  INK_TAPER("Ink Taper", BrushCategory.ARTISTIC, widthMultiplier = 1.35f, defaultNibAngleDeg = 0f, defaultNibRoundnessPct = 100f),
  HIGHLIGHTER("Highlighter", BrushCategory.ARTISTIC, widthMultiplier = 3.0f, defaultNibAngleDeg = 0f, defaultNibRoundnessPct = 30f, defaultAlpha = 0.42f),
  CHARCOAL_DRY("Dry Charcoal", BrushCategory.CHARCOAL, widthMultiplier = 2.0f, defaultNibAngleDeg = -18f, defaultNibRoundnessPct = 38f, defaultAlpha = 0.88f),
  CHALK_ROUGH("Rough Chalk", BrushCategory.CHARCOAL, widthMultiplier = 2.2f, defaultNibAngleDeg = 0f, defaultNibRoundnessPct = 65f, defaultAlpha = 0.85f),
  BRISTLE_FLAT("Flat Bristle", BrushCategory.BRISTLE, widthMultiplier = 2.0f, defaultNibAngleDeg = -12f, defaultNibRoundnessPct = 22f, defaultAlpha = 0.90f),
  BRISTLE_FAN("Fan Bristle", BrushCategory.BRISTLE, widthMultiplier = 2.6f, defaultNibAngleDeg = 0f, defaultNibRoundnessPct = 18f, defaultAlpha = 0.82f),
}

enum class StudioToolMode(val label: String) {
  SELECT("Select"),
  DIRECT_SELECT("Direct"),
  PEN("Pen"),
  ADD_ANCHOR_POINT("Add Anchor Point"),
  DELETE_ANCHOR_POINT("Delete Anchor Point"),
  ANCHOR_POINT("Anchor Point"),
  CURVATURE("Curvature"),
  TEXT_TOOL("Type"),
  AREA_TYPE_TOOL("Area Type"),
  TYPE_ON_PATH_TOOL("Type on a Path"),
  VERTICAL_TYPE_TOOL("Vertical Type"),
  VERTICAL_AREA_TYPE_TOOL("Vertical Area Type"),
  VERTICAL_TYPE_ON_PATH_TOOL("Vertical Type on Path"),
  TOUCH_TYPE_TOOL("Touch Type"),
  LINE_TOOL("Line"),
  SHAPE_TOOL("Shape"),
  PAINT_BRUSH("Paint"),
  PENCIL("Pencil"),
  ERASER("Eraser"),
  ROTATE_TOOL("Rotate"),
  REFLECT_TOOL("Reflect"),
  STICKY_NOTE("Note"),
  GRADIENT_TOOL("Gradient"),
  FILL_TOOL("Fill"),
  RULER_TOOL("Rulers"),
  HAND_PAN("Hand"),
  TABLE_TOOL("Table"),
  MAGIC_WAND("Magic Wand"),
  WIDTH_TOOL("Width"),
  WARP_TOOL("Warp"),
  TWIRL_TOOL("Twirl"),
  PUCKER_TOOL("Pucker"),
  BLOAT_TOOL("Bloat"),
  SCALLOP_TOOL("Scallop"),
  CRYSTALLIZE_TOOL("Crystallize"),
  WRINKLE_TOOL("Wrinkle"),
  SHAPE_BUILDER("Shape Builder"),
  EYEDROPPER("Eyedropper");

  val isLiquifyTool: Boolean
    get() =
      this == WARP_TOOL ||
        this == TWIRL_TOOL ||
        this == PUCKER_TOOL ||
        this == BLOAT_TOOL ||
        this == SCALLOP_TOOL ||
        this == CRYSTALLIZE_TOOL ||
        this == WRINKLE_TOOL

  val isPenFamilyTool: Boolean
    get() =
      this == PEN ||
        this == ADD_ANCHOR_POINT ||
        this == DELETE_ANCHOR_POINT ||
        this == ANCHOR_POINT

  val isAnchorEditTool: Boolean
    get() =
      this == ADD_ANCHOR_POINT ||
        this == DELETE_ANCHOR_POINT ||
        this == ANCHOR_POINT

  val isTypeFamilyTool: Boolean
    get() =
      this == TEXT_TOOL ||
        this == AREA_TYPE_TOOL ||
        this == TYPE_ON_PATH_TOOL ||
        this == VERTICAL_TYPE_TOOL ||
        this == VERTICAL_AREA_TYPE_TOOL ||
        this == VERTICAL_TYPE_ON_PATH_TOOL ||
        this == TOUCH_TYPE_TOOL

  val isWarpFamilyTool: Boolean
    get() = this == WIDTH_TOOL || isLiquifyTool
}

enum class ExportFormat(
  val extension: String,
  val mimeType: String,
  val title: String,
  val subtitle: String,
  val isSuggested: Boolean = false,
) {
  PNG("png", "image/png", "PNG", "Lossless high-resolution image", isSuggested = true),
  JPG("jpg", "image/jpeg", "JPG", "Max quality photo & print image"),
  PDF("pdf", "application/pdf", "PDF", "Crisp vector document for printing"),
  SVG("svg", "image/svg+xml", "SVG", "Editable vector (Adobe Illustrator ready)"),
  EPS("eps", "application/postscript", "EPS", "Editable PostScript vector (Illustrator ready)"),
}

enum class ExportQualityOption(val label: String, val qualityPercent: Int) {
  COMPRESS("Compress", 78),
  HIGH("High", 100),
  LIMIT_SIZE("Limit size", 88),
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
  val familyGroupName: String = displayName.replace(" (বাংলা)", "").trim(),
  val variantLabel: String? = null,
  val showInBanglaTab: Boolean = isBangla,
) {
  val fontFamily: FontFamily by lazy { FontFamily(Font(resId)) }
  val shortDisplayName: String get() = displayName.replace(" (বাংলা)", "").trim()
}

@Immutable
data class FontFamilyGroup(
  val groupName: String,
  val primary: FontOption,
  val variants: List<FontOption>,
) {
  val isBangla: Boolean get() = primary.isBangla
  val showInBanglaTab: Boolean get() = variants.any { it.showInBanglaTab }
  val isMultiVariant: Boolean get() = variants.size > 1
}

@Immutable
data class CustomFontEntry(
  val key: String,
  val displayName: String,
  val filePath: String,
  val isBangla: Boolean = false,
)

object StudioFonts {
  const val CUSTOM_FONT_PREFIX = "custom_file:"
  private val customComposeCache = java.util.concurrent.ConcurrentHashMap<String, FontFamily>()
  private val customTypefaceCache = java.util.concurrent.ConcurrentHashMap<String, android.graphics.Typeface>()

  val all: List<FontOption> =
    listOf(
      // Newly added / featured English & multi-script fonts
      FontOption("bbh_hegarty", "BBH Hegarty", R.font.bbh_hegarty),
      FontOption("climate_crisis", "Climate Crisis", R.font.climate_crisis),
      FontOption("bodoni_moda_sc", "Bodoni Moda SC", R.font.bodoni_moda_sc),
      FontOption("bodoni_moda", "Bodoni Moda", R.font.bodoni_moda),
      FontOption("anton", "Anton", R.font.anton),
      FontOption("google_sans_flex_24pt_bold", "Google Sans Flex 24pt Bold", R.font.google_sans_flex_24pt_bold),
      FontOption("gotham_condensed_bold", "Gotham Condensed Bold", R.font.gotham_condensed_bold),
      // Nirmala UI (3 variants, supports both Latin & Bangla)
      FontOption(
        key = "nirmala_ui_semilight",
        displayName = "Nirmala UI Semilight",
        resId = R.font.nirmala_ui_semilight,
        familyGroupName = "Nirmala UI",
        variantLabel = "Semilight",
        showInBanglaTab = true,
      ),
      FontOption(
        key = "nirmala_ui",
        displayName = "Nirmala UI Regular",
        resId = R.font.nirmala_ui,
        familyGroupName = "Nirmala UI",
        variantLabel = "Regular",
        showInBanglaTab = true,
      ),
      FontOption(
        key = "nirmala_ui_bold",
        displayName = "Nirmala UI Bold",
        resId = R.font.nirmala_ui_bold,
        familyGroupName = "Nirmala UI",
        variantLabel = "Bold",
        showInBanglaTab = true,
      ),
      // Montserrat (10 requested weights & italics)
      FontOption("montserrat_light", "Montserrat Light", R.font.montserrat_light, familyGroupName = "Montserrat", variantLabel = "Light"),
      FontOption("montserrat", "Montserrat Regular", R.font.montserrat, familyGroupName = "Montserrat", variantLabel = "Regular"),
      FontOption("montserrat_medium", "Montserrat Medium", R.font.montserrat_medium, familyGroupName = "Montserrat", variantLabel = "Medium"),
      FontOption("montserrat_semibold", "Montserrat SemiBold", R.font.montserrat_semibold, familyGroupName = "Montserrat", variantLabel = "SemiBold"),
      FontOption("montserrat_bold", "Montserrat Bold", R.font.montserrat_bold, familyGroupName = "Montserrat", variantLabel = "Bold"),
      FontOption("montserrat_extrabold", "Montserrat ExtraBold", R.font.montserrat_extrabold, familyGroupName = "Montserrat", variantLabel = "ExtraBold"),
      FontOption("montserrat_black", "Montserrat Black", R.font.montserrat_black, familyGroupName = "Montserrat", variantLabel = "Black"),
      FontOption("montserrat_light_italic", "Montserrat Light Italic", R.font.montserrat_light_italic, familyGroupName = "Montserrat", variantLabel = "Light Italic"),
      FontOption("montserrat_italic", "Montserrat Italic", R.font.montserrat_italic, familyGroupName = "Montserrat", variantLabel = "Italic"),
      FontOption("montserrat_bold_italic", "Montserrat Bold Italic", R.font.montserrat_bold_italic, familyGroupName = "Montserrat", variantLabel = "Bold Italic"),
      // Poppins (3 variants)
      FontOption("poppins", "Poppins Regular", R.font.poppins, familyGroupName = "Poppins", variantLabel = "Regular"),
      FontOption("poppins_medium", "Poppins Medium", R.font.poppins_medium, familyGroupName = "Poppins", variantLabel = "Medium"),
      FontOption("poppins_bold", "Poppins Bold", R.font.poppins_bold, familyGroupName = "Poppins", variantLabel = "Bold"),
      // Existing Studio English fonts
      FontOption("plus_jakarta_sans", "Plus Jakarta Sans", R.font.plus_jakarta_sans),
      FontOption("space_grotesk", "Space Grotesk", R.font.space_grotesk),
      FontOption("inter", "Inter", R.font.inter),
      FontOption("playfair_display", "Playfair Display", R.font.playfair_display),
      FontOption("oswald", "Oswald", R.font.oswald),
      FontOption("lora", "Lora", R.font.lora),
      FontOption("pacifico", "Pacifico", R.font.pacifico),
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
      // Bangla / Bengali fonts (requested multi-variant & classic families first)
      FontOption(
        key = "hind_siliguri_fahim_light",
        displayName = "Hind Siliguri Fixed By Fahim Light (বাংলা)",
        resId = R.font.hind_siliguri_fahim_light,
        isBangla = true,
        familyGroupName = "Hind Siliguri Fixed By Fahim",
        variantLabel = "Light",
      ),
      FontOption(
        key = "hind_siliguri_fahim_regular",
        displayName = "Hind Siliguri Fixed By Fahim Regular (বাংলা)",
        resId = R.font.hind_siliguri_fahim_regular,
        isBangla = true,
        familyGroupName = "Hind Siliguri Fixed By Fahim",
        variantLabel = "Regular",
      ),
      FontOption(
        key = "hind_siliguri_fahim_medium",
        displayName = "Hind Siliguri Fixed By Fahim Medium (বাংলা)",
        resId = R.font.hind_siliguri_fahim_medium,
        isBangla = true,
        familyGroupName = "Hind Siliguri Fixed By Fahim",
        variantLabel = "Medium",
      ),
      FontOption(
        key = "hind_siliguri_fahim_semibold",
        displayName = "Hind Siliguri Fixed By Fahim SemiBold (বাংলা)",
        resId = R.font.hind_siliguri_fahim_semibold,
        isBangla = true,
        familyGroupName = "Hind Siliguri Fixed By Fahim",
        variantLabel = "SemiBold",
      ),
      FontOption(
        key = "hind_siliguri_fahim_bold",
        displayName = "Hind Siliguri Fixed By Fahim Bold (বাংলা)",
        resId = R.font.hind_siliguri_fahim_bold,
        isBangla = true,
        familyGroupName = "Hind Siliguri Fixed By Fahim",
        variantLabel = "Bold",
      ),
      FontOption(
        key = "linotype_bengali",
        displayName = "Linotype Bengali Regular (বাংলা)",
        resId = R.font.linotype_bengali,
        isBangla = true,
        familyGroupName = "Linotype Bengali",
        variantLabel = "Regular",
      ),
      FontOption(
        key = "linotype_bengali_medium",
        displayName = "Linotype Bengali Medium (বাংলা)",
        resId = R.font.linotype_bengali_medium,
        isBangla = true,
        familyGroupName = "Linotype Bengali",
        variantLabel = "Medium",
      ),
      FontOption(
        key = "linotype_bengali_bold",
        displayName = "Linotype Bengali Bold (বাংলা)",
        resId = R.font.linotype_bengali_bold,
        isBangla = true,
        familyGroupName = "Linotype Bengali",
        variantLabel = "Bold",
      ),
      FontOption(
        key = "linotype_bengali_black",
        displayName = "Linotype Bengali Black (বাংলা)",
        resId = R.font.linotype_bengali_black,
        isBangla = true,
        familyGroupName = "Linotype Bengali",
        variantLabel = "Black",
      ),
      FontOption(
        key = "li_sabbir_sorolota_unicode",
        displayName = "Li Sabbir Sorolota Unicode Regular (বাংলা)",
        resId = R.font.li_sabbir_sorolota_unicode,
        isBangla = true,
        familyGroupName = "Li Sabbir Sorolota Unicode",
        variantLabel = "Regular",
      ),
      FontOption(
        key = "li_sabbir_sorolota_unicode_italic",
        displayName = "Li Sabbir Sorolota Unicode Italic (বাংলা)",
        resId = R.font.li_sabbir_sorolota_unicode_italic,
        isBangla = true,
        familyGroupName = "Li Sabbir Sorolota Unicode",
        variantLabel = "Italic",
      ),
      FontOption(
        key = "bl_shahid_abu_saeed_unicode",
        displayName = "BL Shahid Abu Saeed Unicode Regular (বাংলা)",
        resId = R.font.bl_shahid_abu_saeed_unicode,
        isBangla = true,
        familyGroupName = "BL Shahid Abu Saeed Unicode",
        variantLabel = "Regular",
      ),
      FontOption(
        key = "bl_shahid_abu_saeed_unicode_italic",
        displayName = "BL Shahid Abu Saeed Unicode Italic (বাংলা)",
        resId = R.font.bl_shahid_abu_saeed_unicode_italic,
        isBangla = true,
        familyGroupName = "BL Shahid Abu Saeed Unicode",
        variantLabel = "Italic",
      ),
      FontOption(
        key = "fn_tabussum_unicode",
        displayName = "FN Tabussum Unicode (বাংলা)",
        resId = R.font.fn_tabussum_unicode,
        isBangla = true,
      ),
      FontOption(
        key = "solaiman_lipi",
        displayName = "Solaiman Lipi Regular (বাংলা)",
        resId = R.font.solaiman_lipi,
        isBangla = true,
        familyGroupName = "Solaiman Lipi",
        variantLabel = "Regular",
      ),
      FontOption(
        key = "solaiman_lipi_bold",
        displayName = "SolaimanLipi-Bold (বাংলা)",
        resId = R.font.solaiman_lipi_bold,
        isBangla = true,
        familyGroupName = "Solaiman Lipi",
        variantLabel = "Bold",
      ),
      FontOption("kalpurush", "Kalpurush (বাংলা)", R.font.kalpurush, isBangla = true),
      FontOption("siyam_rupali", "Siyam Rupali (বাংলা)", R.font.siyam_rupali, isBangla = true),
      FontOption("hind_siliguri", "Hind Siliguri (বাংলা)", R.font.hind_siliguri, isBangla = true),
      FontOption("noto_sans_bengali", "Noto Sans Bengali (বাংলা)", R.font.noto_sans_bengali, isBangla = true),
      FontOption("noto_serif_bengali", "Noto Serif Bengali (বাংলা)", R.font.noto_serif_bengali, isBangla = true),
      FontOption("baloo_da_2", "Baloo Da 2 (বাংলা)", R.font.baloo_da_2, isBangla = true),
      FontOption("tiro_bangla", "Tiro Bangla (বাংলা)", R.font.tiro_bangla, isBangla = true),
      FontOption("atma", "Atma (বাংলা)", R.font.atma, isBangla = true),
      FontOption("galada", "Galada (বাংলা)", R.font.galada, isBangla = true),
      FontOption("mina", "Mina (বাংলা)", R.font.mina, isBangla = true),
      FontOption("lohit_bengali", "Lohit Bengali (বাংলা)", R.font.lohit_bengali, isBangla = true),
      FontOption("bornomala", "Bornomala (বাংলা)", R.font.bornomala, isBangla = true),
      FontOption("bornomala_vintage", "Bornomala Vintage (বাংলা)", R.font.bornomala_vintage, isBangla = true),
      FontOption("ekushey_lal_sabuj", "Ekushey Lal Sabuj (বাংলা)", R.font.ekushey_lal_sabuj, isBangla = true),
      FontOption("adorsho_lipi", "Adorsho Lipi (বাংলা)", R.font.adorsho_lipi, isBangla = true),
      FontOption("charukola", "Charukola (বাংলা)", R.font.charukola, isBangla = true),
      FontOption("ab_shapla", "AB Shapla (বাংলা)", R.font.ab_shapla, isBangla = true),
      FontOption("ekushey_mukto", "Ekushey Mukto (বাংলা)", R.font.ekushey_mukto, isBangla = true),
      FontOption("bensen", "Bensen (বাংলা)", R.font.bensen, isBangla = true),
      FontOption("bensen_handwriting", "Bensen Handwriting (বাংলা)", R.font.bensen_handwriting, isBangla = true),
      FontOption("ekushey_saraswatii", "Ekushey Saraswatii (বাংলা)", R.font.ekushey_saraswatii, isBangla = true),
      FontOption("charu_chandan", "Charu Chandan (বাংলা)", R.font.charu_chandan, isBangla = true),
      FontOption("ekushey_azad", "Ekushey Azad (বাংলা)", R.font.ekushey_azad, isBangla = true),
      FontOption("google_sans", "Google Sans (বাংলা)", R.font.google_sans, isBangla = true),
      FontOption("anek_bangla", "Anek Bangla (বাংলা)", R.font.anek_bangla, isBangla = true),
      FontOption("hoogli", "Hoogli (বাংলা)", R.font.hoogli, isBangla = true),
      FontOption("bornoporichay", "Bornoporichay (বাংলা)", R.font.bornoporichay, isBangla = true),
      FontOption("aikya", "Aikya (বাংলা)", R.font.aikya, isBangla = true),
      FontOption("kalaa", "Kalaa (বাংলা)", R.font.kalaa, isBangla = true),
      FontOption("mukti", "Mukti (বাংলা)", R.font.mukti, isBangla = true),
      FontOption("un_bangla", "UN Bangla (বাংলা)", R.font.un_bangla, isBangla = true),
      FontOption("tuli", "Tuli (বাংলা)", R.font.tuli, isBangla = true),
      FontOption("alkatra", "Alkatra (বাংলা)", R.font.alkatra, isBangla = true),
      FontOption("sapa", "Sapa (বাংলা)", R.font.sapa, isBangla = true),
      FontOption("somoyer_srot", "Somoyer Srot (বাংলা)", R.font.somoyer_srot, isBangla = true),
      FontOption("abu_sayed", "Abu Sayed (বাংলা)", R.font.abu_sayed, isBangla = true),
      FontOption("hadi", "Hadi (বাংলা)", R.font.hadi, isBangla = true),
      FontOption("hadi_rounded", "Hadi Rounded (বাংলা)", R.font.hadi_rounded, isBangla = true),
      FontOption("nilima", "Nilima (বাংলা)", R.font.nilima, isBangla = true),
      FontOption("ekush", "Ekush (বাংলা)", R.font.ekush, isBangla = true),
      FontOption("ekushey_aloucik", "Ekushey Aloucik (বাংলা)", R.font.ekushey_aloucik, isBangla = true),
    )

  fun find(key: String): FontOption = all.firstOrNull { it.key == key } ?: all.first()

  fun groupFamilies(options: List<FontOption> = all): List<FontFamilyGroup> {
    val grouped = LinkedHashMap<String, MutableList<FontOption>>()
    for (opt in options) {
      grouped.getOrPut(opt.familyGroupName) { mutableListOf() }.add(opt)
    }
    return grouped.map { (groupName, list) ->
      val primary = list.firstOrNull { it.variantLabel.equals("Regular", ignoreCase = true) } ?: list.first()
      FontFamilyGroup(
        groupName = groupName,
        primary = primary,
        variants = list,
      )
    }
  }

  fun customFontsDir(context: android.content.Context): java.io.File =
    java.io.File(context.filesDir, "custom_fonts").apply { mkdirs() }

  fun customFontKeyForFile(fileName: String): String = "$CUSTOM_FONT_PREFIX$fileName"

  fun listCustomFonts(context: android.content.Context): List<CustomFontEntry> {
    val dir = customFontsDir(context)
    return dir.listFiles()
      ?.filter { file ->
        file.isFile && (
          file.extension.equals("ttf", true) ||
            file.extension.equals("otf", true) ||
            file.extension.equals("ttc", true)
        )
      }
      ?.sortedByDescending { it.lastModified() }
      ?.map { file ->
        val isBangla = file.name.startsWith("bn__")
        val rawTitle =
          file.nameWithoutExtension
            .replace(Regex("^(bn__|en__)"), "")
            .replace(Regex("_[0-9]{10,}$"), "")
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .ifBlank { "Custom Font" }
        CustomFontEntry(
          key = customFontKeyForFile(file.name),
          displayName = rawTitle,
          filePath = file.absolutePath,
          isBangla = isBangla,
        )
      }
      .orEmpty()
  }

  fun displayNameForKey(context: android.content.Context, key: String): String {
    if (key.startsWith(CUSTOM_FONT_PREFIX)) {
      val name = key.removePrefix(CUSTOM_FONT_PREFIX).substringBeforeLast('.')
        .replace(Regex("^(bn__|en__)"), "")
        .replace(Regex("_[0-9]{10,}$"), "")
        .replace('_', ' ')
        .replace('-', ' ')
        .trim()
      if (name.isNotBlank()) return name
    }
    return find(key).displayName
  }

  fun resolveComposeFontFamily(context: android.content.Context, key: String): FontFamily {
    if (key.startsWith(CUSTOM_FONT_PREFIX)) {
      customComposeCache[key]?.let { return it }
      val fileName = key.removePrefix(CUSTOM_FONT_PREFIX)
      val file = java.io.File(customFontsDir(context), fileName)
      if (file.exists() && file.length() > 0L) {
        val loaded =
          try {
            FontFamily(Font(file))
          } catch (_: Exception) {
            null
          }
        if (loaded != null) {
          customComposeCache[key] = loaded
          return loaded
        }
      }
    }
    return find(key).fontFamily
  }

  private val bundledTypefaceCache = android.util.LruCache<Int, android.graphics.Typeface>(64)

  fun trimCaches() {
    bundledTypefaceCache.evictAll()
    customTypefaceCache.clear()
  }

  fun resolveAndroidTypeface(context: android.content.Context, key: String): android.graphics.Typeface {
    if (key.startsWith(CUSTOM_FONT_PREFIX)) {
      customTypefaceCache[key]?.let { return it }
      val fileName = key.removePrefix(CUSTOM_FONT_PREFIX)
      val file = java.io.File(customFontsDir(context), fileName)
      if (file.exists() && file.length() > 0L) {
        val loaded =
          try {
            android.graphics.Typeface.createFromFile(file)
          } catch (_: Exception) {
            null
          }
        if (loaded != null) {
          customTypefaceCache[key] = loaded
          return loaded
        }
      }
    }
    val opt = find(key)
    bundledTypefaceCache.get(opt.resId)?.let { return it }
    val resolved =
      try {
        androidx.core.content.res.ResourcesCompat.getFont(context, opt.resId) ?: android.graphics.Typeface.DEFAULT
      } catch (_: Exception) {
        android.graphics.Typeface.DEFAULT
      }
    bundledTypefaceCache.put(opt.resId, resolved)
    return resolved
  }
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
data class CharTransform(
  val scaleX: Float = 1f,
  val scaleY: Float = 1f,
  val offsetXEm: Float = 0f,
  val offsetYEm: Float = 0f,
  val rotationDeg: Float = 0f,
) {
  val isIdentity: Boolean
    get() =
      kotlin.math.abs(scaleX - 1f) < 0.005f &&
        kotlin.math.abs(scaleY - 1f) < 0.005f &&
        kotlin.math.abs(offsetXEm) < 0.005f &&
        kotlin.math.abs(offsetYEm) < 0.005f &&
        kotlin.math.abs(rotationDeg) < 0.1f
}

@Immutable
data class TextSizeSpan(
  val start: Int,
  val end: Int,
  val fontSizeSp: Float,
)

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
  val fontSizeSpans: List<TextSizeSpan> = emptyList(),
  val colorHex: String = "#0F172A",
  val gradientHexEnd: String? = null,
  val gradientStopsHex: List<String> = emptyList(),
  val gradientStops: List<GradientStop> = emptyList(),
  val gradientVector: List<Float> = emptyList(),
  val gradientType: String = "linear",
  val gradientPoints: List<GradientPoint> = emptyList(),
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
  val bulletGlyph: String = "•",
  val verticalAnchor: TextVerticalAnchor = TextVerticalAnchor.TOP,
  val textPosition: TextPositionMode = TextPositionMode.NORMAL,
  val curveDegrees: Float = 0f,
  val isTextBox: Boolean = false,
  val isVertical: Boolean = false,
  val pathSvgD: String? = null,
  val pathStartOffsetFraction: Float = 0f,
  val isPathClosed: Boolean = false,
  val charTransforms: Map<Int, CharTransform> = emptyMap(),
  val kerningEnabled: Boolean = true,
  val ligaturesEnabled: Boolean = true,
  val effectDirectionDeg: Float = -45f,
  val effectOffset: Float = 20f,
  val effectBlur: Float = 10f,
  val effectTransparency: Float = 30f,
  val effectIntensity: Float = 40f,
  val effectThickness: Float = 50f,
  val effectRoundness: Float = 50f,
  val effectSpread: Float = 50f,
  val effectColorHex: String = "#000000",
  val effectSecondaryColorHex: String = "#00FFFF",
  val stretchX: Float = 1f,
  val stretchY: Float = 1f,
) : CanvasElement {
  val hasCustomPath: Boolean get() = !pathSvgD.isNullOrBlank()
  fun supportsEffectPrimaryColor(): Boolean =
    effect == ElementEffect.DROP_SHADOW ||
      effect == ElementEffect.ECHO ||
      effect == ElementEffect.OUTLINE ||
      effect == ElementEffect.BACKGROUND ||
      effect == ElementEffect.SPLICE ||
      effect == ElementEffect.GLITCH
  fun supportsEffectSecondaryColor(): Boolean = effect == ElementEffect.GLITCH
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
      width = width.coerceAtLeast(8f),
      height = height.coerceAtLeast(8f),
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
    val marker = bulletGlyph.ifBlank { "•" }
    val withList =
      when {
        isBulletList ->
          base.lines().joinToString("\n") { line ->
            if (line.isBlank()) line else "$marker $line"
          }
        isNumberedList ->
          base.lines().mapIndexed { idx, line ->
            if (line.isBlank()) line else "${idx + 1}. $line"
          }.joinToString("\n")
        else -> base
      }
    if (!isVertical) return withList
    val clusters = mutableListOf<String>()
    val iter = java.text.BreakIterator.getCharacterInstance()
    iter.setText(withList)
    var start = iter.first()
    var end = iter.next()
    while (end != java.text.BreakIterator.DONE) {
      val g = withList.substring(start, end)
      if (g != "\n" && g != "\r") {
        clusters += g
      }
      start = end
      end = iter.next()
    }
    return clusters.joinToString("\n")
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
  val fillColorHex: String = "#B4B4B4",
  val gradientHexEnd: String? = null,
  val gradientStopsHex: List<String> = emptyList(),
  val gradientStops: List<GradientStop> = emptyList(),
  val gradientVector: List<Float> = emptyList(),
  val gradientType: String = "linear",
  val gradientPoints: List<GradientPoint> = emptyList(),
  val gradientAngleDeg: Float = 45f,
  val isRadialGradient: Boolean = false,
  val strokeColorHex: String = "#0F172A",
  val strokeWidthDp: Float = 0f,
  val strokeStyle: StrokeStyle = StrokeStyle.SOLID,
  val cornerRadiusDp: Float = 0f,
  val sides: Int = 6,
  val effect: ElementEffect = ElementEffect.NONE,
  val effectDirectionDeg: Float = -45f,
  val effectOffset: Float = 20f,
  val effectBlur: Float = 10f,
  val effectTransparency: Float = 30f,
  val effectIntensity: Float = 40f,
  val effectColorHex: String = "#000000",
  val effectSecondaryColorHex: String = "#00FFFF",
  val labelText: String = "",
  val labelColorHex: String = "#0F172A",
  val labelFontSizeSp: Float = 36f,
  val labelFontFamilyKey: String = "plus_jakarta_sans",
  val labelIsBold: Boolean = true,
  val labelIsItalic: Boolean = false,
  val labelIsUnderline: Boolean = false,
  val labelIsStrikethrough: Boolean = false,
  val isFrame: Boolean = false,
  val frameImagePath: String? = null,
  val frameOriginalImagePath: String? = null,
  val frameUnenhancedImagePath: String? = null,
  val framePreAiEditImagePath: String? = null,
  val frameEnhancedScale: Int = 1,
) : CanvasElement {
  fun supportsEffectPrimaryColor(): Boolean =
    effect in
      setOf(
        ElementEffect.DROP_SHADOW,
        ElementEffect.GLOW,
        ElementEffect.ECHO,
        ElementEffect.GLITCH,
        ElementEffect.NEON,
        ElementEffect.RADIOACTIVE,
        ElementEffect.MIDNIGHT,
        ElementEffect.LASER,
        ElementEffect.AURA,
        ElementEffect.SUNSET,
      )

  fun supportsEffectSecondaryColor(): Boolean = effect == ElementEffect.GLITCH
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
      ShapeKind.STAR -> TightShapeGeometry.starNodes(sides.coerceIn(4, 12), 0.42f)
      ShapeKind.STAR_4 -> TightShapeGeometry.starNodes(4, 0.36f)
      ShapeKind.STAR_8 -> TightShapeGeometry.starNodes(8, 0.46f)
      ShapeKind.BURST -> TightShapeGeometry.starNodes(14, 0.68f)
      ShapeKind.CROSS -> listOf(
        VectorAnchorNode(0.34f, 0f), VectorAnchorNode(0.66f, 0f),
        VectorAnchorNode(0.66f, 0.34f), VectorAnchorNode(1f, 0.34f),
        VectorAnchorNode(1f, 0.66f), VectorAnchorNode(0.66f, 0.66f),
        VectorAnchorNode(0.66f, 1f), VectorAnchorNode(0.34f, 1f),
        VectorAnchorNode(0.34f, 0.66f), VectorAnchorNode(0f, 0.66f),
        VectorAnchorNode(0f, 0.34f), VectorAnchorNode(0.34f, 0.34f),
      )
      ShapeKind.SHIELD -> listOf(
        VectorAnchorNode(0.5f, 0f),
        VectorAnchorNode(1f, 0.16f),
        VectorAnchorNode(0.5f, 1f, handleInDx = 0.26f, handleInDy = -0.16f, handleOutDx = -0.26f, handleOutDy = -0.16f),
        VectorAnchorNode(0f, 0.16f, handleOutDx = 0f, handleOutDy = 0.42f),
      )
      ShapeKind.HEART -> TightShapeGeometry.heartNodes
      ShapeKind.WAVE -> TightShapeGeometry.waveNodes
      ShapeKind.ARCH -> listOf(
        VectorAnchorNode(0f, 1f),
        VectorAnchorNode(0f, 0.45f, handleOutDx = 0f, handleOutDy = -0.25f, isSmooth = true),
        VectorAnchorNode(0.5f, 0f, handleInDx = -0.28f, handleInDy = 0f, handleOutDx = 0.28f, handleOutDy = 0f, isSmooth = true),
        VectorAnchorNode(1f, 0.45f, handleInDx = 0f, handleInDy = -0.25f, isSmooth = true),
        VectorAnchorNode(1f, 1f),
      )
      ShapeKind.SEMICIRCLE -> listOf(
        VectorAnchorNode(0f, 1f, handleOutDx = 0f, handleOutDy = -0.55f, isSmooth = true),
        VectorAnchorNode(0.5f, 0f, handleInDx = -0.28f, handleInDy = 0f, handleOutDx = 0.28f, handleOutDy = 0f, isSmooth = true),
        VectorAnchorNode(1f, 1f, handleInDx = 0f, handleInDy = -0.55f, isSmooth = true),
      )
      ShapeKind.CLOUD -> listOf(
        VectorAnchorNode(0f, 0.66f, isSmooth = true),
        VectorAnchorNode(0.22f, 0.32f, isSmooth = true),
        VectorAnchorNode(0.46f, 0f, isSmooth = true),
        VectorAnchorNode(0.77f, 0.24f, isSmooth = true),
        VectorAnchorNode(1f, 0.62f, isSmooth = true),
        VectorAnchorNode(0.82f, 1f),
        VectorAnchorNode(0.18f, 1f),
      )
      ShapeKind.LINE,
      ShapeKind.DASHED_LINE,
      ShapeKind.DOTTED_LINE -> listOf(
        VectorAnchorNode(0f, 0.5f),
        VectorAnchorNode(1f, 0.5f),
      )
      ShapeKind.ARC_LINE -> listOf(
        VectorAnchorNode(0.04f, 0.96f, handleOutDx = 0f, handleOutDy = -0.52f, isSmooth = true),
        VectorAnchorNode(0.96f, 0.04f, handleInDx = -0.52f, handleInDy = 0f, isSmooth = true),
      )
      ShapeKind.SPIRAL_LINE -> List(36) { i ->
        val t = i / 35f
        val angle = -kotlin.math.PI / 2.0 + t * 3.0 * 2.0 * kotlin.math.PI
        val r = 0.48 * t
        VectorAnchorNode(
          xFraction = 0.5f + (r * kotlin.math.cos(angle)).toFloat(),
          yFraction = 0.5f + (r * kotlin.math.sin(angle)).toFloat(),
          isSmooth = true,
        )
      }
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
        VectorAnchorNode(0.25f, 0f),
        VectorAnchorNode(0.25f, 0.32f),
        VectorAnchorNode(0.75f, 0.32f),
        VectorAnchorNode(0.75f, 0f),
        VectorAnchorNode(1f, 0.5f),
        VectorAnchorNode(0.75f, 1f),
        VectorAnchorNode(0.75f, 0.68f),
        VectorAnchorNode(0.25f, 0.68f),
        VectorAnchorNode(0.25f, 1f),
      )
      ShapeKind.CHEVRON -> listOf(
        VectorAnchorNode(0f, 0f),
        VectorAnchorNode(0.62f, 0f),
        VectorAnchorNode(1f, 0.5f),
        VectorAnchorNode(0.62f, 1f),
        VectorAnchorNode(0f, 1f),
        VectorAnchorNode(0.38f, 0.5f),
      )
      else -> ShapeGeometry.vectorNodesFor(shapeKind, sides)
    }
  }

  private fun polygonNodes(n: Int): List<VectorAnchorNode> = TightShapeGeometry.polygonNodes(n)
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
  val cornerRadiusDp: Float = 0f,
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
  val nibAngleDeg: Float = 0f,
  val nibRoundnessPct: Float = 100f,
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
data class WidthProfilePoint(
  val t: Float,
  val widthScale: Float = 1f,
)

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
  val gradientStops: List<GradientStop> = emptyList(),
  val gradientVector: List<Float> = emptyList(),
  val gradientType: String = "linear",
  val gradientPoints: List<GradientPoint> = emptyList(),
  val gradientAngleDeg: Float = 45f,
  val isRadialGradient: Boolean = false,
  val strokeColorHex: String = "#0F172A",
  val strokeWidthDp: Float = 4f,
  val strokeStyle: StrokeStyle = StrokeStyle.SOLID,
  val effect: ElementEffect = ElementEffect.NONE,
  val compoundSvgPath: String? = null,
  val widthProfile: List<WidthProfilePoint> = emptyList(),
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
  val gradientStops: List<GradientStop> = emptyList(),
  val gradientVector: List<Float> = emptyList(),
  val gradientType: String = "linear",
  val gradientPoints: List<GradientPoint> = emptyList(),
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

object TightShapeGeometry {

  fun polygonFractions(sides: Int): List<Pair<Float, Float>> {
    val n = sides.coerceAtLeast(3)
    val raw =
      (0 until n).map { i ->
        val angle = -kotlin.math.PI / 2.0 + i * 2.0 * kotlin.math.PI / n
        kotlin.math.cos(angle).toFloat() to kotlin.math.sin(angle).toFloat()
      }
    return normalizePairs(raw)
  }

  fun starFractions(points: Int, innerRatio: Float): List<Pair<Float, Float>> {
    val p = points.coerceAtLeast(3)
    val raw =
      (0 until p * 2).map { i ->
        val angle = -kotlin.math.PI / 2.0 + i * kotlin.math.PI / p
        val r = if (i % 2 == 0) 1f else innerRatio
        (r * kotlin.math.cos(angle)).toFloat() to (r * kotlin.math.sin(angle)).toFloat()
      }
    return normalizePairs(raw)
  }

  private fun normalizePairs(raw: List<Pair<Float, Float>>): List<Pair<Float, Float>> {
    if (raw.isEmpty()) return raw
    val minX = raw.minOf { it.first }
    val maxX = raw.maxOf { it.first }
    val minY = raw.minOf { it.second }
    val maxY = raw.maxOf { it.second }
    val spanX = (maxX - minX).takeIf { it > 1e-5f } ?: 1f
    val spanY = (maxY - minY).takeIf { it > 1e-5f } ?: 1f
    return raw.map { (x, y) -> ((x - minX) / spanX) to ((y - minY) / spanY) }
  }

  fun polygonNodes(sides: Int): List<VectorAnchorNode> =
    polygonFractions(sides).map { (fx, fy) -> VectorAnchorNode(xFraction = fx, yFraction = fy) }

  fun starNodes(points: Int, innerRatio: Float): List<VectorAnchorNode> =
    starFractions(points, innerRatio).map { (fx, fy) -> VectorAnchorNode(xFraction = fx, yFraction = fy) }

  val heartNodes: List<VectorAnchorNode> by lazy {
    val raw =
      listOf(
        VectorAnchorNode(
          xFraction = 0.5f,
          yFraction = 0.26f,
          handleInDx = 0f,
          handleInDy = -0.22f,
          handleOutDx = 0f,
          handleOutDy = -0.22f,
          isSmooth = false,
        ),
        VectorAnchorNode(
          xFraction = 0.06f,
          yFraction = 0.36f,
          handleInDx = 0.04f,
          handleInDy = -0.34f,
          handleOutDx = -0.04f,
          handleOutDy = 0.26f,
          isSmooth = true,
        ),
        VectorAnchorNode(
          xFraction = 0.5f,
          yFraction = 0.96f,
          handleInDx = -0.18f,
          handleInDy = -0.14f,
          handleOutDx = 0.18f,
          handleOutDy = -0.14f,
          isSmooth = false,
        ),
        VectorAnchorNode(
          xFraction = 0.94f,
          yFraction = 0.36f,
          handleInDx = 0.04f,
          handleInDy = 0.26f,
          handleOutDx = -0.04f,
          handleOutDy = -0.34f,
          isSmooth = true,
        ),
      )
    normalizeNodesTightly(raw, isClosed = true)
  }

  val waveNodes: List<VectorAnchorNode> by lazy {
    val raw =
      listOf(
        VectorAnchorNode(
          xFraction = 0f,
          yFraction = 0.45f,
          handleOutDx = 0.28f,
          handleOutDy = -0.45f,
        ),
        VectorAnchorNode(
          xFraction = 1f,
          yFraction = 0.35f,
          handleInDx = -0.35f,
          handleInDy = 0.50f,
        ),
        VectorAnchorNode(xFraction = 1f, yFraction = 1f),
        VectorAnchorNode(xFraction = 0f, yFraction = 1f),
      )
    normalizeNodesTightly(raw, isClosed = true)
  }

  /**
   * Computes exact tight [minX, minY, maxX, maxY] for arbitrary anchor nodes + cubic Bezier handles
   * using analytical cubic derivative extrema plus quartile fallback samples.
   */
  fun computeTightAnchorBounds(nodes: List<VectorAnchorNode>, isClosed: Boolean): FloatArray {
    if (nodes.isEmpty()) return floatArrayOf(0f, 0f, 0f, 0f)
    var minX = Float.POSITIVE_INFINITY
    var minY = Float.POSITIVE_INFINITY
    var maxX = Float.NEGATIVE_INFINITY
    var maxY = Float.NEGATIVE_INFINITY

    fun include(x: Float, y: Float) {
      if (x < minX) minX = x
      if (x > maxX) maxX = x
      if (y < minY) minY = y
      if (y > maxY) maxY = y
    }

    nodes.forEach { include(it.xFraction, it.yFraction) }
    val segCount = if (isClosed && nodes.size >= 2) nodes.size else nodes.size - 1
    for (i in 0 until segCount) {
      val p0 = nodes[i]
      val p1 = nodes[(i + 1) % nodes.size]
      val hasHandles =
        p0.handleOutDx != 0f || p0.handleOutDy != 0f || p1.handleInDx != 0f || p1.handleInDy != 0f
      if (!hasHandles) continue

      val x0 = p0.xFraction
      val y0 = p0.yFraction
      val x1 = p0.xFraction + p0.handleOutDx
      val y1 = p0.yFraction + p0.handleOutDy
      val x2 = p1.xFraction + p1.handleInDx
      val y2 = p1.yFraction + p1.handleInDy
      val x3 = p1.xFraction
      val y3 = p1.yFraction

      val ts = mutableListOf(0.25f, 0.5f, 0.75f)
      addCubicExtremaT(x0, x1, x2, x3, ts)
      addCubicExtremaT(y0, y1, y2, y3, ts)
      for (t in ts) {
        if (t > 0f && t < 1f) {
          include(evalCubic(x0, x1, x2, x3, t), evalCubic(y0, y1, y2, y3, t))
        }
      }
    }
    return floatArrayOf(minX, minY, maxX, maxY)
  }

  fun normalizeNodesTightly(nodes: List<VectorAnchorNode>, isClosed: Boolean): List<VectorAnchorNode> {
    val b = computeTightAnchorBounds(nodes, isClosed)
    val spanX = (b[2] - b[0]).takeIf { it > 1e-5f } ?: 1f
    val spanY = (b[3] - b[1]).takeIf { it > 1e-5f } ?: 1f
    return nodes.map { n ->
      n.copy(
        xFraction = (n.xFraction - b[0]) / spanX,
        yFraction = (n.yFraction - b[1]) / spanY,
        handleInDx = n.handleInDx / spanX,
        handleInDy = n.handleInDy / spanY,
        handleOutDx = n.handleOutDx / spanX,
        handleOutDy = n.handleOutDy / spanY,
      )
    }
  }

  private fun evalCubic(v0: Float, v1: Float, v2: Float, v3: Float, t: Float): Float {
    val u = 1f - t
    return u * u * u * v0 + 3f * u * u * t * v1 + 3f * u * t * t * v2 + t * t * t * v3
  }

  private fun addCubicExtremaT(v0: Float, v1: Float, v2: Float, v3: Float, out: MutableList<Float>) {
    val a = -v0 + 3f * v1 - 3f * v2 + v3
    val b = 2f * (v0 - 2f * v1 + v2)
    val c = v1 - v0
    if (kotlin.math.abs(a) < 1e-6f) {
      if (kotlin.math.abs(b) > 1e-6f) {
        val t = -c / b
        if (t > 0f && t < 1f) out.add(t)
      }
      return
    }
    val disc = b * b - 4f * a * c
    if (disc < 0f) return
    val sqrtD = kotlin.math.sqrt(disc)
    val t1 = (-b + sqrtD) / (2f * a)
    val t2 = (-b - sqrtD) / (2f * a)
    if (t1 > 0f && t1 < 1f) out.add(t1)
    if (t2 > 0f && t2 < 1f) out.add(t2)
  }
}

@Immutable
data class GradientStop(
  val offset: Float = 0f,
  val colorHex: String = "#000000",
  val alpha: Float = 100f,
  val midpoint: Float = 0.5f,
)

@Immutable
data class GradientPoint(
  val x: Float = 0.5f,
  val y: Float = 0.5f,
  val colorHex: String = "#FF5F6D",
  val alpha: Float = 100f,
  val radius: Float = 0.7f,
)

