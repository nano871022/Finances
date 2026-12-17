package co.com.japl.module.paid.views.email.list

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.EmailPaidDTO
import co.com.japl.module.paid.controllers.emailpaid.list.EmailListPaidViewModel
import co.com.japl.ui.testutil.FakeEmailPaidPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmailListPaidScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_paidEmailsExist_thenShowsSendersWithoutLoadingProgress() {
        val fake = FakeEmailPaidPort(
            mutableListOf(email(1, "payment@bank.com"), email(2, "advance@bank.com"))
        )
        val viewModel = EmailListPaidViewModel(fake, null)

        composeRule.setContent { MaterialThemeComposeUI { EmailListPaid(viewModel) } }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("payment@bank.com", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("payment@bank.com", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("advance@bank.com", useUnmergedTree = true).assertExists()
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenLoadingProgressDisappears() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1, "payment@bank.com")), failOnGetAll = true)
        val viewModel = EmailListPaidViewModel(fake, null)

        composeRule.setContent { MaterialThemeComposeUI { EmailListPaid(viewModel) } }
        composeRule.waitUntil(5_000) { fake.getAllCalls >= 1 && !viewModel.load.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun email(id: Int, sender: String) = EmailPaidDTO(
        id = id,
        sender = sender,
        subjectPattern = "subject",
        bodyPattern = "body",
        codeAccount = 1,
        nameAccount = "Google Account",
        active = true
    )
}
