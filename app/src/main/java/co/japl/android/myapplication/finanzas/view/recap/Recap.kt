package co.japl.android.myapplication.finanzas.view.recap

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import co.com.japl.ui.components.LoadingProgress
import co.com.japl.ui.components.OnResumeEffect
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.lifecycle.viewmodel.compose.viewModel
import co.com.japl.finances.iports.dtos.RecapDTO
import co.com.japl.ui.Prefs
import co.japl.android.myapplication.R
import co.japl.android.myapplication.finanzas.controller.recap.RecapViewModel
import co.com.japl.ui.components.Carousel
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.com.japl.ui.theme.values.Dimensions
import co.japl.android.myapplication.finanzas.view.components.PieceOfPieDraw

@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Recap(model:RecapViewModel= viewModel()) {
    val loading = model.loading
    val showProgress = mutableStateOf(loading)
    val showCreateMenu = remember { mutableStateOf(false) }
    val currentStep = remember { mutableStateOf(0) }
    val showCardSelector = remember { mutableStateOf(false) }
    val cardSelectorType = remember { mutableStateOf("BOUGHT") }
    val availableCards = remember { mutableStateOf<List<co.com.japl.finances.iports.dtos.CreditCardDTO>>(emptyList()) }

    OnResumeEffect {
        model.reload()
    }

    LoadingProgress(
        message = R.string.loading_data,
        showProgress = showProgress,
        validateData = { true },
        messageNoData = R.string.not_data
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                CarouselView(model = model)
                PieceOfPieDraw(model.recap)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (model.isLlmConfigured) {
                    FloatingActionButton(
                        onClick = {
                            model.clearAiInput()
                            model.showAiInputDialog.value = true
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_baseline_ai_24),
                            contentDescription = stringResource(id = R.string.llm_transaction_input)
                        )
                    }
                }

                if (model.hasAccounts.value || model.hasCreditCards.value) {
                    FloatingActionButton(
                        onClick = { showCreateMenu.value = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(id = R.string.add)
                        )
                    }
                }
            }
        }
    }

    DialogStart(model)
    AiTransactionDialog(model)

    if (showCreateMenu.value) {
        Dialog(onDismissRequest = {
            showCreateMenu.value = false
            currentStep.value = 0
        }) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(Dimensions.PADDING_SHORT)
            ) {
                Column(modifier = Modifier.padding(Dimensions.PADDING_SHORT)) {
                    Row {
                        Text(
                            text = if (currentStep.value == 0) "Crear Costo / Pago" else "Agregar pago con tarjeta crédito",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(2f)
                                .align(Alignment.CenterVertically)
                        )

                        Button(onClick = {
                            showCreateMenu.value = false
                            currentStep.value = 0
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(id = R.string.close)
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Dimensions.PADDING_SHORT, bottom = Dimensions.PADDING_SHORT)
                    )

                    if (currentStep.value == 0) {
                        if (model.hasAccounts.value) {
                            TextButton(
                                onClick = {
                                    showCreateMenu.value = false
                                    val bundle = bundleOf("code_account" to 0, "code_paid" to 0)
                                    model.navController?.navigate(R.id.paidFragment, bundle)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(id = R.string.payment_cash), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        if (model.hasCreditCards.value) {
                            TextButton(
                                onClick = {
                                    currentStep.value = 1
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(id = R.string.payment_credit_card), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    } else {
                        if (model.hasCreditCards.value) {
                            TextButton(
                                onClick = {
                                    showCreateMenu.value = false
                                    currentStep.value = 0
                                    val cards = model.getCreditCards()
                                    if (cards.size == 1) {
                                        val bundle = bundleOf("CreditCardCode" to cards[0].id.toString(), "CreditCardName" to cards[0].name, "bought_id_credit_card" to 0)
                                        model.navController?.navigate(R.id.buy_credit_card, bundle)
                                    } else if (cards.size > 1) {
                                        availableCards.value = cards
                                        cardSelectorType.value = "BOUGHT"
                                        showCardSelector.value = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(id = R.string.add_buy), color = MaterialTheme.colorScheme.onSurface)
                            }

                            TextButton(
                                onClick = {
                                    showCreateMenu.value = false
                                    currentStep.value = 0
                                    val cards = model.getCreditCards()
                                    if (cards.size == 1) {
                                        val bundle = bundleOf("cod_credit_card" to cards[0].id.toString(), "cod_bought" to "0")
                                        model.navController?.navigate(R.id.cash_advance_fragment, bundle)
                                    } else if (cards.size > 1) {
                                        availableCards.value = cards
                                        cardSelectorType.value = "ADVANCE"
                                        showCardSelector.value = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = stringResource(id = R.string.add_cash_advance), color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        TextButton(
                            onClick = {
                                currentStep.value = 0
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Volver", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (showCardSelector.value) {
        Dialog(onDismissRequest = { showCardSelector.value = false }) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(Dimensions.PADDING_SHORT)
            ) {
                Column(modifier = Modifier.padding(Dimensions.PADDING_SHORT)) {
                    Row {
                        Text(
                            text = "Seleccione Tarjeta de Crédito",
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(2f)
                                .align(Alignment.CenterVertically)
                        )
                        Button(onClick = { showCardSelector.value = false }) {
                            Icon(imageVector = Icons.Rounded.Close, contentDescription = stringResource(id = R.string.close))
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Dimensions.PADDING_SHORT, bottom = Dimensions.PADDING_SHORT)
                    )
                    availableCards.value.forEach { card ->
                        TextButton(
                            onClick = {
                                showCardSelector.value = false
                                if (cardSelectorType.value == "BOUGHT") {
                                    val bundle = bundleOf("CreditCardCode" to card.id.toString(), "CreditCardName" to card.name, "bought_id_credit_card" to 0)
                                    model.navController?.navigate(R.id.buy_credit_card, bundle)
                                } else {
                                    val bundle = bundleOf("cod_credit_card" to card.id.toString(), "cod_bought" to "0")
                                    model.navController?.navigate(R.id.cash_advance_fragment, bundle)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = card.name, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CarouselView(model:RecapViewModel){
    Carousel(
        size = 4, modifier = Modifier.height(250.dp)
    ) {
        when (it) {
            0 -> CardRecap(
                title = stringResource(id = R.string.recap),
                model.totalInbound,
                model.totalToPay
            )

            1 -> CardProjections(
                title = stringResource(id = R.string.projections),
                totalSaved = model.totalSaved,
                projectionValue = model.projectionsValue
            )

            2 -> CardPaymentAndCredits(
                title = stringResource(id = R.string.cash_paids_credits),
                totalInbound = model.totalInbound,
                totalPayed = model.totalPayed,
                totalCredits = model.totalCredits,
            )

            3 -> CardCredits(
                title = stringResource(id = R.string.credit_cards),
                totalCC = model.totalCreditCard,
                warningValue = model.warningValue
            )
        }
    }
}

@Composable
private fun DialogStart(model:RecapViewModel){
    val status = remember {model.msgInitial }
    val context= LocalContext.current
    val wikiUrl = stringResource(id = R.string.wiki_url).toUri()
    if(false /*status.value*/){
   Dialog(onDismissRequest = { status.value = false }) {

       Surface(
           shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(Dimensions.PADDING_SHORT)
       ) {
           Column(modifier = Modifier.padding(Dimensions.PADDING_SHORT)) {
               Row {
                   Text(
                       text = stringResource(id = R.string.welcome_app),
                       modifier = Modifier.fillMaxWidth().weight(2f).align(Alignment.CenterVertically)
                   )

                   Button(onClick = { status.value = false }) {
                       Icon(imageVector = Icons.Rounded.Close,
                           contentDescription = stringResource(id = R.string.close))
                   }
               }
               HorizontalDivider(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(top = Dimensions.PADDING_SHORT, bottom = Dimensions.PADDING_SHORT)
               )
               Text(text = stringResource(id = R.string.app_msg))
               Text(text = stringResource(id = R.string.simulators))
               TextButton(onClick = {

               }){Text(text = stringResource(id = R.string.simulator_vary_quote),color = MaterialTheme.colorScheme.onSurface)}
               TextButton(onClick = {

               }){Text(text = stringResource(id = R.string.simulator_fix_quote),color = MaterialTheme.colorScheme.onSurface)}
               HorizontalDivider(modifier = Modifier.fillMaxWidth())
               TextButton(onClick = {

               }){Text(text = stringResource(id = R.string.projection_payment),color = MaterialTheme.colorScheme.onSurface)}
               TextButton(onClick = {}){Text(text = stringResource(id = R.string.payment_cash),color = MaterialTheme.colorScheme.onSurface)}
               TextButton(onClick = {}){Text(text = stringResource(id = R.string.payment_credits),color = MaterialTheme.colorScheme.onSurface)}
               TextButton(onClick = {}){Text(text = stringResource(id = R.string.payment_credit_card),color = MaterialTheme.colorScheme.onSurface)}
                Button(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, wikiUrl)
                    ContextCompat.startActivity(context,intent,null)

                }) {
                    Text(text = stringResource(id = R.string.wiki_sms))
                }
           }
       }
   }
   }

}


@Suppress("ViewModelConstructorInComposable")
@RequiresApi(Build.VERSION_CODES.S)
@Composable
@Preview(showBackground = true, showSystemUi = true)
fun PreviewRecap() {
    val prefs = Prefs(LocalContext.current)

    val model = RecapViewModel(null,null,prefs,null)
    val recap = RecapDTO(
      projectionSaved = 20000.0,
     projectionNext = 30000.0,
     totalPaid = 40000.0,
     totalQuoteCredit = 50000.0,
     totalInputs = 60000.0,
     totalQuoteCreditCard = 70000.0,
     warningValueCreditCard = 80000.0
    )
    model.setRecap(recap)
    MaterialThemeComposeUI {
        Recap(model)
    }
}

@Suppress("ViewModelConstructorInComposable")
@RequiresApi(Build.VERSION_CODES.S)
@Composable
@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
fun PreviewRecapDark() {
    val prefs = Prefs(LocalContext.current)

    val model = RecapViewModel(null,null,prefs,null)
    val recap = RecapDTO(
        projectionSaved = 20000.0,
        projectionNext = 30000.0,
        totalPaid = 40000.0,
        totalQuoteCredit = 50000.0,
        totalInputs = 60000.0,
        totalQuoteCreditCard = 70000.0,
        warningValueCreditCard = 80000.0
    )
    model.setRecap(recap)
    MaterialThemeComposeUI {
        Recap(model)
    }
}

@Composable
private fun AiTransactionDialog(model: RecapViewModel) {
    val context = LocalContext.current
    if (model.showAiInputDialog.value) {
        Dialog(onDismissRequest = {
            if (!model.aiProcessing.value) {
                model.showAiInputDialog.value = false
            }
        }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(Dimensions.PADDING_SHORT)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.llm_dialog_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (!model.aiProcessing.value) {
                                    model.showAiInputDialog.value = false
                                }
                            },
                            enabled = !model.aiProcessing.value
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(id = R.string.close)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = model.aiInputText.value,
                        onValueChange = { model.aiInputText.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.llm_dialog_placeholder),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        enabled = !model.aiProcessing.value,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(id = R.string.llm_dialog_legend),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    model.aiStatusMessage.value?.let { status ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    model.aiErrorMessage.value?.let { error ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { model.showAiInputDialog.value = false },
                            enabled = !model.aiProcessing.value
                        ) {
                            Text(text = stringResource(id = R.string.cancel))
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                model.processAiTransaction(context)
                            },
                            enabled = model.aiInputText.value.isNotBlank() && !model.aiProcessing.value
                        ) {
                            if (model.aiProcessing.value) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text(text = stringResource(id = R.string.llm_dialog_process))
                            }
                        }
                    }
                }
            }
        }
    }
}

