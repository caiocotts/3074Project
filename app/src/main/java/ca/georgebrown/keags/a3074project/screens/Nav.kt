package ca.georgebrown.keags.a3074project.screens

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ca.georgebrown.keags.a3074project.AppContainer
import kotlinx.coroutines.launch

/** Routes, with helpers that build concrete destinations. */
object NavRoutes {
    const val SEARCH = "search"
    const val CREATE = "create?name={name}"
    const val DETAILS = "details/{id}"
    const val DIRECTIONS = "directions/{id}"

    fun create(prefillName: String = "") = "create?name=${Uri.encode(prefillName)}"
    fun details(id: Int) = "details/$id"
    fun directions(id: Int) = "directions/$id"
}

/**
 * Screen flow (no bottom bar; the system back gesture/button goes back a step):
 * Search → Create (add a restaurant) → back to Search
 * Search → Details (edit / delete) → Directions (route from current location)
 */
@Composable
fun Nav(container: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val repository = container.restaurants
    val restaurants by repository.restaurants.collectAsState()
    // Outlives individual screens, so a save/delete finishes even after navigating back.
    val scope = rememberCoroutineScope()

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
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
                        navController.popBackStack()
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
                        navController.popBackStack()
                    },
                    onDelete = {
                        navController.popBackStack()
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
