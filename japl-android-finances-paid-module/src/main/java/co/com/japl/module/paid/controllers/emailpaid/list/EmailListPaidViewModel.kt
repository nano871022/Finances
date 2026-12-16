package co.com.japl.module.paid.controllers.emailpaid.list

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.EmailPaidDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.paid.IEmailPaidPort
import co.com.japl.module.paid.R
import co.com.japl.module.paid.navigations.EmailPaid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EmailListPaidViewModel(
    private val svc: IEmailPaidPort?,
    private val navController: NavController?
) : ViewModel() {

    val load = mutableStateOf(true)

    fun getNavController(): NavController? = navController

    val hasGmailPermission = mutableStateOf(svc?.isEmailAccessGranted() ?: false)
    val consentRequired = mutableStateOf(false)
    val consentIntent = mutableStateOf<Intent?>(null)

    fun validateAccess() {
        viewModelScope.launch {
            try {
                val granted = withContext(Dispatchers.IO) {
                    svc?.checkEmailAccess() ?: false
                }
                hasGmailPermission.value = granted
                if (granted) consentRequired.value = false
            } catch (e: EmailConsentRequiredException) {
                consentIntent.value = e.consentIntent
                consentRequired.value = true
                hasGmailPermission.value = false
            } catch (e: Exception) {
                Log.e(javaClass.simpleName, "No se pudo validar Gmail: ${e.message}", e)
                hasGmailPermission.value = false
            }
        }
    }

    fun onConsentResult(resultCode: Int): Int? {
        consentRequired.value = false
        consentIntent.value = null
        return if (resultCode == Activity.RESULT_OK) {
            validateAccess()
            R.string.email_consent_granted
        } else {
            R.string.email_consent_denied
        }
    }

    fun dismissConsent() {
        consentRequired.value = false
        consentIntent.value = null
    }

    fun navigateToLogin() {
        navController?.let {
            co.com.japl.module.paid.navigations.LoginNavigation.navigateToLogin(it)
        }
    }
    val list = mutableStateListOf<EmailPaidDTO>()

    fun reload() {
        load.value = true
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    svc?.getAll()
                }
                if (items != null) {
                    list.clear()
                    list.addAll(items)
                }
            } catch (e: Exception) {
                Log.e(javaClass.simpleName, "No se pudo cargar la lista de correos: ${e.message}", e)
            } finally {
                load.value = false
            }
        }
    }

    fun add() {
        navController?.let { EmailPaid.navigate(it) }
    }

    fun edit(id: Int) {
        navController?.let { EmailPaid.navigate(id, it) }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                svc?.delete(id) == true
            }
            if (result) {
                reload()
            }
        }
    }

    fun activate(id: Int, active: Boolean) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                svc?.activate(id, active) == true
            }
            if (result) {
                reload()
            }
        }
    }

    fun clone(id: Int) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                svc?.clone(id) == true
            }
            if (result) {
                reload()
            }
        }
    }
}