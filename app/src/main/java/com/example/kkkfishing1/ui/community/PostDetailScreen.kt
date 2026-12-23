package com.example.kkkfishing1.ui.community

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.PostComment
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SoftMint
import com.example.kkkfishing1.ui.theme.SosCrimson
import com.example.kkkfishing1.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostDetailScreen(
    detailState: PostDetailUiState,
    currentUser: UserProfile?,
    onBackClick: () -> Unit,
    onAddComment: (String, onCleared: () -> Unit) -> Unit,
    onDeletePost: (CommunityPost) -> Unit,
    onDeleteComment: (String) -> Unit,
    onRequireLogin: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    var commentText by rememberSaveable { mutableStateOf("") }
    var showDeletePostDialog by remember { mutableStateOf(false) }
    var commentToDelete by remember { mutableStateOf<PostComment?>(null) }
    var showLoginDialog by remember { mutableStateOf(false) }

    val post = detailState.post
    val isOwner = post != null && currentUser != null && post.authorUid == currentUser.uid

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.post_detail_title)) },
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
                },
                actions = {
                    if (isOwner) {
                        TextButton(
                            onClick = { showDeletePostDialog = true },
                            enabled = !detailState.isDeleting
                        ) {
                            Text(
                                text = stringResource(id = R.string.post_detail_delete),
                                color = SosCrimson
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (post != null) {
                Surface(
                    color = SurfaceWhite,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = {
                                commentText = it
                                onClearError()
                            },
                            placeholder = {
                                Text(text = stringResource(id = R.string.post_detail_comment_hint))
                            },
                            singleLine = true,
                            enabled = !detailState.isSubmittingComment,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (currentUser == null) {
                                    showLoginDialog = true
                                } else {
                                    onAddComment(commentText) { commentText = "" }
                                }
                            },
                            enabled = !detailState.isSubmittingComment,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(text = stringResource(id = R.string.post_detail_comment_send))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            detailState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            detailState.isNotFound || post == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.post_detail_not_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSecondary
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "post_header") {
                        Surface(
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryBadge(category = post.category)
                                    post.seaRegion?.let { region ->
                                        Surface(
                                            color = SeaNavyLight,
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = stringResource(id = region.labelResId),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SeaNavy,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                if (post.title.isNotBlank()) {
                                    Text(
                                        text = post.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkPrimary
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = post.authorNickname,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkPrimary
                                    )
                                    if (post.createdAtEpochMs > 0L) {
                                        Text(
                                            text = formatPostTimestamp(post.createdAtEpochMs),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkSecondary
                                        )
                                    }
                                }

                                if (post.locationName.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            tint = DeepTeal,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = post.locationName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DeepTeal,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                if (post.fishSpecies.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        post.fishSpecies.forEach { species ->
                                            Surface(
                                                color = SoftMint,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(id = species.labelResId),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = DeepTeal,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                post.imageUrls.forEach { url ->
                                    AsyncImage(
                                        model = url,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(240.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }

                                if (post.content.isNotBlank()) {
                                    HorizontalDivider(color = DividerSand)
                                    Text(
                                        text = post.content,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    detailState.errorMessageResId?.let { resId ->
                        item(key = "detail_error") {
                            Text(
                                text = stringResource(id = resId),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SosCrimson
                            )
                        }
                    }

                    item(key = "comments_header") {
                        Text(
                            text = stringResource(
                                id = R.string.post_detail_comments_header,
                                detailState.comments.size
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                    }

                    if (detailState.comments.isEmpty()) {
                        item(key = "comments_empty") {
                            Text(
                                text = stringResource(id = R.string.post_detail_comments_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(detailState.comments, key = { it.commentId }) { comment ->
                            val isCommentOwner = currentUser != null && comment.authorUid == currentUser.uid
                            Surface(
                                color = SurfaceWhite,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = comment.authorNickname,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = InkPrimary
                                            )
                                            if (comment.createdAtEpochMs > 0L) {
                                                Text(
                                                    text = formatPostTimestamp(comment.createdAtEpochMs),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
                                                )
                                            }
                                        }
                                        if (isCommentOwner) {
                                            IconButton(
                                                onClick = { commentToDelete = comment },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = stringResource(id = R.string.post_detail_delete),
                                                    tint = SosCrimson,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = comment.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeletePostDialog && post != null) {
        DeleteConfirmDialog(
            title = stringResource(id = R.string.post_delete_confirm_title),
            message = stringResource(id = R.string.post_delete_confirm_message),
            onConfirm = {
                showDeletePostDialog = false
                onDeletePost(post)
            },
            onDismiss = { showDeletePostDialog = false }
        )
    }

    commentToDelete?.let { target ->
        DeleteConfirmDialog(
            title = stringResource(id = R.string.comment_delete_confirm_title),
            message = stringResource(id = R.string.comment_delete_confirm_message),
            onConfirm = {
                commentToDelete = null
                onDeleteComment(target.commentId)
            },
            onDismiss = { commentToDelete = null }
        )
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
