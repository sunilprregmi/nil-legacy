package np.com.sunilpr.nil.ui.m1

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val Corner = RoundedCornerShape(2.dp)

/* ------------------------------------------------------------------ Buttons */

@Immutable
class ButtonColors(
  val containerColor: Color,
  val contentColor: Color,
  val disabledContainerColor: Color,
  val disabledContentColor: Color,
)

object ButtonDefaults {
  val IconSize: Dp = 18.dp
  val IconSpacing: Dp = 8.dp

  @Composable
  fun buttonColors(
    containerColor: Color = MaterialTheme.colorScheme.secondary,
    contentColor: Color = MaterialTheme.colorScheme.onSecondary,
    disabledContainerColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
    disabledContentColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.26f),
  ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

  @Composable
  fun textButtonColors(
    containerColor: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.secondary,
    disabledContainerColor: Color = Color.Transparent,
    disabledContentColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.26f),
  ) = ButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)
}

private val RaisedPadding = PaddingValues(horizontal = 16.dp)
private val FlatPadding = PaddingValues(horizontal = 8.dp)

@Composable
private fun ButtonBase(
  onClick: () -> Unit,
  modifier: Modifier,
  enabled: Boolean,
  colors: ButtonColors,
  raised: Boolean,
  contentPadding: PaddingValues,
  interactionSource: MutableInteractionSource?,
  content: @Composable RowScope.() -> Unit,
) {
  val source = interactionSource ?: remember { MutableInteractionSource() }
  val pressed by source.collectIsPressedAsState()
  val elevation by animateDpAsState(if (raised && enabled) (if (pressed) 8.dp else 2.dp) else 0.dp, tween(100), label = "lift")
  Surface(
    onClick = onClick,
    modifier = modifier.defaultMinSize(minWidth = 64.dp, minHeight = 36.dp),
    enabled = enabled,
    shape = Corner,
    color = if (enabled) colors.containerColor else colors.disabledContainerColor,
    contentColor = if (enabled) colors.contentColor else colors.disabledContentColor,
    shadowElevation = elevation,
    interactionSource = source,
  ) {
    Row(
      Modifier.defaultMinSize(minHeight = 36.dp).padding(contentPadding),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val scope = this
      Caps { ProvideTextStyle(MaterialTheme.typography.labelLarge) { scope.content() } }
    }
  }
}

/** Raised button in the accent colour. */
@Composable
fun Button(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: ButtonColors = ButtonDefaults.buttonColors(),
  contentPadding: PaddingValues = RaisedPadding,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable RowScope.() -> Unit,
) = ButtonBase(onClick, modifier, enabled, colors, true, contentPadding, interactionSource, content)

/** Raised grey button. */
@Composable
fun FilledTonalButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: ButtonColors = ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.surfaceDim,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ),
  contentPadding: PaddingValues = RaisedPadding,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable RowScope.() -> Unit,
) = ButtonBase(onClick, modifier, enabled, colors, true, contentPadding, interactionSource, content)

/** Flat button. */
@Composable
fun TextButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: ButtonColors = ButtonDefaults.textButtonColors(),
  contentPadding: PaddingValues = FlatPadding,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable RowScope.() -> Unit,
) = ButtonBase(onClick, modifier, enabled, colors, false, contentPadding, interactionSource, content)

/** Material 1 has no outlined button: this is a flat button. */
@Composable
fun OutlinedButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  colors: ButtonColors = ButtonDefaults.textButtonColors(),
  contentPadding: PaddingValues = FlatPadding,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable RowScope.() -> Unit,
) = ButtonBase(onClick, modifier, enabled, colors, false, contentPadding, interactionSource, content)

@Composable
fun FloatingActionButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = MaterialTheme.colorScheme.secondary,
  contentColor: Color = MaterialTheme.colorScheme.onSecondary,
  content: @Composable () -> Unit,
) {
  val source = remember { MutableInteractionSource() }
  val pressed by source.collectIsPressedAsState()
  val elevation by animateDpAsState(if (pressed) 12.dp else 6.dp, tween(100), label = "fab")
  Surface(
    onClick = onClick,
    modifier = modifier.size(56.dp),
    shape = CircleShape,
    color = containerColor,
    contentColor = contentColor,
    shadowElevation = elevation,
    interactionSource = source,
  ) { Box(Modifier.fillMaxSize(), Alignment.Center) { content() } }
}

@Composable
fun FilledIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    modifier = modifier.defaultMinSize(48.dp, 48.dp),
    shape = CircleShape,
    color = scheme.secondary,
    contentColor = scheme.onSecondary,
    shadowElevation = 6.dp,
  ) { Box(Modifier.fillMaxSize(), Alignment.Center) { content() } }
}

@Composable
fun FilledTonalIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    onClick = onClick,
    modifier = modifier.defaultMinSize(40.dp, 40.dp),
    shape = CircleShape,
    color = scheme.surfaceDim,
    contentColor = scheme.onSurface,
    shadowElevation = 2.dp,
  ) { Box(Modifier.fillMaxSize(), Alignment.Center) { content() } }
}

@Composable
fun FilledIconToggleButton(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    checked = checked,
    onCheckedChange = onCheckedChange,
    modifier = modifier.size(48.dp),
    shape = CircleShape,
    color = if (checked) scheme.secondary else scheme.surfaceDim,
    contentColor = if (checked) scheme.onSecondary else scheme.onSurfaceVariant,
  ) { Box(Modifier.fillMaxSize(), Alignment.Center) { content() } }
}

/* ------------------------------------------------------------------ Switch (34 x 14dp track, 20dp thumb) */

@Composable
fun Switch(
  checked: Boolean,
  onCheckedChange: ((Boolean) -> Unit)?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val scheme = MaterialTheme.colorScheme
  val light = scheme.surface.luminance() > 0.5f
  val on = scheme.secondary
  val thumbOff = if (light) Color(0xFFFAFAFA) else Color(0xFFBDBDBD)
  val trackOff = if (light) Color.Black.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.3f)
  val fraction by animateFloatAsState(if (checked) 1f else 0f, tween(100), label = "switch")
  val thumb = lerp(thumbOff, on, fraction)
  val track = lerp(trackOff, on.copy(alpha = 0.5f), fraction)
  val toggle = if (onCheckedChange != null) {
    Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
  } else Modifier
  Box(modifier.then(toggle).alpha(if (enabled) 1f else 0.5f).size(width = 38.dp, height = 24.dp)) {
    Box(Modifier.align(Alignment.Center).size(width = 34.dp, height = 14.dp).clip(RoundedCornerShape(7.dp)).background(track))
    Box(
      Modifier
        .align(Alignment.CenterStart)
        .offset(x = (18f * fraction).dp)
        .size(20.dp)
        .shadow(2.dp, CircleShape)
        .background(thumb, CircleShape),
    )
  }
}

/* ------------------------------------------------------------------ Checkbox and radio button */

@Composable
fun Checkbox(
  checked: Boolean,
  onCheckedChange: ((Boolean) -> Unit)?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val scheme = MaterialTheme.colorScheme
  val accent = scheme.secondary
  val edge = scheme.onSurfaceVariant
  val toggle = if (onCheckedChange != null) {
    Modifier.toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
  } else Modifier
  Box(modifier.then(toggle).alpha(if (enabled) 1f else 0.5f).size(24.dp), Alignment.Center) {
    Canvas(Modifier.size(18.dp)) {
      val r = CornerRadius(2.dp.toPx(), 2.dp.toPx())
      if (checked) {
        drawRoundRect(accent, cornerRadius = r)
        val path = Path().apply {
          moveTo(size.width * 0.2f, size.height * 0.52f)
          lineTo(size.width * 0.42f, size.height * 0.74f)
          lineTo(size.width * 0.8f, size.height * 0.28f)
        }
        drawPath(path, Color.White, style = Stroke(width = 2.dp.toPx()))
      } else {
        val w = 2.dp.toPx()
        drawRoundRect(
          edge,
          topLeft = Offset(w / 2, w / 2),
          size = Size(size.width - w, size.height - w),
          cornerRadius = r,
          style = Stroke(width = w),
        )
      }
    }
  }
}

@Composable
fun RadioButton(
  selected: Boolean,
  onClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val scheme = MaterialTheme.colorScheme
  val ring = if (selected) scheme.secondary else scheme.onSurfaceVariant
  val dot by animateDpAsState(if (selected) 10.dp else 0.dp, tween(150), label = "dot")
  val tap = if (onClick != null) {
    Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
  } else Modifier
  Box(modifier.then(tap).alpha(if (enabled) 1f else 0.5f).size(24.dp), Alignment.Center) {
    Box(Modifier.size(20.dp).border(2.dp, ring, CircleShape))
    Box(Modifier.size(dot).background(scheme.secondary, CircleShape))
  }
}

/* ------------------------------------------------------------------ Slider (2dp track, 12dp thumb that grows to 18dp) */

class SliderState(initial: Float = 0f) {
  var value by mutableFloatStateOf(initial)
}

@Composable
fun Slider(
  state: SliderState,
  onValueChange: (Float) -> Unit,
  onValueChangeFinished: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val accent = MaterialTheme.colorScheme.secondary
  val change by rememberUpdatedState(onValueChange)
  val finished by rememberUpdatedState(onValueChangeFinished)
  var pressed by remember { mutableStateOf(false) }
  var width by remember { mutableIntStateOf(1) }
  val thumb by animateDpAsState(if (pressed) 18.dp else 12.dp, tween(100), label = "thumb")
  Box(
    modifier
      .fillMaxWidth()
      .height(48.dp)
      .padding(horizontal = 9.dp)
      .onSizeChanged { width = it.width.coerceAtLeast(1) }
      .pointerInput(Unit) {
        awaitEachGesture {
          val down = awaitFirstDown()
          pressed = true
          fun update(x: Float) {
            val f = (x / size.width).coerceIn(0f, 1f)
            state.value = f
            change(f)
          }
          update(down.position.x)
          while (true) {
            val c = awaitPointerEvent().changes.firstOrNull() ?: break
            if (!c.pressed) break
            update(c.position.x)
            c.consume()
          }
          pressed = false
          finished?.invoke()
        }
      },
    contentAlignment = Alignment.CenterStart,
  ) {
    Box(Modifier.fillMaxWidth().height(2.dp).background(accent.copy(alpha = 0.3f)))
    Box(Modifier.fillMaxWidth(state.value.coerceIn(0f, 1f)).height(2.dp).background(accent))
    Box(
      Modifier
        .offset { IntOffset((width * state.value.coerceIn(0f, 1f) - thumb.toPx() / 2).roundToInt(), 0) }
        .size(thumb)
        .background(accent, CircleShape),
    )
  }
}

/* ------------------------------------------------------------------ Tabs (stand in for segmented buttons) */

interface SingleChoiceSegmentedButtonRowScope : RowScope

object SegmentedButtonDefaults {
  fun itemShape(index: Int, count: Int): Shape = RectangleShape
}

@Composable
fun SingleChoiceSegmentedButtonRow(
  modifier: Modifier = Modifier,
  content: @Composable SingleChoiceSegmentedButtonRowScope.() -> Unit,
) {
  val divider = np.com.sunilpr.nil.ui.theme.M1.colors.divider
  Box(modifier) {
    Row(Modifier.fillMaxWidth().height(48.dp)) {
      val rowScope: RowScope = this
      val scope = object : SingleChoiceSegmentedButtonRowScope, RowScope by rowScope {}
      scope.content()
    }
    Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(1.dp).background(divider))
  }
}

@Composable
fun SingleChoiceSegmentedButtonRowScope.SegmentedButton(
  selected: Boolean,
  onClick: () -> Unit,
  shape: Shape = RectangleShape,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: (@Composable () -> Unit)? = null,
  label: @Composable () -> Unit,
) {
  val accent = MaterialTheme.colorScheme.secondary
  val ink = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
  Box(
    modifier
      .weight(1f)
      .fillMaxHeight()
      .selectable(selected = selected, enabled = enabled, role = Role.Tab, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    CompositionLocalProvider(LocalContentColor provides ink, LocalAllCaps provides true) {
      ProvideTextStyle(MaterialTheme.typography.labelLarge) { label() }
    }
    if (selected) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(2.dp).background(accent))
  }
}

/** One Material 1 tab (48dp, upper-case label, 2dp accent underline) for scrollable tab strips. */
@Composable
fun M1Tab(
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  label: @Composable () -> Unit,
) {
  val accent = MaterialTheme.colorScheme.secondary
  val ink = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
  Surface(
    onClick = onClick,
    modifier = modifier.height(48.dp).widthIn(min = 72.dp),
    shape = RectangleShape,
    color = Color.Transparent,
    contentColor = ink,
    interactionSource = interactionSource,
  ) {
    Box(Modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
      Row(
        Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (leadingIcon != null) leadingIcon()
        CompositionLocalProvider(LocalAllCaps provides true) {
          ProvideTextStyle(MaterialTheme.typography.labelLarge) { label() }
        }
      }
      if (selected) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(2.dp).background(accent))
    }
  }
}

/* ------------------------------------------------------------------ Chips (32dp, 16dp radius) */

object FilterChipDefaults { val IconSize = 18.dp }
object AssistChipDefaults { val IconSize = 18.dp }

@Composable
private fun Chip(
  onClick: () -> Unit,
  modifier: Modifier,
  enabled: Boolean,
  container: Color,
  ink: Color,
  iconInk: Color,
  leadingIcon: (@Composable () -> Unit)?,
  trailingIcon: (@Composable () -> Unit)?,
  interactionSource: MutableInteractionSource?,
  label: @Composable () -> Unit,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.height(32.dp).alpha(if (enabled) 1f else 0.5f),
    enabled = enabled,
    shape = RoundedCornerShape(16.dp),
    color = container,
    contentColor = ink,
    interactionSource = interactionSource,
  ) {
    Row(
      Modifier.padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingIcon != null) CompositionLocalProvider(LocalContentColor provides iconInk) { leadingIcon() }
      ProvideTextStyle(MaterialTheme.typography.labelLarge) { label() }
      if (trailingIcon != null) CompositionLocalProvider(LocalContentColor provides iconInk) { trailingIcon() }
    }
  }
}

@Composable
fun FilterChip(
  selected: Boolean,
  onClick: () -> Unit,
  label: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
  interactionSource: MutableInteractionSource? = null,
) {
  val scheme = MaterialTheme.colorScheme
  Chip(
    onClick, modifier, enabled,
    container = if (selected) scheme.secondary else scheme.surfaceDim,
    ink = if (selected) scheme.onSecondary else scheme.onSurface,
    iconInk = if (selected) scheme.onSecondary else scheme.onSurfaceVariant,
    leadingIcon, trailingIcon, interactionSource, label,
  )
}

@Composable
fun AssistChip(
  onClick: () -> Unit,
  label: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  leadingIcon: (@Composable () -> Unit)? = null,
  trailingIcon: (@Composable () -> Unit)? = null,
) {
  val scheme = MaterialTheme.colorScheme
  Chip(onClick, modifier, enabled, scheme.surfaceDim, scheme.onSurface, scheme.onSurfaceVariant, leadingIcon, trailingIcon, null, label)
}

/* ------------------------------------------------------------------ Progress */

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.secondary) {
  val transition = rememberInfiniteTransition(label = "spin")
  val rotation by transition.animateFloat(
    0f, 360f, infiniteRepeatable(tween(1568, easing = LinearEasing)), label = "rotation",
  )
  val sweep by transition.animateFloat(
    20f, 270f, infiniteRepeatable(tween(666, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sweep",
  )
  Canvas(modifier.size(40.dp)) {
    val stroke = 3.dp.toPx()
    drawArc(
      color,
      startAngle = rotation - 90f,
      sweepAngle = sweep,
      useCenter = false,
      topLeft = Offset(stroke / 2, stroke / 2),
      size = Size(size.width - stroke, size.height - stroke),
      style = Stroke(stroke),
    )
  }
}

/** The raised white disc that Lollipop wraps around a refresh spinner. */
@Composable
fun ContainedLoadingIndicator(modifier: Modifier = Modifier) {
  Surface(modifier.defaultMinSize(48.dp, 48.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
    Box(Modifier.padding(8.dp), Alignment.Center) { LoadingIndicator(Modifier.size(32.dp)) }
  }
}

private fun seg(t: Float, from: Float, to: Float, easing: Easing): Float =
  easing.transform(((t - from) / (to - from)).coerceIn(0f, 1f))

/** Material 1 linear progress: a 4dp bar on a 30% track. Indeterminate is the two-bar sweep. */
@Composable
fun LinearProgressIndicator(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.secondary) {
  val transition = rememberInfiniteTransition(label = "bar")
  val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2000, easing = LinearEasing)), label = "sweep")
  Canvas(modifier.fillMaxWidth().height(4.dp)) {
    drawRect(color.copy(alpha = 0.3f))
    val w = size.width
    fun bar(tail: Float, head: Float) {
      if (head > tail) drawRect(color, Offset(w * tail, 0f), Size(w * (head - tail), size.height))
    }
    bar(seg(t, 0.15f, 0.65f, FastOutSlowInEasing), seg(t, 0f, 0.5f, LinearOutSlowInEasing))
    bar(seg(t, 0.6f, 1f, FastOutSlowInEasing), seg(t, 0.45f, 0.85f, LinearOutSlowInEasing))
  }
}

@Composable
fun LinearProgressIndicator(progress: () -> Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.secondary) {
  Canvas(modifier.fillMaxWidth().height(4.dp)) {
    drawRect(color.copy(alpha = 0.3f))
    drawRect(color, size = Size(size.width * progress().coerceIn(0f, 1f), size.height))
  }
}

@Composable
fun LinearWavyProgressIndicator(modifier: Modifier = Modifier) = LinearProgressIndicator(modifier)

@Composable
fun LinearWavyProgressIndicator(progress: () -> Float, modifier: Modifier = Modifier) = LinearProgressIndicator(progress, modifier)
