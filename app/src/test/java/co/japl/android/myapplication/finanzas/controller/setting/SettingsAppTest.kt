package co.japl.android.myapplication.finanzas.controller.setting

import android.content.ContextWrapper
import co.com.japl.finances.iports.dtos.AccountDTO
import co.com.japl.ui.Prefs
import co.japl.android.myapplication.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.MockitoAnnotations
import co.com.japl.ui.testutil.FakeAccountPort
import co.com.japl.ui.testutil.FakePrefs

class SettingsAppTest {

    private lateinit var viewModel: SettingsAppViewModel
    private lateinit var fakePrefs: FakePrefs
    private lateinit var fakeContext: android.content.Context

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        fakePrefs = FakePrefs()
        fakeContext = ContextWrapper(null)
        // Initialize ViewModel with real fake prefs and mock context
        viewModel = SettingsAppViewModel(fakePrefs, fakeContext)
    }

    @Test
    fun `when_save_is_called_then_prefs_msg_initial_is_updated`() {
        // Arrange
        viewModel.msgInitial.value = true

        // Act
        viewModel.save()

        // Assert
        assertEquals(true, fakePrefs.msgInitial)
    }

    @Test
    fun `when_msg_initial_is_set_false_then_getter_returns_false`() {
        // Arrange
        viewModel.msgInitial.value = false

        // Act
        viewModel.save()

        // Assert
        assertEquals(false, fakePrefs.msgInitial)
    }
}