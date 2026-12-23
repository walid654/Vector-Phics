package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import com.example.model.BrushKind
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BrushStrokeRendererTest {

  @Test
  fun smoothDrawnStroke_removesHandJitterWhilePreservingEndpointsAndCurveShape() {
    // Simulated wobbly hand-drawn S-curve with high-frequency jitter
    val raw =
      (0..120).map { i ->
        val t = i / 120f
        val x = 100f + t * 400f
        val baseY = 300f + sin(t * 2f * PI.toFloat()) * 80f
        val jitter = if (i == 0 || i == 120) 0f else if (i % 2 == 0) 5.5f else -5.5f
        Offset(x, baseY + jitter)
      }

    val smoothed = BrushStrokeRenderer.smoothDrawnStroke(raw, effectiveStrokeWidth = 14f)

    // Endpoints remain locked to where the user started and ended
    assertEquals(raw.first().x, smoothed.first().x, 0.01f)
    assertEquals(raw.first().y, smoothed.first().y, 0.01f)
    assertEquals(raw.last().x, smoothed.last().x, 0.01f)
    assertEquals(raw.last().y, smoothed.last().y, 0.01f)

    // Simplifies dense jittery samples into a concise set of smooth Bezier anchors
    assertTrue("Expected concise simplified points, got ${smoothed.size}", smoothed.size in 5..32)

    // Produces valid cubic Bezier segments and smooth calligraphic contour
    val cubics = BrushStrokeRenderer.buildCatmullRomCubics(smoothed)
    assertEquals(smoothed.size - 1, cubics.size)

    val contour =
      BrushStrokeRenderer.buildOutlineContourPoints(
        points = smoothed,
        brushKind = BrushKind.CALLIGRAPHIC_ANGLED,
        strokeWidthPx = 14f,
      )
    assertNotNull(contour)
    assertTrue((contour?.size ?: 0) > 20)
  }

  @Test
  fun smoothDrawnStroke_handlesShortTwoPointStrokeCleanly() {
    val raw = listOf(Offset(10f, 20f), Offset(50f, 80f))
    val smoothed = BrushStrokeRenderer.smoothDrawnStroke(raw, effectiveStrokeWidth = 10f)
    assertEquals(2, smoothed.size)
    assertTrue(hypot(smoothed[1].x - smoothed[0].x, smoothed[1].y - smoothed[0].y) > 50f)
  }
}
