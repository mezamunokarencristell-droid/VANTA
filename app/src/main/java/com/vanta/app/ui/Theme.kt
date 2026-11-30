package com.vanta.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Carbon = Color(0xFF101114)
val Graphite = Color(0xFF1D1E23)
val Coral = Color(0xFFE5484D)
val Snow = Color(0xFFF4F4F5)
val Muted = Color(0xFF9A9BA3)
val Outline = Color(0xFF2E2F36)

private val VantaColors = darkColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    background = Carbon,
    onBackground = Snow,
    surface = Carbon,
    onSurface = Snow,
    surfaceVariant = Graphite,
    onSurfaceVariant = Muted,
    secondaryContainer = Graphite,
    outline = Outline,
    error = Coral,
)

@Composable
fun VantaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VantaColors, typography = Typography(), content = content)
}

@Composable
fun vantaFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Coral,
    unfocusedBorderColor = Outline,
    focusedTextColor = Snow,
    unfocusedTextColor = Snow,
    cursorColor = Coral,
    focusedLabelColor = Coral,
    unfocusedLabelColor = Muted,
    focusedPlaceholderColor = Muted,
    unfocusedPlaceholderColor = Muted,
    focusedContainerColor = Graphite,
    unfocusedContainerColor = Graphite,
)
