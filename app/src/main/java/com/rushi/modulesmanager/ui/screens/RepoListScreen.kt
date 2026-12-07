package com.rushi.modulesmanager.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rushi.modulesmanager.AppViewModel
import com.rushi.modulesmanager.ModuleUpdate
import com.rushi.modulesmanager.TranslationState
import com.rushi.modulesmanager.data.InstalledPackageVersion
import com.rushi.modulesmanager.data.ModuleSearch
import com.rushi.modulesmanager.data.ModuleVersion
import com.rushi.modulesmanager.data.RepoModule
import com.rushi.modulesmanager.data.SortMode
import com.rushi.modulesmanager.data.TranslationLanguages
import com.rushi.modulesmanager.data.UpdateChannel
import com.rushi.modulesmanager.data.formatDate
import com.rushi.modulesmanager.data.formatRelativeTime
import com.rushi.modulesmanager.data.parseInstant
import com.rushi.modulesmanager.ui.components.CountedFilterChip
import com.rushi.modulesmanager.ui.components.EmptyState
import com.rushi.modulesmanager.ui.components.ErrorBanner
import com.rushi.modulesmanager.ui.components.ForkBadge
import com.rushi.modulesmanager.ui.components.LoadingState
import com.rushi.modulesmanager.ui.components.ModuleAvatar
import com.rushi.modulesmanager.ui.components.PackageLabel
import com.rushi.modulesmanager.ui.components.StarBadge
import com.rushi.modulesmanager.ui.components.VersionPill
import com.rushi.modulesmanager.ui.components.XposedApiPill
import com.rushi.modulesmanager.ui.components.favouriteColor
import com.rushi.modulesmanager.ui.components.starAccentColor
import com.rushi.modulesmanager.ui.components.VerticalScrollbar
import com.rushi.modulesmanager.ui.components.shortVersion
import com.rushi.modulesmanager.ui.theme.amoledCardBorder
import com.rushi.modulesmanager.ui.theme.amoledCardContainerColor
import kotlinx.coroutines.launch
import java.time.Instant

private enum class RepoFilter(val label: String) {
    ALL("All"),
    UPDATES("Updates"),
    INSTALLED("Installed"),
    NOT_INSTALLED("Not installed"),
}

@Composable
fun RepoListScreen(
    viewModel: AppViewModel,
    onOpenModule: (String) -> Unit,
    onOpenDeveloper: (String) -> Unit,
) {
    val modules by viewModel.modules.collectAsStateWithLifecycle()
    val channel by viewModel.channel.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()
    val updatesFirst by viewModel.updatesFirst.collectAsStateWithLifecycle()
    val installedVersions by viewModel.installedVersions.collectAsStateWithLifecycle()
    val updates by viewModel.updates.collectAsStateWithLifecycle()
    val translations by viewModel.translations.collectAsStateWithLifecycle()
    val translateLanguage by viewModel.translateLanguage.collectAsStateWithLifecycle()
    val descriptionLanguages by viewModel.descriptionLanguages.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val dataUpdatedAt by viewModel.dataUpdatedAt.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val sourceAlternatives by viewModel.sourceAlternatives.collectAsStateWithLifecycle()
    val ignoredKeywords by viewModel.ignoredKeywords.collectAsStateWithLifecycle()
    val download by viewModel.downloads.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(RepoFilter.ALL) }
    var showSortMenu by remember { mutableStateOf(false) }

    val installedByPackage = installedVersions
    val updatesByPackage = remember(updates) { updates.associateBy { it.installed.packageName } }
    // Browse list only: a keyword hides the row here without touching installs or updates.
    val keywordTerms = remember(ignoredKeywords) { ignoredKeywords.map(ModuleSearch::terms) }
    val browsable = remember(modules, keywordTerms) {
        if (keywordTerms.isEmpty()) {
            modules
        } else {
            modules.filterNot { module ->
                keywordTerms.any { terms ->
                    ModuleSearch.matches(
                        terms,
                        module.displayName,
                        module.packageName,
                        module.summary,
                    )
                }
            }
        }
    }
    // Chip counts follow the search, so they describe the results the user is looking at.
    val searched = remember(browsable, query) {
        val terms = ModuleSearch.terms(query)
        if (terms.isEmpty()) {
            browsable
        } else {
            browsable.filter { module ->
                ModuleSearch.matches(terms, module.displayName, module.packageName, module.summary)
            }
        }
    }
    val installedInRepo = remember(searched, installedByPackage) {
        searched.count { installedByPackage.containsKey(it.packageName) }
    }
    val updatesInSearch = remember(searched, updatesByPackage) {
        searched.count { updatesByPackage.containsKey(it.packageName) }
    }
    val notInstalledInRepo = searched.size - installedInRepo
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Skip the first run so returning from a module page keeps the scroll position.
    var filtersReady by remember { mutableStateOf(false) }
    LaunchedEffect(query, filter, sortMode, updatesFirst, channel) {
        if (filtersReady) listState.scrollToItem(0) else filtersReady = true
    }

    // A new index file means the restored position belongs to older data, and the
    // update time is worth announcing on launch and after a refresh.
    var lastDataStamp by rememberSaveable { mutableStateOf<Long?>(null) }
    val context = LocalContext.current
    LaunchedEffect(dataUpdatedAt, refreshing) {
        // The cached timestamp is published before the network refresh. Wait for it
        // to settle so a cold start announces only the current index time.
        if (refreshing) return@LaunchedEffect
        val stamp = dataUpdatedAt ?: return@LaunchedEffect
        val previous = lastDataStamp
        if (previous != null && stamp != previous) {
            listState.scrollToItem(0)
        }
        if (previous == null || stamp != previous) {
            Toast.makeText(
                context,
                "List updated ${formatRelativeTime(stamp)}",
                Toast.LENGTH_SHORT,
            ).show()
        }
        lastDataStamp = stamp
    }

    val filtered = remember(
        searched,
        filter,
        installedByPackage,
        updatesByPackage,
        sortMode,
        updatesFirst,
        channel,
        sourceAlternatives,
    ) {
        val matched = when (filter) {
            RepoFilter.ALL -> searched
            RepoFilter.UPDATES -> searched.filter { updatesByPackage.containsKey(it.packageName) }
            RepoFilter.INSTALLED -> searched.filter { installedByPackage.containsKey(it.packageName) }
            RepoFilter.NOT_INSTALLED -> searched.filter { !installedByPackage.containsKey(it.packageName) }
        }
        matched.sortedWith(
            compareBy<RepoModule> {
                if (updatesFirst && updatesByPackage.containsKey(it.packageName)) 0 else 1
            }.then(
                when (sortMode) {
                    SortMode.NAME -> compareBy<RepoModule> { it.displayName.lowercase() }
                    SortMode.ADDED -> compareByDescending<RepoModule> {
                        parseInstant(it.addedAt) ?: Instant.EPOCH
                    }.thenBy { it.displayName.lowercase() }
                    SortMode.STARS -> compareByDescending<RepoModule> { it.stargazerCount }
                        .thenBy { it.displayName.lowercase() }
                    SortMode.SOURCES -> compareByDescending<RepoModule> {
                        sourceAlternatives[it.packageName]?.size ?: 1
                    }.thenBy { it.displayName.lowercase() }
                    SortMode.UPDATED -> compareByDescending<RepoModule> {
                        parseInstant(it.latestTime(channel)) ?: Instant.EPOCH
                    }
                },
            ),
        )
    }


    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search modules") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                CountedFilterChip(
                    selected = filter == RepoFilter.ALL,
                    onClick = { filter = RepoFilter.ALL },
                    label = "All",
                    count = searched.size,
                )
                CountedFilterChip(
                    selected = filter == RepoFilter.UPDATES,
                    onClick = { filter = RepoFilter.UPDATES },
                    label = "Updates",
                    count = updatesInSearch,
                )
                CountedFilterChip(
                    selected = filter == RepoFilter.INSTALLED,
                    onClick = { filter = RepoFilter.INSTALLED },
                    label = "Installed",
                    count = installedInRepo,
                )
                CountedFilterChip(
                    selected = filter == RepoFilter.NOT_INSTALLED,
                    onClick = { filter = RepoFilter.NOT_INSTALLED },
                    label = "Not installed",
                    count = notInstalledInRepo,
                )
            }

            error?.let { message ->
                ErrorBanner(message = message, onRetry = viewModel::refresh)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                PullToRefreshBox(
                    isRefreshing = refreshing,
                    onRefresh = viewModel::refresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    when {
                        loading && modules.isEmpty() -> LoadingState("Loading modules...")
                        filtered.isEmpty() -> Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (modules.isEmpty()) {
                                EmptyState(
                                    icon = Icons.Outlined.ErrorOutline,
                                    title = "Repository unavailable",
                                    body = error ?: "No modules were found in the repository.",
                                    actionLabel = "Retry",
                                    onAction = viewModel::refresh,
                                )
                            } else if (browsable.isEmpty()) {
                                EmptyState(
                                    icon = Icons.Outlined.Extension,
                                    title = "Nothing here",
                                    body = "Every module is hidden by your ignored keywords. Remove one in Settings to see them again.",
                                )
                            } else {
                                EmptyState(
                                    icon = Icons.Outlined.Extension,
                                    title = "Nothing here",
                                    body = when (filter) {
                                        RepoFilter.UPDATES -> "Every installed module is up to date."
                                        RepoFilter.INSTALLED -> "None of your installed modules are in this repository."
                                        RepoFilter.NOT_INSTALLED -> "Every module in this repository is installed."
                                        RepoFilter.ALL -> "No module matches \"$query\"."
                                    },
                                )
                            }
                        }
                        else -> LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val showShelves = query.isBlank() && filter == RepoFilter.ALL
                            if (showShelves) {
                                item(key = "shelf-updated") {
                                    ModuleShelf(
                                        title = "Recently updated",
                                        modules = searched.sortedByDescending {
                                            parseInstant(it.latestTime(channel)) ?: Instant.EPOCH
                                        }.take(8),
                                        channel = channel,
                                        favourites = favourites,
                                        onToggleFavourite = viewModel::toggleFavourite,
                                        onOpen = onOpenModule,
                                    )
                                }
                                item(key = "shelf-starred") {
                                    ModuleShelf(
                                        title = "Most starred",
                                        modules = searched.sortedByDescending { it.stargazerCount }
                                            .take(8),
                                        channel = channel,
                                        favourites = favourites,
                                        onToggleFavourite = viewModel::toggleFavourite,
                                        onOpen = onOpenModule,
                                        showStars = true,
                                    )
                                }
                            }
                            items(filtered, key = { it.packageName }) { module ->
                                ModuleCard(
                                    module = module,
                                    latest = module.latest(channel),
                                    installed = installedByPackage[module.packageName],
                                    update = updatesByPackage[module.packageName],
                                    channel = channel,
                                    translation = translations[module.packageName] ?: remember(
                                        module.packageName,
                                        module.summary,
                                        translateLanguage,
                                    ) {
                                        viewModel.cachedTranslation(module)?.let { TranslationState(text = it) }
                                    },
                                    showTranslate = !TranslationLanguages.matches(
                                        descriptionLanguages[module.packageName],
                                        translateLanguage,
                                    ),
                                    onTranslate = { viewModel.translate(module) },
                                    onShowOriginal = { viewModel.showOriginal(module) },
                                    sourceCount = sourceAlternatives[module.packageName]?.size ?: 1,
                                    favourite = module.packageName in favourites,
                                    onToggleFavourite = {
                                        viewModel.toggleFavourite(module.packageName)
                                    },
                                    onOpenDeveloper = onOpenDeveloper,
                                    onOpenRelease = viewModel::openLink,
                                    onClick = { onOpenModule(module.packageName) },
                                )
                            }
                        }
                    }
                }

                VerticalScrollbar(
                    state = listState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(top = 8.dp, bottom = 80.dp),
                )

                val showScrollToTop by remember {
                    derivedStateOf { listState.firstVisibleItemIndex > 0 }
                }
                val stackAlpha by animateFloatAsState(
                    targetValue = if (download == null) 1f else 0f,
                    label = "fabStack",
                )
                if (stackAlpha > 0.01f) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .alpha(stackAlpha)
                        .navigationBarsPadding()
                        .padding(end = 16.dp, bottom = 98.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedVisibility(
                        visible = showScrollToTop,
                        enter = fadeIn() + scaleIn(initialScale = 0.8f),
                        exit = fadeOut() + scaleOut(targetScale = 0.8f),
                    ) {
                        FloatingActionButton(
                            onClick = { scope.launch { listState.animateScrollToItem(0) } },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(Icons.Outlined.KeyboardArrowUp, contentDescription = "Scroll to top")
                        }
                    }
                    FloatingActionButton(
                        onClick = {
                            scope.launch { listState.scrollToItem(0) }
                            viewModel.refresh()
                        },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                    }
                    Box {
                        FloatingActionButton(
                            onClick = { showSortMenu = true },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = "Sort")
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Sort by name") },
                                leadingIcon = {
                                    if (sortMode == SortMode.NAME) Icon(Icons.Outlined.Check, null) else Spacer(Modifier.size(24.dp))
                                },
                                onClick = {
                                    viewModel.setSortMode(SortMode.NAME)
                                    showSortMenu = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by last update") },
                                leadingIcon = {
                                    if (sortMode == SortMode.UPDATED) Icon(Icons.Outlined.Check, null) else Spacer(Modifier.size(24.dp))
                                },
                                onClick = {
                                    viewModel.setSortMode(SortMode.UPDATED)
                                    showSortMenu = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by recently added") },
                                leadingIcon = {
                                    if (sortMode == SortMode.ADDED) Icon(Icons.Outlined.Check, null) else Spacer(Modifier.size(24.dp))
                                },
                                onClick = {
                                    viewModel.setSortMode(SortMode.ADDED)
                                    showSortMenu = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by stars") },
                                leadingIcon = {
                                    if (sortMode == SortMode.STARS) Icon(Icons.Outlined.Check, null) else Spacer(Modifier.size(24.dp))
                                },
                                onClick = {
                                    viewModel.setSortMode(SortMode.STARS)
                                    showSortMenu = false
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by sources") },
                                leadingIcon = {
                                    if (sortMode == SortMode.SOURCES) Icon(Icons.Outlined.Check, null) else Spacer(Modifier.size(24.dp))
                                },
                                onClick = {
                                    viewModel.setSortMode(SortMode.SOURCES)
                                    showSortMenu = false
                                },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Updates first") },
                                leadingIcon = {
                                    Checkbox(
                                        checked = updatesFirst,
                                        onCheckedChange = null,
                                    )
                                },
                                onClick = { viewModel.setUpdatesFirst(!updatesFirst) },
                            )
                        }
                    }
                }
                }
            }
        }
    }

}

/** A compact horizontal row of modules above the full list. */
@Composable
private fun ModuleShelf(
    title: String,
    modules: List<RepoModule>,
    channel: UpdateChannel,
    favourites: Set<String>,
    onToggleFavourite: (String) -> Unit,
    onOpen: (String) -> Unit,
    showStars: Boolean = false,
) {
    if (modules.isEmpty()) return
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 4.dp),
        ) {
            items(modules, key = { it.packageName }) { module ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = amoledCardContainerColor(),
                    ),
                    border = amoledCardBorder(),
                    modifier = Modifier
                        .width(170.dp)
                        .height(74.dp)
                        .clickable { onOpen(module.packageName) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        ModuleAvatar(module, size = 32.dp)
                        Spacer(Modifier.width(8.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            Text(
                                text = module.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                minLines = 2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (showStars) {
                                    val gold = starAccentColor()
                                    Icon(
                                        imageVector = Icons.Outlined.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = gold,
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = module.stargazerCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gold,
                                    )
                                } else {
                                    val time = parseInstant(module.latestTime(channel))
                                    Text(
                                        text = time?.toEpochMilli()?.let(::formatRelativeTime)
                                            ?: "No release",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        val favourite = module.packageName in favourites
                        IconButton(
                            onClick = { onToggleFavourite(module.packageName) },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = if (favourite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Outlined.FavoriteBorder
                                },
                                contentDescription = if (favourite) {
                                    "Remove from favourites"
                                } else {
                                    "Add to favourites"
                                },
                                tint = if (favourite) {
                                    favouriteColor()
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The description line, swapped for its translation while one is showing. */
@Composable
private fun DescriptionBlock(
    summary: String,
    translation: TranslationState?,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val translated = translation?.text
    var canExpand by remember(summary, translated) { mutableStateOf(false) }
    Spacer(Modifier.height(6.dp))
    Text(
        text = translated ?: summary,
        style = MaterialTheme.typography.bodySmall,
        color = if (translated != null) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = if (expanded) Int.MAX_VALUE else 2,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { layout ->
            if (!expanded) canExpand = layout.hasVisualOverflow
        },
    )
    if (canExpand || expanded) {
        Text(
            text = if (expanded) "Show less" else "Read more",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 4.dp)
                .clickable(onClick = onToggle),
        )
    }
}

/** The translate toggle shown beside the date. */
@Composable
private fun TranslateAction(
    translated: Boolean,
    loading: Boolean,
    onTranslate: () -> Unit,
    onShowOriginal: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clickable(enabled = !loading) {
                if (translated) onShowOriginal() else onTranslate()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
        } else {
            Icon(
                imageVector = Icons.Outlined.Translate,
                contentDescription = if (translated) "Show original" else "Translate",
                tint = if (translated) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
internal fun ModuleCard(
    module: RepoModule,
    latest: ModuleVersion?,
    installed: InstalledPackageVersion?,
    update: ModuleUpdate?,
    channel: UpdateChannel,
    translation: TranslationState?,
    showTranslate: Boolean,
    onTranslate: () -> Unit,
    onShowOriginal: () -> Unit,
    sourceCount: Int = 1,
    favourite: Boolean,
    onToggleFavourite: () -> Unit,
    onOpenDeveloper: (String) -> Unit,
    onOpenRelease: (String) -> Unit,
    onClick: () -> Unit,
) {
    var descriptionExpanded by rememberSaveable(module.packageName) { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = amoledCardContainerColor()),
        border = amoledCardBorder(),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ModuleAvatar(module, size = 54.dp)
                Spacer(Modifier.height(6.dp))
                StarBadge(module.stargazerCount)
                Spacer(Modifier.height(4.dp))
                ForkBadge(module.forkCount)
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = module.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (sourceCount > 1) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = "$sourceCount sources",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(Modifier.width(2.dp))
                    }
                    Box {
                        IconButton(
                            onClick = { menuOpen = true },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "More actions",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            module.developerLogin()?.let { developer ->
                                DropdownMenuItem(
                                    text = { Text("More by $developer") },
                                    onClick = {
                                        menuOpen = false
                                        onOpenDeveloper(developer)
                                    },
                                )
                                HorizontalDivider()
                            }
                            DropdownMenuItem(
                                text = { Text("Copy package name") },
                                onClick = {
                                    menuOpen = false
                                    val clipboard = context.getSystemService(
                                        ClipboardManager::class.java,
                                    )
                                    clipboard?.setPrimaryClip(
                                        ClipData.newPlainText("package name", module.packageName),
                                    )
                                    Toast.makeText(
                                        context,
                                        "Package name copied",
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                            )
                            module.releasesPageUrl()?.let { url ->
                                DropdownMenuItem(
                                    text = { Text("Open releases page") },
                                    onClick = {
                                        menuOpen = false
                                        onOpenRelease(url)
                                    },
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onToggleFavourite,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = if (favourite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = if (favourite) {
                                "Remove from favourites"
                            } else {
                                "Add to favourites"
                            },
                            tint = if (favourite) {
                                favouriteColor()
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                PackageLabel(module.packageName)
                module.summary?.takeIf { it.isNotBlank() }?.let { summary ->
                    DescriptionBlock(
                        summary = summary,
                        translation = translation,
                        expanded = descriptionExpanded,
                        onToggle = { descriptionExpanded = !descriptionExpanded },
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        when {
                            update != null -> VersionPill(
                                text = "v${shortVersion(update.installed.versionName)} \u2192 v${shortVersion(update.version.name)}",
                            )
                            installed != null -> VersionPill(
                                text = "Installed ${shortVersion(installed.versionName)}".trim(),
                            )
                            latest != null -> VersionPill(text = "v${shortVersion(latest.name)}")
                        }
                        XposedApiPill(module.apiVersion)
                    }
                    val translated = translation?.text != null
                    if (showTranslate || translated) {
                        Spacer(Modifier.width(8.dp))
                        TranslateAction(
                            translated = translated,
                            loading = translation?.loading == true,
                            onTranslate = onTranslate,
                            onShowOriginal = onShowOriginal,
                        )
                    }
                    val date = formatDate(module.latestTime(channel) ?: module.updatedAt)
                    if (date != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = date,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
