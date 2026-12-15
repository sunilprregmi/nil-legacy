package np.com.sunilpr.nil.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import np.com.sunilpr.nil.R
import np.com.sunilpr.nil.ui.m1.Icon
import np.com.sunilpr.nil.ui.m1.IconButton
import np.com.sunilpr.nil.ui.m1.M1Toolbar
import np.com.sunilpr.nil.ui.m1.MaterialTheme
import np.com.sunilpr.nil.ui.m1.Text

/** The toolbar that replaces a screen's top bar while searching. Shared by the channel and search pages. */
@Composable
fun ToolbarSearchBar(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  onClose: () -> Unit,
  onSearch: () -> Unit = {},
) {
  val focus = remember { FocusRequester() }
  val manager = LocalFocusManager.current
  LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
  val ink = np.com.sunilpr.nil.ui.theme.M1.colors.onToolbar
  M1Toolbar(
    title = {
      Box(Modifier.fillMaxWidth(), Alignment.CenterStart) {
        if (value.isEmpty()) Text(placeholder, color = ink.copy(alpha = 0.7f), maxLines = 1)
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          modifier = Modifier.fillMaxWidth().focusRequester(focus),
          singleLine = true,
          textStyle = MaterialTheme.typography.titleLarge.copy(color = ink, fontWeight = FontWeight.Normal),
          cursorBrush = SolidColor(ink),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(onSearch = { onSearch(); manager.clearFocus() }),
        )
      }
    },
    navigationIcon = { IconButton(onClick = onClose) { Icon(painterResource(R.drawable.ic_back), "Close search") } },
    actions = {
      if (value.isNotEmpty()) IconButton(onClick = { onValueChange("") }) { Icon(painterResource(R.drawable.ic_close), "Clear search") }
    },
  )
}
