package com.kampuscare.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kampuscare.app.data.Note
import com.kampuscare.app.data.NoteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Found(val note: Note) : DetailUiState
    object NotFound : DetailUiState
    data class Error(val message: String) : DetailUiState
}

/** Kejadian sekali pakai (tidak diputar ulang saat rotasi). */
sealed interface DetailEvent {
    object Deleted : DetailEvent
    object DeleteFailed : DetailEvent
}

class DetailViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private val _events = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    private var observeJob: Job? = null
    private var currentId: Long? = null
    private var deleted = false
    private var deleting = false

    /** Mengamati satu catatan berdasarkan ID; otomatis diperbarui setelah Ubah. */
    fun load(id: Long) {
        if (currentId == id && observeJob?.isActive == true) return
        currentId = id
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observeNote(id)
                .catch { _state.value = DetailUiState.Error(it.message ?: "Kesalahan tidak diketahui") }
                .collect { note ->
                    if (deleted) return@collect
                    _state.value = if (note == null) DetailUiState.NotFound else DetailUiState.Found(note)
                }
        }
    }

    fun delete() {
        val id = currentId ?: return
        if (deleting) return
        deleting = true
        viewModelScope.launch {
            try {
                if (repository.delete(id)) {
                    deleted = true
                    Log.d(TAG, "Catatan id=$id dihapus")
                    _events.send(DetailEvent.Deleted)
                } else {
                    _events.send(DetailEvent.DeleteFailed)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gagal menghapus id=$id", e)
                _events.send(DetailEvent.DeleteFailed)
            } finally {
                deleting = false
            }
        }
    }

    private companion object {
        const val TAG = "KampusCareDb"
    }
}
