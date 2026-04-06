package com.juan_zapata.cognix.ui.screens.study

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.theme.AgainColor
import com.juan_zapata.cognix.ui.theme.EasyColor
import com.juan_zapata.cognix.ui.theme.GoodColor
import com.juan_zapata.cognix.ui.theme.PrimaryBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * Speed Quiz Mode — Timed multiple-choice challenge with streaks and bonus points.
 * Research: Time pressure + retrieval practice = enhanced long-term retention.
 */
@Composable
fun SpeedQuizScreen(
    deckId: String,
    onClose: () -> Unit,
    onComplete: (score: Int, total: Int) -> Unit
) {
    val repository = CognixApplication.container.repository
    var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(20) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var showResult by remember { mutableStateOf(false) }
    var options by remember { mutableStateOf<List<String>>(emptyList()) }
    var correctIndex by remember { mutableIntStateOf(0) }
    var speedBonus by remember { mutableIntStateOf(0) }

    // Load cards
    LaunchedEffect(deckId) {
        val allCards = repository.getCardsByDeckId(deckId).first()
        cards = allCards.shuffled()
        if (cards.isNotEmpty()) generateQuizOptions(cards, 0).let { (opts, ci) ->
            options = opts
            correctIndex = ci
        }
        isLoading = false
    }

    // Timer
    LaunchedEffect(currentIndex, isLoading) {
        if (!isLoading && currentIndex < cards.size && !showResult) {
            timeLeft = 20
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            // Time's up — auto wrong
            if (!showResult) {
                showResult = true
                streak = 0
                delay(1500)
                moveToNext(cards.size, currentIndex) { newIdx ->
                    currentIndex = newIdx
                    selectedOption = -1
                    showResult = false
                    if (newIdx < cards.size) {
                        generateQuizOptions(cards, newIdx).let { (opts, ci) ->
                            options = opts
                            correctIndex = ci
                        }
                    } else {
                        onComplete(score, cards.size)
                    }
                }
            }
        }
    }

    val timerProgress by animateFloatAsState(
        targetValue = timeLeft / 20f,
        animationSpec = tween(900, easing = LinearEasing),
        label = "timer"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = PrimaryBlue
            )
        } else if (currentIndex < cards.size) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                    Text(
                        "Q${currentIndex + 1} / ${cards.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    GlassPanel(cornerRadius = 50.dp) {
                        Text(
                            "Score: $score",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = GoodColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Timer Circle
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { timerProgress },
                        modifier = Modifier.fillMaxSize(),
                        color = when {
                            timeLeft > 10 -> GoodColor
                            timeLeft > 5 -> Color(0xFFF97316)
                            else -> AgainColor
                        },
                        strokeWidth = 6.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        "0:${timeLeft.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            timeLeft > 10 -> MaterialTheme.colorScheme.onSurface
                            timeLeft > 5 -> Color(0xFFF97316)
                            else -> AgainColor
                        }
                    )
                }

                // Streak & Bonus
                if (streak >= 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "🔥 ${streak}x Answer Streak",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF97316),
                        fontWeight = FontWeight.Bold
                    )
                }
                AnimatedVisibility(
                    visible = speedBonus > 0,
                    enter = fadeIn() + slideInVertically { -it }
                ) {
                    Text(
                        "⚡ +$speedBonus Speed Bonus",
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = EasyColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Question Card
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val questionText = cards[currentIndex].let { card ->
                            when (card.templateId) {
                                "simple_qa_v1" -> card.content["front"] ?: "Question"
                                "cloze_v1" -> (card.content["text"] ?: "").replace(
                                    Regex("\\{\\{c\\d+::(.*?)\\}\\}"), "______"
                                )
                                else -> "Question"
                            }
                        }
                        Text(
                            questionText,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Options
                options.forEachIndexed { index, option ->
                    val label = ('A' + index).toString()
                    val isCorrect = index == correctIndex
                    val bgColor = when {
                        showResult && isCorrect -> EasyColor.copy(alpha = 0.15f)
                        showResult && selectedOption == index && !isCorrect -> AgainColor.copy(alpha = 0.15f)
                        selectedOption == index -> PrimaryBlue.copy(alpha = 0.12f)
                        else -> Color.Transparent
                    }
                    val borderCol = when {
                        showResult && isCorrect -> EasyColor
                        showResult && selectedOption == index && !isCorrect -> AgainColor
                        selectedOption == index -> PrimaryBlue
                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    }

                    GlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable(enabled = !showResult) {
                                selectedOption = index
                                showResult = true
                                if (isCorrect) {
                                    val bonus = (timeLeft * 5).coerceAtMost(50)
                                    speedBonus = bonus
                                    score += 100 + bonus
                                    streak++
                                } else {
                                    speedBonus = 0
                                    streak = 0
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgColor, RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(borderCol.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontWeight = FontWeight.Bold,
                                    color = borderCol
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                option,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Next after showing result
                if (showResult) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            moveToNext(cards.size, currentIndex) { newIdx ->
                                currentIndex = newIdx
                                selectedOption = -1
                                showResult = false
                                speedBonus = 0
                                if (newIdx < cards.size) {
                                    generateQuizOptions(cards, newIdx).let { (opts, ci) ->
                                        options = opts
                                        correctIndex = ci
                                    }
                                } else {
                                    onComplete(score, cards.size)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Next Question", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Progress dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(cards.size.coerceAtMost(15)) { i ->
                        Box(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        i < currentIndex -> EasyColor
                                        i == currentIndex -> PrimaryBlue
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Generates 4 options for a MCQ from the deck. One is correct.
 */
private fun generateQuizOptions(cards: List<Card>, currentIndex: Int): Pair<List<String>, Int> {
    val card = cards[currentIndex]
    val answer = when (card.templateId) {
        "simple_qa_v1" -> card.content["back"] ?: "Answer"
        "cloze_v1" -> {
            val regex = Regex("\\{\\{c\\d+::(.*?)\\}\\}")
            regex.find(card.content["text"] ?: "")?.groupValues?.get(1) ?: "Answer"
        }
        else -> "Answer"
    }

    // Get distractors from other cards
    val otherAnswers = cards
        .filterIndexed { i, _ -> i != currentIndex }
        .mapNotNull { c ->
            when (c.templateId) {
                "simple_qa_v1" -> c.content["back"]
                "cloze_v1" -> {
                    val regex = Regex("\\{\\{c\\d+::(.*?)\\}\\}")
                    regex.find(c.content["text"] ?: "")?.groupValues?.get(1)
                }
                else -> null
            }
        }
        .distinct()
        .shuffled()
        .take(3)

    val allOptions = (otherAnswers + answer).shuffled()
    val correctIdx = allOptions.indexOf(answer)
    return allOptions to correctIdx
}

private inline fun moveToNext(size: Int, current: Int, action: (Int) -> Unit) {
    action(current + 1)
}
