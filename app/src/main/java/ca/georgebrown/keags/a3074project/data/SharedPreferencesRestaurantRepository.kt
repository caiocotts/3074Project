package ca.georgebrown.keags.a3074project.data

import android.content.Context
import ca.georgebrown.keags.a3074project.model.Restaurant
import ca.georgebrown.keags.a3074project.model.sampleRestaurants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local [RestaurantRepository] that keeps the whole list as one JSON array in SharedPreferences.
 * Fine for a prototype-sized list; replace with a database-backed implementation later.
 * The first launch is seeded with [seed].
 */
class SharedPreferencesRestaurantRepository(
    context: Context,
    seed: List<Restaurant> = sampleRestaurants,
) : RestaurantRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutex = Mutex()
    private val state = MutableStateFlow(loadOrSeed(seed))

    override val restaurants: StateFlow<List<Restaurant>> = state.asStateFlow()

    override suspend fun add(restaurant: Restaurant): Restaurant = mutate { list ->
        val created = restaurant.copy(id = (list.maxOfOrNull { it.id } ?: 0) + 1)
        (list + created) to created
    }

    override suspend fun update(restaurant: Restaurant) = mutate { list ->
        list.map { if (it.id == restaurant.id) restaurant else it } to Unit
    }

    override suspend fun delete(id: Int) = mutate { list ->
        list.filterNot { it.id == id } to Unit
    }

    /** Applies a change under a lock, persists it off the main thread, then publishes it. */
    private suspend fun <T> mutate(change: (List<Restaurant>) -> Pair<List<Restaurant>, T>): T =
        mutex.withLock {
            val (updated, result) = change(state.value)
            withContext(Dispatchers.IO) { save(updated) }
            state.value = updated
            result
        }

    private fun loadOrSeed(seed: List<Restaurant>): List<Restaurant> {
        val json = prefs.getString(KEY_RESTAURANTS, null) ?: return seed.also(::save)
        val array = JSONArray(json)
        return List(array.length()) { i -> array.getJSONObject(i).toRestaurant() }
    }

    private fun save(list: List<Restaurant>) {
        val array = JSONArray().apply { list.forEach { put(it.toJson()) } }
        prefs.edit().putString(KEY_RESTAURANTS, array.toString()).commit()
    }

    private fun Restaurant.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("location", location)
        .put("rating", rating)
        .put("notes", notes)

    private fun JSONObject.toRestaurant() = Restaurant(
        id = getInt("id"),
        name = getString("name"),
        location = getString("location"),
        rating = optString("rating"),
        notes = optString("notes"),
    )

    private companion object {
        const val PREFS_NAME = "restaurants"
        const val KEY_RESTAURANTS = "restaurants_json"
    }
}
