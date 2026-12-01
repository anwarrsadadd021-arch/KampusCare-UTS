package com.kampuscare.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kampuscare.app.data.AppDatabase
import com.kampuscare.app.data.NoteInput
import com.kampuscare.app.data.NoteRepository
import com.kampuscare.app.viewmodel.FormUiState
import com.kampuscare.app.viewmodel.FormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Uji ViewModel formulir. Terkait U02 dan U14 (ketukan simpan berulang). */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FormViewModelTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: NoteRepository
    private lateinit var viewModel: FormViewModel

    private val input = NoteInput(
        judul = "Kursi rusak di kelas",
        kategori = "Perabot",
        lokasi = "Gedung B Ruang 105",
        deskripsi = "Dua kursi di barisan belakang patah dan berbahaya diduduki."
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = NoteRepository(db.noteDao())
        viewModel = FormViewModel(repository)
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun u14_repeatedSaveTaps_createOnlyOneRecord() = runBlocking<Unit> {
        viewModel.save(input, null)
        viewModel.save(input, null)
        viewModel.save(input, null)

        val finalState = withTimeout(10_000) {
            viewModel.formState.first { it !is FormUiState.Saving && it !is FormUiState.Idle }
        }
        assertTrue(finalState is FormUiState.Saved)
        assertEquals(1, repository.count())
    }

    @Test
    fun u02_invalidInput_producesInvalidState_andNoRecord() = runBlocking<Unit> {
        viewModel.save(NoteInput("", "", "", ""), null)

        val finalState = withTimeout(10_000) {
            viewModel.formState.first { it !is FormUiState.Saving && it !is FormUiState.Idle }
        }
        assertTrue(finalState is FormUiState.Invalid)
        assertEquals(0, repository.count())
    }
}
