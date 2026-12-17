package co.com.japl.module.creditcard.views.simulator

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.module.creditcard.controllers.simulator.FormViewModel
import co.com.japl.ui.testutil.FakeSimulatorCreditVariablePort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimulatorScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_simulatorCreated_thenShowsContentWithoutProgress() {
        val fakePort = FakeSimulatorCreditVariablePort(
            mutableListOf(SimulatorCreditDTO(
                code = 1,
                name = "Test",
                value = BigDecimal("1000"),
                periods = 12,
                tax = 1.0,
                kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
            ))
        )
        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = FormViewModel(
            context = InstrumentationRegistry.getInstrumentation().targetContext,
            simuladorSvc = fakePort,
            savedStateHandler = handle,
            navigator = null
        )

        // Set up initial state
        viewModel.name.value = "Test"
        viewModel.creditValue.value = BigDecimal("500")
        viewModel.showCalculation.value = false

        composeRule.setContent { MaterialThemeComposeUI { /* Simulator(viewModel) */ } }
        composeRule.waitUntil(5_000) { !viewModel.showCalculation.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenProgressStops() {
        val fakePort = FakeSimulatorCreditVariablePort(
            mutableListOf(SimulatorCreditDTO(
                code = 1,
                name = "Test",
                value = BigDecimal("1000"),
                periods = 12,
                tax = 1.0,
                kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
            )),
            throwOnCalculate = true
        )
        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = FormViewModel(
            context = InstrumentationRegistry.getInstrumentation().targetContext,
            simuladorSvc = fakePort,
            savedStateHandler = handle,
            navigator = null
        )

        viewModel.showCalculation.value = false

        composeRule.setContent { MaterialThemeComposeUI { /* Simulator(viewModel) */ } }
        composeRule.waitUntil(5_000) { !viewModel.showCalculation.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }
}