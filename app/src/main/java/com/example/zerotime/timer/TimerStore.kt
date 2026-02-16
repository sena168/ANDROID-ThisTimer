package com.example.zerotime.timer

import android.content.Context

data class ActiveTimer(
    val triggerAtMillis: Long,
    val label: String
)

class TimerStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun save(timer: ActiveTimer) {
        prefs.edit()
            .putLong(KEY_TRIGGER_AT, timer.triggerAtMillis)
            .putString(KEY_LABEL, timer.label)
            .putBoolean(KEY_ACTIVE, true)
            .apply()
    }

    fun read(): ActiveTimer? {
        if (!prefs.getBoolean(KEY_ACTIVE, false)) {
            return null
        }
        val triggerAt = prefs.getLong(KEY_TRIGGER_AT, 0L)
        if (triggerAt <= 0L) {
            return null
        }
        val label = prefs.getString(KEY_LABEL, "Timer") ?: "Timer"
        return ActiveTimer(triggerAtMillis = triggerAt, label = label)
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_TRIGGER_AT)
            .remove(KEY_LABEL)
            .putBoolean(KEY_ACTIVE, false)
            .apply()
    }

    companion object {
        private const val PREF_NAME = "persistent_timer_store"
        private const val KEY_ACTIVE = "key_active"
        private const val KEY_TRIGGER_AT = "key_trigger_at"
        private const val KEY_LABEL = "key_label"
    }
}

