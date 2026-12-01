package com.kampuscare.app.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.kampuscare.app.R
import com.kampuscare.app.data.Categories
import com.kampuscare.app.data.Note
import com.kampuscare.app.data.NoteInput
import com.kampuscare.app.data.ValidationErrors
import com.kampuscare.app.databinding.ActivityFormBinding
import com.kampuscare.app.viewmodel.EditLoadState
import com.kampuscare.app.viewmodel.FormUiState
import com.kampuscare.app.viewmodel.FormViewModel
import kotlinx.coroutines.launch

/**
 * Formulir Tambah/Ubah catatan.
 * Mode Ubah: Intent membawa [EXTRA_NOTE_ID]; data dibaca dari database berdasarkan ID tersebut.
 */
class FormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBinding
    private val viewModel: FormViewModel by viewModels { appFactory() }

    private var editId: Long? = null
    private var isSaving = false
    private var isLoading = false

    private val categoryItems: List<String> by lazy {
        listOf(getString(R.string.category_hint)) + Categories.ALL
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LifecycleLogger("FormActivity"))

        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editId = if (intent.hasExtra(EXTRA_NOTE_ID)) intent.getLongExtra(EXTRA_NOTE_ID, NO_ID) else null
        Log.d(LifecycleLogger.TAG, "FormActivity editId=$editId restoredState=${savedInstanceState != null}")

        // Setelah rotasi / pemulihan, isian pengguna dipulihkan sistem dan tidak boleh ditimpa data awal.
        if (savedInstanceState != null) viewModel.prefillConsumed = true

        binding.toolbar.setTitle(if (editId == null) R.string.title_form_add else R.string.title_form_edit)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoryItems)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerKategori.adapter = adapter

        binding.buttonSave.setOnClickListener { submit() }

        editId?.let { viewModel.loadForEdit(it) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.formState.collect { renderForm(it) } }
                launch { viewModel.editState.collect { renderEdit(it) } }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(LifecycleLogger.TAG, "FormActivity onSaveInstanceState")
    }

    private fun submit() {
        hideKeyboard()
        val position = binding.spinnerKategori.selectedItemPosition
        // Posisi 0 adalah petunjuk "Pilih kategori": bukan kategori valid.
        val kategori = if (position <= 0) "" else categoryItems[position]
        viewModel.save(
            NoteInput(
                judul = binding.inputJudul.text?.toString().orEmpty(),
                kategori = kategori,
                lokasi = binding.inputLokasi.text?.toString().orEmpty(),
                deskripsi = binding.inputDeskripsi.text?.toString().orEmpty()
            ),
            editId
        )
    }

    private fun renderForm(state: FormUiState) {
        isSaving = state is FormUiState.Saving
        updateBusy()

        when (state) {
            FormUiState.Idle, FormUiState.Saving -> binding.textErrorSummary.isVisible = false
            is FormUiState.Invalid -> showErrors(state.errors)
            is FormUiState.Saved -> {
                val message = if (state.isNew) R.string.form_saved_new else R.string.form_saved_edit
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
            FormUiState.NotFound -> {
                Toast.makeText(this, R.string.form_not_found, Toast.LENGTH_LONG).show()
                finish()
            }
            is FormUiState.Error -> {
                binding.textErrorSummary.isVisible = false
                Snackbar.make(
                    binding.root,
                    getString(R.string.form_save_failed, state.message),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun renderEdit(state: EditLoadState) {
        isLoading = state is EditLoadState.Loading
        updateBusy()

        when (state) {
            EditLoadState.NotEditing, EditLoadState.Loading -> Unit
            is EditLoadState.Loaded -> {
                if (!viewModel.prefillConsumed) {
                    viewModel.prefillConsumed = true
                    prefill(state.note)
                }
            }
            EditLoadState.NotFound -> {
                Toast.makeText(this, R.string.form_not_found, Toast.LENGTH_LONG).show()
                finish()
            }
            is EditLoadState.Error -> {
                Toast.makeText(this, R.string.form_load_failed, Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    private fun prefill(note: Note) {
        binding.inputJudul.setText(note.judul)
        binding.inputLokasi.setText(note.lokasi)
        binding.inputDeskripsi.setText(note.deskripsi)
        binding.spinnerKategori.setSelection(categoryItems.indexOf(note.kategori).coerceAtLeast(0))
    }

    /** Membedakan "proses berjalan" (progress + tombol nonaktif) dari kegagalan (pesan). */
    private fun updateBusy() {
        val busy = isSaving || isLoading
        binding.progress.isVisible = busy
        binding.buttonSave.isEnabled = !busy
        binding.buttonSave.setText(if (isSaving) R.string.action_saving else R.string.action_save)
    }

    private fun showErrors(errors: ValidationErrors) {
        binding.layoutJudul.error = errors.judul
        binding.layoutLokasi.error = errors.lokasi
        binding.layoutDeskripsi.error = errors.deskripsi
        binding.textKategoriError.text = errors.kategori
        binding.textKategoriError.isVisible = errors.kategori != null
        binding.textErrorSummary.isVisible = errors.hasErrors
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    companion object {
        const val EXTRA_NOTE_ID = "com.kampuscare.app.EXTRA_NOTE_ID"
        const val NO_ID = -1L

        fun newIntent(context: Context, noteId: Long? = null): Intent =
            Intent(context, FormActivity::class.java).apply {
                if (noteId != null) putExtra(EXTRA_NOTE_ID, noteId)
            }
    }
}
