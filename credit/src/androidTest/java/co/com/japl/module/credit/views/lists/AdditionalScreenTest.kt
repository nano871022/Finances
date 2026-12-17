package co.com.japl.module.credit.views.lists

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.AdditionalCreditDTO
import co.com.japl.module.credit.controllers.list.AdditionalViewModel
import co.com.japl.ui.testutil.FakeAdditionalPort
import java.math.BigDecimal
import java.time.LocalDate
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdditionalScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewModel = AdditionalViewModel(
            context,
            SavedStateHandle(),
            FakeAdditionalPort(mutableListOf(
                AdditionalCreditDTO(1, "Adicional", BigDecimal("500"), 0L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 1))
            ))
        )
        composeRule.setContent { MaterialThemeComposeUI { Additional(viewModel) } }
        composeRule.waitUntil(5_000) { viewModel.list.isNotEmpty() && !viewModel.loading.value }
        composeRule.onRoot().assertExists()
    }
}

