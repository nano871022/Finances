package co.japl.finances.core.usercases.implement.common

import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import co.com.japl.finances.iports.outbounds.ILLMOutboundPort
import co.com.japl.ui.Prefs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class OpenRouterServiceTest {

    @Mock
    private lateinit var prefs: Prefs

    @Mock
    private lateinit var llmOutboundPort: ILLMOutboundPort

    private lateinit var service: OpenRouterService

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        `when`(prefs.llmApiKey).thenReturn("test-api-key")
        `when`(prefs.llmModel).thenReturn("")
        `when`(prefs.llmOpenRouterUrl).thenReturn("https://openrouter.ai/api/v1/")
        service = OpenRouterService(prefs, llmOutboundPort)
    }

    private fun anyConfig(): LLMConfigDTO {
        return any(LLMConfigDTO::class.java) ?: LLMConfigDTO(id = 1, name = "test", type = LLMType.OPENROUTER, apiKey = "")
    }

    private fun anyStr(): String {
        return any(String::class.java) ?: ""
    }

    @Test
    fun getAiResponse_singlePrompt_success() = runBlocking {
        `when`(llmOutboundPort.getAiResponse(anyConfig(), anyStr())).thenReturn(Result.success("World"))

        val result = service.getAiResponse("Hello")

        assertTrue(result.isSuccess)
        assertEquals("World", result.getOrNull())
    }

    @Test
    fun getAiResponse_systemAndUserPrompt_success() = runBlocking {
        `when`(llmOutboundPort.getAiResponse(anyConfig(), anyStr(), anyStr())).thenReturn(Result.success("Response"))

        val result = service.getAiResponse("System", "User")

        assertTrue(result.isSuccess)
        assertEquals("Response", result.getOrNull())
    }

    @Test
    fun getModels_success() = runBlocking {
        `when`(llmOutboundPort.getModels(anyConfig())).thenReturn(Result.success(listOf("openai/gpt-4o-mini", "anthropic/claude-3.5-sonnet")))

        val result = service.getModels()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
    }
}
