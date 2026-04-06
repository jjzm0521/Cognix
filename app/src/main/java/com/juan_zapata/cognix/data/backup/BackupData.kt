package com.juan_zapata.cognix.data.backup

import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val version: Int = 1,
    val deck: DeckData,
    val cards: List<CardData>
)

@Serializable
data class DeckData(
    val name: String,
    val description: String
)

@Serializable
data class CardData(
    val templateId: String,
    val content: Map<String, String>,
    val tags: List<String>
)

// Extension functions for mapping
fun Deck.toBackup() = DeckData(name, description)
fun Card.toBackup() = CardData(templateId, content, tags)
