package ca.georgebrown.keags.a3074project.data

import ca.georgebrown.keags.a3074project.model.Restaurant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

/**
 * Storage-agnostic access to restaurants. The UI only talks to this interface, so the
 * SharedPreferences implementation can later be swapped for Room, Firebase, a REST API, etc.
 * without touching any screen.
 */
interface RestaurantRepository {
    /** All restaurants; emits again whenever the data changes. */
    val restaurants: StateFlow<List<Restaurant>>

    /** A single restaurant, or null once it no longer exists. */
    fun observe(id: Int): Flow<Restaurant?> = restaurants.map { list -> list.find { it.id == id } }

    /** Stores a new restaurant. The repository assigns the id; any id passed in is ignored. */
    suspend fun add(restaurant: Restaurant): Restaurant

    suspend fun update(restaurant: Restaurant)

    suspend fun delete(id: Int)
}
