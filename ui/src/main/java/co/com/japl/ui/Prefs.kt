package co.com.japl.ui

import android.content.Context
import android.content.SharedPreferences
import co.com.japl.finances.iports.dtos.LLMConfigDTO
import co.com.japl.finances.iports.enums.LLMType
import org.json.JSONArray
import org.json.JSONObject

open class Prefs(private val context: Context) {
    val PREFS_NAME = "co.japl.android.myapplication.finanzas"
    val SHARED_NAME_SIMULATOR = "shared_qcc_simulator"
    val SHARED_NAME_CREDIT_CARD_SMS_DAYS_READ = "credit_card_sms_days_read"
    val SHARED_NAME_CREDIT_CARD_EMAIL_DAYS_READ = "credit_card_email_days_read"
    val SHARED_NAME_PAID_EMAIL_DAYS_READ = "paid_email_days_read"
    val SHARED_NAME_PAID_SMS_DAYS_READ = "paid_sms_days_read"
    val SHARED_NAME_MSG_INITIAL = "msg_initial"
    val SHARED_NAME_LLM_TYPE = "llm_type"
    val SHARED_NAME_LLM_API_KEY = "llm_api_key"
    val SHARED_NAME_LLM_ENABLED = "llm_enabled"
    val SHARED_NAME_LLM_MODEL = "llm_model"
    val SHARED_NAME_LLM_GEMINI_URL = "llm_gemini_url"
    val SHARED_NAME_LLM_DEEPSEEK_URL = "llm_deepseek_url"
    val SHARED_NAME_LLM_GROK_URL = "llm_grok_url"
    val SHARED_NAME_LLM_OPENROUTER_URL = "llm_openrouter_url"
    val SHARED_NAME_LLM_MISTRAL_URL = "llm_mistral_url"
    val SHARED_NAME_LLM_CONFIGS_JSON = "llm_configs_json"
    val SHARED_NAME_AUTO_SYNC_ENABLED = "auto_sync_enabled"
    val SHARED_NAME_AUTO_SYNC_MASTER = "auto_sync_master"
    val SHARED_NAME_AUTO_SYNC_HOUR = "auto_sync_hour"
    val SHARED_NAME_LAST_SYNC_OPERATION = "last_sync_operation"
    val SHARED_NAME_LAST_SYNC_DRIVE_VERSION = "last_sync_drive_version"
    val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, 0)

    open var llmType: String
        get() = prefs.getString(SHARED_NAME_LLM_TYPE, "GEMINI") ?: "GEMINI"
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_TYPE, value).apply()

    open var llmApiKey: String
        get() = prefs.getString(SHARED_NAME_LLM_API_KEY, "") ?: ""
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_API_KEY, value).apply()

    open var llmEnabled: Boolean
        get() = prefs.getBoolean(SHARED_NAME_LLM_ENABLED, false)
        set(value) = prefs.edit().putBoolean(SHARED_NAME_LLM_ENABLED, value).apply()

    open var llmModel: String
        get() = prefs.getString(SHARED_NAME_LLM_MODEL, "") ?: ""
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_MODEL, value).apply()

    open var llmGeminiUrl: String
        get() = prefs.getString(SHARED_NAME_LLM_GEMINI_URL, "https://generativelanguage.googleapis.com/v1beta/models/") ?: "https://generativelanguage.googleapis.com/v1beta/models/"
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_GEMINI_URL, value).apply()

    open var llmDeepSeekUrl: String
        get() = prefs.getString(SHARED_NAME_LLM_DEEPSEEK_URL, "https://api.deepseek.com/v1/") ?: "https://api.deepseek.com/v1/"
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_DEEPSEEK_URL, value).apply()

    open var llmGrokUrl: String
        get() = prefs.getString(SHARED_NAME_LLM_GROK_URL, "https://api.x.ai/v1/") ?: "https://api.x.ai/v1/"
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_GROK_URL, value).apply()

    open var llmOpenRouterUrl: String
        get() = prefs.getString(SHARED_NAME_LLM_OPENROUTER_URL, "https://openrouter.ai/api/v1/") ?: "https://openrouter.ai/api/v1/"
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_OPENROUTER_URL, value).apply()

    open var llmMistralUrl: String
        get() = prefs.getString(SHARED_NAME_LLM_MISTRAL_URL, "https://api.mistral.ai/v1/") ?: "https://api.mistral.ai/v1/"
        set(value) = prefs.edit().putString(SHARED_NAME_LLM_MISTRAL_URL, value).apply()

    open fun getLLMConfigs(): List<LLMConfigDTO> {
        val jsonString = prefs.getString(SHARED_NAME_LLM_CONFIGS_JSON, null)
        if (!jsonString.isNullOrBlank()) {
            try {
                val array = JSONArray(jsonString)
                val list = mutableListOf<LLMConfigDTO>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optInt("id", i + 1)
                    val name = obj.optString("name", "Config $id")
                    val typeStr = obj.optString("type", "GEMINI")
                    val type = try { LLMType.valueOf(typeStr) } catch (e: Exception) { LLMType.GEMINI }
                    val apiKey = obj.optString("apiKey", "")
                    val isEnabled = obj.optBoolean("isEnabled", false)
                    val model = obj.optString("model", "").takeIf { it.isNotEmpty() }
                    val url = obj.optString("url", "").takeIf { it.isNotEmpty() }

                    list.add(
                        LLMConfigDTO(
                            id = id,
                            name = name,
                            type = type,
                            apiKey = apiKey,
                            isEnabled = isEnabled,
                            model = model,
                            url = url
                        )
                    )
                }
                return list
            } catch (e: Exception) {
                // Fallback
            }
        }

        // Legacy migration
        val legacyKey = llmApiKey
        val list = mutableListOf<LLMConfigDTO>()
        if (legacyKey.isNotEmpty() || llmEnabled) {
            val legacyType = try { LLMType.valueOf(llmType) } catch (e: Exception) { LLMType.GEMINI }
            val legacyUrl = when (legacyType) {
                LLMType.GEMINI -> llmGeminiUrl
                LLMType.DEEPSEEK -> llmDeepSeekUrl
                LLMType.GROK -> llmGrokUrl
                LLMType.OPENROUTER -> llmOpenRouterUrl
                LLMType.MISTRAL -> llmMistralUrl
            }
            val initialConfig = LLMConfigDTO(
                id = 1,
                name = legacyType.name,
                type = legacyType,
                apiKey = legacyKey,
                isEnabled = llmEnabled,
                model = llmModel.takeIf { it.isNotEmpty() },
                url = legacyUrl.takeIf { it.isNotEmpty() }
            )
            list.add(initialConfig)
            saveLLMConfigs(list)
        }
        return list
    }

    open fun saveLLMConfigs(configs: List<LLMConfigDTO>) {
        val array = JSONArray()
        configs.forEach { config ->
            val obj = JSONObject()
            obj.put("id", config.id)
            obj.put("name", config.name)
            obj.put("type", config.type.name)
            obj.put("apiKey", config.apiKey)
            obj.put("isEnabled", config.isEnabled)
            obj.put("model", config.model.orEmpty())
            obj.put("url", config.url.orEmpty())
            array.put(obj)
        }
        prefs.edit().putString(SHARED_NAME_LLM_CONFIGS_JSON, array.toString()).apply()

        // Sync active config to legacy fields for backward compatibility
        val active = configs.firstOrNull { it.isEnabled }
        if (active != null) {
            llmEnabled = true
            llmType = active.type.name
            llmApiKey = active.apiKey
            llmModel = active.model.orEmpty()
            when (active.type) {
                LLMType.GEMINI -> llmGeminiUrl = active.url.orEmpty().ifEmpty { "https://generativelanguage.googleapis.com/v1beta/models/" }
                LLMType.DEEPSEEK -> llmDeepSeekUrl = active.url.orEmpty().ifEmpty { "https://api.deepseek.com/v1/" }
                LLMType.GROK -> llmGrokUrl = active.url.orEmpty().ifEmpty { "https://api.x.ai/v1/" }
                LLMType.OPENROUTER -> llmOpenRouterUrl = active.url.orEmpty().ifEmpty { "https://openrouter.ai/api/v1/" }
                LLMType.MISTRAL -> llmMistralUrl = active.url.orEmpty().ifEmpty { "https://api.mistral.ai/v1/" }
            }
        } else {
            llmEnabled = false
        }
    }

    open fun getActiveLLMConfig(): LLMConfigDTO? {
        return getLLMConfigs().firstOrNull { it.isEnabled }
    }

    open var simulator: Boolean
        get() = prefs.getString(SHARED_NAME_SIMULATOR, "false").toBoolean()
        set(value) = prefs.edit().putString(SHARED_NAME_SIMULATOR, value.toString()).apply()

    open var autoSyncEnabled: Boolean
        get() = prefs.getString(SHARED_NAME_AUTO_SYNC_ENABLED, "false")?.toBoolean() ?: false
        set(value) = prefs.edit().putString(SHARED_NAME_AUTO_SYNC_ENABLED, value.toString()).apply()

    open var autoSyncMaster: Boolean
        get() = prefs.getString(SHARED_NAME_AUTO_SYNC_MASTER, "false")?.toBoolean() ?: false
        set(value) = prefs.edit().putString(SHARED_NAME_AUTO_SYNC_MASTER, value.toString()).apply()

    open var autoSyncHour: Int
        get() = (prefs.getString(SHARED_NAME_AUTO_SYNC_HOUR, "2")?.toIntOrNull() ?: 2).coerceIn(0, 23)
        set(value) = prefs.edit()
            .putString(SHARED_NAME_AUTO_SYNC_HOUR, value.coerceIn(0, 23).toString())
            .apply()

    open var lastSyncOperation: String
        get() = prefs.getString(SHARED_NAME_LAST_SYNC_OPERATION, "") ?: ""
        set(value) = prefs.edit().putString(SHARED_NAME_LAST_SYNC_OPERATION, value).apply()

    open var lastSyncDriveVersion: String
        get() = prefs.getString(SHARED_NAME_LAST_SYNC_DRIVE_VERSION, "") ?: ""
        set(value) = prefs.edit().putString(SHARED_NAME_LAST_SYNC_DRIVE_VERSION, value).apply()

    open fun saveLastSync(operation: String, driveVersion: String) {
        prefs.edit()
            .putString(SHARED_NAME_LAST_SYNC_OPERATION, operation)
            .putString(SHARED_NAME_LAST_SYNC_DRIVE_VERSION, driveVersion)
            .apply()
    }

    open var creditCardSMSDaysRead: Int
        get() = prefs.getString(SHARED_NAME_CREDIT_CARD_SMS_DAYS_READ, "7")?.toInt() ?: 7
        set(value) = prefs.edit().putString(SHARED_NAME_CREDIT_CARD_SMS_DAYS_READ, value.toString()).apply()

    open var creditCardEmailDaysRead: Int
        get() = prefs.getString(SHARED_NAME_CREDIT_CARD_EMAIL_DAYS_READ, "7")?.toInt() ?: 7
        set(value) = prefs.edit().putString(SHARED_NAME_CREDIT_CARD_EMAIL_DAYS_READ, value.toString()).apply()

    open var paidSMSDaysRead: Int
        get() = prefs.getString(SHARED_NAME_PAID_SMS_DAYS_READ, "7")?.toInt() ?: 7
        set(value) = prefs.edit().putString(SHARED_NAME_PAID_SMS_DAYS_READ, value.toString()).apply()

    open var paidEmailDaysRead: Int
        get() = prefs.getString(SHARED_NAME_PAID_EMAIL_DAYS_READ, "7")?.toInt() ?: 7
        set(value) = prefs.edit().putString(SHARED_NAME_PAID_EMAIL_DAYS_READ, value.toString()).apply()

    open var msgInitial: Boolean
        get() = prefs.getString(SHARED_NAME_MSG_INITIAL, "true")?.toBoolean() ?: true
        set(value) = prefs.edit().putString(SHARED_NAME_MSG_INITIAL, value.toString()).apply()

}
