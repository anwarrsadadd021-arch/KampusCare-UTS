package com.kampuscare.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

/** Hasil operasi simpan (tambah/ubah). */
sealed interface SaveResult {
    data class Success(val id: Long, val isNew: Boolean) : SaveResult
    data class Invalid(val errors: ValidationErrors) : SaveResult
    object NotFound : SaveResult
    data class Failure(val message: String) : SaveResult
}

/**
 * Repository: satu-satunya pintu akses data untuk ViewModel.
 * Memusatkan validasi, aturan "waktuDibuat" dan "ID tetap saat ubah", serta akses DAO.
 *
 * [clock] disuntikkan agar waktu dapat dikontrol saat pengujian.
 */
class NoteRepository(
    private val dao: NoteDao,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {

    fun observeNotes(order: SortOrder): Flow<List<Note>> = when (order) {
        SortOrder.NEWEST -> dao.observeNewest()
        SortOrder.OLDEST -> dao.observeOldest()
    }

    fun observeCount(): Flow<Int> = dao.observeCount()

    fun observeNote(id: Long): Flow<Note?> = dao.observeById(id)

    suspend fun getNote(id: Long): Note? = dao.getById(id)

    suspend fun getNotes(order: SortOrder): List<Note> = when (order) {
        SortOrder.NEWEST -> dao.getNewest()
        SortOrder.OLDEST -> dao.getOldest()
    }

    suspend fun count(): Int = dao.count()

    /**
     * Menyimpan catatan.
     * - [editId] == null  -> INSERT; waktuDibuat diisi sekarang.
     * - [editId] != null  -> UPDATE pada record yang sama; id dan waktuDibuat dipertahankan.
     */
    suspend fun save(input: NoteInput, editId: Long? = null): SaveResult {
        val errors = NoteValidator.validate(input)
        if (errors.hasErrors) return SaveResult.Invalid(errors)

        val clean = input.trimmed()
        return try {
            if (editId == null) {
                val id = dao.insert(
                    Note(
                        judul = clean.judul,
                        kategori = clean.kategori,
                        lokasi = clean.lokasi,
                        deskripsi = clean.deskripsi,
                        waktuDibuat = clock()
                    )
                )
                SaveResult.Success(id = id, isNew = true)
            } else {
                val existing = dao.getById(editId) ?: return SaveResult.NotFound
                val rows = dao.update(
                    existing.copy(
                        judul = clean.judul,
                        kategori = clean.kategori,
                        lokasi = clean.lokasi,
                        deskripsi = clean.deskripsi
                    )
                )
                if (rows == 0) SaveResult.NotFound else SaveResult.Success(id = editId, isNew = false)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SaveResult.Failure(e.message ?: "Kesalahan tidak diketahui")
        }
    }

    /** @return true jika ada record yang terhapus. */
    suspend fun delete(id: Long): Boolean = dao.deleteById(id) > 0
}
