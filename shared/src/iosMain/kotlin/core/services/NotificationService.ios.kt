package core.services

// iOS stub — full implementation would use UNUserNotificationCenter via Kotlin/Native interop
actual object NotificationService {
    actual fun requestPermission() {
        // iOS: request via UNUserNotificationCenter (implement via Swift bridge if needed)
    }

    actual fun scheduleReminder(id: Int, title: String, isoDateTime: String) {
        // iOS: schedule via UNUserNotificationCenter
    }

    actual fun cancelReminder(id: Int) {
        // iOS: cancel via UNUserNotificationCenter
    }
}
