package com.juan_zapata.cognix.ui.screens.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.ui.components.renderer.CardRenderer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCardScreen(
    deckId: String,
    viewModel: CreateCardViewModel = CreateCardViewModel(CognixApplication.container.repository),
    onBack: () -> Unit
) {
    var templateId by remember { mutableStateOf("simple_qa_v1") }
    var expanded by remember { mutableStateOf(false) }
    
    // Form States
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    var clozeText by remember { mutableStateOf("The unit of time is {{c1::second}}.") }

    // Preview
    var isFrontPreview by remember { mutableStateOf(true) }

    val contentMap = when (templateId) {
        "simple_qa_v1" -> mapOf("front" to front, "back" to back)
        "cloze_v1" -> mapOf("text" to clozeText)
        else -> emptyMap()
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Create Card", style = MaterialTheme.typography.headlineMedium)

            // Template Selector
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    value = if(templateId == "simple_qa_v1") "Simple QA" else "Cloze",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Simple QA") },
                        onClick = { templateId = "simple_qa_v1"; expanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Cloze Deletion") },
                        onClick = { templateId = "cloze_v1"; expanded = false }
                    )
                }
            }

            // Dynamic Form
            if (templateId == "simple_qa_v1") {
                OutlinedTextField(
                    value = front,
                    onValueChange = { front = it },
                    label = { Text("Front") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = back,
                    onValueChange = { back = it },
                    label = { Text("Back") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = clozeText,
                    onValueChange = { clozeText = it },
                    label = { Text("Text with {{c1::cloze}}") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }

            // Live Preview Section
            Text("Preview", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Show Front")
                Switch(checked = isFrontPreview, onCheckedChange = { isFrontPreview = it })
            }
            
            val previewCard = Card(
                deckId = deckId,
                templateId = templateId,
                content = contentMap
            )
            
            CardRenderer(
                card = previewCard,
                isFront = isFrontPreview,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
            )

            Button(
                onClick = {
                    viewModel.saveCard(deckId, templateId, contentMap) {
                        // Clear fields or just go back
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = (templateId == "simple_qa_v1" && front.isNotBlank()) || (templateId == "cloze_v1" && clozeText.isNotBlank())
            ) {
                Text("Save Card")
            }
        }
    }
}
