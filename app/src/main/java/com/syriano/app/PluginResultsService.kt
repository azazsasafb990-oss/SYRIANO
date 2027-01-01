
package com.syriano.app

import android.app.IntentService
import android.content.Intent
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

        val stdoutOriginalLength = result.getInt(
            TERMUX_STDOUT_ORIGINAL_LENGTH,
            stdout.length
        )

        val stderrOriginalLength = result.getInt(
            TERMUX_STDERR_ORIGINAL_LENGTH,
            stderr.length
        )

        getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
            .edit()
            .putInt(KEY_EXECUTION_ID, executionId)
            .putString(KEY_STDOUT, stdout)
            .putString(KEY_STDERR, stderr)
            .putInt(KEY_EXIT_CODE, exitCode)
            .putInt(KEY_ERROR_CODE, errorCode)
            .putString(KEY_ERROR_MESSAGE, errorMessage)
            .putInt(KEY_STDOUT_ORIGINAL_LENGTH, stdoutOriginalLength)
            .putInt(KEY_STDERR_ORIGINAL_LENGTH, stderrOriginalLength)
            .putBoolean(KEY_RESULT_RECEIVED, true)
            .apply()

        val resultBroadcast = Intent(ACTION_TERMUX_RESULT).apply {
            setPackage(packageName)

            putExtra(EXTRA_EXECUTION_ID, executionId)
            putExtra(KEY_STDOUT, stdout)
            putExtra(KEY_STDERR, stderr)
            putExtra(KEY_EXIT_CODE, exitCode)
            putExtra(KEY_ERROR_CODE, errorCode)
            putExtra(KEY_ERROR_MESSAGE, errorMessage)
            putExtra(KEY_STDOUT_ORIGINAL_LENGTH, stdoutOriginalLength)
            putExtra(KEY_STDERR_ORIGINAL_LENGTH, stderrOriginalLength)
        }

        sendBroadcast(resultBroadcast)
    }

    companion object {
        const val EXTRA_EXECUTION_ID = "execution_id"
        const val ACTION_TERMUX_RESULT = "com.syriano.app.TERMUX_RESULT"

        const val KEY_STDOUT = "stdout"
        const val KEY_STDERR = "stderr"
        const val KEY_EXIT_CODE = "exit_code"
        const val KEY_ERROR_CODE = "error_code"
        const val KEY_ERROR_MESSAGE = "error_message"

        private const val PREFERENCES_NAME = "syriano_termux_results"

        private const val KEY_EXECUTION_ID = "execution_id"
        private const val KEY_STDOUT_ORIGINAL_LENGTH = "stdout_original_length"
        private const val KEY_STDERR_ORIGINAL_LENGTH = "stderr_original_length"
        private const val KEY_RESULT_RECEIVED = "result_received"

        private const val TERMUX_RESULT_BUNDLE = "result"
        private const val TERMUX_STDOUT = "stdout"
        private const val TERMUX_STDERR = "stderr"
        private const val TERMUX_EXIT_CODE = "exitCode"
        private const val TERMUX_ERROR_CODE = "err"
        private const val TERMUX_ERROR_MESSAGE = "errmsg"
        private const val TERMUX_STDOUT_ORIGINAL_LENGTH = "stdout_original_length"
        private const val TERMUX_STDERR_ORIGINAL_LENGTH = "stderr_original_length"

        private val executionCounter = AtomicInteger(1000)

        fun getNextExecutionId(): Int {
            return executionCounter.getAndIncrement()
        }
    }
}
