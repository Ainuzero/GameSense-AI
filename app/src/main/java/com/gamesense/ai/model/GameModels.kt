package com.gamesense.ai.model

data class GameEvent(
    val gameType: GameType,
    val eventType: EventType,
    val rawText: String,
    val payload: Map<String, String> = emptyMap(),
    val timestampMs: Long = System.currentTimeMillis()
)

enum class GameType(val displayName: String) {
    DRONEFLAME("Droneflame"),
    ARENA_BREAKOUT("Arena Breakout"),
    MOBILE_LEGENDS("Mobile Legends"),
    GOLDEN_SPATULA("Golden Spatula"),
    PUBG_MOBILE("PUBG Mobile"),
    GENERIC_GAME("Semua Game")
}

enum class EventType {
    DRONE_THREAT_DETECTED,
    FULLSCREEN_TACTICAL_QA,
    SAFE_BREACHED,
    ALARM_TRIGGERED,
    OBJECTIVE_TIMER,
    SPELL_COOLDOWN,
    ITEM_RECIPE_QUERY,
    ZONE_WARNING,
    ECONOMY_ALERT,
    GENERAL_LOG
}

data class AssistantResponse(
    val spokenMessage: String,
    val logText: String,
    val priority: Priority = Priority.NORMAL,
    val actionableSuggestion: String = ""
)

enum class Priority {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL
}

interface GameAiAssistant {
    fun processEvent(event: GameEvent): AssistantResponse
    fun processVoiceQuery(query: String, currentGame: GameType, screenContextText: String = ""): AssistantResponse
}
