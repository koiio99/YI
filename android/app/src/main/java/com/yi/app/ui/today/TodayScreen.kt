package com.yi.app.ui.today

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.service.wallpaper.WallpaperService
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yi.app.data.SignGenerator
import com.yi.app.ui.components.TalismanSlip
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts
import com.yi.app.wallpaper.YiWallpaperService

@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    val sign = remember { SignGenerator.today() }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.Top),
    ) {
        // 顶部 meta
        Text(
            text = "${sign.gan}${sign.zhi}  ·  今日一签",
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 12.sp,
                color = YiColors.InkFaint,
                letterSpacing = 3.sp,
            ),
        )

        // 签
        TalismanSlip(sign = sign)

        Spacer(modifier = Modifier.height(4.dp))

        // 设为壁纸按钮
        Button(
            onClick = {
                val intent = Intent(
                    WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
                ).apply {
                    putExtra(
                        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                        ComponentName(context, YiWallpaperService::class.java)
                    )
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                runCatching { context.startActivity(intent) }
                    .onFailure {
                        // 兼容:某些 ROM 只支持通用选择器
                        val fallback = Intent(
                            WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER
                        ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
                        context.startActivity(fallback)
                    }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = YiColors.Ink,
                contentColor = YiColors.Paper,
            ),
        ) {
            Text(
                "设  为  锁  屏  壁  纸",
                style = TextStyle(
                    fontFamily = YiFonts.Serif,
                    fontSize = 14.sp,
                    letterSpacing = 5.sp,
                ),
            )
        }
    }
}

