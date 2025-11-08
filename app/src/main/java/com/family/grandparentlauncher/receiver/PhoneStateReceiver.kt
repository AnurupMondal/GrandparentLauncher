package com.family.grandparentlauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.telephony.TelephonyManager
import android.util.Log
import com.family.grandparentlauncher.util.MissedCallStore

class PhoneStateReceiver : BroadcastReceiver() {

    private var lastState = TelephonyManager.CALL_STATE_IDLE
    private var isIncoming = false
    private var incomingNumber: String? = null

    override fun onReceive(context: Context, intent: Intent) {
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
        val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

        Log.d(TAG, "Phone state changed: $state, incoming number: $incomingNumber")

        when (state) {
            TelephonyManager.EXTRA_STATE_RINGING -> {
                isIncoming = true
                this.incomingNumber = incomingNumber
                Log.d(TAG, "Phone is ringing - incoming call detected from: $incomingNumber")
            }
            TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                if (isIncoming) {
                    Log.d(TAG, "Incoming call answered - enabling speakerphone")
                    // Enable speakerphone for incoming calls when answered
                    enableSpeakerphone(context)
                }
            }
            TelephonyManager.EXTRA_STATE_IDLE -> {
                // Check if this was a missed call (ringing -> idle without offhook)
                if (isIncoming && incomingNumber != null) {
                    Log.d(TAG, "Detected missed call from: $incomingNumber")
                    MissedCallStore.addMissedCall(context, incomingNumber!!)
                    // Broadcast update to refresh UI
                    val updateIntent = Intent("com.family.grandparentlauncher.MISSED_CALL_UPDATE")
                    context.sendBroadcast(updateIntent)
                }
                isIncoming = false
                this.incomingNumber = null
                Log.d(TAG, "Call ended - resetting state")
            }
        }
    }

    private fun enableSpeakerphone(context: Context) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.isSpeakerphoneOn = true
            Log.d(TAG, "Speakerphone enabled for incoming call")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to enable speakerphone for incoming call: ${e.message}", e)
        }
    }

    companion object {
        private const val TAG = "PhoneStateReceiver"
    }
}
