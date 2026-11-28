package co.com.japl.finances.iports.inbounds.common

interface ILLMService {
    suspend fun getAiResponse(prompt: String, model: String? = null): Result<String>
    suspend fun getAiResponse(systemPrompt: String, userPrompt: String, model: String? = null): Result<String> {
        return getAiResponse("$systemPrompt\n\n$userPrompt", model)
    }
    suspend fun getModels(): Result<List<String>>
}
