package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CuratedCatalog
import com.example.data.HeroBanner
import com.example.data.MaturityRating
import com.example.data.MediaItem
import com.example.data.OttPlatform
import com.example.data.WatchProgress
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.KidsEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineFocus
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TealLive
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Adds Android TV / D-pad remote focus highlight with subtle zoom and amber ring.
 */
fun Modifier.tvFocusable(
    shape: Shape = RoundedCornerShape(14.dp),
    focusColor: Color = OutlineFocus
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.04f else 1f,
        animationSpec = spring(stiffness = 450f, dampingRatio = 0.75f),
        label = "tv_focus_scale"
    )
    this
        .scale(scale)
        .onFocusChanged { isFocused = it.isFocused }
        .then(
            if (isFocused) Modifier.border(2.5.dp, focusColor, shape)
            else Modifier
        )
        .focusable()
}

fun resolvePosterDrawable(posterKey: String): Int = when (posterKey.lowercase()) {
    "poster_monsoon" -> R.drawable.img_poster_monsoon
    "poster_himalaya" -> R.drawable.img_poster_himalaya
    "poster_cyber" -> R.drawable.img_poster_cyber
    else -> R.drawable.img_hero_cosmos
}

@Composable
fun MediaPosterImage(
    posterKey: String,
    posterUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackRes = resolvePosterDrawable(posterKey)
    if (posterUrl.startsWith("https://") || posterUrl.startsWith("http://")) {
        AsyncImage(
            model = posterUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = painterResource(fallbackRes),
            error = painterResource(fallbackRes)
        )
    } else {
        Image(
            painter = painterResource(fallbackRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

fun openOfficialOttLink(context: Context, url: String, packageName: String? = null, onError: (String) -> Unit) {
    val safeUrl = url.trim()
    if (!safeUrl.startsWith("https://") && !safeUrl.startsWith("http://")) {
        onError("Invalid link URL")
        return
    }
    try {
        if (!packageName.isNullOrBlank()) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
                return
            }
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onError("No browser or official app found to open link.")
    } catch (_: Exception) {
        onError("Unable to open official link right now.")
    }
}

fun copyPromoCode(context: Context, code: String, onDone: (String) -> Unit) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    if (clipboard != null) {
        clipboard.setPrimaryClip(ClipData.newPlainText("ANUFLIX Promo Code", code))
        onDone("Promo code $code copied!")
    } else {
        onDone("Use promo code: $code")
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.tvFocusable(RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberGold
                )
            }
        }
    }
}

@Composable
fun HeroBannerCard(
    banner: HeroBanner,
    isSaved: Boolean,
    isWideScreen: Boolean,
    onPlayClick: () -> Unit,
    onToggleWatchlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isWideScreen) 360.dp else 290.dp)
            .clip(shape)
            .border(1.dp, OutlineSubtle, shape)
            .tvFocusable(shape)
            .clickable(onClick = onPlayClick)
            .testTag("hero_banner_card")
    ) {
        MediaPosterImage(
            posterKey = banner.posterKey,
            posterUrl = banner.imageUrl,
            contentDescription = banner.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xE8090C12), Color(0x88090C12), Color(0x22090C12))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x55090C12), Color(0xF5090C12))
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(if (isWideScreen) 28.dp else 18.dp)
                .fillMaxWidth(if (isWideScreen) 0.65f else 0.94f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = CrimsonPrimary,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = banner.badge.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = SurfaceElevated.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "4K HDR • SUBS",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = banner.title,
                style = if (isWideScreen) MaterialTheme.typography.displayLarge else MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = banner.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(RoundedCornerShape(14.dp))
                        .testTag("hero_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(banner.ctaLabel, style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onToggleWatchlist,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(RoundedCornerShape(14.dp))
                        .testTag("hero_watchlist_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Toggle Watchlist",
                        tint = if (isSaved) AmberGold else TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSaved) "Saved" else "Watchlist",
                        color = if (isSaved) AmberGold else TextPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun MediaPosterCard(
    item: MediaItem,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleWatchlist: () -> Unit,
    width: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val maturity = MaturityRating.safeParse(item.maturityRating)
    Column(
        modifier = modifier
            .width(width)
            .clip(shape)
            .background(SurfaceCard)
            .border(1.dp, OutlineSubtle.copy(alpha = 0.7f), shape)
            .tvFocusable(shape)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        ) {
            MediaPosterImage(
                posterKey = item.posterKey,
                posterUrl = item.posterUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x55000000), Color.Transparent, Color(0xCC090C12))
                        )
                    )
            )
            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = if (maturity == MaturityRating.U) KidsEmerald.copy(alpha = 0.9f)
                    else ObsidianBg.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = maturity.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (maturity == MaturityRating.U) ObsidianBg else TextPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                IconButton(
                    onClick = onToggleWatchlist,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Watchlist ${item.title}",
                            tint = if (isSaved) AmberGold else TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            // Bottom rating chip
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (item.rating == "LIVE") CrimsonPrimary else ObsidianBg.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (item.rating != "LIVE") {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = item.rating,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }
                if (item.customItem) {
                    Surface(
                        color = TealLive.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "ADMIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBg,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${item.language} • ${item.category}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ContinueWatchingCard(
    progress: WatchProgress,
    item: MediaItem,
    onResumeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .width(236.dp)
            .clip(shape)
            .background(SurfaceCard)
            .border(1.dp, OutlineSubtle, shape)
            .tvFocusable(shape)
            .clickable(onClick = onResumeClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                MediaPosterImage(
                    posterKey = item.posterKey,
                    posterUrl = item.posterUrl,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xBB090C12))
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CrimsonPrimary.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume ${item.title}",
                        tint = TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.progressFraction.coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.BottomCenter),
                    color = CrimsonPrimary,
                    trackColor = SurfaceElevated.copy(alpha = 0.7f)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val pct = (progress.progressFraction * 100).toInt().coerceIn(1, 100)
                Text(
                    text = "${if (progress.episodeLabel.isNotBlank()) "${progress.episodeLabel} • " else ""}$pct% watched",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LiveChannelCard(
    channel: MediaItem,
    onWatchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .width(220.dp)
            .clip(shape)
            .background(SurfaceCard)
            .border(1.dp, OutlineSubtle, shape)
            .tvFocusable(shape)
            .clickable(onClick = onWatchClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                MediaPosterImage(
                    posterKey = channel.posterKey,
                    posterUrl = channel.posterUrl,
                    contentDescription = channel.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color(0x44000000), Color(0xCC090C12)))
                        )
                )
                Surface(
                    color = CrimsonPrimary,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(TextPrimary)
                        )
                        Text("LIVE", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
                Text(
                    text = channel.durationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberGold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = channel.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${channel.platformName} • ${channel.language}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun OttPlatformTile(
    platform: OttPlatform,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val accent = Color(platform.accentHex)
    Surface(
        color = SurfaceCard,
        shape = shape,
        modifier = modifier
            .width(156.dp)
            .border(1.dp, accent.copy(alpha = 0.45f), shape)
            .tvFocusable(shape, accent)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = platform.name.take(1),
                        style = MaterialTheme.typography.titleLarge,
                        color = accent
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open ${platform.name}",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = platform.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1
            )
            Text(
                text = platform.tagline,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PromoWelcome50Banner(
    appliedCode: String,
    onApplyCode: (String) -> Unit,
    onCopyMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(20.dp)
    val isApplied = appliedCode.equals(CuratedCatalog.DEMO_PROMO_CODE, ignoreCase = true)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF28121E), Color(0xFF1A1F33), Color(0xFF0E2926))
                )
            )
            .border(1.dp, AmberGold.copy(alpha = 0.45f), shape)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PROMO CODE • 50% OFF FIRST MONTH",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CuratedCatalog.DEMO_PROMO_CODE,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                }
                if (isApplied) {
                    Surface(
                        color = TealLive.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = TealLive, modifier = Modifier.size(14.dp))
                            Text("APPLIED", style = MaterialTheme.typography.labelSmall, color = TealLive)
                        }
                    }
                }
            }
            Text(
                text = "Demo promotional code. Real billing ke liye Payment & Subscription backend me connect karein.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { copyPromoCode(context, CuratedCatalog.DEMO_PROMO_CODE, onCopyMessage) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(RoundedCornerShape(12.dp))
                        .testTag("copy_promo_code_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Code", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { onApplyCode(CuratedCatalog.DEMO_PROMO_CODE) },
                    enabled = !isApplied,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .tvFocusable(RoundedCornerShape(12.dp))
                        .testTag("apply_promo_code_button")
                ) {
                    Text(
                        text = if (isApplied) "Saved (Demo)" else "Apply Demo",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isApplied) TealLive else TextPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MediaDetailBottomSheet(
    item: MediaItem,
    isSaved: Boolean,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onCastClick: () -> Unit,
    onLinkError: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                MediaPosterImage(
                    posterKey = item.posterKey,
                    posterUrl = item.posterUrl,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC090C12))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = item.platformName,
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberGold
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoTag(MaturityRating.safeParse(item.maturityRating).label)
                InfoTag("${item.year}")
                InfoTag(item.durationLabel)
                InfoTag(item.language, Icons.Rounded.Translate)
                if (item.subtitleLanguages.isNotEmpty()) {
                    InfoTag("Subs: ${item.subtitleLanguages.joinToString(", ")}", Icons.Rounded.Subtitles)
                }
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onPlayNow()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, contentColor = TextPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("detail_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play Now", style = MaterialTheme.typography.titleMedium)
                }

                OutlinedButton(
                    onClick = onToggleWatchlist,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Watchlist",
                        tint = if (isSaved) AmberGold else TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = onCastClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Rounded.Cast, contentDescription = "Cast to TV", tint = TextPrimary)
                }
            }

            if (item.deepLinkUrl.isNotBlank()) {
                OutlinedButton(
                    onClick = { openOfficialOttLink(context, item.deepLinkUrl, null, onLinkError) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Official Platform Link", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun InfoTag(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, null, tint = AmberGold, modifier = Modifier.size(13.dp))
            }
            Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
fun CastSupportDialog(
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = { Icon(Icons.Rounded.Cast, contentDescription = null, tint = AmberGold, modifier = Modifier.size(32.dp)) },
        title = { Text("Cast to Smart / LED TV") },
        text = {
            Text(
                "Apne Android LED TV ya Chromecast-enabled display ko same Wi-Fi par connect karein aur neeche diye button se Android Cast Settings kholein."
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_CAST_SETTINGS))
                    } catch (_: Exception) {
                        onFeedback("Cast settings not available on this device/emulator.")
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("Open Cast Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}
