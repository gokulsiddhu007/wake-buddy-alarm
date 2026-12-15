# Wake Buddy Alarm

Android alarm app: if the alarm is not snoozed or switched off within the chosen minutes, it automatically sends an SMS to your friend.

## Features
- Set alarm time, friend name + mobile number, escalation wait (minutes), snooze length
- Exact alarm, full-screen ringing screen over lock screen, sound + vibration
- Snooze / I'm awake (Off) buttons
- If ignored: automatic SMS to friend (SEND_SMS permission) + notification log
- Re-schedules after reboot

## Build
GitHub Actions builds a debug APK on every push: Actions tab → latest run → Artifacts → wake-buddy-apk.
Install the APK on Android (allow install from browser/files). Grant: Notifications, Alarms & reminders, SMS, Display over lock screen (full-screen intent).

## Privacy
Friend number is stored only on the phone (SharedPreferences). No server, no tracking.
