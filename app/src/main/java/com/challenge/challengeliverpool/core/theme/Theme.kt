package com.challenge.challengeliverpool.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LiverpoolColorScheme = lightColorScheme(
    primary          = LiverpoolPink,
    onPrimary        = LiverpoolOnPink,
    primaryContainer = LiverpoolPinkDark,
    secondary        = LiverpoolGold,
    onSecondary      = LiverpoolOnPink,
    background       = LiverpoolWhite,
    onBackground     = LiverpoolOnLight,
    surface          = LiverpoolSurface,
    onSurface        = LiverpoolOnLight,
    onSurfaceVariant = LiverpoolOnSurface,
)

@Composable
fun ChallengeLiverpoolTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LiverpoolColorScheme,
        typography  = Typography,
        content     = content
    )
}
