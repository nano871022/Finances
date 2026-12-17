package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.finances.iports.inbounds.credit.ISimulatorCreditFixPort
import java.math.BigDecimal

class FakeSimulatorCreditFixPort(
    private val store: MutableList<SimulatorCreditDTO> = mutableListOf(),
    var failOnCalculate: Boolean = false,
    var failOnGetList: Boolean = false,
    var failOnSave: Boolean = false
) : ISimulatorCreditFixPort {

    var calculateCalls = 0
        private set
    var saveCalls = 0
        private set
    var lastSimulation: SimulatorCreditDTO? = null
        private set
    var saveResult: Long = 1L

    override fun calculate(dto: SimulatorCreditDTO): SimulatorCreditDTO {
        calculateCalls++
        if (failOnCalculate) throw IllegalStateException("calculate failed")
        return dto.copy(
            capitalValue = dto.value,
            interestValue = dto.value.multiply(BigDecimal("0.01")),
            quoteValue = BigDecimal("100.00")
        )
    }

    override fun save(dto: SimulatorCreditDTO, cache: Boolean): Long {
        saveCalls++
        if (failOnSave) throw IllegalStateException("save failed")
        val id = if (dto.code > 0) dto.code.toLong() else saveResult
        store.removeIf { it.code == id.toInt() }
        store.add(dto.copy(code = id.toInt()))
        return id
    }

    override fun update(dto: SimulatorCreditDTO, cache: Boolean): Boolean {
        val index = store.indexOfFirst { it.code == dto.code }
        if (index < 0) return false
        store[index] = dto
        return true
    }

    override fun setSimulation(dto: SimulatorCreditDTO): Boolean {
        lastSimulation = dto
        return true
    }

    override fun getList(): List<SimulatorCreditDTO> {
        if (failOnGetList) throw IllegalStateException("getList failed")
        return store.toList()
    }
}
