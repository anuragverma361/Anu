package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutFromAnuflix
import com.example.data.AnuflixRepository
import com.example.data.MediaItem
import com.example.data.UiState
import com.example.ui.AnuflixDashboardData
import com.example.ui.AnuflixViewModel
import com.example.ui.AppDestination
import com.example.ui.components.CastSupportDialog
import com.example.ui.components.MediaDetailBottomSheet
import com.example.ui.components.tvFocusable
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CinemaPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.MoviesSeriesScreen
import com.example.ui.screens.OttPlatformsHubScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.screens.profileColor
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AnuflixTheme
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TealLive
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            AnuflixTheme {
                AnuflixRoot()
            }
        }
    }
}

@Composable
private fun AnuflixRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AnuflixAppShell(
                currentUserId = uid,
                displayName = user.displayName.orEmpty(),
                email = user.email
            )
        }
    }
}

@Composable
private fun AnuflixAppShell(
    currentUserId: String,
    displayName: String,
    email: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: AnuflixViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AnuflixViewModel(
                    repository = AnuflixRepository(db, Firebase.auth),
                    currentUserId = currentUserId,
                    userDisplayName = displayName,
                    userEmail = email
                )
            }
        }
    )

    val dashboardState by vm.dashboardState.collectAsStateWithLifecycle()
    val selectedDest by vm.selectedDestination.collectAsStateWithLifecycle()
    val selectedLang by vm.selectedLanguage.collectAsStateWithLifecycle()
    val selectedCat by vm.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val activePlayerItem by vm.activePlayerItem.collectAsStateWithLifecycle()
    val showAdminPanel by vm.showAdminPanel.collectAsStateWithLifecycle()
    val showWatchlistPage by vm.showWatchlistPage.collectAsStateWithLifecycle()
    val showOttHubPage by vm.showOttHubPage.collectAsStateWithLifecycle()

    var detailSheetItem by remember { mutableStateOf<MediaItem?>(null) }
    var showCastDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Full-screen Media3 Cinema Player overlay
    val playing = activePlayerItem
    if (playing != null) {
        val loaded = (dashboardState as? UiState.Success)?.data
        val savedPos = loaded?.continueWatching?.firstOrNull { it.second.id == playing.id }?.first?.positionMs ?: 0L
        val profId = loaded?.activeProfile?.id ?: "profile_main"
        CinemaPlayerScreen(
            item = playing,
            initialPositionMs = savedPos,
            onSaveProgress = { pos, dur -> vm.saveWatchProgress(playing, pos, dur, profId) },
            onCastClick = { showCastDialog = true },
            onBack = { vm.closePlayer() },
            onNotify = { vm.notify(it) }
        )
        if (showCastDialog) {
            CastSupportDialog(onDismiss = { showCastDialog = false }, onFeedback = { vm.notify(it) })
        }
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        val navItems = remember {
            listOf(
                NavItemSpec(AppDestination.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
                NavItemSpec(AppDestination.MOVIES, Icons.Rounded.Movie, Icons.Outlined.Movie),
                NavItemSpec(AppDestination.LIVE_TV, Icons.Rounded.LiveTv, Icons.Outlined.LiveTv),
                NavItemSpec(AppDestination.SEARCH, Icons.Rounded.Search, Icons.Outlined.Search),
                NavItemSpec(AppDestination.HUB, Icons.Rounded.GridView, Icons.Outlined.GridView)
            )
        }

        val currentData = (dashboardState as? UiState.Success)?.data

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (!showAdminPanel && !showWatchlistPage && !showOttHubPage) {
                    AnuflixTopBar(
                        data = currentData,
                        isWideScreen = isWideScreen,
                        onCastClick = { showCastDialog = true },
                        onProfileClick = { vm.selectDestination(AppDestination.HUB) }
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen && !showAdminPanel && !showWatchlistPage && !showOttHubPage) {
                    NavigationBar(
                        containerColor = SurfaceDark,
                        contentColor = TextPrimary
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedDest == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.destination.label
                                    )
                                },
                                label = {
                                    Text(item.destination.label, style = MaterialTheme.typography.labelMedium)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = AmberGold,
                                    indicatorColor = CrimsonPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_${item.destination.name.lowercase()}")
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
                // Side NavigationRail for Android LED TV / Tablets / Expanded screens
                if (isWideScreen && !showAdminPanel && !showWatchlistPage && !showOttHubPage) {
                    NavigationRail(
                        containerColor = SurfaceDark,
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(width = 1.dp, color = OutlineSubtle.copy(alpha = 0.4f))
                    ) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = TealLive.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Tv, null, tint = TealLive, modifier = Modifier.size(14.dp))
                                Text("TV", style = MaterialTheme.typography.labelSmall, color = TealLive)
                            }
                        }
                        navItems.forEach { item ->
                            val selected = selectedDest == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.destination.label
                                    )
                                },
                                label = { Text(item.destination.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = AmberGold,
                                    indicatorColor = CrimsonPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier
                                    .tvFocusable(RoundedCornerShape(14.dp))
                                    .testTag("rail_${item.destination.name.lowercase()}")
                            )
                        }
                    }
                }

                // Main Content Area
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val state = dashboardState) {
                        is UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = CrimsonPrimary)
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Cloud Sync Error", style = MaterialTheme.typography.headlineMedium, color = CrimsonPrimary)
                                    Spacer(Modifier.height(6.dp))
                                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                        }

                        is UiState.Success -> {
                            val data = state.data
                            when {
                                showAdminPanel -> AdminPanelScreen(
                                    data = data,
                                    onBack = { vm.closeSubPages() },
                                    onSaveContent = vm::saveAdminContent,
                                    onDeleteContent = vm::deleteAdminContent,
                                    onSaveBanner = vm::saveAdminBanner,
                                    onDeleteBanner = vm::deleteAdminBanner,
                                    onSaveCategory = vm::saveAdminCategory,
                                    onDeleteCategory = vm::deleteAdminCategory
                                )

                                showWatchlistPage -> WatchlistScreen(
                                    data = data,
                                    isWideScreen = isWideScreen,
                                    onBack = { vm.closeSubPages() },
                                    onSelectItem = { detailSheetItem = it },
                                    onToggleWatchlist = vm::toggleWatchlist
                                )

                                showOttHubPage -> OttPlatformsHubScreen(
                                    onBack = { vm.closeSubPages() },
                                    onNotify = vm::notify
                                )

                                selectedDest == AppDestination.HOME -> HomeScreen(
                                    data = data,
                                    isWideScreen = isWideScreen,
                                    onSelectItem = { detailSheetItem = it },
                                    onPlayItem = { vm.openPlayer(it) },
                                    onToggleWatchlist = vm::toggleWatchlist,
                                    onSeeMovies = { vm.selectDestination(AppDestination.MOVIES) },
                                    onSeeLiveTv = { vm.selectDestination(AppDestination.LIVE_TV) },
                                    onSeeOttHub = { vm.openOttHubPage() },
                                    onApplyPromo = vm::applyPromoCode,
                                    onNotify = vm::notify
                                )

                                selectedDest == AppDestination.MOVIES -> MoviesSeriesScreen(
                                    data = data,
                                    selectedLanguage = selectedLang,
                                    selectedCategory = selectedCat,
                                    isWideScreen = isWideScreen,
                                    onLanguageChange = vm::setLanguageFilter,
                                    onCategoryChange = vm::setCategoryFilter,
                                    onSelectItem = { detailSheetItem = it },
                                    onToggleWatchlist = vm::toggleWatchlist
                                )

                                selectedDest == AppDestination.LIVE_TV -> LiveTvScreen(
                                    data = data,
                                    onWatchChannel = { vm.openPlayer(it) },
                                    onNotify = vm::notify
                                )

                                selectedDest == AppDestination.SEARCH -> SearchScreen(
                                    data = data,
                                    query = searchQuery,
                                    isWideScreen = isWideScreen,
                                    onQueryChange = vm::setSearchQuery,
                                    onSelectItem = { detailSheetItem = it },
                                    onToggleWatchlist = vm::toggleWatchlist
                                )

                                selectedDest == AppDestination.HUB -> HubScreen(
                                    data = data,
                                    onSwitchProfile = vm::switchProfile,
                                    onAddProfile = vm::addProfile,
                                    onDeleteProfile = vm::deleteProfile,
                                    onUpdateParental = vm::updateParentalControl,
                                    onUpdateLanguage = vm::updatePreferredLanguage,
                                    onApplyPromo = vm::applyPromoCode,
                                    onOpenWatchlist = vm::openWatchlistPage,
                                    onOpenOttHub = vm::openOttHubPage,
                                    onOpenAdminPanel = vm::openAdminPanel,
                                    onOpenCast = { showCastDialog = true },
                                    onSignOut = { signOutFromAnuflix(credentialManager, scope) },
                                    onNotify = vm::notify
                                )
                            }
                        }
                    }
                }
            }
        }

        // Detail Sheet Modal
        val sheetItem = detailSheetItem
        if (sheetItem != null && currentData != null) {
            val isSaved = sheetItem.id in currentData.watchlistIds
            MediaDetailBottomSheet(
                item = sheetItem,
                isSaved = isSaved,
                onDismiss = { detailSheetItem = null },
                onPlayNow = { vm.openPlayer(sheetItem) },
                onToggleWatchlist = { vm.toggleWatchlist(sheetItem, isSaved) },
                onCastClick = { showCastDialog = true },
                onLinkError = vm::notify
            )
        }

        if (showCastDialog) {
            CastSupportDialog(
                onDismiss = { showCastDialog = false },
                onFeedback = vm::notify
            )
        }
    }
}

@Composable
private fun AnuflixTopBar(
    data: AnuflixDashboardData?,
    isWideScreen: Boolean,
    onCastClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.anuflix_launcher_icon),
                contentDescription = "ANUFLIX logo",
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "ANUFLIX",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TextPrimary
            )
            Spacer(Modifier.width(6.dp))
            Surface(color = CrimsonPrimary, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = if (isWideScreen) "TV HUB" else "OTT",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
                onClick = onCastClick,
                modifier = Modifier
                    .tvFocusable(CircleShape)
                    .testTag("top_cast_button")
            ) {
                Icon(Icons.Rounded.Cast, contentDescription = "Cast to TV", tint = TextPrimary)
            }

            val profile = data?.activeProfile
            val accent = profileColor(profile?.avatarKey ?: "crimson")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .tvFocusable(RoundedCornerShape(50), accent)
                    .clickable(onClick = onProfileClick)
                    .padding(horizontal = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.25f))
                        .border(1.5.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (profile?.kidsMode == true) Icons.Rounded.ChildCare else Icons.Rounded.Person,
                        contentDescription = "Active profile",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (profile != null && isWideScreen) {
                    Spacer(Modifier.width(6.dp))
                    Text(profile.name, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
