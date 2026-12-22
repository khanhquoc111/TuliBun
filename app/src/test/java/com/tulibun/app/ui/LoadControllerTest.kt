package com.tulibun.app.ui

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoadControllerTest {
    @Test
    fun retryResubscribesAfterFailure() = runTest {
        val loader = LoadController()
        var calls = 0
        val result = async {
            loader.observe({ -1 }) {
                flow {
                    if (calls++ == 0) error("Test failure")
                    emit(42)
                }
            }.take(2).toList()
        }
        runCurrent()
        loader.retry()
        assertEquals(listOf(-1, 42), result.await())
        assertEquals(2, calls)
    }
}
