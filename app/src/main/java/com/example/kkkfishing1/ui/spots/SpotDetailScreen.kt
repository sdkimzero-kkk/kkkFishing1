package com.example.kkkfishing1.ui.spots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.FishingSpot
import com.example.kkkfishing1.platform.ExternalLinkActions
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream
import com.example.kkkfishing1.ui.theme.WarningAmberBorder

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpotDetailScreen(
    spot: FishingSpot,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onMapLaunchFailed: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = spot.name) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.nav_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = stringResource(
                                id = if (isFavorite) R.string.spot_favorite_remove else R.string.spot_favorite_add
                            ),
                            tint = if (isFavorite) WarningAmberBorder else InkSecondary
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = spot.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${stringResource(id = spot.seaRegion.labelResId)} · ${stringResource(id = spot.spotType.labelResId)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SeaNavy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = spot.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.spot_coordinates_label, spot.latitude, spot.longitude),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow(
                        label = stringResource(id = R.string.spot_cooking_label),
                        value = stringResource(id = spot.cookingPolicy.labelResId)
                    )
                    HorizontalDivider(
                        color = DividerSand,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    InfoRow(
                        label = stringResource(id = R.string.spot_restroom_label),
                        value = "${stringResource(id = spot.restroomGrade.labelResId)} (${stringResource(id = spot.restroomGrade.descResId)})"
                    )
                    if (spot.phone.isNotBlank()) {
                        HorizontalDivider(
                            color = DividerSand,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                        InfoRow(
                            label = stringResource(id = R.string.spot_phone_label),
                            value = spot.phone
                        )
                    }
                    if (spot.fee.isNotBlank()) {
                        HorizontalDivider(
                            color = DividerSand,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                        InfoRow(
                            label = stringResource(id = R.string.spot_fee_label),
                            value = spot.fee
                        )
                    }
                }
            }

            if (spot.nearbyRestrooms.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(id = R.string.spot_section_nearby_restrooms),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        spot.nearbyRestrooms.forEachIndexed { idx, rr ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = DividerSand,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = rr.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = stringResource(id = R.string.spot_distance_meters, rr.distanceMeters),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SeaNavy
                                )
                            }
                            Text(
                                text = rr.address,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            val badges = buildList {
                                if (rr.hasCctv) add(stringResource(id = R.string.spot_badge_cctv))
                                if (rr.hasBell) add(stringResource(id = R.string.spot_badge_bell))
                                if (rr.hasDiaper) add(stringResource(id = R.string.spot_badge_diaper))
                            }
                            if (badges.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = badges.joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SeaNavy
                                )
                            }
                        }
                    }
                }
            }

            if (spot.fishSpecies.isNotEmpty() || spot.rawFishText.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(id = R.string.spot_section_species),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (spot.fishSpecies.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                spot.fishSpecies.forEach { species ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = SeaNavyLight
                                    ) {
                                        Text(
                                            text = stringResource(id = species.labelResId),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SeaNavy,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (spot.rawFishText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = spot.rawFishText,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            if (spot.note.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(id = R.string.spot_section_note),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = spot.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val ok = ExternalLinkActions.openMapForSpot(
                        context = context,
                        latitude = spot.latitude,
                        longitude = spot.longitude,
                        label = spot.name
                    )
                    if (!ok) onMapLaunchFailed()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SeaNavy)
            ) {
                Icon(imageVector = Icons.Outlined.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(text = stringResource(id = R.string.spot_open_map))
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )
        Spacer(modifier = Modifier.padding(horizontal = 8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
