package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.SMSCreditCard
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.inbounds.creditcard.ISMSCreditCardPort
import java.time.LocalDateTime

class FakeSMSCreditCardPort(
    private val store: MutableList<SMSCreditCard> = mutableListOf(),
    var failOnGetAllByCode: Boolean = false
) : ISMSCreditCardPort {

    var getAllByCodeCalls = 0
        private set

    override fun create(dto: SMSCreditCard): Int {
        val id = if (dto.id > 0) dto.id else nextId()
        store.add(dto.copy(id = id))
        return id
    }

    override fun update(dto: SMSCreditCard): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    override fun delete(codeSMSCreditCard: Int): Boolean = store.removeIf { it.id == codeSMSCreditCard }

    override fun getById(codeSMSCreditCard: Int): SMSCreditCard? = store.firstOrNull { it.id == codeSMSCreditCard }

    override fun validateMessagePattern(dto: SMSCreditCard, numDaysRead: Int): List<co.com.japl.finances.iports.dtos.EmailValidationDTO> =
        emptyList()

    override fun getByCreditCardAndKindInterest(
        codeCreditCard: Int,
        kind: KindInterestRateEnum
    ): List<SMSCreditCard> = store.filter { it.codeCreditCard == codeCreditCard && it.kindInterestRateEnum == kind }

    override fun getAllByCodeCreditCard(codeCreditCard: Int): List<SMSCreditCard> {
        getAllByCodeCalls++
        if (failOnGetAllByCode) throw IllegalStateException("getAllByCodeCreditCard failed")
        return store.filter { it.codeCreditCard == codeCreditCard }.toList()
    }

    override fun getAll(): List<SMSCreditCard> = store.toList()

    override fun hasActiveSms(): Boolean = store.any { it.active }

    override fun getSmsMessages(
        phoneNumber: String,
        pattern: String,
        numDaysRead: Int
    ): List<Triple<String, Double, LocalDateTime>> = emptyList()

    override fun getSmsMessages(
        pattern: String,
        sms: String
    ): Triple<String, Double, LocalDateTime>? = null

    override fun enable(codeSMSCreditCard: Int): Boolean = setActive(codeSMSCreditCard, true)

    override fun disable(codeSMSCreditCard: Int): Boolean = setActive(codeSMSCreditCard, false)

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
