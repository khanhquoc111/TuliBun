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
        applicationScope.launch {
            try {
                container.categoryRepository.seedDefaultsIfNeeded()
                initialization.complete(Unit)
            } catch (error: Exception) {
                initialization.completeExceptionally(error)
            }
        }
    }

    suspend fun awaitInitialization() {
        initialization.await()
    }
}
