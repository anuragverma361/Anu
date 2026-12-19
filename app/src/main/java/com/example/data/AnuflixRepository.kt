package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AnuflixRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud data.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun safeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        return cleaned.ifBlank { "item_${UUID.randomUUID().toString().take(8)}" }
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Real-time Streams ---
    fun observeUserSettings(uid: String): Flow<UserSettings?> = flow {
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { it.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    fun observeProfiles(uid: String): Flow<List<ViewerProfile>> = flow {
        val path = "users/$uid/profiles"
        emitAll(
            userDoc(uid).collection("profiles").snapshots()
                .map { it.toObjects(ViewerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeWatchlist(uid: String): Flow<List<WatchlistEntry>> = flow {
        val path = "users/$uid/watchlist"
        emitAll(
            userDoc(uid).collection("watchlist").snapshots()
                .map { it.toObjects(WatchlistEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeProgress(uid: String): Flow<List<WatchProgress>> = flow {
        val path = "users/$uid/progress"
        emitAll(
            userDoc(uid).collection("progress").snapshots()
                .map { it.toObjects(WatchProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCustomContent(uid: String): Flow<List<MediaItem>> = flow {
        val path = "users/$uid/custom_content"
        emitAll(
            userDoc(uid).collection("custom_content").snapshots()
                .map { snap ->
                    snap.toObjects(MediaItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.copy(customItem = true) }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCustomBanners(uid: String): Flow<List<HeroBanner>> = flow {
        val path = "users/$uid/custom_banners"
        emitAll(
            userDoc(uid).collection("custom_banners").snapshots()
                .map { snap ->
                    snap.toObjects(HeroBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeCustomCategories(uid: String): Flow<List<MediaCategory>> = flow {
        val path = "users/$uid/custom_categories"
        emitAll(
            userDoc(uid).collection("custom_categories").snapshots()
                .map { snap ->
                    snap.toObjects(MediaCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    // --- Initialization & User Settings ---
    suspend fun ensureUserInitialized(displayName: String, email: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = userDoc(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.ifBlank { "ANUFLIX Viewer" }.take(80)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) put("email", email.take(160))
                    put("activeProfileId", "profile_main")
                    put("parentalEnabled", false)
                    put("parentalPin", "1234")
                    put("preferredLanguage", "Hindi")
                    put("promoCodeApplied", "")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            val profilesRef = docRef.collection("profiles")
            val profilesSnap = profilesRef.get().await()
            if (profilesSnap.isEmpty) {
                profilesRef.document("profile_main").set(
                    mapOf(
                        "userId" to uid,
                        "name" to displayName.split(" ").firstOrNull().orEmpty().ifBlank { "Main" }.take(40),
                        "kidsMode" to false,
                        "avatarKey" to "crimson",
                        "language" to "Hindi",
                        "maxMaturity" to MaturityRating.A.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                profilesRef.document("profile_kids").set(
                    mapOf(
                        "userId" to uid,
                        "name" to "Kids",
                        "kidsMode" to true,
                        "avatarKey" to "kids",
                        "language" to "Hindi",
                        "maxMaturity" to MaturityRating.U.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserSettings(updates: Map<String, Any>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userDoc(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Profiles ---
    suspend fun saveProfile(
        existingId: String?,
        name: String,
        kidsMode: Boolean,
        avatarKey: String,
        language: String,
        maxMaturity: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/profiles"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "Profile name cannot be empty." }
            val id = existingId?.takeIf { it.isNotBlank() }?.let(::safeId)
                ?: "prof_${UUID.randomUUID().toString().take(8)}"
            val ref = userDoc(uid).collection("profiles").document(id)
            path = ref.path
            if (existingId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "kidsMode" to kidsMode,
                        "avatarKey" to avatarKey.take(32),
                        "language" to language.take(32),
                        "maxMaturity" to MaturityRating.safeParse(maxMaturity).name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to cleanName,
                        "kidsMode" to kidsMode,
                        "avatarKey" to avatarKey.take(32),
                        "language" to language.take(32),
                        "maxMaturity" to MaturityRating.safeParse(maxMaturity).name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProfile(profileId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/profiles/$profileId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("profiles").document(safeId(profileId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Watchlist ---
    suspend fun toggleWatchlist(item: MediaItem, currentlySaved: Boolean): Result<Unit> {
        val docId = safeId(item.id)
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/watchlist/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("watchlist").document(docId)
            path = ref.path
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "contentId" to docId,
                        "title" to item.title.take(120).ifBlank { "Untitled" },
                        "contentType" to ContentType.safeParse(item.contentType).name,
                        "language" to item.language.take(32).ifBlank { "Hindi" },
                        "addedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Continue Watching Progress ---
    suspend fun saveProgress(
        item: MediaItem,
        positionMs: Long,
        durationMs: Long,
        profileId: String
    ): Result<Unit> {
        val docId = safeId(item.id)
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/progress/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("progress").document(docId)
            path = ref.path
            val safePos = positionMs.coerceIn(0L, 86_400_000L)
            val safeDur = durationMs.coerceIn(0L, 86_400_000L)
            val snap = ref.get().await()
            if (snap.exists()) {
                val updates = buildMap<String, Any> {
                    put("title", item.title.take(120).ifBlank { "Untitled" })
                    put("positionMs", safePos)
                    put("durationMs", safeDur)
                    put("profileId", safeId(profileId))
                    if (item.episodesLabel.isNotBlank()) put("episodeLabel", item.episodesLabel.take(60))
                    if (item.language.isNotBlank()) put("language", item.language.take(32))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("contentId", docId)
                    put("title", item.title.take(120).ifBlank { "Untitled" })
                    put("positionMs", safePos)
                    put("durationMs", safeDur)
                    put("profileId", safeId(profileId))
                    if (item.episodesLabel.isNotBlank()) put("episodeLabel", item.episodesLabel.take(60))
                    if (item.language.isNotBlank()) put("language", item.language.take(32))
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Admin Panel: Movies / Web Series / Live TV CRUD ---
    suspend fun saveCustomContent(existingId: String?, item: MediaItem): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/custom_content"
        return try {
            val uid = requireUserId()
            require(item.title.trim().isNotEmpty()) { "Title is required." }
            require(item.description.trim().isNotEmpty()) { "Description is required." }
            val docId = existingId?.takeIf { it.isNotBlank() }?.let(::safeId)
                ?: "adm_${UUID.randomUUID().toString().take(8)}"
            val ref = userDoc(uid).collection("custom_content").document(docId)
            path = ref.path
            val baseMap = buildMap<String, Any> {
                put("title", item.title.trim().take(120))
                put("description", item.description.trim().take(1000))
                put("contentType", ContentType.safeParse(item.contentType).name)
                put("category", item.category.trim().take(50).ifBlank { "Drama" })
                put("language", item.language.trim().take(32).ifBlank { "Hindi" })
                put("maturityRating", MaturityRating.safeParse(item.maturityRating).name)
                put("platformName", item.platformName.trim().take(60).ifBlank { "ANUFLIX Originals" })
                put("year", item.year.coerceIn(1900L, 2100L))
                put("rating", item.rating.trim().take(10).ifBlank { "4.5" })
                put("durationLabel", item.durationLabel.trim().take(40).ifBlank { "2h 00m" })
                put("posterKey", item.posterKey.trim().take(40).ifBlank { "hero_cosmos" })
                if (item.posterUrl.isNotBlank()) put("posterUrl", item.posterUrl.trim().take(600))
                if (item.streamUrl.isNotBlank()) put("streamUrl", item.streamUrl.trim().take(600))
                if (item.deepLinkUrl.isNotBlank()) put("deepLinkUrl", item.deepLinkUrl.trim().take(600))
                if (item.episodesLabel.isNotBlank()) put("episodesLabel", item.episodesLabel.trim().take(40))
                put("subtitleLanguages", item.subtitleLanguages.take(10))
                put("featured", item.featured)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            if (existingId.isNullOrBlank()) {
                val createMap = baseMap.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            } else {
                ref.update(baseMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomContent(contentId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/custom_content/$contentId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("custom_content").document(safeId(contentId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Panel: Hero Banners CRUD ---
    suspend fun saveCustomBanner(existingId: String?, banner: HeroBanner): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/custom_banners"
        return try {
            val uid = requireUserId()
            require(banner.title.trim().isNotEmpty()) { "Banner title is required." }
            val docId = existingId?.takeIf { it.isNotBlank() }?.let(::safeId)
                ?: "ban_${UUID.randomUUID().toString().take(8)}"
            val ref = userDoc(uid).collection("custom_banners").document(docId)
            path = ref.path
            val baseMap = buildMap<String, Any> {
                put("title", banner.title.trim().take(100))
                put("subtitle", banner.subtitle.trim().take(240).ifBlank { "Now streaming on ANUFLIX OTT" })
                put("badge", banner.badge.trim().take(40).ifBlank { "FEATURED" })
                put("ctaLabel", banner.ctaLabel.trim().take(40).ifBlank { "Watch Now" })
                put("contentId", safeId(banner.contentId.ifBlank { "mov_orbit_dawn" }))
                put("posterKey", banner.posterKey.trim().take(40).ifBlank { "hero_cosmos" })
                if (banner.imageUrl.isNotBlank()) put("imageUrl", banner.imageUrl.trim().take(600))
                put("sortOrder", banner.sortOrder.coerceIn(0L, 1000L))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            if (existingId.isNullOrBlank()) {
                ref.set(baseMap + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(baseMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomBanner(bannerId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/custom_banners/$bannerId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("custom_banners").document(safeId(bannerId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Panel: Categories CRUD ---
    suspend fun saveCustomCategory(name: String, kind: CategoryKind, sortOrder: Long): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/custom_categories"
        return try {
            val uid = requireUserId()
            val clean = name.trim().take(50)
            require(clean.isNotEmpty()) { "Category name is required." }
            val docId = "cat_${UUID.randomUUID().toString().take(8)}"
            val ref = userDoc(uid).collection("custom_categories").document(docId)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "name" to clean,
                    "kind" to kind.name,
                    "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomCategory(categoryId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/custom_categories/$categoryId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("custom_categories").document(safeId(categoryId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
