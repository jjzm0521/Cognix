package com.juan_zapata.cognix.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.theme.PrimaryBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * Brain Dump Mode — Free recall retrieval practice.
 *
 * Research: Writing down everything you remember BEFORE reviewing strengthens neural pathways.
 * The act of retrieval, even when imperfect, is the learning event.
 *
 * Flow: User writes everything they remember → Compare with actual cards → See gaps.
 */
@Composable
fun BrainDumpScreen(
    deckId: String,
    onClose: () -> Unit,
    onShowResults: (recalled: Int, total: Int) -> Unit
) {
    val repository = CognixApplication.container.repository
    var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var dumpText by remember { mutableStateOf("") }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var deckName by remember { mutableStateOf("") }

    // Load cards
    LaunchedEffect(deckId) {
        cards = repository.getCardsByDeckId(deckId).first()
        val deck = repository.getDeckById(deckId)
        deckName = deck?.name ?: "Study Deck"
        isLoading = false
    }

    // Timer
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val itemCount = dumpText.lines().count { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Psychology,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Brain Dump", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            // Timer
            GlassPanel(cornerRadius = 50.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "$minutes:${seconds.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Topic
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Topic", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Text(deckName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Motivational text
        Text(
            "✍️ Write everything you can remember. Don't worry about order!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Writing Area
        OutlinedTextField(
            value = dumpText,
            onValueChange = { dumpText = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = {
                Text(
                    "• Start writing concepts, definitions, terms...\n• Each line = one item\n• The more you recall, the stronger the memory!",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            },
            shape = RoundedCornerShape(16.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Items counter
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Items recalled", style = MaterialTheme.typography.labelMedium)
                Text(
                    "$itemCount",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Done Button
        Button(
            onClick = {
                // Simple matching: count how many card concepts appear in the dump
                val recalledCount = cards.count { card ->
                    val term = when (card.templateId) {
                        "simple_qa_v1" -> card.content["front"] ?: ""
                        "cloze_v1" -> {
                            val regex = Regex("\\{\\{c\\d+::(.*?)\\}\\}")
                            regex.find(card.content["text"] ?: "")?.groupValues?.get(1) ?: ""
                        }
                        else -> ""
                    }
                    term.isNotEmpty() && dumpText.contains(term, ignoreCase = true)
                }
                onShowResults(recalledCount, cards.size)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            enabled = itemCount > 0
        ) {
            Text("Done Dumping ✓", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
