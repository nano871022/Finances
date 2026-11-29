package co.com.japl.finances.iports.inbounds.monthlycosts

import co.com.japl.finances.iports.dtos.MonthlyCostsDTO
import java.time.YearMonth

interface IMonthlyCostsPort {
    fun getMonthlyCosts(yearMonth: YearMonth): MonthlyCostsDTO
}
