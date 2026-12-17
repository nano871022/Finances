package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.inbounds.common.ILLMService
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class FakeILLMService(
    var response: Result<String> = Result.success(""),
    var models: Result<List<String>> = Result.success(emptyList()),
    var configModels: Result<List<String>> = Result.success(emptyList()),
    var gate: CountDownLatch? = null
) : ILLMService {

    var getAiResponseCalls = 0
        private set
    var getModelsCalls = 0
        private set
    var getModelsWithConfigCalls = 0
        private set

    override suspend fun getAiResponse(prompt: String, model: String?): Result<String> {
        getAiResponseCalls++
        gate?.await(5, TimeUnit.SECONDS)
        return response
    }

    override suspend fun getModels(): Result<List<String>> {
        getModelsCalls++
        return models
    }

    override suspend fun getModels(config: LLMConfigDTO): Result<List<String>> {
        getModelsWithConfigCalls++
        return configModels
    }
}
