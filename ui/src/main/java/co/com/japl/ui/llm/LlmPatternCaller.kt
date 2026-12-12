package co.com.japl.ui.llm

import co.com.japl.finances.iports.inbounds.common.ILLMService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LlmPatternCaller {
    suspend fun callWithResult(
        llmService: ILLMService,
        prompt: String,
        model: String?
    ): Result<String> {
        return try {
            withContext(Dispatchers.IO) {
                llmService.getAiResponse(prompt, model)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
