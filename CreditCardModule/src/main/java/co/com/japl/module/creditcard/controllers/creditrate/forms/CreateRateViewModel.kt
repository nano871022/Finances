package co.com.japl.module.creditcard.controllers.creditrate.forms

import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.TaxDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.ITaxPort
import co.com.japl.module.creditcard.R
import co.com.japl.ui.utils.NumbersUtil
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class CreateRateViewModel(private val codeCreditCard:Int?, private val codeCreditRate:Int?, private val creditRateSvc:ITaxPort?, private val creditCardSvc:ICreditCardPort?, private val navCompiler: NavController?): ViewModel() {

    val progress = mutableFloatStateOf(0f)
    val loader = mutableStateOf(true)

    private var _listCreditCards:List<CreditCardDTO> = listOf<CreditCardDTO>()
    private var _creditCardDto:CreditCardDTO? = null
    private var _creditRateDto: TaxDTO? = null
    val creditCards get() = _listCreditCards

    var creditCard = mutableStateOf("")
    var creditCardError = mutableStateOf(false)
    var creditCardKind = mutableStateOf("")
    var creditCardKindError = mutableStateOf(false)
    var month = mutableStateOf("")
    var monthError = mutableStateOf(false)
    var year = mutableStateOf("")
    var yearError = mutableStateOf(false)
    var rate = mutableStateOf("")
    var rateError = mutableStateOf(false)
    var creditRateKind = mutableStateOf("")
    var creditRateKindError = mutableStateOf(false)
    var period = mutableStateOf("")
    var periodError = mutableStateOf(false)
    var status = mutableStateOf(true)
    var periodShow = mutableStateOf(false)

    var save = false
    
    var advanceValue = mutableStateOf("")
    var advanceValueError = mutableStateOf(false)


    fun save() {
        validate()
        if (save) {
            _creditRateDto?.let {
                creditRateSvc?.let { svc ->
                    if (it.id == 0) {
                        create(it)
                    } else {
                        update(it)
                    }
                }
            }
        } else {
            Toast.makeText(
                navCompiler?.context,
                "Por favor verifique los campos requeridos marcados en rojo.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun create(rate:TaxDTO){
        if (creditRateSvc?.create(rate)!!) {
            Toast.makeText(
                navCompiler?.context,
                R.string.toast_successful_insert,
                Toast.LENGTH_SHORT
            ).show()
            navCompiler?.navigateUp()
        } else {
            Toast.makeText(
                navCompiler?.context,
                R.string.toast_unsuccessful_insert,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun update(rate:TaxDTO){
        if (creditRateSvc?.update(rate)!!) {
            Toast.makeText(
                navCompiler?.context,
                R.string.toast_successful_update,
                Toast.LENGTH_SHORT
            ).show()
            navCompiler?.navigateUp()
        } else {
            Toast.makeText(
                navCompiler?.context,
                R.string.toast_dont_successful_update,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun validate(){
       creditCardError.value = creditCard.value.isEmpty()
       creditCardKindError.value = creditCardKind.value.isEmpty()
       monthError.value = month.value.isEmpty() || !NumbersUtil.isNumber(month.value) || month.value.toShort() <= 0
       yearError.value = year.value.isEmpty() || !NumbersUtil.isNumber(year.value) || year.value.toInt() <= 2020
       rateError.value = rate.value.isEmpty() || !NumbersUtil.isNumber(rate.value) || rate.value.toDouble() <= 0
       creditRateKindError.value = creditRateKind.value.isEmpty()
       
       if (periodShow.value) {
           periodError.value = period.value.trim().isEmpty() || !NumbersUtil.isNumber(period.value.trim()) || (period.value.trim().toShortOrNull() ?: 0) <= 0
           advanceValueError.value = advanceValue.value.trim().isEmpty() || !NumbersUtil.isNumber(advanceValue.value.trim()) || (advanceValue.value.trim().toDoubleOrNull() ?: 0.0) <= 0.0
       } else {
           periodError.value = false
           period.value = ""
           advanceValueError.value = false
           advanceValue.value = ""
       }
       
       save = creditCardError.value.not() && creditCardKindError.value.not() && monthError.value.not() && yearError.value.not() && rateError.value.not() && creditRateKindError.value.not()
       if(periodShow.value){
           save = save && periodError.value.not() && advanceValueError.value.not()
       }

       if(save){
           _creditRateDto = TaxDTO(
               codCreditCard = creditCard.value.toInt(),
               kind = KindInterestRateEnum.findByOrdinal(creditCardKind.value?.toShort()?:0),
               month = month.value.toShort(),
               year = year.value.toInt(),
               value = rate.value.toDouble(),
               kindOfTax =  KindOfTaxEnum.findByValue(creditRateKind.value),
               period = if(period.value.isNotEmpty())period.value.toShort() else 0.toShort(),
               status = (if(status.value) 1 else 0).toShort(),
               id = _creditRateDto?.id?:0,
               create = LocalDateTime.now(),
               cashAdvanceValue = if(periodShow.value && advanceValue.value.isNotEmpty()) advanceValue.value.toDouble() else null
           )
       }
    }

    fun reload() {
        viewModelScope.launch {
            progress.floatValue = 0.1f
            execute()
            progress.floatValue = 1.0f
        }
    }

    suspend fun execute() {
        codeCreditCard?.let { code ->
            withContext(Dispatchers.IO) {
                creditCardSvc?.getCreditCard(code)
            }?.let {
                _creditCardDto = it
                creditCard.value = it.id.toString()
            }
            progress.floatValue = 0.3f
        }

        withContext(Dispatchers.IO) {
            creditCardSvc?.getAll()
        }?.let {
            _listCreditCards = it
        }
        progress.floatValue = 0.6f
        loader.value = false

        year.value = LocalDate.now().year.toString()
        month.value = LocalDate.now().monthValue.toString()
        creditRateKind.value = KindOfTaxEnum.ANUAL_EFFECTIVE.getName()
        creditCardKind.value = KindInterestRateEnum.CREDIT_CARD.getCode().toString()

        creditRateSvc?.let { svc ->
            codeCreditCard?.let { code ->
                val yearMonth = YearMonth.of(year.value.toInt(), month.value.toInt()).minusMonths(1)
                withContext(Dispatchers.IO) {
                    svc.get(
                        code,
                        yearMonth.monthValue,
                        yearMonth.year,
                        kind = KindInterestRateEnum.findByOrdinal(
                            creditCardKind.value?.toShort() ?: 0
                        )
                    )
                }?.let {
                    rate.value = it.value.toString()
                }
            }
            codeCreditRate?.let { codeRate ->
                withContext(Dispatchers.IO) {
                    svc.getById(codeRate)
                }?.let {
                    _creditRateDto = it
                    year.value = it.year.toString()
                    month.value = it.month.toString()
                    rate.value = it.value.toString()
                    creditCardKind.value = it.kind.getCode().toString()
                    creditRateKind.value =
                        it.kindOfTax?.getName() ?: KindOfTaxEnum.ANUAL_EFFECTIVE.getName()
                    period.value = it.period.toString()
                    status.value = it.status > 0
                    advanceValue.value = it.cashAdvanceValue?.toString() ?: ""
                    periodShow.value = creditCardKind.value == KindInterestRateEnum.CASH_ADVANCE.toString() || creditCardKind.value == KindInterestRateEnum.CASH_ADVANCE.getCode().toString()
                }
            }
        }
    }
}

