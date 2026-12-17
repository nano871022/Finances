package co.com.japl.module.credit.controllers.list

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.AdditionalCreditDTO
import co.com.japl.ui.testutil.FakeAdditionalPort
import co.com.japl.ui.testutil.FakeContext
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class AdditionalViewModelIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_executeWithRecords_thenListIsLoaded() {
        val viewModel = viewModel(FakeAdditionalPort(mutableListOf(additional(1))))

        viewModel.execute()

        waitUntil { viewModel.list.size == 1 }
        assertEquals(1, viewModel.list.single().id)
    }

    @Test
    fun when_executeWithRecords_thenLoadingStops() {
        val viewModel = viewModel(FakeAdditionalPort(mutableListOf(additional(1))))

        viewModel.execute()

        waitUntil { !viewModel.loading.value }
        assertFalse(viewModel.loading.value)
    }

    @Test
    fun when_executeWithNullService_thenLoadingStops() {
        val viewModel = viewModel(null)

        viewModel.execute()

        waitUntil { !viewModel.loading.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_executeFails_thenLoadingStops() {
        val fake = FakeAdditionalPort(mutableListOf(additional(1))).apply { failOnGetAdditional = true }
        val viewModel = viewModel(fake)

        viewModel.execute()

        waitUntil { !viewModel.loading.value }
        assertFalse(viewModel.loading.value)
    }

    private fun viewModel(additionalSvc: FakeAdditionalPort?) = AdditionalViewModel(
        context = FakeContext(),
        savedStateHandle = SavedStateHandle(),
        additionalSvc = additionalSvc
    )

    private fun additional(id: Int) = AdditionalCreditDTO(
        id = id,
        name = "Adicional $id",
        value = BigDecimal("500"),
        creditCode = 0L,
        startDate = LocalDate.of(2026, 1, 1),
        endDate = LocalDate.of(2026, 6, 1)
    )
}
