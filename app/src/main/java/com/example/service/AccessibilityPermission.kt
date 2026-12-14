package com.example.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils
import android.util.Log

/**
 * Reports the real enabled/disabled state of [FocusAccessibilityService].
 *
 * The status is read from the system rather than cached, so the UI can never claim a
 * permission the user has not actually granted — a revoked service must show as off the
 * moment the user returns from Settings.
 */
object AccessibilityPermission {

    private const val TAG = "FocusGuardA11yPerm"

    enum class Status {
        /** Service is enabled and running. */
        GRANTED,

        /** Service is declared but the user has not switched it on. */
        DENIED
    }

    fun status(context: Context): Status =
        if (isServiceEnabled(context)) Status.GRANTED else Status.DENIED

    fun isServiceEnabled(context: Context): Boolean {
        val expected = ComponentName(context.applicationContext, FocusAccessibilityService::class.java)

        val enabledServices = try {
            Settings.Secure.getString(
                context.applicationContext.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
        } catch (e: Exception) {
            Log.w(TAG, "Could not read enabled accessibility services", e)
            null
        } ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':').apply { setString(enabledServices) }
        while (splitter.hasNext()) {
            val component = ComponentName.unflattenFromString(splitter.next())
            if (component == expected) return true
        }
        return false
    }

    /**
     * Opens the system Accessibility settings. FocusGuard cannot grant this itself —
     * the user must switch the service on, which is the correct trust boundary for a
     * permission this broad.
     */
    fun openAccessibilitySettings(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Could not open accessibility settings", e)
        }
    }

    /**
     * Opens App Info settings.
     * Crucial for Android 13+ (API 33+) where sideloaded apps have Accessibility
     * greyed out under "Restricted settings". Users must tap the 3 dots in App Info
     * and choose "Allow restricted settings" before the toggle can be activated.
     */
    fun openAppInfoSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = android.net.Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Could not open app details settings", e)
        }
    }

    /**
     * Requests ignoring battery optimizations or opens battery settings so OEM skins
     * (Xiaomi, Samsung, Vivo, Oppo, OnePlus) do not kill the background accessibility service.
     */
    fun openBatteryOptimizationSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                openAppInfoSettings(context)
            } catch (ignored: Exception) {
                Log.e(TAG, "Could not open battery settings", ignored)
            }
        }
    }
}
