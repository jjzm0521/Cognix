package com.juan_zapata.cognix.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Swipeable card container for flashcard study
 * Swipe right = Good (rating 3)
 * Swipe left = Again (rating 1)
 */
@Composable
fun SwipeableCard(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp.value
    
    // Threshold for triggering swipe action (30% of screen width)
    val swipeThreshold = screenWidth * 0.3f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .graphicsLayer {
                // Slight rotation based on drag
                rotationZ = (offsetX.value / screenWidth) * 15f
                // Slight scale down when dragging
                val scale = 1f - (abs(offsetX.value) / screenWidth) * 0.1f
                scaleX = scale.coerceIn(0.9f, 1f)
                scaleY = scale.coerceIn(0.9f, 1f)
            }
            .then(
                if (enabled) {
                    Modifier.pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value > swipeThreshold -> {
                                            // Swipe right - animate out then callback
                                            offsetX.animateTo(
                                                targetValue = screenWidth * 1.5f,
                                                animationSpec = tween(200)
                                            )
                                            onSwipeRight()
                                            offsetX.snapTo(0f)
                                        }
                                        offsetX.value < -swipeThreshold -> {
                                            // Swipe left - animate out then callback
                                            offsetX.animateTo(
                                                targetValue = -screenWidth * 1.5f,
                                                animationSpec = tween(200)
                                            )
                                            onSwipeLeft()
                                            offsetX.snapTo(0f)
                                        }
                                        else -> {
                                            // Snap back
                                            offsetX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = tween(200)
                                            )
                                        }
                                    }
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount)
                                }
                            }
                        )
                    }
                } else Modifier
            )
    ) {
        content()
    }
}
