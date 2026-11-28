package co.japl.android.myapplication.finanzas.view.monthlycosts

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import co.japl.android.myapplication.R
import co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsSummary

@Composable
internal fun SummaryContent(summary: MonthlyCostsSummary?) {
    if (summary == null) {
        EmptyState()
        return
    }

    val incomesTotal = summary.totals.totalIn
    val creditsTotal = summary.credits.sumOf { it.value }
    val cardsTotal = summary.cards.sumOf { it.value }
    val paidsTotal = summary.paids.sumOf { it.value }

    Text(
        text = monthYearLabel(summary.yearMonth),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    Section(
        title = stringResource(id = R.string.section_incomes),
        totalLabel = stringResource(id = R.string.total_incomes),
        total = incomesTotal
    ) {
        summary.incomes.forEach { line ->
            AmountRow(
                name = line.name,
                detail = "${stringResource(id = R.string.day)} ${line.day}",
                value = line.value
            )
        }
    }

    Section(
        title = stringResource(id = R.string.section_credits),
        totalLabel = stringResource(id = R.string.total_credits),
        total = creditsTotal
    ) {
        summary.credits.forEach { line ->
            AmountRow(
                name = line.name,
                detail = "${stringResource(id = R.string.date_pay)}: ${line.paymentDate.asDisplayDate()}",
                value = line.value
            )
        }
    }

    Section(
        title = stringResource(id = R.string.section_cards),
        totalLabel = stringResource(id = R.string.total_cards),
        total = cardsTotal
    ) {
        summary.cards.forEach { line ->
            AmountRow(
                name = line.name,
                detail = "${stringResource(id = R.string.date_pay)}: ${line.paymentDate.asDisplayDate()}",
                value = line.value
            )
        }
    }

    Section(
        title = stringResource(id = R.string.section_paids),
        totalLabel = stringResource(id = R.string.monthly_costs_total_paids),
        total = paidsTotal
    ) {
        summary.paids.forEach { line ->
            AmountRow(
                name = line.name,
                detail = "${stringResource(id = R.string.date_pay)}: ${line.date.asDisplayDate()}",
                value = line.value
            )
        }
    }

    BalanceBlock(summary.totals)
}
