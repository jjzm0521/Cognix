package com.juan_zapata.cognix.ui.screens.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.backup.JsonBackupService
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import com.juan_zapata.cognix.data.repository.CognixRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeckViewModel(
    private val repository: CognixRepository,
    private val backupService: JsonBackupService = CognixApplication.container.backupService
) : ViewModel() {

    val decks: StateFlow<List<Deck>> = repository.getAllDecks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // For Detail Screen
    fun getCards(deckId: String): StateFlow<List<Card>> {
        return repository.getCardsByDeckId(deckId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    suspend fun getDeck(deckId: String): Deck? {
        return repository.getDeckById(deckId)
    }

    fun createDeck(name: String, description: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.insertDeck(Deck(name = name, description = description))
            onComplete()
        }
    }

    fun importDeck(jsonContent: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            try {
                val (deck, cards) = backupService.deserializeBackup(jsonContent)
                // Insert Deck
                repository.insertDeck(deck)
                // Insert Cards
                cards.forEach { repository.insertCard(it) }
                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }
    
    fun exportDeck(deckId: String, onReady: (String, String) -> Unit) { // Returns (Json, FileName)
        viewModelScope.launch {
            val deck = repository.getDeckById(deckId) ?: return@launch
            val cards = repository.getAllCardsPlain(deckId)
            
            val json = backupService.serializeDeck(deck, cards)
            val fileName = "${deck.name.replace(" ", "_")}_backup.json"
            onReady(json, fileName)
        }
    }
}
