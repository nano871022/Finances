package co.japl.finances.core.usercases.implement.monthlycosts

import co.com.japl.finances.iports.dtos.BalanceColorDTO
import co.com.japl.finances.iports.dtos.CardLineDTO
import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.CreditDTO
import co.com.japl.finances.iports.dtos.CreditLineDTO
import co.com.japl.finances.iports.dtos.IncomeLineDTO
import co.com.japl.finances.iports.dtos.InputDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsQuincenalDTO
import co.com.japl.finances.iports.dtos.MonthlyCostsSummaryDTO
import co.com.japl.finances.iports.dtos.PaidLineDTO
import co.com.japl.finances.iports.dtos.QuincenaLinesDTO
import co.com.japl.finances.iports.dtos.SectionTotalsDTO
import co.com.japl.finances.iports.inbounds.credit.ICreditPort
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort
import co.com.japl.finances.iports.inbounds.creditcard.bought.IBoughtPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.finances.iports.inbounds.inputs.IInputPort
import co.com.japl.finances.iports.inbounds.paid.IPaidPort
import co.japl.finances.core.usercases.interfaces.monthlycosts.IMonthlyCosts
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class MonthlyCostsImpl @Inject constructor(
    private val inputSvc: IInputPort,
    private val accountSvc: IAccountPort,
    private val paidSvc: IPaidPort,
    private val creditSvc: ICreditPort,
    private val creditCardSvc: ICreditCardPort,
    private val boughtCreditCardSvc: IBoughtPort? = null
) : IMonthlyCosts {

    override fun getMonthlyCosts(yearMonth: YearMonth): MonthlyCostsDTO {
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

        val summary = MonthlyCostsSummaryDTO(
            yearMonth = yearMonth,
            incomes = incomes,
            credits = credits,
            cards = cards,
            paids = paids,
            totals = totalsOf(incomes, credits, cards, paids)
        )

        val quincenal = quincenalFor(yearMonth, incomes, credits, cards, rawPaids)

        return MonthlyCostsDTO(
            summary = summary,
            quincenal = quincenal
        )
    }

    private fun creditsFor(yearMonth: YearMonth): List<CreditLineDTO> =
        creditSvc.getCreditEnable(yearMonth).orEmpty()
            .map { credit -> credit.toLine(yearMonth) }

    private fun cardsFor(yearMonth: YearMonth): List<CardLineDTO> =
        creditCardSvc.getAll().orEmpty()
            .filter { it.status }
            .mapNotNull { card -> card.toLine(yearMonth) }

    private fun rawPaidsFor(accountIds: List<Int>, yearMonth: YearMonth): List<PaidLineDTO> =
        accountIds.flatMap { accountId ->
            paidSvc.get(accountId, yearMonth).orEmpty().map { paid ->
                PaidLineDTO(
                    name = paid.itemName.trim(),
                    value = paid.itemValue,
                    date = paid.datePaid.toLocalDate()
                )
            }
        }

    private fun groupPaidsByName(paids: List<PaidLineDTO>): List<PaidLineDTO> =
        paids.groupBy { it.name }
            .map { (name, group) ->
                PaidLineDTO(
                    name = name,
                    value = group.sumOf { it.value },
                    date = group.maxOf { it.date }
                )
            }

    private fun incomeLines(input: InputDTO, yearMonth: YearMonth): List<IncomeLineDTO> {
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
        incomes: List<IncomeLineDTO>,
        credits: List<CreditLineDTO>,
        cards: List<CardLineDTO>,
        rawPaids: List<PaidLineDTO>
    ): MonthlyCostsQuincenalDTO = MonthlyCostsQuincenalDTO(
        yearMonth = yearMonth,
        quincena1 = quincenaLines(yearMonth, incomes, credits, cards, rawPaids, isFirst = true),
        quincena2 = quincenaLines(yearMonth, incomes, credits, cards, rawPaids, isFirst = false)
    )

    private fun quincenaLines(
        yearMonth: YearMonth,
        incomes: List<IncomeLineDTO>,
        credits: List<CreditLineDTO>,
        cards: List<CardLineDTO>,
        rawPaids: List<PaidLineDTO>,
        isFirst: Boolean
    ): QuincenaLinesDTO {
        val belongsToQuincena: (LocalDate) -> Boolean = { date ->
            if (isFirst) date.dayOfMonth < SECOND_QUINCENA_START_DAY else date.dayOfMonth >= SECOND_QUINCENA_START_DAY
        }
        val quincenaIncomes = incomes.filter { belongsToQuincena(yearMonth.atDay(it.day)) }
        val quincenaCredits = credits.filter { belongsToQuincena(it.paymentDate) }
        val quincenaCards = cards.filter { belongsToQuincena(it.paymentDate) }
        val quincenaPaids = groupPaidsByName(rawPaids.filter { belongsToQuincena(it.date) })

        return QuincenaLinesDTO(
            incomes = quincenaIncomes,
            credits = quincenaCredits,
            cards = quincenaCards,
            paids = quincenaPaids,
            totals = totalsOf(quincenaIncomes, quincenaCredits, quincenaCards, quincenaPaids)
        )
    }

    private fun totalsOf(
        incomes: List<IncomeLineDTO>,
        credits: List<CreditLineDTO>,
        cards: List<CardLineDTO>,
        paids: List<PaidLineDTO>
    ): SectionTotalsDTO {
        val totalIn = incomes.sumOf { it.value }
        val totalOut = credits.sumOf { it.value } + cards.sumOf { it.value } + paids.sumOf { it.value }
        val difference = totalIn - totalOut
        return SectionTotalsDTO(totalIn, totalOut, difference, BalanceColorDTO.forDifference(difference))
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

    private fun InputDTO.toLine(value: Double, day: Int, frequency: String): IncomeLineDTO =
        IncomeLineDTO(name = name, value = value, day = day, frequency = frequency)

    private fun CreditDTO.toLine(yearMonth: YearMonth): CreditLineDTO {
        val paymentDay = minOf(date.dayOfMonth, yearMonth.lengthOfMonth())
        return CreditLineDTO(
            name = name,
            value = quoteValue.toDouble(),
            paymentDate = yearMonth.atDay(paymentDay)
        )
    }

    private fun CreditCardDTO.toLine(yearMonth: YearMonth): CardLineDTO? {
        val (paymentDate, cutOffDate) = paymentDateAndCutoffFor(yearMonth) ?: return null
        val recap = boughtCreditCardSvc?.getRecap(
            this,
            cutOffDate.atTime(23, 59, 59),
            false
        )
        val valueToUse = if (boughtCreditCardSvc != null) {
            recap?.current?.totalQuote ?: 0.0
        } else {
            recap?.current?.totalQuote ?: warningValue.toDouble()
        }
        return CardLineDTO(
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
