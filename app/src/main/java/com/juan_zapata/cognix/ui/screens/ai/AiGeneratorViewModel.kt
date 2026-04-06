package com.juan_zapata.cognix.ui.screens.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParser
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.Deck
import com.juan_zapata.cognix.data.remote.GeminiService
import com.juan_zapata.cognix.data.repository.CognixRepository
import com.juan_zapata.cognix.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

sealed class AiUiState {
    object Idle : AiUiState()
    object Loading : AiUiState()
    data class Preview(val deck: Deck, val cards: List<Card>) : AiUiState()
    data class Error(val message: String) : AiUiState()
    object Success : AiUiState()
}

class AiGeneratorViewModel(
    private val repository: CognixRepository = CognixApplication.container.repository,
    private val preferences: UserPreferencesRepository = CognixApplication.container.preferencesRepository
) : ViewModel() {

    private val geminiService = GeminiService()

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey = _apiKey.asStateFlow()

    init {
        viewModelScope.launch {
            val savedKey = preferences.apiKey.first()
            if (savedKey != null) {
                _apiKey.value = savedKey
            }
        }
    }

    fun updateKey(key: String) {
        _apiKey.value = key
    }

    fun saveKey() {
        viewModelScope.launch {
            preferences.saveApiKey(_apiKey.value)
        }
    }

    fun clearKey() {
        viewModelScope.launch {
            preferences.clearApiKey()
            _apiKey.value = ""
        }
    }

    fun generateContent(topic: String, count: Int) {
        val key = _apiKey.value
        if (key.isBlank()) {
            _uiState.value = AiUiState.Error("Missing API Key")
            return
        }

        _uiState.value = AiUiState.Loading
        viewModelScope.launch {
            val result = geminiService.generateDeck(key, topic, count)
            result.onSuccess { jsonString ->
                try {
                    val root = JsonParser.parseString(jsonString).asJsonObject
                    val deckJson = root.getAsJsonObject("deck")
                    val cardsJson = root.getAsJsonArray("cards")

                    val previewDeck = Deck(
                        name = deckJson.get("name").asString,
                        description = deckJson.get("description").asString
                    )

                    val previewCards = cardsJson.map { 
                        val obj = it.asJsonObject
                        val templateId = obj.get("templateId").asString
                        val contentObj = obj.getAsJsonObject("content")
                        
                        // Convert GSON JsonObject to Map<String, String>
                        val contentMap = contentObj.entrySet().associate { (k, v) -> k to v.asString }

                        Card(
                            deckId = previewDeck.id, // Temporary link
                            templateId = templateId,
                            content = contentMap
                        )
                    }

                    _uiState.value = AiUiState.Preview(previewDeck, previewCards)

                } catch (e: Exception) {
                    _uiState.value = AiUiState.Error("Parsing Error: ${e.message}")
                }
            }.onFailure {
                _uiState.value = AiUiState.Error(it.message ?: "Unknown API Error")
            }
        }
    }

    fun importDeck(deck: Deck, cards: List<Card>, onComplete: () -> Unit) {
        viewModelScope.launch {
            // Uniqueness Check
            // Simple logic: If deck exists, append " (Imported)" or similar
            // For MVP: Insert as is, assuming user wants it.
            
            repository.insertDeck(deck)
            cards.forEach { card ->
                 // IMPORTANT: Regenerate IDs to avoid collision if AI Hallucinated
                val newCard = card.copy(id = UUID.randomUUID().toString(), deckId = deck.id)
                repository.insertCard(newCard)
            }
            onComplete()
            _uiState.value = AiUiState.Success
        }
    }
}
