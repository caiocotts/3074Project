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

class AppContainer(context: Context) {
    val auth = AuthStore(context)
    val restaurants: RestaurantRepository = SharedPreferencesRestaurantRepository(context)
    val location: LocationProvider = AndroidLocationProvider(context)
    val geocoding: GeocodingService = AndroidGeocodingService(context)
    val directions: DirectionsService = OsrmDirectionsService()
    val staticMaps: StaticMapRenderer = OsmStaticMapRenderer()
}
