package com.example.footballmatchresultsgenerator.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.footballmatchresultsgenerator.ui.screens.CompetitionScreen
import com.example.footballmatchresultsgenerator.ui.screens.CreateCompetitionScreen
import com.example.footballmatchresultsgenerator.ui.screens.HomeScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToCreate = { navController.navigate(Screen.CreateCompetition.route) },
                onNavigateToCompetition = { competitionId ->
                    navController.navigate(Screen.Competition.createRoute(competitionId))
                }
            )
        }
        
        composable(Screen.CreateCompetition.route) {
            CreateCompetitionScreen(
                onNavigateBack = { navController.popBackStack() },
                onCompetitionCreated = { competitionId ->
                    navController.popBackStack()
                    navController.navigate(Screen.Competition.createRoute(competitionId))
                }
            )
        }
        
        composable(
            route = Screen.Competition.route,
            arguments = Screen.Competition.arguments
        ) {
            CompetitionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
