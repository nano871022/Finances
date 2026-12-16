package co.com.japl.module.creditcard.controllers.emailcreditcard.list

import co.com.japl.finances.iports.dtos.EmailCreditCardDTO
import co.com.japl.finances.iports.dtos.EmailValidationDTO
import co.com.japl.finances.iports.enums.KindInterestRateEnum
import co.com.japl.finances.iports.exceptions.EmailConsentRequiredException
import co.com.japl.finances.iports.inbounds.creditcard.IEmailCreditCardPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class EmailListCreditCardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_reloadCalled_thenLoadIsOnAtStart() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)))
        val gate = CountDownLatch(1)
        fake.gate = gate
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.load.value = false

        try {
            viewModel.reload()
            assertTrue(viewModel.load.value)
        } finally {
            gate.countDown()
        }
        waitUntil { !viewModel.load.value }
    }

    @Test
    fun when_reloadCalled_thenListHasItems() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1), dto(2)))
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { viewModel.list.size == 2 }
        assertEquals(listOf(1, 2), viewModel.list.map { it.id })
    }

    @Test
    fun when_reloadCalled_thenLoadIsOff() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1), dto(2)))
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadCalledWithNullService_thenLoadIsTurnedOff() {
        val viewModel = EmailListCreditCardViewModel(null, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadCalledWithNullService_thenListIsEmpty() {
        val viewModel = EmailListCreditCardViewModel(null, null)
        viewModel.list.add(dto(1))

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertTrue(viewModel.list.isEmpty())
    }

    @Test
    fun when_reloadThrows_thenLoadIsTurnedOff() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)), failOnGetAll = true)
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadThrows_thenListKeepsPreviousItems() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)))
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 1 }
        fake.failOnGetAll = true

        viewModel.reload()

        waitUntil { fake.getAllCalls == 2 && !viewModel.load.value }
        assertEquals(listOf(1), viewModel.list.map { it.id })
    }

    @Test
    fun when_deleteSucceeds_thenReloadsFromCore() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1), dto(2)))
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 2 }

        viewModel.delete(1)

        waitUntil { fake.getAllCalls == 2 && viewModel.list.size == 1 }
        assertEquals(listOf(2), viewModel.list.map { it.id })
    }

    @Test
    fun when_activateSucceeds_thenReloadsFromCore() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1, active = false)))
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 1 }

        viewModel.activate(1, true)

        waitUntil { fake.getAllCalls == 2 && viewModel.list.size == 1 && viewModel.list.first().active }
        assertTrue(viewModel.list.single().active)
    }

    @Test
    fun when_cloneSucceeds_thenReloadsFromCore() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1)))
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 1 }

        viewModel.clone(1)

        waitUntil { fake.getAllCalls == 2 && viewModel.list.size == 2 }
        assertEquals(listOf(1, 2), viewModel.list.map { it.id })
    }

    @Test
    fun when_deleteFails_thenDoesNotReload() {
        val fake = FakeEmailCreditCardPort(mutableListOf(dto(1), dto(2)))
        val viewModel = EmailListCreditCardViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 2 }

        viewModel.delete(99)

        waitUntil { fake.deleteCalls == 1 }
        assertEquals(1, fake.getAllCalls)
    }

    @Test
    fun when_validateAccessRequiresConsent_thenConsentStateIsExposed() {
        val fake = FakeEmailCreditCardPort(
            mutableListOf(),
            consentException = EmailConsentRequiredException(null)
        )
        val viewModel = EmailListCreditCardViewModel(fake, null)

        viewModel.validateAccess()

        waitUntil { viewModel.consentRequired.value }
        assertTrue(viewModel.consentRequired.value)
    }

    private fun dto(id: Int, active: Boolean = true) = EmailCreditCardDTO(
        id = id,
        sender = "sender@test.com",
        subjectPattern = "subject",
        bodyPattern = "body",
        kindInterestRateEnum = KindInterestRateEnum.CREDIT_CARD,
        codeCreditCard = 1,
        nameCreditCard = "Bank",
        active = active
    )

    private class FakeEmailCreditCardPort(
        private val store: MutableList<EmailCreditCardDTO>,
        private val consentException: EmailConsentRequiredException? = null,
        var failOnGetAll: Boolean = false
    ) : IEmailCreditCardPort {

        var getAllCalls = 0
            private set
        var deleteCalls = 0
            private set
        var gate: CountDownLatch? = null

        override fun validateMessagePattern(dto: EmailCreditCardDTO, numDaysRead: Int): List<EmailValidationDTO> =
            emptyList()

        override fun create(dto: EmailCreditCardDTO): Int = 0

        override fun update(dto: EmailCreditCardDTO): Boolean = true

        override fun getById(id: Int): EmailCreditCardDTO? = store.firstOrNull { it.id == id }

        override fun getAll(): List<EmailCreditCardDTO> {
            getAllCalls++
            gate?.await(5, TimeUnit.SECONDS)
            if (failOnGetAll) throw IllegalStateException("boom")
            return store.toList()
        }

        override fun activate(id: Int, active: Boolean): Boolean {
            val index = store.indexOfFirst { it.id == id }
            if (index == -1) return false
            store[index] = store[index].copy(active = active)
            return true
        }

        override fun delete(id: Int): Boolean {
            deleteCalls++
            return store.removeIf { it.id == id }
        }

        override fun clone(id: Int): Boolean {
            val original = store.firstOrNull { it.id == id } ?: return false
            val nextId = (store.maxOfOrNull { it.id } ?: 0) + 1
            store.add(original.copy(id = nextId))
            return true
        }

        override fun getEmailList(sender: String, subject: String, numDaysRead: Int): List<String> = emptyList()

        override fun read(numDaysRead: Int) = Unit

        override fun isEmailAccessGranted(): Boolean = true

        override fun checkEmailAccess(): Boolean {
            consentException?.let { throw it }
            return true
        }

        override fun hasActiveEmail(): Boolean = true
    }
}
