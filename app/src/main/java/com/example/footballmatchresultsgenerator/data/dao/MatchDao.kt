package com.example.footballmatchresultsgenerator.data.dao

import androidx.room.*
import com.example.footballmatchresultsgenerator.data.model.Match
import com.example.footballmatchresultsgenerator.data.model.MatchWithTeams
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches WHERE competitionId = :competitionId ORDER BY round, matchNumber")
    fun getMatchesByCompetition(competitionId: Long): Flow<List<Match>>
    
    @Query("SELECT * FROM matches WHERE competitionId = :competitionId AND round = :round ORDER BY matchNumber")
    fun getMatchesByCompetitionAndRound(competitionId: Long, round: Int): Flow<List<Match>>
    
    @Query("SELECT * FROM matches WHERE competitionId = :competitionId AND `group` = :group ORDER BY round, matchNumber")
    fun getMatchesByCompetitionAndGroup(competitionId: Long, group: String): Flow<List<Match>>
    
    @Transaction
    @Query("""
        SELECT m.*, 
               ht.id as homeTeam_id, ht.competitionId as homeTeam_competitionId, 
               ht.name as homeTeam_name, ht.`group` as homeTeam_group, ht.`order` as homeTeam_order,
               at.id as awayTeam_id, at.competitionId as awayTeam_competitionId,
               at.name as awayTeam_name, at.`group` as awayTeam_group, at.`order` as awayTeam_order
        FROM matches m 
        JOIN teams ht ON m.homeTeamId = ht.id 
        JOIN teams at ON m.awayTeamId = at.id 
        WHERE m.competitionId = :competitionId 
        ORDER BY m.round, m.matchNumber
    """)
    fun getMatchesWithTeamsByCompetition(competitionId: Long): Flow<List<MatchWithTeams>>
    
    @Insert
    suspend fun insertMatch(match: Match): Long
    
    @Insert
    suspend fun insertMatches(matches: List<Match>)
    
    @Update
    suspend fun updateMatch(match: Match)
    
    @Delete
    suspend fun deleteMatch(match: Match)
    
    @Query("DELETE FROM matches WHERE competitionId = :competitionId")
    suspend fun deleteMatchesByCompetition(competitionId: Long)
    
    @Query("UPDATE matches SET homeTeamScore = :homeScore, awayTeamScore = :awayScore, isPlayed = 1 WHERE id = :matchId")
    suspend fun updateMatchResult(matchId: Long, homeScore: Int, awayScore: Int)
    
    @Query("UPDATE matches SET homeTeamScore = NULL, awayTeamScore = NULL, isPlayed = 0 WHERE id = :matchId")
    suspend fun clearMatchResult(matchId: Long)
}
