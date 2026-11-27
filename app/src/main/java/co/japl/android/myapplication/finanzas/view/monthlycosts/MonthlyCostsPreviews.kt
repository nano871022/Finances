package co.japl.android.myapplication.finanzas.view.monthlycosts

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import co.com.japl.ui.theme.MaterialThemeComposeUI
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
import java.time.YearMonth

@RequiresApi(Build.VERSION_CODES.S)
@Composable
@Preview(showBackground = true, showSystemUi = true)
fun MonthlyCostsPreview() {
    MaterialThemeComposeUI {
        MonthlyCostsScreen(
            state = previewState(
                paids = listOf(PaidLine("Mercado", 200_000.0, PREVIEW_YEAR_MONTH.atDay(6)))
            ),
            selectedYearMonth = PREVIEW_YEAR_MONTH,
            onMonthSelected = {}
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
fun MonthlyCostsPreviewDark() {
    MaterialThemeComposeUI {
        MonthlyCostsScreen(
            state = previewState(
                paids = listOf(
                    PaidLine("Mercado", 200_000.0, PREVIEW_YEAR_MONTH.atDay(6)),
                    PaidLine("Hipoteca", 1_200_000.0, PREVIEW_YEAR_MONTH.atDay(12))
                )
            ),
            selectedYearMonth = PREVIEW_YEAR_MONTH,
            onMonthSelected = {}
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
@Preview(showBackground = true, showSystemUi = true)
fun MonthlyCostsQuincenalPreview() {
    MaterialThemeComposeUI {
        MonthlyCostsScreen(
            state = previewQuincenalState(),
            selectedYearMonth = PREVIEW_YEAR_MONTH,
            onMonthSelected = {},
            initialTab = QUINCENAL_TAB
        )
    }
}

internal fun previewState(paids: List<PaidLine>): MonthlyCostsUiState {
    val yearMonth = PREVIEW_YEAR_MONTH
    val incomes = listOf(IncomeLine("Salario", 1_000_000.0, 10, "mensual"))
    val credits = listOf(CreditLine("Crédito vehículo", 350_000.0, yearMonth.atDay(5)))
    val cards = listOf(CardLine("Visa", 450_000.0, yearMonth.atDay(4)))
    val totalIn = incomes.sumOf { it.value }
    val totalOut = credits.sumOf { it.value } + cards.sumOf { it.value } + paids.sumOf { it.value }
    val difference = totalIn - totalOut

    return MonthlyCostsUiState(
        summary = MonthlyCostsSummary(
            yearMonth = yearMonth,
            incomes = incomes,
            credits = credits,
            cards = cards,
            paids = paids,
            totals = SectionTotals(
                totalIn = totalIn,
                totalOut = totalOut,
                difference = difference,
                color = BalanceColor.forDifference(difference)
            )
        ),
        quincenal = null,
        showQuincenalTab = false,
        loading = false
    )
}

internal fun previewQuincenalState(): MonthlyCostsUiState {
    val yearMonth = PREVIEW_YEAR_MONTH
    val quincena1Income = IncomeLine("Quincena 1", 500_000.0, 15, "quincenal")
    val quincena2Income = IncomeLine("Quincena 2", 500_000.0, yearMonth.lengthOfMonth(), "quincenal")
    val quincena1Paid = PaidLine("Mercado", 150_000.0, yearMonth.atDay(10))
    val quincena2Paid = PaidLine("Arriendo", 400_000.0, yearMonth.atDay(20))

    return MonthlyCostsUiState(
        summary = MonthlyCostsSummary(
            yearMonth = yearMonth,
            incomes = listOf(quincena1Income, quincena2Income),
            credits = emptyList(),
            cards = emptyList(),
            paids = listOf(quincena1Paid, quincena2Paid),
            totals = SectionTotals(1_000_000.0, 550_000.0, 450_000.0, BalanceColor.GREEN)
        ),
        quincenal = MonthlyCostsQuincenal(
            yearMonth = yearMonth,
            quincena1 = QuincenaLines(
                incomes = listOf(quincena1Income),
                credits = emptyList(),
                cards = emptyList(),
                paids = listOf(quincena1Paid),
                totals = SectionTotals(500_000.0, 150_000.0, 350_000.0, BalanceColor.GREEN)
            ),
            quincena2 = QuincenaLines(
                incomes = listOf(quincena2Income),
                credits = emptyList(),
                cards = emptyList(),
                paids = listOf(quincena2Paid),
                totals = SectionTotals(500_000.0, 400_000.0, 100_000.0, BalanceColor.GREEN)
            )
        ),
        showQuincenalTab = true,
        loading = false
    )
}

internal val PREVIEW_YEAR_MONTH: YearMonth = YearMonth.of(2026, 11)
