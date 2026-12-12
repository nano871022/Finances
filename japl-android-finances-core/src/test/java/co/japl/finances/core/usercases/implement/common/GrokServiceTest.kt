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
import org.mockito.Mock
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any

class GrokServiceTest {

    @Mock
    private lateinit var prefs: Prefs

    @Mock
    private lateinit var llmOutboundPort: ILLMOutboundPort

    private lateinit var service: GrokService

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        doReturn("test-api-key").`when`(prefs).llmApiKey
        doReturn("").`when`(prefs).llmModel
        doReturn("https://api.x.ai/v1/").`when`(prefs).llmGrokUrl
        service = GrokService(prefs, llmOutboundPort)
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
        `when`(llmOutboundPort.getModels(any())).thenReturn(Result.success(listOf("grok-2-latest", "grok-beta")))

        val result = service.getModels()

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("grok-2-latest", result.getOrNull()?.get(0))
    }
}
