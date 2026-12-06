package ca.georgebrown.keags.a3074project.screens

import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ca.georgebrown.keags.a3074project.AppContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch


object NavRoutes {
    const val SEARCH = "search"
    const val CHAT = "chat"
    const val CREATE = "create?name={name}"
    const val DETAILS = "details/{id}"
    const val DIRECTIONS = "directions/{id}"

    fun create(prefillName: String = "") = "create?name=${Uri.encode(prefillName)}"
    fun details(id: Int) = "details/$id"
    fun directions(id: Int) = "directions/$id"
}

@Composable
fun Nav(container: AppContainer, modifier: Modifier = Modifier) {
    val user by container.auth.currentUser.collectAsState()
    val current = user
    if (current == null) {
        Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
            LoginScreen(
                onLogin = container.auth::login,
                onRegister = container.auth::register,
                modifier = Modifier.padding(innerPadding),
            )
        }
    } else {
        // A fresh NavHost per login, so logging out drops the back stack.
        LoggedInNav(
            container = container,
            username = current,
            onLogout = container.auth::logout,
            modifier = modifier,
        )
    }
}

@Composable
private fun LoggedInNav(
    container: AppContainer,
    username: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val repository = container.restaurants
    val restaurants by repository.restaurants.collectAsState()
    // Outlives the screens so saves/deletes finish after popBackStack.
    val scope = rememberCoroutineScope()

    val navigateIfResumed: (String) -> Unit = { route ->
        if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
            navController.navigate(route)
        }
    }
    // A double tap on a back arrow must not also pop the search screen.
    val popIfResumed: () -> Unit = {
        if (navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
            navController.popBackStack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Signed in as $username")
                TextButton(onClick = onLogout) { Text("Log out") }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.SEARCH,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(NavRoutes.SEARCH) {
                SearchScreen(
                    restaurants = restaurants,
                    onRestaurantClick = { id -> navigateIfResumed(NavRoutes.details(id)) },
                    onAddClick = { name -> navigateIfResumed(NavRoutes.create(name)) },
                    onChatClick = { navigateIfResumed(NavRoutes.CHAT) },
                )
            }
            composable(NavRoutes.CHAT) {
                ChatScreen(
                    service = container.chat,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                NavRoutes.CREATE,
                arguments = listOf(navArgument("name") {
                    type = NavType.StringType
                    defaultValue = ""
                }),
            ) { entry ->
                Create(
                    initialName = entry.arguments?.getString("name").orEmpty(),
                    onAdd = { restaurant ->
                        scope.launch {
                            try {
                                repository.add(restaurant)
                                navController.popBackStack()
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                Log.e("RestaurantSave", "Could not add restaurant: " + error.message, error)
                            }
                        }
                    },
                    onBackClick = popIfResumed,
                )
            }
            composable(
                NavRoutes.DETAILS,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                val restaurant = remember(restaurants, id) { restaurants.find { it.id == id } }
                    ?: return@composable
                DetailsScreen(
                    restaurant = restaurant,
                    onSave = { updated ->
                        scope.launch {
                            try {
                                repository.update(updated)
                                navController.popBackStack()
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                Log.e("RestaurantSave", "Could not update restaurant: " + error.message, error)
                            }
                        }
                    },
                    onDelete = {
                        scope.launch {
                            try {
                                repository.delete(id)
                                navController.popBackStack()
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                Log.e("RestaurantSave", "Could not delete restaurant: " + error.message, error)
                            }
                        }
                    },
                    onDirections = { navigateIfResumed(NavRoutes.directions(id)) },
                    onBackClick = popIfResumed,
                )
            }
            composable(
                NavRoutes.DIRECTIONS,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                val restaurant = remember(restaurants, id) { restaurants.find { it.id == id } }
                    ?: return@composable
                DirectionListScreen(
                    restaurant = restaurant,
                    location = container.location,
                    geocoding = container.geocoding,
                    directions = container.directions,
                    staticMaps = container.staticMaps,
                    onBackClick = popIfResumed,
                )
            }
        }
    }
}
