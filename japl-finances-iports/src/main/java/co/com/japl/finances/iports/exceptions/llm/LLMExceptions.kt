package co.com.japl.finances.iports.exceptions.llm

sealed class LLMException(message: String, cause: Throwable? = null) : Exception(message, cause)

class LLMModelBusyException(
    val retryAfterSeconds: Long = 30L,
    message: String = "El modelo está ocupado. Reintentando en $retryAfterSeconds segundos..."
) : LLMException(message)

class LLMDailyQuotaExceededException(
    val retryTimeMessage: String = "más tarde o en el siguiente ciclo",
    message: String = "Su cuota de tokens del día finalizó. Por favor reintente $retryTimeMessage."
) : LLMException(message)

class LLMInsufficientTokensException(
    message: String = "Ya no tiene tokens o saldo disponible en el modelo. Por favor agregue saldo a su cuenta o configure otra API Key con tokens disponibles."
) : LLMException(message)

class LLMInvalidApiKeyException(
    message: String = "La API Key configurada no es válida o no tiene permisos. Por favor verifique la configuración del modelo LLM."
) : LLMException(message)

class LLMGenericException(
    val statusCode: Int,
    message: String
) : LLMException(message)
