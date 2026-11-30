package co.japl.finances.core.usercases.implement.common

import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.finances.iports.outbounds.ILLMOutboundPort
import co.com.japl.ui.Prefs
import javax.inject.Inject

class GrokService @Inject constructor(
    private val prefs: Prefs,
    private val llmOutboundPort: ILLMOutboundPort
) : ILLMService {

    override suspend fun getAiResponse(prompt: String, model: String?): Result<String> {
        val config = LLMConfigDTO(
            type = LLMType.GROK,
            apiKey = prefs.llmApiKey,
            model = model ?: prefs.llmModel.ifEmpty { "grok-2-latest" },
            url = prefs.llmGrokUrl
        )
        return llmOutboundPort.getAiResponse(config, prompt)
    }

    override suspend fun getAiResponse(systemPrompt: String, userPrompt: String, model: String?): Result<String> {
        val config = LLMConfigDTO(
            type = LLMType.GROK,
            apiKey = prefs.llmApiKey,
            model = model ?: prefs.llmModel.ifEmpty { "grok-2-latest" },
            url = prefs.llmGrokUrl
        )
        return llmOutboundPort.getAiResponse(config, systemPrompt, userPrompt)
    }

    override suspend fun getModels(): Result<List<String>> {
        val config = LLMConfigDTO(
            type = LLMType.GROK,
            apiKey = prefs.llmApiKey,
            url = prefs.llmGrokUrl
        )
        return llmOutboundPort.getModels(config)
    }

    override suspend fun getModels(config: LLMConfigDTO): Result<List<String>> {
        return llmOutboundPort.getModels(config)
    }
}
