package co.com.japl.module.creditcard.views.sms.list

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.SMSCreditCard
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.module.creditcard.controllers.smscreditcard.list.SmsCreditCardViewModel
import co.com.japl.ui.testutil.FakeCreditCardPort
import co.com.japl.ui.testutil.FakeSMSCreditCardPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class SmsListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_smsExist_thenShowsPhoneNumbersWithoutLoadingProgress() {
        val viewModel = viewModel(FakeSMSCreditCardPort(mutableListOf(sms(1, "1234567890"), sms(2, "0987654321"))))

        composeRule.setContent { MaterialThemeComposeUI { SMS(viewModel) } }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("1234567890", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("1234567890", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("0987654321", useUnmergedTree = true).assertExists()
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenLoadingProgressDisappears() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1, "1234567890")), failOnGetAllByCode = true)
        val viewModel = viewModel(fake)

        composeRule.setContent { MaterialThemeComposeUI { SMS(viewModel) } }
        composeRule.waitUntil(5_000) { fake.getAllByCodeCalls >= 1 && !viewModel.load.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun viewModel(smsPort: FakeSMSCreditCardPort) = SmsCreditCardViewModel(
        smsPort,
        FakeCreditCardPort(mutableListOf(card())),
        null
    )

    private fun card() = CreditCardDTO(
        id = 1,
        name = "Visa",
        maxQuotes = 1,
        cutOffDay = 1,
        warningValue = BigDecimal.ZERO,
        create = LocalDateTime.of(2026, 1, 1, 0, 0),
        status = true,
        interest1Quote = false,
        interest1NotQuote = false
    )

    private fun sms(id: Int, phone: String) = SMSCreditCard(
        id = id,
        phoneNumber = phone,
        codeCreditCard = 1,
        nameCreditCard = "Visa",
        pattern = "pattern",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        active = true
    )
}
