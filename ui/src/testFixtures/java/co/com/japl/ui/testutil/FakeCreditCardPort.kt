package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardPort

class FakeCreditCardPort(
    private val store: MutableList<CreditCardDTO> = mutableListOf()
) : ICreditCardPort {

    override fun getCreditCard(codeCreditCard: Int): CreditCardDTO? = store.firstOrNull { it.id == codeCreditCard }

    override fun getAll(): List<CreditCardDTO> = store.toList()

    override fun delete(id: Int): Boolean = store.removeIf { it.id == id }

    override fun create(dto: CreditCardDTO): Int {
        val id = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = id))
        return id
    }

    override fun update(dto: CreditCardDTO): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }
}
