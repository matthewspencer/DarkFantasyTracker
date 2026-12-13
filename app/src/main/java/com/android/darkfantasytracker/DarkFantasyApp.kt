package com.android.darkfantasytracker

import android.app.Application
import com.android.darkfantasytracker.core.di.databaseModule
import com.android.darkfantasytracker.core.di.repositoryModule
import com.android.darkfantasytracker.core.di.useCaseModule
import com.android.darkfantasytracker.core.di.viewModelModule
import com.android.darkfantasytracker.core.worker.StepWorkerScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class DarkFantasyApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@DarkFantasyApp)
            modules(
                databaseModule,
                repositoryModule,
                useCaseModule,
                viewModelModule
            )
        }

        StepWorkerScheduler.schedulePeriodicSync(this)
    }
}
