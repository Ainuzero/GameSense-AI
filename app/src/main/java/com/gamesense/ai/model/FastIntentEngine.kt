package com.gamesense.ai.model

class FastIntentEngine : GameAiAssistant {

    override fun processEvent(event: GameEvent): AssistantResponse {
        return when (event.gameType) {
            GameType.DRONEFLAME -> handleDroneflameEvent(event)
            GameType.ARENA_BREAKOUT -> handleArenaBreakoutEvent(event)
            GameType.MOBILE_LEGENDS -> handleMlbbEvent(event)
            GameType.GOLDEN_SPATULA -> handleGoldenSpatulaEvent(event)
            GameType.PUBG_MOBILE -> handlePubgEvent(event)
            GameType.GENERIC_GAME -> AssistantResponse("Event game terdeteksi", event.rawText, Priority.LOW)
        }
    }

    override fun processVoiceQuery(query: String, currentGame: GameType, screenContextText: String): AssistantResponse {
        val q = query.lowercase().trim()

        if (screenContextText.isNotBlank()) {
            if (q.contains("baca layar") || q.contains("apa yang ada di layar") || q.contains("analisa layar") || q.contains("lihat layar")) {
                val preview = screenContextText.take(120).replace("\n", " ")
                return AssistantResponse(
                    spokenMessage = "Di layar terdeteksi: $preview",
                    logText = "[Full-Screen OCR]: $screenContextText",
                    priority = Priority.HIGH,
                    actionableSuggestion = "Gunakan informasi teks untuk mengambil keputusan taktis."
                )
            }
        }

        return when (currentGame) {
            GameType.DRONEFLAME -> handleDroneflameVoice(q, screenContextText)
            GameType.ARENA_BREAKOUT -> handleArenaBreakoutVoice(q)
            GameType.MOBILE_LEGENDS -> handleMlbbVoice(q)
            GameType.GOLDEN_SPATULA -> handleGoldenSpatulaVoice(q)
            GameType.PUBG_MOBILE -> handlePubgVoice(q)
            GameType.GENERIC_GAME -> AssistantResponse(
                spokenMessage = "Perintah diterima: $query",
                logText = "[Voice Command]: $query",
                priority = Priority.NORMAL
            )
        }
    }

    private fun handleDroneflameEvent(event: GameEvent): AssistantResponse {
        val text = event.rawText.lowercase()
        return when {
            text.contains("flame") || text.contains("fuel") || text.contains("bakar") -> {
                AssistantResponse("Peringatan, bahan bakar api kritis!", "[Droneflame] Level api/fuel menurun tajam", Priority.HIGH)
            }
            text.contains("missile") || text.contains("rudal") || text.contains("danger") -> {
                AssistantResponse("Awas rudal anti-drone terkunci!", "[Droneflame] Deteksi rudal musuh mendekat", Priority.CRITICAL)
            }
            else -> AssistantResponse("Status drone diperbarui", "[Droneflame] " + event.rawText, Priority.NORMAL)
        }
    }

    private fun handleDroneflameVoice(query: String, screenText: String): AssistantResponse {
        return when {
            query.contains("darurat") || query.contains("kabur") -> {
                AssistantResponse("Nyalakan afterburner dan lakukan rotasi manuver cepat!", "[Droneflame Command] Perintah manuver darurat", Priority.HIGH)
            }
            query.contains("musuh") || query.contains("target") -> {
                val targetInfo = if (screenText.isNotBlank()) "Target di area layar terdeteksi." else "Pantau koordinat radar depan."
                AssistantResponse("Kunci target terdekat. $targetInfo", "[Droneflame Command] Target scanning", Priority.NORMAL)
            }
            else -> AssistantResponse("Droneflame taktis aktif. Komando: $query", "[Droneflame Log]: $query")
        }
    }

    private fun handleArenaBreakoutEvent(event: GameEvent): AssistantResponse {
        val text = event.rawText.lowercase()
        return when {
            text.contains("brankas") || text.contains("safe") || text.contains("bobol") -> {
                AssistantResponse("Waspada, brankas gudang senjata baru saja dijebol!", "[Arena Breakout Alert] Brankas Gudang Bobol", Priority.HIGH)
            }
            text.contains("alarm") || text.contains("gedung senjata") -> {
                AssistantResponse("Alarm berbunyi di gudang senjata, ada rotasi musuh!", "[Arena Breakout Alert] Alarm Gedung Senjata Aktif", Priority.HIGH)
            }
            else -> AssistantResponse("Log taktis dicatat", "[Arena Breakout] " + event.rawText, Priority.NORMAL)
        }
    }

    private fun handleArenaBreakoutVoice(query: String): AssistantResponse {
        return when {
            query.contains("brankas") -> AssistantResponse("Brankas tercatat dibuka 40 detik lalu.", "[Logbook] Brankas gudang aktif")
            query.contains("musuh") -> AssistantResponse("Posisi musuh terakhir di area Gudang Senjata.", "[Logbook] Posisi musuh dicatat")
            else -> AssistantResponse("Catatan disimpan: $query", "[Voice Log]: $query")
        }
    }

    private fun handleMlbbEvent(event: GameEvent): AssistantResponse {
        return AssistantResponse("Event MLBB terdeteksi", event.rawText, Priority.NORMAL)
    }

    private fun handleMlbbVoice(query: String): AssistantResponse {
        return when {
            query.contains("turtle") || query.contains("kura") -> AssistantResponse("Timer Turtle berjalan. Peringatan 15 detik sebelum muncul.", "[MLBB] Timer Turtle Diaktifkan (2 Menit)")
            query.contains("lord") -> AssistantResponse("Timer Lord berjalan. Bersiap rotasi objektif.", "[MLBB] Timer Lord Diaktifkan (5 Menit)")
            query.contains("flicker") -> AssistantResponse("Flicker musuh digunakan. Cooldown 120 detik tercatat.", "[MLBB Cooldown] Flicker musuh tercatat")
            else -> AssistantResponse("Komando MOBA tercatat: $query", "[MLBB Voice]: $query")
        }
    }

    private fun handleGoldenSpatulaEvent(event: GameEvent): AssistantResponse {
        return AssistantResponse("Info ronde Golden Spatula dicatat", event.rawText, Priority.NORMAL)
    }

    private fun handleGoldenSpatulaVoice(query: String): AssistantResponse {
        return when {
            query.contains("pedang") && query.contains("bow") -> AssistantResponse("Pedang plus Bow menghasilkan Giant Slayer.", "[TFT Guide] B.F. Sword + Recurve Bow = Giant Slayer")
            query.contains("rod") && query.contains("tear") -> AssistantResponse("Large Rod plus Tear menghasilkan Archangel Staff.", "[TFT Guide] Needlessly Large Rod + Tear = Archangel's Staff")
            query.contains("gold") || query.contains("bunga") -> AssistantResponse("Pastikan saldo gold di angka puluhan (10/20/30/40/50) untuk bunga maksimal.", "[Economy] Amankan threshold bunga gold")
            else -> AssistantResponse("Resep atau strategi dicari: $query", "[TFT Guide]: $query")
        }
    }

    private fun handlePubgEvent(event: GameEvent): AssistantResponse {
        return AssistantResponse("Info PUBG tercatat", event.rawText, Priority.NORMAL)
    }

    private fun handlePubgVoice(query: String): AssistantResponse {
        return when {
            query.contains("zona") || query.contains("blue") -> AssistantResponse("Zona biru akan bergerak dalam 30 detik. Segera rotasi ke compound.", "[PUBG Timer] Zona biru mendekat")
            query.contains("airdrop") || query.contains("flare") -> AssistantResponse("Airdrop terpantau, waspadai sniper musuh di ketinggian.", "[PUBG Alert] Airdrop tercatat")
            else -> AssistantResponse("Catatan taktis PUBG: $query", "[PUBG Voice]: $query")
        }
    }
}
