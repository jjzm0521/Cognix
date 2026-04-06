package com.juan_zapata.cognix.data.model

import java.util.UUID

data class Card(
    val id: String = UUID.randomUUID().toString(),
    val deckId: String,
    val templateId: String,
    val content: Map<String, String>, // Dynamic content (Front/Back or Text/Cloze)
    val tags: List<String> = emptyList(),
    val reviewState: ReviewState = ReviewState()
)
