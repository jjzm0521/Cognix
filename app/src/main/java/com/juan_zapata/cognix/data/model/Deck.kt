package com.juan_zapata.cognix.data.model

import java.util.UUID

data class Deck(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val cardCount: Int = 0 // Helper for UI
)
