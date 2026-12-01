package com.kampuscare.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kampuscare.app.data.Note
import com.kampuscare.app.data.NoteInput
import com.kampuscare.app.data.NoteRepository
import com.kampuscare.app.data.SaveResult
import com.kampuscare.app.data.ValidationErrors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** State proses simpan: diam, berjalan, tidak valid, berhasil, tidak ditemukan, atau gagal. */
sealed interface FormUiState {
    object Idle : FormUiState
    object Saving : FormUiState
    data class Invalid(val errors: ValidationErrors) : FormUiState
    data class Saved(val id: Long, val isNew: Boolean) : FormUiState
    object NotFound : FormUiState
    data class Error(val message: String) : FormUiState
}

/** State pemuatan data awal pada mode Ubah. */
sealed interface EditLoadState {
    object NotEditing : EditLoadState
    object Loading : EditLoadState
    data class Loaded(val note: Note) : EditLoadState
    object NotFound : EditLoadState
    data class Error(val message: String) : EditLoadState
}

class FormViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _formState = MutableStateFlow<FormUiState>(FormUiState.Idle)
    val formState: StateFlow<FormUiState> = _formState.asStateFlow()

    private val _editState = MutableStateFlow<EditLoadState>(EditLoadState.NotEditing)
    val editState: StateFlow<EditLoadState> = _editState.asStateFlow()

    /**
     * Penanda bahwa data awal mode Ubah sudah pernah diisikan ke field.
     * Mencegah input pengguna tertimpa nilai awal saat rotasi.
     */
    var prefillConsumed: Boolean = false

    private var loadedId: Long? = null

    fun loadForEdit(id: Long) {
        if (loadedId == id) return
        loadedId = id
        _editState.value = EditLoadState.Loading
        viewModelScope.launch {
            _editState.value = try {
                val note = repository.getNote(id)
                if (note == null) EditLoadState.NotFound else EditLoadState.Loaded(note)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                EditLoadState.Error(e.message ?: "Kesalahan tidak diketahui")
            }
        }
    }

    /**
     * Menyimpan catatan. Ketukan berulang saat proses berjalan diabaikan,
     * sehingga tidak ada record ganda.
     */
    fun save(input: NoteInput, editId: Long?) {
        if (_formState.value is FormUiState.Saving) return
        _formState.value = FormUiState.Saving
        viewModelScope.launch {
            val result = repository.save(input, editId)
            Log.d(TAG, "save(editId=$editId) -> $result")
            _formState.value = when (result) {
                is SaveResult.Success -> FormUiState.Saved(result.id, result.isNew)
                is SaveResult.Invalid -> FormUiState.Invalid(result.errors)
                SaveResult.NotFound -> FormUiState.NotFound
                is SaveResult.Failure -> FormUiState.Error(result.message)
            }
        }
    }

    private companion object {
        const val TAG = "KampusCareDb"
    }
}
