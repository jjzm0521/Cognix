package com.juan_zapata.cognix.ui.screens.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.repository.CognixRepository
import kotlinx.coroutines.launch

class CreateCardViewModel(
    private val repository: CognixRepository
) : ViewModel() {

    fun saveCard(deckId: String, templateId: String, content: Map<String, String>, onComplete: () -> Unit) {
        if (!isValid(templateId, content)) return

        viewModelScope.launch {
            val card = Card(
                deckId = deckId,
                templateId = templateId,
                content = content
            )
            repository.insertCard(card)
            onComplete()
        }
    }

    private fun isValid(templateId: String, content: Map<String, String>): Boolean {
        return when (templateId) {
            "simple_qa_v1" -> {
                content["front"]?.isNotBlank() == true && content["back"]?.isNotBlank() == true
            }
            "cloze_v1" -> {
                val text = content["text"] ?: return false
                val hasCloze = Regex("\\{\\{c\\d+::.*?\\}\\}").containsMatchIn(text)
                text.isNotBlank() && hasCloze
            }
            else -> false
        }
    }
}
