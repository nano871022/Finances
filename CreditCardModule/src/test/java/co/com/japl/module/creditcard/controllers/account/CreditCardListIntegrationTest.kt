package co.com.japl.module.creditcard.controllers.account

import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.ui.testutil.MainDispatcherRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class CreditCardListIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun reload_whenCoreIsConsulted_thenProgressIsOn() {
        val coreStarted = CountDownLatch(1)
        val releaseCore = CountDownLatch(1)

        val service = object : ICreditCardPort {
            override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = null
            override fun getAll(): List<CreditCardDTO> {
                coreStarted.countDown()
                releaseCore.await(5, TimeUnit.SECONDS)
                return emptyList()
            }

            override fun delete(id: Int): Boolean = false
            override fun create(dto: CreditCardDTO): Int = 0
            override fun update(dto: CreditCardDTO): Boolean = false
        }

        val viewModel = CreditCardListViewModel(service)
        viewModel.showProgress.value = false

        viewModel.reload()

        assertTrue("load must reach the core", coreStarted.await(5, TimeUnit.SECONDS))
        assertTrue(
            "showProgress must be on while the core returns data",
            viewModel.showProgress.value
        )
        releaseCore.countDown()
    }

    @Test
    fun reload_whenServiceReturnsCards_thenListIsPopulated() {
        val service = object : ICreditCardPort {
            override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = credit(1)
            override fun getAll(): List<CreditCardDTO> = listOf(credit(1))
            override fun delete(id: Int): Boolean = false
            override fun create(dto: CreditCardDTO): Int = 0
            override fun update(dto: CreditCardDTO): Boolean = false
        }

        val viewModel = CreditCardListViewModel(service)
        viewModel.showProgress.value = false

        viewModel.reload()
        waitUntil { !viewModel.showProgress.value }

        assertTrue("showProgress must stop", !viewModel.showProgress.value)
        assertTrue("list must have cards", viewModel.list.isNotEmpty())
    }

    private fun waitUntil(timeoutMs: Long = 2000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10)
        }
    }

    private fun credit(id: Int): CreditCardDTO = CreditCardDTO(
        id = id,
        name = "Test Card",
        maxQuotes = 24.toShort(),
        cutOffDay = 15.toShort(),
        warningValue = BigDecimal.ZERO,
        create = LocalDateTime.of(2026, 1, 1, 0, 0),
        status = true,
        interest1Quote = false,
        interest1NotQuote = false
    )
}
