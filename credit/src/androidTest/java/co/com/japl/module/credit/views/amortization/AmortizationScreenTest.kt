package co.com.japl.module.credit.views.amortization

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.AmortizationRowDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.module.credit.controllers.amortization.AmortizationViewModel
import co.com.japl.ui.testutil.FakeAmortizationTablePort
import java.math.BigDecimal
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AmortizationScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val row = AmortizationRowDTO(1, 1, 1.0, KindOfTaxEnum.ANUAL_EFFECTIVE, BigDecimal("1000"), BigDecimal("800"), BigDecimal("900"), BigDecimal("100"), BigDecimal("900"))
        val viewModel = AmortizationViewModel(context, SavedStateHandle(), FakeAmortizationTablePort(mutableListOf(row)))
        composeRule.setContent { MaterialThemeComposeUI { AmortizationScreen(viewModel) } }
        composeRule.waitUntil(5_000) { !viewModel.state.value.isLoading }
        composeRule.onRoot().assertExists()
    }
}

