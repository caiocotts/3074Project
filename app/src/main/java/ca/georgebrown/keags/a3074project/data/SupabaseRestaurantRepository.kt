package ca.georgebrown.keags.a3074project.data

import android.util.Log
import ca.georgebrown.keags.a3074project.SupabaseClientProvider
import ca.georgebrown.keags.a3074project.model.Restaurant
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

class SupabaseRestaurantRepository : RestaurantRepository {
    private val client = SupabaseClientProvider.client
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private val state = MutableStateFlow<List<Restaurant>>(emptyList())

    override val restaurants: StateFlow<List<Restaurant>> = state.asStateFlow()

    init {
        scope.launch {
            runCatching { fetchRestaurants() }
                .onSuccess { state.value = it }
                .onFailure { Log.e(TAG, "Could not load restaurants from Supabase", it) }
        }
    }

    override suspend fun add(restaurant: Restaurant): Restaurant = mutex.withLock {
        val saved = client.from(TABLE).insert(restaurant.toFields())
            .decodeSingle<RestaurantRecord>()
            .toRestaurant()
        state.value = state.value + saved
        saved
    }

    override suspend fun update(restaurant: Restaurant) = mutex.withLock {
        client.from(TABLE).update(restaurant.toFields()) {
            filter { eq("id", restaurant.id) }
        }
        state.value = state.value.map { if (it.id == restaurant.id) restaurant else it }
    }

    override suspend fun delete(id: Int) = mutex.withLock {
        client.from(TABLE).delete {
            filter { eq("id", id) }
        }
        state.value = state.value.filterNot { it.id == id }
    }

    private suspend fun fetchRestaurants(): List<Restaurant> =
        client.from(TABLE).select().decodeList<RestaurantRecord>().map { it.toRestaurant() }

    private fun Restaurant.toFields() = RestaurantFields(
        name = name,
        location = location,
        rating = rating,
        notes = notes,
    )

    private fun RestaurantRecord.toRestaurant() = Restaurant(
        id = id,
        name = name,
        location = location,
        rating = rating,
        notes = notes,
    )

    @Serializable
    private data class RestaurantRecord(
        val id: Int,
        val name: String,
        val location: String,
        val rating: String,
        val notes: String = "",
    )

    @Serializable
    private data class RestaurantFields(
        val name: String,
        val location: String,
        val rating: String,
        val notes: String,
    )

    private companion object {
        const val TABLE = "restaurant"
        const val TAG = "SupabaseRestaurants"
    }
}