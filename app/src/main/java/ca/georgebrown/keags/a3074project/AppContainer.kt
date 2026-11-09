package ca.georgebrown.keags.a3074project

import android.content.Context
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

/**
 * The one place that picks concrete implementations. Swapping storage (e.g. to Room or a
 * backend) or the map provider (e.g. to Google Maps) means changing only these lines.
 */
class AppContainer(context: Context) {
    val restaurants: RestaurantRepository = SharedPreferencesRestaurantRepository(context)
    val location: LocationProvider = AndroidLocationProvider(context)
    val geocoding: GeocodingService = AndroidGeocodingService(context)
    val directions: DirectionsService = OsrmDirectionsService()
    val staticMaps: StaticMapRenderer = OsmStaticMapRenderer()
}
