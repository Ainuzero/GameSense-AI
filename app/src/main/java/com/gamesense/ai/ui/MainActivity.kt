package com.gamesense.ai.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamesense.ai.model.ModelManager
import com.gamesense.ai.overlay.FloatingHudService

class MainActivity : ComponentActivity() {

    private lateinit var modelManager: ModelManager

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "custom_model.gguf"
            modelManager.importLocalModel(it, fileName)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        modelManager = ModelManager(this)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0F172A)
                ) {
                    MainScreen(
                        modelManager = modelManager,
                        onStartOverlay = { checkAndStartOverlay() },
                        onPickLocalModel = {
                            filePickerLauncher.launch(arrayOf("*/*"))
                        }
                    )
                }
            }
        }
    }

    private fun checkAndStartOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } else {
            val intent = Intent(this, FloatingHudService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }
    }
}

@Composable
fun MainScreen(
    modelManager: ModelManager,
    onStartOverlay: () -> Unit,
    onPickLocalModel: () -> Unit
) {
    val models by modelManager.recommendedModels.collectAsState()
    val activeModelId by modelManager.activeModelId.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "GameSense AI Assistant",
            fontSize = 22.sp,
            color = Color.White,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Asisten Game Overlay & Voice (MLBB, Arena Breakout, Golden Spatula, PUBG)",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Button(
            onClick = onStartOverlay,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Aktifkan Jendela Melayang (Overlay HUD)")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pilih Model AI",
                fontSize = 16.sp,
                color = Color.White
            )
            TextButton(onClick = onPickLocalModel) {
                Text("+ Upload Model Lokal", color = Color(0xFF38BDF8))
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(models) { model ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (model.id == activeModelId) Color(0xFF1E293B) else Color(0xFF111827)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(model.name, color = Color.White, fontSize = 14.sp)
                            if (model.id == activeModelId) {
                                Text("Aktif", color = Color(0xFF10B981), fontSize = 12.sp)
                            }
                        }
                        Text(
                            "Ukuran: ${model.sizeText} | Estimasi RAM: ${model.ramEstimate}",
                            color = Color.LightGray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Button(
                            onClick = { modelManager.selectModel(model.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (model.id == activeModelId) Color(0xFF334155) else Color(0xFF0284C7)
                            ),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(if (model.id == activeModelId) "Terpilih" else "Gunakan")
                        }
                    }
                }
            }
        }
    }
}
