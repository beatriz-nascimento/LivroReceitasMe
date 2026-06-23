package com.dhiego.livroreceitas.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date
import java.util.UUID

/**
 * One item on the user's shopping list. Stored per user at
 * users/{uid}/shoppingItems/{id}.
 *
 * - fromRecipeId: set when the item was generated from a recipe's ingredients
 *   (empty for manually-added items).
 */
data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val checked: Boolean = false,
    val fromRecipeId: String = "",
    @ServerTimestamp val createdAt: Date? = null
)
