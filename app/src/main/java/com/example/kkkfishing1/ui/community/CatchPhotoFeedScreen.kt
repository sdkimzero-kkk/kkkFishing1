package com.example.kkkfishing1.ui.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.FishSpecies
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SoftMint
import com.example.kkkfishing1.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatchPhotoFeedScreen(
    feedState: CommunityFeedUiState,
    isSignedIn: Boolean,
    onBackClick: () -> Unit,
    onPostClick: (CommunityPost) -> Unit,
    onUploadClick: () -> Unit,
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSpeciesName by rememberSaveable { mutableStateOf("") }
    var showLoginDialog by remember { mutableStateOf(false) }

    val selectedSpecies = FishSpecies.entries.firstOrNull { it.name == selectedSpeciesName }
    val filteredPosts = feedState.catchPhotoPosts(selectedSpecies)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.catch_feed_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.nav_back)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (isSignedIn) {
                        onUploadClick()
                    } else {
                        showLoginDialog = true
                    }
                },
                containerColor = SeaNavy,
                contentColor = SurfaceWhite,
                icon = { Icon(imageVector = Icons.Outlined.AddAPhoto, contentDescription = null) },
                text = { Text(text = stringResource(id = R.string.catch_write_fab)) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "subtitle") {
                Text(
                    text = stringResource(id = R.string.catch_feed_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }

            item(key = "species_filter") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedSpecies == null,
                            onClick = { selectedSpeciesName = "" },
                            label = { Text(text = stringResource(id = R.string.community_filter_all)) }
                        )
                    }
                    items(FishSpecies.entries, key = { it.name }) { species ->
                        FilterChip(
                            selected = selectedSpecies == species,
                            onClick = { selectedSpeciesName = species.name },
                            label = { Text(text = stringResource(id = species.labelResId)) }
                        )
                    }
                }
            }

            if (feedState.isLoading) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (filteredPosts.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(id = R.string.catch_feed_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 16.dp)
                    )
                }
            } else {
                items(filteredPosts, key = { it.postId }) { post ->
                    CatchPhotoCard(
                        post = post,
                        onClick = { onPostClick(post) }
                    )
                }
            }
        }
    }

    if (showLoginDialog) {
        LoginRequiredDialog(
            onConfirmLogin = {
                showLoginDialog = false
                onRequireLogin()
            },
            onDismiss = { showLoginDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatchPhotoCard(
    post: CommunityPost,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, DividerSand)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (post.imageUrls.isNotEmpty()) {
                AsyncImage(
                    model = post.imageUrls.first(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.seaRegion?.let { region ->
                        Surface(
                            color = SeaNavyLight,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = stringResource(id = region.labelResId),
                                style = MaterialTheme.typography.labelSmall,
                                color = SeaNavy,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = DeepTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = post.locationName,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (post.title.isNotBlank()) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (post.content.isNotBlank()) {
                    Text(
                        text = post.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (post.fishSpecies.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        post.fishSpecies.forEach { species ->
                            Surface(
                                color = SoftMint,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = stringResource(id = species.labelResId),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepTeal,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = post.authorNickname,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    if (post.createdAtEpochMs > 0L) {
                        Text(
                            text = formatPostTimestamp(post.createdAtEpochMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}
