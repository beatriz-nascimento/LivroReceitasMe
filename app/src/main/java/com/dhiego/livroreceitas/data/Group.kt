package com.dhiego.livroreceitas.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date
import java.util.UUID

/**
 * A cooking group. Stored in the top-level Firestore "groups" collection.
 *
 * - ownerId: the user who created the group.
 * - inviteCode: short code embedded in the share link (livroreceitas://join/CODE).
 * - memberIds: everyone in the group (owner included). Used to list "my groups".
 */
data class Group(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val ownerId: String = "",
    val inviteCode: String = "",
    val memberIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Date? = null
)
