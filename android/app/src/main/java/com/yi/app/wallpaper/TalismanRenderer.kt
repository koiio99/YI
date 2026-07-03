package com.yi.app.wallpaper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.yi.app.data.DailySign
import com.yi.app.ui.theme.YiColors
import com.yi.app.ui.theme.YiFonts

/**
 * 竖签 · 原生 Canvas 绘制
 * 用于 Live Wallpaper（无法用 Compose）
 * 视觉与 Web/Compose 版一致
 */
class TalismanRenderer(context: Context) {

    init {
        YiFonts.init(context)
    }

    private val typeface: Typeface = YiFonts.androidTypeface()

    private val paperColor      = YiColors.Paper.toArgb()
    private val paperDeepColor  = YiColors.PaperDeep.toArgb()
    private val paperEdgeColor  = YiColors.PaperEdge.toArgb()
    private val paperShadowColor= YiColors.PaperShadow.toArgb()
    private val inkColor        = YiColors.Ink.toArgb()
    private val inkSoftColor    = YiColors.InkSoft.toArgb()
    private val inkFaintColor   = YiColors.InkFaint.toArgb()
    private val vermilionColor  = YiColors.Vermilion.toArgb()
    private val vermilionDeepColor = YiColors.VermilionDeep.toArgb()
    private val ropeColor       = YiColors.Rope.toArgb()

    private val bgPaint = Paint().apply { color = paperColor }
    private val darkBgPaint = Paint().apply { color = Color.parseColor("#100C08") }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = this@TalismanRenderer.typeface
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    /**
     * 主渲染入口
     * @param canvas 目标画布（壁纸画布）
     * @param sign 今日签
     * @param w 画布宽（像素）
     * @param h 画布高（像素）
     * @param swayDeg 当前摆动角度（-1 ~ 1 度）
     */
    fun draw(
        canvas: Canvas,
        sign: DailySign,
        w: Int,
        h: Int,
        swayDeg: Float = 0f,
    ) {
        // 深色背景 + 纸质渐晕
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), darkBgPaint)

        val slipW = w * 0.62f
        val slipH = h * 0.42f
        val slipLeft = (w - slipW) / 2f
        val slipTop = h * 0.32f

        // 顶部系统时间预留区不画东西

        // 绘制悬挂绳
        drawRope(canvas, w / 2f, slipTop - 60f, slipTop, slipW / 2f * 0.05f)

        canvas.save()
        canvas.rotate(swayDeg, w / 2f, slipTop)

        // 纸边（外深内浅）
        val outerRect = RectF(slipLeft - 4f, slipTop - 4f, slipLeft + slipW + 4f, slipTop + slipH + 4f)
        val innerRect = RectF(slipLeft, slipTop, slipLeft + slipW, slipTop + slipH)
        fillPaint.color = paperDeepColor
        canvas.drawRect(outerRect, fillPaint)
        fillPaint.color = paperColor
        canvas.drawRect(innerRect, fillPaint)
        strokePaint.color = paperEdgeColor
        strokePaint.strokeWidth = 2f
        canvas.drawRect(innerRect, strokePaint)

        // 挂孔
        val holeCx = slipLeft + slipW / 2f
        val holeY = slipTop + 20f
        fillPaint.color = paperShadowColor
        canvas.drawCircle(holeCx - 12f, holeY, 4f, fillPaint)
        canvas.drawCircle(holeCx + 12f, holeY, 4f, fillPaint)

        // 主体 4 列：忌 宜 flag 干支（左→右）
        val bodyTop = slipTop + 42f
        val bodyBottom = slipTop + slipH - 130f
        val padX = 18f
        val colWidth = (slipW - padX * 2f) / 4f

        // 忌
        drawColumn(
            canvas,
            slipLeft + padX + colWidth * 0.5f,
            bodyTop,
            bodyBottom,
            tag = "忌",
            lines = sign.ji,
            isJi = true,
        )
        // 宜
        drawColumn(
            canvas,
            slipLeft + padX + colWidth * 1.5f,
            bodyTop,
            bodyBottom,
            tag = "宜",
            lines = sign.yi,
            isJi = false,
        )
        // flag（今日 · 手写）
        drawFlagColumn(
            canvas,
            slipLeft + padX + colWidth * 2.5f,
            bodyTop,
            sign.flag,
        )
        // 干支
        drawGanzhiColumn(
            canvas,
            slipLeft + padX + colWidth * 3.5f,
            bodyTop,
            sign.gan,
            sign.zhi,
        )

        // 时辰行
        drawTimeRow(canvas, sign, slipLeft + 20f, slipTop + slipH - 78f, slipW - 40f)

        // 落款印
        drawSeal(canvas, sign.gan + sign.zhi, slipLeft + slipW / 2f, slipTop + slipH - 30f, 42f)

        canvas.restore()

        // 顶部系统时间提示（浅色）
        drawSystemHint(canvas, w, h * 0.16f)
    }

    private fun drawRope(canvas: Canvas, cx: Float, topY: Float, bottomY: Float, spread: Float) {
        strokePaint.color = ropeColor
        strokePaint.strokeWidth = 3f
        val path = android.graphics.Path().apply {
            moveTo(cx - 1f, topY)
            quadTo(cx - spread * 0.3f, (topY + bottomY) / 2f, cx - spread, bottomY)
        }
        canvas.drawPath(path, strokePaint)
        val path2 = android.graphics.Path().apply {
            moveTo(cx + 1f, topY)
            quadTo(cx + spread * 0.3f, (topY + bottomY) / 2f, cx + spread, bottomY)
        }
        canvas.drawPath(path2, strokePaint)
    }

    private fun drawColumn(
        canvas: Canvas,
        cx: Float,
        top: Float,
        bottom: Float,
        tag: String,
        lines: List<String>,
        isJi: Boolean,
    ) {
        val color = if (isJi) vermilionDeepColor else inkColor

        // 顶部小印章
        drawSeal(canvas, tag, cx, top + 14f, 28f)

        // 3 列竖排文字（右起）
        val startY = top + 48f
        val fontSize = 22f
        val lineHeight = fontSize * 1.6f
        val colSpacing = 30f

        lines.reversed().forEachIndexed { colIdx, line ->
            val x = cx + (lines.size - 1) * colSpacing / 2f - colIdx * colSpacing
            textPaint.color = color
            textPaint.textSize = fontSize
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = typeface
            line.forEachIndexed { charIdx, ch ->
                val y = startY + charIdx * lineHeight + fontSize
                if (y < bottom) {
                    canvas.drawText(ch.toString(), x, y, textPaint)
                }
            }
        }
    }

    private fun drawFlagColumn(canvas: Canvas, cx: Float, top: Float, flag: String) {
        // "今日" 小字
        textPaint.color = inkFaintColor
        textPaint.textSize = 16f
        textPaint.textAlign = Paint.Align.CENTER
        val prefixLineHeight = 18f
        "今日".forEachIndexed { i, ch ->
            canvas.drawText(ch.toString(), cx, top + 20f + i * prefixLineHeight, textPaint)
        }

        // flag 名（大字，朱砂）
        textPaint.color = vermilionColor
        textPaint.textSize = 38f
        val nameStartY = top + 78f
        val nameLineHeight = 46f
        flag.forEachIndexed { i, ch ->
            canvas.drawText(ch.toString(), cx, nameStartY + i * nameLineHeight, textPaint)
        }
    }

    private fun drawGanzhiColumn(canvas: Canvas, cx: Float, top: Float, gan: String, zhi: String) {
        textPaint.color = inkColor
        textPaint.textSize = 62f
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(gan, cx, top + 60f, textPaint)
        canvas.drawText(zhi, cx, top + 140f, textPaint)
    }

    private fun drawTimeRow(canvas: Canvas, sign: DailySign, left: Float, y: Float, width: Float) {
        // 上下虚线
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paperShadowColor
            strokeWidth = 1f
            style = Paint.Style.STROKE
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(4f, 4f), 0f)
        }
        canvas.drawLine(left, y - 4f, left + width, y - 4f, dashPaint)
        canvas.drawLine(left, y + 30f, left + width, y + 30f, dashPaint)

        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = 18f

        // 吉
        textPaint.color = inkFaintColor
        canvas.drawText("吉", left + 8f, y + 20f, textPaint)
        textPaint.color = inkSoftColor
        canvas.drawText(sign.luckyHour, left + 32f, y + 20f, textPaint)

        // 分隔线
        strokePaint.color = paperShadowColor
        strokePaint.strokeWidth = 1f
        val mid = left + width / 2f
        canvas.drawLine(mid, y + 4f, mid, y + 22f, strokePaint)

        // 凶
        textPaint.color = vermilionColor
        canvas.drawText("凶", mid + 8f, y + 20f, textPaint)
        textPaint.color = vermilionDeepColor
        canvas.drawText(sign.unluckyHour, mid + 32f, y + 20f, textPaint)
    }

    private fun drawSeal(canvas: Canvas, text: String, cx: Float, cy: Float, size: Float) {
        canvas.save()
        canvas.rotate(-4f, cx, cy)
        // 朱砂底
        val rect = RectF(cx - size / 2f, cy - size / 2f, cx + size / 2f, cy + size / 2f)
        fillPaint.color = vermilionColor
        canvas.drawRoundRect(rect, 2f, 2f, fillPaint)
        // 内框（更深）
        strokePaint.color = vermilionDeepColor
        strokePaint.strokeWidth = 1.5f
        canvas.drawRoundRect(rect, 2f, 2f, strokePaint)
        // 文字（白色）
        textPaint.color = paperColor
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = size * (if (text.length > 1) 0.36f else 0.55f)
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, cx, baseline, textPaint)
        canvas.restore()
    }

    private fun drawSystemHint(canvas: Canvas, w: Int, y: Float) {
        textPaint.color = Color.parseColor("#F2ECDA")
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = 30f
        canvas.drawText("宜", w / 2f, y, textPaint)
    }

}

/** Compose Color → Android ARGB Int */
private fun androidx.compose.ui.graphics.Color.toArgb(): Int =
    android.graphics.Color.argb(
        (this.alpha * 255).toInt(),
        (this.red * 255).toInt(),
        (this.green * 255).toInt(),
        (this.blue * 255).toInt(),
    )
