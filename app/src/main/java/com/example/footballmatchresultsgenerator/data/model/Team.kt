package com.example.footballmatchresultsgenerator.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class Team(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val competitionId: Long,
    val name: String,
    val group: String? = null, // For group stage competitions
    val order: Int // To maintain team order in the competition
)
