package com.example.footballmatchresultsgenerator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "competitions")
data class Competition(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: CompetitionType,
    val numberOfTeams: Int,
    val groupStageFormat: MatchFormat = MatchFormat.SINGLE_ROUND,
    val knockoutFormat: MatchFormat = MatchFormat.SINGLE_ROUND,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

enum class CompetitionType {
    LEAGUE,
    GROUP_STAGE_KNOCKOUT
}

enum class MatchFormat {
    SINGLE_ROUND,    // Each team plays each other once
    DOUBLE_ROUND     // Each team plays each other twice (home and away)
}
