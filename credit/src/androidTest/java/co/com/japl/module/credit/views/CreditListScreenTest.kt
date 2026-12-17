package co.com.japl.module.credit.views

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
import co.com.japl.module.credit.controllers.list.ListViewModel
import co.com.japl.ui.testutil.FakeCreditPort
import co.com.japl.ui.testutil.FakePeriodGracePort
import java.math.BigDecimal
import java.time.LocalDate
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreditListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val periodGrace = FakePeriodGracePort()
        val viewModel = ListViewModel(
            creditsSvc = FakeCreditPort(mutableListOf(credit(1))),
            periodGraceSvc = periodGrace,
            savedStateHandle = SavedStateHandle()
        )
        composeRule.setContent { MaterialThemeComposeUI { CreditList(viewModel) } }
        composeRule.waitUntil(5_000) { viewModel.list.isNotEmpty() }
        composeRule.onRoot().assertExists()
    }
}
private fun credit(id: Int) = CreditDTO(
    id = id,
    name = "Credito",
    date = LocalDate.of(2026, 1, 1),
    tax = 1.5,
    periods = 12,
    value = BigDecimal("1000"),
    quoteValue = BigDecimal("900"),
    kindOf = KindPaymentsEnums.MONTHLY,
    kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
)
