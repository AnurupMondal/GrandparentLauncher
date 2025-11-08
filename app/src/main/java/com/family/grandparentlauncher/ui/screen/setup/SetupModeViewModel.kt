package com.family.grandparentlauncher.ui.screen.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.family.grandparentlauncher.util.KioskModeManager
import com.family.grandparentlauncher.util.SettingsDataStore
import com.family.grandparentlauncher.util.VoiceFeedbackManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupModeViewModel @Inject constructor(
    private val kioskModeManager: KioskModeManager,
    val settingsDataStore: SettingsDataStore,
    val voiceFeedbackManager: VoiceFeedbackManager
) : ViewModel() {

    fun exitKioskMode(activity: android.app.Activity) {
        viewModelScope.launch {
            try {
                // Stop lock task mode
                kioskModeManager.stopLockTask(activity)

                // Re-enable status bar if it was disabled
                kioskModeManager.enableStatusBar()

                // Clear default launcher setting to allow user to choose another launcher
                clearDefaultLauncherSetting(activity)

                // Mark kiosk mode as exited in shared preferences
                // This will prevent MainActivity from auto-re-entering kiosk mode
                val prefs = activity.getSharedPreferences("kiosk_prefs", android.content.Context.MODE_PRIVATE)
                prefs.edit().putBoolean("kiosk_mode_exited", true).apply()

                android.util.Log.d("SetupModeViewModel", "Kiosk mode exited successfully - default launcher cleared and marked as exited")

                // Finish the activity to exit completely
                activity.finish()

            } catch (e: Exception) {
                android.util.Log.e("SetupModeViewModel", "Failed to exit kiosk mode: ${e.message}", e)
            }
        }
    }

    /**
     * Attempts to clear the default launcher setting for this app
     * This allows the system to prompt the user to choose a default launcher
     */
    private fun clearDefaultLauncherSetting(activity: android.app.Activity) {
        try {
            // Method 1: Try to clear package preferred activities (deprecated but may still work)
            val pm = activity.packageManager
            pm.clearPackagePreferredActivities(activity.packageName)
            android.util.Log.d("SetupModeViewModel", "Attempted to clear package preferred activities")

            // Method 2: Try to launch the system home settings to let user choose
            try {
                val intent = android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
                android.util.Log.d("SetupModeViewModel", "Launched home settings for user to choose default launcher")
            } catch (e: Exception) {
                android.util.Log.w("SetupModeViewModel", "Could not launch home settings: ${e.message}")
                // Method 3: Fallback - show a toast with instructions
                showDefaultLauncherResetInstructions(activity)
            }

        } catch (e: Exception) {
            android.util.Log.e("SetupModeViewModel", "Failed to clear default launcher setting: ${e.message}", e)
            showDefaultLauncherResetInstructions(activity)
        }
    }

    /**
     * Shows instructions to the user on how to manually reset the default launcher
     */
    private fun showDefaultLauncherResetInstructions(activity: android.app.Activity) {
        val instructions = """
            To reset the default launcher:
            1. Go to Settings > Apps > Default apps
            2. Tap "Home app"
            3. Choose your preferred launcher
        """.trimIndent()

        android.widget.Toast.makeText(
            activity,
            "Please reset default launcher in Settings > Apps > Default apps > Home app",
            android.widget.Toast.LENGTH_LONG
        ).show()

        android.util.Log.i("SetupModeViewModel", "Displayed manual launcher reset instructions to user")
    }

    fun reEnterKioskMode(activity: android.app.Activity) {
        viewModelScope.launch {
            try {
                // Clear the kiosk exit flag to allow re-entry
                val prefs = activity.getSharedPreferences("kiosk_prefs", android.content.Context.MODE_PRIVATE)
                prefs.edit().putBoolean("kiosk_mode_exited", false).apply()

                android.util.Log.d("SetupModeViewModel", "Kiosk mode re-entry enabled - flag cleared")

                // Restart the activity to trigger kiosk mode
                activity.recreate()

            } catch (e: Exception) {
                android.util.Log.e("SetupModeViewModel", "Failed to re-enter kiosk mode: ${e.message}", e)
            }
        }
    }

    /**
     * Checks if this app is currently set as the default launcher
     */
    fun isDefaultLauncher(activity: android.app.Activity): Boolean {
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN)
        intent.addCategory(android.content.Intent.CATEGORY_HOME)
        val resolveInfo = activity.packageManager.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == activity.packageName
    }
}

