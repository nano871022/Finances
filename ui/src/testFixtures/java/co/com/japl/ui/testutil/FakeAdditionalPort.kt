package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.AdditionalCreditDTO
import co.com.japl.finances.iports.inbounds.credit.IAdditional

class FakeAdditionalPort(
    private val store: MutableList<AdditionalCreditDTO> = mutableListOf(),
    var failOnGetAdditional: Boolean = false,
    var failOnDelete: Boolean = false
) : IAdditional {

    var deleteCalls = 0
        private set

    override fun getAdditional(code: Int): List<AdditionalCreditDTO> {
        if (failOnGetAdditional) throw IllegalStateException("getAdditional failed")
        return store.filter { it.creditCode == code.toLong() }
    }

    override fun delete(code: Int): Boolean {
        deleteCalls++
        if (failOnDelete) throw IllegalStateException("delete failed")
        return store.removeIf { it.id == code }
    }
}
