package co.com.japl.module.credit.controllers.list

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.enums.KindPaymentsEnums
import co.com.japl.ui.testutil.FakeCreditPort
import co.com.japl.ui.testutil.FakePeriodGracePort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ListViewModelIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_executeWithCredits_thenListIsLoaded() {
        val viewModel = viewModel(FakeCreditPort(mutableListOf(credit(1))))

        viewModel.execute()

        waitUntil { viewModel.list.size == 1 }
        assertEquals(1, viewModel.list.single().credit.id)
    }

    @Test
    fun when_executeWithCredits_thenProgressStops() {
        val viewModel = viewModel(FakeCreditPort(mutableListOf(credit(1))))

        viewModel.execute()

        waitUntil { !viewModel.progress.value }
        assertFalse(viewModel.progress.value)
    }

    @Test
    fun when_executeWithNullService_thenListIsEmpty() {
        val viewModel = viewModel(null)

        viewModel.execute()

        waitUntil { !viewModel.progress.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_executeFails_thenProgressStops() {
        val fake = FakeCreditPort(mutableListOf(credit(1))).apply { failOnGetCreditEnable = true }
        val viewModel = viewModel(fake)

        viewModel.execute()

        waitUntil { !viewModel.progress.value }
        assertFalse(viewModel.progress.value)
    }

    @Test
    fun when_deleteWithNullService_thenNothingHappens() {
        val viewModel = viewModel(null)

        viewModel.delete(1)

        assertTrue(viewModel.list.isEmpty())
    }

    private fun viewModel(
        creditsSvc: FakeCreditPort?
    ) = ListViewModel(
        creditsSvc = creditsSvc,
        periodGraceSvc = FakePeriodGracePort(),
        savedStateHandle = SavedStateHandle()
    )

    private fun credit(id: Int) = CreditDTO(
        id = id,
        name = "Credito $id",
        date = LocalDate.of(2026, 1, 1),
        tax = 1.5,
        periods = 12,
        value = BigDecimal("100000"),
        quoteValue = BigDecimal("9000"),
        kindOf = KindPaymentsEnums.MONTHLY,
        kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
    )
}
