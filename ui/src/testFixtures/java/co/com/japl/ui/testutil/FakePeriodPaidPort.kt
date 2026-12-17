package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.PeriodPaidDTO
import co.com.japl.finances.iports.inbounds.paid.IPeriodPaidPort

class FakePeriodPaidPort(
    private val store: MutableList<PeriodPaidDTO> = mutableListOf()
) : IPeriodPaidPort {

    override fun get(codeAccount: Int): List<PeriodPaidDTO> = store.toList()
}
