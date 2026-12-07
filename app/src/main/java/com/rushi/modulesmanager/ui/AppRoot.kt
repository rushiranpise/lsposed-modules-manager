package com.rushi.modulesmanager.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rushi.modulesmanager.AppViewModel
import com.rushi.modulesmanager.data.ApkVariants
import com.rushi.modulesmanager.data.formatBytes
import com.rushi.modulesmanager.ui.components.BatchUpdateBanner
import com.rushi.modulesmanager.ui.components.DownloadBanner
import com.rushi.modulesmanager.ui.components.SaveBanner
import com.rushi.modulesmanager.ui.screens.DeveloperScreen
import com.rushi.modulesmanager.ui.screens.DiagnosticsScreen
import com.rushi.modulesmanager.ui.screens.InstalledScreen
import com.rushi.modulesmanager.ui.screens.LibraryScreen
import com.rushi.modulesmanager.ui.screens.ModuleDetailScreen
import com.rushi.modulesmanager.ui.screens.RepoListScreen
import com.rushi.modulesmanager.ui.screens.SettingsScreen
import com.rushi.modulesmanager.ui.theme.LocalAmoled

private enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    MODULES("modules", "Modules", Icons.Outlined.Extension),
    INSTALLED("installed", "Installed", Icons.Outlined.Apps),
    LIBRARY("library", "Library", Icons.Outlined.Bookmarks),
    SETTINGS("settings", "Settings", Icons.Outlined.Settings),
}

/**
 * The notification permission only gates the download progress notification, so ask when there
 * is an active download rather than on every cold start. The prompt is capped to one per
 * composition lifetime; Settings always offers the system notification controls afterwards.
 */
@Composable
private fun RequestNotificationPermissionOnDownload(downloading: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var asked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(downloading) {
        if (!downloading || asked) return@LaunchedEffect
        asked = true
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

@Composable
fun AppRoot(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val download by viewModel.downloads.collectAsStateWithLifecycle()
    val save by viewModel.apkSave.collectAsStateWithLifecycle()
    val batch by viewModel.batchUpdate.collectAsStateWithLifecycle()
    val activeBatch = batch?.takeIf { it.running || it.interrupted }
    RequestNotificationPermissionOnDownload(
        downloading = download != null || save != null || batch?.running == true,
    )
    val installed by viewModel.allInstalled.collectAsStateWithLifecycle()
    val variantChoice by viewModel.variantChoice.collectAsStateWithLifecycle()
    val openModuleRequest by viewModel.openModuleRequest.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentIsTab = Destination.entries.any { it.route == currentRoute }
    val showBottomBar = currentRoute != null &&
        currentRoute != "diagnostics" &&
        !currentRoute.startsWith("module/") &&
        !currentRoute.startsWith("developer/")

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // A link shared into the app opens the page of the module it belongs to.
    LaunchedEffect(openModuleRequest) {
        val packageName = openModuleRequest ?: return@LaunchedEffect
        viewModel.consumeOpenModuleRequest()
        navController.navigate("module/$packageName")
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.onResumed()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BoxWithConstraints {
        // Tablets get the rail. Phones keep the same bottom navigation in portrait and
        // landscape; the smallest width tells a tablet apart from a large phone window.
        val wide = LocalConfiguration.current.smallestScreenWidthDp >= 600
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (wide) 0.dp else 96.dp),
                    ) { data ->
                        MessageBanner(data)
                    }
                },
            ) { padding ->
            if (wide) {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                ) {
                    activeBatch?.let { state ->
                        BatchUpdateBanner(
                            state = state,
                            onCancel = viewModel::cancelBatch,
                            onDismiss = viewModel::dismissBatch,
                        )
                    }
                    download?.let { state ->
                        DownloadBanner(
                            state = state,
                            onCancel = viewModel::cancelDownload,
                            onPause = viewModel::pauseDownload,
                            onResume = viewModel::resumeDownload,
                        )
                    }
                    save?.let { state ->
                        SaveBanner(state = state, onCancel = viewModel::cancelSave)
                    }
                    Row(modifier = Modifier.weight(1f)) {
                        // Keep the rail beside module and developer pages; only diagnostics
                        // takes the full window.
                        if (currentRoute != "diagnostics") {
                            NavigationRail {
                                Destination.entries.forEach { destination ->
                                    NavigationRailItem(
                                        selected = currentRoute == destination.route,
                                        onClick = {
                                            if (currentRoute?.startsWith("module/") == true) {
                                                viewModel.closeModule()
                                            }
                                            navController.navigateTopLevel(
                                                route = destination.route,
                                                clearCurrentStack = !currentIsTab,
                                            )
                                        },
                                        icon = { DestinationIcon(destination, installed.size) },
                                        label = { Text(destination.label) },
                                    )
                                }
                            }
                        }
                        AppNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                AppNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    modifier = Modifier.padding(padding),
                )
            }
            }
            if (!wide) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                ) {
                    if (!showBottomBar) {
                        activeBatch?.let { state ->
                            Box(modifier = Modifier.navigationBarsPadding()) {
                                BatchUpdateBanner(
                                    state = state,
                                    onCancel = viewModel::cancelBatch,
                                    onDismiss = viewModel::dismissBatch,
                                )
                            }
                        }
                        download?.let { state ->
                            Box(modifier = Modifier.navigationBarsPadding()) {
                                DownloadBanner(
                                    state = state,
                                    onCancel = viewModel::cancelDownload,
                                    onPause = viewModel::pauseDownload,
                                    onResume = viewModel::resumeDownload,
                                )
                            }
                        }
                        save?.let { state ->
                            Box(modifier = Modifier.navigationBarsPadding()) {
                                SaveBanner(state = state, onCancel = viewModel::cancelSave)
                            }
                        }
                    } else {
                        activeBatch?.let { state ->
                            BatchUpdateBanner(
                                state = state,
                                onCancel = viewModel::cancelBatch,
                                onDismiss = viewModel::dismissBatch,
                            )
                        }
                        download?.let { state ->
                            DownloadBanner(
                                state = state,
                                onCancel = viewModel::cancelDownload,
                                onPause = viewModel::pauseDownload,
                                onResume = viewModel::resumeDownload,
                            )
                        }
                        save?.let { state ->
                            SaveBanner(state = state, onCancel = viewModel::cancelSave)
                        }
                        FloatingNavBar(
                            currentRoute = currentRoute,
                            installedCount = installed.size,
                            onSelect = { destination ->
                                navController.navigateTopLevel(destination.route)
                            },
                        )
                    }
                }
            }
        }
    }

    variantChoice?.let { choice ->
        AlertDialog(
            onDismissRequest = viewModel::cancelVariantChoice,
            title = { Text("Choose an APK") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "${choice.module.displayName}\nSeveral APKs fit this device equally well.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    choice.assets.forEach { asset ->
                        TextButton(
                            onClick = { viewModel.installVariant(asset) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = asset.name,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val details = buildList {
                                    addAll(ApkVariants.hints(asset))
                                    if (asset.size > 0) add(formatBytes(asset.size))
                                    if (asset.downloadCount > 0) {
                                        add("${asset.downloadCount} downloads")
                                    }
                                }.joinToString(" - ")
                                if (details.isNotEmpty()) {
                                    Text(
                                        text = details,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = viewModel::cancelVariantChoice) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun FloatingNavBar(
    currentRoute: String?,
    installedCount: Int,
    onSelect: (Destination) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // Drawn before the insets so the fade reaches the bottom of the screen, not the top
            // of the gesture area. The page under the pill fades into the background instead of
            // ending on a hard edge.
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    1f to MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        val amoled = LocalAmoled.current
        Surface(
            shape = RoundedCornerShape(50),
            color = if (amoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            border = if (amoled) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            } else {
                null
            },
            tonalElevation = 0.dp,
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier
                    .selectableGroup()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Destination.entries.forEach { destination ->
                    FloatingNavItem(
                        destination = destination,
                        selected = currentRoute == destination.route,
                        installedCount = installedCount,
                        onClick = { onSelect(destination) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingNavItem(
    destination: Destination,
    selected: Boolean,
    installedCount: Int,
    onClick: () -> Unit,
) {
    val container by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        },
        label = "navItemContainer",
    )
    val content by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "navItemContent",
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The expanded label leaves no room for a badge; show it only on the icon-only tabs.
        DestinationIcon(
            destination = destination,
            installedCount = if (selected) 0 else installedCount,
            tint = content,
        )
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally() + fadeIn(),
            exit = shrinkHorizontally() + fadeOut(),
        ) {
            Text(
                text = destination.label,
                color = content,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun DestinationIcon(
    destination: Destination,
    installedCount: Int,
    tint: Color? = null,
) {
    val iconTint = tint ?: LocalContentColor.current
    if (destination == Destination.INSTALLED && installedCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(installedCount.toString())
                }
            },
        ) {
            Icon(destination.icon, contentDescription = null, tint = iconTint)
        }
    } else {
        Icon(destination.icon, contentDescription = null, tint = iconTint)
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    viewModel: AppViewModel,
    modifier: Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Destination.MODULES.route,
        modifier = modifier,
    ) {
        composable(Destination.MODULES.route) {
            RepoListScreen(
                viewModel = viewModel,
                onOpenModule = { packageName -> navController.navigate("module/$packageName") },
                onOpenDeveloper = { developer ->
                    navController.navigate("developer/${Uri.encode(developer)}")
                },
            )
        }
        composable(Destination.INSTALLED.route) {
            InstalledScreen(
                viewModel = viewModel,
                onOpenModule = { packageName -> navController.navigate("module/$packageName") },
                onOpenDeveloper = { developer ->
                    navController.navigate("developer/${Uri.encode(developer)}")
                },
            )
        }
        composable(Destination.LIBRARY.route) {
            LibraryScreen(
                viewModel = viewModel,
                onOpenModule = { packageName -> navController.navigate("module/$packageName") },
                onOpenDeveloper = { developer ->
                    navController.navigate("developer/${Uri.encode(developer)}")
                },
            )
        }
        composable(Destination.SETTINGS.route) {
            SettingsScreen(
                viewModel = viewModel,
                onOpenDiagnostics = { navController.navigate("diagnostics") },
            )
        }
        composable("diagnostics") {
            DiagnosticsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable("developer/{developer}") { entry ->
            val developer = entry.arguments?.getString("developer").orEmpty()
            DeveloperScreen(
                viewModel = viewModel,
                developer = developer,
                onBack = { navController.popBackStack() },
                onOpenModule = { packageName -> navController.navigate("module/$packageName") },
                onOpenDeveloper = { owner ->
                    navController.navigate("developer/${Uri.encode(owner)}")
                },
            )
        }
        composable("module/{packageName}") { entry ->
            val packageName = entry.arguments?.getString("packageName").orEmpty()
            ModuleDetailScreen(
                viewModel = viewModel,
                packageName = packageName,
                onBack = {
                    viewModel.closeModule()
                    navController.popBackStack()
                },
                onOpenDeveloper = { developer ->
                    navController.navigate("developer/${Uri.encode(developer)}")
                },
            )
        }
    }
}

@Composable
private fun MessageBanner(data: SnackbarData) {
    val amoled = LocalAmoled.current
    val message = data.visuals.message
    val error = isErrorMessage(message)
    Surface(
        color = if (amoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = if (amoled) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = when {
                    error -> Icons.Outlined.ErrorOutline
                    looksLikeSuccess(message) -> Icons.Outlined.CheckCircle
                    else -> Icons.Outlined.Info
                },
                contentDescription = null,
                tint = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
            data.visuals.actionLabel?.let { label ->
                TextButton(onClick = { data.performAction() }) { Text(label) }
            }
            IconButton(onClick = { data.dismiss() }, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Dismiss",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun looksLikeSuccess(message: String): Boolean {
    val lower = message.lowercase()
    return lower.contains("installed") ||
        lower.contains("uninstalled") ||
        lower.contains("rescanned") ||
        lower.contains("updated")
}

private fun isErrorMessage(message: String): Boolean {
    val lower = message.lowercase()
    return lower.contains("could not") ||
        lower.contains("failed") ||
        lower.contains("timed out") ||
        lower.contains("not running") ||
        lower.contains("not granted") ||
        lower.contains("not available") ||
        lower.contains("not installed") ||
        lower.contains("conflicts") ||
        lower.contains("allow ")
}

private fun NavHostController.navigateTopLevel(
    route: String,
    clearCurrentStack: Boolean = false,
) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = !clearCurrentStack }
        launchSingleTop = true
        restoreState = !clearCurrentStack
    }
}
