package ca.georgebrown.keags.a3074project

import android.content.Context
import ca.georgebrown.keags.a3074project.auth.AuthStore
import ca.georgebrown.keags.a3074project.data.RestaurantRepository
import ca.georgebrown.keags.a3074project.data.SharedPreferencesRestaurantRepository
import ca.georgebrown.keags.a3074project.directions.AndroidGeocodingService
import ca.georgebrown.keags.a3074project.directions.AndroidLocationProvider
import ca.georgebrown.keags.a3074project.directions.DirectionsService
import ca.georgebrown.keags.a3074project.directions.GeocodingService
import ca.georgebrown.keags.a3074project.directions.LocationProvider
import ca.georgebrown.keags.a3074project.directions.OsmStaticMapRenderer
import ca.georgebrown.keags.a3074project.directions.OsrmDirectionsService
import ca.georgebrown.keags.a3074project.directions.StaticMapRenderer

class AppContainer(private val context: Context) {
    val restaurants: Any
    val auth = AuthStore(context)
    /** Each user gets their own restaurant list, so ratings and notes are per user. */
    fun restaurantsFor(username: String): RestaurantRepository =
        SharedPreferencesRestaurantRepository(context, username)
    val location: LocationProvider = AndroidLocationProvider(context)
    val geocoding: GeocodingService = AndroidGeocodingService(context)
    val directions: DirectionsService = OsrmDirectionsService()
    val staticMaps: StaticMapRenderer = OsmStaticMapRenderer()
}
