package com.gamesense.ai.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.gamesense.ai.model.FastIntentEngine
import com.gamesense.ai.model.GameAiAssistant
import com.gamesense.ai.model.GameEvent
import com.gamesense.ai.model.GameType
import com.gamesense.ai.voice.VoiceInputManager
import com.gamesense.ai.voice.VoiceOutputSpeaker

class FloatingHudService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var params: WindowManager.LayoutParams? = null

    private lateinit var aiAssistant: GameAiAssistant
    private lateinit var speaker: VoiceOutputSpeaker
    private lateinit var voiceInput: VoiceInputManager

    private var currentGame = GameType.ARENA_BREAKOUT
    private var isExpanded = false

    override fun onCreate() {
        super.onCreate()
        startForeground(1001, createNotification())

        aiAssistant = FastIntentEngine()
        speaker = VoiceOutputSpeaker(this)
        voiceInput = VoiceInputManager(this) { spokenQuery ->
            handleVoiceCommand(spokenQuery)
        }

        setupOverlay()
    }

    private fun setupOverlay() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 16, 24, 16)
            setBackgroundColor(0xCC111827.toInt()) // Semi-transparent dark
        }

        val titleView = TextView(this).apply {
            text = "GameSense AI [PTT]"
            setTextColor(0xFF10B981.toInt()) // Emerald green
            textSize = 12f
        }

        val logView = TextView(this).apply {
            text = "Siap mendengarkan & pantau game"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 11f
        }

        container.addView(titleView)
        container.addView(logView)

        container.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View?, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params!!.x
                        initialY = params!!.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params!!.x = initialX + (event.rawX - initialTouchX).toInt()
                        params!!.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(floatingView, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        val diffX = Math.abs(event.rawX - initialTouchX)
                        val diffY = Math.abs(event.rawY - initialTouchY)
                        if (diffX < 10 && diffY < 10) {
                            // Tap event: toggle voice input (Push to Talk)
                            voiceInput.startListening()
                            speaker.speak("Mendengarkan")
                        }
                        return true
                    }
                }
                return false
            }
        })

        floatingView = container
        windowManager?.addView(floatingView, params)
    }

    private fun handleVoiceCommand(query: String) {
        val response = aiAssistant.processVoiceQuery(query, currentGame)
        if (response.spokenMessage.isNotBlank()) {
            speaker.speak(response.spokenMessage)
        }
    }

    fun onGameEventReceived(event: GameEvent) {
        val response = aiAssistant.processEvent(event)
        if (response.spokenMessage.isNotBlank()) {
            speaker.speak(response.spokenMessage)
        }
    }

    private fun createNotification(): Notification {
        val channelId = "gamesense_overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "GameSense AI Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("GameSense AI Aktif")
            .setContentText("Jendela melayang siap mendampingi permainan")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (floatingView != null) {
            windowManager?.removeView(floatingView)
        }
        speaker.destroy()
        voiceInput.destroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
