package ca.georgebrown.keags.a3074project.screens

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ca.georgebrown.keags.a3074project.AppContainer
import ca.georgebrown.keags.a3074project.auth.AuthRepository
import ca.georgebrown.keags.a3074project.auth.Session
import kotlinx.coroutines.launch

object NavRoutes {
    const val SEARCH = "search"
    const val CREATE = "create?name={name}"
    const val DETAILS = "details/{id}"
    const val DIRECTIONS = "directions/{id}"
    const val PROFILE = "profile"
    const val LOGIN = "login"
    const val REGISTER = "register"

    fun create(prefillName: String = "") = "create?name=${Uri.encode(prefillName)}"
    fun details(id: Int) = "details/$id"
    fun directions(id: Int) = "directions/$id"
}

@Composable
fun Nav(container: AppContainer, modifier: Modifier = Modifier) {
    val session by container.auth.session.collectAsState()

    // Switching graphs on the session drops the signed-in back stack on logout.
    when (val current = session) {
        null -> AuthNav(container.auth, modifier)
        else -> key(current.user.id) { MainNav(container, current, modifier) }
    }
}

@Composable
private fun AuthNav(auth: AuthRepository, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val tracker = rememberScreenTracker(navController)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { BackTopBar(navController, tracker) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.LOGIN,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(NavRoutes.LOGIN) {
                LoginScreen(
                    onLogin = auth::login,
                    onCreateAccount = { navController.navigate(NavRoutes.REGISTER) },
                )
            }
            composable(NavRoutes.REGISTER) {
                RegisterScreen(
                    onRegister = auth::register,
                    onBackToLogin = tracker::back,
                )
            }
        }
    }
}

@Composable
private fun MainNav(container: AppContainer, session: Session, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val tracker = rememberScreenTracker(navController)
    val repository = remember(session.user.id) { container.restaurantsFor(session.user.id) }
    val restaurants by repository.restaurants.collectAsState()
    // Outlives the screens so saves/deletes finish after leaving them.
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BackTopBar(navController, tracker) { entry ->
                when (entry.destination.route) {
                    NavRoutes.PROFILE -> "Profile"
                    NavRoutes.DETAILS -> "Restaurant"
                    NavRoutes.DIRECTIONS -> entry.arguments?.getInt("id")
                        ?.let { id -> restaurants.find { it.id == id }?.name }
                        ?.let { "Directions to $it" } ?: "Directions"
                    else -> ""
                }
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
                    onRestaurantClick = { navController.navigate(NavRoutes.details(it)) },
                    onAddClick = { navController.navigate(NavRoutes.create(it)) },
                    user = session.user,
                    onProfileClick = { navController.navigate(NavRoutes.PROFILE) },
                )
            }
            composable(NavRoutes.PROFILE) {
                ProfileScreen(
                    user = session.user,
                    sessionExpiresAt = session.expiresAt,
                    onPictureChosen = container.auth::setProfilePicture,
                    onRemovePicture = container.auth::removeProfilePicture,
                    onLogout = { scope.launch { container.auth.logout() } },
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
                        scope.launch { repository.add(restaurant) }
                        tracker.back()
                    },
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
                        scope.launch { repository.update(updated) }
                        tracker.back()
                    },
                    onDelete = {
                        tracker.back()
                        scope.launch { repository.delete(id) }
                    },
                    onDirections = { navController.navigate(NavRoutes.directions(id)) },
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
                )
            }
        }
    }
}
