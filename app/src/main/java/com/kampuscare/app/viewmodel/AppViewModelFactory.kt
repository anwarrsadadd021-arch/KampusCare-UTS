package com.kampuscare.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kampuscare.app.data.NoteRepository
import com.kampuscare.app.data.SettingsRepository

/** Factory sederhana (tanpa library DI) untuk membuat ViewModel beserta dependensinya. */
class AppViewModelFactory(
    private val repository: NoteRepository,
    private val settings: SettingsRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(NotesViewModel::class.java) ->
            NotesViewModel(repository, settings) as T
        modelClass.isAssignableFrom(DetailViewModel::class.java) ->
            DetailViewModel(repository) as T
        modelClass.isAssignableFrom(FormViewModel::class.java) ->
            FormViewModel(repository) as T
        else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
    }
}
