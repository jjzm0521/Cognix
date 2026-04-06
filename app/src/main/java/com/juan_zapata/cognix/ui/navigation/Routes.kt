package com.juan_zapata.cognix.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Decks : Screen("decks")
    object CreateDeck : Screen("create_deck")
    object DeckDetail : Screen("deck/{deckId}") {
        fun createRoute(deckId: String) = "deck/$deckId"
    }
    object CreateCard : Screen("create_card/{deckId}") {
        fun createRoute(deckId: String) = "create_card/$deckId"
    }
    object StudySession : Screen("study/{deckId}") {
        fun createRoute(deckId: String) = "study/$deckId"
    }
    object SessionComplete : Screen("session_complete/{cards}/{retention}/{streak}") {
        fun createRoute(cards: Int, retention: Int, streak: Int) = "session_complete/$cards/$retention/$streak"
    }
    object AiGenerator : Screen("ai_generator")

    // ── Advanced Learning Modes ──
    object StudyModeSelector : Screen("study_modes/{deckId}") {
        fun createRoute(deckId: String) = "study_modes/$deckId"
    }
    object SpeedQuiz : Screen("speed_quiz/{deckId}") {
        fun createRoute(deckId: String) = "speed_quiz/$deckId"
    }
    object FeynmanMode : Screen("feynman/{deckId}") {
        fun createRoute(deckId: String) = "feynman/$deckId"
    }
    object LeitnerDashboard : Screen("leitner/{deckId}") {
        fun createRoute(deckId: String) = "leitner/$deckId"
    }
    object BrainDump : Screen("brain_dump/{deckId}") {
        fun createRoute(deckId: String) = "brain_dump/$deckId"
    }
    object BrainDumpResults : Screen("brain_dump_results/{deckId}/{recalled}/{total}") {
        fun createRoute(deckId: String, recalled: Int, total: Int) = "brain_dump_results/$deckId/$recalled/$total"
    }
}

