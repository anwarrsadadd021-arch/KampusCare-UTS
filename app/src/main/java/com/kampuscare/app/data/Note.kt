package com.kampuscare.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room: satu baris pada tabel "notes" di database SQLite.
 *
 * - [id] kunci utama otomatis; tidak pernah diubah saat catatan disunting.
 * - [waktuDibuat] epoch millis, diisi sekali oleh Repository saat catatan pertama disimpan.
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val judul: String,
    val kategori: String,
    val lokasi: String,
    val deskripsi: String,
    val waktuDibuat: Long
)
