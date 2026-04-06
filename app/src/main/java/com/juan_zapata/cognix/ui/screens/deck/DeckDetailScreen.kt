package com.juan_zapata.cognix.ui.screens.deck

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.offline.Download
import java.io.OutputStreamWriter
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Deck
import com.juan_zapata.cognix.ui.components.GlassPanel

@Composable
fun DeckDetailScreen(
    deckId: String,
    viewModel: DeckViewModel = DeckViewModel(CognixApplication.container.repository),
    onNavigateToCreateCard: (String) -> Unit,
    onNavigateToStudy: (String) -> Unit
) {
    var deck by remember { mutableStateOf<Deck?>(null) }
    val cards by viewModel.getCards(deckId).collectAsState()
    val context = LocalContext.current
    
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let {
            pendingExportJson?.let { json ->
                try {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        OutputStreamWriter(outputStream).use { writer ->
                            writer.write(json)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    LaunchedEffect(deckId) {
        deck = viewModel.getDeck(deckId)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToCreateCard(deckId) }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add Card")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            deck?.let {
                Row(
                   modifier = Modifier.fillMaxWidth(),
                   horizontalArrangement = Arrangement.SpaceBetween,
                   verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(it.name, style = MaterialTheme.typography.displaySmall)
                        Text(it.description, style = MaterialTheme.typography.bodyMedium)
                    }
                    IconButton(onClick = {
                        viewModel.exportDeck(deckId) { json, fileName ->
                            pendingExportJson = json
                            createDocumentLauncher.launch(fileName)
                        }
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Export Deck")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Text("${cards.size} Cards", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = { onNavigateToStudy(deckId) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    enabled = cards.isNotEmpty()
                ) {
                    Text("Start Study Session")
                }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cards) { card ->
                        GlassPanel(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp)) {
                                val summary = if (card.templateId == "simple_qa_v1") {
                                    card.content["front"] ?: "Unknown"
                                } else {
                                    card.content["text"] ?: "Cloze Card"
                                }
                                Text(summary, maxLines = 1)
                            }
                        }
                    }
                }
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading deck...")
            }
        }
    }
}
