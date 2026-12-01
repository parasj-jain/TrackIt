package com.paras.trackit.testutil

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.yield
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

suspend fun <T> assertEventually(
    timeoutMs: Long = 2000,
    pollIntervalMs: Long = 20,
    block: suspend () -> T
): T {
    val startTime = System.currentTimeMillis()
    var lastException: Throwable? = null
    while (System.currentTimeMillis() - startTime < timeoutMs) {
        try {
            return block()
        } catch (e: Throwable) {
            lastException = e
            yield()
            delay(pollIntervalMs)
        }
    }
    throw lastException ?: AssertionError("Condition not met within $timeoutMs ms")
}
