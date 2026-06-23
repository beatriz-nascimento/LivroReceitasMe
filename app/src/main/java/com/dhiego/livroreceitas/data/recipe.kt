package com.dhiego.livroreceitas.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date
import java.util.UUID

/**
 * One recipe. Stored in the top-level Firestore "recipes" collection.
 *
 * Firestore needs EVERY field to have a default value so it can rebuild the
 * object when reading from the database, which is why everything has a default.
 *
 * - ownerId: which user owns this recipe (set when saving).
 * - sharedGroupIds: groups this recipe is shared into (empty = private). Used later.
 * - createdAt: filled in by the server automatically (@ServerTimestamp).
 */
data class Recipe(
    val id: String = UUID.randomUUID().toString(),
    val ownerId: String = "",
    val title: String = "",
    val category: String = "",
    val ingredients: String = "",
    val instructions: String = "",
    val notes: String = "",
    val photoBase64: String = "",
    val sharedGroupIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Date? = null
)
