package co.japl.finances.core.adapters.inbound.implement.common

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

class LLMServiceImplTest {

    @Mock
    private lateinit var prefs: Prefs

    @Mock
    private lateinit var llmOutboundPort: ILLMOutboundPort

    private lateinit var serviceImpl: LLMServiceImpl

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        serviceImpl = LLMServiceImpl(prefs, llmOutboundPort)
    }

    private fun anyConfig(): LLMConfigDTO {
        return any(LLMConfigDTO::class.java) ?: LLMConfigDTO(id = 1, name = "test", type = LLMType.GROK, apiKey = "")
    }

    @Test
    fun getAiResponse_whenNoActiveConfig_returnsFailure() = runBlocking {
        `when`(prefs.getActiveLLMConfig()).thenReturn(null)

        val result = serviceImpl.getAiResponse("Hello")

        assertTrue(result.isFailure)
        assertEquals("No hay ninguna configuración de IA activa.", result.exceptionOrNull()?.message)
    }

    @Test
    fun getAiResponse_whenActiveConfig_success() = runBlocking {
        val config = LLMConfigDTO(id = 1, name = "Test", type = LLMType.GROK, apiKey = "key", isEnabled = true)
        `when`(prefs.getActiveLLMConfig()).thenReturn(config)
        `when`(llmOutboundPort.getAiResponse(anyConfig(), anyString())).thenReturn(Result.success("Success"))

        val result = serviceImpl.getAiResponse("Hello")

        assertTrue(result.isSuccess)
        assertEquals("Success", result.getOrNull())
    }

    @Test
    fun getModels_whenActiveConfig_success() = runBlocking {
        val config = LLMConfigDTO(id = 1, name = "Test", type = LLMType.GROK, apiKey = "key", isEnabled = true)
        `when`(prefs.getActiveLLMConfig()).thenReturn(config)
        `when`(llmOutboundPort.getModels(anyConfig())).thenReturn(Result.success(listOf("model-1")))

        val result = serviceImpl.getModels()

        assertTrue(result.isSuccess)
        assertEquals(listOf("model-1"), result.getOrNull())
    }
}
