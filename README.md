# Neon Charging Clock

An Android home-screen clock widget inspired by the supplied neon reference: a dark glass panel, a large magenta/cyan clock, weekday and date, a glowing charging caption, and a battery indicator with the device's actual charge percentage.

## Build and install

1. Open this project in Android Studio (or run `gradle assembleDebug` with JDK 17 and Android SDK 34).
2. Install `app/build/outputs/apk/debug/app-debug.apk` on an Android phone.
3. Open **Neon Charging Clock**, then tap **Добавить на экран**. If the launcher doesn't support the shortcut, long-press an empty area of the home screen and choose **Widgets → Neon Charging Clock**.

The widget refreshes when charging is connected or disconnected and periodically (Android launchers may defer periodic updates to save battery). The clock itself follows the phone's system time and locale.
