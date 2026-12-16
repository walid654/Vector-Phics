package com.example.data.catalog

import com.example.model.CanvasTextAlign
import com.example.model.DesignPage
import com.example.model.DesignPreset
import com.example.model.ShapeElement
import com.example.model.ShapeKind
import com.example.model.StarterTemplate
import com.example.model.TextElement
import com.example.model.newId

data class FontCombination(
  val id: String,
  val name: String,
  val subtitle: String,
  val createElements: (canvasWidth: Int, canvasHeight: Int) -> List<com.example.model.CanvasElement>,
)

object TemplatesCatalog {
  val presets: List<DesignPreset> =
    listOf(
      DesignPreset("ig_post", "Instagram Post", "Social", 1080, 1080, "#7C3AED"),
      DesignPreset("ig_portrait", "Portrait Post", "Social", 1080, 1350, "#EC4899"),
      DesignPreset("story", "Story Frame", "Social", 1080, 1920, "#FB7185"),
      DesignPreset("fb_post", "Social Banner", "Social", 1200, 630, "#3B82F6"),
      DesignPreset("poster", "Poster", "Print", 1800, 2400, "#10B981"),
      DesignPreset("a4_doc", "Document", "Print", 2480, 3508, "#0F172A"),
      DesignPreset("presentation", "Presentation", "Deck", 1920, 1080, "#6366F1"),
      DesignPreset("flyer", "Flyer", "Print", 1500, 2100, "#06B6D4"),
      DesignPreset("logo", "Logo", "Brand", 500, 500, "#F97316"),
      DesignPreset("biz_card", "Business Card", "Brand", 1050, 600, "#475569"),
    )

  val fontCombinations: List<FontCombination> =
    listOf(
      FontCombination("editorial_serif", "Editorial Serif", "Playfair + Plus Jakarta") { w, h ->
        val cx = w * 0.14f
        val cy = h * 0.35f
        listOf(
          TextElement(
            name = "Display Headline",
            x = cx,
            y = cy,
            width = w * 0.72f,
            height = 140f,
            text = "Autumn Monograph",
            fontFamilyKey = "playfair_display",
            fontSizeSp = (w * 0.068f).coerceIn(32f, 96f),
            colorHex = "#0F172A",
            isBold = true,
            textAlign = CanvasTextAlign.CENTER,
          ),
          TextElement(
            name = "Editorial Subtitle",
            x = cx,
            y = cy + 148f,
            width = w * 0.72f,
            height = 64f,
            text = "CURATED DESIGN EDITION  •  ISSUE 04",
            fontFamilyKey = "plus_jakarta_sans",
            fontSizeSp = (w * 0.024f).coerceIn(16f, 32f),
            colorHex = "#4F46E5",
            isUppercase = true,
            letterSpacingEm = 0.12f,
            textAlign = CanvasTextAlign.CENTER,
          ),
        )
      },
      FontCombination("bold_studio", "Bold Studio", "Bebas Neue + DM Sans") { w, h ->
        val cx = w * 0.12f
        val cy = h * 0.36f
        listOf(
          TextElement(
            name = "Impact Title",
            x = cx,
            y = cy,
            width = w * 0.76f,
            height = 140f,
            text = "CRAFT BEYOND LIMITS",
            fontFamilyKey = "bebas_neue",
            fontSizeSp = (w * 0.085f).coerceIn(36f, 110f),
            colorHex = "#0F172A",
            isUppercase = true,
            letterSpacingEm = 0.05f,
          ),
          TextElement(
            name = "Studio Copy",
            x = cx,
            y = cy + 135f,
            width = w * 0.7f,
            height = 70f,
            text = "Architectural precision meets vibrant creative flow.",
            fontFamilyKey = "dm_sans",
            fontSizeSp = (w * 0.028f).coerceIn(18f, 36f),
            colorHex = "#475569",
          ),
        )
      },
      FontCombination("minimal_mono", "Minimal Mono", "Space Grotesk + JetBrains") { w, h ->
        val cx = w * 0.12f
        val cy = h * 0.36f
        listOf(
          TextElement(
            name = "System Tag",
            x = cx,
            y = cy - 42f,
            width = w * 0.6f,
            height = 44f,
            text = "01 // STUDIO SPEC",
            fontFamilyKey = "jetbrains_mono",
            fontSizeSp = (w * 0.022f).coerceIn(14f, 28f),
            colorHex = "#FB7185",
            isBold = true,
          ),
          TextElement(
            name = "Modern Headline",
            x = cx,
            y = cy,
            width = w * 0.76f,
            height = 130f,
            text = "Modular Geometry",
            fontFamilyKey = "space_grotesk",
            fontSizeSp = (w * 0.064f).coerceIn(30f, 88f),
            colorHex = "#0F172A",
            isBold = true,
          ),
        )
      },
      FontCombination("script_spotlight", "Script Spotlight", "Pacifico + Montserrat") { w, h ->
        val cx = w * 0.14f
        val cy = h * 0.36f
        listOf(
          TextElement(
            name = "Script Accent",
            x = cx,
            y = cy,
            width = w * 0.72f,
            height = 130f,
            text = "Golden Hour",
            fontFamilyKey = "pacifico",
            fontSizeSp = (w * 0.072f).coerceIn(34f, 96f),
            colorHex = "#FB7185",
            textAlign = CanvasTextAlign.CENTER,
          ),
          TextElement(
            name = "Clean Subhead",
            x = cx,
            y = cy + 128f,
            width = w * 0.72f,
            height = 56f,
            text = "WEEKEND STUDIO COLLECTION",
            fontFamilyKey = "montserrat",
            fontSizeSp = (w * 0.024f).coerceIn(16f, 30f),
            colorHex = "#0F172A",
            isBold = true,
            letterSpacingEm = 0.14f,
            textAlign = CanvasTextAlign.CENTER,
          ),
        )
      },
      FontCombination("bangla_editorial", "বাংলা শিরোনাম", "Noto Serif Bengali + Hind Siliguri") { w, h ->
        val cx = w * 0.12f
        val cy = h * 0.34f
        listOf(
          TextElement(
            name = "Bangla Headline",
            x = cx,
            y = cy,
            width = w * 0.76f,
            height = 148f,
            text = "সোনার বাংলা ডিজাইন",
            fontFamilyKey = "noto_serif_bengali",
            fontSizeSp = (w * 0.066f).coerceIn(32f, 92f),
            colorHex = "#0F172A",
            isBold = true,
            textAlign = CanvasTextAlign.CENTER,
          ),
          TextElement(
            name = "Bangla Subtitle",
            x = cx,
            y = cy + 148f,
            width = w * 0.76f,
            height = 68f,
            text = "আধুনিক ভেক্টর ও পোস্টার স্টুডিও",
            fontFamilyKey = "hind_siliguri",
            fontSizeSp = (w * 0.028f).coerceIn(18f, 36f),
            colorHex = "#0D9488",
            textAlign = CanvasTextAlign.CENTER,
          ),
        )
      },
      FontCombination("bangla_modern", "মডার্ন বাংলা", "Baloo Da 2 + Noto Sans Bengali") { w, h ->
        val cx = w * 0.12f
        val cy = h * 0.35f
        listOf(
          TextElement(
            name = "Bangla Display",
            x = cx,
            y = cy,
            width = w * 0.76f,
            height = 142f,
            text = "বিশেষ অফার ৫০% ছাড়",
            fontFamilyKey = "baloo_da_2",
            fontSizeSp = (w * 0.068f).coerceIn(32f, 94f),
            colorHex = "#FFFFFF",
            backgroundColorHex = "#0D9488",
            backgroundCornerRadiusDp = 18f,
            isBold = true,
            textAlign = CanvasTextAlign.CENTER,
          ),
          TextElement(
            name = "Bangla Caption",
            x = cx,
            y = cy + 150f,
            width = w * 0.76f,
            height = 64f,
            text = "সীমিত সময়ের জন্য আপনার পছন্দের কালেকশন",
            fontFamilyKey = "noto_sans_bengali",
            fontSizeSp = (w * 0.026f).coerceIn(16f, 34f),
            colorHex = "#334155",
            textAlign = CanvasTextAlign.CENTER,
          ),
        )
      },
      FontCombination("bangla_calligraphy", "ক্যালিগ্রাফি বাংলা", "Galada + Atma") { w, h ->
        val cx = w * 0.14f
        val cy = h * 0.36f
        listOf(
          TextElement(
            name = "Galada Title",
            x = cx,
            y = cy,
            width = w * 0.72f,
            height = 136f,
            text = "শুভ উৎসব",
            fontFamilyKey = "galada",
            fontSizeSp = (w * 0.078f).coerceIn(36f, 100f),
            colorHex = "#BE123C",
            textAlign = CanvasTextAlign.CENTER,
          ),
          TextElement(
            name = "Atma Tagline",
            x = cx,
            y = cy + 132f,
            width = w * 0.72f,
            height = 60f,
            text = "সৃজনশীল শুভেচ্ছা ও পোস্টার",
            fontFamilyKey = "atma",
            fontSizeSp = (w * 0.028f).coerceIn(18f, 34f),
            colorHex = "#0F172A",
            isBold = true,
            textAlign = CanvasTextAlign.CENTER,
          ),
        )
      },
    )

  val starterTemplates: List<StarterTemplate> =
    listOf(
      StarterTemplate(
        id = "tpl_lumina_summit",
        title = "Lumina Tech Summit",
        category = "Instagram Post",
        presetName = "Instagram Post",
        widthPx = 1080,
        heightPx = 1080,
        accentHex = "#4F46E5",
      ) {
        DesignPage(
          id = newId(),
          name = "Summit Cover",
          backgroundColorHex = "#0F172A",
          elements =
            listOf(
              ShapeElement(
                name = "Indigo Glow Orb",
                x = 620f,
                y = -120f,
                width = 600f,
                height = 600f,
                shapeKind = ShapeKind.CIRCLE,
                fillColorHex = "#4F46E5",
                opacity = 0.88f,
              ),
              ShapeElement(
                name = "Coral Accent Pill",
                x = 96f,
                y = 140f,
                width = 240f,
                height = 54f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#FB7185",
                cornerRadiusDp = 27f,
              ),
              TextElement(
                name = "Date Label",
                x = 114f,
                y = 152f,
                width = 210f,
                height = 36f,
                text = "NOV 14 • SAN FRANCISCO",
                fontFamilyKey = "jetbrains_mono",
                fontSizeSp = 18f,
                colorHex = "#FFFFFF",
                isBold = true,
              ),
              TextElement(
                name = "Summit Headline",
                x = 96f,
                y = 260f,
                width = 860f,
                height = 320f,
                text = "LUMINA\nDESIGN\nSUMMIT",
                fontFamilyKey = "space_grotesk",
                fontSizeSp = 106f,
                colorHex = "#FFFFFF",
                isBold = true,
                lineHeightMultiplier = 1.02f,
              ),
              ShapeElement(
                name = "Bottom Bar",
                x = 96f,
                y = 860f,
                width = 888f,
                height = 110f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#1E293B",
                strokeColorHex = "#4F46E5",
                strokeWidthDp = 3f,
                cornerRadiusDp = 20f,
              ),
              TextElement(
                name = "Speaker Line",
                x = 136f,
                y = 892f,
                width = 800f,
                height = 56f,
                text = "Keynotes on Vector Systems & Spatial Craft",
                fontFamilyKey = "plus_jakarta_sans",
                fontSizeSp = 30f,
                colorHex = "#E2E8F0",
              ),
            ),
        )
      },
      StarterTemplate(
        id = "tpl_kora_espresso",
        title = "Kora Espresso Launch",
        category = "Story",
        presetName = "Story",
        widthPx = 1080,
        heightPx = 1920,
        accentHex = "#F97316",
      ) {
        DesignPage(
          id = newId(),
          name = "Story Frame",
          backgroundColorHex = "#FEF3C7",
          elements =
            listOf(
              ShapeElement(
                name = "Espresso Arch",
                x = 110f,
                y = 240f,
                width = 860f,
                height = 1080f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#FFFBEB",
                strokeColorHex = "#F97316",
                strokeWidthDp = 4f,
                cornerRadiusDp = 44f,
              ),
              ShapeElement(
                name = "Coral Sun",
                x = 390f,
                y = 360f,
                width = 300f,
                height = 300f,
                shapeKind = ShapeKind.CIRCLE,
                fillColorHex = "#FB7185",
              ),
              TextElement(
                name = "Roast Brand",
                x = 160f,
                y = 740f,
                width = 760f,
                height = 190f,
                text = "Kora\nSingle Origin",
                fontFamilyKey = "playfair_display",
                fontSizeSp = 84f,
                colorHex = "#0F172A",
                isBold = true,
                textAlign = CanvasTextAlign.CENTER,
                lineHeightMultiplier = 1.08f,
              ),
              TextElement(
                name = "Tasting Notes",
                x = 180f,
                y = 970f,
                width = 720f,
                height = 120f,
                text = "Roasted cacao • Blood orange • Velvet crema",
                fontFamilyKey = "lora",
                fontSizeSp = 32f,
                colorHex = "#475569",
                isItalic = true,
                textAlign = CanvasTextAlign.CENTER,
              ),
              ShapeElement(
                name = "CTA Pill",
                x = 290f,
                y = 1480f,
                width = 500f,
                height = 104f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#4F46E5",
                cornerRadiusDp = 52f,
              ),
              TextElement(
                name = "CTA Label",
                x = 290f,
                y = 1508f,
                width = 500f,
                height = 60f,
                text = "RESERVE FIRST BATCH",
                fontFamilyKey = "plus_jakarta_sans",
                fontSizeSp = 28f,
                colorHex = "#FFFFFF",
                isBold = true,
                textAlign = CanvasTextAlign.CENTER,
              ),
            ),
        )
      },
      StarterTemplate(
        id = "tpl_solstice_logo",
        title = "Solstice Studio Mark",
        category = "Logo",
        presetName = "Logo",
        widthPx = 500,
        heightPx = 500,
        accentHex = "#4F46E5",
      ) {
        DesignPage(
          id = newId(),
          name = "Logo Mark",
          backgroundColorHex = "#FFFFFF",
          elements =
            listOf(
              ShapeElement(
                name = "Outer Hexagon",
                x = 115f,
                y = 70f,
                width = 270f,
                height = 270f,
                shapeKind = ShapeKind.POLYGON,
                fillColorHex = "#4F46E5",
              ),
              ShapeElement(
                name = "Inner Star",
                x = 175f,
                y = 130f,
                width = 150f,
                height = 150f,
                shapeKind = ShapeKind.STAR,
                fillColorHex = "#FB7185",
              ),
              TextElement(
                name = "Wordmark",
                x = 40f,
                y = 365f,
                width = 420f,
                height = 64f,
                text = "SOLSTICE ATELIER",
                fontFamilyKey = "space_grotesk",
                fontSizeSp = 32f,
                colorHex = "#0F172A",
                isBold = true,
                letterSpacingEm = 0.1f,
                textAlign = CanvasTextAlign.CENTER,
              ),
            ),
        )
      },
      StarterTemplate(
        id = "tpl_pulse_deck",
        title = "Pulse Pitch Deck",
        category = "Presentation",
        presetName = "Presentation",
        widthPx = 1920,
        heightPx = 1080,
        accentHex = "#6366F1",
      ) {
        DesignPage(
          id = newId(),
          name = "Title Slide",
          backgroundColorHex = "#F8FAFC",
          elements =
            listOf(
              ShapeElement(
                name = "Right Feature Block",
                x = 1160f,
                y = 0f,
                width = 760f,
                height = 1080f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#4F46E5",
                cornerRadiusDp = 0f,
              ),
              ShapeElement(
                name = "Coral Diamond",
                x = 1320f,
                y = 300f,
                width = 440f,
                height = 440f,
                rotationDeg = 45f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#FB7185",
                cornerRadiusDp = 36f,
              ),
              TextElement(
                name = "Deck Tag",
                x = 140f,
                y = 220f,
                width = 500f,
                height = 50f,
                text = "Q4 PRODUCT ROADMAP",
                fontFamilyKey = "jetbrains_mono",
                fontSizeSp = 24f,
                colorHex = "#4F46E5",
                isBold = true,
              ),
              TextElement(
                name = "Slide Headline",
                x = 140f,
                y = 300f,
                width = 920f,
                height = 360f,
                text = "Pulse Creative\nEngine 2.0",
                fontFamilyKey = "space_grotesk",
                fontSizeSp = 112f,
                colorHex = "#0F172A",
                isBold = true,
                lineHeightMultiplier = 1.05f,
              ),
              TextElement(
                name = "Slide Summary",
                x = 140f,
                y = 690f,
                width = 860f,
                height = 150f,
                text = "Designing fast, collaborative visual workflows across every screen size.",
                fontFamilyKey = "plus_jakarta_sans",
                fontSizeSp = 36f,
                colorHex = "#475569",
              ),
            ),
        )
      },
      StarterTemplate(
        id = "tpl_verve_card",
        title = "Verve Business Card",
        category = "Business Card",
        presetName = "Business Card",
        widthPx = 1050,
        heightPx = 600,
        accentHex = "#FB7185",
      ) {
        DesignPage(
          id = newId(),
          name = "Front Card",
          backgroundColorHex = "#0F172A",
          elements =
            listOf(
              ShapeElement(
                name = "Side Accent",
                x = 0f,
                y = 0f,
                width = 36f,
                height = 600f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#FB7185",
                cornerRadiusDp = 0f,
              ),
              ShapeElement(
                name = "Monogram Badge",
                x = 780f,
                y = 90f,
                width = 160f,
                height = 160f,
                shapeKind = ShapeKind.CIRCLE,
                fillColorHex = "#4F46E5",
              ),
              TextElement(
                name = "Person Name",
                x = 110f,
                y = 140f,
                width = 620f,
                height = 100f,
                text = "Elena Vance",
                fontFamilyKey = "space_grotesk",
                fontSizeSp = 64f,
                colorHex = "#FFFFFF",
                isBold = true,
              ),
              TextElement(
                name = "Role Title",
                x = 110f,
                y = 235f,
                width = 580f,
                height = 56f,
                text = "PRINCIPAL BRAND ARCHITECT",
                fontFamilyKey = "jetbrains_mono",
                fontSizeSp = 22f,
                colorHex = "#FB7185",
                letterSpacingEm = 0.08f,
              ),
              TextElement(
                name = "Contact Details",
                x = 110f,
                y = 420f,
                width = 800f,
                height = 90f,
                text = "elena@vervestudio.design  •  +1 (415) 555-0194",
                fontFamilyKey = "plus_jakarta_sans",
                fontSizeSp = 26f,
                colorHex = "#CBD5E1",
              ),
            ),
        )
      },
      StarterTemplate(
        id = "tpl_meridian_banner",
        title = "Meridian Wide Post",
        category = "Social Banner",
        presetName = "Social Banner",
        widthPx = 1280,
        heightPx = 720,
        accentHex = "#F43F5E",
      ) {
        DesignPage(
          id = newId(),
          name = "Thumbnail",
          backgroundColorHex = "#4F46E5",
          elements =
            listOf(
              ShapeElement(
                name = "Diagonal Card",
                x = 690f,
                y = -60f,
                width = 680f,
                height = 840f,
                rotationDeg = -8f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#0F172A",
                cornerRadiusDp = 28f,
              ),
              ShapeElement(
                name = "Coral Badge",
                x = 80f,
                y = 90f,
                width = 280f,
                height = 66f,
                shapeKind = ShapeKind.RECTANGLE,
                fillColorHex = "#FB7185",
                cornerRadiusDp = 16f,
              ),
              TextElement(
                name = "Badge Text",
                x = 96f,
                y = 104f,
                width = 248f,
                height = 44f,
                text = "STUDIO WORKFLOW",
                fontFamilyKey = "plus_jakarta_sans",
                fontSizeSp = 22f,
                colorHex = "#FFFFFF",
                isBold = true,
                textAlign = CanvasTextAlign.CENTER,
              ),
              TextElement(
                name = "Big Hook",
                x = 80f,
                y = 200f,
                width = 620f,
                height = 360f,
                text = "BUILD\nBETTER\nSYSTEMS",
                fontFamilyKey = "bebas_neue",
                fontSizeSp = 126f,
                colorHex = "#FFFFFF",
                lineHeightMultiplier = 0.96f,
              ),
              ShapeElement(
                name = "Arrow Callout",
                x = 810f,
                y = 250f,
                width = 280f,
                height = 180f,
                shapeKind = ShapeKind.ARROW,
                fillColorHex = "#FB7185",
              ),
            ),
        )
      },
    )
}
