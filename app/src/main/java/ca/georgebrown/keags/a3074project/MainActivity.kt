package ca.georgebrown.keags.a3074project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.georgebrown.keags.a3074project.screens.Nav
import ca.georgebrown.keags.a3074project.ui.theme._3074ProjectTheme

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _3074ProjectTheme {
                Nav(container)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Expired tokens sign the user out when they come back to the app.
        container.auth.validateSession()
    }
}
