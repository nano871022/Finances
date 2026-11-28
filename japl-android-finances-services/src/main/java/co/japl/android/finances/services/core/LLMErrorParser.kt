package co.japl.android.finances.services.core

import co.com.japl.finances.iports.exceptions.llm.LLMDailyQuotaExceededException
import co.com.japl.finances.iports.exceptions.llm.LLMException
import co.com.japl.finances.iports.exceptions.llm.LLMGenericException
import co.com.japl.finances.iports.exceptions.llm.LLMInsufficientTokensException
import co.com.japl.finances.iports.exceptions.llm.LLMInvalidApiKeyException
import co.com.japl.finances.iports.exceptions.llm.LLMModelBusyException
import org.json.JSONObject

object LLMErrorParser {

    fun parse(responseCode: Int, errorBody: String, retryAfterHeader: String? = null): LLMException {
        val parsedMessage = extractMessage(errorBody)
        val fullText = "$errorBody $parsedMessage"
        val lowerText = fullText.lowercase()

        // 1. Invalid API Key
        if (responseCode == 401 ||
            responseCode == 403 ||
            lowerText.contains("api_key_invalid") ||
            lowerText.contains("invalid api key") ||
            lowerText.contains("api key not valid") ||
            lowerText.contains("unauthenticated")
        ) {
            return LLMInvalidApiKeyException(
                "La API Key configurada no es válida o no tiene permisos. Por favor verifique la configuración de su modelo LLM."
            )
        }

        // 2. Insufficient tokens / balance
        if (responseCode == 402 ||
            lowerText.contains("insufficient_balance") ||
            lowerText.contains("insufficient balance") ||
            lowerText.contains("insufficient_quota") ||
            lowerText.contains("out of funds") ||
            lowerText.contains("balance is not enough") ||
            lowerText.contains("credit exhausted")
        ) {
            return LLMInsufficientTokensException(
                "Ya no tiene tokens o saldo disponible en este modelo y no se puede procesar. Por favor agregue saldo a su cuenta o configure otra API Key con tokens."
            )
        }

        // 3. Exceeded daily quota
        if (lowerText.contains("perday") ||
            lowerText.contains("per day") ||
            lowerText.contains("requestsperday") ||
            lowerText.contains("daily request limit") ||
            lowerText.contains("cuota del dia") ||
            lowerText.contains("daily quota")
        ) {
            val retryTime = extractRetryTimeFromText(fullText) ?: "mañana o en el siguiente ciclo"
            return LLMDailyQuotaExceededException(
                retryTimeMessage = retryTime,
                message = "Su cuota de tokens del día finalizó. Por favor reintente $retryTime."
            )
        }

        // 4. Model busy / overloaded / rate limit (temporary)
        if (responseCode == 503 ||
            responseCode == 500 ||
            responseCode == 429 ||
            lowerText.contains("overloaded") ||
            lowerText.contains("server_busy") ||
            lowerText.contains("server is busy") ||
            lowerText.contains("rate limit") ||
            lowerText.contains("resource_exhausted") ||
            lowerText.contains("resource has been exhausted") ||
            lowerText.contains("too many requests")
        ) {
            val delaySeconds = extractRetryDelaySeconds(errorBody, retryAfterHeader)
            return LLMModelBusyException(
                retryAfterSeconds = delaySeconds,
                message = "El modelo está ocupado o sobrecargado. Reintentando en $delaySeconds segundos..."
            )
        }

        // 5. Generic error
        val msg = if (parsedMessage.isNotBlank()) parsedMessage else "Error en el servicio LLM (HTTP $responseCode)"
        return LLMGenericException(
            statusCode = responseCode,
            message = msg
        )
    }

    private fun extractMessage(body: String): String {
        return try {
            val json = JSONObject(body)
            if (json.has("error")) {
                val errObj = json.optJSONObject("error")
                errObj?.optString("message") ?: json.optString("error")
            } else if (json.has("message")) {
                json.optString("message")
            } else {
                body
            }
        } catch (_: Exception) {
            body
        }
    }

    private fun extractRetryDelaySeconds(body: String, retryAfterHeader: String?): Long {
        if (!retryAfterHeader.isNullOrBlank()) {
            retryAfterHeader.trim().toLongOrNull()?.let { if (it > 0) return it }
        }

        try {
            val json = JSONObject(body)
            val errObj = json.optJSONObject("error")
            val details = errObj?.optJSONArray("details")
            if (details != null) {
                for (i in 0 until details.length()) {
                    val detail = details.optJSONObject(i) ?: continue
                    if (detail.optString("@type").contains("RetryInfo") && detail.has("retryDelay")) {
                        val delayStr = detail.optString("retryDelay").replace("s", "").trim()
                        delayStr.toDoubleOrNull()?.toLong()?.let { if (it > 0) return it }
                    }
                }
            }
        } catch (_: Exception) { }

        val regex = Regex("""(?:retry in|after|wait)\s+(\d+)\s*(?:s|seconds)?""", RegexOption.IGNORE_CASE)
        val match = regex.find(body)
        if (match != null) {
            val seconds = match.groupValues[1].toLongOrNull()
            if (seconds != null && seconds > 0) {
                return seconds
            }
        }

        return 30L
    }

    private fun extractRetryTimeFromText(text: String): String? {
        val regex = Regex("""retry after (\d+[:\d+]+ [A-Z]+|tomorrow|\d+ hours?|\d+s)""", RegexOption.IGNORE_CASE)
        val match = regex.find(text)
        return match?.groupValues?.get(1)
    }
}
