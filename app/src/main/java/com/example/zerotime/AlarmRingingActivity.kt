package com.example.zerotime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.zerotime.timer.AlarmNotifier
import com.example.zerotime.timer.AlarmPlayer
import com.example.zerotime.timer.TimerAlarmScheduler

class AlarmRingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmNotifier.createChannel(this)
        AlarmPlayer.start(this)

        val label = intent.getStringExtra(TimerAlarmScheduler.EXTRA_LABEL) ?: "Timer"
        setContent {
            RingingTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StopAlarmScreen(
                        label = label,
                        onStopAlarm = { stopAlarmAndClose() }
                    )
                }
            }
        }
    }

    private fun stopAlarmAndClose() {
        AlarmPlayer.stop()
        AlarmNotifier.cancel(this)
        finish()
    }
}

@Composable
private fun RingingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            primary = Color(0xFFFFD54F),
            onPrimary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@Composable
private fun StopAlarmScreen(label: String, onStopAlarm: () -> Unit) {
    var showStopConfirm by remember { mutableStateOf(false) }

    BackHandler { showStopConfirm = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "ALARM TRIGGERED",
            color = Color(0xFFFF9800),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )
        Button(
            onClick = { showStopConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD54F),
                contentColor = Color.Black
            )
        ) {
            Text("STOP ALARM", color = Color.Black)
        }

        if (showStopConfirm) {
            CenteredStopDialog(
                title = "Stop alarm?",
                message = "Alarm sound will stop now.",
                confirmText = "Stop",
                dismissText = "Keep ringing",
                onConfirm = {
                    showStopConfirm = false
                    onStopAlarm()
                },
                onDismiss = { showStopConfirm = false }
            )
        }
    }
}

@Composable
private fun CenteredStopDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    width: Dp = 280.dp
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF1A1A1A),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .width(width)
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = message,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFD54F),
                        contentColor = Color.Black
                    )
                ) {
                    Text(confirmText, color = Color.Black)
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2B2B2B),
                        contentColor = Color.White
                    )
                ) {
                    Text(dismissText, color = Color.White)
                }
            }
        }
    }
}
