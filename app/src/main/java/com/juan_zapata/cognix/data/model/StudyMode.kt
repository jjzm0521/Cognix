package com.juan_zapata.cognix.data.model

/**
 * Represents the different study modes available in Cognix.
 * Each mode implements a different pedagogical technique backed by research.
 */
enum class StudyMode(
    val title: String,
    val description: String,
    val icon: String, // Material icon name reference
    val difficulty: Difficulty
) {
    FSRS_REVIEW(
        title = "FSRS Review",
        description = "Algorithm-optimized review schedule",
        icon = "brain",
        difficulty = Difficulty.BEGINNER
    ),
    SPEED_QUIZ(
        title = "Speed Quiz",
        description = "Test yourself under time pressure",
        icon = "timer",
        difficulty = Difficulty.INTERMEDIATE
    ),
    FEYNMAN(
        title = "Feynman Mode",
        description = "Explain concepts in your own words",
        icon = "lightbulb",
        difficulty = Difficulty.ADVANCED
    ),
    INTERLEAVE(
        title = "Interleave Mix",
        description = "Mix cards from multiple decks",
        icon = "shuffle",
        difficulty = Difficulty.INTERMEDIATE
    ),
    LEITNER(
        title = "Leitner Box",
        description = "Classic 5-box progression system",
        icon = "inbox",
        difficulty = Difficulty.BEGINNER
    ),
    BRAIN_DUMP(
        title = "Brain Dump",
        description = "Write everything you remember",
        icon = "edit",
        difficulty = Difficulty.ADVANCED
    );

    enum class Difficulty(val label: String) {
        BEGINNER("Beginner"),
        INTERMEDIATE("Intermediate"),
        ADVANCED("Advanced")
    }
}
