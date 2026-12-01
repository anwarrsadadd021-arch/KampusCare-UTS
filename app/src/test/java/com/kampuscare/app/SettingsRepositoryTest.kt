package com.kampuscare.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kampuscare.app.data.SettingsRepository
import com.kampuscare.app.data.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Uji preferensi urutan (SharedPreferences). Terkait U09 dan U10. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsRepositoryTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun default_isNewest() {
        assertEquals(SortOrder.NEWEST, SettingsRepository(context).getSortOrder())
    }

    @Test
    fun savedChoice_isRestoredByNewInstance() {
        SettingsRepository(context).setSortOrder(SortOrder.OLDEST)

        // Instance baru meniru aplikasi yang dibuka ulang.
        assertEquals(SortOrder.OLDEST, SettingsRepository(context).getSortOrder())

        SettingsRepository(context).setSortOrder(SortOrder.NEWEST)
        assertEquals(SortOrder.NEWEST, SettingsRepository(context).getSortOrder())
    }

    @Test
    fun corruptedValue_fallsBackToNewest() {
        context.getSharedPreferences(SettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(SettingsRepository.KEY_SORT_ORDER, "BUKAN_NILAI_VALID").commit()
        assertEquals(SortOrder.NEWEST, SettingsRepository(context).getSortOrder())
    }
}
