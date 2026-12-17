package co.japl.finances.core.usercases.implement.monthlycosts

import co.com.japl.finances.iports.dtos.AccountDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.InputDTO
import co.com.japl.finances.iports.dtos.PaidDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.enums.KindPaymentsEnums
import co.com.japl.finances.iports.inbounds.credit.ICreditPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.inputs.IInputPort
import co.com.japl.finances.iports.inbounds.paid.IPaidPort
import co.com.japl.finances.iports.dtos.BalanceColorDTO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.lang.reflect.Proxy
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class MonthlyCostsImplTest {

    @Test
    fun testWhenMonthlyInputExistsThenSummaryListsIncomeWithInputDay() {
        val impl = createImpl(
            accounts = listOf(account()),
            inputs = mapOf(ACCOUNT_ID to listOf(monthlyInput(day = 10)))
        )

        val result = impl.getMonthlyCosts(NOVEMBER)
        val income = result.summary?.incomes?.single()

        assertNotNull(result.summary)
        assertEquals("Salario", income?.name)
        assertEquals(1_000_000.0, income?.value ?: 0.0, DELTA)
        assertEquals(10, income?.day)
    }

    @Test
    fun testWhenQuincenalInputExistsThenSummaryListsTwoIncomeLines() {
        val impl = createImpl(
            accounts = listOf(account()),
            inputs = mapOf(ACCOUNT_ID to listOf(quincenalInput()))
        )

        val result = impl.getMonthlyCosts(NOVEMBER)
        assertEquals(2, result.summary?.incomes?.size)
    }

    @Test
    fun testWhenCreditExistsThenSummaryListsCredit() {
        val impl = createImpl(
            credits = listOf(credit(day = 5))
        )

        val result = impl.getMonthlyCosts(NOVEMBER)
        val creditLine = result.summary?.credits?.single()

        assertEquals("Préstamo", creditLine?.name)
        assertEquals(200_000.0, creditLine?.value ?: 0.0, DELTA)
        assertEquals(NOVEMBER.atDay(5), creditLine?.paymentDate)
    }

    @Test
    fun testWhenTotalsAreCalculatedThenDifferenceIsCorrect() {
        val impl = createImpl(
            accounts = listOf(account()),
            inputs = mapOf(ACCOUNT_ID to listOf(monthlyInput(value = 1_000_000.0))),
            credits = listOf(credit(value = 300_000.0))
        )

        val result = impl.getMonthlyCosts(NOVEMBER)
        val totals = result.summary?.totals

        assertNotNull(totals)
        assertEquals(1_000_000.0, totals?.totalIn ?: 0.0, DELTA)
        assertEquals(300_000.0, totals?.totalOut ?: 0.0, DELTA)
        assertEquals(700_000.0, totals?.difference ?: 0.0, DELTA)
        assertEquals(BalanceColorDTO.GREEN, totals?.color)
    }

    @Test
    fun testWhenFutureMonthIsSelectedThenCreditsAreLoadedFromCreditImplAdapter() {
        val futureYearMonth = YearMonth.now().plusMonths(4)
        val creditBoughtDate = LocalDate.now().minusMonths(1)
        val expectedCredit = credit(
            id = 5,
            value = 450_000.0,
            day = 12
        ).apply {
            name = "Crédito Libre Inversión"
            date = creditBoughtDate
            periods = 36
        }

        val fakeCreditUseCase = object : co.japl.finances.core.usercases.interfaces.credit.ICredit {
            override fun getAllEnable(period: YearMonth): List<CreditDTO> {
                return if (period == futureYearMonth) listOf(expectedCredit) else emptyList()
            }
            override fun delete(id: Int): Boolean = false
            override fun getCreditsEnables(period: YearMonth): List<co.com.japl.finances.iports.dtos.RecapCreditDTO> = emptyList()
            override fun save(credit: CreditDTO): Int = 0
            override fun calculateQuoteCredit(value: BigDecimal, rate: Double, kindRate: KindOfTaxEnum, month: Int): BigDecimal = BigDecimal.ZERO
            override fun findCreditById(id: Int): CreditDTO? = null
        }

        val creditAdapter = co.japl.finances.core.adapters.inbound.implement.credit.CreditImpl(fakeCreditUseCase)
        val impl = MonthlyCostsImpl(
            inputSvc = mockInputPort(emptyMap()),
            accountSvc = mockAccountPort(emptyList()),
            paidSvc = mockPaidPort(emptyMap()),
            creditSvc = creditAdapter,
            creditCardSvc = mockCreditCardPort(emptyList())
        )

        val result = impl.getMonthlyCosts(futureYearMonth)
        val creditLine = result.summary?.credits?.single()

        assertNotNull(result.summary)
        assertEquals("Crédito Libre Inversión", creditLine?.name)
        assertEquals(450_000.0, creditLine?.value ?: 0.0, DELTA)
        assertEquals(futureYearMonth.atDay(expectedCredit.date.dayOfMonth), creditLine?.paymentDate)
    }

    // ---------------------------------------------------------------- helpers

    private fun createImpl(
        accounts: List<AccountDTO> = emptyList(),
        inputs: Map<Int, List<InputDTO>> = emptyMap(),
        credits: List<CreditDTO> = emptyList(),
        cards: List<CreditCardDTO> = emptyList(),
        paids: Map<Pair<Int, YearMonth>, List<PaidDTO>> = emptyMap(),
        boughtPort: IBoughtPort? = null
    ): MonthlyCostsImpl = MonthlyCostsImpl(
        inputSvc = mockInputPort(inputs),
        accountSvc = mockAccountPort(accounts),
        paidSvc = mockPaidPort(paids),
        creditSvc = mockCreditPort(credits),
        creditCardSvc = mockCreditCardPort(cards),
        boughtCreditCardSvc = boughtPort
    )

    private fun account(id: Int = ACCOUNT_ID) = AccountDTO(
        id = id,
        create = LocalDate.now(),
        name = "Checking",
        active = true
    )

    private fun monthlyInput(
        id: Int = 1,
        value: Double = 1_000_000.0,
        day: Int = 1,
        kindOf: String = "mensual"
    ) = InputDTO(
        id = id,
        date = NOVEMBER.atDay(day),
        accountCode = ACCOUNT_ID,
        kindOf = kindOf,
        name = "Salario",
        value = BigDecimal.valueOf(value),
        dateStart = NOVEMBER.atDay(1),
        dateEnd = NOVEMBER.atEndOfMonth()
    )

    private fun quincenalInput(
        id: Int = 2,
        value: Double = 500_000.0
    ) = InputDTO(
        id = id,
        date = NOVEMBER.atDay(1),
        accountCode = ACCOUNT_ID,
        kindOf = "quincenal",
        name = "Nomina Quincenal",
        value = BigDecimal.valueOf(value),
        dateStart = NOVEMBER.atDay(1),
        dateEnd = NOVEMBER.atEndOfMonth()
    )

    private fun credit(
        id: Int = 1,
        value: Double = 200_000.0,
        day: Int = 5
    ) = CreditDTO(
        id = id,
        name = "Préstamo",
        date = NOVEMBER.atDay(day),
        tax = 1.2,
        periods = 24,
        value = BigDecimal.valueOf(10_000_000.0),
        quoteValue = BigDecimal.valueOf(value),
        kindOf = KindPaymentsEnums.MONTHLY,
        kindOfTax = KindOfTaxEnum.MONTHLY_EFFECTIVE
    )

    private fun mockAccountPort(accounts: List<AccountDTO>): IAccountPort =
        proxy { method, _ ->
            when (method.name) {
                "getAllActive" -> accounts
                else -> null
            }
        }

    private fun mockInputPort(inputs: Map<Int, List<InputDTO>>): IInputPort =
        proxy { method, args ->
            when (method.name) {
                "getInputs" -> inputs[args?.first() as? Int] ?: emptyList<InputDTO>()
                else -> null
            }
        }

    private fun mockPaidPort(paids: Map<Pair<Int, YearMonth>, List<PaidDTO>>): IPaidPort =
        proxy { method, args ->
            when (method.name) {
                "get" -> paids[Pair(args!![0] as Int, args[1] as YearMonth)] ?: emptyList<PaidDTO>()
                else -> null
            }
        }

    private fun mockCreditPort(credits: List<CreditDTO>): ICreditPort =
        proxy { method, _ ->
            when (method.name) {
                "getCreditEnable" -> credits
                else -> null
            }
        }

    private fun mockCreditCardPort(cards: List<CreditCardDTO>): ICreditCardPort =
        proxy { method, _ ->
            when (method.name) {
                "getAll" -> cards
                else -> null
            }
        }

    private inline fun <reified T> proxy(crossinline handler: (java.lang.reflect.Method, Array<out Any>?) -> Any?): T =
        Proxy.newProxyInstance(
            T::class.java.classLoader,
            arrayOf(T::class.java)
        ) { _, method, args -> handler(method, args) } as T

    companion object {
        private const val ACCOUNT_ID = 101
        private const val DELTA = 0.001
        private val NOVEMBER: YearMonth = YearMonth.of(2025, 11)
    }
}
