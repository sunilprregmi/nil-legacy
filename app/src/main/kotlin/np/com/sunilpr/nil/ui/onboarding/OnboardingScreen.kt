@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package np.com.sunilpr.nil.ui.onboarding

import np.com.sunilpr.nil.ui.m1.Checkbox

import np.com.sunilpr.nil.ui.m1.LinearWavyProgressIndicator

import np.com.sunilpr.nil.ui.m1.SegmentedButtonDefaults

import np.com.sunilpr.nil.ui.m1.SegmentedButton

import np.com.sunilpr.nil.ui.m1.SingleChoiceSegmentedButtonRow

import np.com.sunilpr.nil.ui.m1.Switch

import np.com.sunilpr.nil.ui.m1.TextButton

import np.com.sunilpr.nil.ui.m1.FilledTonalButton

import np.com.sunilpr.nil.ui.m1.Button

import np.com.sunilpr.nil.ui.m1.Text

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import np.com.sunilpr.nil.ui.m1.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.launch
import np.com.sunilpr.nil.R
import np.com.sunilpr.nil.data.AccentScheme
import np.com.sunilpr.nil.data.Backup
import np.com.sunilpr.nil.data.RestoreState
import np.com.sunilpr.nil.data.POLICY_VERSION
import np.com.sunilpr.nil.data.ThemeMode
import np.com.sunilpr.nil.data.accentScheme
import np.com.sunilpr.nil.data.amoledBlack
import np.com.sunilpr.nil.data.hideHomeAddProvider
import np.com.sunilpr.nil.data.setAccentScheme
import np.com.sunilpr.nil.data.setHideHomeAddProvider
import np.com.sunilpr.nil.data.setAcceptedPolicyVersion
import np.com.sunilpr.nil.data.setAmoledBlack
import np.com.sunilpr.nil.data.setAskedBattery
import np.com.sunilpr.nil.data.setAskedNotifications
import np.com.sunilpr.nil.data.setThemeMode
import np.com.sunilpr.nil.data.themeMode
import np.com.sunilpr.nil.ui.batteryUnrestricted
import np.com.sunilpr.nil.ui.notificationsAllowed
import np.com.sunilpr.nil.ui.rememberBackupFileImporter
import np.com.sunilpr.nil.ui.requestBatteryUnrestricted
import np.com.sunilpr.nil.ui.settings.AccentPicker
import np.com.sunilpr.nil.ui.settings.GroupedItem
import np.com.sunilpr.nil.ui.settings.InfoPage
import np.com.sunilpr.nil.ui.settings.InfoPageScreen
import np.com.sunilpr.nil.ui.theme.M1
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.luminance

private enum class Step(@param:DrawableRes val icon: Int, val title: String, val subtitle: String?) {
  WELCOME(R.drawable.ic_play, "Welcome to Nil Player", "Plays almost anything"),
  POLICY(R.drawable.ic_lock, "Before you start", "Only add content you have the right to watch."),
  RESTORE(R.drawable.ic_paste, "Bring your providers", "Restore a backup file, or skip."),
  LOOK(R.drawable.ic_brightness, "Pick a look", "Theme and colour"),
  ALLOW(R.drawable.ic_refresh, "Stay up to date", "Optional. Keeps playlists fresh in the background."),
}

@Composable
fun OnboardingScreen() {
  val context = LocalContext.current.applicationContext
  val scope = rememberCoroutineScope()
  val steps = Step.entries
  var index by rememberSaveable { mutableIntStateOf(0) }
  var forward by remember { mutableStateOf(true) }
  var accepted by rememberSaveable { mutableStateOf(false) }
  var info by rememberSaveable { mutableStateOf<InfoPage?>(null) }
  val step = steps[index.coerceIn(0, steps.lastIndex)]
  val snackbar = remember { SnackbarHostState() }

  var restoring by remember { mutableStateOf(false) }
  var restoreMessage by rememberSaveable { mutableStateOf<String?>(null) }
  val importBackup = rememberBackupFileImporter(
    onBusy = { restoring = it },
    onDone = { message ->
      restoreMessage = message
      scope.launch { snackbar.showSnackbar(message) }
    },
  )

  fun go(to: Int) {
    forward = to > index
    index = to
  }
  BackHandler(enabled = index > 0) { if (!restoring) go(index - 1) }

  Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Column(Modifier.fillMaxSize()) {
      SetupHeader(step)
      AnimatedContent(
        targetState = index,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        transitionSpec = {
          val direction = if (forward) 1 else -1
          (slideInHorizontally(tween(225)) { it / 4 * direction } + fadeIn(tween(225))) togetherWith
            (slideOutHorizontally(tween(150)) { -it / 4 * direction } + fadeOut(tween(150)))
        },
        label = "setup step",
      ) { target ->
        when (steps[target.coerceIn(0, steps.lastIndex)]) {
          Step.WELCOME -> WelcomePage()
          Step.POLICY -> PolicyPage(accepted, { accepted = it }, { info = it })
          Step.RESTORE -> RestorePage(restoring, restoreMessage, importBackup)
          Step.LOOK -> LookPage()
          Step.ALLOW -> AllowPage()
        }
      }
      SetupBar(
        index = index,
        count = steps.size,
        back = if (index > 0) ({ go(index - 1) }) else null,
        backEnabled = !restoring,
        nextLabel = when (step) {
          Step.WELCOME -> "Get started"
          Step.POLICY -> "Agree"
          Step.RESTORE -> if (restoreMessage == null) "Skip" else "Next"
          Step.LOOK -> "Next"
          Step.ALLOW -> "Done"
        },
        nextEnabled = (step != Step.POLICY || accepted) && !restoring,
        onNext = {
          if (index < steps.lastIndex) {
            go(index + 1)
          } else {
            scope.launch {
              context.setAskedNotifications()
              context.setAskedBattery()
              context.setAcceptedPolicyVersion(POLICY_VERSION)
            }
          }
        },
      )
    }
    SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 56.dp).windowInsetsPadding(WindowInsets.navigationBars))
  }
  info?.let {
    androidx.compose.ui.window.Dialog(
      onDismissRequest = { info = null },
      properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
      Surface(Modifier.fillMaxSize()) { InfoPageScreen(it, onBack = { info = null }) }
    }
  }
}

/** Extended Material 1 toolbar: primary colour, icon at the top, title on the 16dp keyline at the bottom. */
@Composable
private fun SetupHeader(step: Step) {
  val colors = M1.colors
  val welcome = step == Step.WELCOME
  Column(Modifier.fillMaxWidth().shadow(4.dp).background(colors.toolbar)) {
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(colors.statusBar))
    AnimatedContent(
      targetState = step,
      transitionSpec = { fadeIn(tween(225)) togetherWith fadeOut(tween(150)) },
      label = "setup header",
    ) { target ->
      Column(
        Modifier.fillMaxWidth().height(if (target == Step.WELCOME) 232.dp else 128.dp).padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = if (target == Step.WELCOME) Arrangement.SpaceBetween else Arrangement.Bottom,
      ) {
        if (target == Step.WELCOME) NilLogo(72.dp)
        Column {
          Text(target.title, style = MaterialTheme.typography.headlineMedium, color = colors.onToolbar)
          if (target.subtitle != null && target != Step.WELCOME) {
            Text(target.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onToolbar.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun SetupBar(
  index: Int,
  count: Int,
  back: (() -> Unit)?,
  backEnabled: Boolean,
  nextLabel: String,
  nextEnabled: Boolean,
  onNext: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  Column(Modifier.fillMaxWidth().background(scheme.surface).shadow(8.dp).background(scheme.surface).windowInsetsPadding(WindowInsets.navigationBars)) {
    Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
      Box(Modifier.weight(1f), Alignment.CenterStart) {
        if (back != null) TextButton(onClick = back, enabled = backEnabled) { Text("Back") }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { i ->
          Box(
            Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (i == index) scheme.primary else scheme.onSurface.copy(alpha = 0.26f)),
          )
        }
      }
      Box(Modifier.weight(1f), Alignment.CenterEnd) {
        TextButton(onClick = onNext, enabled = nextEnabled) { Text(nextLabel) }
      }
    }
  }
}

@Composable
private fun SetupPage(content: @Composable ColumnScope.() -> Unit) {
  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 16.dp),
    content = content,
  )
}

@Composable
private fun WelcomePage() {
  SetupPage {
    Spacer(Modifier.height(8.dp))
    M1Section(null) {
      M1ListItem("Plays almost anything")
      M1Divider()
      M1ListItem("Free, no ads, no accounts")
    }
  }
}

@Composable
private fun PolicyPage(accepted: Boolean, onAccepted: (Boolean) -> Unit, onOpen: (InfoPage) -> Unit) {
  SetupPage {
    val pages = listOf(
      "Usage policy" to InfoPage.DISCLAIMER,
      "Privacy policy" to InfoPage.PRIVACY,
      "Licence and libraries" to InfoPage.LIBRARIES,
    )
    M1Subheader("Read")
    M1Section(null) {
      pages.forEachIndexed { i, (title, page) ->
        if (i > 0) M1Divider()
        M1ListItem(title, onClick = { onOpen(page) })
      }
    }
    Spacer(Modifier.height(16.dp))
    M1Section(null) {
      Row(
        Modifier
          .fillMaxWidth()
          .toggleable(value = accepted, role = Role.Checkbox, onValueChange = onAccepted)
          .heightIn(min = 56.dp)
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Checkbox(checked = accepted, onCheckedChange = null)
        Text("I agree to the policies", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun RestorePage(restoring: Boolean, message: String?, onFile: () -> Unit) {
  val context = LocalContext.current.applicationContext
  val scope = rememberCoroutineScope()
  val hideAdd by remember { context.hideHomeAddProvider() }.collectAsStateWithLifecycle(false)
  SetupPage {
    if (restoring) {
      val state by Backup.state.collectAsStateWithLifecycle()
      val running = state as? RestoreState.Running
      val determinate = running != null && running.total > 0
      val target = if (running != null && determinate) running.done / running.total.toFloat() else 0f
      val progress by animateFloatAsState(target, tween(400), label = "restore progress")
      M1Section(null) {
        Row(
          Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            if (running != null && determinate) "Restoring providers" else "Reading backup",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
          )
          if (running != null && determinate) {
            Text("${running.done} / ${running.total}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
        if (determinate) LinearProgressIndicator(progress = { progress }) else LinearProgressIndicator()
      }
    } else {
      M1Section(null) {
        M1ListItem("Restore from backup", summary = "Choose a file", onClick = onFile)
        if (message != null) {
          M1Divider()
          M1ListItem(message)
        }
      }
      if (message != null) {
        Spacer(Modifier.height(16.dp))
        M1Section(null) {
          M1SwitchItem(
            "Hide add button", hideAdd,
            { scope.launch { context.setHideHomeAddProvider(it) } },
            summary = "Use launcher shortcut instead",
          )
        }
      }
    }
  }
}

@Composable
private fun LookPage() {
  val context = LocalContext.current.applicationContext
  val scope = rememberCoroutineScope()
  val theme by remember { context.themeMode() }.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
  val accent by remember { context.accentScheme() }.collectAsStateWithLifecycle(AccentScheme.BLUE)
  val amoled by remember { context.amoledBlack() }.collectAsStateWithLifecycle(false)
  SetupPage {
    M1Section("Theme") {
      ThemeMode.entries.forEach { mode ->
        M1RadioItem(mode.label, mode == theme) { scope.launch { context.setThemeMode(mode) } }
      }
    }
    Spacer(Modifier.height(8.dp))
    M1Section("Colour") { OobeAccents(accent) { scope.launch { context.setAccentScheme(it) } } }
    Spacer(Modifier.height(16.dp))
    M1Section(null) {
      M1SwitchItem("Pure black", amoled, { scope.launch { context.setAmoledBlack(it) } }, summary = "For dark theme")
    }
  }
}

@Composable
private fun AllowPage() {
  val context = LocalContext.current
  var recheck by remember { mutableIntStateOf(0) }
  val lifecycle = LocalLifecycleOwner.current.lifecycle
  DisposableEffect(lifecycle) {
    val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) recheck++ }
    lifecycle.addObserver(observer)
    onDispose { lifecycle.removeObserver(observer) }
  }
  val notifications = remember(recheck) { Build.VERSION.SDK_INT < 33 || notificationsAllowed(context) }
  val unrestricted = remember(recheck) { batteryUnrestricted(context) }
  val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { recheck++ }

  SetupPage {
    M1Section(null) {
      M1ListItem("Notifications", summary = "Playback controls and update alerts") {
        AllowAction(notifications) { askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) }
      }
      M1Divider()
      M1ListItem("No battery limits", summary = "Lets updates run while asleep") {
        AllowAction(unrestricted) { requestBatteryUnrestricted(context) }
      }
    }
  }
}

@Composable
private fun AllowAction(granted: Boolean, onAllow: () -> Unit) {
  if (granted) {
    Text("Allowed", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  } else {
    TextButton(onClick = onAllow) { Text("Allow") }
  }
}

@Composable
private fun OobeAccents(selected: AccentScheme, onSelect: (AccentScheme) -> Unit) {
  val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)) {
    AccentScheme.entries.chunked(4).forEach { line ->
      Row(Modifier.fillMaxWidth()) {
        line.forEach { option ->
          val on = option == selected
          val swatch = remember(option, dark) { np.com.sunilpr.nil.ui.theme.colorSchemeFor(option, dark).primaryContainer }
          Column(
            Modifier.weight(1f).selectable(selected = on, role = Role.RadioButton) { onSelect(option) }.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              Modifier.size(40.dp).clip(CircleShape).background(swatch)
                .then(if (on) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier),
            )
            Text(option.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
        }
        repeat(4 - line.size) { Spacer(Modifier.weight(1f)) }
      }
    }
  }
}
