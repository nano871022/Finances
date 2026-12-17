package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.AdditionalCreditDTO
import co.com.japl.finances.iports.outbounds.IAdditionalPort

class FakeAdditionalFormPort(
    private val store: MutableList<AdditionalCreditDTO> = mutableListOf(),
    var failOnCreate: Boolean = false,
    var failOnUpdate: Boolean = false,
    var failOnGet: Boolean = false
) : IAdditionalPort {

    var createCalls = 0
        private set
    var updateCalls = 0
        private set
    var getCalls = 0
        private set
    var lastSaved: AdditionalCreditDTO? = null
        private set

    override fun getAdditional(code: Int): List<AdditionalCreditDTO> =
        store.filter { it.creditCode == code.toLong() }

    override fun delete(code: Int): Boolean = store.removeIf { it.id == code }

    override fun create(dto: AdditionalCreditDTO): Boolean {
        createCalls++
        if (failOnCreate) throw IllegalStateException("create failed")
        lastSaved = dto
        val nextId = if (dto.id > 0) dto.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(dto.copy(id = nextId))
        return true
    }

    override fun update(dto: AdditionalCreditDTO): Boolean {
        updateCalls++
        if (failOnUpdate) throw IllegalStateException("update failed")
        lastSaved = dto
        val index = store.indexOfFirst { it.id == dto.id }
        if (index < 0) return false
        store[index] = dto
        return true
    }

    override fun get(id: Int): AdditionalCreditDTO? {
        getCalls++
        if (failOnGet) throw IllegalStateException("get failed")
        return store.firstOrNull { it.id == id }
    }
}

