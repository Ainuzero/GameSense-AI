package com.gamesense.ai.model

class FastIntentEngine : GameAiAssistant {

    override fun processEvent(event: GameEvent): AssistantResponse {
        return when (event.gameType) {
            GameType.DRONEFLAME -> handleDroneFlamesEvent(event)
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
            if (q.contains("baca layar") || q.contains("apa yang ada di layar") || q.contains("analisa") || q.contains("lihat layar") || q.contains("cek layar") || q.contains("tanya")) {
                val preview = screenContextText.take(120).replace("\n", " ")
                return AssistantResponse(
                    spokenMessage = "Analisis layar DroneFlames: $preview",
                    logText = "[Full-Screen Tactical Vision]: $screenContextText",
                    priority = Priority.HIGH,
                    actionableSuggestion = "Fokus amankan base core dan pantau pergerakan unit drone musuh."
                )
            }
        }

        return when (currentGame) {
            GameType.DRONEFLAME -> handleDroneFlamesVoice(q, screenContextText)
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

    // DroneFlames (Real-Time Strategy / Godot Engine) Handlers
    private fun handleDroneFlamesEvent(event: GameEvent): AssistantResponse {
        val text = event.rawText.lowercase()
        return when {
            text.contains("base") || text.contains("core") || text.contains("attack") || text.contains("diserang") -> {
                AssistantResponse("Waspada, Base Core DroneFlames sedang diserang!", "[DroneFlames Alert] Base Core Under Attack", Priority.CRITICAL)
            }
            text.contains("energy") || text.contains("metal") || text.contains("resource") || text.contains("low") -> {
                AssistantResponse("Peringatan, cadangan energi atau metal menipis!", "[DroneFlames Resource] Energy/Metal Critical", Priority.HIGH)
            }
            text.contains("wave") || text.contains("swarm") || text.contains("spawn") -> {
                AssistantResponse("Gelombang swarm drone musuh mendekat!", "[DroneFlames Swarm] Musuh mendekati perimeter pertahanan", Priority.HIGH)
            }
            text.contains("turret") || text.contains("factory") || text.contains("upgrade") -> {
                AssistantResponse("Upgrade struktur DroneFlames selesai.", "[DroneFlames Build] Struktur berhasil ditingkatkan", Priority.NORMAL)
            }
            else -> AssistantResponse("Status medan DroneFlames diperbarui", "[DroneFlames Log] " + event.rawText, Priority.NORMAL)
        }
    }

    private fun handleDroneFlamesVoice(query: String, screenText: String): AssistantResponse {
        return when {
            query.contains("strategi") || query.contains("saran") || query.contains("apa yang harus") -> {
                AssistantResponse(
                    "Prioritaskan bangun generator energi, amankan ekstraktor metal, dan perkuat turret pertahanan anti-swarm di perbatasan base.",
                    "[DroneFlames Strategy] Rekomendasi pembangunan RTS dan pertahanan perimeter",
                    Priority.HIGH
                )
            }
            query.contains("musuh") || query.contains("serangan") || query.contains("posisi") -> {
                val detail = if (screenText.isNotBlank()) "Unit musuh terdeteksi di koordinat visual layar." else "Periksa minimap dan sektor terluar base."
                AssistantResponse("Peringatan ancaman musuh. $detail Kirim drone tempur untuk bertahan.", "[DroneFlames Defense] Mobilisasi unit drone pertahanan", Priority.HIGH)
            }
            query.contains("sumber daya") || query.contains("metal") || query.contains("energi") -> {
                AssistantResponse("Pastikan rasio produksi energi lebih tinggi dari konsumsi pabrik drone.", "[DroneFlames Economy] Evaluasi ekonomi sumber daya")
            }
            query.contains("serang") || query.contains("rush") || query.contains("counter") -> {
                AssistantResponse("Kumpulkan swarm drone minimal dua puluh unit sebelum melakukan serangan balik ke markas lawan.", "[DroneFlames Offensive] Perintah formasi penyerangan")
            }
            else -> AssistantResponse("Taktik RTS DroneFlames dicatat: $query", "[DroneFlames RTS]: $query")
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
