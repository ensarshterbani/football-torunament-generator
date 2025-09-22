package com.example.footballmatchresultsgenerator.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.footballmatchresultsgenerator.data.model.Competition
import com.example.footballmatchresultsgenerator.data.repository.CompetitionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: CompetitionRepository
) : ViewModel() {
    
    private val _competitions = MutableStateFlow<List<Competition>>(emptyList())
    val competitions: StateFlow<List<Competition>> = _competitions.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        loadCompetitions()
    }
    
    private fun loadCompetitions() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllCompetitions().collect { competitions ->
                _competitions.value = competitions
                _isLoading.value = false
            }
        }
    }
    
    fun deleteCompetition(competition: Competition) {
        viewModelScope.launch {
            repository.deleteCompetition(competition)
        }
    }
}
