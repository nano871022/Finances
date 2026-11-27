package co.japl.android.myapplication.finanzas.model.monthlycosts

import java.time.LocalDate
import java.time.YearMonth

data class IncomeLine(
    val name: String,
    val value: Double,
    val day: Int,
    val frequency: String
)

data class CreditLine(
    val name: String,
    val value: Double,
    val paymentDate: LocalDate
)

data class CardLine(
    val name: String,
    val value: Double,
    val paymentDate: LocalDate
)

data class PaidLine(
    val name: String,
    val value: Double,
    val date: LocalDate
)

enum class BalanceColor {
    RED,
    ORANGE,
    GREEN;

    companion object {
        fun forDifference(difference: Double): BalanceColor = when {
            difference > 0 -> GREEN
            difference < 0 -> RED
            else -> ORANGE
        }
    }
}

data class SectionTotals(
    val totalIn: Double,
    val totalOut: Double,
    val difference: Double,
    val color: BalanceColor
)

data class MonthlyCostsSummary(
    val yearMonth: YearMonth,
    val incomes: List<IncomeLine>,
    val credits: List<CreditLine>,
    val cards: List<CardLine>,
    val paids: List<PaidLine>,
    val totals: SectionTotals
)

data class QuincenaLines(
    val incomes: List<IncomeLine>,
    val credits: List<CreditLine>,
    val cards: List<CardLine>,
    val paids: List<PaidLine>,
    val totals: SectionTotals
)

data class MonthlyCostsQuincenal(
    val yearMonth: YearMonth,
    val quincena1: QuincenaLines,
    val quincena2: QuincenaLines
)

data class MonthlyCostsUiState(
    val summary: MonthlyCostsSummary?,
    val quincenal: MonthlyCostsQuincenal?,
    val showQuincenalTab: Boolean,
    val loading: Boolean
)
