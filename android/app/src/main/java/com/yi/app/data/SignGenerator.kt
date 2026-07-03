package com.yi.app.data

import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 签生成规则引擎
 * 关键：与 Web 端 src/utils/date.ts + sign.ts 保持"完全一致"
 * 同一天的签在 Web/Android 必须相同（同种子 → 同 mulberry32 → 同结果）
 */

data class DailySign(
    val dateKey: String,
    val gan: String,
    val zhi: String,
    val flag: String,
    val yi: List<String>,
    val ji: List<String>,
    val luckyHour: String,
    val unluckyHour: String,
)

object SignGenerator {

    private val TIAN_GAN = listOf("甲","乙","丙","丁","戊","己","庚","辛","壬","癸")
    private val DI_ZHI  = listOf("子","丑","寅","卯","辰","巳","午","未","申","酉","戌","亥")

    // 基准日：1900-01-31（甲辰日）
    private val BASE_MILLIS: Long by lazy {
        Calendar.getInstance().apply {
            clear()
            set(1900, Calendar.JANUARY, 31)
        }.timeInMillis
    }
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun getGanzhi(date: Date): Pair<String, String> {
        val d = (date.time - BASE_MILLIS) / DAY_MS
        val ganIdx = ((d % 10 + 10) % 10).toInt()
        val zhiIdx = (((d + 4) % 12 + 12) % 12).toInt()
        return TIAN_GAN[ganIdx] to DI_ZHI[zhiIdx]
    }

    fun toDateKey(date: Date): String {
        val c = Calendar.getInstance().apply { time = date }
        return "%04d-%02d-%02d".format(
            Locale.US,
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fromDateKey(key: String): Date {
        val parts = key.split("-").map { it.toInt() }
        return Calendar.getInstance().apply {
            clear()
            set(parts[0], parts[1] - 1, parts[2])
        }.time
    }

    private fun getDaySeed(date: Date): Int {
        val c = Calendar.getInstance().apply { time = date }
        return c.get(Calendar.YEAR) * 10000 +
                (c.get(Calendar.MONTH) + 1) * 100 +
                c.get(Calendar.DAY_OF_MONTH)
    }

    /**
     * mulberry32 稳定伪随机
     * 与前端算法逐位一致：Kotlin 用 UInt/Int bit 运算模拟无符号
     */
    private fun seededRandom(seed: Int): () -> Double {
        var s: UInt = seed.toUInt()
        return {
            s = (s + 0x6D2B79F5u)
            var t: UInt = s
            t = ((t xor (t shr 15)) * (t or 1u))
            t = t xor (t + ((t xor (t shr 7)) * (t or 61u)))
            ((t xor (t shr 14)).toDouble()) / 4294967296.0
        }
    }

    private fun <T> pickN(arr: List<T>, n: Int, rand: () -> Double): List<T> {
        val copy = arr.toMutableList()
        val result = mutableListOf<T>()
        var i = 0
        while (i < n && copy.isNotEmpty()) {
            val idx = (rand() * copy.size).toInt()
            result.add(copy.removeAt(idx))
            i++
        }
        return result
    }

    private fun <T> pickOne(arr: List<T>, rand: () -> Double): T {
        return arr[(rand() * arr.size).toInt()]
    }

    fun generate(date: Date): DailySign {
        val seed = getDaySeed(date)
        val rand = seededRandom(seed)
        val (gan, zhi) = getGanzhi(date)
        return DailySign(
            dateKey = toDateKey(date),
            gan = gan,
            zhi = zhi,
            flag = pickOne(Lexicon.FLAGS, rand),
            yi = pickN(Lexicon.YI, 3, rand),
            ji = pickN(Lexicon.JI, 3, rand),
            luckyHour = pickOne(Lexicon.LUCKY_HOURS, rand),
            unluckyHour = pickOne(Lexicon.UNLUCKY_HOURS, rand),
        )
    }

    fun today(): DailySign = generate(Date())
}
