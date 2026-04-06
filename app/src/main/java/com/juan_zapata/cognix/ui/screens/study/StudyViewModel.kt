package com.juan_zapata.cognix.ui.screens.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.core.FSRSEngine
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.repository.CognixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudyViewModel(
    private val repository: CognixRepository = CognixApplication.container.repository
) : ViewModel() {

    private val _cards = MutableStateFlow<List<Card>>(emptyList())
    val cards: StateFlow<List<Card>> = _cards.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _isFront = MutableStateFlow(true)
    val isFront: StateFlow<Boolean> = _isFront.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadSession(deckId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val sessionCards = repository.getCardsForSession(deckId)
            _cards.value = sessionCards
            _currentIndex.value = 0
            _isFront.value = true
            _isLoading.value = false
        }
    }

    fun flipCard() {
        _isFront.value = false
    }

    fun rateCard(ratingValue: Int) {
        val currentCards = _cards.value
        val index = _currentIndex.value
        if (index < currentCards.size) {
            val card = currentCards[index]
            val rating = FSRSEngine.Rating.values().find { it.value == ratingValue } ?: FSRSEngine.Rating.GOOD
            
            // Calculate new state
            val newReviewState = FSRSEngine.calculateNextState(card.reviewState, rating)
            val updatedCard = card.copy(reviewState = newReviewState)

            // Persist
            viewModelScope.launch {
                repository.insertCard(updatedCard)
            }

            // Move to next
            _isFront.value = true
            _currentIndex.value = index + 1
        }
    }
}
