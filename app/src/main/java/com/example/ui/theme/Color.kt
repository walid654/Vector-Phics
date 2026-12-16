package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary: Studio Teal (matching Light Studio aesthetic)
val TealPrimary = Color(0xFF0D9488)
val TealAccent = Color(0xFF14B8A6)
val TealOnPrimary = Color(0xFFFFFFFF)
val TealContainerLight = Color(0xFFCCFBF1)
val TealOnContainerLight = Color(0xFF0F766E)

// Legacy Indigo token kept for secondary accent compatibility
val IndigoPrimary = TealPrimary
val IndigoPrimaryDark = TealAccent
val IndigoOnPrimary = Color(0xFFFFFFFF)
val IndigoContainerLight = TealContainerLight
val IndigoOnContainerLight = TealOnContainerLight
val IndigoContainerDark = Color(0xFF115E59)
val IndigoOnContainerDark = Color(0xFFCCFBF1)

// Accent / Tertiary: Warm Coral
val CoralAccent = Color(0xFFFB7185)
val CoralOnAccent = Color(0xFFFFFFFF)
val CoralContainerLight = Color(0xFFFFE4E6)
val CoralOnContainerLight = Color(0xFF4C0519)
val CoralContainerDark = Color(0xFF881337)
val CoralOnContainerDark = Color(0xFFFFE4E6)

// Neutral Slate Grays — Pure Light Studio
val SlateLightBackground = Color(0xFFF4F6F9)
val SlateLightSurface = Color(0xFFFFFFFF)
val SlateLightSurfaceVariant = Color(0xFFF1F5F9)
val SlateLightOnSurface = Color(0xFF0F172A)
val SlateLightOnSurfaceVariant = Color(0xFF475569)
val SlateLightOutline = Color(0xFFCBD5E1)
val SlateLightOutlineVariant = Color(0xFFE2E8F0)

// Neutral Slate Grays — Unused fallback kept only for symbol safety
val SlateDarkBackground = SlateLightBackground
val SlateDarkSurface = SlateLightSurface
val SlateDarkSurfaceVariant = SlateLightSurfaceVariant
val SlateDarkOnSurface = SlateLightOnSurface
val SlateDarkOnSurfaceVariant = SlateLightOnSurfaceVariant
val SlateDarkOutline = SlateLightOutline
val SlateDarkOutlineVariant = SlateLightOutlineVariant

// Semantic
val StudioSuccess = Color(0xFF10B981)
val StudioError = Color(0xFFEF4444)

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

