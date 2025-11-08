package com.family.grandparentlauncher.service

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.content.ContextCompat

class PhoneStateService : Service() {

    private lateinit var telephonyManager: TelephonyManager
    private lateinit var phoneStateListener: PhoneStateListener
    private lateinit var phoneStateReceiver: PhoneStateReceiver
    private var isIncoming = false
    private var usingTelephonyManager = true

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "PhoneStateService created")

        // Try TelephonyManager approach first (works on older Android versions)
        try {
            telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            phoneStateListener = object : PhoneStateListener() {
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    Log.d(TAG, "Call state changed: $state, number: $phoneNumber")
                    handleCallStateChange(state)
                }
            }

            // Register the listener
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
            Log.d(TAG, "PhoneStateListener registered successfully")
            usingTelephonyManager = true

        } catch (e: Exception) {
            Log.w(TAG, "TelephonyManager.listen() failed, trying BroadcastReceiver approach: ${e.message}")

            // Fallback to BroadcastReceiver approach for newer Android versions
            try {
                phoneStateReceiver = PhoneStateReceiver()
                val filter = IntentFilter().apply {
                    addAction("android.intent.action.PHONE_STATE")
                    addAction("android.intent.action.NEW_OUTGOING_CALL")
                }
                registerReceiver(phoneStateReceiver, filter)
                Log.d(TAG, "PhoneStateReceiver registered as fallback")
                usingTelephonyManager = false

            } catch (e2: Exception) {
                Log.e(TAG, "Both TelephonyManager and BroadcastReceiver approaches failed: ${e2.message}")
            }
        }
    }

    private fun handleCallStateChange(state: Int) {
        when (state) {
            TelephonyManager.CALL_STATE_RINGING -> {
                isIncoming = true
                Log.d(TAG, "Phone is ringing - incoming call detected")
            }

            TelephonyManager.CALL_STATE_OFFHOOK -> {
                if (isIncoming) {
                    Log.d(TAG, "Incoming call answered - enabling speakerphone")
                    enableSpeakerphone()
                    isIncoming = false // Reset for next call
                } else {
                    Log.d(TAG, "Outgoing call connected - enabling speakerphone")
                    enableSpeakerphone()
                }
            }

            TelephonyManager.CALL_STATE_IDLE -> {
                isIncoming = false
                Log.d(TAG, "Call ended - resetting state")
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "PhoneStateService started")
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()

        try {
            if (usingTelephonyManager && ::telephonyManager.isInitialized && ::phoneStateListener.isInitialized) {
                // Unregister the TelephonyManager listener
                telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
                Log.d(TAG, "TelephonyManager listener unregistered")
            }

            if (!usingTelephonyManager && ::phoneStateReceiver.isInitialized) {
                // Unregister the BroadcastReceiver
                unregisterReceiver(phoneStateReceiver)
                Log.d(TAG, "BroadcastReceiver unregistered")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during cleanup: ${e.message}")
        }

        Log.d(TAG, "PhoneStateService destroyed")
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null // Not a bound service
    }

    private fun enableSpeakerphone() {
        try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

            // Request audio focus first
            val result = audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_VOICE_CALL,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
            )

            if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                // Set audio mode to communication
                audioManager.mode = AudioManager.MODE_IN_COMMUNICATION

                // Enable speakerphone
                audioManager.isSpeakerphoneOn = true

                Log.d(TAG, "Speakerphone enabled successfully")
            } else {
                Log.w(TAG, "Audio focus not granted, speakerphone not enabled")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to enable speakerphone: ${e.message}", e)
        }
    }

    companion object {
        private const val TAG = "PhoneStateService"
    }

    /**
     * BroadcastReceiver fallback for phone state changes on newer Android versions
     * where TelephonyManager.listen() may be restricted
     */
    private inner class PhoneStateReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                "android.intent.action.PHONE_STATE" -> {
                    val state = intent.getStringExtra("state")
                    val phoneNumber = intent.getStringExtra("incoming_number")

                    Log.d(TAG, "Phone state broadcast received: $state, number: $phoneNumber")

                    when (state) {
                        "RINGING" -> {
                            isIncoming = true
                            Log.d(TAG, "Phone is ringing - incoming call detected (broadcast)")
                        }
                        "OFFHOOK" -> {
                            if (isIncoming) {
                                Log.d(TAG, "Incoming call answered - enabling speakerphone (broadcast)")
                                enableSpeakerphone()
                                isIncoming = false
                            } else {
                                Log.d(TAG, "Outgoing call connected - enabling speakerphone (broadcast)")
                                enableSpeakerphone()
                            }
                        }
                        "IDLE" -> {
                            isIncoming = false
                            Log.d(TAG, "Call ended - resetting state (broadcast)")
                        }
                    }
                }
                "android.intent.action.NEW_OUTGOING_CALL" -> {
                    // This indicates an outgoing call is being made
                    isIncoming = false
                    Log.d(TAG, "Outgoing call started (broadcast)")
                }
            }
        }
    }
}


