package co.com.japl.finances.iports.outbounds

import co.com.japl.finances.iports.dtos.LLMConfigDTO

interface ILLMOutboundPort {
    suspend fun getAiResponse(config: LLMConfigDTO, prompt: String): Result<String>
    suspend fun getAiResponse(config: LLMConfigDTO, systemPrompt: String, userPrompt: String): Result<String> {
        return getAiResponse(config, "$systemPrompt\n\n$userPrompt")
    }
    suspend fun getModels(config: LLMConfigDTO): Result<List<String>>
}
