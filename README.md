# SmartPrep AI

AI-powered Android placement preparation app built with Java, Firebase, and Gemini API.

## Setup

1. Open the project in Android Studio (Hedgehog or later).
2. Replace `app/google-services.json` with your Firebase project config from the [Firebase Console](https://console.firebase.google.com/).
3. Set your Gemini API key in `Constants.java` or save it in SharedPreferences under key `gemini_api_key`.
4. Update `default_web_client_id` in `res/values/strings.xml` with your Firebase OAuth Web Client ID for Google Sign-In.
5. Sync Gradle and run on a device or emulator (API 24+).

## Features

- Firebase Auth (Email + Google Sign-In)
- Firestore data persistence for subjects, tasks, moods, viva questions, distractions, placement scores, and chat
- Gemini AI: study plans, mood adaptation, burnout detection, revision reminders, weakness analysis, countdown planner, distraction insights, study buddy chat, viva questions
- 5-tab navigation: Home, Planner, Placement, Focus, Analytics
- Pomodoro focus timer with distraction logging
- MPAndroidChart analytics dashboards
- Push notifications and scheduled reminders

## Tech Stack

- Java 17
- Material Design 3
- Firebase BOM (Auth, Firestore, FCM)
- Retrofit + Gson (Gemini API)
- MPAndroidChart
