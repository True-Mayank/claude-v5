package com.luxe.music.util

import android.content.Context
import android.util.Log

object Logger {

    private const val TAG = "LUXE"

    fun init(context: Context) {
        // No-op; logging is configured via Log facade below.
    }

    fun d(message: String) {
        Log.d(TAG, message)
    }

    fun d(message: String, throwable: Throwable) {
        Log.d(TAG, message, throwable)
    }

    fun i(message: String) {
        Log.i(TAG, message)
    }

    fun w(message: String) {
        Log.w(TAG, message)
    }

    fun w(message: String, throwable: Throwable) {
        Log.w(TAG, message, throwable)
    }

    fun e(message: String) {
        Log.e(TAG, message)
    }

    fun e(message: String, throwable: Throwable) {
        Log.e(TAG, message, throwable)
    }

    fun wtf(message: String, throwable: Throwable) {
        Log.w(TAG, message, throwable)
    }
}