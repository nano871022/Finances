package co.japl.finances.core.usercases.implement.common

import android.content.Context
import android.util.Log
import co.com.japl.finances.iports.dtos.AccountDTO
import co.com.japl.finances.iports.dtos.CreditCardBoughtDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.PaidDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.exceptions.llm.LLMDailyQuotaExceededException
import co.com.japl.finances.iports.exceptions.llm.LLMInsufficientTokensException
import co.com.japl.finances.iports.exceptions.llm.LLMInvalidApiKeyException
import co.com.japl.finances.iports.exceptions.llm.LLMModelBusyException
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.ui.Prefs
import co.japl.finances.core.enums.AutoLoadKind
import co.japl.finances.core.usercases.interfaces.common.ITransactionAnalysis
import co.japl.finances.core.usercases.interfaces.creditcard.bought.lists.IBoughtSms
import co.japl.finances.core.usercases.interfaces.paid.ISms2
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class TransactionAnalysisUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: Prefs,
    private val llmService: ILLMService,
    private val accountPort: IAccountPort,
    private val creditCardPort: ICreditCardPort,
    private val boughtSms: IBoughtSms,
    private val smsPaid: ISms2
) : ITransactionAnalysis {

    private val tag = "TransactionAnalysis"

    override fun isLlmConfigured(): Boolean {
        return prefs.llmEnabled && prefs.llmApiKey.isNotBlank()
    }

    override suspend fun analyzeAndExecute(text: String, onStatusUpdate: ((String) -> Unit)?): Result<String> {
        if (!isLlmConfigured()) {
            return Result.failure(IllegalStateException("El servicio LLM no está configurado o está deshabilitado."))
        }

        val systemPrompt = runCatching { loadPromptAsset("system_prompt.txt") }.getOrElse {
            return Result.failure(it)
        }

        val userPromptTemplate = runCatching { loadPromptAsset("user_prompt.txt") }.getOrElse {
            return Result.failure(it)
        }

        val accounts = accountPort.getAllActive()
        val creditCards = creditCardPort.getAll()
        val now = LocalDateTime.now()

        val accountsText = if (accounts.isEmpty()) {
            "No active bank accounts registered."
        } else {
            accounts.joinToString("\n") { "Id: ${it.id}, Name: \"${it.name}\"" }
        }

        val creditCardsText = if (creditCards.isEmpty()) {
            "No credit cards registered."
        } else {
            creditCards.joinToString("\n") { "Id: ${it.id}, Name: \"${it.name}\"" }
        }

        val userPrompt = userPromptTemplate
            .replace("{CURRENT_DATE}", now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
            .replace("{ACCOUNTS_LIST}", accountsText)
            .replace("{CREDIT_CARDS_LIST}", creditCardsText)
            .replace("{USER_INPUT}", text)

        Log.d(tag, "System Prompt:\n$systemPrompt")
        Log.d(tag, "User Prompt:\n$userPrompt")

        val responseResult = executeWithRetryQueue(systemPrompt, userPrompt, onStatusUpdate)
        if (responseResult.isFailure) {
            val error = responseResult.exceptionOrNull()
            Log.e(tag, "Error del servicio LLM: ${error?.message}", error)
            return Result.failure(error ?: Exception("Error al consultar el modelo LLM"))
        }

        val rawResponse = responseResult.getOrNull() ?: ""
        Log.d(tag, "Respuesta recibida del LLM:\n$rawResponse")

        return processModelResponse(rawResponse, accounts, creditCards, now)
    }

    private suspend fun executeWithRetryQueue(
        systemPrompt: String,
        userPrompt: String,
        onStatusUpdate: ((String) -> Unit)?
    ): Result<String> {
        val firstAttempt = llmService.getAiResponse(systemPrompt, userPrompt)
        if (firstAttempt.isSuccess) {
            return firstAttempt
        }

        val error = firstAttempt.exceptionOrNull()
        return when (error) {
            is LLMModelBusyException -> {
                val delaySeconds = error.retryAfterSeconds.coerceAtLeast(1L)
                val statusMessage = "El modelo está ocupado. Reintentando en $delaySeconds segundos..."
                Log.w(tag, statusMessage)
                onStatusUpdate?.invoke(statusMessage)

                delay(delaySeconds * 1000L)

                onStatusUpdate?.invoke("Reintentando consulta con el modelo...")
                val retryAttempt = llmService.getAiResponse(systemPrompt, userPrompt)
                if (retryAttempt.isSuccess) {
                    retryAttempt
                } else {
                    val retryError = retryAttempt.exceptionOrNull()
                    if (retryError is LLMModelBusyException) {
                        Result.failure(Exception("El modelo sigue ocupado después del reintento de $delaySeconds segundos. Por favor intente más tarde."))
                    } else {
                        Result.failure(retryError ?: Exception("Error al reintentar consulta con el modelo."))
                    }
                }
            }
            is LLMDailyQuotaExceededException -> {
                Result.failure(Exception(error.message ?: "Su cuota de tokens del día finalizó. Por favor reintente más tarde."))
            }
            is LLMInsufficientTokensException -> {
                Result.failure(Exception(error.message ?: "Ya no tiene tokens o saldo disponible. Por favor agregue saldo o configure otra API Key con tokens."))
            }
            is LLMInvalidApiKeyException -> {
                Result.failure(Exception(error.message ?: "La API Key configurada no es válida. Por favor verifique la configuración."))
            }
            else -> {
                Result.failure(error ?: Exception("Error al comunicarse con el modelo LLM."))
            }
        }
    }

    internal fun processModelResponse(
        rawResponse: String,
        accounts: List<AccountDTO>,
        creditCards: List<CreditCardDTO>,
        referenceDateTime: LocalDateTime
    ): Result<String> {
        val json = try {
            extractJson(rawResponse)
        } catch (e: Exception) {
            return Result.failure(Exception("No se pudo interpretar la respuesta del modelo: $rawResponse"))
        }

        val type = (json.optString("type") ?: "").trim().uppercase()
        val description = (json.optString("description") ?: "").trim()
        val value = json.optDouble("value", 0.0)
        val dateStr = (json.optString("date") ?: "").trim()
        val creditCardName = (json.optString("credit_card_name") ?: "").trim()
        val accountName = (json.optString("account_name") ?: "").trim()

        if (value <= 0.0) {
            return Result.failure(Exception("El valor de la transacción debe ser mayor a 0."))
        }

        val transactionDate = parseDateTime(dateStr, referenceDateTime)

        return when (type) {
            "BOUGHT" -> executeBought(description, value, transactionDate, creditCardName, creditCards)
            "PAID" -> executePaid(description, value, transactionDate, accountName, accounts)
            else -> Result.failure(Exception("No se pudo clasificar si es una compra o un pago. Por favor especifique claramente en el texto."))
        }
    }

    private fun executeBought(
        description: String,
        value: Double,
        date: LocalDateTime,
        creditCardName: String,
        creditCards: List<CreditCardDTO>
    ): Result<String> {
        if (creditCards.isEmpty()) {
            return Result.failure(Exception("No tiene tarjetas de crédito configuradas para registrar la compra."))
        }

        var matchedCard: CreditCardDTO? = null
        if (creditCardName.isNotBlank()) {
            matchedCard = creditCards.firstOrNull {
                it.name.equals(creditCardName, ignoreCase = true) ||
                        it.name.contains(creditCardName, ignoreCase = true) ||
                        creditCardName.contains(it.name, ignoreCase = true)
            }
        }

        if (matchedCard == null) {
            if (creditCards.size == 1) {
                matchedCard = creditCards.first()
            } else {
                val available = creditCards.joinToString { it.name }
                return Result.failure(Exception("Debe especificar la tarjeta de crédito usada. Disponibles: $available"))
            }
        }

        val name = description.ifBlank { "Compra" }
        val dto = CreditCardBoughtDTO(
            id = 0,
            nameItem = name,
            valueItem = value.toBigDecimal(),
            boughtDate = date,
            codeCreditCard = matchedCard.id,
            endDate = LocalDateTime.MAX,
            cutOutDate = LocalDateTime.now(),
            createDate = LocalDateTime.now(),
            interest = 0.0,
            kind = KindInterestRateEnum.CREDIT_CARD,
            kindOfTax = KindOfTaxEnum.MONTHLY_EFFECTIVE,
            month = 1,
            nameCreditCard = matchedCard.name,
            recurrent = 0
        )
        val created = boughtSms.createByAutoLoad(dto, AutoLoadKind.IA)
        return if (created) {
            Result.success("Compra '(IA) $name' por $$value registrada exitosamente en tarjeta '${matchedCard.name}'.")
        } else {
            Result.failure(Exception("La compra ya se encontraba registrada previamente."))
        }
    }

    private fun executePaid(
        description: String,
        value: Double,
        date: LocalDateTime,
        accountName: String,
        accounts: List<AccountDTO>
    ): Result<String> {
        if (accounts.isEmpty()) {
            return Result.failure(Exception("No tiene cuentas activas configuradas para registrar el pago."))
        }

        var matchedAccount: AccountDTO? = null
        if (accountName.isNotBlank()) {
            matchedAccount = accounts.firstOrNull {
                it.name.equals(accountName, ignoreCase = true) ||
                        it.name.contains(accountName, ignoreCase = true) ||
                        accountName.contains(it.name, ignoreCase = true)
            }
        }

        if (matchedAccount == null) {
            if (accounts.size == 1) {
                matchedAccount = accounts.first()
            } else {
                val available = accounts.joinToString { it.name }
                return Result.failure(Exception("Debe especificar la cuenta usada. Disponibles: $available"))
            }
        }

        val name = description.ifBlank { "Pago" }
        val dto = PaidDTO(
            id = 0,
            itemName = name,
            itemValue = value,
            datePaid = date,
            account = matchedAccount.id,
            recurrent = false,
            end = LocalDateTime.now()
        )
        val created = smsPaid.createByAutoLoad(dto, AutoLoadKind.IA)
        return if (created) {
            Result.success("Pago '(IA) $name' por $$value registrado exitosamente en cuenta '${matchedAccount.name}'.")
        } else {
            Result.failure(Exception("El pago ya se encontraba registrado previamente."))
        }
    }

    private fun parseDateTime(dateStr: String, fallback: LocalDateTime): LocalDateTime {
        if (dateStr.isBlank()) return fallback
        return try {
            LocalDateTime.parse(dateStr)
        } catch (e: Exception) {
            try {
                LocalDate.parse(dateStr).atTime(LocalTime.now())
            } catch (e2: Exception) {
                fallback
            }
        }
    }

    private fun extractJson(raw: String): JSONObject {
        val cleaned = raw.trim()
            .replace("```json", "")
            .replace("```", "")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start != -1 && end != -1 && end > start) {
            return JSONObject(cleaned.substring(start, end + 1))
        }
        return JSONObject(cleaned)
    }

    private fun loadPromptAsset(filename: String): String {
        return try {
            context.assets?.open("prompts/$filename")?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalStateException("Context assets is null")
        } catch (_: Exception) {
            javaClass.classLoader?.getResourceAsStream("prompts/$filename")?.bufferedReader()?.use { it.readText() }
                ?: javaClass.getResourceAsStream("/prompts/$filename")?.bufferedReader()?.use { it.readText() }
                ?: javaClass.classLoader?.getResourceAsStream("assets/prompts/$filename")?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalStateException("No se pudo cargar el archivo de prompt prompts/$filename")
        }
    }
}
