package com.example.zerotime.timer

import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build

object AlarmPlayer {
    private var ringtone: Ringtone? = null

    fun start(context: Context) {
        if (ringtone?.isPlaying == true) {
            return
        }
        val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return

        val newRingtone = RingtoneManager.getRingtone(context.applicationContext, alarmUri) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            newRingtone.isLooping = true
        }
        newRingtone.play()
        ringtone = newRingtone
    }

    fun stop() {
        ringtone?.stop()
        ringtone = null
    }
}

