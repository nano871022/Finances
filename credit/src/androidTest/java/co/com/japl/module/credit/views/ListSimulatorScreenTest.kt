package co.com.japl.module.credit.views

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.module.credit.controllers.simulator.SimulatorListViewModel
import co.com.japl.ui.testutil.FakeSimulatorCreditFixPort
import java.math.BigDecimal

import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ListSimulatorScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewModel = SimulatorListViewModel(
            context,
            null,
            FakeSimulatorCreditFixPort(mutableListOf(creditListSimulator(1))),
            null
        )
        composeRule.setContent { MaterialThemeComposeUI { ListSimulator(viewModel) } }
        composeRule.waitUntil(5_000) { viewModel.list.isNotEmpty() && !viewModel.progres.value }
        composeRule.onRoot().assertExists()
    }
}

private fun creditListSimulator(code: Int) = SimulatorCreditDTO(
    code = code,
    name = "Sim",
    value = BigDecimal("1000"),
    periods = 12,
    tax = 1.0,
    kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
)
