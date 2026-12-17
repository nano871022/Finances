package co.com.japl.module.creditcard.controllers.creditrate

import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.module.creditcard.controllers.creditrate.lists.CreditRateListViewModel
import co.com.japl.ui.testutil.FakeTaxPort
import co.com.japl.ui.testutil.MainDispatcherRule
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime

class CreditRateListIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun reload_whenServiceReturnsRates_thenProgressStops() {
        val taxPort = FakeTaxPort()
        val creditCardSvc = fakeCreditCardSvc()

        val viewModel = CreditRateListViewModel(
            context = null,
            creditCardSvc = creditCardSvc,
            creditRateSvc = taxPort,
            navController = null
        )
        viewModel.showProgress.value = false

        viewModel.reload()
        waitUntil { !viewModel.showProgress.value }

        assertFalse(viewModel.showProgress.value)
    }

    @Test
    fun reload_whenNoServices_thenProgressStops() {
        val viewModel = CreditRateListViewModel(
            context = null,
            creditCardSvc = null,
            creditRateSvc = null,
            navController = null
        )
        viewModel.showProgress.value = false

        viewModel.reload()
        waitUntil { !viewModel.showProgress.value }

        assertFalse(viewModel.showProgress.value)
    }

    private fun fakeCreditCardSvc(): ICreditCardPort = object : ICreditCardPort {
        override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = null
        override fun getAll(): List<CreditCardDTO> = listOf(
            CreditCardDTO(
                id = 1,
                name = "Card",
                maxQuotes = 24.toShort(),
                cutOffDay = 15.toShort(),
                warningValue = BigDecimal.ZERO,
                create = LocalDateTime.of(2026, 1, 1, 0, 0),
                status = true,
                interest1Quote = false,
                interest1NotQuote = false
            )
        )
        override fun delete(id: Int): Boolean = false
        override fun create(dto: CreditCardDTO): Int = 0
        override fun update(dto: CreditCardDTO): Boolean = false
    }

    private fun waitUntil(timeoutMs: Long = 2000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10)
        }
    }
}
