package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryKind
import com.example.data.ContentType
import com.example.data.CuratedCatalog
import com.example.data.HeroBanner
import com.example.data.MaturityRating
import com.example.data.MediaItem
import com.example.data.ViewerProfile
import com.example.ui.AnuflixDashboardData
import com.example.ui.components.PromoWelcome50Banner
import com.example.ui.components.tvFocusable
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.IndigoHighlight
import com.example.ui.theme.KidsEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TealLive
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun profileColor(key: String): Color = when (key.lowercase()) {
    "kids" -> KidsEmerald
    "amber" -> AmberGold
    "teal" -> TealLive
    "indigo" -> IndigoHighlight
    else -> CrimsonPrimary
}

@Composable
fun HubScreen(
    data: AnuflixDashboardData,
    onSwitchProfile: (ViewerProfile) -> Unit,
    onAddProfile: (name: String, kidsMode: Boolean, language: String, maxMaturity: MaturityRating) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onUpdateParental: (enabled: Boolean, pin: String) -> Unit,
    onUpdateLanguage: (String) -> Unit,
    onApplyPromo: (String) -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenOttHub: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenCast: () -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit
) {
    var showAddProfile by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 0.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Account Header + Profile Switcher
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Profiles & Hub", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                        Text(
                            text = data.settings.email.ifBlank { data.settings.displayName },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out", style = MaterialTheme.typography.labelLarge)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(data.profiles, key = { it.id }) { prof ->
                        val active = prof.id == data.activeProfile.id
                        val accent = profileColor(prof.avatarKey)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) accent else OutlineSubtle,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .background(if (active) accent.copy(alpha = 0.14f) else SurfaceCard)
                                .tvFocusable(RoundedCornerShape(14.dp), accent)
                                .clickable { onSwitchProfile(prof) }
                                .padding(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.28f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (prof.kidsMode) Icons.Rounded.ChildCare else Icons.Rounded.Person,
                                    contentDescription = prof.name,
                                    tint = accent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = prof.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (prof.kidsMode) "KIDS U" else prof.maxMaturity,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) accent else TextSecondary
                            )
                        }
                    }
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .width(84.dp)
                                .height(106.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                                .background(SurfaceCard)
                                .tvFocusable(RoundedCornerShape(14.dp))
                                .clickable { showAddProfile = true }
                                .padding(10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add profile", tint = AmberGold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("Add", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                        }
                    }
                }
            }
        }

        // Quick Hub Grid Actions
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Watchlist",
                        subtitle = "${data.watchlistItems.size} saved",
                        icon = Icons.Rounded.Bookmark,
                        accent = AmberGold,
                        onClick = onOpenWatchlist,
                        modifier = Modifier.weight(1f)
                    )
                    HubActionTile(
                        title = "OTT Hub",
                        subtitle = "6 official apps",
                        icon = Icons.Rounded.Apps,
                        accent = TealLive,
                        onClick = onOpenOttHub,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HubActionTile(
                        title = "Admin Panel",
                        subtitle = "Movies & Banners",
                        icon = Icons.Rounded.AdminPanelSettings,
                        accent = CrimsonPrimary,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_admin_panel_tile")
                    )
                    HubActionTile(
                        title = "Cast to TV",
                        subtitle = "Chromecast / LED",
                        icon = Icons.Rounded.Cast,
                        accent = IndigoHighlight,
                        onClick = onOpenCast,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Parental Control Card
        item {
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(KidsEmerald.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Shield, null, tint = KidsEmerald)
                        }
                        Column {
                            Text("Parental Control", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(
                                text = if (data.settings.parentalEnabled) "Locked • Max U/A 13+ on adult profiles"
                                else "Off • Tap toggle or update PIN",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = { showPinDialog = true }) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Change PIN", tint = AmberGold)
                    }
                    Switch(
                        checked = data.settings.parentalEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateParental(enabled, data.settings.parentalPin)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = KidsEmerald)
                    )
                }
            }
        }

        // Preferred Language Selector
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Translate, null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Text("Preferred Language", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CuratedCatalog.supportedLanguages.filter { it != "All" }) { lang ->
                        FilterChip(
                            selected = data.settings.preferredLanguage == lang,
                            onClick = { onUpdateLanguage(lang) },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberGold,
                                selectedLabelColor = ObsidianBg,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        // Promo Code WELCOME50
        item {
            PromoWelcome50Banner(
                appliedCode = data.settings.promoCodeApplied,
                onApplyCode = onApplyPromo,
                onCopyMessage = onNotify
            )
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showAddProfile) {
        AddProfileDialog(
            onDismiss = { showAddProfile = false },
            onSave = { name, kids, lang, maturity ->
                onAddProfile(name, kids, lang, maturity)
                showAddProfile = false
            }
        )
    }

    if (showPinDialog) {
        ParentalPinDialog(
            currentEnabled = data.settings.parentalEnabled,
            onDismiss = { showPinDialog = false },
            onSave = { enabled, pin ->
                onUpdateParental(enabled, pin)
                showPinDialog = false
            }
        )
    }
}

@Composable
private fun HubActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        color = SurfaceCard,
        shape = shape,
        modifier = modifier
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .tvFocusable(shape, accent)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun AddProfileDialog(
    onDismiss: () -> Unit,
    onSave: (String, Boolean, String, MaturityRating) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var kidsMode by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf("Hindi") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        title = { Text("Create Viewer Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kids Safe Mode (U only)", color = TextPrimary)
                    Switch(checked = kidsMode, onCheckedChange = { kidsMode = it })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Hindi", "English", "Tamil", "Telugu")) { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(name.trim(), kidsMode, language, if (kidsMode) MaturityRating.U else MaturityRating.A)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun ParentalPinDialog(
    currentEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (Boolean, String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var enabled by remember { mutableStateOf(currentEnabled) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        title = { Text("Parental Control PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter(Char::isDigit).take(6) },
                    label = { Text("New 4–6 digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enable Parental Lock", color = TextPrimary)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(enabled, pin.ifBlank { "1234" }) },
                colors = ButtonDefaults.buttonColors(containerColor = KidsEmerald, contentColor = ObsidianBg)
            ) { Text("Save PIN") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

// ============================================================
// ADMIN PANEL (Movies, Web Series, Live TV, Banners, Categories)
// ============================================================
@Composable
fun AdminPanelScreen(
    data: AnuflixDashboardData,
    onBack: () -> Unit,
    onSaveContent: (existingId: String?, item: MediaItem) -> Unit,
    onDeleteContent: (contentId: String, title: String) -> Unit,
    onSaveBanner: (existingId: String?, banner: HeroBanner) -> Unit,
    onDeleteBanner: (bannerId: String) -> Unit,
    onSaveCategory: (name: String, kind: CategoryKind, sortOrder: Long) -> Unit,
    onDeleteCategory: (categoryId: String) -> Unit
) {
    BackHandler(onBack = onBack)
    var tabIndex by remember { mutableIntStateOf(0) } // 0=Content, 1=Banners, 2=Categories
    var editingItem by remember { mutableStateOf<MediaItem?>(null) }
    var showContentDialog by remember { mutableStateOf(false) }
    var showBannerDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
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
                Column(modifier = Modifier.weight(1f)) {
                    Text("Admin Panel", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("Manage Movies, Banners & Categories (Cloud Synced)", style = MaterialTheme.typography.bodySmall, color = AmberGold)
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                listOf("Content (${data.customContent.size})", "Banners (${data.customBanners.size})", "Categories (${data.customCategories.size})")
                    .forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = tabIndex == idx,
                            onClick = { tabIndex = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, 3),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = CrimsonPrimary,
                                activeContentColor = TextPrimary,
                                inactiveContainerColor = SurfaceCard,
                                inactiveContentColor = TextSecondary
                            )
                        ) { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                    }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tabIndex) {
                    0 -> {
                        if (data.customContent.isEmpty()) {
                            item {
                                AdminHintCard("Tap + to publish your own Movie, Web Series, Live TV channel, or official OTT link to the live app catalog.")
                            }
                        }
                        items(data.customContent, key = { it.id }) { item ->
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                        Text("${item.contentType} • ${item.language} • ${item.category} • ${item.maturityRating}", style = MaterialTheme.typography.bodySmall, color = AmberGold)
                                    }
                                    IconButton(onClick = {
                                        editingItem = item
                                        showContentDialog = true
                                    }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = TealLive) }
                                    IconButton(onClick = { onDeleteContent(item.id, item.title) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CrimsonPrimary)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (data.customBanners.isEmpty()) {
                            item {
                                AdminHintCard("Tap + to create a custom Home Hero Banner highlighting your featured movie, series, or event.")
                            }
                        }
                        items(data.customBanners, key = { it.id }) { banner ->
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(banner.badge, style = MaterialTheme.typography.labelSmall, color = AmberGold)
                                        Text(banner.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                        Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { onDeleteBanner(banner.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete banner", tint = CrimsonPrimary)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (data.customCategories.isEmpty()) {
                            item {
                                AdminHintCard("Tap + to add custom genres or browse categories (e.g. Bhojpuri, Anime, Sports, Devotional).")
                            }
                        }
                        items(data.customCategories, key = { it.id }) { cat ->
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, OutlineSubtle, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                        Text("Type: ${cat.kind}", style = MaterialTheme.typography.bodySmall, color = TealLive)
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete category", tint = CrimsonPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                when (tabIndex) {
                    0 -> {
                        editingItem = null
                        showContentDialog = true
                    }
                    1 -> showBannerDialog = true
                    else -> showCategoryDialog = true
                }
            },
            containerColor = CrimsonPrimary,
            contentColor = TextPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("admin_add_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add new entry")
        }
    }

    if (showContentDialog) {
        AdminContentDialog(
            existing = editingItem,
            onDismiss = { showContentDialog = false },
            onSave = { existingId, item ->
                onSaveContent(existingId, item)
                showContentDialog = false
            }
        )
    }
    if (showBannerDialog) {
        AdminBannerDialog(
            onDismiss = { showBannerDialog = false },
            onSave = { banner ->
                onSaveBanner(null, banner)
                showBannerDialog = false
            }
        )
    }
    if (showCategoryDialog) {
        AdminCategoryDialog(
            onDismiss = { showCategoryDialog = false },
            onSave = { name, kind ->
                onSaveCategory(name, kind, (data.customCategories.size + 10).toLong())
                showCategoryDialog = false
            }
        )
    }
}

@Composable
private fun AdminHintCard(text: String) {
    Surface(
        color = SurfaceElevated.copy(alpha = 0.7f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun AdminContentDialog(
    existing: MediaItem?,
    onDismiss: () -> Unit,
    onSave: (String?, MediaItem) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var contentType by remember { mutableStateOf(existing?.contentType ?: ContentType.MOVIE.name) }
    var category by remember { mutableStateOf(existing?.category ?: "Action") }
    var language by remember { mutableStateOf(existing?.language ?: "Hindi") }
    var maturity by remember { mutableStateOf(existing?.maturityRating ?: MaturityRating.UA13.name) }
    var platformName by remember { mutableStateOf(existing?.platformName ?: "ANUFLIX Originals") }
    var durationLabel by remember { mutableStateOf(existing?.durationLabel ?: "2h 05m") }
    var posterKey by remember { mutableStateOf(existing?.posterKey ?: "hero_cosmos") }
    var posterUrl by remember { mutableStateOf(existing?.posterUrl.orEmpty()) }
    var streamUrl by remember { mutableStateOf(existing?.streamUrl.orEmpty()) }
    var deepLinkUrl by remember { mutableStateOf(existing?.deepLinkUrl.orEmpty()) }
    var featured by remember { mutableStateOf(existing?.featured ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        title = { Text(if (existing == null) "Add Title" else "Edit Title") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(title, { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Description *") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(ContentType.MOVIE, ContentType.SERIES, ContentType.LIVE_TV)) { ct ->
                        FilterChip(
                            selected = contentType == ct.name,
                            onClick = { contentType = ct.name },
                            label = { Text(ct.label) }
                        )
                    }
                }
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Hindi", "English", "Tamil", "Telugu", "Punjabi")) { lang ->
                        FilterChip(selected = language == lang, onClick = { language = lang }, label = { Text(lang) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MaturityRating.entries) { m ->
                        FilterChip(selected = maturity == m.name, onClick = { maturity = m.name }, label = { Text(m.label) })
                    }
                }
                OutlinedTextField(platformName, { platformName = it }, label = { Text("Platform / Channel") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(durationLabel, { durationLabel = it }, label = { Text("Duration / Episodes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Artwork Preset", style = MaterialTheme.typography.labelMedium, color = AmberGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("hero_cosmos", "poster_monsoon", "poster_himalaya", "poster_cyber")) { key ->
                        FilterChip(selected = posterKey == key, onClick = { posterKey = key }, label = { Text(key.substringAfter("_")) })
                    }
                }
                OutlinedTextField(posterUrl, { posterUrl = it }, label = { Text("Custom Poster URL (optional https)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(streamUrl, { streamUrl = it }, label = { Text("Stream URL (optional https mp4/m3u8)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(deepLinkUrl, { deepLinkUrl = it }, label = { Text("Official OTT Link (optional https)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Feature in Trending", color = TextPrimary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && description.isNotBlank()) {
                        onSave(
                            existing?.id,
                            MediaItem(
                                title = title.trim(),
                                description = description.trim(),
                                contentType = contentType,
                                category = category.trim().ifBlank { "Drama" },
                                language = language,
                                maturityRating = maturity,
                                platformName = platformName.trim().ifBlank { "ANUFLIX Originals" },
                                year = 2026L,
                                rating = if (contentType == ContentType.LIVE_TV.name) "LIVE" else "4.8",
                                durationLabel = durationLabel.trim().ifBlank { "2h 00m" },
                                posterKey = posterKey,
                                posterUrl = posterUrl.trim(),
                                streamUrl = streamUrl.trim(),
                                deepLinkUrl = deepLinkUrl.trim(),
                                subtitleLanguages = listOf("Hindi", "English"),
                                featured = featured
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AdminBannerDialog(
    onDismiss: () -> Unit,
    onSave: (HeroBanner) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badge by remember { mutableStateOf("PREMIERE") }
    var ctaLabel by remember { mutableStateOf("Watch Now") }
    var posterKey by remember { mutableStateOf("hero_cosmos") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        title = { Text("Add Hero Banner") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Banner Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(subtitle, { subtitle = it }, label = { Text("Subtitle") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(badge, { badge = it }, label = { Text("Badge") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ctaLabel, { ctaLabel = it }, label = { Text("Button Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("hero_cosmos", "poster_monsoon", "poster_himalaya", "poster_cyber")) { key ->
                        FilterChip(selected = posterKey == key, onClick = { posterKey = key }, label = { Text(key.substringAfter("_")) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            HeroBanner(
                                title = title.trim(),
                                subtitle = subtitle.trim().ifBlank { "Now streaming on ANUFLIX OTT" },
                                badge = badge.trim().ifBlank { "FEATURED" },
                                ctaLabel = ctaLabel.trim().ifBlank { "Watch Now" },
                                contentId = "mov_orbit_dawn",
                                posterKey = posterKey,
                                sortOrder = 0L
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Publish") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun AdminCategoryDialog(
    onDismiss: () -> Unit,
    onSave: (String, CategoryKind) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(CategoryKind.ALL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
        title = { Text("Add Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Category Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CategoryKind.entries) { k ->
                        FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), kind) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
