package com.eggdevs.composedoodle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

/**
 * Controls for the drawing canvas, including color selection and clear button.
 */
@Composable
fun ColumnScope.CanvasControls(
    selectedColor: Color,
    colors: List<Color>,
    onSelectColor: (Color) -> Unit,
    onClearCanvas: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        LazyRow(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(start = 16.dp, end = 16.dp, top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            content = {
                items(
                    items = colors,
                    key = { it.toArgb() }
                ) { color ->
                    ColorSelector(
                        color = color,
                        isSelected = selectedColor == color,
                        onSelectColor = onSelectColor
                    )
                }
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onClearCanvas,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Clear Canvas", 
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * A selectable color circle used in the color palette.
 */
@Composable
private fun ColorSelector(
    color: Color,
    isSelected: Boolean,
    onSelectColor: (Color) -> Unit
) {
    // Common container that's always the same size to ensure alignment
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(75.dp)
    ) {
        if (isSelected) {
            // Outer contrasting circle
            Box(
                modifier = Modifier
                    .size(75.dp)
                    .background(calculateContrastColor(color), CircleShape)
            )
            
            // Main color circle
            Box(
                modifier = Modifier
                    .size(65.dp)
                    .shadow(8.dp, CircleShape)
                    .background(color, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable { onSelectColor(color) }
            )
            
            // Inner indicator dot
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .border(2.dp, calculateContrastColor(color), CircleShape)
            )
        } else {
            // Simple non-selected color circle
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(2.dp, CircleShape)
                    .background(color, CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(0.5f), CircleShape)
                    .clickable { onSelectColor(color) }
            )
        }
    }
}

/**
 * Calculate a contrasting color for the given color
 */
private fun calculateContrastColor(color: Color): Color {
    val red = color.red
    val green = color.green
    val blue = color.blue
    
    // Simple weighted RGB to determine brightness (from YIQ color space)
    val brightness = (red * 299 + green * 587 + blue * 114) / 1000
    
    // Use white for dark colors, black for light colors
    return if (brightness < 0.5f) Color.White.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.5f)
}