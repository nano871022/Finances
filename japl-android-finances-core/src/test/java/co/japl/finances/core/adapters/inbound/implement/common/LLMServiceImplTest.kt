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
import org.mockito.Mock
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any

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

    @Test
    fun getAiResponse_whenNoActiveConfig_returnsFailure() = runBlocking {
        doReturn(null).`when`(prefs).getActiveLLMConfig()

        val result = serviceImpl.getAiResponse("Hello")

        assertTrue(result.isFailure)
        assertEquals("No hay ninguna configuración de IA activa.", result.exceptionOrNull()?.message)
    }

    @Test
    fun getAiResponse_whenActiveConfig_success() = runBlocking {
        val config = LLMConfigDTO(id = 1, name = "Test", type = LLMType.GROK, apiKey = "key", isEnabled = true)
        doReturn(config).`when`(prefs).getActiveLLMConfig()
        `when`(llmOutboundPort.getAiResponse(any(), any())).thenReturn(Result.success("Success"))

        val result = serviceImpl.getAiResponse("Hello")

        assertTrue(result.isSuccess)
        assertEquals("Success", result.getOrNull())
    }

    @Test
    fun getModels_whenActiveConfig_success() = runBlocking {
        val config = LLMConfigDTO(id = 1, name = "Test", type = LLMType.GROK, apiKey = "key", isEnabled = true)
        doReturn(config).`when`(prefs).getActiveLLMConfig()
        `when`(llmOutboundPort.getModels(any())).thenReturn(Result.success(listOf("model-1")))

        val result = serviceImpl.getModels()

        assertTrue(result.isSuccess)
        assertEquals(listOf("model-1"), result.getOrNull())
    }
}
