package com.dhiego.livroreceitas.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date
import java.util.UUID

/**
 * A comment on a recipe stored in a subcollection: recipes/{recipeId}/comments/{id}.
 */
data class Comment(
    val id: String = UUID.randomUUID().toString(),
    val authorId: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Date? = null
)
