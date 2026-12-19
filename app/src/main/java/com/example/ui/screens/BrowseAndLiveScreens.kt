package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.example.data.ContentType
import com.example.data.CuratedCatalog
import com.example.data.MediaItem
import com.example.ui.AnuflixDashboardData
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.MediaPosterImage
import com.example.ui.components.openOfficialOttLink
import com.example.ui.components.tvFocusable
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TealLive
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MoviesSeriesScreen(
    data: AnuflixDashboardData,
    selectedLanguage: String,
    selectedCategory: String,
    isWideScreen: Boolean,
    onLanguageChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSelectItem: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem, Boolean) -> Unit
) {
    var tabIndex by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Movies, 2=Series
    val tabs = listOf("All Titles", "Movies", "Web Series")

    val categories = listOf("All") + data.categories
        .filter { it.kind != "LIVE_TV" }
        .map { it.name }

    val filtered = data.visibleCatalog.filter { item ->
        val matchesType = when (tabIndex) {
            1 -> item.contentType == ContentType.MOVIE.name
            2 -> item.contentType == ContentType.SERIES.name
            else -> item.contentType == ContentType.MOVIE.name || item.contentType == ContentType.SERIES.name
        }
        val matchesLang = selectedLanguage == "All" || item.language.equals(selectedLanguage, ignoreCase = true)
        val matchesCat = selectedCategory == "All" || selectedCategory == "Trending" ||
            item.category.equals(selectedCategory, ignoreCase = true)
        matchesType && matchesLang && matchesCat
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = tabIndex == idx,
                        onClick = { tabIndex = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = CrimsonPrimary,
                            activeContentColor = TextPrimary,
                            inactiveContainerColor = SurfaceCard,
                            inactiveContentColor = TextSecondary
                        )
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CuratedCatalog.supportedLanguages) { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { onLanguageChange(lang) },
                        label = { Text(lang) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberGold,
                            selectedLabelColor = ObsidianBg,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.tvFocusable(RoundedCornerShape(10.dp))
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TealLive,
                            selectedLabelColor = ObsidianBg,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.tvFocusable(RoundedCornerShape(10.dp))
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStateBox(
                title = "No matching titles",
                subtitle = "Try switching language or category filters."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isWideScreen) 170.dp else 148.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { item ->
                    MediaPosterCard(
                        item = item,
                        isSaved = item.id in data.watchlistIds,
                        onClick = { onSelectItem(item) },
                        onToggleWatchlist = { onToggleWatchlist(item, item.id in data.watchlistIds) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun LiveTvScreen(
    data: AnuflixDashboardData,
    onWatchChannel: (MediaItem) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val channels = data.visibleCatalog.filter { it.contentType == ContentType.LIVE_TV.name }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Authorized Live TV",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "Live channels with open-license streams & official broadcast links",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        if (channels.isEmpty()) {
            item {
                EmptyStateBox(
                    title = "No Live TV channels available",
                    subtitle = "Add authorized channels inside Hub → Admin Panel."
                )
            }
        } else {
            items(channels, key = { it.id }) { ch ->
                val shape = RoundedCornerShape(18.dp)
                Surface(
                    color = SurfaceCard,
                    shape = shape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, OutlineSubtle, shape)
                        .tvFocusable(shape)
                        .clickable { onWatchChannel(ch) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(126.dp)
                                .height(86.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            MediaPosterImage(
                                posterKey = ch.posterKey,
                                posterUrl = ch.posterUrl,
                                contentDescription = ch.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = CrimsonPrimary,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(Modifier.size(6.dp).clip(CircleShape).background(TextPrimary))
                                    Text("LIVE", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.platformName,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberGold
                            )
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ch.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onWatchChannel(ch) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Watch Live", style = MaterialTheme.typography.labelLarge)
                                }
                                if (ch.deepLinkUrl.isNotBlank()) {
                                    IconButton(
                                        onClick = { openOfficialOttLink(context, ch.deepLinkUrl, null, onNotify) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(SurfaceElevated)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open official channel",
                                            tint = AmberGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    data: AnuflixDashboardData,
    query: String,
    isWideScreen: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectItem: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem, Boolean) -> Unit
) {
    val quickTags = listOf("Hindi", "Sci-Fi", "Thriller", "Kids", "Live", "Netflix", "Orbit", "Monsoon")
    val results = if (query.isBlank()) {
        data.visibleCatalog
    } else {
        val q = query.trim().lowercase()
        data.visibleCatalog.filter {
            it.title.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.language.lowercase().contains(q) ||
                it.platformName.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search movies, web series, Hindi, Live TV...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AmberGold) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberGold,
                    unfocusedBorderColor = OutlineSubtle,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickTags) { tag ->
                    FilterChip(
                        selected = query.equals(tag, ignoreCase = true),
                        onClick = { onQueryChange(if (query.equals(tag, true)) "" else tag) },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = TextPrimary,
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        if (results.isEmpty()) {
            EmptyStateBox(
                title = "No results for \"$query\"",
                subtitle = "Try searching Hindi, Sci-Fi, Kids, or a channel name."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isWideScreen) 170.dp else 148.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { "srch_${it.id}" }) { item ->
                    MediaPosterCard(
                        item = item,
                        isSaved = item.id in data.watchlistIds,
                        onClick = { onSelectItem(item) },
                        onToggleWatchlist = { onToggleWatchlist(item, item.id in data.watchlistIds) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun OttPlatformsHubScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Official OTT Platforms",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }
        }
        item {
            Surface(
                color = TealLive.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.VerifiedUser, null, tint = TealLive, modifier = Modifier.size(22.dp))
                    Text(
                        text = "Netflix, JioHotstar, Prime Video आदि का कंटेंट बिना अनुमति सीधे स्ट्रीम नहीं किया जाता। ये कार्ड्स आपको सीधे उनके आधिकारिक ऐप या वेबसाइट पर सुरक्षित रूप से ले जाते हैं।",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }
        items(CuratedCatalog.ottPlatforms, key = { it.id }) { platform ->
            val accent = Color(platform.accentHex)
            val shape = RoundedCornerShape(18.dp)
            Surface(
                color = SurfaceCard,
                shape = shape,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.45f), shape)
                    .tvFocusable(shape, accent)
                    .clickable {
                        openOfficialOttLink(context, platform.officialUrl, platform.packageName, onNotify)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = platform.name.take(1),
                            style = MaterialTheme.typography.headlineLarge,
                            color = accent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(platform.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(platform.tagline, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(platform.languages, style = MaterialTheme.typography.labelMedium, color = AmberGold)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Launch ${platform.name}",
                        tint = accent
                    )
                }
            }
        }
    }
}

@Composable
fun WatchlistScreen(
    data: AnuflixDashboardData,
    isWideScreen: Boolean,
    onBack: () -> Unit,
    onSelectItem: (MediaItem) -> Unit,
    onToggleWatchlist: (MediaItem, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text(
                text = "My Watchlist (${data.watchlistItems.size})",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
        }
        if (data.watchlistItems.isEmpty()) {
            EmptyStateBox(
                title = "Watchlist is empty",
                subtitle = "Tap the bookmark icon on any movie, series, or live channel to save it here."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isWideScreen) 170.dp else 148.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(data.watchlistItems, key = { "wl_${it.id}" }) { item ->
                    MediaPosterCard(
                        item = item,
                        isSaved = true,
                        onClick = { onSelectItem(item) },
                        onToggleWatchlist = { onToggleWatchlist(item, true) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateBox(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.BookmarkBorder,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}
