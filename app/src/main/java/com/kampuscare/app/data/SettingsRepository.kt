package com.kampuscare.app.data

import android.content.Context
import android.content.SharedPreferences

enum class SortOrder { NEWEST, OLDEST }

/**
 * Menyimpan preferensi pengguna (urutan daftar) di SharedPreferences.
 * Preferensi kecil berupa key-value sengaja dipisah dari Room yang menyimpan data catatan.
 */
class SettingsRepository(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    fun getSortOrder(): SortOrder {
        val saved = prefs.getString(KEY_SORT_ORDER, null)
        return SortOrder.values().firstOrNull { it.name == saved } ?: SortOrder.NEWEST
    }

    fun setSortOrder(order: SortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, order.name).commit()
    }

    companion object {
        const val PREFS_NAME = "kampuscare_prefs"
        const val KEY_SORT_ORDER = "sort_order"
    }
}
