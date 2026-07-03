package com.yi.app.ui.verify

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yi.app.data.PickRef
import com.yi.app.data.SignGenerator
import com.yi.app.data.VerifyRecord
import com.yi.app.data.VerifyStore
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun VerifyScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { VerifyStore(context) }
    val scope = rememberCoroutineScope()
    val sign = remember { SignGenerator.today() }

    var accurate by remember { mutableStateOf<PickRef?>(null) }
    var absurd by remember { mutableStateOf<PickRef?>(null) }
    var showAbsurd by remember { mutableStateOf(false) }
    var existing by remember { mutableStateOf<VerifyRecord?>(null) }

    LaunchedEffect(sign.dateKey) {
        val prev = store.observe(sign.dateKey).first()
        if (prev != null) {
            existing = prev
            accurate = prev.mostAccurate
            absurd = prev.mostAbsurd
            showAbsurd = true
        }
    }

    val allRefs: List<PickRef> = remember(sign) {
        sign.yi.mapIndexed { i, t -> PickRef("yi", i, t) } +
                sign.ji.mapIndexed { i, t -> PickRef("ji", i, t) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        // 顶部
        Text(
            "对  今  日",
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 12.sp,
                color = YiColors.InkFaint,
                letterSpacing = 4.sp,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "${sign.gan}${sign.zhi} · ${sign.dateKey.replace("-", "·")}",
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 10.sp,
                color = YiColors.InkWhisper,
                letterSpacing = 2.sp,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(24.dp))

        // 步骤一
        SectionTitle(index = "一", text = "最  准  的  一  条")
        allRefs.forEach { ref ->
            OptionRow(
                ref = ref,
                isSelected = accurate == ref,
                isMarkedAsOther = absurd == ref,
                mode = OptionMode.ACCURATE,
                onClick = {
                    accurate = ref
                    if (absurd == ref) absurd = null
                    showAbsurd = true
                },
            )
        }

        // 步骤二
        if (showAbsurd) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle(index = "二", text = "最  扯  的  一  条", hint = "(可 略)")
            allRefs.forEach { ref ->
                OptionRow(
                    ref = ref,
                    isSelected = absurd == ref,
                    isMarkedAsOther = accurate == ref,
                    mode = OptionMode.ABSURD,
                    onClick = { if (accurate != ref) absurd = ref },
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 落章按钮
        Button(
            onClick = {
                if (accurate == null) return@Button
                val record = VerifyRecord(
                    dateKey = sign.dateKey,
                    mostAccurate = accurate,
                    mostAbsurd = absurd,
                    verifiedAt = System.currentTimeMillis(),
                )
                scope.launch {
                    store.save(record)
                    existing = record
                }
            },
            enabled = accurate != null,
            colors = ButtonDefaults.buttonColors(
                containerColor = YiColors.Ink,
                contentColor = YiColors.Paper,
                disabledContainerColor = YiColors.PaperShadow,
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                if (existing == null) "落  章" else "重  新  落  章",
                style = TextStyle(
                    fontFamily = YiFonts.Serif,
                    fontSize = 14.sp,
                    letterSpacing = 5.sp,
                ),
            )
        }
    }
}

private enum class OptionMode { ACCURATE, ABSURD }

@Composable
private fun SectionTitle(index: String, text: String, hint: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            index,
            style = TextStyle(
                fontFamily = YiFonts.Hand,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = YiColors.Vermilion,
            ),
        )
        Text(
            text,
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 15.sp,
                color = YiColors.Ink,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium,
            ),
            modifier = Modifier.weight(1f),
        )
        if (hint != null) {
            Text(
                hint,
                style = TextStyle(
                    fontFamily = YiFonts.Serif,
                    fontSize = 10.sp,
                    color = YiColors.InkWhisper,
                ),
            )
        }
    }
    // 分隔线
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(YiColors.PaperShadow),
    )
}

@Composable
private fun OptionRow(
    ref: PickRef,
    isSelected: Boolean,
    isMarkedAsOther: Boolean,
    mode: OptionMode,
    onClick: () -> Unit,
) {
    val isJi = ref.kind == "ji"
    val disabled = isMarkedAsOther

    val bg = when {
        disabled -> YiColors.Paper
        isSelected && mode == OptionMode.ACCURATE -> YiColors.Vermilion.copy(alpha = 0.10f)
        isSelected && mode == OptionMode.ABSURD -> YiColors.Ink.copy(alpha = 0.06f)
        else -> YiColors.Paper
    }
    val alpha = if (disabled) 0.35f else 1f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .clickable(enabled = !disabled) { onClick() }
            .padding(vertical = 12.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Tag
        val tagBg = when {
            isSelected && mode == OptionMode.ACCURATE -> YiColors.Vermilion
            isSelected && mode == OptionMode.ABSURD -> YiColors.Ink
            else -> YiColors.Paper
        }
        val tagFg = when {
            isSelected -> YiColors.Paper
            isJi -> YiColors.Vermilion
            else -> YiColors.Ink
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(tagBg)
                .border(1.dp, if (isJi) YiColors.Vermilion else YiColors.Ink),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (isJi) "忌" else "宜",
                style = TextStyle(
                    fontFamily = YiFonts.Serif,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = tagFg.copy(alpha = alpha),
                ),
            )
        }
        // 文字
        Text(
            ref.text,
            style = TextStyle(
                fontFamily = YiFonts.Serif,
                fontSize = 15.sp,
                color = (if (isJi) YiColors.VermilionDeep else YiColors.Ink).copy(alpha = alpha),
                letterSpacing = 0.5.sp,
            ),
            modifier = Modifier.weight(1f),
        )
        // 状态指示
        if (isSelected) {
            Text(
                if (mode == OptionMode.ACCURATE) "✓" else "×",
                style = TextStyle(
                    fontFamily = YiFonts.Hand,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (mode == OptionMode.ACCURATE) YiColors.Vermilion else YiColors.Ink,
                ),
            )
        } else if (disabled) {
            Text(
                "已选为最准",
                style = TextStyle(
                    fontFamily = YiFonts.Serif,
                    fontSize = 10.sp,
                    color = YiColors.InkWhisper,
                    letterSpacing = 1.5.sp,
                ),
            )
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(YiColors.PaperShadow.copy(alpha = 0.3f)),
    )
}
