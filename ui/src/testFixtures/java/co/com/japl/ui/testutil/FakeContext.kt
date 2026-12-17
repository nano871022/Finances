package co.com.japl.ui.testutil

import android.content.ContextWrapper

/**
 * Minimal Context for JVM tests. Android stub methods return default values when
 * unitTests.isReturnDefaultValues is enabled in the module under test.
 */
class FakeContext : ContextWrapper(null)
