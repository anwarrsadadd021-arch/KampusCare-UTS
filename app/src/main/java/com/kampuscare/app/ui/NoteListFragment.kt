package com.kampuscare.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.kampuscare.app.databinding.FragmentNoteListBinding
import com.kampuscare.app.viewmodel.ListUiState
import com.kampuscare.app.viewmodel.NotesViewModel
import kotlinx.coroutines.launch

/** Daftar catatan (RecyclerView) dengan kondisi memuat, kosong, gagal, dan berhasil. */
class NoteListFragment : Fragment() {

    private var _binding: FragmentNoteListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotesViewModel by activityViewModels { appFactory() }

    private val adapter = NoteAdapter { note ->
        (activity as? MainActivity)?.openDetail(note.id)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LifecycleLogger("NoteListFragment"))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerNotes.adapter = adapter

        val openForm = View.OnClickListener { (activity as? MainActivity)?.openForm() }
        binding.fabAdd.setOnClickListener(openForm)
        binding.buttonAddFirst.setOnClickListener(openForm)
        binding.buttonRetry.setOnClickListener { viewModel.reload() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.listState.collect { render(it) }
            }
        }
    }

    private fun render(state: ListUiState) {
        with(binding) {
            progress.isVisible = state is ListUiState.Loading
            recyclerNotes.isVisible = state is ListUiState.Success
            emptyGroup.isVisible = state is ListUiState.Empty
            errorGroup.isVisible = state is ListUiState.Error
            fabAdd.isVisible = state is ListUiState.Success
        }
        if (state is ListUiState.Success) {
            adapter.submitList(state.notes)
        }
        if (state is ListUiState.Error) {
            binding.textErrorMessage.text = state.message
        }
    }

    override fun onDestroyView() {
        // Binding mengikuti lifecycle View: dilepas saat View dihancurkan.
        binding.recyclerNotes.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
