package com.yi.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

private val YiColorScheme = lightColorScheme(
    primary       = YiColors.Vermilion,
    onPrimary     = YiColors.Paper,
    secondary     = YiColors.Ink,
    onSecondary   = YiColors.Paper,
    background    = YiColors.Paper,
    onBackground  = YiColors.Ink,
    surface       = YiColors.Paper,
    onSurface     = YiColors.Ink,
)

private val YiTypography = Typography(
    displayLarge  = TextStyle(fontFamily = YiFonts.Serif, fontSize = 46.sp),
    displayMedium = TextStyle(fontFamily = YiFonts.Serif, fontSize = 32.sp),
    headlineLarge = TextStyle(fontFamily = YiFonts.Serif, fontSize = 24.sp),
    headlineMedium= TextStyle(fontFamily = YiFonts.Serif, fontSize = 18.sp),
    titleLarge    = TextStyle(fontFamily = YiFonts.Serif, fontSize = 16.sp),
    bodyLarge     = TextStyle(fontFamily = YiFonts.Serif, fontSize = 15.sp),
    bodyMedium    = TextStyle(fontFamily = YiFonts.Serif, fontSize = 13.sp),
    labelSmall    = TextStyle(fontFamily = YiFonts.Serif, fontSize = 11.sp),
)

@Composable
fun YiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YiColorScheme,
        typography = YiTypography,
        content = { PaperBackground { content() } }
    )
}

@Composable
private fun PaperBackground(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxSize()
            .background(YiColors.Paper)
    ) {
        content()
    }
}
