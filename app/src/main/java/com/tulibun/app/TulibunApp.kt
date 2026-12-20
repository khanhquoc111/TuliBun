package com.tulibun.app

import android.app.Application
import com.tulibun.app.data.AppContainer
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TulibunApp : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialization = CompletableDeferred<Unit>()

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.reminderScheduler.createChannel()
        applicationScope.launch {
            try {
                container.categoryRepository.seedDefaultsIfNeeded()
                initialization.complete(Unit)
            } catch (error: Exception) {
                initialization.completeExceptionally(error)
            }
        }
        applicationScope.launch {
            try {
                container.reminderScheduler.ensureScheduled()
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Settings can retry scheduling when the user opens it.
            }
        }
    }

    suspend fun awaitInitialization() {
        initialization.await()
    }
}
