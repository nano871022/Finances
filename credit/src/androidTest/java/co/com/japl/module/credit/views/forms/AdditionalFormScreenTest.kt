package co.com.japl.module.credit.views.forms

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.SavedStateHandle
import co.com.japl.module.credit.controllers.forms.AdditionalFormViewModel
import co.com.japl.ui.testutil.FakeAdditionalFormPort
import co.com.japl.ui.theme.MaterialThemeComposeUI
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdditionalFormScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun when_screenIsRendered_thenContentExistsAndLoadingStops() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val viewModel = AdditionalFormViewModel(context, SavedStateHandle(), FakeAdditionalFormPort())
        composeRule.setContent { MaterialThemeComposeUI { AdditionalForm(viewModel) } }
        composeRule.waitUntil(5_000) { !viewModel.loading.value }
        composeRule.onRoot().assertExists()
    }
}

