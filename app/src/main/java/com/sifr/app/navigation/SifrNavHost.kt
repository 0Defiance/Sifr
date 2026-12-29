package com.sifr.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sifr.app.R
import com.sifr.app.ui.games.GamesScreen
import com.sifr.app.ui.games.STAR_COUNT_GAME_ROUTE
import com.sifr.app.ui.games.StarCountScreen
import com.sifr.app.ui.home.HomeScreen
import com.sifr.app.ui.home.HomeViewModel
import com.sifr.app.ui.lessons.LessonsScreen
import com.sifr.app.ui.recitation.RecitationScreen
import com.sifr.app.ui.revision.RevisionScreen
import com.sifr.app.ui.sections.SectionPlaceholderScreen

@Composable
fun SifrNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = SifrDestination.Home.route,
    ) {
        composable(SifrDestination.Home.route) {
            val homeViewModel: HomeViewModel = viewModel()
            HomeScreen(
                viewModel = homeViewModel,
                onProfileClick = { navController.navigate(SifrDestination.Profiles.route) },
                onSectionClick = { destination -> navController.navigate(destination.route) },
                onContinueClick = { navController.navigate(SifrDestination.Lessons.route) },
            )
        }
        composable(SifrDestination.Profiles.route) {
            SectionPlaceholderScreen(
                title = SifrDestination.Profiles.labelRes,
                messageRes = R.string.placeholder_profiles,
                onBack = { navController.popBackStack() },
            )
        }
        composable(SifrDestination.Lessons.route) {
            LessonsScreen(onBack = { navController.popBackStack() })
        }
        composable(SifrDestination.Revision.route) {
            RevisionScreen(onBack = { navController.popBackStack() })
        }
        composable(SifrDestination.Recitation.route) {
            RecitationScreen(onBack = { navController.popBackStack() })
        }
        composable(SifrDestination.Games.route) {
            GamesScreen(
                onBack = { navController.popBackStack() },
                onStarCountClick = { navController.navigate(STAR_COUNT_GAME_ROUTE) },
            )
        }
        composable(STAR_COUNT_GAME_ROUTE) {
            StarCountScreen(onBack = { navController.popBackStack() })
        }
        composable(SifrDestination.Progress.route) {
            SectionPlaceholderScreen(
                title = SifrDestination.Progress.labelRes,
                messageRes = R.string.placeholder_progress,
                onBack = { navController.popBackStack() },
            )
        }
        composable(SifrDestination.Settings.route) {
            SectionPlaceholderScreen(
                title = SifrDestination.Settings.labelRes,
                messageRes = R.string.placeholder_settings,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
