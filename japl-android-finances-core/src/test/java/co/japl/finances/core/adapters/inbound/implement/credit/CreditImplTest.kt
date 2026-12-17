package co.japl.finances.core.adapters.inbound.implement.credit

import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.RecapCreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.enums.KindPaymentsEnums
import co.japl.finances.core.usercases.interfaces.credit.ICredit
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class CreditImplTest {

    @Test
    fun testWhenPeriodIsFutureMonthThenGetCreditEnableReturnsCredits() {
        val futurePeriod = YearMonth.now().plusMonths(6)
        val expectedCredit = CreditDTO(
            id = 1,
            name = "Test Loan",
            date = LocalDate.now(),
            tax = 1.5,
            periods = 12,
            value = BigDecimal.valueOf(10000),
            quoteValue = BigDecimal.valueOf(1000),
            kindOf = KindPaymentsEnums.MONTHLY,
            kindOfTax = KindOfTaxEnum.MONTHLY_EFFECTIVE
        )

        val fakeCreditUseCase = object : ICredit {
            override fun getAllEnable(period: YearMonth): List<CreditDTO> {
                return if (period == futurePeriod) listOf(expectedCredit) else emptyList()
            }
            override fun delete(id: Int): Boolean = false
            override fun getCreditsEnables(period: YearMonth): List<RecapCreditDTO> = emptyList()
            override fun save(credit: CreditDTO): Int = 0
            override fun calculateQuoteCredit(value: BigDecimal, rate: Double, kindRate: KindOfTaxEnum, month: Int): BigDecimal = BigDecimal.ZERO
            override fun findCreditById(id: Int): CreditDTO? = null
        }

        val creditImpl = CreditImpl(fakeCreditUseCase)
        val result = creditImpl.getCreditEnable(futurePeriod)

        assertEquals(1, result.size)
        assertEquals("Test Loan", result.first().name)
    }

    @Test
    fun testWhenPeriodIsFutureMonthThenGetCreditsEnablesReturnsRecapCredits() {
        val futurePeriod = YearMonth.now().plusMonths(3)
        val expectedRecap = RecapCreditDTO(
            id = 1,
            month = futurePeriod.monthValue,
            year = futurePeriod.year,
            name = "Future Loan",
            quoteValue = BigDecimal.valueOf(500),
            capitalValue = BigDecimal.valueOf(400),
            interestValue = BigDecimal.valueOf(100),
            additionalAmount = BigDecimal.ZERO,
            pendingPerPaid = BigDecimal.valueOf(2000)
        )

        val fakeCreditUseCase = object : ICredit {
            override fun getAllEnable(period: YearMonth): List<CreditDTO> = emptyList()
            override fun delete(id: Int): Boolean = false
            override fun getCreditsEnables(period: YearMonth): List<RecapCreditDTO> {
                return if (period == futurePeriod) listOf(expectedRecap) else emptyList()
            }
            override fun save(credit: CreditDTO): Int = 0
            override fun calculateQuoteCredit(value: BigDecimal, rate: Double, kindRate: KindOfTaxEnum, month: Int): BigDecimal = BigDecimal.ZERO
            override fun findCreditById(id: Int): CreditDTO? = null
        }

        val creditImpl = CreditImpl(fakeCreditUseCase)
        val result = creditImpl.getCreditsEnables(futurePeriod)

        assertEquals(1, result.size)
        assertEquals("Future Loan", result.first().name)
    }
}
