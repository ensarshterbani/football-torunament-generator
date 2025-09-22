package com.example.footballmatchresultsgenerator.data.dao

import androidx.room.*
import com.example.footballmatchresultsgenerator.data.model.Competition
import kotlinx.coroutines.flow.Flow

@Dao
interface CompetitionDao {
    @Query("SELECT * FROM competitions ORDER BY createdAt DESC")
    fun getAllCompetitions(): Flow<List<Competition>>
    
    @Query("SELECT * FROM competitions WHERE id = :competitionId")
    suspend fun getCompetitionById(competitionId: Long): Competition?
    
    @Insert
    suspend fun insertCompetition(competition: Competition): Long
    
    @Update
    suspend fun updateCompetition(competition: Competition)
    
    @Delete
    suspend fun deleteCompetition(competition: Competition)
    
    @Query("UPDATE competitions SET isActive = :isActive WHERE id = :competitionId")
    suspend fun updateCompetitionStatus(competitionId: Long, isActive: Boolean)
}
