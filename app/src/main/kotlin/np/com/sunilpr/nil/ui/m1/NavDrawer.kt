package np.com.sunilpr.nil.ui.m1

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import np.com.sunilpr.nil.R
import np.com.sunilpr.nil.ui.theme.M1

/** Opens the navigation drawer. Provided by the host on top-level screens, null elsewhere. */
val LocalDrawerOpener = staticCompositionLocalOf<(() -> Unit)?> { null }

class DrawerItem(val key: Any, val label: String, val icon: Int)

/**
 * Material 1 navigation drawer: sits under the toolbar's status bar, 56dp short of the screen width
 * (320dp at most), with a branded header, 48dp rows and a 40% scrim.
 */
@Composable
fun NavDrawerHost(
  items: List<DrawerItem>,
  selected: Any?,
  onSelect: (Any) -> Unit,
  secondary: List<DrawerItem> = emptyList(),
  onSecondary: (Any) -> Unit = {},
  gesturesEnabled: Boolean,
  title: String,
  subtitle: String,
  version: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val progress = remember { Animatable(0f) }
  var widthPx by remember { mutableIntStateOf(0) }
  val drawerWidth = with(density) { minOf(320.dp.toPx(), (widthPx - 56.dp.toPx()).coerceAtLeast(0f)) }
  val latestWidth by rememberUpdatedState(drawerWidth)
  val enabled by rememberUpdatedState(gesturesEnabled)

  fun open() { scope.launch { progress.animateTo(1f, tween(250, easing = FastOutSlowInEasing)) } }
  fun close() { scope.launch { progress.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) } }

  LaunchedEffect(gesturesEnabled) { if (!gesturesEnabled && progress.value != 0f) progress.snapTo(0f) }

  Box(modifier.fillMaxSize().onSizeChanged { widthPx = it.width }) {
    androidx.compose.runtime.CompositionLocalProvider(LocalDrawerOpener provides (if (gesturesEnabled) ({ open() }) else null)) {
      content()
    }

    if (gesturesEnabled && progress.value == 0f) {
      Box(
        Modifier
          .align(Alignment.CenterStart)
          .fillMaxHeight()
          .width(16.dp)
          .pointerInput(Unit) {
            detectHorizontalDragGestures(
              onDragEnd = { scope.launch { progress.animateTo(if (progress.value > 0.4f) 1f else 0f, tween(200)) } },
              onDragCancel = { scope.launch { progress.animateTo(0f, tween(200)) } },
            ) { change, delta ->
              change.consume()
              if (enabled && latestWidth > 0f) scope.launch { progress.snapTo((progress.value + delta / latestWidth).coerceIn(0f, 1f)) }
            }
          },
      )
    }

    if (progress.value > 0f) {
      Box(
        Modifier
          .fillMaxSize()
          .graphicsLayer { alpha = progress.value }
          .background(Color.Black.copy(alpha = 0.4f))
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { close() },
      )
      Column(
        Modifier
          .offset { IntOffset((-(1f - progress.value) * latestWidth).roundToInt(), 0) }
          .width(with(density) { latestWidth.toDp() })
          .fillMaxHeight()
          .shadow(16.dp)
          .background(MaterialTheme.colorScheme.surface)
          .pointerInput(Unit) {
            detectHorizontalDragGestures(
              onDragEnd = { scope.launch { progress.animateTo(if (progress.value < 0.6f) 0f else 1f, tween(200)) } },
              onDragCancel = { scope.launch { progress.animateTo(1f, tween(200)) } },
            ) { change, delta ->
              change.consume()
              if (latestWidth > 0f) scope.launch { progress.snapTo((progress.value + delta / latestWidth).coerceIn(0f, 1f)) }
            }
          },
      ) {
        DrawerHeader(title, subtitle, version)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
          items.forEach { item ->
            val active = item.key == selected
            DrawerRow(item, active) {
              if (!active) onSelect(item.key)
              close()
            }
          }
          if (secondary.isNotEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp).background(M1.colors.divider))
            secondary.forEach { item ->
              DrawerRow(item, item.key == selected) {
                close()
                onSecondary(item.key)
              }
            }
          }
        }
        Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
      }
    }
    BackHandler(enabled = progress.value > 0f) { close() }
  }
}

@Composable
private fun DrawerHeader(title: String, subtitle: String, version: String) {
  val colors = M1.colors
  Column(Modifier.fillMaxWidth().background(colors.toolbar)) {
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(colors.statusBar))
    Column(Modifier.fillMaxWidth().height(144.dp).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
      NilLogo(64.dp)
      Column {
        Text(title, style = MaterialTheme.typography.titleLarge, color = colors.onToolbar, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
          if (version.isEmpty()) subtitle else "$subtitle · $version",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onToolbar.copy(alpha = 0.7f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun DrawerRow(item: DrawerItem, active: Boolean, onClick: () -> Unit) {
  val primary = MaterialTheme.colorScheme.primary
  val tint = if (active) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.54f)
  val text = if (active) primary else MaterialTheme.colorScheme.onSurface
  Row(
    Modifier
      .fillMaxWidth()
      .height(48.dp)
      .background(if (active) primary.copy(alpha = 0.12f) else Color.Transparent)
      .selectable(selected = active, role = Role.Tab, onClick = onClick)
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(painterResource(item.icon), null, Modifier.size(24.dp), tint = tint)
    Spacer(Modifier.width(32.dp))
    Text(item.label, style = MaterialTheme.typography.titleSmall, color = text, maxLines = 1)
  }
}
