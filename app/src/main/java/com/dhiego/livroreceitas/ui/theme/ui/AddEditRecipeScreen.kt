package com.dhiego.livroreceitas.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dhiego.livroreceitas.data.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    val context = LocalContext.current
    // A newly picked image already encoded to Base64. Null means "keep the existing photo".
    var pickedBase64 by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // image to Base64 off the main thread so the UI stays smooth.
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = withContext(Dispatchers.IO) {
                    ImageUtils.encodeImageToBase64(context, uri)
                }
                if (b64 != null) {
                    pickedBase64 = b64
                } else {
                    Toast.makeText(context, "Imagem muito grande, tente outra", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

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
            // Photo preview (newly picked, or the existing one) + pick button.
            val previewBase64 = pickedBase64 ?: existing?.photoBase64?.takeIf { it.isNotBlank() }
            if (previewBase64 != null) {
                RecipePhoto(
                    base64 = previewBase64,
                    contentDescription = "Foto da receita",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (previewBase64 != null) "Trocar foto" else "Adicionar foto")
            }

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
                        notes = notes.trim(),
                        // Use the new photo if one was picked, else keep the existing.
                        photoBase64 = pickedBase64 ?: existing?.photoBase64 ?: "",
                        sharedGroupIds = existing?.sharedGroupIds ?: emptyList()
                    )
                    scope.launch {
                        saving = true
                        try {
                            viewModel.saveRecipe(recipe)
                            onSave()
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Erro ao salvar: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            saving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !saving && title.isNotBlank() &&
                        ingredients.isNotBlank() && instructions.isNotBlank()
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (existing != null) "Salvar Alterações" else "Salvar Receita")
                }
            }
        }
    }
}
