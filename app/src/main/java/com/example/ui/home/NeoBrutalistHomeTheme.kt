package com.example.ui.home

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.example.R

// Warm cream/stone Neumorphic ("Soft UI") home palette tokens
internal val NeoYellow = Color(0xFFF0A72B)
internal val NeoPink = Color(0xFFF0A72B)
internal val NeoPurple = Color(0xFFF0A72B)
internal val NeoCream = Color(0xFFEFEDE6)
internal val NeoCreamStripe = Color(0xFFEAE7DF)
internal val NeoBlack = Color(0xFF1A1815)
internal val NeoWhite = Color(0xFFF6F4EF)
internal val NeoRatioText = Color(0xFF6E6A61)
internal val NeoMutedText = Color(0xFF6E6A61)
internal val NeoInactiveTab = Color(0xFF8B867C)
internal val NeoLogoPurple = Color(0xFF7B61FF)
internal val NeoLogoBlack = Color(0xFF000000)

// Local bundled Space Grotesk family (no downloadable fonts)
internal val NeoSpaceGrotesk =
  FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
  )

internal enum class PlatformIconKind {
  IG,
  FB,
  YT,
  X,
  LI,
  TT,
  PI,
  WA,
  ME,
  PR,
}

internal data class PlatformTemplate(
  val name: String,
  val displayTitle: String,
  val sizeLabel: String,
  val widthPx: Int,
  val heightPx: Int,
  val ratio: String,
  val color: Color,
  val icon: PlatformIconKind,
  val defaultPpi: Int,
  val globalIndex: Int,
)

internal data class PlatformTemplateGroup(
  val name: String,
  val templates: List<PlatformTemplate>,
)

internal val PLATFORM_TEMPLATE_GROUPS: List<PlatformTemplateGroup> = run {
  var idx = 0
  fun tpl(
    group: String,
    name: String,
    w: Int,
    h: Int,
    ratio: String,
    colorHex: Long,
    icon: PlatformIconKind,
  ): PlatformTemplate {
    val display = if (group == "More platforms") name else "$group ${name.lowercase()}"
    val ppi = if (icon == PlatformIconKind.PR) 300 else 72
    return PlatformTemplate(
      name = name,
      displayTitle = display,
      sizeLabel = "${w}×${h}",
      widthPx = w,
      heightPx = h,
      ratio = ratio,
      color = Color(colorHex),
      icon = icon,
      defaultPpi = ppi,
      globalIndex = idx++,
    )
  }

  listOf(
    PlatformTemplateGroup(
      name = "Instagram",
      templates = listOf(
        tpl("Instagram", "Post", 1080, 1080, "1:1", 0xFFFF4F7B, PlatformIconKind.IG),
        tpl("Instagram", "Portrait", 1080, 1350, "4:5", 0xFFFF4F7B, PlatformIconKind.IG),
        tpl("Instagram", "Story / Reel", 1080, 1920, "9:16", 0xFFFF4F7B, PlatformIconKind.IG),
        tpl("Instagram", "Profile photo", 320, 320, "1:1", 0xFFFF4F7B, PlatformIconKind.ME),
      ),
    ),
    PlatformTemplateGroup(
      name = "Facebook",
      templates = listOf(
        tpl("Facebook", "Post", 1200, 630, "1.91:1", 0xFF1877F2, PlatformIconKind.FB),
        tpl("Facebook", "Cover photo", 820, 312, "2.6:1", 0xFF1877F2, PlatformIconKind.FB),
        tpl("Facebook", "Profile photo", 170, 170, "1:1", 0xFF1877F2, PlatformIconKind.ME),
        tpl("Facebook", "Story", 1080, 1920, "9:16", 0xFF1877F2, PlatformIconKind.FB),
      ),
    ),
    PlatformTemplateGroup(
      name = "YouTube",
      templates = listOf(
        tpl("YouTube", "Thumbnail", 1280, 720, "16:9", 0xFFFF2D2D, PlatformIconKind.YT),
        tpl("YouTube", "Channel banner", 2560, 1440, "16:9", 0xFFFF2D2D, PlatformIconKind.YT),
        tpl("YouTube", "Profile photo", 800, 800, "1:1", 0xFFFF2D2D, PlatformIconKind.ME),
      ),
    ),
    PlatformTemplateGroup(
      name = "More platforms",
      templates = listOf(
        tpl("More platforms", "X post", 1600, 900, "16:9", 0xFF111111, PlatformIconKind.X),
        tpl("More platforms", "LinkedIn post", 1200, 627, "1.91:1", 0xFF0A66C2, PlatformIconKind.LI),
        tpl("More platforms", "Pinterest pin", 1000, 1500, "2:3", 0xFFE60023, PlatformIconKind.PI),
        tpl("More platforms", "TikTok video", 1080, 1920, "9:16", 0xFF00B8AD, PlatformIconKind.TT),
        tpl("More platforms", "WhatsApp status", 1080, 1920, "9:16", 0xFF25D366, PlatformIconKind.WA),
        tpl("More platforms", "A4 print", 2480, 3508, "1:1.41", 0xFF7B61FF, PlatformIconKind.PR),
      ),
    ),
  )
}

/**
 * Draws a soft translucent Neumorphic ambient drop shadow behind any rounded box or circle.
 * Preserves crisp hard offset shadow when NeoLogoPurple is explicitly passed (for the original VP logo).
 */
internal fun Modifier.neoHardShadow(
  offsetX: Dp = 0.dp,
  offsetY: Dp = 5.dp,
  cornerRadius: Dp = 14.dp,
  color: Color = NeoBlack,
  isCircle: Boolean = false,
): Modifier =
  this.drawBehind {
    val ox = offsetX.toPx()
    val oy = offsetY.toPx()
    val isLogoShadow = color == NeoLogoPurple
    val resolvedColor =
      when {
        isLogoShadow -> color
        color == NeoBlack || color == Color.Black -> Color(0x1E3A342B)
        else -> color.copy(alpha = 0.24f)
      }
    if (isCircle) {
      val radius = minOf(size.width, size.height) / 2f
      drawCircle(
        color = resolvedColor.copy(alpha = resolvedColor.alpha * 0.45f),
        radius = radius + 2.dp.toPx(),
        center = Offset(size.width / 2f + ox, size.height / 2f + oy * 0.9f),
      )
      drawCircle(
        color = resolvedColor,
        radius = radius,
        center = Offset(size.width / 2f + ox, size.height / 2f + oy * 0.65f),
      )
    } else {
      val cr = cornerRadius.toPx()
      if (isLogoShadow) {
        drawRoundRect(
          color = resolvedColor,
          topLeft = Offset(ox, oy),
          size = size,
          cornerRadius = CornerRadius(cr, cr),
        )
      } else {
        val expand = 2.dp.toPx()
        drawRoundRect(
          color = resolvedColor.copy(alpha = resolvedColor.alpha * 0.45f),
          topLeft = Offset(ox - expand, oy * 0.9f - expand * 0.2f),
          size = Size(size.width + expand * 2f, size.height + expand * 1.4f),
          cornerRadius = CornerRadius(cr + expand, cr + expand),
        )
        drawRoundRect(
          color = resolvedColor,
          topLeft = Offset(ox, oy * 0.7f),
          size = size,
          cornerRadius = CornerRadius(cr, cr),
        )
      }
    }
  }

/**
 * Respects Android's system "Remove animations" / reduced motion accessibility preference.
 */
@Composable
internal fun rememberPrefersReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    runCatching {
      val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      )
      scale == 0f
    }.getOrDefault(false)
  }
}

/**
 * Renders the exact 24x24 SVG platform logo marks from the user's HTML spec.
 */
@Composable
internal fun PlatformSvgIcon(
  kind: PlatformIconKind,
  tileColor: Color,
  modifier: Modifier = Modifier.size(26.dp),
) {
  val context = LocalContext.current
  val boldTypeface = remember(context) {
    runCatching {
      val tf = ResourcesCompat.getFont(context, R.font.space_grotesk)
      android.graphics.Typeface.create(tf, android.graphics.Typeface.BOLD)
    }.getOrDefault(android.graphics.Typeface.DEFAULT_BOLD)
  }

  Canvas(modifier = modifier) {
    val sx = size.width / 24f
    val sy = size.height / 24f
    val stroke2 = Stroke(width = 2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val stroke26 = Stroke(width = 2.6f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round)

    when (kind) {
      PlatformIconKind.IG -> {
        drawRoundRect(
          color = NeoWhite,
          topLeft = Offset(4f * sx, 4f * sy),
          size = Size(16f * sx, 16f * sy),
          cornerRadius = CornerRadius(5f * sx, 5f * sy),
          style = stroke2,
        )
        drawCircle(
          color = NeoWhite,
          radius = 3.6f * sx,
          center = Offset(12f * sx, 12f * sy),
          style = stroke2,
        )
        drawCircle(
          color = NeoWhite,
          radius = 1.3f * sx,
          center = Offset(17f * sx, 7f * sy),
        )
      }
      PlatformIconKind.FB -> {
        val p = Path().apply {
          moveTo(13.5f * sx, 21f * sy)
          lineTo(13.5f * sx, 13.5f * sy)
          lineTo(16f * sx, 13.5f * sy)
          lineTo(16.5f * sx, 10.5f * sy)
          lineTo(13.5f * sx, 10.5f * sy)
          lineTo(13.5f * sx, 8.7f * sy)
          cubicTo(13.5f * sx, 7.8f * sy, 13.8f * sx, 7.2f * sy, 15.1f * sx, 7.2f * sy)
          lineTo(16.6f * sx, 7.2f * sy)
          lineTo(16.6f * sx, 4.5f * sy)
          cubicTo(16.3f * sx, 4.5f * sy, 15.4f * sx, 4.4f * sy, 14.4f * sx, 4.4f * sy)
          cubicTo(12.1f * sx, 4.4f * sy, 10.5f * sx, 5.8f * sy, 10.5f * sx, 8.4f * sy)
          lineTo(10.5f * sx, 10.5f * sy)
          lineTo(7.5f * sx, 10.5f * sy)
          lineTo(7.5f * sx, 13.5f * sy)
          lineTo(10f * sx, 13.5f * sy)
          lineTo(10f * sx, 21f * sy)
          close()
        }
        drawPath(p, color = NeoWhite, style = Fill)
      }
      PlatformIconKind.YT -> {
        drawRoundRect(
          color = NeoWhite,
          topLeft = Offset(3f * sx, 6f * sy),
          size = Size(18f * sx, 12f * sy),
          cornerRadius = CornerRadius(4f * sx, 4f * sy),
        )
        val tri = Path().apply {
          moveTo(10f * sx, 9.5f * sy)
          lineTo(10f * sx, 14.5f * sy)
          lineTo(14.5f * sx, 12f * sy)
          close()
        }
        drawPath(tri, color = tileColor, style = Fill)
      }
      PlatformIconKind.X -> {
        drawLine(
          color = NeoWhite,
          start = Offset(5f * sx, 4f * sy),
          end = Offset(19f * sx, 20f * sy),
          strokeWidth = 2.6f * sx,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = NeoWhite,
          start = Offset(19f * sx, 4f * sy),
          end = Offset(5f * sx, 20f * sy),
          strokeWidth = 2.6f * sx,
          cap = StrokeCap.Round,
        )
      }
      PlatformIconKind.LI -> {
        val paint = android.graphics.Paint().apply {
          color = android.graphics.Color.WHITE
          textSize = 14f * sx
          textAlign = android.graphics.Paint.Align.CENTER
          typeface = boldTypeface
          isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText("in", 12f * sx, 17.5f * sy, paint)
      }
      PlatformIconKind.TT -> {
        val stem = Path().apply {
          moveTo(13f * sx, 4f * sy)
          lineTo(13f * sx, 14.5f * sy)
        }
        drawPath(stem, color = NeoWhite, style = stroke26)
        drawArc(
          color = NeoWhite,
          startAngle = 0f,
          sweepAngle = 270f,
          useCenter = false,
          topLeft = Offset(7f * sx, 11.5f * sy),
          size = Size(6f * sx, 6f * sy),
          style = stroke26,
        )
        val flag = Path().apply {
          moveTo(13f * sx, 4f * sy)
          cubicTo(13.4f * sx, 6.4f * sy, 15f * sx, 7.8f * sy, 17.5f * sx, 8f * sy)
        }
        drawPath(flag, color = NeoWhite, style = stroke26)
      }
      PlatformIconKind.PI -> {
        val paint = android.graphics.Paint().apply {
          color = android.graphics.Color.WHITE
          textSize = 17f * sx
          textAlign = android.graphics.Paint.Align.CENTER
          typeface = boldTypeface
          isAntiAlias = true
        }
        drawContext.canvas.nativeCanvas.drawText("P", 12f * sx, 18f * sy, paint)
      }
      PlatformIconKind.WA -> {
        val bubble = Path().apply {
          moveTo(12f * sx, 4f * sy)
          cubicTo(16.42f * sx, 4f * sy, 20f * sx, 7.58f * sy, 20f * sx, 12f * sy)
          cubicTo(20f * sx, 16.42f * sy, 16.42f * sx, 20f * sy, 12f * sx, 20f * sy)
          cubicTo(10.6f * sx, 20f * sy, 9.28f * sx, 19.63f * sy, 8.1f * sx, 18.9f * sy)
          lineTo(4f * sx, 20f * sy)
          lineTo(5.1f * sx, 16f * sy)
          cubicTo(4.37f * sx, 14.8f * sy, 4f * sx, 13.45f * sy, 4f * sx, 12f * sy)
          cubicTo(4f * sx, 7.58f * sy, 7.58f * sx, 4f * sy, 12f * sx, 4f * sy)
          close()
        }
        drawPath(bubble, color = NeoWhite, style = stroke2)
        val phone = Path().apply {
          moveTo(9.5f * sx, 9f * sy)
          cubicTo(9.5f * sx, 12f * sy, 12f * sx, 14.5f * sy, 15f * sx, 14.5f * sy)
        }
        drawPath(phone, color = NeoWhite, style = stroke2)
      }
      PlatformIconKind.ME -> {
        drawCircle(
          color = NeoWhite,
          radius = 3.5f * sx,
          center = Offset(12f * sx, 8.5f * sy),
        )
        val body = Path().apply {
          moveTo(5f * sx, 20f * sy)
          cubicTo(5f * sx, 16f * sy, 8f * sx, 14f * sy, 12f * sx, 14f * sy)
          cubicTo(16f * sx, 14f * sy, 19f * sx, 16f * sy, 19f * sx, 20f * sy)
          close()
        }
        drawPath(body, color = NeoWhite, style = Fill)
      }
      PlatformIconKind.PR -> {
        val doc = Path().apply {
          moveTo(7f * sx, 3f * sy)
          lineTo(14f * sx, 3f * sy)
          lineTo(18f * sx, 7f * sy)
          lineTo(18f * sx, 21f * sy)
          lineTo(7f * sx, 21f * sy)
          close()
        }
        drawPath(doc, color = NeoWhite, style = stroke2)
      }
    }
  }
}

/**
 * Colored 44dp rounded tile with 2.5dp black outline used on every folder template card.
 */
@Composable
internal fun NeoPlatformTile(
  kind: PlatformIconKind,
  tileColor: Color,
  modifier: Modifier = Modifier,
) {
  androidx.compose.foundation.layout.Box(
    modifier =
      modifier.size(44.dp)
        .background(tileColor, RoundedCornerShape(10.dp))
        .border(2.5.dp, NeoBlack, RoundedCornerShape(10.dp)),
    contentAlignment = androidx.compose.ui.Alignment.Center,
  ) {
    PlatformSvgIcon(kind = kind, tileColor = tileColor, modifier = Modifier.size(26.dp))
  }
}
