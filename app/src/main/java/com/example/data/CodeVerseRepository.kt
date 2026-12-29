package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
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
import java.util.Locale
import java.util.UUID

class CodeVerseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session changed; refusing cross-user profile read." }
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLibrary(userId: String): Flow<List<LibraryItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session changed; refusing cross-user library read." }
        val colRef = db.collection("users").document(uid).collection("library")
        val path = colRef.path
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LibraryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePreorders(userId: String): Flow<List<PreorderMandate>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Session changed; refusing cross-user preorder read." }
        val colRef = db.collection("users").document(uid).collection("preorders")
        val path = colRef.path
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PreorderMandate::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeDisplayName = displayName.trim().take(80).ifEmpty { "Code Verse Player" }
                val rawTag = safeDisplayName
                    .replace(Regex("[^a-zA-Z0-9_]"), "")
                    .take(24)
                    .ifEmpty { "MoonSeeker" }
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeDisplayName,
                    "gamerTag" to rawTag,
                    "wishlistActive" to false,
                    "preferredEdition" to GameEdition.STANDARD.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val cleanEmail = email?.trim()?.take(120).orEmpty()
                if (cleanEmail.isNotEmpty()) {
                    payload["email"] = cleanEmail
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        gamerTag: String,
        preferredEdition: GameEdition
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }
            val cleanName = displayName.trim()
            val cleanTag = gamerTag.trim()
            require(cleanName.length in 1..80) { "Display name must be 1 to 80 characters." }
            require(cleanTag.length in 1..32) { "Gamer tag must be 1 to 32 characters." }
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "gamerTag" to cleanTag,
                    "preferredEdition" to preferredEdition.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleWishlist(userId: String, active: Boolean, edition: GameEdition): Result<Unit> {
        val libPath = "users/$userId/library/${GameCatalog.GAME_SLUG}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }

            // Update profile flag if profile doc exists
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                userRef.update(
                    mapOf(
                        "wishlistActive" to active,
                        "preferredEdition" to edition.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val libRef = userRef.collection("library").document(GameCatalog.GAME_SLUG)
            val libSnap = libRef.get().await()
            if (active && !libSnap.exists()) {
                libRef.set(
                    mapOf(
                        "userId" to uid,
                        "gameSlug" to GameCatalog.GAME_SLUG,
                        "title" to GameCatalog.GAME_TITLE,
                        "edition" to edition.code,
                        "status" to LibraryStatus.WISHLISTED.code,
                        "favoriteFlag" to false,
                        "hoursPlayed" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else if (!active && libSnap.exists()) {
                val existingStatus = LibraryStatus.fromRaw(libSnap.getString("status"))
                if (existingStatus == LibraryStatus.WISHLISTED) {
                    libRef.delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, libPath)
            Result.failure(e)
        }
    }

    suspend fun updateLibraryItemMeta(
        userId: String,
        gameId: String,
        favoriteFlag: Boolean,
        notes: String
    ): Result<Unit> {
        val path = "users/$userId/library/$gameId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }
            val cleanNotes = notes.trim().take(400)
            val updates = mutableMapOf<String, Any>(
                "favoriteFlag" to favoriteFlag,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanNotes.isNotEmpty()) {
                updates["notes"] = cleanNotes
            } else {
                updates["notes"] = ""
            }
            db.collection("users").document(uid)
                .collection("library").document(gameId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPreorderMandate(
        userId: String,
        edition: GameEdition,
        frequency: MandateFrequency
    ): Result<PreorderMandate> {
        var path = "users/$userId/preorders"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }

            val shortCode = UUID.randomUUID().toString()
                .replace("-", "")
                .take(6)
                .uppercase(Locale.US)
            val tierTag = if (edition == GameEdition.DELUXE) "DLX" else "STD"
            val mandateRef = "LHMS-$tierTag-$shortCode"

            val orderRef = db.collection("users").document(uid)
                .collection("preorders").document()
            path = orderRef.path

            val orderPayload = mapOf(
                "userId" to uid,
                "gameSlug" to GameCatalog.GAME_SLUG,
                "edition" to edition.code,
                "amountInr" to edition.priceInr,
                "upiId" to GameCatalog.OFFICIAL_UPI_ID,
                "mandateRef" to mandateRef,
                "mandateFrequency" to frequency.code,
                "status" to PreorderStatus.AWAITING_PAYMENT.code,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            orderRef.set(orderPayload).await()

            // Sync library entry so the player sees their game as Pre-Order Pending immediately
            val libRef = db.collection("users").document(uid)
                .collection("library").document(GameCatalog.GAME_SLUG)
            val libSnap = libRef.get().await()
            if (!libSnap.exists()) {
                libRef.set(
                    mapOf(
                        "userId" to uid,
                        "gameSlug" to GameCatalog.GAME_SLUG,
                        "title" to GameCatalog.GAME_TITLE,
                        "edition" to edition.code,
                        "status" to LibraryStatus.PREORDER_PENDING.code,
                        "favoriteFlag" to true,
                        "hoursPlayed" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val currentStatus = LibraryStatus.fromRaw(libSnap.getString("status"))
                if (currentStatus == LibraryStatus.WISHLISTED || currentStatus == LibraryStatus.PREORDER_PENDING) {
                    libRef.update(
                        mapOf(
                            "edition" to edition.code,
                            "status" to LibraryStatus.PREORDER_PENDING.code,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            Result.success(
                PreorderMandate(
                    id = orderRef.id,
                    userId = uid,
                    gameSlug = GameCatalog.GAME_SLUG,
                    edition = edition.code,
                    amountInr = edition.priceInr,
                    upiId = GameCatalog.OFFICIAL_UPI_ID,
                    mandateRef = mandateRef,
                    mandateFrequency = frequency.code,
                    status = PreorderStatus.AWAITING_PAYMENT.code
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitUtrReference(
        userId: String,
        orderId: String,
        utrReference: String
    ): Result<Unit> {
        val path = "users/$userId/preorders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }
            val cleanUtr = utrReference.trim()
            require(cleanUtr.length in 6..40) {
                "Enter a valid UPI UTR / transaction reference (6–40 characters)."
            }
            db.collection("users").document(uid)
                .collection("preorders").document(orderId)
                .update(
                    mapOf(
                        "utrReference" to cleanUtr,
                        "status" to PreorderStatus.VERIFICATION_SUBMITTED.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelPreorder(userId: String, orderId: String): Result<Unit> {
        val path = "users/$userId/preorders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Session mismatch." }
            db.collection("users").document(uid)
                .collection("preorders").document(orderId)
                .update(
                    mapOf(
                        "status" to PreorderStatus.CANCELLED.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
