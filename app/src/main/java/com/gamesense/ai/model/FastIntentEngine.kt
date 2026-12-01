package com.gamesense.ai.model

class FastIntentEngine : GameAiAssistant {

    private val recipeDb = mapOf(
        "bf sword + bow" to "Giant Slayer",
        "sword + bow" to "Giant Slayer",
        "pedang + bow" to "Giant Slayer",
        "rod + tear" to "Archangel's Staff",
        "tongkat + air mata" to "Archangel's Staff",
        "chain vest + belt" to "Sunfire Cape",
        "armor + belt" to "Sunfire Cape"
    )

    override fun processEvent(event: GameEvent): AssistantResponse {
        return when (event.gameType) {
            GameType.ARENA_BREAKOUT -> {
                val lower = event.rawText.lowercase()
                if (lower.contains("brankas") || lower.contains("safe") || lower.contains("bobol") || lower.contains("jebol")) {
                    AssistantResponse(
                        spokenMessage = "Peringatan, brankas gudang senjata dijebol!",
                        logText = "[Bahaya] Brankas Gudang Senjata Dijebol",
                        priority = Priority.HIGH
                    )
                } else if (lower.contains("alarm")) {
                    AssistantResponse(
                        spokenMessage = "Alarm gedung senjata aktif, ada musuh dekat brankas.",
                        logText = "[Alarm] Aktivitas di Gedung Senjata",
                        priority = Priority.NORMAL
                    )
                } else {
                    AssistantResponse(
                        spokenMessage = "",
                        logText = "[Log] ${event.rawText}",
                        priority = Priority.LOW
                    )
                }
            }
            GameType.MOBILE_LEGENDS -> {
                AssistantResponse(
                    spokenMessage = "Objektif tercatat.",
                    logText = "[MLBB] ${event.rawText}",
                    priority = Priority.NORMAL
                )
            }
            GameType.GOLDEN_SPATULA -> {
                AssistantResponse(
                    spokenMessage = "",
                    logText = "[TFT] ${event.rawText}",
                    priority = Priority.LOW
                )
            }
            GameType.PUBG_MOBILE -> {
                AssistantResponse(
                    spokenMessage = "Zona biru mulai bergerak.",
                    logText = "[PUBG] Zona menyusut",
                    priority = Priority.NORMAL
                )
            }
            GameType.UNKNOWN -> AssistantResponse("", event.rawText, Priority.LOW)
        }
    }

    override fun processVoiceQuery(query: String, currentGame: GameType): AssistantResponse {
        val q = query.lowercase().trim()
        
        if (q.contains("brankas") || q.contains("gudang")) {
            return AssistantResponse(
                spokenMessage = "Status brankas tercatat dibuka 2 menit lalu. Waspada musuh.",
                logText = "[Voice] Tanya status brankas -> Status: Rawan",
                priority = Priority.HIGH
            )
        }

        if (q.contains("turtle") || q.contains("penyu")) {
            return AssistantResponse(
                spokenMessage = "Timer Turtle dimulai. Respawn dalam dua menit.",
                logText = "[Voice] Timer Turtle: 2 Menit",
                priority = Priority.NORMAL
            )
        }

        if (q.contains("lord")) {
            return AssistantResponse(
                spokenMessage = "Timer Lord aktif. Bersiap rotasi.",
                logText = "[Voice] Timer Lord Aktif",
                priority = Priority.NORMAL
            )
        }

        for ((combo, result) in recipeDb) {
            if (q.contains(combo) || combo.split(" + ").all { q.contains(it) }) {
                return AssistantResponse(
                    spokenMessage = "Hasil kombinasinya adalah $result.",
                    logText = "[Resep] $combo -> $result",
                    priority = Priority.NORMAL
                )
            }
        }

        return AssistantResponse(
            spokenMessage = "Catatan suara disimpan.",
            logText = "[Voice Log] $query",
            priority = Priority.LOW
        )
    }
}
