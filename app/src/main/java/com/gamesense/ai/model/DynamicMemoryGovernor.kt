package com.gamesense.ai.model

import android.app.ActivityManager
import android.content.Context
import android.os.Process
import java.io.File

data class RamStatus(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val isLowMemory: Boolean,
    val thresholdMb: Long,
    val recommendedMaxModelSizeMb: Long
)

class DynamicMemoryGovernor(private val context: Context) {

    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    fun getLiveRamStatus(): RamStatus {
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalMb = memoryInfo.totalMem / (1024 * 1024)
        val availMb = memoryInfo.availMem / (1024 * 1024)
        val threshMb = memoryInfo.threshold / (1024 * 1024)

        // Alokasi aman untuk model: maks 60% dari sisa RAM bebas agar game tetap lancar
        val safeBudgetMb = (availMb * 0.60).toLong()

        return RamStatus(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            isLowMemory = memoryInfo.lowMemory,
            thresholdMb = threshMb,
            recommendedMaxModelSizeMb = safeBudgetMb
        )
    }

    fun optimizeForHeavyModel(modelFile: File): Boolean {
        val status = getLiveRamStatus()
        val modelSizeMb = modelFile.length() / (1024 * 1024)

        // Panggil Garbage Collection sistem untuk membebaskan heap sebelum load model besar
        System.gc()

        return if (status.availableRamMb < modelSizeMb + 150) {
            // RAM terlalu mepet, aktifkan mode low-memory guard
            false
        } else {
            true
        }
    }

    fun releaseMemory() {
        System.gc()
    }
}
