package com.jim.trainingconstructor.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme =
    lightColorScheme(
        primary = Color(0xFF2554D8),
        secondary = Color(0xFF267A5E),
        background = Color(0xFFF6F7FB),
        surface = Color.White,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color(0xFF182033),
        onSurface = Color(0xFF182033),
    )

@Composable
fun TrainingConstructorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content,
    )
}
