package com.tulibun.app

import android.app.Application
import com.tulibun.app.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TulibunApp : Application() {
    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initializationMutex = Mutex()
    private var initialized = false

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.reminderScheduler.createChannel()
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

    suspend fun initialize() {
        initializationMutex.withLock {
            if (!initialized) {
                container.categoryRepository.seedDefaultsIfNeeded()
                initialized = true
            }
        }
    }
}
