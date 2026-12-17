package co.japl.finances.core.usercases.implement.common

import co.com.japl.finances.iports.outbounds.ILLMOutboundPort
import co.japl.finances.core.testutil.FakePrefs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any

class OpenRouterServiceTest {

    @Mock
    private lateinit var llmOutboundPort: ILLMOutboundPort

    private lateinit var prefs: FakePrefs
    private lateinit var service: OpenRouterService

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        prefs = FakePrefs()
        prefs.llmApiKey = "test-api-key"
        prefs.llmModel = ""
        prefs.llmOpenRouterUrl = "https://openrouter.ai/api/v1/"
        service = OpenRouterService(prefs, llmOutboundPort)
    }

    @Test
    fun getAiResponse_singlePrompt_success() = runBlocking {
        `when`(llmOutboundPort.getAiResponse(any(), any())).thenReturn(Result.success("World"))

        val result = service.getAiResponse("Hello")

        assertTrue(result.isSuccess)
        assertEquals("World", result.getOrNull())
    }

    @Test
    fun getAiResponse_systemAndUserPrompt_success() = runBlocking {
        `when`(llmOutboundPort.getAiResponse(any(), any(), any())).thenReturn(Result.success("Response"))

        val result = service.getAiResponse("System", "User")

        assertTrue(result.isSuccess)
        assertEquals("Response", result.getOrNull())
    }

    @Test
    fun getModels_success() = runBlocking {
        `when`(llmOutboundPort.getModels(any())).thenReturn(Result.success(listOf("openai/gpt-4o-mini", "anthropic/claude-3.5-sonnet")))

        val result = service.getModels()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
    }
}
