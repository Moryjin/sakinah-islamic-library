package com.app.sakinah

import com.app.sakinah.core.model.BookmarkItem
import com.app.sakinah.core.model.ReadingSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SakinahBackupSnapshot(
    val version: Int = 1,
    val exportedAtMs: Long = System.currentTimeMillis(),
    val settings: ReadingSettings = ReadingSettings(),
    val bookmarks: List<BookmarkItem> = emptyList(),
)

object SakinahBackupEngine {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun encode(settings: ReadingSettings, bookmarks: List<BookmarkItem>): String =
        json.encodeToString(
            SakinahBackupSnapshot(
                version = 1,
                exportedAtMs = System.currentTimeMillis(),
                settings = settings,
                bookmarks = bookmarks,
            ),
        )

    fun decode(rawJson: String): Result<SakinahBackupSnapshot> = runCatching {
        val parsed = json.decodeFromString<SakinahBackupSnapshot>(rawJson.trim())
        require(parsed.version in 1..10) { "إصدار ملف النسخة الاحتياطية غير مدعوم" }
        parsed
    }
}
