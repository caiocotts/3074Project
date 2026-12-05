package ca.georgebrown.keags.a3074project.screens

import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.georgebrown.keags.a3074project.auth.AuthResult
import ca.georgebrown.keags.a3074project.components.Avatar
import ca.georgebrown.keags.a3074project.model.User
import ca.georgebrown.keags.a3074project.ui.theme._3074ProjectTheme
import kotlinx.coroutines.launch
import java.util.Date

@Composable
fun ProfileScreen(
    user: User,
    sessionExpiresAt: Long,
    onPictureChosen: suspend (Uri) -> AuthResult,
    onRemovePicture: suspend () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        error = null
        scope.launch {
            val result = onPictureChosen(uri)
            busy = false
            if (result is AuthResult.Error) error = result.message
        }
    }

    val context = LocalContext.current
    val expires = remember(sessionExpiresAt) {
        val date = Date(sessionExpiresAt * 1000)
        "${DateFormat.getMediumDateFormat(context).format(date)} " +
                DateFormat.getTimeFormat(context).format(date)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Avatar(user = user, size = 128.dp, modifier = Modifier.padding(top = 24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                enabled = !busy,
                onClick = {
                    pickImage.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            ) {
                Text(if (user.profilePicturePath == null) "Add photo" else "Change photo")
            }
            if (user.profilePicturePath != null) {
                TextButton(
                    enabled = !busy,
                    onClick = { scope.launch { onRemovePicture() } },
                ) {
                    Text("Remove")
                }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(user.displayName, style = MaterialTheme.typography.headlineSmall)
            Text(
                "@${user.username}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            "Signed in until $expires",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(onClick = onLogout, modifier = Modifier.width(200.dp)) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Text("Log out", modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    _3074ProjectTheme {
        ProfileScreen(
            user = User(id = "1", username = "alex", displayName = "Alex Chen"),
            sessionExpiresAt = System.currentTimeMillis() / 1000 + 86_400,
            onPictureChosen = { AuthResult.Success },
            onRemovePicture = {},
            onLogout = {},
        )
    }
}
