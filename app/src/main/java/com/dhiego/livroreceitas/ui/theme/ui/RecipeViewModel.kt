package com.dhiego.livroreceitas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dhiego.livroreceitas.data.Recipe
import com.dhiego.livroreceitas.data.RecipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecipeViewModel : ViewModel() {
    private val repo = RecipeRepository()

    /**
     * Live list of recipes. Comes straight from Firestore's realtime listener,
     * so it updates by itself whenever a recipe is added, edited or deleted.
     */
    val recipes: StateFlow<List<Recipe>> = repo.observeRecipes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun save(recipe: Recipe) {
        viewModelScope.launch { repo.save(recipe) }
    }

    /** Saves a recipe. Suspends so the edit screen can show a spinner until it finishes. */
    suspend fun saveRecipe(recipe: Recipe) {
        repo.save(recipe)
    }

    fun delete(id: String) {
        viewModelScope.launch { repo.delete(id) }
    }

    /** Share into the group if not shared yet, otherwise stop sharing. */
    fun toggleShare(recipe: Recipe, groupId: String) {
        viewModelScope.launch {
            if (recipe.sharedGroupIds.contains(groupId)) {
                repo.unshareFromGroup(recipe.id, groupId)
            } else {
                repo.shareToGroup(recipe.id, groupId)
            }
        }
    }

    /** Live recipes shared into a specific group (used by the group screen). */
    fun groupRecipes(groupId: String) = repo.observeGroupRecipes(groupId)

    /** Live comments for a recipe. */
    fun comments(recipeId: String) = repo.observeComments(recipeId)

    fun addComment(recipeId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repo.addComment(recipeId, text) }
    }

    fun deleteComment(recipeId: String, commentId: String) {
        viewModelScope.launch { repo.deleteComment(recipeId, commentId) }
    }

    /** The signed-in user's id, for showing delete on their own comments. */
    val currentUserId: String? get() = repo.currentUserId

    /**
     * Reads from the live list (no extra network call), so the detail and
     * edit screens can stay synchronous.
     */
    fun getById(id: String): Recipe? = recipes.value.find { it.id == id }
}
