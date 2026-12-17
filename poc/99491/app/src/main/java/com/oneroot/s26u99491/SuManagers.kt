package com.oneroot.s26u99491

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.widget.Toast
import java.io.File
import java.util.zip.ZipFile

data class SuManager(
    val packageName: String,
    val label: String
)

object SuManagers {

    private const val PREFS = "su_manager"
    private const val KEY_PACKAGE = "package"
    private const val KEY_DISABLE_MODULES = "disable_modules"
    private const val KEY_AUTO_SOFT_REBOOT = "auto_soft_reboot"
    private const val KEY_ADVANCED_MODE = "advanced_mode"

    // Fallbacks only for launching a manager; detection stays dynamic.
    private val KNOWN = listOf(
        "me.weishu.kernelsu",
        "com.derq31.kernelsu",
        "com.rifsxd.ksunext",
        "com.kowx712.kernelsu",
        "com.sukisu.ultra",
        "com.resukisu.resukisu",
        "com.king.kernelsu",
        "com.dark.ksu.manager"
    )

    fun installed(context: Context): List<SuManager> {
        val pm = context.packageManager
        return runCatching {
            pm.getInstalledApplications(0)
                .asSequence()
                .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
                .filter { hasKsud(it) }
                .map { SuManager(it.packageName, it.loadLabel(pm).toString()) }
                .sortedBy { it.label.lowercase() }
                .toList()
        }.getOrDefault(emptyList())
    }

    fun savedPackage(context: Context): String? =
        prefs(context).getString(KEY_PACKAGE, null)

    fun select(context: Context, packageName: String) {
        prefs(context).edit().putString(KEY_PACKAGE, packageName).apply()
    }

    fun clearSelection(context: Context) {
        prefs(context).edit().remove(KEY_PACKAGE).apply()
    }

    fun selectedPackage(context: Context): String? {
        val saved = savedPackage(context) ?: return null
        return if (installed(context).any { it.packageName == saved }) saved
        else {
            clearSelection(context)
            null
        }
    }

    fun ksudLib(context: Context, packageName: String): String? {
        val app = runCatching {
            context.packageManager.getApplicationInfo(packageName, 0)
        }.getOrNull() ?: return null
        val lib = File(app.nativeLibraryDir ?: return null, "libksud.so")
        return if (lib.isFile) lib.absolutePath else null
    }

    /**
     * App uid of the manager for the caller's user. The kernel compares the
     * crowning appid against `uid % 100000`, so that is what the module needs.
     */
    fun uid(context: Context, packageName: String): Int? = runCatching {
        context.packageManager.getApplicationInfo(packageName, 0).uid
    }.getOrNull()

    fun disableModules(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DISABLE_MODULES, false)

    fun setDisableModules(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DISABLE_MODULES, enabled).apply()
    }

    fun autoSoftReboot(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_SOFT_REBOOT, true)

    fun setAutoSoftReboot(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_SOFT_REBOOT, enabled).apply()
    }

    fun advancedMode(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ADVANCED_MODE, false)

    fun setAdvancedMode(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ADVANCED_MODE, enabled).apply()
    }

    fun open(context: Context, packageName: String?): Boolean {
        val candidates = (listOfNotNull(packageName) + KNOWN).distinct()
        for (pkg in candidates) {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: continue
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return true
        }
        Toast.makeText(
            context,
            context.getString(R.string.manager_not_found),
            Toast.LENGTH_LONG
        ).show()
        return false
    }

    private fun hasKsud(app: ApplicationInfo): Boolean {
        val libDir = app.nativeLibraryDir
        if (!libDir.isNullOrEmpty() && File(libDir, "libksud.so").isFile) return true
        return apkHasKsud(app.sourceDir)
    }

    private fun apkHasKsud(path: String?): Boolean {
        if (path.isNullOrEmpty()) return false
        return runCatching {
            ZipFile(path).use { zip ->
                zip.getEntry("lib/arm64/libksud.so") != null ||
                    zip.getEntry("lib/arm64-v8a/libksud.so") != null
            }
        }.getOrDefault(false)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
