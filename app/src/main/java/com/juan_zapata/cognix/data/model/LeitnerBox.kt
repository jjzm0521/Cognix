package com.juan_zapata.cognix.data.model

/**
 * Represents a single box in the Leitner 5-box system.
 * Cards are promoted on correct answers and demoted on incorrect ones.
 */
data class LeitnerBox(
    val level: Int,           // 1..5
    val label: String,        // "Daily", "Every 2 Days", etc.
    val intervalDays: Int,    // Review interval for this box
    val cardCount: Int = 0
) {
    companion object {
        val ALL_BOXES = listOf(
            LeitnerBox(1, "Daily", 1),
            LeitnerBox(2, "Every 2 Days", 2),
            LeitnerBox(3, "Weekly", 7),
            LeitnerBox(4, "Bi-Weekly", 14),
            LeitnerBox(5, "Mastered", 30)
        )
    }
}

/**
 * Tracks which Leitner box a card belongs to.
 */
data class LeitnerCardState(
    val cardId: String,
    val boxLevel: Int = 1,  // Start in Box 1
    val lastReviewedAt: Long = 0L
)
