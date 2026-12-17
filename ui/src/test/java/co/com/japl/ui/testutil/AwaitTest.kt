package co.com.japl.ui.testutil

import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicBoolean

class AwaitTest {

    @Test
    fun when_conditionThrowsConcurrentModificationExceptionOnce_thenWaitUntilSucceeds() {
        val firstAttempt = AtomicBoolean(true)

        waitUntil(timeoutMs = 500) {
            if (firstAttempt.getAndSet(false)) {
                throw ConcurrentModificationException("transient snapshot mutation")
            }
            true
        }

        assertTrue(!firstAttempt.get())
    }

    @Test
    fun when_conditionThrowsIndexOutOfBoundsExceptionOnce_thenWaitUntilSucceeds() {
        val firstAttempt = AtomicBoolean(true)

        waitUntil(timeoutMs = 500) {
            if (firstAttempt.getAndSet(false)) {
                throw IndexOutOfBoundsException("transient index shift")
            }
            true
        }

        assertTrue(!firstAttempt.get())
    }

    @Test
    fun when_conditionThrowsNoSuchElementExceptionOnce_thenWaitUntilSucceeds() {
        val firstAttempt = AtomicBoolean(true)

        waitUntil(timeoutMs = 500) {
            if (firstAttempt.getAndSet(false)) {
                throw NoSuchElementException("transient missing element")
            }
            true
        }

        assertTrue(!firstAttempt.get())
    }

    @Test
    fun when_conditionThrowsTransientExceptionUntilTimeout_thenAssertionErrorPreservesCause() {
        val transientError = ConcurrentModificationException("persistent snapshot mutation")

        val thrown = try {
            waitUntil(timeoutMs = 100) { throw transientError }
            null
        } catch (e: AssertionError) {
            e
        }

        assertSame(transientError, thrown?.cause)
    }
}
