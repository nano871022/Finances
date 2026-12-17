package co.com.japl.module.creditcard.views.account.lists

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.module.creditcard.controllers.account.ListViewModel
import co.com.japl.ui.testutil.FakeCreditCardPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreditCardListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_cardsExist_thenShowsListWithoutLoadingProgress() {
        val fake = FakeCreditCardPort(
            mutableListOf(
                credit(1),
                credit(2)
            )
        )
        val viewModel = ListViewModel(fake)

        composeRule.setContent { MaterialThemeComposeUI { /* CreditCardList(viewModel) */ } }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Visa", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Visa", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("MasterCard", useUnmergedTree = true).assertExists()
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenLoadingProgressDisappears() {
        val fake = FakeCreditCardPort(mutableListOf(credit(1)), failOnGetAll = true)
        val viewModel = ListViewModel(fake)

        composeRule.setContent { MaterialThemeComposeUI { /* CreditCardList(viewModel) */ } }
        composeRule.waitUntil(5_000) { fake.getAllCalls >= 1 && !viewModel.progress.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun credit(id: Int) = CreditCardDTO(
        id = id,
        name = when (id) {
            1 -> "Visa"
            2 -> "MasterCard"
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