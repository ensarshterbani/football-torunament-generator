package com.example.footballmatchresultsgenerator.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.footballmatchresultsgenerator.data.model.*
import com.example.footballmatchresultsgenerator.data.repository.CompetitionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompetitionViewModel @Inject constructor(
    private val repository: CompetitionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val competitionId: Long = savedStateHandle.get<Long>("competitionId") ?: 0L
    
    private val _competition = MutableStateFlow<Competition?>(null)
    val competition: StateFlow<Competition?> = _competition.asStateFlow()
    
    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()
    
    private val _matches = MutableStateFlow<List<MatchWithTeams>>(emptyList())
    val matches: StateFlow<List<MatchWithTeams>> = _matches.asStateFlow()
    
    private val _standings = MutableStateFlow<List<Standings>>(emptyList())
    val standings: StateFlow<List<Standings>> = _standings.asStateFlow()
    
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _selectedRound = MutableStateFlow(1)
    val selectedRound: StateFlow<Int> = _selectedRound.asStateFlow()
    
    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()
    
    init {
        if (competitionId > 0) {
            loadCompetitionData()
        } else {
            // If no valid competition ID, stop loading
            _isLoading.value = false
        }
    }
    
    private fun loadCompetitionData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load competition details first
                val competition = repository.getCompetitionById(competitionId)
                _competition.value = competition
                
                if (competition != null) {
                    // Load teams and matches in parallel
                    val teamsFlow = repository.getTeamsByCompetition(competitionId)
                    val matchesFlow = repository.getMatchesWithTeamsByCompetition(competitionId)
                    
                    combine(teamsFlow, matchesFlow) { teams, matches ->
                        _teams.value = teams
                        _matches.value = matches
                        updateStandings()
                        _isLoading.value = false
                    }.collect()
                } else {
                    // Competition not found, stop loading
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                // Handle any errors
                _isLoading.value = false
            }
        }
    }
    
    private fun updateStandings() {
        viewModelScope.launch {
            val newStandings = repository.getStandings(competitionId)
            _standings.value = newStandings
        }
    }
    
    fun updateMatchResult(matchId: Long, homeScore: Int, awayScore: Int) {
        viewModelScope.launch {
            repository.updateMatchResult(matchId, homeScore, awayScore)
            updateStandings()
        }
    }
    
    fun selectRound(round: Int) {
        _selectedRound.value = round
    }
    
    fun toggleEditMode() {
        _isEditMode.value = !_isEditMode.value
    }
    
    fun getMatchesForRound(round: Int): List<MatchWithTeams> {
        return _matches.value.filter { it.match.round == round }
    }
    
    fun getRounds(): List<Int> {
        return _matches.value.map { it.match.round }.distinct().sorted()
    }
    
    fun getGroups(): List<String> {
        return _matches.value.mapNotNull { it.match.group }.distinct().sorted()
    }
    
    fun getMatchesForGroup(group: String): List<MatchWithTeams> {
        return _matches.value.filter { it.match.group == group }
    }
    
    fun getStandingsForGroup(group: String): List<Standings> {
        return _standings.value.filter { it.team.group == group }
    }
    
    fun clearMatchResult(matchId: Long) {
        viewModelScope.launch {
            repository.clearMatchResult(matchId)
        }
    }
    
    fun randomizeRound(round: Int) {
        viewModelScope.launch {
            repository.randomizeRound(competitionId, round)
        }
    }
    
    suspend fun isGroupStageComplete(): Boolean {
        return repository.isGroupStageComplete(competitionId)
    }
    
    suspend fun getQualifiedTeams(): List<Team> {
        return repository.getQualifiedTeamsFromGroups(competitionId)
    }
}
