package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary Brand Accent: Electric Indigo & Indigo Deep (Single Unified Brand Accent)
val ElectricIndigo = Color(0xFF6366F1)
val IndigoDeep = Color(0xFF4F46E5)
val IndigoTint = Color(0xFFEEF2FF)
val IndigoCard = Color(0xFFF5F6FF)
val IndigoBorder = Color(0xFFE0E7FF)
val IndigoSoft = Color(0xFFC7D2FE)
val DarkIndigoTile = Color(0xFF1E2246)

// Vectorphics Light Pastel Home Studio tokens
val BrandIndigo = Color(0xFF5B4BFF)
val BrandIndigoTint = Color(0xFFEFEDFF)
val WashLavender = Color(0xFFEAE6FF)
val WashBlue = Color(0xFFE3F0FF)
val WashPink = Color(0xFFFCE8F6)
val LightStudioBackground = Color(0xFFF8F9FC)
val LightStudioSurface = Color(0xFFFFFFFF)
val LightStudioSurfaceContainer = Color(0xFFF2F4F9)
val LightStudioSurfaceContainerHigh = Color(0xFFEAECEF)
val LightStudioOutlineVariant = Color(0xFFE6E8F0)
val LightStudioOnSurface = Color(0xFF1B1A25)
val LightStudioOnSurfaceVariant = Color(0xFF5E5C6E)

// Legacy Primary tokens mapped to Single Unified Indigo Accent
val TealPrimary = IndigoDeep
val TealAccent = ElectricIndigo
val TealOnPrimary = Color(0xFFFFFFFF)
val TealContainerLight = IndigoTint
val TealOnContainerLight = IndigoDeep

val IndigoPrimary = IndigoDeep
val IndigoPrimaryDark = ElectricIndigo
val IndigoOnPrimary = Color(0xFFFFFFFF)
val IndigoContainerLight = IndigoTint
val IndigoOnContainerLight = IndigoDeep
val IndigoContainerDark = DarkIndigoTile
val IndigoOnContainerDark = IndigoBorder

// Secondary / Tertiary monochrome + indigo mapping (no coral/rainbow accents in UI chrome)
val CoralAccent = IndigoDeep
val CoralOnAccent = Color(0xFFFFFFFF)
val CoralContainerLight = IndigoCard
val CoralOnContainerLight = IndigoDeep
val CoralContainerDark = DarkIndigoTile
val CoralOnContainerDark = IndigoBorder

// Neutral Surfaces — Light Canvas Editor & Sheets
val SlateLightBackground = Color(0xFFF3F4F6)
val SlateLightSurface = Color(0xFFFFFFFF)
val SlateLightSurfaceVariant = Color(0xFFF3F4F6)
val SlateLightOnSurface = Color(0xFF111827)
val SlateLightOnSurfaceVariant = Color(0xFF6A707E)
val SlateLightOutline = Color(0xFFD1D5DB)
val SlateLightOutlineVariant = Color(0xFFE5E7EB)

// Neutral Midnight Obsidian — Dark Home Studio
val SlateDarkBackground = Color(0xFF0B0E17)
val SlateDarkSurface = Color(0xFF131829)
val SlateDarkSurfaceVariant = Color(0xFF1C233B)
val SlateDarkOnSurface = Color(0xFFF9FAFB)
val SlateDarkOnSurfaceVariant = Color(0xFF9CA3AF)
val SlateDarkOutline = Color(0xFF28314D)
val SlateDarkOutlineVariant = Color(0xFF1E253D)

// Semantic
val StudioSuccess = IndigoDeep
val StudioError = Color(0xFFEF4444)

// Reference Studio Accents (unified to Electric Indigo / Indigo Deep for UI chrome)
val StudioViolet = IndigoDeep
val StudioIndigo = ElectricIndigo
val StudioCyan = ElectricIndigo
val StudioMagenta = ElectricIndigo
val StudioGold = IndigoSoft

// Stitch Elements Page Background monochrome + indigo quick swatches
val StitchPageBgSwatchHexes =
  listOf(
    "#FFFFFF",
    "#F3F4F6",
    "#E5E7EB",
    "#6A707E",
    "#1C233B",
    "#0B0E17",
    "#EEF2FF",
    "#6366F1",
  )

// Curated studio swatch palette for fast color picking
val StudioSwatchHexes =
  listOf(
    "#000000",
    "#0F172A",
    "#334155",
    "#64748B",
    "#94A3B8",
    "#CBD5E1",
    "#FFFFFF",
    "#EF4444",
    "#F43F5E",
    "#FB7185",
    "#EC4899",
    "#D946EF",
    "#A855F7",
    "#7C3AED",
    "#4F46E5",
    "#6366F1",
    "#3B82F6",
    "#0EA5E9",
    "#06B6D4",
    "#14B8A6",
    "#10B981",
    "#22C55E",
    "#84CC16",
    "#EAB308",
    "#F59E0B",
    "#F97316",
    "#FFE4E6",
    "#F3E8FF",
    "#E0E7FF",
    "#DBEAFE",
    "#D1FAE5",
    "#FEF3C7",
  )

enum class GradientCategory(val label: String) {
  ALL("All"),
  COOL("Cool tones"),
  WARM("Warm tones"),
  MONO("Monochromatic"),
}

data class StudioGradientSwatch(
  val id: String,
  val name: String,
  val stopsHex: List<String>,
  val category: GradientCategory,
  val defaultAngleDeg: Float = 135f,
  val isRadial: Boolean = false,
)

val StudioGradientLibrary =
  listOf(
    // Cool tones
    StudioGradientSwatch("c1", "Electric Iris", listOf("#7C3AED", "#3B82F6"), GradientCategory.COOL, 135f),
    StudioGradientSwatch("c2", "Ocean Teal", listOf("#06B6D4", "#3B82F6"), GradientCategory.COOL, 135f),
    StudioGradientSwatch("c3", "Aurora Mint", listOf("#10B981", "#06B6D4"), GradientCategory.COOL, 135f),
    StudioGradientSwatch("c4", "Deep Nebula", listOf("#312E81", "#7C3AED", "#06B6D4"), GradientCategory.COOL, 135f),
    StudioGradientSwatch("c5", "Lavender Ice", listOf("#C4B5FD", "#60A5FA"), GradientCategory.COOL, 90f),
    StudioGradientSwatch("c6", "Emerald Lagoon", listOf("#059669", "#14B8A6", "#38BDF8"), GradientCategory.COOL, 135f),
    StudioGradientSwatch("c7", "Midnight Cobalt", listOf("#0F172A", "#4F46E5"), GradientCategory.COOL, 90f),
    StudioGradientSwatch("c8", "Cyan Prism", listOf("#22D3EE", "#818CF8", "#EC4899"), GradientCategory.COOL, 0f),
    // Warm tones
    StudioGradientSwatch("w1", "Sunset Blaze", listOf("#F97316", "#EC4899"), GradientCategory.WARM, 135f),
    StudioGradientSwatch("w2", "Coral Glow", listOf("#FB7185", "#F59E0B"), GradientCategory.WARM, 135f),
    StudioGradientSwatch("w3", "Crimson Velvet", listOf("#9F1239", "#F43F5E", "#FDA4AF"), GradientCategory.WARM, 135f),
    StudioGradientSwatch("w4", "Amber Peach", listOf("#F59E0B", "#FB7185", "#F472B6"), GradientCategory.WARM, 90f),
    StudioGradientSwatch("w5", "Orchid Flare", listOf("#7C3AED", "#EC4899", "#F59E0B"), GradientCategory.WARM, 135f),
    StudioGradientSwatch("w6", "Honey Gold", listOf("#FACC15", "#F97316"), GradientCategory.WARM, 90f),
    StudioGradientSwatch("w7", "Berry Crush", listOf("#831843", "#DB2777", "#A855F7"), GradientCategory.WARM, 135f),
    StudioGradientSwatch("w8", "Rose Blush", listOf("#FFE4E6", "#FBCFE8", "#DDD6FE"), GradientCategory.WARM, 135f),
    // Monochromatic
    StudioGradientSwatch("m1", "Obsidian Charcoal", listOf("#0F172A", "#475569"), GradientCategory.MONO, 90f),
    StudioGradientSwatch("m2", "Silver Mist", listOf("#94A3B8", "#F1F5F9"), GradientCategory.MONO, 90f),
    StudioGradientSwatch("m3", "Royal Indigo", listOf("#1E1B4B", "#4F46E5", "#A5B4FC"), GradientCategory.MONO, 135f),
    StudioGradientSwatch("m4", "Forest Pine", listOf("#064E3B", "#10B981", "#6EE7B7"), GradientCategory.MONO, 135f),
    StudioGradientSwatch("m5", "Ocean Monochrome", listOf("#0C4A6E", "#0284C7", "#BAE6FD"), GradientCategory.MONO, 135f),
    StudioGradientSwatch("m6", "Soft Violet", listOf("#5B21B6", "#8B5CF6", "#EDE9FE"), GradientCategory.MONO, 90f),
    StudioGradientSwatch("m7", "Radial Halo", listOf("#FFFFFF", "#CBD5E1", "#64748B"), GradientCategory.MONO, 0f, isRadial = true),
    StudioGradientSwatch("m8", "Radial Plum", listOf("#F472B6", "#7C3AED", "#1E1B4B"), GradientCategory.COOL, 0f, isRadial = true),
  )

