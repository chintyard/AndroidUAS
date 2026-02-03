package com.example.uasplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.uasplanner.data.repository.GoogleAuthUiClient
import com.example.uasplanner.presentation.sign_in.SignInScreen
import com.example.uasplanner.presentation.create.CreateContentScreen
import com.example.uasplanner.presentation.edit.EditContentScreen
import com.example.uasplanner.presentation.home.HomeScreen
import com.example.uasplanner.presentation.profile.ProfileScreen
import com.example.uasplanner.ui.theme.UASPlannerTheme  // ✅ TAMBAH IMPORT INI!
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(
            context = applicationContext,
            oneTapClient = Identity.getSignInClient(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // ✅ GANTI MaterialTheme jadi UASPlannerTheme
            UASPlannerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(googleAuthUiClient)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(googleAuthUiClient: GoogleAuthUiClient) {
    val navController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    val currentUser = googleAuthUiClient.getSignedInUser()
    val startDestination = if (currentUser != null) "home" else "sign_in"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Sign In Screen
        composable("sign_in") {
            SignInScreen(
                googleAuthUiClient = googleAuthUiClient,
                onSignInSuccess = {
                    navController.navigate("home") {
                        popUpTo("sign_in") { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable("home") {
            val user = googleAuthUiClient.getSignedInUser()

            if (user != null) {
                HomeScreen(
                    user = user,
                    onNavigateToCreate = {
                        navController.navigate("create")
                    },
                    onNavigateToEdit = { contentId ->
                        navController.navigate("edit/$contentId")
                    },
                    onSignOut = {
                        coroutineScope.launch {
                            googleAuthUiClient.signOut()
                            navController.navigate("sign_in") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    }
                )
            }
        }

        // Create Content Screen
        composable("create") {
            CreateContentScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onContentCreated = {
                    navController.popBackStack()
                }
            )
        }

        // Edit Content Screen
        composable("edit/{contentId}") { backStackEntry ->
            val contentId = backStackEntry.arguments?.getString("contentId") ?: ""

            EditContentScreen(
                contentId = contentId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onContentUpdated = {
                    navController.popBackStack()
                },
                onContentDeleted = {
                    navController.popBackStack()
                }
            )
        }

        // Profile Screen
        composable("profile") {
            val user = googleAuthUiClient.getSignedInUser()

            if (user != null) {
                ProfileScreen(
                    user = user,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onSignOut = {
                        coroutineScope.launch {
                            googleAuthUiClient.signOut()
                            navController.navigate("sign_in") {
                                popUpTo("profile") { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    }
}