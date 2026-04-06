package com.juan_zapata.cognix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.juan_zapata.cognix.ui.theme.PrimaryBlue
import java.time.LocalDate

/**
 * Activity Heatmap component showing study activity over the last 30 days
 * Similar to GitHub contribution graph
 */
@Composable
fun ActivityHeatmap(
    activityData: List<Int> = emptyList(), // List of card counts per day (0 = no study)
    modifier: Modifier = Modifier,
    cellSize: Dp = 12.dp,
    cellSpacing: Dp = 3.dp,
    showLabel: Boolean = true
) {
    // Generate mock data if empty (for demo purposes)
    val data = remember(activityData) {
        if (activityData.isEmpty()) {
            generateMockActivityData()
        } else {
            activityData
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showLabel) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Study Activity",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Last 30 Days",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Heatmap grid - 5 rows x 6 columns for 30 days
        GlassPanel(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(cellSpacing)
            ) {
                // Create 5 rows
                for (row in 0 until 5) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 6 cells per row (30 days / 5 rows = 6 columns)
                        for (col in 0 until 6) {
                            val index = row * 6 + col
                            val count = data.getOrElse(index) { 0 }
                            
                            HeatmapCell(
                                count = count,
                                size = cellSize,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                
                // Legend
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Less",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(0, 1, 2, 3, 4).forEach { level ->
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(getHeatmapColor(level * 5))
                            )
                        }
                    }
                    Text(
                        "More",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeatmapCell(
    count: Int,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(size)
            .clip(RoundedCornerShape(3.dp))
            .background(getHeatmapColor(count)),
        contentAlignment = Alignment.Center
    ) {
        // Empty - just colored cell
    }
}

private fun getHeatmapColor(count: Int): Color {
    return when {
        count == 0 -> Color(0xFFE2E8F0) // Gray - no activity
        count < 5 -> PrimaryBlue.copy(alpha = 0.25f)
        count < 10 -> PrimaryBlue.copy(alpha = 0.5f)
        count < 15 -> PrimaryBlue.copy(alpha = 0.75f)
        else -> PrimaryBlue // Full intensity
    }
}

private fun generateMockActivityData(): List<Int> {
    // Generate realistic-looking mock data for last 30 days
    return listOf(
        0, 5, 8, 12, 3, 0,
        7, 15, 20, 8, 0, 4,
        10, 6, 0, 0, 9, 14,
        18, 22, 5, 3, 11, 7,
        0, 8, 16, 25, 12, 19
    )
}
