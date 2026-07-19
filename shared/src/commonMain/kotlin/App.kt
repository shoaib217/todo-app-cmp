import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import core.models.User
import core.services.AuthApiService
import core.services.TodoApiService
import core.theme.AppTheme
import features.auth.LoginScreen
import features.auth.SignupScreen
import features.todo.SettingsScreen
import features.todo.TodoScreen

enum class Screen {
    LOGIN, SIGNUP, TODO, SETTINGS
}

@Composable
fun App() {
    var isDarkTheme by remember { mutableStateOf(false) } // Default can be derived from system if needed
    val systemDark = isSystemInDarkTheme()
    
    // Initialize with system theme on first launch
    var themeInitialized by remember { mutableStateOf(false) }
    if (!themeInitialized) {
        isDarkTheme = systemDark
        themeInitialized = true
    }

    AppTheme(darkTheme = isDarkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            val savedUserId = core.utils.KeyValueStorage.getString("logged_in_user_id")
            val savedUserEmail = core.utils.KeyValueStorage.getString("logged_in_user_email")
            val savedUserName = core.utils.KeyValueStorage.getString("logged_in_user_name") ?: "User"

            var currentScreen by remember { 
                mutableStateOf(if (savedUserId != null) Screen.TODO else Screen.LOGIN) 
            }
            var loggedInUser by remember { 
                mutableStateOf<core.models.User?>(
                    if (savedUserId != null) {
                        core.models.User(
                            id = savedUserId.toIntOrNull() ?: 0,
                            firstName = savedUserName,
                            lastName = "",
                            mobileNumber = "",
                            email = savedUserEmail ?: "",
                            loginId = "",
                            password = null
                        )
                    } else null
                ) 
            }
            
            val authApiService = remember { AuthApiService() }
            val todoApiService = remember { TodoApiService() }

            when (currentScreen) {
                Screen.LOGIN -> {
                    LoginScreen(
                        authApiService = authApiService,
                        onLoginSuccess = { user ->
                            loggedInUser = user
                            currentScreen = Screen.TODO
                        },
                        onNavigateToSignup = {
                            currentScreen = Screen.SIGNUP
                        }
                    )
                }
                Screen.SIGNUP -> {
                    SignupScreen(
                        authApiService = authApiService,
                        onSignupSuccess = { user ->
                            loggedInUser = user
                            currentScreen = Screen.TODO
                        },
                        onNavigateToLogin = {
                            currentScreen = Screen.LOGIN
                        }
                    )
                }
                Screen.TODO -> {
                    loggedInUser?.let { user ->
                        TodoScreen(
                            user = user,
                            todoApiService = todoApiService,
                            onNavigateToSettings = {
                                currentScreen = Screen.SETTINGS
                            }
                        )
                    } ?: run {
                        currentScreen = Screen.LOGIN
                    }
                }
                Screen.SETTINGS -> {
                    loggedInUser?.let { user ->
                        SettingsScreen(
                            user = user,
                            onLogout = {
                                loggedInUser = null
                                currentScreen = Screen.LOGIN
                            },
                            onBack = {
                                currentScreen = Screen.TODO
                            },
                            isDarkTheme = isDarkTheme,
                            onThemeChanged = { isDark ->
                                isDarkTheme = isDark
                            }
                        )
                    } ?: run {
                        currentScreen = Screen.LOGIN
                    }
                }
            }
        }
    }
}


expect fun getPlatformName(): String