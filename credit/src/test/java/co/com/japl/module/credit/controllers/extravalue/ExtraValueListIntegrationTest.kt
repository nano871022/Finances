package co.com.japl.module.credit.controllers.extravalue

import co.com.japl.finances.iports.dtos.ExtraValueAmortizationDTO
import co.com.japl.ui.testutil.FakeExtraValueAmortizationCreditPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class ExtraValueListIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_viewModelIsCreated_thenExtraValuesAreLoaded() {
        val fake = FakeExtraValueAmortizationCreditPort(mutableListOf(extraValue(1)))

        val viewModel = ExtraValueListViewModel(7, fake)

        waitUntil { viewModel.extraValues.value.size == 1 }
        assertEquals(1, viewModel.extraValues.value.single().id)
    }

    @Test
    fun when_serviceIsNull_thenExtraValuesAreEmpty() {
        val viewModel = ExtraValueListViewModel(7, null)

        waitUntil { viewModel.extraValues.value.isEmpty() }
        assertTrue(viewModel.extraValues.value.isEmpty())
    }

    @Test
    fun when_serviceFails_thenExtraValuesAreEmpty() {
        val fake = FakeExtraValueAmortizationCreditPort(mutableListOf(extraValue(1))).apply { failOnGetAll = true }

        val viewModel = ExtraValueListViewModel(7, fake)

        waitUntil { fake.extraValueCalls > 0 }
        assertTrue(viewModel.extraValues.value.isEmpty())
    }

    @Test
    fun when_createSucceeds_thenListIsReloaded() {
        val fake = FakeExtraValueAmortizationCreditPort()
        val viewModel = ExtraValueListViewModel(7, fake)

        viewModel.create(12, 500.0)

        waitUntil { viewModel.extraValues.value.size == 1 }
        assertEquals(12L, viewModel.extraValues.value.single().numQuote)
    }

    private fun extraValue(id: Int) = ExtraValueAmortizationDTO(
        id = id,
        code = 7,
        numQuote = 12,
        value = 500.0,
        create = LocalDate.of(2026, 1, 1)
    )
}
