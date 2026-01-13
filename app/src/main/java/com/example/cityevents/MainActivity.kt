package com.example.cityevents

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cityevents.data.ServiceLocator
import com.example.cityevents.model.Screen
import com.example.cityevents.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inițializăm ServiceLocator pentru DataStore și Retrofit
        ServiceLocator.init(this)

        enableEdgeToEdge()

        setContent {
            CityEventsTheme {
                val navController = rememberNavController()
                val repository = ServiceLocator.repository
                val scope = rememberCoroutineScope()

                // Monitorizăm starea autentificării în timp real
                // null = se încarcă, true = logat, false = nelogat
                val isAuthenticated by repository.isAuthenticated.collectAsState(initial = null)

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Afișăm un indicator de încărcare până când DataStore citește token-ul
                    if (isAuthenticated == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        NavHost(
                            navController = navController,
                            // Dacă este deja autentificat, pornim direct la Listă (Auto-login)
                            startDestination = if (isAuthenticated == true) Screen.List.route else Screen.Login.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // Pagina de Login
                            composable(Screen.Login.route) {
                                val loginViewModel: LoginViewModel = viewModel { LoginViewModel(repository) }

                                LoginScreen(
                                    viewModel = loginViewModel,
                                    onLoginSuccess = {
                                        navController.navigate(Screen.List.route) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            // Pagina de Listă
                            composable(Screen.List.route) {
                                EventListScreen(
                                    repository = repository,
                                    onEventClick = { id ->
                                        navController.navigate(Screen.Edit.createRoute(id))
                                    },
                                    onLogout = {
                                        // Ștergem token-ul și navigăm înapoi la Login
                                        scope.launch {
                                            repository.logout()
                                            navController.navigate(Screen.Login.route) {
                                                popUpTo(Screen.List.route) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }

                            // Pagina de Editare
                            composable(Screen.Edit.route) { backStackEntry ->
                                val itemId = backStackEntry.arguments?.getString("itemId")?.toIntOrNull() ?: 0
                                EventEditScreen(
                                    eventId = itemId,
                                    repository = repository,
                                    onSave = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}