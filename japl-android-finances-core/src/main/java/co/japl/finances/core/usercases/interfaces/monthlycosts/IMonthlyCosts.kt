package co.japl.finances.core.usercases.interfaces.monthlycosts

import co.com.japl.finances.iports.dtos.MonthlyCostsDTO
import java.time.YearMonth

interface IMonthlyCosts {
    fun getMonthlyCosts(yearMonth: YearMonth): MonthlyCostsDTO
}
