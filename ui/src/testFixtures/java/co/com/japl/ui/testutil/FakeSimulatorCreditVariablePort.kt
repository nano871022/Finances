package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.finances.iports.inbounds.creditcard.ISimulatorCreditVariablePort
import java.math.BigDecimal

class FakeSimulatorCreditVariablePort(
    private val store: MutableList<SimulatorCreditDTO> = mutableListOf(),
    var failOnCalculate: Boolean = false,
    var failOnGetList: Boolean = false
) : ISimulatorCreditVariablePort {

    var calculateCalls = 0
        private set
    var getListCalls = 0
        private set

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
        val id = if (dto.code > 0) dto.code.toLong() else System.currentTimeMillis().toLong()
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
        // No-op in fake
        return true
    }

    override fun getList(): List<SimulatorCreditDTO> {
        getListCalls++
        if (failOnGetList) throw IllegalStateException("getList failed")
        return store.toList()
    }
}
