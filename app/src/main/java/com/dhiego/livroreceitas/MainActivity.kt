package com.dhiego.livroreceitas

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dhiego.livroreceitas.auth.AuthViewModel
import com.dhiego.livroreceitas.ui.AddEditRecipeScreen
import com.dhiego.livroreceitas.ui.GroupDetailScreen
import com.dhiego.livroreceitas.ui.GroupViewModel
import com.dhiego.livroreceitas.ui.GroupsScreen
import com.dhiego.livroreceitas.ui.LoginScreen
import com.dhiego.livroreceitas.ui.RecipeDetailScreen
import com.dhiego.livroreceitas.ui.RecipeListScreen
import com.dhiego.livroreceitas.ui.RecipeViewModel
import com.dhiego.livroreceitas.ui.ShoppingListScreen
import com.dhiego.livroreceitas.ui.ShoppingViewModel
import com.dhiego.livroreceitas.ui.SyncViewModel
import com.dhiego.livroreceitas.ui.theme.LivroReceitasMãeTheme

class MainActivity : ComponentActivity() {

    // Holds an invite code if the app was opened from a livroreceitas://join/CODE link.
    private val pendingJoinCode = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLink(intent)
        setContent {
            LivroReceitasMãeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = viewModel()
                    val user by authViewModel.user.collectAsState()

                    if (user == null) {
                        LoginScreen(authViewModel = authViewModel)
                    } else {
                        val groupViewModel: GroupViewModel = viewModel()

                        // Once signed in, if we arrived via an invite link, join that group.
                        val code = pendingJoinCode.value
                        LaunchedEffect(code) {
                            if (code != null) {
                                groupViewModel.joinByCode(code)
                                pendingJoinCode.value = null
                            }
                        }

                        AppNavigation(
                            recipeViewModel = viewModel(),
                            groupViewModel = groupViewModel,
                            syncViewModel = viewModel(),
                            shoppingViewModel = viewModel(),
                            onSignOut = { authViewModel.signOut() }
                        )
                    }
                }
            }
        }
    }

    // Called when the app is already running and a new link is opened.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "livroreceitas" && data.host == "join") {
            pendingJoinCode.value = data.lastPathSegment
        }
    }
}

@Composable
private fun AppNavigation(
    recipeViewModel: RecipeViewModel,
    groupViewModel: GroupViewModel,
    syncViewModel: SyncViewModel,
    shoppingViewModel: ShoppingViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val groups by groupViewModel.groups.collectAsState()
    val syncState by syncViewModel.state.collectAsState()
    val syncMessage by syncViewModel.message.collectAsState()
    val context = LocalContext.current

    // Show sync results ("Tudo sincronizado" / "Sem conexão...") as a toast.
    LaunchedEffect(syncMessage) {
        syncMessage?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
            syncViewModel.clearMessage()
        }
    }

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            RecipeListScreen(
                viewModel = recipeViewModel,
                onAddRecipe = { navController.navigate("add_edit") },
                onRecipeClick = { id -> navController.navigate("detail/$id") },
                onOpenGroups = { navController.navigate("groups") },
                onOpenShopping = { navController.navigate("shopping") },
                onSignOut = onSignOut,
                syncState = syncState,
                onSyncNow = { syncViewModel.syncNow() }
            )
        }
        composable("shopping") {
            ShoppingListScreen(
                viewModel = shoppingViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("groups") {
            GroupsScreen(
                viewModel = groupViewModel,
                onOpenGroup = { groupId -> navController.navigate("group/$groupId") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("group/{groupId}") { back ->
            GroupDetailScreen(
                viewModel = recipeViewModel,
                groupViewModel = groupViewModel,
                groupId = back.arguments?.getString("groupId") ?: "",
                onAddToShopping = { recipe -> shoppingViewModel.addFromRecipe(recipe) },
                onBack = { navController.popBackStack() }
            )
        }
        composable("detail/{id}") { back ->
            RecipeDetailScreen(
                recipeId = back.arguments?.getString("id") ?: "",
                viewModel = recipeViewModel,
                groups = groups,
                onAddToShopping = { recipe -> shoppingViewModel.addFromRecipe(recipe) },
                onEdit = { id -> navController.navigate("add_edit/$id") },
                onBack = { navController.popBackStack() }
            )
        }
        composable("add_edit") {
            AddEditRecipeScreen(
                recipeId = null,
                viewModel = recipeViewModel,
                onSave = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable("add_edit/{id}") { back ->
            AddEditRecipeScreen(
                recipeId = back.arguments?.getString("id"),
                viewModel = recipeViewModel,
                onSave = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
