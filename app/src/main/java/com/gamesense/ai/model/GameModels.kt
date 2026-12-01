package com.gamesense.ai.model

data class GameEvent(
    val gameType: GameType,
    val eventType: EventType,
    val rawText: String,
    val payload: Map<String, String> = emptyMap(),
    val timestampMs: Long = System.currentTimeMillis()
)

enum class GameType {
    ARENA_BREAKOUT,
    MOBILE_LEGENDS,
    GOLDEN_SPATULA,
    PUBG_MOBILE,
    UNKNOWN
}

enum class EventType {
    SAFE_BREACHED,
    ALARM_TRIGGERED,
    OBJECTIVE_TIMER,
    SPELL_COOLDOWN,
    ITEM_RECIPE_QUERY,
    ZONE_WARNING,
    GENERAL_LOG
}

data class AssistantResponse(
    val spokenMessage: String,
    val logText: String,
    val priority: Priority = Priority.NORMAL
)

enum class Priority {
    LOW,
    NORMAL,
    HIGH
}

interface GameAiAssistant {
    fun processEvent(event: GameEvent): AssistantResponse
    fun processVoiceQuery(query: String, currentGame: GameType): AssistantResponse
}
