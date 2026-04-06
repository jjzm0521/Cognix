package com.juan_zapata.cognix.ui.screens.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.juan_zapata.cognix.CognixApplication
import com.juan_zapata.cognix.ui.components.ActivityHeatmap
import com.juan_zapata.cognix.ui.components.GlassPanel
import com.juan_zapata.cognix.ui.theme.PrimaryBlue

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = HomeViewModel(CognixApplication.container.repository),
    onStartReview: () -> Unit,
    onNavigateDecks: () -> Unit
) {
    val stats by viewModel.stats.collectAsState()
    val dueCount by viewModel.dueCount.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.todayDate.ifEmpty { "Loading..." },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            // Settings/Profile
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
               GlassPanel(cornerRadius = 50.dp, modifier = Modifier.size(40.dp)) {
                   Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                       Icon(
                           imageVector = Icons.Outlined.Settings,
                           contentDescription = "Settings",
                           tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                       )
                   }
               }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Summary
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "$dueCount",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "cards due",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Text(
            text = "~${stats.estimatedMinutes.coerceAtLeast(1)} min estimated time",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // CTA Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF60A5FA))))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                 Box(
                     modifier = Modifier
                         .size(56.dp)
                         .background(Color.White.copy(alpha = 0.2f), CircleShape)
                         .padding(16.dp),
                     contentAlignment = Alignment.Center
                 ) {
                     Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                 }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Start Review", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                
                Button(
                    onClick = onStartReview,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("FSRS Optimized", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Stats Row - Now Dynamic
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlassPanel(modifier = Modifier.weight(1f).height(100.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Current Streak", style = MaterialTheme.typography.labelMedium)
                        Icon(
                            Icons.Outlined.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFF97316)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "${stats.streak} Days",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            GlassPanel(modifier = Modifier.weight(1f).height(100.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Retention", style = MaterialTheme.typography.labelMedium)
                        Icon(
                            Icons.Outlined.Percent,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF22C55E)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "${stats.retentionPercent}%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Activity Heatmap
        ActivityHeatmap()
    }
}
