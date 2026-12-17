package co.com.japl.module.paid.views.sms.list

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.SMSPaidDTO
import co.com.japl.module.paid.controllers.sms.list.SmsViewModel
import co.com.japl.ui.testutil.FakeAccountPort
import co.com.japl.ui.testutil.FakeSMSPaidPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SmsPaidListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_smsExistForGoogleAccount_thenShowsPhonesWithoutLoadingProgress() {
        val fake = FakeSMSPaidPort(mutableListOf(sms(1, "3001112233"), sms(2, "3004445566")))
        val viewModel = viewModel(fake)

        composeRule.setContent { MaterialThemeComposeUI { SMS(viewModel) } }
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("3001112233", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("3001112233", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("3004445566", useUnmergedTree = true).assertExists()
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenLoadingProgressDisappears() {
        val fake = FakeSMSPaidPort(mutableListOf(sms(1, "3001112233")), failOnGetAllByCodeAccount = true)
        val viewModel = viewModel(fake)

        composeRule.setContent { MaterialThemeComposeUI { SMS(viewModel) } }
        composeRule.waitUntil(5_000) { fake.getAllByCodeAccountCalls >= 1 && !viewModel.load.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun viewModel(fake: FakeSMSPaidPort) = SmsViewModel(
        svc = fake,
        accountSvc = FakeAccountPort(listOf(FakeAccountPort.googleAccount(1)).toMutableList()),
        navController = null
    )

    private fun sms(id: Int, phone: String) = SMSPaidDTO(
        id = id,
        phoneNumber = phone,
        codeAccount = 1,
        nameAccount = "Google Account",
        pattern = "pattern",
        active = true
    )
}
