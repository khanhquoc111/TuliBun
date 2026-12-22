package com.tulibun.app.ui

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

@OptIn(ExperimentalCoroutinesApi::class)
class LoadController {
    private val attempts = MutableStateFlow(0L)

    fun retry() {
        attempts.value += 1
    }

    fun <T> observe(failure: () -> T, source: () -> Flow<T>): Flow<T> =
        attempts.flatMapLatest {
            flow { emitAll(source()) }.catch { error ->
                if (error is CancellationException) throw error
                emit(failure())
            }
        }
}
