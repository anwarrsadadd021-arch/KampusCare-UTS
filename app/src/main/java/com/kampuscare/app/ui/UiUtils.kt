package com.kampuscare.app.ui

import android.app.Activity
import android.content.res.ColorStateList
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.kampuscare.app.KampusCareApp
import com.kampuscare.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Mengambil factory ViewModel dari Application. */
fun Fragment.appFactory(): ViewModelProvider.Factory =
    (requireActivity().application as KampusCareApp).viewModelFactory

fun Activity.appFactory(): ViewModelProvider.Factory =
    (application as KampusCareApp).viewModelFactory

object TimeFormat {
    private val locale: Locale = Locale.forLanguageTag("id-ID")

    fun format(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", locale).format(Date(millis))
}

object CategoryStyle {
    fun colorRes(category: String): Int = when (category) {
        "Penerangan" -> R.color.cat_penerangan
        "Kebersihan" -> R.color.cat_kebersihan
        "Perabot" -> R.color.cat_perabot
        "Jaringan" -> R.color.cat_jaringan
        else -> R.color.cat_lainnya
    }

    /** Label kategori: teks nama kategori + warna latar (status tidak hanya dibedakan warna). */
    fun apply(view: TextView, category: String) {
        view.text = category
        view.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(view.context, colorRes(category)))
    }
}
