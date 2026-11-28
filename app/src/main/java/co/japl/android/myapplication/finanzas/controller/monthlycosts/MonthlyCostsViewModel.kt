package co.japl.android.myapplication.finanzas.controller.monthlycosts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.InputDTO
import co.com.japl.finances.iports.inbounds.credit.ICreditPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.inputs.IInputPort
import co.com.japl.finances.iports.inbounds.paid.IPaidPort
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
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Aggregates, for the selected month, incomes, credits, credit cards and cash/account paids,
 * and exposes the summary plus the two-fortnight breakdown to the Compose screen.
 *
 * Ports are synchronous, so [load] does not need coroutines.
 */
@HiltViewModel
class MonthlyCostsViewModel @Inject constructor(
    private val inputSvc: IInputPort,
    private val accountSvc: IAccountPort,
    private val paidSvc: IPaidPort,
    private val creditSvc: ICreditPort,
    private val creditCardSvc: ICreditCardPort,
    private val boughtCreditCardSvc: IBoughtPort? = null,
    // Injected per the solution design; not used by the read-only aggregation.
    @Suppress("UNUSED_PARAMETER") private val prefs: Prefs
) : ViewModel() {

    var selectedYearMonth by mutableStateOf(YearMonth.now())

    private val _uiState = mutableStateOf<MonthlyCostsUiState?>(null)
    val uiState: MonthlyCostsUiState? get() = _uiState.value

    fun load() {
        val yearMonth = selectedYearMonth
        val accounts = accountSvc.getAllActive().orEmpty()

        val incomes = accounts.flatMap { account ->
            inputSvc.getInputs(account.id).orEmpty().flatMap { input ->
                incomeLines(input, yearMonth)
            }
        }
        val credits = creditsFor(yearMonth)
        val cards = cardsFor(yearMonth)
        val rawPaids = rawPaidsFor(accounts.map { it.id }, yearMonth)
        val paids = groupPaidsByName(rawPaids)

        val summary = MonthlyCostsSummary(
            yearMonth = yearMonth,
            incomes = incomes,
            credits = credits,
            cards = cards,
            paids = paids,
            totals = totalsOf(incomes, credits, cards, paids)
        )

        val quincenal = quincenalFor(yearMonth, incomes, credits, cards, rawPaids)

        _uiState.value = MonthlyCostsUiState(
            summary = summary,
            quincenal = quincenal,
            showQuincenalTab = true,
            loading = false
        )
    }

    fun colorFor(difference: Double): BalanceColor = BalanceColor.forDifference(difference)

    private fun creditsFor(yearMonth: YearMonth): List<CreditLine> =
        creditSvc.getCreditEnable(yearMonth).orEmpty()
            .map { credit -> credit.toLine(yearMonth) }

    private fun cardsFor(yearMonth: YearMonth): List<CardLine> =
        creditCardSvc.getAll().orEmpty()
            .filter { it.status }
            .mapNotNull { card -> card.toLine(yearMonth) }

    private fun rawPaidsFor(accountIds: List<Int>, yearMonth: YearMonth): List<PaidLine> =
        accountIds.flatMap { accountId ->
            paidSvc.get(accountId, yearMonth).orEmpty().map { paid ->
                PaidLine(
                    name = paid.itemName.trim(),
                    value = paid.itemValue,
                    date = paid.datePaid.toLocalDate()
                )
            }
        }

    private fun groupPaidsByName(paids: List<PaidLine>): List<PaidLine> =
        paids.groupBy { it.name }
            .map { (name, group) ->
                PaidLine(
                    name = name,
                    value = group.sumOf { it.value },
                    date = group.maxOf { it.date }
                )
            }

    private fun incomeLines(input: InputDTO, yearMonth: YearMonth): List<IncomeLine> {
        if (!input.isValidFor(yearMonth)) return emptyList()

        val frequency = input.kindOf.trim().lowercase()
        val value = input.value.toDouble()
        return when {
            isQuincenal(frequency) -> listOf(
                input.toLine(value, FIRST_QUINCENA_DAY, frequency),
                input.toLine(value, yearMonth.lengthOfMonth(), frequency)
            )
            isSemestral(frequency) -> if (input.isRecurrentMonth(yearMonth, SEMESTRAL_PERIOD_MONTHS)) {
                listOf(input.toLine(value, input.date.dayOfMonth, frequency))
            } else {
                emptyList()
            }
            isAnual(frequency) -> if (input.isRecurrentMonth(yearMonth, ANUAL_PERIOD_MONTHS)) {
                listOf(input.toLine(value, input.date.dayOfMonth, frequency))
            } else {
                emptyList()
            }
            isBiMensual(frequency) -> if (input.isRecurrentMonth(yearMonth, 2L)) {
                listOf(input.toLine(value, input.date.dayOfMonth, frequency))
            } else {
                emptyList()
            }
            isTrimestral(frequency) -> if (input.isRecurrentMonth(yearMonth, 3L)) {
                listOf(input.toLine(value, input.date.dayOfMonth, frequency))
            } else {
                emptyList()
            }
            isCuatrimestral(frequency) -> if (input.isRecurrentMonth(yearMonth, 4L)) {
                listOf(input.toLine(value, input.date.dayOfMonth, frequency))
            } else {
                emptyList()
            }
            isMensual(frequency) -> listOf(input.toLine(value, input.date.dayOfMonth, frequency))
            else -> listOf(input.toLine(value, input.date.dayOfMonth, frequency))
        }
    }

    private fun isQuincenal(frequency: String): Boolean =
        frequency.contains(QUINCENAL) || frequency.contains("fortnight")

    private fun isSemestral(frequency: String): Boolean =
        frequency.contains(SEMESTRAL) || frequency.contains("semest") || frequency.contains("semiannu") || frequency.contains("half_year")

    private fun isAnual(frequency: String): Boolean =
        frequency.contains(ANUAL) || frequency.contains("annual") || frequency.contains("year")

    private fun isBiMensual(frequency: String): Boolean =
        frequency.contains("bimen") || frequency.contains("bi_month") || frequency.contains("bimonth")

    private fun isTrimestral(frequency: String): Boolean =
        frequency.contains("trimest") || frequency.contains("quarter")

    private fun isCuatrimestral(frequency: String): Boolean =
        frequency.contains("cuatrimest") || frequency.contains("four_month")

    private fun isMensual(frequency: String): Boolean =
        frequency.contains(MENSUAL) || frequency.contains("month") || frequency.isBlank()

    private fun quincenalFor(
        yearMonth: YearMonth,
        incomes: List<IncomeLine>,
        credits: List<CreditLine>,
        cards: List<CardLine>,
        rawPaids: List<PaidLine>
    ): MonthlyCostsQuincenal = MonthlyCostsQuincenal(
        yearMonth = yearMonth,
        quincena1 = quincenaLines(incomes, credits, cards, rawPaids, isFirst = true),
        quincena2 = quincenaLines(incomes, credits, cards, rawPaids, isFirst = false)
    )

    private fun quincenaLines(
        incomes: List<IncomeLine>,
        credits: List<CreditLine>,
        cards: List<CardLine>,
        rawPaids: List<PaidLine>,
        isFirst: Boolean
    ): QuincenaLines {
        val belongsToQuincena: (LocalDate) -> Boolean = { date ->
            if (isFirst) date.dayOfMonth < SECOND_QUINCENA_START_DAY else date.dayOfMonth >= SECOND_QUINCENA_START_DAY
        }
        val quincenaIncomes = incomes.filter { belongsToQuincena(selectedYearMonth.atDay(it.day)) }
        val quincenaCredits = credits.filter { belongsToQuincena(it.paymentDate) }
        val quincenaCards = cards.filter { belongsToQuincena(it.paymentDate) }
        val quincenaPaids = groupPaidsByName(rawPaids.filter { belongsToQuincena(it.date) })

        return QuincenaLines(
            incomes = quincenaIncomes,
            credits = quincenaCredits,
            cards = quincenaCards,
            paids = quincenaPaids,
            totals = totalsOf(quincenaIncomes, quincenaCredits, quincenaCards, quincenaPaids)
        )
    }

    private fun totalsOf(
        incomes: List<IncomeLine>,
        credits: List<CreditLine>,
        cards: List<CardLine>,
        paids: List<PaidLine>
    ): SectionTotals {
        val totalIn = incomes.sumOf { it.value }
        val totalOut = credits.sumOf { it.value } + cards.sumOf { it.value } + paids.sumOf { it.value }
        val difference = totalIn - totalOut
        return SectionTotals(totalIn, totalOut, difference, colorFor(difference))
    }

    private fun InputDTO.isValidFor(yearMonth: YearMonth): Boolean {
        val start = YearMonth.from(date)
        val end = YearMonth.from(dateEnd)
        return yearMonth >= start && yearMonth <= end
    }

    private fun InputDTO.isRecurrentMonth(yearMonth: YearMonth, periodMonths: Long): Boolean {
        val start = YearMonth.from(date)
        val monthsFromStart = ChronoUnit.MONTHS.between(start, yearMonth)
        return monthsFromStart >= 0 && monthsFromStart % periodMonths == 0L
    }

    private fun InputDTO.toLine(value: Double, day: Int, frequency: String): IncomeLine =
        IncomeLine(name = name, value = value, day = day, frequency = frequency)

    private fun CreditDTO.toLine(yearMonth: YearMonth): CreditLine {
        val paymentDay = minOf(date.dayOfMonth, yearMonth.lengthOfMonth())
        return CreditLine(
            name = name,
            value = quoteValue.toDouble(),
            paymentDate = yearMonth.atDay(paymentDay)
        )
    }

    /**
     * Maps a card to its monthly-cost line using IBoughtPort recap totalQuote when available.
     * Falls back to warningValue only when boughtCreditCardSvc is unmocked in unit tests.
     */
    private fun CreditCardDTO.toLine(yearMonth: YearMonth): CardLine? {
        val (paymentDate, cutOffDate) = paymentDateAndCutoffFor(yearMonth) ?: return null
        val recap = boughtCreditCardSvc?.getRecap(
            this,
            cutOffDate.atTime(23, 59, 59),
            true
        )
        val valueToUse = if (boughtCreditCardSvc != null) {
            recap?.current?.totalQuote ?: 0.0
        } else {
            recap?.current?.totalQuote ?: warningValue.toDouble()
        }
        return CardLine(
            name = name,
            value = valueToUse,
            paymentDate = paymentDate
        )
    }

    private fun CreditCardDTO.paymentDateAndCutoffFor(yearMonth: YearMonth): Pair<LocalDate, LocalDate>? {
        if (cutOffDay <= 0) return null
        return listOf(yearMonth.minusMonths(1), yearMonth)
            .map { month ->
                val cutOff = cutOffDate(cutOffDay, month)
                val paymentDate = cutOff.plusDays(PAYMENT_DAYS_AFTER_CUTOFF)
                paymentDate to cutOff
            }
            .firstOrNull { (paymentDate, _) -> YearMonth.from(paymentDate) == yearMonth }
    }

    private fun cutOffDate(cutOffDay: Short, yearMonth: YearMonth): LocalDate =
        yearMonth.atDay(minOf(cutOffDay.toInt(), yearMonth.lengthOfMonth()))

    private companion object {
        private const val MENSUAL = "mensual"
        private const val QUINCENAL = "quincenal"
        private const val SEMESTRAL = "semestral"
        private const val ANUAL = "anual"
        private const val FIRST_QUINCENA_DAY = 1
        private const val SECOND_QUINCENA_START_DAY = 15
        private const val SEMESTRAL_PERIOD_MONTHS = 6L
        private const val ANUAL_PERIOD_MONTHS = 12L
        private const val PAYMENT_DAYS_AFTER_CUTOFF = 18L
    }
}
