package co.japl.android.myapplication.finanzas.navigation

import android.view.Menu
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelNavigationTest {

    @Test
    fun when_primaryMenuItem_thenShouldPopUpToStart() {
        assertTrue(TopLevelNavigation.shouldPopUpToStart(0))
    }

    @Test
    fun when_secondaryMenuItem_thenShouldNotPopUpToStart() {
        assertFalse(TopLevelNavigation.shouldPopUpToStart(Menu.CATEGORY_SECONDARY))
    }
}
