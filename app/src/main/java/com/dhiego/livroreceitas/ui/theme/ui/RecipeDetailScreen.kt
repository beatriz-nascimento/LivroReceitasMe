package com.dhiego.livroreceitas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dhiego.livroreceitas.data.Group
import com.dhiego.livroreceitas.data.Recipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String,
    viewModel: RecipeViewModel,
    groups: List<Group>,
    onAddToShopping: (Recipe) -> Unit,
    onEdit: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    // Read reactively so the screen updates when sharing changes.
    val recipes by viewModel.recipes.collectAsState()
    val recipe = recipes.find { it.id == recipeId } ?: return

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir receita") },
            text = { Text("Tem certeza que deseja excluir \"${recipe.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(recipe.id)
                    onBack()
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showShareDialog) {
        ShareToGroupDialog(
            groups = groups,
            sharedGroupIds = recipe.sharedGroupIds,
            onToggle = { groupId -> viewModel.toggleShare(recipe, groupId) },
            onDismiss = { showShareDialog = false }
        )
    }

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
                    IconButton(onClick = { showShareDialog = true }) {
                        Icon(Icons.Default.GroupAdd, contentDescription = "Compartilhar com grupo")
                    }
                    IconButton(onClick = { onEdit(recipe.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Excluir",
                            tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
            if (recipe.sharedGroupIds.isNotEmpty()) {
                Text(
                    "Compartilhada em ${recipe.sharedGroupIds.size} grupo(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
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

@Composable
private fun ShareToGroupDialog(
    groups: List<Group>,
    sharedGroupIds: List<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compartilhar com grupo") },
        text = {
            if (groups.isEmpty()) {
                Text("Você ainda não tem grupos. Crie um na tela de Grupos.")
            } else {
                Column {
                    groups.forEach { group ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = sharedGroupIds.contains(group.id),
                                onCheckedChange = { onToggle(group.id) }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(group.name)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Pronto") } }
    )
}

@Composable
fun SectionCard(title: String, content: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
