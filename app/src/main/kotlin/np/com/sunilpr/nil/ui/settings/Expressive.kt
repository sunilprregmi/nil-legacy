@file:OptIn(ExperimentalMaterial3Api::class)

package np.com.sunilpr.nil.ui.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import np.com.sunilpr.nil.ui.m1.ExperimentalMaterial3Api
import np.com.sunilpr.nil.ui.m1.Icon
import np.com.sunilpr.nil.ui.m1.MaterialTheme
import np.com.sunilpr.nil.ui.m1.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import np.com.sunilpr.nil.ui.theme.M1

/** Material 1 cards and list sections are square-ish; there is no grouped-corner shape any more. */
fun groupShape(index: Int, count: Int): Shape = RectangleShape

@Composable
fun GroupedItem(
  index: Int,
  count: Int,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  color: Color = MaterialTheme.colorScheme.surface,
  content: @Composable () -> Unit,
) {
  val shape = groupShape(index, count)
  if (onClick != null) {
    Surface(onClick = onClick, modifier = modifier, shape = shape, color = color, shadowElevation = 1.dp, content = content)
  } else {
    Surface(modifier = modifier, shape = shape, color = color, shadowElevation = 1.dp, content = content)
  }
}

/** A list keyline icon: a plain 24dp glyph in a 40dp slot, so text starts at the 72dp keyline. */
@Composable
fun RoundIcon(@DrawableRes icon: Int, background: Color, content: Color, size: Dp = 40.dp) {
  Box(Modifier.size(size), Alignment.CenterStart) {
    Icon(painterResource(icon), null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
fun HeroBadge(@DrawableRes icon: Int, shape: Shape, modifier: Modifier = Modifier, size: Dp = 112.dp) {
  Box(modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primary), Alignment.Center) {
    Icon(painterResource(icon), null, Modifier.size(size / 2), tint = MaterialTheme.colorScheme.onPrimary)
  }
}

/**
 * Children are stacked on one white sheet at 2dp elevation and separated by 1dp dividers that start
 * at the 72dp text keyline, the way Material 1 lists are drawn.
 */
@Composable
fun GroupedColumn(modifier: Modifier = Modifier, elevated: Boolean = true, content: @Composable () -> Unit) {
  val sheet = MaterialTheme.colorScheme.surface
  val divider = M1.colors.divider
  var rects by remember { mutableStateOf(emptyList<Rect>()) }
  Layout(
    content = content,
    modifier = modifier
      .fillMaxWidth()
      .then(if (elevated) Modifier.shadow(2.dp) else Modifier)
      .drawBehind {
        drawRect(sheet, Offset.Zero, size)
        val inset = 72.dp.toPx()
        rects.drop(1).forEach { rect ->
          drawRect(divider, Offset(inset, rect.top - 1.dp.toPx()), Size(size.width - inset, 1.dp.toPx()))
        }
      },
  ) { measurables, constraints ->
    val gap = 1.dp.roundToPx()
    val loose = constraints.copy(minHeight = 0)
    val placeables = measurables.map { it.measure(loose) }
    val width = placeables.maxOfOrNull { it.width }?.coerceAtLeast(constraints.minWidth) ?: constraints.minWidth
    val height = (placeables.sumOf { it.height } + gap * (placeables.size - 1).coerceAtLeast(0)).coerceAtLeast(constraints.minHeight)
    val next = ArrayList<Rect>(placeables.size)
    var y = 0
    placeables.forEach {
      next += Rect(0f, y.toFloat(), width.toFloat(), (y + it.height).toFloat())
      y += it.height + gap
    }
    if (next != rects) rects = next
    layout(width, height) {
      placeables.forEachIndexed { i, placeable -> placeable.place(0, next[i].top.toInt()) }
    }
  }
}
