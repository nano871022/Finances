package co.japl.android.myapplication.finanzas.view.setting

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import co.com.japl.finances.iports.inbounds.common.ILLMService
import co.com.japl.ui.Prefs
import co.com.japl.ui.components.*
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.com.japl.ui.theme.values.Dimensions
import co.japl.android.myapplication.R
import co.japl.android.myapplication.finanzas.controller.setting.LLMConnectionViewModel

@Composable
fun LLMConnectionForm(viewModel: LLMConnectionViewModel) {
    val configs = viewModel.configsList
    val showDialog by viewModel.showDialog
    val showDeleteDialog by viewModel.showDeleteDialog
    val configToDelete = viewModel.configToDelete.value

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.openAddDialog() }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.llm_setting_add_desc))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(Dimensions.PADDING_SHORT)
        ) {
            if (configs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.llm_setting_no_configs),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.PADDING_SHORT)
                ) {
                    items(configs, key = { it.id }) { config ->
                        LLMConfigCard(
                            config = config,
                            onEdit = { viewModel.openEditDialog(config) },
                            onToggleActive = { viewModel.toggleActive(config) },
                            onDelete = { viewModel.confirmDelete(config) }
                        )
                    }
                }
            }

            if (showDialog) {
                LLMConfigDialog(viewModel)
            }

            if (showDeleteDialog && configToDelete != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.deleteCancelled() },
                    title = { Text(stringResource(R.string.llm_setting_delete_title), color = MaterialTheme.colorScheme.onSurface) },
                    text = { Text(stringResource(R.string.llm_setting_delete_msg, configToDelete.name), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.deleteConfirmed() }) {
                            Text(stringResource(R.string.llm_setting_yes), color = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.deleteCancelled() }) {
                            Text(stringResource(R.string.llm_setting_no), color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LLMConfigCard(
    config: LLMConfigDTO,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val displayModel = getDisplayModelName(config.type, config.model)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimensions.PADDING_SHORT)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.name.ifEmpty { config.type.name },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.llm_setting_provider_fmt, config.type.name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.llm_setting_model_fmt, displayModel),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusText = if (config.isEnabled) stringResource(R.string.llm_setting_active) else stringResource(R.string.llm_setting_inactive)
                    val statusColor = if (config.isEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                    Text(
                        text = statusText,
                        color = statusColor,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.llm_setting_options), tint = MaterialTheme.colorScheme.onSurface)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.llm_setting_edit), color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (config.isEnabled) stringResource(R.string.llm_setting_deactivate) else stringResource(R.string.llm_setting_activate), color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    menuExpanded = false
                                    onToggleActive()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.llm_setting_delete), color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun getDisplayModelName(type: LLMType, model: String?): String {
    val defaultText = stringResource(R.string.llm_setting_default)
    if (model.isNullOrEmpty()) return defaultText
    if (type == LLMType.OPENROUTER && model.endsWith(":free")) {
        return model.replace(":free", " (Gratis)")
    }
    return model
}

@Composable
private fun LLMConfigDialog(viewModel: LLMConnectionViewModel) {
    val name by viewModel.dialogName
    val type by viewModel.dialogType
    val apiKey by viewModel.dialogApiKey
    val url by viewModel.dialogUrl
    val model by viewModel.dialogModel
    val isEnabled by viewModel.dialogIsEnabled
    val typeList = remember { viewModel.llmTypeList.toMutableStateList() }
    val modelsList = viewModel.dialogModelsList
    val isLoading by viewModel.isLoadingModels
    val isEditing = viewModel.editingConfig.value != null

    AlertDialog(
        onDismissRequest = { viewModel.showDialog.value = false },
        title = { Text(stringResource(if (isEditing) R.string.llm_setting_edit_title else R.string.llm_setting_new_title), color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f),
                verticalArrangement = Arrangement.spacedBy(Dimensions.PADDING_SHORT)
            ) {
                FieldText(
                    title = stringResource(R.string.llm_setting_name),
                    value = name,
                    callback = { viewModel.dialogName.value = it },
                    modifier = Modifier.fillMaxWidth()
                )

                FieldSelect(
                    title = stringResource(R.string.llm_setting_ai_provider),
                    value = type.name,
                    list = typeList,
                    modifier = Modifier.fillMaxWidth(),
                    callAble = {
                        it?.let { pair ->
                            val selectedType = LLMType.values().firstOrNull { t -> t.name == pair.second }
                            if (selectedType != null) {
                                viewModel.onProviderSelected(selectedType)
                            }
                        }
                    }
                )

                FieldText(
                    title = stringResource(R.string.llm_setting_api_key),
                    value = apiKey,
                    callback = {
                        viewModel.dialogApiKey.value = it
                        if (it.isNotEmpty()) {
                            viewModel.loadDialogModels()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                FieldText(
                    title = stringResource(R.string.llm_setting_server_url),
                    value = url,
                    callback = { viewModel.dialogUrl.value = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    FieldSelect(
                        title = "Modelo",
                        value = model,
                        list = modelsList,
                        modifier = Modifier.weight(1f),
                        callAble = {
                            it?.let { pair ->
                                val selectedName = pair.second
                                val rawId = if (type == LLMType.OPENROUTER && selectedName.endsWith(" (Gratis)")) {
                                    selectedName.replace(" (Gratis)", ":free")
                                } else {
                                    selectedName
                                }
                                viewModel.dialogModel.value = rawId
                            }
                        }
                    )

                    IconButton(onClick = { viewModel.loadDialogModels() }, enabled = !isLoading) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(Dimensions.ICON_SIZE_MEDIUM))
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.llm_setting_load_models), tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                CheckBoxField(
                    title = stringResource(R.string.llm_setting_active_label),
                    value = isEnabled,
                    callback = { viewModel.dialogIsEnabled.value = it }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { viewModel.saveDialogConfig() }) {
                Text(stringResource(R.string.save), color = MaterialTheme.colorScheme.onSurface)
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.showDialog.value = false }) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.onSurface)
            }
        }
    )

    if (isLoading) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(id = R.string.fetching_models), color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Dimensions.PADDING_SHORT),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            },
            confirmButton = {}
        )
    }
}
