package co.com.japl.module.creditcard.controllers.smscreditcard.form

import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class SmsCreditCardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_generateRegexWithAIStarts_thenAiProcessingIsTrue() {
        val gate = CountDownLatch(1)
        val viewModel = newSmsCreditCardViewModel(fakeLlmService(gate = gate, response = Result.success("regex sample")))
        viewModel.load.value = false
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        try {
            waitUntil { viewModel.aiProcessing.value }
            assertTrue(viewModel.aiProcessing.value)
        } finally {
            gate.countDown()
        }
        waitUntil { viewModel.pattern.value.isNotEmpty() }
    }

    @Test
    fun when_generateRegexWithAIStarts_thenLoadStaysFalse() {
        val gate = CountDownLatch(1)
        val viewModel = newSmsCreditCardViewModel(fakeLlmService(gate = gate, response = Result.success("regex sample")))
        viewModel.load.value = false
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        try {
            waitUntil { viewModel.aiProcessing.value }
            assertFalse(viewModel.load.value)
        } finally {
            gate.countDown()
        }
        waitUntil { viewModel.pattern.value.isNotEmpty() }
    }

    @Test
    fun when_llmResponds_thenAiProcessingIsFalse() {
        val viewModel = newSmsCreditCardViewModel(fakeLlmService(response = Result.success("regex sample")))
        viewModel.load.value = false
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.pattern.value.isNotEmpty() }
        assertFalse(viewModel.aiProcessing.value)
    }

    @Test
    fun when_llmFails_thenAiProcessingIsFalseAndFailureIsSet() {
        val viewModel = newSmsCreditCardViewModel(fakeLlmService(response = Result.failure(RuntimeException("boom"))))
        viewModel.load.value = false
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.aiFaile.value }
        assertFalse(viewModel.aiProcessing.value)
    }

    @Test
    fun when_llmServiceIsNull_thenAiProcessingIsFalse() {
        val viewModel = newSmsCreditCardViewModel(null)
        viewModel.load.value = false
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.aiFaile.value }
        assertFalse(viewModel.aiProcessing.value)
    }

    private fun newSmsCreditCardViewModel(llmService: ILLMService?): SmsCreditCardViewModel =
        SmsCreditCardViewModel(
            codeSMSCC = null,
            svc = null,
            creditCardSvc = null,
            navController = null,
            llmService = llmService,
            prefs = null
        )

    private fun fakeLlmService(
        gate: CountDownLatch? = null,
        response: Result<String> = Result.success("")
    ): ILLMService = object : ILLMService {
        override suspend fun getAiResponse(prompt: String, model: String?): Result<String> {
            gate?.await(5, TimeUnit.SECONDS)
            return response
        }

        override suspend fun getModels(): Result<List<String>> = Result.success(emptyList())

        override suspend fun getModels(config: LLMConfigDTO): Result<List<String>> =
            Result.success(emptyList())
    }
}
