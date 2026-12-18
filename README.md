# 🔘 One at a time

**A minimalist daily habit tracker and recurring cycle manager for Android.**  
*No accounts. No subscriptions. 100% offline & private.*

🌎 **[Leer en Español (README.es.md)](README.es.md)**

![Android](https://shields.io)
![Kotlin](https://shields.io)
![Material You](https://shields.io)
![Offline](https://shields.io)

---

## ✨ Philosophy

**One at a time** was built with a simple goal: tracking daily consistency and recurring tasks shouldn't require living inside a bloated app or paying monthly subscriptions for basic features.

Everything follows a **zero-friction** principle: open the app for a second (or tap straight from your home screen widget), log your progress, and let the app handle stats and reminders locally.

---

## 🚀 Key Features

### ✅ Zero-Friction Daily Habits
* **Instant logging:** Today's activities appear right at the top for single-tap completion (long-press to undo).
* **Two tracking modes:** Simple habits (*once a day*) or quick counter `+ / -` (*multiple times a day*, such as water intake or pages read).
* **Three visual layouts:** Switch between a 7-day weekly view, individual monthly calendars, or an extended consistency grid.
* **Daily Notes (Mini Journaling):** Attach short reflections to any day on your calendar.

### ⏳ Cycles (Hourglass Recurring Tasks)
* **Status rings:** Visualize remaining time or overdue days for periodic chores (e.g., *change bedsheets, phone backup, maintenance*).
* **Auto-reset:** Completing a cycle automatically restarts its countdown (with a quick undo option).
* **Alarm-style notifications:** Set exact times, interval or specific weekday schedules, customizable snooze intervals, and interactive actions (*Mark Done / Snooze*) directly from the notification.

### 📊 Progress & Annual Rewind
* **Consistency Grid:** View activity across weeks and months with multi-year historical navigation.
* **Shareable cards:** Export clean images of your consistency grid or a vertical **Annual Rewind** card ready to share.

### 🎨 Native Customization & Design
* **Material 3 Expressive:** Dynamic colors (*Material You*), monochrome mode, and custom accent palettes.
* **Pure Black (AMOLED) Mode:** True `#000000` background with optional outlines, frosted glass translucency, and customizable geometric background patterns.
* **Deep Android Integration:**
  * Separate home screen widgets for **Habits** and **Cycles** with undo support.
  * Switchable adaptive launcher icons compatible with dynamic theming.
  * Launcher **App Shortcuts** and crisp haptic feedback.

---

## 🔒 Privacy & Backups

* **Zero servers or tracking:** All habits, cycles, and daily notes stay locally on your device via **Room Database**.
* **Full portability:** Export and import full local backups in `.json` format anytime.
* **Safe Demo Mode:** Explore the app with temporary sample data without mixing or overwriting your real records.

---

## 📥 Installation

1. Go to the [**Releases**](https://github.com/kailbatmax/OneAtATime) page of this repository.
2. Download the latest `.apk` file onto your Android device.
3. Open it from your file manager and allow installation from unknown sources if prompted.

---

## 🛠️ Tech Stack

* **Language:** Kotlin
* **UI:** Jetpack Compose & Material 3
* **Persistence:** Room Database & DataStore Preferences
* **Background:** WorkManager & AlarmManager
* **Widgets:** Jetpack Glance / AppWidget
* **CI/CD:** Automated builds via GitHub Actions
