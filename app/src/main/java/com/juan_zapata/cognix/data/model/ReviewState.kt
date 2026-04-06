package com.juan_zapata.cognix.data.model

data class ReviewState(
    val difficulty: Double = 0.0,
    val stability: Double = 0.0,
    val due: Long = System.currentTimeMillis(), // Default to now (New/Due)
    val lastReview: Long = 0L,
    val state: State = State.NEW
) {
    enum class State {
        NEW, LEARNING, REVIEW, RELEARNING
    }
}
