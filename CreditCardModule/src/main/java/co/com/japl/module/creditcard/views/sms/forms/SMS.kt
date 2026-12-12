package co.com.japl.module.creditcard.views.sms.forms

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.com.japl.module.creditcard.R
import co.com.japl.module.creditcard.controllers.smscreditcard.form.SmsCreditCardViewModel
import co.com.japl.ui.components.AlertDialogOkCancel
import co.com.japl.ui.components.Carousel
import co.com.japl.ui.components.CheckBoxField
import co.com.japl.ui.components.FieldSelect
import co.com.japl.ui.components.FieldText
import co.com.japl.ui.components.FloatButton
import co.com.japl.ui.components.LoadingProgress
import co.com.japl.ui.components.LlmProcessingDialog
import co.com.japl.ui.components.OnResumeEffect
import co.com.japl.ui.components.Popup
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.com.japl.ui.theme.values.Dimensions
import co.com.japl.ui.theme.values.ModifiersCustom.Weight1f

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Sms(viewModel:SmsCreditCardViewModel){
    val load = remember {viewModel.load}

    OnResumeEffect {
        viewModel.execute()
    }

    LoadingProgress(
        message = R.string.loading_data,
        showProgress = load,
        validateData = { true },
        messageNoData = R.string.no_data
    ) {
        Form(viewModel = viewModel)
    }

    LlmProcessingDialog(visible = viewModel.aiProcessing.value)
}

@Composable
private fun Form(viewModel: SmsCreditCardViewModel){
    Scaffold (
        floatingActionButton = {
            Buttons({viewModel.clean()}, {viewModel.save()})
        }
    ) {
        Body(viewModel = viewModel, modifier = Modifier
            .padding(it)
            .fillMaxWidth()
            .padding(bottom = Dimensions.PADDING_SHORT))
    }
}

@Composable
private fun Body(viewModel: SmsCreditCardViewModel,modifier:Modifier){
    val listCreditCard = remember {viewModel.creditCardList}
    val creditCard = remember { viewModel.creditCard }
    val errorCreditCard =remember {viewModel.errorCreditCard}
    val kindInterest = remember { viewModel.kindInterestRate}
    val kinInterestList = remember{viewModel.kindInterestRateList}
    val errorKindInterest = remember{viewModel.errorKindInterestRate}
    val phoneNumber =remember{viewModel.phoneNumber}
    val errorPhoneNumber = remember{viewModel.errorPhoneNumber}
    val pattern = remember{viewModel.pattern}
    val errorPattern = remember{viewModel.errorPattern}
    remember{viewModel.validationResult}
    val stateScroll = rememberScrollState(0)
    val aiEnabled = remember{viewModel.isAIValid()}


  Column(modifier=modifier.padding(Dimensions.PADDING_SHORT).verticalScroll(stateScroll)){
      FieldSelect(title = stringResource(id = R.string.credit_card),
          value = creditCard.value?.second?:"",
          list = listCreditCard,
          isError = errorCreditCard,
          modifier = Modifier.fillMaxWidth(),
          callAble = {
              it?.let{
                  creditCard.value = it
                  viewModel.validate()
              }

          })

      FieldSelect(title = stringResource(id = R.string.kind_rate),
          value = kindInterest.value?.second?:"",
          list = kinInterestList,
          isError = errorKindInterest,
          modifier = Modifier.fillMaxWidth(),
          callAble = {
              it?.let{
                  kindInterest.value = it
                  viewModel.validate()
              }
          })

      FieldText(title = stringResource(id = R.string.phone_number)
      , value = phoneNumber.value
              , hasErrorState = errorPhoneNumber,
          validation = {viewModel.validate()},
          icon=Icons.Rounded.Cancel,
          callback = {
              phoneNumber.value = it
                     },
          modifier = Modifier.fillMaxWidth())

      FieldText(title = stringResource(id = R.string.pattern)
          , value = pattern.value
          , hasErrorState = errorPattern,
          validation = {viewModel.validate()},
          icon = Icons.Rounded.Cancel,
          lines = 3,
          callback = {
              pattern.value = it
          },
          modifier = Modifier.fillMaxWidth())

      if(aiEnabled) {
          Button(
              onClick = { viewModel.loadSmsSamples() },
              modifier = Modifier.align(Alignment.End)
          ) {
              Text(
                  text = stringResource(R.string.generate_by_ai),
                  color = MaterialTheme.colorScheme.onPrimary
              )
          }
      }


      OutlinedButton(onClick = { viewModel.validatePatternWithMessages() },
          modifier = modifier.align(alignment = Alignment.End)) {

          Icon(imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
              contentDescription = stringResource(id = R.string.validate)
              , tint = MaterialTheme.colorScheme.onPrimary
          )

          Text(text = stringResource(id = R.string.validate)
          ,color = MaterialTheme.colorScheme.onPrimary
              , textAlign = TextAlign.Center
              ,modifier=Weight1f())
      }
  }
    ValidationPopup(viewModel)
    DialogAIExpReg(viewModel)

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ValidationPopup(viewModel: SmsCreditCardViewModel) {
    val showPopup = remember { viewModel.showPopup }
    val validating = remember { viewModel.validating }
    val validationResults = remember { viewModel.validationResults }
    val numDaysRead = viewModel.numDaysRead
    val errorNumDaysRead = viewModel.errorNumDaysRead
    val showDaysField = viewModel.showDaysField
    val filterMatched = remember { mutableStateOf(false) }
    val displayedResults = if (filterMatched.value) {
        validationResults.filter { it.matched }
    } else {
        validationResults
    }

    Popup(title = R.string.validation_results_title, state = showPopup) {
        Column(
            modifier = Modifier
                .padding(Dimensions.PADDING_SHORT)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            if (validating.value) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(50.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showDaysField.value = !showDaysField.value }) {
                    Text(text=viewModel.pattern.value,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        modifier = Modifier.weight(1f))

                    Box(modifier = Modifier
                        .padding(horizontal = Dimensions.PADDING_SHORT)
                        .width(Dimensions.DIVIDER_THICKNESS)
                        .height(Dimensions.ICON_SIZE_MEDIUM)
                        .background(MaterialTheme.colorScheme.onPrimary)
                    )

                    Icon(imageVector = Icons.Rounded.ArrowDownward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }

                if (showDaysField.value) {
                    FieldText(
                        title = stringResource(R.string.days_sms_read),
                        value = numDaysRead.value,
                        hasErrorState = errorNumDaysRead,
                        keyboardType = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(top = Dimensions.PADDING_SHORT)
                    ) {
                        numDaysRead.value = it
                    }

                    OutlinedButton(
                        onClick = { viewModel.validatePatternWithMessages() },
                        modifier = Modifier
                            .align(alignment = Alignment.End)
                            .padding(top = Dimensions.PADDING_TOP)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                            contentDescription = stringResource(id = R.string.validate),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )

                        Text(
                            text = stringResource(id = R.string.validate),
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = Dimensions.PADDING_SHORT),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { filterMatched.value = false },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (!filterMatched.value) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                    ) {
                        Text(text = stringResource(id = R.string.filter_all), color = MaterialTheme.colorScheme.onPrimary)
                    }
                    OutlinedButton(
                        onClick = { filterMatched.value = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (filterMatched.value) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                    ) {
                        Text(text = stringResource(id = R.string.sms_matched).substringBefore(":"), color = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                if (validationResults.isEmpty() && viewModel.validationResult.value.isNotEmpty()) {
                    Text(
                        text = viewModel.validationResult.value,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(Dimensions.PADDING_SHORT)
                    )
                } else {
                    Carousel(
                        size = displayedResults.size,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    ) { index ->
                        val result = displayedResults[index]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimensions.PADDING_SHORT)
                        ) {
                            if (result.matched) {
                                Text(
                                    text = stringResource(
                                        id = R.string.extracted_name,
                                        result.name ?: ""
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(
                                        id = R.string.extracted_value,
                                        result.value ?: ""
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(
                                        id = R.string.extracted_date,
                                        result.date ?: ""
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = result.bodySnippet,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            } else {
                                Text(
                                    text = stringResource(id = R.string.not_extracted),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(Dimensions.PADDING_SHORT))
                                Text(
                                    text = result.bodySnippet,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = Dimensions.PADDING_SHORT))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.sms_found, validationResults.size),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(
                                id = R.string.sms_matched,
                                validationResults.count { it.matched }),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Dimensions.PADDING_SHORT))

                OutlinedButton(onClick = { showPopup.value = false }, modifier = Modifier.align(Alignment.End)) {
                    Text(text = stringResource(id = R.string.validation_close), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun DialogAIExpReg( viewModel: SmsCreditCardViewModel){
    val showDialog = remember {viewModel.showSmsDialog}
    val examples = remember {viewModel.smsSamples}
    val aiFaile = remember {  viewModel.aiFaile }
    val showModelSelection = remember { mutableStateOf(false) }

    if (showDialog.value && examples.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { viewModel.showSmsDialog.value = false },
            title = { Text(text = stringResource(R.string.select_exaple_sms), color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {


                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showModelSelection.value = !showModelSelection.value }) {
                        Text(text = stringResource(R.string.ai_model), modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                        androidx.compose.material3.Icon(imageVector = Icons.Rounded.ArrowDownward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                    }

                    if (showModelSelection.value) {
                        FieldSelect(
                            title = stringResource(R.string.select_ai_model),
                            value = viewModel.selectedLLMModel.value?.second ?: "",
                            list = viewModel.llmModels,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            viewModel.selectedLLMModel.value = it
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = Dimensions.PADDING_SHORT))

                    examples.forEachIndexed { index, pair ->
                        CheckBoxField(
                            title = pair.first,
                            value = pair.second,
                            callback = { viewModel.smsSamples[index] = pair.copy(second = it) }
                        )
                    }


                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.showSmsDialog.value = false
                    viewModel.generateRegexWithAI()
                }) {
                    Text(stringResource(R.string.generate), color = MaterialTheme.colorScheme.onSurface)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showSmsDialog.value = false }) {
                    Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }
    if((showDialog.value && examples.isEmpty()) || aiFaile.value){
        AlertDialogOkCancel (
            title = R.string.no_data,
            confirmNameButton = R.string.ok,
            onDismiss = {
                viewModel.showSmsDialog.value = false
                viewModel.aiFaile.value = false
                        },
            onClick = {
                viewModel.showSmsDialog.value = false
                viewModel.aiFaile.value = false
            }
        )
    }
}

@Composable
private fun Buttons(clean:()->Unit, save:()->Unit){
    Column {
        FloatButton(
            imageVector = Icons.Rounded.CleaningServices,
            descriptionIcon = co.com.japl.ui.R.string.clear
        ) {
            clean.invoke()
        }

        FloatButton(
            imageVector = Icons.Rounded.Save,
            descriptionIcon = R.string.save
        ) {
            save.invoke()
        }
    }
}

@Suppress("ViewModelConstructorInComposable")
@RequiresApi(Build.VERSION_CODES.S)
@Composable
@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
internal fun SmsPreview(){
    MaterialThemeComposeUI {
        Sms(getViewModel())
    }
}

@Suppress("ViewModelConstructorInComposable")
@RequiresApi(Build.VERSION_CODES.S)
@Composable
@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
internal fun SmsDialogAIPreview(){
    val vm = getViewModel()
    vm.showSmsDialog.value = true
    MaterialThemeComposeUI {
        Sms(vm)
    }
}

@Suppress("ViewModelConstructorInComposable")
@RequiresApi(Build.VERSION_CODES.S)
@Composable
@OptIn(ExperimentalFoundationApi::class)
@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
internal fun SmsPreviewLight(){
    MaterialThemeComposeUI {
        Sms(getViewModel())
    }
}
@Suppress("ViewModelConstructorInComposable")
@Composable
private fun getViewModel():SmsCreditCardViewModel{
    val viewModel = SmsCreditCardViewModel(null,null,null,null)
    viewModel.load.value = false
    return viewModel
}
