package co.com.japl.module.paid.controllers.paid.list

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.PaidDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.paid.IEmailPaidPort
import co.com.japl.finances.iports.inbounds.paid.IPaidPort
import co.com.japl.finances.iports.inbounds.paid.ISMSPaidPort
import co.com.japl.finances.iports.inbounds.paid.ISmsPort
import co.com.japl.module.paid.R
import co.com.japl.module.paid.enums.PaidListOptions
import co.com.japl.module.paid.navigations.Paid
import co.com.japl.ui.Prefs
import co.com.japl.ui.utils.DateUtils
import co.com.japl.ui.utils.NumbersUtil
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@HiltViewModel(assistedFactory = PaidViewModel.Factory::class)
class PaidViewModel @AssistedInject constructor(
    @Assisted private val accountCode: Int,
    @Assisted private val period: YearMonth,
    private val paidSvc: IPaidPort? = null,
    val prefs: Prefs?,
    @Assisted private val navController: NavController? = null,
    private val emailSvc: IEmailPaidPort? = null,
    private val paidSmsSvc: ISmsPort? = null,
    private val smsPaidSvc: ISMSPaidPort? = null
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(accountCode: Int, period: YearMonth, navController: NavController?): PaidViewModel
    }

    val loaderState = mutableStateOf(true)
    val list = mutableStateMapOf<YearMonth, List<PaidDTO>>()

    val periodOfList = mutableStateOf("")
    val allValues = mutableStateOf(0.0)
    val paidEmailDaysRead = mutableStateOf("${prefs?.paidEmailDaysRead ?: 7}")
    val paidSMSDaysRead = mutableStateOf("${prefs?.paidSMSDaysRead ?: 7}")
    val errorPaidEmailDaysRead = mutableStateOf(false)
    val errorPaidSMSDaysRead = mutableStateOf(false)

    val settingState = mutableStateOf(false)

    val consentRequired = mutableStateOf(false)
    val consentIntent = mutableStateOf<Intent?>(null)
    private var pendingAction: (() -> Unit)? = null

    fun hasGmailPermission(context: Context): Boolean {
        return emailSvc?.isEmailAccessGranted() ?: false
    }

    fun hasActiveSms(): Boolean {
        return smsPaidSvc?.hasActiveSms() ?: false
    }

    fun hasActiveEmail(): Boolean {
        return emailSvc?.isEmailAccessGranted() == true && (emailSvc?.hasActiveEmail() == true)
    }

    fun newOne() {
        navController?.let {
            Paid.navigate(accountCode, it)
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            loaderState.value = true
            val result = withContext(Dispatchers.IO) {
                paidSvc?.delete(id) ?: false
            }
            if (result) {
                navController?.let {
                    Toast.makeText(it.context, R.string.toast_successful_deleted, Toast.LENGTH_LONG).show()
                }
                execute()
            } else {
                loaderState.value = false
                navController?.let {
                    Toast.makeText(it.context, R.string.toast_unsuccessful_deleted, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun edit(id: Int) {
        navController?.let {
            Paid.navigate(id, accountCode, it)
        }
    }

    fun endRecurrent(id: Int) {
        viewModelScope.launch {
            loaderState.value = true
            val result = withContext(Dispatchers.IO) {
                paidSvc?.endRecurrent(id) ?: false
            }
            if (result) {
                navController?.let { Toast.makeText(it.context, R.string.toast_successful_end_recurrent, Toast.LENGTH_LONG).show() }
                execute()
            } else {
                loaderState.value = false
                navController?.let { Toast.makeText(it.context, R.string.toast_unsuccessful_end_recurrent, Toast.LENGTH_LONG).show() }
            }
        }
    }

    fun copy(id: Int) {
        viewModelScope.launch {
            loaderState.value = true
            val result = withContext(Dispatchers.IO) {
                paidSvc?.copy(id) ?: false
            }
            if (result) {
                navController?.let { Toast.makeText(it.context, R.string.toast_successful_copy, Toast.LENGTH_LONG).show() }
                execute()
            } else {
                loaderState.value = false
                navController?.let { Toast.makeText(it.context, R.string.toast_unsuccessful_copy, Toast.LENGTH_LONG).show() }
            }
        }
    }

    fun readEmail(context: Context) {
        if (!hasActiveEmail()) return
        viewModelScope.launch {
            loaderState.value = true
            try {
                val granted = withContext(Dispatchers.IO) {
                    emailSvc?.checkEmailAccess() ?: false
                }
                if (!granted) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, R.string.email_access_not_granted, Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }

                if (emailSvc?.hasActiveEmail() != true) return@launch

                readEmail()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, R.string.email_read_process_completed, Toast.LENGTH_SHORT).show()
                }
                execute()
            } catch (e: EmailConsentRequiredException) {
                pendingAction = { readEmail(context) }
                consentIntent.value = e.consentIntent
                consentRequired.value = true
            } catch (e: Exception) {
                Log.e(javaClass.name, "Error leyendo correo: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, R.string.email_read_process_error, Toast.LENGTH_LONG).show()
                }
            } finally {
                loaderState.value = false
            }
        }
    }

    fun saveSettings(context: Context) {
        if ((!hasActiveSms() || !errorPaidSMSDaysRead.value) && (!hasActiveEmail() || !errorPaidEmailDaysRead.value)) {
            if (hasActiveSms()) {
                paidSMSDaysRead.value.toIntOrNull()?.let {
                    prefs?.paidSMSDaysRead = it
                }
            }
            if (hasActiveEmail()) {
                paidEmailDaysRead.value.toIntOrNull()?.let {
                    prefs?.paidEmailDaysRead = it
                }
            }
            settingState.value = false
            Toast.makeText(context, R.string.toast_save_successful, Toast.LENGTH_SHORT).show()
        }
    }

    fun validation() {
        if (hasActiveEmail()) {
            paidEmailDaysRead.value.takeIf { it.isNotEmpty() && NumbersUtil.isNumber(it) }?.let {
                errorPaidEmailDaysRead.value = false
            } ?: run {
                errorPaidEmailDaysRead.value = true
            }
        }

        if (hasActiveSms()) {
            paidSMSDaysRead.value.takeIf { it.isNotEmpty() && NumbersUtil.isNumber(it) }?.let {
                errorPaidSMSDaysRead.value = false
            } ?: run {
                errorPaidSMSDaysRead.value = true
            }
        }
    }

    fun readEmail() {
        if (!hasActiveEmail()) return
        val numDaysRead = paidEmailDaysRead.value.toIntOrNull() ?: prefs?.paidEmailDaysRead ?: 7
        emailSvc?.read(numDaysRead)
    }

    fun listOptions(dto: PaidDTO): List<PaidListOptions> {
        var list = PaidListOptions.values().toList()
        if (!dto.recurrent) {
            list = PaidListOptions.values().toList().filter { it != PaidListOptions.END }
        }
        if (!dto.datePaid.isAfter(LocalDateTime.now().minusMonths(2))) {
            list = list.filter { it != PaidListOptions.EDIT }
        }
        return list
    }

    fun reload() {
        periodOfList.value = period.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "CO")))
        loaderState.value = true
        viewModelScope.launch {
            try {
                execute()
            } catch (e: Exception) {
                Log.e(javaClass.name, "Error in reload: ${e.message}", e)
            } finally {
                loaderState.value = false
            }
        }
    }

    suspend fun execute() {
        try {
            paidSvc?.let { svcPort ->
                val fetched = withContext(Dispatchers.IO) {
                    svcPort.get(accountCode, period)
                }
                list.clear()
                if (fetched.isNotEmpty()) {
                    list.putAll(
                        fetched.sortedByDescending { dto -> dto.datePaid }
                            .groupBy { dto -> YearMonth.of(dto.datePaid.year, dto.datePaid.monthValue) }
                    )
                    allValues.value = fetched.sumOf { dto -> dto.itemValue }
                } else {
                    allValues.value = 0.0
                }
            }
        } catch (e: Exception) {
            Log.e(javaClass.name, "Error in execute: ${e.message}", e)
        } finally {
            loaderState.value = false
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
}
