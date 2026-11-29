package co.japl.android.myapplication.finanzas.controller.monthlycosts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import co.com.japl.finances.iports.dtos.BalanceColorDTO
import co.com.japl.finances.iports.dtos.CardLineDTO
import co.com.japl.finances.iports.dtos.CreditLineDTO
import co.com.japl.finances.iports.dtos.IncomeLineDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsQuincenalDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsSummaryDTO
import co.com.japl.finances.iports.dtos.PaidLineDTO
import co.com.japl.finances.iports.dtos.QuincenaLinesDTO
import co.com.japl.finances.iports.dtos.SectionTotalsDTO
import co.com.japl.finances.iports.inbounds.monthlycosts.IMonthlyCostsPort
import co.com.japl.ui.Prefs
import co.japl.android.myapplication.finanzas.model.monthlycosts.BalanceColor
import co.japl.android.myapplication.finanzas.model.monthlycosts.CardLine
import co.japl.android.myapplication.finanzas.model.monthlycosts.CreditLine
import co.japl.android.myapplication.finanzas.model.monthlycosts.IncomeLine
import co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsQuincenal
import co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsSummary
import co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsUiState
import co.japl.android.myapplication.finanzas.model.monthlycosts.PaidLine
import co.japl.android.myapplication.finanzas.model.monthlycosts.QuincenaLines
import co.japl.android.myapplication.finanzas.model.monthlycosts.SectionTotals
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.YearMonth
import javax.inject.Inject

/**
 * Exposes monthly costs UI state fetched from core service.
 */
@HiltViewModel
class MonthlyCostsViewModel @Inject constructor(
    private val monthlyCostsSvc: IMonthlyCostsPort,
    @Suppress("UNUSED_PARAMETER") private val prefs: Prefs
) : ViewModel() {

    var selectedYearMonth by mutableStateOf(YearMonth.now())

    private val _uiState = mutableStateOf<MonthlyCostsUiState?>(null)
    val uiState: MonthlyCostsUiState? get() = _uiState.value

    fun load() {
        val dto = monthlyCostsSvc.getMonthlyCosts(selectedYearMonth)
        _uiState.value = dto.toUiState()
    }

    fun colorFor(difference: Double): BalanceColor = BalanceColor.forDifference(difference)

    private fun MonthlyCostsDTO.toUiState(): MonthlyCostsUiState = MonthlyCostsUiState(
        summary = summary?.toUiModel(),
        quincenal = quincenal?.toUiModel(),
        showQuincenalTab = true,
        loading = false
    )

    private fun MonthlyCostsSummaryDTO.toUiModel(): MonthlyCostsSummary = MonthlyCostsSummary(
        yearMonth = yearMonth,
        incomes = incomes.map { it.toUiModel() },
        credits = credits.map { it.toUiModel() },
        cards = cards.map { it.toUiModel() },
        paids = paids.map { it.toUiModel() },
        totals = totals.toUiModel()
    )

    private fun MonthlyCostsQuincenalDTO.toUiModel(): MonthlyCostsQuincenal = MonthlyCostsQuincenal(
        yearMonth = yearMonth,
        quincena1 = quincena1.toUiModel(),
        quincena2 = quincena2.toUiModel()
    )

    private fun QuincenaLinesDTO.toUiModel(): QuincenaLines = QuincenaLines(
        incomes = incomes.map { it.toUiModel() },
        credits = credits.map { it.toUiModel() },
        cards = cards.map { it.toUiModel() },
        paids = paids.map { it.toUiModel() },
        totals = totals.toUiModel()
    )

    private fun IncomeLineDTO.toUiModel(): IncomeLine = IncomeLine(name, value, day, frequency)
    private fun CreditLineDTO.toUiModel(): CreditLine = CreditLine(name, value, paymentDate)
    private fun CardLineDTO.toUiModel(): CardLine = CardLine(name, value, paymentDate)
    private fun PaidLineDTO.toUiModel(): PaidLine = PaidLine(name, value, date)
    private fun SectionTotalsDTO.toUiModel(): SectionTotals = SectionTotals(
        totalIn = totalIn,
        totalOut = totalOut,
        difference = difference,
        color = color.toUiModel()
    )
    private fun BalanceColorDTO.toUiModel(): BalanceColor = when (this) {
        BalanceColorDTO.RED -> BalanceColor.RED
        BalanceColorDTO.ORANGE -> BalanceColor.ORANGE
        BalanceColorDTO.GREEN -> BalanceColor.GREEN
    }
}
