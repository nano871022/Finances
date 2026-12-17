package co.com.japl.ui.testutil

import org.junit.Assert.assertEquals
import org.junit.Test

class FakePrefsTest {

    @Test
    fun when_llmTypeIsSet_then_getterReturnsNewValue() {
        val prefs = FakePrefs()

        prefs.llmType = "GROK"

        assertEquals("GROK", prefs.llmType)
    }

    @Test
    fun when_creditCardEmailDaysReadIsSet_then_getterReturnsNewValue() {
        val prefs = FakePrefs()

        prefs.creditCardEmailDaysRead = 15

        assertEquals(15, prefs.creditCardEmailDaysRead)
    }
}
