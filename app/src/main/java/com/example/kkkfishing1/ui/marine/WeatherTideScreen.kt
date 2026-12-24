package com.example.kkkfishing1.ui.marine

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.local.MarineCatalog
import com.example.kkkfishing1.data.remote.FishingIndexItem
import com.example.kkkfishing1.data.remote.KhoaMarineApi
import com.example.kkkfishing1.data.remote.KmaWeatherApi
import com.example.kkkfishing1.data.remote.LiveKmaWeather
import com.example.kkkfishing1.data.remote.LiveOceanObservation
import com.example.kkkfishing1.domain.GeoDistance
import com.example.kkkfishing1.domain.TideCalculator
import com.example.kkkfishing1.domain.TideEvent
import com.example.kkkfishing1.platform.GpsCoordinates
import com.example.kkkfishing1.ui.common.SearchInputField
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherTideScreen(
    userCoordinates: GpsCoordinates?,
    onOpenWindyClick: () -> Unit,
    onOpenFailed: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val stations = MarineCatalog.tideStations

    val defaultStationId = remember(userCoordinates) {
        val c = userCoordinates
        if (c != null && c.latitude in 32.0..39.5 && c.longitude in 124.0..132.5) {
            stations.minByOrNull {
                GeoDistance.distanceKm(c.latitude, c.longitude, it.latitude, it.longitude)
            }?.id ?: stations.first().id
        } else {
            stations.first().id
        }
    }

    var selectedStationId by remember(defaultStationId) { mutableStateOf(defaultStationId) }
    val selectedStation = remember(selectedStationId) {
        stations.firstOrNull { it.id == selectedStationId } ?: stations.first()
    }

    val weeklyTides = remember(selectedStation) {
        val today = LocalDate.now()
        (0L..6L).map { offset -> TideCalculator.calculate(selectedStation, today.plusDays(offset)) }
    }
    val liveTideMap = remember(selectedStation.id) { mutableStateMapOf<LocalDate, List<TideEvent>>() }
    var liveObservation by remember(selectedStation.id) { mutableStateOf<LiveOceanObservation?>(null) }
    var liveKma by remember(selectedStation.id) { mutableStateOf<LiveKmaWeather?>(null) }
    var fishingIndexGubun by remember { mutableStateOf("갯바위") }
    var fishingIndexQuery by remember { mutableStateOf("") }
    var fishingIndices by remember { mutableStateOf<List<FishingIndexItem>>(emptyList()) }
    var isLoadingLive by remember(selectedStation.id) { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MM/dd (E)", Locale.KOREA) }
    val apiDateFormatter = remember { DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US) }

    LaunchedEffect(selectedStation.obsCode) {
        if (!KhoaMarineApi.hasApiKey()) return@LaunchedEffect
        isLoadingLive = true
        KhoaMarineApi.fetchRecentObservation(selectedStation.obsCode)
            .onSuccess { liveObservation = it }
        KmaWeatherApi.fetchCurrentWeather(selectedStation.latitude, selectedStation.longitude)
            .onSuccess { liveKma = it }
        val today = LocalDate.now()
        for (offset in 0L..1L) {
            val targetDate = today.plusDays(offset)
            KhoaMarineApi.fetchTideForecast(
                obsCode = selectedStation.obsCode,
                reqDateYyyyMmDd = targetDate.format(apiDateFormatter)
            ).onSuccess { events ->
                if (events.isNotEmpty()) {
                    liveTideMap[targetDate] = events
                }
            }
        }
        isLoadingLive = false
    }

    LaunchedEffect(fishingIndexGubun) {
        if (!KhoaMarineApi.hasApiKey()) return@LaunchedEffect
        KhoaMarineApi.fetchFishingIndex(gubun = fishingIndexGubun, maxRows = 60)
            .onSuccess { fishingIndices = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.weather_tide_title)) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenWindyClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SeaNavy),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = stringResource(id = R.string.tide_open_windy))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.khoa.go.kr/oceangrid/koofs/kor/observation/obs_real.do")
                        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        if (runCatching { context.startActivity(intent) }.isFailure) {
                            onOpenFailed()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.tide_open_khoa))
                }
            }

            item {
                Text(
                    text = stringResource(id = R.string.tide_station_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stations.forEach { station ->
                        FilterChip(
                            selected = station.id == selectedStation.id,
                            onClick = { selectedStationId = station.id },
                            label = { Text(text = station.name) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.tide_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            liveKma?.let { w ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedStation.name} 현재 날씨 · ${w.skyLabel}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${w.baseTimeLabel} 기상청",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTeal
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "기온 ${w.tempC ?: "-"}°C",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "습도 ${w.humidityPct ?: "-"}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "풍속 ${w.windSpeedMs ?: "-"}m/s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "강수 ${w.rainMm ?: "0"}mm",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }

            liveObservation?.let { obs ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${stringResource(id = R.string.obs_section_title)} (${obs.stationName})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = obs.observedAt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTeal
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = DividerSand)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${stringResource(id = R.string.obs_water_temp)} ${obs.waterTempC?.let { "${it}°C" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SeaNavy,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${stringResource(id = R.string.obs_air_temp)} ${obs.airTempC?.let { "${it}°C" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "${stringResource(id = R.string.obs_wind_speed)} ${obs.windSpeedMs?.let { "${it}m/s" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${stringResource(id = R.string.obs_pressure)} ${obs.pressureHpa?.let { "${it}hPa" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Text(
                                    text = "${stringResource(id = R.string.obs_tide_height)} ${obs.tideHeightCm?.let { "${it.toInt()}cm" } ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (KhoaMarineApi.hasApiKey()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.fishing_index_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = fishingIndexGubun == "갯바위",
                                onClick = { fishingIndexGubun = "갯바위" },
                                label = { Text(text = stringResource(id = R.string.fishing_index_rock)) }
                            )
                            FilterChip(
                                selected = fishingIndexGubun == "선상",
                                onClick = { fishingIndexGubun = "선상" },
                                label = { Text(text = stringResource(id = R.string.fishing_index_boat)) }
                            )
                        }
                    }
                }
                item {
                    SearchInputField(
                        query = fishingIndexQuery,
                        onQueryChange = { fishingIndexQuery = it },
                        placeholderResId = R.string.search_hint_fishing_index
                    )
                }
                val filteredIndices = fishingIndices.filter { fi ->
                    val q = fishingIndexQuery.trim()
                    q.isEmpty() ||
                        fi.placeName.contains(q, ignoreCase = true) ||
                        fi.fishName.contains(q, ignoreCase = true)
                }
                if (filteredIndices.isNotEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                filteredIndices.take(6).forEachIndexed { idx, fi ->
                                    if (idx > 0) {
                                        HorizontalDivider(
                                            color = DividerSand,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${fi.placeName} · ${fi.fishName} (${fi.noonLabel})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = SeaNavyLight
                                        ) {
                                            Text(
                                                text = fi.totalIndex,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SeaNavy,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${fi.tideLabel} · ${stringResource(id = R.string.fishing_index_wave)} ${fi.waveRange} · ${stringResource(id = R.string.obs_water_temp)} ${fi.waterTempRange} · ${stringResource(id = R.string.obs_wind_speed)} ${fi.windRange}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(weeklyTides, key = { _, item -> item.date.toString() }) { index, day ->
                val liveEvents = liveTideMap[day.date]
                val eventsToShow = liveEvents ?: day.events
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = day.date.format(dateFormatter),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (index == 0) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = SeaNavyLight
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.tide_today_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SeaNavy,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (liveEvents != null) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = WarmCream
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.tide_live_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepTeal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                } else if (isLoadingLive && index <= 1) {
                                    Text(
                                        text = stringResource(id = R.string.tide_live_loading),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = WarmCream
                            ) {
                                Text(
                                    text = day.mulLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = DividerSand)
                        Spacer(modifier = Modifier.height(8.dp))

                        eventsToShow.forEach { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(
                                        id = if (ev.isHighTide) R.string.tide_high_label else R.string.tide_low_label
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ev.isHighTide) SeaNavy else InkSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = ev.timeText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(id = R.string.tide_height_cm, ev.heightCm),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
