package com.example.ucp2.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.di.ViewModelFactory
import com.example.ucp2.ui.auth.AuthViewModel
import com.example.ucp2.ui.auth.LoginScreen
import com.example.ucp2.ui.auth.RegisterScreen
import com.example.ucp2.ui.hewan.HewanDetailScreen
import com.example.ucp2.ui.hewan.HewanFormScreen
import com.example.ucp2.ui.hewan.HewanListScreen
import com.example.ucp2.ui.profile.ProfileScreen
import kotlinx.coroutines.delay

@Composable
fun TernakNavGraph(navController: NavHostController = rememberNavController()) {
    // ViewModel ini dibuat di luar NavHost -> hidup selama Activity (dipakai bersama semua layar)
    val sessionViewModel: AuthViewModel = viewModel(factory = ViewModelFactory.Factory)
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val username by sessionViewModel.username.collectAsStateWithLifecycle()

    // AUTO-LOGOUT: jika token terhapus (logout / AuthInterceptor menerima 401-403)
    // saat user berada di layar terproteksi -> paksa ke Login & bersihkan back stack.
    LaunchedEffect(isLoggedIn) {
        val current = navController.currentDestination?.route
        if (isLoggedIn == false && current != null && current !in Routes.publicRoutes) {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen()
            // Setiap aplikasi dijalankan: hapus sesi lama lalu selalu ke halaman Login
            LaunchedEffect(Unit) {
                sessionViewModel.clearOldSession()
                delay(800) // tampilkan splash sebentar
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HewanListScreen(
                username = username,
                onHewanClick = { id -> navController.navigate(Routes.detail(id)) },
                onAddClick = { navController.navigate(Routes.formAdd()) },
                onProfileClick = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = { sessionViewModel.logout() } // navigasi ke Login ditangani LaunchedEffect di atas
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Routes.ARG_ID) ?: return@composable
            HewanDetailScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.formEdit(it)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument(Routes.ARG_ID) {
                type = NavType.IntType
                defaultValue = -1 // -1 = mode tambah
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Routes.ARG_ID)?.takeIf { it > 0 }
            HewanFormScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun SplashScreen() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Pets, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "TernakKU",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        CircularProgressIndicator()
    }
}
