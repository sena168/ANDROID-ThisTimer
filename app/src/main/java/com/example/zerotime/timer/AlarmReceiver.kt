package com.example.zerotime.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TimerAlarmScheduler.ACTION_TIMER_ALARM) {
            return
        }

        val label = intent.getStringExtra(TimerAlarmScheduler.EXTRA_LABEL) ?: "Timer"
        val triggerAt = intent.getLongExtra(
            TimerAlarmScheduler.EXTRA_TRIGGER_AT,
            System.currentTimeMillis()
        )
        TimerStore(context).clear()
        AlarmTrigger.fire(context, label, triggerAt)
    }
}
