
package com.syriano.app

import android.content.Context
import android.content.pm.PackageManager

object TermuxEnvironmentChecker {

    private const val TERMUX_PACKAGE = "com.termux"
    private const val RUN_COMMAND_PERMISSION =
        "com.termux.permission.RUN_COMMAND"

    data class CheckResult(
        val termuxInstalled: Boolean,
        val runCommandPermissionGranted: Boolean
    ) {
        val readyForConnection: Boolean
            get() = termuxInstalled && runCommandPermissionGranted
    }

    fun check(context: Context): CheckResult {
        val packageManager = context.packageManager

        val termuxInstalled = try {
            packageManager.getPackageInfo(TERMUX_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }

        val permissionGranted =
            context.checkSelfPermission(RUN_COMMAND_PERMISSION) ==
                PackageManager.PERMISSION_GRANTED

        return CheckResult(
            termuxInstalled = termuxInstalled,
            runCommandPermissionGranted = permissionGranted
        )
    }
}
