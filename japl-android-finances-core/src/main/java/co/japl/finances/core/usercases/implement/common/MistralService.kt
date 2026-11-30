package co.japl.finances.core.usercases.implement.common

import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.finances.iports.outbounds.ILLMOutboundPort
import co.com.japl.ui.Prefs
import javax.inject.Inject

class MistralService @Inject constructor(
    private val prefs: Prefs,
    private val llmOutboundPort: ILLMOutboundPort
) : ILLMService {

    override suspend fun getAiResponse(prompt: String, model: String?): Result<String> {
        val config = LLMConfigDTO(
            type = LLMType.MISTRAL,
            apiKey = prefs.llmApiKey,
            model = model ?: prefs.llmModel.ifEmpty { "mistral-small-latest" },
            url = prefs.llmMistralUrl
        )
        return llmOutboundPort.getAiResponse(config, prompt)
    }

    override suspend fun getAiResponse(systemPrompt: String, userPrompt: String, model: String?): Result<String> {
        val config = LLMConfigDTO(
            type = LLMType.MISTRAL,
            apiKey = prefs.llmApiKey,
            model = model ?: prefs.llmModel.ifEmpty { "mistral-small-latest" },
            url = prefs.llmMistralUrl
        )
        return llmOutboundPort.getAiResponse(config, systemPrompt, userPrompt)
    }

    override suspend fun getModels(): Result<List<String>> {
        val config = LLMConfigDTO(
            type = LLMType.MISTRAL,
            apiKey = prefs.llmApiKey,
            url = prefs.llmMistralUrl
        )
        return llmOutboundPort.getModels(config)
    }

    override suspend fun getModels(config: LLMConfigDTO): Result<List<String>> {
        return llmOutboundPort.getModels(config)
    }
}
