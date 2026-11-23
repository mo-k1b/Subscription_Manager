package com.example.submanager.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.submanager.data.db.AppDatabase
import com.example.submanager.data.repository.SubscriptionRepositoryImpl
import com.example.submanager.data.session.SessionManager
import com.example.submanager.ui.auth.AuthViewModel
import com.example.submanager.ui.auth.AuthViewModelFactory
import com.example.submanager.ui.auth.LoginScreen
import com.example.submanager.ui.auth.RegisterScreen
import com.example.submanager.ui.dashboard.DashboardScreen
import com.example.submanager.ui.dashboard.DashboardViewModel
import com.example.submanager.ui.dashboard.DashboardViewModelFactory
import com.example.submanager.ui.stats.StatsScreen
import com.example.submanager.ui.stats.StatsViewModel
import com.example.submanager.ui.stats.StatsViewModelFactory
import com.example.submanager.ui.subscription.SubscriptionFormScreen
import com.example.submanager.ui.subscription.SubscriptionFormViewModel
import com.example.submanager.ui.subscription.SubscriptionFormViewModelFactory

@Composable
fun AppNavigation(
    db: AppDatabase,
    sessionManager: SessionManager,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val userIdState by sessionManager.getUserId().collectAsState(initial = -1L)

    if (userIdState == -1L) {
        // Session loading state
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = if (userIdState != null && userIdState!! > 0L) "dashboard" else "login"

    val subscriptionRepository = remember(db) { SubscriptionRepositoryImpl(db.subscriptionDao()) }
    val authViewModelFactory = remember(db, sessionManager) {
        AuthViewModelFactory(db.userDao(), sessionManager)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize()
    ) {
        // Auth Destinations
        composable("login") {
            val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
            val loginState by authViewModel.loginState.collectAsState()

            LoginScreen(
                state = loginState,
                onEmailChanged = authViewModel::onLoginEmailChanged,
                onPasswordChanged = authViewModel::onLoginPasswordChanged,
                onTogglePasswordVisibility = authViewModel::toggleLoginPasswordVisibility,
                onLoginSubmitted = {
                    authViewModel.login { _ ->
                        navController.navigate("dashboard") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    authViewModel.resetRegisterState()
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
            val registerState by authViewModel.registerState.collectAsState()

            RegisterScreen(
                state = registerState,
                onNameChanged = authViewModel::onRegisterNameChanged,
                onEmailChanged = authViewModel::onRegisterEmailChanged,
                onPasswordChanged = authViewModel::onRegisterPasswordChanged,
                onTogglePasswordVisibility = authViewModel::toggleRegisterPasswordVisibility,
                onBirthdateChanged = authViewModel::onRegisterBirthdateChanged,
                onGenderChanged = authViewModel::onRegisterGenderChanged,
                onSetDatePickerVisible = authViewModel::setDatePickerVisible,
                onSetGenderExpanded = authViewModel::setGenderDropdownExpanded,
                onRegisterSubmitted = {
                    authViewModel.register {
                        authViewModel.setRegistrationSuccessBanner(true)
                        authViewModel.resetRegisterState()
                        navController.navigate("login") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // Main Destinations
        composable("dashboard") {
            val dashboardFactory = remember(db, sessionManager) {
                DashboardViewModelFactory(subscriptionRepository, db.userDao(), sessionManager)
            }
            val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)

            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToAddSubscription = { navController.navigate("add_subscription") },
                onNavigateToEditSubscription = { subId -> navController.navigate("edit_subscription/$subId") },
                onNavigateToStats = { navController.navigate("stats") },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("add_subscription") {
            val formFactory = remember(db, sessionManager) {
                SubscriptionFormViewModelFactory(subscriptionRepository, db.userDao(), sessionManager)
            }
            val formViewModel: SubscriptionFormViewModel = viewModel(factory = formFactory)

            SubscriptionFormScreen(
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "edit_subscription/{subId}",
            arguments = listOf(navArgument("subId") { type = NavType.LongType })
        ) { backStackEntry ->
            val subId = backStackEntry.arguments?.getLong("subId") ?: 0L
            val formFactory = remember(db, sessionManager, subId) {
                SubscriptionFormViewModelFactory(
                    subscriptionRepository = subscriptionRepository,
                    userDao = db.userDao(),
                    sessionManager = sessionManager,
                    subscriptionId = subId
                )
            }
            val formViewModel: SubscriptionFormViewModel = viewModel(factory = formFactory)

            SubscriptionFormScreen(
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("stats") {
            val statsFactory = remember(db, sessionManager) {
                StatsViewModelFactory(subscriptionRepository, sessionManager)
            }
            val statsViewModel: StatsViewModel = viewModel(factory = statsFactory)

            StatsScreen(
                viewModel = statsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditSubscription = { subId -> navController.navigate("edit_subscription/$subId") }
            )
        }
    }
}
