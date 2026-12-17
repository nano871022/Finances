package co.com.japl.module.credit.views.creditamortization

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.enums.KindPaymentsEnums
import co.com.japl.module.credit.controllers.creditamortization.CreditAmortizationViewModel
import co.com.japl.ui.testutil.FakeCreditPort
import java.math.BigDecimal
import java.time.LocalDate
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreditAmortizationScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val credit = CreditDTO(1, "Credito", LocalDate.of(2026, 1, 1), 1.5, 12, BigDecimal("1000"), BigDecimal("900"), KindPaymentsEnums.MONTHLY, KindOfTaxEnum.ANUAL_EFFECTIVE)
        val viewModel = CreditAmortizationViewModel(
            SavedStateHandle(mapOf("CREDIT_CODE" to 1L, "LAST_DATE" to LocalDate.of(2026, 6, 1))),
            FakeCreditPort(mutableListOf(credit)),
            null, null, null
        )
        composeRule.setContent { MaterialThemeComposeUI { CreditAmortizationScreen(viewModel) } }
        composeRule.waitUntil(5_000) { !viewModel.state.value.isLoading }
        composeRule.onRoot().assertExists()
    }
}

