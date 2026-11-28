package co.japl.android.myapplication.finanzas.view.monthlycosts

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.com.japl.ui.theme.color_theme_dark_on_primary
import co.com.japl.ui.theme.color_theme_dark_orange
import co.com.japl.ui.theme.color_theme_light_on_primary
import co.com.japl.ui.theme.color_theme_light_orange
import co.com.japl.ui.theme.values.Dimensions
import co.com.japl.ui.utils.NumbersUtil
import co.japl.android.myapplication.R
import co.japl.android.myapplication.finanzas.model.monthlycosts.BalanceColor
import co.japl.android.myapplication.finanzas.model.monthlycosts.SectionTotals
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

internal const val SUMMARY_TAB = 0
internal const val QUINCENAL_TAB = 1
internal const val MONTHS_IN_YEAR = 12
internal val DISPLAY_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
internal fun MonthYearSelector(
    selectedYearMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit
) {
    val monthNames = stringArrayResource(id = R.array.Months)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Dimensions.PADDING_SHORT),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.PADDING_SHORT)
    ) {
        SelectorField(
            label = stringResource(id = R.string.month_select),
            value = monthNames[selectedYearMonth.monthValue],
            modifier = Modifier.weight(1f)
        ) { dismiss ->
            (1..MONTHS_IN_YEAR).forEach { month ->
                DropdownMenuItem(
                    text = { Text(
                        text = monthNames[month],
                        color = MaterialTheme.colorScheme.onBackground
                        ) },
                    onClick = {
                        dismiss()
                        onMonthSelected(selectedYearMonth.withMonth(month))
                    }
                )
            }
        }
        SelectorField(
            label = stringResource(id = R.string.year_select),
            value = selectedYearMonth.year.toString(),
            modifier = Modifier.weight(1f)
        ) { dismiss ->
            val years = (selectedYearMonth.year - 5)..(selectedYearMonth.year + 5)
            years.forEach { year ->
                DropdownMenuItem(
                    text = { Text(
                        text = year.toString(),
                        color = MaterialTheme.colorScheme.onBackground
                        ) },
                    onClick = {
                        dismiss()
                        onMonthSelected(selectedYearMonth.withYear(year))
                    }
                )
            }
        }
    }
}

@Composable
internal fun SelectorField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    items: @Composable (dismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(
                    text = value,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                items { expanded = false }
            }
        }
    }
}

@Composable
internal fun Section(
    title: String,
    totalLabel: String,
    total: Double,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        content()
        HorizontalDivider(modifier = Modifier.padding(top = Dimensions.PADDING_SHORT))
        TotalRow(label = totalLabel, value = total)
    }
}

@Composable
internal fun BalanceBlock(totals: SectionTotals) {
    val balanceColor = balanceColor(totals.color)

    Column(modifier = Modifier.fillMaxWidth()) {
        TotalRow(label = stringResource(id = R.string.total_in), value = totals.totalIn)
        TotalRow(label = stringResource(id = R.string.total_out), value = totals.totalOut)
        HorizontalDivider(modifier = Modifier.padding(vertical = Dimensions.PADDING_SHORT))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.balance),
                style = MaterialTheme.typography.titleMedium,
                color = balanceColor,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = NumbersUtil.COPtoString(totals.difference),
                style = MaterialTheme.typography.headlineSmall,
                color = balanceColor
            )
        }
        Text(
            text = stringResource(id = balanceMessage(totals.color)),
            style = MaterialTheme.typography.bodySmall,
            color = balanceColor
        )
    }
}

@Composable
internal fun TotalRow(label: String, value: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = NumbersUtil.COPtoString(value),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
internal fun AmountRow(name: String, detail: String, value: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = NumbersUtil.COPtoString(value),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
internal fun GroupHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun EmptyState(message: String = stringResource(id = R.string.no_data_month)) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(Dimensions.PADDING_SHORT)
    )
}

@Composable
internal fun monthYearLabel(yearMonth: YearMonth): String {
    val monthNames = stringArrayResource(id = R.array.Months)
    return "${monthNames[yearMonth.monthValue]} ${yearMonth.year}"
}

@Composable
internal fun balanceColor(color: BalanceColor): Color {
    val isDark = isSystemInDarkTheme()
    return when (color) {
        BalanceColor.GREEN ->
            if (isDark) color_theme_dark_on_primary else color_theme_light_on_primary
        BalanceColor.ORANGE ->
            if (isDark) color_theme_dark_orange else color_theme_light_orange
        BalanceColor.RED -> MaterialTheme.colorScheme.error
    }
}

internal fun balanceMessage(color: BalanceColor): Int = when (color) {
    BalanceColor.GREEN -> R.string.balance_green
    BalanceColor.ORANGE -> R.string.balance_orange
    BalanceColor.RED -> R.string.balance_red
}

internal fun LocalDate.asDisplayDate(): String = format(DISPLAY_DATE_FORMAT)
