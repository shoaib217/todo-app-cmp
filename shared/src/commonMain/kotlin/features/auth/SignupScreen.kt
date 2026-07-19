package features.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import core.models.User
import core.services.AuthApiService
import kotlinx.coroutines.launch

@Composable
fun SignupScreen(
    authApiService: AuthApiService,
    onSignupSuccess: (User) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var loginId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var obscurePassword by remember { mutableStateOf(true) }
    var obscureConfirmPassword by remember { mutableStateOf(true) }

    // Field errors
    var firstNameError by remember { mutableStateOf<String?>(null) }
    var lastNameError by remember { mutableStateOf<String?>(null) }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var loginIdError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    fun validatePassword(value: String): String? {
        if (value.isEmpty()) return "Please enter password"
        if (value.length < 8) return "Min 8 characters required"
        if (!value.any { it.isUpperCase() }) return "One uppercase required"
        if (!Regex("[!@#\$%^&*(),.?\":{}|<>]").containsMatchIn(value)) return "One special char required"
        return null
    }

    fun validate(): Boolean {
        firstNameError = if (firstName.isEmpty()) "Please enter first name" else null
        lastNameError = if (lastName.isEmpty()) "Please enter last name" else null
        emailError = when {
            email.isEmpty() -> "Please enter email"
            !Regex("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$").matches(email) -> "Enter a valid email address"
            else -> null
        }
        mobileError = when {
            mobileNumber.isEmpty() -> "Please enter mobile number"
            !Regex("^\\d{10}$").matches(mobileNumber) -> "Enter a valid 10-digit mobile number"
            else -> null
        }
        loginIdError = if (loginId.isEmpty()) "Please enter LoginID" else null
        passwordError = validatePassword(password)
        confirmPasswordError = if (confirmPassword.isEmpty()) "Please confirm password" else null

        if (passwordError == null && confirmPasswordError == null && password != confirmPassword) {
            confirmPasswordError = "Passwords do not match"
        }

        return firstNameError == null && lastNameError == null && emailError == null &&
            mobileError == null && loginIdError == null && passwordError == null && confirmPasswordError == null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF36D1DC), Color(0xFF5B86E5))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 30.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(70.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Create Account",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Join TaskSphere today",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(25.dp))

            // White Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(25.dp)) {
                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1A1A1A),
                        unfocusedTextColor = Color(0xFF1A1A1A),
                    )

                    // First Name
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it; firstNameError = null },
                        label = { Text("First Name", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        isError = firstNameError != null,
                        supportingText = firstNameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    // Last Name
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it; lastNameError = null },
                        label = { Text("Last Name", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        isError = lastNameError != null,
                        supportingText = lastNameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; emailError = null },
                        label = { Text("Email", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Email, null) },
                        isError = emailError != null,
                        supportingText = emailError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    // Mobile Number
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it; mobileError = null },
                        label = { Text("Mobile Number", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        isError = mobileError != null,
                        supportingText = mobileError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    // Login ID
                    OutlinedTextField(
                        value = loginId,
                        onValueChange = { loginId = it; loginIdError = null },
                        label = { Text("LoginID (Username)", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Badge, null) },
                        isError = loginIdError != null,
                        supportingText = loginIdError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; passwordError = null },
                        label = { Text("Password", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { obscurePassword = !obscurePassword }) {
                                Icon(
                                    imageVector = if (obscurePassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (obscurePassword) PasswordVisualTransformation() else VisualTransformation.None,
                        isError = passwordError != null,
                        supportingText = passwordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                        colors = textFieldColors
                    )
                    Spacer(modifier = Modifier.height(15.dp))

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; confirmPasswordError = null },
                        label = { Text("Confirm Password", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.LockReset, null) },
                        trailingIcon = {
                            IconButton(onClick = { obscureConfirmPassword = !obscureConfirmPassword }) {
                                Icon(
                                    imageVector = if (obscureConfirmPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (obscureConfirmPassword) PasswordVisualTransformation() else VisualTransformation.None,
                        isError = confirmPasswordError != null,
                        supportingText = confirmPasswordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        colors = textFieldColors
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(modifier = Modifier.height(25.dp))

                    // Create Account Button
                    Button(
                        onClick = {
                            if (validate()) {
                                coroutineScope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    try {
                                        val newUser = User(
                                            id = 0,
                                            firstName = firstName.trim(),
                                            lastName = lastName.trim(),
                                            mobileNumber = mobileNumber.trim(),
                                            email = email.trim(),
                                            loginId = loginId.trim(),
                                            password = password
                                        )
                                        val createdUser = authApiService.signup(newUser)
                                        println("Signup success: ${createdUser.id}")
                                        // Auto-login persistent state after successful signup
                                        core.utils.KeyValueStorage.setString("logged_in_user_id", createdUser.id.toString())
                                        core.utils.KeyValueStorage.setString("logged_in_user_email", createdUser.email)
                                        core.utils.KeyValueStorage.setString("logged_in_user_name", createdUser.firstName)
                                        
                                        onSignupSuccess(createdUser)
                                    } catch (e: Exception) {
                                        println("Signup error: ${e.message}")
                                        e.printStackTrace()
                                        errorMessage = e.message ?: "Signup failed"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5B86E5),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "CREATE ACCOUNT",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            TextButton(onClick = onNavigateToLogin) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Color.White.copy(alpha = 0.7f))) {
                            append("Already have an account? ")
                        }
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("Login")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
