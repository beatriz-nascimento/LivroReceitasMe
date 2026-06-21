package com.dhiego.livroreceitas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dhiego.livroreceitas.data.Recipe

val CATEGORIES = listOf("Prato Principal", "Sobremesa", "Lanche", "Sopa", "Salada", "Bebida", "Outro")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRecipeScreen(
    recipeId: String?,
    viewModel: RecipeViewModel,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val existing = remember { recipeId?.let { viewModel.getById(it) } }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var ingredients by remember { mutableStateOf(existing?.ingredients ?: "") }
    var instructions by remember { mutableStateOf(existing?.instructions ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var categoryExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing != null) "Editar Receita" else "Nova Receita") },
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Nome da Receita *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = it }) {
                OutlinedTextField(
                    value = category, onValueChange = { category = it },
                    label = { Text("Categoria") },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) }
                )
                ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                    CATEGORIES.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; categoryExpanded = false })
                    }
                }
            }

            OutlinedTextField(
                value = ingredients, onValueChange = { ingredients = it },
                label = { Text("Ingredientes *") },
                modifier = Modifier.fillMaxWidth(), minLines = 4,
                placeholder = { Text("- 2 xícaras de farinha\n- 3 ovos...") }
            )

            OutlinedTextField(
                value = instructions, onValueChange = { instructions = it },
                label = { Text("Modo de Preparo *") },
                modifier = Modifier.fillMaxWidth(), minLines = 5,
                placeholder = { Text("1. Misture...\n2. Adicione...") }
            )

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Observações (opcional)") },
                modifier = Modifier.fillMaxWidth(), minLines = 2
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val recipe = Recipe(
                        id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                        title = title.trim(), category = category.trim(),
                        ingredients = ingredients.trim(), instructions = instructions.trim(),
                        notes = notes.trim()
                    )
                    viewModel.save(recipe)
                    onSave()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && ingredients.isNotBlank() && instructions.isNotBlank()
            ) {
                Text(if (existing != null) "Salvar Alterações" else "Salvar Receita")
            }
        }
    }
}