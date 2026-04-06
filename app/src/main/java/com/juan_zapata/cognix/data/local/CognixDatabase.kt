package com.juan_zapata.cognix.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.juan_zapata.cognix.data.local.dao.CardDao
import com.juan_zapata.cognix.data.local.dao.DeckDao
import com.juan_zapata.cognix.data.local.entity.CardEntity
import com.juan_zapata.cognix.data.local.entity.DeckEntity
import com.juan_zapata.cognix.data.local.entity.ReviewStateEntity

@Database(
    entities = [DeckEntity::class, CardEntity::class, ReviewStateEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CognixDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao
    abstract fun cardDao(): CardDao
}
