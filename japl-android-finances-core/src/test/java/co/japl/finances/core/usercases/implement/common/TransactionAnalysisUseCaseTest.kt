package co.japl.finances.core.usercases.implement.common

import android.content.ContextWrapper
import android.content.SharedPreferences
import android.content.res.AssetManager
import co.com.japl.finances.iports.dtos.AccountDTO
import co.com.japl.finances.iports.dtos.CreditCardBoughtDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.PaidDTO
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.ui.Prefs
import co.japl.finances.core.enums.AutoLoadKind
import co.japl.finances.core.usercases.interfaces.creditcard.bought.lists.IBoughtSms
import co.japl.finances.core.usercases.interfaces.paid.ISms2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

class TransactionAnalysisUseCaseTest {

    @Mock
    private lateinit var llmService: ILLMService

    @Mock
    private lateinit var accountPort: IAccountPort

    @Mock
    private lateinit var creditCardPort: ICreditCardPort

    @Mock
    private lateinit var assetManager: AssetManager

    private val fakeSharedPrefs = FakeSharedPreferences()

    private val fakeContext = object : ContextWrapper(null) {
        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = fakeSharedPrefs
        override fun getAssets(): AssetManager = assetManager
    }

    private lateinit var prefs: Prefs

    private var boughtSmsCreatedDto: CreditCardBoughtDTO? = null
    private var boughtSmsCreatedKind: AutoLoadKind? = null
    private val fakeBoughtSms = object : IBoughtSms {
        override fun createByAutoLoad(dto: CreditCardBoughtDTO, kind: AutoLoadKind): Boolean {
            boughtSmsCreatedDto = dto
            boughtSmsCreatedKind = kind
            return true
        }
    }

    private var smsPaidCreatedDto: PaidDTO? = null
    private var smsPaidCreatedKind: AutoLoadKind? = null
    private val fakeSmsPaid = object : ISms2 {
        override fun createByAutoLoad(dto: PaidDTO, kind: AutoLoadKind): Boolean {
            smsPaidCreatedDto = dto
            smsPaidCreatedKind = kind
            return true
        }
    }

    private lateinit var useCase: TransactionAnalysisUseCase

    private fun createCreditCard(id: Int, name: String) = CreditCardDTO(
        id = id,
        name = name,
        maxQuotes = 12,
        cutOffDay = 15,
        warningValue = BigDecimal.TEN,
        create = LocalDateTime.now(),
        status = true,
        interest1Quote = false,
        interest1NotQuote = false
    )

    private fun createAccount(id: Int, name: String) = AccountDTO(
        id = id,
        name = name,
        create = LocalDate.now(),
        active = true
    )

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        fakeSharedPrefs.clearAll()
        prefs = Prefs(fakeContext)
        boughtSmsCreatedDto = null
        boughtSmsCreatedKind = null
        smsPaidCreatedDto = null
        smsPaidCreatedKind = null
        useCase = TransactionAnalysisUseCase(
            fakeContext,
            prefs,
            llmService,
            accountPort,
            creditCardPort,
            fakeBoughtSms,
            fakeSmsPaid
        )
    }

    @Test
    fun isLlmConfigured_returnsFalse_whenDisabledOrEmptyKey() {
        prefs.llmEnabled = false
        prefs.llmApiKey = ""
        assertFalse(useCase.isLlmConfigured())

        prefs.llmEnabled = true
        prefs.llmApiKey = ""
        assertFalse(useCase.isLlmConfigured())
    }

    @Test
    fun isLlmConfigured_returnsTrue_whenEnabledAndHasKey() {
        prefs.llmEnabled = true
        prefs.llmApiKey = "my-secret-key"
        assertTrue(useCase.isLlmConfigured())
    }

    @Test
    fun processModelResponse_boughtWithSingleCreditCard_assignsAutomaticallyAndUsesKindIA() {
        val cards = listOf(createCreditCard(1, "Visa"))
        val accounts = listOf(createAccount(1, "Ahorros"))
        val now = LocalDateTime.of(2026, 11, 28, 12, 0)
        val jsonResponse = """
            {"type": "BOUGHT", "description": "Tenis", "value": 70000.0, "date": "2026-11-27T12:00:00", "credit_card_name": "", "account_name": ""}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isSuccess)
        assertEquals(AutoLoadKind.IA, boughtSmsCreatedKind)
        assertEquals("Tenis", boughtSmsCreatedDto?.nameItem)
        assertEquals(70000.0.toBigDecimal(), boughtSmsCreatedDto?.valueItem)
        assertEquals(1, boughtSmsCreatedDto?.codeCreditCard)
    }

    @Test
    fun processModelResponse_boughtWithMultipleCreditCards_andCardSpecified_assignsMatchingCard() {
        val cards = listOf(createCreditCard(1, "Visa"), createCreditCard(2, "Mastercard"))
        val accounts = emptyList<AccountDTO>()
        val now = LocalDateTime.of(2026, 11, 28, 12, 0)
        val jsonResponse = """
            {"type": "BOUGHT", "description": "Tenis", "value": 70000.0, "date": "2026-11-28T12:00:00", "credit_card_name": "Mastercard", "account_name": ""}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isSuccess)
        assertEquals(AutoLoadKind.IA, boughtSmsCreatedKind)
        assertEquals(2, boughtSmsCreatedDto?.codeCreditCard)
    }

    @Test
    fun processModelResponse_boughtWithMultipleCreditCards_andNoCardSpecified_returnsFailure() {
        val cards = listOf(createCreditCard(1, "Visa"), createCreditCard(2, "Mastercard"))
        val accounts = emptyList<AccountDTO>()
        val now = LocalDateTime.now()
        val jsonResponse = """
            {"type": "BOUGHT", "description": "Tenis", "value": 70000.0, "date": "2026-11-28T12:00:00", "credit_card_name": "", "account_name": ""}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Debe especificar la tarjeta de crédito usada") == true)
    }

    @Test
    fun processModelResponse_paidWithSingleAccount_assignsAutomaticallyAndUsesKindIA() {
        val accounts = listOf(createAccount(10, "Bancolombia"))
        val cards = emptyList<CreditCardDTO>()
        val now = LocalDateTime.of(2026, 11, 28, 12, 0)
        val jsonResponse = """
            {"type": "PAID", "description": "Servicios publicos", "value": 80000.0, "date": "2026-11-28T12:00:00", "credit_card_name": "", "account_name": ""}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isSuccess)
        assertEquals(AutoLoadKind.IA, smsPaidCreatedKind)
        assertEquals("Servicios publicos", smsPaidCreatedDto?.itemName)
        assertEquals(80000.0, smsPaidCreatedDto?.itemValue ?: 0.0, 0.001)
        assertEquals(10, smsPaidCreatedDto?.account)
    }

    @Test
    fun processModelResponse_paidWithMultipleAccounts_andAccountSpecified_assignsMatchingAccount() {
        val accounts = listOf(createAccount(10, "Bancolombia"), createAccount(20, "Davivienda"))
        val cards = emptyList<CreditCardDTO>()
        val now = LocalDateTime.of(2026, 11, 28, 12, 0)
        val jsonResponse = """
            {"type": "PAID", "description": "Servicios publicos", "value": 80000.0, "date": "2026-11-28T12:00:00", "credit_card_name": "", "account_name": "Davivienda"}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isSuccess)
        assertEquals(AutoLoadKind.IA, smsPaidCreatedKind)
        assertEquals(20, smsPaidCreatedDto?.account)
    }

    @Test
    fun processModelResponse_paidWithMultipleAccounts_andNoAccountSpecified_returnsFailure() {
        val accounts = listOf(createAccount(10, "Bancolombia"), createAccount(20, "Davivienda"))
        val cards = emptyList<CreditCardDTO>()
        val now = LocalDateTime.now()
        val jsonResponse = """
            {"type": "PAID", "description": "Servicios publicos", "value": 80000.0, "date": "2026-11-28T12:00:00", "credit_card_name": "", "account_name": ""}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Debe especificar la cuenta usada") == true)
    }

    @Test
    fun processModelResponse_cleansMarkdownJsonBlocks() {
        val accounts = listOf(createAccount(10, "Bancolombia"))
        val cards = emptyList<CreditCardDTO>()
        val now = LocalDateTime.of(2026, 11, 28, 12, 0)
        val rawResponse = "```json\n{\"type\": \"PAID\", \"description\": \"Luz\", \"value\": 45000.0, \"date\": \"2026-11-28T12:00:00\", \"credit_card_name\": \"\", \"account_name\": \"\"}\n```"

        val result = useCase.processModelResponse(rawResponse, accounts, cards, now)

        assertTrue(result.isSuccess)
        assertEquals(AutoLoadKind.IA, smsPaidCreatedKind)
        assertEquals("Luz", smsPaidCreatedDto?.itemName)
    }

    @Test
    fun processModelResponse_unknownType_returnsFailure() {
        val accounts = listOf(createAccount(10, "Bancolombia"))
        val cards = listOf(createCreditCard(1, "Visa"))
        val now = LocalDateTime.now()
        val jsonResponse = """
            {"type": "UNKNOWN", "description": "Algo", "value": 10000.0, "date": "2026-11-28T12:00:00", "credit_card_name": "", "account_name": ""}
        """.trimIndent()

        val result = useCase.processModelResponse(jsonResponse, accounts, cards, now)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("No se pudo clasificar") == true)
    }

    @Test
    fun analyzeAndExecute_whenLlmNotConfigured_returnsFailure() = kotlinx.coroutines.runBlocking {
        prefs.llmEnabled = false
        val result = useCase.analyzeAndExecute("compra de 50000")
        assertTrue(result.isFailure)
    }

    @Test
    fun analyzeAndExecute_successFlow() = kotlinx.coroutines.runBlocking {
        prefs.llmEnabled = true
        prefs.llmApiKey = "api-key"

        val sysStream = "System instructions <role>assistant</role>".byteInputStream()
        val userStream = "<transaction_request>{USER_INPUT} {CURRENT_DATE} {ACCOUNTS_LIST} {CREDIT_CARDS_LIST}</transaction_request>".byteInputStream()
        `when`(assetManager.open("prompts/system_prompt.txt")).thenReturn(sysStream)
        `when`(assetManager.open("prompts/user_prompt.txt")).thenReturn(userStream)

        val accounts = listOf(createAccount(1, "Ahorros"))
        val cards = listOf(createCreditCard(1, "Visa"))
        `when`(accountPort.getAllActive()).thenReturn(accounts)
        `when`(creditCardPort.getAll()).thenReturn(cards)

        val mockLlmResponse = """{"type": "BOUGHT", "description": "Zapatos", "value": 90000.0, "date": "2026-11-28T10:00:00", "credit_card_name": "", "account_name": ""}"""
        `when`(llmService.getAiResponse(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.isNull()))
            .thenReturn(Result.success(mockLlmResponse))

        val result = useCase.analyzeAndExecute("compra de zapatos 90000")
        assertTrue(result.isSuccess)
        assertEquals(AutoLoadKind.IA, boughtSmsCreatedKind)
        assertEquals("Zapatos", boughtSmsCreatedDto?.nameItem)
    }

    @Test
    fun analyzeAndExecute_modelBusy_retriesAndSucceeds() = kotlinx.coroutines.runBlocking {
        prefs.llmEnabled = true
        prefs.llmApiKey = "api-key"

        val sysStream = "System instructions".byteInputStream()
        val userStream = "{USER_INPUT} {CURRENT_DATE} {ACCOUNTS_LIST} {CREDIT_CARDS_LIST}".byteInputStream()
        `when`(assetManager.open("prompts/system_prompt.txt")).thenReturn(sysStream)
        `when`(assetManager.open("prompts/user_prompt.txt")).thenReturn(userStream)

        val accounts = listOf(createAccount(1, "Ahorros"))
        val cards = listOf(createCreditCard(1, "Visa"))
        `when`(accountPort.getAllActive()).thenReturn(accounts)
        `when`(creditCardPort.getAll()).thenReturn(cards)

        val busyError = co.com.japl.finances.iports.exceptions.llm.LLMModelBusyException(1L, "Busy")
        val successResponse = """{"type": "BOUGHT", "description": "Zapatos", "value": 90000.0, "date": "2026-11-28T10:00:00", "credit_card_name": "", "account_name": ""}"""

        `when`(llmService.getAiResponse(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.isNull()))
            .thenReturn(Result.failure(busyError))
            .thenReturn(Result.success(successResponse))

        var statusReceived: String? = null
        val result = useCase.analyzeAndExecute("compra de zapatos 90000") {
            statusReceived = it
        }

        assertTrue(result.isSuccess)
        assertTrue(statusReceived != null)
    }

    @Test
    fun analyzeAndExecute_dailyQuotaExceeded_returnsDailyQuotaMessage() = kotlinx.coroutines.runBlocking {
        prefs.llmEnabled = true
        prefs.llmApiKey = "api-key"

        `when`(assetManager.open("prompts/system_prompt.txt")).thenReturn("sys".byteInputStream())
        `when`(assetManager.open("prompts/user_prompt.txt")).thenReturn("{USER_INPUT} {CURRENT_DATE} {ACCOUNTS_LIST} {CREDIT_CARDS_LIST}".byteInputStream())

        val quotaError = co.com.japl.finances.iports.exceptions.llm.LLMDailyQuotaExceededException("mañana")
        `when`(llmService.getAiResponse(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.isNull()))
            .thenReturn(Result.failure(quotaError))

        val result = useCase.analyzeAndExecute("compra de algo")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("cuota de tokens del día finalizó") == true)
    }

    @Test
    fun analyzeAndExecute_insufficientTokens_returnsInsufficientTokensMessage() = kotlinx.coroutines.runBlocking {
        prefs.llmEnabled = true
        prefs.llmApiKey = "api-key"

        `when`(assetManager.open("prompts/system_prompt.txt")).thenReturn("sys".byteInputStream())
        `when`(assetManager.open("prompts/user_prompt.txt")).thenReturn("{USER_INPUT} {CURRENT_DATE} {ACCOUNTS_LIST} {CREDIT_CARDS_LIST}".byteInputStream())

        val tokensError = co.com.japl.finances.iports.exceptions.llm.LLMInsufficientTokensException()
        `when`(llmService.getAiResponse(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.isNull()))
            .thenReturn(Result.failure(tokensError))

        val result = useCase.analyzeAndExecute("compra de algo")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Ya no tiene tokens o saldo disponible") == true)
    }

    private class FakeSharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        fun clearAll() {
            data.clear()
        }

        override fun getAll(): MutableMap<String, *> = data
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = data[key] as? MutableSet<String> ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun edit(): SharedPreferences.Editor = FakeEditor(data)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

        private class FakeEditor(private val map: MutableMap<String, Any?>) : SharedPreferences.Editor {
            private val temp = mutableMapOf<String, Any?>()
            override fun putString(key: String?, value: String?): SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor { key?.let { temp[it] = values }; return this }
            override fun putInt(key: String?, value: Int): SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
            override fun putLong(key: String?, value: Long): SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor { key?.let { temp[it] = value }; return this }
            override fun remove(key: String?): SharedPreferences.Editor { key?.let { temp.remove(it) }; return this }
            override fun clear(): SharedPreferences.Editor { temp.clear(); return this }
            override fun commit(): Boolean { map.putAll(temp); return true }
            override fun apply() { map.putAll(temp) }
        }
    }
}
