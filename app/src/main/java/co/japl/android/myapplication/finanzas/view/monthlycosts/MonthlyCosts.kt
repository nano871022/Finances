package co.japl.android.myapplication.finanzas.view.monthlycosts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import co.com.japl.ui.components.OnResumeEffect
import co.com.japl.ui.theme.values.Dimensions
import co.japl.android.myapplication.R
import co.japl.android.myapplication.finanzas.controller.monthlycosts.MonthlyCostsViewModel
import co.japl.android.myapplication.finanzas.model.monthlycosts.MonthlyCostsUiState
import java.time.YearMonth

@Composable
fun MonthlyCosts(model: MonthlyCostsViewModel = viewModel()) {
    OnResumeEffect { model.load() }

    MonthlyCostsScreen(
        state = model.uiState,
        selectedYearMonth = model.selectedYearMonth,
        onMonthSelected = { yearMonth ->
            model.selectedYearMonth = yearMonth
            model.load()
        }
    )
}

@Composable
internal fun MonthlyCostsScreen(
    state: MonthlyCostsUiState?,
    selectedYearMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    initialTab: Int = SUMMARY_TAB
) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    val showQuincenal = state?.showQuincenalTab == true

    LaunchedEffect(showQuincenal) {
        if (!showQuincenal) selectedTab = SUMMARY_TAB
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(id = R.string.monthly_costs_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(
                start = Dimensions.PADDING_SHORT,
                end = Dimensions.PADDING_SHORT,
                top = Dimensions.PADDING_SHORT
            )
        )

        MonthYearSelector(
            selectedYearMonth = selectedYearMonth,
            onMonthSelected = onMonthSelected
        )

        HorizontalDivider(modifier = Modifier.fillMaxWidth())

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == SUMMARY_TAB,
                onClick = { selectedTab = SUMMARY_TAB },
                text = { Text(
                    text = stringResource(id = R.string.tab_summary),
                    color = MaterialTheme.colorScheme.onBackground
                    ) }
            )
            Tab(
                selected = selectedTab == QUINCENAL_TAB,
                enabled = true,
                onClick = { selectedTab = QUINCENAL_TAB },
                text = { Text(
                    text = stringResource(id = R.string.tab_quincenal),
                    color = MaterialTheme.colorScheme.onBackground
                    ) }
            )
        }

        HorizontalDivider(modifier = Modifier.fillMaxWidth())

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Dimensions.PADDING_SHORT),
            verticalArrangement = Arrangement.spacedBy(Dimensions.PADDING_SHORT)
        ) {
            when (selectedTab) {
                SUMMARY_TAB -> SummaryContent(state?.summary)
                else -> QuincenalContent(state?.quincenal)
            }
        }
    }
}
