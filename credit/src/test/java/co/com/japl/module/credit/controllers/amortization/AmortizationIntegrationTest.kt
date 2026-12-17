package co.com.japl.module.credit.controllers.amortization

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.AmortizationRowDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.ui.testutil.FakeAmortizationTablePort
import co.com.japl.ui.testutil.FakeContext
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class AmortizationIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_viewModelIsCreated_thenAmortizationIsLoaded() {
        val viewModel = viewModel(FakeAmortizationTablePort(mutableListOf(row())))

        waitUntil { viewModel.state.value.amortization.size == 1 }
        assertEquals(1, viewModel.state.value.amortization.single().periods.toInt())
    }

    @Test
    fun when_viewModelIsCreated_thenLoadingStops() {
        val viewModel = viewModel(FakeAmortizationTablePort(mutableListOf(row())))

        waitUntil { !viewModel.state.value.isLoading }
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun when_serviceIsNull_thenAmortizationIsEmpty() {
        val viewModel = viewModel(null)

        waitUntil { !viewModel.state.value.isLoading }
        assertTrue(viewModel.state.value.amortization.isEmpty())
    }

    @Test
    fun when_serviceFails_thenLoadingStops() {
        val fake = FakeAmortizationTablePort(mutableListOf(row()), failOnGetAmortization = true)
        val viewModel = viewModel(fake)

        waitUntil { fake.getAmortizationCalls == 1 && !viewModel.state.value.isLoading }
        assertFalse(viewModel.state.value.isLoading)
    }

    private fun viewModel(svc: FakeAmortizationTablePort?) = AmortizationViewModel(
        context = FakeContext(),
        savedStateHandle = SavedStateHandle(),
        amortizationSvc = svc
    )

    private fun row() = AmortizationRowDTO(
        id = 1,
        periods = 1,
        creditRate = 1.0,
        kindRate = KindOfTaxEnum.ANUAL_EFFECTIVE,
        creditValue = BigDecimal("100000"),
        amortizatedValue = BigDecimal("8000"),
        capitalValue = BigDecimal("90000"),
        interestValue = BigDecimal("1000"),
        quoteValue = BigDecimal("9000")
    )
}
