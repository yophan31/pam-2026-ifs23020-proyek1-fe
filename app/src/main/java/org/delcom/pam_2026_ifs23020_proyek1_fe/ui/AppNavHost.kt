package org.delcom.pam_2026_ifs23020_proyek1_fe.ui

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.HomeScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.ProfileScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.auth.LoginScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.auth.RegisterScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent.SportEventAddScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent.SportEventDetailScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent.SportEventEditScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.sportevent.SportEventsScreen
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.AuthViewModel
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.SportEventViewModel

@Composable
fun AppNavHost(navController: NavHostController) {
    // ViewModels are scoped to the NavHost so both Auth and SportEvent share the same instances
    val authViewModel: AuthViewModel = hiltViewModel()
    val sportEventViewModel: SportEventViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = ConstHelper.RouteNames.AuthLogin.path
    ) {
        // ─── Auth ─────────────────────────────────────────────────────
        composable(ConstHelper.RouteNames.AuthLogin.path) {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel,
            )
        }

        composable(ConstHelper.RouteNames.AuthRegister.path) {
            RegisterScreen(
                navController = navController,
                authViewModel = authViewModel,
            )
        }

        // ─── Main ─────────────────────────────────────────────────────
        composable(ConstHelper.RouteNames.Home.path) {
            HomeScreen(
                navController = navController,
                authViewModel = authViewModel,
                sportEventViewModel = sportEventViewModel,
            )
        }

        composable(ConstHelper.RouteNames.Profile.path) {
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel,
                sportEventViewModel = sportEventViewModel,
            )
        }

        // ─── Sport Events ─────────────────────────────────────────────
        composable(ConstHelper.RouteNames.SportEvents.path) {
            SportEventsScreen(
                navController = navController,
                authViewModel = authViewModel,
                sportEventViewModel = sportEventViewModel,
            )
        }

        composable(ConstHelper.RouteNames.SportEventsAdd.path) {
            SportEventAddScreen(
                navController = navController,
                authViewModel = authViewModel,
                sportEventViewModel = sportEventViewModel,
            )
        }

        composable(
            route = ConstHelper.RouteNames.SportEventsDetail.path,
            arguments = listOf(navArgument("sportEventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sportEventId = backStackEntry.arguments?.getString("sportEventId") ?: ""
            SportEventDetailScreen(
                navController = navController,
                authViewModel = authViewModel,
                sportEventViewModel = sportEventViewModel,
                sportEventId = sportEventId,
            )
        }

        composable(
            route = ConstHelper.RouteNames.SportEventsEdit.path,
            arguments = listOf(navArgument("sportEventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sportEventId = backStackEntry.arguments?.getString("sportEventId") ?: ""
            SportEventEditScreen(
                navController = navController,
                authViewModel = authViewModel,
                sportEventViewModel = sportEventViewModel,
                sportEventId = sportEventId,
            )
        }
    }
}
