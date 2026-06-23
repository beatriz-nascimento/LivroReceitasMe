package com.dhiego.livroreceitas.auth

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AuthRepository(application)

    private val _user = MutableStateFlow(repo.currentUser)
    val user: StateFlow<FirebaseUser?> = _user

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun signIn(activityContext: Context) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repo.signInWithGoogle(activityContext)
                .onSuccess { _user.value = it }
                .onFailure { _error.value = it.message ?: "Erro ao entrar" }
            _loading.value = false
        }
    }

    fun signOut() {
        repo.signOut()
        _user.value = null
    }
}
