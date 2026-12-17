package co.com.japl.module.paid.controllers.sms.list

import co.com.japl.finances.iports.dtos.SMSPaidDTO
import co.com.japl.ui.testutil.FakeAccountPort
import co.com.japl.ui.testutil.FakeSMSPaidPort
import co.com.japl.ui.testutil.MainDispatcherRule
import co.com.japl.ui.testutil.waitUntil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SmsPaidListIntegrationTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun when_executeWithGoogleAccountSms_thenListsAllSms() {
        val viewModel = viewModel(
            FakeSMSPaidPort(mutableListOf(sms(1), sms(2))),
            FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1)))
        )

        viewModel.execute()

        waitUntil { viewModel.flatSms().size == 2 }
        assertEquals(setOf(1, 2), viewModel.flatSms().map { it.id }.toSet())
    }

    @Test
    fun when_executeWithGoogleAccountSms_thenAccountNameIsResolved() {
        val viewModel = viewModel(
            FakeSMSPaidPort(mutableListOf(sms(1))),
            FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1)))
        )

        viewModel.execute()

        waitUntil { viewModel.flatSms().size == 1 }
        assertEquals("Google Account", viewModel.flatSms().single().nameAccount)
    }

    @Test
    fun when_executeWithGoogleAccountSms_thenLoadingStops() {
        val viewModel = viewModel(
            FakeSMSPaidPort(mutableListOf(sms(1))),
            FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1)))
        )

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_executeWithNullService_thenLoadingStops() {
        val viewModel = SmsViewModel(
            svc = null,
            accountSvc = FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1))),
            navController = null
        )

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_executeWithNullAccountService_thenLoadingStops() {
        val viewModel = SmsViewModel(
            svc = FakeSMSPaidPort(mutableListOf(sms(1))),
            accountSvc = null,
            navController = null
        )

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_executeFails_thenLoadingStops() {
        val viewModel = viewModel(
            FakeSMSPaidPort(mutableListOf(sms(1)), failOnGetAllByCodeAccount = true),
            FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1)))
        )

        viewModel.execute()

        waitUntil { !viewModel.load.value }
        assertFalse(viewModel.load.value)
    }

    @Test
    fun when_deleteSucceeds_thenSmsIsRemovedAfterReload() {
        val fake = FakeSMSPaidPort(mutableListOf(sms(1), sms(2)))
        val viewModel = viewModel(fake, FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1))))
        viewModel.execute()
        waitUntil { viewModel.flatSms().size == 2 }

        viewModel.delete(1)
        waitUntil { fake.getById(1) == null }
        viewModel.execute()

        waitUntil { viewModel.flatSms().size == 1 }
        assertEquals(listOf(2), viewModel.flatSms().map { it.id })
    }

    @Test
    fun when_deleteSucceeds_thenReloadIsRequested() {
        val fake = FakeSMSPaidPort(mutableListOf(sms(1)))
        val viewModel = viewModel(fake, FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1))))
        viewModel.execute()
        waitUntil { !viewModel.load.value }

        viewModel.delete(1)

        waitUntil { viewModel.load.value }
        assertTrue(viewModel.load.value)
    }

    @Test
    fun when_enableSucceeds_thenSmsBecomesActiveInPort() {
        val fake = FakeSMSPaidPort(mutableListOf(sms(1, active = false)))
        val viewModel = viewModel(fake, FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1))))

        viewModel.enabled(1)

        waitUntil { fake.getById(1)?.active == true }
        assertTrue(fake.getById(1)!!.active)
    }

    @Test
    fun when_duplicateSucceeds_thenSmsIsCopiedInPort() {
        val fake = FakeSMSPaidPort(mutableListOf(sms(1)))
        val viewModel = viewModel(fake, FakeAccountPort(mutableListOf(FakeAccountPort.googleAccount(1))))

        viewModel.duplicate(1)

        waitUntil { fake.getAll().size == 2 }
        assertEquals(2, fake.getAll().size)
    }

    private fun viewModel(svc: FakeSMSPaidPort, accountSvc: FakeAccountPort) =
        SmsViewModel(svc = svc, accountSvc = accountSvc, navController = null)

    private fun SmsViewModel.flatSms() = list.flatMap { it.values.flatten() }

    private fun sms(id: Int, active: Boolean = true) = SMSPaidDTO(
        id = id,
        phoneNumber = "300000000$id",
        codeAccount = 1,
        nameAccount = "",
        pattern = "pattern",
        active = active
    )
}
