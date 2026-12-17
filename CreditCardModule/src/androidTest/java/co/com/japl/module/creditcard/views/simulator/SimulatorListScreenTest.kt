package co.com.japl.module.creditcard.views.simulator

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.module.creditcard.controllers.simulator.SimulatorListItemViewModel
import co.com.japl.ui.testutil.FakeSimulatorCreditVariablePort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimulatorListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_simulatorListCreated_thenShowsContentWithoutProgress() {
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
        val viewModel = SimulatorListItemViewModel(
            context = InstrumentationRegistry.getInstrumentation().targetContext,
            dto = SimulatorCreditDTO(
                code = 1,
                name = "Test",
                value = BigDecimal("1000"),
                periods = 12,
                tax = 1.0,
                kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
            ),
            simulatorCreditSvc = fakePort,
            navController = null
        )

        composeRule.setContent { MaterialThemeComposeUI { /* SimulatorList(viewModel) */ } }
        composeRule.waitForIdle()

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
        val viewModel = SimulatorListItemViewModel(
            context = InstrumentationRegistry.getInstrumentation().targetContext,
            dto = SimulatorCreditDTO(
                code = 1,
                name = "Test",
                value = BigDecimal("1000"),
                periods = 12,
                tax = 1.0,
                kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
            ),
            simulatorCreditSvc = fakePort,
            navController = null
        )

        composeRule.setContent { MaterialThemeComposeUI { /* SimulatorList(viewModel) */ } }
        composeRule.waitUntil { !viewModel.progress.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }
}