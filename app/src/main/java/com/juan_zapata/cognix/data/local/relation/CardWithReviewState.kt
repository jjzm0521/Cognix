package com.juan_zapata.cognix.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.juan_zapata.cognix.data.local.entity.CardEntity
import com.juan_zapata.cognix.data.local.entity.ReviewStateEntity

data class CardWithReviewState(
    @Embedded val card: CardEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "cardId"
    )
    val reviewState: ReviewStateEntity?
)
