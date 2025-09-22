package com.example.footballmatchresultsgenerator.data.model

data class Standings(
    val team: Team,
    val matchesPlayed: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val goalDifference: Int = 0,
    val points: Int = 0
) {
    fun calculateGoalDifference(): Int = goalsFor - goalsAgainst
    
    fun calculatePoints(): Int = (wins * 3) + draws
}
