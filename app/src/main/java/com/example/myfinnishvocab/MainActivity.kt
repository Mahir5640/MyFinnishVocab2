package com.example.myfinnishvocab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myfinnishvocab.ui.theme.MyFinnishVocabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // This wrapper makes sure Dark Mode works automatically
            MyFinnishVocabTheme {
                // 1. Create the Navigation Controller
                val navController = rememberNavController()

                // 2. Create the ViewModel (The Brain)
                val viewModel: WordViewModel = viewModel()

                // 3. Define the Navigation Map
                NavHost(navController = navController, startDestination = "home") {

                    // Route: Home Screen
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onAddClick = { navController.navigate("add") },
                            onWordClick = { id -> navController.navigate("detail/$id") }
                        )
                    }

                    // Route: Add Word Screen
                    composable("add") {
                        AddWordScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // Route: Detail Screen (requires an ID)
                    composable(
                        "detail/{wordId}",
                        arguments = listOf(navArgument("wordId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("wordId")
                        DetailScreen(
                            viewModel = viewModel,
                            wordId = id,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}