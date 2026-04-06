package com.juan_zapata.cognix.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan_zapata.cognix.data.repository.CognixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val totalCards: Int = 0,
    val learnedCards: Int = 0,
    val dueCards: Int = 0,
    val retention: Int = 85, // Default/Placeholder for now as logic is complex
    val streak: Int = 0 // Placeholder
)

class StatsViewModel(
    repository: CognixRepository
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        repository.getTotalCardCount(),
        repository.getLearnedCardCount(),
        repository.getGlobalDueCount()
    ) { total, learned, due ->
        StatsUiState(
            totalCards = total,
            learnedCards = learned,
            dueCards = due,
            retention = if (total > 0 && learned > 0) 85 else 0, // Mock logic for now
            streak = if (learned > 0) 7 else 0 // Mock logic for now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState()
    )
}
