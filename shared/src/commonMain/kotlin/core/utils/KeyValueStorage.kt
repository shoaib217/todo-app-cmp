package core.utils

expect object KeyValueStorage {
    fun getString(key: String): String?
    fun setString(key: String, value: String)
    fun getInt(key: String, defaultValue: Int): Int
    fun setInt(key: String, value: Int)
    fun remove(key: String)
    fun clearAll()
}
