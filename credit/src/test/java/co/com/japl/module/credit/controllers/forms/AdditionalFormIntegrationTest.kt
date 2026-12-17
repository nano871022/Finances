package co.com.japl.module.credit.controllers.forms

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.AdditionalCreditDTO
import co.com.japl.ui.testutil.FakeAdditionalFormPort
import co.com.japl.ui.testutil.FakeContext
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class AdditionalFormIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_execute_thenLoadingStops() {
        val viewModel = viewModel(FakeAdditionalFormPort(), SavedStateHandle())

        viewModel.execute()
        waitUntil { !viewModel.loading.value }
        assertFalse(viewModel.loading.value)
    }

    @Test
    fun when_formIsValid_thenAdditionalIsCreated() {
        val fake = FakeAdditionalFormPort()
        val viewModel = viewModel(fake, SavedStateHandle())
        viewModel.execute()
        waitUntil { !viewModel.loading.value }
        viewModel.name.onValueChange("Seguro")
        viewModel.value.onValueChange(BigDecimal("500"))

        viewModel.create()

        waitUntil { fake.createCalls == 1 }
        assertEquals("Seguro", fake.lastSaved?.name)
    }

    @Test
    fun when_recordExists_thenFieldsAreLoaded() {
        val existing = AdditionalCreditDTO(
            id = 5,
            name = "Existente",
            value = BigDecimal("900"),
            creditCode = 2L,
            startDate = LocalDate.of(2026, 1, 1),
            endDate = LocalDate.of(2026, 12, 1)
        )
        val fake = FakeAdditionalFormPort(mutableListOf(existing))
        val viewModel = viewModel(fake, SavedStateHandle())
        setIdentity(viewModel, id = 5, codeCredit = 2)

        viewModel.execute()
        waitUntil { !viewModel.loading.value }
        assertEquals("Existente", viewModel.name.value.value)
    }

    @Test
    fun when_serviceFailsOnLoad_thenLoadingStops() {
        val fake = FakeAdditionalFormPort().apply { failOnGet = true }
        val viewModel = viewModel(fake, SavedStateHandle())
        setIdentity(viewModel, id = 5, codeCredit = 2)

        viewModel.execute()
        waitUntil { fake.getCalls == 1 && !viewModel.loading.value }
        assertFalse(viewModel.loading.value)
    }

    private fun viewModel(svc: FakeAdditionalFormPort, handle: SavedStateHandle) = AdditionalFormViewModel(
        context = FakeContext(),
        savedStateHandle = handle,
        additionalSvc = svc
    )

    private fun setIdentity(viewModel: AdditionalFormViewModel, id: Int, codeCredit: Int) {
        viewModel.javaClass.getDeclaredField("id").apply {
            isAccessible = true
            set(viewModel, id)
        }
        viewModel.javaClass.getDeclaredField("codeCredit").apply {
            isAccessible = true
            set(viewModel, codeCredit)
        }
    }
}
