package com.yi.app.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

/**
 * 字体族
 *
 * MVP 版:直接用系统 Serif(保证零依赖编译)
 * 增强版:把霞鹜文楷 TTF 放到 assets/fonts/LXGWWenKai-Regular.ttf 后,
 *        Compose UI 与壁纸 Canvas 都会自动使用它(通过 androidTypeface())
 *
 * 说明:
 *   - Compose Text 目前使用 FontFamily.Serif(简单可靠)
 *   - Canvas 绘制(壁纸)使用 androidTypeface(),会优先加载 assets 里的 TTF
 *   - 后续升级 Compose 字体,把 Serif 改成 FontFamily(loadedTypeface) 即可
 */
object YiFonts {
    private var custom: Typeface? = null

    fun init(context: Context) {
        custom = runCatching {
            Typeface.createFromAsset(context.assets, "fonts/LXGWWenKai-Regular.ttf")
        }.getOrNull()
    }

    /** Compose UI 用 */
    val Serif: FontFamily = FontFamily.Serif
    val Hand: FontFamily = FontFamily.Serif
    val Seal: FontFamily = FontFamily.Serif

    /** Canvas(壁纸) 用 · 优先加载 assets 里的 LXGW,否则降级到系统 Serif */
    fun androidTypeface(): Typeface = custom ?: Typeface.SERIF
}
