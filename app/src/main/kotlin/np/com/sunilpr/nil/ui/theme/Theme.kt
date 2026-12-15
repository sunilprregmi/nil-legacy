package np.com.sunilpr.nil.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import np.com.sunilpr.nil.ui.m1.ColorScheme
import np.com.sunilpr.nil.ui.m1.MaterialTheme
import np.com.sunilpr.nil.ui.m1.Shapes
import np.com.sunilpr.nil.ui.m1.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import np.com.sunilpr.nil.data.AccentScheme

object ImmersiveState {
  @Volatile var enabled: Boolean = false
}

/** Material Design 1 (2014) colour roles that Material 3 has no slot for. */
@Immutable
class M1Colors(
  val toolbar: Color,
  val statusBar: Color,
  val onToolbar: Color,
  val accent: Color,
  val divider: Color,
)

val LocalM1Colors = staticCompositionLocalOf {
  M1Colors(Color(0xFF3F51B5), Color(0xFF303F9F), Color.White, Color(0xFFFF4081), Color(0xFFE0E0E0))
}

object M1 {
  val colors: M1Colors
    @Composable get() = LocalM1Colors.current
}

private class M1Palette(val p500: Color, val p700: Color, val accent: Color)

private fun palette(accent: AccentScheme): M1Palette = when (accent) {
  AccentScheme.BLUE -> M1Palette(Color(0xFF2196F3), Color(0xFF1976D2), Color(0xFFFF4081))
  AccentScheme.TEAL -> M1Palette(Color(0xFF009688), Color(0xFF00796B), Color(0xFFFF9100))
  AccentScheme.GREEN -> M1Palette(Color(0xFF4CAF50), Color(0xFF388E3C), Color(0xFFF50057))
  AccentScheme.ORANGE -> M1Palette(Color(0xFFFF9800), Color(0xFFF57C00), Color(0xFF2979FF))
  AccentScheme.RED -> M1Palette(Color(0xFFF44336), Color(0xFFD32F2F), Color(0xFF536DFE))
  AccentScheme.PINK -> M1Palette(Color(0xFFE91E63), Color(0xFFC2185B), Color(0xFF2979FF))
  AccentScheme.PURPLE -> M1Palette(Color(0xFF9C27B0), Color(0xFF7B1FA2), Color(0xFFFFAB00))
}

private val Roboto = FontFamily.Default

private fun style(size: Int, line: Int, weight: FontWeight, spacing: Float = 0f) =
  TextStyle(fontFamily = Roboto, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = spacing.sp)

/** Material Design 1 type scale mapped onto the Material 3 slots. */
val M1Typography = Typography(
  displayLarge = style(112, 128, FontWeight.Light, -1.5f),
  displayMedium = style(56, 64, FontWeight.Normal),
  displaySmall = style(45, 52, FontWeight.Normal),
  headlineLarge = style(34, 40, FontWeight.Normal),
  headlineMedium = style(24, 32, FontWeight.Normal),
  headlineSmall = style(20, 28, FontWeight.Medium),
  titleLarge = style(20, 28, FontWeight.Medium),
  titleMedium = style(16, 24, FontWeight.Normal),
  titleSmall = style(14, 20, FontWeight.Medium),
  bodyLarge = style(16, 24, FontWeight.Normal),
  bodyMedium = style(14, 20, FontWeight.Normal),
  bodySmall = style(12, 16, FontWeight.Normal),
  labelLarge = style(14, 20, FontWeight.Medium),
  labelMedium = style(12, 16, FontWeight.Medium),
  labelSmall = style(11, 16, FontWeight.Medium),
)

/** Material Design 1 surfaces have 2dp corners. */
val M1Shapes = Shapes(
  extraSmall = RoundedCornerShape(2.dp),
  small = RoundedCornerShape(2.dp),
  medium = RoundedCornerShape(2.dp),
  large = RoundedCornerShape(2.dp),
  extraLarge = RoundedCornerShape(2.dp),
)

@Composable
fun NilPlayerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  accent: AccentScheme = AccentScheme.BLUE,
  amoled: Boolean = false,
  content: @Composable () -> Unit,
) {
  val scheme = remember(darkTheme, accent, amoled) {
    val base = colorSchemeFor(accent, darkTheme)
    if (darkTheme && amoled) base.toAmoled() else base
  }
  val m1 = remember(darkTheme, accent, amoled) { m1ColorsFor(accent, darkTheme, amoled) }
  CompositionLocalProvider(LocalM1Colors provides m1) {
    MaterialTheme(colorScheme = scheme, typography = M1Typography, shapes = M1Shapes, content = content)
  }
}

fun m1ColorsFor(accent: AccentScheme, dark: Boolean, amoled: Boolean = false): M1Colors {
  val p = palette(accent)
  return if (dark) {
    M1Colors(
      toolbar = if (amoled) Color.Black else Color(0xFF212121),
      statusBar = Color.Black,
      onToolbar = Color.White,
      accent = p.accent,
      divider = Color(0xFF616161),
    )
  } else {
    M1Colors(toolbar = p.p500, statusBar = p.p700, onToolbar = Color.White, accent = p.accent, divider = Color(0xFFE0E0E0))
  }
}

fun colorSchemeFor(accent: AccentScheme, dark: Boolean): ColorScheme =
  if (dark) darkScheme(palette(accent)) else lightScheme(palette(accent))

private fun ColorScheme.toAmoled() = copy(
  background = Color.Black,
  surface = Color(0xFF121212),
  surfaceDim = Color(0xFF3A3A3A),
  surfaceContainerLowest = Color(0xFF121212),
  surfaceContainerLow = Color(0xFF121212),
  surfaceContainer = Color(0xFF121212),
  surfaceContainerHigh = Color(0xFF1E1E1E),
  surfaceContainerHighest = Color(0xFF2C2C2C),
)

internal fun tonal(hue: Float, saturation: Float, tone: Float): Color {
  var low = 0f
  var high = 1f
  repeat(24) {
    val mid = (low + high) / 2
    val lab = DoubleArray(3)
    ColorUtils.colorToLAB(ColorUtils.HSLToColor(floatArrayOf(hue, saturation, mid)), lab)
    if (lab[0] < tone) low = mid else high = mid
  }
  return Color(ColorUtils.HSLToColor(floatArrayOf(hue, saturation, (low + high) / 2)))
}

private fun lightScheme(p: M1Palette): ColorScheme = ColorScheme(
  primary = p.p500, onPrimary = Color.White, primaryContainer = p.p500, onPrimaryContainer = Color.White,
  secondary = p.accent, onSecondary = Color.White, secondaryContainer = p.accent, onSecondaryContainer = Color.White,
  tertiary = p.p700, onTertiary = Color.White, tertiaryContainer = Color(0xFFE0E0E0), onTertiaryContainer = Color(0xFF212121),
  error = Color(0xFFD32F2F), onError = Color.White, errorContainer = Color(0xFFD32F2F), onErrorContainer = Color.White,
  background = Color(0xFFFAFAFA), onBackground = Color(0xFF212121),
  surface = Color.White, onSurface = Color(0xFF212121),
  surfaceVariant = Color(0xFFEEEEEE), onSurfaceVariant = Color(0xFF757575),
  inverseSurface = Color(0xFF323232), inverseOnSurface = Color.White, inversePrimary = p.accent,
  outline = Color(0xFFBDBDBD), outlineVariant = Color(0xFFE0E0E0),
  scrim = Color.Black,
  surfaceDim = Color(0xFFE0E0E0), surfaceBright = Color.White,
  surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White, surfaceContainer = Color.White,
  surfaceContainerHigh = Color.White, surfaceContainerHighest = Color(0xFFEEEEEE),
)

private fun darkScheme(p: M1Palette): ColorScheme {
  val text = lerp(p.p500, Color.White, 0.35f)
  return ColorScheme(
    primary = text, onPrimary = Color.White, primaryContainer = p.p500, onPrimaryContainer = Color.White,
    secondary = p.accent, onSecondary = Color.White, secondaryContainer = p.accent, onSecondaryContainer = Color.White,
    tertiary = p.p700, onTertiary = Color.White, tertiaryContainer = Color(0xFF616161), onTertiaryContainer = Color.White,
    error = Color(0xFFEF5350), onError = Color.White, errorContainer = Color(0xFFD32F2F), onErrorContainer = Color.White,
    background = Color(0xFF303030), onBackground = Color.White,
    surface = Color(0xFF424242), onSurface = Color.White,
    surfaceVariant = Color(0xFF616161), onSurfaceVariant = Color(0xFFB3B3B3),
      inverseSurface = Color(0xFFFAFAFA), inverseOnSurface = Color(0xFF212121), inversePrimary = p.p500,
    outline = Color(0xFF757575), outlineVariant = Color(0xFF616161),
    scrim = Color.Black,
    surfaceDim = Color(0xFF616161), surfaceBright = Color(0xFF424242),
    surfaceContainerLowest = Color(0xFF424242), surfaceContainerLow = Color(0xFF424242), surfaceContainer = Color(0xFF424242),
    surfaceContainerHigh = Color(0xFF424242), surfaceContainerHighest = Color(0xFF616161),
  )
}
