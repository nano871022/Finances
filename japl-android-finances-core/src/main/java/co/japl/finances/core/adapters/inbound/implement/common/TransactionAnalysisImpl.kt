package co.japl.finances.core.adapters.inbound.implement.common

import co.com.japl.finances.iports.inbounds.common.ITransactionAnalysisPort
import co.japl.finances.core.usercases.interfaces.common.ITransactionAnalysis
import javax.inject.Inject

class TransactionAnalysisImpl @Inject constructor(
    private val useCase: ITransactionAnalysis
) : ITransactionAnalysisPort {

    override fun isLlmConfigured(): Boolean {
        return useCase.isLlmConfigured()
    }

    override suspend fun analyzeAndExecute(text: String, onStatusUpdate: ((String) -> Unit)?): Result<String> {
        return useCase.analyzeAndExecute(text, onStatusUpdate)
    }
}
