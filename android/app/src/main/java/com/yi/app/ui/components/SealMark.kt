package com.yi.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts

/**
 * 朱砂方章（阳文：白字反白）
 * 内部字体印泥不均由 background + inset shadow 组合模拟
 */
@Composable
fun SealMark(
    text: String,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    rotate: Float = 0f,
    fontRatio: Float = 0.52f,
    isLarge: Boolean = false,
) {
    Box(
        modifier = modifier
            .size(size)
            .rotate(rotate)
            .clip(RoundedCornerShape(1.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(YiColors.Vermilion, YiColors.VermilionInk)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = YiFonts.Seal,
                fontSize = (size.value * fontRatio).sp,
                fontWeight = if (isLarge) FontWeight.Medium else FontWeight.Medium,
                color = YiColors.Paper,
            )
        )
    }
}
