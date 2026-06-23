package com.dhiego.livroreceitas.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * personal shopping list (users/{uid}/shoppingItems).
 */
class ShoppingRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val uid: String? get() = auth.currentUser?.uid

    private fun itemsCol(): CollectionReference? {
        val id = uid ?: return null
        return db.collection("users").document(id).collection("shoppingItems")
    }

    /** Live list: unchecked first, then by time added. */
    fun observeItems(): Flow<List<ShoppingItem>> = callbackFlow {
        val col = itemsCol()
        if (col == null) { trySend(emptyList()); close(); return@callbackFlow }
        val registration = col.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val list = snapshot?.toObjects(ShoppingItem::class.java)
                ?.sortedWith(compareBy({ it.checked }, { it.createdAt == null }, { it.createdAt }))
                ?: emptyList()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    /** Adds an item unless one with the same name already exists.*/
    suspend fun addItem(name: String, fromRecipeId: String = ""): Boolean {
        val col = itemsCol() ?: return false
        val clean = name.trim()
        if (clean.isBlank()) return false
        if (clean.lowercase() in existingNames(col)) return false
        val item = ShoppingItem(name = clean, fromRecipeId = fromRecipeId)
        col.document(item.id).set(item).await()
        return true
    }

    /** duplicate checks. */
    private suspend fun existingNames(col: CollectionReference): Set<String> =
        col.get().await().toObjects(ShoppingItem::class.java)
            .map { it.name.trim().lowercase() }
            .toSet()

    suspend fun setChecked(id: String, checked: Boolean) {
        itemsCol()?.document(id)?.update("checked", checked)?.await()
    }

    suspend fun deleteItem(id: String) {
        itemsCol()?.document(id)?.delete()?.await()
    }

    /** Splits a recipe's ingredients into items, skipping any already on the list
     * Returns how many were actually added. */
    suspend fun addFromRecipe(recipe: Recipe): Int {
        val col = itemsCol() ?: return 0
        val existing = existingNames(col).toMutableSet()
        val toAdd = mutableListOf<String>()
        for (line in parseIngredients(recipe.ingredients)) {
            val key = line.lowercase()
            if (key !in existing) {
                existing.add(key)        // also dedupe within this recipe
                toAdd.add(line)
            }
        }
        if (toAdd.isEmpty()) return 0
        val batch = db.batch()
        for (line in toAdd) {
            val item = ShoppingItem(name = line, fromRecipeId = recipe.id)
            batch.set(col.document(item.id), item)
        }
        batch.commit().await()
        return toAdd.size
    }

    suspend fun clearChecked() {
        val col = itemsCol() ?: return
        val snap = col.whereEqualTo("checked", true).get().await()
        val batch = db.batch()
        for (doc in snap.documents) batch.delete(doc.reference)
        batch.commit().await()
    }

    companion object {
        /** Turns a multi-line ingredients string into clean item names. */
        fun parseIngredients(text: String): List<String> =
            text.split("\n")
                .map { it.trim().trimStart('-', '•', '*', '·', ' ').trim() }
                .filter { it.isNotBlank() }
    }
}
