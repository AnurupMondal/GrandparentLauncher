package com.family.grandparentlauncher.domain.usecase

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.family.grandparentlauncher.data.repository.Result
import javax.inject.Inject

class MakeCallUseCase @Inject constructor(
    private val context: Context
) {
    suspend operator fun invoke(phoneNumber: String): Result<Unit> {
        // Validate phone number
        if (phoneNumber.isBlank()) {
            return Result.Error("Phone number cannot be empty")
        }

        // Check for CALL_PHONE permission
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CALL_PHONE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            return Result.Error("CALL_PHONE permission is required. Please grant the permission in app settings.")
        }

        // Create call intent
        val callIntent = Intent(Intent.ACTION_CALL).apply {
            data = Uri.parse("tel:$phoneNumber")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        return try {
            // Add some debugging
            android.util.Log.d("MakeCallUseCase", "Attempting to call: $phoneNumber")
            context.startActivity(callIntent)
            android.util.Log.d("MakeCallUseCase", "Call intent started successfully")

            // Note: Speakerphone is now handled by PhoneStateService
            // which monitors call state and enables speakerphone when call connects

            Result.Success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("MakeCallUseCase", "Failed to make call: ${e.message}", e)
            Result.Error("Failed to make call: ${e.message}")
        }
    }
}

