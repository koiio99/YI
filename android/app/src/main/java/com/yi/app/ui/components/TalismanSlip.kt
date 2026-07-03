package com.yi.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yi.app.data.DailySign
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts

/**
 * 竖版签条 · Compose 版
 * 与 Web 端 TalismanSlip.tsx 视觉一致：4 列右起
 */
@Composable
fun TalismanSlip(
    sign: DailySign,
    modifier: Modifier = Modifier,
    withRope: Boolean = true,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (withRope) {
            HangingRope(length = 44.dp)
        }

        // 纸边
        Column(
            modifier = Modifier
                .width(300.dp)
                .shadow(6.dp)
                .border(3.dp, YiColors.PaperDeep)
                .border(1.dp, YiColors.PaperEdge)
                .background(YiColors.Paper)
                .padding(horizontal = 18.dp, vertical = 32.dp),
        ) {
            // 挂孔
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(modifier = Modifier.size(6.dp).background(YiColors.PaperShadow))
                Spacer(modifier = Modifier.width(18.dp))
                Box(modifier = Modifier.size(6.dp).background(YiColors.PaperShadow))
            }

            // 主体：4 列（视觉从左到右：忌 宜 flag 干支）
            Row(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.widthIn(min = 78.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SealMark(text = "忌", size = 20.dp, rotate = 2f)
                    Spacer(modifier = Modifier.height(12.dp))
                    VerticalLines(lines = sign.ji, isJi = true)
                }
                Column(
                    modifier = Modifier.widthIn(min = 78.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SealMark(text = "宜", size = 20.dp, rotate = -3f)
                    Spacer(modifier = Modifier.height(12.dp))
                    VerticalLines(lines = sign.yi, isJi = false)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VerticalText(
                        text = "今日",
                        fontSize = 11.sp,
                        color = YiColors.InkFaint,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    VerticalText(
                        text = sign.flag,
                        fontSize = 28.sp,
                        color = YiColors.Vermilion,
                        fontFamily = YiFonts.Hand,
                    )
                }
                Column(
                    modifier = Modifier.width(54.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = sign.gan,
                        style = TextStyle(
                            fontFamily = YiFonts.Serif,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Medium,
                            color = YiColors.Ink,
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = sign.zhi,
                        style = TextStyle(
                            fontFamily = YiFonts.Serif,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Medium,
                            color = YiColors.Ink,
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 时辰行
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeItem(label = "吉", value = sign.luckyHour, isJi = false)
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(16.dp)
                        .background(YiColors.PaperShadow)
                )
                TimeItem(label = "凶", value = sign.unluckyHour, isJi = true)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 落款印章
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                SealMark(
                    text = "${sign.gan}${sign.zhi}",
                    size = 44.dp,
                    rotate = -4f,
                    fontRatio = 0.34f,
                    isLarge = true,
                )
            }
        }
    }
}

@Composable
private fun VerticalLines(lines: List<String>, isJi: Boolean) {
    val color = if (isJi) YiColors.VermilionDeep else YiColors.Ink
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxHeight(),
    ) {
        // 右起
        lines.reversed().forEach { line ->
            VerticalText(text = line, fontSize = 16.sp, color = color)
        }
    }
}

/**
 * 竖排文字：Compose 目前没有原生 vertical writing mode
 * 用 Column 逐字堆叠模拟
 */
@Composable
private fun VerticalText(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: androidx.compose.ui.graphics.Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily = YiFonts.Serif,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        text.forEach { ch ->
            Text(
                text = ch.toString(),
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    color = color,
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.width(fontSize.value.dp * 1.2f)
            )
        }
    }
}

@Composable
private fun TimeItem(label: String, value: String, isJi: Boolean) {
    val color = if (isJi) YiColors.VermilionDeep else YiColors.InkSoft
    val labelColor = if (isJi) YiColors.Vermilion else YiColors.InkFaint
    Row(
        modifier = Modifier.width(140.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = labelColor,
            )
        )
        Text(
            text = value,
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 12.sp,
                color = color,
            )
        )
    }
}
