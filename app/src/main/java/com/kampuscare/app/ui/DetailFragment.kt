package com.kampuscare.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kampuscare.app.R
import com.kampuscare.app.data.Note
import com.kampuscare.app.databinding.FragmentNoteDetailBinding
import com.kampuscare.app.viewmodel.DetailEvent
import com.kampuscare.app.viewmodel.DetailUiState
import com.kampuscare.app.viewmodel.DetailViewModel
import kotlinx.coroutines.launch

/** Rincian satu catatan; ID dibawa melalui arguments Fragment. */
class DetailFragment : Fragment() {

    private var _binding: FragmentNoteDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels { appFactory() }

    private val noteId: Long
        get() = requireArguments().getLong(ARG_NOTE_ID, INVALID_ID)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LifecycleLogger("DetailFragment"))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonEdit.setOnClickListener {
            startActivity(FormActivity.newIntent(requireContext(), noteId))
        }
        binding.buttonDelete.setOnClickListener {
            ConfirmDeleteDialogFragment().show(childFragmentManager, ConfirmDeleteDialogFragment.TAG)
        }
        binding.buttonBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        childFragmentManager.setFragmentResultListener(
            ConfirmDeleteDialogFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, _ -> viewModel.delete() }

        viewModel.load(noteId)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    private fun render(state: DetailUiState) {
        with(binding) {
            progress.isVisible = state is DetailUiState.Loading
            contentGroup.isVisible = state is DetailUiState.Found
            stateGroup.isVisible = state is DetailUiState.NotFound || state is DetailUiState.Error

            when (state) {
                is DetailUiState.Found -> bindNote(state.note)
                DetailUiState.NotFound -> {
                    textStateTitle.setText(R.string.detail_not_found_title)
                    textStateMessage.setText(R.string.detail_not_found_message)
                }
                is DetailUiState.Error -> {
                    textStateTitle.setText(R.string.detail_error_title)
                    textStateMessage.setText(R.string.detail_error_message)
                }
                DetailUiState.Loading -> Unit
            }
        }
    }

    private fun bindNote(note: Note) {
        with(binding) {
            CategoryStyle.apply(textCategory, note.kategori)
            textTitle.text = note.judul
            textLocation.text = note.lokasi
            textCreated.text = TimeFormat.format(note.waktuDibuat)
            textDescription.text = note.deskripsi
        }
    }

    private fun handleEvent(event: DetailEvent) {
        when (event) {
            DetailEvent.Deleted -> {
                Toast.makeText(requireContext(), R.string.detail_deleted, Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
            DetailEvent.DeleteFailed ->
                Toast.makeText(requireContext(), R.string.detail_delete_failed, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_NOTE_ID = "arg_note_id"
        const val INVALID_ID = -1L

        fun newInstance(noteId: Long): DetailFragment =
            DetailFragment().apply { arguments = bundleOf(ARG_NOTE_ID to noteId) }
    }
}
