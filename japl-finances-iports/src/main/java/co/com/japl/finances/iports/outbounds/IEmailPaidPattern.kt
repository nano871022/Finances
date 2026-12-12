package co.com.japl.finances.iports.outbounds

import co.com.japl.finances.iports.dtos.EmailPaidDTO
import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import java.time.LocalDateTime

interface IEmailPaidPattern {

    fun validateMessagePattern(dto: EmailPaidDTO, numDaysRead: Int): List<EmailValidationDTO>

    fun getEmailList(sender: String, subject: String, numDaysRead: Int): List<Pair<String, LocalDateTime>>

    fun isEmailAccessGranted(): Boolean

    /**
     * Valida el acceso real; por defecto usa el hint local.
     */
    fun checkEmailAccess(): Boolean = isEmailAccessGranted()
}
