package co.com.japl.ui.testutil

fun waitUntil(timeoutMs: Long = 5_000, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    var lastTransientError: Throwable? = null
    while (System.currentTimeMillis() < deadline) {
        try {
            if (condition()) return
        } catch (e: ConcurrentModificationException) {
            lastTransientError = e
        } catch (e: IndexOutOfBoundsException) {
            lastTransientError = e
        } catch (e: NoSuchElementException) {
            lastTransientError = e
        }
        Thread.sleep(10)
    }
    throw AssertionError("Condition not met within ${timeoutMs}ms", lastTransientError)
}
