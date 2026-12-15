@file:OptIn(
  ExperimentalMaterial3Api::class,
  ExperimentalMaterial3ExpressiveApi::class,
  ExperimentalFoundationApi::class,
)

package np.com.sunilpr.nil.ui.home

import np.com.sunilpr.nil.ui.m1.LinearProgressIndicator

import np.com.sunilpr.nil.ui.m1.LoadingIndicator

import np.com.sunilpr.nil.ui.m1.MenuDefaults

import np.com.sunilpr.nil.ui.m1.DropdownMenuItem

import np.com.sunilpr.nil.ui.m1.DropdownMenuGroup

import np.com.sunilpr.nil.ui.m1.DropdownMenuPopup

import np.com.sunilpr.nil.ui.m1.AlertDialog

import np.com.sunilpr.nil.ui.m1.FloatingActionButton

import np.com.sunilpr.nil.ui.m1.FilledTonalButton

import np.com.sunilpr.nil.ui.m1.Button

import np.com.sunilpr.nil.ui.m1.Text

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import np.com.sunilpr.nil.ui.m1.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import np.com.sunilpr.nil.NilApp
import np.com.sunilpr.nil.R
import np.com.sunilpr.nil.data.Provider
import np.com.sunilpr.nil.data.SourceType
import np.com.sunilpr.nil.data.hideHomeAddProvider
import np.com.sunilpr.nil.data.hiddenProviders
import np.com.sunilpr.nil.data.setProviderHidden
import androidx.compose.runtime.saveable.rememberSaveable
import np.com.sunilpr.nil.data.homeGrid
import np.com.sunilpr.nil.data.mergeDuplicates
import np.com.sunilpr.nil.data.setHomeGrid
import np.com.sunilpr.nil.ui.LocalListOptions
import np.com.sunilpr.nil.data.Backup
import np.com.sunilpr.nil.data.RestoreState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import np.com.sunilpr.nil.ui.ScrollingText
import np.com.sunilpr.nil.ui.channels.ChannelItem
import np.com.sunilpr.nil.ui.channels.ChannelStrip
import np.com.sunilpr.nil.ui.channels.SectionTitle
import np.com.sunilpr.nil.ui.provider.ProviderLogo
import np.com.sunilpr.nil.ui.rememberBackupFileImporter
import np.com.sunilpr.nil.ui.search.SearchViewModel

@Composable
fun HomeScreen(
  onAdd: () -> Unit,
  onOpen: (Long) -> Unit,
  onEdit: (Long) -> Unit,
  onPlay: (Long) -> Unit,
  bottomBar: @Composable () -> Unit,
) {
  val context = LocalContext.current.applicationContext
  val repository = remember { (context as NilApp).repository }
  val providers by remember { repository.observeProviders() }.collectAsStateWithLifecycle(null)

  val merge by remember { context.mergeDuplicates() }.collectAsStateWithLifecycle(true)
  val counts by remember(merge) { repository.observeCounts(merge) }.collectAsStateWithLifecycle(emptyList())
  val countOf = remember(counts) { counts.associate { it.providerId to it.total } }
  val grid by remember { context.homeGrid() }.collectAsStateWithLifecycle(null)
  val hideAdd by remember { context.hideHomeAddProvider() }.collectAsStateWithLifecycle(false)
  val showUrl = LocalListOptions.current.showUrl
  val search = viewModel { SearchViewModel(context as Application) }
  val continueWatching by search.continueWatching.collectAsStateWithLifecycle()
  val restore by Backup.state.collectAsStateWithLifecycle()
  val hidden by remember { context.hiddenProviders() }.collectAsStateWithLifecycle(emptySet())
  var showHidden by rememberSaveable { mutableStateOf(false) }
  val providerMap = remember(providers) { providers.orEmpty().associateBy { it.id } }
  val gridState = rememberLazyGridState()
  val scope = rememberCoroutineScope()
  var deleting by remember { mutableStateOf<Provider?>(null) }
  val importBackup = rememberBackupFileImporter()
  val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  val restoring = restore is RestoreState.Running
  val anyHidden = providers.orEmpty().any { it.id in hidden }
  LaunchedEffect(anyHidden) { if (!anyHidden) showHidden = false }

  val snack = np.com.sunilpr.nil.ui.m1.LocalSnackbarHostState.current
  val finished = restore as? RestoreState.Finished
  LaunchedEffect(finished) {
    val done = finished ?: return@LaunchedEffect
    Backup.clear()
    scope.launch { snack?.showSnackbar((if (done.success) "Restore complete: " else "Restore failed: ") + done.message) }
  }

  Scaffold(
    modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
    topBar = {
      np.com.sunilpr.nil.ui.ReachableTopBar(
        title = "Home",
        scroll = scroll,
        large = true,
        actions = {
          if (anyHidden) {
            IconButton(onClick = { showHidden = !showHidden }) {
              Icon(
                painterResource(if (showHidden) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
                if (showHidden) "Hide hidden providers" else "Show hidden providers",
              )
            }
          }
          grid?.let { isGrid ->
            IconButton(onClick = { scope.launch { context.setHomeGrid(!isGrid) } }) {
              Icon(
                painterResource(if (isGrid) R.drawable.ic_list else R.drawable.ic_grid),
                if (isGrid) "Show as list" else "Show as grid",
              )
            }
          }
        },
      )
    },
    floatingActionButton = {
      if (!hideAdd && !providers.isNullOrEmpty()) FloatingActionButton(onClick = onAdd) {
        Icon(painterResource(R.drawable.ic_add), "Add")
      }
    },
    bottomBar = bottomBar,
  ) { padding ->
    val all = providers
    val list = all?.filter { showHidden || it.id !in hidden }
    val isGrid = grid

    val area = Modifier.fillMaxSize().padding(padding)
    Column(area) {
      RestoreBanner(restore)
      Box(Modifier.fillMaxWidth().weight(1f)) {
        when {
          list == null || isGrid == null -> Box(Modifier.fillMaxSize(), Alignment.Center) { LoadingIndicator() }
          all.orEmpty().isEmpty() -> if (!restoring) EmptyHome(onAdd, importBackup)
          list.isEmpty() -> Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text("All providers are hidden", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { showHidden = true }) { Text("Show hidden") }
          }
          else -> LazyVerticalGrid(
            columns = GridCells.Fixed(if (isGrid) 2 else 1),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(if (isGrid) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (isGrid) 8.dp else 12.dp),
          ) {
            val recent = if (showHidden) continueWatching else continueWatching.filter { it.providerId !in hidden }
            if (recent.isNotEmpty()) {
              item(key = "continue-title", span = { GridItemSpan(maxLineSpan) }) { SectionTitle("Continue watching") }
              item(key = "continue-row", span = { GridItemSpan(maxLineSpan) }) {
                ChannelStrip(
                  recent.take(5),
                  providerMap,
                  { onPlay(it.id) },
                  contentPadding = PaddingValues(0.dp),
                )
              }
              item(key = "providers-title", span = { GridItemSpan(maxLineSpan) }) { SectionTitle("Providers") }
            }
            items(list, key = { "p${it.id}" }) { provider ->
              val count = countOf[provider.id]?.let { if (it == 1) "1 channel" else "$it channels" }
              Box(Modifier.animateItem()) {
                ProviderItem(
                  provider,
                  { onOpen(provider.id) },
                  { scope.launch { repository.setProviderFavourite(provider, !provider.isFavourite) } },
                  { onEdit(provider.id) },
                  { deleting = provider },
                  false,
                  provider.id in hidden,
                  { scope.launch { context.setProviderHidden(provider.id, provider.id !in hidden) } },
                ) {
                  if (isGrid) {
                    Column(Modifier.fillMaxWidth()) {
                      Box(Modifier.fillMaxWidth().aspectRatio(1.5f)) {
                        ProviderLogo(provider.logoType, provider.logoValue, Modifier.fillMaxSize(), size = null, seed = provider.id, shape = androidx.compose.ui.graphics.RectangleShape)
                        if (provider.isFavourite) {
                          Icon(
                            painterResource(R.drawable.ic_star),
                            "Favourite",
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(20.dp),
                            tint = MaterialTheme.colorScheme.secondary,
                          )
                        }
                      }
                      Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                        ScrollingText(provider.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.fillMaxWidth())
                        if (count != null) CountLine(count, TextAlign.Start)
                        if (showUrl && provider.sourceType == SourceType.URL) ProviderUrl(provider.source, TextAlign.Start)
                      }
                    }
                  } else {
                    Row(
                      Modifier.fillMaxWidth().padding(start = 16.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                      ProviderLogo(provider.logoType, provider.logoValue, size = 48.dp, seed = provider.id)
                      Column(Modifier.weight(1f)) {
                        ScrollingText(provider.name, style = MaterialTheme.typography.titleMedium)
                        if (count != null) CountLine(count, TextAlign.Start)
                        if (showUrl && provider.sourceType == SourceType.URL) ProviderUrl(provider.source, TextAlign.Start)
                      }
                      IconButton(
                        onClick = { scope.launch { repository.setProviderFavourite(provider, !provider.isFavourite) } },
                      ) {
                        Icon(
                          painterResource(if (provider.isFavourite) R.drawable.ic_star else R.drawable.ic_star_outline),
                          if (provider.isFavourite) "Remove from favourites" else "Add to favourites",
                          tint = if (provider.isFavourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  deleting?.let { provider ->
    AlertDialog(
      onDismissRequest = { deleting = null },
      title = { Text("Delete provider?") },
      text = { Text("\"${provider.name}\" and its channels and favourites will be removed.") },
      confirmButton = {
        TextButton(
          onClick = {
            deleting = null
            scope.launch {
              repository.deleteProvider(provider)
              context.setProviderHidden(provider.id, false)
              np.com.sunilpr.nil.data.UpdateWorker.cancel(context, provider.id)
              releaseFile(context, provider, providers.orEmpty())
            }
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) { Text("Delete") }
      },
      dismissButton = {
        TextButton(onClick = { deleting = null }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun ProviderItem(
  provider: Provider,
  onClick: () -> Unit,
  onFavourite: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  plain: Boolean,
  hidden: Boolean,
  onHide: () -> Unit,
  content: @Composable () -> Unit,
) {
  var menu by remember(provider.id) { mutableStateOf(false) }
  Box {
    Surface(
      shape = if (plain) RoundedCornerShape(2.dp) else CardShape,
      color = if (plain) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.surfaceContainer,
      shadowElevation = if (plain) 0.dp else 2.dp,
      modifier = Modifier.fillMaxWidth().alpha(if (hidden) 0.5f else 1f),
    ) {
      Box(
        Modifier.combinedClickable(
          onClick = onClick,
          onLongClickLabel = "Favourite, edit or delete",
          onLongClick = { menu = true },
        ),
      ) { content() }
    }
    DropdownMenuPopup(expanded = menu, onDismissRequest = { menu = false }) {
      DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 4)) {
        DropdownMenuItem(
          text = { Text(if (provider.isFavourite) "Remove from favourites" else "Add to favourites") },
          onClick = { menu = false; onFavourite() },
          shape = MenuDefaults.itemShape(0, 1).shape,
          leadingIcon = {
            Icon(painterResource(if (provider.isFavourite) R.drawable.ic_star_outline else R.drawable.ic_star), null)
          },
        )
      }
      Spacer(Modifier.height(MenuDefaults.GroupSpacing))
      DropdownMenuGroup(shapes = MenuDefaults.groupShape(1, 4)) {
        DropdownMenuItem(
          text = { Text("Edit") },
          onClick = { menu = false; onEdit() },
          shape = MenuDefaults.itemShape(0, 1).shape,
          leadingIcon = { Icon(painterResource(R.drawable.ic_edit), null) },
        )
      }
      Spacer(Modifier.height(MenuDefaults.GroupSpacing))
      DropdownMenuGroup(shapes = MenuDefaults.groupShape(2, 4)) {
        DropdownMenuItem(
          text = { Text(if (hidden) "Unhide provider" else "Hide provider") },
          onClick = { menu = false; onHide() },
          shape = MenuDefaults.itemShape(0, 1).shape,
          leadingIcon = { Icon(painterResource(if (hidden) R.drawable.ic_visibility else R.drawable.ic_visibility_off), null) },
        )
      }
      Spacer(Modifier.height(MenuDefaults.GroupSpacing))
      DropdownMenuGroup(shapes = MenuDefaults.groupShape(3, 4)) {
        DropdownMenuItem(
          text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
          onClick = { menu = false; onDelete() },
          shape = MenuDefaults.itemShape(0, 1).shape,
          leadingIcon = { Icon(painterResource(R.drawable.ic_delete), null, tint = MaterialTheme.colorScheme.error) },
        )
      }
    }
  }
}

@Composable
private fun ProviderUrl(url: String, align: TextAlign) {
  ScrollingText(
    url,
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = align,
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun CountLine(text: String, align: TextAlign) {
  Text(
    text,
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = align,
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun EmptyHome(onAdd: () -> Unit, onRestore: () -> Unit) {
  Column(
    Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text("No providers yet", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(
      "Add a playlist link or file, or restore a backup.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(24.dp))
    Button(onClick = onAdd) { Text("Add provider") }
    Spacer(Modifier.height(8.dp))
    TextButton(onClick = onRestore) { Text("Restore from backup") }
  }
}

@Composable
private fun RestoreBanner(state: RestoreState, modifier: Modifier = Modifier) {
  var last by remember { mutableStateOf<RestoreState.Running?>(null) }
  if (state is RestoreState.Running) last = state
  AnimatedVisibility(
    visible = state is RestoreState.Running,
    modifier = modifier,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
  ) {
    val shown = last
    val determinate = shown != null && shown.total > 0
    val target = if (shown != null && determinate) shown.done / shown.total.toFloat() else 0f
    val progress by animateFloatAsState(target, tween(400), label = "restore progress")
    Surface(
      shape = androidx.compose.ui.graphics.RectangleShape,
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        Row(
          Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Text("Restoring providers", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
          Text(
            if (shown != null && determinate) "${shown.done} / ${shown.total}" else "Reading backup",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (determinate) LinearProgressIndicator(progress = { progress }) else LinearProgressIndicator()
      }
    }
  }
}

private val CardShape = RoundedCornerShape(2.dp)

private fun releaseFile(context: Context, removed: Provider, all: List<Provider>) {
  if (removed.sourceType != SourceType.FILE) return
  if (all.any { it.id != removed.id && it.source == removed.source }) return
  if (removed.source.startsWith("file:")) {
    runCatching {
      val file = java.io.File(requireNotNull(Uri.parse(removed.source).path))
      if (file.startsWith(context.filesDir)) file.delete()
    }
    return
  }
  runCatching {
    context.contentResolver.releasePersistableUriPermission(
      Uri.parse(removed.source), Intent.FLAG_GRANT_READ_URI_PERMISSION,
    )
  }
}
