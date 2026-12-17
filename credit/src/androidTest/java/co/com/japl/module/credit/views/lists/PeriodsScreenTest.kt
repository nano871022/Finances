package co.com.japl.module.credit.views.lists

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import co.com.japl.finances.iports.dtos.PeriodCreditDTO
import co.com.japl.module.credit.controllers.list.PeriodsViewModel
import co.com.japl.ui.testutil.FakePeriodCreditPort
import java.math.BigDecimal
import java.time.YearMonth
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PeriodsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val viewModel = PeriodsViewModel(
            FakePeriodCreditPort(mutableListOf(
                PeriodCreditDTO(YearMonth.of(2026, 1), 1, BigDecimal("1000"))
            ))
        )
        composeRule.setContent { MaterialThemeComposeUI { Periods(viewModel) } }
        composeRule.waitUntil(5_000) { viewModel.records.isNotEmpty() && !viewModel.loading.value }
        composeRule.onRoot().assertExists()
    }
}

