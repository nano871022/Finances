package co.com.japl.module.paid.controllers.paid.list

import android.content.ContextWrapper
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.paid.IEmailPaidPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import java.time.YearMonth
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class PaidViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_readEmailRequiresConsent_thenConsentStateIsExposed() {
        val emailSvc = mock<IEmailPaidPort>()
        whenever(emailSvc.isEmailAccessGranted()).thenReturn(true)
        whenever(emailSvc.hasActiveEmail()).thenReturn(true)
        whenever(emailSvc.checkEmailAccess()).thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(emailSvc)

        viewModel.readEmail(ContextWrapper(null))

        waitUntil { viewModel.consentRequired.value }
        assertTrue(viewModel.consentRequired.value)
    }

    @Test
    fun when_readEmailRequiresConsent_thenLoaderStops() {
        val emailSvc = mock<IEmailPaidPort>()
        whenever(emailSvc.isEmailAccessGranted()).thenReturn(true)
        whenever(emailSvc.hasActiveEmail()).thenReturn(true)
        whenever(emailSvc.checkEmailAccess()).thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(emailSvc)

        viewModel.readEmail(ContextWrapper(null))

        waitUntil { !viewModel.loaderState.value }
        assertFalse(viewModel.loaderState.value)
    }

    private fun newViewModel(emailSvc: IEmailPaidPort) = PaidViewModel(
        accountCode = 1,
        period = YearMonth.now(),
        prefs = null,
        emailSvc = emailSvc
    )
}
