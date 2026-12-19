package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnuflixRepository
import com.example.data.CategoryKind
import com.example.data.ContentType
import com.example.data.CuratedCatalog
import com.example.data.HeroBanner
import com.example.data.MaturityRating
import com.example.data.MediaCategory
import com.example.data.MediaItem
import com.example.data.UiState
import com.example.data.UserSettings
import com.example.data.ViewerProfile
import com.example.data.WatchProgress
import com.example.data.WatchlistEntry
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
    HOME("Home"),
    MOVIES("Movies"),
    LIVE_TV("Live TV"),
    SEARCH("Search"),
    HUB("Hub")
}

data class AnuflixDashboardData(
    val settings: UserSettings,
    val profiles: List<ViewerProfile>,
    val activeProfile: ViewerProfile,
    val allCatalog: List<MediaItem>,
    val visibleCatalog: List<MediaItem>,
    val banners: List<HeroBanner>,
    val categories: List<MediaCategory>,
    val customContent: List<MediaItem>,
    val customBanners: List<HeroBanner>,
    val customCategories: List<MediaCategory>,
    val watchlistIds: Set<String>,
    val watchlistItems: List<MediaItem>,
    val continueWatching: List<Pair<WatchProgress, MediaItem>>
)

class AnuflixViewModel(
    private val repository: AnuflixRepository,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String?
) : ViewModel() {

    private val _selectedDestination = MutableStateFlow(AppDestination.HOME)
    val selectedDestination: StateFlow<AppDestination> = _selectedDestination.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("All")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activePlayerItem = MutableStateFlow<MediaItem?>(null)
    val activePlayerItem: StateFlow<MediaItem?> = _activePlayerItem.asStateFlow()

    private val _showProfileAdminPage = MutableStateFlow(false)
    val showAdminPanel: StateFlow<Boolean> = _showProfileAdminPage.asStateFlow()

    private val _showWatchlistPage = MutableStateFlow(false)
    val showWatchlistPage: StateFlow<Boolean> = _showWatchlistPage.asStateFlow()

    private val _showOttHubPage = MutableStateFlow(false)
    val showOttHubPage: StateFlow<Boolean> = _showOttHubPage.asStateFlow()

    private val _parentalUnlockedForSession = MutableStateFlow(false)
    val parentalUnlockedForSession: StateFlow<Boolean> = _parentalUnlockedForSession.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private fun <T> Flow<T>.unwrapFirestoreToUiState(tag: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Stream error in $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to sync $tag"))
            }

    private val settingsFlow: Flow<UserSettings> =
        repository.observeUserSettings(currentUserId)
            .map {
                it ?: UserSettings(
                    userId = currentUserId,
                    displayName = userDisplayName.ifBlank { "ANUFLIX Viewer" },
                    email = userEmail.orEmpty()
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Settings sync error", fsError ?: error)
                emit(
                    UserSettings(
                        userId = currentUserId,
                        displayName = userDisplayName.ifBlank { "ANUFLIX Viewer" },
                        email = userEmail.orEmpty()
                    )
                )
            }

    private val profilesFlow: Flow<List<ViewerProfile>> =
        repository.observeProfiles(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Profiles sync error", fsError ?: error)
                emit(emptyList())
            }

    private val watchlistFlow: Flow<List<WatchlistEntry>> =
        repository.observeWatchlist(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Watchlist sync error", fsError ?: error)
                emit(emptyList())
            }

    private val progressFlow: Flow<List<WatchProgress>> =
        repository.observeProgress(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Progress sync error", fsError ?: error)
                emit(emptyList())
            }

    private val customContentFlow: Flow<List<MediaItem>> =
        repository.observeCustomContent(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Custom content sync error", fsError ?: error)
                emit(emptyList())
            }

    private val customBannersFlow: Flow<List<HeroBanner>> =
        repository.observeCustomBanners(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Custom banners sync error", fsError ?: error)
                emit(emptyList())
            }

    private val customCategoriesFlow: Flow<List<MediaCategory>> =
        repository.observeCustomCategories(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                Log.w(TAG, "Custom categories sync error", fsError ?: error)
                emit(emptyList())
            }

    private val accountBundleFlow = combine(
        settingsFlow,
        profilesFlow,
        watchlistFlow,
        progressFlow
    ) { settings, profiles, watchlist, progress ->
        AccountBundle(settings, profiles, watchlist, progress)
    }

    private val catalogBundleFlow = combine(
        customContentFlow,
        customBannersFlow,
        customCategoriesFlow
    ) { customContent, customBanners, customCategories ->
        CatalogBundle(customContent, customBanners, customCategories)
    }

    val dashboardState: StateFlow<UiState<AnuflixDashboardData>> =
        combine(accountBundleFlow, catalogBundleFlow) { acct, cat ->
            val effectiveProfiles = acct.profiles.ifEmpty {
                listOf(
                    ViewerProfile(
                        id = "profile_main",
                        userId = currentUserId,
                        name = userDisplayName.split(" ").firstOrNull().orEmpty().ifBlank { "Main" },
                        kidsMode = false,
                        avatarKey = "crimson",
                        language = acct.settings.preferredLanguage,
                        maxMaturity = MaturityRating.A.name
                    ),
                    ViewerProfile(
                        id = "profile_kids",
                        userId = currentUserId,
                        name = "Kids",
                        kidsMode = true,
                        avatarKey = "kids",
                        language = "Hindi",
                        maxMaturity = MaturityRating.U.name
                    )
                )
            }
            val activeProfile = effectiveProfiles.firstOrNull { it.id == acct.settings.activeProfileId }
                ?: effectiveProfiles.first()

            val mergedCatalog = (cat.customContent + CuratedCatalog.defaultMediaItems)
            val maxAllowedRank = when {
                activeProfile.kidsMode -> MaturityRating.U.rank
                acct.settings.parentalEnabled -> MaturityRating.safeParse(activeProfile.maxMaturity).rank.coerceAtMost(MaturityRating.UA13.rank)
                else -> MaturityRating.safeParse(activeProfile.maxMaturity).rank
            }
            val visibleCatalog = mergedCatalog.filter {
                MaturityRating.safeParse(it.maturityRating).rank <= maxAllowedRank
            }

            val mergedBanners = (cat.customBanners + CuratedCatalog.defaultBanners)
                .sortedBy { it.sortOrder }
            val mergedCategories = (CuratedCatalog.defaultCategories + cat.customCategories)
                .distinctBy { it.name.lowercase() }
                .sortedBy { it.sortOrder }

            val watchlistIds = acct.watchlist.map { it.contentId }.toSet()
            val watchlistItems = visibleCatalog.filter { it.id in watchlistIds }

            val catalogById = mergedCatalog.associateBy { it.id }
            val continueWatching = acct.progress
                .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                .mapNotNull { prog ->
                    val item = catalogById[prog.contentId] ?: return@mapNotNull null
                    if (MaturityRating.safeParse(item.maturityRating).rank > maxAllowedRank) null
                    else prog to item
                }

            AnuflixDashboardData(
                settings = acct.settings,
                profiles = effectiveProfiles,
                activeProfile = activeProfile,
                allCatalog = mergedCatalog,
                visibleCatalog = visibleCatalog,
                banners = mergedBanners,
                categories = mergedCategories,
                customContent = cat.customContent,
                customBanners = cat.customBanners,
                customCategories = cat.customCategories,
                watchlistIds = watchlistIds,
                watchlistItems = watchlistItems,
                continueWatching = continueWatching
            )
        }
            .unwrapFirestoreToUiState("ANUFLIX Dashboard")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(userDisplayName, userEmail)
        }
    }

    // --- Navigation Helpers ---
    fun selectDestination(destination: AppDestination) {
        _showProfileAdminPage.value = false
        _showWatchlistPage.value = false
        _showOttHubPage.value = false
        _selectedDestination.value = destination
    }

    fun openAdminPanel() {
        _showWatchlistPage.value = false
        _showOttHubPage.value = false
        _showProfileAdminPage.value = true
    }

    fun openWatchlistPage() {
        _showProfileAdminPage.value = false
        _showOttHubPage.value = false
        _showWatchlistPage.value = true
    }

    fun openOttHubPage() {
        _showProfileAdminPage.value = false
        _showWatchlistPage.value = false
        _showOttHubPage.value = true
    }

    fun closeSubPages() {
        _showProfileAdminPage.value = false
        _showWatchlistPage.value = false
        _showOttHubPage.value = false
    }

    fun setLanguageFilter(lang: String) {
        _selectedLanguage.value = lang
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openPlayer(item: MediaItem) {
        _activePlayerItem.value = item
    }

    fun closePlayer() {
        _activePlayerItem.value = null
    }

    fun notify(message: String) {
        _snackbarMessage.tryEmit(message)
    }

    // --- Cloud Mutations ---
    fun toggleWatchlist(item: MediaItem, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleWatchlist(item, isCurrentlySaved)
                .onSuccess {
                    _snackbarMessage.tryEmit(
                        if (isCurrentlySaved) "Removed \"${item.title}\" from Watchlist"
                        else "Added \"${item.title}\" to Watchlist"
                    )
                }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Watchlist update failed") }
        }
    }

    fun saveWatchProgress(item: MediaItem, positionMs: Long, durationMs: Long, profileId: String) {
        if (durationMs <= 0L) return
        viewModelScope.launch {
            repository.saveProgress(item, positionMs, durationMs, profileId)
        }
    }

    fun switchProfile(profile: ViewerProfile) {
        viewModelScope.launch {
            repository.updateUserSettings(mapOf("activeProfileId" to profile.id))
                .onSuccess {
                    _parentalUnlockedForSession.value = false
                    _snackbarMessage.tryEmit(
                        if (profile.kidsMode) "Switched to Kids Safe Mode (${profile.name})"
                        else "Switched profile to ${profile.name}"
                    )
                }
                .onFailure { _snackbarMessage.tryEmit("Failed to switch profile") }
        }
    }

    fun addProfile(name: String, kidsMode: Boolean, language: String, maxMaturity: MaturityRating) {
        viewModelScope.launch {
            val avatar = if (kidsMode) "kids" else listOf("crimson", "amber", "teal", "indigo").random()
            val effectiveMaturity = if (kidsMode) MaturityRating.U else maxMaturity
            repository.saveProfile(
                existingId = null,
                name = name,
                kidsMode = kidsMode,
                avatarKey = avatar,
                language = language,
                maxMaturity = effectiveMaturity.name
            )
                .onSuccess { _snackbarMessage.tryEmit("Profile \"$name\" created") }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Could not create profile") }
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
                .onSuccess { _snackbarMessage.tryEmit("Profile removed") }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Could not delete profile") }
        }
    }

    fun updateParentalControl(enabled: Boolean, pin: String) {
        viewModelScope.launch {
            val cleanPin = pin.filter { it.isDigit() }.take(6)
            if (cleanPin.length < 4) {
                _snackbarMessage.tryEmit("PIN must be at least 4 digits.")
                return@launch
            }
            repository.updateUserSettings(
                mapOf("parentalEnabled" to enabled, "parentalPin" to cleanPin)
            )
                .onSuccess {
                    _snackbarMessage.tryEmit(
                        if (enabled) "Parental Control enabled" else "Parental Control turned off"
                    )
                }
                .onFailure { _snackbarMessage.tryEmit("Failed to update Parental Control") }
        }
    }

    fun updatePreferredLanguage(language: String) {
        viewModelScope.launch {
            repository.updateUserSettings(mapOf("preferredLanguage" to language))
                .onSuccess { _snackbarMessage.tryEmit("Preferred language set to $language") }
                .onFailure { _snackbarMessage.tryEmit("Failed to save language preference") }
        }
    }

    fun applyPromoCode(code: String) {
        viewModelScope.launch {
            val normalized = code.trim().uppercase()
            if (normalized != CuratedCatalog.DEMO_PROMO_CODE) {
                _snackbarMessage.tryEmit("Invalid code. Try ${CuratedCatalog.DEMO_PROMO_CODE} (demo).")
                return@launch
            }
            repository.updateUserSettings(mapOf("promoCodeApplied" to normalized))
                .onSuccess {
                    _snackbarMessage.tryEmit("Demo promo WELCOME50 saved (50% OFF first month demo)")
                }
                .onFailure { _snackbarMessage.tryEmit("Could not apply promo code") }
        }
    }

    // --- Admin Panel CRUD ---
    fun saveAdminContent(existingId: String?, item: MediaItem) {
        viewModelScope.launch {
            repository.saveCustomContent(existingId, item)
                .onSuccess {
                    _snackbarMessage.tryEmit(
                        if (existingId == null) "Added \"${item.title}\" to ANUFLIX catalog"
                        else "Updated \"${item.title}\""
                    )
                }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Failed to save item") }
        }
    }

    fun deleteAdminContent(contentId: String, title: String) {
        viewModelScope.launch {
            repository.deleteCustomContent(contentId)
                .onSuccess { _snackbarMessage.tryEmit("Deleted \"$title\"") }
                .onFailure { _snackbarMessage.tryEmit("Failed to delete item") }
        }
    }

    fun saveAdminBanner(existingId: String?, banner: HeroBanner) {
        viewModelScope.launch {
            repository.saveCustomBanner(existingId, banner)
                .onSuccess { _snackbarMessage.tryEmit("Banner saved to Home carousel") }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Failed to save banner") }
        }
    }

    fun deleteAdminBanner(bannerId: String) {
        viewModelScope.launch {
            repository.deleteCustomBanner(bannerId)
                .onSuccess { _snackbarMessage.tryEmit("Banner removed") }
                .onFailure { _snackbarMessage.tryEmit("Failed to delete banner") }
        }
    }

    fun saveAdminCategory(name: String, kind: CategoryKind, sortOrder: Long) {
        viewModelScope.launch {
            repository.saveCustomCategory(name, kind, sortOrder)
                .onSuccess { _snackbarMessage.tryEmit("Category \"$name\" added") }
                .onFailure { _snackbarMessage.tryEmit(it.localizedMessage ?: "Failed to add category") }
        }
    }

    fun deleteAdminCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCustomCategory(categoryId)
                .onSuccess { _snackbarMessage.tryEmit("Category deleted") }
                .onFailure { _snackbarMessage.tryEmit("Failed to delete category") }
        }
    }

    private data class AccountBundle(
        val settings: UserSettings,
        val profiles: List<ViewerProfile>,
        val watchlist: List<WatchlistEntry>,
        val progress: List<WatchProgress>
    )

    private data class CatalogBundle(
        val customContent: List<MediaItem>,
        val customBanners: List<HeroBanner>,
        val customCategories: List<MediaCategory>
    )

    companion object {
        private const val TAG = "AnuflixVM"
    }
}
