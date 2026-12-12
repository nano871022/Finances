package co.com.japl.finances.iports.inbounds.common

import java.time.LocalDateTime
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException

interface IEmailRead {
    fun getEmails(sender: String, subject: String, numDaysRead: Int): List<Pair<String, LocalDateTime>>
    fun isEmailAccessGranted(): Boolean
    /**
     * Validación real contra la API de Gmail.
     * Devuelve `true` si la API respondió correctamente.
     * Devuelve `false` si no hay cuenta o falló la red/IO.
     * Lanza `EmailConsentRequiredException` si Google exige consentimiento.
     */
    fun checkEmailAccess(): Boolean
}