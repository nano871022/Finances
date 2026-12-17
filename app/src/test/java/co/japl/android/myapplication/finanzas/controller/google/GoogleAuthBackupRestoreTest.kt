package co.japl.android.myapplication.finanzas.controller.google

import android.content.ContextWrapper
import co.com.japl.ui.testutil.FakeGoogleDriveService
import co.com.japl.ui.testutil.FakeGoogleSignInService
import co.com.japl.ui.testutil.FakePrefs
import co.com.japl.ui.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.MockitoAnnotations

class GoogleAuthBackupRestoreTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: GoogleAuthBackupRestoreViewModel
    private lateinit var fakePrefs: FakePrefs
    private lateinit var fakeSignInService: FakeGoogleSignInService
    private lateinit var fakeDriveService: FakeGoogleDriveService
    private lateinit var fakeContext: android.content.Context

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        fakePrefs = FakePrefs()
        fakeSignInService = FakeGoogleSignInService()
        fakeDriveService = FakeGoogleDriveService()
        fakeContext = ContextWrapper(null)
        viewModel = GoogleAuthBackupRestoreViewModel(
            activity = fakeContext as? android.app.Activity,
            loginSvc = fakeSignInService,
            driveSvc = fakeDriveService,
            prefs = fakePrefs
        )
        waitUntil { !viewModel.isProcessing.value }
    }

    @Test
    fun `when_validation_is_called_then_processes_check_result`() {
        assertEquals("Powered by Google LogIn", viewModel.loginValue.value)
    }

    @Test
    fun `when_logout_is_called_then_is_processing_is_false_and_is_logged_is_false`() {
        viewModel.logout()
        waitUntil { !viewModel.isProcessing.value }

        assertEquals(false, viewModel.isProcessing.value)
        assertEquals(false, viewModel.isLogged.value)
    }

    @Test
    fun `when_backup_is_called_then_is_processing_is_false`() {
        viewModel.backup()
        waitUntil { !viewModel.isProcessing.value }

        assertEquals(false, viewModel.isProcessing.value)
    }

    @Test
    fun `when_restore_is_called_then_is_processing_is_false`() {
        viewModel.restore()
        waitUntil { !viewModel.isProcessing.value }

        assertEquals(false, viewModel.isProcessing.value)
    }

    private fun waitUntil(timeoutMs: Long = 2000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10)
        }
    }
}
