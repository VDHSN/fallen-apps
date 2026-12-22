package com.vdhsn.saff.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemEvalExportService(private val context: Context) : EvalExportService {
    override suspend fun copy(json: String) = runCatching {
        context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Saffron eval", json))
    }.isSuccess

    /** Needs MediaStore.Downloads (API 29); older phones can only copy. */
    override suspend fun save(name: String, json: String) = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && withContext(Dispatchers.IO) {
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
            }
            val uri = checkNotNull(context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
            checkNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(json.toByteArray()) }
        }.isSuccess
    }
}
