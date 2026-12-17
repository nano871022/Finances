package co.com.japl.module.creditcard.controllers.smscreditcard.list

import co.com.japl.finances.iports.dtos.CreditCardDTO
import co.com.japl.finances.iports.dtos.SMSCreditCard
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.ui.testutil.FakeCreditCardPort
import co.com.japl.ui.testutil.FakeSMSCreditCardPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDateTime

class SmsCreditCardIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_executeWithSmsAndCards_thenListsAllSms() {
        val viewModel = viewModel(FakeSMSCreditCardPort(mutableListOf(sms(1), sms(2))))

        viewModel.execute()

        waitUntil { viewModel.flatSms().size == 2 }
        assertEquals(setOf(1, 2), viewModel.flatSms().map { it.id }.toSet())
    }

    @Test
    fun when_executeWithSmsAndCards_thenLoadingStops() {
        val viewModel = viewModel(FakeSMSCreditCardPort(mutableListOf(sms(1))))

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_executeWithNullService_thenLoadingStops() {
        val viewModel = SmsCreditCardViewModel(null, creditCardPort(), null)

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_executeWithNullService_thenListIsEmpty() {
        val viewModel = SmsCreditCardViewModel(null, creditCardPort(), null)

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_executeFails_thenLoadingStops() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1)), failOnGetAllByCode = true)
        val viewModel = viewModel(fake)

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_deleteSucceeds_thenSmsIsRemovedAfterReload() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1), sms(2)))
        val viewModel = viewModel(fake)
        viewModel.execute()
        waitUntil { viewModel.flatSms().size == 2 }

        viewModel.delete(1)
        waitUntil { fake.getById(1) == null }
        viewModel.execute()

        waitUntil { viewModel.flatSms().size == 1 }
        assertEquals(listOf(2), viewModel.flatSms().map { it.id })
    }

    @Test
    fun when_enabled_thenSmsBecomesActiveInPort() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1, active = false)))
        val viewModel = viewModel(fake)

        viewModel.enabled(1)

        waitUntil { fake.getById(1)?.active == true }
        assertTrue(fake.getById(1)!!.active)
    }

    @Test
    fun when_disabled_thenSmsBecomesInactiveInPort() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1, active = true)))
        val viewModel = viewModel(fake)

        viewModel.disabled(1)

        waitUntil { fake.getById(1)?.active == false }
        assertFalse(fake.getById(1)!!.active)
    }

    @Test
    fun when_duplicateSucceeds_thenSmsIsCopiedInPort() {
        val fake = FakeSMSCreditCardPort(mutableListOf(sms(1)))
        val viewModel = viewModel(fake)

        viewModel.duplicate(1)

        waitUntil { fake.getAll().size == 2 }
        assertEquals(2, fake.getAll().size)
    }

    private fun viewModel(smsPort: FakeSMSCreditCardPort) =
        SmsCreditCardViewModel(smsPort, creditCardPort(), null)

    private fun SmsCreditCardViewModel.flatSms() = list.flatMap { it.values.flatten() }

    private fun creditCardPort() = FakeCreditCardPort(
        mutableListOf(
            CreditCardDTO(
                id = 1,
                name = "Visa",
                maxQuotes = 1,
                cutOffDay = 1,
                warningValue = BigDecimal.ZERO,
                create = LocalDateTime.of(2026, 1, 1, 0, 0),
                status = true,
                interest1Quote = false,
                interest1NotQuote = false
            )
        )
    )

    private fun sms(id: Int, active: Boolean = true) = SMSCreditCard(
        id = id,
        phoneNumber = "300000000$id",
        codeCreditCard = 1,
        nameCreditCard = "Visa",
        pattern = "pattern",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        active = active
    )
}
