package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.AccountDTO
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import java.time.LocalDate

/**
 * Fake implementation of IAccountPort for app module tests.
 * Provides in-memory storage with Google Account support.
 */
class FakeAppPort(
    private val store: MutableList<AccountDTO> = mutableListOf()
) : IAccountPort {

    override fun getById(codeAccount: Int): AccountDTO? = store.firstOrNull { it.id == codeAccount }

    override fun getAll(): List<AccountDTO> = store.toList()

    override fun getAllActive(): List<AccountDTO> = store.filter { it.active }

    override fun delete(codeAccount: Int): Boolean = store.removeIf { it.id == codeAccount }

    override fun create(dto: AccountDTO): Int {
        val id = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = id))
        return id
    }

    override fun update(dto: AccountDTO): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    companion object {
        fun account(id: Int = 1, name: String = "Cuenta $id", active: Boolean = true): AccountDTO =
            AccountDTO(id = id, create = LocalDate.of(2026, 1, 1), name = name, active = active)

        /** Google Account helper for tests */
        fun googleAccount(id: Int = 1, active: Boolean = true): AccountDTO =
            account(id = id, name = "Google Account", active = active)
    }
}