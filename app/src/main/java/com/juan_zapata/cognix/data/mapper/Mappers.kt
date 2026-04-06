package com.juan_zapata.cognix.data.mapper

import com.juan_zapata.cognix.data.local.entity.CardEntity
import com.juan_zapata.cognix.data.local.entity.DeckEntity
import com.juan_zapata.cognix.data.local.entity.ReviewStateEntity
import com.juan_zapata.cognix.data.local.relation.CardWithReviewState
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import com.juan_zapata.cognix.data.model.ReviewState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun DeckEntity.toDomain(): Deck = Deck(
    id = id,
    name = name,
    description = description
)

fun Deck.toEntity(): DeckEntity = DeckEntity(
    id = id,
    name = name,
    description = description
)

fun CardWithReviewState.toDomain(): Card {
    val reviewState = this.reviewState?.let {
        ReviewState(
            difficulty = it.difficulty,
            stability = it.stability,
            due = it.due,
            lastReview = it.lastReview,
            state = ReviewState.State.entries.getOrElse(it.state) { ReviewState.State.NEW }
        )
    } ?: ReviewState()

    val contentMap = try {
        Json.decodeFromString<Map<String, String>>(this.card.contentJson)
    } catch (e: Exception) {
        emptyMap()
    }

    return Card(
        id = this.card.id,
        deckId = this.card.deckId,
        templateId = this.card.templateId,
        content = contentMap,
        tags = this.card.tags.split(",").filter { it.isNotBlank() },
        reviewState = reviewState
    )
}

fun Card.toEntity(): CardEntity {
    return CardEntity(
        id = id,
        deckId = deckId,
        templateId = templateId,
        contentJson = Json.encodeToString(content),
        tags = tags.joinToString(",")
    )
}

fun ReviewState.toEntity(cardId: String): ReviewStateEntity {
    return ReviewStateEntity(
        cardId = cardId,
        difficulty = difficulty,
        stability = stability,
        due = due,
        lastReview = lastReview,
        state = state.ordinal
    )
}
