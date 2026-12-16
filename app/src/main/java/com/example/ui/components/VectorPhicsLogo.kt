package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun VectorPhicsLogo(
  modifier: Modifier = Modifier,
  iconSize: Dp = 32.dp,
  showWordmark: Boolean = true,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Canvas(modifier = Modifier.size(iconSize)) {
      val w = size.width
      val h = size.height

      val bgBrush =
        Brush.linearGradient(
          colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81)),
          start = Offset(0f, 0f),
          end = Offset(w, h),
        )
      drawRoundRect(
        brush = bgBrush,
        size = size,
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
      )

      val vPath =
        Path().apply {
          moveTo(w * 0.22f, h * 0.28f)
          lineTo(w * 0.42f, h * 0.72f)
          lineTo(w * 0.58f, h * 0.38f)
        }
      drawPath(
        path = vPath,
        color = Color.White,
        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      val pBrush =
        Brush.linearGradient(
          colors = listOf(Color(0xFF8B5CF6), Color(0xFF3B82F6), Color(0xFF06B6D4)),
          start = Offset(w * 0.35f, h * 0.2f),
          end = Offset(w * 0.9f, h * 0.8f),
        )
      val pPath =
        Path().apply {
          moveTo(w * 0.45f, h * 0.72f)
          lineTo(w * 0.45f, h * 0.32f)
          cubicTo(w * 0.45f, h * 0.20f, w * 0.75f, h * 0.20f, w * 0.75f, h * 0.38f)
          cubicTo(w * 0.75f, h * 0.56f, w * 0.45f, h * 0.56f, w * 0.45f, h * 0.56f)
        }
      drawPath(
        path = pPath,
        brush = pBrush,
        style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }

    if (showWordmark) {
      Text(
        text = "Vectorphics",
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.Bold,
          color = Color.White,
        ),
      )
    }
  }
}
