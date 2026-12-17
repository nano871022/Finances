package co.com.japl.module.credit.controllers.creditamortization

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.AdditionalCreditDTO
import co.com.japl.finances.iports.dtos.AmortizationRowDTO
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.GracePeriodDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.enums.KindPaymentsEnums
import co.com.japl.ui.testutil.FakeAdditionalPort
import co.com.japl.ui.testutil.FakeAmortizationTablePort
import co.com.japl.ui.testutil.FakeCreditPort
import co.com.japl.ui.testutil.FakePeriodGracePort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class CreditAmortizationIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_viewModelIsCreated_thenCreditIsLoaded() {
        val viewModel = viewModel(creditSvc = FakeCreditPort(mutableListOf(credit(1))))

        waitUntil { viewModel.state.value.credit != null }
        assertNotNull(viewModel.state.value.credit)
    }

    @Test
    fun when_viewModelIsCreated_thenLoadingStops() {
        val viewModel = viewModel(creditSvc = FakeCreditPort(mutableListOf(credit(1))))

        waitUntil { !viewModel.state.value.isLoading }
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun when_viewModelIsCreated_thenAmortizationAndAdditionalAreLoaded() {
        val viewModel = viewModel(
            creditSvc = FakeCreditPort(mutableListOf(credit(1))),
            additionalSvc = FakeAdditionalPort(mutableListOf(additional(1))),
            amortizationSvc = FakeAmortizationTablePort(mutableListOf(row()))
        )

        waitUntil { viewModel.state.value.amortization != null }
        assertTrue(viewModel.state.value.amortization!!.size == 1)
    }

    @Test
    fun when_servicesAreNull_thenLoadingStops() {
        val viewModel = viewModel(null, null, null, null)

        waitUntil { !viewModel.state.value.isLoading }
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun when_serviceFails_thenLoadingStops() {
        val amortization = FakeAmortizationTablePort(mutableListOf(row()), failOnGetAmortization = true)
        val viewModel = viewModel(amortizationSvc = amortization)

        waitUntil { amortization.getAmortizationCalls == 1 && !viewModel.state.value.isLoading }
        assertFalse(viewModel.state.value.isLoading)
    }

    private fun viewModel(
        creditSvc: FakeCreditPort? = FakeCreditPort(mutableListOf(credit(1))),
        additionalSvc: FakeAdditionalPort? = FakeAdditionalPort(),
        gracePeriodSvc: FakePeriodGracePort? = FakePeriodGracePort(),
        amortizationSvc: FakeAmortizationTablePort? = FakeAmortizationTablePort()
    ) = CreditAmortizationViewModel(
        savedStateHandle = SavedStateHandle(mapOf(
            "CREDIT_CODE" to 1L,
            "LAST_DATE" to LocalDate.of(2026, 6, 1)
        )),
        creditSvc = creditSvc,
        additionalSvc = additionalSvc,
        gracePeriodSvc = gracePeriodSvc,
        amortizationSvc = amortizationSvc
    )

    private fun credit(id: Int) = CreditDTO(
        id = id,
        name = "Credito $id",
        date = LocalDate.of(2026, 1, 1),
        tax = 1.5,
        periods = 12,
        value = BigDecimal("100000"),
        quoteValue = BigDecimal("9000"),
        kindOf = KindPaymentsEnums.MONTHLY,
        kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
    )

    private fun additional(id: Int) = AdditionalCreditDTO(
        id = id,
        name = "Adicional $id",
        value = BigDecimal("500"),
        creditCode = 1L,
        startDate = LocalDate.of(2026, 1, 1),
        endDate = LocalDate.of(2026, 6, 1)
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
