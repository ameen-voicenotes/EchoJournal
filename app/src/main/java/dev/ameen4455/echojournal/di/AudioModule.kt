package dev.ameen4455.echojournal.di

import androidx.room.Room
import dev.ameen4455.echojournal.AudioPlayer
import dev.ameen4455.echojournal.AudioRecorder
import dev.ameen4455.echojournal.HomeViewModel
import dev.ameen4455.echojournal.database.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { AudioRecorder(androidContext()) }
    single { AudioPlayer(androidContext()) }
    single {
        AppDatabase.getDatabase(androidContext())
    }
}

val viewModelModule = module {
    viewModel { HomeViewModel(get(), get(), get()) }
}