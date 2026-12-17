package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.PeriodCreditDTO
import co.com.japl.finances.iports.inbounds.credit.IPeriodCreditPort

class FakePeriodCreditPort(
    private val records: MutableList<PeriodCreditDTO> = mutableListOf(),
    var failOnGetRecords: Boolean = false
) : IPeriodCreditPort {

    override fun getRecords(): List<PeriodCreditDTO> {
        if (failOnGetRecords) throw IllegalStateException("getRecords failed")
        return records.toList()
    }
}
