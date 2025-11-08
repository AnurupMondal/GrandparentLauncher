package com.family.grandparentlauncher.util

import android.content.Context

object MissedCallStore {

    const val PREF_NAME = "missed_calls"

    fun addMissedCall(context: Context, number: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val count = prefs.getInt(number, 0)
        prefs.edit().putInt(number, count + 1).apply()
    }

    fun clearMissedCall(context: Context, number: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(number).apply()
    }

    fun getMissedCallCount(context: Context, number: String): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(number, 0)
    }

    fun hasMissedCall(context: Context, number: String): Boolean {
        return getMissedCallCount(context, number) > 0
    }

    fun getAllMissedCalls(context: Context): Map<String, Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.all.mapValues { (key, value) ->
            (value as? Int) ?: 0
        }.filterValues { it > 0 }
    }

    fun clearAllMissedCalls(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
