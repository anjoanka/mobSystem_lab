package com.example.impactlogger.core.logging

import android.util.Log

class ReleaseLogger : AppLogger {

    override fun d(tag: String, message: String) = Unit

    override fun w(tag: String, message: String, error: Throwable?) = Unit

    override fun e(tag: String, message: String, error: Throwable?) {
        Log.e(tag, message, error)
    }
}
