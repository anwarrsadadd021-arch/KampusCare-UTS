package com.kampuscare.app.ui

import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.kampuscare.app.R

/**
 * Dialog konfirmasi hapus. Dibuat sebagai DialogFragment agar tetap benar saat rotasi.
 * "Batal" hanya menutup dialog (data dipertahankan); "Hapus" mengirim hasil ke fragment induk.
 */
class ConfirmDeleteDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                parentFragmentManager.setFragmentResult(REQUEST_KEY, Bundle())
            }
            .create()

    companion object {
        const val TAG = "confirm_delete"
        const val REQUEST_KEY = "confirm_delete_result"
    }
}
