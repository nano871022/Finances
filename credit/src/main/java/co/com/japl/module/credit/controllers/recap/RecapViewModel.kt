package co.com.japl.module.credit.controllers.recap

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.RecapCreditDTO
import co.com.japl.finances.iports.inbounds.credit.ICreditPort
import co.com.japl.module.credit.navigations.CreditList
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.YearMonth
import androidx.lifecycle.SavedStateHandle
import javax.inject.Inject

@HiltViewModel
class RecapViewModel @Inject constructor(
    private val creditsSvc:ICreditPort?, 
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val yearMonth: YearMonth = savedStateHandle.get<String>("YEAR_MONTH")?.let { YearMonth.parse(it) } ?: YearMonth.now()
    var navController: NavController? = null

    val loader = mutableStateOf(true)
    val progress = mutableFloatStateOf(0f)
    val listCredits = mutableStateListOf<RecapCreditDTO>()

    fun addCredit() {
        navController?.let( CreditList::addCredit)
    }

    fun detailCredits() {
        navController?.let(CreditList::detailCredits)
    }

    fun periodCredits() {
        navController?.let(CreditList::periodCredits)
    }

    fun execute() = viewModelScope.launch {
        progress.floatValue = 0.1f
        load()
        progress.floatValue = 1f
    }

    suspend fun load() {
        try {
            creditsSvc?.let { svc ->
                progress.floatValue = 0.2f
                val result = withContext(Dispatchers.IO) {
                    svc.getCreditsEnables(yearMonth)
                }
                progress.floatValue = 0.7f
                listCredits.clear()
                progress.floatValue = 0.8f
                listCredits.addAll(result)
            }
        } catch (e: Exception) {
            android.util.Log.e(javaClass.simpleName, "load recap failed", e)
        } finally {
            progress.floatValue = 0.9f
            loader.value = false
        }
    }

}
