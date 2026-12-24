package com.example.kkkfishing1.ui.spots

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.data.model.PaidCatchReport
import com.example.kkkfishing1.data.model.SeaRegion
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.ui.common.SearchInputField
import com.example.kkkfishing1.ui.community.LoginRequiredDialog
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaidFishingScreen(
    currentUser: UserProfile?,
    reports: List<PaidCatchReport>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    onSubmitReport: (
        author: UserProfile,
        parkName: String,
        seaRegion: SeaRegion,
        fishSpecies: List<FishSpecies>,
        summary: String,
        contactInfo: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteReport: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showLoginPrompt by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableStateOf<String?>(null) }
    var selectedRegion by remember { mutableStateOf<SeaRegion?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredReports = remember(reports, selectedRegion, searchQuery) {
        val q = searchQuery.trim()
        reports.filter { r ->
            val regionOk = selectedRegion == null || r.seaRegion == selectedRegion
            val queryOk = q.isEmpty() ||
                r.parkName.contains(q, ignoreCase = true) ||
                r.summary.contains(q, ignoreCase = true) ||
                r.authorNickname.contains(q, ignoreCase = true)
            regionOk && queryOk
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.paid_title)) },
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (currentUser == null) {
                        showLoginPrompt = true
                    } else {
                        showCreateDialog = true
                    }
                },
                containerColor = SeaNavy,
                contentColor = SurfaceWhite
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.paid_fab_add)
                )
            }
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
                Card(
                    colors = CardDefaults.cardColors(containerColor = SeaNavy),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(id = R.string.paid_banner_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = SurfaceWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.paid_banner_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            item {
                SearchInputField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholderResId = R.string.search_hint_paid
                )
                Spacer(modifier = Modifier.height(8.dp))
                RegionFilterRow(
                    selectedRegion = selectedRegion,
                    onSelect = { selectedRegion = it }
                )
            }

            if (isLoading) {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
            } else if (filteredReports.isEmpty()) {
                item {
                    Text(
                        text = stringResource(
                            id = if (reports.isEmpty()) R.string.paid_empty else R.string.search_empty_result
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(filteredReports, key = { it.reportId }) { report ->
                    PaidCatchCard(
                        report = report,
                        isOwner = currentUser?.uid == report.authorUid,
                        onDeleteClick = { deleteTargetId = report.reportId }
                    )
                }
            }
        }
    }

    if (showLoginPrompt) {
        LoginRequiredDialog(
            onConfirmLogin = {
                showLoginPrompt = false
                onNavigateToLogin()
            },
            onDismiss = { showLoginPrompt = false }
        )
    }

    if (deleteTargetId != null) {
        val targetId = deleteTargetId!!
        AlertDialog(
            onDismissRequest = { deleteTargetId = null },
            text = { Text(text = stringResource(id = R.string.paid_delete_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTargetId = null
                        onDeleteReport(targetId)
                    }
                ) {
                    Text(text = stringResource(id = R.string.common_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetId = null }) {
                    Text(text = stringResource(id = R.string.common_cancel))
                }
            }
        )
    }

    if (showCreateDialog && currentUser != null) {
        PaidCatchCreateDialog(
            isSubmitting = isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { parkName, region, species, summary, contact ->
                onSubmitReport(
                    currentUser,
                    parkName,
                    region,
                    species,
                    summary,
                    contact
                ) {
                    showCreateDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaidCatchCard(
    report: PaidCatchReport,
    isOwner: Boolean,
    onDeleteClick: () -> Unit
) {
    val dateText = remember(report.createdAtEpochMs) {
        if (report.createdAtEpochMs <= 0L) ""
        else SimpleDateFormat("yyyy.MM.dd", Locale.KOREA).format(Date(report.createdAtEpochMs))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.parkName,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = listOf(
                            stringResource(id = report.seaRegion.labelResId),
                            report.authorNickname,
                            dateText
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
                if (isOwner) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(id = R.string.common_confirm),
                            tint = InkSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = report.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary
            )

            if (report.fishSpecies.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    report.fishSpecies.forEach { species ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SeaNavyLight
                        ) {
                            Text(
                                text = stringResource(id = species.labelResId),
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (report.contactInfo.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = report.contactInfo,
                    style = MaterialTheme.typography.labelMedium,
                    color = SeaNavy
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaidCatchCreateDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, SeaRegion, List<FishSpecies>, String, String) -> Unit
) {
    var parkName by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf(SeaRegion.WEST) }
    var selectedSpecies by remember { mutableStateOf<List<FishSpecies>>(emptyList()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.paid_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = parkName,
                    onValueChange = { parkName = it },
                    label = { Text(text = stringResource(id = R.string.paid_field_park_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(id = R.string.paid_field_region),
                    style = MaterialTheme.typography.labelMedium
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(SeaRegion.EAST, SeaRegion.WEST, SeaRegion.SOUTH, SeaRegion.JEJU, SeaRegion.OTHER).forEach { region ->
                        FilterChip(
                            selected = selectedRegion == region,
                            onClick = { selectedRegion = region },
                            label = { Text(text = stringResource(id = region.labelResId)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text(text = stringResource(id = R.string.paid_field_summary)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text(text = stringResource(id = R.string.paid_field_contact)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(id = R.string.paid_field_species),
                    style = MaterialTheme.typography.labelMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FishSpecies.entries.forEach { species ->
                        val selected = species in selectedSpecies
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedSpecies = if (selected) {
                                    selectedSpecies - species
                                } else if (selectedSpecies.size < 5) {
                                    selectedSpecies + species
                                } else {
                                    selectedSpecies
                                }
                            },
                            label = { Text(text = stringResource(id = species.labelResId)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(parkName, selectedRegion, selectedSpecies, summary, contact) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = SeaNavy)
            ) {
                Text(text = stringResource(id = R.string.paid_submit_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.common_cancel))
            }
        }
    )
}
