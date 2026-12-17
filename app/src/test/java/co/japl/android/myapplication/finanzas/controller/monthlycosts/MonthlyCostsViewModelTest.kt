package co.japl.android.myapplication.finanzas.controller.monthlycosts

import android.content.ContextWrapper
import android.content.SharedPreferences
import co.com.japl.finances.iports.dtos.AccountDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.InputDTO
import co.com.japl.finances.iports.dtos.PaidDTO
import co.com.japl.finances.iports.dtos.PaidRecapDTO
import co.com.japl.finances.iports.dtos.RecapCreditDTO
import co.com.japl.finances.iports.dtos.RecapCurrentMonthly
import co.com.japl.finances.iports.dtos.RecapMonthly
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.enums.KindPaymentsEnums
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.credit.ICreditPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.finances.iports.inbounds.inputs.IInputPort
import co.com.japl.finances.iports.inbounds.paid.IPaidPort
import co.com.japl.ui.Prefs
import co.japl.android.myapplication.finanzas.model.monthlycosts.BalanceColor
import co.japl.finances.core.adapters.inbound.implement.monthlycosts.MonthlyCostsPortImpl
import co.japl.finances.core.usercases.implement.monthlycosts.MonthlyCostsImpl
import org.junit.Assert.assertEquals
import org.junit.Test
import java.lang.reflect.Proxy
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class MonthlyCostsViewModelTest {

    // ---------------------------------------------------------------- nullables

    private fun loadedState(
        model: MonthlyCostsViewModel,
        yearMonth: YearMonth = NOVEMBER
    ): co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsUiState {
        model.selectedYearMonth = yearMonth
        model.load()
        return requireNotNull(model.uiState) { "uiState must be built after load()" }
    }

    // ------------------------------------------------------------------ colors

    @Test
    fun `when_difference_is_positive_then_color_is_green`() {
        assertEquals(BalanceColor.GREEN, viewModel().colorFor(1.0))
    }

    @Test
    fun `when_difference_is_zero_then_color_is_orange`() {
        assertEquals(BalanceColor.ORANGE, viewModel().colorFor(0.0))
    }

    @Test
    fun `when_difference_is_negative_then_color_is_red`() {
        assertEquals(BalanceColor.RED, viewModel().colorFor(-1.0))
    }

    // ----------------------------------------------------------------- incomes

    @Test
    fun `when_monthly_input_exists_then_summary_lists_income_with_input_day`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(monthlyInput(day = 10)))
            )
        )

        val income = state.summary?.incomes?.single()
        assertEquals("Salario", income?.name)
        assertEquals(1_000_000.0, income?.value ?: 0.0, DELTA)
        assertEquals(10, income?.day)
    }

    @Test
    fun `when_quincenal_input_exists_then_summary_lists_two_income_lines`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(quincenalInput()))
            )
        )

        assertEquals(2, state.summary?.incomes?.size)
    }

    @Test
    fun `when_input_is_outside_valid_range_then_income_is_omitted`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(
                    ACCOUNT_ID to listOf(
                        monthlyInput(
                            start = LocalDate.of(2025, 1, 1),
                            end = LocalDate.of(2025, 12, 31)
                        )
                    )
                )
            )
        )

        assertEquals(0, state.summary?.incomes?.size)
    }

    @Test
    fun `when_annual_input_matches_month_then_income_is_shown_in_later_year`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(
                    ACCOUNT_ID to listOf(
                        input(
                            name = "Prima",
                            date = LocalDate.of(2020, 11, 20),
                            kindOf = "anual"
                        )
                    )
                )
            )
        )

        assertEquals("Prima", state.summary?.incomes?.single()?.name)
    }

    @Test
    fun `when_semestral_input_is_off_cycle_then_income_is_omitted`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(
                    ACCOUNT_ID to listOf(
                        input(
                            name = "Semestre",
                            date = LocalDate.of(2026, 1, 5),
                            kindOf = "semestral"
                        )
                    )
                )
            )
        )

        assertEquals(0, state.summary?.incomes?.size)
    }

    // ------------------------------------------------------------------ totals

    @Test
    fun `when_all_sources_exist_then_total_out_sums_credits_cards_and_paids`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(monthlyInput(value = 1_000_000.0))),
                credits = listOf(credit(value = 100_000.0)),
                cards = listOf(card(cutOffDay = 20, value = 50_000.0)),
                paids = mapOf(ACCOUNT_ID to listOf(paid(value = 200_000.0)))
            )
        )

        assertEquals(350_000.0, state.summary?.totals?.totalOut ?: 0.0, DELTA)
    }

    @Test
    fun `when_no_records_then_totals_are_zero`() {
        val totals = loadedState(viewModel()).summary?.totals

        assertEquals(0.0, totals?.totalIn ?: 0.0, DELTA)
        assertEquals(0.0, totals?.totalOut ?: 0.0, DELTA)
        assertEquals(0.0, totals?.difference ?: 0.0, DELTA)
    }

    @Test
    fun `when_no_records_then_balance_is_orange`() {
        val totals = loadedState(viewModel()).summary?.totals

        assertEquals(BalanceColor.ORANGE, totals?.color)
    }

    // ------------------------------------------------------------------ credits

    @Test
    fun `when_credit_is_outside_selected_month_then_credit_is_omitted`() {
        val state = loadedState(
            viewModel(
                credits = listOf(credit(paymentDate = LocalDate.of(2026, 12, 5)))
            )
        )

        assertEquals(0, state.summary?.credits?.size)
    }

    @Test
    fun `when_credit_was_created_in_earlier_month_then_credit_is_included_with_mapped_payment_date`() {
        val state = loadedState(
            viewModel(
                credits = listOf(credit(paymentDate = LocalDate.of(2024, 5, 15)))
            ),
            yearMonth = YearMonth.of(2026, 11)
        )

        assertEquals(1, state.summary?.credits?.size)
        assertEquals(LocalDate.of(2026, 11, 15), state.summary?.credits?.single()?.paymentDate)
    }

    @Test
    fun `when_selected_month_is_in_future_then_active_credits_are_included_in_monthly_costs`() {
        val futureYearMonth = YearMonth.now().plusMonths(6)
        val creditBoughtDate = LocalDate.now().minusMonths(2)
        val futureCredit = CreditDTO(
            id = 1,
            name = "Crédito Vehículo",
            date = creditBoughtDate,
            tax = 1.2,
            periods = 24,
            value = BigDecimal.valueOf(15_000_000.0),
            quoteValue = BigDecimal.valueOf(500_000.0),
            kindOf = KindPaymentsEnums.MONTHLY,
            kindOfTax = KindOfTaxEnum.MONTHLY_EFFECTIVE
        )

        val fakeCreditUseCase = object : co.japl.finances.core.usercases.interfaces.credit.ICredit {
            override fun getAllEnable(period: YearMonth): List<CreditDTO> {
                return if (period == futureYearMonth) listOf(futureCredit) else emptyList()
            }
            override fun delete(id: Int): Boolean = false
            override fun getCreditsEnables(period: YearMonth): List<RecapCreditDTO> = emptyList()
            override fun save(credit: CreditDTO): Int = 0
            override fun calculateQuoteCredit(value: BigDecimal, rate: Double, kindRate: KindOfTaxEnum, month: Int): BigDecimal = BigDecimal.ZERO
            override fun findCreditById(id: Int): CreditDTO? = null
        }

        val creditAdapter = co.japl.finances.core.adapters.inbound.implement.credit.CreditImpl(fakeCreditUseCase)
        val monthlyCostsUseCase = MonthlyCostsImpl(
            inputSvc = FakeInputPort(emptyMap()),
            accountSvc = FakeAccountPort(emptyList()),
            paidSvc = FakePaidPort(emptyMap()),
            creditSvc = creditAdapter,
            creditCardSvc = FakeCreditCardPort(emptyList())
        )
        val port = MonthlyCostsPortImpl(monthlyCostsUseCase)
        val viewModel = MonthlyCostsViewModel(port, testPrefs())

        val state = loadedState(viewModel, yearMonth = futureYearMonth)

        assertEquals(1, state.summary?.credits?.size)
        assertEquals("Crédito Vehículo", state.summary?.credits?.single()?.name)
        assertEquals(500_000.0, state.summary?.credits?.single()?.value ?: 0.0, DELTA)
    }

    // ------------------------------------------------------------------- cards

    @Test
    fun `when_card_cutoff_day_is_20_then_payment_is_on_november_7`() {
        val state = loadedState(
            viewModel(cards = listOf(card(cutOffDay = 20)))
        )

        assertEquals(
            LocalDate.of(2026, 11, 7),
            state.summary?.cards?.single()?.paymentDate
        )
    }

    @Test
    fun `when_card_cutoff_day_is_5_then_payment_is_on_november_23`() {
        val state = loadedState(
            viewModel(cards = listOf(card(cutOffDay = 5)))
        )

        assertEquals(
            LocalDate.of(2026, 11, 23),
            state.summary?.cards?.single()?.paymentDate
        )
    }

    @Test
    fun `when_card_cutoff_day_is_zero_then_card_is_omitted`() {
        val state = loadedState(
            viewModel(cards = listOf(card(cutOffDay = 0)))
        )

        assertEquals(0, state.summary?.cards?.size)
    }

    @Test
    fun `when_bought_credit_card_svc_returns_recap_then_total_quote_is_used_for_card_value`() {
        val fakeBought = FakeBoughtPort(totalQuote = 150_000.0)
        val model = viewModel(
            cards = listOf(card(cutOffDay = 5, value = 50_000.0)),
            boughtPort = fakeBought
        )
        model.selectedYearMonth = NOVEMBER
        model.load()
        assertEquals(150_000.0, model.uiState?.summary?.cards?.single()?.value ?: 0.0, DELTA)
    }

    @Test
    fun `when_semestral_income_registered_in_june_2026_then_not_shown_in_november_2026_but_shown_in_december_2026`() {
        val vm = viewModel(
            accounts = listOf(account()),
            inputs = mapOf(
                ACCOUNT_ID to listOf(
                    input(
                        name = "Ingreso Semestral",
                        date = LocalDate.of(2026, 6, 15),
                        kindOf = "Semestral"
                    )
                )
            )
        )

        val novState = loadedState(vm, YearMonth.of(2026, 11))
        assertEquals(0, novState.summary?.incomes?.size)

        val decState = loadedState(vm, YearMonth.of(2026, 12))
        assertEquals(1, decState.summary?.incomes?.size)
        assertEquals("Ingreso Semestral", decState.summary?.incomes?.single()?.name)
    }

    @Test
    fun `when_semesterly_income_registered_in_june_2026_then_recognized_and_shown_in_december_2026`() {
        val vm = viewModel(
            accounts = listOf(account()),
            inputs = mapOf(
                ACCOUNT_ID to listOf(
                    input(
                        name = "Ingreso Semestral English",
                        date = LocalDate.of(2026, 6, 15),
                        kindOf = "Semesterly"
                    )
                )
            )
        )

        val novState = loadedState(vm, YearMonth.of(2026, 11))
        assertEquals(0, novState.summary?.incomes?.size)

        val decState = loadedState(vm, YearMonth.of(2026, 12))
        assertEquals(1, decState.summary?.incomes?.size)
    }

    @Test
    fun `when_annual_income_registered_in_january_2026_then_not_shown_in_november_2026_but_shown_in_january_2027`() {
        val vm = viewModel(
            accounts = listOf(account()),
            inputs = mapOf(
                ACCOUNT_ID to listOf(
                    input(
                        name = "Ingreso Anual",
                        date = LocalDate.of(2026, 1, 15),
                        kindOf = "Anual"
                    )
                )
            )
        )

        val novState = loadedState(vm, YearMonth.of(2026, 11))
        assertEquals(0, novState.summary?.incomes?.size)

        val jan27State = loadedState(vm, YearMonth.of(2027, 1))
        assertEquals(1, jan27State.summary?.incomes?.size)
        assertEquals("Ingreso Anual", jan27State.summary?.incomes?.single()?.name)
    }

    @Test
    fun `when_multiple_paids_with_same_name_exist_then_they_are_grouped_and_summed`() {
        val vm = viewModel(
            accounts = listOf(account()),
            paids = mapOf(
                ACCOUNT_ID to listOf(
                    paid(name = "Mercado", date = LocalDate.of(2026, 11, 5), value = 100_000.0),
                    paid(name = "Mercado", date = LocalDate.of(2026, 11, 10), value = 150_000.0),
                    paid(name = "Mercado", date = LocalDate.of(2026, 11, 20), value = 80_000.0)
                )
            )
        )
        val state = loadedState(vm)

        assertEquals(1, state.summary?.paids?.size)
        assertEquals("Mercado", state.summary?.paids?.single()?.name)
        assertEquals(330_000.0, state.summary?.paids?.single()?.value ?: 0.0, DELTA)

        assertEquals(1, state.quincenal?.quincena1?.paids?.size)
        assertEquals(250_000.0, state.quincenal?.quincena1?.paids?.single()?.value ?: 0.0, DELTA)

        assertEquals(1, state.quincenal?.quincena2?.paids?.size)
        assertEquals(80_000.0, state.quincenal?.quincena2?.paids?.single()?.value ?: 0.0, DELTA)
    }

    // --------------------------------------------------------------- quincenal

    @Test
    fun `when_quincenal_income_exists_then_quincenal_tab_is_shown`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(quincenalInput()))
            )
        )

        assertEquals(true, state.showQuincenalTab)
    }

    @Test
    fun `when_no_quincenal_income_then_quincenal_tab_is_still_available`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(monthlyInput()))
            )
        )

        assertEquals(true, state.showQuincenalTab)
        org.junit.Assert.assertNotNull(state.quincenal)
    }

    @Test
    fun `when_quincenal_income_exists_then_first_quincena_has_day_1_income`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(quincenalInput()))
            )
        )

        assertEquals(1, state.quincenal?.quincena1?.incomes?.single()?.day)
    }

    @Test
    fun `when_quincenal_income_exists_then_second_quincena_has_last_day_income`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(quincenalInput()))
            )
        )

        assertEquals(30, state.quincenal?.quincena2?.incomes?.single()?.day)
    }

    @Test
    fun `when_february_then_second_quincena_uses_last_day_of_month`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(ACCOUNT_ID to listOf(quincenalInput(date = LocalDate.of(2026, 2, 15))))
            ),
            yearMonth = YearMonth.of(2026, 2)
        )

        assertEquals(28, state.quincenal?.quincena2?.incomes?.single()?.day)
    }

    @Test
    fun `when_quincena_has_movements_then_its_totals_match_them`() {
        val state = loadedState(
            viewModel(
                accounts = listOf(account()),
                inputs = mapOf(
                    ACCOUNT_ID to listOf(quincenalInput(value = 500_000.0))
                ),
                paids = mapOf(ACCOUNT_ID to listOf(paid(date = LocalDate.of(2026, 11, 10), value = 200_000.0)))
            )
        )

        val first = state.quincenal?.quincena1
        assertEquals(500_000.0, first?.totals?.totalIn ?: 0.0, DELTA)
        assertEquals(200_000.0, first?.totals?.totalOut ?: 0.0, DELTA)
        assertEquals(BalanceColor.GREEN, first?.totals?.color)
    }

    // ---------------------------------------------------------------- fixtures

    private fun viewModel(
        accounts: List<AccountDTO> = emptyList(),
        inputs: Map<Int, List<InputDTO>> = emptyMap(),
        paids: Map<Int, List<PaidDTO>> = emptyMap(),
        credits: List<CreditDTO> = emptyList(),
        cards: List<CreditCardDTO> = emptyList(),
        boughtPort: IBoughtPort? = null
    ): MonthlyCostsViewModel {
        val impl = MonthlyCostsImpl(
            inputSvc = FakeInputPort(inputs),
            accountSvc = FakeAccountPort(accounts),
            paidSvc = FakePaidPort(paids),
            creditSvc = FakeCreditPort(credits),
            creditCardSvc = FakeCreditCardPort(cards),
            boughtCreditCardSvc = boughtPort
        )
        val port = MonthlyCostsPortImpl(impl)
        return MonthlyCostsViewModel(
            monthlyCostsSvc = port,
            prefs = testPrefs()
        )
    }

    private fun testPrefs(): Prefs = Prefs(
        object : ContextWrapper(null) {
            override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences =
                Proxy.newProxyInstance(
                    SharedPreferences::class.java.classLoader,
                    arrayOf(SharedPreferences::class.java)
                ) { _, _, _ -> null } as SharedPreferences
        }
    )

    private fun account(id: Int = ACCOUNT_ID): AccountDTO =
        AccountDTO(id, LocalDate.of(2020, 1, 1), "Cuenta $id", true)

    private fun monthlyInput(
        name: String = "Salario",
        value: Double = 1_000_000.0,
        day: Int = 10,
        start: LocalDate = START,
        end: LocalDate = END
    ): InputDTO = input(name, value, LocalDate.of(2026, 11, day), "mensual", start, end)

    private fun quincenalInput(
        value: Double = 500_000.0,
        date: LocalDate = LocalDate.of(2026, 11, 15)
    ): InputDTO = input("Pago quincenal", value, date, "quincenal")

    private fun input(
        name: String,
        value: Double = 100_000.0,
        date: LocalDate,
        kindOf: String,
        start: LocalDate = START,
        end: LocalDate = END,
        accountCode: Int = ACCOUNT_ID
    ): InputDTO = InputDTO(
        id = 1,
        date = date,
        accountCode = accountCode,
        kindOf = kindOf,
        name = name,
        value = value.toBigDecimal(),
        dateStart = start,
        dateEnd = end
    )

    private fun credit(
        name: String = "Crédito",
        value: Double = 100_000.0,
        paymentDate: LocalDate = LocalDate.of(2026, 11, 5)
    ): CreditDTO = CreditDTO(
        id = 1,
        name = name,
        date = paymentDate,
        tax = 0.0,
        periods = 12,
        value = value.toBigDecimal(),
        quoteValue = value.toBigDecimal(),
        kindOf = KindPaymentsEnums.MONTHLY,
        kindOfTax = KindOfTaxEnum.MONTHLY_EFFECTIVE
    )

    private fun card(
        cutOffDay: Short,
        name: String = "Visa",
        value: Double = 50_000.0
    ): CreditCardDTO = CreditCardDTO(
        id = 1,
        name = name,
        maxQuotes = 1,
        cutOffDay = cutOffDay,
        warningValue = value.toBigDecimal(),
        create = LocalDateTime.of(2020, 1, 1, 0, 0),
        status = true,
        interest1Quote = false,
        interest1NotQuote = false
    )

    private fun paid(
        name: String = "Mercado",
        value: Double = 200_000.0,
        date: LocalDate = LocalDate.of(2026, 11, 5)
    ): PaidDTO = PaidDTO(
        id = 1,
        itemName = name,
        itemValue = value,
        datePaid = LocalDateTime.of(date, java.time.LocalTime.NOON),
        account = ACCOUNT_ID,
        recurrent = false,
        end = LocalDateTime.of(date, java.time.LocalTime.NOON)
    )

    // ------------------------------------------------------------- fake ports

    private class FakeAccountPort(
        private val accounts: List<AccountDTO>
    ) : IAccountPort {
        override fun getById(codeAccount: Int): AccountDTO? =
            accounts.firstOrNull { it.id == codeAccount }

        override fun getAll(): List<AccountDTO> = accounts
        override fun getAllActive(): List<AccountDTO> = accounts.filter { it.active }
        override fun delete(codeAccount: Int): Boolean = false
        override fun create(dto: AccountDTO): Int = 0
        override fun update(dto: AccountDTO): Boolean = false
    }

    private class FakeInputPort(
        private val inputs: Map<Int, List<InputDTO>>
    ) : IInputPort {
        override fun getInputs(accountCode: Int): List<InputDTO> =
            inputs[accountCode].orEmpty()

        override fun deleteRecord(id: Int): Boolean = false
        override fun updateValue(id: Int, value: Double): Boolean = false
        override fun getById(id: Int): InputDTO? = null
        override fun create(input: InputDTO): Boolean = false
        override fun update(input: InputDTO): Boolean = false
        override fun getTotalInputs(codeAccount: Int, period: YearMonth): Double = 0.0
    }

    private class FakePaidPort(
        private val paids: Map<Int, List<PaidDTO>>
    ) : IPaidPort {
        override fun get(codeAccount: Int, period: YearMonth): List<PaidDTO> =
            paids[codeAccount].orEmpty()

        override fun getRecap(codeAccount: Int, period: YearMonth): PaidRecapDTO? = null
        override fun getListGraph(codeAccount: Int, period: YearMonth): List<Pair<String, Double>> = emptyList()
        override fun get(codePaid: Int): PaidDTO? = null
        override fun create(paid: PaidDTO): Int = 0
        override fun update(paid: PaidDTO): Boolean = false
        override fun delete(id: Int): Boolean = false
        override fun endRecurrent(id: Int): Boolean = false
        override fun copy(id: Int): Boolean = false
    }

    private class FakeCreditPort(
        private val credits: List<CreditDTO>
    ) : ICreditPort {
        override fun getCreditEnable(period: YearMonth): List<CreditDTO> =
            credits.filter { YearMonth.from(it.date) <= period }
        override fun delete(id: Int): Boolean = false
        override fun getCreditsEnables(period: YearMonth): List<RecapCreditDTO> = emptyList()
        override fun getCredit(code: Int): CreditDTO? = null
    }

    private class FakeCreditCardPort(
        private val cards: List<CreditCardDTO>
    ) : ICreditCardPort {
        override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = null
        override fun getAll(): List<CreditCardDTO> = cards
        override fun delete(id: Int): Boolean = false
        override fun create(dto: CreditCardDTO): Int = 0
        override fun update(dto: CreditCardDTO): Boolean = false
    }

    private class FakeBoughtPort(
        private val totalQuote: Double
    ) : IBoughtPort {
        override fun getRecap(creditCard: CreditCardDTO, cutOffDate: LocalDateTime, cache: Boolean): RecapMonthly =
            RecapMonthly(
                current = RecapCurrentMonthly(totalQuote, 1, 0, totalQuote, 0.0),
                last = null,
                graph = null
            )

        override fun getBoughtCurrentPeriodList(creditCardDTO: CreditCardDTO, cutOff: LocalDateTime, cache: Boolean): List<Pair<String, Double>>? = null
        override fun create(creditCardBoughtDTO: co.com.japl.finances.iports.dtos.CreditCardBoughtDTO, cache: Boolean): Int = 0
        override fun update(creditCardBoughtDTO: co.com.japl.finances.iports.dtos.CreditCardBoughtDTO, cache: Boolean): Boolean = false
        override fun quoteValue(codeCreditRate: Int, months: Short, value: Double, kindOfTax: KindOfTaxEnum, kindOfInterest: co.com.japl.finances.iports.enums.KindInterestRateEnum): Double = 0.0
        override fun capitalValue(codeCreditRate: Int, months: Short, value: Double, kindOfTax: KindOfTaxEnum, kindOfInterest: co.com.japl.finances.iports.enums.KindInterestRateEnum): Double = 0.0
        override fun interestValue(codeCreditRate: Int, months: Short, value: Double, kindOfTax: KindOfTaxEnum, kindOfInterest: co.com.japl.finances.iports.enums.KindInterestRateEnum): Double = 0.0
        override fun getById(codeBought: Int, cache: Boolean): co.com.japl.finances.iports.dtos.CreditCardBoughtDTO? = null
        override fun endingRecurrentPayment(codeBought: Int, cutOff: LocalDateTime): Boolean = false
        override fun fixDataProcess() {}
    }

    private companion object {
        private const val ACCOUNT_ID = 1
        private const val DELTA = 0.001
        private val START: LocalDate = LocalDate.of(2020, 1, 1)
        private val END: LocalDate = LocalDate.of(2030, 12, 31)
        private val NOVEMBER: YearMonth = YearMonth.of(2026, 11)
    }
}
