package com.dhiego.livroreceitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dhiego.livroreceitas.ui.AddEditRecipeScreen
import com.dhiego.livroreceitas.ui.RecipeDetailScreen
import com.dhiego.livroreceitas.ui.RecipeListScreen
import com.dhiego.livroreceitas.ui.RecipeViewModel
import com.dhiego.livroreceitas.ui.theme.LivroReceitasMãeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LivroReceitasMãeTheme {
                Surface(modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val viewModel: RecipeViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "list") {
                        composable("list") {
                            RecipeListScreen(
                                viewModel = viewModel,
                                onAddRecipe = { navController.navigate("add_edit") },
                                onRecipeClick = { id -> navController.navigate("detail/$id") }
                            )
                        }
                        composable("detail/{id}") { back ->
                            RecipeDetailScreen(
                                recipeId = back.arguments?.getString("id") ?: "",
                                viewModel = viewModel,
                                onEdit = { id -> navController.navigate("add_edit/$id") },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("add_edit") {
                            AddEditRecipeScreen(
                                recipeId = null,
                                viewModel = viewModel,
                                onSave = { navController.popBackStack() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("add_edit/{id}") { back ->
                            AddEditRecipeScreen(
                                recipeId = back.arguments?.getString("id"),
                                viewModel = viewModel,
                                onSave = { navController.popBackStack() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}