package com.example.kkkfishing1.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.CommunityPost
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.ui.community.CommunityPostSummaryCard
import com.example.kkkfishing1.ui.navigation.HomeMenuCatalog
import com.example.kkkfishing1.ui.navigation.HomeMenuItem
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.HeroOverlayBottom
import com.example.kkkfishing1.ui.theme.HeroOverlayMid
import com.example.kkkfishing1.ui.theme.HeroOverlayTop
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SosRed
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream

@Composable
fun HomeScreen(
    currentUser: UserProfile?,
    recentPosts: List<CommunityPost>,
    onSosClick: () -> Unit,
    onProfileBadgeClick: () -> Unit,
    onMenuClick: (HomeMenuItem) -> Unit,
    onRecentPostClick: (CommunityPost) -> Unit,
    onGoChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
            .verticalScroll(scrollState)
    ) {
        HomeHeroSection(
            currentUser = currentUser,
            onSosClick = onSosClick,
            onProfileBadgeClick = onProfileBadgeClick
        )

        QuickWeatherBar(
            items = HomeMenuCatalog.quickBarItems,
            onItemClick = onMenuClick
        )

        HorizontalDivider(color = DividerSand, thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(id = R.string.home_section_fishing_menu),
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            HomeMenuCatalog.fishingGridItems.chunked(3).forEachIndexed { rowIndex, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        FishingMenuTile(
                            item = item,
                            onClick = { onMenuClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (rowIndex < 3) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(id = R.string.home_section_recent_news),
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (recentPosts.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.home_recent_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    recentPosts.forEach { post ->
                        CommunityPostSummaryCard(
                            post = post,
                            onClick = { onRecentPostClick(post) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onGoChatClick,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeaNavy,
                        contentColor = SurfaceWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.home_go_chat_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = DividerSand, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            HomeFooterSection()
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HomeHeroSection(
    currentUser: UserProfile?,
    onSosClick: () -> Unit,
    onProfileBadgeClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_home_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(HeroOverlayTop, HeroOverlayMid, HeroOverlayBottom)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 214.dp)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ci_logo_mark),
                        contentDescription = stringResource(id = R.string.home_brand_title),
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterStart,
                        modifier = Modifier
                            .height(48.dp)
                            .fillMaxWidth(0.78f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(id = R.string.home_brand_slogan),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SurfaceWhite.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onSosClick,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SosRed,
                        contentColor = SurfaceWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("sos_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sensors,
                        contentDescription = stringResource(id = R.string.home_sos_content_description),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.home_sos_button),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xCC0F2B46),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("top_free_promo_banner")
                ) {
                    Text(
                        text = stringResource(id = R.string.home_free_promo_banner),
                        style = MaterialTheme.typography.labelMedium,
                        color = SurfaceWhite,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (currentUser != null) Color(0xE60A7B79) else Color(0xCC1E5372),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onProfileBadgeClick)
                        .testTag("home_auth_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountCircle,
                            contentDescription = null,
                            tint = SurfaceWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (currentUser != null) {
                                stringResource(id = R.string.home_user_greeting, currentUser.nickname)
                            } else {
                                stringResource(id = R.string.home_login_chip)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = SurfaceWhite,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickWeatherBar(
    items: List<HomeMenuItem>,
    onItemClick: (HomeMenuItem) -> Unit
) {
    Surface(
        color = WarmCream,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onItemClick(item) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = SeaNavy,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(id = item.titleResId),
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index < items.lastIndex) {
                    VerticalDivider(
                        modifier = Modifier.height(22.dp),
                        thickness = 1.dp,
                        color = DividerSand
                    )
                }
            }
        }
    }
}

@Composable
private fun FishingMenuTile(
    item: HomeMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = SeaNavy,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(id = item.titleResId),
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeFooterSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = stringResource(id = R.string.home_footer_credit),
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(id = R.string.home_footer_free),
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(id = R.string.home_footer_disclaimer),
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )
    }
}
