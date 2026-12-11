package ua.kpi.biogasmonitorapp_pw2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.biogasmonitorapp_pw2.data.BiogasDatabase
import ua.kpi.biogasmonitorapp_pw2.data.BiogasRepository
import ua.kpi.biogasmonitorapp_pw2.data.ReactorEntity
import ua.kpi.biogasmonitorapp_pw2.model.BiogasReactor

data class BiogasUiState(
    val reactors: List<BiogasReactor> = emptyList(),
    val dbRecords: List<ReactorEntity> = emptyList(),
    val selectedFilter: String = "Усі",
    val selectedLevel: String = "Просунутий",
    val searchQuery: String = ""
) {
    val filteredReactors: List<BiogasReactor>
        get() = when (selectedFilter) {
            "Мезофільний" -> reactors.filter { it.temperature in 20.0..42.0 }
            "Термофільний" -> reactors.filter { it.temperature > 42.0 }
            "Психрофільний" -> reactors.filter { it.temperature < 20.0 }
            else -> reactors
        }

    val filteredDbRecords: List<ReactorEntity>
        get() = if (searchQuery.isBlank()) {
            dbRecords
        } else {
            dbRecords.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.id.contains(searchQuery, ignoreCase = true) ||
                        it.operatorEmail.contains(searchQuery, ignoreCase = true)
            }
        }

    val totalDailyBiogas: Double
        get() = reactors.sumOf { it.dailyBiogasYield }

    val totalPureMethane: Double
        get() = reactors.sumOf { it.pureMethaneYield }
}

class BiogasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BiogasRepository

    private val _uiState = MutableStateFlow(BiogasUiState())
    val uiState: StateFlow<BiogasUiState> = _uiState.asStateFlow()

    init {
        val dao = BiogasDatabase.getInstance(application).reactorDao()
        repository = BiogasRepository(dao)

        viewModelScope.launch {
            repository.ensureInitialData()
            repository.allRecordsFlow.collect { entities ->
                _uiState.update { state ->
                    state.copy(
                        dbRecords = entities,
                        reactors = entities.map { it.toDomainModel() }
                    )
                }
            }
        }
    }

    fun addReactor(reactor: BiogasReactor) {
        viewModelScope.launch {
            repository.saveReactor(reactor)
        }
    }

    fun removeReactor(reactorId: String) {
        viewModelScope.launch {
            repository.deleteReactor(reactorId)
        }
    }

    fun resetDatabase() {
        viewModelScope.launch {
            repository.resetToDefaults()
        }
    }

    fun setFilter(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun setComplexityLevel(level: String) {
        _uiState.update { it.copy(selectedLevel = level) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun getReactorById(id: String): BiogasReactor? {
        return _uiState.value.reactors.find { it.id == id }
    }
}