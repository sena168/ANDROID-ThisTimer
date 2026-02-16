# ZeroTime Android App

This repository contains a native Android timer app using Kotlin + Jetpack Compose.

## Current behavior

- Main screen is dark with title `THIS TIMER` and four timer buttons: `5 seconds`, `1 minute`, `5 minutes`, `1 hour`.
- Button style: yellow buttons with black text, black background, orange title.
- Uses Android `AlarmManager` exact alarm (`setAlarmClock`) so timer survives app swipe-close.
- Persists timer state and restores after reboot via `BOOT_COMPLETED`.
- When timer triggers, app opens a stop-alarm screen with a `STOP ALARM` button.
- On some devices (including many Samsung builds), user must allow exact alarms once.

## Reliability notes (important)

- If the phone is fully powered off at trigger time, Android cannot ring while off.  
  On next boot, this app detects missed timer and triggers notification immediately.
- If user force-stops the app from system settings, Android blocks alarms/receivers until app is opened again.

## One-time setup on your PC

1. Install Android Studio.
2. In Android Studio SDK Manager, install:
   - Android SDK Platform 34
   - Android SDK Build-Tools 34.x
   - Android SDK Platform-Tools
   - Android SDK Command-line Tools
3. Ensure JDK 17 is available in your shell (`java -version`).
4. Ensure your phone is connected and visible in `adb devices`.

## Local environment variables (PowerShell session)

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot"
$env:Path = "$env:JAVA_HOME\bin;C:\platform-tools;$env:Path"
```

If `local.properties` is missing, create it in the repo root:

```properties
sdk.dir=C\:\\Users\\<YOUR_WINDOWS_USER>\\AppData\\Local\\Android\\Sdk
```

## First install (from project root)

From project root:

```powershell
.\gradlew.bat installDebug
```

Then launch app on device:

```powershell
adb shell monkey -p com.example.zerotime -c android.intent.category.LAUNCHER 1
```

## One-command dev loop (recommended)

From project root:

```powershell
.\scripts\install-debug.ps1
```

That command:

1. sets `JAVA_HOME` for the current shell,
2. runs `installDebug`,
3. launches the app on your connected phone.

On each code change, run the same script again.
