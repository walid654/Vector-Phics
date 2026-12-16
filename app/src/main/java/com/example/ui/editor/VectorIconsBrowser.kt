package com.example.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.VectorIconCategory
import com.example.data.catalog.VectorIconEntry
import com.example.data.catalog.VectorIconLibrary
import com.example.model.parseHexColor
import com.example.ui.components.drawVectorIconPrimitives
import com.example.ui.theme.IndigoPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Stable
class VectorIconsBrowserState {
  var selectedCategory by mutableStateOf<VectorIconCategory?>(null)
  var selectedVariant by mutableStateOf("all")
}

private val VectorIconVariants =
  listOf(
    "all" to "All",
    "outline" to "Outline",
    "filled" to "Filled",
    "circle" to "Circle",
    "square" to "Square",
    "badge" to "Badges",
  )

@Composable
fun rememberVectorIconLibraryMap(): Map<VectorIconCategory, List<VectorIconEntry>> {
  val context = LocalContext.current
  val mapState by
    produceState<Map<VectorIconCategory, List<VectorIconEntry>>>(initialValue = emptyMap(), context) {
      value = withContext(Dispatchers.IO) { VectorIconLibrary.groupedByCategory(context) }
    }
  return mapState
}

@Composable
fun rememberVectorIconSearchResults(query: String): List<VectorIconEntry> {
  val context = LocalContext.current
  val results by
    produceState<List<VectorIconEntry>>(initialValue = emptyList(), query, context) {
      value =
        if (query.isBlank()) emptyList()
        else withContext(Dispatchers.IO) { VectorIconLibrary.search(context, query) }
    }
  return results
}

fun LazyListScope.vectorIconsSection(
  state: VectorIconsBrowserState,
  groupedIcons: Map<VectorIconCategory, List<VectorIconEntry>>,
  tintHex: String,
  onTintHexChange: (String) -> Unit,
  onSelectIcon: (VectorIconEntry) -> Unit,
) {
  if (groupedIcons.isEmpty()) {
    item(key = "vector_icons_loading") {
      Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          Text(
            text = "Loading 1,000 vector icons…",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    return
  }

  // Tint swatches
  item(key = "vector_icons_swatches") {
    LazyRow(
      modifier = Modifier.fillMaxWidth().testTag("vector_icons_browser"),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(listOf("#0F172A", "#4F46E5", "#FB7185", "#10B981", "#F59E0B", "#0EA5E9", "#EC4899", "#FFFFFF")) { hex ->
        val sel = hex.equals(tintHex, true)
        Box(
          modifier =
            Modifier.size(30.dp)
              .clip(CircleShape)
              .background(parseHexColor(hex))
              .border(
                width = if (sel) 2.5.dp else 1.dp,
                color = if (sel) IndigoPrimary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              )
              .clickable { onTintHexChange(hex) }
        )
      }
    }
  }

  // Category quick filter chips (All Categories + 10 Vector Categories)
  item(key = "vector_icons_category_chips") {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      item {
        FilterChip(
          selected = state.selectedCategory == null,
          onClick = {
            state.selectedCategory = null
            state.selectedVariant = "all"
          },
          label = { Text("Categories (10)", style = MaterialTheme.typography.labelSmall) },
        )
      }
      items(VectorIconCategory.entries, key = { it.id }) { cat ->
        FilterChip(
          selected = state.selectedCategory == cat,
          onClick = {
            state.selectedCategory = cat
            state.selectedVariant = "all"
          },
          label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier.testTag("vector_cat_chip_${cat.id}"),
        )
      }
    }
  }

  val activeCategory = state.selectedCategory
  if (activeCategory == null) {
    item(key = "vector_categories_header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Icon Categories",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        )
        Text(
          text = "1,000 vector icons",
          style = MaterialTheme.typography.labelSmall,
          color = IndigoPrimary,
        )
      }
    }

    items(VectorIconCategory.entries.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowCats ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowCats.forEach { cat ->
          val itemsInCat = groupedIcons[cat].orEmpty()
          VectorCategoryCard(
            category = cat,
            previewEntries = itemsInCat.take(4),
            count = itemsInCat.size,
            onClick = {
              state.selectedCategory = cat
              state.selectedVariant = "all"
            },
            modifier = Modifier.weight(1f).testTag("vector_cat_${cat.id}"),
          )
        }
        if (rowCats.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  } else {
    val allInCat = groupedIcons[activeCategory].orEmpty()
    val filtered =
      if (state.selectedVariant == "all") allInCat
      else allInCat.filter { it.variant == state.selectedVariant }

    item(key = "vector_active_category_header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = {
              state.selectedCategory = null
              state.selectedVariant = "all"
            },
            modifier = Modifier.size(48.dp).testTag("vector_cat_back"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to icon categories")
          }
          Column {
            Text(
              text = activeCategory.label,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Text(
              text = "${filtered.size} vector icons",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item(key = "vector_variant_chips") {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(VectorIconVariants, key = { it.first }) { (key, label) ->
          FilterChip(
            selected = state.selectedVariant == key,
            onClick = { state.selectedVariant = key },
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    }

    items(filtered.chunked(3), key = { row -> "vrow_${row.first().id}" }) { rowIcons ->
      VectorIconCardsRow(
        rowIcons = rowIcons,
        tintHex = tintHex,
        onSelectIcon = onSelectIcon,
      )
    }
  }
}

@Composable
private fun VectorCategoryCard(
  category: VectorIconCategory,
  previewEntries: List<VectorIconEntry>,
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = remember(category) { parseHexColor(category.primaryHex) }
  val secondary = remember(category) { parseHexColor(category.secondaryHex) }

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
    modifier = modifier.defaultMinSize(minHeight = 48.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val cardBrush = remember(primary, secondary) { Brush.linearGradient(listOf(primary, secondary)) }
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(cardBrush)
              .padding(6.dp),
        ) {
          if (previewEntries.isNotEmpty()) {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                previewEntries.getOrNull(0)?.let { e ->
                  Canvas(modifier = Modifier.weight(1f).fillMaxSize()) {
                    drawVectorIconPrimitives(e.primitives, Color.White, strokeWidthScale = 1.1f)
                  }
                }
                previewEntries.getOrNull(1)?.let { e ->
                  Canvas(modifier = Modifier.weight(1f).fillMaxSize()) {
                    drawVectorIconPrimitives(e.primitives, Color.White, strokeWidthScale = 1.1f)
                  }
                }
              }
              Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                previewEntries.getOrNull(2)?.let { e ->
                  Canvas(modifier = Modifier.weight(1f).fillMaxSize()) {
                    drawVectorIconPrimitives(e.primitives, Color.White, strokeWidthScale = 1.1f)
                  }
                }
                previewEntries.getOrNull(3)?.let { e ->
                  Canvas(modifier = Modifier.weight(1f).fillMaxSize()) {
                    drawVectorIconPrimitives(e.primitives, Color.White, strokeWidthScale = 1.1f)
                  }
                }
              }
            }
          } else {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = category.label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "$count vectors",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun VectorIconCardsRow(
  rowIcons: List<VectorIconEntry>,
  tintHex: String,
  onSelectIcon: (VectorIconEntry) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rowIcons.forEach { entry ->
      VectorIconGridCard(
        entry = entry,
        tintHex = tintHex,
        onClick = { onSelectIcon(entry) },
        modifier = Modifier.weight(1f),
      )
    }
    repeat(3 - rowIcons.size) {
      Spacer(modifier = Modifier.weight(1f))
    }
  }
}

@Composable
private fun VectorIconGridCard(
  entry: VectorIconEntry,
  tintHex: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tintColor = remember(tintHex) { parseHexColor(tintHex, Color(0xFF0F172A)) }
  val isWhiteTint = tintHex.equals("#FFFFFF", true)
  val stageBg = if (isWhiteTint) Color(0xFF1E293B) else Color.White

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
    modifier = modifier.defaultMinSize(minHeight = 48.dp).testTag("vector_icon_card_${entry.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = stageBg,
        modifier =
          Modifier.size(48.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawVectorIconPrimitives(
              primitives = entry.primitives,
              tintColor = tintColor,
              strokeWidthScale = 1f,
            )
          }
        }
      }
      Text(
        text = entry.displayName,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}
