package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.CheckPaymentDTO
import co.com.japl.finances.iports.dtos.PeriodCheckPaymentDTO
import co.com.japl.finances.iports.inbounds.paid.ICheckPaymentPort
import java.time.YearMonth

class FakeCheckPaymentPort : ICheckPaymentPort {

    var periods: List<PeriodCheckPaymentDTO> = emptyList()
    var checkPayments: List<CheckPaymentDTO> = emptyList()
    var checkPaymentsByPeriod: MutableMap<YearMonth, List<CheckPaymentDTO>> = mutableMapOf()

    override fun getPeriodsPayment(): List<PeriodCheckPaymentDTO> = periods

    override fun getCheckPayments(period: YearMonth): List<CheckPaymentDTO> {
        return checkPaymentsByPeriod[period] ?: checkPayments
    }
}
