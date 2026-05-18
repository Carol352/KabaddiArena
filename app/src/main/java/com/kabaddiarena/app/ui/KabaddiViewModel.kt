package com.kabaddiarena.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kabaddiarena.app.data.ActionEntity
import com.kabaddiarena.app.data.ActionType
import com.kabaddiarena.app.data.KabaddiRepository
import com.kabaddiarena.app.data.MatchEntity
import com.kabaddiarena.app.model.PerformanceStats
import com.kabaddiarena.app.model.toPerformanceStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class KabaddiUiState(
    val matches: List<MatchEntity> = emptyList(),
    val activeMatch: MatchEntity? = null,
    val actions: List<ActionEntity> = emptyList(),
    val selectedX: Float = 0.72f,
    val selectedY: Float = 0.50f,
    val stats: PerformanceStats = PerformanceStats()
)

class KabaddiViewModel(private val repository: KabaddiRepository) : ViewModel() {
    private val activeMatchId = MutableStateFlow<Long?>(null)
    private val selectedZone = MutableStateFlow(0.72f to 0.50f)

    val uiState: StateFlow<KabaddiUiState> = combine(
        repository.observeMatches(),
        activeMatchId.flatMapLatest { id -> id?.let(repository::observeMatch) ?: flowOf(null) },
        activeMatchId.flatMapLatest { id -> id?.let(repository::observeActions) ?: flowOf(emptyList()) },
        selectedZone
    ) { matches, activeMatch, actions, zone ->
        KabaddiUiState(
            matches = matches,
            activeMatch = activeMatch,
            actions = actions,
            selectedX = zone.first,
            selectedY = zone.second,
            stats = actions.toPerformanceStats()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KabaddiUiState())

    fun startMatch(opponent: String, date: String = today()) {
        viewModelScope.launch {
            activeMatchId.value = repository.createMatch(opponent, date)
        }
    }

    fun openMatch(matchId: Long) {
        activeMatchId.value = matchId
    }

    fun selectZone(x: Float, y: Float) {
        selectedZone.value = x.coerceIn(0f, 1f) to y.coerceIn(0f, 1f)
    }

    fun log(type: ActionType) {
        val matchId = activeMatchId.value ?: return
        val (x, y) = selectedZone.value
        viewModelScope.launch {
            repository.logAction(matchId, type, x, y)
        }
    }

    fun undo() {
        val matchId = activeMatchId.value ?: return
        viewModelScope.launch {
            repository.undoLatest(matchId)
        }
    }

    fun updateVideo(link: String) {
        val match = uiState.value.activeMatch ?: return
        viewModelScope.launch {
            repository.updateVideo(match, link)
        }
    }

    private fun today(): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
}

class KabaddiViewModelFactory(private val repository: KabaddiRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return KabaddiViewModel(repository) as T
    }
}
