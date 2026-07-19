package core.utils

import android.content.Context

/**
 * Holds the application context so that non-Activity classes (like NotificationService)
 * can access Android APIs. Must be initialized from MainActivity or Application.
 */
object AppContextHolder {
    var context: Context? = null
}
