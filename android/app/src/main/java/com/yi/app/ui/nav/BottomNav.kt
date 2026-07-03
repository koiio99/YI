package com.yi.app.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts

enum class Tab(val label: String) {
    Today("今  日"),
    Verify("验  签"),
    Archive("签  簿"),
}

@Composable
fun BottomNav(
    current: Tab,
    onChange: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(YiColors.Paper)
            .padding(vertical = 16.dp, horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.values().forEach { tab ->
            val active = tab == current
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onChange(tab) }
                    .padding(vertical = 4.dp, horizontal = 8.dp),
            ) {
                Text(
                    tab.label,
                    style = TextStyle(
                        fontFamily = YiFonts.Hand,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = YiColors.Ink.copy(alpha = if (active) 1f else 0.5f),
                        letterSpacing = 3.sp,
                    ),
                )
                if (active) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(YiColors.Vermilion)
                    )
                } else {
                    Box(modifier = Modifier.size(4.dp))
                }
            }
        }
    }
}
