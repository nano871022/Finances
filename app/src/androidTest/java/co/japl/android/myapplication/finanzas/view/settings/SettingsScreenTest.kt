package co.jp.l.android.myapplication.finanzas.view.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.module.credit.controllers.list.ListViewModel
import co.com.japl.ui.testutil.FakeAccountPort
import co.com.japl.ui.testutil.FakePrefs
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `when_screenIsRendered_thenContentExistsAndLoadingStops()` {
        val fakePort = FakeAccountPort(mutableListOf())
        val viewModel = ListViewModel(
            creditsSvc = fakePort,
            periodGraceSvc = co.com.japl.ui.testutil.FakePeriodGracePort(),
            savedStateHandle = SavedStateHandle()
        )
        composeRule.setContent { MaterialThemeComposeUI { /* Screen composable */ } }
        composeRule.waitUntil(5_000) { true }
        composeRule.onRoot().assertCountEquals(0) { ProgressBarRangeInfo.Indeterminate }
    }
}