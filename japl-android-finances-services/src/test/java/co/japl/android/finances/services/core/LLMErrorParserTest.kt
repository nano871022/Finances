package co.japl.android.finances.services.core

import co.com.japl.finances.iports.exceptions.llm.LLMDailyQuotaExceededException
import co.com.japl.finances.iports.exceptions.llm.LLMGenericException
import co.com.japl.finances.iports.exceptions.llm.LLMInsufficientTokensException
import co.com.japl.finances.iports.exceptions.llm.LLMInvalidApiKeyException
import co.com.japl.finances.iports.exceptions.llm.LLMModelBusyException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LLMErrorParserTest {

    @Test
    fun parse_when401OrInvalidApiKey_returnsInvalidApiKeyException() {
        val body = """{"error": {"code": 400, "message": "API key not valid. Please pass a valid API key.", "status": "INVALID_ARGUMENT"}}"""
        val result = LLMErrorParser.parse(400, body)
        assertTrue(result is LLMInvalidApiKeyException)

        val result401 = LLMErrorParser.parse(401, "Unauthorized")
        assertTrue(result401 is LLMInvalidApiKeyException)
    }

    @Test
    fun parse_whenInsufficientBalance_returnsInsufficientTokensException() {
        val body = """{"error": {"message": "Insufficient Balance", "type": "invalid_request_error", "code": "insufficient_balance"}}"""
        val result = LLMErrorParser.parse(402, body)
        assertTrue(result is LLMInsufficientTokensException)
        assertTrue(result.message?.contains("tokens o saldo") == true)
    }

    @Test
    fun parse_whenDailyQuotaExceeded_returnsDailyQuotaExceededException() {
        val body = """{"error": {"code": 429, "message": "Resource has been exhausted. Quota exceeded for GenerateContentRequestsPerDay", "status": "RESOURCE_EXHAUSTED"}}"""
        val result = LLMErrorParser.parse(429, body)
        assertTrue(result is LLMDailyQuotaExceededException)
        assertTrue(result.message?.contains("cuota de tokens del día finalizó") == true)
    }

    @Test
    fun parse_whenModelBusyWithRetryDelay_returnsModelBusyExceptionWithDelay() {
        val body = """
            {
              "error": {
                "code": 429,
                "message": "Resource has been exhausted.",
                "details": [
                  {
                    "@type": "type.googleapis.com/google.rpc.RetryInfo",
                    "retryDelay": "25s"
                  }
                ]
              }
            }
        """.trimIndent()
        val result = LLMErrorParser.parse(429, body)
        assertTrue(result is LLMModelBusyException)
        assertEquals(25L, (result as LLMModelBusyException).retryAfterSeconds)
    }

    @Test
    fun parse_when503OverloadedWithRetryAfterHeader_returnsModelBusyException() {
        val body = """{"error": {"message": "The model is overloaded. Please try again later."}}"""
        val result = LLMErrorParser.parse(503, body, retryAfterHeader = "45")
        assertTrue(result is LLMModelBusyException)
        assertEquals(45L, (result as LLMModelBusyException).retryAfterSeconds)
    }

    @Test
    fun parse_whenModelBusyWithoutDelay_defaultsTo30Seconds() {
        val body = """{"error": {"message": "Server is busy, please try again later"}}"""
        val result = LLMErrorParser.parse(503, body)
        assertTrue(result is LLMModelBusyException)
        assertEquals(30L, (result as LLMModelBusyException).retryAfterSeconds)
    }

    @Test
    fun parse_whenGenericError_returnsGenericException() {
        val body = """{"error": {"message": "Invalid request parameter"}}"""
        val result = LLMErrorParser.parse(400, body)
        assertTrue(result is LLMGenericException)
        assertEquals(400, (result as LLMGenericException).statusCode)
    }
}
