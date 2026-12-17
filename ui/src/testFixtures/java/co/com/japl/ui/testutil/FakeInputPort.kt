package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.InputDTO
import co.com.japl.finances.iports.inbounds.inputs.IInputPort
import java.math.BigDecimal
import java.time.YearMonth

class FakeInputPort(
    private val store: MutableList<InputDTO> = mutableListOf()
) : IInputPort {

    override fun getInputs(accountCode: Int): List<InputDTO> = store.filter { it.accountCode == accountCode }.toList()

    override fun deleteRecord(id: Int): Boolean = store.removeIf { it.id == id }

    override fun updateValue(id: Int, value: Double): Boolean {
        val index = store.indexOfFirst { it.id == id }
        if (index == -1) return false
        store[index] = store[index].copy(value = BigDecimal.valueOf(value))
        return true
    }

    override fun getById(id: Int): InputDTO? = store.firstOrNull { it.id == id }

    override fun create(input: InputDTO): Boolean {
        val id = if (input.id > 0) input.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(input.copy(id = id))
        return true
    }

    override fun update(input: InputDTO): Boolean {
        val index = store.indexOfFirst { it.id == input.id }
        if (index == -1) return false
        store[index] = input
        return true
    }

    override fun getTotalInputs(codeAccount: Int, period: YearMonth): Double =
        store.filter { it.accountCode == codeAccount }.sumOf { it.value.toDouble() }
}
