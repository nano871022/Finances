package co.japl.android.myapplication.finanzas.view.monthlycosts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import co.com.japl.ui.theme.values.Dimensions
import co.japl.android.myapplication.R
import co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsQuincenal
import co.japl.android.myapplication.finanzas.model.monthlycosts.QuincenaLines

@Composable
internal fun QuincenalContent(quincenal: MonthlyCostsQuincenal?) {
    if (quincenal == null) {
        EmptyState()
        return
    }

    Text(
        text = monthYearLabel(quincenal.yearMonth),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    QuincenaBlock(
        title = stringResource(id = R.string.quincena_1),
        lines = quincenal.quincena1
    )
    HorizontalDivider(modifier = Modifier.fillMaxWidth())
    QuincenaBlock(
        title = stringResource(id = R.string.quincena_2),
        lines = quincenal.quincena2
    )
}

@Composable
internal fun QuincenaBlock(title: String, lines: QuincenaLines) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimensions.PADDING_SHORT)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (lines.incomes.isNotEmpty()) {
            GroupHeader(stringResource(id = R.string.section_incomes))
            lines.incomes.forEach { line ->
                AmountRow(
                    name = line.name,
                    detail = "${stringResource(id = R.string.day)} ${line.day}",
                    value = line.value
                )
            }
        }

        if (lines.credits.isNotEmpty()) {
            GroupHeader(stringResource(id = R.string.section_credits))
            lines.credits.forEach { line ->
                AmountRow(
                    name = line.name,
                    detail = "${stringResource(id = R.string.date_pay)}: ${line.paymentDate.asDisplayDate()}",
                    value = line.value
                )
            }
        }

        if (lines.cards.isNotEmpty()) {
            GroupHeader(stringResource(id = R.string.section_cards))
            lines.cards.forEach { line ->
                AmountRow(
                    name = line.name,
                    detail = "${stringResource(id = R.string.date_pay)}: ${line.paymentDate.asDisplayDate()}",
                    value = line.value
                )
            }
        }

        if (lines.paids.isNotEmpty()) {
            GroupHeader(stringResource(id = R.string.section_paids))
            lines.paids.forEach { line ->
                AmountRow(
                    name = line.name,
                    detail = "${stringResource(id = R.string.date_pay)}: ${line.date.asDisplayDate()}",
                    value = line.value
                )
            }
        }

        BalanceBlock(lines.totals)
    }
}
