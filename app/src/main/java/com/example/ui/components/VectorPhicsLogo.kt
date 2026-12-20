package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkIndigoTile
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.LocalStudioPalette

@Composable
fun VectorPhicsLogo(
  modifier: Modifier = Modifier,
  iconSize: Dp = 40.dp,
  showWordmark: Boolean = true,
  subtitle: String? = null,
) {
  val palette = LocalStudioPalette.current
  val corner = iconSize * 0.30f

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(iconSize)
          .clip(RoundedCornerShape(corner))
          .background(DarkIndigoTile)
          .border(
            width = 1.dp,
            color = if (palette.isDark) Color(0xFF28314D) else Color(0xFFE0E7FF),
            shape = RoundedCornerShape(corner),
          ),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.size(iconSize * 0.72f)) {
        val w = size.width
        val h = size.height

        // Crisp white 'V' stroke
        val vPath =
          Path().apply {
            moveTo(w * 0.14f, h * 0.20f)
            lineTo(w * 0.38f, h * 0.82f)
            lineTo(w * 0.56f, h * 0.38f)
          }
        drawPath(
          path = vPath,
          color = Color.White,
          style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Electric Indigo 'P' stroke
        val pPath =
          Path().apply {
            moveTo(w * 0.48f, h * 0.82f)
            lineTo(w * 0.48f, h * 0.24f)
            cubicTo(w * 0.48f, h * 0.16f, w * 0.88f, h * 0.16f, w * 0.88f, h * 0.39f)
            cubicTo(w * 0.88f, h * 0.62f, w * 0.48f, h * 0.62f, w * 0.48f, h * 0.62f)
          }
        drawPath(
          path = pPath,
          color = ElectricIndigo,
          style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }
    }

    if (showWordmark) {
      Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = "Vectorphic",
          style =
            MaterialTheme.typography.headlineMedium.copy(
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = palette.textPrimary,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = palette.textSecondary,
          )
        }
      }
    }
  }
}
