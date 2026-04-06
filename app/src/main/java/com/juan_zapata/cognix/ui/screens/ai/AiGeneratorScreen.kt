package com.juan_zapata.cognix.ui.screens.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.components.renderer.CardRenderer

@Composable
fun AiGeneratorScreen(
    viewModel: AiGeneratorViewModel = viewModel(),
    onImportComplete: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val apiKey by viewModel.apiKey.collectAsState()
    
    var prompt by remember { mutableStateOf("") }
    var count by remember { mutableFloatStateOf(5f) }
    var isKeyVisible by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("AI Deck Generator", style = MaterialTheme.typography.headlineMedium)

            // BYOK Section
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Google Gemini API Key", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { viewModel.updateKey(it) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            visualTransformation = if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { isKeyVisible = !isKeyVisible }) {
                                    Icon(if (isKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                                }
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.saveKey() }, modifier = Modifier.weight(1f)) {
                            Text("Save Securely")
                        }
                        TextButton(onClick = { viewModel.clearKey() }) {
                            Text("Clear")
                        }
                    }
                }
            }

            // Generator Section
            if (uiState !is AiUiState.Preview) {
                 Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                     OutlinedTextField(
                         value = prompt,
                         onValueChange = { prompt = it },
                         label = { Text("Topic (e.g. 'Photosynthesis', 'French Verbs')") },
                         modifier = Modifier.fillMaxWidth(),
                         minLines = 3
                     )
                     
                     Spacer(modifier = Modifier.height(16.dp))
                     Text("Number of Cards: ${count.toInt()}")
                     Slider(
                         value = count,
                         onValueChange = { count = it },
                         valueRange = 1f..10f,
                         steps = 9
                     )

                     Spacer(modifier = Modifier.height(16.dp))
                     
                     if (uiState is AiUiState.Loading) {
                         Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                             CircularProgressIndicator()
                         }
                     } else {
                         Button(
                             onClick = { viewModel.generateContent(prompt, count.toInt()) },
                             modifier = Modifier.fillMaxWidth(),
                             enabled = prompt.isNotBlank() && apiKey.isNotBlank()
                         ) {
                             Text("Generate Preview")
                         }
                     }
                     
                     if (uiState is AiUiState.Error) {
                         Text(
                             text = (uiState as AiUiState.Error).message,
                             color = MaterialTheme.colorScheme.error,
                             modifier = Modifier.padding(top = 8.dp)
                         )
                     }
                 }
            } else {
                // Preview Section
                val state = uiState as AiUiState.Preview
                
                Text("Preview: ${state.deck.name}", style = MaterialTheme.typography.titleLarge)
                Text(state.deck.description, style = MaterialTheme.typography.bodyMedium)
                
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.cards) { card ->
                        CardRenderer(
                            card = card,
                            isFront = true,
                            modifier = Modifier.height(150.dp)
                        )
                    }
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.importDeck(state.deck, state.cards, onImportComplete) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Import Deck")
                    }
                    TextButton(onClick = { /* Reset state to Idle logic in VM needed */ }) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}
