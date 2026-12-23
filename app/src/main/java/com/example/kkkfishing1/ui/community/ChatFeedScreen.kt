package com.example.kkkfishing1.ui.community

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatFeedScreen(
    feedState: CommunityFeedUiState,
    initialCategoryFilter: PostCategory?,
    isSignedIn: Boolean,
    onPostClick: (CommunityPost) -> Unit,
    onWriteClick: (PostCategory) -> Unit,
    onRequireLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryName by rememberSaveable {
        mutableStateOf(initialCategoryFilter?.name ?: "")
    }
    var showLoginDialog by remember { mutableStateOf(false) }

    LaunchedEffect(initialCategoryFilter) {
        if (initialCategoryFilter != null) {
            selectedCategoryName = initialCategoryFilter.name
        }
    }

    val selectedCategory = PostCategory.chatCategories.firstOrNull { it.name == selectedCategoryName }
    val filteredPosts = feedState.chatPosts(selectedCategory)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.chat_feed_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (isSignedIn) {
                        onWriteClick(selectedCategory ?: PostCategory.CATCH_SHARE)
                    } else {
                        showLoginDialog = true
                    }
                },
                containerColor = SeaNavy,
                contentColor = SurfaceWhite,
                icon = { Icon(imageVector = Icons.Outlined.Edit, contentDescription = null) },
                text = { Text(text = stringResource(id = R.string.chat_write_fab)) }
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
            item(key = "event_banner") {
                MonthlyEventBanner()
            }

            item(key = "category_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategoryName = "" },
                            label = { Text(text = stringResource(id = R.string.community_filter_all)) }
                        )
                    }
                    items(PostCategory.chatCategories, key = { it.name }) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategoryName = category.name },
                            label = { Text(text = stringResource(id = category.labelResId)) }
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
                        text = stringResource(id = R.string.chat_feed_empty),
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
                    CommunityPostSummaryCard(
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
