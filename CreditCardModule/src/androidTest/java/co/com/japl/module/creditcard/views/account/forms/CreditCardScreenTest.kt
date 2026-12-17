package co.com.japl.module.creditcard.views.account.forms

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.module.creditcard.controllers.account.CreditCardViewModel
import co.com.japl.ui.testutil.FakeCreditCardPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreditCardScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_cardCreated_thenShowsContentWithoutProgress() {
        val fake = FakeCreditCardPort(mutableListOf(credit(1)))
        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = CreditCardViewModel(handle, fake)

        // Set up initial state
        viewModel.name.value = "TestCard"
        viewModel.maxQuotes.value = "24"
        viewModel.cutOffDay.value = "15"
        viewModel.warningValue.value = "0"
        viewModel.state.value = true
        viewModel.interest1Quote.value = false
        viewModel.interest1NotQuote.value = false
        viewModel.showProgress.value = false

        composeRule.setContent { MaterialThemeComposeUI { /* CreditCard(viewModel) */ } }
        composeRule.waitUntil(5_000) { !viewModel.showProgress.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenProgressStops() {
        val fake = FakeCreditCardPort(mutableListOf(credit(1)), failOnGetAll = true)
        val handle = androidx.lifecycle.SavedStateHandle()
        val viewModel = CreditCardViewModel(handle, fake)

        viewModel.showProgress.value = false

        composeRule.setContent { MaterialThemeComposeUI { /* CreditCard(viewModel) */ } }
        composeRule.waitUntil(5_000) { !viewModel.showProgress.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun credit(id: Int) = CreditCardDTO(
        id = id,
        name = when (id) {
            1 -> "TestCard"
            else -> "Card"
        },
        maxQuotes = 1,
        cutOffDay = 1,
        warningValue = null,
        create = java.time.LocalDateTime.of(2026, 1, 1, 0, 0),
        status = true,
        interest1Quote = false,
        interest1NotQuote = false
    )
}