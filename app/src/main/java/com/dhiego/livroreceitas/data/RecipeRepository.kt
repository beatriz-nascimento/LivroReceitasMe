package com.dhiego.livroreceitas.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Reads and writes recipes in Cloud Firestore (the cloud database),
 * replacing the old SharedPreferences storage.
 *
 * For Milestone 1 every recipe is tied to the signed-in user via ownerId,
 * and we only load that user's own recipes.
 */
class RecipeRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val recipes = db.collection("recipes")
    private val uid: String? get() = auth.currentUser?.uid

    /** The signed-in user's id (null if signed out). */
    val currentUserId: String? get() = uid

    /**
     * A live stream of the current user's recipes. Firestore calls us back every
     * time the data changes, so the UI stays up to date automatically.
     */
    fun observeRecipes(): Flow<List<Recipe>> = callbackFlow {
        val id = uid
        if (id == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = recipes
            .whereEqualTo("ownerId", id)
            .addSnapshotListener { snapshot, error ->
                // On error (e.g. brief connection issue) keep the last data instead of
                // killing the stream; Firestore recovers and re-delivers automatically.
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObjects(Recipe::class.java) ?: emptyList())
            }
        // Stop listening when nobody is collecting this flow anymore.
        awaitClose { registration.remove() }
    }

    /** Create or update a recipe (its document id is the recipe's id). */
    suspend fun save(recipe: Recipe) {
        val id = uid ?: return
        val toSave = recipe.copy(ownerId = id)
        recipes.document(toSave.id).set(toSave).await()
    }

    suspend fun delete(id: String) {
        recipes.document(id).delete().await()
    }

    /** Live stream of all recipes shared into a given group (by any member). */
    fun observeGroupRecipes(groupId: String): Flow<List<Recipe>> = callbackFlow {
        val registration = recipes
            .whereArrayContains("sharedGroupIds", groupId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.toObjects(Recipe::class.java) ?: emptyList())
            }
        awaitClose { registration.remove() }
    }

    /** Share a recipe into a group (adds the groupId to its sharedGroupIds). */
    suspend fun shareToGroup(recipeId: String, groupId: String) {
        recipes.document(recipeId)
            .update("sharedGroupIds", FieldValue.arrayUnion(groupId)).await()
    }

    /** Stop sharing a recipe with a group. */
    suspend fun unshareFromGroup(recipeId: String, groupId: String) {
        recipes.document(recipeId)
            .update("sharedGroupIds", FieldValue.arrayRemove(groupId)).await()
    }

    // ---- Comments (subcollection of each recipe) ----

    /** Live comments for a recipe, oldest first (pending ones shown last). */
    fun observeComments(recipeId: String): Flow<List<Comment>> = callbackFlow {
        val registration = recipes.document(recipeId).collection("comments")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.toObjects(Comment::class.java)
                    ?.sortedWith(compareBy({ it.createdAt == null }, { it.createdAt }))
                    ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    /** Add a comment authored by the current user. */
    suspend fun addComment(recipeId: String, text: String) {
        val user = auth.currentUser ?: return
        val comment = Comment(
            authorId = user.uid,
            authorName = user.displayName ?: "Alguém",
            text = text.trim()
        )
        recipes.document(recipeId).collection("comments")
            .document(comment.id).set(comment).await()
    }

    suspend fun deleteComment(recipeId: String, commentId: String) {
        recipes.document(recipeId).collection("comments").document(commentId).delete().await()
    }
}
