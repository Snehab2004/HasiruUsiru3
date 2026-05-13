package com.example.hasiru_usiru.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hasiruusiru.data.Tree
import com.example.hasiru_usiru.ui.theme.*

@Composable
fun OxygenDashboard(
    trees: List<Tree>
) {

    val totalTrees =
        trees.count { !it.isEmptyPit }

    val emptyPits =
        trees.count { it.isEmptyPit }

    val oxygen =
        trees.sumOf { it.oxygen }

    Column(

        modifier = Modifier
            .fillMaxWidth(0.92f)
            .clip(RoundedCornerShape(28.dp))
            .background(
                EcoCard.copy(alpha = 0.92f)
            )
            .padding(18.dp)
    ) {

        Text(

            text = "🌍 Green Impact",

            style =
                MaterialTheme.typography.titleLarge,

            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            EcoStatCard(
                title = "Trees",
                value = totalTrees.toString(),
                emoji = "🌳"
            )

            EcoStatCard(
                title = "Empty",
                value = emptyPits.toString(),
                emoji = "🚫"
            )

            EcoStatCard(
                title = "O₂",
                value = String.format("%.0f", oxygen),
                emoji = "🌬"
            )
        }
    }
}

@Composable
fun EcoStatCard(
    title: String,
    value: String,
    emoji: String
) {

    Column(

        horizontalAlignment =
            Alignment.CenterHorizontally,

        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(EcoGreen)
            .padding(
                horizontal = 18.dp,
                vertical = 16.dp
            )
    ) {

        Text(emoji)

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(

            text = value,

            style =
                MaterialTheme.typography.titleLarge,

            fontWeight = FontWeight.Bold
        )

        Text(title)
    }
}