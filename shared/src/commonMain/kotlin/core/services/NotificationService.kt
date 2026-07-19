package core.services

// Expect declaration for platform-specific notification service
expect object NotificationService {
    fun requestPermission()
    fun scheduleReminder(id: Int, title: String, isoDateTime: String)
    fun cancelReminder(id: Int)
}
