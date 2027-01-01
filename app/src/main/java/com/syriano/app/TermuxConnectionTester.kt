
package com.syriano.app

import android.content.Context

object TermuxConnectionTester {

    fun testConnection(context: Context): Int? {
        val environment = TermuxEnvironmentChecker.check(context)

        if (!environment.readyForConnection) {
            return null
        }

        return try {
            TermuxCommandClient.execute(
                context = context,
                command = "echo SYRIANO_CONNECTION_OK"
            )
        } catch (_: Exception) {
            null
        }
    }
}
