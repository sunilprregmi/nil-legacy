package np.com.sunilpr.nil.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import np.com.sunilpr.nil.R
import np.com.sunilpr.nil.ui.m1.Icon
import np.com.sunilpr.nil.ui.m1.IconButton
import np.com.sunilpr.nil.ui.m1.MaterialTheme
import np.com.sunilpr.nil.ui.m1.Surface
import np.com.sunilpr.nil.ui.m1.Text

@Composable
fun SearchField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  onSearch: () -> Unit = {},
) {
  val scheme = MaterialTheme.colorScheme
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(2.dp),
    color = scheme.surface,
    shadowElevation = 2.dp,
  ) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(painterResource(R.drawable.ic_search), null, Modifier.padding(horizontal = 12.dp), tint = scheme.onSurfaceVariant)
      Box(Modifier.weight(1f)) {
        if (value.isEmpty()) Text(placeholder, color = scheme.onSurface.copy(alpha = 0.38f), maxLines = 1)
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
          cursorBrush = SolidColor(scheme.secondary),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        )
      }
      if (value.isNotEmpty()) {
        IconButton(onClick = { onValueChange("") }) { Icon(painterResource(R.drawable.ic_close), "Clear search") }
      } else {
        Box(Modifier.padding(end = 12.dp))
      }
    }
  }
}
