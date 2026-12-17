package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.BoughtCreditCardPeriodDTO
import co.com.japl.finances.iports.dtos.CreditCardBoughtItemDTO
import co.com.japl.finances.iports.dtos.CreditCardBoughtListDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.RecapCreditCardBoughtListDTO
import co.com.japl.finances.iports.inbounds.creditcard.bought.lists.IBoughtListPort
import java.time.LocalDateTime

class FakeBoughtListPort : IBoughtListPort {

    var boughtListResponse: CreditCardBoughtListDTO = CreditCardBoughtListDTO(
        list = emptyList(),
        recap = RecapCreditCardBoughtListDTO()
    )
    var periodList: List<BoughtCreditCardPeriodDTO> = emptyList()
    var recurrentList: List<CreditCardBoughtItemDTO> = emptyList()
    var allBoughtsList: List<CreditCardBoughtItemDTO> = emptyList()

    var deleteResult: Boolean = true
    var restoreResult: Boolean = true
    var restoreEndDateResult: Boolean = true
    var endingRecurrentPaymentResult: Boolean = true
    var endingPaymentResult: Boolean = true
    var updateRecurrentValueResult: Boolean = true
    var differntInstallmentResult: Boolean = true
    var cloneResult: Boolean = true
    var reactivateRecurrentResult: Boolean = true
    var changeQuotasResult: Boolean = true

    var lastDeletedCode: Int? = null
    var lastRestoredCode: Int? = null

    override fun getBoughtList(creditCardDTO: CreditCardDTO, cutOff: LocalDateTime, cache: Boolean): CreditCardBoughtListDTO {
        return boughtListResponse
    }

    override fun getBoughtPeriodList(idCreditCard: Int, cache: Boolean): List<BoughtCreditCardPeriodDTO> {
        return periodList
    }

    override fun delete(codeBought: Int, cache: Boolean): Boolean {
        lastDeletedCode = codeBought
        return deleteResult
    }

    override fun restore(codeBought: Int, cache: Boolean): Boolean {
        lastRestoredCode = codeBought
        return restoreResult
    }

    override fun restoreEndDate(codeBought: Int, cache: Boolean): Boolean = restoreEndDateResult

    override fun endingRecurrentPayment(codeBought: Int, cutOff: LocalDateTime): Boolean = endingRecurrentPaymentResult

    override fun endingPayment(codeBought: Int, message: String, cutOff: LocalDateTime): Boolean = endingPaymentResult

    override fun updateRecurrentValue(codeBought: Int, value: Double, cutOff: LocalDateTime, cache: Boolean): Boolean = updateRecurrentValueResult

    override fun differntInstallment(codeBought: Int, value: Long, cutOff: LocalDateTime, cache: Boolean): Boolean = differntInstallmentResult

    override fun clone(codeBought: Int, cache: Boolean): Boolean = cloneResult

    override fun getAllRecurrent(idCreditCard: Int): List<CreditCardBoughtItemDTO> = recurrentList

    override fun reactivateRecurrent(codeBought: Int): Boolean = reactivateRecurrentResult

    override fun changeQuotas(codeBought: Int, months: Int, cache: Boolean): Boolean = changeQuotasResult

    override fun getAllBoughts(): List<CreditCardBoughtItemDTO> = allBoughtsList
}
