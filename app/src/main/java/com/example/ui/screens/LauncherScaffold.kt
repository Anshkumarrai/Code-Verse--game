package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameCatalog
import com.example.data.GameEdition
import com.example.data.UiState
import com.example.ui.auth.signOut
import com.example.ui.theme.CrescentCyan
import com.example.ui.theme.CrescentCyanContainer
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.TempleGold
import com.example.ui.theme.VoidObsidian
import com.example.ui.viewmodel.LauncherViewModel

enum class LauncherTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    BLOG("Story", Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "nav_blog"),
    STORE("Store", Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_store"),
    LIBRARY("Library", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_library"),
    ACCOUNT("Account", Icons.Filled.Person, Icons.Outlined.Person, "nav_account")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherScaffold(
    viewModel: LauncherViewModel,
    fallbackName: String,
    fallbackEmail: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val preordersState by viewModel.preordersState.collectAsStateWithLifecycle()
    val selectedEdition by viewModel.selectedEdition.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val activePreorder by viewModel.activePreorder.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(LauncherTab.BLOG) }
    var showPreorderSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    // Back from secondary tabs returns to the Story/Blog home tab cleanly
    if (currentTab != LauncherTab.BLOG) {
        BackHandler { currentTab = LauncherTab.BLOG }
    }

    val isWishlisted = remember(profileState, libraryState) {
        val prof = (profileState as? UiState.Success)?.data
        val lib = (libraryState as? UiState.Success)?.data.orEmpty()
        prof?.wishlistActive == true || lib.any { it.gameSlug == GameCatalog.GAME_SLUG }
    }

    val openNewPreorder: (GameEdition) -> Unit = { edition ->
        viewModel.setActivePreorder(null)
        viewModel.selectEdition(edition)
        showPreorderSheet = true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MidnightCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CODE VERSE",
                                style = MaterialTheme.typography.headlineLarge,
                                color = CrescentCyan
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TempleGold
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = currentTab.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = VoidObsidian
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = VoidObsidian,
                        tonalElevation = 8.dp
                    ) {
                        LauncherTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrescentCyan,
                                    selectedTextColor = CrescentCyan,
                                    indicatorColor = CrescentCyanContainer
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
                if (useRail) {
                    NavigationRail(
                        containerColor = VoidObsidian,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        LauncherTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = currentTab,
                        animationSpec = tween(220),
                        label = "launcher_tab_transition"
                    ) { tab ->
                        when (tab) {
                            LauncherTab.BLOG -> BlogScreen(
                                onNavigateToStore = { currentTab = LauncherTab.STORE },
                                onOpenPreorder = openNewPreorder,
                                onShowMessage = viewModel::showMessage
                            )
                            LauncherTab.STORE -> StoreScreen(
                                isWishlisted = isWishlisted,
                                isBusy = isBusy,
                                onToggleWishlist = { active ->
                                    viewModel.toggleWishlist(active, selectedEdition)
                                },
                                onOpenPreorder = openNewPreorder,
                                onShowMessage = viewModel::showMessage
                            )
                            LauncherTab.LIBRARY -> LibraryScreen(
                                libraryState = libraryState,
                                preordersState = preordersState,
                                isBusy = isBusy,
                                onNavigateToStore = { currentTab = LauncherTab.STORE },
                                onToggleFavorite = { item ->
                                    viewModel.updateLibraryMeta(
                                        gameId = item.id,
                                        favoriteFlag = !item.favoriteFlag,
                                        notes = item.notes
                                    )
                                },
                                onSaveNotes = { item, newNotes ->
                                    viewModel.updateLibraryMeta(
                                        gameId = item.id,
                                        favoriteFlag = item.favoriteFlag,
                                        notes = newNotes
                                    )
                                },
                                onOpenOrderQr = { order ->
                                    viewModel.setActivePreorder(order)
                                    viewModel.selectEdition(GameEdition.fromRaw(order.edition))
                                    showPreorderSheet = true
                                },
                                onNewPreorder = openNewPreorder,
                                onCancelOrder = viewModel::cancelOrder
                            )
                            LauncherTab.ACCOUNT -> AccountScreen(
                                profileState = profileState,
                                fallbackName = fallbackName,
                                fallbackEmail = fallbackEmail,
                                isBusy = isBusy,
                                onSaveProfile = viewModel::updateProfile,
                                onSignOut = {
                                    signOut(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = onSignedOut
                                    )
                                },
                                onShowMessage = viewModel::showMessage
                            )
                        }
                    }
                }
            }
        }

        if (showPreorderSheet) {
            PreorderMandateSheet(
                initialEdition = selectedEdition,
                activeOrder = activePreorder,
                isBusy = isBusy,
                onDismiss = {
                    showPreorderSheet = false
                    viewModel.setActivePreorder(null)
                },
                onCreateMandate = { edition, frequency ->
                    viewModel.createPreorderMandate(edition, frequency)
                },
                onSubmitUtr = { orderId, utr ->
                    viewModel.submitUtr(orderId, utr) {
                        showPreorderSheet = false
                        currentTab = LauncherTab.LIBRARY
                    }
                },
                onShowMessage = viewModel::showMessage
            )
        }
    }
}
