package co.com.japl.finances.iports.dtos

import java.time.LocalDate
import java.time.YearMonth

enum class BalanceColorDTO {
    RED,
    ORANGE,
    GREEN;

    companion object {
        fun forDifference(difference: Double): BalanceColorDTO = when {
            difference > 0 -> GREEN
            difference < 0 -> RED
            else -> ORANGE
        }
    }
}

data class IncomeLineDTO(
    val name: String,
    val value: Double,
    val day: Int,
    val frequency: String
)

data class CreditLineDTO(
    val name: String,
    val value: Double,
    val paymentDate: LocalDate
)

data class CardLineDTO(
    val name: String,
    val value: Double,
    val paymentDate: LocalDate
)

data class PaidLineDTO(
    val name: String,
    val value: Double,
    val date: LocalDate
)

data class SectionTotalsDTO(
    val totalIn: Double,
    val totalOut: Double,
    val difference: Double,
    val color: BalanceColorDTO
)

data class MonthlyCostsSummaryDTO(
    val yearMonth: YearMonth,
    val incomes: List<IncomeLineDTO>,
    val credits: List<CreditLineDTO>,
    val cards: List<CardLineDTO>,
    val paids: List<PaidLineDTO>,
    val totals: SectionTotalsDTO
)

data class QuincenaLinesDTO(
    val incomes: List<IncomeLineDTO>,
    val credits: List<CreditLineDTO>,
    val cards: List<CardLineDTO>,
    val paids: List<PaidLineDTO>,
    val totals: SectionTotalsDTO
)

data class MonthlyCostsQuincenalDTO(
    val yearMonth: YearMonth,
    val quincena1: QuincenaLinesDTO,
    val quincena2: QuincenaLinesDTO
)

data class MonthlyCostsDTO(
    val summary: MonthlyCostsSummaryDTO?,
    val quincenal: MonthlyCostsQuincenalDTO?
)
