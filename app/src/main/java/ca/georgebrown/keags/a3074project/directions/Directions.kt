package ca.georgebrown.keags.a3074project.directions

import androidx.compose.ui.graphics.ImageBitmap

data class LatLng(val lat: Double, val lng: Double)

enum class TravelMode { WALKING, DRIVING, CYCLING }

data class RouteStep(val instruction: String, val distanceMeters: Double)

data class Route(
    val path: List<LatLng>,
    val steps: List<RouteStep>,
    val distanceMeters: Double,
    val durationSeconds: Double,
)

/** Callers must hold a location permission. */
interface LocationProvider {
    suspend fun currentLocation(): LatLng?
}

interface GeocodingService {
    suspend fun geocode(address: String): LatLng?
}

interface DirectionsService {
    suspend fun route(from: LatLng, to: LatLng, mode: TravelMode = TravelMode.WALKING): Route
}

interface StaticMapRenderer {
    suspend fun render(
        path: List<LatLng>,
        widthPx: Int,
        heightPx: Int,
        routeColor: Int
    ): ImageBitmap
}
