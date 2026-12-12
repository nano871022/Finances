package co.com.japl.module.creditcard.views.bought

import android.app.Activity
import android.content.ContextWrapper
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.ISMSCreditCardPort
import co.com.japl.module.creditcard.R
import co.com.japl.ui.Prefs
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_checkEmailAccessRequiresConsent_thenConsentStateIsExposed() {
        val emailSvc = mock<IEmailCreditCardPort>()
        whenever(emailSvc.checkEmailAccess())
            .thenAnswer { throw EmailConsentRequiredException(null) }
        val viewModel = newViewModel(emailSvc)

        viewModel.readEmail(null)

        waitUntil { viewModel.consentRequired.value }
        assertTrue(viewModel.consentRequired.value)
    }

    @Test
    fun when_onConsentResultIsCancelled_thenReturnsDeniedMessage() {
        val viewModel = newViewModel(mock())

        val message = viewModel.onConsentResult(Activity.RESULT_CANCELED)

        assertEquals(R.string.email_consent_denied, message)
    }

    @Test
    fun when_onConsentResultIsCancelled_thenConsentStateIsCleared() {
        val viewModel = newViewModel(mock())

        viewModel.onConsentResult(Activity.RESULT_CANCELED)

        assertFalse(viewModel.consentRequired.value)
    }

    private fun newViewModel(emailSvc: IEmailCreditCardPort) = SettingsViewModel(
        prefs = fakePrefs(),
        emailCCSvc = emailSvc,
        smsSvc = mock<ISMSCreditCardPort>()
    )

    private fun fakePrefs(): Prefs {
        val sharedPreferences = mock<android.content.SharedPreferences>()
        Mockito.`when`(
            sharedPreferences.getString(any(), any())
        ).thenReturn("0")

        return Prefs(
            object : ContextWrapper(null) {
                override fun getSharedPreferences(
                    name: String,
                    mode: Int
                ): android.content.SharedPreferences = sharedPreferences
            }
        )
    }
}
