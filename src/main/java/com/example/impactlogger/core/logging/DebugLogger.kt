package com.example.impactlogger.core.logging

import android.util.Log

class DebugLogger : AppLogger {

    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun w(tag: String, message: String, error: Throwable?) {
        Log.w(tag, message, error)
    }

    override fun e(tag: String, message: String, error: Throwable?) {
        Log.e(tag, message, error)
    }
}
