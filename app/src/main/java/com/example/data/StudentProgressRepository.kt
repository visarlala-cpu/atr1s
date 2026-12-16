package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudentProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Përdoruesi duhet të jetë i kyçur me Google para aksesimit të Firestore.")
    }

    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Përdoruesi i kyçur ndryshoi." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            StudentProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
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

    suspend fun ensureProfileExists(userId: String, defaultName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Përdoruesi i kyçur ndryshoi." }
            val docRef = db.collection("users").document(uid)
            val snap = try {
                docRef.get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val cached = runCatching { docRef.get(Source.CACHE).await() }.getOrNull()
                if (cached != null && cached.exists()) return Result.success(Unit)
                throw e
            }
            if (!snap.exists()) {
                val safeName = defaultName.trim().ifBlank { "Atris" }.take(30)
                val payload = buildInitialProfilePayload(uid, safeName)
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

    private fun buildInitialProfilePayload(uid: String, safeName: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "studentName" to safeName.trim().ifBlank { "Atris" }.take(30),
        "avatarEmoji" to "🚀",
        "soundEnabled" to true,
        "totalStars" to 0L,
        "quizzesCompleted" to 0L,
        "gamesCompleted" to 0L,
        "completedLessonIds" to emptyList<String>(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun isNotFoundError(error: Throwable): Boolean {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return fsError?.code == FirebaseFirestoreException.Code.NOT_FOUND
    }

    suspend fun updateProfileSettings(
        userId: String,
        studentName: String,
        avatarEmoji: String,
        soundEnabled: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Përdoruesi i kyçur ndryshoi." }
            val safeName = studentName.trim().ifBlank { "Nxënës" }.take(30)
            val safeAvatar = avatarEmoji.trim().ifBlank { "🚀" }.take(16)
            val docRef = db.collection("users").document(uid)
            val updates = mapOf(
                "studentName" to safeName,
                "avatarEmoji" to safeAvatar,
                "soundEnabled" to soundEnabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.update(updates).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isNotFoundError(e)) {
                    docRef.set(buildInitialProfilePayload(uid, safeName)).await()
                    docRef.update(updates).await()
                } else {
                    throw e
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordProgress(
        userId: String,
        starsEarned: Long,
        lessonId: String,
        isQuiz: Boolean,
        isGame: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Përdoruesi i kyçur ndryshoi." }
            val safeStars = starsEarned.coerceIn(0L, 500L)
            val updates = mutableMapOf<String, Any>(
                "totalStars" to FieldValue.increment(safeStars),
                "quizzesCompleted" to FieldValue.increment(if (isQuiz) 1L else 0L),
                "gamesCompleted" to FieldValue.increment(if (isGame) 1L else 0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (lessonId.isNotBlank()) {
                updates["completedLessonIds"] = FieldValue.arrayUnion(lessonId)
            }
            val docRef = db.collection("users").document(uid)
            try {
                docRef.update(updates).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isNotFoundError(e)) {
                    docRef.set(buildInitialProfilePayload(uid, "Atris")).await()
                    docRef.update(updates).await()
                } else {
                    throw e
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetProgress(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Përdoruesi i kyçur ndryshoi." }
            val docRef = db.collection("users").document(uid)
            val updates = mapOf(
                "totalStars" to 0L,
                "quizzesCompleted" to 0L,
                "gamesCompleted" to 0L,
                "completedLessonIds" to emptyList<String>(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                docRef.update(updates).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isNotFoundError(e)) {
                    docRef.set(buildInitialProfilePayload(uid, "Atris")).await()
                } else {
                    throw e
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
