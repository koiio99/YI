package com.yi.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.verifyDataStore by preferencesDataStore(name = "yi_verify")

/**
 * 验签本地存储
 * key: verify:YYYY-MM-DD  →  JSON of VerifyRecord
 */
class VerifyStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private fun key(dateKey: String) = stringPreferencesKey("verify:$dateKey")

    suspend fun save(record: VerifyRecord) {
        context.verifyDataStore.edit { prefs ->
            prefs[key(record.dateKey)] = json.encodeToString(record)
        }
    }

    fun observe(dateKey: String): Flow<VerifyRecord?> =
        context.verifyDataStore.data.map { prefs ->
            prefs[key(dateKey)]?.let {
                runCatching { json.decodeFromString<VerifyRecord>(it) }.getOrNull()
            }
        }

    fun observeAll(): Flow<Map<String, VerifyRecord>> =
        context.verifyDataStore.data.map { prefs ->
            prefs.asMap().entries
                .filter { (k, _) -> k.name.startsWith("verify:") }
                .mapNotNull { (k, v) ->
                    val date = k.name.removePrefix("verify:")
                    val record = runCatching {
                        json.decodeFromString<VerifyRecord>(v as String)
                    }.getOrNull()
                    if (record != null) date to record else null
                }
                .toMap()
        }

    /** 同步读取单条（在需要立即返回的地方使用，如 WallpaperService）*/
    suspend fun getOnce(dateKey: String): VerifyRecord? {
        var result: VerifyRecord? = null
        context.verifyDataStore.data.collect { prefs ->
            result = prefs[key(dateKey)]?.let {
                runCatching { json.decodeFromString<VerifyRecord>(it) }.getOrNull()
            }
            return@collect
        }
        return result
    }
}
