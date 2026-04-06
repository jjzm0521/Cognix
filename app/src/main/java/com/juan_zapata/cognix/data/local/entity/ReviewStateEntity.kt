package com.juan_zapata.cognix.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_states",
    foreignKeys = [
        ForeignKey(
            entity = CardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("cardId")]
)
data class ReviewStateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cardId: String,
    val difficulty: Double,
    val stability: Double,
    val due: Long,
    val lastReview: Long,
    val state: Int // Mapped to Enum ordinal
)
