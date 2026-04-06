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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.components.SwipeableCard
import com.juan_zapata.cognix.ui.components.renderer.CardRenderer
import com.juan_zapata.cognix.ui.theme.AgainColor
import com.juan_zapata.cognix.ui.theme.EasyColor
import com.juan_zapata.cognix.ui.theme.GoodColor
import com.juan_zapata.cognix.ui.theme.HardColor
import androidx.compose.material3.CircularProgressIndicator

@Composable
fun StudySessionScreen(
    deckId: String,
    viewModel: StudyViewModel = viewModel(),
    onClose: () -> Unit,
    onSessionComplete: (cardsReviewed: Int, retention: Int, streak: Int) -> Unit = { _, _, _ -> }
) {
    LaunchedEffect(deckId) {
        viewModel.loadSession(deckId)
    }

    val cards by viewModel.cards.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val isFront by viewModel.isFront.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
                
                GlassPanel(cornerRadius = 50.dp, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("SESSION", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Box(modifier = Modifier.height(4.dp).width(4.dp).background(Color.Gray, CircleShape))
                        Text(
                            "${currentIndex + 1} / ${cards.size.coerceAtLeast(1)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(48.dp)) // Balance
            }

            // Card Area with Swipe Support
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                } else if (currentIndex < cards.size) {
                    SwipeableCard(
                        onSwipeLeft = { 
                            if (!isFront) viewModel.rateCard(1) // Again
                        },
                        onSwipeRight = { 
                            if (!isFront) viewModel.rateCard(3) // Good
                        },
                        enabled = !isFront // Only enable swipe when card is flipped
                    ) {
                        CardRenderer(
                            card = cards[currentIndex],
                            isFront = isFront,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { if (isFront) viewModel.flipCard() }
                        )
                    }
                } else {
                    // Navigate to SessionCompleteScreen when session is done
                    LaunchedEffect(Unit) {
                        onSessionComplete(
                            cards.size, // Cards reviewed
                            85, // TODO: Calculate actual retention from FSRS
                            7   // TODO: Get actual streak from repository
                        )
                    }
                    // Show loading/transition while navigating
                    GlassPanel(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                         Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                             Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                 Text("Session Complete!", style = MaterialTheme.typography.headlineMedium)
                                 Spacer(modifier = Modifier.height(16.dp))
                                 Button(onClick = onClose) {
                                     Text("Finish")
                                 }
                             }
                         }
                    }
                }
            }

            // Controls
            AnimatedVisibility(
                visible = !isFront && currentIndex < cards.size,
                enter = fadeIn() + slideInVertically { it / 2 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FSRSButton("Again", "<1m", AgainColor, Modifier.weight(1f)) { viewModel.rateCard(1) }
                    FSRSButton("Hard", "2d", HardColor, Modifier.weight(1f)) { viewModel.rateCard(2) }
                    FSRSButton("Good", "4d", GoodColor, Modifier.weight(1f)) { viewModel.rateCard(3) }
                    FSRSButton("Easy", "7d", EasyColor, Modifier.weight(1f)) { viewModel.rateCard(4) }
                }
            }
            // Spacer to keep layout stable when controls are hidden
            if (isFront && currentIndex < cards.size) {
                 Spacer(modifier = Modifier.height(110.dp)) // Approx height of buttons + padding
            }
        }
    }
}

@Composable
fun FSRSButton(
    label: String,
    subLabel: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.1f),
            contentColor = color
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(subLabel, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.8f))
        }
    }
}
