package co.japl.android.myapplication.finanzas.controller.recap

import android.content.ContextWrapper
import co.com.japl.finances.iports.dtos.RecapDTO
import co.com.japl.finances.iports.inbounds.recap.IRecapPort
import co.com.japl.finances.iports.inbounds.inputs.IAccountPort
import co.com.japl.ui.Prefs
import co.japl.android.myapplication.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.MockitoAnnotations
import co.com.japl.ui.testutil.FakeAccountPort
import co.com.japl.ui.testutil.FakePrefs

class RecapTest {

    private lateinit var viewModel: RecapViewModel
    private lateinit var fakePrefs: FakePrefs
    private lateinit var fakeAccountPort: FakeAccountPort

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        fakePrefs = FakePrefs()
        fakeAccountPort = FakeAccountPort()
        // Initialize ViewModel with fake dependencies
        viewModel = RecapViewModel(
            recapSvc = null,
            boughtCreditCard = null,
            prefs = fakePrefs,
            accountSvc = fakeAccountPort,
            creditCardSvc = null,
            transactionAnalysisSvc = null
        )
    }

    @Test
    fun `when_reload_is_called_then_loading_is_false`() {
        // Act
        viewModel.reload()

        // Assert
        assertEquals(false, viewModel.loading)
    }

    @Test
    fun `when_msg_initial_is_set_true_then_getter_returns_true`() {
        // Assert
        assertEquals(true, viewModel.msgInitial.value)
    }

    @Test
    fun `when_reload_is_called_twice_then_loading_remains_false`() {
        // Act
        viewModel.reload()
        viewModel.reload()

        // Assert
        assertEquals(false, viewModel.loading)
    }
}