package com.yi.app.ui.archive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yi.app.data.DailySign
import com.yi.app.data.SignGenerator
import com.yi.app.data.VerifyRecord
import com.yi.app.data.VerifyStore
import com.yi.app.ui.components.SealMark
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts
import java.util.Calendar
import java.util.Date

private const val DAYS_TO_SHOW = 21

@Composable
fun ArchiveScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { VerifyStore(context) }
    val verifies by store.observeAll().collectAsState(initial = emptyMap())

    val items = remember(verifies) {
        val today = Date()
        (0 until DAYS_TO_SHOW).map { i ->
            val c = Calendar.getInstance().apply {
                time = today
                add(Calendar.DAY_OF_MONTH, -i)
            }
            val date = c.time
            val sign = SignGenerator.generate(date)
            ArchiveItem(
                sign = sign,
                verify = verifies[sign.dateKey],
                isToday = i == 0,
            )
        }
    }

    val verifiedCount = verifies.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // 顶部
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "签  簿",
                style = TextStyle(
                    fontFamily = YiFonts.Hand,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = YiColors.Ink,
                    letterSpacing = 6.sp,
                ),
            )
            Text(
                "已  验  $verifiedCount",
                style = TextStyle(
                    fontFamily = YiFonts.Serif,
                    fontSize = 11.sp,
                    color = YiColors.InkFaint,
                    letterSpacing = 3.sp,
                ),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "近  廿  一  日  ·  悬  签  于  此",
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 11.sp,
                color = YiColors.InkFaint,
                letterSpacing = 4.sp,
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(20.dp))

        // 签墙 3 列网格
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(items) { item ->
                SlotCard(item)
            }
        }
    }
}

data class ArchiveItem(
    val sign: DailySign,
    val verify: VerifyRecord?,
    val isToday: Boolean,
)

@Composable
private fun SlotCard(item: ArchiveItem) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            // 小签：干支 + flag + 落款印
            Column(
                modifier = Modifier
                    .width(80.dp)
                    .height(168.dp)
                    .background(YiColors.Paper)
                    .then(
                        if (item.isToday) {
                            Modifier.border(2.dp, YiColors.Vermilion)
                        } else {
                            Modifier
                                .border(2.dp, YiColors.PaperDeep)
                                .border(1.dp, YiColors.PaperEdge)
                        }
                    )
                    .padding(vertical = 12.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            item.sign.gan,
                            style = TextStyle(
                                fontFamily = YiFonts.Serif,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = YiColors.Ink,
                            ),
                        )
                        Text(
                            item.sign.zhi,
                            style = TextStyle(
                                fontFamily = YiFonts.Serif,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = YiColors.Ink,
                            ),
                        )
                    }
                    Text(
                        item.sign.flag,
                        style = TextStyle(
                            fontFamily = YiFonts.Hand,
                            fontSize = 14.sp,
                            color = YiColors.Vermilion,
                        ),
                    )
                }
                SealMark(
                    text = "${item.sign.gan}${item.sign.zhi}",
                    size = 24.dp,
                    rotate = -4f,
                    fontRatio = 0.4f,
                )
            }
            // 验签标记
            if (item.verify != null) {
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(4.dp)
                ) {
                    SealMark(text = "验", size = 22.dp, rotate = -6f, fontRatio = 0.55f)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val c = Calendar.getInstance().apply {
            time = SignGenerator.fromDateKey(item.sign.dateKey)
        }
        Text(
            "${c.get(Calendar.MONTH) + 1} · ${String.format("%02d", c.get(Calendar.DAY_OF_MONTH))}",
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 10.sp,
                color = YiColors.InkFaint,
                letterSpacing = 2.sp,
            ),
        )
    }
}
