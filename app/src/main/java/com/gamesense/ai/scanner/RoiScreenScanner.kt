package com.gamesense.ai.scanner

import android.graphics.Bitmap
import android.graphics.Rect
import com.gamesense.ai.model.EventType
import com.gamesense.ai.model.GameEvent
import com.gamesense.ai.model.GameType

class RoiScreenScanner(
    private val onEventDetected: (GameEvent) -> Unit
) {

    fun getScanRegion(screenWidth: Int, screenHeight: Int, gameType: GameType): Rect {
        return when (gameType) {
            GameType.ARENA_BREAKOUT -> {
                // Notifikasi speaker/brankas berada di area atas tengah layar
                val top = (screenHeight * 0.08).toInt()
                val bottom = (screenHeight * 0.20).toInt()
                val left = (screenWidth * 0.25).toInt()
                val right = (screenWidth * 0.75).toInt()
                Rect(left, top, right, bottom)
            }
            GameType.MOBILE_LEGENDS -> {
                // Killfeed & pengumuman lord di area tengah atas
                val top = (screenHeight * 0.12).toInt()
                val bottom = (screenHeight * 0.25).toInt()
                val left = (screenWidth * 0.30).toInt()
                val right = (screenWidth * 0.70).toInt()
                Rect(left, top, right, bottom)
            }
            GameType.PUBG_MOBILE -> {
                // Area killfeed di kanan atas
                val top = (screenHeight * 0.05).toInt()
                val bottom = (screenHeight * 0.18).toInt()
                val left = (screenWidth * 0.55).toInt()
                val right = (screenWidth * 0.95).toInt()
                Rect(left, top, right, bottom)
            }
            else -> Rect(0, 0, screenWidth, (screenHeight * 0.25).toInt())
        }
    }

    fun cropRegion(sourceBitmap: Bitmap, region: Rect): Bitmap {
        val safeLeft = region.left.coerceIn(0, sourceBitmap.width - 1)
        val safeTop = region.top.coerceIn(0, sourceBitmap.height - 1)
        val safeWidth = region.width().coerceIn(1, sourceBitmap.width - safeLeft)
        val safeHeight = region.height().coerceIn(1, sourceBitmap.height - safeTop)
        return Bitmap.createBitmap(sourceBitmap, safeLeft, safeTop, safeWidth, safeHeight)
    }

    fun analyzeOcrText(recognizedText: String, currentGame: GameType) {
        val lower = recognizedText.lowercase()
        if (lower.isBlank()) return

        if (lower.contains("brankas") || lower.contains("gudang senjata") || lower.contains("alarm")) {
            onEventDetected(
                GameEvent(
                    gameType = currentGame,
                    eventType = EventType.SAFE_BREACHED,
                    rawText = recognizedText
                )
            )
        } else if (lower.contains("slain") || lower.contains("lord") || lower.contains("turtle")) {
            onEventDetected(
                GameEvent(
                    gameType = currentGame,
                    eventType = EventType.OBJECTIVE_TIMER,
                    rawText = recognizedText
                )
            )
        }
    }
}
