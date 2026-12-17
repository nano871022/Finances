package co.com.japl.module.credit.controllers.list

import co.com.japl.finances.iports.dtos.PeriodCreditDTO
import co.com.japl.ui.testutil.FakePeriodCreditPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth

class PeriodsViewModelIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_executeWithRecords_thenRecordsAreLoaded() {
        val viewModel = PeriodsViewModel(FakePeriodCreditPort(mutableListOf(record())))

        viewModel.execute()

        waitUntil { viewModel.records.size == 1 }
        assertEquals(3, viewModel.records.single().count)
    }

    @Test
    fun when_executeWithRecords_thenLoadingStops() {
        val viewModel = PeriodsViewModel(FakePeriodCreditPort(mutableListOf(record())))

        viewModel.execute()

        waitUntil { !viewModel.loading.value }
        assertFalse(viewModel.loading.value)
    }

    @Test
    fun when_executeWithNullService_thenRecordsAreEmpty() {
        val viewModel = PeriodsViewModel(null)

        viewModel.execute()

        waitUntil { !viewModel.loading.value }
        assertTrue(viewModel.records.isEmpty())
    }

    @Test
    fun when_executeFails_thenLoadingStops() {
        val fake = FakePeriodCreditPort(mutableListOf(record()), failOnGetRecords = true)
        val viewModel = PeriodsViewModel(fake)

        viewModel.execute()

        waitUntil { !viewModel.loading.value }
        assertFalse(viewModel.loading.value)
    }

    private fun record() = PeriodCreditDTO(
        date = YearMonth.of(2026, 1),
        count = 3,
        value = BigDecimal("1000")
    )
}
