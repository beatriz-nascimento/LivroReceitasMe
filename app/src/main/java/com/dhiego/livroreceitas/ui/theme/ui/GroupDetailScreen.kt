package com.dhiego.livroreceitas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dhiego.livroreceitas.data.Recipe

/**
 * Tapping a recipe opens a read-only view (members can read, not edit, each other's recipes).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    viewModel: RecipeViewModel,
    groupViewModel: GroupViewModel,
    groupId: String,
    onAddToShopping: (Recipe) -> Unit,
    onBack: () -> Unit
) {
    val groups by groupViewModel.groups.collectAsState()
    val groupName = groups.find { it.id == groupId }?.name ?: "Grupo"

    val recipesFlow = remember(groupId) { viewModel.groupRecipes(groupId) }
    val recipes by recipesFlow.collectAsState(initial = emptyList())

    var selected by remember { mutableStateOf<Recipe?>(null) }

    // Read-only view of a tapped shared recipe.
    selected?.let { recipe ->
        SharedRecipeView(
            recipe = recipe,
            viewModel = viewModel,
            onAddToShopping = onAddToShopping,
            onBack = { selected = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(groupName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        if (recipes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.MenuBook, contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Nenhuma receita compartilhada", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text("Compartilhe uma receita a partir dos detalhes dela",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recipes) { recipe ->
                    RecipeCard(recipe = recipe, onClick = { selected = recipe })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SharedRecipeView(
    recipe: Recipe,
    viewModel: RecipeViewModel,
    onAddToShopping: (Recipe) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        onAddToShopping(recipe)
                        Toast.makeText(context, "Ingredientes adicionados à lista", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = "Adicionar à lista de compras")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (recipe.photoBase64.isNotBlank()) {
                RecipePhoto(
                    base64 = recipe.photoBase64,
                    contentDescription = "Foto da receita",
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp))
                )
            }
            if (recipe.category.isNotBlank()) {
                AssistChip(onClick = {}, label = { Text(recipe.category) })
            }
            SectionCard("Ingredientes", recipe.ingredients)
            SectionCard("Modo de Preparo", recipe.instructions)
            if (recipe.notes.isNotBlank()) {
                SectionCard("Observações", recipe.notes)
            }
            CommentsSection(viewModel = viewModel, recipeId = recipe.id)
        }
    }
}
