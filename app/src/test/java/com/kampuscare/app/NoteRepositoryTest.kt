package com.kampuscare.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kampuscare.app.data.AppDatabase
import com.kampuscare.app.data.NoteInput
import com.kampuscare.app.data.NoteRepository
import com.kampuscare.app.data.SaveResult
import com.kampuscare.app.data.SortOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Uji Repository + Room (database SQLite in-memory) pada JVM via Robolectric.
 * Nama uji memuat ID skenario dari soal (U01–U09, U15).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NoteRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: NoteRepository
    private var now = 1_000L

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = NoteRepository(db.noteDao()) { now }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun valid(
        judul: String = "Lampu mati di lab",
        kategori: String = "Penerangan",
        lokasi: String = "Gedung A Ruang 201",
        deskripsi: String = "Lampu di tengah ruangan padam sejak kemarin."
    ) = NoteInput(judul, kategori, lokasi, deskripsi)

    @Test
    fun u01_emptyDatabase_countIsZero() = runBlocking<Unit> {
        assertEquals(0, repository.count())
        assertTrue(repository.getNotes(SortOrder.NEWEST).isEmpty())
    }

    @Test
    fun u02_invalidInput_isRejected_andNothingSaved() = runBlocking<Unit> {
        val result = repository.save(NoteInput("", "", "", ""))
        assertTrue(result is SaveResult.Invalid)
        assertEquals(0, repository.count())

        val hint = repository.save(valid(kategori = "Pilih kategori"))
        assertTrue(hint is SaveResult.Invalid)
        assertEquals(0, repository.count())
    }

    @Test
    fun u03_validInput_isSaved_withGeneratedId() = runBlocking<Unit> {
        now = 5_000L
        val result = repository.save(valid())
        assertTrue(result is SaveResult.Success)
        val success = result as SaveResult.Success
        assertTrue(success.isNew)
        assertTrue(success.id > 0)

        val saved = repository.getNote(success.id)
        assertNotNull(saved)
        assertEquals("Lampu mati di lab", saved!!.judul)
        assertEquals(5_000L, saved.waktuDibuat)
    }

    @Test
    fun u04_fiveNotes_countMatchesDatabase() = runBlocking<Unit> {
        val categories = listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")
        categories.forEachIndexed { index, kategori ->
            now = 1_000L + index
            val result = repository.save(valid(judul = "Catatan nomor ${index + 1}", kategori = kategori))
            assertTrue(result is SaveResult.Success)
        }
        assertEquals(5, repository.count())
        assertEquals(5, repository.getNotes(SortOrder.NEWEST).size)
    }

    @Test
    fun u05_selectedId_returnsMatchingNote() = runBlocking<Unit> {
        val a = (repository.save(valid(judul = "Catatan pertama")) as SaveResult.Success).id
        val b = (repository.save(valid(judul = "Catatan kedua")) as SaveResult.Success).id
        assertEquals("Catatan pertama", repository.getNote(a)!!.judul)
        assertEquals("Catatan kedua", repository.getNote(b)!!.judul)
    }

    @Test
    fun u06_update_keepsIdAndCreatedTime_andDoesNotAddRecord() = runBlocking<Unit> {
        now = 1_000L
        val id = (repository.save(valid()) as SaveResult.Success).id

        now = 9_000L
        val result = repository.save(
            valid(judul = "Judul sudah diubah", kategori = "Jaringan"),
            editId = id
        )
        assertTrue(result is SaveResult.Success)
        assertFalse((result as SaveResult.Success).isNew)
        assertEquals(id, result.id)

        assertEquals(1, repository.count())
        val updated = repository.getNote(id)!!
        assertEquals(id, updated.id)
        assertEquals("Judul sudah diubah", updated.judul)
        assertEquals("Jaringan", updated.kategori)
        assertEquals(1_000L, updated.waktuDibuat)
    }

    @Test
    fun u06_updateWithInvalidInput_isRejected_andOldDataKept() = runBlocking<Unit> {
        val id = (repository.save(valid()) as SaveResult.Success).id
        val result = repository.save(valid(judul = "abc"), editId = id)
        assertTrue(result is SaveResult.Invalid)
        assertEquals("Lampu mati di lab", repository.getNote(id)!!.judul)
    }

    @Test
    fun u07_u08_delete_removesOnlyWhenConfirmed() = runBlocking<Unit> {
        val id = (repository.save(valid()) as SaveResult.Success).id

        // U07: Batal = delete() tidak dipanggil -> data tetap ada.
        assertNotNull(repository.getNote(id))
        assertEquals(1, repository.count())

        // U08: konfirmasi = delete() dipanggil.
        assertTrue(repository.delete(id))
        assertNull(repository.getNote(id))
        assertEquals(0, repository.count())
    }

    @Test
    fun u09_sortOrder_usesCreatedTime_thenId() = runBlocking<Unit> {
        now = 100L
        val first = (repository.save(valid(judul = "Catatan tertua")) as SaveResult.Success).id
        now = 300L
        val third = (repository.save(valid(judul = "Catatan terbaru")) as SaveResult.Success).id
        now = 200L
        val second = (repository.save(valid(judul = "Catatan tengah")) as SaveResult.Success).id

        assertEquals(listOf(third, second, first), repository.getNotes(SortOrder.NEWEST).map { it.id })
        assertEquals(listOf(first, second, third), repository.getNotes(SortOrder.OLDEST).map { it.id })

        // Observasi Flow (dipakai ViewModel) memberi urutan yang sama.
        assertEquals(
            listOf(third, second, first),
            repository.observeNotes(SortOrder.NEWEST).first().map { it.id }
        )
    }

    @Test
    fun u09_sameTimestamp_idBreaksTie() = runBlocking<Unit> {
        now = 500L
        val a = (repository.save(valid(judul = "Catatan satu")) as SaveResult.Success).id
        val b = (repository.save(valid(judul = "Catatan dua")) as SaveResult.Success).id
        assertEquals(listOf(b, a), repository.getNotes(SortOrder.NEWEST).map { it.id })
        assertEquals(listOf(a, b), repository.getNotes(SortOrder.OLDEST).map { it.id })
    }

    @Test
    fun u15_unknownId_isHandledSafely_andCreatesNoReplacement() = runBlocking<Unit> {
        assertNull(repository.getNote(999_999L))

        val result = repository.save(valid(), editId = 999_999L)
        assertTrue(result is SaveResult.NotFound)
        assertEquals(0, repository.count())

        assertFalse(repository.delete(999_999L))
    }
}
