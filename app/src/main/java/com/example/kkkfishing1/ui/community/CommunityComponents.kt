package com.example.kkkfishing1.ui.community

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.PostCategory
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SeaNavyLight
import com.example.kkkfishing1.ui.theme.SoftMint
import com.example.kkkfishing1.ui.theme.SosCrimson
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarningAmberBg
import com.example.kkkfishing1.ui.theme.WarningAmberBorder
import com.example.kkkfishing1.ui.theme.WarningAmberText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MonthlyEventBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = WarningAmberBg,
        border = BorderStroke(1.dp, WarningAmberBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.EmojiEvents,
                    contentDescription = null,
                    tint = WarningAmberText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = DeepTeal,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.community_event_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = stringResource(id = R.string.community_event_banner_title),
                style = MaterialTheme.typography.labelLarge,
                color = WarningAmberText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(id = R.string.community_event_banner_body),
                style = MaterialTheme.typography.bodyMedium,
                color = WarningAmberText
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityPostSummaryCard(
    post: CommunityPost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, DividerSand)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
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

                val headline = when {
                    post.title.isNotBlank() -> post.title
                    post.locationName.isNotBlank() -> post.locationName
                    else -> stringResource(id = post.category.labelResId)
                }
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (post.content.isNotBlank()) {
                    Text(
                        text = post.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (post.locationName.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = DeepTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = post.locationName,
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepTeal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (post.fishSpecies.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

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
                    if (post.imageUrls.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            if (post.imageUrls.isNotEmpty()) {
                AsyncImage(
                    model = post.imageUrls.first(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
        }
    }
}

@Composable
fun CategoryBadge(category: PostCategory) {
    val bgColor = when (category) {
        PostCategory.ECO_CLEANUP -> SoftMint
        PostCategory.CATCH_PHOTO -> SeaNavyLight
        else -> SeaNavyLight
    }
    val textColor = when (category) {
        PostCategory.ECO_CLEANUP -> DeepTeal
        else -> SeaNavy
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = stringResource(id = category.labelResId),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun LoginRequiredDialog(
    onConfirmLogin: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.community_login_required_title)) },
        text = { Text(text = stringResource(id = R.string.community_login_required_message)) },
        confirmButton = {
            TextButton(onClick = onConfirmLogin) {
                Text(text = stringResource(id = R.string.community_login_required_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.common_cancel))
            }
        }
    )
}

@Composable
fun DeleteConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(id = R.string.post_detail_delete),
                    color = SosCrimson
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.common_cancel))
            }
        }
    )
}

fun formatPostTimestamp(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    val formatter = SimpleDateFormat("MM/dd HH:mm", Locale.KOREA)
    return formatter.format(Date(epochMs))
}
