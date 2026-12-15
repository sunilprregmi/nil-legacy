@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package np.com.sunilpr.nil.ui.provider

import np.com.sunilpr.nil.ui.m1.FilledIconToggleButton

import np.com.sunilpr.nil.ui.m1.OutlinedTextField

import np.com.sunilpr.nil.ui.m1.LoadingIndicator

import np.com.sunilpr.nil.ui.m1.FilterChip

import np.com.sunilpr.nil.ui.m1.SegmentedButtonDefaults

import np.com.sunilpr.nil.ui.m1.SegmentedButton

import np.com.sunilpr.nil.ui.m1.SingleChoiceSegmentedButtonRow

import np.com.sunilpr.nil.ui.m1.TextButton

import np.com.sunilpr.nil.ui.m1.FilledTonalButton

import np.com.sunilpr.nil.ui.m1.Button

import np.com.sunilpr.nil.ui.m1.Text

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import np.com.sunilpr.nil.ui.m1.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.sunilpr.nil.R
import np.com.sunilpr.nil.data.LogoType
import np.com.sunilpr.nil.data.Provider
import np.com.sunilpr.nil.data.ProxyType
import np.com.sunilpr.nil.data.SourceType
import np.com.sunilpr.nil.data.UpdateWorker
import np.com.sunilpr.nil.data.UserAgentMode
import np.com.sunilpr.nil.ui.theme.M1
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color

private val UPDATE_PRESETS = listOf(
  0 to "Off", 30 to "30 min", 60 to "1 hr", 180 to "3 hr", 360 to "6 hr", 720 to "12 hr", 1440 to "24 hr",
)

@Composable
fun AddProviderScreen(providerId: Long, onBack: () -> Unit, prefill: np.com.sunilpr.nil.EditProvider = np.com.sunilpr.nil.EditProvider()) {
  val application = LocalContext.current.applicationContext as Application
  val viewModel = viewModel { ProviderViewModel(application) }
  val state by viewModel.state.collectAsStateWithLifecycle()
  val saving = state == SaveState.Loading
  var logoType by rememberSaveable { mutableStateOf(if (prefill.logo.isNotEmpty()) LogoType.URL else LogoType.DEFAULT) }
  var builtIn by rememberSaveable { mutableStateOf("tv") }
  var logoUrl by rememberSaveable { mutableStateOf(prefill.logo) }
  var originalSource by rememberSaveable { mutableStateOf("") }
  var loaded by rememberSaveable { mutableStateOf(providerId == 0L) }
  var name by rememberSaveable { mutableStateOf(prefill.name) }
  var type by rememberSaveable { mutableStateOf(if (prefill.file.isNotEmpty()) SourceType.FILE else SourceType.URL) }
  var url by rememberSaveable { mutableStateOf(prefill.url) }
  var fileUri by rememberSaveable { mutableStateOf(prefill.file) }
  var fileName by rememberSaveable { mutableStateOf(prefill.fileName) }
  var submitted by rememberSaveable { mutableStateOf(false) }
  var updateMinutes by rememberSaveable { mutableIntStateOf(0) }
  var customUpdate by rememberSaveable { mutableStateOf(false) }
  var customText by rememberSaveable { mutableStateOf("") }
  var agentMode by rememberSaveable { mutableStateOf(UserAgentMode.SOURCE) }
  var agentText by rememberSaveable { mutableStateOf("") }
  var more by rememberSaveable { mutableStateOf(false) }
  var proxyType by rememberSaveable { mutableStateOf(ProxyType.NONE) }
  var proxyHost by rememberSaveable { mutableStateOf("") }
  var proxyPort by rememberSaveable { mutableStateOf("") }
  var proxyUser by rememberSaveable { mutableStateOf("") }
  var proxyPass by rememberSaveable { mutableStateOf("") }

  val context = LocalContext.current

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      fileUri = uri.toString()
      fileName = displayName(context, uri)
    }
  }

  LaunchedEffect(providerId) {
    if (!loaded) {
      viewModel.load(providerId)?.let {
        name = it.name
        type = it.sourceType
        originalSource = it.source
        if (it.sourceType == SourceType.URL) {
          url = it.source
        } else {
          fileUri = it.source
          fileName = displayName(context, Uri.parse(it.source))
        }
        updateMinutes = it.updateMinutes
        agentMode = it.userAgentMode
        agentText = it.userAgent.orEmpty()
        proxyType = it.proxyType
        proxyHost = it.proxyHost.orEmpty()
        proxyPort = if (it.proxyPort > 0) it.proxyPort.toString() else ""
        proxyUser = it.proxyUser.orEmpty()
        proxyPass = it.proxyPass.orEmpty()
        if (it.updateMinutes > 0 && it.updateMinutes !in UPDATE_PRESETS.map { p -> p.first }) {
          customUpdate = true
          customText = it.updateMinutes.toString()
        }
        logoType = it.logoType
        if (it.logoType == LogoType.BUILTIN) builtIn = it.logoValue ?: "tv"
        if (it.logoType == LogoType.URL) logoUrl = it.logoValue.orEmpty()
      }
      loaded = true
    }
  }
  LaunchedEffect(state) { if (state == SaveState.Done) onBack() }

  val source = if (type == SourceType.URL) url.trim() else fileUri
  val checked = validateProvider(name, type, url, fileUri, fileName, proxyType, proxyHost, proxyPort)

  val errors = if (source.isNotEmpty() && source == originalSource) checked.copy(source = null) else checked
  LaunchedEffect(submitted) { if (submitted && errors.proxy != null) more = true }

  val save: () -> Unit = {
    submitted = true
    if (errors.isValid) {
      val value = when (logoType) {
        LogoType.DEFAULT -> null
        LogoType.BUILTIN -> builtIn
        LogoType.URL -> logoUrl.trim().ifEmpty { null }
      }
      viewModel.save(
        Provider(
          id = providerId,
          name = name.trim(),
          sourceType = type,
          source = source,
          logoType = if (value == null) LogoType.DEFAULT else logoType,
          logoValue = value,
          updateMinutes = updateMinutes,
          userAgentMode = if (agentMode == UserAgentMode.CUSTOM && agentText.isBlank()) UserAgentMode.SOURCE else agentMode,
          userAgent = agentText.trim().ifEmpty { null }.takeIf { agentMode == UserAgentMode.CUSTOM },
          proxyType = proxyType,
          proxyHost = proxyHost.trim().ifEmpty { null }.takeIf { proxyType != ProxyType.NONE },
          proxyPort = if (proxyType == ProxyType.NONE) 0 else proxyPort.toIntOrNull() ?: 0,
          proxyUser = proxyUser.trim().ifEmpty { null }.takeIf { proxyType != ProxyType.NONE },
          proxyPass = proxyPass.ifEmpty { null }.takeIf { proxyType != ProxyType.NONE && proxyUser.isNotBlank() },
        )
      )
    }
  }

  Scaffold(
    topBar = {
      M1Toolbar(
        title = { Text(if (providerId == 0L) "Add provider" else "Edit provider") },
        navigationIcon = {
          IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_close), "Close") }
        },
        actions = {
          TextButton(
            onClick = save,
            enabled = loaded && !saving,
            colors = ButtonDefaults.textButtonColors(
              contentColor = M1.colors.onToolbar,
              disabledContentColor = M1.colors.onToolbar.copy(alpha = 0.5f),
            ),
          ) { Text(if (saving) "Importing" else "Save") }
          Spacer(Modifier.width(4.dp))
        },
      )
    },
  ) { padding ->
    Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
      if (saving) LinearProgressIndicator()
      Column(
        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        (state as? SaveState.Error)?.let {
          M1Section(null) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(painterResource(R.drawable.ic_info), null, tint = MaterialTheme.colorScheme.error)
              Text(it.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
          }
        }

        M1Section("Source") {
          val nameError = errors.name.takeIf { submitted }
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          )
          Row(Modifier.fillMaxWidth()) {
            listOf(SourceType.URL to "Link", SourceType.FILE to "File").forEach { (value, label) ->
              M1Tab(selected = type == value, onClick = { type = value }, modifier = Modifier.weight(1f)) { Text(label) }
            }
          }
          M1Divider()
          val sourceError = errors.source.takeIf { submitted }
          if (type == SourceType.URL) {
            OutlinedTextField(
              value = url,
              onValueChange = { url = it },
              label = { Text("Playlist link") },
              singleLine = true,
              trailingIcon = {
                IconButton(onClick = {
                  val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
                  val text = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
                  if (!text.isNullOrBlank()) url = text.trim()
                }) { Icon(painterResource(R.drawable.ic_paste), "Paste") }
              },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
              isError = sourceError != null,
              supportingText = sourceError?.let { { Text(it) } },
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
          } else {
            M1ListItem(
              title = fileName.ifEmpty { "Choose file" },
              summary = sourceError ?: "Playlist file on this device",
              icon = R.drawable.ic_doc,
              onClick = { np.com.sunilpr.nil.data.ParentalLock.keepThroughNextStop(); picker.launch(arrayOf("*/*")) },
            )
          }
        }

        M1Section("Logo") {
          LogoPicker(
            type = logoType,
            builtIn = builtIn,
            url = logoUrl,
            onType = { logoType = it },
            onBuiltIn = { builtIn = it },
            onUrl = { logoUrl = it },
            seed = providerId,
          )
        }

        M1Section("Advanced") {
          M1ListItem(
            title = "Update, user agent and proxy",
            onClick = { more = !more },
          ) { DropdownArrow(Modifier.rotate(if (more) 180f else 0f)) }
          if (more) {
            M1Divider()
            UpdateItem(updateMinutes, customUpdate, customText) { minutes, custom, text ->
              updateMinutes = minutes
              customUpdate = custom
              customText = text
            }
            M1Divider()
            UserAgentItem(agentMode, agentText, { agentMode = it }, { agentText = it })
            M1Divider()
            ChoiceItem(
              title = "Proxy",
              options = ProxyType.entries,
              selected = proxyType,
              label = { it.label },
            ) { proxyType = it }
            if (proxyType != ProxyType.NONE) {
              val proxyError = errors.proxy.takeIf { submitted }
              Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                OutlinedTextField(
                  value = proxyHost,
                  onValueChange = { proxyHost = it.trim() },
                  label = { Text("Address") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                  isError = proxyError != null,
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = proxyPort,
                  onValueChange = { proxyPort = it.filter(Char::isDigit).take(5) },
                  label = { Text("Port") },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  isError = proxyError != null,
                  supportingText = proxyError?.let { { Text(it) } },
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = proxyUser,
                  onValueChange = { proxyUser = it.replace("\n", "") },
                  label = { Text("Username") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                  value = proxyPass,
                  onValueChange = { proxyPass = it.replace("\n", "") },
                  label = { Text("Password") },
                  singleLine = true,
                  visualTransformation = PasswordVisualTransformation(),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun <T> ChoiceItem(
  title: String,
  options: List<T>,
  selected: T,
  label: (T) -> String,
  onSelect: (T) -> Unit,
) {
  var open by rememberSaveable { mutableStateOf(false) }
  M1ListItem(title, summary = label(selected), onClick = { open = true })
  if (open) {
    AlertDialog(
      onDismissRequest = { open = false },
      title = { Text(title) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          options.forEach { option ->
            M1RadioItem(label(option), option == selected) { onSelect(option); open = false }
          }
        }
      },
      confirmButton = { TextButton(onClick = { open = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun UpdateItem(
  minutes: Int,
  custom: Boolean,
  customText: String,
  onChange: (minutes: Int, custom: Boolean, text: String) -> Unit,
) {
  var open by rememberSaveable { mutableStateOf(false) }
  val summary = when {
    custom -> if (minutes > 0) "Every $minutes min" else "Custom"
    else -> UPDATE_PRESETS.firstOrNull { it.first == minutes }?.second ?: "$minutes min"
  }
  M1ListItem("Auto update", summary = summary, onClick = { open = true })
  if (open) {
    AlertDialog(
      onDismissRequest = { open = false },
      title = { Text("Auto update") },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          UPDATE_PRESETS.forEach { (value, label) ->
            M1RadioItem(label, !custom && minutes == value) { onChange(value, false, customText); open = false }
          }
          M1RadioItem("Custom", custom) {
            onChange(customText.toIntOrNull()?.coerceAtLeast(UpdateWorker.MIN_MINUTES) ?: 0, true, customText)
          }
          if (custom) {
            OutlinedTextField(
              value = customText,
              onValueChange = { text ->
                val digits = text.filter { it.isDigit() }.take(6)
                onChange(digits.toIntOrNull()?.coerceAtLeast(UpdateWorker.MIN_MINUTES) ?: 0, true, digits)
              },
              label = { Text("Minutes") },
              supportingText = { Text("Min ${UpdateWorker.MIN_MINUTES}") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
          }
        }
      },
      confirmButton = { TextButton(onClick = { open = false }) { Text(if (custom) "OK" else "Cancel") } },
    )
  }
}

@Composable
private fun UserAgentItem(
  mode: UserAgentMode,
  text: String,
  onMode: (UserAgentMode) -> Unit,
  onText: (String) -> Unit,
) {
  var open by rememberSaveable { mutableStateOf(false) }
  val options = listOf(UserAgentMode.SOURCE to "Auto", UserAgentMode.DEFAULT to "Default", UserAgentMode.CUSTOM to "Custom")
  val summary = if (mode == UserAgentMode.CUSTOM && text.isNotBlank()) text else options.first { it.first == mode }.second
  M1ListItem("User agent", summary = summary, onClick = { open = true })
  if (open) {
    AlertDialog(
      onDismissRequest = { open = false },
      title = { Text("User agent") },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
          options.forEach { (value, label) ->
            M1RadioItem(label, mode == value) {
              onMode(value)
              if (value != UserAgentMode.CUSTOM) open = false
            }
          }
          if (mode == UserAgentMode.CUSTOM) {
            OutlinedTextField(
              value = text,
              onValueChange = { onText(it.replace("\n", " ")) },
              label = { Text("Custom user agent") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
          }
        }
      },
      confirmButton = { TextButton(onClick = { open = false }) { Text(if (mode == UserAgentMode.CUSTOM) "OK" else "Cancel") } },
    )
  }
}

@Composable
private fun LogoPicker(
  type: LogoType,
  builtIn: String,
  url: String,
  onType: (LogoType) -> Unit,
  onBuiltIn: (String) -> Unit,
  onUrl: (String) -> Unit,
  seed: Long = 0L,
) {
  Row(
    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ProviderLogo(
      type,
      when (type) {
        LogoType.DEFAULT -> null
        LogoType.BUILTIN -> builtIn
        LogoType.URL -> url.trim()
      },
      size = 56.dp,
      seed = seed,
    )
    Text(
      when (type) {
        LogoType.DEFAULT -> "Picked for you"
        LogoType.BUILTIN -> "Built-in icon"
        LogoType.URL -> "Image from a link"
      },
      style = MaterialTheme.typography.bodyLarge,
    )
  }
  Row(Modifier.fillMaxWidth()) {
    listOf(LogoType.DEFAULT to "Auto", LogoType.BUILTIN to "Icon", LogoType.URL to "Image").forEach { (value, label) ->
      M1Tab(selected = type == value, onClick = { onType(value) }, modifier = Modifier.weight(1f)) { Text(label) }
    }
  }
  when (type) {
    LogoType.DEFAULT -> Unit
    LogoType.BUILTIN -> {
      M1Divider()
      Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
       builtInLogos.entries.chunked(5).forEach { line ->
        Row(Modifier.fillMaxWidth()) {
        line.forEach { (key, icon) ->
          val on = key == builtIn
          Box(Modifier.weight(1f).height(48.dp), Alignment.Center) {
            Box(
              Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (on) MaterialTheme.colorScheme.secondary else Color.Transparent)
                .selectable(selected = on, role = Role.RadioButton) { onBuiltIn(key) },
              Alignment.Center,
            ) {
              Icon(
                painterResource(icon), key, Modifier.size(24.dp),
                tint = if (on) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        }
       }
      }
    }
    LogoType.URL -> {
      M1Divider()
      OutlinedTextField(
        value = url,
        onValueChange = onUrl,
        label = { Text("Image link") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
      )
    }
  }
}

private fun displayName(context: Context, uri: Uri): String =
  runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
      if (it.moveToFirst()) it.getString(0) else null
    }
  }.getOrNull() ?: uri.lastPathSegment.orEmpty()
