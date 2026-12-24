package com.example.kkkfishing1.ui.spots

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.kkkfishing1.BuildConfig
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.FishingSpot
import com.example.kkkfishing1.data.model.NearbyRestroom
import com.example.kkkfishing1.data.model.RestroomGrade
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.SpotType
import com.example.kkkfishing1.domain.GeoDistance
import com.example.kkkfishing1.platform.GpsCoordinates
import com.example.kkkfishing1.ui.common.SearchInputField
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream
import org.json.JSONArray
import org.json.JSONObject

internal enum class VWorldLayerMode(val jsValue: String) {
    BASE("base"),
    SATELLITE("satellite")
}

private enum class MapSpotFilter(@param:StringRes val labelResId: Int) {
    ALL(R.string.spot_filter_all),
    SEA(R.string.map_filter_sea),
    FRESHWATER(R.string.map_filter_freshwater),
    BREAKWATER_PARK(R.string.map_filter_breakwater_park)
}

internal enum class RadiusFilter(val km: Double?, @param:StringRes val labelResId: Int) {
    ALL(null, R.string.spot_filter_all),
    KM_5(5.0, R.string.map_radius_5km),
    KM_10(10.0, R.string.map_radius_10km),
    KM_30(30.0, R.string.map_radius_30km)
}

private class MapBridge(
    private val onSpotSelected: (String) -> Unit
) {
    @JavascriptInterface
    fun onSpotClick(spotId: String) {
        onSpotSelected(spotId)
    }
}

internal fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapHubScreen(
    spots: List<FishingSpot>,
    publicRestrooms: List<NearbyRestroom>,
    favoriteSpotIds: Set<String>,
    userCoordinates: GpsCoordinates?,
    isLocatingUser: Boolean,
    focusUserToken: Int,
    onRequestLocation: () -> Unit,
    onLocationPermissionDenied: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSpotClick: (FishingSpot) -> Unit,
    onMapLaunchFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var selectedRegion by remember { mutableStateOf<SeaRegion?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(MapSpotFilter.SEA) }
    var selectedRadius by remember { mutableStateOf(RadiusFilter.ALL) }
    var layerMode by remember { mutableStateOf(VWorldLayerMode.BASE) }
    var showRestrooms by remember { mutableStateOf(true) }
    var isMapLoaded by remember { mutableStateOf(false) }
    var focusedSpot by remember { mutableStateOf<FishingSpot?>(null) }
    var spotFocusToken by remember { mutableStateOf(0) }
    var expandedSpotId by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onRequestLocation() else onLocationPermissionDenied()
    }

    LaunchedEffect(Unit) {
        if (userCoordinates == null && hasLocationPermission(context)) {
            onRequestLocation()
        }
    }

    val filteredWithDistance = remember(spots, selectedRegion, searchQuery, selectedFilter, selectedRadius, userCoordinates) {
        val q = searchQuery.trim()
        val baseList = spots.filter { spot ->
            val regionOk = selectedRegion == null || spot.seaRegion == selectedRegion
            val typeOk = when (selectedFilter) {
                MapSpotFilter.ALL -> true
                MapSpotFilter.SEA -> spot.publicType == "바다" ||
                    spot.spotType == SpotType.BREAKWATER ||
                    spot.spotType == SpotType.BOAT_PORT
                MapSpotFilter.FRESHWATER -> spot.publicType == "저수지" || spot.publicType == "평지"
                MapSpotFilter.BREAKWATER_PARK -> spot.spotType == SpotType.BREAKWATER ||
                    spot.spotType == SpotType.NATIONAL_PARK ||
                    spot.isNationalPark
            }
            val queryOk = q.isEmpty() ||
                spot.name.contains(q, ignoreCase = true) ||
                spot.address.contains(q, ignoreCase = true) ||
                spot.rawFishText.contains(q, ignoreCase = true)
            regionOk && typeOk && queryOk
        }
        val mapped = baseList.map { spot ->
            val dist = userCoordinates?.let {
                GeoDistance.distanceKm(it.latitude, it.longitude, spot.latitude, spot.longitude)
            }
            spot to dist
        }
        val maxKm = selectedRadius.km
        val radiusFiltered = if (maxKm != null && userCoordinates != null) {
            mapped.filter { (_, d) -> d != null && d <= maxKm }
        } else {
            mapped
        }
        if (userCoordinates != null) {
            radiusFiltered.sortedBy { it.second ?: Double.MAX_VALUE }
        } else {
            radiusFiltered
        }
    }

    val filtered = remember(filteredWithDistance) { filteredWithDistance.map { it.first } }
    val listItems = remember(filteredWithDistance, focusedSpot) {
        val top = filteredWithDistance.take(100)
        val focusedId = focusedSpot?.id
        if (focusedId == null || top.any { it.first.id == focusedId }) {
            top
        } else {
            val found = filteredWithDistance.firstOrNull { it.first.id == focusedId }
            if (found != null) listOf(found) + top else top
        }
    }

    LaunchedEffect(spotFocusToken, focusedSpot?.id) {
        val targetId = focusedSpot?.id ?: return@LaunchedEffect
        val idx = listItems.indexOfFirst { it.first.id == targetId }
        if (idx >= 0) {
            listState.animateScrollToItem(idx)
        }
    }

    val apiKey = BuildConfig.VWORLD_API_KEY
    val restroomLabel = stringResource(id = R.string.spot_restroom_label)
    val spotsJson = remember(filteredWithDistance, restroomLabel, context) {
        val gradeLabels = RestroomGrade.entries.associateWith { context.getString(it.labelResId) }
        buildSpotsWithDistanceJson(filteredWithDistance) { spot, distKm ->
            val parts = mutableListOf<String>()
            if (distKm != null) parts.add(GeoDistance.formatCompact(distKm))
            if (spot.publicType.isNotBlank()) parts.add(spot.publicType)
            if (spot.nearbyRestrooms.isNotEmpty()) {
                parts.add("$restroomLabel ${spot.nearbyRestrooms.first().distanceMeters}m")
            } else {
                parts.add("$restroomLabel ${gradeLabels[spot.restroomGrade].orEmpty()}")
            }
            parts.joinToString(" · ")
        }
    }
    val restroomsJson = remember(publicRestrooms, showRestrooms, filtered) {
        if (!showRestrooms) {
            "[]"
        } else {
            val visibleIds = filtered.asSequence().flatMap { it.nearbyRestrooms.asSequence() }.map { it.id }.toSet()
            val list = if (selectedFilter == MapSpotFilter.ALL && selectedRegion == null) {
                publicRestrooms
            } else {
                publicRestrooms.filter { it.id in visibleIds }
            }
            buildRestroomsJson(list)
        }
    }
    val userLocJson = remember(userCoordinates) {
        buildUserLocationJson(userCoordinates)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = stringResource(id = R.string.map_hub_title))
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            text = stringResource(id = R.string.map_count_label, filtered.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = InkPrimary
                )
            )
        },
        containerColor = WarmCream,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                SearchInputField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholderResId = R.string.search_hint_spots
                )
                Spacer(modifier = Modifier.height(6.dp))
                RegionFilterRow(
                    selectedRegion = selectedRegion,
                    onSelect = { selectedRegion = it }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = userCoordinates != null,
                        onClick = {
                            if (hasLocationPermission(context)) {
                                onRequestLocation()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(
                                    id = if (isLocatingUser) R.string.map_locating else R.string.map_my_location
                                )
                            )
                        }
                    )
                    MapSpotFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(text = stringResource(id = filter.labelResId)) }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = layerMode == VWorldLayerMode.BASE,
                        onClick = { layerMode = VWorldLayerMode.BASE },
                        label = { Text(text = stringResource(id = R.string.map_layer_base)) }
                    )
                    FilterChip(
                        selected = layerMode == VWorldLayerMode.SATELLITE,
                        onClick = { layerMode = VWorldLayerMode.SATELLITE },
                        label = { Text(text = stringResource(id = R.string.map_layer_satellite)) }
                    )
                    FilterChip(
                        selected = showRestrooms,
                        onClick = { showRestrooms = !showRestrooms },
                        label = { Text(text = stringResource(id = R.string.map_toggle_restrooms)) }
                    )
                    if (userCoordinates != null) {
                        RadiusFilter.entries.forEach { r ->
                            FilterChip(
                                selected = selectedRadius == r,
                                onClick = { selectedRadius = r },
                                label = { Text(text = stringResource(id = r.labelResId)) }
                            )
                        }
                    }
                }
            }

            if (apiKey.isBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.map_missing_api_key),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    VWorldMapWebView(
                        apiKey = apiKey,
                        layerMode = layerMode,
                        spotsJson = spotsJson,
                        restroomsJson = restroomsJson,
                        userLocJson = userLocJson,
                        focusUserToken = focusUserToken,
                        focusedSpotJson = buildFocusedSpotJson(focusedSpot),
                        spotFocusToken = spotFocusToken,
                        isMapLoaded = isMapLoaded,
                        onMapLoaded = { isMapLoaded = true },
                        onSpotIdClick = { spotId ->
                            val target = spots.firstOrNull { it.id == spotId }
                            if (target != null) {
                                focusedSpot = target
                                spotFocusToken += 1
                                expandedSpotId = target.id
                            } else {
                                onMapLaunchFailed()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(listItems, key = { it.first.id }) { (spot, distKm) ->
                    SpotSummaryCard(
                        spot = spot,
                        distanceKm = distKm,
                        isFavorite = spot.id in favoriteSpotIds,
                        isSelected = focusedSpot?.id == spot.id,
                        isExpanded = expandedSpotId == spot.id,
                        onToggleExpand = {
                            focusedSpot = spot
                            spotFocusToken += 1
                            expandedSpotId = if (expandedSpotId == spot.id) null else spot.id
                        },
                        onToggleFavorite = { onToggleFavorite(spot.id) },
                        onClick = {
                            focusedSpot = spot
                            spotFocusToken += 1
                        }
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun VWorldMapWebView(
    apiKey: String,
    layerMode: VWorldLayerMode,
    spotsJson: String,
    restroomsJson: String,
    userLocJson: String = "null",
    focusUserToken: Int = 0,
    focusedSpotJson: String = "null",
    spotFocusToken: Int = 0,
    isMapLoaded: Boolean,
    onMapLoaded: () -> Unit,
    onSpotIdClick: (String) -> Unit
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = true
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(msg: ConsoleMessage?): Boolean {
                        if (msg != null) {
                            Log.d("VWorldMap", "${msg.messageLevel()}: ${msg.message()} (${msg.sourceId()}:${msg.lineNumber()})")
                        }
                        return super.onConsoleMessage(msg)
                    }
                }
                addJavascriptInterface(
                    MapBridge { spotId ->
                        post { onSpotIdClick(spotId) }
                    },
                    "NaksiinMapBridge"
                )
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        onMapLoaded()
                        pushMapUpdate(view, apiKey, layerMode, spotsJson, restroomsJson, userLocJson, focusUserToken, focusedSpotJson, spotFocusToken)
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                        Log.e("VWorldMap", "Tile/Load error: ${request?.url} -> ${error?.description}")
                    }
                }
                loadUrl("file:///android_asset/vworld_map.html")
            }
        },
        update = { webView ->
            if (isMapLoaded) {
                pushMapUpdate(webView, apiKey, layerMode, spotsJson, restroomsJson, userLocJson, focusUserToken, focusedSpotJson, spotFocusToken)
            }
        }
    )
}

private fun pushMapUpdate(
    webView: WebView?,
    apiKey: String,
    layerMode: VWorldLayerMode,
    spotsJson: String,
    restroomsJson: String,
    userLocJson: String,
    focusUserToken: Int,
    focusedSpotJson: String,
    spotFocusToken: Int
) {
    val quotedKey = JSONObject.quote(apiKey)
    val quotedMode = JSONObject.quote(layerMode.jsValue)
    webView?.evaluateJavascript(
        "window.updateNaksiinMap && window.updateNaksiinMap($quotedKey, $quotedMode, $spotsJson, $restroomsJson, $userLocJson, $focusUserToken, $focusedSpotJson, $spotFocusToken);",
        null
    )
}

internal fun buildSpotsWithDistanceJson(
    spots: List<Pair<FishingSpot, Double?>>,
    metaBuilder: (FishingSpot, Double?) -> String
): String {
    val array = JSONArray()
    spots.forEach { (spot, distKm) ->
        val obj = JSONObject()
        obj.put("id", spot.id)
        obj.put("name", spot.name)
        obj.put("lat", spot.latitude)
        obj.put("lng", spot.longitude)
        obj.put("isNationalPark", spot.isNationalPark)
        obj.put("isFreshwater", spot.publicType == "저수지" || spot.publicType == "평지")
        obj.put("meta", metaBuilder(spot, distKm))
        array.put(obj)
    }
    return array.toString()
}

internal fun buildRestroomsJson(restrooms: List<NearbyRestroom>): String {
    val array = JSONArray()
    restrooms.forEach { rr ->
        val obj = JSONObject()
        obj.put("id", rr.id)
        obj.put("name", rr.name)
        obj.put("addr", rr.address)
        obj.put("lat", rr.latitude)
        obj.put("lng", rr.longitude)
        array.put(obj)
    }
    return array.toString()
}

internal fun buildUserLocationJson(coords: GpsCoordinates?): String {
    if (coords == null) return "null"
    return JSONObject()
        .put("lat", coords.latitude)
        .put("lng", coords.longitude)
        .toString()
}

internal fun buildFocusedSpotJson(spot: FishingSpot?): String {
    if (spot == null) return "null"
    return JSONObject()
        .put("id", spot.id)
        .put("name", spot.name)
        .put("lat", spot.latitude)
        .put("lng", spot.longitude)
        .toString()
}
