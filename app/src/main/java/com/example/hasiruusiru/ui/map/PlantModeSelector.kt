package com.example.hasiru_usiru.ui.map

import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlantModeSelector(
    selectedMode: String,
    onModeChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center
    ) {

        FilterChip(
            selected = selectedMode == "tree",
            onClick = { onModeChange("tree") },
            label = { Text("🌳 Trees") }
        )

        Spacer(modifier = Modifier.width(12.dp))

        FilterChip(
            selected = selectedMode == "empty",
            onClick = { onModeChange("empty") },
            label = { Text("🚫 Empty") }
        )
    }
}