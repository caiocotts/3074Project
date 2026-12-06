package ca.georgebrown.keags.a3074project

import android.content.Context
import ca.georgebrown.keags.a3074project.auth.AuthStore
import ca.georgebrown.keags.a3074project.chat.ChatService
import ca.georgebrown.keags.a3074project.chat.MockChatService
import ca.georgebrown.keags.a3074project.data.RestaurantRepository
import ca.georgebrown.keags.a3074project.data.SharedPreferencesRestaurantRepository
import ca.georgebrown.keags.a3074project.data.SupabaseRestaurantRepository
import ca.georgebrown.keags.a3074project.directions.AndroidGeocodingService
import ca.georgebrown.keags.a3074project.directions.AndroidLocationProvider
import ca.georgebrown.keags.a3074project.directions.DirectionsService
import ca.georgebrown.keags.a3074project.directions.GeocodingService
import ca.georgebrown.keags.a3074project.directions.LocationProvider
import ca.georgebrown.keags.a3074project.directions.OsmStaticMapRenderer
import ca.georgebrown.keags.a3074project.directions.OsrmDirectionsService
import ca.georgebrown.keags.a3074project.directions.StaticMapRenderer

class AppContainer(context: Context) {
    val restaurants: RestaurantRepository = SupabaseRestaurantRepository()

    class AppContainer(private val context: Context) {
        val auth = AuthStore(context)

        /** Each user gets their own restaurant list, so ratings and notes are per user. */
        fun restaurantsFor(username: String): RestaurantRepository =
            SharedPreferencesRestaurantRepository(context, username)

        val chat: ChatService = MockChatService()
        val location: LocationProvider = AndroidLocationProvider(context)
        val geocoding: GeocodingService = AndroidGeocodingService(context)
        val directions: DirectionsService = OsrmDirectionsService()
        val staticMaps: StaticMapRenderer = OsmStaticMapRenderer()
    }
}
