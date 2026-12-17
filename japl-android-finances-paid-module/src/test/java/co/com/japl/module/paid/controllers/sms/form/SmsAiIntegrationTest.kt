package co.com.japl.module.paid.controllers.sms.form

import co.com.japl.ui.testutil.FakeILLMService
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SmsAiIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_aiResponds_thenPatternIsGenerated() {
        val viewModel = viewModel(
            FakeILLMService(response = Result.success("regex ^\\d+$"))
        )
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.pattern.value == "^\\d+$" }
        assertEquals("^\\d+$", viewModel.pattern.value)
    }

    @Test
    fun when_aiResponds_thenProcessingStops() {
        val viewModel = viewModel(
            FakeILLMService(response = Result.success("regex sample"))
        )
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.pattern.value.isNotEmpty() }
        assertFalse(viewModel.aiProcessing.value)
    }

    @Test
    fun when_aiResponds_thenLoadStaysFalse() {
        val viewModel = viewModel(
            FakeILLMService(response = Result.success("regex sample"))
        )
        viewModel.load.value = false
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.pattern.value.isNotEmpty() }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_aiResponds_thenSamplesDialogCloses() {
        val viewModel = viewModel(
            FakeILLMService(response = Result.success("regex sample"))
        )
        viewModel.showSmsDialog.value = true
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { !viewModel.showSmsDialog.value }
        assertFalse(viewModel.showSmsDialog.value)
    }

    @Test
    fun when_aiFails_thenFailureFlagIsSet() {
        val viewModel = viewModel(
            FakeILLMService(response = Result.failure(RuntimeException("boom")))
        )
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.aiFaile.value }
        assertTrue(viewModel.aiFaile.value)
    }

    @Test
    fun when_aiFails_thenProcessingStops() {
        val viewModel = viewModel(
            FakeILLMService(response = Result.failure(RuntimeException("boom")))
        )
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.aiFaile.value }
        assertFalse(viewModel.aiProcessing.value)
    }

    @Test
    fun when_llmServiceIsNull_thenProcessingStops() {
        val viewModel = viewModel(null)
        viewModel.smsSamples.add(Pair("sample", true))

        viewModel.generateRegexWithAI()

        waitUntil { viewModel.aiFaile.value }
        assertFalse(viewModel.aiProcessing.value)
    }

    @Test
    fun when_noSampleSelected_thenAiServiceIsNotCalled() {
        val fake = FakeILLMService(response = Result.success("regex sample"))
        val viewModel = viewModel(fake)

        viewModel.generateRegexWithAI()

        Thread.sleep(50)
        assertEquals(0, fake.getAiResponseCalls)
        assertFalse(viewModel.aiProcessing.value)
    }

    private fun viewModel(llmService: FakeILLMService?): SmsViewModel = SmsViewModel(
        codeSMS = null,
        svc = null,
        accountSvc = null,
        navController = null,
        llmService = llmService,
        prefs = null
    )
}
