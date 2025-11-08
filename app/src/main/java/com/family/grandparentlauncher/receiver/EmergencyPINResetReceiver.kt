package com.family.grandparentlauncher.receiver

import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

/**
 * Emergency PIN Reset Receiver
 *
 * Listens for emergency PIN reset broadcasts and clears all PIN authentication.
 * This is a security feature for recovery situations when users forget their PIN.
 *
 * Usage from ADB:
 * adb shell am broadcast -a com.family.grandparentlauncher.EMERGENCY_PIN_RESET --es confirmation "CONFIRM_RESET"
 */
class EmergencyPINResetReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_EMERGENCY_PIN_RESET) {
            val confirmation = intent.getStringExtra(EXTRA_CONFIRMATION)

            if (confirmation == CONFIRMATION_CODE && isDeviceOwner(context)) {
                performEmergencyPINReset(context)
            } else {
                Log.w(TAG, "Emergency PIN reset attempted without proper confirmation code or device owner privileges")
            }
        }
    }

    private fun performEmergencyPINReset(context: Context) {
        try {
            // Clear PIN from AuthenticationManager preferences
            val authPrefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
            authPrefs.edit().remove("pin").apply()

            // Clear PIN from SettingsDataStore preferences
            val settingsPrefs = context.getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
            settingsPrefs.edit().remove("pin_code").apply()

            // Also disable PIN authentication
            settingsPrefs.edit().putBoolean("pin_enabled", false).apply()

            Log.w(TAG, "EMERGENCY PIN RESET performed - all PIN authentication cleared")

            // Show notification to user (if possible)
            try {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                val notification = android.app.Notification.Builder(context, "emergency")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle("PIN Reset Complete")
                    .setContentText("All PIN authentication has been cleared for recovery")
                    .setAutoCancel(true)
                    .build()

                notificationManager.notify(9999, notification)
            } catch (e: Exception) {
                Log.w(TAG, "Could not show notification for PIN reset", e)
            }

            // Show toast if context allows
            try {
                android.widget.Toast.makeText(
                    context,
                    "PIN authentication has been reset for emergency recovery",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Log.w(TAG, "Could not show toast for PIN reset", e)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to perform emergency PIN reset", e)
        }
    }

    private fun isDeviceOwner(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                val devicePolicyManager = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                devicePolicyManager.isDeviceOwnerApp(context.packageName)
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check device owner status", e)
            false
        }
    }

    companion object {
        private const val TAG = "EmergencyPINResetReceiver"
        const val ACTION_EMERGENCY_PIN_RESET = "com.family.grandparentlauncher.EMERGENCY_PIN_RESET"
        const val EXTRA_CONFIRMATION = "confirmation"
        const val CONFIRMATION_CODE = "CONFIRM_RESET"
    }
}

