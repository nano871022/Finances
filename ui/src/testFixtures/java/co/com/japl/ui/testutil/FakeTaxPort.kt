package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.TaxDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.inbounds.creditcard.ITaxPort
import java.time.LocalDate

class FakeTaxPort(
    private val tax: TaxDTO? = null,
    var createReturns: Boolean = true
) : ITaxPort {

    override fun get(
        codCreditCard: Int,
        month: Int,
        year: Int,
        kind: KindInterestRateEnum
    ): TaxDTO? = tax

    override fun getById(codeCreditRate: Int): TaxDTO? = null

    override fun getByCreditCard(codCreditCard: Int): List<TaxDTO>? = emptyList()

    override fun getByCreditCard(codeCreditCard: Int, cutOff: LocalDate): List<TaxDTO> = emptyList()

    override fun delete(code: Int): Boolean = false

    override fun enable(code: Int): Boolean = false

    override fun disable(code: Int): Boolean = false

    override fun create(dto: TaxDTO): Boolean = createReturns

    override fun update(dto: TaxDTO): Boolean = false

    override fun clone(code: Int): Boolean = false
}