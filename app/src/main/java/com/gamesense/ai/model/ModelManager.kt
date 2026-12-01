package com.gamesense.ai.model

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class AiModelInfo(
    val id: String,
    val name: String,
    val source: ModelSource,
    val sizeText: String,
    val ramEstimate: String,
    val downloadUrl: String? = null,
    val localFile: File? = null,
    val isInstalled: Boolean = false
)

enum class ModelSource {
    BUILT_IN,
    LOCAL_DEVICE,
    HUGGING_FACE
}

class ModelManager(private val context: Context) {

    private val modelsDir = File(context.filesDir, "ai_models").apply { mkdirs() }

    private val _recommendedModels = MutableStateFlow<List<AiModelInfo>>(
        listOf(
            AiModelInfo(
                id = "builtin_fast",
                name = "Fast Rule Engine (Ultra Light)",
                source = ModelSource.BUILT_IN,
                sizeText = "3 MB",
                ramEstimate = "< 30 MB",
                isInstalled = true
            ),
            AiModelInfo(
                id = "smollm2_135m",
                name = "SmolLM2 135M Instruct (GGUF Q4_K_M)",
                source = ModelSource.HUGGING_FACE,
                sizeText = "96 MB",
                ramEstimate = "~180 MB",
                downloadUrl = "https://huggingface.co/bartowski/SmolLM2-135M-Instruct-GGUF/resolve/main/SmolLM2-135M-Instruct-Q4_K_M.gguf",
                isInstalled = File(modelsDir, "SmolLM2-135M-Instruct-Q4_K_M.gguf").exists()
            ),
            AiModelInfo(
                id = "qwen25_05b",
                name = "Qwen2.5 0.5B Instruct (GGUF Q4_K_M)",
                source = ModelSource.HUGGING_FACE,
                sizeText = "390 MB",
                ramEstimate = "~500 MB",
                downloadUrl = "https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/qwen2.5-0.5b-instruct-q4_k_m.gguf",
                isInstalled = File(modelsDir, "qwen2.5-0.5b-instruct-q4_k_m.gguf").exists()
            ),
            AiModelInfo(
                id = "danube3_500m",
                name = "H2O-Danube3 500M Chat (GGUF Q4_K_M)",
                source = ModelSource.HUGGING_FACE,
                sizeText = "350 MB",
                ramEstimate = "~480 MB",
                downloadUrl = "https://huggingface.co/h2oai/h2o-danube3-500m-chat-GGUF/resolve/main/h2o-danube3-500m-chat-Q4_K_M.gguf",
                isInstalled = File(modelsDir, "h2o-danube3-500m-chat-Q4_K_M.gguf").exists()
            )
        )
    )

    val recommendedModels: StateFlow<List<AiModelInfo>> = _recommendedModels.asStateFlow()

    private val _activeModelId = MutableStateFlow("builtin_fast")
    val activeModelId: StateFlow<String> = _activeModelId.asStateFlow()

    fun selectModel(id: String) {
        _activeModelId.value = id
    }

    fun importLocalModel(uri: Uri, fileName: String): File {
        val destination = File(modelsDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        val customModel = AiModelInfo(
            id = "custom_${System.currentTimeMillis()}",
            name = fileName,
            source = ModelSource.LOCAL_DEVICE,
            sizeText = "${destination.length() / (1024 * 1024)} MB",
            ramEstimate = "Custom",
            localFile = destination,
            isInstalled = true
        )
        _recommendedModels.value = _recommendedModels.value + customModel
        _activeModelId.value = customModel.id
        return destination
    }
}
