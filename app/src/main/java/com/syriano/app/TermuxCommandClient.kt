
package com.syriano.app

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object TermuxCommandClient {

    private const val TERMUX_PACKAGE = "com.termux"
    private const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"

    fun execute(
        context: Context,
        command: String,
        workingDirectory: String = "/data/data/com.termux/files/home",
        onExecutionIdCreated: (Int) -> Unit = {}
    ): Int {

        val executionId = PluginResultsService.getNextExecutionId()

        // Register the ID before Termux starts executing the command.
        onExecutionIdCreated(executionId)

        val resultIntent = Intent(
            context,
            PluginResultsService::class.java
        ).apply {
            putExtra(
                PluginResultsService.EXTRA_EXECUTION_ID,
                executionId
            )
        }

        val pendingFlags =
            PendingIntent.FLAG_ONE_SHOT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_MUTABLE
                } else {
                    0
                }

        val pendingIntent = PendingIntent.getService(
            context,
            executionId,
            resultIntent,
            pendingFlags
        )

        val intent = Intent(ACTION_RUN_COMMAND).apply {
            setClassName(
                TERMUX_PACKAGE,
                "com.termux.app.RunCommandService"
            )

            putExtra(
                "com.termux.RUN_COMMAND_PATH",
                "/data/data/com.termux/files/usr/bin/bash"
            )

            putExtra(
                "com.termux.RUN_COMMAND_ARGUMENTS",
                arrayOf("-lc", command)
            )

            putExtra(
                "com.termux.RUN_COMMAND_WORKDIR",
                workingDirectory
            )

            putExtra(
                "com.termux.RUN_COMMAND_BACKGROUND",
                true
            )

            putExtra(
                "com.termux.RUN_COMMAND_PENDING_INTENT",
                pendingIntent
            )

            putExtra(
                "com.termux.RUN_COMMAND_COMMAND_LABEL",
                "SYRIANO"
            )

            putExtra(
                "com.termux.RUN_COMMAND_COMMAND_DESCRIPTION",
                "Command requested by SYRIANO"
            )
        }

        context.startService(intent)

        return executionId
    }
}
