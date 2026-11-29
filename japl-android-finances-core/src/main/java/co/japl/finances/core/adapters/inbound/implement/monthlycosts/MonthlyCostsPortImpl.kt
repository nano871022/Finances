package co.japl.finances.core.adapters.inbound.implement.monthlycosts

import co.com.japl.finances.iports.dtos.MonthlyCostsDTO
import co.com.japl.finances.iports.inbounds.monthlycosts.IMonthlyCostsPort
import co.japl.finances.core.usercases.interfaces.monthlycosts.IMonthlyCosts
import java.time.YearMonth
import javax.inject.Inject

class MonthlyCostsPortImpl @Inject constructor(
    private val monthlyCostsUseCase: IMonthlyCosts
) : IMonthlyCostsPort {
    override fun getMonthlyCosts(yearMonth: YearMonth): MonthlyCostsDTO {
        return monthlyCostsUseCase.getMonthlyCosts(yearMonth)
    }
}
