package co.com.japl.module.credit.controllers.simulator

import androidx.lifecycle.SavedStateHandle
import co.com.japl.finances.iports.dtos.SimulatorCreditDTO
import co.com.japl.finances.iports.enums.KindOfTaxEnum
import co.com.japl.finances.iports.inbounds.creditcard.ISimulatorCreditVariablePort
import co.com.japl.ui.testutil.FakeContext
import co.com.japl.ui.testutil.FakeSimulatorCreditFixPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class SimulatorIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_listViewModelIsCreated_thenListsFixedAndVariableSimulators() {
        val fix = FakeSimulatorCreditFixPort(mutableListOf(simulator(1)))
        val variable = FakeSimulatorVariablePort(mutableListOf(simulator(2)))
        val viewModel = SimulatorListViewModel(FakeContext(), variable, fix, null)

        waitUntil { viewModel.list.size == 2 }
        assertEquals(setOf(1, 2), viewModel.list.map { it.code }.toSet())
    }

    @Test
    fun when_listViewModelHasNullServices_thenProgressStops() {
        val viewModel = SimulatorListViewModel(FakeContext(), null, null, null)

        waitUntil { !viewModel.progres.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_listViewModelServiceFails_thenProgressStops() {
        val fix = FakeSimulatorCreditFixPort(mutableListOf(simulator(1))).apply { failOnGetList = true }
        val viewModel = SimulatorListViewModel(FakeContext(), null, fix, null)

        waitUntil { !viewModel.progres.value }
        assertFalse(viewModel.progres.value)
    }

    @Test
    fun when_fixViewModelCalculates_thenStateCalculationIsShown() {
        val viewModel = fixViewModel(FakeSimulatorCreditFixPort())

        viewModel.calculate()

        waitUntil { viewModel.stateCalculation.value }
        assertTrue(viewModel.stateCalculation.value)
    }

    @Test
    fun when_fixViewModelHasNullService_thenCalculationIsNotShown() {
        val viewModel = fixViewModel(null)

        viewModel.calculate()

        assertFalse(viewModel.stateCalculation.value)
    }

    @Test
    fun when_fixViewModelServiceFails_thenCalculationIsNotShown() {
        val fake = FakeSimulatorCreditFixPort().apply { failOnCalculate = true }
        val viewModel = fixViewModel(fake)

        viewModel.calculate()

        waitUntil { fake.calculateCalls == 1 }
        assertFalse(viewModel.stateCalculation.value)
    }

    @Test
    fun when_fixViewModelSavesValidForm_thenSimulatorCodeIsUpdated() {
        val fake = FakeSimulatorCreditFixPort()
        val viewModel = fixViewModel(fake)
        viewModel.name.onValueChange("Simulacion")
        viewModel.creditValue.onValueChange(BigDecimal("100000"))
        viewModel.creditRate.onValueChange(1.5)
        viewModel.month.onValueChange(12)

        viewModel.save()

        waitUntil { viewModel.simulator.value.code == 1 }
        assertEquals(1, viewModel.simulator.value.code)
    }

    @Test
    fun when_listItemReceivesDto_thenItemIsExposed() {
        val viewModel = SimulatorListItemViewModel(FakeContext(), simulator(9), null, null)

        assertEquals(9, viewModel.item.value?.code)
    }

    @Test
    fun when_listItemHasNoDto_thenItemIsNull() {
        val viewModel = SimulatorListItemViewModel(FakeContext(), null, null, null)

        assertNull(viewModel.item.value)
    }

    private fun fixViewModel(svc: FakeSimulatorCreditFixPort?) = SimulatorFixViewModel(
        context = null,
        simuladorSvc = svc,
        savedStateHandler = SavedStateHandle(),
        navigator = null
    )

    private fun simulator(code: Int) = SimulatorCreditDTO(
        code = code,
        name = "Simulador $code",
        value = BigDecimal("100000"),
        periods = 12,
        tax = 1.5,
        kindOfTax = KindOfTaxEnum.ANUAL_EFFECTIVE
    )

    private class FakeSimulatorVariablePort(
        private val items: MutableList<SimulatorCreditDTO>
    ) : ISimulatorCreditVariablePort {
        override fun calculate(dto: SimulatorCreditDTO): SimulatorCreditDTO = dto
        override fun save(dto: SimulatorCreditDTO, cache: Boolean): Long = 0
        override fun update(dto: SimulatorCreditDTO, cache: Boolean): Boolean = false
        override fun setSimulation(dto: SimulatorCreditDTO): Boolean = true
        override fun getList(): List<SimulatorCreditDTO> = items.toList()
    }
}
