package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.GracePeriodDTO
import co.com.japl.finances.iports.inbounds.credit.IPeriodGracePort

class FakePeriodGracePort(
    private val store: MutableList<GracePeriodDTO> = mutableListOf()
) : IPeriodGracePort {

    var failOnHasGracePeriod = false
    var failOnAdd = false
    var failOnDelete = false

    override fun add(dto: GracePeriodDTO): Boolean {
        if (failOnAdd) throw IllegalStateException("add failed")
        store.add(dto)
        return true
    }

    override fun delete(codeCredit: Int): Boolean {
        if (failOnDelete) throw IllegalStateException("delete failed")
        return store.removeIf { it.codeCredit == codeCredit.toLong() }
    }

    override fun hasGracePeriod(codeCredit: Int): Boolean {
        if (failOnHasGracePeriod) throw IllegalStateException("hasGracePeriod failed")
        return store.any { it.codeCredit == codeCredit.toLong() }
    }

    override fun get(codeCredit: Int): List<GracePeriodDTO> {
        if (failOnHasGracePeriod) throw IllegalStateException("get failed")
        return store.filter { it.codeCredit == codeCredit.toLong() }
    }
}
