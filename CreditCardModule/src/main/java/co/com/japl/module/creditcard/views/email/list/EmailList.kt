package co.com.japl.module.creditcard.views.email.list

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.module.creditcard.R
import co.com.japl.module.creditcard.controllers.emailcreditcard.list.EmailListCreditCardViewModel
import co.com.japl.module.creditcard.enums.MoreOptionsItemEmailListCC
import co.com.japl.ui.components.AlertDialogOkCancel
import co.com.japl.ui.components.Carousel
import co.com.japl.ui.components.FieldView
import co.com.japl.ui.components.FieldViewCards
import co.com.japl.ui.components.IconButton
import co.com.japl.ui.components.LoadingProgress
import co.com.japl.ui.components.MoreOptionsDialog
import co.com.japl.ui.components.OnResumeEffect
import co.com.japl.ui.components.EmailConsentDialog
import co.com.japl.ui.enums.IMoreOptions
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.com.japl.ui.theme.values.Dimensions
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmailList(viewModel: EmailListCreditCardViewModel){
    val load = remember { viewModel.load}
    val context = LocalContext.current
    val hasGmailPermission = viewModel.hasGmailPermission

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.onConsentResult(result.resultCode)?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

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
            showProgress = load,
            validateData = { true },
            messageNoData = R.string.no_data
        ) {
            BodyMain(viewModel)
        }
    }

    LaunchedEffect(Unit) { viewModel.validateAccess() }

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
private fun BodyMain(viewModel: EmailListCreditCardViewModel){
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.create() }){
                Icon(imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.create))
            }
        }
    ) { Banks(viewModel,Modifier.padding(it)) }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Banks(viewModel: EmailListCreditCardViewModel,modifier:Modifier){
    val deleteAlert = remember { mutableStateOf<Boolean>(false) }
    val idRecord = remember { mutableStateOf<Int>(0) }
    val list = viewModel.list.groupBy { it.nameCreditCard }

    Carousel(
        size=list.size
    ){ val list2 = list.entries.elementAt(it)

        Column (modifier=Modifier.fillMaxWidth().padding(Dimensions.PADDING_TOP)) {
            FieldView(
                title=stringResource(R.string.credit_card),
                value=list2.key,
                modifier=Modifier.fillMaxWidth().padding(Dimensions.PADDING_SHORT))
            for(item in list2.value) {
                EmailItem(item){opt,id->
                    when(opt){
                        MoreOptionsItemEmailListCC.EDIT -> viewModel.edit(id)
                        MoreOptionsItemEmailListCC.DISABLED -> viewModel.activate(id,false)
                        MoreOptionsItemEmailListCC.ENABLED -> viewModel.activate(id,true)
                        MoreOptionsItemEmailListCC.DELETE -> {
                            idRecord.value = id
                            deleteAlert.value = true
                        }
                        MoreOptionsItemEmailListCC.CLONE -> viewModel.clone(id)
                    }
                }
            }
        }
    }

    if(deleteAlert.value){
        AlertDelete(onClick = { viewModel.delete(idRecord.value) }, onDismiss = { deleteAlert.value = false })
    }
}

@Composable
private fun EmailItem(dto: EmailCreditCardDTO,onClick:(IMoreOptions,Int)->Unit){
    val moreOptions = remember { mutableStateOf<Boolean>(false) }
    val id = dto.id
    val color = if(dto.active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface
    Card ( border=BorderStroke(1.dp,color), modifier = Modifier.fillMaxWidth().padding(Dimensions.PADDING_SHORT)){
        Column(modifier=Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(Dimensions.PADDING_SHORT)) {

                Text(
                    text = stringResource(dto.kindInterestRateEnum.getName()),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f).padding(Dimensions.PADDING_SHORT).align(alignment = Alignment.CenterVertically)
                )

                IconButton(
                    imageVector = Icons.Rounded.MoreVert,
                    descriptionContent = R.string.more_options,
                    onClick = { moreOptions.value = true },
                    modifier = Modifier.weight(1f)
                )
            }

            FieldViewCards(
                name=R.string.sender,
                value=dto.sender,
                modifier=Modifier.fillMaxWidth().padding(start=Dimensions.PADDING_SHORT)
            )
        }
    }
    if(moreOptions.value){
        MoreOptions(enable=dto.active,
            onClick = { onClick(it,id) ; moreOptions.value = false },
            onDismiss = { moreOptions.value = false }
        )
    }
}

@Composable
private fun MoreOptions(enable:Boolean,onClick: (IMoreOptions)->Unit, onDismiss: ()->Unit){
    MoreOptionsDialog(
        listOptions = MoreOptionsItemEmailListCC.entries.filter{
            (enable && it == MoreOptionsItemEmailListCC.DISABLED) ||
            (!enable && it == MoreOptionsItemEmailListCC.ENABLED) ||
            (it != MoreOptionsItemEmailListCC.DISABLED && it != MoreOptionsItemEmailListCC.ENABLED)
        }, onClick = { onClick(it) }, onDismiss = onDismiss)
}

@Composable
private fun AlertDelete(onClick: () -> Unit, onDismiss: () -> Unit){
    AlertDialogOkCancel(
      title = R.string.delete_email_record,
        confirmNameButton = R.string.delete,
        onDismiss = onDismiss,
        onClick = onClick
    )
}

@Suppress("ViewModelConstructorInComposable")
@Composable
@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
private fun EmailListPreview(){
    val vm = getViewModel()
    MaterialThemeComposeUI {
        EmailList(vm)
    }
}

@Suppress("ViewModelConstructorInComposable")
@Composable
@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, showSystemUi = true)
private fun getViewModel(): EmailListCreditCardViewModel {
   val vm =  EmailListCreditCardViewModel(svc = null, navController = null)
    vm.load.value = false
    vm.list.add(EmailCreditCardDTO(
        id = 1,
        sender = "sender@email.com",
        subjectPattern = "Bought .+",
        bodyPattern = "Bought .+ value .+ in .+",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        codeCreditCard = 10,
        nameCreditCard = "Bank 1",
        active = true

    ))
    vm.list.add(EmailCreditCardDTO(
        id = 1,
        sender = "sender@email.com",
        subjectPattern = "Bought .+",
        bodyPattern = "Bought .+ value .+ in .+",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        codeCreditCard = 10,
        nameCreditCard = "Bank 1",
        active = false

    ))
    vm.list.add(EmailCreditCardDTO(
        id = 2,
        sender = "sender@email.com",
        subjectPattern = "Bought .+",
        bodyPattern = "Bought .+ value .+ in .+",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        codeCreditCard = 11,
        nameCreditCard = "Bank 2",
        active = true

    ))
    return vm
}