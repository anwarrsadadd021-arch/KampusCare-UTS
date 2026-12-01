package com.kampuscare.app.ui

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Mencatat siklus hidup Activity/Fragment ke Logcat.
 * Filter Logcat: tag "KampusCareLifecycle".
 */
class LifecycleLogger(private val label: String) : DefaultLifecycleObserver {

    override fun onCreate(owner: LifecycleOwner) {
        Log.d(TAG, "$label onCreate")
    }

    override fun onStart(owner: LifecycleOwner) {
        Log.d(TAG, "$label onStart")
    }

    override fun onResume(owner: LifecycleOwner) {
        Log.d(TAG, "$label onResume")
    }

    override fun onPause(owner: LifecycleOwner) {
        Log.d(TAG, "$label onPause")
    }

    override fun onStop(owner: LifecycleOwner) {
        Log.d(TAG, "$label onStop")
    }

    override fun onDestroy(owner: LifecycleOwner) {
        Log.d(TAG, "$label onDestroy")
    }

    companion object {
        const val TAG = "KampusCareLifecycle"
    }
}
