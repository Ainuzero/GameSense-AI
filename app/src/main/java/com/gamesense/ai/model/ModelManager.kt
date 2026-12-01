package com.gamesense.ai.model

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class RecommendedModel(
    val id: String,
    val name: String,
    val fileSizeMb: Int,
    val requiredRamMb: Int,
    val downloadUrl: String,
    val description: String,
    val isDownloaded: Boolean = false
)

class ModelManager(private val context: Context) {

    private val modelsDir = File(context.filesDir, "models").apply { mkdirs() }
    val memoryGovernor = DynamicMemoryGovernor(context)

    private val baseRecommendedModels = listOf(
        RecommendedModel(
            id = "smollm2_135m",
            name = "SmolLM2 135M Instruct (Ultra-Light)",
            fileSizeMb = 96,
            requiredRamMb = 180,
            downloadUrl = "https://huggingface.co/bartowski/SmolLM2-135M-Instruct-GGUF/resolve/main/SmolLM2-135M-Instruct-Q4_K_M.gguf",
            description = "Paling ringan, respon < 20ms, tanpa beban RAM/FPS saat gaming."
        ),
        RecommendedModel(
            id = "qwen25_05b",
            name = "Qwen2.5 0.5B Instruct (Smart Balanced)",
            fileSizeMb = 390,
            requiredRamMb = 500,
            downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q4_k_m.gguf",
            description = "Pemahaman taktis komando suara bahasa Indonesia cerdas & seimbang."
        ),
        RecommendedModel(
            id = "danube3_500m",
            name = "H2O Danube3 500M Chat",
            fileSizeMb = 350,
            requiredRamMb = 480,
            downloadUrl = "https://huggingface.co/h2oai/h2o-danube3-500m-chat-GGUF/resolve/main/h2o-danube3-500m-chat-Q4_K_M.gguf",
            description = "Didesain khusus untuk asisten on-device hemat daya."
        ),
        RecommendedModel(
            id = "qwen25_coder_15b",
            name = "Qwen2.5 Coder / 1.5B Heavy (Auto-RAM Tuned)",
            fileSizeMb = 980,
            requiredRamMb = 1350,
            downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-Coder-1.5B-Instruct-GGUF/resolve/main/qwen2.5-coder-1.5b-instruct-q4_k_m.gguf",
            description = "Model besar dengan penalaran mendalam. Otomatis dioptimalkan RAM-nya."
        )
    )

    private val _downloadProgress = MutableStateFlow<Float?>(null)
    val downloadProgress: StateFlow<Float?> = _downloadProgress

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun getRecommendedModelsWithStatus(): List<RecommendedModel> {
        return baseRecommendedModels.map { model ->
            val targetFile = File(modelsDir, "${model.id}.gguf")
            model.copy(isDownloaded = targetFile.exists() && targetFile.length() > 0)
        }
    }

    suspend fun importLocalModel(uri: Uri): Result<File> = withContext(Dispatchers.IO) {
        try {
            val fileName = "custom_model_${System.currentTimeMillis()}.gguf"
            val targetFile = File(modelsDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(Exception("Gagal membuka file model"))

            val canOptimize = memoryGovernor.optimizeForHeavyModel(targetFile)
            if (!canOptimize) {
                _errorMessage.value = "RAM perangkat hampir penuh. Model tetap aktif dalam mode Dynamic Throttle agar game tidak crash."
            }

            Result.success(targetFile)
        } catch (e: OutOfMemoryError) {
            memoryGovernor.releaseMemory()
            _errorMessage.value = "Memori HP tidak cukup. Otomatis beralih ke Fast Engine agar game lancar."
            Result.failure(Exception("Out of memory: model terlalu besar untuk sisa RAM HP."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getActiveModels(): List<File> {
        return modelsDir.listFiles { file -> file.extension.lowercase() in listOf("gguf", "bin", "tflite") }
            ?.toList() ?: emptyList()
    }
}
