package com.juan_zapata.cognix.data.repository

import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import kotlinx.coroutines.flow.Flow

interface CognixRepository {
    fun getAllDecks(): Flow<List<Deck>>
    suspend fun getDeckById(id: String): Deck?
    suspend fun insertDeck(deck: Deck)

    fun getCardsByDeckId(deckId: String): Flow<List<Card>>
    suspend fun getAllCardsPlain(deckId: String): List<Card>
    suspend fun getCardsForSession(deckId: String): List<Card>
    suspend fun insertCard(card: Card)
    
    fun getCardCount(deckId: String): Flow<Int>
    
    // Global Stats
    fun getTotalCardCount(): Flow<Int>
    fun getLearnedCardCount(): Flow<Int>
    fun getGlobalDueCount(): Flow<Int>
}
