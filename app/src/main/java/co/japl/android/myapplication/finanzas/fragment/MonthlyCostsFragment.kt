package co.japl.android.myapplication.finanzas.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import co.com.japl.ui.theme.MaterialThemeComposeUI
import co.japl.android.myapplication.finanzas.controller.monthlycosts.MonthlyCostsViewModel
import co.japl.android.myapplication.finanzas.view.monthlycosts.MonthlyCosts
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MonthlyCostsFragment @Inject constructor() : Fragment() {

    private val monthlyCostsViewModel: MonthlyCostsViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            MaterialThemeComposeUI {
                MonthlyCosts(monthlyCostsViewModel)
            }
        }
    }
}
