package com.dhiego.livroreceitas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dhiego.livroreceitas.data.Recipe
import com.dhiego.livroreceitas.data.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = RecipeRepository(application)

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch { _recipes.value = repo.getAll() }
    }

    fun save(recipe: Recipe) {
        viewModelScope.launch {
            repo.save(recipe)
            load()
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            repo.delete(id)
            load()
        }
    }

    fun getById(id: String): Recipe? = repo.getById(id)
}