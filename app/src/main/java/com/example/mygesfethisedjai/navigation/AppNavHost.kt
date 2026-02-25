package com.example.mygesfethisedjai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.mygesfethisedjai.core.MyGesApp
import com.example.mygesfethisedjai.domain.model.AuthState
import com.example.mygesfethisedjai.ui.screen.common.MainScaffold
import com.example.mygesfethisedjai.ui.screen.login.LoginScreen
import com.example.mygesfethisedjai.ui.screen.login.LoginViewModel
import com.example.mygesfethisedjai.ui.screen.splash.SplashScreen
import com.example.mygesfethisedjai.ui.screen.splash.SplashViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    app: MyGesApp,
    modifier: Modifier = Modifier
    ) {

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH,
        modifier = modifier
    ) {
        composable(NavRoutes.SPLASH) {
            val vm: SplashViewModel = viewModel(
                factory = SplashViewModel.Factory(app.authRepository)
            )
            val state by vm.authState.collectAsState()

            LaunchedEffect(state) {
                when (state) {
                    AuthState.Authenticated -> navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }

                    AuthState.Unauthenticated -> navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }

                    AuthState.Loading -> Unit
                }
            }

            SplashScreen()
        }

        composable(NavRoutes.LOGIN) {
            val vm: LoginViewModel = viewModel(
                factory = LoginViewModel.Factory(app.authRepository)
            )
            val uiState by vm.uiState.collectAsState()

            LoginScreen(
                uiState = uiState,
                onLoginClick = { username, password ->
                    vm.onLogin(username, password)
                },
                onClearError = { vm.clearError() },
                onLoginSuccess = {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.MAIN) {
            LaunchedEffect(Unit) {
                app.authRepository.authState
                    .distinctUntilChanged()
                    .collect { state ->
                        if (state == AuthState.Unauthenticated) {
                            navController.navigate(NavRoutes.LOGIN) {
                                popUpTo(NavRoutes.MAIN) { inclusive = true }
                            }
                        }
                    }
            }
            MainScaffold(app = app)
        }
    }
}

