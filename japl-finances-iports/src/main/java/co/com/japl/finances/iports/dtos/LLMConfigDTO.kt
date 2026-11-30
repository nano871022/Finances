package co.com.japl.finances.iports.dtos

import co.com.japl.finances.iports.enums.LLMType

data class LLMConfigDTO(
    val id: Int = 0,
    val name: String = "",
    val type: LLMType,
    val apiKey: String,
    val isEnabled: Boolean = true,
    val model: String? = null,
    val url: String? = null
)
