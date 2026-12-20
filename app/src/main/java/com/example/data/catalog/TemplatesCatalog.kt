package com.example.data.catalog

import com.example.model.CanvasTextAlign
import com.example.model.DesignPage
import com.example.model.DesignPreset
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
    presets.map { preset ->
      StarterTemplate(
        id = "board_${preset.id}",
        title = preset.name,
        category = preset.category,
        presetName = preset.name,
        widthPx = preset.widthPx,
        heightPx = preset.heightPx,
        accentHex = preset.badgeHex,
      ) {
        DesignPage(
          id = newId(),
          name = "Page 1",
          backgroundColorHex = "#FFFFFF",
          elements = emptyList(),
        )
      }
    }
}
