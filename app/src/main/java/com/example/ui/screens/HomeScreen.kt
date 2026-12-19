package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.ContentType
import com.example.data.CuratedCatalog
import com.example.data.MediaItem
import com.example.ui.AnuflixDashboardData
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.HeroBannerCard
import com.example.ui.components.LiveChannelCard
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.OttPlatformTile
import com.example.ui.components.PromoWelcome50Banner
import com.example.ui.components.SectionHeader
import com.example.ui.components.openOfficialOttLink
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.KidsEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    data: AnuflixDashboardData,
    isWideScreen: Boolean,
    onSelectItem: (MediaItem) -> Unit,
    onPlayItem: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem, Boolean) -> Unit,
    onSeeMovies: () -> Unit,
    onSeeLiveTv: () -> Unit,
    onSeeOttHub: () -> Unit,
    onApplyPromo: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val movies = data.visibleCatalog.filter { it.contentType == ContentType.MOVIE.name }
    val series = data.visibleCatalog.filter { it.contentType == ContentType.SERIES.name }
    val liveChannels = data.visibleCatalog.filter { it.contentType == ContentType.LIVE_TV.name }
    val trending = data.visibleCatalog.filter { it.featured || it.customItem }.ifEmpty { data.visibleCatalog.take(6) }

    val banners = data.banners.ifEmpty { CuratedCatalog.defaultBanners }
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(5500L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Active Kids / Parental Protection Banner
        if (data.activeProfile.kidsMode || data.settings.parentalEnabled) {
            item {
                Surface(
                    color = KidsEmerald.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Safe mode active",
                            tint = KidsEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (data.activeProfile.kidsMode)
                                "Kids Safe Mode active • Showing U-rated family content only"
                            else
                                "Parental Lock enabled • Showing up to U/A 13+ rated titles",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Hero Banner Carousel
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp
                ) { page ->
                    val banner = banners[page]
                    val targetItem = data.visibleCatalog.firstOrNull { it.id == banner.contentId }
                        ?: data.visibleCatalog.firstOrNull()
                    val saved = targetItem != null && targetItem.id in data.watchlistIds
                    HeroBannerCard(
                        banner = banner,
                        isSaved = saved,
                        isWideScreen = isWideScreen,
                        onPlayClick = { targetItem?.let(onPlayItem) },
                        onToggleWatchlist = {
                            if (targetItem != null) onToggleWatchlist(targetItem, saved)
                        }
                    )
                }
                if (banners.size > 1) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(banners.size) { idx ->
                            val selected = pagerState.currentPage == idx
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (selected) 22.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) CrimsonPrimary else OutlineSubtle)
                            )
                        }
                    }
                }
            }
        }

        // Continue Watching Swimlane
        if (data.continueWatching.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Continue Watching",
                        subtitle = "Jahan chhoda tha wahin se jaari rakhein"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(data.continueWatching, key = { it.first.contentId }) { (prog, media) ->
                            ContinueWatchingCard(
                                progress = prog,
                                item = media,
                                onResumeClick = { onPlayItem(media) }
                            )
                        }
                    }
                }
            }
        }

        // Trending Now
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Trending Now",
                    subtitle = "Most watched on ANUFLIX today",
                    actionLabel = "See all",
                    onActionClick = onSeeMovies
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trending, key = { "tr_${it.id}" }) { item ->
                        MediaPosterCard(
                            item = item,
                            isSaved = item.id in data.watchlistIds,
                            width = if (isWideScreen) 172.dp else 148.dp,
                            onClick = { onSelectItem(item) },
                            onToggleWatchlist = { onToggleWatchlist(item, item.id in data.watchlistIds) }
                        )
                    }
                }
            }
        }

        // Official OTT Platforms Hub Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Official OTT Hub",
                    subtitle = "Launch Netflix, JioHotstar, Prime Video & more",
                    actionLabel = "All apps",
                    onActionClick = onSeeOttHub
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CuratedCatalog.ottPlatforms, key = { it.id }) { platform ->
                        OttPlatformTile(
                            platform = platform,
                            onClick = {
                                openOfficialOttLink(context, platform.officialUrl, platform.packageName, onNotify)
                            }
                        )
                    }
                }
            }
        }

        // Promo Code WELCOME50 Card
        item {
            PromoWelcome50Banner(
                appliedCode = data.settings.promoCodeApplied,
                onApplyCode = onApplyPromo,
                onCopyMessage = onNotify
            )
        }

        // Movies Row
        if (movies.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Movies • हिंदी & Multi-language",
                        subtitle = "Blockbusters, Thrillers & Family Cinema",
                        actionLabel = "Explore",
                        onActionClick = onSeeMovies
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(movies, key = { "mv_${it.id}" }) { item ->
                            MediaPosterCard(
                                item = item,
                                isSaved = item.id in data.watchlistIds,
                                width = if (isWideScreen) 168.dp else 144.dp,
                                onClick = { onSelectItem(item) },
                                onToggleWatchlist = { onToggleWatchlist(item, item.id in data.watchlistIds) }
                            )
                        }
                    }
                }
            }
        }

        // Web Series Row
        if (series.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Web Series Originals",
                        subtitle = "Binge-worthy seasons with Hindi & English subtitles",
                        actionLabel = "More",
                        onActionClick = onSeeMovies
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(series, key = { "sr_${it.id}" }) { item ->
                            MediaPosterCard(
                                item = item,
                                isSaved = item.id in data.watchlistIds,
                                width = if (isWideScreen) 168.dp else 144.dp,
                                onClick = { onSelectItem(item) },
                                onToggleWatchlist = { onToggleWatchlist(item, item.id in data.watchlistIds) }
                            )
                        }
                    }
                }
            }
        }

        // Live TV Row
        if (liveChannels.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Authorized Live TV",
                        subtitle = "24×7 HD channels & official live feeds",
                        actionLabel = "TV Guide",
                        onActionClick = onSeeLiveTv
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(liveChannels, key = { "lv_${it.id}" }) { channel ->
                            LiveChannelCard(
                                channel = channel,
                                onWatchClick = { onPlayItem(channel) }
                            )
                        }
                    }
                }
            }
        }
    }
}
