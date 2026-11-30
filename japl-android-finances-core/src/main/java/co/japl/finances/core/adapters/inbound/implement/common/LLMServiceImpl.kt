package co.japl.finances.core.adapters.inbound.implement.common

import android.util.Log
import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.finances.iports.outbounds.ILLMOutboundPort
import co.com.japl.ui.Prefs
import javax.inject.Inject

class LLMServiceImpl @Inject constructor(
    private val prefs: Prefs,
    private val llmOutboundPort: ILLMOutboundPort
) : ILLMService {

    override suspend fun getAiResponse(prompt: String, model: String?): Result<String> {
        Log.d(this::javaClass.name, "getAiResponse: $prompt")
        val activeConfig = prefs.getActiveLLMConfig()
            ?: return Result.failure(Exception("No hay ninguna configuración de IA activa."))

        if (!activeConfig.isEnabled) {
            return Result.failure(Exception("La IA está desactivada."))
        }

        val effectiveModel = model ?: activeConfig.model?.ifEmpty { null }
        val configToUse = activeConfig.copy(model = effectiveModel)

        return llmOutboundPort.getAiResponse(configToUse, prompt)
    }

    override suspend fun getAiResponse(systemPrompt: String, userPrompt: String, model: String?): Result<String> {
        Log.d(this::javaClass.name, "getAiResponse with systemPrompt:\n$systemPrompt\nuserPrompt:\n$userPrompt")
        val activeConfig = prefs.getActiveLLMConfig()
            ?: return Result.failure(Exception("No hay ninguna configuración de IA activa."))

        if (!activeConfig.isEnabled) {
            return Result.failure(Exception("La IA está desactivada."))
        }

        val effectiveModel = model ?: activeConfig.model?.ifEmpty { null }
        val configToUse = activeConfig.copy(model = effectiveModel)

        return llmOutboundPort.getAiResponse(configToUse, systemPrompt, userPrompt)
    }

    override suspend fun getModels(): Result<List<String>> {
        val activeConfig = prefs.getActiveLLMConfig()
            ?: return Result.failure(Exception("No hay ninguna configuración de IA activa."))

        return getModels(activeConfig)
    }

    override suspend fun getModels(config: LLMConfigDTO): Result<List<String>> {
        return llmOutboundPort.getModels(config)
    }
}
