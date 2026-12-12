package co.japl.finances.core.usercases.interfaces.paid

import co.com.japl.finances.iports.dtos.EmailPaidDTO
import co.com.japl.finances.iports.dtos.EmailValidationDTO
import java.time.LocalDateTime

interface IEmailPaid {
    fun create(dto: EmailPaidDTO): Int
    fun update(dto: EmailPaidDTO): Boolean
    fun getById(id: Int): EmailPaidDTO?
    fun getAll(): List<EmailPaidDTO>
    fun delete(id: Int): Boolean
    fun activate(id: Int, active: Boolean): Boolean
    fun clone(id: Int): Boolean
    fun validateMessagePattern(dto: EmailPaidDTO, numDaysRead: Int): List<EmailValidationDTO>
    fun getEmailList(sender: String, subject: String, numDaysRead: Int): List<Pair<String, LocalDateTime>>

    fun read(numDaysRead: Int)
    fun isEmailAccessGranted(): Boolean

    fun checkEmailAccess(): Boolean = isEmailAccessGranted()

    fun hasActiveEmail(): Boolean
}
