package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ContentType(val label: String) {
    MOVIE("Movies"),
    SERIES("Web Series"),
    LIVE_TV("Live TV"),
    OTT_LINK("OTT Hub");

    companion object {
        fun safeParse(raw: String): ContentType =
            entries.firstOrNull { it.name == raw } ?: MOVIE
    }
}

enum class MaturityRating(val label: String, val rank: Int) {
    U("U", 0),
    UA7("U/A 7+", 1),
    UA13("U/A 13+", 2),
    UA16("U/A 16+", 3),
    A("A 18+", 4);

    companion object {
        fun safeParse(raw: String): MaturityRating =
            entries.firstOrNull { it.name == raw } ?: U
    }
}

enum class CategoryKind(val label: String) {
    ALL("All"),
    MOVIE("Movies"),
    SERIES("Web Series"),
    LIVE_TV("Live TV");

    companion object {
        fun safeParse(raw: String): CategoryKind =
            entries.firstOrNull { it.name == raw } ?: ALL
    }
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Viewer",
    val email: String = "",
    val activeProfileId: String = "default_main",
    val parentalEnabled: Boolean = false,
    val parentalPin: String = "1234",
    val preferredLanguage: String = "Hindi",
    val promoCodeApplied: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ViewerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "Main",
    val kidsMode: Boolean = false,
    val avatarKey: String = "crimson",
    val language: String = "Hindi",
    val maxMaturity: String = "A",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val title: String = "",
    val contentType: String = "MOVIE",
    val language: String = "Hindi",
    @ServerTimestamp val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val title: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val profileId: String = "default_main",
    val episodeLabel: String = "",
    val language: String = "Hindi",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

@Keep
@IgnoreExtraProperties
data class MediaItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val contentType: String = "MOVIE",
    val category: String = "Action",
    val language: String = "Hindi",
    val maturityRating: String = "UA13",
    val platformName: String = "ANUFLIX Originals",
    val year: Long = 2026L,
    val rating: String = "4.6",
    val durationLabel: String = "2h 05m",
    val posterKey: String = "hero_cosmos",
    val posterUrl: String = "",
    val streamUrl: String = "",
    val deepLinkUrl: String = "",
    val episodesLabel: String = "",
    val subtitleLanguages: List<String> = listOf("Hindi", "English"),
    val featured: Boolean = false,
    val customItem: Boolean = false, // Local helper flag, NOT stored in Firestore
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HeroBanner(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badge: String = "FEATURED",
    val ctaLabel: String = "Watch Now",
    val contentId: String = "",
    val posterKey: String = "hero_cosmos",
    val imageUrl: String = "",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MediaCategory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val kind: String = "ALL",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class OttPlatform(
    val id: String,
    val name: String,
    val tagline: String,
    val officialUrl: String,
    val packageName: String,
    val accentHex: Long,
    val languages: String
)

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val textEn: String,
    val textHi: String
)
