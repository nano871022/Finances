package co.com.japl.module.credit.controllers.recap

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.RecapCreditDTO
import co.com.japl.ui.testutil.FakeCreditPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class RecapIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_executeWithCredits_thenListIsLoaded() {
        val viewModel = viewModel(FakeCreditPort(recap = mutableListOf(recap(1))))

        viewModel.execute()

        waitUntil { viewModel.listCredits.size == 1 }
        assertEquals(1, viewModel.listCredits.single().id)
    }

    @Test
    fun when_executeWithCredits_thenLoaderStops() {
        val viewModel = viewModel(FakeCreditPort(recap = mutableListOf(recap(1))))

        viewModel.execute()

        waitUntil { !viewModel.loader.value }
        assertFalse(viewModel.loader.value)
    }

    @Test
    fun when_executeWithNullService_thenLoaderStops() {
        val viewModel = viewModel(null)

        viewModel.execute()

        waitUntil { !viewModel.loader.value }
        assertTrue(viewModel.listCredits.isEmpty())
    }

    @Test
    fun when_executeFails_thenLoaderStops() {
        val fake = FakeCreditPort().apply { failOnGetCreditsEnables = true }
        val viewModel = viewModel(fake)

        viewModel.execute()

        waitUntil { !viewModel.loader.value }
        assertFalse(viewModel.loader.value)
    }

    private fun viewModel(creditsSvc: FakeCreditPort?) = RecapViewModel(
        creditsSvc = creditsSvc,
        savedStateHandle = SavedStateHandle()
    )

    private fun recap(id: Int) = RecapCreditDTO(
        id = id,
        month = 1,
        year = 2026,
        name = "Credito $id",
        quoteValue = BigDecimal("9000"),
        interestValue = BigDecimal("1000"),
        capitalValue = BigDecimal("8000"),
        pendingPerPaid = BigDecimal("8000"),
        additionalAmount = BigDecimal.ZERO
    )
}
