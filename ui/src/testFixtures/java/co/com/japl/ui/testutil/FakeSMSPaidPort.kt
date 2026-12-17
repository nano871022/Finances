package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.dtos.SMSPaidDTO
import co.com.japl.finances.iports.inbounds.paid.ISMSPaidPort
import java.time.LocalDateTime

class FakeSMSPaidPort(
    private val store: MutableList<SMSPaidDTO> = mutableListOf(),
    var failOnGetAllByCodeAccount: Boolean = false
) : ISMSPaidPort {

    var getAllByCodeAccountCalls = 0
        private set

    override fun create(dto: SMSPaidDTO): Int {
        val id = if (dto.id > 0) dto.id else nextId()
        store.add(dto.copy(id = id))
        return id
    }

    override fun update(dto: SMSPaidDTO): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    override fun delete(codeSMSPaid: Int): Boolean = store.removeIf { it.id == codeSMSPaid }

    override fun getById(codeSMSPaid: Int): SMSPaidDTO? = store.firstOrNull { it.id == codeSMSPaid }

    override fun validateMessagePattern(dto: SMSPaidDTO, numDaysRead: Int): List<EmailValidationDTO> =
        emptyList()

    override fun getAllByCodeAccount(codeAccount: Int): List<SMSPaidDTO> {
        getAllByCodeAccountCalls++
        if (failOnGetAllByCodeAccount) throw IllegalStateException("getAllByCodeAccount failed")
        return store.filter { it.codeAccount == codeAccount }.toList()
    }

    override fun getAll(): List<SMSPaidDTO> = store.toList()

    override fun hasActiveSms(): Boolean = store.any { it.active }

    override fun getSmsMessages(
        phoneNumber: String,
        pattern: String,
        numDaysRead: Int
    ): List<Triple<String, Double, LocalDateTime>> = emptyList()

    override fun getSmsMessages(pattern: String, message: String): Triple<String, Double, LocalDateTime>? = null

    override fun enable(codeSMSPaid: Int): Boolean = setActive(codeSMSPaid, true)

    override fun disable(codeSMSPaid: Int): Boolean = setActive(codeSMSPaid, false)

    override fun getSmsList(phoneNumber: String): List<String> = emptyList()

    override fun read(numDaysRead: Int) = Unit

    private fun setActive(id: Int, active: Boolean): Boolean {
        val index = store.indexOfFirst { it.id == id }
        if (index == -1) return false
        store[index] = store[index].copy(active = active)
        return true
    }

    private fun nextId(): Int = (store.maxOfOrNull { it.id } ?: 0) + 1
}
