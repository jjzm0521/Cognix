package com.juan_zapata.cognix.data.backup

import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class JsonBackupService {

    private val json = Json { 
        prettyPrint = true 
        ignoreUnknownKeys = true
    }

    suspend fun serializeDeck(deck: Deck, cards: List<Card>): String = withContext(Dispatchers.Default) {
        val backup = BackupData(
            deck = deck.toBackup(),
            cards = cards.map { it.toBackup() }
        )
        json.encodeToString(backup)
    }

    suspend fun deserializeBackup(jsonString: String): Pair<Deck, List<Card>> = withContext(Dispatchers.Default) {
        val backup = json.decodeFromString<BackupData>(jsonString)
        
        // Regenerate IDs on import to avoid conflicts
        val newDeckId = UUID.randomUUID().toString()
        val newDeck = Deck(
            id = newDeckId,
            name = backup.deck.name,
            description = backup.deck.description
        )

        val newCards = backup.cards.map { cardData ->
            Card(
                id = UUID.randomUUID().toString(),
                deckId = newDeckId,
                templateId = cardData.templateId,
                content = cardData.content,
                tags = cardData.tags
            )
        }

        newDeck to newCards
    }
}
