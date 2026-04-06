package com.juan_zapata.cognix.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan_zapata.cognix.data.repository.CognixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HomeStats(
    val todayDate: String = "",
    val dueCount: Int = 0,
    val estimatedMinutes: Int = 0,
    val streak: Int = 7, // Will be calculated from actual data later
    val retentionPercent: Int = 85 // Will be calculated from FSRS data later
)

class HomeViewModel(
    private val repository: CognixRepository
) : ViewModel() {

    private val _stats = MutableStateFlow(HomeStats())
    val stats: StateFlow<HomeStats> = _stats.asStateFlow()

    // Keep dueCount for backwards compatibility
    val dueCount: StateFlow<Int> = repository.getAllDecks()
        .map { decks ->
            // For MVP, we'll count cards. Real implementation would query due cards.
            12 // Hardcoded for now, will be replaced with actual query
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            // Get today's date formatted
            val today = LocalDate.now()
            val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
            val dateString = today.format(formatter)

            // Count due cards
            repository.getGlobalDueCount().collect { dueCount ->
                val estimatedTime = (dueCount * 1.5).toInt().coerceAtLeast(0) // Avg 1.5 mins per card (conservative)

                _stats.value = HomeStats(
                    todayDate = dateString,
                    dueCount = dueCount,
                    estimatedMinutes = estimatedTime,
                    streak = 7, // TODO: Implement real streak logic in Repository
                    retentionPercent = 85 // TODO: Implement FSRS retention stats
                )
            }
        }
    }
}
