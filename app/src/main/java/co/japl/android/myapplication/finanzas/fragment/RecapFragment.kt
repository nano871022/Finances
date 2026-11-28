package co.japl.android.myapplication.finanzas.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import co.com.japl.finances.iports.inbounds.common.ITransactionAnalysisPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.recap.IRecapPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.japl.android.myapplication.finanzas.ApplicationInitial
import co.japl.android.myapplication.finanzas.controller.recap.RecapViewModel
import co.japl.android.myapplication.finanzas.view.recap.Recap
import co.japl.finances.core.usercases.interfaces.creditcard.bought.lists.IBought
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RecapFragment @Inject constructor() : Fragment() {
    @Inject
    lateinit var recapSvc: IRecapPort
    @Inject
    lateinit var boughtCreditCardSvc : IBoughtPort
    @Inject
    lateinit var accountSvc: IAccountPort
    @Inject
    lateinit var creditCardSvc: ICreditCardPort
    @Inject
    lateinit var transactionAnalysisSvc: ITransactionAnalysisPort

    private val recapViewModel by lazy {
        RecapViewModel(
            recapSvc,
            boughtCreditCardSvc,
            ApplicationInitial.prefs,
            accountSvc,
            creditCardSvc,
            transactionAnalysisSvc,
            findNavController()
        )
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                MaterialThemeComposeUI {
                    Recap(recapViewModel)
                }
            }
        }
    }

}