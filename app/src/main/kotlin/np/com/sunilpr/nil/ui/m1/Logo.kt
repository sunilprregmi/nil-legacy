package np.com.sunilpr.nil.ui.m1

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp

/**
 * The Nil Player mark on a white disc. The triangle follows the chosen colour scheme and the two
 * signal curves follow its accent, so teal gives a teal triangle with orange curves.
 */
@Composable
fun NilLogo(size: Dp, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  val body = scheme.primaryContainer
  val accent = scheme.secondary
  val soft = lerp(accent, Color.White, 0.45f)
  Canvas(modifier.size(size)) {
    val k = this.size.minDimension / 1024f
    fun p(x: Float, y: Float) = Offset((512f + (x - 544f) * 0.9f) * k, (512f + (y - 512f) * 0.9f) * k)
    drawCircle(Color.White)
    fun poly(color: Color, pts: List<Offset>) {
      val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
      drawPath(path, color)
    }
    poly(body, listOf(p(310f, 210f), p(830f, 512f), p(310f, 814f)))
    poly(Color.White, listOf(p(469f, 432f), p(610f, 512f), p(469f, 594f)))
    drawCircle(Color.White, 27f * 0.9f * k, p(400f, 512f))
    fun arc(cx: Float, r: Float, half: Float, color: Color) {
      val c = p(cx, 512f)
      val rr = r * 0.9f * k
      drawArc(
        color, 180f - half, half * 2f, false,
        topLeft = Offset(c.x - rr, c.y - rr), size = Size(rr * 2, rr * 2),
        style = Stroke(28f * 0.9f * k),
      )
    }
    arc(442f, 184f, 40f, accent)
    arc(429f, 116f, 45f, soft)
  }
}
