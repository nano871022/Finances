package co.com.japl.module.paid.controllers.emailpaid.form

import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.paid.IEmailPaidPort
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

class EmailPaidViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_loadEmailSamplesRequiresConsent_thenConsentStateIsExposed() {
        val svc = mock<IEmailPaidPort>()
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
        val svc = mock<IEmailPaidPort>()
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
        val svc = mock<IEmailPaidPort>()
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
        val svc = mock<IEmailPaidPort>()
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
        val svc = mock<IEmailPaidPort>()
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
        val svc = mock<IEmailPaidPort>()
        whenever(svc.validateMessagePattern(any(), any()))
            .thenReturn(listOf(EmailValidationDTO(matched = true, bodySnippet = "body")))
        val viewModel = newViewModel(svc)
        viewModel.fillForm()

        viewModel.validatePatternWithMessages()

        waitUntil { viewModel.validationResult.value.isNotEmpty() }
        assertEquals("Success", viewModel.validationResult.value)
    }

    private fun newViewModel(svc: IEmailPaidPort) = EmailPaidViewModel(
        codeEmailPaid = null,
        svc = svc,
        accountSvc = null,
        navController = null,
        llmService = null,
        prefs = null,
        context = null
    )

    private fun EmailPaidViewModel.fillForm() {
        account.value = Pair(1, "Cuenta")
        sender.value = "banco@example.com"
        subjectPattern.value = "Pago"
        bodyPattern.value = "Valor (.+)"
    }
}
