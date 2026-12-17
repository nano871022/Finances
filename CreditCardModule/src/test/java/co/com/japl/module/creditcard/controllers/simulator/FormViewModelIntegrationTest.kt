package co.com.japl.module.creditcard.controllers.simulator

import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.ui.testutil.FakeSimulatorCreditVariablePort
import co.com.japl.ui.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class FormViewModelIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun fakeSimulator_whenCalculate_thenReturnsCalculatedDto() {
        val fakePort = FakeSimulatorCreditVariablePort()

        val dto = SimulatorCreditDTO(
            code = 0,
            name = "Test",
            value = BigDecimal("1000"),
            periods = 12,
            tax = 1.0,
            kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE,
            isCreditVariable = true,
            interestValue = null,
            capitalValue = null,
            quoteValue = null
        )

        val result = fakePort.calculate(dto)

        assertTrue(fakePort.calculateCalls == 1)
        assertEquals(BigDecimal("1000"), result.capitalValue)
    }

    @Test
    fun fakeSimulator_whenGetList_thenReturnsStoredItems() {
        val stored = SimulatorCreditDTO(
            code = 1,
            name = "Saved",
            value = BigDecimal("500"),
            periods = 6,
            tax = 1.5,
            kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE,
            isCreditVariable = true,
            interestValue = null,
            capitalValue = null,
            quoteValue = null
        )
        val fakePort = FakeSimulatorCreditVariablePort(mutableListOf(stored))

        val list = fakePort.getList()

        assertEquals(1, list.size)
        assertEquals("Saved", list.first().name)
    }
}
