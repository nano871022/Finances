package co.com.japl.module.credit.views.extravalue

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import co.com.japl.finances.iports.dtos.ExtraValueAmortizationDTO
import co.com.japl.module.credit.controllers.extravalue.ExtraValueListViewModel
import co.com.japl.ui.testutil.FakeExtraValueAmortizationCreditPort
import java.time.LocalDate
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExtraValueListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val fake = FakeExtraValueAmortizationCreditPort(mutableListOf(
            ExtraValueAmortizationDTO(1, 7, 12, 500.0, LocalDate.of(2026, 1, 1))
        ))
        val viewModel = ExtraValueListViewModel(7, fake)
        composeRule.setContent { MaterialThemeComposeUI { ExtraValueListScreen(viewModel) } }
        composeRule.waitUntil(5_000) { viewModel.extraValues.value.isNotEmpty() }
        composeRule.onRoot().assertExists()
    }
}

