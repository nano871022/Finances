package co.com.japl.module.creditcard.controllers.emailcreditcard.list

import android.app.Activity
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import co.com.japl.module.creditcard.navigations.EmailListCreditCard
import co.com.japl.module.creditcard.R

class EmailListCreditCardViewModel(val svc: IEmailCreditCardPort?, val navController: NavController?) : ViewModel(){

    val load = mutableStateOf(true)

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
        navController?.let { co.com.japl.module.creditcard.navigations.LoginNavigation.navigateToLogin(it) }
    }
    val list = mutableStateListOf<EmailCreditCardDTO>()

    fun create(){
        navController?.let{
            EmailListCreditCard.navigate(0,it)
        }
    }

    fun edit(id:Int){
        navController?.let{
            EmailListCreditCard.navigate(id,it)
        }
    }

    private fun runAction(actionDescription: String, action: suspend () -> Boolean) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { action() }
            }.onFailure { e ->
                Log.e(javaClass.simpleName, "No se pudo $actionDescription: ${e.message}", e)
            }.onSuccess { resp ->
                if (resp) reload()
            }
        }
    }

    fun activate(id: Int, active: Boolean) {
        runAction("activar el registro") {
            svc?.activate(id, active) ?: false
        }
    }

    fun delete(id: Int) {
        runAction("eliminar el registro") {
            svc?.delete(id) ?: false
        }
    }

    fun clone(id: Int) {
        runAction("clonar el registro") {
            svc?.clone(id) ?: false
        }
    }

    fun reload() {
        load.value = true
        viewModelScope.launch {
            try {
                val items = withContext(Dispatchers.IO) {
                    svc?.getAll().orEmpty()
                }
                list.clear()
                list.addAll(items)
            } catch (e: Exception) {
                Log.e(javaClass.simpleName, "No se pudo cargar la lista de correos: ${e.message}", e)
            } finally {
                load.value = false
            }
        }
    }

}