package core.utils

import android.content.Context
import android.content.SharedPreferences

actual object KeyValueStorage {
    private const val PREFS_NAME = "doneflow_prefs"

    private val prefs: SharedPreferences?
        get() = AppContextHolder.context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    actual fun getString(key: String): String? {
        return prefs?.getString(key, null)
    }

    actual fun setString(key: String, value: String) {
        prefs?.edit()?.putString(key, value)?.apply()
    }
    
    actual fun getInt(key: String, defaultValue: Int): Int {
        return prefs?.getInt(key, defaultValue) ?: defaultValue
    }
    
    actual fun setInt(key: String, value: Int) {
        prefs?.edit()?.putInt(key, value)?.apply()
    }

    actual fun remove(key: String) {
        prefs?.edit()?.remove(key)?.apply()
    }

    actual fun clearAll() {
        prefs?.edit()?.clear()?.apply()
    }
}
