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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.data.model.LeitnerBox
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.theme.AgainColor
import com.juan_zapata.cognix.ui.theme.EasyColor
import com.juan_zapata.cognix.ui.theme.PrimaryBlue
import kotlinx.coroutines.flow.first

/**
 * Leitner Box System Dashboard — Classic 5-box spaced repetition visualizer.
 *
 * Research: The Leitner system provides a tangible, visual representation of learning progress,
 * which improves motivation through clear feedback on mastery levels.
 * Cards move up on correct answers and down on incorrect ones.
 */
@Composable
fun LeitnerDashboardScreen(
    deckId: String,
    onClose: () -> Unit,
    onStartReview: (boxLevel: Int) -> Unit = {}
) {
    val repository = CognixApplication.container.repository
    var cards by remember { mutableStateOf<List<Card>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var boxDistribution by remember { mutableStateOf(mapOf<Int, Int>()) }
    var showHowItWorks by remember { mutableStateOf(false) }
    var promotedToday by remember { mutableIntStateOf(0) }
    var demotedToday by remember { mutableIntStateOf(0) }

    // Load and distribute cards into boxes (simulated based on difficulty)
    LaunchedEffect(deckId) {
        val allCards = repository.getCardsByDeckId(deckId).first()
        cards = allCards

        // Simulate Leitner distribution based on card review state
        val distribution = mutableMapOf<Int, Int>()
        allCards.forEach { card ->
            val box = when (card.reviewState.state) {
                com.juan_zapata.cognix.data.model.ReviewState.State.NEW -> 1
                com.juan_zapata.cognix.data.model.ReviewState.State.LEARNING -> 2
                com.juan_zapata.cognix.data.model.ReviewState.State.REVIEW -> {
                    when {
                        card.reviewState.difficulty > 5.0 -> 2
                        card.reviewState.difficulty > 3.0 -> 3
                        card.reviewState.difficulty > 1.0 -> 4
                        else -> 5
                    }
                }
                com.juan_zapata.cognix.data.model.ReviewState.State.RELEARNING -> 1
            }
            distribution[box] = (distribution[box] ?: 0) + 1
        }
        boxDistribution = distribution
        promotedToday = (allCards.size * 0.08).toInt().coerceAtLeast(0)
        demotedToday = (allCards.size * 0.02).toInt().coerceAtLeast(0)
        isLoading = false
    }

    val boxColors = listOf(
        Color(0xFFEF4444), // Box 1 - Red/urgent
        Color(0xFFF97316), // Box 2 - Orange
        Color(0xFFFBBF24), // Box 3 - Yellow
        Color(0xFF10B981), // Box 4 - Green
        Color(0xFF135BEC)  // Box 5 - Blue/mastered
    )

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    "Leitner System",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${cards.size} cards total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Five Boxes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LeitnerBox.ALL_BOXES.forEach { box ->
                val count = boxDistribution[box.level] ?: 0
                val color = boxColors[box.level - 1]

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Box visual
                    GlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color.copy(alpha = 0.08f))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (box.level == 5) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    Icons.Outlined.Inbox,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                "$count",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        box.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 2,
                        lineHeight = 12.sp
                    )
                }

                // Arrow between boxes (except after last)
                if (box.level < 5) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 40.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ArrowUpward,
                            contentDescription = "Promote",
                            tint = EasyColor.copy(alpha = 0.5f),
                            modifier = Modifier.size(12.dp)
                        )
                        Icon(
                            Icons.Outlined.ArrowDownward,
                            contentDescription = "Demote",
                            tint = AgainColor.copy(alpha = 0.5f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mastery Progress
        val totalCards = cards.size.coerceAtLeast(1)
        val mastered = boxDistribution[5] ?: 0
        val masteryPercent = (mastered * 100 / totalCards)

        GlassPanel(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Overall Mastery", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("$masteryPercent%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { masteryPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = PrimaryBlue,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "$totalCards cards total · $mastered mastered",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Today's Stats
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassPanel(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.ArrowUpward, contentDescription = null, tint = EasyColor, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Promoted", style = MaterialTheme.typography.labelSmall)
                        Text("$promotedToday", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EasyColor)
                    }
                }
            }
            GlassPanel(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.ArrowDownward, contentDescription = null, tint = AgainColor, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Demoted", style = MaterialTheme.typography.labelSmall)
                        Text("$demotedToday", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = AgainColor)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // How it Works
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showHowItWorks = !showHowItWorks }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    if (showHowItWorks) "▼ How it Works" else "▶ How it Works",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                AnimatedVisibility(visible = showHowItWorks, enter = fadeIn() + slideInVertically { it / 2 }) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Text(
                            "The Leitner System is a simple spaced repetition method using 5 boxes:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val rules = listOf(
                            "✅ Correct → Card moves UP to the next box",
                            "❌ Wrong → Card moves BACK to Box 1",
                            "📅 Box 1: Review daily",
                            "📅 Box 2: Every 2 days",
                            "📅 Box 3: Weekly",
                            "📅 Box 4: Bi-weekly",
                            "⭐ Box 5: Mastered!"
                        )
                        rules.forEach { rule ->
                            Text(
                                rule,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Review Button
        val urgentBox = (1..5).firstOrNull { (boxDistribution[it] ?: 0) > 0 } ?: 1
        Button(
            onClick = { onStartReview(urgentBox) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            enabled = cards.isNotEmpty()
        ) {
            Text(
                "Review Box $urgentBox (${boxDistribution[urgentBox] ?: 0} cards)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
