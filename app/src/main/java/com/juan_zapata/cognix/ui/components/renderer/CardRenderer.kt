package com.juan_zapata.cognix.ui.components.renderer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.juan_zapata.cognix.data.model.Card
import com.juan_zapata.cognix.ui.components.GlassPanel

/**
 * CardRenderer with 3D flip animation
 * Shows front or back of card with smooth rotation transition
 */
@Composable
fun CardRenderer(
    card: Card,
    isFront: Boolean,
    modifier: Modifier = Modifier,
    onFlip: (() -> Unit)? = null
) {
    // Animate rotation from 0 to 180 degrees
    val rotation by animateFloatAsState(
        targetValue = if (isFront) 0f else 180f,
        animationSpec = tween(
            durationMillis = 400,
            easing = FastOutSlowInEasing
        ),
        label = "card_flip"
    )

    // Determine which side is visible based on rotation angle
    val showFront = rotation < 90f

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .then(
                if (onFlip != null) Modifier.clickable { onFlip() }
                else Modifier
            )
    ) {
        GlassPanel(modifier = Modifier.fillMaxSize()) {
            // Content needs to be mirrored when showing back
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Mirror the back side so text reads correctly
                        if (!showFront) {
                            rotationY = 180f
                        }
                    }
            ) {
                when (card.templateId) {
                    "simple_qa_v1" -> {
                        if (showFront) {
                            SimpleQACard(
                                front = card.content["front"] ?: "Error: Missing Front",
                                back = "",
                                isFront = true
                            )
                        } else {
                            SimpleQACard(
                                front = "",
                                back = card.content["back"] ?: "Error: Missing Back",
                                isFront = false
                            )
                        }
                    }
                    "cloze_v1" -> {
                        ClozeCard(
                            text = card.content["text"] ?: "Error: Missing Text",
                            isFront = showFront
                        )
                    }
                    else -> {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text("Unknown Template: ${card.templateId}")
                        }
                    }
                }
            }
        }
    }
}
