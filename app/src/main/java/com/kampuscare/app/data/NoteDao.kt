package com.kampuscare.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** DAO: kumpulan operasi CRUD terhadap tabel "notes". */
@Dao
interface NoteDao {

    @Insert
    suspend fun insert(note: Note): Long

    /** Mengembalikan jumlah baris yang berubah (0 jika id tidak ada). */
    @Update
    suspend fun update(note: Note): Int

    /** Mengembalikan jumlah baris yang terhapus (0 jika id tidak ada). */
    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<Note?>

    // Urutan mengacu pada waktu pembuatan, ID sebagai pembeda jika waktunya sama.
    @Query("SELECT * FROM notes ORDER BY waktuDibuat DESC, id DESC")
    fun observeNewest(): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY waktuDibuat ASC, id ASC")
    fun observeOldest(): Flow<List<Note>>

    @Query("SELECT * FROM notes ORDER BY waktuDibuat DESC, id DESC")
    suspend fun getNewest(): List<Note>

    @Query("SELECT * FROM notes ORDER BY waktuDibuat ASC, id ASC")
    suspend fun getOldest(): List<Note>

    @Query("SELECT COUNT(*) FROM notes")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notes")
    suspend fun count(): Int
}
