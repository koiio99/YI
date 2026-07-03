package com.yi.app.wallpaper

import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.yi.app.data.DailySign
import com.yi.app.data.SignGenerator
import java.util.Calendar
import java.util.Date
import kotlin.math.sin

/**
 * Live Wallpaper 服务
 * - 显示当日签
 * - 每 60 秒重绘一次（做绳子微摆 + 判断跨天更新）
 * - 用户点亮屏幕时立即刷新
 */
class YiWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = YiEngine()

    inner class YiEngine : Engine() {
        private lateinit var renderer: TalismanRenderer
        private var currentSign: DailySign = SignGenerator.today()
        private var currentDateKey: String = currentSign.dateKey

        private val handler = Handler(Looper.getMainLooper())
        private var visible = false

        // 摆动状态
        private var swayStart = System.currentTimeMillis()

        private val tick = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    handler.postDelayed(this, 60_000L) // 每分钟一次
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            renderer = TalismanRenderer(this@YiWallpaperService)
        }

        override fun onVisibilityChanged(v: Boolean) {
            visible = v
            if (v) {
                // 唤醒时立即检查跨天
                checkCrossDay()
                drawFrame()
                handler.post(tick)
            } else {
                handler.removeCallbacks(tick)
            }
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder?, format: Int, width: Int, height: Int,
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }

        override fun onDestroy() {
            super.onDestroy()
            handler.removeCallbacks(tick)
        }

        private fun checkCrossDay() {
            val nowKey = SignGenerator.toDateKey(Date())
            if (nowKey != currentDateKey) {
                currentSign = SignGenerator.today()
                currentDateKey = nowKey
                swayStart = System.currentTimeMillis()
            }
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                canvas?.let {
                    val elapsed = (System.currentTimeMillis() - swayStart) / 1000.0
                    // 每 8 秒一个来回，振幅 0.6 度
                    val sway = (sin(elapsed * Math.PI / 4) * 0.6).toFloat()
                    renderer.draw(
                        canvas = it,
                        sign = currentSign,
                        w = it.width,
                        h = it.height,
                        swayDeg = sway,
                    )
                }
            } catch (e: Exception) {
                // 忽略
            } finally {
                canvas?.let { holder.unlockCanvasAndPost(it) }
            }
        }
    }
}
