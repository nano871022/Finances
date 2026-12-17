package co.com.japl.module.credit.controllers.forms

import androidx.lifecycle.SavedStateHandle
import co.com.japl.ui.testutil.FakeContext
import co.com.japl.ui.testutil.FakeCreditFormPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CreditFormIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_viewModelIsCreated_thenProgressStops() {
        val viewModel = viewModel(FakeCreditFormPort())

        waitUntil { !viewModel.showProgress.value }
        assertFalse(viewModel.showProgress.value)
    }

    @Test
    fun when_saveFailsInService_thenProgressStops() {
        val fake = FakeCreditFormPort().apply { saveResult = false }
        val viewModel = viewModel(fake)
        waitUntil { !viewModel.showProgress.value }
        fillValidForm(viewModel)

        viewModel.onSubmitFormClicked()

        waitUntil { fake.saveCalls == 1 && !viewModel.showProgress.value }
        assertFalse(viewModel.showProgress.value)
    }

    @Test
    fun when_formIsValid_thenCreditIsSaved() {
        val fake = FakeCreditFormPort()
        val viewModel = viewModel(fake)
        waitUntil { !viewModel.showProgress.value }
        fillValidForm(viewModel)

        viewModel.onSubmitFormClicked()

        waitUntil { fake.saveCalls == 1 }
        assertEquals("Credito", fake.lastSaved?.name)
    }

    @Test
    fun when_serviceIsNull_thenProgressStops() {
        val viewModel = viewModel(null)

        waitUntil { !viewModel.showProgress.value }
        assertFalse(viewModel.showProgress.value)
    }

    private fun viewModel(svc: FakeCreditFormPort?) = CreditFormViewModel(
        context = FakeContext(),
        savedStateHandle = SavedStateHandle(),
        creditSvc = svc
    )

    private fun fillValidForm(viewModel: CreditFormViewModel) {
        viewModel.name.onValueChange("Credito")
        viewModel.value.onValueChange("100000")
        viewModel.rate.onValueChange("1.5")
        viewModel.month.onValueChange("12")
    }
}
