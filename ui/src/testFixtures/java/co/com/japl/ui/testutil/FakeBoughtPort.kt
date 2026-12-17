package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.CreditCardBoughtDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.RecapMonthly
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import java.time.LocalDateTime

class FakeBoughtPort : IBoughtPort {

    val store: MutableList<CreditCardBoughtDTO> = mutableListOf()
    var recap: RecapMonthly? = null
    var currentPeriodList: List<Pair<String, Double>>? = emptyList()
    var createResult: Int = 1
    var updateResult: Boolean = true
    var quoteValueResult: Double = 0.0
    var capitalValueResult: Double = 0.0
    var interestValueResult: Double = 0.0
    var endingRecurrentPaymentResult: Boolean = true
    var fixDataProcessCalled: Boolean = false

    override fun getRecap(creditCard: CreditCardDTO, cutOffDate: LocalDateTime, cache: Boolean): RecapMonthly? = recap

    override fun getBoughtCurrentPeriodList(creditCardDTO: CreditCardDTO, cutOff: LocalDateTime, cache: Boolean): List<Pair<String, Double>>? = currentPeriodList

    override fun create(creditCardBoughtDTO: CreditCardBoughtDTO, cache: Boolean): Int {
        store.add(creditCardBoughtDTO)
        return if (createResult > 0) createResult else (store.maxOfOrNull { it.id } ?: 0) + 1
    }

    override fun update(creditCardBoughtDTO: CreditCardBoughtDTO, cache: Boolean): Boolean {
        val index = store.indexOfFirst { it.id == creditCardBoughtDTO.id }
        if (index >= 0) {
            store[index] = creditCardBoughtDTO
        } else {
            store.add(creditCardBoughtDTO)
        }
        return updateResult
    }

    override fun quoteValue(codeCreditRate: Int, months: Short, value: Double, kindOfTax: KindOfTaxEnum, kindOfInterest: KindInterestRateEnum): Double = quoteValueResult

    override fun capitalValue(codeCreditRate: Int, months: Short, value: Double, kindOfTax: KindOfTaxEnum, kindOfInterest: KindInterestRateEnum): Double = capitalValueResult

    override fun interestValue(codeCreditRate: Int, months: Short, value: Double, kindOfTax: KindOfTaxEnum, kindOfInterest: KindInterestRateEnum): Double = interestValueResult

    override fun getById(codeBought: Int, cache: Boolean): CreditCardBoughtDTO? = store.firstOrNull { it.id == codeBought }

    override fun endingRecurrentPayment(codeBought: Int, cutOff: LocalDateTime): Boolean = endingRecurrentPaymentResult

    override fun fixDataProcess() {
        fixDataProcessCalled = true
    }
}
