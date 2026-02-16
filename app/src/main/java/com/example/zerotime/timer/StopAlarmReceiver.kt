package com.example.zerotime.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class StopAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmNotifier.ACTION_STOP_ALARM) {
            return
        }
        AlarmPlayer.stop()
        AlarmNotifier.cancel(context)
    }
}

