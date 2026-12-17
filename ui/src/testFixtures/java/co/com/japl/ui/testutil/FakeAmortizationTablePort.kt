package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.AmortizationRowDTO
import co.com.japl.finances.iports.enums.KindAmortization
import co.com.japl.finances.iports.inbounds.credit.IAmortizationTablePort

class FakeAmortizationTablePort(
    private val rows: MutableList<AmortizationRowDTO> = mutableListOf(),
    var failOnGetAmortization: Boolean = false
) : IAmortizationTablePort {

    var getAmortizationCalls = 0
        private set

    override fun getAmortization(
        code: Int,
        kind: KindAmortization,
        cache: Boolean
    ): List<AmortizationRowDTO> {
        getAmortizationCalls++
        if (failOnGetAmortization) throw IllegalStateException("getAmortization failed")
        return rows.toList()
    }
}
