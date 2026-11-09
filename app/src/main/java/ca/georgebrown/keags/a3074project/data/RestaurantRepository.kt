package ca.georgebrown.keags.a3074project.data

import ca.georgebrown.keags.a3074project.model.Restaurant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

interface RestaurantRepository {
    val restaurants: StateFlow<List<Restaurant>>

    fun observe(id: Int): Flow<Restaurant?> = restaurants.map { list -> list.find { it.id == id } }

    /** The repository assigns the id. */
    suspend fun add(restaurant: Restaurant): Restaurant

    suspend fun update(restaurant: Restaurant)

    suspend fun delete(id: Int)
}
