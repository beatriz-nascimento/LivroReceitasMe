package com.dhiego.livroreceitas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** SYNCED = up to date with cloud · PENDING = local changes still uploading · OFFLINE = showing cached data. */
enum class SyncState { SYNCED, PENDING, OFFLINE }

/**
 * Tracks whether the app's data is in sync with the cloud, and offers a manual sync.
 *
 * Firestore already syncs automatically when online; this just surfaces the status
 * to the user and lets them force a reconnect.
 */
class SyncViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(SyncState.SYNCED)
    val state: StateFlow<SyncState> = _state

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            // MetadataChanges.INCLUDE makes Firestore tell us about cache/pending changes,
            // not just data changes.
            db.collection("recipes")
                .whereEqualTo("ownerId", uid)
                .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                    if (err != null) {
                        _state.value = SyncState.OFFLINE
                        return@addSnapshotListener
                    }
                    if (snap == null) return@addSnapshotListener
                    _state.value = when {
                        snap.metadata.hasPendingWrites() -> SyncState.PENDING
                        snap.metadata.isFromCache -> SyncState.OFFLINE
                        else -> SyncState.SYNCED
                    }
                }
        }
    }

    /** Reconnect and wait for any locally-saved changes to finish uploading. */
    fun syncNow() {
        viewModelScope.launch {
            try {
                db.enableNetwork().await()
                db.waitForPendingWrites().await()
                _message.value = "Tudo sincronizado"
            } catch (e: Exception) {
                _message.value = "Sem conexão — tentaremos novamente automaticamente"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
