package co.com.japl.ui.testutil

import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class FakeEmailCreditCardPort(
    private val store: MutableList<EmailCreditCardDTO> = mutableListOf(),
    var failOnGetAll: Boolean = false,
    var failOnDelete: Boolean = false,
    var consentException: EmailConsentRequiredException? = null,
    var accessGranted: Boolean = true
) : IEmailCreditCardPort {

    var getAllCalls = 0
        private set
    var createCalls = 0
        private set
    var updateCalls = 0
        private set
    var deleteCalls = 0
        private set
    var gate: CountDownLatch? = null

    override fun validateMessagePattern(dto: EmailCreditCardDTO, numDaysRead: Int): List<EmailValidationDTO> =
        emptyList()

    override fun create(dto: EmailCreditCardDTO): Int {
        createCalls++
        val id = if (dto.id > 0) dto.id else nextId()
        store.add(dto.copy(id = id))
        return id
    }

    override fun update(dto: EmailCreditCardDTO): Boolean {
        updateCalls++
        val index = store.indexOfFirst { it.id == dto.id }
        if (index == -1) return false
        store[index] = dto
        return true
    }

    override fun getById(id: Int): EmailCreditCardDTO? = store.firstOrNull { it.id == id }

    override fun getAll(): List<EmailCreditCardDTO> {
        getAllCalls++
        gate?.await(5, TimeUnit.SECONDS)
        if (failOnGetAll) throw IllegalStateException("getAll failed")
        return store.toList()
    }

    override fun activate(id: Int, active: Boolean): Boolean {
        val index = store.indexOfFirst { it.id == id }
        if (index == -1) return false
        store[index] = store[index].copy(active = active)
        return true
    }

    override fun delete(id: Int): Boolean {
        deleteCalls++
        if (failOnDelete) throw IllegalStateException("delete failed")
        return store.removeIf { it.id == id }
    }

    override fun clone(id: Int): Boolean {
        val original = store.firstOrNull { it.id == id } ?: return false
        store.add(original.copy(id = nextId()))
        return true
    }

    override fun getEmailList(sender: String, subject: String, numDaysRead: Int): List<String> = emptyList()

    override fun read(numDaysRead: Int) = Unit

    override fun isEmailAccessGranted(): Boolean = accessGranted

    override fun checkEmailAccess(): Boolean {
        consentException?.let { throw it }
        return accessGranted
    }

    override fun hasActiveEmail(): Boolean = store.any { it.active }

    private fun nextId(): Int = (store.maxOfOrNull { it.id } ?: 0) + 1
}
