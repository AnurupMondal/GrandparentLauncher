package com.family.grandparentlauncher.util

import android.content.Context
import android.content.SharedPreferences
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthenticationManager @Inject constructor(
    private val context: Context
) {

    private val prefs: SharedPreferences by lazy {
        initializeEncryptedPrefs()
    }

    private fun initializeEncryptedPrefs(): SharedPreferences {
        return try {
            // Create or retrieve the MasterKey for encryption
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            // Create EncryptedSharedPreferences
            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Fallback to regular SharedPreferences if encryption fails
            android.util.Log.e("AuthenticationManager", "Failed to initialize EncryptedSharedPreferences, using regular SharedPreferences", e)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }.also {
            // Migrate existing data on first run
            migrateExistingData(it)
        }
    }

    private fun migrateExistingData(newPrefs: SharedPreferences) {
        try {
            // Check if migration has already been done
            if (newPrefs.getBoolean(PREF_MIGRATION_DONE, false)) {
                return
            }

            // Get old preferences (regular SharedPreferences)
            val oldPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            // Migrate PIN if it exists
            val oldEncryptedPin = oldPrefs.getString(PREF_PIN, null)
            if (oldEncryptedPin != null) {
                // Decode the old Base64 "encrypted" PIN
                try {
                    val decodedPin = String(android.util.Base64.decode(oldEncryptedPin, android.util.Base64.DEFAULT))
                    // Store the plain PIN in EncryptedSharedPreferences (it will be encrypted automatically)
                    newPrefs.edit().putString(PREF_PIN, decodedPin).apply()

                    // Clear the old data
                    oldPrefs.edit().remove(PREF_PIN).apply()

                    android.util.Log.i("AuthenticationManager", "Successfully migrated PIN from regular to EncryptedSharedPreferences")
                } catch (e: Exception) {
                    android.util.Log.e("AuthenticationManager", "Failed to migrate PIN data", e)
                }
            }

            // Mark migration as done
            newPrefs.edit().putBoolean(PREF_MIGRATION_DONE, true).apply()
        } catch (e: Exception) {
            android.util.Log.e("AuthenticationManager", "Failed to migrate existing data", e)
        }
    }
    
    fun authenticate(
        activity: FragmentActivity,
        settingsDataStore: SettingsDataStore,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val biometricAvailable = isBiometricAvailable()
        val pinEnabled = settingsDataStore.isPINEnabled()

        if (biometricAvailable && !pinEnabled) {
            // Use biometric authentication
            authenticateWithBiometric(activity, onSuccess, onError)
        } else if (pinEnabled && settingsDataStore.hasPIN()) {
            // Use PIN authentication
            authenticateWithPIN(activity, settingsDataStore, onSuccess, onError)
        } else if (biometricAvailable) {
            // Fallback to biometric if PIN is enabled but not set
            authenticateWithBiometric(activity, onSuccess, onError)
        } else {
            // No authentication method available
            onError("No authentication method available")
        }
    }

    fun authenticateWithBiometric(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onError("Authentication failed")
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Admin Access")
            .setSubtitle("Authenticate to access setup mode")
            .setNegativeButtonText("Cancel")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    fun authenticateWithPIN(
        activity: FragmentActivity,
        settingsDataStore: SettingsDataStore,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Check if PIN is set
        val storedPin = settingsDataStore.getPINCode()
        if (storedPin == null) {
            onError("PIN not set")
            return
        }

        // This should show a PIN entry dialog in the UI
        // For now, we'll show a placeholder - this needs to be implemented in the UI layer
        // The UI should call verifyPIN(pin) to check the entered PIN
        onError("PIN authentication not implemented in UI layer")
    }

    fun verifyEnteredPIN(enteredPin: String, settingsDataStore: SettingsDataStore): Boolean {
        val storedPin = settingsDataStore.getPINCode()
        return storedPin != null && verifyPIN(enteredPin)
    }
    
    fun setPIN(pin: String) {
        prefs.edit().putString(PREF_PIN, pin).apply()
    }

    /**
     * Emergency PIN reset - clears the stored PIN
     * This should only be used in recovery situations
     */
    fun resetPIN() {
        prefs.edit().remove(PREF_PIN).apply()
        android.util.Log.w("AuthenticationManager", "PIN has been reset for emergency recovery")
    }
    
    fun verifyPIN(pin: String): Boolean {
        val storedPin = prefs.getString(PREF_PIN, null) ?: return false
        return storedPin == pin
    }
    
    fun isBiometricAvailable(): Boolean {
        return androidx.biometric.BiometricManager.from(context)
            .canAuthenticate(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
            androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
    }

    companion object {
        private const val PREFS_NAME = "auth_prefs"
        private const val PREF_PIN = "pin"
        private const val PREF_MIGRATION_DONE = "migration_done"
    }
}

