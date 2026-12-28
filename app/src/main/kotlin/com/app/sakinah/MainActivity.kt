package com.app.sakinah

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.sakinah.SakinahNavTransitions.enterTransition
import com.app.sakinah.SakinahNavTransitions.exitTransition
import com.app.sakinah.SakinahNavTransitions.popEnterTransition
import com.app.sakinah.SakinahNavTransitions.popExitTransition
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.core.ui.components.SakinahAudioMiniBar
import com.app.sakinah.core.ui.components.SakinahAudioPlayerSheet
import com.app.sakinah.core.ui.components.SakinahFloatingBottomBar
import com.app.sakinah.core.ui.components.SakinahLiquidBackdrop
import com.app.sakinah.core.ui.components.SakinahMainTab
import com.app.sakinah.core.ui.components.SakinahMotion
import com.app.sakinah.core.ui.components.SakinahTabletNavigationRail
import com.app.sakinah.core.ui.theme.LocalSakinahBottomInset
import com.app.sakinah.core.ui.theme.SakinahAppTheme
import com.app.sakinah.core.ui.theme.SakinahTheme
import com.app.sakinah.ui.screens.AdhkarScreen
import com.app.sakinah.ui.screens.DownloadsScreen
import com.app.sakinah.ui.screens.HadithHubScreen
import com.app.sakinah.ui.screens.HadithSectionScreen
import com.app.sakinah.ui.screens.HomeScreen
import com.app.sakinah.ui.screens.LibraryScreen
import com.app.sakinah.ui.screens.MadhabsLibraryScreen
import com.app.sakinah.ui.screens.MethodologyAndSourcesScreen
import com.app.sakinah.ui.screens.MoreHubScreen
import com.app.sakinah.ui.screens.PrayerAndQiblaScreen
import com.app.sakinah.ui.screens.QuranIndexScreen
import com.app.sakinah.ui.screens.QuranSurahScreen
import com.app.sakinah.ui.screens.ReaderScreen
import com.app.sakinah.ui.screens.ReadingSettingsScreen
import com.app.sakinah.ui.screens.RecitationsHubScreen
import com.app.sakinah.ui.screens.SavedScreen
import com.app.sakinah.ui.screens.SearchScreen
import com.app.sakinah.ui.screens.SectionDetailScreen
import com.app.sakinah.ui.screens.ShamelaReaderScreen
import com.app.sakinah.ui.screens.TasbihScreen
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {
    private val pendingDeepLinkRoute = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        handleIncomingIntent(intent)

        val vm = ViewModelProvider(this)[SakinahViewModel::class.java]
        splashScreen.setKeepOnScreenCondition { !vm.isSettingsHydrated.value }

        val cachedTheme = SakinahLaunchThemeCache.readThemeMode(this)
        applyWindowThemeChrome(cachedTheme)

        setContent {
            val settings by vm.settings.collectAsState()
            val uiExtras by vm.uiExtras.collectAsState()
            val deepLinkRoute by pendingDeepLinkRoute.collectAsState()

            LaunchedEffect(settings.themeMode) {
                applyWindowThemeChrome(settings.themeMode)
            }

            SakinahAppTheme(
                themeMode = settings.themeMode,
                amoledGlassOverride = uiExtras.amoledGlassEffects,
                useArabicIndicNumerals = uiExtras.useArabicIndicNumerals,
            ) {
                SakinahRootShell(
                    vm = vm,
                    pendingDeepLinkRoute = deepLinkRoute,
                    onConsumeDeepLink = { pendingDeepLinkRoute.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val route = SakinahDomainLogic.parseDeepLinkRoute(intent?.dataString)
        if (route != null) {
            pendingDeepLinkRoute.value = route
        }
    }

    private fun applyWindowThemeChrome(themeMode: SakinahThemeMode) {
        val isDark = SakinahLaunchThemeCache.isDarkTheme(themeMode)
        window.setBackgroundDrawable(ColorDrawable(SakinahLaunchThemeCache.windowBackgroundArgb(themeMode)))
        enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
        )
    }
}

@Composable
private fun SakinahRootShell(
    vm: SakinahViewModel,
    pendingDeepLinkRoute: String? = null,
    onConsumeDeepLink: () -> Unit = {},
) {
    val c = SakinahTheme.colors
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: SakinahMainTab.HOME.route

    LaunchedEffect(pendingDeepLinkRoute) {
        val target = pendingDeepLinkRoute ?: return@LaunchedEffect
        if (SakinahDomainLogic.isSafeInternalRoute(target)) {
            runCatching {
                navController.navigate(target) {
                    launchSingleTop = true
                }
            }
        }
        onConsumeDeepLink()
    }
    val audioState by vm.audioState.collectAsState()
    val topLevelRoutes = SakinahMainTab.entries.map { it.route }.toSet()
    val modalRoutes = setOf("search")
    val isRtlLayout = LocalLayoutDirection.current == LayoutDirection.Rtl
    val showBottomBar = currentRoute in topLevelRoutes
    var showAudioSheet by remember { mutableStateOf(false) }
    var bottomOverlayHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val overlayHeightDp = with(density) { bottomOverlayHeightPx.toDp() }
    val contentBottomInset = maxOf(overlayHeightDp, navBarBottom) + 16.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding(),
    ) {
        val isTablet = maxWidth >= 600.dp
        SakinahLiquidBackdrop()

        Row(modifier = Modifier.fillMaxSize()) {
            if (isTablet) {
                SakinahTabletNavigationRail(
                    currentRoute = currentRoute,
                    onSelect = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(SakinahMainTab.HOME.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            CompositionLocalProvider(LocalSakinahBottomInset provides contentBottomInset) {
            NavHost(
                navController = navController,
                startDestination = SakinahMainTab.HOME.route,
                enterTransition = { enterTransition(topLevelRoutes, modalRoutes, isRtlLayout) },
                exitTransition = { exitTransition(topLevelRoutes, modalRoutes, isRtlLayout) },
                popEnterTransition = { popEnterTransition(topLevelRoutes, modalRoutes, isRtlLayout) },
                popExitTransition = { popExitTransition(topLevelRoutes, modalRoutes, isRtlLayout) },
                modifier = Modifier.fillMaxSize(),
            ) {
                composable(SakinahMainTab.HOME.route) {
                    HomeScreen(
                        vm = vm,
                        onOpenSearch = { navController.navigate("search") },
                        onOpenQuran = {
                            navController.navigate(SakinahMainTab.QURAN.route) {
                                popUpTo(SakinahMainTab.HOME.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenSurah = { num -> navController.navigate("quran/$num") },
                        onOpenHadith = { col -> navController.navigate("hadith/$col") },
                        onOpenAdhkar = {
                            navController.navigate(SakinahMainTab.ADHKAR.route) {
                                popUpTo(SakinahMainTab.HOME.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenTasbih = { navController.navigate("tasbih") },
                        onOpenRecitations = { navController.navigate("recitations") },
                        onOpenMadhabs = { navController.navigate("madhabs") },
                        onOpenPrayerQibla = { navController.navigate("prayer") },
                        onOpenDownloads = { navController.navigate("downloads") },
                        onOpenMethodology = { navController.navigate("methodology") },
                        onOpenItem = { id -> navController.navigate("reader/$id") },
                    )
                }

                composable(SakinahMainTab.LIBRARY.route) {
                    LibraryScreen(
                        vm = vm,
                        onOpenSection = { kind -> navController.navigate("section/$kind") },
                        onOpenMadhabs = { navController.navigate("madhabs") },
                        onOpenSearch = { navController.navigate("search") },
                    )
                }

                composable(SakinahMainTab.QURAN.route) {
                    QuranIndexScreen(
                        vm = vm,
                        onOpenSurah = { num -> navController.navigate("quran/$num") },
                        onOpenDownloads = { navController.navigate("downloads") },
                    )
                }

                composable(SakinahMainTab.ADHKAR.route) {
                    AdhkarScreen(
                        vm = vm,
                        onOpenItem = { id -> navController.navigate("reader/$id") },
                    )
                }

                composable(SakinahMainTab.MORE.route) {
                    MoreHubScreen(
                        vm = vm,
                        onOpenSearch = { navController.navigate("search") },
                        onOpenTasbih = { navController.navigate("tasbih") },
                        onOpenRecitations = { navController.navigate("recitations") },
                        onOpenMadhabs = { navController.navigate("madhabs") },
                        onOpenPrayerQibla = { navController.navigate("prayer") },
                        onOpenSaved = { navController.navigate("saved") },
                        onOpenDownloads = { navController.navigate("downloads") },
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenMethodology = { navController.navigate("methodology") },
                    )
                }

                composable("madhabs") {
                    MadhabsLibraryScreen(
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenShamelaBook = { bookId -> navController.navigate("shamela/$bookId/1") },
                    )
                }

                composable(
                    route = "shamela/{bookId}/{page}",
                    arguments = listOf(
                        navArgument("bookId") { type = NavType.IntType },
                        navArgument("page") { type = NavType.IntType },
                    ),
                ) { entry ->
                    val bookId = entry.arguments?.getInt("bookId") ?: 6910
                    val page = entry.arguments?.getInt("page") ?: 1
                    ShamelaReaderScreen(
                        bookId = bookId,
                        initialPage = page,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable("prayer") {
                    PrayerAndQiblaScreen(
                        vm = vm,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable("tasbih") {
                    TasbihScreen(vm = vm, onBack = { navController.popBackStack() })
                }

                composable("recitations") {
                    RecitationsHubScreen(
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenQuranIndex = {
                            navController.navigate(SakinahMainTab.QURAN.route) {
                                popUpTo(SakinahMainTab.HOME.route) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(
                    route = "section/{kind}",
                    arguments = listOf(navArgument("kind") { type = NavType.StringType }),
                ) { entry ->
                    val kind = entry.arguments?.getString("kind").orEmpty()
                    SectionDetailScreen(
                        kind = kind,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenItem = { id -> navController.navigate("reader/$id") },
                    )
                }

                composable(
                    route = "reader/{itemId}",
                    arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
                ) { entry ->
                    val itemId = entry.arguments?.getString("itemId").orEmpty()
                    ReaderScreen(
                        itemId = itemId,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = "quran/{surahNumber}",
                    arguments = listOf(navArgument("surahNumber") { type = NavType.IntType }),
                ) { entry ->
                    val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
                    QuranSurahScreen(
                        surahNumber = surahNumber,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenSurah = { nextNum ->
                            navController.navigate("quran/$nextNum") {
                                popUpTo("quran/$surahNumber") { inclusive = true }
                            }
                        },
                    )
                }

                composable(
                    route = "hadith/{collection}",
                    arguments = listOf(navArgument("collection") { type = NavType.StringType }),
                ) { entry ->
                    val col = entry.arguments?.getString("collection") ?: "bukhari"
                    HadithHubScreen(
                        collection = col,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenBook = { cName, bId -> navController.navigate("hadith/$cName/$bId") },
                    )
                }

                composable(
                    route = "hadith/{collection}/{bookId}",
                    arguments = listOf(
                        navArgument("collection") { type = NavType.StringType },
                        navArgument("bookId") { type = NavType.IntType },
                    ),
                ) { entry ->
                    val col = entry.arguments?.getString("collection") ?: "bukhari"
                    val bId = entry.arguments?.getInt("bookId") ?: 1
                    HadithSectionScreen(
                        collection = col,
                        bookId = bId,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable("search") {
                    SearchScreen(
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenItem = { id -> navController.navigate("reader/$id") },
                    )
                }

                composable("downloads") {
                    DownloadsScreen(vm = vm, onBack = { navController.popBackStack() })
                }

                composable("saved") {
                    SavedScreen(
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenRoute = { route ->
                            if (SakinahDomainLogic.isSafeInternalRoute(route)) {
                                runCatching { navController.navigate(route) }
                            }
                        },
                    )
                }

                composable("settings") {
                    ReadingSettingsScreen(vm = vm, onBack = { navController.popBackStack() })
                }

                composable("methodology") {
                    MethodologyAndSourcesScreen(vm = vm, onBack = { navController.popBackStack() })
                }
            }
            }

            // Bottom Overlay: Expandable Background Audio Mini-Bar + Glass Floating Navigation Bar
            val showFloatingBar = !isTablet && showBottomBar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .onGloballyPositioned { coords ->
                        val h = coords.size.height
                        if (h != bottomOverlayHeightPx) bottomOverlayHeightPx = h
                    },
            ) {
                AnimatedVisibility(
                    visible = audioState.activeUrl != null,
                    enter = slideInVertically(tween(220, easing = SakinahMotion.EaseOut)) { it / 2 } + fadeIn(tween(180)),
                    exit = slideOutVertically(tween(160, easing = SakinahMotion.EaseOut)) { it / 2 } + fadeOut(tween(140)),
                ) {
                    SakinahAudioMiniBar(
                        title = audioState.title,
                        reciter = if (audioState.isLocalOffline) "${audioState.reciter} · دون إنترنت" else audioState.reciter,
                        isPlaying = audioState.isPlaying,
                        isBuffering = audioState.isBuffering,
                        progress = audioState.progress,
                        sleepRemainingSec = audioState.sleepRemainingSec,
                        onExpand = { showAudioSheet = true },
                        onTogglePlayPause = { vm.audioPlayer.togglePlayPause() },
                        onStop = {
                            showAudioSheet = false
                            vm.audioPlayer.stop()
                        },
                        modifier = if (showFloatingBar) Modifier else Modifier.navigationBarsPadding(),
                    )
                }
                AnimatedVisibility(
                    visible = showFloatingBar,
                    enter = slideInVertically(tween(220, easing = SakinahMotion.EaseOut)) { it / 2 } + fadeIn(tween(180)),
                    exit = slideOutVertically(tween(160, easing = SakinahMotion.EaseOut)) { it / 2 } + fadeOut(tween(140)),
                ) {
                    SakinahFloatingBottomBar(
                        currentRoute = currentRoute,
                        onSelect = { tab ->
                            navController.navigate(tab.route) {
                                popUpTo(SakinahMainTab.HOME.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
            }
        }
    }

    if (showAudioSheet && audioState.activeUrl != null) {
        SakinahAudioPlayerSheet(
            title = audioState.title,
            reciter = audioState.reciter,
            isPlaying = audioState.isPlaying,
            isBuffering = audioState.isBuffering,
            isLocalOffline = audioState.isLocalOffline,
            positionMs = audioState.positionMs,
            durationMs = audioState.durationMs,
            playbackSpeed = audioState.playbackSpeed,
            repeatOne = audioState.repeatOne,
            sleepRemainingSec = audioState.sleepRemainingSec,
            error = audioState.error,
            onDismiss = { showAudioSheet = false },
            onTogglePlayPause = { vm.audioPlayer.togglePlayPause() },
            onSeekTo = { vm.audioPlayer.seekTo(it) },
            onSeekBy = { vm.audioPlayer.seekBy(it) },
            onSelectSpeed = { vm.audioPlayer.setPlaybackSpeed(it) },
            onToggleRepeatOne = { vm.audioPlayer.toggleRepeatOne() },
            onSelectSleepMinutes = { vm.audioPlayer.setSleepTimerMinutes(it) },
            onStop = { vm.audioPlayer.stop() },
        )
    }
}
