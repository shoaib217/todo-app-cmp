package core.utils

import platform.Foundation.NSUserDefaults

actual object KeyValueStorage {
    actual fun getString(key: String): String? {
        return NSUserDefaults.standardUserDefaults.stringForKey(key)
    }

    actual fun setString(key: String, value: String) {
        NSUserDefaults.standardUserDefaults.setObject(value, forKey = key)
    }
    
    actual fun getInt(key: String, defaultValue: Int): Int {
        val userDefaults = NSUserDefaults.standardUserDefaults
        if (userDefaults.objectForKey(key) != null) {
            return userDefaults.integerForKey(key).toInt()
        }
        return defaultValue
    }
    
    actual fun setInt(key: String, value: Int) {
        NSUserDefaults.standardUserDefaults.setInteger(value.toLong(), forKey = key)
    }

    actual fun remove(key: String) {
        NSUserDefaults.standardUserDefaults.removeObjectForKey(key)
    }

    actual fun clearAll() {
        val domain = NSUserDefaults.standardUserDefaults.persistentDomainForName(platform.Foundation.NSBundle.mainBundle.bundleIdentifier ?: "")
        domain?.keys?.forEach { key ->
            NSUserDefaults.standardUserDefaults.removeObjectForKey(key as String)
        }
    }
}
