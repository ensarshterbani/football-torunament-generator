package com.example.footballmatchresultsgenerator.data.util

import com.example.footballmatchresultsgenerator.data.model.CompetitionType
import com.example.footballmatchresultsgenerator.data.model.Match
import com.example.footballmatchresultsgenerator.data.model.MatchFormat
import com.example.footballmatchresultsgenerator.data.model.Team

object FixtureGenerator {
    fun generateFixtures(
        competitionId: Long,
        teams: List<Team>,
        type: CompetitionType,
        groupStageFormat: MatchFormat = MatchFormat.SINGLE_ROUND,
        knockoutFormat: MatchFormat = MatchFormat.SINGLE_ROUND
    ): List<Match> {
        return when (type) {
            CompetitionType.LEAGUE -> generateLeagueFixtures(competitionId, teams, groupStageFormat)
            CompetitionType.GROUP_STAGE_KNOCKOUT -> generateGroupStageFixtures(competitionId, teams, groupStageFormat)
        }
    }
    
    private fun generateLeagueFixtures(competitionId: Long, teams: List<Team>, format: MatchFormat): List<Match> {
        val fixtures = mutableListOf<Match>()
        val numberOfTeams = teams.size
        
        if (numberOfTeams < 2) return fixtures
        
        // Shuffle teams first for complete randomization
        val shuffledTeams = teams.shuffled().toMutableList()
        
        // Handle odd number of teams by adding a "bye" (null team)
        if (numberOfTeams % 2 == 1) {
            shuffledTeams.add(Team(0, 0, "BYE", null, -1)) // Dummy team for bye
        }
        
        val totalTeams = shuffledTeams.size
        val rounds = totalTeams - 1
        val matchesPerRound = totalTeams / 2
        
        // Track home/away balance for each team
        val homeAwayBalance = mutableMapOf<Long, Int>() // +1 for home, -1 for away
        shuffledTeams.forEach { team ->
            if (team.name != "BYE") {
                homeAwayBalance[team.id] = 0
            }
        }
        
        // Generate round-robin using circle method with home/away balancing
        for (round in 1..rounds) {
            var matchNumber = 1
            val roundMatches = mutableListOf<Match>()
            
            for (i in 0 until matchesPerRound) {
                val team1Index = i
                val team2Index = totalTeams - 1 - i
                
                val team1 = shuffledTeams[team1Index]
                val team2 = shuffledTeams[team2Index]
                
                // Skip matches involving the bye team
                if (team1.name != "BYE" && team2.name != "BYE") {
                    // Determine home/away based on consecutive game constraints and balance
                    val team1Balance = homeAwayBalance[team1.id] ?: 0
                    val team2Balance = homeAwayBalance[team2.id] ?: 0
                    
                    // Check consecutive home/away games for both teams
                    val team1ConsecutiveHome = getConsecutiveHomeGames(fixtures, team1.id, round - 1)
                    val team1ConsecutiveAway = getConsecutiveAwayGames(fixtures, team1.id, round - 1)
                    val team2ConsecutiveHome = getConsecutiveHomeGames(fixtures, team2.id, round - 1)
                    val team2ConsecutiveAway = getConsecutiveAwayGames(fixtures, team2.id, round - 1)
                    
                    val (homeTeam, awayTeam) = when {
                        // Hard constraint: Prevent 3 consecutive home games
                        team1ConsecutiveHome >= 2 && team2ConsecutiveHome < 2 -> Pair(team2, team1)
                        team2ConsecutiveHome >= 2 && team1ConsecutiveHome < 2 -> Pair(team1, team2)
                        
                        // Hard constraint: Prevent 3 consecutive away games
                        team1ConsecutiveAway >= 2 && team2ConsecutiveAway < 2 -> Pair(team1, team2)
                        team2ConsecutiveAway >= 2 && team1ConsecutiveAway < 2 -> Pair(team2, team1)
                        
                        // Soft constraint: Balance overall home/away games
                        team1Balance < team2Balance - 1 -> Pair(team1, team2)
                        team2Balance < team1Balance - 1 -> Pair(team2, team1)
                        
                        // Prefer alternation when possible
                        team1ConsecutiveHome == 1 && team2ConsecutiveHome == 0 -> Pair(team2, team1)
                        team2ConsecutiveHome == 1 && team1ConsecutiveHome == 0 -> Pair(team1, team2)
                        team1ConsecutiveAway == 1 && team2ConsecutiveAway == 0 -> Pair(team1, team2)
                        team2ConsecutiveAway == 1 && team1ConsecutiveAway == 0 -> Pair(team2, team1)
                        
                        // Default: Random assignment
                        else -> if ((0..1).random() == 0) Pair(team1, team2) else Pair(team2, team1)
                    }
                    
                    roundMatches.add(
                        Match(
                            competitionId = competitionId,
                            homeTeamId = homeTeam.id,
                            awayTeamId = awayTeam.id,
                            round = round,
                            matchNumber = matchNumber++
                        )
                    )
                    
                    // Update home/away balance
                    homeAwayBalance[homeTeam.id] = (homeAwayBalance[homeTeam.id] ?: 0) + 1
                    homeAwayBalance[awayTeam.id] = (homeAwayBalance[awayTeam.id] ?: 0) - 1
                }
            }
            
            fixtures.addAll(roundMatches)
            
            // Rotate teams (keep first team fixed, rotate others)
            if (round < rounds) {
                val lastTeam = shuffledTeams.removeAt(shuffledTeams.size - 1)
                shuffledTeams.add(1, lastTeam)
            }
        }
        
        // Generate second round-robin for double format (reverse home/away)
        if (format == MatchFormat.DOUBLE_ROUND) {
            val firstRoundFixtures = fixtures.toList()
            
            firstRoundFixtures.forEach { fixture ->
                fixtures.add(
                    Match(
                        competitionId = competitionId,
                        homeTeamId = fixture.awayTeamId, // Swap home and away
                        awayTeamId = fixture.homeTeamId,
                        round = fixture.round + rounds, // Second half of season
                        matchNumber = fixture.matchNumber
                    )
                )
            }
        }
        
        return fixtures
    }
    
    private fun generateGroupStageFixtures(competitionId: Long, teams: List<Team>, format: MatchFormat): List<Match> {
        val fixtures = mutableListOf<Match>()
        val numberOfTeams = teams.size
        
        if (numberOfTeams < 4) return fixtures
        
        // Teams already have group assignments from repository
        val groupedTeams = teams.groupBy { it.group ?: "A" }
        val numberOfGroups = groupedTeams.size
        val groupSize = groupedTeams.values.firstOrNull()?.size ?: 4
        
        // Generate fixtures for each group
        groupedTeams.forEach { (groupName, groupTeams) ->
            // Generate round-robin fixtures for each group
            val groupFixtures = generateRoundRobinForGroup(
                competitionId = competitionId,
                teams = groupTeams,
                group = groupName,
                format = format
            )
            fixtures.addAll(groupFixtures)
        }
        
        // Generate knockout stage fixtures
        val knockoutFixtures = generateKnockoutStageFixtures(
            competitionId = competitionId,
            numberOfGroups = numberOfGroups,
            groupSize = groupSize,
            format = format
        )
        fixtures.addAll(knockoutFixtures)
        
        return fixtures
    }
    
    private fun determineGroupStructure(numberOfTeams: Int): Pair<Int, Int> {
        return when {
            numberOfTeams <= 8 -> Pair(4, 2) // 2 groups of 4
            numberOfTeams <= 12 -> Pair(4, 3) // 3 groups of 4
            numberOfTeams <= 16 -> Pair(4, 4) // 4 groups of 4
            numberOfTeams <= 20 -> Pair(5, 4) // 4 groups of 5
            numberOfTeams <= 24 -> Pair(4, 6) // 6 groups of 4
            numberOfTeams <= 32 -> Pair(4, 8) // 8 groups of 4
            else -> Pair(4, numberOfTeams / 4) // Default to groups of 4
        }
    }
    
    private fun generateKnockoutStageFixtures(
        competitionId: Long,
        numberOfGroups: Int,
        groupSize: Int,
        format: MatchFormat
    ): List<Match> {
        val knockoutFixtures = mutableListOf<Match>()
        
        // Determine how many teams qualify from each group
        val qualifiersPerGroup = when {
            numberOfGroups <= 2 -> 2 // Top 2 from each group
            numberOfGroups <= 4 -> 2 // Top 2 from each group  
            numberOfGroups <= 8 -> 1 // Top 1 from each group
            else -> 1 // Top 1 from each group
        }
        
        val totalQualifiers = numberOfGroups * qualifiersPerGroup
        
        // Generate proper knockout structure
        val knockoutStructure = generateProperKnockoutStructure(totalQualifiers)
        var currentRound = 100 // Start knockout rounds at 100 to separate from group stage
        
        knockoutStructure.forEach { (roundName, roundSize) ->
            val matchesInRound = roundSize / 2
            val isFinalsMatch = roundName == "Final"
            
            for (matchNumber in 1..matchesInRound) {
                // For the final, always single game regardless of format
                val matchFormat = if (isFinalsMatch) MatchFormat.SINGLE_ROUND else format
                
                knockoutFixtures.add(
                    Match(
                        competitionId = competitionId,
                        homeTeamId = 0, // Will be determined after group stage
                        awayTeamId = 0, // Will be determined after group stage
                        round = currentRound,
                        matchNumber = matchNumber,
                        isKnockout = true
                    )
                )
                
                // Add second leg for home & away knockout format (except final)
                if (matchFormat == MatchFormat.DOUBLE_ROUND && !isFinalsMatch) {
                    knockoutFixtures.add(
                        Match(
                            competitionId = competitionId,
                            homeTeamId = 0, // Swapped home/away for second leg
                            awayTeamId = 0,
                            round = currentRound,
                            matchNumber = matchNumber + matchesInRound, // Second leg
                            isKnockout = true
                        )
                    )
                }
            }
            currentRound++
        }
        
        return knockoutFixtures
    }
    
    private fun generateProperKnockoutStructure(totalQualifiers: Int): List<Pair<String, Int>> {
        val structure = mutableListOf<Pair<String, Int>>()
        var currentSize = totalQualifiers
        
        // Determine starting round based on number of qualifiers
        when (totalQualifiers) {
            2 -> {
                structure.add("Final" to 2)
            }
            4 -> {
                structure.add("Semi-finals" to 4)
                structure.add("Final" to 2)
            }
            8 -> {
                structure.add("Quarter-finals" to 8)
                structure.add("Semi-finals" to 4)
                structure.add("Final" to 2)
            }
            16 -> {
                structure.add("Round of 16" to 16)
                structure.add("Quarter-finals" to 8)
                structure.add("Semi-finals" to 4)
                structure.add("Final" to 2)
            }
            32 -> {
                structure.add("Round of 32" to 32)
                structure.add("Round of 16" to 16)
                structure.add("Quarter-finals" to 8)
                structure.add("Semi-finals" to 4)
                structure.add("Final" to 2)
            }
            else -> {
                // For other numbers, generate generic rounds
                while (currentSize > 1) {
                    val roundName = when (currentSize) {
                        2 -> "Final"
                        4 -> "Semi-finals"
                        8 -> "Quarter-finals"
                        16 -> "Round of 16"
                        32 -> "Round of 32"
                        else -> "Round of $currentSize"
                    }
                    structure.add(roundName to currentSize)
                    currentSize /= 2
                }
            }
        }
        
        return structure
    }
    
    private fun generateRoundRobinForGroup(
        competitionId: Long,
        teams: List<Team>,
        group: String,
        format: MatchFormat
    ): List<Match> {
        val fixtures = mutableListOf<Match>()
        val numberOfTeams = teams.size
        
        if (numberOfTeams < 2) return fixtures
        
        // Shuffle teams first for complete randomization
        val shuffledTeams = teams.shuffled().toMutableList()
        
        // Handle odd number of teams by adding a "bye" (null team)
        if (numberOfTeams % 2 == 1) {
            shuffledTeams.add(Team(0, 0, "BYE", null, -1)) // Dummy team for bye
        }
        
        val totalTeams = shuffledTeams.size
        val rounds = totalTeams - 1
        val matchesPerRound = totalTeams / 2
        
        // Track home/away balance for each team
        val homeAwayBalance = mutableMapOf<Long, Int>() // +1 for home, -1 for away
        shuffledTeams.forEach { team ->
            if (team.name != "BYE") {
                homeAwayBalance[team.id] = 0
            }
        }
        
        // Generate round-robin using circle method with home/away balancing
        for (round in 1..rounds) {
            var matchNumber = 1
            val roundMatches = mutableListOf<Match>()
            
            for (i in 0 until matchesPerRound) {
                val team1Index = i
                val team2Index = totalTeams - 1 - i
                
                val team1 = shuffledTeams[team1Index]
                val team2 = shuffledTeams[team2Index]
                
                // Skip matches involving the bye team
                if (team1.name != "BYE" && team2.name != "BYE") {
                    // Determine home/away based on consecutive game constraints and balance
                    val team1Balance = homeAwayBalance[team1.id] ?: 0
                    val team2Balance = homeAwayBalance[team2.id] ?: 0
                    
                    // Check consecutive home/away games for both teams
                    val team1ConsecutiveHome = getConsecutiveHomeGames(fixtures, team1.id, round - 1)
                    val team1ConsecutiveAway = getConsecutiveAwayGames(fixtures, team1.id, round - 1)
                    val team2ConsecutiveHome = getConsecutiveHomeGames(fixtures, team2.id, round - 1)
                    val team2ConsecutiveAway = getConsecutiveAwayGames(fixtures, team2.id, round - 1)
                    
                    val (homeTeam, awayTeam) = when {
                        // Hard constraint: Prevent 3 consecutive home games
                        team1ConsecutiveHome >= 2 && team2ConsecutiveHome < 2 -> Pair(team2, team1)
                        team2ConsecutiveHome >= 2 && team1ConsecutiveHome < 2 -> Pair(team1, team2)
                        
                        // Hard constraint: Prevent 3 consecutive away games
                        team1ConsecutiveAway >= 2 && team2ConsecutiveAway < 2 -> Pair(team1, team2)
                        team2ConsecutiveAway >= 2 && team1ConsecutiveAway < 2 -> Pair(team2, team1)
                        
                        // Soft constraint: Balance overall home/away games
                        team1Balance < team2Balance - 1 -> Pair(team1, team2)
                        team2Balance < team1Balance - 1 -> Pair(team2, team1)
                        
                        // Prefer alternation when possible
                        team1ConsecutiveHome == 1 && team2ConsecutiveHome == 0 -> Pair(team2, team1)
                        team2ConsecutiveHome == 1 && team1ConsecutiveHome == 0 -> Pair(team1, team2)
                        team1ConsecutiveAway == 1 && team2ConsecutiveAway == 0 -> Pair(team1, team2)
                        team2ConsecutiveAway == 1 && team1ConsecutiveAway == 0 -> Pair(team2, team1)
                        
                        // Default: Random assignment
                        else -> if ((0..1).random() == 0) Pair(team1, team2) else Pair(team2, team1)
                    }
                    
                    roundMatches.add(
                        Match(
                            competitionId = competitionId,
                            homeTeamId = homeTeam.id,
                            awayTeamId = awayTeam.id,
                            round = round,
                            matchNumber = matchNumber++,
                            group = group
                        )
                    )
                    
                    // Update home/away balance
                    homeAwayBalance[homeTeam.id] = (homeAwayBalance[homeTeam.id] ?: 0) + 1
                    homeAwayBalance[awayTeam.id] = (homeAwayBalance[awayTeam.id] ?: 0) - 1
                }
            }
            
            fixtures.addAll(roundMatches)
            
            // Rotate teams (keep first team fixed, rotate others)
            if (round < rounds) {
                val lastTeam = shuffledTeams.removeAt(shuffledTeams.size - 1)
                shuffledTeams.add(1, lastTeam)
            }
        }
        
        // Generate second round-robin for double format (reverse home/away)
        if (format == MatchFormat.DOUBLE_ROUND) {
            val firstRoundFixtures = fixtures.toList()
            
            firstRoundFixtures.forEach { fixture ->
                fixtures.add(
                    Match(
                        competitionId = competitionId,
                        homeTeamId = fixture.awayTeamId, // Swap home and away
                        awayTeamId = fixture.homeTeamId,
                        round = fixture.round + rounds, // Second half of group stage
                        matchNumber = fixture.matchNumber,
                        group = group
                    )
                )
            }
        }
        
        return fixtures
    }
    
    // Helper functions to count consecutive home/away games
    private fun getConsecutiveHomeGames(fixtures: List<Match>, teamId: Long, fromRound: Int): Int {
        var consecutive = 0
        var currentRound = fromRound
        
        while (currentRound > 0) {
            val roundMatch = fixtures.find { it.round == currentRound && it.homeTeamId == teamId }
            if (roundMatch != null) {
                consecutive++
                currentRound--
            } else {
                break
            }
        }
        
        return consecutive
    }
    
    private fun getConsecutiveAwayGames(fixtures: List<Match>, teamId: Long, fromRound: Int): Int {
        var consecutive = 0
        var currentRound = fromRound
        
        while (currentRound > 0) {
            val roundMatch = fixtures.find { it.round == currentRound && it.awayTeamId == teamId }
            if (roundMatch != null) {
                consecutive++
                currentRound--
            } else {
                break
            }
        }
        
        return consecutive
    }
}
