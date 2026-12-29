package com.sifr.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sifr.app.ui.games.CALC_GAME_ROUTE
import com.sifr.app.ui.games.ChoiceGameMode
import com.sifr.app.ui.games.ChoiceGameScreen
import com.sifr.app.ui.games.DAILY_GAME_ROUTE
import com.sifr.app.ui.games.DailyGameScreen
import com.sifr.app.ui.games.GamesScreen
import com.sifr.app.ui.games.LISTEN_CHOOSE_GAME_ROUTE
import com.sifr.app.ui.games.LISTEN_WRITE_GAME_ROUTE
import com.sifr.app.ui.games.ListenChooseScreen
import com.sifr.app.ui.games.ListenWriteScreen
import com.sifr.app.ui.games.MATCH_GAME_ROUTE
import com.sifr.app.ui.games.MISSING_GAME_ROUTE
import com.sifr.app.ui.games.MatchGameScreen
import com.sifr.app.ui.games.NUMBER_QUIZ_GAME_ROUTE
import com.sifr.app.ui.games.NumberQuizScreen
import com.sifr.app.ui.games.ORDER_GAME_ROUTE
import com.sifr.app.ui.games.OrderNumbersScreen
import com.sifr.app.ui.games.STAR_COUNT_GAME_ROUTE
import com.sifr.app.ui.games.StarCountScreen
import com.sifr.app.ui.games.TRACE_GAME_ROUTE
import com.sifr.app.ui.games.TraceGameScreen
import com.sifr.app.ui.home.HomeScreen
import com.sifr.app.ui.home.HomeViewModel
import com.sifr.app.ui.lessons.LessonsScreen
import com.sifr.app.ui.profiles.ProfilesScreen
import com.sifr.app.ui.progress.ProgressScreen
import com.sifr.app.ui.recitation.RecitationScreen
import com.sifr.app.ui.revision.RevisionScreen
import com.sifr.app.ui.settings.SettingsScreen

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
            ProfilesScreen(onBack = { navController.popBackStack() })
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
                onNumberQuizClick = { navController.navigate(NUMBER_QUIZ_GAME_ROUTE) },
                onCalcClick = { navController.navigate(CALC_GAME_ROUTE) },
                onMissingClick = { navController.navigate(MISSING_GAME_ROUTE) },
                onOrderClick = { navController.navigate(ORDER_GAME_ROUTE) },
                onMatchClick = { navController.navigate(MATCH_GAME_ROUTE) },
                onTraceClick = { navController.navigate(TRACE_GAME_ROUTE) },
                onListenChooseClick = { navController.navigate(LISTEN_CHOOSE_GAME_ROUTE) },
                onListenWriteClick = { navController.navigate(LISTEN_WRITE_GAME_ROUTE) },
                onDailyClick = { navController.navigate(DAILY_GAME_ROUTE) },
            )
        }
        composable(STAR_COUNT_GAME_ROUTE) {
            StarCountScreen(onBack = { navController.popBackStack() })
        }
        composable(NUMBER_QUIZ_GAME_ROUTE) {
            NumberQuizScreen(onBack = { navController.popBackStack() })
        }
        composable(CALC_GAME_ROUTE) {
            ChoiceGameScreen(
                mode = ChoiceGameMode.CALC,
                onBack = { navController.popBackStack() },
            )
        }
        composable(MISSING_GAME_ROUTE) {
            ChoiceGameScreen(
                mode = ChoiceGameMode.MISSING,
                onBack = { navController.popBackStack() },
            )
        }
        composable(ORDER_GAME_ROUTE) {
            OrderNumbersScreen(onBack = { navController.popBackStack() })
        }
        composable(MATCH_GAME_ROUTE) {
            MatchGameScreen(onBack = { navController.popBackStack() })
        }
        composable(TRACE_GAME_ROUTE) {
            TraceGameScreen(onBack = { navController.popBackStack() })
        }
        composable(LISTEN_CHOOSE_GAME_ROUTE) {
            ListenChooseScreen(onBack = { navController.popBackStack() })
        }
        composable(LISTEN_WRITE_GAME_ROUTE) {
            ListenWriteScreen(onBack = { navController.popBackStack() })
        }
        composable(DAILY_GAME_ROUTE) {
            DailyGameScreen(onBack = { navController.popBackStack() })
        }
        composable(SifrDestination.Progress.route) {
            ProgressScreen(onBack = { navController.popBackStack() })
        }
        composable(SifrDestination.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
