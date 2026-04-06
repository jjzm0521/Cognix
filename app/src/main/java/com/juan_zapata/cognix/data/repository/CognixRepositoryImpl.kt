package com.juan_zapata.cognix.data.repository

import com.juan_zapata.cognix.data.local.dao.CardDao
import com.juan_zapata.cognix.data.local.dao.DeckDao
import com.juan_zapata.cognix.data.mapper.toDomain
import com.juan_zapata.cognix.data.mapper.toEntity
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CognixRepositoryImpl(
    private val deckDao: DeckDao,
    private val cardDao: CardDao
) : CognixRepository {

    override fun getAllDecks(): Flow<List<Deck>> {
        return deckDao.getAllDecks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getDeckById(id: String): Deck? {
        return deckDao.getDeckById(id)?.toDomain()
    }

    override suspend fun insertDeck(deck: Deck) {
        deckDao.insertDeck(deck.toEntity())
    }

    override fun getCardsByDeckId(deckId: String): Flow<List<Card>> {
        return cardDao.getCardsByDeckId(deckId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAllCardsPlain(deckId: String): List<Card> {
        return cardDao.getAllCardsPlain(deckId).map { it.toDomain() }
    }

    override suspend fun getCardsForSession(deckId: String): List<Card> {
        val now = System.currentTimeMillis()
        val allCards = cardDao.getCardsForSession(deckId).map { it.toDomain() }
        
        // Filter in memory to be absolutely sure of logic
        return allCards.filter { card ->
            val state = card.reviewState.state
            val due = card.reviewState.due
            
            // Include if:
            // 1. New card (State.NEW (0))
            // 2. Due time has passed
            state == com.juan_zapata.cognix.data.model.ReviewState.State.NEW || 
            due <= now
        }
    }

    override suspend fun insertCard(card: Card) {
        cardDao.insertCard(card.toEntity())
        cardDao.insertReviewState(card.reviewState.toEntity(card.id))
    }

    override fun getCardCount(deckId: String): Flow<Int> {
        return cardDao.getCardCount(deckId)
    }

    override fun getTotalCardCount(): Flow<Int> {
        return cardDao.getTotalCardCount()
    }

    override fun getLearnedCardCount(): Flow<Int> {
        return cardDao.getLearnedCardCount()
    }

    override fun getGlobalDueCount(): Flow<Int> {
        return cardDao.getGlobalDueCount(System.currentTimeMillis())
    }
}
