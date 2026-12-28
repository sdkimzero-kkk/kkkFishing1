package com.example.kkkfishing1.ui

import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.local.MarineCatalog
import com.example.kkkfishing1.data.local.PublicSpotLoader
import com.example.kkkfishing1.data.local.SpotCatalog
import com.example.kkkfishing1.data.remote.KhoaMarineApi
import com.example.kkkfishing1.data.remote.KmaWeatherApi
import com.example.kkkfishing1.domain.GeoDistance
import com.example.kkkfishing1.domain.TideCalculator
import com.example.kkkfishing1.ui.home.HomeQuickMarineInfo
import com.example.kkkfishing1.ui.spots.hasLocationPermission
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.kkkfishing1.data.model.BoardType
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.data.model.SpotType
import com.example.kkkfishing1.ui.marine.FishingSafetyScreen
import com.example.kkkfishing1.ui.marine.MarineWebViewScreen
import com.example.kkkfishing1.ui.marine.SeaCctvScreen
import com.example.kkkfishing1.ui.marine.WeatherTideScreen
import com.example.kkkfishing1.ui.marine.WindyWeatherScreen
import com.example.kkkfishing1.ui.spots.FavoritesScreen
import com.example.kkkfishing1.ui.spots.MapHubScreen
import com.example.kkkfishing1.ui.spots.PaidFishingScreen
import com.example.kkkfishing1.ui.spots.SpotDetailScreen
import com.example.kkkfishing1.ui.spots.SpotsListScreen
import com.example.kkkfishing1.ui.spots.SpotsPromoViewModel
import com.example.kkkfishing1.ui.spots.YoutubePromoScreen
import com.example.kkkfishing1.di.AppContainer
import com.example.kkkfishing1.domain.SplashPolicy
import com.example.kkkfishing1.domain.SplashStage
import com.example.kkkfishing1.ui.auth.AuthViewModel
import com.example.kkkfishing1.ui.auth.LoginScreen
import com.example.kkkfishing1.ui.auth.ProfileScreen
import com.example.kkkfishing1.ui.auth.SignUpScreen
import com.example.kkkfishing1.ui.common.ComingSoonScreen
import com.example.kkkfishing1.ui.community.CatchPhotoFeedScreen
import com.example.kkkfishing1.ui.community.ChatFeedScreen
import com.example.kkkfishing1.ui.community.CommunityViewModel
import com.example.kkkfishing1.ui.community.MyLogScreen
import com.example.kkkfishing1.ui.community.PostComposerScreen
import com.example.kkkfishing1.ui.community.PostDetailScreen
import com.example.kkkfishing1.ui.home.HomeScreen
import com.example.kkkfishing1.ui.home.HomeViewModel
import com.example.kkkfishing1.ui.home.SosGuideDialog
import com.example.kkkfishing1.ui.navigation.AppRoute
import com.example.kkkfishing1.ui.navigation.BottomTab
import com.example.kkkfishing1.ui.navigation.HomeMenuCatalog
import com.example.kkkfishing1.ui.navigation.HomeMenuId
import com.example.kkkfishing1.ui.splash.NaksiinSplashOverlay
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FishingApp(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.provideFactory(appContainer.gpsLocationProvider)
    )
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(
            authRepository = appContainer.authRepository,
            authPreferences = appContainer.authPreferences
        )
    )
    val communityViewModel: CommunityViewModel = viewModel(
        factory = CommunityViewModel.provideFactory(
            repository = appContainer.communityRepository,
            photoLocationExtractor = appContainer.photoLocationExtractor
        )
    )
    val spotsPromoViewModel: SpotsPromoViewModel = viewModel(
        factory = SpotsPromoViewModel.provideFactory(
            appContext = context.applicationContext,
            promoRepository = appContainer.promoRepository,
            favoritesPreferences = appContainer.favoritesPreferences,
            gpsLocationProvider = appContainer.gpsLocationProvider
        )
    )

    val sosState by homeViewModel.sosState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val feedState by communityViewModel.feedState.collectAsStateWithLifecycle()
    val detailState by communityViewModel.detailState.collectAsStateWithLifecycle()
    val composerState by communityViewModel.composerState.collectAsStateWithLifecycle()
    val spotsState by spotsPromoViewModel.uiState.collectAsStateWithLifecycle()
    var pendingChatCategory by remember { mutableStateOf<PostCategory?>(null) }
    var homeMarineInfo by remember { mutableStateOf<HomeQuickMarineInfo?>(null) }

    LaunchedEffect(Unit) {
        if (spotsState.userCoordinates == null && hasLocationPermission(context)) {
            spotsPromoViewModel.requestCurrentLocation(focusMap = false)
        }
    }

    LaunchedEffect(spotsState.userCoordinates) {
        val c = spotsState.userCoordinates
        val station = if (c != null && c.latitude in 32.0..39.5 && c.longitude in 124.0..132.5) {
            MarineCatalog.tideStations.minByOrNull {
                GeoDistance.distanceKm(c.latitude, c.longitude, it.latitude, it.longitude)
            } ?: MarineCatalog.tideStations.first()
        } else {
            MarineCatalog.tideStations.first()
        }

        val today = LocalDate.now()
        val calc = TideCalculator.calculate(station, today)
        val nowHhMm = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.US))
        val fallbackNext = calc.events.firstOrNull { it.timeText >= nowHhMm } ?: calc.events.firstOrNull()

        val regionLabel = context.getString(station.seaRegion.labelResId)
        homeMarineInfo = HomeQuickMarineInfo(
            stationName = station.name,
            regionLabel = regionLabel,
            isLoading = KhoaMarineApi.hasApiKey(),
            mulLabel = calc.mulLabel,
            nextTideTime = fallbackNext?.timeText,
            isNextTideHigh = fallbackNext?.isHighTide ?: true
        )

        if (KhoaMarineApi.hasApiKey()) {
            val obsResult = KhoaMarineApi.fetchRecentObservation(station.obsCode)
            val obs = obsResult.getOrNull()
            if (obsResult.isFailure) {
                android.util.Log.e("KhoaApi", "dtRecent failed for ${station.obsCode}", obsResult.exceptionOrNull())
            }
            val liveTidesResult = KhoaMarineApi.fetchTideForecast(
                obsCode = station.obsCode,
                reqDateYyyyMmDd = today.format(DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US))
            )
            val liveTides = liveTidesResult.getOrNull().orEmpty()
            if (liveTidesResult.isFailure) {
                android.util.Log.e("KhoaApi", "tideFcst failed for ${station.obsCode}", liveTidesResult.exceptionOrNull())
            }
            val liveNext = liveTides.firstOrNull { it.timeText >= nowHhMm } ?: liveTides.firstOrNull() ?: fallbackNext

            val water = obs?.waterTempC
            val air = obs?.airTempC
            val kma = KmaWeatherApi.fetchCurrentWeather(station.latitude, station.longitude).getOrNull()
            homeMarineInfo = HomeQuickMarineInfo(
                stationName = obs?.stationName?.takeIf { it.isNotBlank() } ?: station.name,
                regionLabel = regionLabel,
                skyLabel = kma?.skyLabel,
                observedAt = obs?.observedAt?.takeIf { it.isNotBlank() } ?: kma?.baseTimeLabel,
                isLoading = false,
                windValue = obs?.windSpeedMs?.let { "${it}m/s" } ?: kma?.windSpeedMs?.let { "${it}m/s" },
                tempValue = when {
                    water != null -> "${water}°C"
                    air != null -> "${air}°C"
                    kma?.tempC != null -> "${kma.tempC}°C"
                    else -> null
                },
                isWaterTemp = water != null,
                mulLabel = calc.mulLabel,
                nextTideTime = liveNext?.timeText,
                isNextTideHigh = liveNext?.isHighTide ?: true
            )
        }
    }

    var splashStage by remember { mutableStateOf(SplashStage.INITIAL) }
    var splashRetryCount by remember { mutableStateOf(0) }
    var forceProceedFromSplash by remember { mutableStateOf(false) }

    LaunchedEffect(splashRetryCount, forceProceedFromSplash) {
        if (splashStage == SplashStage.FINISHED) return@LaunchedEffect
        val startMs = System.currentTimeMillis()
        while (splashStage != SplashStage.FINISHED) {
            val elapsedMs = System.currentTimeMillis() - startMs
            val isReady = !feedState.isLoading || forceProceedFromSplash
            val nextStage = SplashPolicy.evaluate(
                elapsedMs = elapsedMs,
                isBootstrapReady = isReady
            )
            splashStage = nextStage
            if (nextStage == SplashStage.FINISHED) break
            delay(100L)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val bottomTabRoutes = remember { BottomTab.entries.map { it.route }.toSet() }
    val showBottomBar = currentRoute == null || currentRoute in bottomTabRoutes

    val view = LocalView.current
    val isDarkSystem = isSystemInDarkTheme()
    val useLightStatusBarIcons = when {
        splashStage != SplashStage.FINISHED -> !isDarkSystem
        currentRoute == null || currentRoute == AppRoute.HOME -> false
        else -> true
    }
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
            useLightStatusBarIcons
    }

    LaunchedEffect(sosState.remainingTapsHint) {
        val remaining = sosState.remainingTapsHint ?: return@LaunchedEffect
        val message = context.getString(R.string.sos_tap_remaining, remaining)
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
            message = message,
            duration = SnackbarDuration.Short
        )
        homeViewModel.consumeTapHint()
    }

    LaunchedEffect(spotsState.errorMessageResId, spotsState.infoMessageResId) {
        val msgRes = spotsState.errorMessageResId ?: spotsState.infoMessageResId ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
            message = context.getString(msgRes),
            duration = SnackbarDuration.Short
        )
        spotsPromoViewModel.clearMessages()
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToHomeAfterAuth() {
        navController.navigate(AppRoute.HOME) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    fun showWelcomeSnackbar(nickname: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = context.getString(R.string.auth_welcome_snackbar, nickname),
                duration = SnackbarDuration.Short
            )
        }
    }

    var pendingGoogleKeepLoggedIn by remember { mutableStateOf(true) }
    var pendingGoogleOnSignedIn by remember { mutableStateOf<(() -> Unit)?>(null) }

    val legacyGoogleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        val result = appContainer.googleSignInHelper.parseLegacySignInResult(activityResult.data)
        val callback = pendingGoogleOnSignedIn ?: {}
        pendingGoogleOnSignedIn = null
        authViewModel.handleGoogleSignInResult(
            result = result,
            keepLoggedIn = pendingGoogleKeepLoggedIn,
            onSuccess = {
                authViewModel.uiState.value.currentUser?.nickname?.let(::showWelcomeSnackbar)
                callback()
            }
        )
    }

    fun launchGoogleSignIn(keepLoggedIn: Boolean = true, onSignedIn: () -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val legacyIntent = appContainer.googleSignInHelper.createLegacySignInIntent(context)
            if (legacyIntent != null) {
                pendingGoogleKeepLoggedIn = keepLoggedIn
                pendingGoogleOnSignedIn = onSignedIn
                legacyGoogleSignInLauncher.launch(legacyIntent)
                return
            }
        }
        coroutineScope.launch {
            val result = appContainer.googleSignInHelper.requestGoogleIdToken(context)
            if (result is com.example.kkkfishing1.platform.GoogleSignInResult.NoCredential) {
                val legacyIntent = appContainer.googleSignInHelper.createLegacySignInIntent(context)
                if (legacyIntent != null) {
                    pendingGoogleKeepLoggedIn = keepLoggedIn
                    pendingGoogleOnSignedIn = onSignedIn
                    legacyGoogleSignInLauncher.launch(legacyIntent)
                    return@launch
                }
            }
            authViewModel.handleGoogleSignInResult(
                result = result,
                keepLoggedIn = keepLoggedIn,
                onSuccess = {
                    authViewModel.uiState.value.currentUser?.nickname?.let(::showWelcomeSnackbar)
                    onSignedIn()
                }
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = SurfaceWhite) {
                    BottomTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route ||
                            (currentRoute == null && tab == BottomTab.HOME)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = bottomTabIcon(tab, selected),
                                    contentDescription = stringResource(id = tab.labelResId)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(id = tab.labelResId),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SeaNavy,
                                selectedTextColor = SeaNavy,
                                indicatorColor = SeaNavyLight,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(AppRoute.HOME) {
                HomeScreen(
                    currentUser = authUiState.currentUser,
                    recentPosts = feedState.recentHomePosts,
                    quickMarineInfo = homeMarineInfo,
                    onSosClick = homeViewModel::onSosButtonClicked,
                    onProfileBadgeClick = { navigateToTab(AppRoute.PROFILE) },
                    onMenuClick = { item ->
                        when (item.id) {
                            HomeMenuId.CHAT_ROOM -> {
                                pendingChatCategory = null
                                navigateToTab(AppRoute.CHAT)
                            }
                            HomeMenuId.ECO_CLEANUP -> {
                                pendingChatCategory = PostCategory.ECO_CLEANUP
                                navigateToTab(AppRoute.CHAT)
                            }
                            HomeMenuId.CATCH_PHOTOS -> {
                                navController.navigate(AppRoute.CATCH_PHOTOS)
                            }
                            HomeMenuId.MY_LOG -> {
                                navController.navigate(AppRoute.MY_LOG)
                            }
                            HomeMenuId.FISHING_POINTS -> {
                                navController.navigate(AppRoute.FISHING_POINTS)
                            }
                            HomeMenuId.BREAKWATER_INFO -> {
                                navController.navigate(AppRoute.BREAKWATER_INFO)
                            }
                            HomeMenuId.BOAT_FISHING -> {
                                navController.navigate(AppRoute.BOAT_FISHING)
                            }
                            HomeMenuId.PAID_FISHING -> {
                                navController.navigate(AppRoute.PAID_FISHING)
                            }
                            HomeMenuId.YOUTUBE_PROMO -> {
                                navController.navigate(AppRoute.YOUTUBE_PROMO)
                            }
                            HomeMenuId.WINDY -> {
                                navController.navigate(AppRoute.WINDY_WEATHER)
                            }
                            HomeMenuId.MARINE_WEATHER,
                            HomeMenuId.TIDE_INFO,
                            HomeMenuId.WEATHER_TIDE -> {
                                navController.navigate(AppRoute.WEATHER_TIDE)
                            }
                            HomeMenuId.SEA_CCTV -> {
                                navController.navigate(AppRoute.SEA_CCTV)
                            }
                            HomeMenuId.FISHING_SAFETY -> {
                                navController.navigate(AppRoute.FISHING_SAFETY)
                            }
                        }
                    },
                    onRecentPostClick = { post ->
                        navController.navigate(AppRoute.postDetail(post.postId))
                    },
                    onGoChatClick = {
                        pendingChatCategory = null
                        navigateToTab(AppRoute.CHAT)
                    }
                )
            }

            composable(AppRoute.MAP) {
                LaunchedEffect(Unit) { spotsPromoViewModel.ensureSpotsLoaded() }
                MapHubScreen(
                    spots = spotsState.spots,
                    publicRestrooms = spotsState.publicRestrooms,
                    favoriteSpotIds = spotsState.favoriteSpotIds,
                    userCoordinates = spotsState.userCoordinates,
                    isLocatingUser = spotsState.isLocatingUser,
                    focusUserToken = spotsState.focusUserToken,
                    onRequestLocation = { spotsPromoViewModel.requestCurrentLocation(focusMap = true) },
                    onLocationPermissionDenied = spotsPromoViewModel::onLocationPermissionDenied,
                    onToggleFavorite = spotsPromoViewModel::toggleFavorite,
                    onSpotClick = { spot ->
                        navController.navigate(AppRoute.spotDetail(spot.id))
                    },
                    onMapLaunchFailed = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.spot_map_failed))
                        }
                    }
                )
            }

            composable(AppRoute.FISHING_POINTS) {
                LaunchedEffect(Unit) { spotsPromoViewModel.ensureSpotsLoaded() }
                SpotsListScreen(
                    titleResId = R.string.menu_fishing_points,
                    spots = spotsState.spots,
                    allowedTypes = null,
                    favoriteSpotIds = spotsState.favoriteSpotIds,
                    userCoordinates = spotsState.userCoordinates,
                    isLocatingUser = spotsState.isLocatingUser,
                    focusUserToken = spotsState.focusUserToken,
                    onRequestLocation = { spotsPromoViewModel.requestCurrentLocation(focusMap = true) },
                    onLocationPermissionDenied = spotsPromoViewModel::onLocationPermissionDenied,
                    onToggleFavorite = spotsPromoViewModel::toggleFavorite,
                    onSpotClick = { spot ->
                        navController.navigate(AppRoute.spotDetail(spot.id))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.BREAKWATER_INFO) {
                LaunchedEffect(Unit) { spotsPromoViewModel.ensureSpotsLoaded() }
                SpotsListScreen(
                    titleResId = R.string.menu_breakwater_info,
                    spots = spotsState.spots,
                    allowedTypes = setOf(SpotType.BREAKWATER, SpotType.NATIONAL_PARK),
                    favoriteSpotIds = spotsState.favoriteSpotIds,
                    userCoordinates = spotsState.userCoordinates,
                    isLocatingUser = spotsState.isLocatingUser,
                    focusUserToken = spotsState.focusUserToken,
                    onRequestLocation = { spotsPromoViewModel.requestCurrentLocation(focusMap = true) },
                    onLocationPermissionDenied = spotsPromoViewModel::onLocationPermissionDenied,
                    onToggleFavorite = spotsPromoViewModel::toggleFavorite,
                    onSpotClick = { spot ->
                        navController.navigate(AppRoute.spotDetail(spot.id))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.BOAT_FISHING) {
                LaunchedEffect(Unit) { spotsPromoViewModel.ensureSpotsLoaded() }
                SpotsListScreen(
                    titleResId = R.string.menu_boat_fishing,
                    spots = spotsState.spots,
                    allowedTypes = setOf(SpotType.BOAT_PORT),
                    favoriteSpotIds = spotsState.favoriteSpotIds,
                    userCoordinates = spotsState.userCoordinates,
                    isLocatingUser = spotsState.isLocatingUser,
                    focusUserToken = spotsState.focusUserToken,
                    onRequestLocation = { spotsPromoViewModel.requestCurrentLocation(focusMap = true) },
                    onLocationPermissionDenied = spotsPromoViewModel::onLocationPermissionDenied,
                    showBoatFreeBanner = true,
                    onGoChatClick = {
                        pendingChatCategory = null
                        navigateToTab(AppRoute.CHAT)
                    },
                    onToggleFavorite = spotsPromoViewModel::toggleFavorite,
                    onSpotClick = { spot ->
                        navController.navigate(AppRoute.spotDetail(spot.id))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.SPOT_DETAIL_PATTERN,
                arguments = listOf(navArgument("spotId") { type = NavType.StringType })
            ) { entry ->
                val spot = PublicSpotLoader.findSpotById(entry.arguments?.getString("spotId"))
                if (spot != null) {
                    SpotDetailScreen(
                        spot = spot,
                        isFavorite = spot.id in spotsState.favoriteSpotIds,
                        onToggleFavorite = { spotsPromoViewModel.toggleFavorite(spot.id) },
                        onMapLaunchFailed = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(context.getString(R.string.spot_map_failed))
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            composable(AppRoute.PAID_FISHING) {
                LaunchedEffect(Unit) { spotsPromoViewModel.ensurePaidCatchesLoaded() }
                PaidFishingScreen(
                    currentUser = authUiState.currentUser,
                    reports = spotsState.paidCatches,
                    isLoading = spotsState.isLoadingPaidCatches,
                    isSubmitting = spotsState.isSubmitting,
                    onSubmitReport = spotsPromoViewModel::submitPaidCatch,
                    onDeleteReport = spotsPromoViewModel::deletePaidCatch,
                    onNavigateToLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.YOUTUBE_PROMO) {
                LaunchedEffect(Unit) { spotsPromoViewModel.ensureYoutubePromosLoaded() }
                YoutubePromoScreen(
                    currentUser = authUiState.currentUser,
                    promos = spotsState.youtubePromos,
                    isLoading = spotsState.isLoadingYoutubePromos,
                    isSubmitting = spotsState.isSubmitting,
                    onSubmitPromo = spotsPromoViewModel::submitYoutubePromo,
                    onDeletePromo = spotsPromoViewModel::deleteYoutubePromo,
                    onOpenFailed = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.youtube_open_failed))
                        }
                    },
                    onNavigateToLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.WINDY_WEATHER) {
                WindyWeatherScreen(
                    userCoordinates = spotsState.userCoordinates,
                    onOpenFailed = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.windy_open_failed))
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.WEATHER_TIDE) {
                WeatherTideScreen(
                    userCoordinates = spotsState.userCoordinates,
                    onOpenWindyClick = { navController.navigate(AppRoute.WINDY_WEATHER) },
                    onOpenFailed = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.windy_open_failed))
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.SEA_CCTV) {
                SeaCctvScreen(
                    userCoordinates = spotsState.userCoordinates,
                    onOpenInAppWeb = { title, url ->
                        navController.navigate(AppRoute.marineWeb(title, url))
                    },
                    onOpenFailed = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.cctv_open_failed))
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = AppRoute.MARINE_WEB_PATTERN,
                arguments = listOf(
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("url") { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                val rawTitle = entry.arguments?.getString("title").orEmpty()
                val rawUrl = entry.arguments?.getString("url").orEmpty()
                val title = runCatching { java.net.URLDecoder.decode(rawTitle, "UTF-8") }.getOrDefault(rawTitle)
                val url = runCatching { java.net.URLDecoder.decode(rawUrl, "UTF-8") }.getOrDefault(rawUrl)
                MarineWebViewScreen(
                    title = title,
                    url = url,
                    onOpenExternalFailed = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.cctv_open_failed))
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.FISHING_SAFETY) {
                FishingSafetyScreen(
                    onActionFeedback = { msgRes, arg ->
                        val text = if (arg != null) {
                            context.getString(msgRes, arg)
                        } else {
                            context.getString(msgRes)
                        }
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(text)
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(AppRoute.CHAT) {
                ChatFeedScreen(
                    feedState = feedState,
                    initialCategoryFilter = pendingChatCategory,
                    isSignedIn = authUiState.currentUser != null,
                    onPostClick = { post ->
                        navController.navigate(AppRoute.postDetail(post.postId))
                    },
                    onWriteClick = { category ->
                        communityViewModel.clearComposerError()
                        navController.navigate(
                            AppRoute.postCompose(
                                boardType = BoardType.CHAT.firestoreValue,
                                category = category.firestoreValue
                            )
                        )
                    },
                    onRequireLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    }
                )
            }

            composable(AppRoute.CATCH_PHOTOS) {
                CatchPhotoFeedScreen(
                    feedState = feedState,
                    isSignedIn = authUiState.currentUser != null,
                    onBackClick = { navController.popBackStack() },
                    onPostClick = { post ->
                        navController.navigate(AppRoute.postDetail(post.postId))
                    },
                    onUploadClick = {
                        communityViewModel.clearComposerError()
                        navController.navigate(
                            AppRoute.postCompose(
                                boardType = BoardType.CATCH_PHOTO.firestoreValue,
                                category = PostCategory.CATCH_PHOTO.firestoreValue
                            )
                        )
                    },
                    onRequireLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    }
                )
            }

            composable(AppRoute.MY_LOG) {
                MyLogScreen(
                    currentUser = authUiState.currentUser,
                    feedState = feedState,
                    onBackClick = { navController.popBackStack() },
                    onGoLoginClick = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    },
                    onPostClick = { post ->
                        navController.navigate(AppRoute.postDetail(post.postId))
                    }
                )
            }

            composable(
                route = AppRoute.POST_DETAIL_PATTERN,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) { entry ->
                val postId = entry.arguments?.getString("postId").orEmpty()
                LaunchedEffect(postId) {
                    if (postId.isNotBlank()) {
                        communityViewModel.loadPostDetail(postId)
                    }
                }
                PostDetailScreen(
                    detailState = detailState,
                    currentUser = authUiState.currentUser,
                    onBackClick = { navController.popBackStack() },
                    onAddComment = { commentBody, onCleared ->
                        val user = authUiState.currentUser ?: return@PostDetailScreen
                        communityViewModel.addComment(
                            postId = postId,
                            author = user,
                            content = commentBody,
                            onSuccess = onCleared
                        )
                    },
                    onDeletePost = { targetPost ->
                        communityViewModel.deletePost(targetPost) {
                            navController.popBackStack()
                        }
                    },
                    onDeleteComment = { commentId ->
                        communityViewModel.deleteComment(postId = postId, commentId = commentId)
                    },
                    onRequireLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    },
                    onClearError = communityViewModel::clearDetailError
                )
            }

            composable(
                route = AppRoute.POST_COMPOSE_PATTERN,
                arguments = listOf(
                    navArgument("boardType") { type = NavType.StringType },
                    navArgument("category") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                val boardType = BoardType.fromFirestore(entry.arguments?.getString("boardType"))
                val initialCategory = PostCategory.fromFirestore(entry.arguments?.getString("category"))
                PostComposerScreen(
                    boardType = boardType,
                    initialCategory = initialCategory,
                    composerState = composerState,
                    onBackClick = { navController.popBackStack() },
                    onExtractLocationFromPhotos = communityViewModel::extractLocationFromPhotos,
                    onSubmit = { category, title, content, seaRegion, locationName, fishSpecies, photoUris ->
                        val author = authUiState.currentUser ?: return@PostComposerScreen
                        communityViewModel.createPost(
                            boardType = boardType,
                            category = category,
                            author = author,
                            title = title,
                            content = content,
                            seaRegion = seaRegion,
                            locationName = locationName,
                            fishSpecies = fishSpecies,
                            photoUris = photoUris
                        ) {
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = context.getString(R.string.composer_posted_snackbar),
                                    duration = SnackbarDuration.Short
                                )
                            }
                            navController.popBackStack()
                        }
                    },
                    onClearError = communityViewModel::clearComposerError
                )
            }

            composable(AppRoute.FAVORITES) {
                FavoritesScreen(
                    spots = spotsState.spots,
                    favoriteSpotIds = spotsState.favoriteSpotIds,
                    onToggleFavorite = spotsPromoViewModel::toggleFavorite,
                    onSpotClick = { spot ->
                        navController.navigate(AppRoute.spotDetail(spot.id))
                    },
                    onExploreSpotsClick = {
                        navController.navigate(AppRoute.BREAKWATER_INFO)
                    }
                )
            }

            composable(AppRoute.PROFILE) {
                ProfileScreen(
                    uiState = authUiState,
                    onNavigateToLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN)
                    },
                    onNavigateToSignUp = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.SIGN_UP)
                    },
                    onGoogleSignInClick = { launchGoogleSignIn(onSignedIn = ::navigateToHomeAfterAuth) },
                    onSignOutConfirm = authViewModel::signOut
                )
            }

            composable(AppRoute.LOGIN) {
                LoginScreen(
                    uiState = authUiState,
                    onBackClick = { navController.popBackStack() },
                    onEmailLoginSubmit = { email, password, keepLoggedIn, saveEmail ->
                        authViewModel.signInWithEmail(
                            email = email,
                            password = password,
                            keepLoggedIn = keepLoggedIn,
                            saveEmail = saveEmail
                        ) {
                            authViewModel.uiState.value.currentUser?.nickname?.let(::showWelcomeSnackbar)
                            navigateToHomeAfterAuth()
                        }
                    },
                    onGoogleSignInClick = { keepLoggedIn ->
                        launchGoogleSignIn(
                            keepLoggedIn = keepLoggedIn,
                            onSignedIn = ::navigateToHomeAfterAuth
                        )
                    },
                    onPasswordResetSubmit = authViewModel::sendPasswordReset,
                    onNavigateToSignUp = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.SIGN_UP) {
                            popUpTo(AppRoute.LOGIN) { inclusive = true }
                        }
                    },
                    onClearMessages = authViewModel::clearMessages
                )
            }

            composable(AppRoute.SIGN_UP) {
                SignUpScreen(
                    uiState = authUiState,
                    onBackClick = { navController.popBackStack() },
                    onSignUpSubmit = { nickname, email, password, confirmPassword ->
                        authViewModel.signUpWithEmail(
                            nickname = nickname,
                            email = email,
                            password = password,
                            confirmPassword = confirmPassword
                        ) {
                            authViewModel.uiState.value.currentUser?.nickname?.let(::showWelcomeSnackbar)
                            navigateToHomeAfterAuth()
                        }
                    },
                    onGoogleSignInClick = {
                        launchGoogleSignIn(onSignedIn = ::navigateToHomeAfterAuth)
                    },
                    onNavigateToLogin = {
                        authViewModel.clearMessages()
                        navController.navigate(AppRoute.LOGIN) {
                            popUpTo(AppRoute.SIGN_UP) { inclusive = true }
                        }
                    },
                    onClearMessages = authViewModel::clearMessages
                )
            }

            composable(
                route = AppRoute.COMING_SOON_PATTERN,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menuId = entry.arguments?.getString("menuId")
                val titleResId = HomeMenuCatalog.resolveTitleResId(menuId)
                ComingSoonScreen(
                    titleResId = titleResId,
                    showBackButton = true,
                    onBackClick = { navController.popBackStack() },
                    onGoHomeClick = { navigateToTab(AppRoute.HOME) }
                )
            }
        }
    }

    if (sosState.isDialogVisible) {
        SosGuideDialog(
            state = sosState,
            onRequestGps = homeViewModel::fetchCurrentGpsCoordinates,
            onPermissionDenied = homeViewModel::onLocationPermissionDenied,
            onActionFeedback = homeViewModel::reportActionFeedback,
            onDismiss = homeViewModel::dismissSosDialog
        )
    }

        NaksiinSplashOverlay(
            stage = splashStage,
            onRetryClick = {
                splashRetryCount += 1
                forceProceedFromSplash = true
                splashStage = SplashStage.INITIAL
            }
        )
    }
}

private fun bottomTabIcon(tab: BottomTab, selected: Boolean) = when (tab) {
    BottomTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    BottomTab.MAP -> Icons.Outlined.LocationOn
    BottomTab.CHAT -> Icons.Outlined.ChatBubbleOutline
    BottomTab.FAVORITES -> Icons.Outlined.StarBorder
    BottomTab.PROFILE -> Icons.Outlined.PersonOutline
}
