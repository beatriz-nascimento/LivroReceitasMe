package com.dhiego.livroreceitas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhiego.livroreceitas.data.Recipe
import com.dhiego.livroreceitas.data.ShoppingItem
import com.dhiego.livroreceitas.data.ShoppingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ShoppingViewModel : ViewModel() {
    private val repo = ShoppingRepository()

    val items: StateFlow<List<ShoppingItem>> = repo.observeItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    fun addItem(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val added = repo.addItem(name)
            if (!added) _message.value = "\"${name.trim()}\" já está na lista"
        }
    }

    fun toggle(item: ShoppingItem) {
        viewModelScope.launch { repo.setChecked(item.id, !item.checked) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repo.deleteItem(id) }
    }

    fun clearChecked() {
        viewModelScope.launch { repo.clearChecked() }
    }

    /** Adds a recipe's ingredients to the list, skipping duplicates. */
    fun addFromRecipe(recipe: Recipe) {
        viewModelScope.launch {
            val added = repo.addFromRecipe(recipe)
            _message.value = if (added > 0) {
                "$added item(s) adicionados à lista"
            } else {
                "Todos os itens já estavam na lista"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
