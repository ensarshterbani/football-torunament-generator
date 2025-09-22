package com.example.footballmatchresultsgenerator.data.repository

import com.example.footballmatchresultsgenerator.data.dao.CompetitionDao
import com.example.footballmatchresultsgenerator.data.dao.MatchDao
import com.example.footballmatchresultsgenerator.data.dao.TeamDao
import com.example.footballmatchresultsgenerator.data.model.*
import com.example.footballmatchresultsgenerator.data.util.FixtureGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompetitionRepository @Inject constructor(
    private val competitionDao: CompetitionDao,
    private val teamDao: TeamDao,
    private val matchDao: MatchDao
) {
    fun getAllCompetitions(): Flow<List<Competition>> = competitionDao.getAllCompetitions()
    
    suspend fun getCompetitionById(id: Long): Competition? = competitionDao.getCompetitionById(id)
    
    fun getTeamsByCompetition(competitionId: Long): Flow<List<Team>> = 
        teamDao.getTeamsByCompetition(competitionId)
    
    fun getTeamsByCompetitionAndGroup(competitionId: Long, group: String): Flow<List<Team>> =
        teamDao.getTeamsByCompetitionAndGroup(competitionId, group)
    
    fun getMatchesByCompetition(competitionId: Long): Flow<List<Match>> =
        matchDao.getMatchesByCompetition(competitionId)
    
    fun getMatchesWithTeamsByCompetition(competitionId: Long): Flow<List<MatchWithTeams>> =
        matchDao.getMatchesWithTeamsByCompetition(competitionId)
    
    fun getMatchesByCompetitionAndRound(competitionId: Long, round: Int): Flow<List<Match>> =
        matchDao.getMatchesByCompetitionAndRound(competitionId, round)
    
    suspend fun createCompetition(
        name: String,
        type: CompetitionType,
        teamNames: List<String>,
        groupStageFormat: MatchFormat = MatchFormat.SINGLE_ROUND,
        knockoutFormat: MatchFormat = MatchFormat.SINGLE_ROUND
    ): Long {
        val competition = Competition(
            name = name,
            type = type,
            numberOfTeams = teamNames.size,
            groupStageFormat = groupStageFormat,
            knockoutFormat = knockoutFormat
        )
        val competitionId = competitionDao.insertCompetition(competition)
        
        // Create teams with group assignments for group stage competitions
        val teams = if (type == CompetitionType.GROUP_STAGE_KNOCKOUT) {
            // Randomly distribute teams into groups
            val shuffledTeamNames = teamNames.shuffled()
            val groupSize = when {
                teamNames.size <= 8 -> 4
                teamNames.size <= 12 -> 4
                teamNames.size <= 16 -> 4
                teamNames.size <= 20 -> 5
                teamNames.size <= 24 -> 4
                else -> 4
            }
            val numberOfGroups = (teamNames.size + groupSize - 1) / groupSize
            
            shuffledTeamNames.mapIndexed { index, teamName ->
                val groupIndex = index / groupSize
                val groupName = ('A' + groupIndex).toString()
                
                Team(
                    competitionId = competitionId,
                    name = teamName,
                    group = groupName,
                    order = index
                )
            }
        } else {
            // League competition - no groups
            teamNames.mapIndexed { index, teamName ->
                Team(
                    competitionId = competitionId,
                    name = teamName,
                    order = index
                )
            }
        }
        
        teamDao.insertTeams(teams)
        
        // Fetch the teams with their generated IDs
        val teamsWithIds = teamDao.getTeamsByCompetition(competitionId).first()
        
        val fixtures = FixtureGenerator.generateFixtures(competitionId, teamsWithIds, type, groupStageFormat, knockoutFormat)
        matchDao.insertMatches(fixtures)
        
        return competitionId
    }
    
    suspend fun updateMatchResult(matchId: Long, homeScore: Int, awayScore: Int) {
        matchDao.updateMatchResult(matchId, homeScore, awayScore)
    }
    
    suspend fun clearMatchResult(matchId: Long) {
        matchDao.clearMatchResult(matchId)
    }
    
    suspend fun randomizeRound(competitionId: Long, round: Int) {
        val roundMatches = matchDao.getMatchesByCompetitionAndRound(competitionId, round).first()
        roundMatches.forEach { match ->
            val randomHome = (0..5).random()
            val randomAway = (0..5).random()
            matchDao.updateMatchResult(match.id, randomHome, randomAway)
        }
    }
    
    suspend fun isGroupStageComplete(competitionId: Long): Boolean {
        val groupStageMatches = matchDao.getMatchesByCompetition(competitionId).first()
            .filter { !it.isKnockout }
        return groupStageMatches.all { it.isPlayed }
    }
    
    suspend fun getQualifiedTeamsFromGroups(competitionId: Long): List<Team> {
        val competition = competitionDao.getCompetitionById(competitionId) ?: return emptyList()
        val teams = teamDao.getTeamsByCompetition(competitionId).first()
        val groups = teams.mapNotNull { it.group }.distinct()
        
        val qualifiedTeams = mutableListOf<Team>()
        
        groups.forEach { group ->
            val groupStandings = getStandingsForGroup(competitionId, group)
            // Take top 2 teams from each group (or top 1 if many groups)
            val qualifiersPerGroup = if (groups.size <= 4) 2 else 1
            qualifiedTeams.addAll(groupStandings.take(qualifiersPerGroup).map { it.team })
        }
        
        return qualifiedTeams
    }
    
    private suspend fun getStandingsForGroup(competitionId: Long, group: String): List<Standings> {
        val teams = teamDao.getTeamsByCompetitionAndGroup(competitionId, group).first()
        val matches = matchDao.getMatchesByCompetitionAndGroup(competitionId, group).first()
        
        return teams.map { team ->
            val teamMatches = matches.filter { 
                (it.homeTeamId == team.id || it.awayTeamId == team.id) && it.isPlayed 
            }
            
            var wins = 0
            var draws = 0
            var losses = 0
            var goalsFor = 0
            var goalsAgainst = 0
            
            teamMatches.forEach { match ->
                if (match.homeTeamId == team.id) {
                    goalsFor += match.homeTeamScore ?: 0
                    goalsAgainst += match.awayTeamScore ?: 0
                    when {
                        (match.homeTeamScore ?: 0) > (match.awayTeamScore ?: 0) -> wins++
                        (match.homeTeamScore ?: 0) < (match.awayTeamScore ?: 0) -> losses++
                        else -> draws++
                    }
                } else {
                    goalsFor += match.awayTeamScore ?: 0
                    goalsAgainst += match.homeTeamScore ?: 0
                    when {
                        (match.awayTeamScore ?: 0) > (match.homeTeamScore ?: 0) -> wins++
                        (match.awayTeamScore ?: 0) < (match.homeTeamScore ?: 0) -> losses++
                        else -> draws++
                    }
                }
            }
            
            Standings(
                team = team,
                matchesPlayed = teamMatches.size,
                wins = wins,
                draws = draws,
                losses = losses,
                goalsFor = goalsFor,
                goalsAgainst = goalsAgainst,
                goalDifference = goalsFor - goalsAgainst,
                points = (wins * 3) + draws
            )
        }.sortedWith(compareByDescending<Standings> { it.points }
            .thenByDescending { it.goalDifference }
            .thenByDescending { it.goalsFor })
    }
    
    suspend fun deleteCompetition(competition: Competition) {
        matchDao.deleteMatchesByCompetition(competition.id)
        teamDao.deleteTeamsByCompetition(competition.id)
        competitionDao.deleteCompetition(competition)
    }
    
    suspend fun getStandings(competitionId: Long): List<Standings> {
        val teams = teamDao.getTeamsByCompetition(competitionId).first()
        val matches = matchDao.getMatchesByCompetition(competitionId).first()
        
        return teams.map { team ->
            val teamMatches = matches.filter { 
                (it.homeTeamId == team.id || it.awayTeamId == team.id) && it.isPlayed 
            }
            
            var wins = 0
            var draws = 0
            var losses = 0
            var goalsFor = 0
            var goalsAgainst = 0
            
            teamMatches.forEach { match ->
                if (match.homeTeamId == team.id) {
                    goalsFor += match.homeTeamScore ?: 0
                    goalsAgainst += match.awayTeamScore ?: 0
                    when {
                        (match.homeTeamScore ?: 0) > (match.awayTeamScore ?: 0) -> wins++
                        (match.homeTeamScore ?: 0) < (match.awayTeamScore ?: 0) -> losses++
                        else -> draws++
                    }
                } else {
                    goalsFor += match.awayTeamScore ?: 0
                    goalsAgainst += match.homeTeamScore ?: 0
                    when {
                        (match.awayTeamScore ?: 0) > (match.homeTeamScore ?: 0) -> wins++
                        (match.awayTeamScore ?: 0) < (match.homeTeamScore ?: 0) -> losses++
                        else -> draws++
                    }
                }
            }
            
            Standings(
                team = team,
                matchesPlayed = teamMatches.size,
                wins = wins,
                draws = draws,
                losses = losses,
                goalsFor = goalsFor,
                goalsAgainst = goalsAgainst,
                goalDifference = goalsFor - goalsAgainst,
                points = (wins * 3) + draws
            )
        }.sortedWith(compareByDescending<Standings> { it.points }
            .thenByDescending { it.goalDifference }
            .thenByDescending { it.goalsFor })
    }
}
