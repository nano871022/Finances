package co.com.japl.module.credit.views.recap

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.RecapCreditDTO
import co.com.japl.module.credit.controllers.recap.RecapViewModel
import co.com.japl.ui.testutil.FakeCreditPort
import java.math.BigDecimal
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecapScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val recap = RecapCreditDTO(1, 1, 2026, "Credito", BigDecimal("900"), BigDecimal("100"), BigDecimal("800"), BigDecimal("800"), BigDecimal.ZERO)
        val viewModel = RecapViewModel(FakeCreditPort(recap = mutableListOf(recap)), SavedStateHandle())
        composeRule.setContent { MaterialThemeComposeUI { Recap(viewModel) } }
        composeRule.waitUntil(5_000) { !viewModel.loader.value }
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertCountEquals(0)
        composeRule.onRoot().assertExists()
    }
}

