package com.yi.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 三色纪律：老纸 + 徽墨 + 朱砂
 * 与 Web 端 tokens.css 完全一致
 */
object YiColors {
    val Paper        = Color(0xFFEDE1C7)  // 主底：老麻纸
    val PaperDeep    = Color(0xFFE0D2B3)
    val PaperFold    = Color(0xFFC9B689)
    val PaperShadow  = Color(0xFFA38F62)
    val PaperEdge    = Color(0xFFB39A6C)

    val Ink          = Color(0xFF1A1512)  // 徽墨黑
    val InkSoft      = Color(0xFF45372E)
    val InkFaint     = Color(0xFF85705C)
    val InkWhisper   = Color(0xFFB6A282)

    val Vermilion    = Color(0xFFA82920)  // 朱砂
    val VermilionDeep= Color(0xFF7E1E17)
    val VermilionLight = Color(0xFFC4665A)
    val VermilionInk = Color(0xFF8C2018)

    val Rope         = Color(0xFF6E5537)
    val RopeShadow   = Color(0xFF3E2F1E)
}
