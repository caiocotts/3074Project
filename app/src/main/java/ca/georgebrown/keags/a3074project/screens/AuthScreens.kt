package ca.georgebrown.keags.a3074project.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.georgebrown.keags.a3074project.auth.AuthResult
import ca.georgebrown.keags.a3074project.model.MIN_PASSWORD_LENGTH
import ca.georgebrown.keags.a3074project.model.isValidPassword
import ca.georgebrown.keags.a3074project.model.isValidUsername
import ca.georgebrown.keags.a3074project.ui.theme._3074ProjectTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: suspend (username: String, password: String) -> AuthResult,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AuthForm(title = "Sign in", modifier = modifier) {
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        PasswordField(value = password, onValueChange = { password = it })
        ErrorText(error)
        SubmitButton(
            text = "Sign in",
            busy = busy,
            enabled = username.isNotBlank() && password.isNotEmpty(),
        ) {
            busy = true
            error = null
            scope.launch {
                val result = onLogin(username, password)
                busy = false
                if (result is AuthResult.Error) error = result.message
            }
        }
        TextButton(onClick = onCreateAccount, enabled = !busy) {
            Text("New here? Create an account")
        }
    }
}

@Composable
fun RegisterScreen(
    onRegister: suspend (username: String, displayName: String, password: String) -> AuthResult,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var displayName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val usernameOk = username.isEmpty() || isValidUsername(username)
    val passwordOk = password.isEmpty() || isValidPassword(password)
    val confirmOk = confirm.isEmpty() || confirm == password
    val canSubmit = displayName.isNotBlank() && isValidUsername(username) &&
            isValidPassword(password) && confirm == password

    AuthForm(title = "Create account", modifier = modifier) {
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            isError = !usernameOk,
            supportingText = if (usernameOk) null else {
                { Text("3–30 letters, numbers, dots, dashes or underscores") }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        PasswordField(
            value = password,
            onValueChange = { password = it },
            isError = !passwordOk,
            supportingText = "At least $MIN_PASSWORD_LENGTH characters",
        )
        PasswordField(
            value = confirm,
            onValueChange = { confirm = it },
            label = "Confirm password",
            isError = !confirmOk,
            supportingText = if (confirmOk) null else "Passwords don't match",
        )
        ErrorText(error)
        SubmitButton(text = "Create account", busy = busy, enabled = canSubmit) {
            busy = true
            error = null
            scope.launch {
                val result = onRegister(username, displayName, password)
                busy = false
                if (result is AuthResult.Error) error = result.message
            }
        }
        TextButton(onClick = onBackToLogin, enabled = !busy) {
            Text("Already have an account? Sign in")
        }
    }
}

@Composable
private fun AuthForm(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Column(
            modifier = Modifier.width(320.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Password",
    isError: Boolean = false,
    supportingText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun SubmitButton(text: String, busy: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (busy) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Text(text)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    _3074ProjectTheme {
        LoginScreen(onLogin = { _, _ -> AuthResult.Success }, onCreateAccount = {})
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    _3074ProjectTheme {
        RegisterScreen(onRegister = { _, _, _ -> AuthResult.Success }, onBackToLogin = {})
    }
}
