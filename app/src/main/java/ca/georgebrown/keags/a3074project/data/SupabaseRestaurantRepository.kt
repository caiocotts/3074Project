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

    override suspend fun add(restaurant: Restaurant) = mutex.withLock {
        // Supabase returns an empty body for this insert, so do not try to decode a row from it.
        client.from(TABLE).insert(restaurant.toFields())

        // Refresh the list after the insert. A refresh failure must not turn a successful insert into a failed save.
        runCatching { fetchRestaurants() }
            .onSuccess { state.value = it }
            .onFailure { Log.e(TAG, "Inserted restaurant, but could not refresh the list", it) }
        Unit
    }

    override suspend fun update(restaurant: Restaurant) = mutex.withLock {
        val updatedRows = client.from(TABLE).update(restaurant.toFields()) {
            select()
            filter { eq("id", restaurant.id) }
        }.decodeList<RestaurantRecord>()

        check(updatedRows.isNotEmpty()) {
            "Supabase updated no restaurant rows. Check the id and anon UPDATE policy."
        }
        state.value = state.value.map { if (it.id == restaurant.id) updatedRows.first().toRestaurant() else it }
    }

    override suspend fun delete(id: Int) = mutex.withLock {
        val deletedRows = client.from(TABLE).delete {
            select()
            filter { eq("id", id) }
        }.decodeList<RestaurantRecord>()

        check(deletedRows.isNotEmpty()) {
            "Supabase deleted no restaurant rows. Check the id and anon DELETE policy."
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