package com.example.zerotime

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.zerotime.timer.AlarmNotifier
import com.example.zerotime.timer.AlarmPlayer
import com.example.zerotime.timer.TimerAlarmScheduler
import com.example.zerotime.timer.TimerStore
import kotlinx.coroutines.delay
import java.util.Locale
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AlarmNotifier.createChannel(this)
        setContent {
            ZeroTimeApp()
        }
    }
}

@Composable
private fun ZeroTimeApp() {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            primary = Color(0xFFFFD54F),
            onPrimary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            TimerScreen()
        }
    }
}

@Composable
private fun TimerScreen() {
    val context = LocalContext.current
    val timerStore = remember { TimerStore(context) }
    var activeTimer by remember { mutableStateOf(timerStore.read()) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    var showCustomRunningConfirm by remember { mutableStateOf(false) }
    var showCustomSetDialog by remember { mutableStateOf(false) }
    var customHoursInput by remember { mutableStateOf("") }
    var customMinutesInput by remember { mutableStateOf("") }

    val notificationsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            toast(context, "Notifications enabled.")
        } else {
            toast(context, "Notifications are blocked on this device.")
        }
    }

    val exactAlarmSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        toast(context, "Returned from exact alarm settings.")
    }

    LaunchedEffect(Unit) {
        while (true) {
            activeTimer = timerStore.read()
            nowMillis = System.currentTimeMillis()
            delay(500)
        }
    }

    val remainingMillis = activeTimer?.let { it.triggerAtMillis - nowMillis } ?: 0L
    val countdownText = formatCountdown(remainingMillis)
    val presetWidthFraction = 0.96f
    val stopButtonExtraTop = LocalConfiguration.current.screenHeightDp.dp * 0.1f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "THIS TIMER",
            color = Color(0xFFFF9800),
            style = MaterialTheme.typography.headlineLarge
        )

        OutlinedCountdownText(
            text = countdownText
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val isRunning = activeTimer != null && remainingMillis > 0L
                if (isRunning) {
                    showCustomRunningConfirm = true
                } else {
                    customHoursInput = ""
                    customMinutesInput = ""
                    showCustomSetDialog = true
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.56f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFD54F),
                contentColor = Color.Black
            )
        ) {
            Text("custom", color = Color.Black, style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(presetWidthFraction),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TimerButton(
                    label = "5 seconds",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scheduleTimer(
                        context = context,
                        label = "5 seconds",
                        durationMillis = 5_000L,
                        notificationsLauncher = notificationsLauncher::launch,
                        exactAlarmSettingsLauncher = { exactAlarmSettingsLauncher.launch(it) }
                    )
                }
                TimerButton(
                    label = "5 minutes",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scheduleTimer(
                        context = context,
                        label = "5 minutes",
                        durationMillis = 5 * 60 * 1_000L,
                        notificationsLauncher = notificationsLauncher::launch,
                        exactAlarmSettingsLauncher = { exactAlarmSettingsLauncher.launch(it) }
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TimerButton(
                    label = "1 minute",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scheduleTimer(
                        context = context,
                        label = "1 minute",
                        durationMillis = 60 * 1_000L,
                        notificationsLauncher = notificationsLauncher::launch,
                        exactAlarmSettingsLauncher = { exactAlarmSettingsLauncher.launch(it) }
                    )
                }
                TimerButton(
                    label = "1 hour",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    scheduleTimer(
                        context = context,
                        label = "1 hour",
                        durationMillis = 60 * 60 * 1_000L,
                        notificationsLauncher = notificationsLauncher::launch,
                        exactAlarmSettingsLauncher = { exactAlarmSettingsLauncher.launch(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { showCancelConfirm = true },
            modifier = Modifier
                .padding(top = 18.dp + stopButtonExtraTop)
                .size(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB71C1C),
                contentColor = Color.White
            )
        ) {
            Text("X", color = Color.White)
        }

        if (showCancelConfirm) {
            CenteredConfirmDialog(
                title = "Stop timer?",
                message = "This will cancel the current timer/alarm.",
                confirmText = "Stop",
                dismissText = "Keep",
                onConfirm = {
                    TimerAlarmScheduler.cancel(context)
                    AlarmPlayer.stop()
                    AlarmNotifier.cancel(context)
                    showCancelConfirm = false
                    toast(context, "Timer canceled.")
                },
                onDismiss = { showCancelConfirm = false }
            )
        }

        if (showCustomRunningConfirm) {
            CenteredConfirmDialog(
                title = "Timer running",
                message = "Start a custom timer and replace the current one?",
                confirmText = "Continue",
                dismissText = "Cancel",
                onConfirm = {
                    showCustomRunningConfirm = false
                    customHoursInput = ""
                    customMinutesInput = ""
                    showCustomSetDialog = true
                },
                onDismiss = { showCustomRunningConfirm = false }
            )
        }

        if (showCustomSetDialog) {
            val hoursFocusRequester = remember { FocusRequester() }
            val minutesFocusRequester = remember { FocusRequester() }
            val keyboardController = LocalSoftwareKeyboardController.current

            LaunchedEffect(Unit) {
                hoursFocusRequester.requestFocus()
                keyboardController?.show()
            }

            Dialog(
                onDismissRequest = { showCustomSetDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Surface(
                        color = Color(0xFF1A1A1A),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(20.dp)
                                .width(320.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Set custom timer",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${normalizeHours(customHoursInput)} hours, ${normalizeMinutes(customMinutesInput)} minutes",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = customHoursInput,
                                    onValueChange = { value ->
                                        customHoursInput = sanitizeNumberInput(
                                            raw = value,
                                            maxDigits = 2,
                                            maxValue = 99
                                        )
                                        if (customHoursInput.length >= 2) {
                                            minutesFocusRequester.requestFocus()
                                        }
                                    },
                                    label = { Text("hours") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(hoursFocusRequester)
                                )
                                OutlinedTextField(
                                    value = customMinutesInput,
                                    onValueChange = { value ->
                                        customMinutesInput = sanitizeNumberInput(
                                            raw = value,
                                            maxDigits = 2,
                                            maxValue = 59
                                        )
                                    },
                                    label = { Text("minutes") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(minutesFocusRequester)
                                )
                            }
                            Button(
                                onClick = {
                                    val hours = normalizeHours(customHoursInput).toInt()
                                    val minutes = normalizeMinutes(customMinutesInput).toInt()
                                    if (hours == 0 && minutes < 1) {
                                        toast(context, "Minimum is 00 hours, 01 minutes.")
                                        return@Button
                                    }
                                    val millis = ((hours * 60L) + minutes.toLong()) * 60_000L
                                    scheduleTimer(
                                        context = context,
                                        label = "custom",
                                        durationMillis = millis,
                                        notificationsLauncher = notificationsLauncher::launch,
                                        exactAlarmSettingsLauncher = { exactAlarmSettingsLauncher.launch(it) }
                                    )
                                    showCustomSetDialog = false
                                    customHoursInput = ""
                                    customMinutesInput = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFFD54F),
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("set", color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutlinedCountdownText(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(0.9f),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                drawStyle = Stroke(width = 8f)
            )
        )
        Text(
            text = text,
            color = Color(0xFF8A2BE2),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        )
    }
}

@Composable
private fun TimerButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(68.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFD54F),
            contentColor = Color.Black
        )
    ) {
        Text(text = label, color = Color.Black, style = MaterialTheme.typography.titleMedium)
    }
}

private fun scheduleTimer(
    context: Context,
    label: String,
    durationMillis: Long,
    notificationsLauncher: (String) -> Unit,
    exactAlarmSettingsLauncher: (Intent) -> Unit
) {
    if (!hasNotificationPermission(context)) {
        notificationsLauncher(Manifest.permission.POST_NOTIFICATIONS)
        toast(context, "Allow notifications, then tap timer again.")
        return
    }

    if (!canScheduleExactAlarms(context)) {
        openExactAlarmSettings(context, exactAlarmSettingsLauncher)
        toast(context, "Enable exact alarms, then tap timer again.")
        return
    }

    try {
        TimerAlarmScheduler.schedule(context, durationMillis, label)
        toast(context, "$label timer started.")
    } catch (_: SecurityException) {
        openExactAlarmSettings(context, exactAlarmSettingsLauncher)
        toast(context, "Exact alarm permission required. Enable it, then retry.")
    }
}

private fun formatCountdown(millis: Long): String {
    if (millis <= 0L) {
        return "00:00:00"
    }
    val totalSeconds = ((millis.coerceAtLeast(0L) + 999L) / 1_000L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

private fun sanitizeNumberInput(raw: String, maxDigits: Int, maxValue: Int): String {
    val digits = raw.filter { it.isDigit() }.take(maxDigits)
    if (digits.isEmpty()) {
        return ""
    }
    val value = digits.toIntOrNull() ?: 0
    return value.coerceAtMost(maxValue).toString().padStart(digits.length, '0')
}

private fun normalizeHours(raw: String): String {
    val value = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
    return value.coerceIn(0, 99).toString().padStart(2, '0')
}

private fun normalizeMinutes(raw: String): String {
    val value = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
    return value.coerceIn(0, 59).toString().padStart(2, '0')
}

@Composable
private fun CenteredConfirmDialog(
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(message, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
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

private fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return true
    }
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
}

private fun canScheduleExactAlarms(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return true
    }
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    return alarmManager?.canScheduleExactAlarms() == true
}

private fun openExactAlarmSettings(
    context: Context,
    exactAlarmSettingsLauncher: (Intent) -> Unit
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return
    }
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = Uri.parse("package:${context.packageName}")
    }
    exactAlarmSettingsLauncher(intent)
}

private fun toast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

@Preview(showBackground = true)
@Composable
private fun TimerScreenPreview() {
    ZeroTimeApp()
}
