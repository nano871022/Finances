package co.com.japl.module.creditcard.controllers.emailcreditcard.form

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import co.com.japl.module.creditcard.R
import co.com.japl.ui.Prefs
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = EmailCreditCardViewModel.Factory::class)
class EmailCreditCardViewModel @AssistedInject constructor(
    @Assisted private val codeEmailCC: Int?,
    private val svc: IEmailCreditCardPort?,
    private val creditCardSvc: ICreditCardPort?,
    @Assisted private val navController: NavController?,
    private val llmService: ILLMService? = null,
    private val prefs: Prefs? = null,
    @Assisted private val context: Context? = null
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(codeEmailCC: Int?, navController: NavController?, context: Context?): EmailCreditCardViewModel
    }

    val load = mutableStateOf(true)
    val progress = mutableFloatStateOf(0.0f)

    private var creditCardLists = mutableListOf<CreditCardDTO>()
    private var emailCreditCard: EmailCreditCardDTO? = null

    val creditCardList = mutableStateListOf<Pair<Int, String>>()
    val kindInterestRateList = mutableStateListOf<Pair<Int, String>>()

    var creditCard = mutableStateOf<Pair<Int, String>?>(null)
    val errorCreditCard = mutableStateOf(false)
    val kindInterestRate = mutableStateOf<Pair<Int, String>?>(null)
    val errorKindInterestRate = mutableStateOf(false)
    val sender = mutableStateOf("")
    val errorSender = mutableStateOf(false)
    val subjectPattern = mutableStateOf("")
    val errorSubjectPattern = mutableStateOf(false)
    val bodyPattern = mutableStateOf("")
    val errorBodyPattern = mutableStateOf(false)
    val validationResult = mutableStateOf("")
    val showPopup = mutableStateOf(false)
    val validating = mutableStateOf(false)
    val validationResults = mutableStateListOf<EmailValidationDTO>()
    val numDaysRead = mutableStateOf("30")
    val errorNumDaysRead = mutableStateOf(false)
    val showDaysField = mutableStateOf(false)

    val aiFailed = mutableStateOf(false)
    val aiProcessing = mutableStateOf(false)
    val emailSamples = mutableStateListOf<Pair<String, Boolean>>()
    val showEmailDialog = mutableStateOf(false)
    val llmModels = mutableStateListOf<Pair<Int, String>>()
    val selectedLLMModel = mutableStateOf<Pair<Int, String>?>(null)

    val consentRequired = mutableStateOf(false)
    val consentIntent = mutableStateOf<Intent?>(null)
    private var pendingAction: (() -> Unit)? = null

    fun loadEmailSamples() {
        if (sender.value.isNotEmpty()) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        svc?.getEmailList(sender.value, subjectPattern.value, numDaysRead.value.toIntOrNull() ?: 30)
                    }?.let { list ->
                        emailSamples.clear()
                        list.map { Pair(it, false) }.forEach(emailSamples::add)
                        showEmailDialog.value = true
                    }
                } catch (e: EmailConsentRequiredException) {
                    pendingAction = { loadEmailSamples() }
                    consentIntent.value = e.consentIntent
                    consentRequired.value = true
                    showEmailDialog.value = false
                } catch (e: Exception) {
                    Log.e("EmailCCViewModel", "Error cargando correos: ${e.message}", e)
                    showEmailDialog.value = false
                    context?.let { Toast.makeText(it, R.string.email_samples_process_error, Toast.LENGTH_LONG).show() }
                }
            }
        }
    }

    fun generateRegexWithAI() {
        val selectedEmails = emailSamples.filter { it.second }.map { it.first }
        if (selectedEmails.isNotEmpty()) {
            viewModelScope.launch {
                aiProcessing.value = true
                progress.floatValue = 0.1f
                val prompt = context?.getString(R.string.promt_email_expreg, selectedEmails.joinToString("\n")) ?: ""
                progress.floatValue = 0.3f
                val service = llmService
                if (service != null) {
                    withContext(Dispatchers.IO) {
                        service.getAiResponse(prompt, selectedLLMModel.value?.second)
                    }.onSuccess { response ->
                        progress.floatValue = 0.6f
                        val lines = response.trim().lines()
                        lines.forEach { line ->
                            if (line.startsWith("SUBJECT:", ignoreCase = true)) {
                                subjectPattern.value = line.substringAfter("SUBJECT:").trim()
                            } else if (line.startsWith("BODY:", ignoreCase = true)) {
                                bodyPattern.value = line.substringAfter("BODY:").trim().removeSurrounding("`").removePrefix("regex").trim()
                            }
                        }
                        if (lines.size == 1 && !response.contains("SUBJECT:", ignoreCase = true)) {
                            bodyPattern.value = response.trim().removeSurrounding("`").removePrefix("regex").trim()
                        }
                        progress.floatValue = 1.0f
                        aiProcessing.value = false
                        showEmailDialog.value = false
                        context?.let { Toast.makeText(it, R.string.ai_response, Toast.LENGTH_SHORT).show() }
                    }.onFailure {
                        Log.e("EmailCCViewModel", "Error: ${it.message}")
                        aiFailed.value = true
                        aiProcessing.value = false
                        showEmailDialog.value = false
                        progress.floatValue = 1.0f
                    }
                } else {
                    aiFailed.value = true
                    aiProcessing.value = false
                    showEmailDialog.value = false
                }
            }
        }
    }

    fun isAIValid(): Boolean {
        return prefs?.llmEnabled ?: false
    }

    fun save() {
        validate()
        emailCreditCard?.let { dto -> if (!errorKindInterestRate.value && !errorSender.value && !errorSubjectPattern.value && !errorBodyPattern.value && !errorCreditCard.value) {
            viewModelScope.launch {
                if (dto.id == 0) {
                    val id = withContext(Dispatchers.IO) { svc?.create(dto) ?: 0 }
                    if (id > 0) {
                        emailCreditCard = dto.copy(id = id)
                        context?.let { Toast.makeText(it, R.string.toast_successful_insert, Toast.LENGTH_SHORT).show() }
                        navController?.popBackStack()
                    } else {
                        context?.let { Toast.makeText(it, R.string.toast_unsuccessful_insert, Toast.LENGTH_SHORT).show() }
                    }
                } else {
                    val result = withContext(Dispatchers.IO) { svc?.update(dto) ?: false }
                    if (result) {
                        context?.let { Toast.makeText(it, R.string.toast_successful_update, Toast.LENGTH_SHORT).show() }
                        navController?.popBackStack()
                    } else {
                        context?.let { Toast.makeText(it, R.string.toast_dont_successful_update, Toast.LENGTH_SHORT).show() }
                    }
                }
            }
        }
        }
    }

    fun clean() {
        kindInterestRate.value = null
        sender.value = ""
        subjectPattern.value = ""
        bodyPattern.value = ""
        creditCard.value = null
        emailCreditCard = null
        progress.floatValue = 0.0f
        load.value = true
        errorKindInterestRate.value = false
        errorSender.value = false
        errorSubjectPattern.value = false
        errorBodyPattern.value = false
        errorCreditCard.value = false
        validationResult.value = ""
        showPopup.value = false
        validating.value = false
        validationResults.clear()
        numDaysRead.value = "30"
        errorNumDaysRead.value = false
        showDaysField.value = false
        consentRequired.value = false
        consentIntent.value = null
        pendingAction = null
    }

    fun validatePatternWithMessages() {
        errorNumDaysRead.value = numDaysRead.value.toIntOrNull() == null
        if (errorNumDaysRead.value) return

        validate()
        emailCreditCard?.let { dto ->
            viewModelScope.launch {
                validating.value = true
                showPopup.value = true
                validationResults.clear()
                try {
                    val list = withContext(Dispatchers.IO) {
                        svc?.validateMessagePattern(dto, numDaysRead.value.toIntOrNull() ?: 30) ?: emptyList()
                    }
                    validating.value = false
                    validationResults.addAll(list)
                    validationResult.value = if (list.isNotEmpty()) "Success" else "Not found messages"
                } catch (e: EmailConsentRequiredException) {
                    validating.value = false
                    showPopup.value = false
                    validationResult.value = ""
                    pendingAction = { validatePatternWithMessages() }
                    consentIntent.value = e.consentIntent
                    consentRequired.value = true
                }
                catch (e: Exception) {
                    validating.value = false
                    validationResult.value = "Error: ${e.message}"
                }
            }
        }
    }

    fun validate() {
        errorKindInterestRate.value = kindInterestRate.value == null
        errorSender.value = sender.value.isEmpty()
        errorSubjectPattern.value = subjectPattern.value.isEmpty()
        errorBodyPattern.value = bodyPattern.value.isEmpty()
        errorCreditCard.value = creditCard.value == null

        if (!errorKindInterestRate.value && !errorSender.value && !errorSubjectPattern.value && !errorBodyPattern.value && !errorCreditCard.value) {
            emailCreditCard = EmailCreditCardDTO(
                id = emailCreditCard?.id ?: 0,
                sender = sender.value,
                subjectPattern = subjectPattern.value,
                bodyPattern = bodyPattern.value,
                kindInterestRateEnum = KindInterestRateEnum.entries.firstOrNull { it.name == kindInterestRate.value?.second } ?: KindInterestRateEnum.CREDIT_CARD,
                codeCreditCard = creditCard.value?.first ?: 0,
                nameCreditCard = creditCard.value?.second ?: "",
                active = true
            )
        }
    }

    fun reload() {
        viewModelScope.launch {
            progress.floatValue = 0.1f
            execute()
            progress.floatValue = 1.0f
            load.value = false
        }
    }

    private suspend fun execute() {
        svc?.let { port ->
            codeEmailCC?.takeIf { it > 0 }?.let { id ->
                withContext(Dispatchers.IO) {
                    port.getById(id)
                }?.let { dto ->
                    emailCreditCard = dto
                    kindInterestRate.value = dto.kindInterestRateEnum.let { kind ->
                        Pair(kind.getCode().toInt(), kind.name)
                    }
                    sender.value = dto.sender
                    subjectPattern.value = dto.subjectPattern
                    bodyPattern.value = dto.bodyPattern
                    progress.floatValue = 0.3f
                }
            }
        }
        creditCardSvc?.let { port ->
            val list = withContext(Dispatchers.IO) {
                port.getAll()
            }
            creditCardList.clear()
            creditCardLists.clear()
            list.forEach { cc ->
                creditCardLists.add(cc)
                creditCardList.add(Pair(cc.id, cc.name))
            }
            emailCreditCard?.let { email ->
                creditCardLists.firstOrNull { it.id == email.codeCreditCard }?.let { cc ->
                    creditCard.value = Pair(cc.id, cc.name)
                }
            }
            progress.floatValue = 0.6f
        }

        kindInterestRateList.clear()
        KindInterestRateEnum.entries.map { Pair(it.getCode().toInt(), it.name) }.forEach { kindInterestRateList.add(it) }

        withContext(Dispatchers.IO) {
            llmService?.getModels()
        }?.onSuccess { models ->
            llmModels.clear()
            models.forEachIndexed { index, name ->
                llmModels.add(Pair(index, name))
            }
            val model = prefs?.llmModel ?: ""
            selectedLLMModel.value = llmModels.firstOrNull { it.second == model } ?: llmModels.firstOrNull()
        }
        progress.floatValue = 0.8f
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