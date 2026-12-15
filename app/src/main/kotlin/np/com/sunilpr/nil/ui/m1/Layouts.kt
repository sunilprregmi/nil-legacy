package np.com.sunilpr.nil.ui.m1

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import np.com.sunilpr.nil.ui.theme.M1

private val Corner = RoundedCornerShape(2.dp)

/* ------------------------------------------------------------------ Scaffold */

@Composable
fun Scaffold(
  modifier: Modifier = Modifier,
  topBar: @Composable () -> Unit = {},
  bottomBar: @Composable () -> Unit = {},
  snackbarHost: @Composable () -> Unit = {},
  floatingActionButton: @Composable () -> Unit = {},
  containerColor: Color = MaterialTheme.colorScheme.background,
  contentColor: Color = contentColorFor(containerColor),
  contentWindowInsets: WindowInsets = WindowInsets.systemBars,
  content: @Composable (PaddingValues) -> Unit,
) {
  Surface(modifier, color = containerColor, contentColor = contentColor) {
    SubcomposeLayout { constraints ->
      val width = constraints.maxWidth
      val height = constraints.maxHeight
      val loose = constraints.copy(minWidth = 0, minHeight = 0)
      val layoutDirection = layoutDirection

      val top = subcompose("top", topBar).map { it.measure(loose) }
      val topHeight = top.maxOfOrNull { it.height } ?: 0
      val bottom = subcompose("bottom", bottomBar).map { it.measure(loose) }
      val bottomHeight = bottom.maxOfOrNull { it.height }
      val snackbar = subcompose("snackbar", snackbarHost).map { it.measure(loose) }
      val snackbarHeight = snackbar.maxOfOrNull { it.height } ?: 0
      val fab = subcompose("fab", floatingActionButton).map { it.measure(loose) }
      val fabHeight = fab.maxOfOrNull { it.height } ?: 0
      val fabWidth = fab.maxOfOrNull { it.width } ?: 0

      val insetTop = contentWindowInsets.getTop(this)
      val insetBottom = contentWindowInsets.getBottom(this)
      val insetLeft = contentWindowInsets.getLeft(this, layoutDirection)
      val insetRight = contentWindowInsets.getRight(this, layoutDirection)
      val spacing = 16.dp.roundToPx()

      val padding = PaddingValues(
        start = insetLeft.toDp(),
        top = (if (top.isEmpty()) insetTop else topHeight).toDp(),
        end = insetRight.toDp(),
        bottom = (bottomHeight ?: insetBottom).toDp(),
      )
      val body = subcompose("body") { content(padding) }
        .map { it.measure(loose.copy(maxHeight = (height - topHeight).coerceAtLeast(0))) }

      layout(width, height) {
        body.forEach { it.place(0, topHeight) }
        top.forEach { it.place(0, 0) }
        val baseline = bottomHeight ?: insetBottom
        if (fabHeight > 0) {
          val y = height - baseline - fabHeight - spacing
          fab.forEach { it.place(width - fabWidth - spacing - insetRight, y) }
        }
        val lift = if (fabHeight > 0) fabHeight + spacing else 0
        snackbar.forEach { it.place(0, height - baseline - snackbarHeight - lift) }
        bottom.forEach { it.place(0, height - (bottomHeight ?: 0)) }
      }
    }
  }
}

/* ------------------------------------------------------------------ Collapsing toolbar behaviour */

@Stable
class TopAppBarState {
  var heightOffsetLimit by mutableFloatStateOf(-Float.MAX_VALUE)
  private var offset by mutableFloatStateOf(0f)
  var heightOffset: Float
    get() = offset
    set(value) { offset = value.coerceIn(heightOffsetLimit, 0f) }
  var contentOffset by mutableFloatStateOf(0f)
  val collapsedFraction: Float
    get() = if (heightOffsetLimit != 0f) (heightOffset / heightOffsetLimit).coerceIn(0f, 1f) else 0f
}

interface TopAppBarScrollBehavior {
  val state: TopAppBarState
  val nestedScrollConnection: NestedScrollConnection
}

private class ExitUntilCollapsed(override val state: TopAppBarState) : TopAppBarScrollBehavior {
  override val nestedScrollConnection = object : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
      if (available.y > 0f) return Offset.Zero
      val before = state.heightOffset
      state.heightOffset = before + available.y
      return if (before != state.heightOffset) available.copy(x = 0f) else Offset.Zero
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
      state.contentOffset += consumed.y
      if (available.y < 0f || consumed.y < 0f) {
        val before = state.heightOffset
        state.heightOffset = before + consumed.y
        return Offset(0f, state.heightOffset - before)
      }
      if (consumed.y == 0f && available.y > 0f) state.contentOffset = 0f
      if (available.y > 0f) {
        val before = state.heightOffset
        state.heightOffset = before + available.y
        return Offset(0f, state.heightOffset - before)
      }
      return Offset.Zero
    }
  }
}

object TopAppBarDefaults {
  @Composable
  fun exitUntilCollapsedScrollBehavior(): TopAppBarScrollBehavior = remember { ExitUntilCollapsed(TopAppBarState()) }
}

/* ------------------------------------------------------------------ Toolbar */

private val BarHeight = 56.dp

/**
 * Material 1 toolbar: 56dp, primary colour, with the status bar drawn in the dark primary.
 * With an [expandedHeight] it starts as an extended toolbar whose title sits at the bottom and
 * collapses to the standard bar as the content scrolls.
 */
@Composable
fun M1Toolbar(
  title: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  navigationIcon: (@Composable () -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  scroll: TopAppBarScrollBehavior? = null,
  expandedHeight: Dp? = null,
) {
  val colors = M1.colors
  val density = LocalDensity.current
  val extended = scroll != null && expandedHeight != null && expandedHeight > BarHeight
  val collapsedFraction: Float
  val height: Dp
  if (extended) {
    val range = with(density) { (expandedHeight - BarHeight).toPx() }
    SideEffect { if (scroll.state.heightOffsetLimit != -range) scroll.state.heightOffsetLimit = -range }
    collapsedFraction = if (range > 0f) (-scroll.state.heightOffset / range).coerceIn(0f, 1f) else 1f
    height = expandedHeight - with(density) { (range * collapsedFraction).toDp() }
  } else {
    collapsedFraction = 1f
    height = BarHeight
  }
  val titleStart = if (navigationIcon != null) 72.dp else 16.dp
  Column(modifier.fillMaxWidth().shadow(if (collapsedFraction >= 1f || !extended) 4.dp else 0.dp).background(colors.toolbar)) {
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(colors.statusBar))
    CompositionLocalProvider(LocalContentColor provides colors.onToolbar) {
      Box(Modifier.fillMaxWidth().height(height)) {
        if (extended) {
          Box(
            Modifier
              .align(Alignment.BottomStart)
              .padding(start = titleStart, end = 16.dp, bottom = 16.dp)
              .graphicsLayer { alpha = 1f - collapsedFraction },
          ) {
            ProvideTextStyle(MaterialTheme.typography.headlineMedium) { title() }
          }
        }
        Row(Modifier.fillMaxWidth().height(BarHeight), verticalAlignment = Alignment.CenterVertically) {
          if (navigationIcon != null) {
            Box(Modifier.padding(start = 4.dp)) { navigationIcon() }
            Spacer(Modifier.width(20.dp))
          } else {
            Spacer(Modifier.width(16.dp))
          }
          Box(
            Modifier.weight(1f).graphicsLayer { alpha = if (extended) collapsedFraction else 1f },
            contentAlignment = Alignment.CenterStart,
          ) {
            ProvideTextStyle(MaterialTheme.typography.titleLarge) { title() }
          }
          Row(Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
        }
      }
    }
  }
}

/** List divider with an optional inset (72dp for lists with leading icons). */
@Composable
fun M1Divider(modifier: Modifier = Modifier, inset: Dp = 0.dp) {
  Box(modifier.fillMaxWidth().padding(start = inset).height(1.dp).background(M1.colors.divider))
}

@Composable
fun M1Subheader(text: String, modifier: Modifier = Modifier) {
  Text(
    text,
    modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.primary,
  )
}

/* ------------------------------------------------------------------ Dialog */

@Composable
fun AlertDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  dismissButton: (@Composable () -> Unit)? = null,
  icon: (@Composable () -> Unit)? = null,
  title: (@Composable () -> Unit)? = null,
  text: (@Composable () -> Unit)? = null,
  properties: DialogProperties = DialogProperties(),
) {
  val scheme = MaterialTheme.colorScheme
  Dialog(onDismissRequest = onDismissRequest, properties = properties) {
    Surface(
      modifier = modifier.widthIn(min = 280.dp, max = 560.dp),
      shape = Corner,
      color = scheme.surface,
      shadowElevation = 24.dp,
    ) {
      Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp)) {
        if (title != null) {
          Box(Modifier.padding(bottom = 16.dp)) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
              ProvideTextStyle(MaterialTheme.typography.headlineSmall) { title() }
            }
          }
        }
        if (text != null) {
          Box(Modifier.weight(1f, fill = false)) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurfaceVariant) {
              ProvideTextStyle(MaterialTheme.typography.bodyMedium) { text() }
            }
          }
        }
        Row(
          Modifier.fillMaxWidth().padding(top = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          dismissButton?.invoke()
          confirmButton()
        }
      }
    }
  }
}

/* ------------------------------------------------------------------ Menus (one card, text only, 48dp rows) */

class MenuGroupShapes
class MenuItemShape(val shape: Shape)

object MenuDefaults {
  val GroupSpacing: Dp = 0.dp
  fun groupShape(index: Int, count: Int) = MenuGroupShapes()
  fun itemShape(index: Int, count: Int) = MenuItemShape(RectangleShape)
}

private class MenuPosition(private val margin: Int) : PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset {
    val rightAligned = anchorBounds.right - popupContentSize.width + margin
    val x = if (rightAligned >= 0) rightAligned else anchorBounds.left - margin
    val y = anchorBounds.top - margin
    return IntOffset(
      x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
      y.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0)),
    )
  }
}

@Composable
fun DropdownMenuPopup(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (!expanded) return
  val margin = with(LocalDensity.current) { 8.dp.roundToPx() }
  Popup(
    popupPositionProvider = remember(margin) { MenuPosition(margin) },
    onDismissRequest = onDismissRequest,
    properties = PopupProperties(focusable = true),
  ) {
    Box(Modifier.padding(8.dp)) {
      Surface(
        modifier = modifier.widthIn(min = 112.dp, max = 280.dp),
        shape = Corner,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
      ) {
        Column(
          Modifier.width(IntrinsicSize.Max).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
          content = content,
        )
      }
    }
  }
}

@Composable
fun DropdownMenuGroup(
  shapes: MenuGroupShapes,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(modifier, content = content)
}

@Composable
fun DropdownMenuItem(
  text: @Composable () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  shape: Shape = RectangleShape,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  enabled: Boolean = true,
) {
  val ink = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f)
  Row(
    modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CompositionLocalProvider(LocalContentColor provides ink) {
      Box(Modifier.weight(1f)) { ProvideTextStyle(MaterialTheme.typography.bodyLarge) { text() } }
      if (trailingIcon != null) Box(Modifier.padding(start = 16.dp)) { trailingIcon() }
    }
  }
}

@Composable
fun DropdownArrow(modifier: Modifier = Modifier) {
  val tint = MaterialTheme.colorScheme.onSurfaceVariant
  Canvas(modifier.size(24.dp)) {
    val path = Path().apply {
      moveTo(size.width * 0.34f, size.height * 0.42f)
      lineTo(size.width * 0.66f, size.height * 0.42f)
      lineTo(size.width * 0.5f, size.height * 0.62f)
      close()
    }
    drawPath(path, tint)
  }
}

/* ------------------------------------------------------------------ Snackbar */

enum class SnackbarResult { Dismissed, ActionPerformed }
enum class SnackbarDuration { Short, Long, Indefinite }

@Stable
class SnackbarHostState {
  class Item(val message: String, val actionLabel: String?, val result: CompletableDeferred<SnackbarResult>)

  private val mutex = Mutex()
  var current by mutableStateOf<Item?>(null)
    private set

  suspend fun showSnackbar(
    message: String,
    actionLabel: String? = null,
    withDismissAction: Boolean = false,
    duration: SnackbarDuration = if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite,
  ): SnackbarResult = mutex.withLock {
    val item = Item(message, actionLabel, CompletableDeferred())
    current = item
    try {
      val timeout = when (duration) {
        SnackbarDuration.Short -> 4000L
        SnackbarDuration.Long -> 10000L
        SnackbarDuration.Indefinite -> Long.MAX_VALUE
      }
      withTimeoutOrNull(timeout) { item.result.await() } ?: SnackbarResult.Dismissed
    } finally {
      current = null
    }
  }
}

/** Dark grey full-width bar with white text and an accent action. */
@Composable
fun SnackbarHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
  val item = hostState.current ?: return
  Row(
    modifier
      .fillMaxWidth()
      .shadow(6.dp)
      .background(Color(0xFF323232))
      .defaultMinSize(minHeight = 48.dp)
      .padding(start = 24.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      item.message,
      Modifier.weight(1f).padding(vertical = 8.dp),
      color = Color.White,
      style = MaterialTheme.typography.bodyMedium,
    )
    if (item.actionLabel != null) {
      TextButton(onClick = { item.result.complete(SnackbarResult.ActionPerformed) }) { Text(item.actionLabel) }
    }
  }
}

/* ------------------------------------------------------------------ Swipe to dismiss */

enum class SwipeToDismissBoxValue { Settled, StartToEnd, EndToStart }

@Stable
class SwipeToDismissBoxState {
  var offset by mutableFloatStateOf(0f)
  var currentValue by mutableStateOf(SwipeToDismissBoxValue.Settled)
    private set
  val dismissDirection: SwipeToDismissBoxValue
    get() = when {
      offset > 0f -> SwipeToDismissBoxValue.StartToEnd
      offset < 0f -> SwipeToDismissBoxValue.EndToStart
      else -> SwipeToDismissBoxValue.Settled
    }

  suspend fun snapTo(value: SwipeToDismissBoxValue) {
    currentValue = value
    if (value == SwipeToDismissBoxValue.Settled) offset = 0f
  }

  internal fun settle(value: SwipeToDismissBoxValue) {
    currentValue = value
  }
}

@Composable
fun rememberSwipeToDismissBoxState(): SwipeToDismissBoxState = remember { SwipeToDismissBoxState() }

@Composable
fun SwipeToDismissBox(
  state: SwipeToDismissBoxState,
  backgroundContent: @Composable RowScope.() -> Unit,
  modifier: Modifier = Modifier,
  enableDismissFromStartToEnd: Boolean = true,
  enableDismissFromEndToStart: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  var width by remember { mutableIntStateOf(1) }
  val drag = rememberDraggableState { delta ->
    var next = state.offset + delta
    if (!enableDismissFromStartToEnd) next = next.coerceAtMost(0f)
    if (!enableDismissFromEndToStart) next = next.coerceAtLeast(0f)
    state.offset = next
  }
  Box(
    modifier
      .onSizeChanged { width = it.width.coerceAtLeast(1) }
      .draggable(
        drag,
        Orientation.Horizontal,
        onDragStopped = {
          if (abs(state.offset) >= width * 0.4f) {
            state.settle(if (state.offset > 0f) SwipeToDismissBoxValue.StartToEnd else SwipeToDismissBoxValue.EndToStart)
          } else {
            animate(state.offset, 0f, animationSpec = tween(150)) { value, _ -> state.offset = value }
          }
        },
      ),
  ) {
    Row(Modifier.matchParentSize(), content = backgroundContent)
    Row(
      Modifier.fillMaxWidth().offset { IntOffset(state.offset.roundToInt(), 0) },
      content = content,
    )
  }
}

/* ------------------------------------------------------------------ Text field (underline, floating label, accent when focused) */

@Composable
fun OutlinedTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  readOnly: Boolean = false,
  textStyle: TextStyle = LocalTextStyle.current,
  label: (@Composable () -> Unit)? = null,
  placeholder: (@Composable () -> Unit)? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  supportingText: (@Composable () -> Unit)? = null,
  isError: Boolean = false,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  singleLine: Boolean = false,
  maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
  minLines: Int = 1,
  interactionSource: MutableInteractionSource? = null,
) {
  val scheme = MaterialTheme.colorScheme
  val source = interactionSource ?: remember { MutableInteractionSource() }
  val focused by source.collectIsFocusedAsState()
  val lifted = focused || value.isNotEmpty()
  val t by animateFloatAsState(if (lifted) 1f else 0f, tween(150), label = "label")
  val accent = scheme.secondary
  val line = when {
    isError -> scheme.error
    focused -> accent
    !enabled -> scheme.onSurface.copy(alpha = 0.26f)
    else -> scheme.onSurface.copy(alpha = 0.42f)
  }
  val hint = when {
    isError -> scheme.error
    focused -> accent
    else -> scheme.onSurfaceVariant
  }
  val ink = scheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f)
  val style = if (textStyle.color.isSpecified) textStyle else textStyle.copy(color = ink)
  val typography = MaterialTheme.typography

  Column(modifier) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      modifier = Modifier.fillMaxWidth(),
      enabled = enabled,
      readOnly = readOnly,
      textStyle = style,
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      singleLine = singleLine,
      maxLines = maxLines,
      minLines = minLines,
      visualTransformation = visualTransformation,
      interactionSource = source,
      cursorBrush = SolidColor(accent),
      decorationBox = { inner ->
        Row(
          Modifier.fillMaxWidth().heightIn(min = if (label != null) 56.dp else 48.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (leadingIcon != null) {
            Box(Modifier.padding(end = 12.dp)) {
              CompositionLocalProvider(LocalContentColor provides scheme.onSurfaceVariant, content = leadingIcon)
            }
          }
          Box(Modifier.weight(1f).padding(top = if (label != null) 20.dp else 12.dp, bottom = 8.dp)) {
            if (label != null) {
              Box(Modifier.offset(y = (-16f * t).dp)) {
                CompositionLocalProvider(LocalContentColor provides hint) {
                  ProvideTextStyle(typography.bodyLarge.copy(fontSize = lerp(16.sp, 12.sp, t))) { label() }
                }
              }
            }
            if (placeholder != null && value.isEmpty() && (label == null || focused)) {
              CompositionLocalProvider(LocalContentColor provides scheme.onSurface.copy(alpha = 0.38f), content = placeholder)
            }
            inner()
          }
          if (trailingIcon != null) {
            Box(Modifier.padding(start = 12.dp)) {
              CompositionLocalProvider(LocalContentColor provides scheme.onSurfaceVariant, content = trailingIcon)
            }
          }
        }
      },
    )
    Box(Modifier.fillMaxWidth().height(if (focused) 2.dp else 1.dp).background(line))
    if (supportingText != null) {
      Box(Modifier.padding(top = 4.dp)) {
        CompositionLocalProvider(LocalContentColor provides if (isError) scheme.error else scheme.onSurfaceVariant) {
          ProvideTextStyle(typography.bodySmall) { supportingText() }
        }
      }
    }
  }
}
