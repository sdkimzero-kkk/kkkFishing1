package com.example.kkkfishing1.ui.marine

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.local.MarineCatalog
import com.example.kkkfishing1.data.local.SeaCctvStation
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.remote.KhoaMarineApi
import com.example.kkkfishing1.data.remote.LiveCctvItem
import com.example.kkkfishing1.domain.GeoDistance
import com.example.kkkfishing1.platform.GpsCoordinates
import com.example.kkkfishing1.ui.common.SearchInputField
import com.example.kkkfishing1.ui.spots.RegionFilterRow
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyDark
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SosRed
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeaCctvScreen(
    userCoordinates: GpsCoordinates?,
    onOpenInAppWeb: (title: String, url: String) -> Unit,
    onOpenFailed: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedRegion by remember { mutableStateOf<SeaRegion?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var liveItems by remember { mutableStateOf<List<LiveCctvItem>>(emptyList()) }
    var isLoadingLive by remember { mutableStateOf(false) }
    var refreshToken by remember { mutableStateOf(0) }
    var activeEmbedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(refreshToken) {
        if (!KhoaMarineApi.hasApiKey()) return@LaunchedEffect
        isLoadingLive = true
        KhoaMarineApi.fetchLatestSeafogCctv()
            .onSuccess { liveItems = it }
        isLoadingLive = false
    }

    val filteredLiveItems = remember(liveItems, selectedRegion, searchQuery) {
        val q = searchQuery.trim()
        liveItems.filter { live ->
            val regionOk = selectedRegion == null || inferRegionForHarbor(live.stationName) == selectedRegion
            val queryOk = q.isEmpty() || live.stationName.contains(q, ignoreCase = true)
            regionOk && queryOk
        }
    }

    val items = remember(selectedRegion, searchQuery, userCoordinates) {
        val q = searchQuery.trim()
        val base = MarineCatalog.liveCamLinks.filter { st ->
            val regionOk = selectedRegion == null || st.seaRegion == selectedRegion
            val queryOk = q.isEmpty() ||
                st.name.contains(q, ignoreCase = true) ||
                st.area.contains(q, ignoreCase = true)
            regionOk && queryOk
        }
        val mapped = base.map { station ->
            val dist = userCoordinates?.let {
                GeoDistance.distanceKm(it.latitude, it.longitude, station.latitude, station.longitude)
            }
            station to dist
        }
        if (userCoordinates != null) {
            mapped.sortedBy { it.second ?: Double.MAX_VALUE }
        } else {
            mapped
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.cctv_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.nav_back)
                        )
                    }
                },
                actions = {
                    if (KhoaMarineApi.hasApiKey()) {
                        IconButton(onClick = { refreshToken += 1 }) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(id = R.string.community_refresh)
                            )
                        }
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SearchInputField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholderResId = R.string.search_hint_cctv
                )
                Spacer(modifier = Modifier.height(8.dp))
                RegionFilterRow(
                    selectedRegion = selectedRegion,
                    onSelect = { selectedRegion = it }
                )
            }

            if (KhoaMarineApi.hasApiKey()) {
                item {
                    Text(
                        text = stringResource(id = R.string.cctv_live_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isLoadingLive && liveItems.isEmpty()) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = stringResource(id = R.string.cctv_live_loading),
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                } else if (filteredLiveItems.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(
                                id = if (liveItems.isEmpty()) R.string.cctv_live_empty else R.string.search_empty_result
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                } else {
                    items(filteredLiveItems, key = { "live_${it.stationName}" }) { live ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = live.stationName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = live.capturedAt,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepTeal
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = live.imageUrl,
                                    contentDescription = live.stationName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.cctv_portal_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(id = R.string.cctv_banner_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            items(items, key = { it.first.id }) { (station, distKm) ->
                YoutubeLiveEmbedCard(
                    station = station,
                    distanceKm = distKm,
                    isPlaying = activeEmbedId == station.id,
                    onStartPlay = { activeEmbedId = station.id },
                    onStopPlay = { activeEmbedId = null },
                    onOpenExternal = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(station.webUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        if (runCatching { context.startActivity(intent) }.isFailure) {
                            onOpenInAppWeb(station.name, station.webUrl)
                        }
                    }
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YoutubeLiveEmbedCard(
    station: SeaCctvStation,
    distanceKm: Double?,
    isPlaying: Boolean,
    onStartPlay: () -> Unit,
    onStopPlay: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val embedUrl = remember(station.webUrl) {
        station.webUrl.replace("https://www.youtube.com/", "https://m.youtube.com/")
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = SosRed
                    ) {
                        Text(
                            text = stringResource(id = R.string.cctv_live_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = SurfaceWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = station.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPlaying) {
                        TextButton(onClick = onStopPlay) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(id = R.string.cctv_close_embed),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(text = stringResource(id = R.string.cctv_close_embed))
                        }
                    }
                    IconButton(onClick = onOpenExternal, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInNew,
                            contentDescription = stringResource(id = R.string.cctv_open_button),
                            tint = SeaNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SeaNavyLight
                ) {
                    Text(
                        text = stringResource(id = station.seaRegion.labelResId),
                        style = MaterialTheme.typography.labelSmall,
                        color = SeaNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                if (distanceKm != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WarmCream
                    ) {
                        Text(
                            text = GeoDistance.formatCompact(distanceKm),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = station.area,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isPlaying) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            loadUrl(embedUrl)
                        }
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(SeaNavy, SeaNavyDark)
                            )
                        )
                        .clickable(onClick = onStartPlay),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(id = R.string.cctv_tap_to_play),
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(id = R.string.cctv_tap_to_play),
                            style = MaterialTheme.typography.labelMedium,
                            color = SurfaceWhite.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }
    }
}

private fun inferRegionForHarbor(name: String): SeaRegion = when {
    listOf("인천", "평택", "대산", "군산", "목포", "보령", "태안", "안흥", "당진", "장항").any { name.contains(it) } -> SeaRegion.WEST
    listOf("부산", "마산", "통영", "여수", "광양", "거제", "진해", "삼천포", "완도", "진도", "해남").any { name.contains(it) } -> SeaRegion.SOUTH
    listOf("포항", "울산", "동해", "속초", "묵호", "삼척", "울릉", "강릉").any { name.contains(it) } -> SeaRegion.EAST
    listOf("제주", "서귀포", "성산", "모슬포").any { name.contains(it) } -> SeaRegion.JEJU
    else -> SeaRegion.OTHER
}
