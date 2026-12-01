package com.kampuscare.app.data

/** Batas validasi sesuai ketentuan soal. Ubah di sini untuk mengubah aturan di seluruh aplikasi. */
object NoteRules {
    const val TITLE_MIN = 5
    const val TITLE_MAX = 100
    const val LOCATION_MIN = 3
    const val LOCATION_MAX = 80
    const val DESCRIPTION_MIN = 20
    const val DESCRIPTION_MAX = 500
}

/** Kategori yang sah. Petunjuk "Pilih kategori" di spinner TIDAK termasuk. */
object Categories {
    val ALL: List<String> = listOf("Penerangan", "Kebersihan", "Perabot", "Jaringan", "Lainnya")
}

/** Isian mentah dari formulir. */
data class NoteInput(
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String
) {
    fun trimmed(): NoteInput = copy(
        judul = judul.trim(),
        kategori = kategori.trim(),
        lokasi = lokasi.trim(),
        deskripsi = deskripsi.trim()
    )
}

/** Pesan kesalahan per field; null berarti field valid. */
data class ValidationErrors(
    val judul: String? = null,
    val kategori: String? = null,
    val lokasi: String? = null,
    val deskripsi: String? = null
) {
    val hasErrors: Boolean
        get() = judul != null || kategori != null || lokasi != null || deskripsi != null
}

object NoteValidator {

    fun validate(input: NoteInput): ValidationErrors {
        val judul = input.judul.trim()
        val lokasi = input.lokasi.trim()
        val deskripsi = input.deskripsi.trim()

        return ValidationErrors(
            judul = lengthError("Judul", judul, NoteRules.TITLE_MIN, NoteRules.TITLE_MAX),
            kategori = if (input.kategori.trim() in Categories.ALL) {
                null
            } else {
                "Pilih salah satu kategori."
            },
            lokasi = lengthError("Lokasi", lokasi, NoteRules.LOCATION_MIN, NoteRules.LOCATION_MAX),
            deskripsi = lengthError(
                "Deskripsi", deskripsi, NoteRules.DESCRIPTION_MIN, NoteRules.DESCRIPTION_MAX
            )
        )
    }

    private fun lengthError(label: String, value: String, min: Int, max: Int): String? = when {
        value.isEmpty() -> "$label wajib diisi ($min–$max karakter)."
        value.length < min -> "$label terlalu pendek: ${value.length} karakter. Minimal $min karakter."
        value.length > max -> "$label terlalu panjang: ${value.length} karakter. Maksimal $max karakter."
        else -> null
    }
}
