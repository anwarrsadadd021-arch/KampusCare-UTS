package com.kampuscare.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kampuscare.app.data.Note
import com.kampuscare.app.data.NoteRepository
import com.kampuscare.app.data.SettingsRepository
import com.kampuscare.app.data.SortOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/** State layar daftar: memuat, kosong, gagal, atau berhasil. */
sealed interface ListUiState {
    object Loading : ListUiState
    object Empty : ListUiState
    data class Success(val notes: List<Note>) : ListUiState
    data class Error(val message: String) : ListUiState
}

/**
 * ViewModel yang dipakai bersama oleh Beranda, Daftar, dan Pengaturan
 * (dibatasi pada MainActivity). Data berasal dari Room melalui Flow,
 * sehingga daftar otomatis diperbarui setelah simpan/ubah/hapus.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val repository: NoteRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _sortOrder = MutableStateFlow(settings.getSortOrder())
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _reload = MutableStateFlow(0)

    val listState: StateFlow<ListUiState> = combine(_sortOrder, _reload) { order, _ -> order }
        .flatMapLatest { order ->
            repository.observeNotes(order)
                .map<List<Note>, ListUiState> { notes ->
                    if (notes.isEmpty()) ListUiState.Empty else ListUiState.Success(notes)
                }
                .onStart { emit(ListUiState.Loading) }
                .catch { emit(ListUiState.Error(it.message ?: "Kesalahan tidak diketahui")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListUiState.Loading)

    /** Jumlah catatan dari database; null saat belum termuat atau gagal dibaca. */
    val noteCount: StateFlow<Int?> = repository.observeCount()
        .map<Int, Int?> { it }
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setSortOrder(order: SortOrder) {
        settings.setSortOrder(order)
        _sortOrder.value = order
    }

    fun reload() {
        _reload.value = _reload.value + 1
    }
}
