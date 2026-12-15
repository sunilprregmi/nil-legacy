package np.com.sunilpr.nil.ui.m1

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.max
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------ opt-in markers kept so existing @OptIn lines compile */

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
@Retention(AnnotationRetention.BINARY)
annotation class ExperimentalMaterial3Api

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
@Retention(AnnotationRetention.BINARY)
annotation class ExperimentalMaterial3ExpressiveApi

/* ------------------------------------------------------------------ theme */

@Immutable
data class ColorScheme(
  val primary: Color, val onPrimary: Color, val primaryContainer: Color, val onPrimaryContainer: Color,
  val secondary: Color, val onSecondary: Color, val secondaryContainer: Color, val onSecondaryContainer: Color,
  val tertiary: Color, val onTertiary: Color, val tertiaryContainer: Color, val onTertiaryContainer: Color,
  val error: Color, val onError: Color, val errorContainer: Color, val onErrorContainer: Color,
  val background: Color, val onBackground: Color,
  val surface: Color, val onSurface: Color, val surfaceVariant: Color, val onSurfaceVariant: Color,
  val inverseSurface: Color, val inverseOnSurface: Color, val inversePrimary: Color,
  val outline: Color, val outlineVariant: Color, val scrim: Color,
  val surfaceDim: Color, val surfaceBright: Color,
  val surfaceContainerLowest: Color, val surfaceContainerLow: Color, val surfaceContainer: Color,
  val surfaceContainerHigh: Color, val surfaceContainerHighest: Color,
)

@Immutable
class Typography(
  val displayLarge: TextStyle, val displayMedium: TextStyle, val displaySmall: TextStyle,
  val headlineLarge: TextStyle, val headlineMedium: TextStyle, val headlineSmall: TextStyle,
  val titleLarge: TextStyle, val titleMedium: TextStyle, val titleSmall: TextStyle,
  val bodyLarge: TextStyle, val bodyMedium: TextStyle, val bodySmall: TextStyle,
  val labelLarge: TextStyle, val labelMedium: TextStyle, val labelSmall: TextStyle,
)

@Immutable
class Shapes(
  val extraSmall: Shape, val small: Shape, val medium: Shape, val large: Shape, val extraLarge: Shape,
)

val LocalColorScheme = staticCompositionLocalOf<ColorScheme> { error("No theme provided") }
val LocalTypography = staticCompositionLocalOf<Typography> { error("No theme provided") }
val LocalShapes = staticCompositionLocalOf<Shapes> { error("No theme provided") }
val LocalContentColor = compositionLocalOf { Color.Black }
val LocalTextStyle = compositionLocalOf { TextStyle.Default }
val LocalAllCaps = compositionLocalOf { false }

object MaterialTheme {
  val colorScheme: ColorScheme
    @Composable @ReadOnlyComposable get() = LocalColorScheme.current
  val typography: Typography
    @Composable @ReadOnlyComposable get() = LocalTypography.current
  val shapes: Shapes
    @Composable @ReadOnlyComposable get() = LocalShapes.current
}

@Composable
fun MaterialTheme(
  colorScheme: ColorScheme,
  typography: Typography,
  shapes: Shapes,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(
    LocalColorScheme provides colorScheme,
    LocalTypography provides typography,
    LocalShapes provides shapes,
    LocalIndication provides M1Ripple,
    LocalContentColor provides colorScheme.onSurface,
    LocalTextStyle provides typography.bodyLarge,
  ) { content() }
}

@Composable
fun ProvideTextStyle(value: TextStyle, content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.merge(value), content = content)
}

@Composable
@ReadOnlyComposable
fun contentColorFor(backgroundColor: Color): Color {
  val s = MaterialTheme.colorScheme
  val match = when (backgroundColor) {
    s.primary -> s.onPrimary
    s.secondary -> s.onSecondary
    s.tertiary -> s.onTertiary
    s.background -> s.onBackground
    s.error -> s.onError
    s.primaryContainer -> s.onPrimaryContainer
    s.secondaryContainer -> s.onSecondaryContainer
    s.tertiaryContainer -> s.onTertiaryContainer
    s.errorContainer -> s.onErrorContainer
    s.surface -> s.onSurface
    s.surfaceVariant -> s.onSurfaceVariant
    s.surfaceDim, s.surfaceBright, s.surfaceContainerLowest, s.surfaceContainerLow, s.surfaceContainer,
    s.surfaceContainerHigh, s.surfaceContainerHighest -> s.onSurface
    s.inverseSurface -> s.inverseOnSurface
    else -> Color.Unspecified
  }
  return match.takeOrElse { LocalContentColor.current }
}

/* ------------------------------------------------------------------ Material 1 ripple: an ink circle that spreads from the touch point */

object M1Ripple : IndicationNodeFactory {
  override fun create(interactionSource: InteractionSource): DelegatableNode = RippleNode(interactionSource)
  override fun hashCode(): Int = -7
  override fun equals(other: Any?): Boolean = other === this
}

private class RippleNode(private val source: InteractionSource) :
  Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
  private val spread = Animatable(0f)
  private val fade = Animatable(0f)
  private var origin = Offset.Unspecified

  override fun onAttach() {
    coroutineScope.launch {
      source.interactions.collect { interaction ->
        when (interaction) {
          is PressInteraction.Press -> {
            origin = interaction.pressPosition
            launch {
              fade.snapTo(1f)
              spread.snapTo(0f)
              spread.animateTo(1f, tween(225, easing = LinearOutSlowInEasing))
            }
          }
          is PressInteraction.Release, is PressInteraction.Cancel -> launch { fade.animateTo(0f, tween(150)) }
          else -> Unit
        }
      }
    }
  }

  override fun ContentDrawScope.draw() {
    drawContent()
    if (fade.value > 0f) {
      val color = currentValueOf(LocalContentColor).copy(alpha = 0.14f * fade.value)
      val c = if (origin.isSpecified) origin else Offset(size.width / 2, size.height / 2)
      val reach = hypot(max(c.x, size.width - c.x), max(c.y, size.height - c.y))
      clipRect { drawCircle(color, radius = reach * spread.value, center = c) }
    }
  }
}

/* ------------------------------------------------------------------ Text */

@Composable
fun Text(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  fontSize: TextUnit = TextUnit.Unspecified,
  fontStyle: FontStyle? = null,
  fontWeight: FontWeight? = null,
  fontFamily: FontFamily? = null,
  letterSpacing: TextUnit = TextUnit.Unspecified,
  textDecoration: TextDecoration? = null,
  textAlign: TextAlign? = null,
  lineHeight: TextUnit = TextUnit.Unspecified,
  overflow: TextOverflow = TextOverflow.Clip,
  softWrap: Boolean = true,
  maxLines: Int = Int.MAX_VALUE,
  minLines: Int = 1,
  onTextLayout: (TextLayoutResult) -> Unit = {},
  style: TextStyle = LocalTextStyle.current,
) {
  val ink = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
  val merged = style.merge(
    color = ink,
    fontSize = fontSize,
    fontWeight = fontWeight,
    fontStyle = fontStyle,
    fontFamily = fontFamily,
    letterSpacing = letterSpacing,
    textDecoration = textDecoration,
    textAlign = textAlign ?: TextAlign.Unspecified,
    lineHeight = lineHeight,
  )
  BasicText(
    text = if (LocalAllCaps.current) text.uppercase() else text,
    modifier = modifier,
    style = merged,
    onTextLayout = onTextLayout,
    overflow = overflow,
    softWrap = softWrap,
    maxLines = maxLines,
    minLines = minLines,
  )
}

@Composable
fun Text(
  text: AnnotatedString,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
  fontSize: TextUnit = TextUnit.Unspecified,
  fontStyle: FontStyle? = null,
  fontWeight: FontWeight? = null,
  fontFamily: FontFamily? = null,
  letterSpacing: TextUnit = TextUnit.Unspecified,
  textDecoration: TextDecoration? = null,
  textAlign: TextAlign? = null,
  lineHeight: TextUnit = TextUnit.Unspecified,
  overflow: TextOverflow = TextOverflow.Clip,
  softWrap: Boolean = true,
  maxLines: Int = Int.MAX_VALUE,
  minLines: Int = 1,
  onTextLayout: (TextLayoutResult) -> Unit = {},
  style: TextStyle = LocalTextStyle.current,
) {
  val ink = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
  val merged = style.merge(
    color = ink,
    fontSize = fontSize,
    fontWeight = fontWeight,
    fontStyle = fontStyle,
    fontFamily = fontFamily,
    letterSpacing = letterSpacing,
    textDecoration = textDecoration,
    textAlign = textAlign ?: TextAlign.Unspecified,
    lineHeight = lineHeight,
  )
  BasicText(
    text = if (LocalAllCaps.current) AnnotatedString(text.text.uppercase()) else text,
    modifier = modifier,
    style = merged,
    onTextLayout = onTextLayout,
    overflow = overflow,
    softWrap = softWrap,
    maxLines = maxLines,
    minLines = minLines,
  )
}

@Composable
internal fun Caps(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalAllCaps provides true, content = content)
}

/* ------------------------------------------------------------------ Icon */

private fun Size.isInfinite() = width.isInfinite() && height.isInfinite()

private fun Modifier.defaultSizeFor(painter: Painter): Modifier =
  if (painter.intrinsicSize == Size.Unspecified || painter.intrinsicSize.isInfinite()) this.size(24.dp) else this

@Composable
fun Icon(
  painter: Painter,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  tint: Color = LocalContentColor.current,
) {
  val filter = if (tint.isSpecified) ColorFilter.tint(tint) else null
  val semantics = if (contentDescription != null) {
    Modifier.semantics {
      this.contentDescription = contentDescription
      this.role = Role.Image
    }
  } else Modifier
  Box(modifier.defaultSizeFor(painter).paint(painter, colorFilter = filter, contentScale = ContentScale.Fit).then(semantics))
}

@Composable
fun Icon(
  imageVector: ImageVector,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  tint: Color = LocalContentColor.current,
) = Icon(rememberVectorPainter(imageVector), contentDescription, modifier, tint)

/* ------------------------------------------------------------------ Surface */

@Composable
private fun SurfaceBox(
  modifier: Modifier,
  shape: Shape,
  color: Color,
  contentColor: Color,
  shadowElevation: Dp,
  border: BorderStroke?,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalContentColor provides contentColor) {
    Box(
      modifier
        .shadow(shadowElevation, shape, clip = false)
        .then(if (border != null) Modifier.border(border, shape) else Modifier)
        .background(color, shape)
        .clip(shape),
      propagateMinConstraints = true,
    ) { content() }
  }
}

@Composable
fun Surface(
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.shapes.extraSmall,
  color: Color = MaterialTheme.colorScheme.surface,
  contentColor: Color = contentColorFor(color),
  tonalElevation: Dp = 0.dp,
  shadowElevation: Dp = 0.dp,
  border: BorderStroke? = null,
  content: @Composable () -> Unit,
) = SurfaceBox(modifier, shape, color, contentColor, shadowElevation, border, content)

@Composable
fun Surface(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = MaterialTheme.shapes.extraSmall,
  color: Color = MaterialTheme.colorScheme.surface,
  contentColor: Color = contentColorFor(color),
  tonalElevation: Dp = 0.dp,
  shadowElevation: Dp = 0.dp,
  border: BorderStroke? = null,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable () -> Unit,
) = SurfaceBox(
  modifier.clickable(
    interactionSource = interactionSource,
    indication = LocalIndication.current,
    enabled = enabled,
    role = Role.Button,
    onClick = onClick,
  ),
  shape, color, contentColor, shadowElevation, border, content,
)

@Composable
fun Surface(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  shape: Shape = MaterialTheme.shapes.extraSmall,
  color: Color = MaterialTheme.colorScheme.surface,
  contentColor: Color = contentColorFor(color),
  tonalElevation: Dp = 0.dp,
  shadowElevation: Dp = 0.dp,
  border: BorderStroke? = null,
  interactionSource: MutableInteractionSource? = null,
  content: @Composable () -> Unit,
) = SurfaceBox(
  modifier.toggleable(
    value = checked,
    interactionSource = interactionSource,
    indication = LocalIndication.current,
    enabled = enabled,
    role = Role.Switch,
    onValueChange = onCheckedChange,
  ),
  shape, color, contentColor, shadowElevation, border, content,
)

/* ------------------------------------------------------------------ Icon button and dividers */

@Composable
fun IconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable () -> Unit,
) {
  Box(
    modifier
      .size(48.dp)
      .clip(CircleShape)
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    val ink = LocalContentColor.current
    CompositionLocalProvider(LocalContentColor provides if (enabled) ink else ink.copy(alpha = 0.38f), content = content)
  }
}

@Composable
fun HorizontalDivider(
  modifier: Modifier = Modifier,
  thickness: Dp = 1.dp,
  color: Color = MaterialTheme.colorScheme.outlineVariant,
) {
  Box(modifier.fillMaxWidth().height(thickness).background(color))
}

@Composable
fun VerticalDivider(
  modifier: Modifier = Modifier,
  thickness: Dp = 1.dp,
  color: Color = MaterialTheme.colorScheme.outlineVariant,
) {
  Box(modifier.fillMaxHeight().width(thickness).background(color))
}
