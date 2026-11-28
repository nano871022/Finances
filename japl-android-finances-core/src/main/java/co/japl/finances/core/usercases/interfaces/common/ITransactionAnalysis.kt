package co.japl.finances.core.usercases.interfaces.common

interface ITransactionAnalysis {
    fun isLlmConfigured(): Boolean
    suspend fun analyzeAndExecute(text: String, onStatusUpdate: ((String) -> Unit)? = null): Result<String>
}
