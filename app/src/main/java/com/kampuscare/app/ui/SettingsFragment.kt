package com.kampuscare.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.kampuscare.app.BuildConfig
import com.kampuscare.app.R
import com.kampuscare.app.data.SortOrder
import com.kampuscare.app.databinding.FragmentSettingsBinding
import com.kampuscare.app.viewmodel.NotesViewModel

/** Pengaturan: urutan daftar (SharedPreferences), identitas pengembang, dan alat uji (debug). */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotesViewModel by activityViewModels { appFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LifecycleLogger("SettingsFragment"))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Pulihkan pilihan tersimpan sebelum listener dipasang.
        val checkedId = when (viewModel.sortOrder.value) {
            SortOrder.NEWEST -> R.id.radio_newest
            SortOrder.OLDEST -> R.id.radio_oldest
        }
        binding.radioGroupSort.check(checkedId)
        binding.radioGroupSort.setOnCheckedChangeListener { _, id ->
            val order = if (id == R.id.radio_oldest) SortOrder.OLDEST else SortOrder.NEWEST
            viewModel.setSortOrder(order)
        }

        // Alat uji U15 hanya tampil pada build debug.
        binding.cardDevTools.isVisible = BuildConfig.DEBUG
        binding.buttonToolDetail.setOnClickListener {
            (activity as? MainActivity)?.openDetail(MISSING_ID)
        }
        binding.buttonToolForm.setOnClickListener {
            (activity as? MainActivity)?.openForm(MISSING_ID)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val MISSING_ID = 999_999L
    }
}
