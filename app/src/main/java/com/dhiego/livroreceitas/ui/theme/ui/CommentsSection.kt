package com.dhiego.livroreceitas.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Comments list + input for a recipe. Reused on the recipe detail screen
 */
@Composable
fun CommentsSection(viewModel: RecipeViewModel, recipeId: String) {
    val commentsFlow = remember(recipeId) { viewModel.comments(recipeId) }
    val comments by commentsFlow.collectAsState(initial = emptyList())
    val currentUserId = viewModel.currentUserId
    var text by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Comentários",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (comments.isEmpty()) {
                Text(
                    "Seja o primeiro a comentar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            } else {
                comments.forEach { comment ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                comment.authorName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(comment.text, style = MaterialTheme.typography.bodyMedium)
                        }
                        // Only show delete on your own comments.
                        if (comment.authorId == currentUserId) {
                            IconButton(onClick = { viewModel.deleteComment(recipeId, comment.id) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Excluir comentário",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Comentar...") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        viewModel.addComment(recipeId, text)
                        text = ""
                    },
                    enabled = text.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
                }
            }
        }
    }
}
