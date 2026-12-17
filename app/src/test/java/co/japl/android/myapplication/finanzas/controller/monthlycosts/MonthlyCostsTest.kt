package co.japl.android.myapplication.finanzas.controller.monthlycosts

import co.com.japl.finances.iports.dtos.BalanceColorDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsQuincenalDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsSummaryDTO
import co.com.japl.finances.iports.dtos.QuincenaLinesDTO
import co.com.japl.finances.iports.dtos.SectionTotalsDTO
import co.com.japl.finances.iports.inbounds.monthlycosts.IMonthlyCostsPort
import co.com.japl.ui.testutil.FakePrefs
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.YearMonth

class MonthlyCostsTest {

    private lateinit var viewModel: MonthlyCostsViewModel
    private lateinit var fakePrefs: FakePrefs
    private lateinit var mockMonthlyCostsPort: IMonthlyCostsPort

    @Before
    fun setUp() {
        fakePrefs = FakePrefs()
        mockMonthlyCostsPort = object : IMonthlyCostsPort {
            override fun getMonthlyCosts(yearMonth: YearMonth): MonthlyCostsDTO {
                val totals = SectionTotalsDTO(
                    totalIn = 1_000_000.0,
                    totalOut = 500_000.0,
                    difference = 500_000.0,
                    color = BalanceColorDTO.GREEN
                )
                val emptyLines = QuincenaLinesDTO(
                    incomes = emptyList(),
                    credits = emptyList(),
                    cards = emptyList(),
                    paids = emptyList(),
                    totals = totals
                )
                return MonthlyCostsDTO(
                    summary = MonthlyCostsSummaryDTO(
                        yearMonth = yearMonth,
                        incomes = emptyList(),
                        credits = emptyList(),
                        cards = emptyList(),
                        paids = emptyList(),
                        totals = totals
                    ),
                    quincenal = MonthlyCostsQuincenalDTO(
                        yearMonth = yearMonth,
                        quincena1 = emptyLines,
                        quincena2 = emptyLines
                    )
                )
            }
        }
        viewModel = MonthlyCostsViewModel(
            monthlyCostsSvc = mockMonthlyCostsPort,
            prefs = fakePrefs
        )
    }

    @Test
    fun when_load_is_called_then_uiState_is_built() {
        viewModel.load()

        assertEquals(false, viewModel.uiState?.loading)
        assertEquals(1_000_000.0, viewModel.uiState?.summary?.totals?.totalIn)
        assertEquals(500_000.0, viewModel.uiState?.summary?.totals?.totalOut)
    }

    @Test
    fun when_load_is_called_twice_then_uiState_is_updated() {
        viewModel.load()
        viewModel.load()

        assertEquals(false, viewModel.uiState?.loading)
    }

    @Test
    fun when_colorFor_positive_value_then_green() {
        val color = viewModel.colorFor(100.0)

        assertEquals(co.japl.android.myapplication.finanzas.model.monthlycosts.BalanceColor.GREEN, color)
    }
}
