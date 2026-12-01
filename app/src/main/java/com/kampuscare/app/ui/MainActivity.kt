package com.kampuscare.app.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.kampuscare.app.R
import com.kampuscare.app.databinding.ActivityMainBinding

/**
 * Induk Fragment Beranda, Daftar, Rincian, dan Pengaturan.
 * - Tab (Beranda/Daftar/Pengaturan) saling mengganti tanpa menumpuk back stack.
 * - Rincian ditumpuk di atas Daftar sehingga tombol Kembali kembali ke Daftar.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var syncing = false

    /** Dari tab selain Beranda (tanpa Rincian), tombol Kembali menuju Beranda. */
    private val backToHome = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            showTab(R.id.nav_home)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycle.addObserver(LifecycleLogger("MainActivity"))
        Log.d(LifecycleLogger.TAG, "MainActivity restoredState=${savedInstanceState != null}")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.bottomNav.setOnItemSelectedListener { item ->
            if (!syncing) showTab(item.itemId)
            true
        }
        binding.bottomNav.setOnItemReselectedListener { item ->
            showTab(item.itemId)
        }
        supportFragmentManager.addOnBackStackChangedListener { syncUi() }
        onBackPressedDispatcher.addCallback(this, backToHome)

        if (savedInstanceState == null) {
            showTab(R.id.nav_home)
        } else {
            syncUi()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(LifecycleLogger.TAG, "MainActivity onSaveInstanceState")
    }

    /** Membuka rincian catatan; ID dikirim ke DetailFragment melalui arguments. */
    fun openDetail(noteId: Long) {
        val fm = supportFragmentManager
        if (fm.isStateSaved) return
        if (fm.findFragmentById(R.id.fragment_container) is DetailFragment) return
        fm.beginTransaction()
            .replace(R.id.fragment_container, DetailFragment.newInstance(noteId), TAG_DETAIL)
            .addToBackStack(null)
            .commit()
        fm.executePendingTransactions()
    }

    /** Membuka FormActivity dengan explicit Intent; [noteId] null berarti mode Tambah. */
    fun openForm(noteId: Long? = null) {
        startActivity(FormActivity.newIntent(this, noteId))
    }

    private fun showTab(itemId: Int) {
        val fm = supportFragmentManager
        if (fm.isStateSaved) return
        if (fm.backStackEntryCount > 0) {
            fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
        val tag = tabTag(itemId)
        if (fm.findFragmentById(R.id.fragment_container)?.tag != tag) {
            val fragment: Fragment = when (itemId) {
                R.id.nav_list -> NoteListFragment()
                R.id.nav_settings -> SettingsFragment()
                else -> HomeFragment()
            }
            fm.beginTransaction()
                .replace(R.id.fragment_container, fragment, tag)
                .commitNow()
        }
        syncUi()
    }

    private fun tabTag(itemId: Int): String = when (itemId) {
        R.id.nav_list -> TAG_LIST
        R.id.nav_settings -> TAG_SETTINGS
        else -> TAG_HOME
    }

    /** Menyelaraskan judul toolbar, ikon kembali, tab terpilih, dan callback Back dengan layar aktif. */
    private fun syncUi() {
        val current = supportFragmentManager.findFragmentById(R.id.fragment_container)
        val titleRes: Int
        val navId: Int
        var showBack = false
        when (current) {
            is DetailFragment -> {
                titleRes = R.string.title_detail
                navId = R.id.nav_list
                showBack = true
            }
            is NoteListFragment -> {
                titleRes = R.string.title_list
                navId = R.id.nav_list
            }
            is SettingsFragment -> {
                titleRes = R.string.title_settings
                navId = R.id.nav_settings
            }
            else -> {
                titleRes = R.string.app_name
                navId = R.id.nav_home
            }
        }
        binding.toolbar.setTitle(titleRes)
        binding.toolbar.navigationIcon =
            if (showBack) ContextCompat.getDrawable(this, R.drawable.ic_arrow_back) else null

        syncing = true
        binding.bottomNav.selectedItemId = navId
        syncing = false

        backToHome.isEnabled =
            current !is HomeFragment && supportFragmentManager.backStackEntryCount == 0
    }

    private companion object {
        const val TAG_HOME = "home"
        const val TAG_LIST = "list"
        const val TAG_SETTINGS = "settings"
        const val TAG_DETAIL = "detail"
    }
}
