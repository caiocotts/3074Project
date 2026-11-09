package ca.georgebrown.keags.a3074project.directions

import androidx.compose.ui.graphics.ImageBitmap

data class LatLng(val lat: Double, val lng: Double)

enum class TravelMode { WALKING, DRIVING, CYCLING }

data class RouteStep(val instruction: String, val distanceMeters: Double)

data class Route(
    /** The full route geometry, start to end. */
    val path: List<LatLng>,
    val steps: List<RouteStep>,
    val distanceMeters: Double,
    val durationSeconds: Double,
)

/*
 * Each external service sits behind an interface, so the free OpenStreetMap-based
 * implementations can be swapped for Google Maps (Routes / Geocoding / Maps Static APIs)
 * by adding new implementations and changing AppContainer.
 */

/** Device location. Callers must hold a location permission. */
interface LocationProvider {
    suspend fun currentLocation(): LatLng?
}

/** Turns a free-form address into coordinates. */
interface GeocodingService {
    suspend fun geocode(address: String): LatLng?
}

/** Turn-by-turn routing between two points. */
interface DirectionsService {
    suspend fun route(from: LatLng, to: LatLng, mode: TravelMode = TravelMode.WALKING): Route
}

/** Renders a small, non-interactive map image showing a route. */
interface StaticMapRenderer {
    suspend fun render(path: List<LatLng>, widthPx: Int, heightPx: Int, routeColor: Int): ImageBitmap
}
