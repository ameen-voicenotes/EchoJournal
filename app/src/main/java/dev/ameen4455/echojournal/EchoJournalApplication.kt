package dev.ameen4455.echojournal

import dev.ameen4455.echojournal.di.appModule
import android.app.Application
import dev.ameen4455.echojournal.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class EchoJournalApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@EchoJournalApplication)
            modules(appModule, viewModelModule)
        }
    }
}