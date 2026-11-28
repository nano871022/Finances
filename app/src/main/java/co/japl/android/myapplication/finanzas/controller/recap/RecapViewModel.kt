package co.japl.android.myapplication.finanzas.controller.recap

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.RecapDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.common.ITransactionAnalysisPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.recap.IRecapPort
import co.com.japl.ui.Prefs
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import javax.inject.Inject

class RecapViewModel @Inject constructor(
    private var recapSvc: IRecapPort? = null,
    private var boughtCreditCard: IBoughtPort? = null,
    private val prefs: Prefs,
    private val accountSvc: IAccountPort? = null,
    private val creditCardSvc: ICreditCardPort? = null,
    private val transactionAnalysisSvc: ITransactionAnalysisPort? = null,
    val navController: NavController? = null
) : ViewModel() {

    val cache = mutableStateOf(prefs.simulator)
    val msgInitial = mutableStateOf(prefs.msgInitial)
    private var _recap: RecapDTO? = null

    val hasAccounts = mutableStateOf(false)
    val hasCreditCards = mutableStateOf(false)

    private var _currentProgress = mutableFloatStateOf(0f)
    private var _loading = mutableStateOf(true)

    val currentProgress get() = _currentProgress.value
    val loading get() = _loading.value
    val recap get() = _recap

    val totalInbound: Double get() = _recap?.totalInputs ?: 0.0
    val totalSaved: Double get() = _recap?.projectionSaved ?: 0.0
    val projectionsValue: Double get() = _recap?.projectionNext ?: 0.0
    val totalPayed: Double get() = _recap?.totalPaid ?: 0.0
    val totalCredits: Double get() = _recap?.totalQuoteCredit ?: 0.0
    val totalCreditCard: Double get() = _recap?.totalQuoteCreditCard ?: 0.0
    val warningValue: Double get() = _recap?.warningValueCreditCard ?: 0.0
    val totalToPay: Double get() = totalPayed + totalCredits + totalCreditCard

    val isLlmConfigured: Boolean get() = transactionAnalysisSvc?.isLlmConfigured() ?: (prefs.llmEnabled && prefs.llmApiKey.isNotBlank())

    val showAiInputDialog = mutableStateOf(false)
    val aiInputText = mutableStateOf("")
    val aiProcessing = mutableStateOf(false)
    val aiErrorMessage = mutableStateOf<String?>(null)
    val aiStatusMessage = mutableStateOf<String?>(null)

    fun clearAiInput() {
        aiInputText.value = ""
        aiErrorMessage.value = null
        aiStatusMessage.value = null
        aiProcessing.value = false
    }

    fun processAiTransaction(context: Context) {
        val text = aiInputText.value.trim()
        if (text.isEmpty()) return
        aiProcessing.value = true
        aiErrorMessage.value = null
        aiStatusMessage.value = null
        viewModelScope.launch {
            val result = transactionAnalysisSvc?.analyzeAndExecute(text) { status ->
                aiStatusMessage.value = status
            }
            aiProcessing.value = false
            aiStatusMessage.value = null
            result?.fold(
                onSuccess = { message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    clearAiInput()
                    showAiInputDialog.value = false
                    reload()
                },
                onFailure = { error ->
                    aiErrorMessage.value = error.message ?: "Error al procesar la transacción"
                }
            ) ?: run {
                aiErrorMessage.value = "Servicio no disponible"
            }
        }
    }

    fun setRecap(recap: RecapDTO) {
        _recap = recap
    }

    fun getCreditCards(): List<CreditCardDTO> {
        return creditCardSvc?.getAll().orEmpty()
    }

    fun reload() = runBlocking {
        getRecap()
        _loading.value = false
        _currentProgress.value = 1f
    }

    suspend fun getRecap() = coroutineScope {
        launch {
            _currentProgress.value = 0.2f
            boughtCreditCard?.fixDataProcess()
            _currentProgress.value = 0.3f
            _recap = recapSvc?.getTotalValues(LocalDate.now(), cache.value)
            hasAccounts.value = accountSvc?.getAllActive().orEmpty().isNotEmpty()
            hasCreditCards.value = creditCardSvc?.getAll().orEmpty().isNotEmpty()
            _currentProgress.value = 0.8f
        }
    }
}
