package co.com.japl.module.creditcard.views.email.list

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.module.creditcard.controllers.emailcreditcard.list.EmailListCreditCardViewModel
import co.com.japl.ui.testutil.FakeEmailCreditCardPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmailListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_emailsExist_thenShowsSendersWithoutLoadingProgress() {
        val fake = FakeEmailCreditCardPort(
            mutableListOf(email(1, "visa@bank.com"), email(2, "mc@bank.com"))
        )
        val viewModel = EmailListCreditCardViewModel(fake, null)

        composeRule.setContent { MaterialThemeComposeUI { EmailList(viewModel) } }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("visa@bank.com", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("visa@bank.com", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("mc@bank.com", useUnmergedTree = true).assertExists()
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenLoadingProgressDisappears() {
        val fake = FakeEmailCreditCardPort(mutableListOf(email(1, "visa@bank.com")), failOnGetAll = true)
        val viewModel = EmailListCreditCardViewModel(fake, null)

        composeRule.setContent { MaterialThemeComposeUI { EmailList(viewModel) } }
        composeRule.waitUntil(5_000) { fake.getAllCalls >= 1 && !viewModel.load.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun email(id: Int, sender: String) = EmailCreditCardDTO(
        id = id,
        sender = sender,
        subjectPattern = "subject",
        bodyPattern = "body",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        codeCreditCard = 1,
        nameCreditCard = "Banco",
        active = true
    )
}
