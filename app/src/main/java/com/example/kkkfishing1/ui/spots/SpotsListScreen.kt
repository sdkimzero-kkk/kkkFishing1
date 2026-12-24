package com.example.kkkfishing1.ui.spots

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.BuildConfig
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.FishingSpot
import com.example.kkkfishing1.data.model.RestroomGrade
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.SpotType
import com.example.kkkfishing1.domain.GeoDistance
import com.example.kkkfishing1.platform.ExternalLinkActions
import com.example.kkkfishing1.platform.GpsCoordinates
import com.example.kkkfishing1.ui.common.SearchInputField
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream
import com.example.kkkfishing1.ui.theme.WarningAmberBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotsListScreen(
    @StringRes titleResId: Int,
    spots: List<FishingSpot>,
    allowedTypes: Set<SpotType>?,
    favoriteSpotIds: Set<String>,
    userCoordinates: GpsCoordinates? = null,
    isLocatingUser: Boolean = false,
    focusUserToken: Int = 0,
    onRequestLocation: () -> Unit = {},
    onLocationPermissionDenied: () -> Unit = {},
    showBoatFreeBanner: Boolean = false,
    onGoChatClick: () -> Unit = {},
    onToggleFavorite: (String) -> Unit,
    onSpotClick: (FishingSpot) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var selectedRegion by remember { mutableStateOf<SeaRegion?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRadius by remember { mutableStateOf(RadiusFilter.ALL) }
    var layerMode by remember { mutableStateOf(VWorldLayerMode.BASE) }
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

    val filteredWithDistance = remember(spots, allowedTypes, selectedRegion, searchQuery, selectedRadius, userCoordinates) {
        val q = searchQuery.trim()
        val baseList = spots.filter { spot ->
            val typeOk = allowedTypes == null || spot.spotType in allowedTypes
            val regionOk = selectedRegion == null || spot.seaRegion == selectedRegion
            val queryOk = q.isEmpty() ||
                spot.name.contains(q, ignoreCase = true) ||
                spot.address.contains(q, ignoreCase = true) ||
                spot.rawFishText.contains(q, ignoreCase = true)
            typeOk && regionOk && queryOk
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
            val scrollTarget = idx + if (showBoatFreeBanner) 1 else 0
            listState.animateScrollToItem(scrollTarget)
        }
    }
    val mapSpots = remember(filteredWithDistance) { filteredWithDistance.take(300) }

    val apiKey = BuildConfig.VWORLD_API_KEY
    val restroomLabel = stringResource(id = R.string.spot_restroom_label)
    val spotsJson = remember(mapSpots, restroomLabel, context) {
        val gradeLabels = RestroomGrade.entries.associateWith { context.getString(it.labelResId) }
        buildSpotsWithDistanceJson(mapSpots) { spot, distKm ->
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
    val userLocJson = remember(userCoordinates) { buildUserLocationJson(userCoordinates) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = stringResource(id = titleResId))
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(
                            text = stringResource(id = R.string.map_count_label, filteredWithDistance.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.nav_back)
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
            SearchInputField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholderResId = R.string.search_hint_spots,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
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
                FilterChip(
                    selected = selectedRegion == null,
                    onClick = { selectedRegion = null },
                    label = { Text(text = stringResource(id = R.string.spot_filter_all)) }
                )
                listOf(SeaRegion.EAST, SeaRegion.WEST, SeaRegion.SOUTH, SeaRegion.JEJU).forEach { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(text = stringResource(id = region.labelResId)) }
                    )
                }
                if (userCoordinates != null) {
                    RadiusFilter.entries.forEach { r ->
                        FilterChip(
                            selected = selectedRadius == r,
                            onClick = { selectedRadius = r },
                            label = { Text(text = stringResource(id = r.labelResId)) }
                        )
                    }
                }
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
            }

            if (apiKey.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.48f)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    VWorldMapWebView(
                        apiKey = apiKey,
                        layerMode = layerMode,
                        spotsJson = spotsJson,
                        restroomsJson = "[]",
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
                            }
                        }
                    )
                }
            } else {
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
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.52f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showBoatFreeBanner) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SeaNavy),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = stringResource(id = R.string.spot_boat_banner_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SurfaceWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(id = R.string.spot_boat_banner_body),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SurfaceWhite.copy(alpha = 0.88f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onGoChatClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SurfaceWhite,
                                        contentColor = SeaNavy
                                    )
                                ) {
                                    Text(text = stringResource(id = R.string.spot_boat_go_chat))
                                }
                            }
                        }
                    }
                }

                if (listItems.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(id = R.string.spot_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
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
}

@Composable
fun RegionFilterRow(
    selectedRegion: SeaRegion?,
    onSelect: (SeaRegion?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedRegion == null,
            onClick = { onSelect(null) },
            label = { Text(text = stringResource(id = R.string.spot_filter_all)) }
        )
        listOf(SeaRegion.EAST, SeaRegion.WEST, SeaRegion.SOUTH, SeaRegion.JEJU).forEach { region ->
            FilterChip(
                selected = selectedRegion == region,
                onClick = { onSelect(region) },
                label = { Text(text = stringResource(id = region.labelResId)) }
            )
        }
    }
}

@Composable
fun SpotSummaryCard(
    spot: FishingSpot,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    distanceKm: Double? = null,
    isSelected: Boolean = false,
    isExpanded: Boolean = false,
    onToggleExpand: (() -> Unit)? = null
) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = if (isSelected) BorderStroke(1.5.dp, SeaNavy) else null,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spot.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = spot.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = stringResource(
                            id = if (isFavorite) R.string.spot_favorite_remove else R.string.spot_favorite_add
                        ),
                        tint = if (isFavorite) WarningAmberBorder else InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    if (distanceKm != null) {
                        SpotBadge(text = GeoDistance.formatCompact(distanceKm), isAccent = true)
                    }
                    SpotBadge(text = stringResource(id = spot.seaRegion.labelResId), isAccent = distanceKm == null)
                    if (spot.isNationalPark) {
                        SpotBadge(text = stringResource(id = R.string.spot_national_park_badge), isAccent = true)
                    }
                    SpotBadge(text = stringResource(id = spot.cookingPolicy.labelResId))
                    SpotBadge(
                        text = stringResource(
                            id = R.string.spot_restroom_badge,
                            stringResource(id = spot.restroomGrade.labelResId)
                        )
                    )
                }
                if (onToggleExpand != null) {
                    TextButton(onClick = onToggleExpand) {
                        Text(
                            text = stringResource(
                                id = if (isExpanded) R.string.spot_collapse_detail else R.string.spot_expand_detail
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = SeaNavy
                        )
                    }
                }
            }

            if (onToggleExpand != null) {
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HorizontalDivider(color = DividerSand)
                        Text(
                            text = "${stringResource(id = R.string.spot_restroom_label)}: ${stringResource(id = spot.restroomGrade.labelResId)} (${stringResource(id = spot.restroomGrade.descResId)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary
                        )
                        if (spot.phone.isNotBlank()) {
                            Text(
                                text = "${stringResource(id = R.string.spot_phone_label)}: ${spot.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        if (spot.fee.isNotBlank()) {
                            Text(
                                text = "${stringResource(id = R.string.spot_fee_label)}: ${spot.fee}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        if (spot.rawFishText.isNotBlank()) {
                            Text(
                                text = "${stringResource(id = R.string.spot_section_species)}: ${spot.rawFishText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        if (spot.note.isNotBlank()) {
                            Text(
                                text = spot.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        if (spot.nearbyRestrooms.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(id = R.string.spot_section_nearby_restrooms),
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            spot.nearbyRestrooms.forEach { rr ->
                                Text(
                                    text = "• ${rr.name} (${stringResource(id = R.string.spot_distance_meters, rr.distanceMeters)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                        Button(
                            onClick = {
                                ExternalLinkActions.openMapForSpot(
                                    context = context,
                                    latitude = spot.latitude,
                                    longitude = spot.longitude,
                                    label = spot.name
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SeaNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                            Text(text = stringResource(id = R.string.spot_open_map))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotBadge(
    text: String,
    isAccent: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isAccent) SeaNavyLight else WarmCream
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (isAccent) SeaNavy else InkSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
