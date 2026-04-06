package com.juan_zapata.cognix.ui.screens.study

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.theme.EasyColor
import com.juan_zapata.cognix.ui.theme.PrimaryBlue
import kotlinx.coroutines.flow.first

/**
 * Feynman Mode — The Feynman Technique implemented as a study tool.
 *
 * Steps:
 * 1. Read the concept/term
 * 2. Explain it in your own words (as if teaching a child)
 * 3. Identify gaps (reveal the answer to compare)
 * 4. Simplify & refine your explanation
 *
 * Research: Explaining concepts forces deep processing and reveals knowledge gaps.
 */
@Composable
fun FeynmanModeScreen(
    deckId: String,
    onClose: () -> Unit
) {
    val repository = CognixApplication.container.repository
    var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentStep by remember { mutableIntStateOf(1) } // 1: Read, 2: Explain, 3: Gaps, 4: Simplify
    var explanation by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var simplifiedExplanation by remember { mutableStateOf("") }

    LaunchedEffect(deckId) {
        val allCards = repository.getCardsByDeckId(deckId).first()
        cards = allCards.shuffled()
        isLoading = false
    }

    val steps = listOf("Read", "Explain", "Identify Gaps", "Simplify")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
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
            Text("Feynman Mode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            GlassPanel(cornerRadius = 50.dp) {
                Text(
                    "Step ${currentStep}/4",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else if (currentIndex < cards.size) {
            val card = cards[currentIndex]
            val concept = when (card.templateId) {
                "simple_qa_v1" -> card.content["front"] ?: "Concept"
                "cloze_v1" -> (card.content["text"] ?: "").replace(Regex("\\{\\{c\\d+::(.*?)\\}\\}"), "$1")
                else -> "Concept"
            }
            val answer = when (card.templateId) {
                "simple_qa_v1" -> card.content["back"] ?: "Answer"
                "cloze_v1" -> card.content["text"] ?: ""
                else -> "Answer"
            }

            // Concept Card
            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        concept,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = PrimaryBlue
                    )
                    Text(
                        "Card ${currentIndex + 1} of ${cards.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Step Content
            when (currentStep) {
                1 -> {
                    // Step 1: Read
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "📖 Step 1: Read & Understand",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Take a moment to read and understand this concept. When ready, move to the next step to explain it.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { currentStep = 2 },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("I'm Ready to Explain →", fontWeight = FontWeight.Bold)
                    }
                }
                2 -> {
                    // Step 2: Explain
                    Text(
                        "✍️ Explain it simply",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Write as if teaching a child who knows nothing about this topic.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = explanation,
                        onValueChange = { explanation = it },
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        placeholder = { Text("Explain this concept as if teaching a child...") },
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 10
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Hint toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showHint = !showHint }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (showHint) "Hide hint" else "Need a hint?",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFBBF24)
                        )
                    }

                    AnimatedVisibility(visible = showHint, enter = fadeIn() + slideInVertically { it / 2 }) {
                        GlassPanel(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Text(
                                answer,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { currentStep = 3 },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        enabled = explanation.length >= 10
                    ) {
                        Text("Check My Explanation →", fontWeight = FontWeight.Bold)
                    }
                }
                3 -> {
                    // Step 3: Identify Gaps
                    Text(
                        "🔍 Compare & Identify Gaps",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Show user's explanation
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Your Explanation:", style = MaterialTheme.typography.labelMedium, color = PrimaryBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Show actual answer
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = EasyColor, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Actual Answer:", style = MaterialTheme.typography.labelMedium, color = EasyColor)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(answer, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Did you miss anything? Note the gaps in your understanding.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { currentStep = 4 },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Simplify & Refine →", fontWeight = FontWeight.Bold)
                    }
                }
                4 -> {
                    // Step 4: Simplify
                    Text(
                        "✨ Simplify Your Explanation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Rewrite your explanation, simpler and more accurate this time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = simplifiedExplanation,
                        onValueChange = { simplifiedExplanation = it },
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        placeholder = { Text("Write a cleaner, simpler explanation...") },
                        shape = RoundedCornerShape(14.dp),
                        maxLines = 8
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Clarity Score (simplified mock)
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Clarity Score", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            val clarityScore = if (simplifiedExplanation.length > 20) {
                                (simplifiedExplanation.split(" ").size * 8).coerceAtMost(100)
                            } else 0
                            Text(
                                "$clarityScore / 100",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    clarityScore >= 70 -> EasyColor
                                    clarityScore >= 40 -> Color(0xFFF97316)
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Next card or finish
                    Button(
                        onClick = {
                            if (currentIndex + 1 < cards.size) {
                                currentIndex++
                                currentStep = 1
                                explanation = ""
                                simplifiedExplanation = ""
                                showHint = false
                            } else {
                                onClose()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text(
                            if (currentIndex + 1 < cards.size) "Next Card →" else "Finish Session",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Step Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                steps.forEachIndexed { index, label ->
                    val stepNum = index + 1
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    when {
                                        stepNum < currentStep -> EasyColor
                                        stepNum == currentStep -> PrimaryBlue
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "$stepNum",
                                color = if (stepNum <= currentStep) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (stepNum == currentStep) PrimaryBlue else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            // No cards
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No cards in this deck yet.", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
