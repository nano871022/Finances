package co.com.japl.module.creditcard.controllers.account

import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.ui.testutil.MainDispatcherRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime

class CreditCardFormIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun create_whenValid_thenCreateIsInvoked() {
        val service = object : ICreditCardPort {
            var createCalls = 0
            override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = null
            override fun getAll(): List<CreditCardDTO> = emptyList()
            override fun delete(id: Int): Boolean = false
            override fun create(dto: CreditCardDTO): Int {
                createCalls++
                return 1
            }
            override fun update(dto: CreditCardDTO): Boolean = false
        }

        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = CreditCardViewModel(handle, service)
        viewModel.name.value = "TestCard"
        viewModel.maxQuotes.value = "24"
        viewModel.cutOffDay.value = "15"
        viewModel.warningValue.value = "1000"
        viewModel.state.value = true
        viewModel.interest1Quote.value = false
        viewModel.interest1NotQuote.value = false
        viewModel.showProgress.value = false

        viewModel.validate()
        viewModel.create()

        assertTrue("create must be called", service.createCalls == 1)
    }

    @Test
    fun create_whenInvalid_thenProgressStops() {
        val service = object : ICreditCardPort {
            override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = null
            override fun getAll(): List<CreditCardDTO> = emptyList()
            override fun delete(id: Int): Boolean = false
            override fun create(dto: CreditCardDTO): Int = 0
            override fun update(dto: CreditCardDTO): Boolean = false
        }

        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = CreditCardViewModel(handle, service)
        viewModel.name.value = ""
        viewModel.showProgress.value = false

        viewModel.create()

        assertFalse("progress must stop", viewModel.showProgress.value)
    }

    @Test
    fun reload_whenServiceReturnsCard_thenProgressStops() {
        val service = object : ICreditCardPort {
            override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = CreditCardDTO(
                id = 1,
                name = "Test Card",
                maxQuotes = 24.toShort(),
                cutOffDay = 15.toShort(),
                warningValue = BigDecimal.ZERO,
                create = LocalDateTime.of(2026, 1, 1, 0, 0),
                status = true,
                interest1Quote = false,
                interest1NotQuote = false
            )
            override fun getAll(): List<CreditCardDTO> = emptyList()
            override fun delete(id: Int): Boolean = false
            override fun create(dto: CreditCardDTO): Int = 0
            override fun update(dto: CreditCardDTO): Boolean = false
        }

        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = CreditCardViewModel(handle, service)
        viewModel.showProgress.value = false

        viewModel.reload()
        waitUntil { !viewModel.showProgress.value }

        assertFalse("showProgress must stop", viewModel.showProgress.value)
    }

    private fun waitUntil(timeoutMs: Long = 2000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10)
        }
    }
}
