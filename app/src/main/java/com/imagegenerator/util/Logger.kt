package com.imagegenerator.util

import timber.log.Timber

/**
 * 日志工具类
 */
object Logger {

    const val TAG = "ImageGenerator"

    fun d(message: String, tag: String = TAG) {
        Timber.tag(tag).d(message)
    }

    fun i(message: String, tag: String = TAG) {
        Timber.tag(tag).i(message)
    }

    fun w(message: String, tag: String = TAG, throwable: Throwable? = null) {
        if (throwable != null) {
            Timber.tag(tag).w(throwable, message)
        } else {
            Timber.tag(tag).w(message)
        }
    }

    fun e(message: String, tag: String = TAG, throwable: Throwable? = null) {
        if (throwable != null) {
            Timber.tag(tag).e(throwable, message)
        } else {
            Timber.tag(tag).e(message)
        }
    }

    fun e(throwable: Throwable, tag: String = TAG) {
        Timber.tag(tag).e(throwable, throwable.message)
    }
}
