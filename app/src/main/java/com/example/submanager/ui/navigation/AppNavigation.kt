package com.example.submanager.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.submanager.data.db.AppDatabase
import com.example.submanager.data.repository.SubscriptionRepositoryImpl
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
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val subscriptionRepository = remember(db) { SubscriptionRepositoryImpl(db.subscriptionDao()) }

    NavHost(
        navController = navController,
        startDestination = "dashboard",
        modifier = modifier.fillMaxSize()
    ) {
        // Main Destinations
        composable("dashboard") {
            val dashboardFactory = remember(db) {
                DashboardViewModelFactory(subscriptionRepository, db.userDao())
            }
            val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)

            DashboardScreen(
                viewModel = dashboardViewModel,
                onNavigateToAddSubscription = { navController.navigate("add_subscription") },
                onNavigateToEditSubscription = { subId -> navController.navigate("edit_subscription/$subId") },
                onNavigateToStats = { navController.navigate("stats") }
            )
        }

        composable("add_subscription") {
            val formFactory = remember(db) {
                SubscriptionFormViewModelFactory(subscriptionRepository, db.userDao())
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
            val formFactory = remember(db, subId) {
                SubscriptionFormViewModelFactory(
                    subscriptionRepository = subscriptionRepository,
                    userDao = db.userDao(),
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
            val statsFactory = remember(db) {
                StatsViewModelFactory(subscriptionRepository)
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
