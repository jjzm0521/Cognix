package com.juan_zapata.cognix

import android.app.Application
import androidx.room.Room
import com.juan_zapata.cognix.data.backup.JsonBackupService
import com.juan_zapata.cognix.data.local.CognixDatabase
import com.juan_zapata.cognix.data.repository.CognixRepository
import com.juan_zapata.cognix.data.repository.CognixRepositoryImpl
import com.juan_zapata.cognix.data.repository.UserPreferencesRepository

class CognixApplication : Application() {

    // Simple manual dependency injection (Service Locator)
    companion object {
        lateinit var container: AppContainer
    }

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(private val context: Application) {
    private val database: CognixDatabase by lazy {
        Room.databaseBuilder(
            context,
            CognixDatabase::class.java,
            "cognix_db"
        ).build()
    }

    val repository: CognixRepository by lazy {
        CognixRepositoryImpl(database.deckDao(), database.cardDao())
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }

    val backupService: JsonBackupService by lazy {
        JsonBackupService()
    }
}
