package com.dhiego.livroreceitas.data
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class GroupRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val groups = db.collection("groups")
    private val uid: String? get() = auth.currentUser?.uid

    fun observeMyGroups(): Flow<List<Group>> = callbackFlow {
        val id = uid
        if (id == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = groups
            .whereArrayContains("memberIds", id)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObjects(Group::class.java) ?: emptyList())
            }
        awaitClose { registration.remove() }
    }

    suspend fun createGroup(name: String): Result<Group> {
        val id = uid ?: return Result.failure(IllegalStateException("Não autenticado"))
        val group = Group(
            name = name.trim(),
            ownerId = id,
            inviteCode = generateInviteCode(),
            memberIds = listOf(id)
        )
        return try {
            groups.document(group.id).set(group).await()
            Result.success(group)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinByCode(code: String): Result<String> {
        val id = uid ?: return Result.failure(IllegalStateException("Não autenticado"))
        return try {
            val match = groups.whereEqualTo("inviteCode", code.trim()).limit(1).get().await()
            val doc = match.documents.firstOrNull()
                ?: return Result.failure(NoSuchElementException("Convite inválido"))
            doc.reference.update("memberIds", FieldValue.arrayUnion(id)).await()
            val name = doc.getString("name") ?: "grupo"
            Result.success(name)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // no easily-confused chars
        return (1..6).map { chars.random() }.joinToString("")
    }
}
