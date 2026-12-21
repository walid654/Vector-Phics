package com.example.data.catalog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.runtime.Immutable
import com.example.ai.SvgPathParser
import com.example.model.ShapeKind
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ElementsCategory(
  val id: String,
  val title: String,
  val primaryHex: String,
  val secondaryHex: String,
) {
  SHAPES("shapes", "Shapes", "#0EA5E9", "#14B8A6"),
  GRAPHICS("graphics", "Graphics", "#F97316", "#FB7185"),
  THREED("3d", "3D", "#A855F7", "#EC4899"),
  ICONS("icons", "Icons", "#6366F1", "#3B82F6"),
  SOCIAL("social", "Social", "#E11D48", "#F43F5E"),
  FRAMES("frames", "Frames", "#10B981", "#22C55E"),
  GRIDS("grids", "Grids", "#D946EF", "#A855F7"),
  STICKERS("stickers", "Stickers", "#EAB308", "#F97316"),
  CHARTS("charts", "Charts", "#06B6D4", "#6366F1"),
  TABLES("tables", "Tables", "#F97316", "#EA580C"),
  PHOTOS("photos", "Photos", "#3B82F6", "#2563EB"),
  MOCKUPS("mockups", "Mockups", "#8B5CF6", "#06B6D4"),
}

@Immutable
sealed interface CatalogItem {
  val id: String
  val title: String
  val category: ElementsCategory
  val tags: List<String>

  @Immutable
  data class ShapeItem(
    override val id: String,
    override val title: String,
    val shapeKind: ShapeKind,
    override val tags: List<String>,
  ) : CatalogItem {
    override val category: ElementsCategory = ElementsCategory.SHAPES
  }

  @Immutable
  data class FrameItem(
    override val id: String,
    override val title: String,
    val shapeKind: ShapeKind,
    override val tags: List<String>,
  ) : CatalogItem {
    override val category: ElementsCategory = ElementsCategory.FRAMES
  }

  @Immutable
  data class GridCellSpec(
    val leftFrac: Float,
    val topFrac: Float,
    val widthFrac: Float,
    val heightFrac: Float,
    val cornerRadiusDp: Float = 8f,
    val shapeKind: ShapeKind = ShapeKind.RECTANGLE,
  )

  @Immutable
  data class GridPresetItem(
    override val id: String,
    override val title: String,
    val cells: List<GridCellSpec>,
    override val tags: List<String>,
  ) : CatalogItem {
    override val category: ElementsCategory = ElementsCategory.GRIDS
  }

  @Immutable
  data class TablePresetItem(
    override val id: String,
    override val title: String,
    val rows: Int,
    val cols: Int,
    val defaultCells: List<String> = emptyList(),
    override val tags: List<String>,
  ) : CatalogItem {
    override val category: ElementsCategory = ElementsCategory.TABLES
  }

  @Immutable
  data class GraphicPresetItem(
    override val id: String,
    override val title: String,
    override val category: ElementsCategory,
    val graphicKey: String,
    val accentHex: String,
    val secondaryHex: String,
    val supportsCustomTint: Boolean = true,
    override val tags: List<String>,
  ) : CatalogItem
}

object ElementsCatalog {
  val shapeItems: List<CatalogItem.ShapeItem> =
    listOf(
      ShapeKind.RECTANGLE,
      ShapeKind.ROUNDED_RECT,
      ShapeKind.CIRCLE,
      ShapeKind.POLYGON,
      ShapeKind.STAR,
      ShapeKind.LINE,
      ShapeKind.ARC_LINE,
      ShapeKind.SPIRAL_LINE,
      ShapeKind.RECT_GRID,
      ShapeKind.POLAR_GRID,
    ).map { kind ->
      CatalogItem.ShapeItem(
        id = "shape_${kind.name.lowercase()}",
        title = kind.label,
        shapeKind = kind,
        tags = listOf("shape", "vector", "geometry", kind.label.lowercase(), kind.name.lowercase()),
      )
    }

  val frameItems: List<CatalogItem.FrameItem> =
    listOf(
      ShapeKind.CIRCLE to "Circle Frame",
      ShapeKind.ROUNDED_RECT to "Rounded Frame",
      ShapeKind.RECTANGLE to "Rect Frame",
      ShapeKind.ARCH to "Arch Frame",
      ShapeKind.HEXAGON to "Hexagon Frame",
      ShapeKind.STAR to "Star Frame",
      ShapeKind.HEART to "Heart Frame",
      ShapeKind.DIAMOND to "Diamond Frame",
      ShapeKind.SHIELD to "Shield Frame",
      ShapeKind.OCTAGON to "Octagon Frame",
    ).map { (kind, label) ->
      CatalogItem.FrameItem(
        id = "frame_${kind.name.lowercase()}",
        title = label,
        shapeKind = kind,
        tags = listOf("frame", "photo", "mask", "crop", label.lowercase()),
      )
    }

  val gridItems: List<CatalogItem.GridPresetItem> =
    listOf(
      CatalogItem.GridPresetItem(
        id = "grid_2_col",
        title = "2-Col Split",
        cells =
          listOf(
            CatalogItem.GridCellSpec(0f, 0f, 0.485f, 1f),
            CatalogItem.GridCellSpec(0.515f, 0f, 0.485f, 1f),
          ),
        tags = listOf("grid", "collage", "2 column", "split"),
      ),
      CatalogItem.GridPresetItem(
        id = "grid_2_row",
        title = "2-Row Split",
        cells =
          listOf(
            CatalogItem.GridCellSpec(0f, 0f, 1f, 0.485f),
            CatalogItem.GridCellSpec(0f, 0.515f, 1f, 0.485f),
          ),
        tags = listOf("grid", "collage", "2 row", "split"),
      ),
      CatalogItem.GridPresetItem(
        id = "grid_3_hero",
        title = "3-Panel Hero",
        cells =
          listOf(
            CatalogItem.GridCellSpec(0f, 0f, 0.60f, 1f),
            CatalogItem.GridCellSpec(0.63f, 0f, 0.37f, 0.485f),
            CatalogItem.GridCellSpec(0.63f, 0.515f, 0.37f, 0.485f),
          ),
        tags = listOf("grid", "collage", "hero", "3 photo"),
      ),
      CatalogItem.GridPresetItem(
        id = "grid_2x2",
        title = "2×2 Grid",
        cells =
          listOf(
            CatalogItem.GridCellSpec(0f, 0f, 0.485f, 0.485f),
            CatalogItem.GridCellSpec(0.515f, 0f, 0.485f, 0.485f),
            CatalogItem.GridCellSpec(0f, 0.515f, 0.485f, 0.485f),
            CatalogItem.GridCellSpec(0.515f, 0.515f, 0.485f, 0.485f),
          ),
        tags = listOf("grid", "collage", "4 photo", "2x2"),
      ),
      CatalogItem.GridPresetItem(
        id = "grid_3_col",
        title = "3-Col Triptych",
        cells =
          listOf(
            CatalogItem.GridCellSpec(0f, 0f, 0.315f, 1f),
            CatalogItem.GridCellSpec(0.342f, 0f, 0.315f, 1f),
            CatalogItem.GridCellSpec(0.685f, 0f, 0.315f, 1f),
          ),
        tags = listOf("grid", "collage", "3 column", "story"),
      ),
      CatalogItem.GridPresetItem(
        id = "grid_mosaic_5",
        title = "Mosaic 5",
        cells =
          listOf(
            CatalogItem.GridCellSpec(0f, 0f, 0.485f, 0.58f),
            CatalogItem.GridCellSpec(0.515f, 0f, 0.485f, 0.58f),
            CatalogItem.GridCellSpec(0f, 0.61f, 0.315f, 0.39f),
            CatalogItem.GridCellSpec(0.342f, 0.61f, 0.315f, 0.39f),
            CatalogItem.GridCellSpec(0.685f, 0.61f, 0.315f, 0.39f),
          ),
        tags = listOf("grid", "collage", "mosaic", "5 photo"),
      ),
    )

  val tableItems: List<CatalogItem.TablePresetItem> =
    listOf(
      CatalogItem.TablePresetItem(
        id = "table_2x2",
        title = "2×2 Simple",
        rows = 2,
        cols = 2,
        defaultCells = listOf("Metric", "Value", "Reach", "24.8K"),
        tags = listOf("table", "grid", "2x2"),
      ),
      CatalogItem.TablePresetItem(
        id = "table_3x3",
        title = "3×3 Data",
        rows = 3,
        cols = 3,
        defaultCells = listOf("Plan", "Users", "Price", "Starter", "1", "$0", "Studio", "5", "$19"),
        tags = listOf("table", "3x3", "sheet"),
      ),
      CatalogItem.TablePresetItem(
        id = "table_4x3",
        title = "4×3 Planner",
        rows = 4,
        cols = 3,
        defaultCells = listOf("Day", "Task", "Status", "Mon", "Draft", "Done", "Tue", "Design", "Live", "Wed", "Export", "Next"),
        tags = listOf("table", "4x3", "schedule"),
      ),
      CatalogItem.TablePresetItem(
        id = "table_pricing",
        title = "Pricing Matrix",
        rows = 4,
        cols = 2,
        defaultCells = listOf("Feature", "Included", "4K Export", "Yes", "BG Remover", "Yes", "Blend Modes", "16"),
        tags = listOf("table", "pricing", "comparison"),
      ),
      CatalogItem.TablePresetItem(
        id = "table_schedule",
        title = "Schedule Sheet",
        rows = 3,
        cols = 4,
        defaultCells = listOf("Time", "Mon", "Wed", "Fri", "09:00", "Post", "Reel", "Live", "18:00", "Q&A", "Story", "Recap"),
        tags = listOf("table", "schedule", "calendar", "sheet"),
      ),
    )

  val graphicItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("gfx_sunflower", "Sunburst Flower", ElementsCategory.GRAPHICS, "sunflower", "#F59E0B", "#16A34A", false, "flower", "sunflower", "bloom", "nature"),
      graphic("gfx_rainbow", "Pastel Rainbow", ElementsCategory.GRAPHICS, "rainbow", "#F43F5E", "#3B82F6", false, "rainbow", "sky", "pastel", "color"),
      graphic("gfx_blob", "Organic Blob", ElementsCategory.GRAPHICS, "blob", "#6366F1", "#EC4899", true, "blob", "abstract", "backdrop"),
      graphic("gfx_sparkles", "Sparkle Burst", ElementsCategory.GRAPHICS, "sparkles", "#F59E0B", "#FDE047", true, "sparkle", "magic", "shine", "ai"),
      graphic("gfx_megaphone", "Promo Megaphone", ElementsCategory.GRAPHICS, "megaphone", "#EF4444", "#F59E0B", false, "megaphone", "announcement", "sale", "marketing"),
      graphic("gfx_coffee", "Coffee Cup", ElementsCategory.GRAPHICS, "coffee", "#92400E", "#F59E0B", false, "coffee", "cafe", "drink", "morning"),
      graphic("gfx_gift", "Gift Box", ElementsCategory.GRAPHICS, "gift", "#E11D48", "#FBBF24", false, "gift", "present", "giveaway"),
      graphic("gfx_trophy", "Winner Trophy", ElementsCategory.GRAPHICS, "trophy", "#F59E0B", "#D97706", false, "trophy", "award", "winner"),
      graphic("gfx_bolt", "Energy Bolt", ElementsCategory.GRAPHICS, "bolt", "#FACC15", "#F97316", true, "bolt", "lightning", "flash", "energy"),
      graphic("gfx_crown", "Royal Crown", ElementsCategory.GRAPHICS, "crown", "#F59E0B", "#FDE047", true, "crown", "king", "vip", "pro"),
      graphic("gfx_camera", "Studio Camera", ElementsCategory.GRAPHICS, "camera", "#334155", "#38BDF8", false, "camera", "photo", "lens"),
      graphic("gfx_rocket", "Launch Rocket", ElementsCategory.GRAPHICS, "rocket", "#4F46E5", "#F97316", false, "rocket", "launch", "startup"),
    )

  val threeDItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("3d_cube", "3D Cube", ElementsCategory.THREED, "3d_cube", "#6366F1", "#A855F7", true, "3d", "cube", "box", "isometric"),
      graphic("3d_sphere", "3D Glossy Orb", ElementsCategory.THREED, "3d_sphere", "#EC4899", "#8B5CF6", true, "3d", "sphere", "ball", "orb"),
      graphic("3d_pyramid", "3D Pyramid", ElementsCategory.THREED, "3d_pyramid", "#06B6D4", "#3B82F6", true, "3d", "pyramid", "triangle", "prism"),
      graphic("3d_cylinder", "3D Podium", ElementsCategory.THREED, "3d_cylinder", "#10B981", "#0EA5E9", true, "3d", "cylinder", "podium", "stage"),
      graphic("3d_torus", "3D Torus Ring", ElementsCategory.THREED, "3d_ring", "#F97316", "#F43F5E", true, "3d", "ring", "torus", "donut"),
      graphic("3d_heart", "3D Candy Heart", ElementsCategory.THREED, "3d_heart", "#E11D48", "#FB7185", false, "3d", "heart", "love"),
      graphic("3d_star", "3D Gold Star", ElementsCategory.THREED, "3d_star", "#F59E0B", "#FDE047", false, "3d", "star", "rating", "gold"),
      graphic("3d_trophy", "3D Gloss Trophy", ElementsCategory.THREED, "3d_trophy", "#EAB308", "#F97316", false, "3d", "trophy", "prize"),
    )

  val iconItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("ico_home", "Home", ElementsCategory.ICONS, "ico_home", "#4F46E5", "#818CF8", true, "icon", "home", "house"),
      graphic("ico_search", "Search", ElementsCategory.ICONS, "ico_search", "#0F172A", "#64748B", true, "icon", "search", "find", "magnifier"),
      graphic("ico_check", "Checkmark", ElementsCategory.ICONS, "ico_check", "#10B981", "#34D399", true, "icon", "check", "tick", "done"),
      graphic("ico_verified", "Verified Badge", ElementsCategory.ICONS, "ico_verified", "#2563EB", "#60A5FA", false, "icon", "verified", "blue tick", "badge"),
      graphic("ico_star", "Star Icon", ElementsCategory.ICONS, "ico_star", "#F59E0B", "#FCD34D", true, "icon", "star", "favorite", "rating"),
      graphic("ico_heart", "Heart Icon", ElementsCategory.ICONS, "ico_heart", "#E11D48", "#FB7185", true, "icon", "heart", "love", "like"),
      graphic("ico_bell", "Notification Bell", ElementsCategory.ICONS, "ico_bell", "#F59E0B", "#EA580C", true, "icon", "bell", "alert", "notification", "subscribe"),
      graphic("ico_mail", "Email Envelope", ElementsCategory.ICONS, "ico_mail", "#4F46E5", "#06B6D4", true, "icon", "mail", "email", "message"),
      graphic("ico_phone", "Phone Call", ElementsCategory.ICONS, "ico_phone", "#10B981", "#059669", true, "icon", "phone", "call", "contact"),
      graphic("ico_pin", "Location Pin", ElementsCategory.ICONS, "ico_pin", "#EF4444", "#F43F5E", true, "icon", "location", "map", "pin", "gps"),
      graphic("ico_clock", "Clock Time", ElementsCategory.ICONS, "ico_clock", "#0EA5E9", "#6366F1", true, "icon", "clock", "time", "schedule"),
      graphic("ico_calendar", "Calendar", ElementsCategory.ICONS, "ico_calendar", "#6366F1", "#EC4899", true, "icon", "calendar", "date", "event"),
      graphic("ico_cart", "Shopping Cart", ElementsCategory.ICONS, "ico_cart", "#F97316", "#FB7185", true, "icon", "cart", "shop", "ecommerce", "buy"),
      graphic("ico_bag", "Shopping Bag", ElementsCategory.ICONS, "ico_bag", "#EC4899", "#8B5CF6", true, "icon", "bag", "store", "fashion"),
      graphic("ico_tag", "Price Tag", ElementsCategory.ICONS, "ico_tag", "#14B8A6", "#0EA5E9", true, "icon", "price", "tag", "discount", "sale"),
      graphic("ico_fire", "Trending Flame", ElementsCategory.ICONS, "ico_fire", "#F97316", "#EF4444", false, "icon", "fire", "hot", "trending", "flame"),
      graphic("ico_bolt", "Flash Bolt", ElementsCategory.ICONS, "ico_bolt", "#FACC15", "#F59E0B", true, "icon", "bolt", "fast", "power"),
      graphic("ico_camera", "Camera", ElementsCategory.ICONS, "ico_camera", "#334155", "#64748B", true, "icon", "camera", "photo", "capture"),
      graphic("ico_mic", "Podcast Mic", ElementsCategory.ICONS, "ico_mic", "#8B5CF6", "#EC4899", true, "icon", "mic", "audio", "podcast", "voice"),
      graphic("ico_music", "Music Note", ElementsCategory.ICONS, "ico_music", "#EC4899", "#F43F5E", true, "icon", "music", "song", "audio", "sound"),
      graphic("ico_play", "Play Button", ElementsCategory.ICONS, "ico_play", "#7C3AED", "#EC4899", true, "icon", "play", "video", "media"),
      graphic("ico_share", "Share Network", ElementsCategory.ICONS, "ico_share", "#0EA5E9", "#6366F1", true, "icon", "share", "send", "connect"),
      graphic("ico_bookmark", "Bookmark", ElementsCategory.ICONS, "ico_bookmark", "#6366F1", "#A855F7", true, "icon", "bookmark", "save"),
      graphic("ico_user", "User Profile", ElementsCategory.ICONS, "ico_user", "#3B82F6", "#0EA5E9", true, "icon", "user", "avatar", "profile", "account"),
      graphic("ico_lock", "Security Lock", ElementsCategory.ICONS, "ico_lock", "#0F172A", "#475569", true, "icon", "lock", "security", "private"),
      graphic("ico_settings", "Gear Settings", ElementsCategory.ICONS, "ico_settings", "#475569", "#94A3B8", true, "icon", "settings", "gear", "cog"),
      graphic("ico_globe", "World Globe", ElementsCategory.ICONS, "ico_globe", "#0284C7", "#14B8A6", true, "icon", "globe", "web", "world", "internet"),
      graphic("ico_compass", "Compass", ElementsCategory.ICONS, "ico_compass", "#E11D48", "#0EA5E9", true, "icon", "compass", "explore", "direction"),
      graphic("ico_sun", "Bright Sun", ElementsCategory.ICONS, "ico_sun", "#F59E0B", "#FDE047", true, "icon", "sun", "light", "summer", "weather"),
      graphic("ico_moon", "Crescent Moon", ElementsCategory.ICONS, "ico_moon", "#6366F1", "#312E81", true, "icon", "moon", "night", "dark", "sleep"),
      graphic("ico_leaf", "Eco Leaf", ElementsCategory.ICONS, "ico_leaf", "#16A34A", "#4ADE80", true, "icon", "leaf", "eco", "organic", "nature"),
      graphic("ico_award", "Ribbon Award", ElementsCategory.ICONS, "ico_award", "#F59E0B", "#EF4444", true, "icon", "award", "medal", "quality"),
      graphic("ico_thumb", "Thumbs Up", ElementsCategory.ICONS, "ico_thumb", "#2563EB", "#60A5FA", true, "icon", "like", "thumb", "approve"),
      graphic("ico_chat", "Chat Bubble", ElementsCategory.ICONS, "ico_chat", "#10B981", "#06B6D4", true, "icon", "chat", "comment", "talk", "support"),
      graphic("ico_download", "Download", ElementsCategory.ICONS, "ico_download", "#4F46E5", "#06B6D4", true, "icon", "download", "save", "arrow"),
      graphic("ico_crown", "Crown", ElementsCategory.ICONS, "crown", "#F59E0B", "#D97706", true, "icon", "crown", "king", "queen"),
    )

  val socialItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("soc_instagram", "Instagram", ElementsCategory.SOCIAL, "soc_instagram", "#833AB4", "#F77737", false, "social", "instagram", "ig", "post", "logo"),
      graphic("soc_youtube", "YouTube", ElementsCategory.SOCIAL, "soc_youtube", "#FF0000", "#CC0000", false, "social", "youtube", "yt", "video", "logo"),
      graphic("soc_tiktok", "TikTok", ElementsCategory.SOCIAL, "soc_tiktok", "#0F172A", "#25F4EE", false, "social", "tiktok", "reels", "short", "logo"),
      graphic("soc_facebook", "Facebook", ElementsCategory.SOCIAL, "soc_facebook", "#1877F2", "#0D5BDB", false, "social", "facebook", "fb", "meta", "logo"),
      graphic("soc_x", "X / Twitter", ElementsCategory.SOCIAL, "soc_x", "#0F172A", "#334155", false, "social", "x", "twitter", "tweet", "logo"),
      graphic("soc_linkedin", "LinkedIn", ElementsCategory.SOCIAL, "soc_linkedin", "#0A66C2", "#004182", false, "social", "linkedin", "career", "in", "logo"),
      graphic("soc_whatsapp", "WhatsApp", ElementsCategory.SOCIAL, "soc_whatsapp", "#25D366", "#128C7E", false, "social", "whatsapp", "wa", "chat", "logo"),
      graphic("soc_telegram", "Telegram", ElementsCategory.SOCIAL, "soc_telegram", "#229ED9", "#0088CC", false, "social", "telegram", "tg", "channel", "logo"),
      graphic("soc_threads", "Threads", ElementsCategory.SOCIAL, "soc_threads", "#0F172A", "#475569", false, "social", "threads", "social", "logo"),
      graphic("soc_snapchat", "Snapchat", ElementsCategory.SOCIAL, "soc_snapchat", "#FFFC00", "#EAB308", false, "social", "snapchat", "snap", "ghost", "logo"),
      graphic("soc_subscribe", "SUBSCRIBE Pill", ElementsCategory.SOCIAL, "soc_subscribe", "#EF4444", "#B91C1C", false, "social", "subscribe", "youtube", "cta", "button"),
      graphic("soc_follow", "FOLLOW US Badge", ElementsCategory.SOCIAL, "soc_follow", "#4F46E5", "#EC4899", false, "social", "follow", "social media", "badge", "cta"),
      graphic("soc_like_counter", "Like ❤️ 10K+", ElementsCategory.SOCIAL, "soc_like_counter", "#E11D48", "#FB7185", false, "social", "like", "heart", "engagement", "post"),
      graphic("soc_verified", "Verified Check", ElementsCategory.SOCIAL, "ico_verified", "#2563EB", "#60A5FA", false, "social", "verified", "badge"),
    )

  val stickerItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("stk_new", "NEW Sticker", ElementsCategory.STICKERS, "stk_new", "#EF4444", "#F97316", false, "sticker", "new", "badge"),
      graphic("stk_hot", "HOT! Sticker", ElementsCategory.STICKERS, "stk_hot", "#F97316", "#EAB308", false, "sticker", "hot", "trending"),
      graphic("stk_sale", "SALE Burst", ElementsCategory.STICKERS, "stk_sale", "#E11D48", "#BE123C", false, "sticker", "sale", "offer", "shop"),
      graphic("stk_50off", "50% OFF Tag", ElementsCategory.STICKERS, "stk_50off", "#7C3AED", "#EC4899", false, "sticker", "50%", "discount", "off"),
      graphic("stk_live", "LIVE Pill", ElementsCategory.STICKERS, "stk_live", "#DC2626", "#EF4444", false, "sticker", "live", "stream", "video"),
      graphic("stk_pro", "PRO Crown", ElementsCategory.STICKERS, "stk_pro", "#0F172A", "#F59E0B", false, "sticker", "pro", "premium", "vip"),
      graphic("stk_top", "TOP PICK", ElementsCategory.STICKERS, "stk_top", "#10B981", "#059669", false, "sticker", "top", "best", "pick"),
      graphic("stk_free", "FREE Badge", ElementsCategory.STICKERS, "stk_free", "#0EA5E9", "#2563EB", false, "sticker", "free", "promo"),
      graphic("stk_vip", "VIP Gold", ElementsCategory.STICKERS, "stk_vip", "#D97706", "#FDE047", false, "sticker", "vip", "gold"),
      graphic("stk_5star", "★★★★★ 5.0", ElementsCategory.STICKERS, "stk_5star", "#F59E0B", "#0F172A", false, "sticker", "5 star", "review", "rating"),
      graphic("stk_limited", "LIMITED", ElementsCategory.STICKERS, "stk_limited", "#4F46E5", "#6366F1", false, "sticker", "limited", "drop"),
      graphic("stk_smile", "Happy Face", ElementsCategory.STICKERS, "stk_smile", "#FACC15", "#16A34A", false, "sticker", "smile", "emoji", "happy"),
    )

  val chartItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("cht_bar", "Bar Chart", ElementsCategory.CHARTS, "cht_bar", "#0EA5E9", "#6366F1", false, "chart", "bar", "graph", "analytics"),
      graphic("cht_area", "Area Growth", ElementsCategory.CHARTS, "cht_area", "#6366F1", "#14B8A6", false, "chart", "area", "line", "growth"),
      graphic("cht_donut", "Donut Chart", ElementsCategory.CHARTS, "cht_donut", "#EC4899", "#F59E0B", false, "chart", "donut", "pie", "percentage"),
      graphic("cht_progress", "Progress Bars", ElementsCategory.CHARTS, "cht_progress", "#10B981", "#3B82F6", false, "chart", "progress", "kpi", "bars"),
      graphic("cht_metric", "KPI Stat Card", ElementsCategory.CHARTS, "cht_metric", "#4F46E5", "#22C55E", false, "chart", "metric", "stat", "revenue"),
    )

  val mockupItems: List<CatalogItem.GraphicPresetItem> =
    listOf(
      graphic("mk_phone", "Phone Screen", ElementsCategory.MOCKUPS, "mk_phone", "#1E293B", "#38BDF8", false, "mockup", "phone", "mobile", "iphone", "device"),
      graphic("mk_laptop", "Laptop Display", ElementsCategory.MOCKUPS, "mk_laptop", "#334155", "#818CF8", false, "mockup", "laptop", "macbook", "screen", "web"),
      graphic("mk_tablet", "Tablet Frame", ElementsCategory.MOCKUPS, "mk_tablet", "#1E293B", "#14B8A6", false, "mockup", "tablet", "ipad", "device"),
      graphic("mk_poster", "Poster Frame", ElementsCategory.MOCKUPS, "mk_poster", "#0F172A", "#E2E8F0", false, "mockup", "poster", "frame", "wall", "print"),
      graphic("mk_bottle", "Product Bottle", ElementsCategory.MOCKUPS, "mk_bottle", "#0D9488", "#2DD4BF", true, "mockup", "product", "bottle", "packaging"),
      graphic("mk_card", "Business Card", ElementsCategory.MOCKUPS, "mk_card", "#4F46E5", "#06B6D4", true, "mockup", "card", "brand", "stationery"),
    )

  val allItems: List<CatalogItem> =
    shapeItems +
      graphicItems +
      threeDItems +
      iconItems +
      socialItems +
      frameItems +
      gridItems +
      stickerItems +
      chartItems +
      tableItems +
      mockupItems

  fun itemsForCategory(category: ElementsCategory): List<CatalogItem> =
    when (category) {
      ElementsCategory.SHAPES -> shapeItems
      ElementsCategory.GRAPHICS -> graphicItems
      ElementsCategory.THREED -> threeDItems
      ElementsCategory.ICONS -> iconItems
      ElementsCategory.SOCIAL -> socialItems
      ElementsCategory.FRAMES -> frameItems
      ElementsCategory.GRIDS -> gridItems
      ElementsCategory.STICKERS -> stickerItems
      ElementsCategory.CHARTS -> chartItems
      ElementsCategory.TABLES -> tableItems
      ElementsCategory.PHOTOS -> emptyList()
      ElementsCategory.MOCKUPS -> mockupItems
    }

  private val WHITESPACE_REGEX = Regex("\\s+")

  private val searchHaystacks: Map<String, String> by lazy {
    allItems.associate { item ->
      item.id to "${item.title} ${item.category.title} ${item.tags.joinToString(" ")}".lowercase()
    }
  }

  fun search(query: String): List<CatalogItem> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    val terms = q.split(WHITESPACE_REGEX).filter { it.isNotBlank() }
    return allItems.filter { item ->
      val haystack = searchHaystacks[item.id].orEmpty()
      terms.all { term -> haystack.contains(term) }
    }
  }

  suspend fun materializeGraphicBitmap(
    context: Context,
    item: CatalogItem.GraphicPresetItem,
    customTintHex: String? = null,
    sizePx: Int = 512,
  ): String =
    withContext(Dispatchers.IO) {
      val effectivePrimary =
        if (item.supportsCustomTint && !customTintHex.isNullOrBlank()) customTintHex
        else item.accentHex
      val safeKey = "${item.graphicKey}_${effectivePrimary.removePrefix("#")}_${item.secondaryHex.removePrefix("#")}_$sizePx"
      val dir = File(context.filesDir, "catalog_assets").apply { mkdirs() }
      val outFile = File(dir, "$safeKey.png")
      if (outFile.exists() && outFile.length() > 0L) {
        return@withContext outFile.absolutePath
      }

      val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
      bmp.eraseColor(Color.TRANSPARENT)
      val canvas = Canvas(bmp)
      drawGraphicToCanvas(
        canvas = canvas,
        size = sizePx.toFloat(),
        graphicKey = item.graphicKey,
        primaryColor = parseAndroidColor(effectivePrimary, Color.parseColor("#4F46E5")),
        secondaryColor = parseAndroidColor(item.secondaryHex, Color.parseColor("#EC4899")),
      )
      FileOutputStream(outFile).use { fos ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
      }
      bmp.recycle()
      outFile.absolutePath
    }

  private fun graphic(
    id: String,
    title: String,
    category: ElementsCategory,
    key: String,
    accentHex: String,
    secondaryHex: String,
    supportsTint: Boolean,
    vararg tags: String,
  ) =
    CatalogItem.GraphicPresetItem(
      id = id,
      title = title,
      category = category,
      graphicKey = key,
      accentHex = accentHex,
      secondaryHex = secondaryHex,
      supportsCustomTint = supportsTint,
      tags = tags.toList(),
    )

  private fun parseAndroidColor(hex: String, fallback: Int): Int =
    try {
      Color.parseColor(hex)
    } catch (_: Exception) {
      fallback
    }

  /** Renders crisp high-res vector/shader artwork onto any Android Canvas (size x size). */
  fun drawGraphicToCanvas(
    canvas: Canvas,
    size: Float,
    graphicKey: String,
    primaryColor: Int,
    secondaryColor: Int,
  ) {
    val s = size / 100f
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = primaryColor }
    val fill2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = secondaryColor }
    val whiteFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.WHITE }
    val stroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = primaryColor
        strokeWidth = 7.5f * s
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
      }
    val whiteStroke =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeWidth = 6.5f * s
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
      }

    fun drawSvgPath(d: String, paint: Paint) {
      val p = SvgPathParser.parse(d)
      val m = android.graphics.Matrix().apply { setScale(s, s) }
      p.transform(m)
      canvas.drawPath(p, paint)
    }

    fun drawBadgeText(
      text: String,
      bg1: Int,
      bg2: Int,
      textColor: Int = Color.WHITE,
      pillCorner: Float = 24f,
      fontSize: Float = 22f,
      borderWhite: Boolean = true,
    ) {
      val rect = RectF(8f * s, 26f * s, 92f * s, 74f * s)
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom, bg1, bg2, Shader.TileMode.CLAMP)
        }
      if (borderWhite) {
        val rim = RectF(5f * s, 23f * s, 95f * s, 77f * s)
        canvas.drawRoundRect(rim, (pillCorner + 3f) * s, (pillCorner + 3f) * s, whiteFill)
      }
      canvas.drawRoundRect(rect, pillCorner * s, pillCorner * s, bgPaint)
      val tp =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = textColor
          textSize = fontSize * s
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          textAlign = Paint.Align.CENTER
        }
      val fm = tp.fontMetrics
      val ty = rect.centerY() - (fm.ascent + fm.descent) / 2f
      canvas.drawText(text, rect.centerX(), ty, tp)
    }

    when (graphicKey) {
      // --- SOCIAL MEDIA ---
      "soc_instagram" -> {
        val rr = RectF(10f * s, 10f * s, 90f * s, 90f * s)
        val igPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader =
              LinearGradient(
                10f * s,
                90f * s,
                90f * s,
                10f * s,
                intArrayOf(
                  Color.parseColor("#F58529"),
                  Color.parseColor("#DD2A7B"),
                  Color.parseColor("#8134AF"),
                  Color.parseColor("#515BD4"),
                ),
                null,
                Shader.TileMode.CLAMP,
              )
          }
        canvas.drawRoundRect(rr, 22f * s, 22f * s, igPaint)
        canvas.drawRoundRect(RectF(23f * s, 23f * s, 77f * s, 77f * s), 15f * s, 15f * s, whiteStroke)
        canvas.drawCircle(50f * s, 50f * s, 13.5f * s, whiteStroke)
        canvas.drawCircle(67.5f * s, 32.5f * s, 3.8f * s, whiteFill)
      }
      "soc_youtube" -> {
        val rr = RectF(8f * s, 20f * s, 92f * s, 80f * s)
        val ytPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF0000") }
        canvas.drawRoundRect(rr, 18f * s, 18f * s, ytPaint)
        drawSvgPath("M41 37 L67 50 L41 63 Z", whiteFill)
      }
      "soc_tiktok" -> {
        val bg = RectF(10f * s, 10f * s, 90f * s, 90f * s)
        canvas.drawRoundRect(bg, 22f * s, 22f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") })
        val cyanNote = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#25F4EE") }
        val pinkNote = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FE2C55") }
        val d = "M56 22 H64 C65 30 70 35 77 36 V44 C71 44 66 42 64 39 V61 C64 71 56 79 45 79 C35 79 27 71 27 61 C27 50 36 42 46 43 V51 C41 51 36 55 36 60 C36 66 40 70 46 70 C52 70 56 66 56 59 V22 Z"
        canvas.save(); canvas.translate(-2.2f * s, -2.0f * s); drawSvgPath(d, cyanNote); canvas.restore()
        canvas.save(); canvas.translate(2.2f * s, 2.0f * s); drawSvgPath(d, pinkNote); canvas.restore()
        drawSvgPath(d, whiteFill)
      }
      "soc_facebook" -> {
        canvas.drawCircle(50f * s, 50f * s, 42f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1877F2") })
        drawSvgPath("M55 90 V56 H66 L68 43 H55 V35 C55 31 56 29 61 29 H68 V18 C66 17 61 17 57 17 C47 17 41 23 41 34 V43 H31 V56 H41 V90 Z", whiteFill)
      }
      "soc_x" -> {
        canvas.drawRoundRect(RectF(10f * s, 10f * s, 90f * s, 90f * s), 22f * s, 22f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") })
        drawSvgPath("M26 26 H38 L53 46 L70 26 H77 L56 51 L78 76 H66 L50 55 L32 76 H25 L47 50 Z", whiteFill)
      }
      "soc_linkedin" -> {
        canvas.drawRoundRect(RectF(10f * s, 10f * s, 90f * s, 90f * s), 18f * s, 18f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0A66C2") })
        canvas.drawCircle(31f * s, 31f * s, 5.2f * s, whiteFill)
        canvas.drawRoundRect(RectF(26f * s, 41f * s, 36f * s, 74f * s), 2f * s, 2f * s, whiteFill)
        drawSvgPath("M44 41 H54 V46 C56 42 61 40 66 40 C75 40 78 46 78 56 V74 H68 V58 C68 52 66 49 61 49 C56 49 54 53 54 58 V74 H44 Z", whiteFill)
      }
      "soc_whatsapp" -> {
        val green = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#25D366") }
        canvas.drawCircle(50f * s, 48f * s, 39f * s, green)
        drawSvgPath("M18 72 L13 88 L30 82 Z", green)
        val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Color.WHITE; strokeWidth = 5f * s }
        canvas.drawCircle(50f * s, 48f * s, 26f * s, inner)
        drawSvgPath("M39 36 C37 36 35 39 36 42 C38 51 47 60 56 62 C59 63 62 61 62 59 L60 54 C59 53 57 53 55 54 L53 55 C48 53 45 50 43 45 L44 43 C45 41 45 39 44 38 Z", whiteFill)
      }
      "soc_telegram" -> {
        val blue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#229ED9") }
        canvas.drawCircle(50f * s, 50f * s, 41f * s, blue)
        drawSvgPath("M23 50 L73 30 L64 73 L49 59 L40 67 L42 54 L63 38 L37 52 Z", whiteFill)
      }
      "soc_threads" -> {
        canvas.drawRoundRect(RectF(10f * s, 10f * s, 90f * s, 90f * s), 22f * s, 22f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") })
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.WHITE
          textSize = 56f * s
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
          textAlign = Paint.Align.CENTER
        }
        canvas.drawText("@", 50f * s, 68f * s, tp)
      }
      "soc_snapchat" -> {
        canvas.drawRoundRect(RectF(10f * s, 10f * s, 90f * s, 90f * s), 22f * s, 22f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFC00") })
        val darkStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Color.parseColor("#0F172A"); strokeWidth = 4.5f * s }
        val ghostD = "M50 22 C37 22 33 32 33 44 C30 45 27 46 27 48 C27 50 31 51 32 53 C31 59 24 63 22 65 C25 67 29 68 32 69 C33 74 39 75 44 74 C47 74 50 77 50 77 C50 77 53 74 56 74 C61 75 67 74 68 69 C71 68 75 67 78 65 C76 63 69 59 68 53 C69 51 73 50 73 48 C73 46 70 45 67 44 C67 32 63 22 50 22 Z"
        drawSvgPath(ghostD, whiteFill)
        drawSvgPath(ghostD, darkStroke)
      }
      "soc_subscribe" -> drawBadgeText("SUBSCRIBE", Color.parseColor("#EF4444"), Color.parseColor("#B91C1C"), pillCorner = 24f, fontSize = 13.5f)
      "soc_follow" -> drawBadgeText("FOLLOW US", Color.parseColor("#4F46E5"), Color.parseColor("#EC4899"), pillCorner = 24f, fontSize = 13.5f)
      "soc_like_counter" -> drawBadgeText("♥ 10.5K", Color.parseColor("#E11D48"), Color.parseColor("#FB7185"), pillCorner = 24f, fontSize = 16f)

      // --- 3D GRAPHICS ---
      "3d_cube" -> {
        drawSvgPath("M50 10 L86 28 L50 46 L14 28 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#A5B4FC") })
        drawSvgPath("M14 28 L50 46 V88 L14 70 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor })
        drawSvgPath("M86 28 L50 46 V88 L86 70 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryColor })
      }
      "3d_sphere" -> {
        val rad = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = RadialGradient(36f * s, 34f * s, 52f * s, intArrayOf(Color.WHITE, primaryColor, secondaryColor), floatArrayOf(0f, 0.35f, 1f), Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(50f * s, 50f * s, 40f * s, rad)
      }
      "3d_pyramid" -> {
        drawSvgPath("M50 10 L14 78 L50 90 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColor })
        drawSvgPath("M50 10 L86 78 L50 90 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryColor })
      }
      "3d_cylinder" -> {
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(18f * s, 0f, 82f * s, 0f, primaryColor, secondaryColor, Shader.TileMode.CLAMP)
        }
        canvas.drawOval(RectF(18f * s, 64f * s, 82f * s, 88f * s), fill2)
        canvas.drawRect(RectF(18f * s, 26f * s, 82f * s, 76f * s), body)
        canvas.drawOval(RectF(18f * s, 14f * s, 82f * s, 38f * s), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#A7F3D0") })
      }
      "3d_ring" -> {
        val ringP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 20f * s
          shader = LinearGradient(15f * s, 15f * s, 85f * s, 85f * s, Color.parseColor("#FDE047"), primaryColor, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(50f * s, 50f * s, 30f * s, ringP)
        val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 5f * s; color = Color.WHITE.and(0x99FFFFFF.toInt()); strokeCap = Paint.Cap.ROUND }
        canvas.drawArc(RectF(23f * s, 23f * s, 77f * s, 77f * s), 205f, 75f, false, highlight)
      }
      "3d_heart" -> {
        val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = RadialGradient(36f * s, 34f * s, 56f * s, intArrayOf(Color.parseColor("#FDA4AF"), primaryColor, Color.parseColor("#9F1239")), null, Shader.TileMode.CLAMP)
        }
        drawSvgPath("M50 28 C50 10 14 10 12 38 C10 62 36 78 50 90 C64 78 90 62 88 38 C86 10 50 10 50 28 Z", hp)
      }
      "3d_star" -> {
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(12f * s, 10f * s, 88f * s, 90f * s, Color.parseColor("#FEF08A"), Color.parseColor("#D97706"), Shader.TileMode.CLAMP)
        }
        drawSvgPath("M50 10 L61 36 L90 38 L68 57 L75 86 L50 70 L25 86 L32 57 L10 38 L39 36 Z", sp)
      }
      "3d_trophy" -> {
        val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(20f * s, 15f * s, 80f * s, 85f * s, Color.parseColor("#FEF08A"), Color.parseColor("#EA580C"), Shader.TileMode.CLAMP)
        }
        drawSvgPath("M28 18 H72 V40 C72 56 62 65 50 65 C38 65 28 56 28 40 Z", gp)
        canvas.drawRect(RectF(45f * s, 63f * s, 55f * s, 78f * s), gp)
        canvas.drawRoundRect(RectF(32f * s, 76f * s, 68f * s, 86f * s), 4f * s, 4f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#9A3412") })
      }

      // --- GRAPHICS ---
      "sunflower" -> {
        val petal = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FBBF24") }
        val green = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#16A34A") }
        canvas.drawRect(RectF(46f * s, 56f * s, 54f * s, 92f * s), green)
        drawSvgPath("M50 76 C64 66 78 68 76 78 C72 86 58 84 50 76 Z", green)
        drawSvgPath("M50 76 C36 66 22 68 24 78 C28 86 42 84 50 76 Z", green)
        for (i in 0 until 10) {
          val a = i * 36f
          canvas.save()
          canvas.rotate(a, 50f * s, 40f * s)
          canvas.drawOval(RectF(43f * s, 10f * s, 57f * s, 32f * s), petal)
          canvas.restore()
        }
        canvas.drawCircle(50f * s, 40f * s, 15f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#92400E") })
      }
      "rainbow" -> {
        val colors = listOf("#F43F5E", "#F59E0B", "#10B981", "#3B82F6")
        colors.forEachIndexed { idx, hex ->
          val r = (39f - idx * 7.5f) * s
          val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 6.5f * s; color = Color.parseColor(hex); strokeCap = Paint.Cap.ROUND }
          canvas.drawArc(RectF(50f * s - r, 68f * s - r, 50f * s + r, 68f * s + r), 180f, 180f, false, p)
        }
        canvas.drawCircle(20f * s, 72f * s, 11f * s, whiteFill)
        canvas.drawCircle(80f * s, 72f * s, 11f * s, whiteFill)
      }
      "blob" -> {
        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(10f * s, 15f * s, 90f * s, 85f * s, primaryColor, secondaryColor, Shader.TileMode.CLAMP)
        }
        drawSvgPath("M44 12 C62 8 84 20 88 40 C92 60 80 86 58 88 C36 90 14 78 12 56 C10 34 26 16 44 12 Z", bp)
      }
      "sparkles" -> {
        drawSvgPath("M42 14 L49 38 L73 45 L49 52 L42 76 L35 52 L11 45 L35 38 Z", fill)
        drawSvgPath("M75 12 L79 23 L90 27 L79 31 L75 42 L71 31 L60 27 L71 23 Z", fill2)
        drawSvgPath("M72 60 L75 68 L83 71 L75 74 L72 82 L69 74 L61 71 L69 68 Z", fill2)
      }
      "megaphone" -> {
        drawSvgPath("M18 42 H36 L74 22 V72 L36 52 H18 Z", fill)
        drawSvgPath("M28 52 L34 78 H44 L38 52 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155") })
        canvas.drawOval(RectF(70f * s, 22f * s, 80f * s, 72f * s), fill2)
      }
      "coffee" -> {
        canvas.drawRoundRect(RectF(22f * s, 38f * s, 70f * s, 84f * s), 10f * s, 10f * s, fill)
        canvas.drawArc(RectF(60f * s, 44f * s, 82f * s, 68f * s), -90f, 180f, false, stroke)
        drawSvgPath("M36 28 C34 22 40 18 38 12", Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = secondaryColor; strokeWidth = 4f * s; strokeCap = Paint.Cap.ROUND })
        drawSvgPath("M52 28 C50 22 56 18 54 12", Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = secondaryColor; strokeWidth = 4f * s; strokeCap = Paint.Cap.ROUND })
      }
      "gift" -> {
        canvas.drawRoundRect(RectF(18f * s, 42f * s, 82f * s, 88f * s), 8f * s, 8f * s, fill)
        canvas.drawRoundRect(RectF(14f * s, 30f * s, 86f * s, 46f * s), 6f * s, 6f * s, fill)
        canvas.drawRect(RectF(45f * s, 30f * s, 55f * s, 88f * s), fill2)
        canvas.drawCircle(38f * s, 23f * s, 8f * s, fill2)
        canvas.drawCircle(62f * s, 23f * s, 8f * s, fill2)
      }
      "trophy", "ico_award" -> {
        drawSvgPath("M28 18 H72 V42 C72 56 62 66 50 66 C38 66 28 56 28 42 Z", fill)
        canvas.drawRect(RectF(45f * s, 64f * s, 55f * s, 78f * s), fill2)
        canvas.drawRoundRect(RectF(30f * s, 76f * s, 70f * s, 86f * s), 4f * s, 4f * s, fill)
      }
      "bolt", "ico_bolt" -> {
        drawSvgPath("M56 10 L24 54 H48 L42 90 L76 44 H52 Z", fill)
      }
      "crown", "ico_crown" -> {
        drawSvgPath("M14 76 L20 32 L38 50 L50 24 L62 50 L80 32 L86 76 Z", fill)
        canvas.drawCircle(20f * s, 28f * s, 5f * s, fill2)
        canvas.drawCircle(50f * s, 20f * s, 5.5f * s, fill2)
        canvas.drawCircle(80f * s, 28f * s, 5f * s, fill2)
      }
      "camera", "ico_camera" -> {
        canvas.drawRoundRect(RectF(12f * s, 28f * s, 88f * s, 80f * s), 12f * s, 12f * s, fill)
        drawSvgPath("M34 28 L40 16 H60 L66 28 Z", fill)
        canvas.drawCircle(50f * s, 54f * s, 15f * s, whiteStroke)
        canvas.drawCircle(50f * s, 54f * s, 8f * s, fill2)
      }
      "rocket" -> {
        drawSvgPath("M50 10 C66 24 72 46 66 68 H34 C28 46 34 24 50 10 Z", fill)
        drawSvgPath("M34 52 L16 68 H34 Z", fill2)
        drawSvgPath("M66 52 L84 68 H66 Z", fill2)
        drawSvgPath("M42 70 L50 92 L58 70 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") })
        canvas.drawCircle(50f * s, 40f * s, 8f * s, whiteFill)
      }

      // --- STICKERS ---
      "stk_new" -> drawBadgeText("NEW", Color.parseColor("#EF4444"), Color.parseColor("#F97316"), fontSize = 24f)
      "stk_hot" -> drawBadgeText("HOT!", Color.parseColor("#F97316"), Color.parseColor("#EA580C"), fontSize = 24f)
      "stk_sale" -> {
        val star = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E11D48") }
        canvas.drawCircle(50f * s, 50f * s, 42f * s, whiteFill)
        val p = Path()
        for (i in 0 until 24) {
          val rad = if (i % 2 == 0) 40f * s else 31f * s
          val a = -PI / 2 + i * PI / 12
          val px = 50f * s + (rad * cos(a)).toFloat()
          val py = 50f * s + (rad * sin(a)).toFloat()
          if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        canvas.drawPath(p, star)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 22f * s; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        canvas.drawText("SALE", 50f * s, 57f * s, tp)
      }
      "stk_50off" -> drawBadgeText("50% OFF", Color.parseColor("#7C3AED"), Color.parseColor("#EC4899"), fontSize = 18f)
      "stk_live" -> drawBadgeText("● LIVE", Color.parseColor("#DC2626"), Color.parseColor("#EF4444"), fontSize = 20f)
      "stk_pro" -> drawBadgeText("PRO ★", Color.parseColor("#0F172A"), Color.parseColor("#334155"), textColor = Color.parseColor("#FDE047"), fontSize = 20f)
      "stk_top" -> drawBadgeText("TOP PICK", Color.parseColor("#10B981"), Color.parseColor("#059669"), fontSize = 16.5f)
      "stk_free" -> drawBadgeText("FREE", Color.parseColor("#0EA5E9"), Color.parseColor("#2563EB"), fontSize = 23f)
      "stk_vip" -> drawBadgeText("VIP", Color.parseColor("#D97706"), Color.parseColor("#F59E0B"), textColor = Color.parseColor("#0F172A"), fontSize = 25f)
      "stk_5star" -> drawBadgeText("★★★★★", Color.parseColor("#0F172A"), Color.parseColor("#1E293B"), textColor = Color.parseColor("#FACC15"), fontSize = 14.5f)
      "stk_limited" -> drawBadgeText("LIMITED", Color.parseColor("#4F46E5"), Color.parseColor("#6366F1"), fontSize = 16.5f)
      "stk_smile" -> {
        canvas.drawCircle(50f * s, 50f * s, 42f * s, whiteFill)
        canvas.drawCircle(50f * s, 50f * s, 38f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FACC15") })
        val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") }
        canvas.drawCircle(36f * s, 40f * s, 5f * s, dark)
        canvas.drawCircle(64f * s, 40f * s, 5f * s, dark)
        val smileStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Color.parseColor("#0F172A"); strokeWidth = 5.5f * s; strokeCap = Paint.Cap.ROUND }
        canvas.drawArc(RectF(28f * s, 34f * s, 72f * s, 72f * s), 20f, 140f, false, smileStroke)
      }

      // --- CHARTS ---
      "cht_bar" -> {
        canvas.drawRoundRect(RectF(8f * s, 10f * s, 92f * s, 90f * s), 12f * s, 12f * s, whiteFill)
        canvas.drawRoundRect(RectF(18f * s, 52f * s, 32f * s, 80f * s), 4f * s, 4f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#38BDF8") })
        canvas.drawRoundRect(RectF(42f * s, 30f * s, 56f * s, 80f * s), 4f * s, 4f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#6366F1") })
        canvas.drawRoundRect(RectF(66f * s, 20f * s, 80f * s, 80f * s), 4f * s, 4f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#10B981") })
      }
      "cht_area" -> {
        canvas.drawRoundRect(RectF(8f * s, 10f * s, 92f * s, 90f * s), 12f * s, 12f * s, whiteFill)
        val areaP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(0f, 20f * s, 0f, 82f * s, Color.parseColor("#6366F1"), Color.parseColor("#22D3EE"), Shader.TileMode.CLAMP)
        }
        drawSvgPath("M14 78 L34 52 L54 60 L84 24 V80 H14 Z", areaP)
      }
      "cht_donut" -> {
        val r = RectF(18f * s, 18f * s, 82f * s, 82f * s)
        val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 18f * s; color = Color.parseColor("#6366F1") }
        val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 18f * s; color = Color.parseColor("#EC4899") }
        val p3 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 18f * s; color = Color.parseColor("#F59E0B") }
        canvas.drawArc(r, -90f, 160f, false, p1)
        canvas.drawArc(r, 70f, 110f, false, p2)
        canvas.drawArc(r, 180f, 90f, false, p3)
      }
      "cht_progress" -> {
        canvas.drawRoundRect(RectF(8f * s, 12f * s, 92f * s, 88f * s), 12f * s, 12f * s, whiteFill)
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        listOf(28f to "#10B981" to 78f, 50f to "#3B82F6" to 62f, 72f to "#F59E0B" to 48f).forEach { (pair, wFrac) ->
          val (y, hex) = pair
          canvas.drawRoundRect(RectF(16f * s, (y - 6f) * s, 84f * s, (y + 6f) * s), 6f * s, 6f * s, track)
          canvas.drawRoundRect(RectF(16f * s, (y - 6f) * s, wFrac * s, (y + 6f) * s), 6f * s, 6f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(hex) })
        }
      }
      "cht_metric" -> {
        canvas.drawRoundRect(RectF(8f * s, 16f * s, 92f * s, 84f * s), 14f * s, 14f * s, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") })
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 26f * s; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        canvas.drawText("+148%", 50f * s, 54f * s, tp)
        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4ADE80"); textSize = 13f * s; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        canvas.drawText("MONTHLY GROWTH", 50f * s, 72f * s, sub)
      }

      // --- CRISP VECTOR ICONS ---
      "ico_home" -> drawSvgPath("M14 48 L50 18 L86 48 V86 H60 V60 H40 V86 H14 Z", fill)
      "ico_search" -> {
        canvas.drawCircle(42f * s, 42f * s, 23f * s, stroke)
        canvas.drawLine(59f * s, 59f * s, 84f * s, 84f * s, stroke)
      }
      "ico_check" -> {
        canvas.drawCircle(50f * s, 50f * s, 40f * s, fill)
        drawSvgPath("M30 51 L44 65 L71 36", whiteStroke)
      }
      "ico_verified" -> {
        val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2563EB") }
        val p = Path()
        for (i in 0 until 20) {
          val rad = if (i % 2 == 0) 41f * s else 33f * s
          val a = -PI / 2 + i * PI / 10
          val px = 50f * s + (rad * cos(a)).toFloat()
          val py = 50f * s + (rad * sin(a)).toFloat()
          if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        canvas.drawPath(p, badge)
        drawSvgPath("M32 51 L44 63 L69 37", whiteStroke)
      }
      "ico_star" -> drawSvgPath("M50 10 L61 36 L90 38 L68 57 L75 86 L50 70 L25 86 L32 57 L10 38 L39 36 Z", fill)
      "ico_heart" -> drawSvgPath("M50 28 C50 10 12 10 10 38 C8 62 35 79 50 92 C65 79 92 62 90 38 C88 10 50 10 50 28 Z", fill)
      "ico_bell" -> {
        drawSvgPath("M50 14 C34 14 26 26 26 42 V58 L16 70 H84 L74 58 V42 C74 26 66 14 50 14 Z", fill)
        canvas.drawCircle(50f * s, 81f * s, 8f * s, fill)
      }
      "ico_mail" -> {
        canvas.drawRoundRect(RectF(12f * s, 22f * s, 88f * s, 78f * s), 10f * s, 10f * s, fill)
        drawSvgPath("M16 26 L50 54 L84 26", whiteStroke)
      }
      "ico_phone" -> drawSvgPath("M26 16 C20 16 16 22 18 28 C25 56 44 75 72 82 C78 84 84 80 84 74 L78 58 C76 55 72 54 68 56 L60 60 C49 55 45 51 40 40 L44 32 C46 28 45 24 42 22 Z", fill)
      "ico_pin" -> {
        drawSvgPath("M50 10 C31 10 18 24 18 42 C18 65 50 92 50 92 C50 92 82 65 82 42 C82 24 69 10 50 10 Z", fill)
        canvas.drawCircle(50f * s, 41f * s, 13f * s, whiteFill)
      }
      "ico_clock" -> {
        canvas.drawCircle(50f * s, 50f * s, 40f * s, fill)
        drawSvgPath("M50 26 V52 L68 62", whiteStroke)
      }
      "ico_calendar" -> {
        canvas.drawRoundRect(RectF(14f * s, 22f * s, 86f * s, 86f * s), 10f * s, 10f * s, stroke)
        canvas.drawRect(RectF(14f * s, 22f * s, 86f * s, 42f * s), fill)
        canvas.drawCircle(36f * s, 58f * s, 5f * s, fill)
        canvas.drawCircle(50f * s, 58f * s, 5f * s, fill)
        canvas.drawCircle(64f * s, 58f * s, 5f * s, fill)
      }
      "ico_cart" -> {
        drawSvgPath("M14 22 H26 L36 62 H76 L84 32 H30", stroke)
        canvas.drawCircle(40f * s, 78f * s, 6.5f * s, fill)
        canvas.drawCircle(72f * s, 78f * s, 6.5f * s, fill)
      }
      "ico_bag" -> {
        canvas.drawRoundRect(RectF(20f * s, 34f * s, 80f * s, 86f * s), 10f * s, 10f * s, fill)
        canvas.drawArc(RectF(34f * s, 14f * s, 66f * s, 46f * s), 180f, 180f, false, stroke)
      }
      "ico_tag" -> {
        drawSvgPath("M14 14 H52 L88 50 L50 88 L14 52 Z", fill)
        canvas.drawCircle(32f * s, 32f * s, 6f * s, whiteFill)
      }
      "ico_fire" -> {
        drawSvgPath("M52 10 C68 28 84 44 82 64 C80 80 67 90 50 90 C32 90 20 78 20 61 C20 46 30 34 40 24 C40 34 46 38 48 28 C50 20 50 14 52 10 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F97316") })
        drawSvgPath("M50 48 C60 58 66 66 64 76 C62 84 56 88 50 88 C42 88 37 82 37 74 C37 64 44 56 50 48 Z", Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FACC15") })
      }
      "ico_mic" -> {
        canvas.drawRoundRect(RectF(36f * s, 14f * s, 64f * s, 58f * s), 14f * s, 14f * s, fill)
        canvas.drawArc(RectF(24f * s, 28f * s, 76f * s, 70f * s), 0f, 180f, false, stroke)
        canvas.drawLine(50f * s, 70f * s, 50f * s, 86f * s, stroke)
      }
      "ico_music" -> {
        drawSvgPath("M36 68 V24 L80 14 V58", stroke)
        canvas.drawCircle(28f * s, 72f * s, 11f * s, fill)
        canvas.drawCircle(72f * s, 62f * s, 11f * s, fill)
      }
      "ico_play" -> {
        canvas.drawCircle(50f * s, 50f * s, 40f * s, fill)
        drawSvgPath("M41 32 L70 50 L41 68 Z", whiteFill)
      }
      "ico_share" -> {
        canvas.drawLine(28f * s, 50f * s, 72f * s, 24f * s, stroke)
        canvas.drawLine(28f * s, 50f * s, 72f * s, 76f * s, stroke)
        canvas.drawCircle(28f * s, 50f * s, 11f * s, fill)
        canvas.drawCircle(72f * s, 24f * s, 11f * s, fill)
        canvas.drawCircle(72f * s, 76f * s, 11f * s, fill)
      }
      "ico_bookmark" -> drawSvgPath("M26 14 H74 V88 L50 70 L26 88 Z", fill)
      "ico_user" -> {
        canvas.drawCircle(50f * s, 32f * s, 16f * s, fill)
        drawSvgPath("M18 86 C18 64 32 54 50 54 C68 54 82 64 82 86 Z", fill)
      }
      "ico_lock" -> {
        canvas.drawArc(RectF(30f * s, 14f * s, 70f * s, 50f * s), 180f, 180f, false, stroke)
        canvas.drawRoundRect(RectF(20f * s, 40f * s, 80f * s, 86f * s), 10f * s, 10f * s, fill)
        canvas.drawCircle(50f * s, 63f * s, 6f * s, whiteFill)
      }
      "ico_settings" -> {
        for (i in 0 until 8) {
          canvas.save()
          canvas.rotate(i * 45f, 50f * s, 50f * s)
          canvas.drawRoundRect(RectF(43f * s, 10f * s, 57f * s, 26f * s), 4f * s, 4f * s, fill)
          canvas.restore()
        }
        canvas.drawCircle(50f * s, 50f * s, 28f * s, fill)
        canvas.drawCircle(50f * s, 50f * s, 12f * s, whiteFill)
      }
      "ico_globe" -> {
        canvas.drawCircle(50f * s, 50f * s, 38f * s, stroke)
        canvas.drawOval(RectF(32f * s, 12f * s, 68f * s, 88f * s), stroke)
        canvas.drawLine(14f * s, 50f * s, 86f * s, 50f * s, stroke)
      }
      "ico_compass" -> {
        canvas.drawCircle(50f * s, 50f * s, 38f * s, stroke)
        drawSvgPath("M64 32 L54 56 L34 66 L44 42 Z", fill)
      }
      "ico_sun" -> {
        canvas.drawCircle(50f * s, 50f * s, 20f * s, fill)
        for (i in 0 until 8) {
          canvas.save()
          canvas.rotate(i * 45f, 50f * s, 50f * s)
          canvas.drawLine(50f * s, 10f * s, 50f * s, 22f * s, stroke)
          canvas.restore()
        }
      }
      "ico_moon" -> {
        val outer = Path().apply { addCircle(52f * s, 50f * s, 36f * s, Path.Direction.CW) }
        val inner = Path().apply { addCircle(67f * s, 40f * s, 29f * s, Path.Direction.CW) }
        val res = Path().apply { op(outer, inner, Path.Op.DIFFERENCE) }
        canvas.drawPath(res, fill)
      }
      "ico_leaf" -> {
        drawSvgPath("M18 82 C16 42 42 16 84 16 C84 58 58 84 18 82 Z", fill)
        drawSvgPath("M22 78 L68 32", whiteStroke)
      }
      "ico_thumb" -> {
        canvas.drawRoundRect(RectF(14f * s, 44f * s, 30f * s, 84f * s), 5f * s, 5f * s, fill2)
        drawSvgPath("M34 44 L48 16 C53 16 57 20 56 26 L53 40 H78 C84 40 87 45 85 51 L78 78 C77 82 73 84 68 84 H34 Z", fill)
      }
      "ico_chat" -> {
        canvas.drawRoundRect(RectF(12f * s, 18f * s, 88f * s, 72f * s), 16f * s, 16f * s, fill)
        drawSvgPath("M30 70 L20 88 L46 70 Z", fill)
        canvas.drawCircle(34f * s, 45f * s, 4.5f * s, whiteFill)
        canvas.drawCircle(50f * s, 45f * s, 4.5f * s, whiteFill)
        canvas.drawCircle(66f * s, 45f * s, 4.5f * s, whiteFill)
      }
      "ico_download" -> {
        drawSvgPath("M50 14 V62 M30 44 L50 64 L70 44", stroke)
        drawSvgPath("M18 70 V82 H82 V70", stroke)
      }

      // --- MOCKUPS ---
      "mk_phone" -> {
        canvas.drawRoundRect(RectF(26f * s, 8f * s, 74f * s, 92f * s), 10f * s, 10f * s, fill)
        canvas.drawRoundRect(RectF(31f * s, 15f * s, 69f * s, 85f * s), 6f * s, 6f * s, fill2)
        canvas.drawRoundRect(RectF(42f * s, 11f * s, 58f * s, 13.5f * s), 2f * s, 2f * s, fill)
      }
      "mk_laptop" -> {
        canvas.drawRoundRect(RectF(16f * s, 20f * s, 84f * s, 68f * s), 6f * s, 6f * s, fill)
        canvas.drawRoundRect(RectF(21f * s, 25f * s, 79f * s, 63f * s), 3f * s, 3f * s, fill2)
        canvas.drawRoundRect(RectF(8f * s, 70f * s, 92f * s, 78f * s), 4f * s, 4f * s, fill)
      }
      "mk_tablet" -> {
        canvas.drawRoundRect(RectF(18f * s, 12f * s, 82f * s, 88f * s), 8f * s, 8f * s, fill)
        canvas.drawRoundRect(RectF(24f * s, 18f * s, 76f * s, 80f * s), 4f * s, 4f * s, fill2)
        canvas.drawCircle(50f * s, 84f * s, 2.2f * s, whiteFill)
      }
      "mk_poster" -> {
        canvas.drawRoundRect(RectF(20f * s, 10f * s, 80f * s, 90f * s), 4f * s, 4f * s, fill)
        canvas.drawRect(RectF(27f * s, 17f * s, 73f * s, 83f * s), fill2)
        canvas.drawCircle(50f * s, 44f * s, 12f * s, fill)
      }
      "mk_bottle" -> {
        canvas.drawRoundRect(RectF(41f * s, 12f * s, 59f * s, 26f * s), 3f * s, 3f * s, fill2)
        canvas.drawRoundRect(RectF(32f * s, 26f * s, 68f * s, 88f * s), 10f * s, 10f * s, fill)
        canvas.drawRoundRect(RectF(37f * s, 42f * s, 63f * s, 68f * s), 4f * s, 4f * s, whiteFill)
      }
      "mk_card" -> {
        canvas.drawRoundRect(RectF(10f * s, 26f * s, 90f * s, 74f * s), 8f * s, 8f * s, fill)
        canvas.drawCircle(30f * s, 48f * s, 9f * s, fill2)
        canvas.drawRoundRect(RectF(46f * s, 41f * s, 80f * s, 47f * s), 2f * s, 2f * s, whiteFill)
        canvas.drawRoundRect(RectF(46f * s, 53f * s, 72f * s, 58f * s), 2f * s, 2f * s, whiteFill)
      }
      else -> canvas.drawCircle(50f * s, 50f * s, 36f * s, fill)
    }
  }
}
