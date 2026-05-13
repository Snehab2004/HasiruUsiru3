package com.example.hasiru_usiru.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val EcoColors = darkColorScheme(

    primary = EcoAccent,

    secondary = EcoLight,

    background = EcoDark,

    surface = EcoCard,

    onPrimary = EcoText,

    onBackground = EcoText,

    onSurface = EcoText
)

@Composable
fun HasiruUsiruTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(

        colorScheme = EcoColors,

        typography = Typography(),

        content = content
    )
}