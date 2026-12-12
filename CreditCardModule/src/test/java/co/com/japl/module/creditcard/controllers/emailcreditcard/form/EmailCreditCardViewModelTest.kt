package co.com.japl.module.creditcard.controllers.emailcreditcard.form

import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class EmailCreditCardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_loadEmailSamplesRequiresConsent_thenConsentStateIsExposed() {
        val svc = mock<IEmailCreditCardPort>()
        whenever(svc.getEmailList(any(), any(), any()))
            .thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(svc)
        viewModel.sender.value = "banco@example.com"

        viewModel.loadEmailSamples()

        waitUntil { viewModel.consentRequired.value }
        assertTrue(viewModel.consentRequired.value)
    }

    @Test
    fun when_loadEmailSamplesRequiresConsent_thenEmailDialogIsHidden() {
        val svc = mock<IEmailCreditCardPort>()
        whenever(svc.getEmailList(any(), any(), any()))
            .thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(svc)
        viewModel.sender.value = "banco@example.com"

        viewModel.loadEmailSamples()

        waitUntil { viewModel.consentRequired.value }
        assertFalse(viewModel.showEmailDialog.value)
    }

    @Test
    fun when_validatePatternRequiresConsent_thenConsentStateIsExposed() {
        val svc = mock<IEmailCreditCardPort>()
        whenever(svc.validateMessagePattern(any(), any()))
            .thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(svc)
        viewModel.fillForm()

        viewModel.validatePatternWithMessages()

        waitUntil { viewModel.consentRequired.value }
        assertTrue(viewModel.consentRequired.value)
    }

    @Test
    fun when_validatePatternRequiresConsent_thenProgressStops() {
        val svc = mock<IEmailCreditCardPort>()
        whenever(svc.validateMessagePattern(any(), any()))
            .thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(svc)
        viewModel.fillForm()

        viewModel.validatePatternWithMessages()

        waitUntil { viewModel.consentRequired.value }
        assertFalse(viewModel.validating.value)
    }

    @Test
    fun when_validatePatternSucceeds_thenProgressStops() {
        val svc = mock<IEmailCreditCardPort>()
        whenever(svc.validateMessagePattern(any(), any()))
            .thenReturn(listOf(EmailValidationDTO(matched = true, bodySnippet = "body")))
        val viewModel = newViewModel(svc)
        viewModel.fillForm()

        viewModel.validatePatternWithMessages()

        waitUntil { !viewModel.validating.value }
        assertFalse(viewModel.validating.value)
    }

    @Test
    fun when_validatePatternSucceeds_thenValidationResultIsSuccess() {
        val svc = mock<IEmailCreditCardPort>()
        whenever(svc.validateMessagePattern(any(), any()))
            .thenReturn(listOf(EmailValidationDTO(matched = true, bodySnippet = "body")))
        val viewModel = newViewModel(svc)
        viewModel.fillForm()

        viewModel.validatePatternWithMessages()

        waitUntil { viewModel.validationResult.value.isNotEmpty() }
        assertEquals("Success", viewModel.validationResult.value)
    }

    private fun newViewModel(svc: IEmailCreditCardPort) = EmailCreditCardViewModel(
        codeEmailCC = null,
        svc = svc,
        creditCardSvc = null,
        navController = null,
        llmService = null,
        prefs = null,
        context = null
    )

    private fun EmailCreditCardViewModel.fillForm() {
        sender.value = "banco@example.com"
        subjectPattern.value = "Compra"
        bodyPattern.value = "Valor (.+)"
        creditCard.value = Pair(1, "Tarjeta")
        kindInterestRate.value = Pair(0, KindInterestRateEnum.CREDIT_CARD.name)
    }
}
