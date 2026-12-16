package co.com.japl.module.paid.views.email.list

import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.com.japl.finances.iports.dtos.EmailPaidDTO
import co.com.japl.module.paid.R
import co.com.japl.module.paid.controllers.emailpaid.list.EmailListPaidViewModel
import co.com.japl.module.paid.enums.MoreOptionsItemsEmail
import co.com.japl.ui.components.AlertDialogOkCancel
import co.com.japl.ui.components.Carousel
import co.com.japl.ui.components.EmailConsentDialog
import co.com.japl.ui.components.FieldView
import co.com.japl.ui.components.FieldViewCards
import co.com.japl.ui.components.FloatButton
import co.com.japl.ui.components.LoadingProgress
import co.com.japl.ui.components.MoreOptionsDialog
import co.com.japl.ui.components.OnResumeEffect
import co.com.japl.ui.enums.IMoreOptions
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.com.japl.ui.theme.values.Dimensions

@Composable
fun EmailListPaid(viewModel: EmailListPaidViewModel) {
    val context = LocalContext.current
    val hasGmailPermission = viewModel.hasGmailPermission

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onConsentResult(result.resultCode)?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) { viewModel.validateAccess() }

    if (!hasGmailPermission.value) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.no_gmail_permission_error),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(onClick = { viewModel.navigateToLogin() }) {
                Text(text = stringResource(id = R.string.go_to_login_button))
            }
        }
    } else {
        OnResumeEffect {
            viewModel.reload()
        }
        LoadingProgress(
            message = R.string.loading_data,
            showProgress = viewModel.load
        ) {
            Body(viewModel)
        }
    }

    EmailConsentDialog(
        visible = viewModel.consentRequired.value,
        title = stringResource(R.string.email_consent_title),
        message = stringResource(R.string.email_consent_message),
        confirmText = stringResource(R.string.email_consent_confirm),
        dismissText = stringResource(R.string.email_consent_dismiss),
        onConfirm = {
            val intent = viewModel.consentIntent.value
            if (intent == null) {
                Toast.makeText(context, R.string.email_consent_unavailable, Toast.LENGTH_LONG).show()
                viewModel.dismissConsent()
            } else {
                consentLauncher.launch(intent)
            }
        },
        onDismiss = { viewModel.dismissConsent() }
    )
}

@Composable
fun Body(viewModel: EmailListPaidViewModel) {
    val list = viewModel.list.groupBy { it.nameAccount }
    Scaffold(
        floatingActionButton = {
            FloatButton(
                imageVector = Icons.Rounded.Add,
                descriptionIcon = R.string.go_to_add
            ) { viewModel.add() }
        }
    ) { paddingValues ->
        Carousel(
            size = list.size,
            modifier = Modifier.padding(paddingValues)
        ) { index ->
            val items = list.entries.elementAt(index)
            Column(modifier = Modifier.fillMaxWidth().padding(Dimensions.PADDING_SHORT)) {
                FieldView(
                    title = stringResource(R.string.account),
                    value = items.key,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn {
                    items(items.value) { item ->
                        EmailItem(
                            item,
                            edit = { viewModel.edit(it) },
                            clone = { viewModel.clone(it) },
                            delete = { viewModel.delete(it) },
                            activate = { id, active -> viewModel.activate(id, active) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }
        }
    }
}

@Composable
fun EmailItem(
    item: EmailPaidDTO,
    edit: (Int) -> Unit,
    clone: (Int) -> Unit,
    delete: (Int) -> Unit,
    activate: (Int, Boolean) -> Unit
) {
    var moreOptions by remember { mutableStateOf(false) }
    var showPopup by remember { mutableStateOf(false) }
    val color = if (item.active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface

    Card(
        border = BorderStroke(1.dp, color),
        modifier = Modifier.fillMaxWidth().padding(Dimensions.PADDING_SHORT)
    ) {
        Column(modifier = Modifier.padding(Dimensions.PADDING_SHORT)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FieldViewCards(
                    name = R.string.sender,
                    value = item.sender,
                    modifier = Modifier.weight(1f).align(alignment = Alignment.CenterVertically)
                )
                IconButton(onClick = { moreOptions = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(co.com.japl.ui.R.string.see_more)
                    )
                }
            }
            FieldViewCards(
                name = R.string.subject_email,
                value = item.subjectPattern,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    if (moreOptions) {
        MoreOptions(
            item.active,
            onClick = { opt ->
                when (opt) {
                    MoreOptionsItemsEmail.EDIT -> edit(item.id)
                    MoreOptionsItemsEmail.CLONE -> {
                        moreOptions = false
                        clone(item.id)
                    }
                    MoreOptionsItemsEmail.DISABLED -> {
                        moreOptions = false
                        activate(item.id, false)
                    }
                    MoreOptionsItemsEmail.ENABLED -> {
                        moreOptions = false
                        activate(item.id, true)
                    }
                    MoreOptionsItemsEmail.DELETE -> {
                        moreOptions = false
                        showPopup = true
                    }
                }
            },
            onDismiss = { moreOptions = false }
        )
    }
    if (showPopup) {
        ConfirmDeletePopup(
            onClick = {
                delete(item.id)
                showPopup = false
            },
            onDismiss = {
                showPopup = false
            }
        )
    }
}

@Composable
fun ConfirmDeletePopup(onClick: () -> Unit, onDismiss: () -> Unit) {
    AlertDialogOkCancel(
        title = R.string.do_you_wnat_to_delete_email_record,
        confirmNameButton = R.string.delete,
        onDismiss = onDismiss,
        onClick = onClick
    )
}

@Composable
fun MoreOptions(enable: Boolean, onClick: (IMoreOptions) -> Unit, onDismiss: () -> Unit) {
    MoreOptionsDialog(
        listOptions = MoreOptionsItemsEmail.entries.filter {
            (enable && it == MoreOptionsItemsEmail.DISABLED) ||
                    (enable.not() && it == MoreOptionsItemsEmail.ENABLED) ||
                    (it != MoreOptionsItemsEmail.DISABLED && it != MoreOptionsItemsEmail.ENABLED)
        },
        onClick = { onClick(it) },
        onDismiss = onDismiss
    )
}

@Composable
@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
private fun EmailListPaidPreview() {
    val vm = getViewModel()
    MaterialThemeComposeUI {
        EmailListPaid(vm)
    }
}

@Suppress("ViewModelConstructorInComposable")
@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun getViewModel(): EmailListPaidViewModel {
    val vm = EmailListPaidViewModel(svc = null, navController = null)
    vm.load.value = false
    vm.validateAccess()
    vm.list.add(
        EmailPaidDTO(
            id = 0,
            sender = "@asd.com",
            subjectPattern = "Notificaciones",
            bodyPattern = ".+",
            codeAccount = 0,
            nameAccount = "Account",
            active = false
        )
    )
    vm.load.value = false
    return vm
}
