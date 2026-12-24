package com.example.kkkfishing1.ui.spots

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.data.model.YoutubePromo
import com.example.kkkfishing1.platform.ExternalLinkActions
import com.example.kkkfishing1.ui.community.LoginRequiredDialog
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YoutubePromoScreen(
    currentUser: UserProfile?,
    promos: List<YoutubePromo>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    onSubmitPromo: (UserProfile, String, () -> Unit) -> Unit,
    onDeletePromo: (String) -> Unit,
    onOpenFailed: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var showLoginPrompt by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.youtube_title)) },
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
                    contentDescription = stringResource(id = R.string.youtube_fab_add)
                )
            }
        },
        containerColor = WarmCream,
        modifier = modifier
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(id = R.string.youtube_banner_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (isLoading) {
                item(span = { GridItemSpan(2) }) {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
            } else if (promos.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = stringResource(id = R.string.youtube_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                // Thumbnail-only cards per spec: clicking navigates directly to YouTube video/channel.
                items(promos, key = { it.promoId }) { promo ->
                    YoutubeThumbnailCard(
                        promo = promo,
                        isOwner = currentUser?.uid == promo.authorUid,
                        onClick = {
                            val ok = ExternalLinkActions.openYoutubeUrl(context, promo.youtubeUrl)
                            if (!ok) onOpenFailed()
                        },
                        onDeleteClick = { deleteTargetId = promo.promoId }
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
            text = { Text(text = stringResource(id = R.string.youtube_delete_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTargetId = null
                        onDeletePromo(targetId)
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
        var rawUrl by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(text = stringResource(id = R.string.youtube_dialog_title)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = rawUrl,
                        onValueChange = { rawUrl = it },
                        label = { Text(text = stringResource(id = R.string.youtube_field_url)) },
                        placeholder = { Text(text = stringResource(id = R.string.youtube_field_url_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitPromo(currentUser, rawUrl) {
                            showCreateDialog = false
                        }
                    },
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = SeaNavy)
                ) {
                    Text(text = stringResource(id = R.string.paid_submit_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(text = stringResource(id = R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun YoutubeThumbnailCard(
    promo: YoutubePromo,
    isOwner: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SeaNavy),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (promo.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = promo.thumbnailUrl,
                    contentDescription = stringResource(id = R.string.youtube_thumbnail_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SeaNavy),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayCircleOutline,
                        contentDescription = stringResource(id = R.string.youtube_thumbnail_cd),
                        tint = SurfaceWhite,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.youtube_channel_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = SurfaceWhite
                    )
                }
            }

            if (isOwner) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clickable(onClick = onDeleteClick)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(id = R.string.common_confirm),
                            tint = SurfaceWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
