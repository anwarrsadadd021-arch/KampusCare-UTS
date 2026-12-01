package com.kampuscare.app

import android.app.Application
import com.kampuscare.app.data.AppDatabase
import com.kampuscare.app.data.NoteRepository
import com.kampuscare.app.data.SettingsRepository
import com.kampuscare.app.viewmodel.AppViewModelFactory

/** Application: pemegang tunggal database, repository, dan factory ViewModel. */
class KampusCareApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.build(this) }
    val repository: NoteRepository by lazy { NoteRepository(database.noteDao()) }
    val settings: SettingsRepository by lazy { SettingsRepository(this) }
    val viewModelFactory: AppViewModelFactory by lazy { AppViewModelFactory(repository, settings) }
}
