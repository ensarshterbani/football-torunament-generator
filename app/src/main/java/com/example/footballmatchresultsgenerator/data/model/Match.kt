package com.example.footballmatchresultsgenerator.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val competitionId: Long,
    val homeTeamId: Long,
    val awayTeamId: Long,
    val homeTeamScore: Int? = null,
    val awayTeamScore: Int? = null,
    val round: Int, // Round number for the competition
    val matchNumber: Int, // Match number within the round
    val isPlayed: Boolean = false,
    val group: String? = null, // For group stage competitions
    val isKnockout: Boolean = false // For knockout matches
)

data class MatchWithTeams(
    @Embedded val match: Match,
    @Embedded(prefix = "homeTeam_") val homeTeam: Team,
    @Embedded(prefix = "awayTeam_") val awayTeam: Team
)
