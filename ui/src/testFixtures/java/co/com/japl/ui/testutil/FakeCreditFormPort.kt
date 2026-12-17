package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.inbounds.credit.ICreditFormPort
import java.math.BigDecimal

class FakeCreditFormPort(
    private val store: MutableList<CreditDTO> = mutableListOf()
) : ICreditFormPort {

    var quoteResult: BigDecimal = BigDecimal("120.50")
    var saveResult = true
    var failOnSave = false
    var saveCalls = 0
        private set
    var lastSaved: CreditDTO? = null
        private set

    override fun save(credit: CreditDTO): Int {
        saveCalls++
        if (failOnSave) throw IllegalStateException("save failed")
        lastSaved = credit
        if (!saveResult) return 0
        val index = store.indexOfFirst { it.id == credit.id && credit.id > 0 }
        if (index >= 0) {
            store[index] = credit
            return credit.id
        }
        val id = if (credit.id > 0) credit.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(credit.copy(id = id))
        return id
    }

    override fun calculateQuoteCredit(
        value: BigDecimal,
        rate: Double,
        kindRate: KindOfTaxEnum,
        month: Int
    ): BigDecimal = quoteResult

    override fun findCreditById(id: Int): CreditDTO? = store.firstOrNull { it.id == id }
}
