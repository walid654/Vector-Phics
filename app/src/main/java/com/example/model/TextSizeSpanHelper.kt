package com.example.model

import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Density
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Shared helper for per-line / per-selection font sizes inside a single [TextElement].
 * Keeps spans normalized, sorted, non-overlapping, and synchronized through live typing,
 * undo/redo, Compose rendering, Android StaticLayout export, and Create Outlines.
 */
object TextSizeSpanHelper {
  private const val SIZE_EPSILON = 0.25f

  fun normalize(
    spans: List<TextSizeSpan>,
    textLength: Int,
    baseFontSizeSp: Float,
  ): List<TextSizeSpan> {
    if (textLength <= 0 || spans.isEmpty()) return emptyList()
    val filtered =
      spans.mapNotNull { sp ->
        val s = sp.start.coerceIn(0, textLength)
        val e = sp.end.coerceIn(0, textLength)
        if (e <= s || abs(sp.fontSizeSp - baseFontSizeSp) <= SIZE_EPSILON) null
        else TextSizeSpan(start = s, end = e, fontSizeSp = sp.fontSizeSp.coerceAtLeast(TextMetricsHelper.MIN_FONT_SIZE_SP))
      }.sortedWith(compareBy<TextSizeSpan> { it.start }.thenBy { it.end })

    if (filtered.isEmpty()) return emptyList()
    val merged = mutableListOf<TextSizeSpan>()
    for (sp in filtered) {
      val prev = merged.lastOrNull()
      if (prev != null && sp.start <= prev.end && abs(sp.fontSizeSp - prev.fontSizeSp) <= SIZE_EPSILON) {
        merged[merged.lastIndex] = prev.copy(end = max(prev.end, sp.end))
      } else if (prev != null && sp.start < prev.end) {
        // Resolve overlap by letting the later span win cleanly on the intersection
        merged[merged.lastIndex] = prev.copy(end = sp.start)
        if (merged.last().end <= merged.last().start) {
          merged.removeAt(merged.lastIndex)
        }
        merged.add(sp)
        if (prev.end > sp.end) {
          merged.add(prev.copy(start = sp.end))
        }
      } else {
        merged.add(sp)
      }
    }
    return merged.filter { it.end > it.start }
  }

  /**
   * Replaces or inserts [newSizeSp] over `[rawStart, rawEnd)` while leaving all characters outside
   * that range at their existing font sizes.
   */
  fun applySizeToRange(
    existing: List<TextSizeSpan>,
    textLength: Int,
    baseFontSizeSp: Float,
    rawStart: Int,
    rawEnd: Int,
    newSizeSp: Float,
  ): List<TextSizeSpan> {
    if (textLength <= 0) return emptyList()
    val start = min(rawStart, rawEnd).coerceIn(0, textLength)
    val end = max(rawStart, rawEnd).coerceIn(0, textLength)
    if (end <= start) return normalize(existing, textLength, baseFontSizeSp)

    val out = mutableListOf<TextSizeSpan>()
    for (sp in existing) {
      val s = sp.start.coerceIn(0, textLength)
      val e = sp.end.coerceIn(0, textLength)
      if (e <= s) continue
      if (e <= start || s >= end) {
        out.add(TextSizeSpan(s, e, sp.fontSizeSp))
      } else {
        if (s < start) out.add(TextSizeSpan(s, start, sp.fontSizeSp))
        if (e > end) out.add(TextSizeSpan(end, e, sp.fontSizeSp))
      }
    }
    if (abs(newSizeSp - baseFontSizeSp) > SIZE_EPSILON) {
      out.add(TextSizeSpan(start, end, newSizeSp))
    }
    return normalize(out, textLength, baseFontSizeSp)
  }

  /**
   * Remaps spans after a text edit by finding the minimal common prefix and suffix diff.
   * Characters inserted inside a styled line inherit that line's size; lines before/after stay pinned.
   */
  fun remapAfterTextEdit(
    spans: List<TextSizeSpan>,
    oldText: String,
    newText: String,
    baseFontSizeSp: Float,
  ): List<TextSizeSpan> {
    if (spans.isEmpty() || oldText == newText) return spans
    val oldLen = oldText.length
    val newLen = newText.length
    if (newLen == 0) return emptyList()

    var prefix = 0
    val minLen = min(oldLen, newLen)
    while (prefix < minLen && oldText[prefix] == newText[prefix]) {
      prefix++
    }
    var suffix = 0
    while (suffix < minLen - prefix &&
      oldText[oldLen - 1 - suffix] == newText[newLen - 1 - suffix]
    ) {
      suffix++
    }
    val oldChangeEnd = oldLen - suffix
    val newChangeEnd = newLen - suffix
    val delta = newLen - oldLen

    val remapped =
      spans.mapNotNull { sp ->
        val s = sp.start.coerceIn(0, oldLen)
        val e = sp.end.coerceIn(0, oldLen)
        if (e <= s) return@mapNotNull null
        val ns =
          when {
            s <= prefix -> s
            s >= oldChangeEnd -> (s + delta).coerceIn(0, newLen)
            else -> prefix.coerceIn(0, newLen)
          }
        val ne =
          when {
            e <= prefix -> e
            e >= oldChangeEnd -> (e + delta).coerceIn(0, newLen)
            else -> newChangeEnd.coerceIn(0, newLen)
          }
        if (ne > ns) TextSizeSpan(ns, ne, sp.fontSizeSp) else null
      }
    return normalize(remapped, newLen, baseFontSizeSp)
  }

  /** Returns the effective font size for the active range (or element base size when collapsed). */
  fun effectiveSizeForSelection(
    element: TextElement,
    start: Int,
    end: Int,
  ): Float {
    val minIdx = min(start, end).coerceIn(0, element.text.length)
    val maxIdx = max(start, end).coerceIn(0, element.text.length)
    if (maxIdx <= minIdx || element.fontSizeSpans.isEmpty()) return element.fontSizeSp
    val overlapping =
      element.fontSizeSpans.firstOrNull { sp ->
        sp.end > minIdx && sp.start < maxIdx
      }
    return overlapping?.fontSizeSp ?: element.fontSizeSp
  }

  fun hasActiveSpans(element: TextElement): Boolean =
    element.fontSizeSpans.any { sp ->
      val s = sp.start.coerceIn(0, element.text.length)
      val e = sp.end.coerceIn(0, element.text.length)
      e > s && abs(sp.fontSizeSp - element.fontSizeSp) > SIZE_EPSILON
    }

  /**
   * Maps spans from raw `element.text` indices into `element.formattedDisplayText()` indices.
   * Handles uppercase (preserving length for ASCII; guarded for Bangla/Unicode), bullet/numbered lists.
   */
  fun mapSpansToFormattedText(element: TextElement, formatted: String): List<TextSizeSpan> {
    if (!hasActiveSpans(element) || element.isVertical) return emptyList()
    val raw = element.text
    if (formatted == raw) {
      return normalize(element.fontSizeSpans, formatted.length, element.fontSizeSp)
    }
    val hasListPrefix = element.isBulletList || element.isNumberedList
    if (!hasListPrefix) {
      return normalize(element.fontSizeSpans, formatted.length, element.fontSizeSp)
    }
    val marker = element.bulletGlyph.ifBlank { "•" }
    val rawLines = raw.split('\n')
    val fmtLines = formatted.split('\n')
    if (rawLines.size != fmtLines.size) {
      return normalize(element.fontSizeSpans, formatted.length, element.fontSizeSp)
    }
    var rawOff = 0
    var fmtOff = 0
    val out = mutableListOf<TextSizeSpan>()
    for (i in rawLines.indices) {
      val rLine = rawLines[i]
      val fLine = fmtLines[i]
      val prefixLen =
        if (rLine.isBlank()) 0
        else if (element.isBulletList) (marker.length + 1)
        else ("${i + 1}. ".length)
      val lineStart = rawOff
      val lineEnd = rawOff + rLine.length
      for (sp in element.fontSizeSpans) {
        val os = max(sp.start, lineStart)
        val oe = min(sp.end, lineEnd)
        if (oe > os) {
          val fs = fmtOff + prefixLen + (os - lineStart)
          val fe = fmtOff + prefixLen + (oe - lineStart)
          if (fe > fs) out.add(TextSizeSpan(fs.coerceIn(0, formatted.length), fe.coerceIn(0, formatted.length), sp.fontSizeSp))
        }
      }
      rawOff += rLine.length + 1
      fmtOff += fLine.length + 1
    }
    return normalize(out, formatted.length, element.fontSizeSp)
  }

  /** Builds a Compose [AnnotatedString] with per-range font sizes scaled cleanly. */
  fun toAnnotatedString(
    displayText: String,
    element: TextElement,
    density: Density,
    scale: Float,
    posScale: Float,
  ): AnnotatedString {
    val mapped = mapSpansToFormattedText(element, displayText)
    if (mapped.isEmpty()) return AnnotatedString(displayText)
    return buildAnnotatedString {
      append(displayText)
      for (sp in mapped) {
        val px = (sp.fontSizeSp * scale * posScale).coerceAtLeast(3f)
        val unitSp = with(density) { px.toSp() }
        addStyle(
          style = SpanStyle(fontSize = unitSp),
          start = sp.start.coerceIn(0, displayText.length),
          end = sp.end.coerceIn(0, displayText.length),
        )
      }
    }
  }

  /** Builds an Android [SpannableString] with [AbsoluteSizeSpan] for StaticLayout rendering & export. */
  fun toSpannable(
    displayText: String,
    element: TextElement,
    scale: Float,
    posScale: Float,
  ): SpannableString {
    val spannable = SpannableString(displayText)
    val mapped = mapSpansToFormattedText(element, displayText)
    for (sp in mapped) {
      val s = sp.start.coerceIn(0, displayText.length)
      val e = sp.end.coerceIn(0, displayText.length)
      if (e > s) {
        val px = (sp.fontSizeSp * scale * posScale).roundToInt().coerceAtLeast(3)
        spannable.setSpan(AbsoluteSizeSpan(px, false), s, e, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
      }
    }
    return spannable
  }

  /** Extracts the largest effective font size on the text (useful for fallback metrics). */
  fun maxFontSizeSp(element: TextElement): Float {
    var maxSz = element.fontSizeSp
    for (sp in element.fontSizeSpans) {
      if (sp.fontSizeSp > maxSz) maxSz = sp.fontSizeSp
    }
    return maxSz
  }
}
