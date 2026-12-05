package ca.georgebrown.keags.a3074project.screens

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ScreenVisit(val screen: String, val openedAt: Long)
@Stable
class ScreenTracker(private val navController: NavController) {
    private val visits = MutableStateFlow<List<ScreenVisit>>(emptyList())

    val history: StateFlow<List<ScreenVisit>> = visits.asStateFlow()

    val canGoBack: Boolean
        get() = navController.previousBackStackEntry != null

    fun back() {
        val current = navController.currentBackStackEntry ?: return
        // A second tap while the previous screen is still animating in would pop it too.
        if (current.lifecycle.currentState != Lifecycle.State.RESUMED) return
        if (canGoBack) {
            Log.i(TAG, "Back from ${current.screenName()}")
            navController.popBackStack()
        }
    }

    internal val listener = NavController.OnDestinationChangedListener { controller, _, _ ->
        val entry = controller.currentBackStackEntry ?: return@OnDestinationChangedListener
        val visit = ScreenVisit(entry.screenName(), System.currentTimeMillis())
        visits.value = (visits.value + visit).takeLast(MAX_VISITS)
        Log.i(TAG, "Opened ${visit.screen}")
    }

    private companion object {
        const val TAG = "ScreenTracker"
        const val MAX_VISITS = 50
    }
}

@Suppress("DEPRECATION")
private fun NavBackStackEntry.screenName(): String {
    val route = destination.route ?: return "unknown"
    val args = arguments ?: return route
    return Regex("\\{(\\w+)\\}").replace(route) { args.get(it.groupValues[1])?.toString().orEmpty() }
}

@Composable
fun rememberScreenTracker(navController: NavHostController): ScreenTracker {
    val tracker = remember(navController) { ScreenTracker(navController) }
    DisposableEffect(navController, tracker) {
        navController.addOnDestinationChangedListener(tracker.listener)
        onDispose { navController.removeOnDestinationChangedListener(tracker.listener) }
    }
    return tracker
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(
    navController: NavHostController,
    tracker: ScreenTracker,
    title: (NavBackStackEntry) -> String = { "" },
) {
    val entry by navController.currentBackStackEntryAsState()
    val current = entry ?: return
    if (!tracker.canGoBack) return

    TopAppBar(
        title = { Text(title(current), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = tracker::back) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
    )
}
