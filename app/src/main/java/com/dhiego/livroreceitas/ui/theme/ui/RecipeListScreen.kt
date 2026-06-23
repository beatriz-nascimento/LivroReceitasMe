package com.dhiego.livroreceitas.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dhiego.livroreceitas.R
import com.dhiego.livroreceitas.data.Recipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    viewModel: RecipeViewModel,
    onAddRecipe: () -> Unit,
    onRecipeClick: (String) -> Unit,
    onOpenGroups: () -> Unit = {},
    onOpenShopping: () -> Unit = {},
    onSignOut: () -> Unit = {},
    syncState: SyncState = SyncState.SYNCED,
    onSyncNow: () -> Unit = {}
) {
    val recipes by viewModel.recipes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Receitas da Mãe", fontWeight = FontWeight.Bold) },
                actions = {
                    // Cloud status; tap to force a sync.
                    IconButton(onClick = onSyncNow) {
                        when (syncState) {
                            SyncState.SYNCED -> Icon(Icons.Default.CloudDone, contentDescription = "Sincronizado")
                            SyncState.PENDING -> Icon(Icons.Default.CloudSync, contentDescription = "Sincronizando")
                            SyncState.OFFLINE -> Icon(
                                Icons.Default.CloudOff,
                                contentDescription = "Offline — toque para sincronizar",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = onOpenShopping) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Lista de compras")
                    }
                    IconButton(onClick = onOpenGroups) {
                        Icon(Icons.Default.Group, contentDescription = "Grupos")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sair")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddRecipe) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar receita")
            }
        }
    ) { paddingValues ->
        if (recipes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = null,
                        modifier = Modifier.size(96.dp).clip(RoundedCornerShape(20.dp))
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Nenhuma receita ainda", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text("Toque no + para adicionar", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recipes) { recipe ->
                    RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                }
            }
        }
    }
}

@Composable
fun RecipeCard(recipe: Recipe, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (recipe.photoBase64.isNotBlank()) {
                RecipePhoto(
                    base64 = recipe.photoBase64,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(recipe.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (recipe.category.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    AssistChip(onClick = {}, label = { Text(recipe.category, style = MaterialTheme.typography.labelSmall) })
                }
            }
        }
    }
}