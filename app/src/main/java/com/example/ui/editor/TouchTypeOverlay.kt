package com.example.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.CharTransform
import com.example.model.TextElement
import com.example.model.TextPathAndTouchHelper
import com.example.model.TouchGlyphLayout
import com.example.ui.theme.ElectricIndigo
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class TouchDragMode { NONE, MOVE, SCALE, ROTATE }

private val TouchInk = Color(0xFF0F172A)
private val TouchYellow = Color(0xFFFFD600)

/**
 * Interactive Adobe Illustrator-style Touch Type overlay rendered over the selected [TextElement].
 * Tap any individual letter (e.g., 'A' in "WALID") to select ONLY that letter, drag its corner
 * handle to resize it bigger/smaller, drag inside it to shift baseline/kerning, or drag the top
 * knob to rotate it independently.
 */
@Composable
fun TouchTypeCanvasOverlay(
  element: TextElement,
  selectedCharIndex: Int?,
  artboardLeftPx: Int,
  artboardTopPx: Int,
  effectiveScale: Float,
  onSelectChar: (Int?) -> Unit,
  onBeginGesture: () -> Unit,
  onUpdateCharLive: (String, Int, CharTransform) -> Unit,
  onCommitGesture: () -> Unit,
  onTapOutside: (Offset) -> Unit = {},
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val offX = (element.x * effectiveScale).roundToInt()
  val offY = (element.y * effectiveScale).roundToInt()
  val rightPx = ((element.x + element.width) * effectiveScale).roundToInt()
  val bottomPx = ((element.y + element.height) * effectiveScale).roundToInt()
  val elW = (rightPx - offX).coerceAtLeast(1)
  val elH = (bottomPx - offY).coerceAtLeast(1)

  val layouts =
    remember(element, effectiveScale, elW, elH) {
      TextPathAndTouchHelper.computeTouchGlyphLayouts(
        context = context,
        textEl = element,
        boxW = elW.toFloat(),
        boxH = elH.toFloat(),
        scale = effectiveScale,
      )
    }

  val latestEl by rememberUpdatedState(element)
  val latestLayouts by rememberUpdatedState(layouts)
  val latestSelIdx by rememberUpdatedState(selectedCharIndex)
  val latestScale by rememberUpdatedState(effectiveScale)

  val handleHitPx = with(density) { 26.dp.toPx() }
  val rotateGapPx = with(density) { 28.dp.toPx() }

  Box(
    modifier =
      Modifier.offset { IntOffset(artboardLeftPx + offX, artboardTopPx + offY) }
        .wrapContentSize(align = Alignment.TopStart, unbounded = true)
        .size(width = with(density) { elW.toDp() }, height = with(density) { elH.toDp() })
        .graphicsLayer { rotationZ = element.rotationDeg }
        .pointerInput(element.id) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true)
            val downPos = down.position
            val currentLayouts = latestLayouts
            val curSel = latestSelIdx?.let { idx -> currentLayouts.firstOrNull { it.charIndex == idx } }

            var mode = TouchDragMode.NONE
            var targetGlyph: TouchGlyphLayout? = null
            var startTransform = CharTransform()
            var startDist = 1f
            var startAngleDeg = 0f

            if (curSel != null) {
              val scaleHandle = Offset(curSel.boxRight, curSel.boxBottom)
              val rotateHandle = Offset(curSel.centerX, curSel.boxTop - rotateGapPx)
              when {
                (downPos - scaleHandle).getDistance() <= handleHitPx -> {
                  mode = TouchDragMode.SCALE
                  targetGlyph = curSel
                  startTransform = curSel.transform
                  startDist = hypot(downPos.x - curSel.centerX, downPos.y - curSel.centerY).coerceAtLeast(8f)
                }
                (downPos - rotateHandle).getDistance() <= handleHitPx -> {
                  mode = TouchDragMode.ROTATE
                  targetGlyph = curSel
                  startTransform = curSel.transform
                  startAngleDeg = Math.toDegrees(atan2((downPos.y - curSel.centerY).toDouble(), (downPos.x - curSel.centerX).toDouble())).toFloat()
                }
              }
            }

            if (mode == TouchDragMode.NONE) {
              // Hit-test individual glyphs (prefer selected if overlapping)
              val hitGlyph =
                if (curSel != null &&
                  downPos.x in (curSel.boxLeft - 6f)..(curSel.boxRight + 6f) &&
                  downPos.y in (curSel.boxTop - 6f)..(curSel.boxBottom + 6f)
                ) {
                  curSel
                } else {
                  currentLayouts.firstOrNull { g ->
                    g.glyph.isNotBlank() &&
                      downPos.x in (g.boxLeft - 6f)..(g.boxRight + 6f) &&
                      downPos.y in (g.boxTop - 6f)..(g.boxBottom + 6f)
                  }
                }
              if (hitGlyph != null) {
                onSelectChar(hitGlyph.charIndex)
                targetGlyph = hitGlyph
                startTransform = hitGlyph.transform
                mode = TouchDragMode.MOVE
              } else {
                // Convert back to screen coordinates and notify outside tap
                onTapOutside(Offset((artboardLeftPx + offX) + downPos.x, (artboardTopPx + offY) + downPos.y))
                return@awaitEachGesture
              }
            }

            val glyph = targetGlyph ?: return@awaitEachGesture
            val effTextPx = (latestEl.fontSizeSp * latestScale).coerceAtLeast(6f)
            var dragged = false
            val downGlobal = downPos

            drag(down.id) { change ->
              change.consume()
              if (!dragged) {
                dragged = true
                onBeginGesture()
              }
              val p = change.position
              when (mode) {
                TouchDragMode.SCALE -> {
                  val curDist = hypot(p.x - glyph.centerX, p.y - glyph.centerY).coerceAtLeast(6f)
                  val factor = (curDist / startDist).coerceIn(0.25f, 4f)
                  val nextScale = (startTransform.scaleX * factor).coerceIn(0.3f, 3.5f)
                  onUpdateCharLive(
                    latestEl.id,
                    glyph.charIndex,
                    startTransform.copy(scaleX = nextScale, scaleY = nextScale),
                  )
                }
                TouchDragMode.ROTATE -> {
                  val ang = Math.toDegrees(atan2((p.y - glyph.centerY).toDouble(), (p.x - glyph.centerX).toDouble())).toFloat()
                  val nextRot = (startTransform.rotationDeg + (ang - startAngleDeg)).coerceIn(-180f, 180f)
                  onUpdateCharLive(
                    latestEl.id,
                    glyph.charIndex,
                    startTransform.copy(rotationDeg = nextRot),
                  )
                }
                TouchDragMode.MOVE -> {
                  val dxEm = (p.x - downGlobal.x) / effTextPx
                  val dyEm = (p.y - downGlobal.y) / effTextPx
                  onUpdateCharLive(
                    latestEl.id,
                    glyph.charIndex,
                    startTransform.copy(
                      offsetXEm = (startTransform.offsetXEm + dxEm).coerceIn(-4f, 4f),
                      offsetYEm = (startTransform.offsetYEm + dyEm).coerceIn(-4f, 4f),
                    ),
                  )
                }
                TouchDragMode.NONE -> Unit
              }
            }
            if (dragged) {
              onCommitGesture()
            }
          }
        }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
      // Subtle guide boxes around every clickable letter
      layouts.forEach { g ->
        if (g.glyph.isBlank()) return@forEach
        val isSel = g.charIndex == selectedCharIndex
        if (!isSel) {
          drawRect(
            color = ElectricIndigo.copy(alpha = 0.28f),
            topLeft = Offset(g.boxLeft, g.boxTop),
            size = Size(g.width, g.height),
            style = Stroke(width = 1.dp.toPx(), pathEffect = dash),
          )
        }
      }

      // Highlight ONLY the currently selected letter with crisp Illustrator-style controls
      val sel = layouts.firstOrNull { it.charIndex == selectedCharIndex }
      if (sel != null) {
        rotate(degrees = sel.transform.rotationDeg, pivot = Offset(sel.centerX, sel.centerY)) {
          drawRect(
            color = ElectricIndigo,
            topLeft = Offset(sel.boxLeft, sel.boxTop),
            size = Size(sel.width, sel.height),
            style = Stroke(width = 1.8.dp.toPx()),
          )
        }

        // Bottom-right Scale Handle (drag bigger / smaller!)
        val sh = Offset(sel.boxRight, sel.boxBottom)
        drawCircle(color = TouchYellow, radius = 6.5.dp.toPx(), center = sh)
        drawCircle(color = ElectricIndigo, radius = 6.5.dp.toPx(), center = sh, style = Stroke(2.dp.toPx()))

        // Top Rotate Knob
        val rh = Offset(sel.centerX, sel.boxTop - rotateGapPx)
        drawLine(ElectricIndigo, Offset(sel.centerX, sel.boxTop), rh, strokeWidth = 1.5.dp.toPx())
        drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = rh)
        drawCircle(color = ElectricIndigo, radius = 5.5.dp.toPx(), center = rh, style = Stroke(2.dp.toPx()))
      }
    }
  }
}

/**
 * Compact floating bottom control bar for Touch Type Mode showing the active letter,
 * quick Scale & Rotation sliders, Reset, and Done.
 */
@Composable
fun TouchTypeBottomBar(
  textEl: TextElement?,
  selectedCharIndex: Int?,
  onUpdateTransform: (String, Int, CharTransform) -> Unit,
  onResetChar: (String, Int) -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glyphLabel =
    remember(textEl, selectedCharIndex) {
      if (textEl == null || selectedCharIndex == null) null
      else TextPathAndTouchHelper.splitGraphemes(textEl.formattedDisplayText()).getOrNull(selectedCharIndex)
    }
  val curTransform =
    if (textEl != null && selectedCharIndex != null) textEl.charTransforms[selectedCharIndex] ?: CharTransform()
    else CharTransform()

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
    border = BorderStroke(2.dp, TouchInk),
    shadowElevation = 6.dp,
    modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 6.dp).testTag("touch_type_bottom_bar"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = TouchYellow,
            border = BorderStroke(1.5.dp, TouchInk),
          ) {
            Text(
              text = if (glyphLabel != null) "Letter \"$glyphLabel\"" else "Touch Type",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = TouchInk,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          if (glyphLabel == null) {
            Text(
              text = "Tap any letter on the canvas",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF475569),
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          if (textEl != null && selectedCharIndex != null) {
            Surface(
              onClick = { onResetChar(textEl.id, selectedCharIndex) },
              shape = CircleShape,
              color = Color(0xFFF3F4F6),
              border = BorderStroke(1.2.dp, TouchInk),
              modifier = Modifier.minimumInteractiveComponentSize().size(34.dp).testTag("touch_type_reset"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset letter", tint = TouchInk, modifier = Modifier.size(16.dp))
              }
            }
          }
          Surface(
            onClick = onDone,
            shape = RoundedCornerShape(10.dp),
            color = TouchInk,
            modifier = Modifier.height(36.dp).minimumInteractiveComponentSize().testTag("touch_type_done"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(16.dp))
              Text("Done", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
          }
        }
      }

      if (textEl != null && selectedCharIndex != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("Scale", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TouchInk, modifier = Modifier.width(46.dp))
          Slider(
            value = curTransform.scaleX.coerceIn(0.3f, 3.0f),
            onValueChange = { s ->
              onUpdateTransform(textEl.id, selectedCharIndex, curTransform.copy(scaleX = s, scaleY = s))
            },
            valueRange = 0.3f..3.0f,
            colors = SliderDefaults.colors(thumbColor = TouchYellow, activeTrackColor = TouchInk),
            modifier = Modifier.weight(1f).testTag("touch_type_scale_slider"),
          )
          Text("${(curTransform.scaleX * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = TouchInk, modifier = Modifier.width(42.dp))
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("Rotate", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = TouchInk, modifier = Modifier.width(46.dp))
          Slider(
            value = curTransform.rotationDeg.coerceIn(-90f, 90f),
            onValueChange = { r ->
              onUpdateTransform(textEl.id, selectedCharIndex, curTransform.copy(rotationDeg = r))
            },
            valueRange = -90f..90f,
            colors = SliderDefaults.colors(thumbColor = TouchYellow, activeTrackColor = TouchInk),
            modifier = Modifier.weight(1f).testTag("touch_type_rotate_slider"),
          )
          Text("${curTransform.rotationDeg.roundToInt()}°", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = TouchInk, modifier = Modifier.width(42.dp))
        }
      }
    }
  }
}
