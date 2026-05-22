package pl.edu.ur.ob131409.mynotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val FolderColors = listOf(
    0xFF6750A4 to "Purple",
    0xFFD0BCFF to "Lavender",
    0xFFE91E63 to "Pink",
    0xFFF44336 to "Red",
    0xFFFF9800 to "Orange",
    0xFFFFC107 to "Amber",
    0xFFFFEB3B to "Yellow",
    0xFF8BC34A to "Light Green",
    0xFF4CAF50 to "Green",
    0xFF009688 to "Teal",
    0xFF00BCD4 to "Cyan",
    0xFF2196F3 to "Blue",
    0xFF3F51B5 to "Indigo",
    0xFF9C27B0 to "Deep Purple",
    0xFF673AB7 to "Purple Dark",
    0xFF795548 to "Brown",
    0xFF607D8B to "Blue Grey",
    0xFF9E9E9E to "Grey"
)

@Composable
fun ColorPicker(
    selectedColor: Long,
    onColorSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Folder Color",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(180.dp)
        ) {
            items(FolderColors) { (color, name) ->
                ColorCircle(
                    color = Color(color),
                    isSelected = selectedColor == color,
                    onClick = { onColorSelected(color) },
                    name = name
                )
            }
        }
    }
}

@Composable
fun ColorCircle(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    name: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
