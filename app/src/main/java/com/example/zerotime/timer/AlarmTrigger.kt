package com.example.zerotime.timer

import android.content.Context
import android.content.Intent
import com.example.zerotime.AlarmRingingActivity

object AlarmTrigger {
    fun fire(context: Context, label: String, triggerAtMillis: Long) {
        AlarmPlayer.start(context)
        AlarmNotifier.showAlarmNotification(context, label, triggerAtMillis)

        val stopScreenIntent = Intent(context, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TimerAlarmScheduler.EXTRA_LABEL, label)
            putExtra(TimerAlarmScheduler.EXTRA_TRIGGER_AT, triggerAtMillis)
        }
        runCatching { context.startActivity(stopScreenIntent) }
    }
}

