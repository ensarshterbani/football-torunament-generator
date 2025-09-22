package com.example.footballmatchresultsgenerator.ui.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object CreateCompetition : Screen("create_competition")
    object Competition : Screen("competition/{competitionId}") {
        val arguments = listOf(
            navArgument("competitionId") {
                type = NavType.LongType
            }
        )
        
        fun createRoute(competitionId: Long) = "competition/$competitionId"
    }
}
