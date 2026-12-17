package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.ExtraValueAmortizationDTO
import co.com.japl.finances.iports.inbounds.credit.IExtraValueAmortizationCreditPort
import java.time.LocalDate

class FakeExtraValueAmortizationCreditPort(
    private val store: MutableList<ExtraValueAmortizationDTO> = mutableListOf(),
    var failOnGetAll: Boolean = false,
    var failOnSave: Boolean = false
) : IExtraValueAmortizationCreditPort {

    var saveCalls = 0
        private set
    var extraValueCalls = 0
        private set

    override fun getAll(id: Int): List<ExtraValueAmortizationDTO> {
        extraValueCalls++
        if (failOnGetAll) throw IllegalStateException("getAll failed")
        return store.filter { it.code == id }
    }

    override fun save(id: Int, numQuotes: Long, value: Double): Int {
        saveCalls++
        if (failOnSave) throw IllegalStateException("save failed")
        val nextId = (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(
            ExtraValueAmortizationDTO(
                id = nextId,
                code = id,
                numQuote = numQuotes,
                value = value,
                create = LocalDate.of(2026, 1, 1)
            )
        )
        return nextId
    }
}

