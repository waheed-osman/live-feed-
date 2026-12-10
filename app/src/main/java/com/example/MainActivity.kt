package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.model.ChannelEntity
import com.example.ui.NileViewModel
import com.example.ui.components.AddEditChannelDialog
import com.example.ui.components.ImportM3uDialog
import com.example.ui.components.PinSetupDialog
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManageChannelsScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.PrivateChannelsScreen
import com.example.ui.theme.NileLiveTheme
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable data object Home : AppRoute
    @Serializable data object Favorites : AppRoute
    @Serializable data object Private : AppRoute
    @Serializable data object Manage : AppRoute
    @Serializable data class Player(val channelId: Long) : AppRoute
}

private data class NavTab(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NileViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NileLiveTheme(darkTheme = uiState.preferences.isDarkTheme) {
                    NileLiveApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun NileLiveApp(viewModel: NileViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isPlayerRoute = currentDestination?.hasRoute<AppRoute.Player>() == true

    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingChannel by remember { mutableStateOf<ChannelEntity?>(null) }
    var defaultNewChannelPrivate by remember { mutableStateOf(false) }

    var showImportDialog by remember { mutableStateOf(false) }
    var defaultImportPrivate by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val navTabs = remember {
        listOf(
            NavTab(AppRoute.Home, "القنوات", Icons.Filled.LiveTv, Icons.Outlined.LiveTv, "nav_home"),
            NavTab(AppRoute.Favorites, "المفضلة", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
            NavTab(AppRoute.Private, "الخاصة", Icons.Filled.Lock, Icons.Outlined.Lock, "nav_private"),
            NavTab(AppRoute.Manage, "الإدارة", Icons.Filled.Tune, Icons.Outlined.Tune, "nav_manage")
        )
    }

    val navigateToTab: (AppRoute) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openPlayer: (ChannelEntity) -> Unit = { channel ->
        viewModel.openChannel(channel)
        navController.navigate(AppRoute.Player(channel.id)) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 660.dp && !isPlayerRoute

        Scaffold(
            contentWindowInsets = if (isPlayerRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (!isPlayerRoute && currentDestination?.hasRoute<AppRoute.Manage>() != true) {
                    FloatingActionButton(
                        onClick = {
                            editingChannel = null
                            defaultNewChannelPrivate = currentDestination?.hasRoute<AppRoute.Private>() == true
                            showAddEditDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_channel")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "إضافة قناة")
                    }
                }
            },
            bottomBar = {
                if (!isPlayerRoute && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoute.Home
                    ) {
                        composable<AppRoute.Home> {
                            HomeScreen(
                                uiState = uiState,
                                activeChannelId = activeChannel?.id,
                                onSelectCategory = viewModel::selectCategory,
                                onSearchChange = viewModel::updateSearchQuery,
                                onPlayChannel = openPlayer,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenAddChannel = {
                                    editingChannel = null
                                    defaultNewChannelPrivate = false
                                    showAddEditDialog = true
                                },
                                onToggleTheme = {
                                    viewModel.setDarkTheme(!uiState.preferences.isDarkTheme)
                                }
                            )
                        }

                        composable<AppRoute.Favorites> {
                            FavoritesScreen(
                                uiState = uiState,
                                activeChannelId = activeChannel?.id,
                                onPlayChannel = openPlayer,
                                onToggleFavorite = viewModel::toggleFavorite
                            )
                        }

                        composable<AppRoute.Private> {
                            PrivateChannelsScreen(
                                uiState = uiState,
                                activeChannelId = activeChannel?.id,
                                onPlayChannel = openPlayer,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenAddPrivateChannel = {
                                    editingChannel = null
                                    defaultNewChannelPrivate = true
                                    showAddEditDialog = true
                                },
                                onOpenImportM3u = {
                                    defaultImportPrivate = true
                                    showImportDialog = true
                                },
                                onOpenPinSetup = { showPinSetupDialog = true },
                                onUnlockVault = viewModel::unlockPrivateVault,
                                onLockVault = viewModel::lockPrivateVault,
                                onDisableLock = viewModel::disablePrivateLock
                            )
                        }

                        composable<AppRoute.Manage> {
                            ManageChannelsScreen(
                                uiState = uiState,
                                onAddChannel = {
                                    editingChannel = null
                                    defaultNewChannelPrivate = false
                                    showAddEditDialog = true
                                },
                                onEditChannel = { channel ->
                                    editingChannel = channel
                                    showAddEditDialog = true
                                },
                                onDeleteOrHideChannel = viewModel::deleteOrHideChannel,
                                onToggleHidden = viewModel::toggleChannelHidden,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onTogglePrivate = viewModel::togglePrivate,
                                onImportM3u = {
                                    defaultImportPrivate = false
                                    showImportDialog = true
                                },
                                onRestoreDefaults = viewModel::restoreDefaultChannels,
                                onSelectDefaultQuality = viewModel::setDefaultQuality,
                                onToggleDarkTheme = viewModel::setDarkTheme
                            )
                        }

                        composable<AppRoute.Player> { entry ->
                            val args = entry.toRoute<AppRoute.Player>()
                            var loadedChannel by remember(args.channelId) {
                                mutableStateOf(
                                    activeChannel?.takeIf { it.id == args.channelId }
                                        ?: (uiState.publicChannels + uiState.privateChannels)
                                            .firstOrNull { it.id == args.channelId }
                                )
                            }

                            LaunchedEffect(args.channelId) {
                                if (loadedChannel == null) {
                                    loadedChannel = viewModel.loadChannelById(args.channelId)
                                }
                            }

                            val currentChannel = activeChannel?.takeIf { it.id == args.channelId } ?: loadedChannel
                            if (currentChannel != null) {
                                val switcherList = if (currentChannel.isPrivate) {
                                    uiState.privateChannels + uiState.publicChannels
                                } else {
                                    uiState.publicChannels
                                }
                                PlayerScreen(
                                    channel = currentChannel,
                                    allChannels = switcherList,
                                    defaultQuality = uiState.preferences.defaultQuality,
                                    onSelectChannel = { next ->
                                        viewModel.openChannel(next)
                                        navController.navigate(AppRoute.Player(next.id)) {
                                            popUpTo(AppRoute.Player(args.channelId)) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onEditChannel = { ch ->
                                        editingChannel = ch
                                        showAddEditDialog = true
                                    },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditChannelDialog(
            initialChannel = editingChannel,
            defaultPrivate = defaultNewChannelPrivate,
            onDismiss = { showAddEditDialog = false },
            onSave = viewModel::saveChannel
        )
    }

    if (showImportDialog) {
        ImportM3uDialog(
            defaultPrivate = defaultImportPrivate,
            onDismiss = { showImportDialog = false },
            onImportUrl = viewModel::importM3uFromUrl,
            onImportText = viewModel::importM3uFromText
        )
    }

    if (showPinSetupDialog) {
        PinSetupDialog(
            onDismiss = { showPinSetupDialog = false },
            onConfirmPin = viewModel::setPrivatePin
        )
    }
}
