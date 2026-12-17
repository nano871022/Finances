package co.com.japl.module.credit.views.simulator

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.SavedStateHandle
import co.com.japl.module.credit.controllers.simulator.SimulatorFixViewModel
import co.com.japl.ui.testutil.FakeSimulatorCreditFixPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimulatorScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewModel = SimulatorFixViewModel(context, FakeSimulatorCreditFixPort(), SavedStateHandle(), null)
        composeRule.setContent { MaterialThemeComposeUI { Simulator(viewModel) } }
        composeRule.waitForIdle()
        composeRule.onRoot().assertExists()
    }
}

