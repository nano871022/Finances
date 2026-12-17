package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.PaidDTO
import co.com.japl.finances.iports.dtos.PaidRecapDTO
import co.com.japl.finances.iports.inbounds.paid.IPaidPort
import java.time.YearMonth

class FakePaidPort(
    private val store: MutableList<PaidDTO> = mutableListOf()
) : IPaidPort {

    var recap: PaidRecapDTO? = null
    var graph: List<Pair<String, Double>> = emptyList()

    override fun get(codeAccount: Int, period: YearMonth): List<PaidDTO> = store.filter { it.account == codeAccount }.toList()

    override fun getRecap(codeAccount: Int, period: YearMonth): PaidRecapDTO? = recap

    override fun getListGraph(codeAccount: Int, period: YearMonth): List<Pair<String, Double>> = graph

    override fun get(codePaid: Int): PaidDTO? = store.firstOrNull { it.id == codePaid }

    override fun create(paid: PaidDTO): Int {
        val id = if (paid.id > 0) paid.id else (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(paid.copy(id = id))
        return id
    }

    override fun update(paid: PaidDTO): Boolean {
        val index = store.indexOfFirst { it.id == paid.id }
        if (index == -1) return false
        store[index] = paid
        return true
    }

    override fun delete(id: Int): Boolean = store.removeIf { it.id == id }

    override fun endRecurrent(id: Int): Boolean = true

    override fun copy(id: Int): Boolean {
        val item = store.firstOrNull { it.id == id } ?: return false
        val newId = (store.maxOfOrNull { it.id } ?: 0) + 1
        store.add(item.copy(id = newId))
        return true
    }
}
