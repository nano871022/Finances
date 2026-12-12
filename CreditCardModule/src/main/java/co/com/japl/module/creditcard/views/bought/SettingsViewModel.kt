package co.com.japl.module.creditcard.views.bought

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.ISMSCreditCardPort
import co.com.japl.module.creditcard.R
import co.com.japl.ui.Prefs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: Prefs,
    private val emailCCSvc: IEmailCreditCardPort,
    private val smsSvc: ISMSCreditCardPort
) : ViewModel() {

    val state = mutableStateOf(false)
    val simulatorState = mutableStateOf(false)

    val daysSmsRead = mutableStateOf("${prefs.creditCardSMSDaysRead}")
    val errorDaysSmsRead = mutableStateOf(false)

    val daysEmailRead = mutableStateOf("${prefs.creditCardEmailDaysRead}")
    val errorDaysEmailRead = mutableStateOf(false)

    val consentRequired = mutableStateOf(false)
    val consentIntent = mutableStateOf<Intent?>(null)
    private var pendingAction: (() -> Unit)? = null

    fun hasActiveSms(): Boolean {
        return smsSvc.hasActiveSms()
    }

    fun hasActiveEmail(): Boolean {
        return emailCCSvc.hasActiveEmail()
    }

    fun readEmail(context: Context?) {
        val numDaysRead = daysEmailRead.value.toIntOrNull() ?: prefs.creditCardEmailDaysRead
        viewModelScope.launch {
            try {
                val granted = withContext(Dispatchers.IO) {
                    emailCCSvc.checkEmailAccess()
                }
                if (!granted) {
                    withContext(Dispatchers.Main) {
                        context?.let {
                            Toast.makeText(it, R.string.email_access_not_granted, Toast.LENGTH_LONG).show()
                        }
                    }
                    return@launch
                }

                if (!emailCCSvc.hasActiveEmail()) return@launch

                withContext(Dispatchers.IO) {
                    emailCCSvc.read(numDaysRead)
                }
                withContext(Dispatchers.Main) {
                    context?.let {
                        Toast.makeText(it, R.string.email_read_process_completed, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: EmailConsentRequiredException) {
                pendingAction = { readEmail(context) }
                consentIntent.value = e.consentIntent
                consentRequired.value = true
            } catch (e: Exception) {
                Log.e(javaClass.simpleName, "Error leyendo correo: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    context?.let {
                        Toast.makeText(it, R.string.email_read_process_error, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    fun onConsentResult(resultCode: Int): Int? {
        consentRequired.value = false
        consentIntent.value = null
        return if (resultCode == Activity.RESULT_OK) {
            pendingAction?.invoke()
            pendingAction = null
            R.string.email_consent_granted
        } else {
            pendingAction = null
            R.string.email_consent_denied
        }
    }

    fun dismissConsent() {
        consentRequired.value = false
        consentIntent.value = null
        pendingAction = null
    }

    fun save(context: Context) {        validation()
        if ((!hasActiveEmail() || !errorDaysEmailRead.value) && (!hasActiveSms() || !errorDaysSmsRead.value)) {
            if (hasActiveEmail()) {
                daysEmailRead.value.toIntOrNull()?.let {
                    prefs.creditCardEmailDaysRead = it
                }
            }
            if (hasActiveSms()) {
                daysSmsRead.value.toIntOrNull()?.let {
                    prefs.creditCardSMSDaysRead = it
                }
            }
            state.value = false
            Toast.makeText(context, R.string.toast_successful_update, Toast.LENGTH_SHORT).show()
        }
    }

    fun validation() {
        if (hasActiveEmail()) {
            daysEmailRead.value.takeIf { it.isNotEmpty() && isNumber(it) }?.let {
                errorDaysEmailRead.value = false
            } ?: run {
                errorDaysEmailRead.value = true
            }
        }
        if (hasActiveSms()) {
            daysSmsRead.value.takeIf { it.isNotEmpty() && isNumber(it) }?.let {
                errorDaysSmsRead.value = false
            } ?: run {
                errorDaysSmsRead.value = true
            }
        }
    }

    private fun isNumber(s: String): Boolean {
        return s.all { it.isDigit() }
    }
}
