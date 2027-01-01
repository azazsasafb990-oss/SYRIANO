package com.syriano.app

import android.app.IntentService
import android.content.Intent
import android.os.Bundle
import java.util.concurrent.atomic.AtomicInteger

class PluginResultsService : IntentService("SYRIANO-Termux-Results") {

    override fun onHandleIntent(intent: Intent?) {
        if (intent == null) return

        val result = intent.getBundleExtra(TERMUX_RESULT_BUNDLE) ?: return

        val executionId = intent.getIntExtra(EXTRA_EXECUTION_ID, -1)

        val stdout = result.getString(TERMUX_STDOUT).orEmpty()
        val stderr = result.getString(TERMUX_STDERR).orEmpty()
        val exitCode = result.getInt(TERMUX_EXIT_CODE, -1)
        val errorCode = result.getInt(TERMUX_ERROR_CODE, -1)
        val errorMessage = result.getString(TERMUX_ERROR_MESSAGE).orEmpty()

        getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
            .edit()
            .putInt(KEY_EXECUTION_ID, executionId)
            .putString(KEY_STDOUT, stdout)
            .putString(KEY_STDERR, stderr)
            .putInt(KEY_EXIT_CODE, exitCode)
            .putInt(KEY_ERROR_CODE, errorCode)
            .putString(KEY_ERROR_MESSAGE, errorMessage)
            .putBoolean(KEY_RESULT_RECEIVED, true)
            .apply()
    }

    companion object {
        const val EXTRA_EXECUTION_ID = "execution_id"

        private const val PREFERENCES_NAME = "syriano_termux_results"

        private const val KEY_EXECUTION_ID = "execution_id"
        private const val KEY_STDOUT = "stdout"
        private const val KEY_STDERR = "stderr"
        private const val KEY_EXIT_CODE = "exit_code"
        private const val KEY_ERROR_CODE = "error_code"
        private const val KEY_ERROR_MESSAGE = "error_message"
        private const val KEY_RESULT_RECEIVED = "result_received"

        private const val TERMUX_RESULT_BUNDLE = "result"
        private const val TERMUX_STDOUT = "stdout"
        private const val TERMUX_STDERR = "stderr"
        private const val TERMUX_EXIT_CODE = "exitCode"
        private const val TERMUX_ERROR_CODE = "err"
        private const val TERMUX_ERROR_MESSAGE = "errmsg"

        private val executionCounter = AtomicInteger(1000)

        fun getNextExecutionId(): Int {
            return executionCounter.getAndIncrement()
        }
    }
}
