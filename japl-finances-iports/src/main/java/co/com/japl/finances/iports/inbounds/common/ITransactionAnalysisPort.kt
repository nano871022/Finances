package co.com.japl.finances.iports.inbounds.common

interface ITransactionAnalysisPort {
    fun isLlmConfigured(): Boolean
    suspend fun analyzeAndExecute(text: String, onStatusUpdate: ((String) -> Unit)? = null): Result<String>
}
