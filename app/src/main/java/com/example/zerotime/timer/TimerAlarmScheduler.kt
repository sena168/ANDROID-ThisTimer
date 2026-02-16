package com.example.zerotime.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.zerotime.MainActivity

object TimerAlarmScheduler {
    private const val REQUEST_CODE_TIMER = 4001
    const val ACTION_TIMER_ALARM = "com.example.zerotime.action.TIMER_ALARM"
    const val EXTRA_LABEL = "extra_label"
    const val EXTRA_TRIGGER_AT = "extra_trigger_at"

    fun schedule(context: Context, durationMillis: Long, label: String): ActiveTimer {
        val triggerAt = System.currentTimeMillis() + durationMillis
        val timer = ActiveTimer(triggerAtMillis = triggerAt, label = label)
        scheduleAt(context, timer)
        TimerStore(context).save(timer)
        return timer
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(alarmPendingIntent(context, label = "", triggerAt = 0L))
        TimerStore(context).clear()
    }

    fun rescheduleAfterBoot(context: Context) {
        val timer = TimerStore(context).read() ?: return
        val now = System.currentTimeMillis()
        if (timer.triggerAtMillis <= now) {
            TimerStore(context).clear()
            AlarmTrigger.fire(context, timer.label, timer.triggerAtMillis)
            return
        }
        scheduleAt(context, timer)
    }

    private fun scheduleAt(context: Context, timer: ActiveTimer) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_TIMER,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmClockInfo = AlarmManager.AlarmClockInfo(timer.triggerAtMillis, openAppPendingIntent)
        alarmManager.setAlarmClock(alarmClockInfo, alarmPendingIntent(context, timer.label, timer.triggerAtMillis))
    }

    private fun alarmPendingIntent(context: Context, label: String, triggerAt: Long): PendingIntent {
        val alarmIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TIMER_ALARM
            putExtra(EXTRA_LABEL, label)
            putExtra(EXTRA_TRIGGER_AT, triggerAt)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TIMER,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
