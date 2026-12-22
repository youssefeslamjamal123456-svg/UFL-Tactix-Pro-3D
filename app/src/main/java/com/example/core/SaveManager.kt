package com.example.core

import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.example.model.GameState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File

data class DiskSpaceInfo(
    val freeGb: Double,
    val totalGb: Double
)

class SaveManager(private val context: Context) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(GameState::class.java)
    private val saveFile: File
        get() = File(context.filesDir, "ufl_tactix_pro_save_v1.json")

    fun saveAuto(state: GameState): Boolean {
        return runCatching {
            val json = adapter.toJson(state)
            val tmp = File(context.filesDir, "ufl_tactix_pro_save_v1.tmp")
            tmp.writeText(json)
            if (saveFile.exists()) saveFile.delete()
            tmp.renameTo(saveFile)
        }.getOrDefault(false)
    }

    fun loadAuto(): GameState? {
        return runCatching {
            if (!saveFile.exists()) return null
            val text = saveFile.readText()
            if (text.isBlank()) return null
            adapter.fromJson(text)
        }.getOrNull()
    }

    fun exportJson(state: GameState): String = runCatching {
        adapter.indent("  ").toJson(state)
    }.getOrDefault("")

    fun importJson(json: String): GameState? = runCatching {
        adapter.fromJson(json)
    }.getOrNull()

    fun getDeviceDiskSpace(): DiskSpaceInfo {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val free = (stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
            val total = (stat.blockCountLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
            DiskSpaceInfo(freeGb = free.coerceAtLeast(0.5), totalGb = total.coerceAtLeast(8.0))
        }.getOrDefault(DiskSpaceInfo(freeGb = 42.5, totalGb = 256.0))
    }
}
