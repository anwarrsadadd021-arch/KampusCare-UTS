package com.kampuscare.app

import com.kampuscare.app.data.NoteInput
import com.kampuscare.app.data.NoteValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji aturan validasi (JVM murni, tanpa Android). Terkait U02. */
class NoteValidatorTest {

    private fun input(
        judul: String = "Lampu mati di lab",
        kategori: String = "Penerangan",
        lokasi: String = "Gedung A",
        deskripsi: String = "Lampu di tengah ruangan padam sejak kemarin."
    ) = NoteInput(judul, kategori, lokasi, deskripsi)

    @Test
    fun validInput_hasNoErrors() {
        assertFalse(NoteValidator.validate(input()).hasErrors)
    }

    @Test
    fun emptyForm_allFieldsInvalid() {
        val errors = NoteValidator.validate(NoteInput("", "", "", ""))
        assertNotNull(errors.judul)
        assertNotNull(errors.kategori)
        assertNotNull(errors.lokasi)
        assertNotNull(errors.deskripsi)
    }

    @Test
    fun title_boundaries() {
        assertNotNull(NoteValidator.validate(input(judul = "a".repeat(4))).judul)
        assertNull(NoteValidator.validate(input(judul = "a".repeat(5))).judul)
        assertNull(NoteValidator.validate(input(judul = "a".repeat(100))).judul)
        assertNotNull(NoteValidator.validate(input(judul = "a".repeat(101))).judul)
    }

    @Test
    fun title_isTrimmedBeforeCounting() {
        // 4 huruf + spasi tepi => 4 karakter setelah dipangkas => tidak valid.
        assertNotNull(NoteValidator.validate(input(judul = "   abcd   ")).judul)
        assertNotNull(NoteValidator.validate(input(judul = "          ")).judul)
    }

    @Test
    fun location_boundaries() {
        assertNotNull(NoteValidator.validate(input(lokasi = "ab")).lokasi)
        assertNull(NoteValidator.validate(input(lokasi = "abc")).lokasi)
        assertNull(NoteValidator.validate(input(lokasi = "a".repeat(80))).lokasi)
        assertNotNull(NoteValidator.validate(input(lokasi = "a".repeat(81))).lokasi)
    }

    @Test
    fun description_boundaries() {
        assertNotNull(NoteValidator.validate(input(deskripsi = "a".repeat(19))).deskripsi)
        assertNull(NoteValidator.validate(input(deskripsi = "a".repeat(20))).deskripsi)
        assertNull(NoteValidator.validate(input(deskripsi = "a".repeat(500))).deskripsi)
        assertNotNull(NoteValidator.validate(input(deskripsi = "a".repeat(501))).deskripsi)
    }

    @Test
    fun category_hintIsNotValid() {
        assertNotNull(NoteValidator.validate(input(kategori = "Pilih kategori")).kategori)
        assertNotNull(NoteValidator.validate(input(kategori = "")).kategori)
        assertNotNull(NoteValidator.validate(input(kategori = "Tidak ada")).kategori)
    }

    @Test
    fun category_allFiveAreValid() {
        listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya").forEach {
            assertNull(NoteValidator.validate(input(kategori = it)).kategori)
        }
        assertTrue(true)
    }
}
