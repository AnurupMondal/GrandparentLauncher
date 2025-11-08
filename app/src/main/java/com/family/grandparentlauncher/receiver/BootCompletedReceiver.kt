package com.family.grandparentlauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import com.family.grandparentlauncher.MainActivity

class BootCompletedReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || 
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            
            Log.d(TAG, "Boot completed, checking if kiosk mode should auto-start")
            
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val shouldAutoStart = prefs.getBoolean(PREF_AUTO_START, true)
            
            if (shouldAutoStart) {
                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                context.startActivity(launchIntent)
                Log.d(TAG, "MainActivity launched after boot")
            } else {
                Log.d(TAG, "Auto-start disabled, skipping launch")
            }
        }
    }
    
    companion object {
        private const val TAG = "BootCompletedReceiver"
        private const val PREFS_NAME = "app_prefs"
        private const val PREF_AUTO_START = "auto_start_on_boot"
    }
}

