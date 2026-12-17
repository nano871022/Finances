package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.CreditCardSettingDTO
import co.com.japl.finances.iports.inbounds.creditcard.ICreditCardSettingPort

class FakeCreditCardSettingPort(
    private val store: MutableList<CreditCardSettingDTO> = mutableListOf()
) : ICreditCardSettingPort {

    override fun getAll(codeCreditCard: Int): List<CreditCardSettingDTO> =
        store.filter { it.codeCreditCard == codeCreditCard }

    override fun get(codeCreditCard: Int, codeCreditCardSetting: Int): CreditCardSettingDTO? =
        store.firstOrNull { it.id == codeCreditCardSetting && it.codeCreditCard == codeCreditCard }

    override fun delete(codeCreditCard: Int, codeCreditCardSetting: Int): Boolean =
        store.removeIf { it.id == codeCreditCardSetting && it.codeCreditCard == codeCreditCard }

    override fun update(dto: CreditCardSettingDTO): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    override fun create(dto: CreditCardSettingDTO): Int {
        val id = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = id))
        return id
    }
}
