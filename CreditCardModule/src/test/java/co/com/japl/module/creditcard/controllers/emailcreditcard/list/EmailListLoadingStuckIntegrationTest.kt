package co.com.japl.module.creditcard.controllers.emailcreditcard.list

import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.ui.testutil.FakeEmailCreditCardPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EmailListLoadingStuckIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_reloadWithEmails_thenListShowsAllEmails() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1), dto(2)))
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { viewModel.list.size == 2 }
        assertEquals(listOf(1, 2), viewModel.list.map { it.id })
    }

    @Test
    fun when_reloadWithEmails_thenLoadingStops() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)))
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadWithEmptyData_thenLoadingStops() {
        val viewModel = EmailListCreditCardViewModel(FakeEmailCreditCardPort(), null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadFails_thenLoadingStops() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)), failOnGetAll = true)
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadFails_thenListIsEmpty() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)), failOnGetAll = true)
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_serviceIsNull_thenLoadingStops() {
        val viewModel = EmailListCreditCardViewModel(null, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_serviceIsNull_thenListIsEmpty() {
        val viewModel = EmailListCreditCardViewModel(null, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_deleteSucceeds_thenDeletedEmailIsRemovedFromList() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1), dto(2)))
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 2 }

        viewModel.delete(1)

        waitUntil { viewModel.list.size == 1 }
        assertEquals(listOf(2), viewModel.list.map { it.id })
    }

    private fun dto(id: Int, active: Boolean = true) = EmailCreditCardDTO(
        id = id,
        sender = "sender$id@test.com",
        subjectPattern = "subject",
        bodyPattern = "body",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        codeCreditCard = 1,
        nameCreditCard = "Bank",
        active = active
    )
}
