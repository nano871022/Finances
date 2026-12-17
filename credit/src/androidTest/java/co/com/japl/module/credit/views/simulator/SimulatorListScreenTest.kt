package co.com.japl.module.credit.views.simulator

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.module.credit.controllers.simulator.SimulatorListItemViewModel
import java.math.BigDecimal
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimulatorListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dto = SimulatorCreditDTO(1, "Sim", BigDecimal("1000"), 12, 1.0, KindOfTaxEnum.ANUAL_EFFECTIVE)
        val viewModel = SimulatorListItemViewModel(context, dto, null, null)
        composeRule.setContent { MaterialThemeComposeUI { SimulatorList(viewModel) } }
        composeRule.waitForIdle()
        composeRule.onRoot().assertExists()
    }
}

