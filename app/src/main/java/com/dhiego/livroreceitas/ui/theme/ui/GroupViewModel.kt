package com.dhiego.livroreceitas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhiego.livroreceitas.data.Group
import com.dhiego.livroreceitas.data.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GroupViewModel : ViewModel() {
    private val repo = GroupRepository()

    /** Live list of the groups the user belongs to. */
    val groups: StateFlow<List<Group>> = repo.observeMyGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** A one-off message to show the user (e.g. "Você entrou no grupo X"). */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun createGroup(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.createGroup(name)
                .onSuccess { _message.value = "Grupo \"${it.name}\" criado" }
                .onFailure { _message.value = "Erro ao criar grupo" }
        }
    }

    fun joinByCode(code: String) {
        viewModelScope.launch {
            repo.joinByCode(code)
                .onSuccess { _message.value = "Você entrou no grupo \"$it\"" }
                .onFailure { _message.value = it.message ?: "Não foi possível entrar" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
