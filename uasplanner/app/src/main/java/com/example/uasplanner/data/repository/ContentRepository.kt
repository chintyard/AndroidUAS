package com.example.uasplanner.data.repository

import com.example.uasplanner.data.model.ContentPost
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class ContentRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val contentsCollection = firestore.collection("Contents")

    private fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    // ================= CREATE =================
    fun createContent(content: ContentPost): Flow<Result<String>> = flow {
        val userId = getCurrentUserId()
            ?: throw Exception("User not authenticated")

        val contentData = hashMapOf(
            "userId" to userId,
            "title" to content.title,
            "description" to content.description,
            "platform" to content.platform,
            "scheduledDate" to content.scheduledDate,
            "isCompleted" to false, // ✅ PENTING
            "createdAt" to System.currentTimeMillis(),
            "updatedAt" to System.currentTimeMillis()
        )

        val documentRef = contentsCollection.add(contentData).await()
        emit(Result.success(documentRef.id))
    }.catch { e ->
        emit(Result.failure(e))
    }

    // ================= READ ALL (REALTIME) =================
    fun getUserContents(): Flow<Result<List<ContentPost>>> = callbackFlow {
        val userId = getCurrentUserId()
        if (userId == null) {
            trySend(Result.failure(Exception("User not authenticated")))
            close()
            return@callbackFlow
        }

        val listener = contentsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }

                val contents = snapshot?.documents?.map { doc ->
                    ContentPost(
                        id = doc.id,
                        userId = doc.getString("userId") ?: "",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        platform = doc.getString("platform") ?: "",
                        scheduledDate = doc.getLong("scheduledDate") ?: 0L,
                        isCompleted = doc.getBoolean("isCompleted") ?: false, // ✅ FIX UTAMA
                        createdAt = doc.getLong("createdAt") ?: 0L,
                        updatedAt = doc.getLong("updatedAt") ?: 0L
                    )
                } ?: emptyList()

                trySend(Result.success(contents))
            }

        awaitClose { listener.remove() }
    }

    // ================= READ SINGLE =================
    fun getContentById(contentId: String): Flow<Result<ContentPost>> = flow {
        val userId = getCurrentUserId()
            ?: throw Exception("User not authenticated")

        val document = contentsCollection.document(contentId).get().await()

        if (!document.exists()) throw Exception("Content not found")
        if (document.getString("userId") != userId) throw Exception("Access denied")

        val content = ContentPost(
            id = document.id,
            userId = document.getString("userId") ?: "",
            title = document.getString("title") ?: "",
            description = document.getString("description") ?: "",
            platform = document.getString("platform") ?: "",
            scheduledDate = document.getLong("scheduledDate") ?: 0L,
            isCompleted = document.getBoolean("isCompleted") ?: false, // ✅ FIX
            createdAt = document.getLong("createdAt") ?: 0L,
            updatedAt = document.getLong("updatedAt") ?: 0L
        )

        emit(Result.success(content))
    }.catch { e ->
        emit(Result.failure(e))
    }

    // ================= UPDATE =================
    fun updateContent(content: ContentPost): Flow<Result<Unit>> = flow {
        val userId = getCurrentUserId()
            ?: throw Exception("User not authenticated")

        val document = contentsCollection.document(content.id).get().await()

        if (!document.exists()) throw Exception("Content not found")
        if (document.getString("userId") != userId) throw Exception("Access denied")

        val updates = mapOf(
            "title" to content.title,
            "description" to content.description,
            "platform" to content.platform,
            "scheduledDate" to content.scheduledDate,
            "isCompleted" to content.isCompleted, // ✅ JANGAN HILANG
            "updatedAt" to System.currentTimeMillis()
        )

        contentsCollection.document(content.id).update(updates).await()
        emit(Result.success(Unit))
    }.catch { e ->
        emit(Result.failure(e))
    }

    // ================= DELETE =================
    fun deleteContent(contentId: String): Flow<Result<Unit>> = flow {
        val userId = getCurrentUserId()
            ?: throw Exception("User not authenticated")

        val document = contentsCollection.document(contentId).get().await()

        if (!document.exists()) throw Exception("Content not found")
        if (document.getString("userId") != userId) throw Exception("Access denied")

        contentsCollection.document(contentId).delete().await()
        emit(Result.success(Unit))
    }.catch { e ->
        emit(Result.failure(e))
    }

    // ================= TOGGLE COMPLETE =================
    fun toggleComplete(
        contentId: String,
        isCompleted: Boolean
    ): Flow<Result<Unit>> = flow {

        val userId = getCurrentUserId()
            ?: throw Exception("User not authenticated")

        val document = contentsCollection.document(contentId).get().await()

        if (!document.exists()) throw Exception("Content not found")
        if (document.getString("userId") != userId) throw Exception("Access denied")

        contentsCollection.document(contentId)
            .update(
                mapOf(
                    "isCompleted" to isCompleted,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()

        emit(Result.success(Unit))
    }.catch { e ->
        emit(Result.failure(e))
    }
}
