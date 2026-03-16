package com.iot.jeevanrakshak.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.iot.jeevanrakshak.ui.screens.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel

sealed class Screen(val route: String) {
    object Splash     : Screen("splash")
    object Home       : Screen("home")
    object Login      : Screen("login")
    object Register   : Screen("register")
    object ForgotPass : Screen("forgot_password")
    object Dashboard  : Screen("dashboard")
    object Profile    : Screen("profile")
    object Vitals     : Screen("vitals")
    object Chat       : Screen("chat")
    object HowToUse   : Screen("how_to_use")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val vm: AppViewModel = viewModel()
    val authState by vm.authState.collectAsState()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                authState = authState,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                vm = vm,
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToDashboard = { navController.navigate(Screen.Dashboard.route) },
                onNavigateToHowToUse = { navController.navigate(Screen.HowToUse.route) }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                vm = vm,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgot = { navController.navigate(Screen.ForgotPass.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                vm = vm,
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ForgotPass.route) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Dashboard.route) { MainScreen(vm, { navController.navigate(Screen.Home.route) }, { vm.logout(); navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } }, 0) }

        composable(Screen.Vitals.route) { MainScreen(vm, { navController.navigate(Screen.Home.route) }, { vm.logout(); navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } }, 1) }

        composable(Screen.Chat.route) { MainScreen(vm, { navController.navigate(Screen.Home.route) }, { vm.logout(); navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } }, 2) }

        composable(Screen.Profile.route) { MainScreen(vm, { navController.navigate(Screen.Home.route) }, { vm.logout(); navController.navigate(Screen.Home.route) { popUpTo(0) { inclusive = true } } }, 3) }

        composable(Screen.HowToUse.route) {
            HowToUseScreen(onBack = { navController.popBackStack() })
        }
    }
}
