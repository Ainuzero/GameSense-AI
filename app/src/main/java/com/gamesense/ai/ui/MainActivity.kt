package com.gamesense.ai.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.gamesense.ai.model.ModelManager
import com.gamesense.ai.model.RecommendedModel
import com.gamesense.ai.overlay.FloatingHudService
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var modelManager: ModelManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        modelManager = ModelManager(this)

        setContent {
            val cyberDark = darkColorScheme(
                primary = Color(0xFF38BDF8),
                secondary = Color(0xFF818CF8),
                background = Color(0xFF030712),
                surface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFF1E293B),
                onPrimary = Color.Black,
                onBackground = Color(0xFFF8FAFC)
            )

            MaterialTheme(colorScheme = cyberDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val filePickerLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.GetContent()
                    ) { uri: Uri? ->
                        uri?.let {
                            lifecycleScope.launch {
                                val result = modelManager.importLocalModel(it)
                                if (result.isSuccess) {
                                    Toast.makeText(this@MainActivity, "Model lokal berhasil diimpor & dioptimalkan!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this@MainActivity, "Info: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }

                    CyberMainScreen(
                        modelManager = modelManager,
                        onStartOverlay = { checkAndStartOverlay() },
                        onPickModel = { filePickerLauncher.launch("*/*") }
                    )
                }
            }
        }
    }

    private fun checkAndStartOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            Toast.makeText(this, "Izinkan jendela melayang (Draw over other apps)", Toast.LENGTH_LONG).show()
            return
        }

        val serviceIntent = Intent(this, FloatingHudService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        Toast.makeText(this, "GSAI HUD Taktis Diaktifkan!", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun CyberMainScreen(
    modelManager: ModelManager,
    onStartOverlay: () -> Unit,
    onPickModel: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Kontrol & Model", "Daftar 12+ Fitur Game", "RAM Governor")
    val ramStatus = remember { modelManager.memoryGovernor.getLiveRamStatus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF6366F1)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("GSAI", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "GameSense AI",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF38BDF8)
                    )
                }
                Text(
                    text = "Tactical Gaming Assistant & Vision Intelligence",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "RAM: ${ramStatus.availableRamMb} MB Free",
                    fontSize = 10.sp,
                    color = if (ramStatus.isLowMemory) Color(0xFFF43F5E) else Color(0xFF10B981),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF0F172A),
            contentColor = Color(0xFF38BDF8),
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> TabControlAndModels(modelManager, onStartOverlay, onPickModel)
            1 -> TabFeaturesCatalog()
            2 -> TabRamGovernor(modelManager)
        }
    }
}

@Composable
fun TabControlAndModels(
    modelManager: ModelManager,
    onStartOverlay: () -> Unit,
    onPickModel: () -> Unit
) {
    var selectedModelName by remember { mutableStateOf("Bawaan: Fast Intent Engine (Ultra-Ringan)") }
    val modelsWithStatus = remember { modelManager.getRecommendedModelsWithStatus() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onStartOverlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                Text("AKTIFKAN JENDELA MELAYANG (OVERLAY HUD)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Model AI Aktif Saat Ini:", fontSize = 12.sp, color = Color(0xFF94A3B8))
                    Text(selectedModelName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onPickModel,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Text("Impor File Model Lokal (.gguf / .tflite)", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }

        item {
            Text(
                "Katalog Model Hugging Face (Status Unduhan):",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFFE2E8F0)
            )
        }

        items(modelsWithStatus) { model ->
            ModelCardItem(
                model = model,
                isSelected = selectedModelName.contains(model.name.take(15)),
                onSelect = { selectedModelName = model.name }
            )
        }
    }
}

@Composable
fun ModelCardItem(
    model: RecommendedModel,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 0.5.dp,
                color = if (isSelected) Color(0xFF38BDF8) else Color(0xFF334155),
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(model.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (model.isDownloaded) Color(0xFF065F46) else Color(0xFF374151))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (model.isDownloaded) "TERUNDUH" else "BELUM TERUNDUH",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (model.isDownloaded) Color(0xFF34D399) else Color(0xFF9CA3AF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(model.description, fontSize = 11.sp, color = Color(0xFF94A3B8))

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ukuran: ${model.fileSizeMb} MB | RAM Req: ${model.requiredRamMb} MB", fontSize = 10.sp, color = Color(0xFFF59E0B))
                Button(
                    onClick = onSelect,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFF10B981) else Color(0xFF2563EB)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(if (isSelected) "Aktif" else "Pilih", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun TabFeaturesCatalog() {
    val supportedFeatures = listOf(
        Pair("1. DroneFlames - Full-Screen Tactical RTS Vision & Q&A", "Memindai seluruh peta pertempuran RTS Godot Engine: mendeteksi base core, posisi pabrik drone, dan pergerakan swarm unit musuh."),
        Pair("2. DroneFlames - Base Core & Perimeter Breach Alert", "Peringatan audio darurat instan saat Base Core atau tower pertahanan terluar diserbu oleh unit lawan."),
        Pair("3. DroneFlames - Energy & Metal Economy Advisor", "Menghitung rasio konsumsi pabrik terhadap produksi generator energi/ekstraktor metal agar produksi drone tidak macet."),
        Pair("4. DroneFlames - Swarm Wave Early Warning", "Mendeteksi gelombang swarm drone musuh sebelum mencapai batas jarak tembak turret pertahanan."),
        Pair("5. Arena Breakout - Armory & Safe Breach Log", "Mendeteksi secara otomatis teks notifikasi pembobolan brankas gudang senjata dan rotasi alarm gedung."),
        Pair("6. Arena Breakout - Extraction Zone Countdown", "Hitung mundur audio dan notifikasi getar sebelum titik ekstraksi darurat ditutup."),
        Pair("7. Mobile Legends - Objective Voice Stopwatch", "Bicara 'Lord mati' atau 'Turtle mati', AI otomatis menghitung mundur respawn dan memberi peringatan suara 15 detik sebelumnya."),
        Pair("8. Mobile Legends - Enemy Spell Cooldown Tracker", "Tap ikon spell musuh (Flicker/Purify) pada HUD melayang untuk menghitung mundur cooldown secara presisi."),
        Pair("9. Golden Spatula - Voice Recipe Synthesis", "Tanyakan kombinasi item secara lisan (misal 'Pedang sama Bow jadi apa?'), AI membalas suara 'Giant Slayer'."),
        Pair("10. Golden Spatula - Economy & Interest Threshold", "Peringatan batas akumulasi saldo gold (10/20/30/40/50 gold) menjelang ronde belanja berakhir agar bunga gold maksimal."),
        Pair("11. PUBG Mobile - Blue Zone Movement Warning", "Peringatan suara hitung mundur pergerakan zona biru menuju safe zone berikutnya."),
        Pair("12. PUBG Mobile - Airdrop & Sniper Threat Alert", "Mencatat lokasi dan waktu pendaratan airdrop/flare gun dengan peringatan ancaman sniper."),
        Pair("13. Universal - Smart Push-to-Talk (PTT)", "Tombol suara mikrofon lokal di jendela melayang tanpa bentrok dengan open-mic in-game."),
        Pair("14. Universal - Dynamic RAM Auto-Throttle", "Menjamin game tidak crash saat menjalankan model AI besar dengan membatasi beban RAM secara dinamis.")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "Daftar Game & 14 Kemampuan Taktis GameSense AI:",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF38BDF8)
            )
        }
        items(supportedFeatures) { (title, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(desc, fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }
        }
    }
}

@Composable
fun TabRamGovernor(modelManager: ModelManager) {
    val governor = modelManager.memoryGovernor
    var status by remember { mutableStateOf(governor.getLiveRamStatus()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Dynamic Memory Governor & Guard", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF38BDF8))
        Text(
            "Sistem otomatis pengatur alokasi RAM agar model besar (seperti Qwen Coder / 1.5B) dapat beroperasi tanpa memicu crash atau menutup game secara paksa.",
            fontSize = 11.sp,
            color = Color(0xFF94A3B8)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Status Memori Perangkat:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White)
                Text("• Total RAM Fisik: ${status.totalRamMb} MB", fontSize = 11.sp, color = Color(0xFFCBD5E1))
                Text("• Sisa RAM Bebas: ${status.availableRamMb} MB", fontSize = 11.sp, color = Color(0xFF10B981))
                Text("• Batas Aman Model: Maks ${status.recommendedMaxModelSizeMb} MB", fontSize = 11.sp, color = Color(0xFFF59E0B))
                Text("• Status Low-Memory: ${if (status.isLowMemory) "AKTIF (Throttled)" else "NORMAL (Aman)"}", fontSize = 11.sp, color = if (status.isLowMemory) Color.Red else Color.Cyan)
            }
        }

        Button(
            onClick = {
                governor.releaseMemory()
                status = governor.getLiveRamStatus()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
        ) {
            Text("Bersihkan Cache RAM Sekarang", fontSize = 12.sp, color = Color.White)
        }
    }
}
