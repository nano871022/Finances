package co.japl.android.myapplication.finanzas.controller.recap

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.RecapDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.recap.IRecapPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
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
