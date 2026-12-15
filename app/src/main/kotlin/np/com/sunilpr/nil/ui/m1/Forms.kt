package np.com.sunilpr.nil.ui.m1

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** A Material 1 card section: a subheader above a single white sheet at 2dp. */
@Composable
fun M1Section(title: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  Column(modifier.fillMaxWidth()) {
    if (title != null) M1Subheader(title)
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraSmall, shadowElevation = 2.dp) {
      Column(Modifier.fillMaxWidth(), content = { content() })
    }
  }
}

/** One- or two-line list item. Text starts at the 72dp keyline when an icon is present. */
@Composable
fun M1ListItem(
  title: String,
  modifier: Modifier = Modifier,
  summary: String? = null,
  @DrawableRes icon: Int? = null,
  onClick: (() -> Unit)? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  val tap = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
  Row(
    modifier.fillMaxWidth().then(tap).heightIn(min = if (summary != null) 72.dp else 56.dp).padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Box(Modifier.size(56.dp).padding(end = 32.dp), Alignment.CenterStart) {
        Icon(painterResource(icon), null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    Column(Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.bodyLarge)
      if (summary != null) Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (trailing != null) Box(Modifier.padding(start = 16.dp)) { trailing() }
  }
}

@Composable
fun M1SwitchItem(title: String, checked: Boolean, onChange: (Boolean) -> Unit, summary: String? = null, @DrawableRes icon: Int? = null) {
  M1ListItem(
    title, Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
    summary = summary, icon = icon,
  ) { Switch(checked = checked, onCheckedChange = null) }
}

@Composable
fun M1RadioItem(label: String, selected: Boolean, onClick: () -> Unit) {
  Row(
    Modifier.fillMaxWidth().selectable(selected = selected, role = Role.RadioButton, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    RadioButton(selected = selected, onClick = null)
    Text(label, style = MaterialTheme.typography.bodyLarge)
  }
}
