package co.com.japl.finances.iports.exceptions

import android.content.Intent

class EmailConsentRequiredException(
    val consentIntent: Intent?,
    message: String? = "Google requiere autorización para acceder a Gmail"
) : Exception(message)