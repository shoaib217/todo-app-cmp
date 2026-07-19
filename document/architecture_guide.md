# DoneFlow Architecture & CMP Guide

Welcome to the internal architecture guide for **DoneFlow**. This document explains how Compose Multiplatform (CMP) works under the hood and how this specific project is structured to share code between Android and iOS.

---

## 1. What is Compose Multiplatform (CMP)?

Compose Multiplatform is a declarative UI framework built by JetBrains. It allows you to write your UI and business logic **once** in Kotlin and run it natively on Android, iOS, Desktop, and Web.

> [!NOTE]
> **How is it different from Flutter or React Native?**
> - **Android**: CMP is the *exact same* Jetpack Compose used for native Android development. There is zero bridge or overhead. It compiles directly to Android bytecode.
> - **iOS**: CMP uses **Kotlin/Native** to compile your Kotlin code directly into an iOS framework (Objective-C/C++ binaries) via LLVM. It draws the UI directly to the screen using the **Skia** graphics engine (the same engine Flutter uses). 

Because of this, CMP apps feel incredibly native on Android, and highly performant and smooth on iOS.

---

## 2. The Project Structure

This repository is split into three main directories, which is standard for any Kotlin Multiplatform (KMP) project:

### 📁 `shared` (The Core Engine)
This is where 99% of your application lives. It compiles into an Android library (`.aar`) and an iOS framework (`.framework`).
- **`commonMain`**: The shared Kotlin code that runs on both platforms. This is where your UI (`TodoScreen`, `LoginScreen`), API clients (`TodoApiService`), models, and ViewModels live.
- **`androidMain`**: Code that only runs on Android but is exposed to the shared module (e.g., `SharedPreferences`, `AlarmManager`).
- **`iosMain`**: Code that only runs on iOS but is exposed to the shared module (e.g., `NSUserDefaults`, `UNUserNotificationCenter`).

### 📁 `androidApp` (The Android Shell)
This is a standard, lightweight Android application module. 
- It depends on the `shared` module.
- It contains `MainActivity.kt`, which simply calls `MainView()` from the shared module to render the Compose UI.
- It contains your `AndroidManifest.xml` and Android resources (like the `splash_background.xml` and launcher icons).

### 📁 `iosApp` (The iOS Shell)
This is a standard Xcode project written in Swift.
- It imports the `shared` framework compiled by Kotlin/Native.
- It contains `iOSApp.swift` and `ContentView.swift`, which wrap the shared Compose `MainViewController` inside a SwiftUI view so it can be rendered on the iPhone.
- It contains the `Info.plist` and `LaunchScreen.storyboard`.

---

## 3. The `expect` / `actual` Pattern

While CMP allows you to share UI, sometimes you *must* access platform-specific hardware or OS features (like Push Notifications, Bluetooth, or local storage). CMP solves this using the `expect` and `actual` keywords.

We used this pattern heavily to fix bugs in DoneFlow! Here is an example of how we built the `KeyValueStorage`:

**In `commonMain`:**
We *expect* that a storage implementation exists.
```kotlin
expect object KeyValueStorage {
    fun getString(key: String): String?
    fun setString(key: String, value: String)
}
```

**In `androidMain`:**
We provide the *actual* implementation using standard Android `SharedPreferences`.
```kotlin
actual object KeyValueStorage {
    actual fun getString(key: String): String? {
        return prefs?.getString(key, null)
    }
}
```

**In `iosMain`:**
We provide the *actual* implementation using standard Apple iOS `NSUserDefaults`.
```kotlin
actual object KeyValueStorage {
    actual fun getString(key: String): String? {
        return NSUserDefaults.standardUserDefaults.stringForKey(key)
    }
}
```
When you compile for Android, the compiler injects the `androidMain` code. When compiling for iOS, it injects the `iosMain` code.

---

## 4. DoneFlow App Architecture

Inside `shared/src/commonMain/kotlin`, the app is organized by feature to keep the codebase clean and modular:

### 🧩 `/features`
Contains the Compose UI screens and local state logic.
- **`auth/`**: `LoginScreen` and `SignupScreen`. Handles validating text fields, displaying errors, and saving the "Remember Me" session.
- **`todo/`**: 
  - `TodoScreen`: The main hub showing the list of tasks.
  - `AddTodoBottomSheet`: The popup to create a new task with date/time pickers.
  - `SettingsScreen`: Theme toggles and logout logic.
  - `RatingDialog`: The custom animated dialog that pops up after 3 tasks are completed.

### ⚙️ `/core`
Contains the business logic, API communication, and utilities.
- **`models/`**: Data classes like `User` and `Todo` that are serialized into JSON for network requests.
- **`services/`**: 
  - `AuthApiService` & `TodoApiService`: Uses **Ktor** (a multiplatform HTTP client) to communicate with the backend.
  - `NotificationService`: An `expect/actual` service to schedule native background alarms.
- **`theme/`**: The Material 3 color schemes, typography, and dark mode definitions.
- **`utils/`**: Helper files like `KeyValueStorage`.

### 🚀 `App.kt`
The root composable of the shared module. It checks `KeyValueStorage` on launch to determine if it should route the user to the `LoginScreen` or bypass directly to the `TodoScreen`. It also wraps the entire app in the `AppTheme` to apply your colors.
