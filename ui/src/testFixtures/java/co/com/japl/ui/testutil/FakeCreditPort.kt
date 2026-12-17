package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.RecapCreditDTO
import co.com.japl.finances.iports.inbounds.credit.ICreditPort
import java.time.YearMonth

class FakeCreditPort(
    private val store: MutableList<CreditDTO> = mutableListOf(),
    private val recap: MutableList<RecapCreditDTO> = mutableListOf()
) : ICreditPort {

    var failOnGetCreditEnable = false
    var failOnGetCreditsEnables = false
    var deleteResult = true
    var deleteCalls = 0
        private set

    override fun getCreditEnable(period: YearMonth): List<CreditDTO> {
        if (failOnGetCreditEnable) throw IllegalStateException("getCreditEnable failed")
        return store.toList()
    }

    override fun delete(id: Int): Boolean {
        deleteCalls++
        return deleteResult && store.removeIf { it.id == id }
    }

    override fun getCreditsEnables(period: YearMonth): List<RecapCreditDTO> {
        if (failOnGetCreditsEnables) throw IllegalStateException("getCreditsEnables failed")
        return recap.toList()
    }

    override fun getCredit(code: Int): CreditDTO? = store.firstOrNull { it.id == code }
}
