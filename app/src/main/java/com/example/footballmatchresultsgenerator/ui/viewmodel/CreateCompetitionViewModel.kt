package com.example.footballmatchresultsgenerator.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.footballmatchresultsgenerator.data.model.CompetitionType
import com.example.footballmatchresultsgenerator.data.model.MatchFormat
import com.example.footballmatchresultsgenerator.data.repository.CompetitionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateCompetitionViewModel @Inject constructor(
    private val repository: CompetitionRepository
) : ViewModel() {
    
    private val _competitionName = MutableStateFlow("")
    val competitionName: StateFlow<String> = _competitionName.asStateFlow()
    
    private val _selectedType = MutableStateFlow(CompetitionType.LEAGUE)
    val selectedType: StateFlow<CompetitionType> = _selectedType.asStateFlow()
    
    private val _groupStageFormat = MutableStateFlow(MatchFormat.SINGLE_ROUND)
    val groupStageFormat: StateFlow<MatchFormat> = _groupStageFormat.asStateFlow()
    
    private val _knockoutFormat = MutableStateFlow(MatchFormat.SINGLE_ROUND)
    val knockoutFormat: StateFlow<MatchFormat> = _knockoutFormat.asStateFlow()
    
    private val _numberOfTeams = MutableStateFlow(4)
    val numberOfTeams: StateFlow<Int> = _numberOfTeams.asStateFlow()
    
    private val _teamNames = MutableStateFlow<List<String>>(emptyList())
    val teamNames: StateFlow<List<String>> = _teamNames.asStateFlow()
    
    private val _isCreating = MutableStateFlow(false)
    val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()
    
    private val _creationSuccess = MutableStateFlow<Long?>(null)
    val creationSuccess: StateFlow<Long?> = _creationSuccess.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    init {
        updateTeamNames()
    }
    
    fun updateCompetitionName(name: String) {
        _competitionName.value = name
    }
    
    fun updateCompetitionType(type: CompetitionType) {
        _selectedType.value = type
    }
    
    fun updateGroupStageFormat(format: MatchFormat) {
        _groupStageFormat.value = format
    }
    
    fun updateKnockoutFormat(format: MatchFormat) {
        _knockoutFormat.value = format
    }
    
    fun updateNumberOfTeams(count: Int) {
        if (count >= 2 && count <= 32) {
            _numberOfTeams.value = count
            updateTeamNames()
        }
    }
    
    fun updateTeamName(index: Int, name: String) {
        val currentNames = _teamNames.value.toMutableList()
        if (index < currentNames.size) {
            currentNames[index] = name
            _teamNames.value = currentNames
        }
    }
    
    private fun updateTeamNames() {
        val names = (1.._numberOfTeams.value).map { "Team $it" }
        _teamNames.value = names
    }
    
    fun createCompetition() {
        if (_competitionName.value.isBlank()) {
            _error.value = "Competition name cannot be empty!"
            return
        }
        
        val blankTeamIndices = _teamNames.value.mapIndexedNotNull { index, name -> 
            if (name.isBlank()) index + 1 else null 
        }
        if (blankTeamIndices.isNotEmpty()) {
            val teamList = if (blankTeamIndices.size == 1) {
                "Team ${blankTeamIndices.first()}"
            } else {
                "Teams ${blankTeamIndices.joinToString(", ")}"
            }
            _error.value = "$teamList cannot be empty!"
            return
        }
        
        viewModelScope.launch {
            _isCreating.value = true
            _error.value = null
            try {
                val competitionId = repository.createCompetition(
                    name = _competitionName.value,
                    type = _selectedType.value,
                    teamNames = _teamNames.value,
                    groupStageFormat = _groupStageFormat.value,
                    knockoutFormat = _knockoutFormat.value
                )
                _creationSuccess.value = competitionId
            } catch (e: Exception) {
                _error.value = "Failed to create competition: ${e.message}"
            } finally {
                _isCreating.value = false
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun resetCreationSuccess() {
        _creationSuccess.value = null
    }
}
