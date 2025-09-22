package com.example.footballmatchresultsgenerator.data.dao

import androidx.room.*
import com.example.footballmatchresultsgenerator.data.model.Team
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Query("SELECT * FROM teams WHERE competitionId = :competitionId ORDER BY `order`")
    fun getTeamsByCompetition(competitionId: Long): Flow<List<Team>>
    
    @Query("SELECT * FROM teams WHERE competitionId = :competitionId AND `group` = :group ORDER BY `order`")
    fun getTeamsByCompetitionAndGroup(competitionId: Long, group: String): Flow<List<Team>>
    
    @Insert
    suspend fun insertTeam(team: Team): Long
    
    @Insert
    suspend fun insertTeams(teams: List<Team>)
    
    @Update
    suspend fun updateTeam(team: Team)
    
    @Delete
    suspend fun deleteTeam(team: Team)
    
    @Query("DELETE FROM teams WHERE competitionId = :competitionId")
    suspend fun deleteTeamsByCompetition(competitionId: Long)
}
