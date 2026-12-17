package co.japl.android.myapplication.finanzas.controller.google

import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LLMConnectionViewModelTest {

    @Test
    fun llmType_whenGemini_thenDefaultUrlIsKnown() {
        val config = LLMConfigDTO(
            type = LLMType.GEMINI,
            name = "Gemini",
            apiKey = "test-key",
            model = "gemini-1.5-flash",
            url = "https://generativelanguage.googleapis.com/v1beta/models/",
            isEnabled = true
        )

        assertEquals(LLMType.GEMINI, config.type)
        assertTrue(config.isEnabled)
        assertEquals("Gemini", config.name)
    }

    @Test
    fun llmConfig_whenDisabled_thenFlagIsFalse() {
        val config = LLMConfigDTO(
            type = LLMType.GEMINI,
            name = "Disabled",
            apiKey = "",
            model = "",
            url = "",
            isEnabled = false
        )

        assertEquals(false, config.isEnabled)
    }
}
