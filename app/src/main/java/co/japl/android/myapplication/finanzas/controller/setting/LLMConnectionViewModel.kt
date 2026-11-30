package co.japl.android.myapplication.finanzas.controller.setting

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.ui.Prefs
import co.japl.android.myapplication.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LLMConnectionViewModel(
    private val prefs: Prefs,
    private val context: Context,
    private val llmService: ILLMService
) : ViewModel() {

    val configsList = mutableStateListOf<LLMConfigDTO>()
    val showDialog = mutableStateOf(false)
    val editingConfig = mutableStateOf<LLMConfigDTO?>(null)

    val showDeleteDialog = mutableStateOf(false)
    val configToDelete = mutableStateOf<LLMConfigDTO?>(null)

    val dialogName = mutableStateOf("")
    val dialogType = mutableStateOf(LLMType.GEMINI)
    val dialogApiKey = mutableStateOf("")
    val dialogUrl = mutableStateOf("")
    val dialogModel = mutableStateOf("")
    val dialogIsEnabled = mutableStateOf(false)

    val dialogModelsList = mutableStateListOf<Pair<Int, String>>()
    val isLoadingModels = mutableStateOf(false)

    val llmTypeList = LLMType.values().map { Pair(it.ordinal, it.name) }

    init {
        loadConfigs()
    }

    fun loadConfigs() {
        configsList.clear()
        configsList.addAll(prefs.getLLMConfigs())
    }

    fun openAddDialog() {
        editingConfig.value = null
        dialogName.value = context.getString(R.string.llm_setting_new_name)
        dialogType.value = LLMType.GEMINI
        dialogApiKey.value = ""
        dialogUrl.value = getDefaultUrl(LLMType.GEMINI)
        dialogModel.value = ""
        dialogIsEnabled.value = configsList.isEmpty()
        dialogModelsList.clear()
        showDialog.value = true
    }

    fun openEditDialog(config: LLMConfigDTO) {
        editingConfig.value = config
        dialogName.value = config.name
        dialogType.value = config.type
        dialogApiKey.value = config.apiKey
        dialogUrl.value = config.url?.ifEmpty { getDefaultUrl(config.type) } ?: getDefaultUrl(config.type)
        dialogModel.value = config.model?.let {
            if (config.type == LLMType.OPENROUTER && it.endsWith(":free")) {
                it.replace(":free", " (Gratis)")
            } else {
                it
            }
        } ?: ""
        dialogIsEnabled.value = config.isEnabled
        dialogModelsList.clear()
        showDialog.value = true
        if (config.apiKey.isNotEmpty()) {
            loadDialogModels()
        }
    }

    fun onProviderSelected(type: LLMType) {
        dialogType.value = type
        dialogUrl.value = getDefaultUrl(type)
        dialogModel.value = ""
        dialogModelsList.clear()
    }

    private fun getDefaultUrl(type: LLMType): String {
        return when (type) {
            LLMType.GEMINI -> "https://generativelanguage.googleapis.com/v1beta/models/"
            LLMType.DEEPSEEK -> "https://api.deepseek.com/v1/"
            LLMType.GROK -> "https://api.x.ai/v1/"
            LLMType.OPENROUTER -> "https://openrouter.ai/api/v1/"
            LLMType.MISTRAL -> "https://api.mistral.ai/v1/"
        }
    }

    fun loadDialogModels() {
        viewModelScope.launch {
            if (dialogApiKey.value.isNotEmpty()) {
                isLoadingModels.value = true
                val tempConfig = LLMConfigDTO(
                    type = dialogType.value,
                    apiKey = dialogApiKey.value,
                    url = dialogUrl.value
                )
                withContext(Dispatchers.IO) {
                    llmService.getModels(tempConfig)
                }.onSuccess { models ->
                    dialogModelsList.clear()
                    models.forEachIndexed { index, s ->
                        val displayName = if (dialogType.value == LLMType.OPENROUTER && s.endsWith(":free")) {
                            s.replace(":free", " (Gratis)")
                        } else {
                            s
                        }
                        dialogModelsList.add(Pair(index, displayName))
                    }
                }.onFailure {
                    Toast.makeText(
                        context,
                        context.getString(R.string.llm_setting_error_loading, it.message),
                        Toast.LENGTH_LONG
                    ).show()
                    Log.e(this.javaClass.name, "Error al cargar modelos: ${it.message}")
                }
                isLoadingModels.value = false
            }
        }
    }

    fun saveDialogConfig() {
        if (dialogName.value.isBlank()) {
            Toast.makeText(context, context.getString(R.string.llm_setting_error_name_empty), Toast.LENGTH_SHORT).show()
            return
        }
        if (dialogApiKey.value.isBlank()) {
            Toast.makeText(context, context.getString(R.string.llm_setting_error_key_empty), Toast.LENGTH_SHORT).show()
            return
        }

        val currentEditing = editingConfig.value
        val newId = currentEditing?.id ?: ((configsList.maxOfOrNull { it.id } ?: 0) + 1)
        val shouldBeActive = dialogIsEnabled.value

        val rawModel = dialogModel.value.let {
            if (dialogType.value == LLMType.OPENROUTER && it.endsWith(" (Gratis)")) {
                it.replace(" (Gratis)", ":free")
            } else {
                it
            }
        }

        val updatedConfig = LLMConfigDTO(
            id = newId,
            name = dialogName.value,
            type = dialogType.value,
            apiKey = dialogApiKey.value,
            isEnabled = shouldBeActive,
            model = rawModel.ifEmpty { null },
            url = dialogUrl.value.ifEmpty { null }
        )

        val newConfigs = mutableListOf<LLMConfigDTO>()
        if (shouldBeActive) {
            configsList.forEach {
                if (it.id != newId) {
                    newConfigs.add(it.copy(isEnabled = false))
                }
            }
        } else {
            configsList.forEach {
                if (it.id != newId) {
                    newConfigs.add(it)
                }
            }
        }

        if (currentEditing == null) {
            newConfigs.add(updatedConfig)
        } else {
            newConfigs.removeAll { it.id == newId }
            newConfigs.add(updatedConfig)
        }

        newConfigs.sortBy { it.id }

        prefs.saveLLMConfigs(newConfigs)
        configsList.clear()
        configsList.addAll(newConfigs)
        showDialog.value = false
        Toast.makeText(context, R.string.toast_save_successful, Toast.LENGTH_SHORT).show()
    }

    fun toggleActive(config: LLMConfigDTO) {
        val newConfigs = configsList.map { item ->
            if (item.id == config.id) {
                item.copy(isEnabled = !item.isEnabled)
            } else {
                if (!config.isEnabled) {
                    item.copy(isEnabled = false)
                } else {
                    item
                }
            }
        }
        prefs.saveLLMConfigs(newConfigs)
        configsList.clear()
        configsList.addAll(newConfigs)
        val stateMsg = if (!config.isEnabled) context.getString(R.string.llm_setting_activated) else context.getString(R.string.llm_setting_deactivated)
        Toast.makeText(context, context.getString(R.string.llm_setting_model_status, config.name, stateMsg), Toast.LENGTH_SHORT).show()
    }

    fun confirmDelete(config: LLMConfigDTO) {
        configToDelete.value = config
        showDeleteDialog.value = true
    }

    fun deleteConfirmed() {
        configToDelete.value?.let { deleteConfig(it) }
        showDeleteDialog.value = false
        configToDelete.value = null
    }

    fun deleteCancelled() {
        showDeleteDialog.value = false
        configToDelete.value = null
    }

    fun deleteConfig(config: LLMConfigDTO) {
        val newConfigs = configsList.filter { it.id != config.id }
        prefs.saveLLMConfigs(newConfigs)
        configsList.clear()
        configsList.addAll(newConfigs)
        Toast.makeText(context, context.getString(R.string.llm_setting_deleted), Toast.LENGTH_SHORT).show()
    }
}
