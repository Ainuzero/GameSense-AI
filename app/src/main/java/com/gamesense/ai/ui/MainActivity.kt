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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.gamesense.ai.model.ModelManager
import com.gamesense.ai.overlay.FloatingHudService
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var modelManager: ModelManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        modelManager = ModelManager(this)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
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
                                    Toast.makeText(this@MainActivity, "Model berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this@MainActivity, "Gagal memuat model: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }

                    MainScreen(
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
        Toast.makeText(this, "GameSense AI Overlay Aktif!", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun MainScreen(
    modelManager: ModelManager,
    onStartOverlay: () -> Unit,
    onPickModel: () -> Unit
) {
    var selectedModelName by remember { mutableStateOf("Bawaan: Fast Intent Engine (Ringan)") }
    val availableModels = remember { modelManager.getActiveModels() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "GameSense AI",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Asisten Taktis Game: Arena Breakout, MLBB, Golden Spatula, PUBG",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onStartOverlay,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Aktifkan Jendela Melayang (Overlay HUD)")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Pilih Model AI Lokal",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Model aktif: $selectedModelName",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onPickModel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Upload Model dari Perangkat (.gguf)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Rekomendasi Model Resmi Hugging Face:",
            style = MaterialTheme.typography.titleSmall
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(modelManager.recommendedModels) { model ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = model.name, style = MaterialTheme.typography.bodyLarge)
                            Text(text = "${model.fileSizeMb} MB", style = MaterialTheme.typography.bodySmall, color = Color.Yellow)
                        }
                        Text(text = model.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { selectedModelName = model.name },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Pilih Model")
                        }
                    }
                }
            }
        }
    }
}
