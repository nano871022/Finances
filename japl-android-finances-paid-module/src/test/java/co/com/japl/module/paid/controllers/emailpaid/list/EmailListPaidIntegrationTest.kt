package co.com.japl.module.paid.controllers.emailpaid.list

import co.com.japl.finances.iports.dtos.EmailPaidDTO
import co.com.japl.module.paid.controllers.emailpaid.form.EmailPaidViewModel
import co.com.japl.ui.testutil.FakeAccountPort
import co.com.japl.ui.testutil.FakeEmailPaidPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EmailListPaidIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_reloadWithEmails_thenListShowsAllEmails() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1), email(2)))
        val viewModel = EmailListPaidViewModel(fake, null)

        viewModel.reload()

        waitUntil { viewModel.list.size == 2 }
        assertEquals(listOf(1, 2), viewModel.list.map { it.id })
    }

    @Test
    fun when_reloadWithEmails_thenLoadingStops() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1)))
        val viewModel = EmailListPaidViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadFails_thenLoadingStops() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1)), failOnGetAll = true)
        val viewModel = EmailListPaidViewModel(fake, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_reloadWithNullService_thenLoadingStops() {
        val viewModel = EmailListPaidViewModel(null, null)

        viewModel.reload()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_createFromFormSucceeds_thenListShowsNewEmail() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1), email(2)))
        val accounts = FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1)))
        val form = EmailPaidViewModel(
            codeEmailPaid = null,
            svc = fake,
            accountSvc = accounts,
            navController = null
        )
        form.account.value = Pair(1, "Google Account")
        form.sender.value = "new@bank.com"
        form.subjectPattern.value = "Payment"
        form.bodyPattern.value = "Body"
        val list = EmailListPaidViewModel(fake, null)

        form.save()
        waitUntil { fake.createCalls == 1 }
        list.reload()

        waitUntil { list.list.size == 3 }
        assertTrue(list.list.any { it.sender == "new@bank.com" })
    }

    @Test
    fun when_deleteSucceeds_thenDeletedEmailIsRemovedFromList() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1), email(2)))
        val viewModel = EmailListPaidViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 2 }

        viewModel.delete(1)

        waitUntil { viewModel.list.size == 1 }
        assertEquals(listOf(2), viewModel.list.map { it.id })
    }

    @Test
    fun when_activateSucceeds_thenEmailIsActiveInList() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1, active = false)))
        val viewModel = EmailListPaidViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 1 }

        viewModel.activate(1, true)

        waitUntil { viewModel.list.single().active }
        assertTrue(viewModel.list.single().active)
    }

    @Test
    fun when_cloneSucceeds_thenDuplicatedEmailIsListed() {
        val fake = FakeEmailPaidPort(mutableListOf(email(1)))
        val viewModel = EmailListPaidViewModel(fake, null)
        viewModel.reload()
        waitUntil { viewModel.list.size == 1 }

        viewModel.clone(1)

        waitUntil { viewModel.list.size == 2 }
        assertEquals(2, viewModel.list.size)
    }

    private fun email(id: Int, active: Boolean = true) = EmailPaidDTO(
        id = id,
        sender = "sender$id@test.com",
        subjectPattern = "subject",
        bodyPattern = "body",
        codeAccount = 1,
        nameAccount = "Google Account",
        active = active
    )
}
