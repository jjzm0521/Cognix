package com.juan_zapata.cognix.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.juan_zapata.cognix.data.local.entity.CardEntity
import com.juan_zapata.cognix.data.local.entity.ReviewStateEntity
import com.juan_zapata.cognix.data.local.relation.CardWithReviewState
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Transaction
    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    fun getCardsByDeckId(deckId: String): Flow<List<CardWithReviewState>>

    @Transaction
    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    suspend fun getCardsForSession(deckId: String): List<CardWithReviewState>

    @Transaction
    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    suspend fun getAllCardsPlain(deckId: String): List<CardWithReviewState>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviewState(reviewState: ReviewStateEntity)

    @Query("SELECT COUNT(*) FROM cards WHERE deckId = :deckId")
    fun getCardCount(deckId: String): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM cards c LEFT JOIN review_states r ON c.id = r.cardId WHERE c.deckId = :deckId AND (r.due IS NULL OR r.due <= :nowMs)")
    fun getDueCardCount(deckId: String, nowMs: Long): Flow<Int>

    // Global Stats
    @Query("SELECT COUNT(*) FROM cards")
    fun getTotalCardCount(): Flow<Int>

    // Learned = cards with state != 0 (NEW)
    @Query("SELECT COUNT(*) FROM review_states WHERE state != 0")
    fun getLearnedCardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM review_states WHERE due <= :nowMs")
    fun getGlobalDueCount(nowMs: Long): Flow<Int>
}
