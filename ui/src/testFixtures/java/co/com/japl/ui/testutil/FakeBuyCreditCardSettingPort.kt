package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.BuyCreditCardSettingDTO
import co.com.japl.finances.iports.inbounds.creditcard.IBuyCreditCardSettingPort

class FakeBuyCreditCardSettingPort(
    private val store: MutableList<BuyCreditCardSettingDTO> = mutableListOf()
) : IBuyCreditCardSettingPort {

    override fun get(codeBought: Int): BuyCreditCardSettingDTO? = store.firstOrNull { it.id == codeBought }

    override fun create(dto: BuyCreditCardSettingDTO): Int {
        val id = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = id))
        return id
    }

    override fun createOrUpdate(dto: BuyCreditCardSettingDTO): Int {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index >= 0) {
            store[index] = dto
            return dto.id!!
        }
        val newId = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = newId))
        return newId
    }

    override fun update(dto: BuyCreditCardSettingDTO): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    override fun delete(codeSetting: Int): Boolean =
        store.removeIf { it.id == codeSetting }
}