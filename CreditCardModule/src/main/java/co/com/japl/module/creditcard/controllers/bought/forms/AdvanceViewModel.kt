package co.com.japl.module.creditcard.controllers.bought.forms

import android.widget.Toast
import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.CreditCardBoughtDTO
import co.com.japl.finances.iports.dtos.TaxDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.ITaxPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.module.creditcard.R
import co.com.japl.ui.Prefs
import co.com.japl.ui.utils.DateUtils
import co.com.japl.ui.utils.initialFieldState
import co.com.japl.ui.utils.NumbersUtil
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.LocalDateTime

class AdvanceViewModel(private val savedStateHandle: SavedStateHandle?=null, private val codeCreditCard:Int, private val codeBought:Int, private val period:LocalDateTime, private val boughtSvc:IBoughtPort?, private val creditRateSvc:ITaxPort?, private val creditCardSvc:ICreditCardPort?, private val navController: NavController?, private val prefs:Prefs) : ViewModel(){

    private var cutOffDate:LocalDateTime? = null
    private var bought:CreditCardBoughtDTO? = null
    private var validate = false
    private var taxDto:TaxDTO? = null

    val loading = mutableStateOf(true)
    val progress = mutableFloatStateOf(0.0f)

    val isNew = mutableStateOf(true)

    val creditCardName = initialFieldState(
        savedStateHandle!!,
        "FORM_CREDIT_CARD_NAME",
        initialValue = "",
        validator = {it.isNotBlank()},
        onValueChangeCallBack = { bought?.nameCreditCard = it }
    )

    val nameProduct = initialFieldState(
        savedStateHandle!!,
        "FORM_NAME_PRODUCT",
        initialValue = "",
        validator = {it.isNotBlank()},
        onValueChangeCallBack = { bought?.nameItem = it; validate() }
    )

    val valueProduct = initialFieldState(
        savedStateHandle!!,
        "FORM_VALUE_PRODUCT",
        initialValue = "",
        validator = {it.isNotBlank() && NumbersUtil.isNumber(it)},
        onValueChangeCallBack = { bought?.valueItem = NumbersUtil.toBigDecimal(it); validate() }
    )
    val monthProduct = initialFieldState(
        savedStateHandle!!,
        "FORM_MONTH_PRODUCT",
        initialValue = "",
        validator = {it.isNotBlank() && NumbersUtil.isNumber(it) && it.toInt() > 0},
        onValueChangeCallBack = { bought?.month = it.toInt(); validate() }
    )
    val creditRate = initialFieldState(
        savedStateHandle!!,
        "FORM_CREDIT_RATE",
        initialValue = "",
        validator = {it.isNotBlank() && NumbersUtil.isNumber(it)},
        onValueChangeCallBack = { bought?.interest = NumbersUtil.toBigDecimal(it).toDouble() }
    )
    val capitalValue = initialFieldState(
        savedStateHandle!!,
        "FORM_CAPITAL_VALUE",
        initialValue = "",
        validator = {it.isNotBlank() && NumbersUtil.isNumber(it)},
        onValueChangeCallBack = { }
    )
    val dateBought = initialFieldState(
        savedStateHandle!!,
        "FORM_DATE_BOUGHT",
        initialValue = "",
        validator = {it.isNotBlank() && DateUtils.isDateValid(it)},
        onValueChangeCallBack = { bought?.boughtDate = DateUtils.toLocalDateTime2(it) }
    )
    val quoteValue = initialFieldState(
        savedStateHandle!!,
        "FORM_QUOTE_VALUE",
        initialValue = "",
        validator = {it.isNotBlank() && NumbersUtil.isNumber(it)},
        onValueChangeCallBack = { }
    )

    val interestValue = initialFieldState(
        savedStateHandle!!,
        "FORM_INTEREST_VALUE",
        initialValue = "",
        validator = {it.isNotBlank() && NumbersUtil.isNumber(it)},
        onValueChangeCallBack = { }
    )
    val creditRateKind = initialFieldState(
        savedStateHandle!!,
        "FORM_CREDIT_RATE_KIND",
        initialValue = "",
        validator = {it.isNotBlank()},
        onValueChangeCallBack = { }
    )

    var rateMissingHandler: () -> Unit = {
        navController?.let { navController ->
            Toast.makeText(navController.context, R.string.toast_credit_rate_is_not_setting, Toast.LENGTH_SHORT)
                .show().also { navController.popBackStack() }
        }
    }

    fun creditRateEmpty(){
        if(taxDto == null){
            rateMissingHandler()
        }
    }

    @VisibleForTesting
    internal fun setTaxDtoForTest(dto: TaxDTO?) {
        taxDto = dto
    }

    init{
        reload()
    }

    fun clear(){

        nameProduct.reset("")
        valueProduct.reset("")
        monthProduct.reset("")
        creditRate.reset("")
        capitalValue.reset("")
        isNew.value = true
        quoteValue.reset("")
        interestValue.reset("")
    }

    fun create(){
        validate()
        if(validate) {
            boughtSvc?.let {
                if(it.create(bought!!,prefs.simulator)>0) {
                    navController?.let { navController ->
                        Toast.makeText(
                            navController.context,
                            R.string.toast_successful_insert,
                            Toast.LENGTH_SHORT
                        ).show().also {
                            navController.popBackStack()
                        }
                    }
                }else {
                    Toast.makeText(
                        navController?.context,
                        R.string.toast_unsuccessful_insert,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    fun update(){
        validate()
        if(validate) {
            boughtSvc?.let {
                if(it.update(bought!!,prefs.simulator)) {
                    navController?.let { navController ->
                        Toast.makeText(
                            navController.context,
                            R.string.toast_successful_update,
                            Toast.LENGTH_SHORT
                        ).show().also {
                            navController.popBackStack()
                        }
                    }
                }else {
                    Toast.makeText(
                        navController?.context,
                        R.string.toast_dont_successful_update,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }



    fun validate() {
        var value = true
        var month = true

        validate = true

        nameProduct.validate().not().or(nameProduct.error.value).takeIf { it }
            ?.let { validate = false }
        valueProduct.validate().not().or(valueProduct.error.value).takeIf { it }
            ?.let { validate = false; value = false }
        dateBought.validate().not().or(dateBought.error.value).takeIf { it }
            ?.let { validate = false }

        val monthVal = monthProduct.value.value.trim().toIntOrNull() ?: 0
        if (monthVal <= 0) {
            month = false
            validate = false
        }

        val valueVal = NumbersUtil.toDouble(valueProduct.value.value)
        if (valueVal <= 0.0) {
            value = false
            validate = false
        }

        calculateValues(month, value)
        createNewDTO()
    }
    private fun calculateValues(month:Boolean,value: Boolean) {
        if (month && value) {
            val monthInt = monthProduct.value.value.trim().toIntOrNull() ?: 0
            val valBigDecimal = NumbersUtil.toBigDecimal(valueProduct.value.value)
            if (monthInt <= 0 || valBigDecimal.toDouble() <= 0.0) {
                return
            }
            boughtSvc?.let {
                taxDto?.let { taxDto ->
                    val quoteBought = it.quoteValue(
                        taxDto?.id!!,
                        monthInt.toShort(),
                        valBigDecimal.toDouble(),
                        taxDto?.kindOfTax!!,
                        taxDto?.kind!!
                    )
                    val interestBought = it.interestValue(
                        taxDto?.id!!,
                        monthInt.toShort(),
                        valBigDecimal.toDouble(),
                        taxDto?.kindOfTax!!,
                        taxDto?.kind!!
                    )
                    val capitalBought = it.capitalValue(
                        taxDto?.id!!,
                        monthInt.toShort(),
                        valBigDecimal.toDouble(),
                        taxDto?.kindOfTax!!,
                        taxDto?.kind!!
                    )
                    quoteValue.onValueChange(NumbersUtil.COPtoString(quoteBought))
                    interestValue.onValueChange(NumbersUtil.COPtoString(interestBought))
                    capitalValue.onValueChange(NumbersUtil.COPtoString(capitalBought))
                }
            }

        }
    }
    private fun createNewDTO(){
        if(validate && taxDto != null){
            bought = CreditCardBoughtDTO(
                codeCreditCard = codeCreditCard,
                id = codeBought,
                nameItem = nameProduct.value.value,
                valueItem = NumbersUtil.toBigDecimal(valueProduct.value.value),
                month = NumbersUtil.toLong(monthProduct.value.value).toInt(),
                boughtDate = DateUtils.toLocalDateTime2(dateBought.value.value),
                createDate = LocalDateTime.now(),
                endDate = LocalDateTime.MAX,
                cutOutDate = cutOffDate?:period,
                interest = NumbersUtil.toBigDecimal(creditRate.value.value).toDouble(),
                kind = KindInterestRateEnum.CASH_ADVANCE,
                kindOfTax = taxDto?.kindOfTax!!,
                nameCreditCard = creditCardName.value.value,
                recurrent = 0
            )
        }


    }

    fun reload()= runBlocking {
        progress.floatValue = 0.1f
        execute()
        progress.floatValue = 1.0f
        loading.value = false
    }

    suspend fun execute(){
        progress.floatValue = 0.2f
        dateBought.onValueChange( DateUtils.localDateToStringDate(LocalDate.now()))
        progress.floatValue = 0.3f
        creditCardSvc?.let {
            it.getCreditCard(codeCreditCard)?.let {
                creditCardName.onValueChange( it.name)
                DateUtils.cutOff(it.cutOffDay, period.toLocalDate())?.let {
                    cutOffDate = it
                }
                progress.floatValue = 0.5f
            }
        }

        creditRateSvc?.let {
            it.get(codeCreditCard,cutOffDate?.monthValue?:period.monthValue,cutOffDate?.year?:period.year,KindInterestRateEnum.CASH_ADVANCE)?.let {
                taxDto = it
                creditRate.onValueChange(it.value.toString())
                creditRateKind.onValueChange(it.kindOfTax?.getName()?: KindOfTaxEnum.MONTHLY_EFFECTIVE.value)
                monthProduct.onValueChange(it.period.toString())
                navController?.let {
                    nameProduct.onValueChange(it.context.getString(R.string.CASH_ADVANCE))
                }
                progress.floatValue = 0.8f
            }
            creditRateEmpty()
        }

        boughtSvc?.let {
            if(codeBought > 0) {
                it.getById(codeBought, prefs.simulator)?.let {
                    bought = it

                    dateBought.onValueChange(DateUtils.localDateTimeToStringDate(it.boughtDate))
                    nameProduct.onValueChange(it.nameItem)
                    valueProduct.onValueChange(NumbersUtil.toString(it.valueItem))
                    monthProduct.onValueChange(it.month.toString())
                    validate()
                    isNew.value = false
                }
            }
        }
    }


}

