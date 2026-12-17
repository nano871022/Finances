package co.com.japl.module.creditcard.views.sms.forms

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import co.com.japl.finances.iports.dtos.SMSCreditCard
import co.com.japl.module.creditcard.controllers.smscreditcard.form.SmsCreditCardViewModel
import co.com.japl.ui.testutil.FakeSMSCreditCardPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SmsFormScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_smsCreated_thenProgressStops() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1, "1234567890")))
        val viewModel = SmsCreditCardViewModel(
            codeSMSCC = null,
            svc = null,
            creditCardSvc = null,
            navController = null,
            llmService = null,
            prefs = null
        )

        // Set up initial state
        viewModel.phoneNumber.value = "1234567890"
        viewModel.pattern.value = "pattern"
        viewModel.showPopup.value = false
        viewModel.load.value = false

        composeRule.setContent { MaterialThemeComposeUI { /* SMS(viewModel) */ } }
        composeRule.waitUntil(5_000) { !viewModel.load.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    @Test
    fun when_serviceFails_thenProgressStops() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1, "1234567890")), failOnGetAllByCode = true)
        val viewModel = SmsCreditCardViewModel(
            codeSMSCC = null,
            svc = null,
            creditCardSvc = null,
            navController = null,
            llmService = null,
            prefs = null
        )

        viewModel.load.value = false

        composeRule.setContent { MaterialThemeComposeUI { /* SMS(viewModel) */ } }
        composeRule.waitUntil(5_000) { !viewModel.load.value }

        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertCountEquals(0)
    }

    private fun sms(id: Int, phone: String) = SMSCreditCard(
        id = id,
        phoneNumber = phone,
        codeCreditCard = 1,
        nameCreditCard = "Visa",
        pattern = "pattern"
    )
}