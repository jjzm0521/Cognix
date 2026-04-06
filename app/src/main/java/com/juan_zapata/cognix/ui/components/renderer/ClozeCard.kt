package com.juan_zapata.cognix.ui.components.renderer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.juan_zapata.cognix.ui.theme.PrimaryBlue

@Composable
fun ClozeCard(
    text: String,
    isFront: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val annotatedString = buildAnnotatedString {
            val regex = Regex("\\{\\{c(\\d+)::(.*?)\\}\\}")
            var lastIndex = 0
            
            regex.findAll(text).forEach { matchResult ->
                // Append text before match
                append(text.substring(lastIndex, matchResult.range.first))
                
                val content = matchResult.groupValues[2]
                
                // Style the cloze part
                withStyle(style = SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = if (isFront) PrimaryBlue else MaterialTheme.colorScheme.primary
                )) {
                    if (isFront) {
                        append("[...]")
                    } else {
                        append(content)
                    }
                }
                
                lastIndex = matchResult.range.last + 1
            }
            // Append remaining text
            if (lastIndex < text.length) {
                append(text.substring(lastIndex))
            }
        }

        Text(
            text = annotatedString,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
