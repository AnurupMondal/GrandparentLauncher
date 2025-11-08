package com.family.grandparentlauncher.util

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.family.grandparentlauncher.receiver.DeviceAdminReceiver
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KioskModeManager @Inject constructor(
    private val context: Context,
    private val devicePolicyManager: DevicePolicyManager
) {
    
    private val adminComponent: ComponentName by lazy {
        ComponentName(context, DeviceAdminReceiver::class.java)
    }
    
    fun isDeviceAdminEnabled(): Boolean {
        val isActive = devicePolicyManager.isAdminActive(adminComponent)
        android.util.Log.d("KioskModeManager", "isDeviceAdminEnabled: $isActive")
        return isActive
    }

    fun getDeviceAdminComponent(): android.content.ComponentName {
        return adminComponent
    }

    // **REPLICATE THIS INTO YOUR EXISTING CODEBASE**
    // Check if app is set as device owner (required for full kiosk functionality)
    fun isDeviceOwner(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            devicePolicyManager.isDeviceOwnerApp(context.packageName)
        } else {
            false
        }
    }
    
    fun requestDeviceAdmin(activity: Activity) {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Device admin access is required to enable kiosk mode and prevent users from exiting the app.")
        }
        activity.startActivityForResult(intent, REQUEST_CODE_ENABLE_ADMIN)
    }

    /**
     * Checks if the current app is in the lock task packages list.
     */
    fun isAppInLockTaskPackages(): Boolean {
        return try {
            if (isDeviceOwner()) {
                val packages = devicePolicyManager.getLockTaskPackages(adminComponent)
                val isInPackages = packages.contains(context.packageName)
                android.util.Log.d(TAG, "App in lock task packages: $isInPackages")
                isInPackages
            } else {
                false
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Failed to check lock task packages: ${e.message}", e)
            false
        }
    }

    /**
     * Sets up lock task packages for kiosk mode when device owner privileges are available.
     * This allows the app to run in lock task mode and prevents access to other apps.
     */
    fun setupLockTaskPackages(): Boolean {
        return try {
            if (isDeviceOwner()) {
                val packages = arrayOf(context.packageName)
                devicePolicyManager.setLockTaskPackages(adminComponent, packages)
                android.util.Log.d(TAG, "Lock task packages set successfully for device owner")
                true
            } else {
                android.util.Log.w(TAG, "Cannot set lock task packages - not device owner")
                false
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Failed to set lock task packages: ${e.message}", e)
            false
        }
    }
    
    fun startLockTask(activity: Activity) {
        if (isDeviceOwner() && isAppInLockTaskPackages()) {
            try {
                activity.startLockTask()
                Log.d(TAG, "Lock task started successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start lock task: ${e.message}", e)
                Log.i(TAG, "Lock task failed - proceeding with overlay-based kiosk mode")
            }
        } else {
            Log.i(TAG, "Lock task not permitted - proceeding with overlay-based kiosk mode")
        }
    }
    
    fun stopLockTask(activity: Activity) {
        if (isLockTaskModeActive()) {
            activity.stopLockTask()
        }
    }
    
    fun isLockTaskModeActive(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            activityManager.isInLockTaskMode
        } else {
            false
        }
    }

    /**
     * Exits kiosk mode by stopping lock task and clearing lock task packages.
     * This should only be called by administrators.
     */
    fun exitKioskMode(activity: Activity): Boolean {
        return try {
            // Stop lock task mode
            if (isLockTaskModeActive()) {
                activity.stopLockTask()
                android.util.Log.d(TAG, "Lock task stopped")
            }

            // Clear lock task packages if device owner
            if (isDeviceOwner()) {
                devicePolicyManager.setLockTaskPackages(adminComponent, arrayOf())
                android.util.Log.d(TAG, "Lock task packages cleared")
            }

            // Re-enable status bar if it was disabled
            enableStatusBar()

            // Re-enable recents button if it was disabled
            enableRecentsButton()

            android.util.Log.i(TAG, "Kiosk mode exited successfully")
            true
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Failed to exit kiosk mode: ${e.message}", e)
            false
        }
    }

    /**
     * Disables the status bar (notification tray) completely.
     * This requires device admin privileges and should only be used in kiosk mode.
     */
    fun disableStatusBar() {
        if (isDeviceAdminEnabled()) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // Android 11+ (API 30+) - use setStatusBarDisabled
                    devicePolicyManager.setStatusBarDisabled(adminComponent, true)
                    android.util.Log.d(TAG, "Status bar disabled using setStatusBarDisabled()")
                } else {
                    // For older versions, we rely on immersive mode and other restrictions
                    android.util.Log.d(TAG, "Status bar disable not available on this Android version")
                }
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Failed to disable status bar: ${e.message}", e)
            }
        } else {
            android.util.Log.w(TAG, "Cannot disable status bar - device admin not enabled")
        }
    }

    /**
     * Re-enables the status bar if it was previously disabled.
     */
    fun enableStatusBar() {
        if (isDeviceAdminEnabled()) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    devicePolicyManager.setStatusBarDisabled(adminComponent, false)
                    android.util.Log.d(TAG, "Status bar re-enabled")
                }
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Failed to enable status bar: ${e.message}", e)
            }
        }
    }

    /**
     * Disables the recents/overview button completely.
     * This requires device admin privileges and should only be used in kiosk mode.
     */
    fun disableRecentsButton() {
        if (isDeviceAdminEnabled()) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    // Disable the overview button using keyguard disabled features
                    devicePolicyManager.setKeyguardDisabledFeatures(
                        adminComponent,
                        DevicePolicyManager.KEYGUARD_DISABLE_TRUST_AGENTS or
                        DevicePolicyManager.KEYGUARD_DISABLE_FINGERPRINT or
                        DevicePolicyManager.KEYGUARD_DISABLE_FACE
                    )
                    android.util.Log.d(TAG, "Recents button disabled using keyguard disabled features")
                }

                // Also try to disable system navigation features if available
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    // This disables the overview button specifically
                    devicePolicyManager.setLockTaskFeatures(
                        adminComponent,
                        DevicePolicyManager.LOCK_TASK_FEATURE_NONE
                    )
                    android.util.Log.d(TAG, "Lock task features set to disable overview button")
                }

            } catch (e: Exception) {
                android.util.Log.e(TAG, "Failed to disable recents button: ${e.message}", e)
            }
        } else {
            android.util.Log.w(TAG, "Cannot disable recents button - device admin not enabled")
        }
    }

    /**
     * Re-enables the recents/overview button if it was previously disabled.
     */
    fun enableRecentsButton() {
        if (isDeviceAdminEnabled()) {
            try {
                // Reset keyguard disabled features
                devicePolicyManager.setKeyguardDisabledFeatures(adminComponent, 0)
                android.util.Log.d(TAG, "Recents button re-enabled")
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Failed to enable recents button: ${e.message}", e)
            }
        }
    }

    private val activityManager: android.app.ActivityManager
        get() = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager

    companion object {
        private const val TAG = "KioskModeManager"
        const val REQUEST_CODE_ENABLE_ADMIN = 1001
    }
}

