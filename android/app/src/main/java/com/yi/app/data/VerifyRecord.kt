package com.yi.app.data

import kotlinx.serialization.Serializable

/**
 * 引用某条宜/忌
 */
@Serializable
data class PickRef(
    val kind: String,   // "yi" | "ji"
    val index: Int,
    val text: String,
)

/**
 * 验签记录（点选式：最准 + 最扯可选）
 */
@Serializable
data class VerifyRecord(
    val dateKey: String,
    val mostAccurate: PickRef? = null,
    val mostAbsurd: PickRef? = null,
    val verifiedAt: Long,
)
