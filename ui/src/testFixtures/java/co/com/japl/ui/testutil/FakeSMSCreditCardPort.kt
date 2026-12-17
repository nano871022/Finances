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

    @Synchronized
    override fun create(dto: SMSCreditCard): Int {
        val id = if (dto.id > 0) dto.id else nextId()
        store.add(dto.copy(id = id))
        return id
    }

    @Synchronized
    override fun update(dto: SMSCreditCard): Boolean {
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    @Synchronized
    override fun delete(codeSMSCreditCard: Int): Boolean = store.removeIf { it.id == codeSMSCreditCard }

    @Synchronized
    override fun getById(codeSMSCreditCard: Int): SMSCreditCard? = store.firstOrNull { it.id == codeSMSCreditCard }

    @Synchronized
    override fun validateMessagePattern(dto: SMSCreditCard, numDaysRead: Int): List<co.com.japl.finances.iports.dtos.EmailValidationDTO> =
        emptyList()

    @Synchronized
    override fun getByCreditCardAndKindInterest(
        codeCreditCard: Int,
        kind: KindInterestRateEnum
    ): List<SMSCreditCard> = store.filter { it.codeCreditCard == codeCreditCard && it.kindInterestRateEnum == kind }

    @Synchronized
    override fun getAllByCodeCreditCard(codeCreditCard: Int): List<SMSCreditCard> {
        getAllByCodeCalls++
        if (failOnGetAllByCode) throw IllegalStateException("getAllByCodeCreditCard failed")
        return store.filter { it.codeCreditCard == codeCreditCard }.toList()
    }

    @Synchronized
    override fun getAll(): List<SMSCreditCard> = store.toList()

    @Synchronized
    override fun hasActiveSms(): Boolean = store.any { it.active }

    @Synchronized
    override fun getSmsMessages(
        phoneNumber: String,
        pattern: String,
        numDaysRead: Int
    ): List<Triple<String, Double, LocalDateTime>> = emptyList()

    @Synchronized
    override fun getSmsMessages(
        pattern: String,
        sms: String
    ): Triple<String, Double, LocalDateTime>? = null

    @Synchronized
    override fun enable(codeSMSCreditCard: Int): Boolean = setActive(codeSMSCreditCard, true)

    @Synchronized
    override fun disable(codeSMSCreditCard: Int): Boolean = setActive(codeSMSCreditCard, false)

    @Synchronized
    override fun getSmsList(phoneNumber: String): List<String> = emptyList()

    @Synchronized
    override fun read(numDaysRead: Int) = Unit

    private fun setActive(id: Int, active: Boolean): Boolean {
        val index = store.indexOfFirst { it.id == id }
        if (index == -1) return false
        store[index] = store[index].copy(active = active)
        return true
    }

    private fun nextId(): Int = (store.maxOfOrNull { it.id } ?: 0) + 1
}
