package com.juan_zapata.cognix.core

import com.juan_zapata.cognix.data.model.ReviewState
import java.util.concurrent.TimeUnit

object FSRSEngine {

    enum class Rating(val value: Int) {
        AGAIN(1),
        HARD(2),
        GOOD(3),
        EASY(4)
    }

    fun calculateNextState(current: ReviewState, rating: Rating): ReviewState {
        val now = System.currentTimeMillis()
        val dueOffset = when (rating) {
            Rating.AGAIN -> 0L // Due immediately
            Rating.HARD -> TimeUnit.DAYS.toMillis(1)
            Rating.GOOD -> TimeUnit.DAYS.toMillis(3)
            Rating.EASY -> TimeUnit.DAYS.toMillis(7)
        }

        val newDue = now + dueOffset
        
        // Simple difficulty adjustment stub
        val newDifficulty = when (rating) {
            Rating.AGAIN -> (current.difficulty + 1.0).coerceAtMost(10.0)
            Rating.HARD -> (current.difficulty + 0.5).coerceAtMost(10.0)
            Rating.GOOD -> current.difficulty
            Rating.EASY -> (current.difficulty - 1.0).coerceAtLeast(1.0)
        }

        return current.copy(
            lastReview = now,
            due = newDue,
            difficulty = newDifficulty,
            state = if (rating == Rating.AGAIN) ReviewState.State.LEARNING else ReviewState.State.REVIEW
        )
    }
}
